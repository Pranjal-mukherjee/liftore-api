package com.liftore.apis.repository;

import com.liftore.apis.entity.RDAdmin;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RDAdminRepository extends JpaRepository<RDAdmin, Long> {
    Optional<RDAdmin> findByEmail(String email);

    Optional<RDAdmin> findByEmailAndPassword(String email, String encode);
}