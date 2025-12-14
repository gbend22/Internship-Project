package com.example.internship_project.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Setter
@Getter
@Entity
@NoArgsConstructor
@Table(name = "roads")
public class Road {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_city_id", nullable = false)
    private City fromCity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_city_id", nullable = false)
    private City toCity;

    @Column(nullable = false)
    private Long travelTime;

    public Road(City fromCity, City toCity, Long travelTime) {
        this.fromCity = fromCity;
        this.toCity = toCity;
        this.travelTime = travelTime;
    }
}
