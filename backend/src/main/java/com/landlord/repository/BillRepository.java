package com.landlord.repository;

import com.landlord.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface BillRepository extends JpaRepository<Bill, Long> {
    List<Bill> findByRoomId(String roomId);
    List<Bill> findByRoomIdOrderByDateDesc(String roomId);

    @Query("SELECT b FROM Bill b WHERE b.date >= :start AND b.date <= :end ORDER BY b.date DESC")
    List<Bill> findByDateRange(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT b FROM Bill b WHERE b.roomId = :roomId ORDER BY b.date DESC")
    List<Bill> findLatestByRoomId(@Param("roomId") String roomId);

    @Query("SELECT SUM(b.total) FROM Bill b WHERE b.status = 'paid'")
    java.math.BigDecimal sumPaidTotal();

    @Query("SELECT SUM(b.total) FROM Bill b WHERE b.status = 'unpaid'")
    java.math.BigDecimal sumUnpaidTotal();

    @Query("SELECT b FROM Bill b WHERE b.roomId = :roomId AND b.date < :date ORDER BY b.date DESC")
    List<Bill> findPrevBills(@Param("roomId") String roomId, @Param("date") LocalDate date);

    @Query("SELECT b FROM Bill b WHERE b.roomId = :roomId AND FUNCTION('DATE_FORMAT', b.date, '%Y-%m') = :month ORDER BY b.date DESC")
    List<Bill> findByRoomIdAndMonth(@Param("roomId") String roomId, @Param("month") String month);

    @Query("SELECT b FROM Bill b WHERE b.date >= :start AND b.date <= :end ORDER BY b.date DESC")
    List<Bill> findByDateRangeDesc(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT SUM(b.rent) FROM Bill b WHERE b.date >= :start AND b.date <= :end")
    java.math.BigDecimal sumRentByRange(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT SUM(b.waterCost) FROM Bill b WHERE b.date >= :start AND b.date <= :end")
    java.math.BigDecimal sumWaterByRange(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT SUM(b.elecCost) FROM Bill b WHERE b.date >= :start AND b.date <= :end")
    java.math.BigDecimal sumElecByRange(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT SUM(b.total) FROM Bill b WHERE b.date >= :start AND b.date <= :end")
    java.math.BigDecimal sumTotalByRange(@Param("start") LocalDate start, @Param("end") LocalDate end);
}
