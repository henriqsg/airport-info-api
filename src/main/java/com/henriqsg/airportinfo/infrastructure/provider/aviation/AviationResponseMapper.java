package com.henriqsg.airportinfo.infrastructure.provider.aviation;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.henriqsg.airportinfo.domain.model.Airport;

public class AviationResponseMapper {

    public static Map<String, List<Airport>> toDomain(Map<String, List<AviationAirportDetail>> response) {
        return response.entrySet().stream()
            .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().stream().map(AviationResponseMapper::toDomain).toList()));
    }

    public static Airport toDomain(AviationAirportDetail response) {
        return Airport.builder()
            .siteNumber(response.siteNumber())
            .type(response.type())
            .facilityName(response.facilityName())
            .faaIdent(response.faaIdent())
            .icaoIdent(response.icaoIdent())
            .districtOffice(response.districtOffice())
            .state(response.state())
            .stateFull(response.stateFull())
            .county(response.county())
            .city(response.city())
            .ownership(response.ownership())
            .use(response.use())
            .manager(response.manager())
            .managerPhone(response.managerPhone())
            .latitude(response.latitude())
            .latitudeSec(response.latitudeSec())
            .longitude(response.longitude())
            .longitudeSec(response.longitudeSec())
            .elevation(response.elevation())
            .magneticVariation(response.magneticVariation())
            .tpa(response.tpa())
            .vfrSectional(response.vfrSectional())
            .boundaryArtcc(response.boundaryArtcc())
            .boundaryArtccName(response.boundaryArtccName())
            .responsibleArtcc(response.responsibleArtcc())
            .responsibleArtccName(response.responsibleArtccName())
            .fssPhoneNumber(response.fssPhoneNumber())
            .fssPhoneNumberTollfree(response.fssPhoneNumberTollfree())
            .notamFacilityIdent(response.notamFacilityIdent())
            .status(response.status())
            .certificationTypedate(response.certificationTypedate())
            .customsAirportOfEntry(response.customsAirportOfEntry())
            .militaryJointUse(response.militaryJointUse())
            .militaryLanding(response.militaryLanding())
            .lightingSchedule(response.lightingSchedule())
            .beaconSchedule(response.beaconSchedule())
            .controlTower(response.controlTower())
            .unicom(response.unicom())
            .ctaf(response.ctaf())
            .effectiveDate(response.effectiveDate())
            .build();
    }
}
