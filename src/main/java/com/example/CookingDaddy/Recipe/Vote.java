package com.example.CookingDaddy.Recipe;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Vote {

    private String UserID;
   private String RecipeID;
    private  VoteType type;
}
