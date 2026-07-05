package org.example.service;

import org.example.dto.PinataResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Service
public class PinataService {

    @Value("${pinata.api.key}")
    private String pinataApiKey;

    @Value("${pinata.api.secret}")
    private String pinataApiSecret;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    private static final String PINATA_UPLOAD_URL = "https://api.pinata.cloud/pinning/pinFileToIPFS";

    public PinataService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public PinataResponse uploadFile(MultipartFile file) throws IOException {
        // Prepare headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.set("pinata_api_key", pinataApiKey);
        headers.set("pinata_secret_api_key", pinataApiSecret);

        // Prepare the file part
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        // Convert MultipartFile to ByteArrayResource
        ByteArrayResource fileResource = new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename();
            }
        };

        body.add("file", fileResource);

        // Optional: Add metadata
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("name", file.getOriginalFilename());

        Map<String, Object> keyValues = new HashMap<>();
        keyValues.put("originalFileName", file.getOriginalFilename());
        keyValues.put("uploadedAt", System.currentTimeMillis());

        metadata.put("keyvalues", keyValues);

        body.add("pinataMetadata", objectMapper.writeValueAsString(metadata));

        // Optional: Add pinata options
        Map<String, Object> options = new HashMap<>();
        options.put("cidVersion", 1);
        body.add("pinataOptions", objectMapper.writeValueAsString(options));

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<PinataResponse> response = restTemplate.exchange(
                    PINATA_UPLOAD_URL,
                    HttpMethod.POST,
                    requestEntity,
                    PinataResponse.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            } else {
                throw new RuntimeException("Failed to upload file to Pinata: " + response.getStatusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("Error uploading file to Pinata: " + e.getMessage(), e);
        }
    }

    public boolean testConnection() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("pinata_api_key", pinataApiKey);
        headers.set("pinata_secret_api_key", pinataApiSecret);

        HttpEntity<?> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    "https://api.pinata.cloud/data/testAuthentication",
                    HttpMethod.GET,
                    entity,
                    String.class
            );
            return response.getStatusCode() == HttpStatus.OK;
        } catch (Exception e) {
            return false;
        }
    }
}
