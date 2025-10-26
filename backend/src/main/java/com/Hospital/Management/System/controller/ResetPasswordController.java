package com.Hospital.Management.System.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.Hospital.Management.System.dto.ResetPasswordRequest;
import com.Hospital.Management.System.entity.User;
import com.Hospital.Management.System.repository.UserRepository;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class ResetPasswordController {
	  @Autowired
	    private UserRepository userRepository;

	    @Autowired
	    private PasswordEncoder passwordEncoder;

	    /**
	     * ✅ Reset Password API
	     * Receives token + new password, validates token, and updates password
	     */
	    @PostMapping("/reset-password")
	    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {
	        User user = userRepository.findByResetToken(request.getToken())
	                .orElse(null);

	        if (user == null) {
	            return ResponseEntity.status(404).body(Map.of("message", "Invalid or expired reset token"));
	        }

	        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
	        user.setResetToken(null); // clear token after reset
	        userRepository.save(user);

	        return ResponseEntity.ok(Map.of("message", "Password reset successful"));
	    }
	}
