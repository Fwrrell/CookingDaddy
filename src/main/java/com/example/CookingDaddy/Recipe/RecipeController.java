package com.example.CookingDaddy.Recipe;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.CookingDaddy.Category.JdbcCategoryRepository;
import com.example.CookingDaddy.ReviewsandReplies.JdbcReviewRepliesRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RecipeController {
	@Autowired
	private JdbcRecipeContentRepository jdbcRecipeContentRepository;

	@Autowired
	private JdbcCategoryRepository jdbcCategoryrepository;

	@Autowired
	private JdbcReviewRepliesRepository jdbcReviewRepliesRepository;

	@Autowired
	private JdbcBookmarkRepository jdbcBookmarkRepository;

	@Autowired
	private JdbcVoteRepository jdbcVoteRepository;

	@GetMapping("/recipe/{id}")
	public String showrecipepage(@PathVariable("id") int id, Model model, HttpSession session) {

		String loggedinuser = (String) session.getAttribute("username");
		VoteType vote = null;
		Integer userID = (Integer) session.getAttribute("userID");
		Recipe recipe = jdbcRecipeContentRepository.findbyID(id).orElseThrow();
		if (userID == null) {
			return "redirect:/login";
		}

		List<String> step = new ArrayList<>();
		if (recipe.getInstruction() != null) {
			for (String item : recipe.getInstruction().split(",")) {
				String bersih = item.strip();
				if (!bersih.isEmpty()) {
					step.add(bersih);
				}
			}
		}
		List<String> ingredient = new ArrayList<>();
		if (recipe.getIngredients() != null) {
			for (String item : recipe.getIngredients().split(",")) {
				String bersih = item.strip();
				if (!bersih.isEmpty()) {
					ingredient.add(bersih);
				}
			}
		}
		if (userID != null) {
			vote = jdbcVoteRepository.findVoteType(userID, id).orElse(null);
		}

		model.addAttribute("recipe", recipe);
		model.addAttribute("comment", jdbcReviewRepliesRepository.showReviewsandRepliesbyID(id));
		model.addAttribute("title", recipe);
		model.addAttribute("authorname", recipe);
		model.addAttribute("steps", step);
		model.addAttribute("ingredients", ingredient);
		model.addAttribute("category", jdbcCategoryrepository.findCategoriesByRecipeId(id));
		model.addAttribute("upvoted", vote == VoteType.UPVOTE);
		model.addAttribute("downvoted", vote == VoteType.DOWNVOTE);
		model.addAttribute("bookmarked", userID != null && jdbcBookmarkRepository.isbookmark(userID, id));
		return "Recipe";

	}

	@PostMapping("/recipe/{id}/bookmark")
	public String dobookmark(@PathVariable("id") Integer id, HttpSession session) {
		Integer userID = (Integer) session.getAttribute("userID");

		if (userID == null) {
			return "redirect:/login";
		}
		Integer hasil = 0; // menyimpan baris yg berubah
		if (jdbcBookmarkRepository.isbookmark(userID, id)) {
			hasil = jdbcBookmarkRepository.deletebookmark(userID, id);
		} else {

			hasil = jdbcBookmarkRepository.addbookmark(userID, id);
		}
		return "redirect:/recipe/" + id;
	}

	@PostMapping("/recipe/{id}/vote")
	public String dovote(@PathVariable("id") Integer id, @RequestParam("type") String type, HttpSession session) {
		Integer userID = (Integer) session.getAttribute("userID");

		jdbcVoteRepository.saveorupdate(userID, id, type);
		return "redirect:/recipe/" + id;
	}

	@GetMapping("/addrecipe")
	public String showtambahresep(Model model) {
		try {
			model.addAttribute("categories", jdbcCategoryrepository.findAll());
		} catch (Exception e) {
			System.err.println(e.getMessage());
		}
		return "tambah_resep";
	}

	// untuk menambah resep baru (html tambah-resep)
	@PostMapping("/addrecipe/add")
	public String addnewrecipe(@RequestParam("image") String pathurl, @RequestParam("title") String title,
			@RequestParam(value = "description") String description,
			@RequestParam("ingredients") List<String> ingredient,
			@RequestParam("cookTime") String lamamemasak,
			@RequestParam("steps") List<String> step,
			@RequestParam(name = "categories", required = false) List<Integer> categoryID,
			HttpSession session) {

		List<String> stepBersih = new ArrayList<>();
		for (String item : step) {
			String bersih = item.strip();
			if (!bersih.isEmpty()) {
				stepBersih.add(bersih);
			}
		}

		List<String> bahanBersih = new ArrayList<>();
		for (String item : ingredient) {
			String bersih = item.strip();
			if (!bersih.isEmpty()) {
				bahanBersih.add(bersih);
			}
		}

		String gabunganstep = String.join(", ", stepBersih);
		String gabunganbahan = String.join(", ", bahanBersih);

		String usernameloggedin = (String) session.getAttribute("username");
		if (usernameloggedin == null) {
			return "redirect:/login";
		}

		Integer loggedinID = (Integer) session.getAttribute("userID");

		String[] timeSplit = lamamemasak.split(":");
		int hours = Integer.parseInt(timeSplit[0]);
		int minutes = Integer.parseInt(timeSplit[1]);
		Duration duration = Duration.ofHours(hours).plusMinutes(minutes);

		Recipe recipe = new Recipe();
		recipe.setTitle(title);
		recipe.setImagepath(pathurl);
		recipe.setDescription(description);
		recipe.setIngredients(gabunganbahan);
		recipe.setInstruction(gabunganstep);
		recipe.setDuration(duration);
		recipe.setUserID(loggedinID);
		recipe.setUsername(usernameloggedin);


		Integer recipeid = jdbcRecipeContentRepository.save(recipe);

		if (categoryID != null) {
			for (Integer selectedcategoryid : categoryID) {
				Integer category = jdbcCategoryrepository.addCategoryToRecipe(recipeid, selectedcategoryid);
			}
		}

		return "redirect:/recipe/" + recipeid;
	}

}
