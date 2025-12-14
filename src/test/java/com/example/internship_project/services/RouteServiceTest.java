package com.example.internship_project.services;

import com.example.internship_project.model.request.RouteRequest;
import com.example.internship_project.model.response.RouteResponse;
import com.example.internship_project.model.entity.City;
import com.example.internship_project.model.entity.Road;
import com.example.internship_project.model.exceptions.CityNotFound;
import com.example.internship_project.model.exceptions.NoRouteFound;
import com.example.internship_project.repositories.CityRepository;
import com.example.internship_project.repositories.RoadRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RouteServiceTest {

    @Mock
    private CityRepository cityRepository;

    @Mock
    private RoadRepository roadRepository;

    @InjectMocks
    private RouteService routeService;

    private City jakarta;
    private City bandung;
    private City semarang;
    private City surabaya;
    private List<Road> roads;

    @BeforeEach
    void setUp() {
        jakarta = new City("Jakarta");
        jakarta.setId(UUID.randomUUID());

        bandung = new City("Bandung");
        bandung.setId(UUID.randomUUID());

        semarang = new City("Semarang");
        semarang.setId(UUID.randomUUID());

        surabaya = new City("Surabaya");
        surabaya.setId(UUID.randomUUID());

        Road road1 = new Road(jakarta, bandung, 180L);
        road1.setId(UUID.randomUUID());

        Road road2 = new Road(bandung, semarang, 240L);
        road2.setId(UUID.randomUUID());

        Road road3 = new Road(semarang, surabaya, 210L);
        road3.setId(UUID.randomUUID());

        Road road4 = new Road(jakarta, semarang, 300L);
        road4.setId(UUID.randomUUID());

        Road road5 = new Road(jakarta, surabaya, 700L);
        road5.setId(UUID.randomUUID());

        roads = Arrays.asList(road1, road2, road3, road4, road5);
    }

    @Test
    void testFindShortestRouteDirectRoute() {
        RouteRequest request = new RouteRequest("Jakarta", "Surabaya");

        when(cityRepository.findByNameIgnoreCase("Jakarta")).thenReturn(Optional.of(jakarta));
        when(cityRepository.findByNameIgnoreCase("Surabaya")).thenReturn(Optional.of(surabaya));
        when(roadRepository.findAll()).thenReturn(roads);

        RouteResponse response = routeService.findShortestRoute(request);

        assertNotNull(response);
        assertEquals(510, response.getTotalTravelTimeMinutes());
        assertEquals(3, response.getPathCities().size());
        assertEquals("Jakarta", response.getPathCities().get(0));
        assertEquals("Semarang", response.getPathCities().get(1));
        assertEquals("Surabaya", response.getPathCities().get(2));
        assertEquals(2, response.getPathRoads().size());
    }

    @Test
    void testFindShortestRouteShortPath() {
        RouteRequest request = new RouteRequest("Jakarta", "Bandung");

        when(cityRepository.findByNameIgnoreCase("Jakarta")).thenReturn(Optional.of(jakarta));
        when(cityRepository.findByNameIgnoreCase("Bandung")).thenReturn(Optional.of(bandung));
        when(roadRepository.findAll()).thenReturn(roads);

        RouteResponse response = routeService.findShortestRoute(request);

        assertNotNull(response);
        assertEquals(180, response.getTotalTravelTimeMinutes());
        assertEquals(2, response.getPathCities().size());
        assertEquals("Jakarta", response.getPathCities().get(0));
        assertEquals("Bandung", response.getPathCities().get(1));
        assertEquals(1, response.getPathRoads().size());
    }

    @Test
    void testFindShortestRouteNoPathExists() {
        City newYork = new City("NewYork");

        RouteRequest request = new RouteRequest("Jakarta", "NewYork");

        when(cityRepository.findByNameIgnoreCase("Jakarta")).thenReturn(Optional.of(jakarta));
        when(cityRepository.findByNameIgnoreCase("NewYork")).thenReturn(Optional.of(newYork));
        when(roadRepository.findAll()).thenReturn(roads);

        Exception exception = assertThrows(NoRouteFound.class, () -> {
            routeService.findShortestRoute(request);
        });

        assertTrue(exception.getMessage().contains("No route found"));
    }

    @Test
    void testFindShortestRouteSourceCityNotFound() {
        RouteRequest request = new RouteRequest("NonExistent", "Jakarta");

        when(cityRepository.findByNameIgnoreCase("NonExistent")).thenReturn(Optional.empty());

        Exception exception = assertThrows(CityNotFound.class, () -> {
            routeService.findShortestRoute(request);
        });

        assertTrue(exception.getMessage().contains("City not found") ||
                exception.getMessage().contains("NonExistent"));
    }

    @Test
    void testFindShortestRouteDestinationCityNotFound() {
        RouteRequest request = new RouteRequest("Jakarta", "NonExistent");

        when(cityRepository.findByNameIgnoreCase("Jakarta")).thenReturn(Optional.of(jakarta));
        when(cityRepository.findByNameIgnoreCase("NonExistent")).thenReturn(Optional.empty());

        Exception exception = assertThrows(CityNotFound.class, () -> {
            routeService.findShortestRoute(request);
        });

        assertTrue(exception.getMessage().contains("City not found"));
    }

    @Test
    void testFindShortestRouteSameSourceAndDestination() {
        RouteRequest request = new RouteRequest("Jakarta", "Jakarta");

        when(cityRepository.findByNameIgnoreCase("Jakarta")).thenReturn(Optional.of(jakarta));
        when(roadRepository.findAll()).thenReturn(roads);

        RouteResponse response = routeService.findShortestRoute(request);

        assertNotNull(response);
        assertEquals(0, response.getTotalTravelTimeMinutes());
        assertEquals(1, response.getPathCities().size());
        assertEquals("Jakarta", response.getPathCities().get(0));
        assertEquals(0, response.getPathRoads().size());
    }

    @Test
    void testFindShortestRouteCaseInsensitive() {
        RouteRequest request = new RouteRequest("jakarta", "SURABAYA");

        when(cityRepository.findByNameIgnoreCase("jakarta")).thenReturn(Optional.of(jakarta));
        when(cityRepository.findByNameIgnoreCase("Jakarta")).thenReturn(Optional.of(jakarta));
        when(cityRepository.findByNameIgnoreCase("SURABAYA")).thenReturn(Optional.of(surabaya));
        when(cityRepository.findByNameIgnoreCase("Surabaya")).thenReturn(Optional.of(surabaya));
        when(roadRepository.findAll()).thenReturn(roads);

        RouteResponse response = routeService.findShortestRoute(request);

        assertNotNull(response);
        assertEquals(510, response.getTotalTravelTimeMinutes());
    }

    @Test
    void testFindShortestRouteVerifyPathCorrectness() {
        RouteRequest request = new RouteRequest("Jakarta", "Surabaya");

        when(cityRepository.findByNameIgnoreCase("Jakarta")).thenReturn(Optional.of(jakarta));
        when(cityRepository.findByNameIgnoreCase("Surabaya")).thenReturn(Optional.of(surabaya));
        when(roadRepository.findAll()).thenReturn(roads);

        RouteResponse response = routeService.findShortestRoute(request);

        assertEquals(2, response.getPathRoads().size());
        assertEquals("Jakarta", response.getPathRoads().get(0).getFromCity());
        assertEquals("Semarang", response.getPathRoads().get(0).getToCity());
        assertEquals(300L, response.getPathRoads().get(0).getTravelTimeMinutes());

        assertEquals("Semarang", response.getPathRoads().get(1).getFromCity());
        assertEquals("Surabaya", response.getPathRoads().get(1).getToCity());
        assertEquals(210L, response.getPathRoads().get(1).getTravelTimeMinutes());
    }
}
