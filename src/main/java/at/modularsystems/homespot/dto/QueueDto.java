package at.modularsystems.homespot.dto;

import java.util.ArrayList;

public class QueueDto {
	
	public ArrayList<TrackDto> queue = new ArrayList<TrackDto>();
	
	public void addTrack(TrackDto track) {
		queue.add(track);
	}
}
