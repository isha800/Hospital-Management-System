package com.Hospital.Management.System.controller;
import java.util.HashMap;
import java.util.Map;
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

	    /**
	     * ✅ Register new user — prevents unauthorized admin creation
	     */
	    @PostMapping("/register")
	    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
	        try {
	            if (authService.emailExists(request.getEmail())) {
	                return ResponseEntity.status(HttpStatus.CONFLICT)
	                        .body(Map.of("message", "Email already exists"));
	            }

	            // Prevent users from creating admin accounts
	            if ("ADMIN".equalsIgnoreCase(request.getRole())) {
	                return ResponseEntity.status(HttpStatus.FORBIDDEN)
	                        .body(Map.of("message", "You cannot register as ADMIN"));
	            }

	            authService.register(request);
	            return ResponseEntity.ok(Map.of("message", "User registered successfully"));
	        } catch (Exception e) {
	            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                    .body(Map.of("message", "Registration failed"));
	        }
	    }

	    /**
	     * ✅ Login (Admin-only)
	     */
	    @PostMapping("/login")
	    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
	        try {
	            User user = authService.login(request);

	            // Allow Admin, Doctor, and Patient to log in
	            if (!"ADMIN".equalsIgnoreCase(user.getRole()) &&
	                !"DOCTOR".equalsIgnoreCase(user.getRole()) &&
	                !"PATIENT".equalsIgnoreCase(user.getRole())) {

	                return ResponseEntity.status(HttpStatus.FORBIDDEN)
	                        .body(Map.of("message", "Unauthorized role: " + user.getRole()));
	            }

	            // ✅ Generate proper token or dummy for now
	            Map<String, Object> response = new HashMap<>();
	            response.put("token", "dummy-token-123"); // replace with JWT later
	            response.put("email", user.getEmail());
	            response.put("name", user.getName());
	            response.put("role", user.getRole());

	            return ResponseEntity.ok(response);

	        } catch (RuntimeException e) {
	            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
	                    .body(Map.of("message", e.getMessage()));
	        }
	    }
	    /**
	     * ✅ Forgot Password — sends reset link email
	     */
	    @PostMapping("/forgot-password")
	    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest request) {
	        try {
	            authService.forgotPassword(request);
	            return ResponseEntity.ok(Map.of("message", "Reset link sent to email"));
	        } catch (RuntimeException e) {
	            return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                    .body(Map.of("message", e.getMessage()));
	        }
	    }
	}