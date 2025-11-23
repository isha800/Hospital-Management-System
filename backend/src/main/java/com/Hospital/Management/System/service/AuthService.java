package com.Hospital.Management.System.service;
import java.util.Optional;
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
    public boolean emailExists(String email) {
        return userRepository.findByEmail(email).isPresent();
    }
    public void register(RegisterRequest request) {
        Optional<User> existingUserOpt = userRepository.findByEmail(request.getEmail());

        if (existingUserOpt.isPresent()) {
            User existingUser = existingUserOpt.get();

            //  Case 1: Pre-added user (password is null)
            if (existingUser.getPassword() == null || existingUser.getPassword().isEmpty()) {
                existingUser.setPassword(passwordEncoder.encode(request.getPassword()));
                existingUser.setRole(request.getRole().toUpperCase());
                existingUser.setName(request.getName());
                userRepository.save(existingUser);
                return;
            }

            //  Case 2: Already registered
            throw new RuntimeException("Email already registered");
        }

        //  Case 3: New user registration (Admin, Doctor, Patient)
        User newUser = new User();
        newUser.setName(request.getName());
        newUser.setEmail(request.getEmail());
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));
        newUser.setRole(request.getRole().toUpperCase());
        userRepository.save(newUser);
    }
    public User login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            throw new RuntimeException("Account not yet activated. Please complete registration.");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        return user;
    }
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

    /**  Find user by email */
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /** Encode password */
    public String encodePassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    /**  Save or update existing user */
    public void save(User user) {
        userRepository.save(user);
    }
}