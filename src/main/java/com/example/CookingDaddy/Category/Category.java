package com.example.CookingDaddy.Category;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Category {
	private Integer id;

	@NotNull 
	@Size(min=1, max=20, message="Name must be at most 20 characters")
	private String name;
}
