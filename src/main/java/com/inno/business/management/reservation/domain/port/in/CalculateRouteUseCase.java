package com.inno.business.management.reservation.domain.port.in;

import java.util.List;

public interface CalculateRouteUseCase {

    record RouteResult(double distanceKm, int dureeMinutes, double coutTND, List<List<Double>> polyline) {

    } // [[lng, lat], ...]

    RouteResult execute(double latDepart, double lngDepart, double latArrivee, double lngArrivee);
}
