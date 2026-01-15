package com.example.internship_project.services;

import com.example.internship_project.model.RoadInfo;
import com.example.internship_project.model.request.CityRequest;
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
public class CityService {
    private final RoadRepository roadRepository;
    private final CityRepository cityRepository;

    public void deleteCity(CityRequest cityRequest){
        cityRepository.deleteByName(cityRequest.getCity());
    }
}
