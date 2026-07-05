package org.example.service;

import org.example.entity.User;
import org.example.entity.UploadHistory;
import org.example.repository.UserRepository;
import org.example.repository.UploadHistoryRepository;
import org.example.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UploadHistoryRepository uploadHistoryRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // Register a new user
    public User registerUser(String username, String password) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        return userRepository.save(user);
    }

    // Authenticate user
    public Optional<User> login(String username, String password) {
        System.out.println("Login attempt: " + username + " / " + password);

        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            System.out.println("Found user in DB: " + user.getUsername());
            System.out.println("Encoded password in DB: " + user.getPassword());

            boolean matches = passwordEncoder.matches(password, user.getPassword());
            System.out.println("Password matches: " + matches);

            if (matches) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }


    // Authenticate user and return JWT token
    public String loginAndGetToken(String username, String password) throws Exception {
        Optional<User> userOpt = login(username, password);
        if (userOpt.isPresent()) {
            return jwtUtil.generateToken(userOpt.get().getUsername());
        } else {
            throw new Exception("Invalid username or password");
        }
    }

    // Save upload history
    public UploadHistory saveUpload(User user, String fileName, String cid) {
        UploadHistory upload = new UploadHistory();
        upload.setFileName(fileName);
        upload.setCid(cid);
        upload.setTimestamp(LocalDateTime.now());
        upload.setUser(user);
        return uploadHistoryRepository.save(upload);
    }

    // Get uploads of a specific user
    public List<UploadHistory> getUserUploads(User user) {
        return uploadHistoryRepository.findByUser(user);
    }

    // Find user entity by username (for controllers)
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }

    // Spring Security method
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .authorities("USER") // simple role, adjust if you have roles
                .build();
    }
}
