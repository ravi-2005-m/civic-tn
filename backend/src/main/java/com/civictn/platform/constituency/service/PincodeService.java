package com.civictn.platform.constituency.service;

import com.civictn.platform.constituency.entity.Constituency;

import java.util.Optional;

public interface PincodeService {
    Optional<Constituency> resolveConstituencyByPincode(String pincode);
}
