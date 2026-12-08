package com.hotelservicesbackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.hotelservicesbackend.util.HotelTime;

import java.util.TimeZone;

@SpringBootApplication
@org.springframework.scheduling.annotation.EnableScheduling
public class HotelServicesBackendApplication {

    public static void main(String[] args) {
        // Toutes les dates/heures LocalDateTime de l'application utilisent le
        // même fuseau que l'hôtel, y compris dans Docker.
        TimeZone.setDefault(TimeZone.getTimeZone(HotelTime.ZONE_ID));
        SpringApplication.run(HotelServicesBackendApplication.class, args);
    }

}
