// dto/FoodRecommendationDto.java
package com.example.restaurant.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FoodRecommendationDto {
    private String name;
    private String imageUrl;
    private String FoodType;
}
