package at.modularsystems.homespot.entity;

import java.time.DayOfWeek;
import java.time.LocalTime;

import jakarta.persistence.*;

@Entity
@Table(name = "playback_schedule", uniqueConstraints = @UniqueConstraint(columnNames = "day_of_week"))
public class PlaybackSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable = false, unique = true)
    private DayOfWeek dayOfWeek;

    @Column(nullable = false)
    private LocalTime time = LocalTime.of(7, 15);

    @Column(nullable = false)
    private boolean active = false;

    @Column(name = "album_uri", length = 255)
    private String albumUri;
    
    
    
    @Column(name = "last_run_date")
    private java.time.LocalDate lastRunDate;

    public java.time.LocalDate getLastRunDate() {
        return lastRunDate;
    }

    public void setLastRunDate(java.time.LocalDate lastRunDate) {
        this.lastRunDate = lastRunDate;
    }

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public DayOfWeek getDayOfWeek() {
		return dayOfWeek;
	}

	public void setDayOfWeek(DayOfWeek dayOfWeek) {
		this.dayOfWeek = dayOfWeek;
	}

	public LocalTime getTime() {
		return time;
	}

	public void setTime(LocalTime time) {
		this.time = time;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public String getAlbumUri() {
		return albumUri;
	}

	public void setAlbumUri(String albumUri) {
		this.albumUri = albumUri;
	}

    
}
