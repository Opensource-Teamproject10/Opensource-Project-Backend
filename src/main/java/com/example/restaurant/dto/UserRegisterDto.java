package com.example.restaurant.dto;

import lombok.*;
import java.util.List;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRegisterDto {
    private String name;
    private String email;
    private String password;

    private String preferredArea;
    private String selectedPriceRange;
    private List<String> selectedCategories;
}
