package io.github.agusgonz.aeroreserve.services;

import io.github.agusgonz.aeroreserve.entities.Base;

import java.io.Serializable;
import java.util.List;

public interface BaseService<E extends Base, ID extends Serializable> {
    List<E> findAll();
    E findById(ID id);
    E save(E entity);
    E update(ID id, E entity);
    void delete(ID id);
}
