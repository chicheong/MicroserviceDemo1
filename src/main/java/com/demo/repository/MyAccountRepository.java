package com.demo.repository;

import com.demo.domain.MyAccount;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

/**
 * Spring Data R2DBC repository for the MyAccount entity.
 */
@SuppressWarnings("unused")
@Repository
public interface MyAccountRepository extends R2dbcRepository<MyAccount, Long> {
    Flux<MyAccount> findAllBy(Pageable pageable);

    @Query("SELECT * FROM my_account entity WHERE entity.id not in (select user_info_id from user_info)")
    Flux<MyAccount> findAllWhereUserInfoIsNull();
}
