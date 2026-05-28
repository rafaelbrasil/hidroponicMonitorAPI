package com.hydroponic.monitor.config;

import com.hydroponic.monitor.model.*;
import com.hydroponic.monitor.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * DataSeeder seeds the in-memory (H2) database with demo data for local development only.
 * This bean is NOT active in the "prod" profile — production data must be managed
 * via migration scripts or a dedicated admin interface.
 *
 * Seeds:
 *  - 1 local admin user  (admin / admin123)
 *  - 1 demo HydroponicSystem ("NFT Demo System")
 *  - 5 sensors with realistic config ranges
 *  - 21 historical readings per sensor (every 30 min)
 */
@Slf4j
@Component
@Profile("!prod")
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final HydroponicSystemRepository systemRepository;
    private final SensorRepository sensorRepository;
    private final SensorReadingRepository readingRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUsers();
        HydroponicSystem system = seedSystem();
        List<Sensor> sensors = seedSensors(system);
        seedReadings(sensors);
        log.info("✅ DataSeeder complete. Login: admin / admin123  |  H2: http://localhost:8080/h2-console");
    }

    private void seedUsers() {
        // Hardcoded user - change password in production
        if (userRepository.findByUsername("admin").isEmpty()) {
            User user = new User();
            user.setUsername("admin");
            user.setPassword(passwordEncoder.encode("admin123"));
            user.setRole("ROLE_ADMIN");
            userRepository.save(user);
        }
    }

    private HydroponicSystem seedSystem() {
        HydroponicSystem system = new HydroponicSystem();
        system.setName("NFT Demo System");
        system.setDescription("Nutrient Film Technique - lettuce and herbs greenhouse setup");
        system.setLocation("Greenhouse A");
        system.setCreatedAt(LocalDateTime.now().minusDays(30));
        return systemRepository.save(system);
    }

    private List<Sensor> seedSensors(HydroponicSystem system) {
        List<Sensor> sensors = new ArrayList<>();

        sensors.add(createSensor(system, "Air Temperature",  SensorType.AIR_TEMP,   "°C",  0.0,  50.0, 18.0, 30.0));
        sensors.add(createSensor(system, "Water Temperature",SensorType.WATER_TEMP, "°C",  0.0,  35.0, 18.0, 26.0));
        sensors.add(createSensor(system, "TDS",              SensorType.TDS,        "ppm", 0.0,3000.0,800.0,1800.0));
        sensors.add(createSensor(system, "Light (LDR)",      SensorType.LDR,        "lux", 0.0,10000.0,1000.0,8000.0));
        sensors.add(createSensor(system, "pH Level",         SensorType.PH,         "pH",  0.0,  14.0,  5.5,  7.0));

        return sensorRepository.saveAll(sensors);
    }

    private Sensor createSensor(HydroponicSystem system, String name, SensorType type,
                                 String unit, double min, double max, double warnMin, double warnMax) {
        Sensor s = new Sensor();
        s.setName(name);
        s.setType(type);
        s.setUnit(unit);
        s.setMinValue(min);
        s.setMaxValue(max);
        s.setWarningMin(warnMin);
        s.setWarningMax(warnMax);
        s.setEnabled(true);
        s.setHydroponicSystem(system);
        return s;
    }

    private void seedReadings(List<Sensor> sensors) {
        Random rand = new Random(42);
        List<SensorReading> readings = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (Sensor sensor : sensors) {
            double base = midpoint(sensor);
            double range = (sensor.getWarningMax() - sensor.getWarningMin()) * 0.4;

            for (int i = 20; i >= 0; i--) {
                SensorReading r = new SensorReading();
                r.setSensor(sensor);
                double value = base + (rand.nextDouble() - 0.5) * range * 2;
                value = Math.max(sensor.getMinValue(), Math.min(sensor.getMaxValue(), value));
                r.setValue(Math.round(value * 100.0) / 100.0);
                r.setRecordedAt(now.minusMinutes(i * 30L));
                readings.add(r);
            }
        }
        readingRepository.saveAll(readings);
    }

    private double midpoint(Sensor s) {
        return (s.getWarningMin() + s.getWarningMax()) / 2.0;
    }
}

