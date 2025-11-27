package com.example.restaurant.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class UserRegisterDto {
    private String name;
    private String email;
    private String password;

    private String preferredArea;
    private String selectedPriceRange;
    private List<String> selectedCategories;
}
