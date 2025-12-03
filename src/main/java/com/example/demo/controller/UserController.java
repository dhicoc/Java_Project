package com.example.demo.controller;

import com.example.demo.dto.ApiResponse;
import com.example.demo.dto.UserRequest;
import com.example.demo.dto.UserResponse;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.ValidationException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/demo/users")
@Tag(name = "User Management", description = "APIs for managing users")
@Validated
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    private final AtomicLong counter = new AtomicLong();
    private final List<UserResponse> users = new ArrayList<>();

    @GetMapping
    @Operation(summary = "Get all users", description = "Retrieve a list of all users")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successfully retrieved users"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        logger.info("Fetching all users");
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID", description = "Retrieve a user by their ID")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successfully retrieved user"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid ID format")
    })
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(
            @Parameter(description = "User ID", required = true, example = "1")
            @PathVariable @Min(value = 1, message = "ID must be positive") Long id) {
        logger.info("Fetching user with ID: {}", id);
        
        UserResponse user = users.stream()
                .filter(u -> u.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new BusinessException("User not found with ID: " + id));
        
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    @PostMapping
    @Operation(summary = "Create a new user", description = "Create a new user with the provided details")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "User created successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "Validation error")
    })
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "User to create",
                required = true,
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = UserRequest.class),
                    examples = @ExampleObject(
                        value = "{\"name\":\"John Doe\",\"email\":\"john@example.com\",\"password\":\"password123\"}"
                    )
                )
            )
            @Valid @RequestBody UserRequest userRequest) {
        logger.info("Creating new user with email: {}", userRequest.getEmail());
        
        // Check if email already exists
        boolean emailExists = users.stream()
                .anyMatch(u -> u.getEmail().equals(userRequest.getEmail()));
        
        if (emailExists) {
            throw new BusinessException("Email already exists: " + userRequest.getEmail());
        }
        
        UserResponse newUser = new UserResponse(
                counter.incrementAndGet(),
                userRequest.getName(),
                userRequest.getEmail(),
                LocalDateTime.now()
        );
        
        users.add(newUser);
        logger.info("User created successfully with ID: {}", newUser.getId());
        
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(newUser));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user", description = "Update an existing user's details")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @Parameter(description = "User ID", required = true)
            @PathVariable @Min(value = 1, message = "ID must be positive") Long id,
            @Valid @RequestBody UserRequest userRequest) {
        logger.info("Updating user with ID: {}", id);
        
        UserResponse existingUser = users.stream()
                .filter(u -> u.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new BusinessException("User not found with ID: " + id));
        
        // Check if email already exists for another user
        boolean emailExists = users.stream()
                .anyMatch(u -> !u.getId().equals(id) && u.getEmail().equals(userRequest.getEmail()));
        
        if (emailExists) {
            throw new BusinessException("Email already exists: " + userRequest.getEmail());
        }
        
        existingUser.setName(userRequest.getName());
        existingUser.setEmail(userRequest.getEmail());
        
        logger.info("User updated successfully with ID: {}", id);
        return ResponseEntity.ok(ApiResponse.success(existingUser));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user", description = "Delete a user by their ID")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User deleted successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid ID format")
    })
    public ResponseEntity<ApiResponse<String>> deleteUser(
            @Parameter(description = "User ID", required = true)
            @PathVariable @Min(value = 1, message = "ID must be positive") Long id) {
        logger.info("Deleting user with ID: {}", id);
        
        boolean removed = users.removeIf(user -> user.getId().equals(id));
        
        if (!removed) {
            throw new BusinessException("User not found with ID: " + id);
        }
        
        logger.info("User deleted successfully with ID: {}", id);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully"));
    }

    @GetMapping("/search")
    @Operation(summary = "Search users by name", description = "Search for users by their name")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Search completed successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid search parameter")
    })
    public ResponseEntity<ApiResponse<List<UserResponse>>> searchUsers(
            @Parameter(description = "Search term for user name", required = true, example = "John")
            @RequestParam @NotBlank(message = "Search term cannot be blank") String name) {
        logger.info("Searching users with name containing: {}", name);
        
        List<UserResponse> searchResults = users.stream()
                .filter(u -> u.getName().toLowerCase().contains(name.toLowerCase()))
                .toList();
        
        return ResponseEntity.ok(ApiResponse.success(searchResults));
    }

    @GetMapping("/error-demo/business")
    @Operation(summary = "Business error demo", description = "Demonstrates business exception handling")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "Business error"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponse<String>> businessErrorDemo() {
        logger.warn("Demonstrating business exception");
        throw new BusinessException("This is a demo business error");
    }

    @GetMapping("/error-demo/validation")
    @Operation(summary = "Validation error demo", description = "Demonstrates validation exception handling")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "Validation error"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponse<String>> validationErrorDemo() {
        logger.warn("Demonstrating validation exception");
        throw new ValidationException("This is a demo validation error");
    }

    @GetMapping("/error-demo/generic")
    @Operation(summary = "Generic error demo", description = "Demonstrates generic exception handling")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponse<String>> genericErrorDemo() {
        logger.error("Demonstrating generic exception");
        throw new RuntimeException("This is a demo generic error");
    }
}