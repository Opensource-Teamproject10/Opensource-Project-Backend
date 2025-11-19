package com.example.restaurant.repository;

import com.example.restaurant.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    // 특정 유저가 작성한 리뷰 수를 기준으로
    long countByUser_Id(Long userId);
}

