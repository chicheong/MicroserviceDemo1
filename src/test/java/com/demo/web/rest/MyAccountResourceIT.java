package com.demo.web.rest;

import static com.demo.domain.MyAccountAsserts.*;
import static com.demo.web.rest.TestUtil.createUpdateProxyForBean;
import static com.demo.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.csrf;

import com.demo.IntegrationTest;
import com.demo.domain.MyAccount;
import com.demo.domain.enumeration.AccountType;
import com.demo.repository.MyAccountRepository;
import com.demo.repository.search.MyAccountSearchRepository;
import com.demo.service.dto.MyAccountDTO;
import com.demo.service.mapper.MyAccountMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.assertj.core.util.IterableUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.util.Streamable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.reactive.server.WebTestClient;
import tools.jackson.databind.ObjectMapper;

/**
 * Integration tests for the {@link MyAccountResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class MyAccountResourceIT {

    private static final BigDecimal DEFAULT_BALANCE = new BigDecimal(1);
    private static final BigDecimal UPDATED_BALANCE = new BigDecimal(2);

    private static final AccountType DEFAULT_TYPE = AccountType.PERSONAL;
    private static final AccountType UPDATED_TYPE = AccountType.COMPANY;

    private static final String ENTITY_API_URL = "/api/my-accounts";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/my-accounts/_search";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    @Autowired
    private ObjectMapper om;

    @Autowired
    private MyAccountRepository myAccountRepository;

    @Autowired
    private MyAccountMapper myAccountMapper;

    @Autowired
    private MyAccountSearchRepository myAccountSearchRepository;

    @Autowired
    private R2dbcEntityTemplate template;

    @Autowired
    private WebTestClient webTestClient;

    private MyAccount myAccount;

    private MyAccount insertedMyAccount;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static MyAccount createEntity() {
        return new MyAccount().balance(DEFAULT_BALANCE).type(DEFAULT_TYPE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static MyAccount createUpdatedEntity() {
        return new MyAccount().balance(UPDATED_BALANCE).type(UPDATED_TYPE);
    }

    public static void deleteEntities(R2dbcEntityTemplate template) {
        try {
            template.delete(MyAccount.class).all().block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
    }

    @BeforeEach
    void setupCsrf() {
        webTestClient = webTestClient.mutateWith(csrf());
    }

    @BeforeEach
    void initTest() {
        myAccount = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedMyAccount != null) {
            myAccountRepository.delete(insertedMyAccount).block();
            myAccountSearchRepository.delete(insertedMyAccount).block();
            insertedMyAccount = null;
        }
        deleteEntities(template);
    }

    @Test
    void createMyAccount() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(myAccountSearchRepository.findAll().collectList().block());
        // Create the MyAccount
        MyAccountDTO myAccountDTO = myAccountMapper.toDto(myAccount);
        var returnedMyAccountDTO = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(myAccountDTO))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(MyAccountDTO.class)
            .returnResult()
            .getResponseBody();

        // Validate the MyAccount in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedMyAccount = myAccountMapper.toEntity(returnedMyAccountDTO);
        assertMyAccountUpdatableFieldsEquals(returnedMyAccount, getPersistedMyAccount(returnedMyAccount));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(myAccountSearchRepository.findAll().collectList().block());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedMyAccount = returnedMyAccount;
    }

    @Test
    void createMyAccountWithExistingId() throws Exception {
        // Create the MyAccount with an existing ID
        myAccount.setId(1L);
        MyAccountDTO myAccountDTO = myAccountMapper.toDto(myAccount);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(myAccountSearchRepository.findAll().collectList().block());

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(myAccountDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the MyAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(myAccountSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void getAllMyAccounts() {
        // Initialize the database
        insertedMyAccount = myAccountRepository.save(myAccount).block();

        // Get all the myAccountList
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
            .value(hasItem(myAccount.getId().intValue()))
            .jsonPath("$.[*].balance")
            .value(hasItem(sameNumber(DEFAULT_BALANCE)))
            .jsonPath("$.[*].type")
            .value(hasItem(DEFAULT_TYPE.toString()));
    }

    @Test
    void getMyAccount() {
        // Initialize the database
        insertedMyAccount = myAccountRepository.save(myAccount).block();

        // Get the myAccount
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, myAccount.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(myAccount.getId().intValue()))
            .jsonPath("$.balance")
            .value(is(sameNumber(DEFAULT_BALANCE)))
            .jsonPath("$.type")
            .value(is(DEFAULT_TYPE.toString()));
    }

    @Test
    void getNonExistingMyAccount() {
        // Get the myAccount
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingMyAccount() throws Exception {
        // Initialize the database
        insertedMyAccount = myAccountRepository.save(myAccount).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();
        myAccountSearchRepository.save(myAccount).block();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(myAccountSearchRepository.findAll().collectList().block());

        // Update the myAccount
        MyAccount updatedMyAccount = myAccountRepository.findById(myAccount.getId()).block();
        updatedMyAccount.balance(UPDATED_BALANCE).type(UPDATED_TYPE);
        MyAccountDTO myAccountDTO = myAccountMapper.toDto(updatedMyAccount);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, myAccountDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(myAccountDTO))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the MyAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedMyAccountToMatchAllProperties(updatedMyAccount);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(myAccountSearchRepository.findAll().collectList().block());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<MyAccount> myAccountSearchList = Streamable.of(myAccountSearchRepository.findAll().collectList().block()).toList();
                MyAccount testMyAccountSearch = myAccountSearchList.get(searchDatabaseSizeAfter - 1);

                // Test fails because reactive api returns an empty object instead of null
                // assertMyAccountAllPropertiesEquals(testMyAccountSearch, updatedMyAccount);
                assertMyAccountUpdatableFieldsEquals(testMyAccountSearch, updatedMyAccount);
            });
    }

    @Test
    void putNonExistingMyAccount() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(myAccountSearchRepository.findAll().collectList().block());
        myAccount.setId(longCount.incrementAndGet());

        // Create the MyAccount
        MyAccountDTO myAccountDTO = myAccountMapper.toDto(myAccount);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, myAccountDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(myAccountDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the MyAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(myAccountSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void putWithIdMismatchMyAccount() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(myAccountSearchRepository.findAll().collectList().block());
        myAccount.setId(longCount.incrementAndGet());

        // Create the MyAccount
        MyAccountDTO myAccountDTO = myAccountMapper.toDto(myAccount);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(myAccountDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the MyAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(myAccountSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void putWithMissingIdPathParamMyAccount() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(myAccountSearchRepository.findAll().collectList().block());
        myAccount.setId(longCount.incrementAndGet());

        // Create the MyAccount
        MyAccountDTO myAccountDTO = myAccountMapper.toDto(myAccount);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(myAccountDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the MyAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(myAccountSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void partialUpdateMyAccountWithPatch() throws Exception {
        // Initialize the database
        insertedMyAccount = myAccountRepository.save(myAccount).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the myAccount using partial update
        MyAccount partialUpdatedMyAccount = new MyAccount();
        partialUpdatedMyAccount.setId(myAccount.getId());

        partialUpdatedMyAccount.type(UPDATED_TYPE);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedMyAccount.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedMyAccount))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the MyAccount in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertMyAccountUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedMyAccount, myAccount),
            getPersistedMyAccount(myAccount)
        );
    }

    @Test
    void fullUpdateMyAccountWithPatch() throws Exception {
        // Initialize the database
        insertedMyAccount = myAccountRepository.save(myAccount).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the myAccount using partial update
        MyAccount partialUpdatedMyAccount = new MyAccount();
        partialUpdatedMyAccount.setId(myAccount.getId());

        partialUpdatedMyAccount.balance(UPDATED_BALANCE).type(UPDATED_TYPE);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedMyAccount.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedMyAccount))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the MyAccount in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertMyAccountUpdatableFieldsEquals(partialUpdatedMyAccount, getPersistedMyAccount(partialUpdatedMyAccount));
    }

    @Test
    void patchNonExistingMyAccount() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(myAccountSearchRepository.findAll().collectList().block());
        myAccount.setId(longCount.incrementAndGet());

        // Create the MyAccount
        MyAccountDTO myAccountDTO = myAccountMapper.toDto(myAccount);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, myAccountDTO.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(myAccountDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the MyAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(myAccountSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void patchWithIdMismatchMyAccount() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(myAccountSearchRepository.findAll().collectList().block());
        myAccount.setId(longCount.incrementAndGet());

        // Create the MyAccount
        MyAccountDTO myAccountDTO = myAccountMapper.toDto(myAccount);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(myAccountDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the MyAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(myAccountSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void patchWithMissingIdPathParamMyAccount() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(myAccountSearchRepository.findAll().collectList().block());
        myAccount.setId(longCount.incrementAndGet());

        // Create the MyAccount
        MyAccountDTO myAccountDTO = myAccountMapper.toDto(myAccount);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(myAccountDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the MyAccount in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(myAccountSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void deleteMyAccount() {
        // Initialize the database
        insertedMyAccount = myAccountRepository.save(myAccount).block();
        myAccountRepository.save(myAccount).block();
        myAccountSearchRepository.save(myAccount).block();

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(myAccountSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the myAccount
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, myAccount.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(myAccountSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    void searchMyAccount() {
        // Initialize the database
        insertedMyAccount = myAccountRepository.save(myAccount).block();
        myAccountSearchRepository.save(myAccount).block();

        // Search the myAccount
        webTestClient
            .get()
            .uri(ENTITY_SEARCH_API_URL + "?query=id:" + myAccount.getId())
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.[*].id")
            .value(hasItem(myAccount.getId().intValue()))
            .jsonPath("$.[*].balance")
            .value(hasItem(sameNumber(DEFAULT_BALANCE)))
            .jsonPath("$.[*].type")
            .value(hasItem(DEFAULT_TYPE.toString()));
    }

    protected long getRepositoryCount() {
        return myAccountRepository.count().block();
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

    protected MyAccount getPersistedMyAccount(MyAccount myAccount) {
        return myAccountRepository.findById(myAccount.getId()).block();
    }

    protected void assertPersistedMyAccountToMatchAllProperties(MyAccount expectedMyAccount) {
        // Test fails because reactive api returns an empty object instead of null
        // assertMyAccountAllPropertiesEquals(expectedMyAccount, getPersistedMyAccount(expectedMyAccount));
        assertMyAccountUpdatableFieldsEquals(expectedMyAccount, getPersistedMyAccount(expectedMyAccount));
    }

    protected void assertPersistedMyAccountToMatchUpdatableProperties(MyAccount expectedMyAccount) {
        // Test fails because reactive api returns an empty object instead of null
        // assertMyAccountAllUpdatablePropertiesEquals(expectedMyAccount, getPersistedMyAccount(expectedMyAccount));
        assertMyAccountUpdatableFieldsEquals(expectedMyAccount, getPersistedMyAccount(expectedMyAccount));
    }
}
