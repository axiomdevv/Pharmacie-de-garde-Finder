package com.axiomdevv.pharmaciegarde.pharmacies;

import java.util.List;

public interface NearbyPharmacy {
    Long getId();
    String getName();
    String getAddress();
    List<String> getPhones();
    double getDistance();
}
