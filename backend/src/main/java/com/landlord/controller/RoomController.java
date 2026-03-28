package com.landlord.controller;

import com.landlord.entity.Room;
import com.landlord.repository.UserRepository;
import com.landlord.service.RoomService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {
    private final RoomService roomService;
    private final UserRepository userRepo;

    public RoomController(RoomService roomService, UserRepository userRepo) {
        this.roomService = roomService;
        this.userRepo = userRepo;
    }

    @GetMapping
    public ResponseEntity<?> list(Authentication auth) {
        try {
            var user = userRepo.findByUsername(auth.getName()).orElseThrow();
            if ("TENANT".equals(user.getRole()) && user.getRoomId() != null) {
                return ResponseEntity.ok(List.of(roomService.getById(user.getRoomId())));
            }
            return ResponseEntity.ok(roomService.listAll());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> add(@RequestBody Map<String, Object> body) {
        try {
            return ResponseEntity.ok(roomService.addRoom(body));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable String id, @RequestBody Map<String, Object> body) {
        try {
            return ResponseEntity.ok(roomService.updateRoom(id, body));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        try {
            roomService.deleteRoom(id);
            return ResponseEntity.ok(Map.of("message", "删除成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/{id}/checkin")
    public ResponseEntity<?> checkin(@PathVariable String id, @RequestBody Map<String, Object> body) {
        try {
            Room room = roomService.checkin(id, body);
            return ResponseEntity.ok(Map.of(
                "room", room,
                "tenantAccount", body.getOrDefault("phone", ""),
                "tenantPassword", body.containsKey("idCard") ? getLastSix((String) body.get("idCard")) : "123456"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/{id}/checkout")
    public ResponseEntity<?> checkout(@PathVariable String id) {
        try {
            return ResponseEntity.ok(roomService.checkout(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/{id}/sign-contract")
    public ResponseEntity<?> signContract(@PathVariable String id) {
        try {
            return ResponseEntity.ok(roomService.signContract(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/{id}/photo")
    public ResponseEntity<?> uploadPhoto(@PathVariable String id, @RequestParam("file") MultipartFile file) {
        try {
            String url = roomService.uploadPhoto(id, file);
            return ResponseEntity.ok(Map.of("url", url));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    private String getLastSix(String idCard) {
        if (idCard == null || idCard.length() < 6) return "123456";
        return idCard.substring(idCard.length() - 6);
    }
}
