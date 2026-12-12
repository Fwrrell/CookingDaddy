package com.example.CookingDaddy.Recipe;
import java.time.Duration;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Recipe {
    private  Integer ID;
    private  String  title;

    private String imagepath;

    private String Description;

    private  String Ingredients;

    private  String instruction;

    private String duration;

    private  Integer UserID;
    private  String authorname;
}
