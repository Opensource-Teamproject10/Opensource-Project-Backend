package com.example.restaurant.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class UserFoodLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;       // 어떤 사용자인지
    private String mood;       // 당시의 기분
    private String foodName;   // 클릭한 음식
    private String region;     // 검색 지역
    private LocalDateTime createdAt; // 언제 검색했는지
}
