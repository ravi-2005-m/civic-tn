package com.civictn.platform.admin.dto;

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
public class UserAdminDto {

    private Long id;
    private String email;
    private String name;
    private String phone;
    private Role role;
    private Long constituencyId;
    private String constituencyName;
    private Boolean emailVerified;
    private String avatarUrl;
    private Instant createdAt;

    public static UserAdminDto from(User u) {
        return UserAdminDto.builder()
                .id(u.getId())
                .email(u.getEmail())
                .name(u.getName())
                .phone(u.getPhone())
                .role(u.getRole())
                .constituencyId(u.getConstituency() != null ? u.getConstituency().getId() : null)
                .constituencyName(u.getConstituency() != null ? u.getConstituency().getName() : null)
                .emailVerified(u.getEmailVerified())
                .avatarUrl(u.getAvatarUrl())
                .createdAt(u.getCreatedAt())
                .build();
    }
}
