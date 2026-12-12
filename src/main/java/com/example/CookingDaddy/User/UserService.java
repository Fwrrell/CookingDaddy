package com.example.CookingDaddy.User;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	public User register(RegistrationForm form) throws Exception {
		User user = new User();
		user.setUsername(form.getUsername());
		user.setEmail(form.getEmail());
		user.setFullname(form.getFullName());
		user.setPassword(passwordEncoder.encode(form.getPassword()));
		user.setRole(Role.user);

		if (userRepository.findByUsernameOrEmail(user.getUsername()).isPresent()) {
			throw new DuplicateUsernameException(user.getUsername());
		} else if (userRepository.findByUsernameOrEmail(user.getEmail()).isPresent()) {
			throw new DuplicateEmailException(user.getEmail());
		}

		try {
			return userRepository.createUser(user);
		} catch (DataAccessException e) {
			e.printStackTrace();

			if (e instanceof BadSqlGrammarException sqlException) {
				System.err.println("SQL STATE: "
						+ sqlException.getSQLException().getSQLState());

				System.err.println("SQL MESSAGE: "
						+ sqlException.getSQLException().getMessage());
			}

			throw e;
		}

	}

	public Optional<User> login(LoginForm form) {
		Optional<User> user = getUser(form.getIdentifier());

		if (user.isPresent() && passwordEncoder.matches(form.getPassword(), user.get().getPassword())) {
			return user;
		}

		return Optional.empty();
	}

	public Optional<User> getUser(String identifier) {
		return userRepository.findByUsernameOrEmail(identifier);
	}
}
