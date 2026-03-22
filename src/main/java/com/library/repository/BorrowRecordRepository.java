package com.library.repository;

import com.library.entity.BorrowRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    // All records ordered by issue date desc
    List<BorrowRecord> findAllByOrderByIssueDateDesc();

    // Active borrows (not returned)
    List<BorrowRecord> findByReturnDateIsNullOrderByDueDateAsc();

    // User's borrow history
    List<BorrowRecord> findByUserIdOrderByIssueDateDesc(Long userId);

    // Overdue books (not returned and past due date)
    @Query("SELECT br FROM BorrowRecord br WHERE br.returnDate IS NULL AND br.dueDate < CURRENT_DATE ORDER BY br.dueDate ASC")
    List<BorrowRecord> findOverdueBooks();

    // Most borrowed books (aggregation)
    @Query("SELECT br.book.title, br.book.author, COUNT(br) as cnt FROM BorrowRecord br " +
           "GROUP BY br.book.id, br.book.title, br.book.author ORDER BY cnt DESC")
    List<Object[]> findMostBorrowedBooks();

    // Top borrowers (aggregation)
    @Query("SELECT br.user.name, br.user.email, COUNT(br), COALESCE(SUM(br.fineAmount), 0) " +
           "FROM BorrowRecord br GROUP BY br.user.id, br.user.name, br.user.email ORDER BY COUNT(br) DESC")
    List<Object[]> findTopBorrowers();

    // Count active borrows
    long countByReturnDateIsNull();

    // Total fines collected
    @Query("SELECT COALESCE(SUM(br.fineAmount), 0) FROM BorrowRecord br")
    java.math.BigDecimal totalFinesCollected();

    // Check if a book is currently borrowed by checking active records
    boolean existsByBookIdAndReturnDateIsNull(Long bookId);
}
