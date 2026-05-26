package com.civictn.platform.constituency.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PincodeLookupResponse {

    private String pincode;
    private Long constituencyId;
    private Integer constituencyNumber;
    private String constituencyName;
    private String district;
}
