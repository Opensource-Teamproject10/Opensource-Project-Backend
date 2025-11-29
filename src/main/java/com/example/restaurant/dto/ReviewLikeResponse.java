package com.example.restaurant.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ReviewLikeResponse {
    private Long id;
    private Long restaurantId;
    private String restaurantName;
    private String restaurantCategory;
    private String restaurantAddress;
}

