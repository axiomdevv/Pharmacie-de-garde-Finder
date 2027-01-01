package com.axiomdevv.pharmaciegarde.garde;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "garde_imports")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class GardeImport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long cityId;
    private String source;
    private Instant coversFrom;
    private Instant coversTo;

    @Enumerated(EnumType.STRING)
    private GardeStatus status;
    private Instant createdAt;
    private Instant publishedAt;

    public GardeImport(Long cityId,String source,Instant coversFrom ,Instant coversTo){
        this.cityId = cityId;
        this.source = source;
        this.coversFrom = coversFrom;
        this.coversTo = coversTo;
        this.status = GardeStatus.DRAFT;
        this.createdAt = Instant.now();

    }

    public void publish(){
        if(!status.equals(GardeStatus.DRAFT)){
            throw new IllegalStateException("Only a draft can be published, but this list is " + status);
        }
        this.status = GardeStatus.PUBLISHED;
        this.publishedAt = Instant.now();
    }

}
