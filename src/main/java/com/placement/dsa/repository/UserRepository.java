package com.placement.dsa.repository;

import com.placement.dsa.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByUsernameIgnoreCase(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findByEmailIgnoreCase(String email);
    Boolean existsByUsername(String username);
    Boolean existsByUsernameIgnoreCase(String username);
    Boolean existsByEmail(String email);
    Boolean existsByEmailIgnoreCase(String email);

    @Query("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.roles " +
           "WHERE LOWER(u.username) = LOWER(:identifier) OR LOWER(u.email) = LOWER(:identifier)")
    List<User> findByUsernameOrEmailWithRoles(@Param("identifier") String identifier);

    @EntityGraph(attributePaths = {"roles"})
    @Query("SELECT DISTINCT u FROM User u ORDER BY u.id DESC")
    List<User> findAllWithRolesOrderByIdDesc();

    List<User> findTop5ByOrderByIdDesc();

    @Query("SELECT COUNT(DISTINCT u) FROM User u JOIN u.roles r " +
           "WHERE u.enabled = true AND UPPER(r.name) = 'ROLE_ADMIN'")
    long countActiveAdmins();
}
