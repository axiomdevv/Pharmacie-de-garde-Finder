package com.axiomdevv.pharmaciegarde.garde;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/garde")
public class GardeController {
    private final GardeService gardeService;

    public GardeController(GardeService gardeService) {
        this.gardeService = gardeService;
    }

    @GetMapping("/nearest")
    List<NearbyGardePharmacy> nearest(@RequestParam("lat") @Min(-90) @Max(90) double lat , @RequestParam("lng") @Min(-180) @Max(180) double lng){
        return gardeService.findNearest(lat , lng);
    }
}
