package org.example.controller;

import org.example.dto.ApiResponse;
import org.example.dto.PinataResponse;
import org.example.entity.User;
import org.example.repository.UserRepository;
import org.example.service.BlockchainService;
import org.example.service.PinataService;
import org.example.service.UploadHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/pinata")
@CrossOrigin(origins = "http://localhost:3000")
public class PinataController {

    @Autowired
    private PinataService pinataService;

    @Autowired
    private BlockchainService blockchainService;   // server wallet is used

    @Autowired
    private UploadHistoryService uploadHistoryService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails principal
    ) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(ApiResponse.error("File cannot be empty"));
            }
            if (file.getSize() > 100L * 1024L * 1024L) { // 100 MB
                return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                        .body(ApiResponse.error("File size exceeds 100MB"));
            }

            // 1. Upload to Pinata
            PinataResponse response = pinataService.uploadFile(file);
            String ipfsCid = response.getIpfsHash();

            // 2. Save history (optional; user may be null)
            User user = null;
            if (principal != null) {
                user = userRepository.findByUsername(principal.getUsername()).orElse(null);
                if (user != null) {
                    uploadHistoryService.saveUpload(
                            file.getOriginalFilename(),
                            ipfsCid,
                            file.getSize(),
                            user
                    );
                }
            }

            // 3. Store CID on blockchain using server wallet
            String txHash = blockchainService.storeCID(ipfsCid);

            // 4. Return concise result (camelCase fields)
            Map<String, Object> result = new HashMap<>();
            result.put("ipfsHash", ipfsCid);
            result.put("txHash", txHash);

            return ResponseEntity.ok(ApiResponse.success(result));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Upload error: " + e.getMessage()));
        }
    }

    @GetMapping("/test")
    public ResponseEntity<ApiResponse<Map<String, Object>>> testConnection() {
        try {
            boolean isConnected = pinataService.testConnection();
            Map<String, Object> result = new HashMap<>();
            result.put("connected", isConnected);
            result.put("message", isConnected ? "Successfully connected to Pinata" : "Failed to connect to Pinata");
            return isConnected
                    ? ResponseEntity.ok(ApiResponse.success(result))
                    : ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(ApiResponse.error("Unable to connect to Pinata"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error("Connection error: " + e.getMessage()));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(ApiResponse.success("Pinata service is running"));
    }
}
