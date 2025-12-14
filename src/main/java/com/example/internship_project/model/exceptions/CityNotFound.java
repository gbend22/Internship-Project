package com.example.internship_project.model.exceptions;

public class CityNotFound extends RuntimeException {
    public CityNotFound(String cityName) {
        super("City not found: " + cityName);
    }
}