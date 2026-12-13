package com.library;

import com.library.model.*;
import com.library.repository.InMemoryRepository;
import com.library.service.LibraryService;
import com.library.service.TieredFineStrategy;
import com.library.ui.ConsoleUI;

/**
 * Application entry point. Wires dependencies and seeds initial demonstration data.
 */
public class Main {
    public static void main(String[] args) {
        InMemoryRepository<LibraryItem, String> itemRepo = new InMemoryRepository<>();
        InMemoryRepository<Member, String> memberRepo = new InMemoryRepository<>();
        InMemoryRepository<LoanTransaction, String> loanRepo = new InMemoryRepository<>();

        LibraryService libraryService = new LibraryService(
                itemRepo,
                memberRepo,
                loanRepo,
                new TieredFineStrategy()
        );

        seedDemoData(libraryService);

        ConsoleUI ui = new ConsoleUI(libraryService);
        ui.start();
    }

    private static void seedDemoData(LibraryService service) {
        service.addItem(new Book("BK-101", "Clean Code", "Robert C. Martin", "978-0132350884", ItemCategory.COMPUTER_SCIENCE, 3));
        service.addItem(new Book("BK-102", "Effective Java", "Joshua Bloch", "978-0134685991", ItemCategory.COMPUTER_SCIENCE, 2));
        service.addItem(new Book("BK-103", "Dune", "Frank Herbert", "978-0441172719", ItemCategory.FICTION, 4));
        service.addItem(new Magazine("MG-201", "IEEE Spectrum", "IEEE", 112, 5));

        service.registerMember(new StudentMember("MEM-001", "Aarav Sharma", "aarav.sharma@university.edu", "Computer Science"));
        service.registerMember(new FacultyMember("MEM-002", "Dr. Meera Nair", "meera.nair@university.edu", "Professor"));
    }
}
