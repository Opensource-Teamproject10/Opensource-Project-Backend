package com.example.restaurant.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ReviewProfileResponse {

    private String name;      // 사용자 이름
    private int level;        // 레벨
    private int xp;           // 경험치
    private int trustScore;   // 신뢰도(정수 %)
    private long reviewCount; // 작성 리뷰 수
    private long likeCount;   // 받은 좋아요 수
    private String rankName;  // 등급 이름
}
