package com.library.config;

import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.entity.User;
import com.library.repository.BookRepository;
import com.library.repository.BorrowRecordRepository;
import com.library.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(BookRepository bookRepo, UserRepository userRepo, BorrowRecordRepository borrowRepo) {
        return args -> {
            // Only seed if database is empty
            if (bookRepo.count() > 0) {
                System.out.println("✓ Database already has data, skipping seed.");
                return;
            }

            System.out.println("⏳ Seeding database with sample data...");

            // ==================== BOOKS ====================
            List<Book> books = List.of(
                new Book("The Great Gatsby", "F. Scott Fitzgerald", "Fiction", "978-0743273565", true),
                new Book("To Kill a Mockingbird", "Harper Lee", "Fiction", "978-0061120084", true),
                new Book("1984", "George Orwell", "Fiction", "978-0451524935", false),
                new Book("Pride and Prejudice", "Jane Austen", "Fiction", "978-0141439518", true),
                new Book("A Brief History of Time", "Stephen Hawking", "Science", "978-0553380163", true),
                new Book("The Selfish Gene", "Richard Dawkins", "Science", "978-0198788607", false),
                new Book("Cosmos", "Carl Sagan", "Science", "978-0345539434", true),
                new Book("Sapiens", "Yuval Noah Harari", "History", "978-0062316097", true),
                new Book("Guns, Germs, and Steel", "Jared Diamond", "History", "978-0393354324", true),
                new Book("The Art of War", "Sun Tzu", "History", "978-1599869773", true),
                new Book("Clean Code", "Robert C. Martin", "Technology", "978-0132350884", false),
                new Book("Design Patterns", "Gang of Four", "Technology", "978-0201633610", true),
                new Book("The Pragmatic Programmer", "David Thomas", "Technology", "978-0135957059", true),
                new Book("Introduction to Algorithms", "Thomas H. Cormen", "Technology", "978-0262033848", true),
                new Book("Python Crash Course", "Eric Matthes", "Technology", "978-1593279288", true)
            );
            bookRepo.saveAll(books);

            // ==================== USERS ====================
            List<User> users = List.of(
                new User("Aarav Sharma", "aarav.sharma@email.com", "9876543210"),
                new User("Priya Patel", "priya.patel@email.com", "9876543211"),
                new User("Rohan Gupta", "rohan.gupta@email.com", "9876543212"),
                new User("Ananya Singh", "ananya.singh@email.com", "9876543213"),
                new User("Vikram Reddy", "vikram.reddy@email.com", "9876543214"),
                new User("Sneha Nair", "sneha.nair@email.com", "9876543215"),
                new User("Arjun Mehta", "arjun.mehta@email.com", "9876543216"),
                new User("Kavya Iyer", "kavya.iyer@email.com", "9876543217")
            );
            userRepo.saveAll(users);

            // ==================== BORROW RECORDS ====================
            // Refresh references
            List<Book> savedBooks = bookRepo.findAll();
            List<User> savedUsers = userRepo.findAll();

            BorrowRecord br1 = new BorrowRecord(savedUsers.get(0), savedBooks.get(2),
                    LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 15));
            br1.setReturnDate(LocalDate.of(2026, 3, 14));
            br1.setFineAmount(BigDecimal.ZERO);

            BorrowRecord br2 = new BorrowRecord(savedUsers.get(1), savedBooks.get(5),
                    LocalDate.of(2026, 3, 5), LocalDate.of(2026, 3, 19));
            br2.setReturnDate(LocalDate.of(2026, 3, 22));
            br2.setFineAmount(new BigDecimal("6.00"));

            BorrowRecord br3 = new BorrowRecord(savedUsers.get(2), savedBooks.get(10),
                    LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 24));

            BorrowRecord br4 = new BorrowRecord(savedUsers.get(0), savedBooks.get(5),
                    LocalDate.of(2026, 3, 15), LocalDate.of(2026, 3, 29));

            BorrowRecord br5 = new BorrowRecord(savedUsers.get(3), savedBooks.get(2),
                    LocalDate.of(2026, 3, 8), LocalDate.of(2026, 3, 22));

            borrowRepo.saveAll(List.of(br1, br2, br3, br4, br5));

            System.out.println("✓ Database seeded with 15 books, 8 users, and 5 borrow records.");
        };
    }
}
