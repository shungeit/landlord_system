package com.landlord.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "rooms")
public class Room {
    @Id
    private String id; // user-defined, e.g. "101", "A-201"

    @Column(nullable = false)
    private String building;

    @Column(nullable = false)
    private String status = "vacant"; // vacant or occupied

    private String tenant;
    private String phone;

    @Column(name = "id_card")
    private String idCard;

    private BigDecimal rent = BigDecimal.ZERO;

    @Column(name = "lease_start")
    private LocalDate leaseStart;

    @Column(name = "lease_end")
    private LocalDate leaseEnd;

    @Column(name = "water_reading")
    private Double waterReading = 0.0;

    @Column(name = "elec_reading")
    private Double elecReading = 0.0;

    @Column(name = "start_water")
    private Double startWater = 0.0;

    @Column(name = "start_elec")
    private Double startElec = 0.0;

    @Column(name = "contract_status")
    private String contractStatus = "unsigned"; // signed or unsigned

    private BigDecimal deposit = BigDecimal.ZERO;

    @Column(columnDefinition = "TEXT")
    private String photo; // file path stored as UUID filename

    @Column(name = "sign_date")
    private LocalDate signDate;
}
