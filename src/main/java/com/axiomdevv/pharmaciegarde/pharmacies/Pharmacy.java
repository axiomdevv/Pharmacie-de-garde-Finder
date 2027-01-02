package com.axiomdevv.pharmaciegarde.pharmacies;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.locationtech.jts.geom.Point;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pharmacies")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Pharmacy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY )
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "city_id", nullable = false)
    private City city;

    private String name;
    private String nameAr;
    private String address;

    @ElementCollection
    @CollectionTable(name = "pharmacy_phones" , joinColumns = @JoinColumn(name = "pharmacy_id"))
    @Column(name = "phone")
    private List<String> phones;
    @JdbcTypeCode(SqlTypes.GEOGRAPHY)
    private Point location;
    private boolean active;

    public Pharmacy(City city , String name , String nameAr , String address , List<String> phones , Point location){
        this.city = city;
        this.name = name;
        this.nameAr = nameAr;
        this.address = address;
        this.phones = new ArrayList<>(phones);
        this.location = location;
        this.active = true;
    }

}
