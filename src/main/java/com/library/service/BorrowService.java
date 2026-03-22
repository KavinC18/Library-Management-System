package com.library.service;

import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.entity.User;
import com.library.repository.BookRepository;
import com.library.repository.BorrowRecordRepository;
import com.library.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class BorrowService {

    private static final BigDecimal FINE_PER_DAY = new BigDecimal("2.00");
    private static final int LOAN_PERIOD_DAYS = 14;

    @Autowired
    private BorrowRecordRepository borrowRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private UserRepository userRepository;

    public List<BorrowRecord> getAllRecords() {
        return borrowRepository.findAllByOrderByIssueDateDesc();
    }

    public List<BorrowRecord> getActiveBorrows() {
        return borrowRepository.findByReturnDateIsNullOrderByDueDateAsc();
    }

    @Transactional
    public Map<String, Object> issueBook(Long userId, Long bookId) {
        Map<String, Object> result = new LinkedHashMap<>();

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        if (!book.getAvailability()) {
            throw new RuntimeException("Book is not available");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.plusDays(LOAN_PERIOD_DAYS);

        BorrowRecord record = new BorrowRecord(user, book, today, dueDate);
        borrowRepository.save(record);

        // Update book availability
        book.setAvailability(false);
        bookRepository.save(book);

        result.put("id", record.getId());
        result.put("issue_date", today.toString());
        result.put("due_date", dueDate.toString());
        result.put("message", "Book issued successfully");
        return result;
    }

    @Transactional
    public Map<String, Object> returnBook(Long recordId) {
        Map<String, Object> result = new LinkedHashMap<>();

        BorrowRecord record = borrowRepository.findById(recordId)
                .orElseThrow(() -> new RuntimeException("Borrow record not found"));

        if (record.getReturnDate() != null) {
            throw new RuntimeException("Book already returned");
        }

        LocalDate today = LocalDate.now();
        BigDecimal fine = BigDecimal.ZERO;

        // Calculate fine if overdue
        if (today.isAfter(record.getDueDate())) {
            long overdueDays = ChronoUnit.DAYS.between(record.getDueDate(), today);
            fine = FINE_PER_DAY.multiply(BigDecimal.valueOf(overdueDays));
        }

        record.setReturnDate(today);
        record.setFineAmount(fine);
        borrowRepository.save(record);

        // Update book availability
        Book book = record.getBook();
        book.setAvailability(true);
        bookRepository.save(book);

        result.put("return_date", today.toString());
        result.put("fine_amount", fine);
        String message = "Book returned successfully";
        if (fine.compareTo(BigDecimal.ZERO) > 0) {
            message += ". Fine: ₹" + fine.toPlainString();
        }
        result.put("message", message);
        return result;
    }

    public List<BorrowRecord> getUserHistory(Long userId) {
        return borrowRepository.findByUserIdOrderByIssueDateDesc(userId);
    }

    public List<BorrowRecord> getOverdueBooks() {
        return borrowRepository.findOverdueBooks();
    }

    public Map<String, Object> getTransactionStats() {
        Map<String, Object> stats = new LinkedHashMap<>();

        // Most borrowed books
        List<Map<String, Object>> mostBorrowed = new ArrayList<>();
        List<Object[]> mbData = borrowRepository.findMostBorrowedBooks();
        for (int i = 0; i < Math.min(mbData.size(), 5); i++) {
            Object[] row = mbData.get(i);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("title", row[0]);
            item.put("author", row[1]);
            item.put("borrow_count", row[2]);
            mostBorrowed.add(item);
        }
        stats.put("most_borrowed", mostBorrowed);

        // Top borrowers
        List<Map<String, Object>> topBorrowers = new ArrayList<>();
        List<Object[]> tbData = borrowRepository.findTopBorrowers();
        for (int i = 0; i < Math.min(tbData.size(), 5); i++) {
            Object[] row = tbData.get(i);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", row[0]);
            item.put("email", row[1]);
            item.put("total_borrows", row[2]);
            item.put("total_fines", row[3]);
            topBorrowers.add(item);
        }
        stats.put("top_borrowers", topBorrowers);

        // Active borrows count
        stats.put("active_borrows", borrowRepository.countByReturnDateIsNull());

        // Total fines
        stats.put("total_fines", borrowRepository.totalFinesCollected());

        return stats;
    }
}
