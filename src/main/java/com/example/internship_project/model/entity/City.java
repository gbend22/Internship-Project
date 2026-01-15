package com.example.internship_project.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Setter
@Getter
@Entity
@NoArgsConstructor
@Table(name = "cities")

public class City {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false)
    private String name;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "from_city_id", cascade = CascadeType.ALL)
    private List<Road> fromRoad;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "to_city_id", cascade = CascadeType.ALL)
    private List<Road> toRoad;

    public City(String name) {
        this.name = name;
    }
}
