package com.example.internship_project.services;

import com.example.internship_project.model.RoadInfo;
import com.example.internship_project.model.request.RoadRequest;
import com.example.internship_project.model.response.RoadResponse;
import com.example.internship_project.model.entity.City;
import com.example.internship_project.model.entity.Road;
import com.example.internship_project.repositories.CityRepository;
import com.example.internship_project.repositories.RoadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class RoadService {
    private final RoadRepository roadRepository;
    private final CityRepository cityRepository;

    public RoadResponse createRoads(RoadRequest request) {
        if (request.getRoadsDetails().isEmpty()) {
            throw new IllegalArgumentException("the request can not be empty");
        }

        return new RoadResponse(
                request.getRoadsDetails().stream()
                        .map(this::createRoad)
                        .collect(Collectors.toList())
        );
    }

    private Road createRoad(RoadInfo road) {
        Long travelTimeMinutes = road.getTravelTimeMinutes();
        if (travelTimeMinutes < 0) {
            throw new IllegalArgumentException("Travel time cannot be negative");
        }

        City fromCity = cityRepository.findByNameIgnoreCase(road.getFromCity())
                .orElseGet(() -> cityRepository.save(new City(road.getFromCity())));
        City toCity = cityRepository.findByNameIgnoreCase(road.getToCity())
                .orElseGet(() -> cityRepository.save(new City(road.getToCity())));

        Road result = new Road(fromCity, toCity, travelTimeMinutes);
        return roadRepository.save(result);
    }
}
