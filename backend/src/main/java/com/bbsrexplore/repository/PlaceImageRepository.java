package com.bbsrexplore.repository;

import com.bbsrexplore.entity.PlaceImage;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaceImageRepository extends JpaRepository<PlaceImage, Long> {

    @EntityGraph(attributePaths = "place")
    List<PlaceImage> findByPlace_PlaceIdInAndPrimaryTrue(Collection<Long> placeIds);

    List<PlaceImage> findByPlace_PlaceIdOrderByPrimaryDescImageIdAsc(Long placeId);
}
