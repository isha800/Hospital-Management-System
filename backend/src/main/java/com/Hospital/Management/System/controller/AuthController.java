package com.Hospital.Management.System.controller;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.Hospital.Management.System.dto.ForgotPasswordRequest;
import com.Hospital.Management.System.dto.LoginRequest;
import com.Hospital.Management.System.dto.RegisterRequest;
import com.Hospital.Management.System.entity.User;
import com.Hospital.Management.System.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    @Autowired
    private AuthService authService;

   
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            //  Check if user with the same email already exists
            Optional<User> existingUserOpt = authService.findByEmail(request.getEmail());

          
            //  USER ALREADY EXISTS
           
            if (existingUserOpt.isPresent()) {
                User existingUser = existingUserOpt.get();

                //  Admin pre-added doctor/patient (password is NULL)
                if (existingUser.getPassword() == null || existingUser.getPassword().isEmpty()) {
                    existingUser.setPassword(authService.encodePassword(request.getPassword()));
                    existingUser.setName(request.getName());
                    existingUser.setRole(request.getRole().toUpperCase());
                    authService.save(existingUser);

                    return ResponseEntity.ok(Map.of(
                            "message", existingUser.getRole().toUpperCase() + " registered successfully (existing user)"
                    ));
                }

                // User already registered (password exists)
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("message", "Email already registered"));
            }
            //  NEW REGISTRATION (Admin / Doctor / Patient)
            String role = request.getRole().toUpperCase();

            //  Allow ADMIN, DOCTOR, and PATIENT registration
            if (!List.of("ADMIN", "DOCTOR", "PATIENT").contains(role)) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Invalid role. Only ADMIN, DOCTOR, or PATIENT can register."));
            }

            //  Proceed with registration (auto password encoding inside service)
            authService.register(request);

            return ResponseEntity.ok(Map.of("message", role + " registered successfully."));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Registration failed: " + e.getMessage()));
        }
    }
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            User user = authService.login(request);

            // Allow only valid roles
            String role = user.getRole().toUpperCase();
            if (!List.of("ADMIN", "DOCTOR", "PATIENT").contains(role)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("message", "Unauthorized role: " + user.getRole()));
            }

            // Prepare response (replace dummy token with JWT later)
            Map<String, Object> response = new HashMap<>();
            response.put("token", "dummy-token-123");
            response.put("email", user.getEmail());
            response.put("name", user.getName());
            response.put("role", user.getRole());

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Login failed: " + e.getMessage()));
        }
    }
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        try {
            authService.forgotPassword(request);
            return ResponseEntity.ok(Map.of("message", "Reset link sent to email"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error sending reset link: " + e.getMessage()));
        }
    }
    @PostMapping("/encode")
    public ResponseEntity<?> encodePassword(@RequestBody Map<String, String> request) {
        try {
            String rawPassword = request.get("password");

            if (rawPassword == null || rawPassword.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Password is required."));
            }

            String encoded = authService.encodePassword(rawPassword);

            return ResponseEntity.ok(Map.of(
                    "raw", rawPassword,
                    "encoded", encoded
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error encoding password: " + e.getMessage()));
        }
    }
}