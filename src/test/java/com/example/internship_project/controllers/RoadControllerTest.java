package com.example.internship_project.controllers;

import com.example.internship_project.model.RoadInfo;
import com.example.internship_project.model.request.RoadRequest;
import com.example.internship_project.repositories.CityRepository;
import com.example.internship_project.repositories.RoadRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RoadControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RoadRepository roadRepository;

    @Autowired
    private CityRepository cityRepository;

    @AfterEach
    void destruct() {
        roadRepository.deleteAll();
        cityRepository.deleteAll();
    }

    @Test
    void testCreateRoadsSuccess() throws Exception {
        RoadInfo roadInfo = new RoadInfo("Jakarta", "Bandung", 180L);
        RoadRequest request = new RoadRequest(List.of(roadInfo));

        mockMvc.perform(post("/roads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.listOfRoads").isArray())
                .andExpect(jsonPath("$.listOfRoads[0].travelTime").value(180));
    }

    @Test
    void testCreateRoadsMultipleRoads() throws Exception {
        RoadInfo roadInfo1 = new RoadInfo("Jakarta", "Bandung", 180L);
        RoadInfo roadInfo2 = new RoadInfo("Bandung", "Semarang", 240L);
        RoadRequest request = new RoadRequest(Arrays.asList(roadInfo1, roadInfo2));

        mockMvc.perform(post("/roads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.listOfRoads").isArray())
                .andExpect(jsonPath("$.listOfRoads.length()").value(2));
    }

    @Test
    void testCreateRoadsInvalidRequestNegativeTravelTime() throws Exception {
        RoadInfo roadInfo = new RoadInfo("Jakarta", "Bandung", -100L);
        RoadRequest request = new RoadRequest(List.of(roadInfo));

        mockMvc.perform(post("/roads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateRoadsEmptyRequest() throws Exception {
        RoadRequest request = new RoadRequest(List.of());

        mockMvc.perform(post("/roads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
