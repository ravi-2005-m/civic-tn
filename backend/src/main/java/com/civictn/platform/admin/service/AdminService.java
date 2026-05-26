package com.civictn.platform.admin.service;

import com.civictn.platform.admin.dto.UserAdminDto;
import com.civictn.platform.auth.entity.Role;
import com.civictn.platform.auth.entity.User;
import com.civictn.platform.auth.repository.UserRepository;
import com.civictn.platform.common.dto.PageDto;
import com.civictn.platform.common.exception.ApiException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public PageDto<UserAdminDto> listUsers(Pageable pageable) {
        return PageDto.from(userRepository.findAll(pageable), UserAdminDto::from);
    }

    @Transactional
    public UserAdminDto updateUserRole(Long userId, Role newRole) {
        if (newRole == null) {
            throw ApiException.badRequest("Role must not be null");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("User not found: " + userId));

        Role previous = user.getRole();
        user.setRole(newRole);
        User saved = userRepository.save(user);
        log.info("Admin: user {} role changed {} -> {}", userId, previous, newRole);
        return UserAdminDto.from(saved);
    }
}
