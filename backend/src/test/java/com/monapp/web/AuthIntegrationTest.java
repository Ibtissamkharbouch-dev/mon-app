package com.monapp.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.monapp.AbstractIntegrationTest;
import com.monapp.domain.UserRepository;
import com.monapp.web.AuthController.AuthResponse;
import com.monapp.web.AuthController.LoginRequest;
import com.monapp.web.AuthController.RegisterRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class AuthIntegrationTest extends AbstractIntegrationTest {

    private static final String TEST_EMAIL = "nouveau.user@monapp.com";
    private static final String TEST_PASSWORD = "Password123!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void cleanTestUser() {
        userRepository.findByEmailIgnoreCase(TEST_EMAIL)
                .ifPresent(userRepository::delete);
    }

    @Test
    void shouldRegisterLoginAndAccessProtectedEndpointWithRealJwt() throws Exception {
        // 1. Sans JWT -> 401 Unauthorized
        mockMvc.perform(get("/api/documents"))
                .andExpect(status().isUnauthorized());

        // 2. Inscription -> 201 Created
        RegisterRequest registerRequest = new RegisterRequest(TEST_EMAIL, TEST_PASSWORD);
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value(TEST_EMAIL))
                .andExpect(jsonPath("$.role").value("ROLE_USER"));

        // 3. Connexion -> 200 OK + vrai JWT
        LoginRequest loginRequest = new LoginRequest(TEST_EMAIL, TEST_PASSWORD);
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        AuthResponse authResponse = objectMapper.readValue(
                loginResult.getResponse().getContentAsString(),
                AuthResponse.class);
        assertThat(authResponse.token()).isNotBlank();

        // 4. Accès à /api/documents avec le vrai JWT -> 200 OK
        mockMvc.perform(get("/api/documents")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + authResponse.token()))
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectDuplicateRegistrationWithConflict() throws Exception {
        RegisterRequest request = new RegisterRequest(TEST_EMAIL, TEST_PASSWORD);
        String payload = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(status().isConflict());
    }
}