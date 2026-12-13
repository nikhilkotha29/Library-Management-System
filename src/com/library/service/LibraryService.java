package com.library.service;

import com.library.exception.LibraryException;
import com.library.exception.ResourceNotFoundException;
import com.library.model.LibraryItem;
import com.library.model.LoanTransaction;
import com.library.model.Member;
import com.library.repository.Repository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Core application service coordinating catalog operations, member management,
 * circulation workflows, and fine calculations.
 */
public class LibraryService {
    private final Repository<LibraryItem, String> itemRepository;
    private final Repository<Member, String> memberRepository;
    private final Repository<LoanTransaction, String> loanRepository;
    private FineStrategy fineStrategy;

    public LibraryService(
            Repository<LibraryItem, String> itemRepository,
            Repository<Member, String> memberRepository,
            Repository<LoanTransaction, String> loanRepository,
            FineStrategy fineStrategy) {
        this.itemRepository = Objects.requireNonNull(itemRepository);
        this.memberRepository = Objects.requireNonNull(memberRepository);
        this.loanRepository = Objects.requireNonNull(loanRepository);
        this.fineStrategy = Objects.requireNonNull(fineStrategy);
    }

    public void setFineStrategy(FineStrategy fineStrategy) {
        this.fineStrategy = Objects.requireNonNull(fineStrategy);
    }

    // --- Catalog Management ---

    public void addItem(LibraryItem item) {
        if (itemRepository.existsById(item.getItemId())) {
            throw new LibraryException("Item with ID " + item.getItemId() + " already exists.");
        }
        itemRepository.save(item.getItemId(), item);
    }

    public LibraryItem getItemById(String itemId) {
        return itemRepository.findById(itemId.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Library item not found: " + itemId));
    }

    public List<LibraryItem> getAllItems() {
        return itemRepository.findAll().stream()
                .sorted(Comparator.comparing(LibraryItem::getItemId))
                .collect(Collectors.toList());
    }

    public List<LibraryItem> searchItems(String keyword) {
        String query = keyword == null ? "" : keyword.trim().toLowerCase();
        return itemRepository.findAll().stream()
                .filter(item -> item.getItemId().toLowerCase().contains(query)
                        || item.getTitle().toLowerCase().contains(query)
                        || item.getCreatorDetails().toLowerCase().contains(query)
                        || item.getCategory().name().toLowerCase().contains(query))
                .sorted(Comparator.comparing(LibraryItem::getItemId))
                .collect(Collectors.toList());
    }

    // --- Member Management ---

    public void registerMember(Member member) {
        if (memberRepository.existsById(member.getMemberId())) {
            throw new LibraryException("Member with ID " + member.getMemberId() + " is already registered.");
        }
        memberRepository.save(member.getMemberId(), member);
    }

    public Member getMemberById(String memberId) {
        return memberRepository.findById(memberId.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + memberId));
    }

    public List<Member> getAllMembers() {
        return memberRepository.findAll().stream()
                .sorted(Comparator.comparing(Member::getMemberId))
                .collect(Collectors.toList());
    }

    // --- Circulation (Issue & Return) ---

    public LoanTransaction issueItem(String itemId, String memberId) {
        return issueItem(itemId, memberId, LocalDate.now());
    }

    public LoanTransaction issueItem(String itemId, String memberId, LocalDate issueDate) {
        LibraryItem item = getItemById(itemId);
        Member member = getMemberById(memberId);

        if (!member.canBorrow()) {
            member.registerLoan("CHECK"); // triggers BorrowLimitExceededException cleanly
        }
        if (!item.isAvailable()) {
            item.borrowCopy(); // triggers ItemNotAvailableException cleanly
        }

        String loanId = "LN-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        LocalDate dueDate = issueDate.plusDays(member.getMaxLoanDays());

        item.borrowCopy();
        member.registerLoan(loanId);

        LoanTransaction transaction = new LoanTransaction(loanId, item.getItemId(), member.getMemberId(), issueDate, dueDate);
        loanRepository.save(loanId, transaction);
        return transaction;
    }

    public LoanTransaction returnItem(String loanId) {
        return returnItem(loanId, LocalDate.now());
    }

    public LoanTransaction returnItem(String loanId, LocalDate returnDate) {
        LoanTransaction loan = loanRepository.findById(loanId.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Loan record not found: " + loanId));

        if (loan.isReturned()) {
            throw new LibraryException("Loan " + loanId + " was already returned on " + loan.getReturnDate());
        }

        LibraryItem item = getItemById(loan.getItemId());
        Member member = getMemberById(loan.getMemberId());

        long overdueDays = loan.getOverdueDays(returnDate);
        double fine = fineStrategy.calculateFine(overdueDays);

        loan.markReturned(returnDate, fine);
        item.returnCopy();
        member.closeLoan(loan.getLoanId());

        return loan;
    }

    public List<LoanTransaction> getActiveLoans() {
        return loanRepository.findAll().stream()
                .filter(loan -> !loan.isReturned())
                .sorted(Comparator.comparing(LoanTransaction::getDueDate))
                .collect(Collectors.toList());
    }

    public List<LoanTransaction> getAllLoans() {
        return loanRepository.findAll().stream()
                .sorted(Comparator.comparing(LoanTransaction::getIssueDate).reversed())
                .collect(Collectors.toList());
    }
}
