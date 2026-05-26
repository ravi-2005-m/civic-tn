package com.civictn.platform.constituency.repository;

import com.civictn.platform.constituency.entity.Mla;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MlaRepository extends JpaRepository<Mla, Long> {

    Optional<Mla> findByConstituency_Id(Long constituencyId);

    Optional<Mla> findByConstituency_Number(Integer constituencyNumber);
}
