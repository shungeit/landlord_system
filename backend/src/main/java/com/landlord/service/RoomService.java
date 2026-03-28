package com.landlord.service;

import com.landlord.entity.Room;
import com.landlord.entity.User;
import com.landlord.repository.RoomRepository;
import com.landlord.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class RoomService {
    private final RoomRepository roomRepo;
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    @Value("${upload.path}")
    private String uploadPath;

    public RoomService(RoomRepository roomRepo, UserRepository userRepo, PasswordEncoder encoder) {
        this.roomRepo = roomRepo;
        this.userRepo = userRepo;
        this.encoder = encoder;
    }

    public List<Room> listAll() {
        return roomRepo.findAll();
    }

    public Room getById(String id) {
        return roomRepo.findById(id).orElseThrow(() -> new RuntimeException("房间不存在"));
    }

    public Room addRoom(Map<String, Object> body) {
        String id = (String) body.get("id");
        if (roomRepo.existsById(id)) throw new RuntimeException("房号已存在");
        Room room = new Room();
        room.setId(id);
        room.setBuilding((String) body.get("building"));
        Object rentObj = body.get("rent");
        room.setRent(rentObj != null ? new BigDecimal(rentObj.toString()) : BigDecimal.ZERO);
        return roomRepo.save(room);
    }

    public Room updateRoom(String id, Map<String, Object> body) {
        Room room = getById(id);
        if (body.containsKey("building")) room.setBuilding((String) body.get("building"));
        if (body.containsKey("rent")) room.setRent(new BigDecimal(body.get("rent").toString()));
        if (body.containsKey("contractStatus")) room.setContractStatus((String) body.get("contractStatus"));
        return roomRepo.save(room);
    }

    public void deleteRoom(String id) {
        roomRepo.deleteById(id);
    }

    public Room checkin(String roomId, Map<String, Object> body) {
        Room room = getById(roomId);
        if ("occupied".equals(room.getStatus())) throw new RuntimeException("该房间已有租户");

        String name = (String) body.get("tenant");
        String phone = (String) body.get("phone");
        String idCard = (String) body.getOrDefault("idCard", "");
        BigDecimal rent = new BigDecimal(body.get("rent").toString());
        LocalDate leaseStart = LocalDate.parse((String) body.get("leaseStart"));
        Integer leasePeriod = body.get("leasePeriod") != null ? Integer.parseInt(body.get("leasePeriod").toString()) : 0;
        Double startWater = body.get("startWater") != null ? Double.parseDouble(body.get("startWater").toString()) : 0.0;
        Double startElec = body.get("startElec") != null ? Double.parseDouble(body.get("startElec").toString()) : 0.0;
        BigDecimal deposit = body.get("deposit") != null ? new BigDecimal(body.get("deposit").toString()) : BigDecimal.ZERO;

        LocalDate leaseEnd = leasePeriod > 0 ? leaseStart.plusMonths(leasePeriod) : null;

        room.setStatus("occupied");
        room.setTenant(name);
        room.setPhone(phone);
        room.setIdCard(idCard);
        room.setRent(rent);
        room.setLeaseStart(leaseStart);
        room.setLeaseEnd(leaseEnd);
        room.setStartWater(startWater);
        room.setStartElec(startElec);
        room.setWaterReading(startWater);
        room.setElecReading(startElec);
        room.setContractStatus("unsigned");
        room.setDeposit(deposit);

        // Create tenant user account
        if (phone != null && !phone.isEmpty() && !userRepo.existsByUsername(phone)) {
            String password = idCard.length() >= 6 ? idCard.substring(idCard.length() - 6) : "123456";
            User tenantUser = new User();
            tenantUser.setUsername(phone);
            tenantUser.setPassword(encoder.encode(password));
            tenantUser.setRole("TENANT");
            tenantUser.setRoomId(roomId);
            userRepo.save(tenantUser);
        }

        return roomRepo.save(room);
    }

    public Room checkout(String roomId) {
        Room room = getById(roomId);
        room.setStatus("vacant");
        room.setTenant(null);
        room.setPhone(null);
        room.setIdCard(null);
        room.setLeaseStart(null);
        room.setLeaseEnd(null);
        room.setStartWater(0.0);
        room.setStartElec(0.0);
        room.setContractStatus("unsigned");
        room.setDeposit(BigDecimal.ZERO);
        return roomRepo.save(room);
    }

    public Room signContract(String roomId) {
        Room room = getById(roomId);
        room.setContractStatus("signed");
        room.setSignDate(LocalDate.now());
        return roomRepo.save(room);
    }

    public String uploadPhoto(String roomId, MultipartFile file) throws IOException {
        Room room = getById(roomId);
        File dir = new File(uploadPath);
        if (!dir.exists()) dir.mkdirs();
        String ext = "";
        String orig = file.getOriginalFilename();
        if (orig != null && orig.contains(".")) ext = orig.substring(orig.lastIndexOf("."));
        String filename = UUID.randomUUID() + ext;
        file.transferTo(new File(dir, filename));
        room.setPhoto("/uploads/" + filename);
        roomRepo.save(room);
        return "/uploads/" + filename;
    }
}
