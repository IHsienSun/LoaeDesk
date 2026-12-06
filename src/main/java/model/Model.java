package model;

import java.sql.SQLException;

import dao.*;

public class Model {
	private UserDao userDao;
	private LoanDao loanDao;
	private User currentUser; 
	
	public Model() {
		this.userDao = new UserDaoImpl();
		this.loanDao = new LoanDaoImpl();
	}

	//Create both user and loan database
	public void setup() throws SQLException {
		userDao.setup();
		loanDao.setup();
	}

	public UserDao getUserDao() {
		return userDao;
	}
	public LoanDao getLoanDao() {
		return loanDao;
	}
	
	public User getCurrentUser() {
		return this.currentUser;
	}
	
	public void setCurrentUser(User user) {
		currentUser = user;
	}
}
