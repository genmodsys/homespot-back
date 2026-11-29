package at.modularsystems.homespot.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Cacheable;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Version;

@Entity
public class Album {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	private String artist;
	private String album;
	private String cover;
	@Column(unique = true)
	private String uri;
	@Column(length = 800)
	private String copyright;
	@Column(name = "copyright_type")
	private String copyrightType;
	@Column(name = "release_date")
	private String releaseDate;
	
	@Version
	private Long version;
	
	@Column(name = "added_at")
	private String addedAt;

	@OneToMany(mappedBy = "album", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@OrderBy("discNumber ASC, trackNumber ASC")
	private List<Track> tracks = new ArrayList<Track>();
	
	@OneToOne(mappedBy = "album", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private AlbumInfo albumInfo;
	
	public void addTrack(Track track) {
		tracks.add(track);
		track.setAlbum(this);		
	}

	public AlbumInfo getAlbumInfo() {
		return albumInfo;
	}

	public void setAlbumInfo(AlbumInfo albumInfo) {
		this.albumInfo = albumInfo;
	}

	public String getAddedAt() {
		return addedAt;
	}

	public void setAddedAt(String addedAt) {
		this.addedAt = addedAt;
	}

	public List<Track> getTracks() {
		return tracks;
	}

	public void setTracks(List<Track> tracks) {
		this.tracks = tracks;
	}

	@Override
	public String toString() {
		return "Album [id=" + id + ", artist=" + artist + ", album=" + album + ", uri=" + uri
				+ ", addedAt=" + addedAt + ", releaseDate=" + releaseDate + "]";
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getArtist() {
		return artist;
	}

	public void setArtist(String artist) {
		this.artist = artist;
	}

	public String getAlbum() {
		return album;
	}

	public void setAlbum(String album) {
		this.album = album;
	}

	public String getCover() {
		return cover;
	}

	public void setCover(String cover) {
		this.cover = cover;
	}

	public String getUri() {
		return uri;
	}

	public void setUri(String uri) {
		this.uri = uri;
	}

	public String getReleaseDate() {
		return releaseDate;
	}

	public void setReleaseDate(String releaseDate) {
		this.releaseDate = releaseDate;
	}

	public String getCopyright() {
		return copyright;
	}

	public void setCopyright(String copyright) {
		this.copyright = copyright;
	}

	public String getCopyrightType() {
		return copyrightType;
	}

	public void setCopyrightType(String copyrightType) {
		this.copyrightType = copyrightType;
	}

	public Long getVersion() {
		return version;
	}

	public void setVersion(Long version) {
		this.version = version;
	}

}
