package com.landlord.controller;

import com.landlord.entity.User;
import com.landlord.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    public UserController(UserRepository userRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.encoder = encoder;
    }

    @GetMapping
    public ResponseEntity<List<User>> list() {
        List<User> users = userRepo.findAll();
        // Clear passwords before returning
        users.forEach(u -> u.setPassword(""));
        return ResponseEntity.ok(users);
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        try {
            String username = (String) body.get("username");
            String password = (String) body.get("password");
            String role = (String) body.getOrDefault("role", "TENANT");
            String roomId = (String) body.get("roomId");
            if (userRepo.existsByUsername(username))
                return ResponseEntity.badRequest().body(Map.of("message", "用户名已存在"));
            User u = new User();
            u.setUsername(username);
            u.setPassword(encoder.encode(password));
            u.setRole(role);
            u.setRoomId(roomId);
            u = userRepo.save(u);
            u.setPassword("");
            return ResponseEntity.ok(u);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            User u = userRepo.findById(id).orElseThrow(() -> new RuntimeException("用户不存在"));
            if (body.containsKey("role")) u.setRole((String) body.get("role"));
            if (body.containsKey("roomId")) u.setRoomId((String) body.get("roomId"));
            if (body.containsKey("password")) {
                String pw = (String) body.get("password");
                if (pw != null && !pw.isEmpty()) u.setPassword(encoder.encode(pw));
            }
            u = userRepo.save(u);
            u.setPassword("");
            return ResponseEntity.ok(u);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            userRepo.deleteById(id);
            return ResponseEntity.ok(Map.of("message", "删除成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
