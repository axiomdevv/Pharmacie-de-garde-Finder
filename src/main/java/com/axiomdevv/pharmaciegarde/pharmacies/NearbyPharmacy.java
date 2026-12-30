package com.axiomdevv.pharmaciegarde.pharmacies;

public interface NearbyPharmacy {
    Long getId();
    String getName();
    String getAddress();
    String getPhone();
    double getDistance();
}
