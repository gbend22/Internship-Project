package com.example.internship_project.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class RouteRequest {
    private String sourceCity;
    private String destinationCity;
}