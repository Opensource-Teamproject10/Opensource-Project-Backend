package com.example.restaurant.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ReviewResponse {
    private Long id;
    private Long userId;
    private Long restaurantId;
    private Integer rating;
    private String content;
    private String visitedDate;
    private Integer likes;
    private LocalDateTime createdAt;
}
