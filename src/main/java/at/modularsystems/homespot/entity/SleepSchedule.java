package at.modularsystems.homespot.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "sleep_schedule")
public class SleepSchedule {

	@Id
	private Long id = 1L;

	@Column(name = "sleep_time")
	private LocalDateTime sleepTime;

	@Column(name = "last_run_time")
	private LocalDateTime lastRunTime;

	@Column(nullable = false)
	private boolean active = false;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public LocalDateTime getSleepTime() {
		return sleepTime;
	}

	public void setSleepTime(LocalDateTime sleepTime) {
		this.sleepTime = sleepTime;
	}

	public LocalDateTime getLastRunTime() {
		return lastRunTime;
	}

	public void setLastRunTime(LocalDateTime lastRunTime) {
		this.lastRunTime = lastRunTime;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	@Override
	public String toString() {
		return "SleepSchedule [id=" + id + ", sleepTime=" + sleepTime + ", lastRunTime=" + lastRunTime + ", active="
				+ active + "]";
	}

}
