package com.recipe.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recipe.dto.PaginatedResponse;
import com.recipe.dto.RecipeResponse;
import com.recipe.model.Recipe;
import com.recipe.repository.RecipeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecipeService {

    @Autowired
    private RecipeRepository recipeRepository;

    private ObjectMapper mapper = new ObjectMapper();

    public PaginatedResponse<RecipeResponse> getAllRecipes(Integer page, Integer limit) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (limit == null || limit < 1) {
            limit = 10;
        }

        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by(Sort.Direction.DESC, "rating"));
        Page<Recipe> recipePage = recipeRepository.findAll(pageable);

        List<RecipeResponse> responses = recipePage.getContent().stream()
                .map(RecipeResponse::new)
                .collect(Collectors.toList());

        return new PaginatedResponse<>(page, limit, recipePage.getTotalElements(), responses);
    }

    public PaginatedResponse<RecipeResponse> searchRecipes(
            String title, String cuisine,
            Float minRating, Float maxRating,
            Integer minTotalTime, Integer maxTotalTime,
            Integer minCalories, Integer maxCalories,
            Integer page, Integer limit
    ) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (limit == null || limit < 1) {
            limit = 10;
        }

        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by(Sort.Direction.DESC, "rating"));
        Page<Recipe> recipePage = recipeRepository.searchRecipes(
                title, cuisine, minRating, maxRating, minTotalTime, maxTotalTime, pageable
        );

        List<Recipe> recipes = recipePage.getContent();
        if (minCalories != null || maxCalories != null) {
            recipes = recipePage.getContent().stream()
                    .filter(r -> matchesCalories(r, minCalories, maxCalories))
                    .collect(Collectors.toList());
        }

        List<RecipeResponse> responses = recipes.stream()
                .map(RecipeResponse::new)
                .collect(Collectors.toList());

        long total = (minCalories != null || maxCalories != null) 
                ? recipes.size() 
                : recipePage.getTotalElements();

        return new PaginatedResponse<>(page, limit, total, responses);
    }

    private boolean matchesCalories(Recipe recipe, Integer minCal, Integer maxCal) {
        if (recipe.getNutrients() == null || recipe.getNutrients().trim().isEmpty()) {
            return false;
        }

        try {
            JsonNode nutrients = mapper.readTree(recipe.getNutrients());
            JsonNode calNode = nutrients.get("calories");
            
            if (calNode == null || calNode.isNull()) {
                return false;
            }

            String calStr = calNode.asText();
            String numStr = calStr.replaceAll("[^0-9]", "");
            if (numStr.isEmpty()) {
                return false;
            }

            int calories = Integer.parseInt(numStr);

            if (minCal != null && calories < minCal) {
                return false;
            }
            if (maxCal != null && calories > maxCal) {
                return false;
            }

            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
