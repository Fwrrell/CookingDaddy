package com.example.CookingDaddy.ReviewsandReplies;



import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data 
@AllArgsConstructor 
public class Reviews {
    Integer ID;
     Integer UserId;
     Integer RecipeID;
     String username;
     String comment;
     List<Replies> replies = new ArrayList<>();
}
