package ie.project.inventoryordermanagement.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;
import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/users")
public class UserController {

    private final JdbcUserDetailsManager userManager;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    public UserController(
            JdbcUserDetailsManager userManager,
            PasswordEncoder passwordEncoder,
            JdbcTemplate jdbcTemplate) {

        this.userManager = userManager;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
    }

    // Display all users
    @GetMapping
    public String listUsers(Model model) {

        model.addAttribute("users", jdbcTemplate.queryForList(
                "SELECT u.username, u.enabled, a.authority " +
                        "FROM users u JOIN authorities a " +
                        "ON u.username = a.username " +
                        "ORDER BY u.username"
        ));

        return "users/list";
    }

    // Display create user form
    @GetMapping("/new")
    public String showCreateForm() {
        return "users/form";
    }

    // Create new user
    @PostMapping("/create")
    public String createUser(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String role,
            RedirectAttributes redirectAttributes) {

        username = username.trim();

        if (!username.matches("[a-zA-Z0-9._-]{3,50}")) {
            redirectAttributes.addFlashAttribute(
                    "error", "Enter a valid username of 3-50 characters.");
            return "redirect:/users/new";
        }

        if (password.length() < 8 ||
                password.getBytes(StandardCharsets.UTF_8).length > 72) {
            redirectAttributes.addFlashAttribute(
                    "error", "Password must have at least 8 characters and no more than 72 bytes.");
            return "redirect:/users/new";
        }

        if (!role.equals("ADMIN") && !role.equals("STAFF")) {
            redirectAttributes.addFlashAttribute(
                    "error", "Invalid user role.");
            return "redirect:/users/new";
        }

        if (userManager.userExists(username)) {
            redirectAttributes.addFlashAttribute(
                    "error", "Username already exists.");
            return "redirect:/users/new";
        }

        userManager.createUser(
                User.withUsername(username)
                        .password(passwordEncoder.encode(password))
                        .roles(role)
                        .build()
        );

        redirectAttributes.addFlashAttribute(
                "success", "User created successfully.");

        return "redirect:/users";
    }

    // Admin resets a user's password
    @PostMapping("/reset-password")
    public String resetPassword(
            @RequestParam String username,
            @RequestParam String newPassword,
            RedirectAttributes redirectAttributes) {

        if (!userManager.userExists(username)) {
            redirectAttributes.addFlashAttribute(
                    "error", "User does not exist.");
            return "redirect:/users";
        }

        if (newPassword.length() < 8 ||
                newPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            redirectAttributes.addFlashAttribute(
                    "error", "Password must have at least 8 characters and no more than 72 bytes.");
            return "redirect:/users";
        }

        userManager.updatePassword(
                userManager.loadUserByUsername(username),
                passwordEncoder.encode(newPassword)
        );

        redirectAttributes.addFlashAttribute(
                "success", "Password reset successfully.");

        return "redirect:/users";
    }
    @PostMapping("/delete")
    public String deleteUser(
            @RequestParam String username,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        // Prevent administrators from deleting their own account
        if (username.equalsIgnoreCase(principal.getName())) {
            redirectAttributes.addFlashAttribute(
                    "error", "You cannot delete your own account."
            );
            return "redirect:/users";
        }

        // Protect the default administrator account
        if (username.equalsIgnoreCase("admin")) {
            redirectAttributes.addFlashAttribute(
                    "error", "The default administrator cannot be deleted."
            );
            return "redirect:/users";
        }

        // Check whether the user exists
        if (!userManager.userExists(username)) {
            redirectAttributes.addFlashAttribute(
                    "error", "User does not exist."
            );
            return "redirect:/users";
        }

        // Delete the user and associated authorities
        userManager.deleteUser(username);

        redirectAttributes.addFlashAttribute(
                "success", "User deleted successfully."
        );

        return "redirect:/users";
    }
}