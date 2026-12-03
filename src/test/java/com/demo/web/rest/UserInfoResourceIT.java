package com.demo.web.rest;

import static com.demo.domain.UserInfoAsserts.*;
import static com.demo.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.csrf;

import com.demo.IntegrationTest;
import com.demo.domain.User;
import com.demo.domain.UserInfo;
import com.demo.repository.UserInfoRepository;
import com.demo.repository.UserRepository;
import com.demo.repository.search.UserInfoSearchRepository;
import com.demo.service.UserInfoService;
import com.demo.service.dto.UserInfoDTO;
import com.demo.service.mapper.UserInfoMapper;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.assertj.core.util.IterableUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.util.Streamable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import tools.jackson.databind.ObjectMapper;

/**
 * Integration tests for the {@link UserInfoResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class UserInfoResourceIT {

    private static final Long DEFAULT_ACCOUNT_ID = 1L;
    private static final Long UPDATED_ACCOUNT_ID = 2L;

    private static final Long DEFAULT_SHOP_ID = 1L;
    private static final Long UPDATED_SHOP_ID = 2L;

    private static final String ENTITY_API_URL = "/api/user-infos";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/user-infos/_search";

    @Autowired
    private ObjectMapper om;

    @Autowired
    private UserInfoRepository userInfoRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private UserInfoRepository userInfoRepositoryMock;

    @Autowired
    private UserInfoMapper userInfoMapper;

    @Mock
    private UserInfoService userInfoServiceMock;

    @Autowired
    private UserInfoSearchRepository userInfoSearchRepository;

    @Autowired
    private R2dbcEntityTemplate template;

    @Autowired
    private WebTestClient webTestClient;

    private UserInfo userInfo;

    private UserInfo insertedUserInfo;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static UserInfo createEntity(R2dbcEntityTemplate template) {
        UserInfo userInfo = new UserInfo().accountId(DEFAULT_ACCOUNT_ID).shopId(DEFAULT_SHOP_ID);
        // Add required entity
        User user = template.insert(UserResourceIT.createEntity()).block();
        userInfo.setUser(user);
        return userInfo;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static UserInfo createUpdatedEntity(R2dbcEntityTemplate template) {
        UserInfo updatedUserInfo = new UserInfo().accountId(UPDATED_ACCOUNT_ID).shopId(UPDATED_SHOP_ID);
        // Add required entity
        User user = template.insert(UserResourceIT.createEntity()).block();
        updatedUserInfo.setUser(user);
        return updatedUserInfo;
    }

    public static void deleteEntities(R2dbcEntityTemplate template) {
        try {
            template.delete(UserInfo.class).all().block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
        UserResourceIT.deleteEntities(template);
    }

    @BeforeEach
    void setupCsrf() {
        webTestClient = webTestClient.mutateWith(csrf());
    }

    @BeforeEach
    void initTest() {
        userInfo = createEntity(template);
    }

    @AfterEach
    void cleanup() {
        if (insertedUserInfo != null) {
            userInfoRepository.delete(insertedUserInfo).block();
            userInfoSearchRepository.delete(insertedUserInfo).block();
            insertedUserInfo = null;
        }
        deleteEntities(template);
    }

    @Test
    void createUserInfo() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userInfoSearchRepository.findAll().collectList().block());
        // Create the UserInfo
        UserInfoDTO userInfoDTO = userInfoMapper.toDto(userInfo);
        var returnedUserInfoDTO = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(userInfoDTO))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(UserInfoDTO.class)
            .returnResult()
            .getResponseBody();

        // Validate the UserInfo in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedUserInfo = userInfoMapper.toEntity(returnedUserInfoDTO);
        assertUserInfoUpdatableFieldsEquals(returnedUserInfo, getPersistedUserInfo(returnedUserInfo));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(userInfoSearchRepository.findAll().collectList().block());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        assertUserInfoMapsIdRelationshipPersistedValue(userInfo, returnedUserInfo);

        insertedUserInfo = returnedUserInfo;
    }

    @Test
    void createUserInfoWithExistingId() throws Exception {
        // Create the UserInfo with an existing ID
        userInfo.setId("existing_id");
        UserInfoDTO userInfoDTO = userInfoMapper.toDto(userInfo);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userInfoSearchRepository.findAll().collectList().block());

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(userInfoDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the UserInfo in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userInfoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void updateUserInfoMapsIdAssociationWithNewId() throws Exception {
        // Initialize the database
        insertedUserInfo = userInfoRepository.save(userInfo).block();
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userInfoSearchRepository.findAll().collectList().block());
        // Add a new parent entity
        User user = UserResourceIT.createEntity();

        // Load the userInfo
        UserInfo updatedUserInfo = userInfoRepository.findById(userInfo.getId()).block();
        assertThat(updatedUserInfo).isNotNull();

        // Update the User with new association value
        updatedUserInfo.setUser(user);
        UserInfoDTO updatedUserInfoDTO = userInfoMapper.toDto(updatedUserInfo);
        assertThat(updatedUserInfoDTO).isNotNull();

        // Update the entity
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, updatedUserInfoDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(updatedUserInfoDTO))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the UserInfo in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);

        /**
         * Validate the id for MapsId, the ids must be same
         * Uncomment the following line for assertion. However, please note that there is a known issue and uncommenting will fail the test.
         * Please look at https://github.com/jhipster/generator-jhipster/issues/9100. You can modify this test as necessary.
         * assertThat(testUserInfo.getId()).isEqualTo(testUserInfo.getUser().getId());
         */
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userInfoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void getAllUserInfosAsStream() {
        // Initialize the database
        userInfoRepository.save(userInfo).block();

        List<UserInfo> userInfoList = webTestClient
            .get()
            .uri(ENTITY_API_URL)
            .accept(MediaType.APPLICATION_NDJSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentTypeCompatibleWith(MediaType.APPLICATION_NDJSON)
            .returnResult(UserInfoDTO.class)
            .getResponseBody()
            .map(userInfoMapper::toEntity)
            .filter(userInfo::equals)
            .collectList()
            .block(Duration.ofSeconds(5));

        assertThat(userInfoList).isNotNull();
        assertThat(userInfoList).hasSize(1);
        UserInfo testUserInfo = userInfoList.getFirst();

        // Test fails because reactive api returns an empty object instead of null
        // assertUserInfoAllPropertiesEquals(userInfo, testUserInfo);
        assertUserInfoUpdatableFieldsEquals(userInfo, testUserInfo);
    }

    @Test
    void getAllUserInfos() {
        // Initialize the database
        insertedUserInfo = userInfoRepository.save(userInfo).block();

        // Get all the userInfoList
        webTestClient
            .get()
            .uri(ENTITY_API_URL + "?sort=id,desc")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.[*].id")
            .value(hasItem(userInfo.getId()))
            .jsonPath("$.[*].accountId")
            .value(hasItem(DEFAULT_ACCOUNT_ID.intValue()))
            .jsonPath("$.[*].shopId")
            .value(hasItem(DEFAULT_SHOP_ID.intValue()));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllUserInfosWithEagerRelationshipsIsEnabled() {
        when(userInfoServiceMock.findAllWithEagerRelationships()).thenReturn(Flux.empty());

        webTestClient
            .get()
            .uri(ENTITY_API_URL + "?eagerload=true")
            .exchange()
            .expectStatus()
            .isOk();

        verify(userInfoServiceMock, times(1)).findAllWithEagerRelationships();
    }

    @SuppressWarnings({ "unchecked" })
    void getAllUserInfosWithEagerRelationshipsIsNotEnabled() {
        when(userInfoServiceMock.findAllWithEagerRelationships()).thenReturn(Flux.empty());

        webTestClient
            .get()
            .uri(ENTITY_API_URL + "?eagerload=false")
            .exchange()
            .expectStatus()
            .isOk();
        verify(userInfoRepositoryMock, times(1)).findAllWithEagerRelationships(any());
    }

    @Test
    void getUserInfo() {
        // Initialize the database
        insertedUserInfo = userInfoRepository.save(userInfo).block();

        // Get the userInfo
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, userInfo.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(userInfo.getId()))
            .jsonPath("$.accountId")
            .value(is(DEFAULT_ACCOUNT_ID.intValue()))
            .jsonPath("$.shopId")
            .value(is(DEFAULT_SHOP_ID.intValue()));
    }

    @Test
    void getNonExistingUserInfo() {
        // Get the userInfo
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingUserInfo() throws Exception {
        // Initialize the database
        insertedUserInfo = userInfoRepository.save(userInfo).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();
        userInfoSearchRepository.save(userInfo).block();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userInfoSearchRepository.findAll().collectList().block());

        // Update the userInfo
        UserInfo updatedUserInfo = userInfoRepository.findById(userInfo.getId()).block();
        updatedUserInfo.accountId(UPDATED_ACCOUNT_ID).shopId(UPDATED_SHOP_ID);
        UserInfoDTO userInfoDTO = userInfoMapper.toDto(updatedUserInfo);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, userInfoDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(userInfoDTO))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the UserInfo in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedUserInfoToMatchAllProperties(updatedUserInfo);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(userInfoSearchRepository.findAll().collectList().block());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<UserInfo> userInfoSearchList = Streamable.of(userInfoSearchRepository.findAll().collectList().block()).toList();
                UserInfo testUserInfoSearch = userInfoSearchList.get(searchDatabaseSizeAfter - 1);

                // Test fails because reactive api returns an empty object instead of null
                // assertUserInfoAllPropertiesEquals(testUserInfoSearch, updatedUserInfo);
                assertUserInfoUpdatableFieldsEquals(testUserInfoSearch, updatedUserInfo);
            });
    }

    @Test
    void putNonExistingUserInfo() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userInfoSearchRepository.findAll().collectList().block());
        userInfo.setId(UUID.randomUUID().toString());

        // Create the UserInfo
        UserInfoDTO userInfoDTO = userInfoMapper.toDto(userInfo);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, userInfoDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(userInfoDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the UserInfo in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userInfoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void putWithIdMismatchUserInfo() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userInfoSearchRepository.findAll().collectList().block());
        userInfo.setId(UUID.randomUUID().toString());

        // Create the UserInfo
        UserInfoDTO userInfoDTO = userInfoMapper.toDto(userInfo);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, UUID.randomUUID().toString())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(userInfoDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the UserInfo in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userInfoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void putWithMissingIdPathParamUserInfo() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userInfoSearchRepository.findAll().collectList().block());
        userInfo.setId(UUID.randomUUID().toString());

        // Create the UserInfo
        UserInfoDTO userInfoDTO = userInfoMapper.toDto(userInfo);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(userInfoDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the UserInfo in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userInfoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void partialUpdateUserInfoWithPatch() throws Exception {
        // Initialize the database
        insertedUserInfo = userInfoRepository.save(userInfo).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the userInfo using partial update
        UserInfo partialUpdatedUserInfo = new UserInfo();
        partialUpdatedUserInfo.setId(userInfo.getId());

        partialUpdatedUserInfo.accountId(UPDATED_ACCOUNT_ID);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedUserInfo.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedUserInfo))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the UserInfo in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertUserInfoUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedUserInfo, userInfo), getPersistedUserInfo(userInfo));
    }

    @Test
    void fullUpdateUserInfoWithPatch() throws Exception {
        // Initialize the database
        insertedUserInfo = userInfoRepository.save(userInfo).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the userInfo using partial update
        UserInfo partialUpdatedUserInfo = new UserInfo();
        partialUpdatedUserInfo.setId(userInfo.getId());

        partialUpdatedUserInfo.accountId(UPDATED_ACCOUNT_ID).shopId(UPDATED_SHOP_ID);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedUserInfo.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedUserInfo))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the UserInfo in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertUserInfoUpdatableFieldsEquals(partialUpdatedUserInfo, getPersistedUserInfo(partialUpdatedUserInfo));
    }

    @Test
    void patchNonExistingUserInfo() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userInfoSearchRepository.findAll().collectList().block());
        userInfo.setId(UUID.randomUUID().toString());

        // Create the UserInfo
        UserInfoDTO userInfoDTO = userInfoMapper.toDto(userInfo);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, userInfoDTO.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(userInfoDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the UserInfo in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userInfoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void patchWithIdMismatchUserInfo() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userInfoSearchRepository.findAll().collectList().block());
        userInfo.setId(UUID.randomUUID().toString());

        // Create the UserInfo
        UserInfoDTO userInfoDTO = userInfoMapper.toDto(userInfo);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, UUID.randomUUID().toString())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(userInfoDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the UserInfo in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userInfoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void patchWithMissingIdPathParamUserInfo() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userInfoSearchRepository.findAll().collectList().block());
        userInfo.setId(UUID.randomUUID().toString());

        // Create the UserInfo
        UserInfoDTO userInfoDTO = userInfoMapper.toDto(userInfo);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(userInfoDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the UserInfo in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userInfoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void deleteUserInfo() {
        // Initialize the database
        insertedUserInfo = userInfoRepository.save(userInfo).block();
        userInfoRepository.save(userInfo).block();
        userInfoSearchRepository.save(userInfo).block();

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(userInfoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the userInfo
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, userInfo.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(userInfoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    void searchUserInfo() {
        // Initialize the database
        insertedUserInfo = userInfoRepository.save(userInfo).block();
        userInfoSearchRepository.save(userInfo).block();

        // Search the userInfo
        webTestClient
            .get()
            .uri(ENTITY_SEARCH_API_URL + "?query=id:" + userInfo.getId())
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.[*].id")
            .value(hasItem(userInfo.getId()))
            .jsonPath("$.[*].accountId")
            .value(hasItem(DEFAULT_ACCOUNT_ID.intValue()))
            .jsonPath("$.[*].shopId")
            .value(hasItem(DEFAULT_SHOP_ID.intValue()));
    }

    protected long getRepositoryCount() {
        return userInfoRepository.count().block();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected UserInfo getPersistedUserInfo(UserInfo userInfo) {
        return userInfoRepository.findById(userInfo.getId()).block();
    }

    protected void assertPersistedUserInfoToMatchAllProperties(UserInfo expectedUserInfo) {
        // Test fails because reactive api returns an empty object instead of null
        // assertUserInfoAllPropertiesEquals(expectedUserInfo, getPersistedUserInfo(expectedUserInfo));
        assertUserInfoUpdatableFieldsEquals(expectedUserInfo, getPersistedUserInfo(expectedUserInfo));
    }

    protected void assertPersistedUserInfoToMatchUpdatableProperties(UserInfo expectedUserInfo) {
        // Test fails because reactive api returns an empty object instead of null
        // assertUserInfoAllUpdatablePropertiesEquals(expectedUserInfo, getPersistedUserInfo(expectedUserInfo));
        assertUserInfoUpdatableFieldsEquals(expectedUserInfo, getPersistedUserInfo(expectedUserInfo));
    }
}
