package com.example.CookingDaddy.Recipe;

import java.time.Duration;
import java.util.List;

import com.example.CookingDaddy.Category.Category;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor 
@AllArgsConstructor
public class Recipe {
	private Integer ID;

	@NotNull
	@Size(min=1, max=100, message="Title must be between 1 - 100 characters")
	private String title;

	@NotNull 
	private String imagepath;

	@NotNull
	@Size(min=1, max=700, message="Description must be between 1 - 700 characters")
	private String description;

	@NotNull
	@Size(min=1, max=500, message="Ingredients must be between 1 - 500 characters")
	private String ingredients;

	@NotNull
	@Size(min=1, max=500, message="Ingredients must be between 1 - 500 characters")
	private String instruction;

	@NotNull
	private Duration duration;

	@NotNull
	private Integer userID;

	@NotNull 
	private String username;

	private List<Category> categories;

	@NotNull
	private Integer upvotes;

	@NotNull
	private Integer downvotes;

	public String durationString() {
		return String.format("%02d:%02d", duration.toHours(), duration.toMinutesPart());
	}
}
