package com.axiomdevv.pharmaciegarde.pharmacies;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PharmacyRepositoryTest {
    @Autowired
    PharmacyRepository pharmacyRepository;
    @Autowired
    CityRepository cityRepository;
    @Autowired
    EntityManager entityManager;

    @Test
    void savesAndReadsTheLocation() {
        City city = cityRepository.findBySlug("agadir").orElseThrow();

        GeometryFactory factory = new GeometryFactory(new PrecisionModel() , 4326);
        Point point = factory.createPoint(new Coordinate(-9.5981, 30.4278));

        Pharmacy saved = pharmacyRepository.save(new Pharmacy(city,"test pharmacy",null,"test-adress",List.of(), point));

        entityManager.flush();
        entityManager.clear();

        Pharmacy found = pharmacyRepository.findById(saved.getId()).orElseThrow();

        assertThat(found.getLocation().getX()).isEqualTo(-9.5981);
        assertThat(found.getLocation().getY()).isEqualTo(30.4278);
        assertThat(found.isActive()).isTrue();

    }
    @Test
    void findsTheNearestPharmacyFirst() {
        City city = cityRepository.findBySlug("agadir").orElseThrow();
        GeometryFactory factory = new GeometryFactory(new PrecisionModel(), 4326);

        pharmacyRepository.save(new Pharmacy(city, "Far", null, "address", List.of(),
                factory.createPoint(new Coordinate(-9.5700, 30.4000))));
        pharmacyRepository.save(new Pharmacy(city, "Near", null, "address", List.of("0500000001", "0500000002"),
                factory.createPoint(new Coordinate(-9.5980, 30.4277))));
        entityManager.flush();

        List<NearbyPharmacy> result = pharmacyRepository.findNearest(30.4278, -9.5981);

        assertThat(result.getFirst().getName()).isEqualTo("Near");
        assertThat(result.getFirst().getDistance()).isLessThan(50.0);
        assertThat(result.getFirst().getPhones()).containsExactly("0500000001", "0500000002");
    }
}