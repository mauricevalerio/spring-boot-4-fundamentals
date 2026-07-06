package com.ps.conferenceplanner.config;

import com.ps.conferenceplanner.data.SessionEntity;
import com.ps.conferenceplanner.data.SessionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

@Configuration
public class DataSeeder {
    @Bean
    public CommandLineRunner initData(SessionRepository sessionRepository, AppProperties appProperties) {
        return  args -> {
            if (appProperties.isSeeding() && sessionRepository.count() == 0) {
                System.out.println("Seeding data");

                SessionEntity sessionEntity1 = new SessionEntity();
                sessionEntity1.setTitle("Spring Boot 4 for beginners");
                sessionEntity1.setSpeaker("Maaike");
                sessionEntity1.setStartTime(LocalDateTime.now().plusHours(1));
                sessionEntity1.setEndTime(LocalDateTime.now().plusHours(2));
                sessionEntity1.setRoom("Room A");
                sessionEntity1.setTrack("Spring");
                sessionRepository.save(sessionEntity1);
            }
        };
    }
}
