package com.example.restaurant.service;

import com.example.restaurant.dto.ReviewProfileResponse;
import com.example.restaurant.entity.User;
import com.example.restaurant.repository.ReviewLikeRepository;
import com.example.restaurant.repository.ReviewRepository;
import com.example.restaurant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReviewProfileService {

    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;
    private final ReviewLikeRepository likeRepository;


    private int calculateTrustScore(long reviewCount, long likeCount) {
        int score = (int)(reviewCount * 5 + likeCount * 2);
        return Math.min(score, 100); // 100% 제한
    }

    public ReviewProfileResponse getReviewProfile(Long userId) {

        // 유저 조회
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "유저를 찾을 수 없습니다. id=" + userId));

        // 리뷰 개수
        long reviewCount = reviewRepository.countByUser_Id(userId);

        // 좋아요 개수
        long likeCount = likeRepository.countLikesByUserId(userId);

        // 랭킹명 (null 방지)
        String rankName = (user.getRank() != null)
                ? user.getRank().getRankName()
                : "Unranked";

        // DTO 생성
        int trustScore = calculateTrustScore(reviewCount, likeCount);

        return new ReviewProfileResponse(
                user.getName(),
                user.getLevel(),
                user.getXp(),
                trustScore,
                reviewCount,
                likeCount,
                rankName
        );



    }
}
