package com.civictn.platform.constituency.dto;

import com.civictn.platform.constituency.entity.Constituency;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConstituencyDto {

    private Long id;
    private Integer number;
    private String name;
    private String nameTamil;
    private String district;
    private String region;
    private MlaDto currentMla;

    public static ConstituencyDto from(Constituency c) {
        if (c == null) return null;
        return ConstituencyDto.builder()
                .id(c.getId())
                .number(c.getNumber())
                .name(c.getName())
                .nameTamil(c.getNameTamil())
                .district(c.getDistrict())
                .region(c.getRegion())
                .currentMla(MlaDto.from(c.getCurrentMla()))
                .build();
    }
}
