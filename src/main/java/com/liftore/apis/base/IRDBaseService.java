package com.liftore.apis.base;

import java.util.List;
import java.util.Optional;

public interface IRDBaseService<T,ID> {
    List<T> findAll();
    Optional<T> findById(ID id);
    T save(T entity);
    void deleteById(ID id);
}