package org.example.entity;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    // One user -> many uploads
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UploadHistory> uploads;

    // ✅ No-args constructor (required by JPA)
    public User() {}

    // ✅ Convenience constructor
    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public List<UploadHistory> getUploads() { return uploads; }
    public void setUploads(List<UploadHistory> uploads) { this.uploads = uploads; }
}
