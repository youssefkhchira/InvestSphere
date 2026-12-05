package com.investsphere;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.context.WebApplicationContext;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:investsphere-test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.flyway.enabled=false",
    "app.security.jwt.secret=SW52ZXN0U3BoZXJlLVRlc3QtU2VjcmV0LUtleS0yMDI2IQ=="
})
@ActiveProfiles("test")
class InvestSphereApplicationTests {
    @Autowired private WebApplicationContext context;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void contextLoads() {}

    @Test
    void projectRoutesRequireAndAcceptJwtAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/projects"))
            .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/auth/register")
                .contentType("application/json")
                .content("""
                    {"email":"jwt-user@example.com","password":"ValidPassword123!","fullName":"JWT User","accountType":"INVESTOR"}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.accessToken").doesNotExist());

        String loginResponse = mockMvc.perform(post("/api/v1/auth/login")
                .contentType("application/json")
                .content("""
                    {"email":"jwt-user@example.com","password":"ValidPassword123!"}
                    """))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        java.util.regex.Matcher accessTokenMatcher = java.util.regex.Pattern
            .compile("\\\"accessToken\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"")
            .matcher(loginResponse);
        org.junit.jupiter.api.Assertions.assertTrue(accessTokenMatcher.find(), "login response must contain an access token");
        String accessToken = accessTokenMatcher.group(1);

        mockMvc.perform(get("/api/v1/projects").header("Authorization", "Bearer " + accessToken))
            .andExpect(status().isOk());
    }
}
