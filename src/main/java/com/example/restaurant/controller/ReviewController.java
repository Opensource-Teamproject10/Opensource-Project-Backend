package com.example.restaurant.controller;

import com.example.restaurant.dto.ReviewRequest;
import com.example.restaurant.dto.ReviewResponse;
import com.example.restaurant.entity.Review;
import com.example.restaurant.entity.UserRank;
import com.example.restaurant.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    // ⭐⭐ 리뷰 저장 (엔티티 대신 DTO 반환) ⭐⭐
    @PostMapping
    public ResponseEntity<ReviewResponse> createReview(@RequestBody ReviewRequest request) {
        // Service에서 Review 엔티티를 저장/업데이트
        Review review = reviewService.createReview(request);

        // 엔티티를 DTO로 변환하여 반환 (직렬화 오류 방지)
        return ResponseEntity.ok(convertToResponseDto(review));
    }

    /** 리뷰 상세 조회 */
    @GetMapping("/{reviewId}")
    public ResponseEntity<ReviewResponse> getReview(@PathVariable Long reviewId) {
        Review review = reviewService.getReviewById(reviewId);
        return ResponseEntity.ok(convertToResponseDto(review));
    }

    // ⭐⭐ 유저의 전체 리뷰 조회 (List<DTO> 반환) ⭐⭐
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReviewResponse>> getUserReviews(@PathVariable Long userId) {
        List<Review> reviews = reviewService.getUserReviews(userId);

        // List<Review>를 List<ReviewResponse>로 변환
        List<ReviewResponse> responses = reviews.stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // ⭐⭐ 유저 + 레스토랑으로 리뷰 하나 찾기 (DTO 반환) ⭐⭐
    @GetMapping("/user/{userId}/restaurant/{restaurantId}")
    public ResponseEntity<ReviewResponse> getUserRestaurantReview(
            @PathVariable Long userId,
            @PathVariable Long restaurantId
    ) {
        Review review = reviewService.getReviewByUserAndRestaurant(userId, restaurantId);

        // 리뷰가 없는 경우 404를 반환하거나 null 대신 빈 응답을 반환할 수 있도록 처리
        if (review == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertToResponseDto(review));
    }

    /** 💡 Review 엔티티를 ReviewResponse DTO로 변환하는 헬퍼 메서드 */
    private ReviewResponse convertToResponseDto(Review review) {
        var user = review.getUser();
        var restaurant = review.getRestaurant();

        // user, restaurant, rank가 null인지 확인 (Service에서 처리되어야 하지만 안전하게 재확인)
        if (user == null || restaurant == null) {
            throw new RuntimeException("Review entity has null User or Restaurant reference.");
        }

        // 지연 로딩 문제 해결 및 안전한 널 체크 포함
        UserRank rank = user.getRank();

        return new ReviewResponse(
                review.getId(),
                user.getId(),
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getImageUrl(),
                review.getRating(),
                review.getContent(),
                review.getVisitedDate(),
                review.getLikes(),
                review.getCreatedAt(),
                // 랭크 정보가 null일 경우 안전하게 기본값 사용
                rank != null ? rank.getRankName() : "Unranked",
                rank != null ? rank.getDescription() : "아직 등급이 없습니다.",
                rank != null ? rank.getIconUrl() : null
        );
    }
}