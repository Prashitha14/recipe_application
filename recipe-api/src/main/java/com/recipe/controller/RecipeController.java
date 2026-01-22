package com.recipe.controller;

import com.recipe.dto.PaginatedResponse;
import com.recipe.dto.RecipeResponse;
import com.recipe.service.RecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    @Autowired
    private RecipeService recipeService;

    @GetMapping
    public PaginatedResponse<RecipeResponse> getAllRecipes(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer limit
    ) {
        return recipeService.getAllRecipes(page, limit);
    }

    @GetMapping("/search")
    public PaginatedResponse<RecipeResponse> searchRecipes(
            @RequestParam(required = false) Map<String, String> allParams,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer limit
    ) {
        String title = null;
        String cuisine = null;
        Float minRating = null;
        Float maxRating = null;
        Integer minTotalTime = null;
        Integer maxTotalTime = null;
        Integer minCalories = null;
        Integer maxCalories = null;

        for (Map.Entry<String, String> entry : allParams.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();

            if (key.equals("page") || key.equals("limit")) {
                continue;
            }

            String fieldName;
            String operator;

            if (key.endsWith("<=")) {
                fieldName = key.substring(0, key.length() - 2);
                operator = "<=";
            } else if (key.endsWith(">=")) {
                fieldName = key.substring(0, key.length() - 2);
                operator = ">=";
            } else if (key.endsWith("<")) {
                fieldName = key.substring(0, key.length() - 1);
                operator = "<";
            } else if (key.endsWith(">")) {
                fieldName = key.substring(0, key.length() - 1);
                operator = ">";
            } else {
                fieldName = key;
                operator = "=";
            }

            fieldName = fieldName.toLowerCase().trim();

            try {
                switch (fieldName) {
                    case "title":
                        if (operator.equals("=")) {
                            title = value;
                        }
                        break;

                    case "cuisine":
                        if (operator.equals("=")) {
                            cuisine = value;
                        }
                        break;

                    case "rating":
                        Float ratingVal = Float.parseFloat(value);
                        if (operator.equals(">=") || operator.equals(">")) {
                            minRating = ratingVal;
                        } else if (operator.equals("<=") || operator.equals("<")) {
                            maxRating = ratingVal;
                        } else if (operator.equals("=")) {
                            minRating = ratingVal;
                            maxRating = ratingVal;
                        }
                        break;

                    case "total_time":
                        Integer timeVal = Integer.parseInt(value);
                        if (operator.equals(">=") || operator.equals(">")) {
                            minTotalTime = timeVal;
                        } else if (operator.equals("<=") || operator.equals("<")) {
                            maxTotalTime = timeVal;
                        } else if (operator.equals("=")) {
                            minTotalTime = timeVal;
                            maxTotalTime = timeVal;
                        }
                        break;

                    case "calories":
                        String numStr = value.replaceAll("[^0-9]", "");
                        if (!numStr.isEmpty()) {
                            Integer calVal = Integer.parseInt(numStr);
                            if (operator.equals(">=") || operator.equals(">")) {
                                minCalories = calVal;
                            } else if (operator.equals("<=") || operator.equals("<")) {
                                maxCalories = calVal;
                            } else if (operator.equals("=")) {
                                minCalories = calVal;
                                maxCalories = calVal;
                            }
                        }
                        break;
                }
            } catch (NumberFormatException e) {
                continue;
            }
        }

        return recipeService.searchRecipes(
                title, cuisine, minRating, maxRating,
                minTotalTime, maxTotalTime, minCalories, maxCalories,
                page, limit
        );
    }
}
