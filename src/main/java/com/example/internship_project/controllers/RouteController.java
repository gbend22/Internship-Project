package com.example.internship_project.controllers;

import com.example.internship_project.model.response.RouteResponse;
import com.example.internship_project.model.request.RouteRequest;
import com.example.internship_project.services.RouteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequiredArgsConstructor
@RequestMapping("/routes")
public class RouteController {

    private final RouteService routeService;

    @PostMapping("/fastest")
    public ResponseEntity<RouteResponse> fastest(@RequestBody RouteRequest request) {
        RouteResponse response = routeService.findShortestRoute(request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
