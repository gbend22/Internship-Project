package com.example.internship_project.model.response;

import com.example.internship_project.model.RoadInfo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class RouteResponse {
    private List<String> pathCities;
    private List<RoadInfo> pathRoads;
    private Long totalTravelTimeMinutes;
}
