package com.library.controller;

import com.library.entity.User;
import com.library.entity.BorrowRecord;
import com.library.service.UserService;
import com.library.service.BorrowService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private BorrowService borrowService;

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable Long id) {
        Optional<User> userOpt = userService.getUserById(id);
        if (userOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        User user = userOpt.get();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", user.getId());
        response.put("name", user.getName());
        response.put("email", user.getEmail());
        response.put("phone", user.getPhone());
        response.put("created_at", user.getCreatedAt());

        // Include borrow history (JOIN query)
        List<BorrowRecord> history = borrowService.getUserHistory(id);
        List<Map<String, Object>> historyList = new ArrayList<>();
        for (BorrowRecord br : history) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("record_id", br.getId());
            item.put("title", br.getBook().getTitle());
            item.put("author", br.getBook().getAuthor());
            item.put("issue_date", br.getIssueDate());
            item.put("due_date", br.getDueDate());
            item.put("return_date", br.getReturnDate());
            item.put("fine_amount", br.getFineAmount());
            historyList.add(item);
        }
        response.put("borrow_history", historyList);

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> addUser(@Valid @RequestBody User user) {
        User saved = userService.addUser(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("id", saved.getId(), "message", "User added successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, String>> updateUser(@PathVariable Long id, @RequestBody User user) {
        userService.updateUser(id, user);
        return ResponseEntity.ok(Map.of("message", "User updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(Map.of("message", "User deleted successfully"));
    }
}
