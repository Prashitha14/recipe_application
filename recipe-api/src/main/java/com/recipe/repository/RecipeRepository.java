package com.recipe.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.recipe.model.Recipe;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    @Query("SELECT r FROM Recipe r WHERE " +
           "(:title IS NULL OR LOWER(r.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
           "(:cuisine IS NULL OR LOWER(r.cuisine) = LOWER(:cuisine)) AND " +
           "(:minRating IS NULL OR r.rating >= :minRating) AND " +
           "(:maxRating IS NULL OR r.rating <= :maxRating) AND " +
           "(:minTotalTime IS NULL OR r.totalTime >= :minTotalTime) AND " +
           "(:maxTotalTime IS NULL OR r.totalTime <= :maxTotalTime)")
    Page<Recipe> searchRecipes(
            @Param("title") String title,
            @Param("cuisine") String cuisine,
            @Param("minRating") Float minRating,
            @Param("maxRating") Float maxRating,
            @Param("minTotalTime") Integer minTotalTime,
            @Param("maxTotalTime") Integer maxTotalTime,
            Pageable pageable
    );
}

