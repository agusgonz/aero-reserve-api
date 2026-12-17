package io.github.agusgonz.aeroreserve.services;

import io.github.agusgonz.aeroreserve.entities.Base;
import io.github.agusgonz.aeroreserve.exception.ResourceNotFoundException;
import io.github.agusgonz.aeroreserve.repositories.BaseRepository;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.List;

public abstract class BaseServiceImpl<E extends Base, ID extends Serializable> implements BaseService<E, ID> {

    protected final BaseRepository<E, ID> baseRepository;

    protected BaseServiceImpl(BaseRepository<E, ID> baseRepository) {
        this.baseRepository = baseRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<E> findAll() {
        return baseRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public E findById(ID id) {
        return baseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource", id));
    }

    @Override
    @Transactional
    public E save(E entity) {
        return baseRepository.save(entity);
    }

    @Override
    @Transactional
    public E update(ID id, E entity) {
        if (!baseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Resource", id);
        }
        return baseRepository.save(entity);
    }

    @Override
    @Transactional
    public void delete(ID id) {
        if (!baseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Resource", id);
        }
        baseRepository.deleteById(id);
    }
}
