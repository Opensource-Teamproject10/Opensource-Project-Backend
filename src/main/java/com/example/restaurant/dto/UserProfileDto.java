package com.example.restaurant.dto;

import lombok.*;
import java.util.List;

@Data
public class UserProfileDto {
    private String mood;
    private String foodType;
    private String region;  // ⭐ 추가
}

