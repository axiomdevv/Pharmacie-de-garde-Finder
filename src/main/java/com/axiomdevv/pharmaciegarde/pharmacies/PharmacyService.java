package com.axiomdevv.pharmaciegarde.pharmacies;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PharmacyService {
    private final PharmacyRepository pharmacyRepository;

    public PharmacyService(PharmacyRepository pharmacyRepository) {
        this.pharmacyRepository = pharmacyRepository;
    }

    public List<NearbyPharmacy> findNearest(double lat , double lng){
        return pharmacyRepository.findNearest(lat,lng);
    }
}
