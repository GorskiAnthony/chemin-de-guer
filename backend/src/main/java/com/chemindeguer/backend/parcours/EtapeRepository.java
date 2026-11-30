package com.chemindeguer.backend.parcours;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EtapeRepository extends JpaRepository<EtapeParcours, Long> {
    List<EtapeParcours> findAllByOrderByPositionAsc();
}
