package com.inno.business.management.reservation.application;

import com.inno.business.management.reservation.domain.port.in.CalculateRouteUseCase;
import com.inno.business.management.reservation.infrastructure.adapter.service.OsrmRouteService;

public class CalculateRouteUseCaseImpl implements CalculateRouteUseCase {

    private final OsrmRouteService osrmService;
    
    public CalculateRouteUseCaseImpl(OsrmRouteService osrmService) {
        this.osrmService = osrmService;
    }

    @Override
    public RouteResult execute(double latDepart, double lngDepart,
           double latArrivee, double lngArrivee) {
       return osrmService.calculate(latDepart, lngDepart, latArrivee, lngArrivee);
   }
}
