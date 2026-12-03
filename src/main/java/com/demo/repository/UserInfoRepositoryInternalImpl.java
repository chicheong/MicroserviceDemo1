package com.demo.repository;

import com.demo.domain.MyAccount;
import com.demo.domain.User;
import com.demo.domain.UserInfo;
import java.util.List;
import java.util.Map;
import org.springframework.data.r2dbc.convert.R2dbcConverter;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.r2dbc.dialect.R2dbcDialect;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC custom repository implementation for the UserInfo entity.
 */
@SuppressWarnings("unused")
class UserInfoRepositoryInternalImpl extends AbstractR2dbcRepository<UserInfo, String> implements UserInfoRepositoryInternal {

    private static final String SELECT_WITH_RELATIONS_SQL =
        "SELECT e.* FROM user_info e" + " LEFT JOIN jhi_user e_user ON e.id = e_user.id";

    // The clients sort by the related entity display field, with the entity id as secondary sort.
    private static final Map<String, String> SORT_COLUMNS = Map.ofEntries(
        Map.entry("id", "e.id"),
        Map.entry("user.id", "e_user.id"),
        Map.entry("user.login", "e_user.login"),
        Map.entry("defaultAccount.id", "e.default_account_id")
    );

    public UserInfoRepositoryInternalImpl(R2dbcEntityTemplate template, R2dbcConverter converter, R2dbcDialect dialect) {
        super(UserInfo.class, template, converter, dialect);
    }

    @Override
    protected String selectWithRelationsSql() {
        return SELECT_WITH_RELATIONS_SQL;
    }

    @Override
    protected Map<String, String> sortColumns() {
        return SORT_COLUMNS;
    }

    @Override
    protected Mono<List<UserInfo>> populateRelationships(List<UserInfo> entities) {
        reference(entities, UserInfo::getDefaultAccountId, MyAccount::new, MyAccount::setId, UserInfo::setDefaultAccount);
        return Mono.just(entities).flatMap(populated -> populate(populated, UserInfo::getId, User.class, User::getId, UserInfo::setUser));
    }

    @Override
    public <S extends UserInfo> Mono<S> save(S entity) {
        if (entity.getId() == null && entity.getUser() != null) {
            entity.setId(entity.getUser().getId());
            return template.insert(entity);
        }
        return super.save(entity);
    }
}
