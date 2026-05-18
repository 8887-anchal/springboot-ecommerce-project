package com.demo;

import com.demo.dto.LoginRequest;
import com.demo.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests demonstrating:
 * - @SpringBootTest (full application context)
 * - @AutoConfigureMockMvc (MockMvc for HTTP layer)
 * - @ActiveProfiles
 * - JUnit 5 (@Test, @BeforeEach, @DisplayName)
 * - MockMvc HTTP assertions
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SpringBootDemoApplicationTests {

    @Autowired MockMvc        mockMvc;
    @Autowired ObjectMapper   objectMapper;
    @Autowired ProductRepository productRepository;
    @Autowired UserRepository    userRepository;

    private static String adminToken;

    // ── Context loads ─────────────────────────────────────────────────
    @Test
    @org.junit.jupiter.api.Order(1)
    @DisplayName("Spring context loads successfully")
    void contextLoads() {
        assertTrue(productRepository.count() > 0, "Products should be seeded");
        assertTrue(userRepository.count() > 0,    "Users should be seeded");
    }

    // ── Public endpoints ──────────────────────────────────────────────
    @Test
    @org.junit.jupiter.api.Order(2)
    @DisplayName("GET /api/products returns paginated list")
    void getProductsPublic() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.totalElements", greaterThan(0)));
    }

    @Test
    @org.junit.jupiter.api.Order(3)
    @DisplayName("GET /api/categories returns list")
    void getCategoriesPublic() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThan(0))));
    }

    // ── Authentication ────────────────────────────────────────────────
    @Test
    @org.junit.jupiter.api.Order(4)
    @DisplayName("POST /api/auth/login returns JWT for valid credentials")
    void loginSuccess() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setUsername("admin");
        req.setPassword("password");

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.username", is("admin")))
                .andReturn();

        String body = result.getResponse().getContentAsString();
        adminToken = objectMapper.readTree(body).get("token").asText();
        assertNotNull(adminToken);
    }

    @Test
    @org.junit.jupiter.api.Order(5)
    @DisplayName("POST /api/auth/login returns 401 for bad credentials")
    void loginFailure() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setUsername("admin");
        req.setPassword("wrongpassword");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized());
    }

    // ── Protected endpoints ───────────────────────────────────────────
    @Test
    @org.junit.jupiter.api.Order(6)
    @DisplayName("GET /api/admin/dashboard requires ADMIN role")
    void adminDashboardRequiresAuth() throws Exception {
        // Without token → 403/401
        mockMvc.perform(get("/api/admin/dashboard"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @org.junit.jupiter.api.Order(7)
    @DisplayName("GET /api/admin/dashboard succeeds with ADMIN token")
    void adminDashboardWithToken() throws Exception {
        if (adminToken == null) return; // skip if login test didn't run
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUsers",    notNullValue()))
                .andExpect(jsonPath("$.totalProducts", notNullValue()));
    }

    // ── Product search ────────────────────────────────────────────────
    @Test
    @org.junit.jupiter.api.Order(8)
    @DisplayName("GET /api/products/search filters by keyword")
    void productSearch() throws Exception {
        mockMvc.perform(get("/api/products/search").param("keyword", "Laptop"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name", containsStringIgnoringCase("Laptop")));
    }

    // ── Validation ────────────────────────────────────────────────────
    @Test
    @org.junit.jupiter.api.Order(9)
    @DisplayName("POST /api/auth/login with blank username returns 400")
    void loginValidation() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"\",\"password\":\"pass\"}"))
                .andExpect(status().isBadRequest());
    }
}
