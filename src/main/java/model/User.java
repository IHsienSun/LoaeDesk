package model;



public class User {
	private String username;
	private String password;
	private String firstName;
	private String lastName;

	public User(String username, String password, String firstName, String lastName) {
		username = username.trim();
		firstName = firstName.trim();
		lastName = lastName.trim();

		UserValidator.isValidUsername(username);
		UserValidator.isValidPassword(password);
		UserValidator.isValidFirstName(firstName);
		UserValidator.isValidLastName(lastName);
		this.username = username;
		this.password = password;
		this.firstName = firstName;
		this.lastName = lastName;

	}

	public String getUsername() {
		return username;
	}

	public String getPassword() {
		return password;
	}

	public String getFirstName() {
		return firstName;
	}
	public String getLastName() {
		return lastName;
	}

	public void setUsername(String username) {
		username = username.trim();
		UserValidator.isValidUsername(username);
		this.username = username;
	}

	public void setPassword(String password) {
		UserValidator.isValidPassword(password);
		this.password = password;
	}
	public void setFirstName(String firstName) {
		firstName = firstName.trim();
		UserValidator.isValidFirstName(firstName);
		this.firstName = firstName;
	}
	public void setLastName(String lastName) {
		lastName = lastName.trim();
		UserValidator.isValidLastName(lastName);
		this.lastName = lastName;
	}
}
