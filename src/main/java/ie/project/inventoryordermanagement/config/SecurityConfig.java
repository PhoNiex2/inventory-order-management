package ie.project.inventoryordermanagement.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import javax.sql.DataSource;

@Configuration
public class SecurityConfig {

    // Load initial passwords from environment variables
    @Value("${ADMIN_PASSWORD}")
    private String adminPassword;

    @Value("${STAFF_PASSWORD}")
    private String staffPassword;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                        // Public static resources
                        .requestMatchers(
                                "/css/**",
                                "/js/**",
                                "/images/**"
                        ).permitAll()

                        // Only ADMIN can open product creation/edit forms
                        .requestMatchers(
                                "/products/new",
                                "/products/edit/**"
                        ).hasRole("ADMIN")

                        // Only ADMIN can create, update or delete products
                        .requestMatchers(
                                HttpMethod.POST,
                                "/products",
                                "/products/update/**",
                                "/products/delete/**"
                        ).hasRole("ADMIN")

                        // Only ADMIN can manage categories and suppliers
                        .requestMatchers(
                                "/categories",
                                "/categories/**",
                                "/suppliers",
                                "/suppliers/**"
                        ).hasRole("ADMIN")

                        // Only ADMIN can manage users
                        .requestMatchers(
                                "/users",
                                "/users/**"
                        ).hasRole("ADMIN")

                        // ADMIN and STAFF can view products
                        .requestMatchers(
                                HttpMethod.GET,
                                "/products",
                                "/products/low-stock"
                        ).hasAnyRole("ADMIN", "STAFF")

                        // Other pages require login
                        .anyRequest().authenticated()
                )

                // Login configuration
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/dashboard", true)
                        .failureUrl("/login?error")
                        .permitAll()
                )

                // Logout configuration
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }

    // Password hashing
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Database authentication and user management
    @Bean
    @DependsOnDatabaseInitialization
    public JdbcUserDetailsManager userDetailsService(
            DataSource dataSource,
            PasswordEncoder passwordEncoder) {

        JdbcUserDetailsManager users =
                new JdbcUserDetailsManager(dataSource);

        // Create admin account if it does not exist
        if (!users.userExists("admin")) {

            UserDetails admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode(adminPassword))
                    .roles("ADMIN")
                    .build();

            users.createUser(admin);
        }

        // Create staff account if it does not exist
        if (!users.userExists("staff")) {

            UserDetails staff = User.builder()
                    .username("staff")
                    .password(passwordEncoder.encode(staffPassword))
                    .roles("STAFF")
                    .build();

            users.createUser(staff);
        }

        return users;
    }
}