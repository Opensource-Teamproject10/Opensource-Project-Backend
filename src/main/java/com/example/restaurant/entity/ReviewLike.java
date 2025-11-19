package com.example.restaurant.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class ReviewLike {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // like_id

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "review_id") // Review.id(FK)
    private Review review;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")   // User.id(FK) → 좋아요 누른 사람
    private User user;

    private LocalDateTime createdAt;

    @PrePersist
    public void created() {
        this.createdAt = LocalDateTime.now();
    }
}
