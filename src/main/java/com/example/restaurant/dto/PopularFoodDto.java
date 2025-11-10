package com.example.restaurant.dto;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class PopularFoodDto {
    private String foodName;
    private Long count;
}
