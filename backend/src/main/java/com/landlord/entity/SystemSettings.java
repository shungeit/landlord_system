package com.landlord.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "system_settings")
public class SystemSettings {
    @Id
    private Long id = 1L;

    @Column(name = "water_price")
    private BigDecimal waterPrice = new BigDecimal("5.50");

    @Column(name = "elec_price")
    private BigDecimal elecPrice = new BigDecimal("0.65");
}
