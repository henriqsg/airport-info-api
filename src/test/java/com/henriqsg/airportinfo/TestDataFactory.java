package com.henriqsg.airportinfo;

import com.henriqsg.airportinfo.domain.model.Airport;
import com.henriqsg.airportinfo.infrastructure.provider.aviation.AviationAirportDetail;

/**
 * Test data factory for creating test objects used across multiple test classes.
 * This eliminates code duplication and provides a single source of truth for test data.
 */
public class TestDataFactory {

    // ============================================================================
    // AviationAirportDetail Factory Methods
    // ============================================================================

    public static AviationAirportDetail createTestAviationAirportDetail() {
        return new AviationAirportDetail(
            "12345", "AIRPORT", "Test Airport", "TEST", "KTST", "EAST", "NC", "NORTH CAROLINA",
            "Test County", "Test City", "PUBLIC", "CIVIL", "John Manager", "555-1234",
            "35.123", "0.456", "-80.789", "0.123", "1000", "5.0", "1500", "CHARLOTTE",
            "CHARLOTTE ARTCC", "CHARLOTTE ARTCC", "ZDC", "WASHINGTON ARTCC", "555-5678", "800-555-5678",
            "KTST", "ACTIVE", "2023-01-01", "NO", "NO", "NO", "DUSK-DAWN", "DUSK-DAWN",
            "YES", "122.8", "122.8", "2023-01-01"
        );
    }

    public static AviationAirportDetail createAviationAirportDetail1() {
        return new AviationAirportDetail(
            "12345", "AIRPORT", "Airport 1", "AP1", "KAP1", "EAST", "NC", "NORTH CAROLINA",
            "County 1", "City 1", "PUBLIC", "CIVIL", "Manager 1", "555-1111",
            "35.111", "0.111", "-80.111", "0.111", "1000", "1.0", "1500", "CHARLOTTE",
            "CHARLOTTE ARTCC", "CHARLOTTE ARTCC", "ZDC", "WASHINGTON ARTCC", "555-1111", "800-555-1111",
            "KAP1", "ACTIVE", "2023-01-01", "NO", "NO", "NO", "DUSK-DAWN", "DUSK-DAWN",
            "YES", "122.1", "122.1", "2023-01-01"
        );
    }

    public static AviationAirportDetail createAviationAirportDetail2() {
        return new AviationAirportDetail(
            "67890", "AIRPORT", "Airport 2", "AP2", "KAP2", "WEST", "CA", "CALIFORNIA",
            "County 2", "City 2", "PRIVATE", "MILITARY", "Manager 2", "555-2222",
            "35.222", "0.222", "-80.222", "0.222", "2000", "2.0", "2500", "LOS ANGELES",
            "LOS ANGELES ARTCC", "LOS ANGELES ARTCC", "ZLA", "LOS ANGELES ARTCC", "555-2222", "800-555-2222",
            "KAP2", "ACTIVE", "2023-01-01", "YES", "YES", "YES", "24HR", "24HR",
            "NO", "122.2", "122.2", "2023-01-01"
        );
    }

    public static AviationAirportDetail createAviationHeliportDetail() {
        return new AviationAirportDetail(
            "12346", "HELIPORT", "Heliport", "HP1", "KAP1", "EAST", "NC", "NORTH CAROLINA",
            "County 1", "City 1", "PUBLIC", "CIVIL", "Manager 1", "555-1111",
            "35.112", "0.112", "-80.112", "0.112", "1000", "1.0", "1500", "CHARLOTTE",
            "CHARLOTTE ARTCC", "CHARLOTTE ARTCC", "ZDC", "WASHINGTON ARTCC", "555-1111", "800-555-1111",
            "KAP1", "ACTIVE", "2023-01-01", "NO", "NO", "NO", "DUSK-DAWN", "DUSK-DAWN",
            "YES", "122.1", "122.1", "2023-01-01"
        );
    }

