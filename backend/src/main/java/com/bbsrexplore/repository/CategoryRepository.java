package com.bbsrexplore.repository;

import com.bbsrexplore.dto.CategoryDto;
import com.bbsrexplore.entity.Category;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CategoryRepository extends JpaRepository<Category, Integer> {

    @Query("""
            select new com.bbsrexplore.dto.CategoryDto(c.categoryId, c.categoryName, c.description, count(p))
            from Category c
            left join Place p on p.category = c and p.active = true
            group by c.categoryId, c.categoryName, c.description
            order by c.categoryName
            """)
    List<CategoryDto> findAllWithPlaceCount();
}
