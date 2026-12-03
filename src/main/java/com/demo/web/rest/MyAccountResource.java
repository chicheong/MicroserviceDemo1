package com.demo.web.rest;

import com.demo.repository.MyAccountRepository;
import com.demo.service.MyAccountService;
import com.demo.service.dto.MyAccountDTO;
import com.demo.web.rest.errors.BadRequestAlertException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.ForwardedHeaderUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.reactive.ResponseUtil;

/**
 * REST controller for managing {@link com.demo.domain.MyAccount}.
 */
@RestController
@RequestMapping("/api/my-accounts")
public class MyAccountResource {

    private static final Logger LOG = LoggerFactory.getLogger(MyAccountResource.class);

    private static final String ENTITY_NAME = "microserviceDemo1MyAccount";

    @Value("${jhipster.clientApp.name:microserviceDemo1}")
    private String applicationName;

    private final MyAccountService myAccountService;

    private final MyAccountRepository myAccountRepository;

    public MyAccountResource(MyAccountService myAccountService, MyAccountRepository myAccountRepository) {
        this.myAccountService = myAccountService;
        this.myAccountRepository = myAccountRepository;
    }

    /**
     * {@code POST  /my-accounts} : Create a new myAccount.
     *
     * @param myAccountDTO the myAccountDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new myAccountDTO, or with status {@code 400 (Bad Request)} if the myAccount already has an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public Mono<ResponseEntity<MyAccountDTO>> createMyAccount(@RequestBody MyAccountDTO myAccountDTO) throws URISyntaxException {
        LOG.debug("REST request to save MyAccount : {}", myAccountDTO);
        if (myAccountDTO.getId() != null) {
            throw new BadRequestAlertException("A new myAccount cannot already have an ID", ENTITY_NAME, "idexists");
        }
        return myAccountService.save(myAccountDTO).map(result -> {
            try {
                return ResponseEntity.created(new URI("/api/my-accounts/" + result.getId()))
                    .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
                    .body(result);
            } catch (URISyntaxException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * {@code PUT  /my-accounts/:id} : Updates an existing myAccount.
     *
     * @param id the id of the myAccountDTO to save.
     * @param myAccountDTO the myAccountDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated myAccountDTO,
     * or with status {@code 400 (Bad Request)} if the myAccountDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the myAccountDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public Mono<ResponseEntity<MyAccountDTO>> updateMyAccount(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody MyAccountDTO myAccountDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update MyAccount : {}, {}", id, myAccountDTO);
        if (myAccountDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, myAccountDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return myAccountRepository.existsById(id).flatMap(exists -> {
            if (!exists) {
                return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
            }

            return myAccountService
                .update(myAccountDTO)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)))
                .map(result ->
                    ResponseEntity.ok()
                        .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
                        .body(result)
                );
        });
    }

    /**
     * {@code PATCH  /my-accounts/:id} : Partial updates given fields of an existing myAccount, field will ignore if it is null
     *
     * @param id the id of the myAccountDTO to save.
     * @param myAccountDTO the myAccountDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated myAccountDTO,
     * or with status {@code 400 (Bad Request)} if the myAccountDTO is not valid,
     * or with status {@code 404 (Not Found)} if the myAccountDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the myAccountDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public Mono<ResponseEntity<MyAccountDTO>> partialUpdateMyAccount(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody MyAccountDTO myAccountDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partially update MyAccount : {}, {}", id, myAccountDTO);
        if (myAccountDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, myAccountDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return myAccountRepository.existsById(id).flatMap(exists -> {
            if (!exists) {
                return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
            }

            Mono<MyAccountDTO> result = myAccountService.partialUpdate(myAccountDTO);

            return result.switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND))).map(res ->
                ResponseEntity.ok()
                    .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, res.getId().toString()))
                    .body(res)
            );
        });
    }

    /**
     * {@code GET  /my-accounts} : get all the My Accounts.
     *
     * @param pageable the pagination information.
     * @param request a {@link ServerHttpRequest} request.
     * @param filter the filter of the request.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of My Accounts in body.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<List<MyAccountDTO>>> getAllMyAccounts(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        ServerHttpRequest request,
        @RequestParam(name = "filter", required = false) String filter
    ) {
        if ("userinfo-is-null".equals(filter)) {
            LOG.debug("REST request to get all MyAccounts where userInfo is null");
            return myAccountService.findAllWhereUserInfoIsNull().collectList().map(ResponseEntity::ok);
        }
        LOG.debug("REST request to get a page of MyAccounts");
        return myAccountService
            .countAll()
            .zipWith(myAccountService.findAll(pageable).collectList())
            .map(countWithEntities ->
                ResponseEntity.ok()
                    .headers(
                        PaginationUtil.generatePaginationHttpHeaders(
                            ForwardedHeaderUtils.adaptFromForwardedHeaders(request.getURI(), request.getHeaders()),
                            new PageImpl<>(countWithEntities.getT2(), pageable, countWithEntities.getT1())
                        )
                    )
                    .body(countWithEntities.getT2())
            );
    }

    /**
     * {@code GET  /my-accounts/:id} : get the "id" myAccount.
     *
     * @param id the id of the myAccountDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the myAccountDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public Mono<ResponseEntity<MyAccountDTO>> getMyAccount(@PathVariable("id") Long id) {
        LOG.debug("REST request to get MyAccount : {}", id);
        Mono<MyAccountDTO> myAccountDTO = myAccountService.findOne(id);
        return ResponseUtil.wrapOrNotFound(myAccountDTO);
    }

    /**
     * {@code DELETE  /my-accounts/:id} : delete the "id" myAccount.
     *
     * @param id the id of the myAccountDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteMyAccount(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete MyAccount : {}", id);
        return myAccountService
            .delete(id)

            .then(
                Mono.just(
                    ResponseEntity.noContent()
                        .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
                        .build()
                )
            );
    }

    /**
     * {@code SEARCH  /my-accounts/_search?query=:query} : search for the myAccount corresponding
     * to the query.
     *
     * @param query the query of the myAccount search.
     * @param pageable the pagination information.
     * @param request a {@link ServerHttpRequest} request.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public Mono<ResponseEntity<Flux<MyAccountDTO>>> searchMyAccounts(
        @RequestParam("query") String query,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        ServerHttpRequest request
    ) {
        LOG.debug("REST request to search for a page of MyAccounts for query {}", query);
        return myAccountService
            .searchCount()
            .map(total -> new PageImpl<>(new ArrayList<>(), pageable, total))
            .map(page ->
                PaginationUtil.generatePaginationHttpHeaders(
                    ForwardedHeaderUtils.adaptFromForwardedHeaders(request.getURI(), request.getHeaders()),
                    page
                )
            )
            .map(headers -> ResponseEntity.ok().headers(headers).body(myAccountService.search(query, pageable)));
    }
}
