package com.landlord.controller;

import com.landlord.repository.UserRepository;
import com.landlord.service.BillService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/bills")
public class BillController {
    private final BillService billService;
    private final UserRepository userRepo;

    public BillController(BillService billService, UserRepository userRepo) {
        this.billService = billService;
        this.userRepo = userRepo;
    }

    @GetMapping
    public ResponseEntity<?> list(Authentication auth,
                                   @RequestParam(required = false) String startDate,
                                   @RequestParam(required = false) String endDate) {
        try {
            var user = userRepo.findByUsername(auth.getName()).orElseThrow();
            if ("TENANT".equals(user.getRole()) && user.getRoomId() != null) {
                return ResponseEntity.ok(billService.listByRoom(user.getRoomId()));
            }
            return ResponseEntity.ok(billService.listAll(startDate, endDate));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        try {
            return ResponseEntity.ok(billService.createBill(body));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            return ResponseEntity.ok(billService.updateBill(id, body));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            billService.deleteBill(id);
            return ResponseEntity.ok(Map.of("message", "删除成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{id}/toggle-pay")
    public ResponseEntity<?> togglePay(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(billService.togglePay(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(@RequestParam(required = false) String startDate,
                                          @RequestParam(required = false) String endDate) {
        String csv = billService.exportCsv(startDate, endDate);
        String filename = "账单导出_" + LocalDate.now() + ".csv";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodeFilename(filename))
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(csv.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private String encodeFilename(String filename) {
        try {
            return java.net.URLEncoder.encode(filename, "UTF-8").replace("+", "%20");
        } catch (Exception e) {
            return filename;
        }
    }
}
