package com.example.auth.domain.service;

import java.util.Optional;

import com.example.auth.domain.dto.UserRegistrationRequest;
import com.example.auth.domain.vo.UserView;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

public interface UserService {

    UserView registerUser(@Valid UserRegistrationRequest request);

    Optional<UserView> findByUsername(@NotBlank String username);

    Optional<UserView> findByEmail(@NotBlank String email);

    boolean isUserActive(@NotBlank String username);

    boolean isUserLocked(@NotBlank String username);
}
