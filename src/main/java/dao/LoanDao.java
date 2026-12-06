package dao;

import java.sql.SQLException;
import java.time.LocalDate;

import model.Loan;
import model.User;
import java.util.*;

public interface LoanDao {
    void setup() throws SQLException;

    List<Loan> getLoans(User user) throws SQLException;

    void createLoan(User user, String itemCode, String itemName, String borrowerName, String category, LocalDate loanDate, LocalDate dueDate, String note) throws SQLException;

    void markReturn(int loanID) throws SQLException;

    void updateLoan(int loanID, User user, String itemCode, String itemName, String borrowerName, String category, LocalDate loanDate ,LocalDate dueDate, String note) throws SQLException;

    void deleteLoan(int loanID, String username) throws SQLException;


    void notHasDuplicateOnLoanItemCode(String username, String itemCode, int loanID) throws SQLException;
}