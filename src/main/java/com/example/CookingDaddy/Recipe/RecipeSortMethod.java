package com.example.CookingDaddy.Recipe;

import java.util.ArrayList;
import java.util.List;

public enum RecipeSortMethod {
	NEWEST,
	POPULAR,
	ALPHABETICAL;

	public String toSQLString() {
		switch (this) {
		case NEWEST:
			return "ORDER BY r.CreatedAt DESC";
		case POPULAR:
			return "ORDER BY (COALESCE(v.upvotes, 0) - COALESCE(v.downvotes, 0)) DESC";
		case ALPHABETICAL:
			return "ORDER BY r.Title ASC";
		default:
			return "";
		}
	}

	public static List<String> names() {
		List<String> names = new ArrayList<>();
		for (RecipeSortMethod m : values()) {
			names.add(m.name());
		}

		return names;
	}
}
