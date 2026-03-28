package com.landlord.controller;

import com.landlord.entity.Bill;
import com.landlord.entity.Room;
import com.landlord.repository.BillRepository;
import com.landlord.repository.RoomRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final RoomRepository roomRepo;
    private final BillRepository billRepo;

    public DashboardController(RoomRepository roomRepo, BillRepository billRepo) {
        this.roomRepo = roomRepo;
        this.billRepo = billRepo;
    }

    @GetMapping
    public ResponseEntity<?> stats(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        // Date range defaults to current month
        YearMonth now = YearMonth.now();
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : now.atDay(1);
        LocalDate end   = endDate   != null ? LocalDate.parse(endDate)   : now.atEndOfMonth();

        // Room counts (all-time)
        long total    = roomRepo.count();
        long occupied = roomRepo.countByStatus("occupied");

        // All-time paid/unpaid
        BigDecimal paidTotal   = safe(billRepo.sumPaidTotal());
        BigDecimal unpaidTotal = safe(billRepo.sumUnpaidTotal());

        // Filtered financial stats
        BigDecimal totalRent  = safe(billRepo.sumRentByRange(start, end));
        BigDecimal totalWater = safe(billRepo.sumWaterByRange(start, end));
        BigDecimal totalElec  = safe(billRepo.sumElecByRange(start, end));
        BigDecimal totalAmt   = safe(billRepo.sumTotalByRange(start, end));

        // Recent bills (from range, last 5)
        List<Bill> rangeBills = billRepo.findByDateRangeDesc(start, end);
        List<Map<String, Object>> recentBills = new ArrayList<>();
        rangeBills.stream().limit(5).forEach(b -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", b.getId());
            m.put("date", b.getDate().toString());
            m.put("roomId", b.getRoomId());
            m.put("tenant", b.getTenant());
            m.put("rent", b.getRent());
            m.put("waterCost", b.getWaterCost());
            m.put("elecCost", b.getElecCost());
            m.put("total", b.getTotal());
            m.put("status", b.getStatus());
            recentBills.add(m);
        });

        // Pending tasks for current month
        String currentMonth = LocalDate.now().toString().substring(0, 7);
        List<Room> occupiedRooms = roomRepo.findByStatus("occupied");
        List<Map<String, Object>> pendingTasks = new ArrayList<>();
        for (Room room : occupiedRooms) {
            List<Bill> monthBills = billRepo.findByRoomIdAndMonth(room.getId(), currentMonth);
            if (!monthBills.isEmpty()) {
                Bill bill = monthBills.get(0);
                Map<String, Object> t = new LinkedHashMap<>();
                t.put("type", "bill");
                t.put("billId", bill.getId());
                t.put("roomId", room.getId());
                t.put("building", room.getBuilding());
                t.put("tenant", room.getTenant());
                t.put("status", bill.getStatus());
                t.put("amount", bill.getTotal());
                t.put("date", bill.getDate().toString());
                pendingTasks.add(t);
            } else {
                Map<String, Object> t = new LinkedHashMap<>();
                t.put("type", "rent");
                t.put("billId", null);
                t.put("roomId", room.getId());
                t.put("building", room.getBuilding());
                t.put("tenant", room.getTenant());
                t.put("status", "unbilled");
                t.put("amount", room.getRent());
                t.put("date", currentMonth);
                pendingTasks.add(t);
            }
        }

        // Monthly chart (last 6 months)
        List<Bill> allBills = billRepo.findAll();
        Map<String, double[]> monthly = new LinkedHashMap<>();
        allBills.forEach(b -> {
            String month = b.getDate().toString().substring(0, 7);
            monthly.computeIfAbsent(month, k -> new double[]{0, 0, 0});
            monthly.get(month)[0] += b.getWaterCost().doubleValue();
            monthly.get(month)[1] += b.getElecCost().doubleValue();
            monthly.get(month)[2] += b.getRent().doubleValue();
        });

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalRooms", total);
        result.put("occupiedRooms", occupied);
        result.put("vacantRooms", total - occupied);
        result.put("paidTotal", paidTotal);
        result.put("unpaidTotal", unpaidTotal);
        result.put("filterRent", totalRent);
        result.put("filterWater", totalWater);
        result.put("filterElec", totalElec);
        result.put("filterTotal", totalAmt);
        result.put("recentBills", recentBills);
        result.put("pendingTasks", pendingTasks);
        result.put("monthlyChart", monthly);

        return ResponseEntity.ok(result);
    }

    private BigDecimal safe(BigDecimal v) { return v != null ? v : BigDecimal.ZERO; }
}
