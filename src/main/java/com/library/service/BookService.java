package com.library.service;

import com.library.entity.Book;
import com.library.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public List<Book> searchBooks(String search) {
        return bookRepository.searchBooks(search);
    }

    public List<Book> getByCategory(String category) {
        return bookRepository.findByCategoryIgnoreCase(category);
    }

    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    public Book addBook(Book book) {
        return bookRepository.save(book);
    }

    public Book updateBook(Long id, Book bookDetails) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));
        book.setTitle(bookDetails.getTitle());
        book.setAuthor(bookDetails.getAuthor());
        book.setCategory(bookDetails.getCategory());
        book.setIsbn(bookDetails.getIsbn());
        return bookRepository.save(book);
    }

    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new RuntimeException("Book not found with id: " + id);
        }
        bookRepository.deleteById(id);
    }

    public Map<String, Object> getBookStats() {
        Map<String, Object> stats = new LinkedHashMap<>();

        // Overview
        Map<String, Object> overview = new LinkedHashMap<>();
        overview.put("total_books", bookRepository.count());
        overview.put("available_books", bookRepository.countByAvailability(true));
        overview.put("borrowed_books", bookRepository.countByAvailability(false));
        stats.put("overview", overview);

        // By category
        List<Map<String, Object>> byCategory = new ArrayList<>();
        for (Object[] row : bookRepository.countByCategory()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("category", row[0]);
            item.put("count", row[1]);
            byCategory.add(item);
        }
        stats.put("by_category", byCategory);

        return stats;
    }

    public List<Book> getAvailableBooks() {
        return bookRepository.findByAvailabilityTrue();
    }
}
