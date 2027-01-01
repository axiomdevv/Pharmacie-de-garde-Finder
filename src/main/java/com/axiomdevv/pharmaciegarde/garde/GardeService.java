package com.axiomdevv.pharmaciegarde.garde;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class GardeService {
    private final GardeShiftRepository gardeShiftRepository;

    public GardeService(GardeShiftRepository gardeShiftRepository) {
        this.gardeShiftRepository = gardeShiftRepository;
    }

    List<NearbyGardePharmacy> findNearest(double lat , double lng){
        return gardeShiftRepository.findNearest(lat , lng , Instant.now());
    }
}
