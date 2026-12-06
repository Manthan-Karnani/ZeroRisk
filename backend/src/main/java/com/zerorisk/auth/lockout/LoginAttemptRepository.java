package com.zerorisk.auth.lockout;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, String> {

    /**
     * Reads the row with SELECT ... FOR UPDATE, so two wrong passwords sent at the same
     * moment are counted one after the other instead of both reading the same count.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from LoginAttempt a where a.username = :username")
    Optional<LoginAttempt> findForUpdate(@Param("username") String username);
}
