package com.henriqsg.airportinfo.infrastructure.provider.aviation;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record AviationAirportDetail(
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
    @JsonProperty("fss_phone_numer_tollfree")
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
