package com.demo.service;

import com.demo.repository.UserInfoRepository;
import com.demo.repository.UserRepository;
import com.demo.repository.search.UserInfoSearchRepository;
import com.demo.service.dto.UserInfoDTO;
import com.demo.service.mapper.UserInfoMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link com.demo.domain.UserInfo}.
 */
@Service
@Transactional
public class UserInfoService {

    private static final Logger LOG = LoggerFactory.getLogger(UserInfoService.class);

    private final UserInfoRepository userInfoRepository;

    private final UserInfoMapper userInfoMapper;

    private final UserInfoSearchRepository userInfoSearchRepository;

    private final UserRepository userRepository;

    public UserInfoService(
        UserInfoRepository userInfoRepository,
        UserInfoMapper userInfoMapper,
        UserInfoSearchRepository userInfoSearchRepository,
        UserRepository userRepository
    ) {
        this.userInfoRepository = userInfoRepository;
        this.userInfoMapper = userInfoMapper;
        this.userInfoSearchRepository = userInfoSearchRepository;
        this.userRepository = userRepository;
    }

    /**
     * Save a userInfo.
     *
     * @param userInfoDTO the entity to save.
     * @return the persisted entity.
     */
    public Mono<UserInfoDTO> save(UserInfoDTO userInfoDTO) {
        LOG.debug("Request to save UserInfo : {}", userInfoDTO);
        return userInfoRepository
            .save(userInfoMapper.toEntity(userInfoDTO))

            .flatMap(userInfoSearchRepository::save)
            .map(userInfoMapper::toDto);
    }

    /**
     * Update a userInfo.
     *
     * @param userInfoDTO the entity to save.
     * @return the persisted entity.
     */
    public Mono<UserInfoDTO> update(UserInfoDTO userInfoDTO) {
        LOG.debug("Request to update UserInfo : {}", userInfoDTO);
        return userInfoRepository
            .save(userInfoMapper.toEntity(userInfoDTO).setIsPersisted())

            .flatMap(userInfoSearchRepository::save)
            .map(userInfoMapper::toDto);
    }

    /**
     * Partially update a userInfo.
     *
     * @param userInfoDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Mono<UserInfoDTO> partialUpdate(UserInfoDTO userInfoDTO) {
        LOG.debug("Request to partially update UserInfo : {}", userInfoDTO);

        return userInfoRepository
            .findById(userInfoDTO.getId())
            .map(existingUserInfo -> {
                userInfoMapper.partialUpdate(existingUserInfo, userInfoDTO);

                return existingUserInfo;
            })
            .flatMap(userInfoRepository::save)
            .flatMap(savedUserInfo -> {
                userInfoSearchRepository.save(savedUserInfo);
                return Mono.just(savedUserInfo);
            })
            .map(userInfoMapper::toDto);
    }

    /**
     * Get all the userInfos.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Flux<UserInfoDTO> findAll() {
        LOG.debug("Request to get all UserInfos");
        return userInfoRepository.findAll().map(userInfoMapper::toDto);
    }

    /**
     * Get all the userInfos with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Flux<UserInfoDTO> findAllWithEagerRelationships() {
        return userInfoRepository.findAllWithEagerRelationships().map(userInfoMapper::toDto);
    }

    /**
     * Returns the number of userInfos available.
     * @return the number of entities in the database.
     *
     */
    public Mono<Long> countAll() {
        return userInfoRepository.count();
    }

    /**
     * Returns the number of userInfos available in search repository.
     *
     */
    public Mono<Long> searchCount() {
        return userInfoSearchRepository.count();
    }

    /**
     * Get one userInfo by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Mono<UserInfoDTO> findOne(String id) {
        LOG.debug("Request to get UserInfo : {}", id);
        return userInfoRepository.findOneWithEagerRelationships(id).map(userInfoMapper::toDto);
    }

    /**
     * Delete the userInfo by id.
     *
     * @param id the id of the entity.
     * @return a Mono to signal the deletion
     */
    public Mono<Void> delete(String id) {
        LOG.debug("Request to delete UserInfo : {}", id);
        return userInfoRepository
            .deleteById(id)

            .then(userInfoSearchRepository.deleteById(id));
    }

    /**
     * Search for the userInfo corresponding to the query.
     *
     * @param query the query of the search.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Flux<UserInfoDTO> search(String query) {
        LOG.debug("Request to search UserInfos for query {}", query);
        try {
            return userInfoSearchRepository
                .search(query)

                .map(userInfoMapper::toDto);
        } catch (RuntimeException e) {
            throw e;
        }
    }
}
