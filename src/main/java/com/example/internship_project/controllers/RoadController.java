package com.example.internship_project.controllers;

import com.example.internship_project.model.request.RoadRequest;
import com.example.internship_project.model.response.RoadResponse;
import com.example.internship_project.services.RoadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/roads")
public class RoadController {

    private final RoadService roadService;

    @PostMapping
    public ResponseEntity<RoadResponse> createRoads(@RequestBody RoadRequest request) {
        RoadResponse response = roadService.createRoads(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
