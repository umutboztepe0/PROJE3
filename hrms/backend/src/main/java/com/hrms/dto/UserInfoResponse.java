package com.hrms.dto;

import com.hrms.entity.Role;
import com.hrms.entity.UserAccount;

public record UserInfoResponse(String username, Role role, Long employeeId, String fullName) {

    public static UserInfoResponse of(UserAccount u) {
        return new UserInfoResponse(
                u.getUsername(),
                u.getRole(),
                u.getEmployee() != null ? u.getEmployee().getId() : null,
                u.getEmployee() != null ? u.getEmployee().getFullName() : u.getUsername());
    }
}
