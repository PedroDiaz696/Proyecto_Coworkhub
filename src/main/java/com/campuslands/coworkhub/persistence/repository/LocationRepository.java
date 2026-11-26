package com.campuslands.coworkhub.persistence.repository;

import com.campuslands.coworkhub.persistence.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;

//JpaRepository ya trae guardar, buscar, listar y borrar
public interface LocationRepository extends JpaRepository<Location, Long> {
}
