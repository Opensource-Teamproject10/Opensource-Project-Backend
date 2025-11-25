package com.example.restaurant.service;

import com.example.restaurant.dto.ReviewRequest;
import com.example.restaurant.entity.Restaurant;
import com.example.restaurant.entity.Review;
import com.example.restaurant.entity.User;
import com.example.restaurant.repository.RestaurantRepository;
import com.example.restaurant.repository.ReviewLikeRepository;
import com.example.restaurant.repository.ReviewRepository;
import com.example.restaurant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final ReviewLikeRepository likeRepository; // ★ 추가

    public Review createReview(ReviewRequest request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        Review review = new Review();
        review.setUser(user);
        review.setRestaurant(restaurant);
        review.setRating(request.getRating());
        review.setContent(request.getContent());
        review.setVisitedDate(request.getVisitedDate());

        // 저장
        Review saved = reviewRepository.save(review);

        // 🔥 XP +100
        int newXp = user.getXp() + 100;
        user.setXp(newXp);

        // 🔥 레벨 재계산
        int newLevel = calculateLevel(newXp);
        user.setLevel(newLevel);

        // 🔥 신뢰도 재계산
        long reviewCount = reviewRepository.countByUser_Id(user.getId());
        long likeCount = likeRepository.countLikesByUserId(user.getId());

        int trustScore = calculateTrustScore(reviewCount, likeCount);
        user.setTrustScore(trustScore);

        userRepository.save(user); // 저장

        return saved;
    }

    private int calculateLevel(int xp) {
        if (xp >= 500) return 4;
        else if (xp >= 250) return 3;
        else if (xp >= 100) return 2;
        else return 1;
    }

    private int calculateTrustScore(long reviewCount, long likeCount) {
        if (reviewCount == 0) return 0;
        double score = (double) likeCount / (double) reviewCount * 100.0;
        return (int) Math.min(score, 100);
    }
}


