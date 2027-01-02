package com.axiomdevv.pharmaciegarde.garde;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

interface GardeShiftRepository extends JpaRepository<GardeShift , Long> {
    @Query(value = """
        SELECT p.id , p.name , p.address , ARRAY(SELECT ph.phone FROM pharmacy_phones ph WHERE ph.pharmacy_id = p.id ORDER BY ph.id) AS phones,
               ST_Distance(p.location, CAST(ST_MakePoint(:lng , :lat) AS geography)) AS distance,
               EXISTS (
                   SELECT 1
                   FROM garde_shifts s
                   JOIN garde_imports i ON s.import_id = i.id
                   WHERE s.pharmacy_id = p.id
                     AND i.status = 'PUBLISHED'
                     AND s.starts_at <= :now
                     AND s.ends_at > :now
               ) AS onDuty
        FROM pharmacies p
        WHERE p.active
        ORDER BY onDuty DESC, distance
        LIMIT 10
""" , nativeQuery = true
    )
    List<NearbyGardePharmacy> findNearest(@Param("lat") double lat , @Param("lng") double lng , @Param("now") Instant now);
}
