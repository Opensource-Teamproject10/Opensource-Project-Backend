package com.example.restaurant.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;   // review_id

    @ManyToOne(fetch = FetchType.LAZY) // review N개가 1개의 User를 참조
    @JoinColumn(name = "user_id") // User.id(FK)
    private User user;

    @Column(columnDefinition = "TEXT")
    private String content;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist //insert가 되기전에 자동으로 실행된다.
    public void created() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate //update시 자동실행
    public void updated() {
        this.updatedAt = LocalDateTime.now();
    }
}
