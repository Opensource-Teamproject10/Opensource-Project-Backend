package com.example.restaurant.controller;

import com.example.restaurant.dto.ReviewProfileResponse;
import com.example.restaurant.service.ReviewProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/review-profile")
public class ReviewProfileController {

    private final ReviewProfileService reviewProfileService;

    @GetMapping("/{userId}")
    public ReviewProfileResponse getReviewProfile(@PathVariable Long userId) {
        return reviewProfileService.getReviewProfile(userId);
    }
}
