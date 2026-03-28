package com.landlord.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "bills")
public class Bill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate date;

    @Column(name = "room_id", nullable = false)
    private String roomId;

    private String tenant;

    private BigDecimal rent = BigDecimal.ZERO;

    @Column(name = "water_usage")
    private Double waterUsage = 0.0;

    @Column(name = "water_cost")
    private BigDecimal waterCost = BigDecimal.ZERO;

    @Column(name = "elec_usage")
    private Double elecUsage = 0.0;

    @Column(name = "elec_cost")
    private BigDecimal elecCost = BigDecimal.ZERO;

    private BigDecimal total = BigDecimal.ZERO;

    @Column(nullable = false)
    private String status = "unpaid"; // paid or unpaid

    @Column(name = "new_water_reading")
    private Double newWaterReading = 0.0;

    @Column(name = "new_elec_reading")
    private Double newElecReading = 0.0;
}
