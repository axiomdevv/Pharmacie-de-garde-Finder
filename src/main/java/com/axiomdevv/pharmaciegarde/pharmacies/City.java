package com.axiomdevv.pharmaciegarde.pharmacies;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "cities")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class City {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY )
    private Long id;
    private String name;
    private String nameAr;
    private String slug;

    public City(String name , String nameAr , String slug){
        this.name = name;
        this.nameAr = nameAr;
        this.slug = slug;
    }
}
