package com.axiomdevv.pharmaciegarde.garde;

import com.axiomdevv.pharmaciegarde.pharmacies.City;
import com.axiomdevv.pharmaciegarde.pharmacies.Pharmacy;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;


@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class GardeShiftRepositoryTest {

    @Autowired
    EntityManager entityManager;
    @Autowired
    GardeShiftRepository repository;

    @Test
    void onDutyPharmacyComesBeforeACloserOne() {
        City city = entityManager.createQuery("select c from City c where c.slug = 'agadir'", City.class)
                .getSingleResult();

        GeometryFactory factory = new GeometryFactory(new PrecisionModel(), 4326);

        Pharmacy far = new Pharmacy(city, "Far", null, "address", List.of(),
                factory.createPoint(new Coordinate(-9.5700, 30.4000)));

        Pharmacy near = new Pharmacy(city, "Near", null, "address", List.of(),
                factory.createPoint(new Coordinate(-9.5980, 30.4277)));

        entityManager.persist(far);
        entityManager.persist(near);

        Instant start = Instant.parse("2026-02-14T13:00:00Z");
        Instant end = Instant.parse("2026-02-21T09:00:00Z");

        GardeImport list = new GardeImport(city.getId(), "test", start, end);

        list.publish();

        entityManager.persist(list);
        entityManager.persist(new GardeShift(list, far.getId(), start, end));
        entityManager.flush();

        var during = repository.findNearest(30.4278, -9.5981, Instant.parse("2026-02-15T02:00:00Z"));
        assertThat(during.getFirst().getName()).isEqualTo("Far");
        assertThat(during.getFirst().getOnDuty()).isTrue();

        var atTheEnd = repository.findNearest(30.4278, -9.5981, end);
        assertThat(atTheEnd.getFirst().getName()).isEqualTo("Near");
        assertThat(atTheEnd.getFirst().getOnDuty()).isFalse();
    }
}