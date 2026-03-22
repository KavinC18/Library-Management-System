package com.library.repository;

import com.library.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    // Search by title, author, or category (case-insensitive)
    @Query("SELECT b FROM Book b WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(b.author) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(b.category) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Book> searchBooks(String search);

    // Filter by category
    List<Book> findByCategoryIgnoreCase(String category);

    // Count by availability
    long countByAvailability(Boolean availability);

    // Count by category (for aggregation)
    @Query("SELECT b.category, COUNT(b) FROM Book b GROUP BY b.category ORDER BY COUNT(b) DESC")
    List<Object[]> countByCategory();

    // Find available books only
    List<Book> findByAvailabilityTrue();
}
