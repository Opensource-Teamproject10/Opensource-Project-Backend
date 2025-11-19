package com.example.restaurant.dto;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class UserProfileDto {
    private Long id;
    private String mood;
    private String foodType;
}
