package com.example.restaurant.repository;

import com.example.restaurant.entity.ReviewLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewLikeRepository extends JpaRepository<ReviewLike, Long> {

    // ✔ 유저가 받은 총 좋아요 수 (JOIN 사용)
    @Query("SELECT COUNT(l) FROM Like l JOIN l.review r WHERE r.user.id = :userId")
    long countLikesByUserId(@Param("userId") Long userId);

    // ✔ 특정 유저가 특정 리뷰에 이미 좋아요 눌렀는지 확인
    boolean existsByUser_IdAndReview_Id(Long userId, Long reviewId);
}