    public static AviationAirportDetail createNullAviationAirportDetail() {
        return new AviationAirportDetail(
            null, null, null, null, null, null, null, null,
            null, null, null, null, null, null,
            null, null, null, null, null, null, null, null,
            null, null, null, null, null, null,
            null, null, null, null, null, null, null, null,
            null, null, null, null
        );
    }

    // ============================================================================
    // Airport Domain Model Factory Methods
    // ============================================================================

    public static Airport createTestAirport() {
        return Airport.builder()
            .siteNumber("12345")
            .type("AIRPORT")
            .facilityName("Test Airport")
            .faaIdent("TEST")
            .icaoIdent("KTST")
            .districtOffice("EAST")
            .state("NC")
            .stateFull("NORTH CAROLINA")
            .county("Test County")
            .city("Test City")
            .ownership("PUBLIC")
            .use("CIVIL")
            .manager("John Manager")
            .managerPhone("555-1234")
            .latitude("35.123")
            .latitudeSec("0.456")
            .longitude("-80.789")
            .longitudeSec("0.123")
            .elevation("1000")
            .magneticVariation("5.0")
            .tpa("1500")
            .vfrSectional("CHARLOTTE")
            .boundaryArtcc("CHARLOTTE ARTCC")
            .boundaryArtccName("CHARLOTTE ARTCC")
            .responsibleArtcc("ZDC")
            .responsibleArtccName("WASHINGTON ARTCC")
            .fssPhoneNumber("555-5678")
            .fssPhoneNumberTollfree("800-555-5678")
            .notamFacilityIdent("KTST")
            .status("ACTIVE")
            .certificationTypedate("2023-01-01")
            .customsAirportOfEntry("NO")
            .militaryJointUse("NO")
            .militaryLanding("NO")
            .lightingSchedule("DUSK-DAWN")
            .beaconSchedule("DUSK-DAWN")
            .controlTower("YES")
            .unicom("122.8")
            .ctaf("122.8")
            .effectiveDate("2023-01-01")
            .build();
    }

    public static Airport createAirport1() {
        return Airport.builder()
            .siteNumber("12345")
            .type("AIRPORT")
            .facilityName("Airport 1")
            .faaIdent("AP1")
            .icaoIdent("KAP1")
            .districtOffice("EAST")
            .state("NC")
            .stateFull("NORTH CAROLINA")
            .county("County 1")
            .city("City 1")
            .ownership("PUBLIC")
            .use("CIVIL")
            .manager("Manager 1")
            .managerPhone("555-1111")
            .latitude("35.111")
            .latitudeSec("0.111")
            .longitude("-80.111")
            .longitudeSec("0.111")
            .elevation("1000")
            .magneticVariation("1.0")
            .tpa("1500")
            .vfrSectional("CHARLOTTE")
            .boundaryArtcc("CHARLOTTE ARTCC")
            .boundaryArtccName("CHARLOTTE ARTCC")
            .responsibleArtcc("ZDC")
            .responsibleArtccName("WASHINGTON ARTCC")
            .fssPhoneNumber("555-1111")
            .fssPhoneNumberTollfree("800-555-1111")
            .notamFacilityIdent("KAP1")
            .status("ACTIVE")
            .certificationTypedate("2023-01-01")
            .customsAirportOfEntry("NO")
            .militaryJointUse("NO")
            .militaryLanding("NO")
            .lightingSchedule("DUSK-DAWN")
            .beaconSchedule("DUSK-DAWN")
            .controlTower("YES")
            .unicom("122.1")
            .ctaf("122.1")
            .effectiveDate("2023-01-01")
            .build();
    }

