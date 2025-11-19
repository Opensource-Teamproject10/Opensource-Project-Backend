package com.example.restaurant.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class UserRank {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;             // rank_id (PK)

    private String rankName;     // Gold, Silver, Bronze

    private int minPoint;        // 등급 최소 XP
    private int maxPoint;        // 등급 최대 XP

    private String description;  // 등급 설명
}
