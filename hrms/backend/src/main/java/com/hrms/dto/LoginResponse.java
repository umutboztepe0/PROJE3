package com.hrms.dto;

public record LoginResponse(String token, UserInfoResponse user) {
}
