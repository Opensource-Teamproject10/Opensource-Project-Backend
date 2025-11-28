package com.example.restaurant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Schema(description = "AI 추천 음식 DTO")
public class FoodRecommendationDto {

    @Schema(description = "음식 이름")
    private String foodName;

    @Schema(description = "음식 이미지 URL")
    private String imageUrl;

    @Schema(description = "음식 카테고리 (예: 한식, 일식, 중식)")
    private String foodType;
}
