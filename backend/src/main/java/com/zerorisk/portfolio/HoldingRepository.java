package com.zerorisk.portfolio;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HoldingRepository extends JpaRepository<Holding, Long> {

    /** All stocks one user owns. Spring writes the SQL for us from the method name. */
    List<Holding> findByUserId(Long userId);
}
