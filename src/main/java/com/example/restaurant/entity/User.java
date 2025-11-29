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
    // Mood / Preference
    // =====================
    private String mood = "";
    private String foodType = "";

    // ⭐ 이름 변경
    private String region;
    private String pricePreference;
    private String favoriteFoodCategories;

    // =====================
    // Review Stats
    // =====================
    private int level = 0;
    private int xp = 0;
    private int reviewCount = 0;
    private int likeCount = 0;
    private int trustScore = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rank_id")
    private UserRank rank;
}
