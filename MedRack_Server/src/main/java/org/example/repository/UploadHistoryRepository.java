package org.example.repository;



import org.example.entity.UploadHistory;
import org.example.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UploadHistoryRepository extends JpaRepository<UploadHistory, Long> {
    List<UploadHistory> findByUser(User user);
}