package com.example.demo.controller;

import com.example.demo.dto.UserRequest;
import com.example.demo.dto.UserResponse;
import com.example.demo.enums.ResponseCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
class UserControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void healthCheck_ShouldReturnSuccessResponse() throws Exception {
        mockMvc.perform(get("/public/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(ResponseCode.SUCCESS.getCode()))
                .andExpect(jsonPath("$.message").value(ResponseCode.SUCCESS.getMessage()))
                .andExpect(jsonPath("$.data.status").value("UP"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void createUser_ValidRequest_ShouldReturnSuccessResponse() throws Exception {
        UserRequest userRequest = new UserRequest();
        userRequest.setName("Test User");
        userRequest.setEmail("test@example.com");
        userRequest.setPassword("password123");

        mockMvc.perform(post("/demo/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(ResponseCode.SUCCESS.getCode()))
                .andExpect(jsonPath("$.message").value(ResponseCode.SUCCESS.getMessage()))
                .andExpect(jsonPath("$.data.name").value("Test User"))
                .andExpect(jsonPath("$.data.email").value("test@example.com"))
                .andExpect(jsonPath("$.data.id").isNumber())
                .andExpect(jsonPath("$.data.createdAt").exists());
    }

    @Test
    void createUser_InvalidRequest_ShouldReturnValidationErrorResponse() throws Exception {
        UserRequest userRequest = new UserRequest();
        userRequest.setName("");
        userRequest.setEmail("invalid-email");
        userRequest.setPassword("123");

        mockMvc.perform(post("/demo/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequest)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value(ResponseCode.VALIDATION_ERROR.getCode()))
                .andExpect(jsonPath("$.message").value(ResponseCode.VALIDATION_ERROR.getMessage()))
                .andExpect(jsonPath("$.data").isMap())
                .andExpect(jsonPath("$.data.name").exists())
                .andExpect(jsonPath("$.data.email").exists())
                .andExpect(jsonPath("$.data.password").exists());
    }

    @Test
    void getAllUsers_ShouldReturnSuccessResponse() throws Exception {
        mockMvc.perform(get("/demo/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(ResponseCode.SUCCESS.getCode()))
                .andExpect(jsonPath("$.message").value(ResponseCode.SUCCESS.getMessage()))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void getUserById_NonExistentId_ShouldReturnBusinessErrorResponse() throws Exception {
        mockMvc.perform(get("/demo/users/999"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value(422))
                .andExpect(jsonPath("$.message").value("User not found with ID: 999"));
    }

    @Test
    void businessErrorDemo_ShouldReturnBusinessErrorResponse() throws Exception {
        mockMvc.perform(get("/demo/users/error-demo/business"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value(422))
                .andExpect(jsonPath("$.message").value("This is a demo business error"));
    }

    @Test
    void validationErrorDemo_ShouldReturnValidationErrorResponse() throws Exception {
        mockMvc.perform(get("/demo/users/error-demo/validation"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value(422))
                .andExpect(jsonPath("$.message").value("This is a demo validation error"));
    }

    @Test
    void genericErrorDemo_ShouldReturnInternalServerErrorResponse() throws Exception {
        mockMvc.perform(get("/demo/users/error-demo/generic"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(ResponseCode.INTERNAL_SERVER_ERROR.getCode()))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred"));
    }

    @Test
    void searchUsers_ValidParameter_ShouldReturnSuccessResponse() throws Exception {
        mockMvc.perform(get("/demo/users/search")
                        .param("name", "test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(ResponseCode.SUCCESS.getCode()))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void searchUsers_EmptyParameter_ShouldReturnValidationErrorResponse() throws Exception {
        mockMvc.perform(get("/demo/users/search")
                        .param("name", ""))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value(ResponseCode.VALIDATION_ERROR.getCode()));
    }
}