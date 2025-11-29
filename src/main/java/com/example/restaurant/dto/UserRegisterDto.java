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

    // 엔티티와 통일
    private String preferredArea; // JSON key: preferredArea -> Entity field: region
    private String selectedPriceRange; // JSON key: selectedPriceRange -> Entity field: pricePreference
    private List<String> selectedCategories; // JSON key: selectedCategories -> Entity field: favoriteFoodCategories
}