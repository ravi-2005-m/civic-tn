package com.civictn.platform.constituency.repository;

import com.civictn.platform.constituency.entity.Constituency;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConstituencyRepository extends JpaRepository<Constituency, Long> {

    Optional<Constituency> findByNumber(Integer number);

    @Override
    Page<Constituency> findAll(Pageable pageable);

    List<Constituency> findAllByOrderByNumberAsc();

    Page<Constituency> findByDistrictIgnoreCase(String district, Pageable pageable);

    /**
     * Tolerant district match — returns the first constituency whose district name CONTAINS
     * the given string (case-insensitive). Used by the pincode→constituency fallback to
     * absorb spelling variations like Kancheepuram / Kanchipuram, Thoothukudi / Tuticorin.
     */
    Optional<Constituency> findFirstByDistrictContainingIgnoreCaseOrderByNumberAsc(String district);

    boolean existsByNumber(Integer number);
}
