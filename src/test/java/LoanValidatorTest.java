import model.LoanValidator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class LoanValidatorTest {

    //Test 1: Test loan date must before or equal due date
    @Test
    public void testValidDueDate() {
        LocalDate loanDate = LocalDate.of(2026, 10, 22);
        LocalDate dueDate = LocalDate.of(2026, 10, 23);

        assertDoesNotThrow(() -> LoanValidator.isDueDateBeforeOrEqualLoanDate(loanDate, dueDate));
    }
    @Test
    public void testBoundaryDueDate() {
        LocalDate loanDate = LocalDate.of(2026, 10, 22);
        LocalDate dueDate = LocalDate.of(2026, 10, 22);

        assertDoesNotThrow(() -> LoanValidator.isDueDateBeforeOrEqualLoanDate(loanDate, dueDate));

        LocalDate loanDate2 = LocalDate.of(2026, 10, 22);
        LocalDate dueDate2 = LocalDate.of(2026, 10, 21);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->  LoanValidator.isDueDateBeforeOrEqualLoanDate(loanDate2, dueDate2));
    }
    @Test
    public void testInvalidDueDate() {
        LocalDate loanDate = LocalDate.of(2026, 10, 22);
        LocalDate dueDate = LocalDate.of(2026, 10, 20);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->  LoanValidator.isDueDateBeforeOrEqualLoanDate(loanDate, dueDate));
    }

    // Test 2: Test item name must be 1-80 characters
    @Test
    public void testValidItemName(){
        String itemName = "Item";
        assertDoesNotThrow(() -> LoanValidator.isValidItemName(itemName));
    }

    @Test
    // Test 0, 1, 80, 81 characters
    public void testBoundaryItemCode(){
        // 1 character
        String itemName = "I";
        assertDoesNotThrow(() -> LoanValidator.isValidItemName(itemName));
        // 80 characters
        StringBuilder builder = new StringBuilder();
        for(int i = 0; i<80; i++){
            builder.append('a');
        }
        assertDoesNotThrow(() -> LoanValidator.isValidItemName(builder.toString()));
        //81 characters
        builder.append('a');
        assertThrows(IllegalArgumentException.class, () -> LoanValidator.isValidItemName(builder.toString()));
        //0 characters
        String itemName2 = "";
        assertThrows(IllegalArgumentException.class, () -> LoanValidator.isValidItemName(itemName2));
    }
    @Test
    public void testInvalidItemName() {
        // Test 82 characters
        StringBuilder builder = new StringBuilder();
        for(int i = 0; i<82; i++){
            builder.append('a');
        }
        assertThrows(IllegalArgumentException.class, () -> LoanValidator.isValidItemName(builder.toString()));

        //Test blank
        String itemName3 = "       ";
        assertThrows(IllegalArgumentException.class, () -> LoanValidator.isValidItemName(itemName3));
    }

    // Test 3: Test borrower name must be 1-60 characters
    @Test
    public void testValidBorrowerName(){
        String borrowerName = "Borrower";
        assertDoesNotThrow(() -> LoanValidator.isValidBorrowerName(borrowerName));
    }
    //Test borrow name is 0, 1, 60, 61 chatacters
    @Test
    public void testBoundaryBorrowerName(){
        // 1 character
        String borrowerName = "B";
        assertDoesNotThrow(() -> LoanValidator.isValidBorrowerName(borrowerName));
        // 60 characters
        StringBuilder builder = new StringBuilder();
        for(int i = 0; i<60; i++){
            builder.append('a');
        }
        assertDoesNotThrow(() -> LoanValidator.isValidBorrowerName(builder.toString()));
        // 61 characters
        builder.append('a');
        assertThrows(IllegalArgumentException.class, () -> LoanValidator.isValidBorrowerName(builder.toString()));
        // 0 characters
        String borrowerName2 = "";
        assertThrows(IllegalArgumentException.class, () -> LoanValidator.isValidBorrowerName(borrowerName2));

    }
    @Test
    public void testInvalidBorrowerName() {
        StringBuilder builder = new StringBuilder();
        for(int i = 0; i<80; i++){
            builder.append('a');
        }
        assertThrows(IllegalArgumentException.class, () -> LoanValidator.isValidBorrowerName(builder.toString()));
    }
    // Test 4: Item code must be 1-20 characters
    @Test
    public void testValidItemCodeLength(){
        String itemCode = "Item";
        assertDoesNotThrow(() -> LoanValidator.isValidItemCode(itemCode));
    }
    @Test
    public void testBoundaryItemCodeLength(){
        // 1 character
        String itemCode = "I";
        assertDoesNotThrow(() -> LoanValidator.isValidItemCode(itemCode));
        // 20 characters
        StringBuilder builder = new StringBuilder();
        for(int i = 0; i<20; i++){
            builder.append('a');
        }
        assertDoesNotThrow(() -> LoanValidator.isValidItemCode(builder.toString()));
        // 21 characters
        builder.append('a');
        assertThrows(IllegalArgumentException.class, () -> LoanValidator.isValidItemCode(builder.toString()));
        // 0 character
        String itemCode2 = "";
        assertThrows(IllegalArgumentException.class, () -> LoanValidator.isValidItemCode(itemCode2));
    }
    @Test
    public void testInvalidItemCodeLength() {
        String itemCode = "";
        assertThrows(IllegalArgumentException.class, () -> LoanValidator.isValidItemCode(itemCode));
    }
    //Test 5: Item code must compose by A-Z, a-z, 0-9, -
    @Test
    public void testValidItemCodeCharacters(){
        String itemCode1 = "ILOVE100--";
        assertDoesNotThrow(() -> LoanValidator.isValidItemCode(itemCode1));
        String itemCode2 = "ilove100--";
        assertDoesNotThrow(() -> LoanValidator.isValidItemCode(itemCode2));
    }
    @Test
    public void testInvalidItemCodeCharacters(){
        String itemCode1 = "ILOVE100-!";
        assertThrows(IllegalArgumentException.class, () -> LoanValidator.isValidItemCode(itemCode1));

    }


}
