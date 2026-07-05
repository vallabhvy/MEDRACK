package org.example.controller;

import org.example.entity.UploadHistory;
import org.example.entity.User;
import org.example.repository.UserRepository;
import org.example.service.UploadHistoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/history")
@CrossOrigin(origins = "http://localhost:3000")
public class UploadHistoryController {

    private final UploadHistoryService uploadHistoryService;
    private final UserRepository userRepository;

    public UploadHistoryController(UploadHistoryService uploadHistoryService,
                                   UserRepository userRepository) {
        this.uploadHistoryService = uploadHistoryService;
        this.userRepository = userRepository;
    }

    // GET /api/history/my  -> returns only the authenticated user's history
    @GetMapping("/my")
    public ResponseEntity<?> getMyHistory(@AuthenticationPrincipal UserDetails principal) {
        if (principal == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        String username = principal.getUsername();
        User user = userRepository.findByUsername(username)
                .orElse(null);

        if (user == null) {
            return ResponseEntity.status(404).body("User not found");
        }

        List<UploadHistory> history = uploadHistoryService.getHistoryByUser(user);
        return ResponseEntity.ok(history);
    }
}
