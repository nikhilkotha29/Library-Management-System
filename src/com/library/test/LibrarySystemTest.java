package com.library.test;

import com.library.exception.BorrowLimitExceededException;
import com.library.exception.ItemNotAvailableException;
import com.library.model.*;
import com.library.repository.InMemoryRepository;
import com.library.service.LibraryService;
import com.library.service.StandardFineStrategy;
import com.library.service.TieredFineStrategy;

import java.time.LocalDate;

/**
 * Zero-dependency unit & integration test suite.
 * Run with assertions enabled: java -ea -cp out com.library.test.LibrarySystemTest
 */
public class LibrarySystemTest {

    public static void main(String[] args) {
        testIssueAndReturnOnTime();
        testOverdueFineCalculationWithStrategies();
        testBorrowLimitEnforcement();
        testItemAvailabilityEnforcement();
        System.out.println("ALL TESTS PASSED SUCCESSFULLY!");
    }

    private static LibraryService createTestService() {
        return new LibraryService(
                new InMemoryRepository<>(),
                new InMemoryRepository<>(),
                new InMemoryRepository<>(),
                new StandardFineStrategy(1.50)
        );
    }

    private static void testIssueAndReturnOnTime() {
        LibraryService service = createTestService();
        Book book = new Book("BK-1", "Design Patterns", "GoF", "978-0201633610", ItemCategory.COMPUTER_SCIENCE, 2);
        StudentMember student = new StudentMember("ST-1", "Rohan", "rohan@edu.org", "CS");

        service.addItem(book);
        service.registerMember(student);

        LocalDate issueDate = LocalDate.of(2026, 1, 1);
        LoanTransaction loan = service.issueItem("BK-1", "ST-1", issueDate);

        assert book.getAvailableCopies() == 1 : "Available copies should decrement";
        assert loan.getDueDate().equals(issueDate.plusDays(14)) : "Student loan duration should be 14 days";

        LoanTransaction returned = service.returnItem(loan.getLoanId(), issueDate.plusDays(10));
        assert returned.isReturned() : "Loan should be marked returned";
        assert returned.getFinePaid() == 0.0 : "On-time return should incur zero fine";
        assert book.getAvailableCopies() == 2 : "Available copies should restore on return";
    }

    private static void testOverdueFineCalculationWithStrategies() {
        LibraryService service = createTestService();
        Book book = new Book("BK-2", "Refactoring", "Martin Fowler", "978-0134757599", ItemCategory.COMPUTER_SCIENCE, 1);
        FacultyMember faculty = new FacultyMember("FC-1", "Dr. Rao", "rao@edu.org", "Dean");

        service.addItem(book);
        service.registerMember(faculty);

        LocalDate issueDate = LocalDate.of(2026, 2, 1);
        LoanTransaction loan = service.issueItem("BK-2", "FC-1", issueDate);

        // Faculty gets 30 days; return 10 days late (day 40)
        service.setFineStrategy(new TieredFineStrategy());
        LoanTransaction returned = service.returnItem(loan.getLoanId(), issueDate.plusDays(40));

        // 7 days * $1.00 + 3 days * $2.50 = $14.50
        assert Math.abs(returned.getFinePaid() - 14.50) < 0.001 : "Expected $14.50 tiered fine, got " + returned.getFinePaid();
    }

    private static void testBorrowLimitEnforcement() {
        LibraryService service = createTestService();
        service.addItem(new Book("BK-1", "Book 1", "Author", "111", ItemCategory.FICTION, 5));
        service.registerMember(new StudentMember("ST-1", "Priya", "priya@edu.org", "Math"));

        service.issueItem("BK-1", "ST-1");
        service.issueItem("BK-1", "ST-1");
        service.issueItem("BK-1", "ST-1");

        boolean exceptionThrown = false;
        try {
            service.issueItem("BK-1", "ST-1");
        } catch (BorrowLimitExceededException ex) {
            exceptionThrown = true;
        }
        assert exceptionThrown : "Student should not exceed 3 borrowed items";
    }

    private static void testItemAvailabilityEnforcement() {
        LibraryService service = createTestService();
        service.addItem(new Book("BK-1", "Rare Book", "Author", "999", ItemCategory.HISTORY, 1));
        service.registerMember(new StudentMember("ST-1", "User 1", "u1@edu.org", "History"));
        service.registerMember(new StudentMember("ST-2", "User 2", "u2@edu.org", "History"));

        service.issueItem("BK-1", "ST-1");

        boolean exceptionThrown = false;
        try {
            service.issueItem("BK-1", "ST-2");
        } catch (ItemNotAvailableException ex) {
            exceptionThrown = true;
        }
        assert exceptionThrown : "Should throw ItemNotAvailableException when 0 copies remain";
    }
}
