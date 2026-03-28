package com.landlord.repository;

import com.landlord.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RoomRepository extends JpaRepository<Room, String> {
    List<Room> findByStatus(String status);
    long countByStatus(String status);
}
