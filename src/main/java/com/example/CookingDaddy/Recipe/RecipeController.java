package com.example.CookingDaddy.Recipe;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.example.CookingDaddy.Category.Category;
import com.example.CookingDaddy.Category.JdbcCategoryRepository;
import com.example.CookingDaddy.ReviewsandReplies.JdbcReviewRepliesRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.GetMapping;
// TODO Image hanya baru bisa .jpg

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
        Integer userID = (Integer) session.getAttribute("userID");
        if (userID == null) {
            return "redirect:/login";
        }

        Recipe recipe = jdbcRecipeContentRepository.findbyId(id).orElseThrow();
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

        VoteType vote = jdbcVoteRepository.findVoteType(userID, id).orElse(null);

        model.addAttribute("recipe", recipe);
        model.addAttribute("comment", jdbcReviewRepliesRepository.showReviewsandRepliesbyID(id));
        model.addAttribute("title", recipe);
        model.addAttribute("imagepath", recipe);
        model.addAttribute("authorname", recipe);
        model.addAttribute("steps", step);
        model.addAttribute("ingredients", ingredient);
        model.addAttribute("category", jdbcCategoryrepository.findCategoriesByRecipeId(id));
        model.addAttribute("upvoted", vote == VoteType.UPVOTE);
        model.addAttribute("downvoted", vote == VoteType.DOWNVOTE);
        model.addAttribute("bookmarked", userID != null && jdbcBookmarkRepository.isbookmark(userID, id));
        return "recipe";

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

        if (userID == null) {
            return "redirect:/login";
        }
        jdbcVoteRepository.saveorupdate(userID, id, type);
        return "redirect:/recipe/" + id;
    }

    // untuk menambah resep baru (html tambah-resep)
    @PostMapping("/addrecipe/add")
    public String addnewrecipe(@RequestParam("image") MultipartFile file, @RequestParam("title") String title,
            @RequestParam(value = "description") String description,
            @RequestParam("ingredients") List<String> ingredient,
            @RequestParam("cookTime") String lamamemasak,
            @RequestParam("steps") List<String> step,
            @RequestParam(name = "categories", required = false) List<Integer> categoryID,
            HttpSession session) throws IOException {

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

        Path folder = Path.of("src/main/resources/static/uploads");
        String pathurl = "/assets/default-recipe.jpg";
        Files.createDirectories(folder);
        if (!file.isEmpty()) {
            // Di dalam proses upload:
            String namaFile = UUID.randomUUID().toString() + ".jpg";// biar tidak bentrok nama file
            Path tujuan = folder.resolve(namaFile); // menggabungkan path dengan namafiles
            Files.copy(file.getInputStream(), tujuan); // pemrosesan transfer file biner ke folder
            pathurl = "/uploads/" + namaFile;
        }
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

    // comment
    @PostMapping("/recipe/{id}/comments")
    public String addcomment(@PathVariable("id") int id, @RequestParam("comment") String comment, HttpSession session,
            RedirectAttributes redirectAttributes) {
        Integer userID = (Integer) session.getAttribute("userID");
        if (userID == null) {
            return "redirect:/login";
        }
        String text = comment.strip();
        if (text.isEmpty() || text.length() > 250) {
            redirectAttributes.addFlashAttribute("commenterror",
                    "Komentar tidak boleh kosong atau lebih dari 250 karakter");
            return "redirect:/recipe/" + id;
        }

        jdbcReviewRepliesRepository.addReview(id, userID, text);
        return "redirect:/recipe/" + id;

    }

    @PostMapping("/recipe/{recipeId}/reviews/{reviewId}/replies")
    public String addReply(@PathVariable("recipeId") int recipeId,
            @PathVariable("reviewId") int reviewId,
            @RequestParam("comment") String comment,
            HttpSession session, RedirectAttributes redirectAttributes) {
        Integer userID = (Integer) session.getAttribute("userID");
        if (userID == null) {
            return "redirect:/login";
        }
        String text = comment.strip();
        if (text.isEmpty() || text.length() > 250) {
            redirectAttributes.addFlashAttribute("commenterror",
                    "Balasan tidak valid");
            return "redirect:/recipe/" + recipeId + "#review-" + reviewId;
        }

        int diubah = jdbcReviewRepliesRepository.addReply(recipeId, reviewId, userID, comment);
        if (diubah == 0) {
            redirectAttributes.addFlashAttribute("commentnotfound", "Komentar tidak ditemukan");
            return "redirect:/recipe/" + recipeId;
        }

        return "redirect:/recipe/" + recipeId + "#review-" + reviewId;
    }

    @GetMapping("/recipe/{id}/edit")
    public String editPage(@PathVariable int id, Model model, HttpSession httpSession) {
        Integer userID = (Integer) httpSession.getAttribute("userID");

        if (userID == null) {
            return "redirect:/login";
        }

        Recipe recipe = jdbcRecipeContentRepository.findbyId(id).orElseThrow();

        if (!Objects.equals(recipe.getUserID(), userID))
            return "redirect:/profile/my-recipes";

        model.addAttribute("recipe", recipe);
        model.addAttribute("ingredients", splitInput(recipe.getIngredients()));
        model.addAttribute("steps", splitInput(recipe.getInstruction()));
        model.addAttribute("categories", jdbcCategoryrepository.findAll());
        model.addAttribute("selectedCategoryIds",
                jdbcCategoryrepository.findCategoriesByRecipeId(id).stream().map(Category::getId).toList());
        return "edit-recipes";
    }

    private List<String> splitInput(String input) {
        List<String> result = new ArrayList<>();
        if (input != null) {
            for (String text : input.split(",")) {
                String temp = text.strip();
                if (!temp.isEmpty()) {
                    result.add(temp);
                }
            }
        }

        return result;
    }

    @PostMapping("/recipe/{id}/edit")
    public String updateRecipe(@PathVariable int id,
            @RequestParam(value = "image", required = false) MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam(value = "description", defaultValue = "") String description,
            @RequestParam("ingredients") List<String> ingredient,
            @RequestParam("cookTime") String lamamemasak,
            @RequestParam("steps") List<String> step,
            @RequestParam(name = "categories", required = false) List<Integer> categoryID,
            HttpSession session) throws IOException {

        Integer userID = (Integer) session.getAttribute("userID");
        if (userID == null) {
            return "redirect:/login";
        }

        Recipe recipe = jdbcRecipeContentRepository.findbyId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        // wajib: orang bisa mengirim POST langsung tanpa membuka halaman edit
        if (!Objects.equals(recipe.getUserID(), userID)) {
            return "redirect:/profile/my-recipes";
        }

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

        String[] timeSplit = lamamemasak.split(":");
        int hours = Integer.parseInt(timeSplit[0]);
        int minutes = Integer.parseInt(timeSplit[1]);
        Duration duration = Duration.ofHours(hours).plusMinutes(minutes);

        // foto diganti hanya kalau ada file baru
        if (file != null && !file.isEmpty()) {
            Path folder = Path.of("src/main/resources/static/uploads");
            Files.createDirectories(folder);
            String namaFile = UUID.randomUUID().toString() + ".jpg";
            Path tujuan = folder.resolve(namaFile);
            Files.copy(file.getInputStream(), tujuan);
            recipe.setImagepath("/uploads/" + namaFile);
        }

        recipe.setTitle(title);
        recipe.setDescription(description);
        recipe.setIngredients(String.join(", ", bahanBersih));
        recipe.setInstruction(String.join(", ", stepBersih));
        recipe.setDuration(duration);

        jdbcRecipeContentRepository.updaterecipe(recipe);

        jdbcCategoryrepository.deleteCategoriesFromRecipe(id);
        if (categoryID != null) {
            for (Integer selectedcategoryid : categoryID) {
                jdbcCategoryrepository.addCategoryToRecipe(id, selectedcategoryid);
            }
        }

        return "redirect:/recipe/" + id;
    }
}
