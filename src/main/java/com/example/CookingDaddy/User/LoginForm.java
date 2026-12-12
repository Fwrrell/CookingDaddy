package com.example.CookingDaddy.User;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor 
public class LoginForm {
	@NotNull
	@Size(min=1)
    private String identifier;

	@NotNull
	@Size(min=1)
    private String password;
}
