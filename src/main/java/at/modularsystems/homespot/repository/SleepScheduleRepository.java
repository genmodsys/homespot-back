package at.modularsystems.homespot.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import at.modularsystems.homespot.entity.SleepSchedule;

public interface SleepScheduleRepository extends JpaRepository<SleepSchedule, Long> {

}
