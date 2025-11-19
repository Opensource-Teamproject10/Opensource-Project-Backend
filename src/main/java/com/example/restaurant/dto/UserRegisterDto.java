package com.example.restaurant.dto;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class UserRegisterDto {
    private String name;
    private String email;
    private String password;
}
