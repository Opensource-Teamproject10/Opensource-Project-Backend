package com.example.restaurant.controller;

import com.example.restaurant.dto.ReviewLikeResponse;
import com.example.restaurant.entity.ReviewLike;
import com.example.restaurant.repository.ReviewLikeRepository;
import com.example.restaurant.repository.RestaurantRepository;
import com.example.restaurant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/review-likes")
public class ReviewLikeController {

    private final ReviewLikeRepository reviewLikeRepository;
    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;

    /** ❤️ 좋아요 하기 */
    @PostMapping
    public ResponseEntity<?> likeRestaurant(@RequestBody Map<String, Object> body) {

        Long userId = Long.valueOf(body.get("userId").toString());
        Long restaurantId = Long.valueOf(body.get("restaurantId").toString());
        String reviewText = body.containsKey("reviewText") ? body.get("reviewText").toString() : null;
        int likedIndex = body.containsKey("likedIndex") ? Integer.parseInt(body.get("likedIndex").toString()) : -1;

        if (reviewLikeRepository.existsByUser_IdAndRestaurant_Id(userId, restaurantId)) {
            return ResponseEntity.badRequest().body("이미 좋아요한 식당입니다.");
        }

        var like = new ReviewLike();
        like.setUser(userRepository.findById(userId).orElseThrow());
        like.setRestaurant(restaurantRepository.findById(restaurantId).orElseThrow());
        like.setReviewText(reviewText);
        like.setLikedIndex(likedIndex);

        reviewLikeRepository.save(like);
        return ResponseEntity.ok("좋아요 저장 완료!");
    }

    /** 💔 좋아요 취소 */
    @DeleteMapping
    public ResponseEntity<?> unlike(@RequestBody Map<String, Long> body) {
        Long userId = body.get("userId");
        Long restaurantId = body.get("restaurantId");
        reviewLikeRepository.deleteByUser_IdAndRestaurant_Id(userId, restaurantId);
        return ResponseEntity.ok("좋아요 취소 완료!");
    }

    /** ⭐ 좋아요한 식당 목록 DTO로 반환 */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReviewLikeResponse>> getLikedRestaurants(@PathVariable Long userId) {

        List<ReviewLikeResponse> dtos = reviewLikeRepository.findByUser_Id(userId)
                .stream()
                .map(l -> new ReviewLikeResponse(
                        l.getId(),
                        l.getRestaurant().getId(),
                        l.getRestaurant().getName(),
                        l.getRestaurant().getCategory(),
                        l.getRestaurant().getAddress()
                ))
                .toList();

        return ResponseEntity.ok(dtos);
    }
}
