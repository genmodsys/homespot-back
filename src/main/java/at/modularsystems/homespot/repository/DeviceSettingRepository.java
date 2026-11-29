package at.modularsystems.homespot.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import at.modularsystems.homespot.entity.DeviceSetting;

public interface DeviceSettingRepository extends JpaRepository<DeviceSetting, Long> {
}
