package com.civictn.platform.constituency.dto;

import com.civictn.platform.constituency.entity.Mla;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MlaDto {

    private Long id;
    private String name;
    private String nameTamil;
    private String party;
    private Long constituencyId;
    private Integer constituencyNumber;
    private LocalDate termStart;
    private String photoUrl;

    public static MlaDto from(Mla mla) {
        if (mla == null) return null;
        Long cId = null;
        Integer cNumber = null;
        if (mla.getConstituency() != null) {
            cId = mla.getConstituency().getId();
            cNumber = mla.getConstituency().getNumber();
        }
        return MlaDto.builder()
                .id(mla.getId())
                .name(mla.getName())
                .nameTamil(mla.getNameTamil())
                .party(mla.getParty())
                .constituencyId(cId)
                .constituencyNumber(cNumber)
                .termStart(mla.getTermStart())
                .photoUrl(mla.getPhotoUrl())
                .build();
    }
}
