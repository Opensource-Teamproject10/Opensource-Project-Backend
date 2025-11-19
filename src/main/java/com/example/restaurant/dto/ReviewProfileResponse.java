package com.example.restaurant.dto;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ReviewProfileResponse { // 보여줄것들만 반환
    private String name; //유저 이름
    private int level; //레벨
    private int xp; // 경험치
    private Double trustScore; // 신뢰도 점수
    private long reviewCount; //작성 리뷰수
    private long likeCount; // 받은 좋아요 총합
    private String rankName; // 등급
}
