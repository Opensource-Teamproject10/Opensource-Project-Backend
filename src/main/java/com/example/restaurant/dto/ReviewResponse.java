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

    private String restaurantName;      // ⭐ 추가
    private String restaurantImageUrl;  // ⭐ 선택

    private Integer rating;
    private String content;
    private String visitedDate;
    private Integer likes;
    private LocalDateTime createdAt;

    // ⭐ 등급 정보 추가
    private String rankName;
    private String rankDescription;
    private String rankIcon;
}
