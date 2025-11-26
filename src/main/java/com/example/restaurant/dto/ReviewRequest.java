package com.example.restaurant.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ReviewRequest {
    private Long userId;
    private Long restaurantId;
    private int rating;
    private String content;
    private String visitedDate;
}
