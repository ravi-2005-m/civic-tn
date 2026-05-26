package com.civictn.platform.auth.repository;

import com.civictn.platform.auth.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    Page<User> findAll(Pageable pageable);

    /**
     * Loads a User with its constituency join-fetched. Used by JwtAuthFilter so the User
     * injected as @AuthenticationPrincipal stays usable after the request leaves the
     * Hibernate session (open-in-view is intentionally off).
     */
    @Query("select u from User u left join fetch u.constituency where u.id = :id")
    Optional<User> findByIdWithConstituency(@Param("id") Long id);
}
