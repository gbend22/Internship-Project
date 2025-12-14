package com.example.internship_project.model.request;

import com.example.internship_project.model.RoadInfo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class RoadRequest {
    List<RoadInfo> roadsDetails;
}
