package com.example.restaurant.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "사용자 ID")
    private Long id;

    @Schema(description = "이름")
    private String name;

    @Schema(description = "이메일")
    private String email;

    @Schema(description = "비밀번호")
    private String password;

    @Schema(description = "선호 지역")
    private String region;

    @Schema(description = "선호 가격대")
    private String pricePreference;

    @ElementCollection(fetch = FetchType.EAGER)
    @Schema(description = "선호 음식 카테고리 리스트")
    private List<String> favoriteFoodCategories;

    @Schema(description = "최근 선택한 기분")
    private String mood;
}
