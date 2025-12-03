package com.example.auth.domain.service.impl;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.auth.domain.dto.UserRegistrationRequest;
import com.example.auth.domain.entity.UserEntity;
import com.example.auth.domain.enums.UserStatus;
import com.example.auth.domain.mapper.UserMapper;
import com.example.auth.domain.service.UserService;
import com.example.auth.domain.vo.UserView;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;

@Service
@Validated
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserView registerUser(@Valid UserRegistrationRequest request) {
        String normalizedUsername = request.getUsername().trim();
        String normalizedEmail = normalizeEmail(request.getEmail());
        validateUniqueness(normalizedUsername, normalizedEmail);

        LocalDateTime now = LocalDateTime.now();
        Set<String> sanitizedRoles = cleanRoles(request.getRoles());
        if (sanitizedRoles.isEmpty()) {
            throw new IllegalArgumentException("At least one valid role is required.");
        }

        UserEntity entity = new UserEntity();
        entity.setUsername(normalizedUsername);
        entity.setEmail(normalizedEmail);
        entity.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        entity.setStatus(UserStatus.ACTIVE);
        entity.setRoles(String.join(",", sanitizedRoles));
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        userMapper.insert(entity);
        return toView(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserView> findByUsername(@NotBlank String username) {
        LambdaQueryWrapper<UserEntity> wrapper = Wrappers.lambdaQuery(UserEntity.class)
                .eq(UserEntity::getUsername, username.trim());
        return Optional.ofNullable(userMapper.selectOne(wrapper)).map(this::toView);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserView> findByEmail(@NotBlank String email) {
        LambdaQueryWrapper<UserEntity> wrapper = Wrappers.lambdaQuery(UserEntity.class)
                .eq(UserEntity::getEmail, normalizeEmail(email));
        return Optional.ofNullable(userMapper.selectOne(wrapper)).map(this::toView);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isUserActive(@NotBlank String username) {
        return findByUsername(username)
                .map(view -> view.getStatus() == UserStatus.ACTIVE)
                .orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isUserLocked(@NotBlank String username) {
        return findByUsername(username)
                .map(view -> view.getStatus() == UserStatus.LOCKED)
                .orElse(false);
    }

    private void validateUniqueness(String username, String email) {
        boolean usernameExists = userMapper.selectCount(
                Wrappers.lambdaQuery(UserEntity.class).eq(UserEntity::getUsername, username)) > 0;
        if (usernameExists) {
            throw new IllegalArgumentException("Username already exists: " + username);
        }

        boolean emailExists = userMapper.selectCount(
                Wrappers.lambdaQuery(UserEntity.class).eq(UserEntity::getEmail, email)) > 0;
        if (emailExists) {
            throw new IllegalArgumentException("Email already exists: " + email);
        }
    }

    private Set<String> cleanRoles(Set<String> roles) {
        if (roles == null || roles.isEmpty()) {
            return Collections.emptySet();
        }
        LinkedHashSet<String> cleaned = roles.stream()
                .filter(StringUtils::hasText)
                .map(role -> role.trim().toUpperCase())
                .collect(Collectors.toCollection(LinkedHashSet::new));
        return cleaned.isEmpty() ? Collections.emptySet() : cleaned;
    }

    private Set<String> parseRoles(String roles) {
        if (!StringUtils.hasText(roles)) {
            return Collections.emptySet();
        }
        return Arrays.stream(roles.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .collect(Collectors.toUnmodifiableSet());
    }

    private UserView toView(UserEntity entity) {
        return UserView.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .email(entity.getEmail())
                .status(entity.getStatus())
                .roles(parseRoles(entity.getRoles()))
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}
