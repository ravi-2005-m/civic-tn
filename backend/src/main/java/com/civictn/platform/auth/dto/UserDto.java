package com.civictn.platform.auth.dto;

import com.civictn.platform.auth.entity.Role;
import com.civictn.platform.auth.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private Long id;
    private String email;
    private String name;
    private Role role;
    private Long constituencyId;
    private String constituencyName;
    private Boolean emailVerified;
    private String avatarUrl;

    public static UserDto from(User u) {
        return UserDto.builder()
                .id(u.getId())
                .email(u.getEmail())
                .name(u.getName())
                .role(u.getRole())
                .constituencyId(u.getConstituency() == null ? null : u.getConstituency().getId())
                .constituencyName(u.getConstituency() == null ? null : u.getConstituency().getName())
                .emailVerified(u.getEmailVerified())
                .avatarUrl(u.getAvatarUrl())
                .build();
    }
}
