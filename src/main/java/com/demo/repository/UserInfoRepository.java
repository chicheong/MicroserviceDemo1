package com.demo.repository;

import com.demo.domain.UserInfo;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC repository for the UserInfo entity.
 */
@SuppressWarnings("unused")
@Repository
public interface UserInfoRepository extends ReactiveCrudRepository<UserInfo, String>, UserInfoRepositoryInternal {
    @Override
    Mono<UserInfo> findOneWithEagerRelationships(String id);

    @Override
    Flux<UserInfo> findAllWithEagerRelationships();

    @Override
    Flux<UserInfo> findAllWithEagerRelationships(Pageable page);

    @Query("SELECT * FROM user_info entity WHERE entity.id = :id")
    Flux<UserInfo> findByUser(String id);

    @Query("SELECT * FROM user_info entity WHERE entity.id IS NULL")
    Flux<UserInfo> findAllWhereUserIsNull();

    @Query("SELECT * FROM user_info entity WHERE entity.default_account_id = :id")
    Flux<UserInfo> findByDefaultAccount(String id);

    @Query("SELECT * FROM user_info entity WHERE entity.default_account_id IS NULL")
    Flux<UserInfo> findAllWhereDefaultAccountIsNull();

    @Override
    <S extends UserInfo> Mono<S> save(S entity);

    @Override
    Flux<UserInfo> findAll();

    @Override
    Mono<UserInfo> findById(String id);

    @Override
    Mono<Void> deleteById(String id);
}

interface UserInfoRepositoryInternal {
    <S extends UserInfo> Mono<S> save(S entity);

    Flux<UserInfo> findAllBy(Pageable pageable);

    Flux<UserInfo> findAll();

    Mono<UserInfo> findById(String id);

    Mono<UserInfo> findOneWithEagerRelationships(String id);

    Flux<UserInfo> findAllWithEagerRelationships();

    Flux<UserInfo> findAllWithEagerRelationships(Pageable page);
}
