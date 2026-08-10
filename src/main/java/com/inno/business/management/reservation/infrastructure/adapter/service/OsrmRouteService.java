package com.inno.business.management.reservation.infrastructure.adapter.service;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.inno.business.management.reservation.domain.port.in.CalculateRouteUseCase;

@Service
public class OsrmRouteService {

    // OSRM public server (gratuit, sans clé API)
    private static final String OSRM_URL =
        "https://router.project-osrm.org/route/v1/driving/%.6f,%.6f;%.6f,%.6f" +
        "?overview=full&geometries=geojson";

    private final RestTemplate restTemplate;

    public OsrmRouteService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public CalculateRouteUseCase.RouteResult calculate(
            double latDepart, double lngDepart,
            double latArrivee, double lngArrivee) {

        // OSRM attend l'ordre : lng,lat (pas lat,lng !)
        String url = String.format(OSRM_URL, lngDepart, latDepart, lngArrivee, latArrivee);

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);

            if (response == null || !"Ok".equals(response.get("code")))
                return fallback(latDepart, lngDepart, latArrivee, lngArrivee);

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> routes =
                    (List<Map<String, Object>>) response.get("routes");

            if (routes == null || routes.isEmpty())
                return fallback(latDepart, lngDepart, latArrivee, lngArrivee);

            Map<String, Object> route = routes.get(0);

            double distanceM = toDouble(route.get("distance")); // mètres
            double durationS = toDouble(route.get("duration")); // secondes
            double distanceKm = Math.round(distanceM / 100.0) / 10.0; // 1 décimale
            int    dureeMin   = (int) Math.ceil(durationS / 60.0);// mel s lel min
            double coutTND    = calculateCost(distanceKm);

            // Polyline depuis geometry GeoJSON
            List<List<Double>> polyline = extractPolyline(route);

            return new CalculateRouteUseCase.RouteResult(
                    distanceKm, dureeMin, coutTND, polyline);

        } catch (Exception e) {
            // En cas d'erreur réseau, retourner une estimation à vol d'oiseau
            return fallback(latDepart, lngDepart, latArrivee, lngArrivee);
        }
    }

    // Calcul du coût : 3 TND de base + 3.5 TND/km, minimum 7 TND 
    private static double calculateCost(double distanceKm) {
        double cost = 3.0 + distanceKm * 3.5;
        return Math.round(Math.max(7.0, cost) * 100.0) / 100.0;
    }

    //  Estimation à vol d'oiseau si OSRM indisponible 
    private CalculateRouteUseCase.RouteResult fallback(
            double latD, double lngD, double latA, double lngA) {

        double distKm = haversine(latD, lngD, latA, lngA);
        int    duree  = (int) Math.ceil(distKm / 0.5); // ~30 km/h en ville
        double cout   = calculateCost(distKm);

        // Ligne droite comme polyline
        List<List<Double>> poly = List.of(
                List.of(lngD, latD), List.of(lngA, latA));

        return new CalculateRouteUseCase.RouteResult(
                Math.round(distKm * 10.0) / 10.0, duree, cout, poly);
    }

    //  Formule de Haversine (distance à vol d'oiseau en km) 
    private static double haversine(double lat1, double lng1,
                                    double lat2, double lng2) {
        double R   = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a   = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                     Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                     Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    //  Extraction des coordonnées GeoJSON 
    @SuppressWarnings("unchecked")
    private static List<List<Double>> extractPolyline(Map<String, Object> route) {
        try {
            Map<String, Object> geometry = (Map<String, Object>) route.get("geometry");
            if (geometry == null) return List.of();
            List<List<Object>> coords = (List<List<Object>>) geometry.get("coordinates");
            if (coords == null) return List.of();

            List<List<Double>> result = new ArrayList<>();
            for (List<Object> point : coords) {
                result.add(List.of(
                        toDouble(point.get(0)),  // lng
                        toDouble(point.get(1)))); // lat
            }
            return result;
        } catch (Exception e) {
            return List.of();
        }
    }

    private static double toDouble(Object o) {
        if (o instanceof Number) return ((Number) o).doubleValue();
        return 0.0;
    }
}
