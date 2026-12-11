package ie.project.inventoryordermanagement.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.test.context.support.WithMockUser;

import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.logout;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringJUnitWebConfig(SecurityConfigTest.TestConfig.class)
@TestPropertySource(properties = {
        "ADMIN_PASSWORD=test-admin-password",
        "STAFF_PASSWORD=test-staff-password"
})
class SecurityConfigTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    // Test configuration using real application security
    @Configuration
    @EnableWebMvc
    @EnableWebSecurity
    @Import({SecurityConfig.class, TestController.class})
    static class TestConfig {

        // Temporary H2 database for authentication tests
        @Bean(destroyMethod = "shutdown")
        public EmbeddedDatabase dataSource() {

            return new EmbeddedDatabaseBuilder()
                    .generateUniqueName(true)
                    .setType(EmbeddedDatabaseType.H2)
                    .addScript("classpath:schema.sql")
                    .build();
        }
    }

    // Test endpoints without inventory database dependencies
    @RestController
    static class TestController {

        @GetMapping({
                "/login",
                "/dashboard",
                "/products",
                "/products/new",
                "/products/edit/1",
                "/products/low-stock",
                "/categories",
                "/suppliers",
                "/stock",
                "/purchase-orders"
        })
        public String getPage() {
            return "OK";
        }

        @PostMapping({
                "/products",
                "/products/update/1",
                "/products/delete/1"
        })
        public String submitProduct() {
            return "OK";
        }
    }

    // Test 1: Login page is publicly accessible
    @Test
    void shouldAllowPublicLoginPage() throws Exception {

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk());
    }

    // Test 2: Guest cannot access dashboard
    @Test
    void shouldRedirectUnauthenticatedUser() throws Exception {

        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    // Test 3: Admin can access dashboard
    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldAllowAdminDashboard() throws Exception {

        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk());
    }

    // Test 4: Staff can access dashboard
    @Test
    @WithMockUser(roles = "STAFF")
    void shouldAllowStaffDashboard() throws Exception {

        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk());
    }

    // Test 5: Staff can view products
    @Test
    @WithMockUser(roles = "STAFF")
    void shouldAllowStaffToViewProducts() throws Exception {

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk());
    }

    // Test 6: Admin can open product creation form
    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldAllowAdminProductCreation() throws Exception {

        mockMvc.perform(get("/products/new"))
                .andExpect(status().isOk());
    }

    // Test 7: Staff cannot open product creation form
    @Test
    @WithMockUser(roles = "STAFF")
    void shouldDenyStaffProductCreation() throws Exception {

        mockMvc.perform(get("/products/new"))
                .andExpect(status().isForbidden());
    }

    // Test 8: Staff cannot open product edit form
    @Test
    @WithMockUser(roles = "STAFF")
    void shouldDenyStaffProductEditing() throws Exception {

        mockMvc.perform(get("/products/edit/1"))
                .andExpect(status().isForbidden());
    }

    // Test 9: Admin can manage categories
    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldAllowAdminCategories() throws Exception {

        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk());
    }

    // Test 10: Staff cannot manage categories
    @Test
    @WithMockUser(roles = "STAFF")
    void shouldDenyStaffCategories() throws Exception {

        mockMvc.perform(get("/categories"))
                .andExpect(status().isForbidden());
    }

    // Test 11: Admin can manage suppliers
    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldAllowAdminSuppliers() throws Exception {

        mockMvc.perform(get("/suppliers"))
                .andExpect(status().isOk());
    }

    // Test 12: Staff cannot manage suppliers
    @Test
    @WithMockUser(roles = "STAFF")
    void shouldDenyStaffSuppliers() throws Exception {

        mockMvc.perform(get("/suppliers"))
                .andExpect(status().isForbidden());
    }

    // Test 13: Staff can access stock movements
    @Test
    @WithMockUser(roles = "STAFF")
    void shouldAllowStaffStockMovements() throws Exception {

        mockMvc.perform(get("/stock"))
                .andExpect(status().isOk());
    }

    // Test 14: Staff can access purchase orders
    @Test
    @WithMockUser(roles = "STAFF")
    void shouldAllowStaffPurchaseOrders() throws Exception {

        mockMvc.perform(get("/purchase-orders"))
                .andExpect(status().isOk());
    }

    // Test 15: Admin can submit product with CSRF token
    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldAllowAdminPostWithCsrf() throws Exception {

        mockMvc.perform(post("/products").with(csrf()))
                .andExpect(status().isOk());
    }

    // Test 16: Staff cannot delete products even with CSRF
    @Test
    @WithMockUser(roles = "STAFF")
    void shouldDenyStaffProductDeletion() throws Exception {

        mockMvc.perform(
                        post("/products/delete/1").with(csrf()))
                .andExpect(status().isForbidden());
    }

    // Test 17: Reject POST without CSRF token
    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldRejectPostWithoutCsrf() throws Exception {

        mockMvc.perform(post("/products"))
                .andExpect(status().isForbidden());
    }

    // Test 18: Successful admin login
    @Test
    void shouldAuthenticateAdmin() throws Exception {

        mockMvc.perform(
                        formLogin("/login")
                                .user("admin")
                                .password("test-admin-password"))
                .andExpect(authenticated()
                        .withUsername("admin")
                        .withRoles("ADMIN"))
                .andExpect(redirectedUrl("/dashboard"));
    }

    // Test 19: Reject incorrect password
    @Test
    void shouldRejectInvalidPassword() throws Exception {

        mockMvc.perform(
                        formLogin("/login")
                                .user("admin")
                                .password("incorrect-password"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    // Test 20: Successful logout
    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldLogoutSuccessfully() throws Exception {

        mockMvc.perform(logout("/logout"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?logout"));
    }
}