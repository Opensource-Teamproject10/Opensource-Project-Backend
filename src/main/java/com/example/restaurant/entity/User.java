package com.example.restaurant.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String password;

    private String mood = "";       // 현재 기분
    private String foodType = "";   // 선호 음식 종류 (한식, 중식 등)
    private String foodCategories;
    private String preferredArea; // 선호 지역
    private String priceRange; // 선호가격대
}