    public static Airport createAirport2() {
        return Airport.builder()
            .siteNumber("67890")
            .type("AIRPORT")
            .facilityName("Airport 2")
            .faaIdent("AP2")
            .icaoIdent("KAP2")
            .districtOffice("WEST")
            .state("CA")
            .stateFull("CALIFORNIA")
            .county("County 2")
            .city("City 2")
            .ownership("PRIVATE")
            .use("MILITARY")
            .manager("Manager 2")
            .managerPhone("555-2222")
            .latitude("35.222")
            .latitudeSec("0.222")
            .longitude("-80.222")
            .longitudeSec("0.222")
            .elevation("2000")
            .magneticVariation("2.0")
            .tpa("2500")
            .vfrSectional("LOS ANGELES")
            .boundaryArtcc("LOS ANGELES ARTCC")
            .boundaryArtccName("LOS ANGELES ARTCC")
            .responsibleArtcc("ZLA")
            .responsibleArtccName("LOS ANGELES ARTCC")
            .fssPhoneNumber("555-2222")
            .fssPhoneNumberTollfree("800-555-2222")
            .notamFacilityIdent("KAP2")
            .status("ACTIVE")
            .certificationTypedate("2023-01-01")
            .customsAirportOfEntry("YES")
            .militaryJointUse("YES")
            .militaryLanding("YES")
            .lightingSchedule("24HR")
            .beaconSchedule("24HR")
            .controlTower("NO")
            .unicom("122.2")
            .ctaf("122.2")
            .effectiveDate("2023-01-01")
            .build();
    }

    public static Airport createHeliport() {
        return Airport.builder()
            .siteNumber("12346")
            .type("HELIPORT")
            .facilityName("Heliport")
            .faaIdent("HP1")
            .icaoIdent("KAP1")
            .districtOffice("EAST")
            .state("NC")
            .stateFull("NORTH CAROLINA")
            .county("County 1")
            .city("City 1")
            .ownership("PUBLIC")
            .use("CIVIL")
            .manager("Manager 1")
            .managerPhone("555-1111")
            .latitude("35.112")
            .latitudeSec("0.112")
            .longitude("-80.112")
            .longitudeSec("0.112")
            .elevation("1000")
            .magneticVariation("1.0")
            .tpa("1500")
            .vfrSectional("CHARLOTTE")
            .boundaryArtcc("CHARLOTTE ARTCC")
            .boundaryArtccName("CHARLOTTE ARTCC")
            .responsibleArtcc("ZDC")
            .responsibleArtccName("WASHINGTON ARTCC")
            .fssPhoneNumber("555-1111")
            .fssPhoneNumberTollfree("800-555-1111")
            .notamFacilityIdent("KAP1")
            .status("ACTIVE")
            .certificationTypedate("2023-01-01")
            .customsAirportOfEntry("NO")
            .militaryJointUse("NO")
            .militaryLanding("NO")
            .lightingSchedule("DUSK-DAWN")
            .beaconSchedule("DUSK-DAWN")
            .controlTower("YES")
            .unicom("122.1")
            .ctaf("122.1")
            .effectiveDate("2023-01-01")
            .build();
    }

    public static Airport createNullAirport() {
        return Airport.builder()
            .siteNumber(null)
            .type(null)
            .facilityName(null)
            .faaIdent(null)
            .icaoIdent(null)
            .districtOffice(null)
            .state(null)
            .stateFull(null)
            .county(null)
            .city(null)
            .ownership(null)
            .use(null)
            .manager(null)
            .managerPhone(null)
            .latitude(null)
            .latitudeSec(null)
            .longitude(null)
            .longitudeSec(null)
            .elevation(null)
            .magneticVariation(null)
            .tpa(null)
            .vfrSectional(null)
            .boundaryArtcc(null)
            .boundaryArtccName(null)
            .responsibleArtcc(null)
            .responsibleArtccName(null)
            .fssPhoneNumber(null)
            .fssPhoneNumberTollfree(null)
            .notamFacilityIdent(null)
            .status(null)
            .certificationTypedate(null)
            .customsAirportOfEntry(null)
            .militaryJointUse(null)
            .militaryLanding(null)
            .lightingSchedule(null)
            .beaconSchedule(null)
            .controlTower(null)
            .unicom(null)
            .ctaf(null)
            .effectiveDate(null)
            .build();
    }
}
