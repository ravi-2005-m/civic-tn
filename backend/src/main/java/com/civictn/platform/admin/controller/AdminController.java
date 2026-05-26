package com.civictn.platform.admin.controller;

import com.civictn.platform.admin.dto.UpdateRoleRequest;
import com.civictn.platform.admin.dto.UserAdminDto;
import com.civictn.platform.admin.service.AdminService;
import com.civictn.platform.common.dto.ApiResponse;
import com.civictn.platform.common.dto.PageDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<PageDto<UserAdminDto>>> listUsers(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(adminService.listUsers(pageable)));
    }

    @PatchMapping("/users/{id}/role")
    public ResponseEntity<ApiResponse<UserAdminDto>> updateUserRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRoleRequest body
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "User role updated",
                adminService.updateUserRole(id, body.getRole())
        ));
    }
}
