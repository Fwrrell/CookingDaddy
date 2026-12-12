package com.example.CookingDaddy.Recipe;
import  java.util.Optional;

public interface RecipeContentRepo {
    Optional<Recipe>findbyID(int id);
    
}
   