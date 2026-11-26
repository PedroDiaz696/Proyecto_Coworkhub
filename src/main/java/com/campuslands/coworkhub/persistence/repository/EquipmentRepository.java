package com.campuslands.coworkhub.persistence.repository;

import com.campuslands.coworkhub.persistence.entity.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    //consulta derivada: Spring arma el SQL a partir del nombre del metodo
    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
