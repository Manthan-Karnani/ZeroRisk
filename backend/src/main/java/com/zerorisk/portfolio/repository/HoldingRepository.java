package com.zerorisk.portfolio.repository;

import com.zerorisk.portfolio.entity.Holding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HoldingRepository extends JpaRepository<Holding, Long> {

    /** All stocks one user owns. Spring writes the SQL for us from the method name. */
    List<Holding> findByUserId(Long userId);

    /** One stock of one user, empty when the user does not own it. */
    Optional<Holding> findByUserIdAndSymbol(Long userId, String symbol);
}
