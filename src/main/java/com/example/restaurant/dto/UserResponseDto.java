package com.example.restaurant.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDto {

    private Long id;
    private String name;
    private String email;

    private String mood;
    private String foodType;
    private String region;

    // ⭐ 새로 추가 (Rank 정보)
    private int xp;                 // 사용자 경험치
    private String rankName;        // 예: Bronze, Silver, Gold, Platinum, Unranked
    private String rankDescription; // 예: "활동을 시작해보세요!"
    private String rankIcon;        // rank 아이콘 URL (DB의 icon_url)
}
