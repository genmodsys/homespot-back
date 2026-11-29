package at.modularsystems.homespot.repository;

import org.springframework.data.jpa.domain.Specification;

import at.modularsystems.homespot.entity.Album;

public class AlbumSpecification {

	public static Specification<Album> containsText(String term) {
	    return (root, query, cb) -> {
	        String like = "%" + term.toLowerCase() + "%";
	        return cb.or(
	            cb.like(cb.lower(root.get("album")), like),
	            cb.like(cb.lower(root.get("artist")), like),
	            cb.like(cb.lower(root.get("copyright")), like)
	        );
	    };
	}
}
