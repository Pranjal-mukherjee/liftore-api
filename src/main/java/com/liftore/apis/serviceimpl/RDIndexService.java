package com.liftore.apis.serviceimpl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.hibernate.CacheMode;
import org.hibernate.search.mapper.orm.Search;
import org.hibernate.search.mapper.orm.session.SearchSession;
import org.springframework.stereotype.Service;

@Service
public class RDIndexService {
    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public void reindexDatabase() {
        SearchSession searchSession = Search.session(entityManager);
        try {


            searchSession.massIndexer()
                    .threadsToLoadObjects(Runtime.getRuntime().availableProcessors())
                    .batchSizeToLoadObjects(2500)
                    .cacheMode(CacheMode.IGNORE)
                    .idFetchSize(600)
                    .transactionTimeout(720)
                    .startAndWait();
            System.out.println("Elasticsearch reindexing completed.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Failed to complete reindexing", e);
        }
    }

}
