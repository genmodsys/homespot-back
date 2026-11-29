package at.modularsystems.homespot.repository;

import java.time.DayOfWeek;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import at.modularsystems.homespot.entity.PlaybackSchedule;

public interface PlaybackScheduleRepository
        extends JpaRepository<PlaybackSchedule, Long> {

    Optional<PlaybackSchedule> findByDayOfWeek(DayOfWeek dayOfWeek);
}
