package com.fitness.ai.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Recommendation {
    @Id @GeneratedValue private Long id;
    private String type; // workout or nutrition
    private String content; // json blob
    private LocalDateTime created = LocalDateTime.now();

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDateTime getCreated() { return created; }
    public void setCreated(LocalDateTime created) { this.created = created; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}