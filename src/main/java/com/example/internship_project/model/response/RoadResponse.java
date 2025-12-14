package com.example.internship_project.model.response;

import com.example.internship_project.model.entity.Road;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@AllArgsConstructor
@Getter
@Setter
public class RoadResponse {
    List<Road> listOfRoads;
}
