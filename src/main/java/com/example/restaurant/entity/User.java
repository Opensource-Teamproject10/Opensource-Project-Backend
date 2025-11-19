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

    private String mood;       // 현재 기분
    private String foodType;   // 선호 음식 종류 (한식, 중식 등)

    // 리뷰 페이지에서의 추가
    private int level; // 등급
    private int xp; // 현재 경험치
    private Double trustScore; // 현재 신뢰도 점수
    @ManyToOne(fetch = FetchType.LAZY) // 1 : N로 매핑해줌
    @JoinColumn(name = "rank_id")
    // 외래키를 참조할것임, User는 1개의 UserRank를 가지므로 User가 다수
    private UserRank rank; //랭킹

}
