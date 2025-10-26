package com.Hospital.Management.System.service;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.Hospital.Management.System.dto.ForgotPasswordRequest;
import com.Hospital.Management.System.dto.LoginRequest;
import com.Hospital.Management.System.dto.RegisterRequest;
import com.Hospital.Management.System.entity.User;
import com.Hospital.Management.System.repository.UserRepository;
import org.springframework.mail.javamail.JavaMailSender;

@Service
public class AuthService {
	  @Autowired
	    private UserRepository userRepository;

	    @Autowired
	    private JavaMailSender mailSender;

	    @Autowired
	    private PasswordEncoder passwordEncoder;

	    /**
	     * ✅ Check if email already exists
	     */
	    public boolean emailExists(String email) {
	        return userRepository.findByEmail(email).isPresent();
	    }

	    /**
	     * ✅ Register user (Doctor, Receptionist, etc.)
	     * Prevents anyone from creating admin accounts directly.
	     */
	    public void register(RegisterRequest request) {
	        User user = new User();
	        user.setName(request.getName());
	        user.setEmail(request.getEmail());
	        user.setPassword(passwordEncoder.encode(request.getPassword()));

	        // 🔒 Security rule — block admin registration from frontend
	        if ("ADMIN".equalsIgnoreCase(request.getRole())) {
	            throw new RuntimeException("You cannot register as ADMIN");
	        }

	        // Save the role coming from frontend (DOCTOR / RECEPTIONIST)
	        user.setRole(request.getRole().toUpperCase());
	        userRepository.save(user);
	    }

	    /**
	     * ✅ Login validation
	     */
	    public User login(LoginRequest request) {
	        User user = userRepository.findByEmail(request.getEmail())
	                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

	        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
	            throw new RuntimeException("Invalid email or password");
	        }

	        return user;
	    }

	    /**
	     * ✅ Forgot password — sends a reset link with token
	     */
	    public void forgotPassword(ForgotPasswordRequest request) {
	        User user = userRepository.findByEmail(request.getEmail())
	                .orElseThrow(() -> new RuntimeException("Email not found"));

	        // Generate a random reset token
	        String resetToken = UUID.randomUUID().toString();

	        // Optionally store it in DB (if you have a resetToken column)
	        user.setResetToken(resetToken);
	        userRepository.save(user);

	        // Build the reset link for frontend
	        String resetLink = "http://localhost:4200/reset-password?token=" + resetToken;

	        // Send personalized email
	        SimpleMailMessage message = new SimpleMailMessage();
	        message.setTo(user.getEmail());
	        message.setSubject("Reset Your Password - MediLink AI");
	        message.setText("Hello " + user.getName() + ",\n\n"
	                + "We received a request to reset your password.\n"
	                + "Click the link below to set a new password:\n"
	                + resetLink + "\n\n"
	                + "If you did not request this, please ignore this email.\n\n"
	                + "Thanks,\n"
	                + "MediLink AI Support Team");

	        mailSender.send(message);
	    }
	}
