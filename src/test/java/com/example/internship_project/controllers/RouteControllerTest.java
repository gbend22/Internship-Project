package com.example.internship_project.controllers;

import com.example.internship_project.model.RoadInfo;
import com.example.internship_project.model.request.RoadRequest;
import com.example.internship_project.model.request.RouteRequest;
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
class RouteControllerTest {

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
    void testFindFastestRouteSuccess() throws Exception {
        RoadInfo road1 = new RoadInfo("Jakarta", "Semarang", 300L);
        RoadInfo road2 = new RoadInfo("Semarang", "Surabaya", 210L);
        RoadRequest roadRequest = new RoadRequest(Arrays.asList(road1, road2));

        mockMvc.perform(post("/roads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(roadRequest)))
                .andExpect(status().isCreated());

        RouteRequest request = new RouteRequest("Jakarta", "Surabaya");

        mockMvc.perform(post("/routes/fastest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pathCities").isArray())
                .andExpect(jsonPath("$.pathCities.length()").value(3))
                .andExpect(jsonPath("$.pathCities[0]").value("Jakarta"))
                .andExpect(jsonPath("$.pathCities[1]").value("Semarang"))
                .andExpect(jsonPath("$.pathCities[2]").value("Surabaya"))
                .andExpect(jsonPath("$.pathRoads").isArray())
                .andExpect(jsonPath("$.pathRoads.length()").value(2))
                .andExpect(jsonPath("$.totalTravelTimeMinutes").value(510));
    }

    @Test
    void testFindFastestRouteDirectPath() throws Exception {
        RoadInfo road = new RoadInfo("Jakarta", "Bandung", 180L);
        RoadRequest roadRequest = new RoadRequest(List.of(road));

        mockMvc.perform(post("/roads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(roadRequest)))
                .andExpect(status().isCreated());

        RouteRequest request = new RouteRequest("Jakarta", "Bandung");

        mockMvc.perform(post("/routes/fastest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pathCities.length()").value(2))
                .andExpect(jsonPath("$.pathRoads.length()").value(1))
                .andExpect(jsonPath("$.totalTravelTimeMinutes").value(180));
    }

    @Test
    void testFindFastestRouteCityNotFound() throws Exception {
        RouteRequest request = new RouteRequest("NonExistent", "Jakarta");

        mockMvc.perform(post("/routes/fastest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testFindFastestRoute_NoRouteFound() throws Exception {
        RoadInfo road1 = new RoadInfo("Jakarta", "Bandung", 180L);
        RoadInfo road2 = new RoadInfo("NewYork", "Boston", 100L);
        RoadRequest roadRequest = new RoadRequest(Arrays.asList(road1, road2));

        mockMvc.perform(post("/roads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(roadRequest)))
                .andExpect(status().isCreated());

        RouteRequest request = new RouteRequest("Jakarta", "NewYork");

        mockMvc.perform(post("/routes/fastest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testFindFastestRouteSameSourceAndDestination() throws Exception {
        RoadInfo road = new RoadInfo("Jakarta", "Bandung", 180L);
        RoadRequest roadRequest = new RoadRequest(List.of(road));

        mockMvc.perform(post("/roads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(roadRequest)))
                .andExpect(status().isCreated());

        RouteRequest request = new RouteRequest("Jakarta", "Jakarta");

        mockMvc.perform(post("/routes/fastest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pathCities.length()").value(1))
                .andExpect(jsonPath("$.pathRoads.length()").value(0))
                .andExpect(jsonPath("$.totalTravelTimeMinutes").value(0));
    }

    @Test
    void testFindFastestRouteMissingRequestBody() throws Exception {
        mockMvc.perform(post("/routes/fastest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isNotFound());
    }
}