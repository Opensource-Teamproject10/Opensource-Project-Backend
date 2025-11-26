package com.example.restaurant.controller;

import com.example.restaurant.dto.ReviewRequest;
import com.example.restaurant.dto.ReviewResponse;
import com.example.restaurant.entity.Review;
import com.example.restaurant.repository.ReviewRepository;
import com.example.restaurant.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final ReviewRepository reviewRepository;

    // 1) 리뷰 등록
    @PostMapping
    public ResponseEntity<Void> createReview(@RequestBody ReviewRequest request) {
        reviewService.createReview(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // 2) 특정 유저 + 특정 식당 리뷰 조회 (단일)
    @GetMapping("/user/{userId}/restaurant/{restaurantId}")
    public ResponseEntity<ReviewResponse> getUserReview(
            @PathVariable Long userId,
            @PathVariable Long restaurantId) {

        return reviewRepository.findByUser_IdAndRestaurant_Id(userId, restaurantId)
                .map(review -> {
                    ReviewResponse dto = new ReviewResponse(
                            review.getId(),
                            review.getUser().getId(),
                            review.getRestaurant().getId(),
                            review.getRating(),
                            review.getContent(),
                            review.getVisitedDate(),
                            review.getLikes(),
                            review.getCreatedAt()
                    );
                    return ResponseEntity.ok(dto);
                })
                .orElse(ResponseEntity.ok(null));
    }

    // ⭐ 3) 특정 유저의 전체 리뷰 목록 (반드시 DTO로 변환!)
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReviewResponse>> getUserReviews(@PathVariable Long userId) {

        List<Review> reviews = reviewRepository.findByUser_Id(userId);

        List<ReviewResponse> dtos = reviews.stream()
                .map(r -> new ReviewResponse(
                        r.getId(),
                        r.getUser().getId(),
                        r.getRestaurant().getId(),
                        r.getRating(),
                        r.getContent(),
                        r.getVisitedDate(),
                        r.getLikes(),
                        r.getCreatedAt()
                ))
                .toList();

        return ResponseEntity.ok(dtos);
    }

}
