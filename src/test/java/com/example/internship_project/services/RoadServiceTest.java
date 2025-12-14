package com.example.internship_project.services;

import com.example.internship_project.model.RoadInfo;
import com.example.internship_project.model.request.RoadRequest;
import com.example.internship_project.model.response.RoadResponse;
import com.example.internship_project.model.entity.City;
import com.example.internship_project.model.entity.Road;
import com.example.internship_project.repositories.CityRepository;
import com.example.internship_project.repositories.RoadRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoadServiceTest {

    @Mock
    private RoadRepository roadRepository;

    @Mock
    private CityRepository cityRepository;

    @InjectMocks
    private RoadService roadService;

    private City jakarta;
    private City bandung;

    @BeforeEach
    void setUp() {
        jakarta = new City("Jakarta");
        jakarta.setId(UUID.randomUUID());

        bandung = new City("Bandung");
        bandung.setId(UUID.randomUUID());
    }

    @Test
    void testCreateRoadsWithExistingCities() {
        RoadInfo info = new RoadInfo("Jakarta", "Bandung", 180L);
        RoadRequest roadRequest = new RoadRequest(List.of(info));

        when(cityRepository.findByNameIgnoreCase("Jakarta")).thenReturn(Optional.of(jakarta));
        when(cityRepository.findByNameIgnoreCase("Bandung")).thenReturn(Optional.of(bandung));

        Road savedRoad = new Road();
        savedRoad.setId(UUID.randomUUID());
        savedRoad.setFromCity(jakarta);
        savedRoad.setToCity(bandung);
        savedRoad.setTravelTime(180L);

        when(roadRepository.save(any(Road.class))).thenReturn(savedRoad);

        RoadResponse response = roadService.createRoads(roadRequest);

        assertNotNull(response);
        assertNotNull(response.getListOfRoads());
        assertEquals(1, response.getListOfRoads().size());
        assertEquals("Jakarta", response.getListOfRoads().get(0).getFromCity().getName());
        assertEquals("Bandung", response.getListOfRoads().get(0).getToCity().getName());
        assertEquals(180, response.getListOfRoads().get(0).getTravelTime());

        verify(cityRepository, times(1)).findByNameIgnoreCase("Jakarta");
        verify(cityRepository, times(1)).findByNameIgnoreCase("Bandung");
        verify(cityRepository, never()).save(any(City.class));
        verify(roadRepository, times(1)).save(any(Road.class));
    }

    @Test
    void testCreateRoadsWithNewCities() {
        RoadInfo info = new RoadInfo("NewCity1", "NewCity2", 120L);
        RoadRequest roadRequest = new RoadRequest(List.of(info));

        when(cityRepository.findByNameIgnoreCase("NewCity1")).thenReturn(Optional.empty());
        when(cityRepository.findByNameIgnoreCase("NewCity2")).thenReturn(Optional.empty());

        City newCity1 = new City();
        newCity1.setId(UUID.randomUUID());
        newCity1.setName("NewCity1");

        City newCity2 = new City();
        newCity2.setId(UUID.randomUUID());
        newCity2.setName("NewCity2");

        when(cityRepository.save(any(City.class)))
                .thenReturn(newCity1)
                .thenReturn(newCity2);

        Road savedRoad = new Road();
        savedRoad.setId(UUID.randomUUID());
        savedRoad.setFromCity(newCity1);
        savedRoad.setToCity(newCity2);
        savedRoad.setTravelTime(120L);

        when(roadRepository.save(any(Road.class))).thenReturn(savedRoad);

        RoadResponse response = roadService.createRoads(roadRequest);

        assertNotNull(response);
        assertEquals(1, response.getListOfRoads().size());
        verify(cityRepository, times(2)).save(any(City.class));
        verify(roadRepository, times(1)).save(any(Road.class));
    }

    @Test
    void testCreateRoadsMultipleRoads() {
        RoadInfo info1 = new RoadInfo("Jakarta", "Bandung", 180L);
        RoadInfo info2 = new RoadInfo("Bandung", "Jakarta", 200L);
        RoadRequest roadRequest = new RoadRequest(List.of(info1, info2));

        when(cityRepository.findByNameIgnoreCase("Jakarta")).thenReturn(Optional.of(jakarta));
        when(cityRepository.findByNameIgnoreCase("Bandung")).thenReturn(Optional.of(bandung));

        Road road1 = new Road();
        road1.setFromCity(jakarta);
        road1.setToCity(bandung);
        road1.setTravelTime(180L);

        Road road2 = new Road();
        road2.setFromCity(bandung);
        road2.setToCity(jakarta);
        road2.setTravelTime(200L);

        when(roadRepository.save(any(Road.class)))
                .thenReturn(road1)
                .thenReturn(road2);

        RoadResponse response = roadService.createRoads(roadRequest);

        assertNotNull(response);
        assertEquals(2, response.getListOfRoads().size());
        verify(roadRepository, times(2)).save(any(Road.class));
    }

    @Test
    void testCreateRoadsNegativeTravelTime() {
        RoadInfo info = new RoadInfo("Jakarta", "Bandung", -100L);
        RoadRequest roadRequest = new RoadRequest(List.of(info));

        Exception exception = assertThrows(IllegalArgumentException.class,
                () -> roadService.createRoads(roadRequest));

        assertTrue(exception.getMessage().contains("Travel time cannot be negative"));
    }

    @Test
    void testCreateRoadsZeroTravelTime() {
        RoadInfo info = new RoadInfo("Jakarta", "Bandung", 0L);
        RoadRequest roadRequest = new RoadRequest(List.of(info));

        when(cityRepository.findByNameIgnoreCase("Jakarta")).thenReturn(Optional.of(jakarta));
        when(cityRepository.findByNameIgnoreCase("Bandung")).thenReturn(Optional.of(bandung));

        Road savedRoad = new Road();
        savedRoad.setFromCity(jakarta);
        savedRoad.setToCity(bandung);
        savedRoad.setTravelTime(0L);

        when(roadRepository.save(any(Road.class))).thenReturn(savedRoad);

        RoadResponse response = roadService.createRoads(roadRequest);

        assertNotNull(response);
        assertEquals(1, response.getListOfRoads().size());
        assertEquals(0, response.getListOfRoads().get(0).getTravelTime());
    }

    @Test
    void testCreateRoadsEmptyList() {
        RoadRequest roadRequest = new RoadRequest(new ArrayList<>());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> roadService.createRoads(roadRequest)
        );

        assertEquals("the request can not be empty", exception.getMessage());
        verify(roadRepository, never()).save(any(Road.class));
    }

    @Test
    void testCreateRoadsCaseInsensitiveCityNames() {
        RoadInfo info = new RoadInfo("JAKARTA", "bandung", 180L);
        RoadRequest roadRequest = new RoadRequest(List.of(info));

        when(cityRepository.findByNameIgnoreCase("JAKARTA")).thenReturn(Optional.of(jakarta));
        when(cityRepository.findByNameIgnoreCase("bandung")).thenReturn(Optional.of(bandung));

        Road savedRoad = new Road();
        savedRoad.setId(UUID.randomUUID());
        savedRoad.setFromCity(jakarta);
        savedRoad.setToCity(bandung);
        savedRoad.setTravelTime(180L);

        when(roadRepository.save(any(Road.class))).thenReturn(savedRoad);

        RoadResponse response = roadService.createRoads(roadRequest);

        assertNotNull(response);
        assertEquals(1, response.getListOfRoads().size());
        verify(cityRepository, times(1)).findByNameIgnoreCase("JAKARTA");
        verify(cityRepository, times(1)).findByNameIgnoreCase("bandung");
    }
}
