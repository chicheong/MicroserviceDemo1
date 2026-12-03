package com.demo.service;

import com.demo.repository.MyAccountRepository;
import com.demo.repository.search.MyAccountSearchRepository;
import com.demo.service.dto.MyAccountDTO;
import com.demo.service.mapper.MyAccountMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link com.demo.domain.MyAccount}.
 */
@Service
@Transactional
public class MyAccountService {

    private static final Logger LOG = LoggerFactory.getLogger(MyAccountService.class);

    private final MyAccountRepository myAccountRepository;

    private final MyAccountMapper myAccountMapper;

    private final MyAccountSearchRepository myAccountSearchRepository;

    public MyAccountService(
        MyAccountRepository myAccountRepository,
        MyAccountMapper myAccountMapper,
        MyAccountSearchRepository myAccountSearchRepository
    ) {
        this.myAccountRepository = myAccountRepository;
        this.myAccountMapper = myAccountMapper;
        this.myAccountSearchRepository = myAccountSearchRepository;
    }

    /**
     * Save a myAccount.
     *
     * @param myAccountDTO the entity to save.
     * @return the persisted entity.
     */
    public Mono<MyAccountDTO> save(MyAccountDTO myAccountDTO) {
        LOG.debug("Request to save MyAccount : {}", myAccountDTO);
        return myAccountRepository
            .save(myAccountMapper.toEntity(myAccountDTO))

            .flatMap(myAccountSearchRepository::save)
            .map(myAccountMapper::toDto);
    }

    /**
     * Update a myAccount.
     *
     * @param myAccountDTO the entity to save.
     * @return the persisted entity.
     */
    public Mono<MyAccountDTO> update(MyAccountDTO myAccountDTO) {
        LOG.debug("Request to update MyAccount : {}", myAccountDTO);
        return myAccountRepository
            .save(myAccountMapper.toEntity(myAccountDTO))

            .flatMap(myAccountSearchRepository::save)
            .map(myAccountMapper::toDto);
    }

    /**
     * Partially update a myAccount.
     *
     * @param myAccountDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Mono<MyAccountDTO> partialUpdate(MyAccountDTO myAccountDTO) {
        LOG.debug("Request to partially update MyAccount : {}", myAccountDTO);

        return myAccountRepository
            .findById(myAccountDTO.getId())
            .map(existingMyAccount -> {
                myAccountMapper.partialUpdate(existingMyAccount, myAccountDTO);

                return existingMyAccount;
            })
            .flatMap(myAccountRepository::save)
            .flatMap(savedMyAccount -> {
                myAccountSearchRepository.save(savedMyAccount);
                return Mono.just(savedMyAccount);
            })
            .map(myAccountMapper::toDto);
    }

    /**
     * Get all the myAccounts.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Flux<MyAccountDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all MyAccounts");
        return myAccountRepository.findAllBy(pageable).map(myAccountMapper::toDto);
    }

    /**
     *  Get all the myAccounts where UserInfo is {@code null}.
     *  @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Flux<MyAccountDTO> findAllWhereUserInfoIsNull() {
        LOG.debug("Request to get all myAccounts where UserInfo is null");
        return myAccountRepository.findAllWhereUserInfoIsNull().map(myAccountMapper::toDto);
    }

    /**
     * Returns the number of myAccounts available.
     * @return the number of entities in the database.
     *
     */
    public Mono<Long> countAll() {
        return myAccountRepository.count();
    }

    /**
     * Returns the number of myAccounts available in search repository.
     *
     */
    public Mono<Long> searchCount() {
        return myAccountSearchRepository.count();
    }

    /**
     * Get one myAccount by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Mono<MyAccountDTO> findOne(Long id) {
        LOG.debug("Request to get MyAccount : {}", id);
        return myAccountRepository.findById(id).map(myAccountMapper::toDto);
    }

    /**
     * Delete the myAccount by id.
     *
     * @param id the id of the entity.
     * @return a Mono to signal the deletion
     */
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete MyAccount : {}", id);
        return myAccountRepository
            .deleteById(id)

            .then(myAccountSearchRepository.deleteById(id));
    }

    /**
     * Search for the myAccount corresponding to the query.
     *
     * @param query the query of the search.
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Flux<MyAccountDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of MyAccounts for query {}", query);
        return myAccountSearchRepository.search(query, pageable).map(myAccountMapper::toDto);
    }
}
