package com.example.restaurant.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String password;

    // =====================
    // ⭐ develop 기반 필드
    // =====================
    private String mood = "";         // 현재 기분
    private String foodType = "";     // 선호 음식 종류
    private String foodCategories;    // 선호 음식 카테고리(문자열)
    private String preferredArea;     // 선호 지역
    private String priceRange;        // 선호 가격대

    // =====================
    // ⭐ feature/Review 기능 필드
    // =====================
    private int level = 0;            // 등급 레벨
    private int xp = 0;               // 경험치
    private int reviewCount = 0;      // 리뷰 수
    private int likeCount = 0;        // 좋아요 수
    private int trustScore = 0;       // 신뢰도 점수

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rank_id")
    private UserRank rank;
}
