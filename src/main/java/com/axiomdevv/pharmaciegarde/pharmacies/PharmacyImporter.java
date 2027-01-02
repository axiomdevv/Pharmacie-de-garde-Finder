package com.axiomdevv.pharmaciegarde.pharmacies;

import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Component
@Profile("import")
@RequiredArgsConstructor
class PharmacyImporter implements ApplicationRunner {

    private final CityRepository cityRepository;
    private final PharmacyRepository pharmacyRepository;

    @Override
    public void run(ApplicationArguments args) throws IOException {
        if (pharmacyRepository.count() > 0) {
            System.out.println("Pharmacies already imported, nothing to do");
            return;
        }
        City city = cityRepository.findBySlug("agadir").orElseThrow();
        GeometryFactory factory = new GeometryFactory(new PrecisionModel(), 4326);
        List<Pharmacy> pharmacies = new ArrayList<>();

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .get();
        try(Reader reader = Files.newBufferedReader(Path.of("data/pharmacies_import.csv"));
            CSVParser parser = format.parse(reader)){
            for(CSVRecord record : parser) {
                double lat = Double.parseDouble(record.get("lat"));
                double lng = Double.parseDouble(record.get("lng"));
                Point location = factory.createPoint(new Coordinate(lng, lat));

                pharmacies.add(new Pharmacy(city, record.get("name"), emptyToNull(record.get("name_ar")),
                        emptyToNull(record.get("address")), toPhones(record.get("phones")), location));
            }
        }
        pharmacyRepository.saveAll(pharmacies);
        System.out.println(pharmacies.size() + " pharmacies saved");    }


    private static String emptyToNull(String text) {
        return text.isBlank() ? null : text;
    }

    private static List<String> toPhones(String text) {
        if (text.isBlank()) {
            return List.of();
        }
        return List.of(text.split(";"));
    }
}
