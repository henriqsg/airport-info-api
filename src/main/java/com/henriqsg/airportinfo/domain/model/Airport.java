package com.henriqsg.airportinfo.domain.model;

import lombok.Builder;

@Builder
public record Airport(
    String siteNumber,
    String type,
    String facilityName,
    String faaIdent,
    String icaoIdent,
    String districtOffice,
    String state,
    String stateFull,
    String county,
    String city,
    String ownership,
    String use,
    String manager,
    String managerPhone,
    String latitude,
    String latitudeSec,
    String longitude,
    String longitudeSec,
    String elevation,
    String magneticVariation,
    String tpa,
    String vfrSectional,
    String boundaryArtcc,
    String boundaryArtccName,
    String responsibleArtcc,
    String responsibleArtccName,
    String fssPhoneNumber,
    String fssPhoneNumberTollfree,
    String notamFacilityIdent,
    String status,
    String certificationTypedate,
    String customsAirportOfEntry,
    String militaryJointUse,
    String militaryLanding,
    String lightingSchedule,
    String beaconSchedule,
    String controlTower,
    String unicom,
    String ctaf,
    String effectiveDate
) {
}
