package com.petadoption.security.repository;

import com.petadoption.contracts.enums.Role;
import com.petadoption.security.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    Boolean existsByUsername(String username);

    Boolean existsByEmail(String email);

    List<User> findByRole(Role role);

    Optional<User> findByAdopterId(Long adopterId);

    Optional<User> findByVolunteerId(Long volunteerId);

    Optional<User> findByVetId(Long vetId);

    List<User> findByEnabledTrue();

    List<User> findByEnabledFalse();
}