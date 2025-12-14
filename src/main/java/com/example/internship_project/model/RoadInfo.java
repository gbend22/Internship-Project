package com.example.internship_project.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class RoadInfo {
    private String fromCity;
    private String toCity;
    private Long travelTimeMinutes;
}
