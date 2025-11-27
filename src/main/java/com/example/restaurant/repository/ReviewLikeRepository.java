package com.example.restaurant.repository;

import com.example.restaurant.entity.ReviewLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewLikeRepository extends JpaRepository<ReviewLike, Long> {

    @Query("SELECT COUNT(l) FROM ReviewLike l JOIN l.review r WHERE r.user.id = :userId")
    long countLikesByUserId(@Param("userId") Long userId);

}
