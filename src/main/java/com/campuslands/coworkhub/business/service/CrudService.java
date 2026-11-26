package com.campuslands.coworkhub.business.service;

import java.util.List;

//contrato comun de los catalogos. Q es el DTO de entrada y R el de salida
public interface CrudService<Q, R> {
    List<R> findAll();

    R findById(Long id);

    R create(Q request);

    R update(Long id, Q request);

    void delete(Long id);
}
