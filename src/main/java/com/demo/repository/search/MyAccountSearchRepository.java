package com.demo.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.demo.domain.MyAccount;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.ReactiveElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ReactiveElasticsearchRepository;
import reactor.core.publisher.Flux;

/**
 * Spring Data Elasticsearch repository for the {@link MyAccount} entity.
 */
public interface MyAccountSearchRepository extends ReactiveElasticsearchRepository<MyAccount, Long>, MyAccountSearchRepositoryInternal {}

interface MyAccountSearchRepositoryInternal {
    Flux<MyAccount> search(String query, Pageable pageable);

    Flux<MyAccount> search(Query query);
}

class MyAccountSearchRepositoryInternalImpl implements MyAccountSearchRepositoryInternal {

    private final ReactiveElasticsearchTemplate reactiveElasticsearchTemplate;

    MyAccountSearchRepositoryInternalImpl(ReactiveElasticsearchTemplate reactiveElasticsearchTemplate) {
        this.reactiveElasticsearchTemplate = reactiveElasticsearchTemplate;
    }

    @Override
    public Flux<MyAccount> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        nativeQuery.setPageable(pageable);
        return search(nativeQuery);
    }

    @Override
    public Flux<MyAccount> search(Query query) {
        return reactiveElasticsearchTemplate.search(query, MyAccount.class).map(SearchHit::getContent);
    }
}
