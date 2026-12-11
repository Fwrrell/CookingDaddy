package com.example.CookingDaddy.User;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor 
@AllArgsConstructor
public class User {
	@NotNull
	@Size(min=4, max=20)
    private String username;

	@NotNull
	@Size(min=4, max=30)
    private String email;

	@NotNull
	@Size(min=4, max=40)
    private String fullname;

	@NotNull
	@Size(min=4, max=20)
    private String password;

	@NotNull
    private Role role;

	private int id;
}
