package com.nimbleways.springboilerplate.entities;

import lombok.*;

import java.time.LocalDate;

import javax.persistence.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "lead_time")
    private Integer leadTime;

    @Column(name = "available")
    private Integer available;

    @Column(name = "type")
    private String type;

    @Column(name = "name")
    private String name;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "season_start_date")
    private LocalDate seasonStartDate;

    @Column(name = "season_end_date")
    private LocalDate seasonEndDate;



    //version Controll by JPA For double Update
    @Version
    @Column(name = "version")
    private Long version;

    public Product(Long id, Integer leadTime, Integer available, String type, String name, LocalDate expiryDate,
            LocalDate seasonStartDate, LocalDate seasonEndDate) {
        this.id = id;
        this.leadTime = leadTime;
        this.available = available;
        this.type = type;
        this.name = name;
        this.expiryDate = expiryDate;
        this.seasonStartDate = seasonStartDate;
        this.seasonEndDate = seasonEndDate;
    }
}
