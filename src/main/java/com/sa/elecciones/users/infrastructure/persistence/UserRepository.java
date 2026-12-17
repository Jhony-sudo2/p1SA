package com.sa.elecciones.users.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    java.util.Optional<UserEntity> findByCui(String cui);
    java.util.Optional<UserEntity> findByEmail(String email);
    boolean existsByCui(String cui);
    boolean existsByEmail(String email);
}
