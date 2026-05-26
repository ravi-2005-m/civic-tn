package com.civictn.platform.constituency.repository;

import com.civictn.platform.constituency.entity.Pincode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PincodeRepository extends JpaRepository<Pincode, String> {

    Optional<Pincode> findByPincode(String pincode);

    List<Pincode> findByConstituency_Id(Long constituencyId);
}
