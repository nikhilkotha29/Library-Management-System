package com.library.ui;

import com.library.exception.LibraryException;
import com.library.model.*;
import com.library.service.LibraryService;

import java.util.List;
import java.util.Scanner;

import static javax.print.attribute.standard.MediaTray.MAIN;

/**
 * Interactive Command-Line Interface for operating the Library Management System.
 */
public class ConsoleUI {
    private final LibraryService libraryService;
    private final Scanner scanner;

    public ConsoleUI(LibraryService libraryService) {
        this.libraryService = libraryService;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        printBanner();
        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            System.out.println();

            try {
                switch (choice) {
                    case "1" -> viewCatalog();
                    case "2" -> searchCatalog();
                    case "3" -> addNewBook();
                    case "4" -> addNewMagazine();
                    case "5" -> viewMembers();
                    case "6" -> registerNewMember();
                    case "7" -> issueItem();
                    case "8" -> returnItem();
                    case "9" -> viewActiveLoans();
                    case "0" -> {
                        running = false;
                        System.out.println("Exiting Library Management System. Goodbye!");
                    }
                    default -> System.out.println("Invalid option. Please choose a number between 0 and 9.");
                }
            } catch (LibraryException | IllegalArgumentException ex) {
                System.out.println("[ERROR] " + ex.getMessage());
            } catch (Exception ex) {
                System.out.println("[UNEXPECTED ERROR] " + ex.getMessage());
            }
        }
    }

    private void printBanner() {
        System.out.println("=========================================================================");
        System.out.println("                  ENTERPRISE LIBRARY MANAGEMENT SYSTEM                   ");
        System.out.println("=========================================================================");
    }

    private void printMenu() {

        System.out.println("1. View Full Catalog");
        System.out.println("2. Search Catalog");
        System.out.println("3. Add New Book");
        System.out.println("4. Add New Magazine");
        System.out.println("5. View Registered Members");
        System.out.println("6. Register New Member");
        System.out.println("7. Issue Item to Member");
        System.out.println("8. Return Borrowed Item");
        System.out.println("9. View Active Loans");
        System.out.println("0. Exit");
        System.out.print("Select an option: ");
    }

    private void viewCatalog() {
        List<LibraryItem> items = libraryService.getAllItems();
        if (items.isEmpty()) {
            System.out.println("Catalog is empty.");
            return;
        }
        System.out.println("--- LIBRARY CATALOG (" + items.size() + " items) ---");
        items.forEach(System.out::println);
    }

    private void searchCatalog() {
        System.out.print("Enter search keyword (Title, Author, ID, Category): ");
        String keyword = scanner.nextLine();
        List<LibraryItem> results = libraryService.searchItems(keyword);
        if (results.isEmpty()) {
            System.out.println("No matching items found.");
            return;
        }
        System.out.println("--- SEARCH RESULTS (" + results.size() + ") ---");
        results.forEach(System.out::println);
    }

    private void addNewBook() {
        System.out.print("Book ID (e.g., BK-105): ");
        String id = scanner.nextLine();
        System.out.print("Title: ");
        String title = scanner.nextLine();
        System.out.print("Author: ");
        String author = scanner.nextLine();
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine();
        System.out.print("Category (COMPUTER_SCIENCE, FICTION, SCIENCE, HISTORY, BUSINESS): ");
        ItemCategory category = ItemCategory.valueOf(scanner.nextLine().trim().toUpperCase());
        System.out.print("Total Copies: ");
        int copies = Integer.parseInt(scanner.nextLine().trim());

        Book book = new Book(id, title, author, isbn, category, copies);
        libraryService.addItem(book);
        System.out.println("Book added successfully: " + book);
    }

    private void addNewMagazine() {
        System.out.print("Magazine ID (e.g., MG-203): ");
        String id = scanner.nextLine();
        System.out.print("Title: ");
        String title = scanner.nextLine();
        System.out.print("Publisher: ");
        String publisher = scanner.nextLine();
        System.out.print("Issue Number: ");
        int issue = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Total Copies: ");
        int copies = Integer.parseInt(scanner.nextLine().trim());

        Magazine magazine = new Magazine(id, title, publisher, issue, copies);
        libraryService.addItem(magazine);
        System.out.println("Magazine added successfully: " + magazine);
    }

    private void viewMembers() {
        List<Member> members = libraryService.getAllMembers();
        if (members.isEmpty()) {
            System.out.println("No members registered.");
            return;
        }
        System.out.println("--- REGISTERED MEMBERS (" + members.size() + ") ---");
        members.forEach(System.out::println);
    }

    private void registerNewMember() {
        System.out.print("Member Type (1 = Student, 2 = Faculty): ");
        String type = scanner.nextLine().trim();
        System.out.print("Member ID (e.g., MEM-004): ");
        String id = scanner.nextLine();
        System.out.print("Full Name: ");
        String name = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();

        Member member;
        if ("1".equals(type)) {
            System.out.print("Department: ");
            String dept = scanner.nextLine();
            member = new StudentMember(id, name, email, dept);
        } else if ("2".equals(type)) {
            System.out.print("Academic Title (e.g., Associate Professor): ");
            String title = scanner.nextLine();
            member = new FacultyMember(id, name, email, title);
        } else {
            throw new IllegalArgumentException("Invalid member type selected.");
        }

        libraryService.registerMember(member);
        System.out.println("Member registered successfully: " + member);
    }

    private void issueItem() {
        System.out.print("Enter Item ID: ");
        String itemId = scanner.nextLine();
        System.out.print("Enter Member ID: ");
        String memberId = scanner.nextLine();

        LoanTransaction loan = libraryService.issueItem(itemId, memberId);
        System.out.println("Item issued successfully!");
        System.out.println(loan);
    }

    private void returnItem() {
        System.out.print("Enter Loan ID (e.g., LN-XXXXXX): ");
        String loanId = scanner.nextLine();

        LoanTransaction loan = libraryService.returnItem(loanId);
        System.out.println("Item returned successfully!");
        System.out.println(loan);
    }

    private void viewActiveLoans() {
        List<LoanTransaction> loans = libraryService.getActiveLoans();
        if (loans.isEmpty()) {
            System.out.println("No active loans.");
            return;
        }
        System.out.println("--- ACTIVE LOANS (" + loans.size() + ") ---");
        loans.forEach(System.out::println);
    }
}
