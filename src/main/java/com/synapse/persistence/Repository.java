package com.synapse.persistence;

public interface Repository<T> {
    void save(T entity);
}