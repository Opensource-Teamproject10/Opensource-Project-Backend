package com.example.restaurant.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ReviewProfileResponse {

    private String name;
    private int xp;
    private int trustScore;
    private long reviewCount;
    private long likeCount;

    private String rankName;
    private String rankDescription;
    private String rankIcon;
}
