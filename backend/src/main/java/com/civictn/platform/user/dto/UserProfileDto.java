package com.civictn.platform.user.dto;

import com.civictn.platform.auth.entity.Role;
import com.civictn.platform.auth.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserProfileDto {

    private Long id;
    private String email;
    private String name;
    private String phone;
    private Role role;
    private Long constituencyId;
    private String constituencyName;
    private Integer constituencyNumber;
    private Boolean emailVerified;
    private String avatarUrl;
    private Instant createdAt;

    public static UserProfileDto from(User u) {
        return UserProfileDto.builder()
                .id(u.getId())
                .email(u.getEmail())
                .name(u.getName())
                .phone(u.getPhone())
                .role(u.getRole())
                .constituencyId(u.getConstituency() != null ? u.getConstituency().getId() : null)
                .constituencyName(u.getConstituency() != null ? u.getConstituency().getName() : null)
                .constituencyNumber(u.getConstituency() != null ? u.getConstituency().getNumber() : null)
                .emailVerified(u.getEmailVerified())
                .avatarUrl(u.getAvatarUrl())
                .createdAt(u.getCreatedAt())
                .build();
    }
}
