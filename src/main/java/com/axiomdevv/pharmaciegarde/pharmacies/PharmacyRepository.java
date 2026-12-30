package com.axiomdevv.pharmaciegarde.pharmacies;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

interface PharmacyRepository extends JpaRepository<Pharmacy,Long> {
    @Query(value = """
            SELECT id, name, address, phone, ST_Distance(location , CAST(ST_MakePoint(:lng , :lat) AS geography)) AS distance
            FROM pharmacies
            WHERE active = true
            ORDER BY  distance
            LIMIT 10
""" , nativeQuery = true)
    List<NearbyPharmacy> findNearest(@Param("lat") double lat , @Param("lng") double lng);
}
