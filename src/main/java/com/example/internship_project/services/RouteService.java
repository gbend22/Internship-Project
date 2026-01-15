package com.example.internship_project.services;

import com.example.internship_project.model.response.RouteResponse;
import com.example.internship_project.model.RoadInfo;
import com.example.internship_project.model.request.RouteRequest;
import com.example.internship_project.model.entity.City;
import com.example.internship_project.model.entity.Road;
import com.example.internship_project.model.exceptions.CityNotFound;
import com.example.internship_project.model.exceptions.NoRouteFound;
import com.example.internship_project.repositories.CityRepository;
import com.example.internship_project.repositories.RoadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@RequiredArgsConstructor
@Service
public class RouteService {
    private final RoadRepository roadRepository;
    private final CityRepository cityRepository;

    public RouteResponse findShortestRoute(RouteRequest request) {
        String fromCityName = request.getSourceCity();
        String toCityName = request.getDestinationCity();

        City fromCity = cityRepository.findByNameIgnoreCase(fromCityName)
                .orElseThrow(() -> new CityNotFound(fromCityName));
        City toCity = cityRepository.findByNameIgnoreCase(toCityName)
                .orElseThrow(() -> new CityNotFound(toCityName));

        List<Road> roads = roadRepository.findAll();
        Map<UUID, List<Road>> graph = buildGraph(roads);
        return dijkstra(fromCity, toCity, graph);
    }

    private Map<UUID, List<Road>> buildGraph(List<Road> roads) {
        Map<UUID, List<Road>> graph = new HashMap<>();
        for(Road road : roads) {
            graph.computeIfAbsent(
                    road.getFromCity().getId(),
                    k -> new ArrayList<>()
            ).add(road);
        }
        return graph;
    }

    private RouteResponse dijkstra(
        City fromCity,
        City toCity,
        Map<UUID,
        List<Road>> graph
    ) {
        Map<UUID, Long> distances = new HashMap<>();
        Map<UUID, Road> previous = new HashMap<>();
        PriorityQueue<CityDistance> pq = new PriorityQueue<>();

        distances.put(fromCity.getId(), 0L);
        pq.offer(new CityDistance(fromCity.getId(), 0));

        while (!pq.isEmpty()) {
            CityDistance cityDistance = pq.poll();
            UUID currentCityId = cityDistance.cityId;
            Long currentDistance = distances.get(currentCityId);

            if (currentCityId.equals(toCity.getId())) {
                return reconstructPath(fromCity, toCity, previous, distances);
            }

            if (cityDistance.distance > distances.getOrDefault(currentCityId, Long.MAX_VALUE)) {
                continue;
            }

            List<Road> neighbors = graph.getOrDefault(currentCityId, Collections.emptyList());
            for (Road road : neighbors) {
                UUID neighborId = road.getToCity().getId();
                long dist = currentDistance + road.getTravelTime();

                if (dist < distances.getOrDefault(neighborId, Long.MAX_VALUE)) {
                    distances.put(neighborId, dist);
                    previous.put(neighborId, road);
                    pq.offer(new CityDistance(neighborId, dist));
                }
            }
        }
        throw new NoRouteFound(fromCity.getName(), toCity.getName());
    }

    private RouteResponse reconstructPath(
        City fromCity,
        City toCity,
        Map<UUID, Road> previous,
        Map<UUID, Long> distances
    ) {
        List<String > pathCities = new ArrayList<>();
        List<RoadInfo> pathRoads = new ArrayList<>();

        UUID currentCityId = toCity.getId();
        while (!currentCityId.equals(fromCity.getId())) {
            Road road = previous.get(currentCityId);
            if (road == null) {
                throw new NoRouteFound(fromCity.getName(), toCity.getName());
            }

            RoadInfo roadInfo = new RoadInfo(road.getFromCity().getName(), road.getToCity().getName(), road.getTravelTime());
            pathRoads.addFirst(roadInfo);
            currentCityId = road.getFromCity().getId();
        }

        pathCities.add(fromCity.getName());
        for (RoadInfo roadInfo : pathRoads) {
            pathCities.add(roadInfo.getToCity());
        }

        Long totalTime = distances.get(toCity.getId());

        return new RouteResponse(pathCities, pathRoads, totalTime);
    }


    private static class CityDistance implements Comparable<CityDistance> {
        UUID cityId;
        long distance;

        CityDistance(UUID cityId, long distance) {
            this.cityId = cityId;
            this.distance = distance;
        }

        @Override
        public int compareTo(CityDistance cityDistance) {
            return Long.compare(this.distance, cityDistance.distance);
        }
    }
}
