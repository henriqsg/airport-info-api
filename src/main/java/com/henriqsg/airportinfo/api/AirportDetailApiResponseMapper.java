package com.henriqsg.airportinfo.api;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.henriqsg.airportinfo.api.dto.AirportDetailApiResponse;
import com.henriqsg.airportinfo.domain.model.Airport;

public class AirportDetailApiResponseMapper {

    public static Map<String, List<AirportDetailApiResponse>> toResponse(Map<String, List<Airport>> airports) {
        return airports.entrySet().stream()
            .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().stream().map(AirportDetailApiResponseMapper::toResponse).toList()));
    }

    public static AirportDetailApiResponse toResponse(Airport airport) {
        return AirportDetailApiResponse.builder()
            .siteNumber(airport.siteNumber())
            .type(airport.type())
            .facilityName(airport.facilityName())
            .faaIdent(airport.faaIdent())
            .icaoIdent(airport.icaoIdent())
            .districtOffice(airport.districtOffice())
            .city(airport.city())
            .state(airport.state())
            .stateFull(airport.stateFull())
            .county(airport.county())
            .city(airport.city())
            .ownership(airport.ownership())
            .use(airport.use())
            .manager(airport.manager())
            .managerPhone(airport.managerPhone())
            .latitude(airport.latitude())
            .latitudeSec(airport.latitudeSec())
            .longitude(airport.longitude())
            .longitudeSec(airport.longitudeSec())
            .elevation(airport.elevation())
            .magneticVariation(airport.magneticVariation())
            .tpa(airport.tpa())
            .vfrSectional(airport.vfrSectional())
            .boundaryArtcc(airport.boundaryArtcc())
            .boundaryArtccName(airport.boundaryArtccName())
            .responsibleArtcc(airport.responsibleArtcc())
            .responsibleArtccName(airport.responsibleArtccName())
            .fssPhoneNumber(airport.fssPhoneNumber())
            .fssPhoneNumberTollfree(airport.fssPhoneNumberTollfree())
            .notamFacilityIdent(airport.notamFacilityIdent())
            .status(airport.status())
            .certificationTypedate(airport.certificationTypedate())
            .customsAirportOfEntry(airport.customsAirportOfEntry())
            .militaryJointUse(airport.militaryJointUse())
            .militaryLanding(airport.militaryLanding())
            .lightingSchedule(airport.lightingSchedule())
            .beaconSchedule(airport.beaconSchedule())
            .controlTower(airport.controlTower())
            .unicom(airport.unicom())
            .ctaf(airport.ctaf())
            .effectiveDate(airport.effectiveDate())
            .build();
    }
}
