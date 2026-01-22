package com.recipe.loader;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recipe.model.Recipe;
import com.recipe.repository.RecipeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.util.Iterator;
import java.util.Map;

@Component
public class RecipeJsonLoader {

    @Autowired
    private RecipeRepository recipeRepository;

    @PostConstruct
    public void loadJsonToDatabase() throws Exception {
        if (recipeRepository.count() > 0) {
            System.out.println("Recipes already loaded");
            return;
        }

        ObjectMapper mapper = new ObjectMapper();
        InputStream is = new ClassPathResource("US_recipes_null.json").getInputStream();
        JsonNode root = mapper.readTree(is);

        Iterator<Map.Entry<String, JsonNode>> fields = root.fields();
        int count = 0;

        while (fields.hasNext()) {
            JsonNode node = fields.next().getValue();

            try {
                Recipe recipe = new Recipe();

                recipe.setTitle(getText(node, "title"));
                recipe.setCuisine(getText(node, "cuisine"));
                recipe.setDescription(getText(node, "description"));
                recipe.setServes(getText(node, "serves"));

                recipe.setRating(parseFloat(node.get("rating")));
                recipe.setPrepTime(parseInt(node.get("prep_time")));
                recipe.setCookTime(parseInt(node.get("cook_time")));
                recipe.setTotalTime(parseInt(node.get("total_time")));

                JsonNode nutrients = node.get("nutrients");
                if (nutrients != null && !nutrients.isNull()) {
                    recipe.setNutrients(nutrients.toString());
                }

                recipeRepository.save(recipe);
                count++;
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        }

        System.out.println("Loaded " + count + " recipes");
    }

    private String getText(JsonNode node, String field) {
        JsonNode fieldNode = node.get(field);
        if (fieldNode == null || fieldNode.isNull()) {
            return null;
        }
        return fieldNode.asText();
    }

    private Integer parseInt(JsonNode node) {
        if (node == null || node.isNull()) {
            return null;
        }

        String text = node.asText();
        if (text == null || text.equalsIgnoreCase("NaN") || text.trim().isEmpty()) {
            return null;
        }

        try {
            return node.asInt();
        } catch (Exception e) {
            return null;
        }
    }

    private Float parseFloat(JsonNode node) {
        if (node == null || node.isNull()) {
            return null;
        }

        String text = node.asText();
        if (text == null || text.equalsIgnoreCase("NaN") || text.trim().isEmpty()) {
            return null;
        }

        try {
            return Float.parseFloat(text);
        } catch (Exception e) {
            return null;
        }
    }
}

