package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import model.User;
import model.UserValidator;

public class UserDaoImpl implements UserDao {
	private final String TABLE_NAME = "users";

	public UserDaoImpl() {
	}

	// set up user table
	@Override
	public void setup() throws SQLException {
		try (Connection connection = Database.getConnection();
				Statement stmt = connection.createStatement();) {
			String sql = String.format("""
					CREATE TABLE IF NOT EXISTS %s (
						username VARCHAR(20) COLLATE NOCASE PRIMARY KEY,
						password VARCHAR(50) NOT NULL,
					    firstName VARCHAR(50) NOT NULL,
					    lastName VARCHAR(50) NOT NULL
						)
						""", TABLE_NAME);
			stmt.executeUpdate(sql);
		} 
	}

	// input: username and password
	// output: User or null
	// input username and password, search same username and password in the database. If find it, return user. If not, return null.
	@Override
	public User getUser(String username, String password) throws SQLException {
		username = username.trim();

		String sql = String.format(
			"""
				SELECT * FROM %s WHERE username = ? AND password = ?
			""", TABLE_NAME);
		try (Connection connection = Database.getConnection(); 
				PreparedStatement stmt = connection.prepareStatement(sql);) {
			stmt.setString(1, username);
			stmt.setString(2, password);
			
			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					String newUsername = rs.getString("username");
					String newUserPassword = rs.getString("password");
					String newUserFirstName = rs.getString("firstName");
					String newUserLastName = rs.getString("lastName");
					User user = new User(newUsername, newUserPassword, newUserFirstName, newUserLastName);
					return user;
				}
				return null;
			} 
		}
	}

	//input: username, password, firstname ,lastname
	//output: User
	// input username, password, firstname ,lastname, check if input follow the rules, store in database, return user.
	// If fail, throw IllegalArgumentException or SQLException.
	@Override
	public User createUser(String username, String password, String firstName, String lastName) throws SQLException {
			//Check if input follow the rules
			User user = new User(username, password, firstName, lastName);;

			String sql = String.format("""
			INSERT INTO %s (username, password, firstName, lastName)
			VALUES (?, ?, ?, ?)
			""", TABLE_NAME);

			try (Connection connection = Database.getConnection();
				 PreparedStatement stmt = connection.prepareStatement(sql);) {
				stmt.setString(1, user.getUsername());
				stmt.setString(2, user.getPassword());
				stmt.setString(3, user.getFirstName());
				stmt.setString(4, user.getLastName());

				stmt.executeUpdate();
				return user;
			}
	}


	//input: username, firstName, lastName
	//output: void
	// Check name rules and update them in database.
	@Override
	public void updateUserFirstNameAndLastName(String username, String firstName, String lastName) throws SQLException {
		//Check if input follow the rules
		String trimUsername = username.trim();
		String trimFirstName = firstName.trim();
		String trimLastName = lastName.trim();
		UserValidator.isValidUsername(trimUsername);
		UserValidator.isValidFirstName(trimFirstName);
		UserValidator.isValidLastName(trimLastName);


		String sql = String.format("""
				UPDATE %s
				SET firstName = ?, lastName = ?
				WHERE username = ?
		""", TABLE_NAME);
		try (Connection connection = Database.getConnection();
			 PreparedStatement stmt = connection.prepareStatement(sql);){
			stmt.setString(1, trimFirstName);
			stmt.setString(2, trimLastName);
			stmt.setString(3, trimUsername);

			stmt.executeUpdate();
		}

	}

}
