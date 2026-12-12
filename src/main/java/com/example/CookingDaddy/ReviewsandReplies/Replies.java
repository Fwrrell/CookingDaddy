package com.example.CookingDaddy.ReviewsandReplies;




import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Replies {
    Integer ID;
    Integer UserId;
    String comment;
    String username;
    Integer ReviewId;
}