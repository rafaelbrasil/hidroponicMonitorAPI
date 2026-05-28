package com.hydroponic.monitor.repository;
import com.hydroponic.monitor.model.SensorReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
public interface SensorReadingRepository extends JpaRepository<SensorReading, Long> {
    List<SensorReading> findTop50BySensorIdOrderByRecordedAtDesc(Long sensorId);
    Optional<SensorReading> findTopBySensorIdOrderByRecordedAtDesc(Long sensorId);
    @Query("SELECT sr FROM SensorReading sr WHERE sr.sensor.id IN " +
           "(SELECT s.id FROM Sensor s WHERE s.hydroponicSystem.id = :systemId) " +
           "AND sr.recordedAt = (SELECT MAX(r.recordedAt) FROM SensorReading r WHERE r.sensor.id = sr.sensor.id)")
    List<SensorReading> findLatestReadingsForSystem(@Param("systemId") Long systemId);
}
