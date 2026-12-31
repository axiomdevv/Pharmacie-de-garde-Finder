package com.axiomdevv.pharmaciegarde.pharmacies;



import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pharmacies")
public class PharmacyController {
    private final PharmacyService pharmacyService;

    public PharmacyController(PharmacyService pharmacyService) {
        this.pharmacyService = pharmacyService;
    }

    @GetMapping("/nearest")
    public List<NearbyPharmacy> nearest(@RequestParam("lat") @Min(-90) @Max(90) double lat , @RequestParam("lng") @Min(-180) @Max(180) double lng){
        return pharmacyService.findNearest(lat,lng);
    }
}
