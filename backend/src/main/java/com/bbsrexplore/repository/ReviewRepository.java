package com.bbsrexplore.repository;

import com.bbsrexplore.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    long countByPlace_PlaceId(Long placeId);
}
