package com.example.auth.domain.vo;

import java.time.LocalDateTime;
import java.util.Set;

import com.example.auth.domain.enums.UserStatus;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class UserView {
    Long id;
    String username;
    String email;
    UserStatus status;
    Set<String> roles;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
