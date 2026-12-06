package dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

import model.*;

public class LoanDaoImpl implements LoanDao {
    private final String TABLE_NAME = "loan";

    //set up loan table
    @Override
    public void setup() throws SQLException{
        try(Connection connection = Database.getConnection();
        Statement stmt = connection.createStatement();){
            String sql = String.format("""
					CREATE TABLE IF NOT EXISTS %s (
					    loanID Integer PRIMARY KEY AUTOINCREMENT,
						username VARCHAR(20) NOT NULL,
					    itemCode VARCHAR(50) NOT NULL,
					    itemName VARCHAR(50) NOT NULL,
					    borrowerName VARCHAR(50) NOT NULL,
					    category VARCHAR(50) NOT NULL,
					    loanDate TEXT NOT NULL,
					    dueDate TEXT NOT NULL,
					    returnDate TEXT,
					    note VARCHAR(250),
						FOREIGN KEY (username) REFERENCES users(username)
						)
						""", TABLE_NAME);
            stmt.executeUpdate(sql);
        }

    }

    //input: username
    //output: Loan list
    // Get every loan data of that user from the database.
    @Override
    public List<Loan> getLoans(User user) throws SQLException {
        List<Loan> loans = new ArrayList<>();
        String sql = String.format(
                """
                SELECT *
                FROM %s
                WHERE username = ?
                ORDER BY loanID
                """, TABLE_NAME);

        try (Connection connection = Database.getConnection();
        PreparedStatement stmt = connection.prepareStatement(sql);){
            stmt.setString(1, user.getUsername());
            try (ResultSet rs = stmt.executeQuery()){
                while (rs.next()){
                    int loanID = rs.getInt("loanID");
                    String itemCode = rs.getString("itemCode");
                    String itemName = rs.getString("itemName");
                    String borrowerName = rs.getString("borrowerName");
                    String category = rs.getString("category");
                    LocalDate loanDate = LocalDate.parse(rs.getString("loanDate"));
                    LocalDate dueDate = LocalDate.parse(rs.getString("dueDate"));
                    String note = rs.getString("note");

                    // deal with if returnDate is null
                    LocalDate returnDate = null;
                    String returnDateString = rs.getString("returnDate");
                    if(returnDateString != null){
                        returnDate = LocalDate.parse(returnDateString);
                    }

                    // create a Loan and save into list
                    Loan loan = new Loan(loanID, user, itemCode, itemName, borrowerName, category, loanDate, dueDate, returnDate ,note);
                    loans.add(loan);
                }
            }
        }
        return loans;
    }

    // input: User, itemCode, itemName, borrowerName, category, loanDate, dueDate, note
    // output: void
    // Insert new loan data into database.
    @Override
    public void createLoan(User user, String itemCode, String itemName, String borrowerName, String category, LocalDate loanDate, LocalDate dueDate, String note) throws SQLException {
        itemCode = itemCode.trim().toUpperCase();
        // Does not need loanID, so set it 0.
        Loan loan = new Loan(0, user, itemCode, itemName, borrowerName, category, loanDate, dueDate, null ,note);
        //Check if there is a duplicate item code on loan by that user. Set loanID == 0 because there is no ID 0 in database.
        notHasDuplicateOnLoanItemCode(user.getUsername(),  itemCode, 0);


        String sql = String.format("""
			INSERT INTO %s (username, itemCode, itemName, borrowerName, category, loanDate, dueDate, returnDate, note)
			VALUES (?, ?, ?, ?, ?, ?, ?, NULL, ?)
			""", TABLE_NAME);
        try (Connection connection = Database.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, itemCode);
            stmt.setString(3, itemName);
            stmt.setString(4, borrowerName);
            stmt.setString(5, category);
            stmt.setString(6, loanDate.toString());
            stmt.setString(7, dueDate.toString());
            stmt.setString(8, note);

            stmt.executeUpdate();
        }
    }

    // input: loanID
    // output: void
    // input loanID and update that loan returnDate to today.
    @Override
    public void markReturn(int loanID) throws SQLException {
        String  sql = String.format("""
            UPDATE %s
            SET returnDate = ?
            WHERE loanID = ? AND returnDate IS NULL
        """, TABLE_NAME);
        try (Connection connection = Database.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);){
            stmt.setString(1, LocalDate.now().toString());
            stmt.setInt(2, loanID);
            stmt.executeUpdate();
        }
    }

    // input: loanID, user, itemCode, itemName, borrowerName, category, dueDate, note
    // output: void
    // Update the loan which is already in database. Will check the rules.
    @Override
    public void updateLoan(int loanID, User user,String itemCode, String itemName, String borrowerName, String category, LocalDate loanDate ,LocalDate dueDate, String note) throws SQLException {
        itemCode = itemCode.trim().toUpperCase();
        Loan loan = new Loan(loanID, user ,itemCode, itemName, borrowerName, category, loanDate, dueDate, null, note);
        // Check if there is duplicate item code on loan by that user
        notHasDuplicateOnLoanItemCode(user.getUsername(), itemCode, loan.getLoanID());

        String sql = String.format("""
            UPDATE %s
            SET itemCode = ?,
                itemName = ?,
                borrowerName = ?,
                category = ?,
                dueDate = ?,
                note = ?
            WHERE loanID = ?
        """, TABLE_NAME);
        try (Connection connection = Database.getConnection();
        PreparedStatement stmt = connection.prepareStatement(sql);) {
            stmt.setString(1, loan.getItemCode());
            stmt.setString(2, loan.getItemName());
            stmt.setString(3, loan.getBorrowerName());
            stmt.setString(4, loan.getCategory());
            stmt.setString(5, loan.getDueDate().toString());
            stmt.setString(6, loan.getNote());
            stmt.setInt(7, loan.getLoanID());
            int rows = stmt.executeUpdate();
        };
    }

    // input: loanID, username
    // output: void
    // input loanID, username, and delete that loan from database. Username is just for double check.
    @Override
    public void deleteLoan(int loanID, String username) throws SQLException{
        String sql = String.format("""
            DELETE FROM %s 
            WHERE loanID = ? AND username = ?
        """, TABLE_NAME);
        try(Connection connection = Database.getConnection();
        PreparedStatement stmt = connection.prepareStatement(sql);){
            stmt.setInt(1, loanID);
            stmt.setString(2, username);
            stmt.executeUpdate();
        }
    }


    // Check if there is duplicate item code on loan in same username in the database.
    @Override
    public void notHasDuplicateOnLoanItemCode(String username, String itemCode, int loanID) throws SQLException {
        itemCode = itemCode.trim().toUpperCase();
        String sql = String.format("""
                SELECT COUNT(*) 
                FROM %s 
                WHERE username = ? AND
                itemCode = ? AND
                returnDate IS NULL AND
                loanID != ?
                """, TABLE_NAME);

        try (Connection connection = Database.getConnection();
        PreparedStatement stmt = connection.prepareStatement(sql);) {
            stmt.setString(1, username);
            stmt.setString(2, itemCode);
            stmt.setInt(3, loanID);
            try (ResultSet resultSet = stmt.executeQuery()) {
                if (resultSet.next() && resultSet.getInt(1) ==0) {
                    return;
                }else{
                    throw new IllegalArgumentException("ItemCode already exists");
                }
            }
        }
    }
}

