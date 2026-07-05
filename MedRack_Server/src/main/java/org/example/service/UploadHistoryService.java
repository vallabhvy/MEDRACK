package org.example.service;

import org.example.entity.UploadHistory;
import org.example.entity.User;
import org.example.repository.UploadHistoryRepository;
import org.example.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UploadHistoryService {

    private final UploadHistoryRepository repository;
    private final UserRepository userRepository;

    public UploadHistoryService(UploadHistoryRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    // example save method (ensure you pass the right 'user')
    public UploadHistory saveUpload(String fileName, String cid, Long size, User user) {
        if (user == null) {
            System.err.println("❌ ERROR: User is NULL, history will be saved without user_id!");
        } else {
            System.out.println("✅ Saving upload for user: " + user.getId() + " (" + user.getUsername() + ")");
        }
        UploadHistory uploadHistory = UploadHistory.builder()
                .fileName(fileName)
                .cid(cid)
                .size(size)
                .timestamp(LocalDateTime.now())
                .user(user)
                .build();


        return repository.save(uploadHistory);
    }

    public List<UploadHistory> getAllHistory() {
        return repository.findAll();
    }

    // ✅ History only for one user
    public List<UploadHistory> getHistoryByUser(User user) {
        return repository.findByUser(user);
    }
}
