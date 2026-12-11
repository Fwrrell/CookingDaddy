package com.example.CookingDaddy.Recipe;


import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcVoteRepository {
    
      @Autowired
      private JdbcTemplate jdbctemplate;
      private Vote mapRowToVOte(ResultSet resultSet, int rowNum) throws SQLException {

        return  new Vote(
            resultSet.getString("UserID"),
            resultSet.getString("RecipeID"),
            VoteType.valueOf(resultSet.getString("Vote").toUpperCase(Locale.ROOT))
        );
      }
      public  void saveorupdate(int userID,int recipeID,String VoteType){
        String sql="""
                INSERT INTO  Votes(UserID,RecipeID,Vote)
                VALUES(? ,? ,CAST(? AS vote))
                ON CONFLICT (UserID,RecipeID)
                DO UPDATE SET Vote=EXCLUDED.Vote
                """;
                // on conflict cek apakah sudah ada si userid dan recipe id
                //do update set memperbarui jika ada id user dan recipe ditimpa hasil votetypenya

                jdbctemplate.update(sql,userID,recipeID,VoteType);
      }

      public Optional<VoteType>findVoteType(int userID,int recipeID){
        String sql="SELECT * FROM Votes WHERE UserID=? AND RecipeID=?";
        List<Vote> votes=jdbctemplate.query(sql,this::mapRowToVOte,userID,recipeID);

        if(votes.isEmpty()){
          return  Optional.empty();
        }

        Vote vote=votes.get(0);
        return  Optional.ofNullable(vote.getType());
      }
}
