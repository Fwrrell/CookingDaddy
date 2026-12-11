package com.example.CookingDaddy.User;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor 
public class RegistrationForm {
	@NotNull
	@Size(min=4, max=24, message = "Username must be between 4 and 64 characters")
    private String username;

	@NotNull
	@Size(min=4, max=64, message = "Email must be between 4 and 64 characters")
    private String email;

	@NotNull
	@Size(min=4, max=72, message = "Full name must be between 4 and 64 characters")
    private String fullName;

	@NotNull
	@Size(min=4, max=32, message = "Password must be between 4 and 64 characters")
    private String password;

	@NotNull
	@Size(min=4, max=32, message = "Password must be between 4 and 64 characters")
    private String confirmPassword;
}
