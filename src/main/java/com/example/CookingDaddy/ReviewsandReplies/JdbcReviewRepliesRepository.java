package com.example.CookingDaddy.ReviewsandReplies;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcReviewRepliesRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Reviews mapRowToReviews(ResultSet resultSet, int rowNum) throws SQLException {

        return new Reviews(
                resultSet.getInt("ID"),
                resultSet.getInt("UserID"),
                resultSet.getInt("RecipeID"),
                resultSet.getString("username"),
                resultSet.getString("comment"),
                new ArrayList<>());
    }

    private Replies maprowtoReplies(ResultSet resultSet, int rowNum) throws SQLException {

        return new Replies(
                resultSet.getInt("ID"),
                resultSet.getInt("UserID"),
                resultSet.getString("comment"),
                resultSet.getString("username"),
                resultSet.getInt("ReviewID"));
    }

    public List<Reviews> showReviewsandRepliesbyID(int RecipeID) {
        String ambilreview = """
                SELECT rv.ID, rv.UserID, rv.RecipeID ,u.Username, rv.Comment
                FROM Reviews rv
                JOIN Users u ON rv.UserID = u.ID
                WHERE rv.RecipeID = ?

                    """;
        List<Reviews> hasilreview = jdbcTemplate.query(ambilreview, this::mapRowToReviews, RecipeID);

        if (hasilreview == null) {
            return hasilreview;
        }

        String ambilReplies = """
                SELECT rp.ID, rp.UserID, rp.Comment, u.Username,rp.ReviewID
                FROM Replies rp
                JOIN Reviews rv ON rp.ReviewID = rv.ID
                JOIN Users u ON rp.UserID=u.ID
                WHERE rv.RecipeID = ?
                ORDER BY rp.ID ASC
                """;
        List<Replies> hasilReplies = jdbcTemplate.query(ambilReplies, this::maprowtoReplies, RecipeID);

        for (Reviews reviews : hasilreview) {
            List<Replies> daftarbalasan = new ArrayList<>();
            for (Replies replies : hasilReplies) {
                if (reviews.getID().equals(replies.getReviewId())) {
                    daftarbalasan.add(replies);
                }
            }
            reviews.setReplies(daftarbalasan);// disetiap comment memasukan balasan dengan format json
        }

        return hasilreview;
    }

    public int addReply(int recipeID, int reviewID, int userID, String comment) {
        String sql = """
                        INSERT INTO Replies(UserID, RecipeID, ReviewID,Comment)
                           SELECT ?, rv.RecipeID, rv.ID, ?
                FROM Reviews rv
                WHERE rv.ID = ? AND rv.RecipeID = ?
                """;
        return jdbcTemplate.update(sql,userID,comment,reviewID,recipeID);
    }

     public int addReview(int recipeID, int userID, String comment) {
        String sql = """
                        INSERT INTO Reviews(UserID, RecipeID, Comment)
                        VALUES(?, ?, ?)
                """;
        return jdbcTemplate.update(sql,userID,recipeID,comment);
    }
}
