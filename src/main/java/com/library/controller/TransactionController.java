package com.library.controller;

import com.library.entity.BorrowRecord;
import com.library.service.BorrowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private BorrowService borrowService;

    @GetMapping
    public List<Map<String, Object>> getAllRecords() {
        return borrowService.getAllRecords().stream().map(this::mapRecord).toList();
    }

    @GetMapping("/active")
    public List<Map<String, Object>> getActiveBorrows() {
        return borrowService.getActiveBorrows().stream().map(br -> {
            Map<String, Object> map = mapRecord(br);
            long daysOverdue = 0;
            if (br.getDueDate().isBefore(LocalDate.now())) {
                daysOverdue = ChronoUnit.DAYS.between(br.getDueDate(), LocalDate.now());
            }
            map.put("days_overdue", daysOverdue);
            return map;
        }).toList();
    }

    @PostMapping("/issue")
    public ResponseEntity<Map<String, Object>> issueBook(@RequestBody Map<String, Long> request) {
        Long userId = request.get("user_id");
        Long bookId = request.get("book_id");
        if (userId == null || bookId == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "user_id and book_id are required"));
        }
        Map<String, Object> result = borrowService.issueBook(userId, bookId);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PutMapping("/return/{id}")
    public ResponseEntity<Map<String, Object>> returnBook(@PathVariable Long id) {
        Map<String, Object> result = borrowService.returnBook(id);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/history/{userId}")
    public List<Map<String, Object>> getUserHistory(@PathVariable Long userId) {
        return borrowService.getUserHistory(userId).stream().map(br -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", br.getId());
            map.put("book_title", br.getBook().getTitle());
            map.put("book_author", br.getBook().getAuthor());
            map.put("issue_date", br.getIssueDate());
            map.put("due_date", br.getDueDate());
            map.put("return_date", br.getReturnDate());
            map.put("fine_amount", br.getFineAmount());
            return map;
        }).toList();
    }

    @GetMapping("/overdue")
    public List<Map<String, Object>> getOverdueBooks() {
        return borrowService.getOverdueBooks().stream().map(br -> {
            Map<String, Object> map = mapRecord(br);
            long daysOverdue = ChronoUnit.DAYS.between(br.getDueDate(), LocalDate.now());
            map.put("days_overdue", daysOverdue);
            map.put("estimated_fine", daysOverdue * 2);
            return map;
        }).toList();
    }

    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        return borrowService.getTransactionStats();
    }

    // Helper to map BorrowRecord to JSON-friendly Map
    private Map<String, Object> mapRecord(BorrowRecord br) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", br.getId());
        map.put("user_id", br.getUser().getId());
        map.put("user_name", br.getUser().getName());
        map.put("book_id", br.getBook().getId());
        map.put("book_title", br.getBook().getTitle());
        map.put("book_author", br.getBook().getAuthor());
        map.put("issue_date", br.getIssueDate());
        map.put("due_date", br.getDueDate());
        map.put("return_date", br.getReturnDate());
        map.put("fine_amount", br.getFineAmount());
        return map;
    }
}
