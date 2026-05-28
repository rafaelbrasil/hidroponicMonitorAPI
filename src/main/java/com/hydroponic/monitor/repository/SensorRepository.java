package com.hydroponic.monitor.repository;
import com.hydroponic.monitor.model.Sensor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SensorRepository extends JpaRepository<Sensor, Long> {
    List<Sensor> findByHydroponicSystemId(Long systemId);
    List<Sensor> findByHydroponicSystemIdAndEnabledTrue(Long systemId);
}
