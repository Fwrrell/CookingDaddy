package com.example.CookingDaddy.Recipe;

import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RecipeFilter {
	private String search;
	private List<Integer> categoryIDs;
	private Integer limit;
	private Integer offset;
	private RecipeSortMethod recipeSortMethod;
	private Integer userID;
	private Integer bookmarkedBy;
}
