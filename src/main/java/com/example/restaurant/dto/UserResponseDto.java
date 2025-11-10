package com.example.restaurant.dto;

import lombok.*;
import java.util.List;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class UserResponseDto {
    private Long id;
    private String name;
    private String email;
    private String region;
    private String pricePreference;
    private List<String> favoriteFoodCategories;
    private String mood;
    private String lastFoodType;
}
