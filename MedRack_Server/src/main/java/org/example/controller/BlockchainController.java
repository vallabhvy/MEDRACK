package org.example.controller;

import org.example.dto.ApiResponse;
import org.example.service.BlockchainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/blockchain")
@CrossOrigin
public class BlockchainController {

    @Autowired
    BlockchainService blockchainService;

    // ----------------------------------------------------
    // GET LATEST CID
    // ----------------------------------------------------
    @GetMapping("/cid/latest")
    public ResponseEntity<ApiResponse<?>> getLatest(
            @AuthenticationPrincipal UserDetails user
    ) {
        try {
            String wallet = "0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266";

            String cid = blockchainService.getLatestCid(wallet);

            if (cid == null) {
                return ResponseEntity.ok(
                        new ApiResponse<>(false, null, "No CID found"));
            }

            Map<String, Object> data = new HashMap<>();
            data.put("cid", cid);
            data.put("url", "https://gateway.pinata.cloud/ipfs/" + cid);

            return ResponseEntity.ok(
                    new ApiResponse<>(true, data, "CID retrieved"));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(
                    new ApiResponse<>(false, null, "Error retrieving CID"));
        }
    }

    // ----------------------------------------------------
    // VERIFY CID EXISTS ON CHAIN
    // ----------------------------------------------------
    @GetMapping("/verify")
    public ResponseEntity<ApiResponse<?>> verifyCid(
            @RequestParam String cid,
            @AuthenticationPrincipal UserDetails user
    ) {
        try {
            String wallet = "0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266";

            List<String> cids = blockchainService.getAllCidsForUser(wallet);

            boolean exists = cids.stream()
                    .map(c -> c == null ? "" : c.trim())
                    .anyMatch(x -> x.equals(cid.trim()));

            if (!exists) {
                return ResponseEntity.ok(
                        new ApiResponse<>(false, null, "CID not on blockchain"));
            }

            Map<String, Object> result = new HashMap<>();
            result.put("cid", cid);
            result.put("url", "https://gateway.pinata.cloud/ipfs/" + cid);

            return ResponseEntity.ok(
                    new ApiResponse<>(true, result, "CID verified"));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(
                    new ApiResponse<>(false, null, "Blockchain error"));
        }
    }
}
