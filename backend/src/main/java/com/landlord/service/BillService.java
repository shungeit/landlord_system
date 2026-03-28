package com.landlord.service;

import com.landlord.entity.Bill;
import com.landlord.entity.Room;
import com.landlord.entity.SystemSettings;
import com.landlord.repository.BillRepository;
import com.landlord.repository.RoomRepository;
import com.landlord.repository.SystemSettingsRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class BillService {
    private final BillRepository billRepo;
    private final RoomRepository roomRepo;
    private final SystemSettingsRepository settingsRepo;

    public BillService(BillRepository billRepo, RoomRepository roomRepo, SystemSettingsRepository settingsRepo) {
        this.billRepo = billRepo;
        this.roomRepo = roomRepo;
        this.settingsRepo = settingsRepo;
    }

    public List<Bill> listAll(String startDate, String endDate) {
        if (startDate != null && endDate != null) {
            return billRepo.findByDateRange(LocalDate.parse(startDate), LocalDate.parse(endDate));
        }
        return billRepo.findAll();
    }

    public List<Bill> listByRoom(String roomId) {
        return billRepo.findByRoomIdOrderByDateDesc(roomId);
    }

    public Bill createBill(Map<String, Object> body) {
        String roomId = (String) body.get("roomId");
        Room room = roomRepo.findById(roomId).orElseThrow(() -> new RuntimeException("房间不存在"));
        SystemSettings settings = settingsRepo.findById(1L).orElse(new SystemSettings());

        double newWater = Double.parseDouble(body.get("newWaterReading").toString());
        double newElec = Double.parseDouble(body.get("newElecReading").toString());
        double prevWater = room.getWaterReading();
        double prevElec = room.getElecReading();

        double waterUsage = Math.max(0, newWater - prevWater);
        double elecUsage = Math.max(0, newElec - prevElec);

        BigDecimal waterCost = BigDecimal.valueOf(waterUsage).multiply(settings.getWaterPrice()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal elecCost = BigDecimal.valueOf(elecUsage).multiply(settings.getElecPrice()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = room.getRent().add(waterCost).add(elecCost);

        Bill bill = new Bill();
        bill.setRoomId(roomId);
        bill.setTenant(room.getTenant());
        bill.setRent(room.getRent());
        bill.setWaterUsage(waterUsage);
        bill.setWaterCost(waterCost);
        bill.setElecUsage(elecUsage);
        bill.setElecCost(elecCost);
        bill.setTotal(total);
        bill.setNewWaterReading(newWater);
        bill.setNewElecReading(newElec);
        bill.setStatus("unpaid");

        String dateStr = body.get("date") != null ? (String) body.get("date") : LocalDate.now().toString();
        bill.setDate(LocalDate.parse(dateStr));

        bill = billRepo.save(bill);

        // Update room meter readings
        room.setWaterReading(newWater);
        room.setElecReading(newElec);
        roomRepo.save(room);

        return bill;
    }

    public Bill updateBill(Long id, Map<String, Object> body) {
        Bill bill = billRepo.findById(id).orElseThrow(() -> new RuntimeException("账单不存在"));
        if (body.containsKey("rent")) bill.setRent(new BigDecimal(body.get("rent").toString()));
        if (body.containsKey("waterCost")) bill.setWaterCost(new BigDecimal(body.get("waterCost").toString()));
        if (body.containsKey("elecCost")) bill.setElecCost(new BigDecimal(body.get("elecCost").toString()));
        if (body.containsKey("status")) bill.setStatus((String) body.get("status"));
        bill.setTotal(bill.getRent().add(bill.getWaterCost()).add(bill.getElecCost()));
        return billRepo.save(bill);
    }

    public void deleteBill(Long id) {
        billRepo.deleteById(id);
    }

    public Bill togglePay(Long id) {
        Bill bill = billRepo.findById(id).orElseThrow(() -> new RuntimeException("账单不存在"));
        bill.setStatus("paid".equals(bill.getStatus()) ? "unpaid" : "paid");
        return billRepo.save(bill);
    }

    public String exportCsv(String startDate, String endDate) {
        List<Bill> bills = listAll(startDate, endDate);
        StringBuilder sb = new StringBuilder();
        sb.append("\uFEFF"); // BOM for Excel UTF-8
        sb.append("日期,房源编号,租客,房租,本月水用量,本月水费,本月电用量,本月电费,合计应收,状态\n");
        for (Bill b : bills) {
            sb.append(b.getDate()).append(",")
              .append(b.getRoomId()).append(",")
              .append(nullSafe(b.getTenant())).append(",")
              .append(b.getRent()).append(",")
              .append(String.format("%.1f", b.getWaterUsage())).append(",")
              .append(b.getWaterCost()).append(",")
              .append(String.format("%.1f", b.getElecUsage())).append(",")
              .append(b.getElecCost()).append(",")
              .append(b.getTotal()).append(",")
              .append("paid".equals(b.getStatus()) ? "已收款" : "未收款").append("\n");
        }
        return sb.toString();
    }

    private String nullSafe(String s) { return s != null ? s : ""; }
}
