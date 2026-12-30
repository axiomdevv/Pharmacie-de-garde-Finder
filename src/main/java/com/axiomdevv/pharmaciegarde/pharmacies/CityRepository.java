package com.axiomdevv.pharmaciegarde.pharmacies;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface CityRepository extends JpaRepository<City,Long> {
    Optional<City> findBySlug(String slug);
}
