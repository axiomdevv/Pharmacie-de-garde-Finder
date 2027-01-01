package com.axiomdevv.pharmaciegarde.garde;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "garde_shifts")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class GardeShift {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "import_id", nullable = false)
    private GardeImport gardeImport;

    private Long pharmacyId;
    private Instant startsAt;
    private Instant endsAt;

    public GardeShift(GardeImport gardeImport,Long pharmacyId, Instant startsAt , Instant endsAt){
        this.gardeImport = gardeImport;
        this.pharmacyId = pharmacyId;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
    }

}
