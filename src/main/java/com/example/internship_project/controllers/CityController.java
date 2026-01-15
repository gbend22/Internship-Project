package com.example.internship_project.controllers;

import com.example.internship_project.model.request.CityRequest;
import com.example.internship_project.model.request.RoadRequest;
import com.example.internship_project.model.response.RoadResponse;
import com.example.internship_project.services.CityService;
import com.example.internship_project.services.RoadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/city")
public class CityController {

    private final CityService cityService;

    @DeleteMapping
    public ResponseEntity<Void> deleteCity(@RequestBody CityRequest request) {
        cityService.deleteCity(request);
        return ResponseEntity.ok().build();
    }
}