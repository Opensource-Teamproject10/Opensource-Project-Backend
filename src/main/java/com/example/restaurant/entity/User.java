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

    // 리뷰 페이지에서의 추가 - 명시적 초기값 설정 (가장 중요)
    private int level = 0; // 등급
    private int xp = 0; // 현재 경험치
    private int reviewCount = 0; // 작성한 리뷰 수
    private int likeCount = 0;   // 받은 좋아요 수
    private int trustScore = 0; // 현재 신뢰도 점수

    @ManyToOne(fetch = FetchType.LAZY) // 1 : N로 매핑해줌
    @JoinColumn(name = "rank_id")
    // 외래키를 참조할것임, User는 1개의 UserRank를 가지므로 User가 다수
    private UserRank rank; //랭킹
}
