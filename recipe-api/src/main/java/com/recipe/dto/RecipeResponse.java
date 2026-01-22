package com.recipe.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recipe.model.Recipe;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class RecipeResponse {
    private Long id;
    private String title;
    private String cuisine;
    private Float rating;
    private Integer prep_time;
    private Integer cook_time;
    private Integer total_time;
    private String description;
    private Object nutrients;
    private String serves;

    public RecipeResponse() {
    }

    public RecipeResponse(Recipe recipe) {
        this.id = recipe.getId();
        this.title = recipe.getTitle();
        this.cuisine = recipe.getCuisine();
        this.rating = recipe.getRating();
        this.prep_time = recipe.getPrepTime();
        this.cook_time = recipe.getCookTime();
        this.total_time = recipe.getTotalTime();
        this.description = recipe.getDescription();
        this.serves = recipe.getServes();

        if (recipe.getNutrients() != null && !recipe.getNutrients().trim().isEmpty()) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                this.nutrients = mapper.readValue(recipe.getNutrients(), Object.class);
            } catch (Exception e) {
                this.nutrients = null;
            }
        }
    }
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCuisine() {
        return cuisine;
    }

    public void setCuisine(String cuisine) {
        this.cuisine = cuisine;
    }

    public Float getRating() {
        return rating;
    }

    public void setRating(Float rating) {
        this.rating = rating;
    }

    public Integer getPrep_time() {
        return prep_time;
    }

    public void setPrep_time(Integer prep_time) {
        this.prep_time = prep_time;
    }

    public Integer getCook_time() {
        return cook_time;
    }

    public void setCook_time(Integer cook_time) {
        this.cook_time = cook_time;
    }

    public Integer getTotal_time() {
        return total_time;
    }

    public void setTotal_time(Integer total_time) {
        this.total_time = total_time;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Object getNutrients() {
        return nutrients;
    }

    public void setNutrients(Object nutrients) {
        this.nutrients = nutrients;
    }

    public String getServes() {
        return serves;
    }

    public void setServes(String serves) {
        this.serves = serves;
    }
}
