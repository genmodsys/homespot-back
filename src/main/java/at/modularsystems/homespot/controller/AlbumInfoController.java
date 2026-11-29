package at.modularsystems.homespot.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import at.modularsystems.homespot.dto.AlbumInfoDto;
import at.modularsystems.homespot.service.AlbumInfoService;

@RestController
@RequestMapping("/album-info")
public class AlbumInfoController {

	 private final AlbumInfoService albumInfoService;

	    public AlbumInfoController(AlbumInfoService albumInfoService) {
	        this.albumInfoService = albumInfoService;
	    }

	    @GetMapping("/{albumId}")
	    public AlbumInfoDto get(@PathVariable Long albumId) {
	        return albumInfoService.get(albumId);
	    }

	    @PutMapping("/{albumId}")
	    public AlbumInfoDto save(
	            @PathVariable Long albumId,
	            @RequestBody AlbumInfoDto dto) {

	        return albumInfoService.save(albumId, dto);
	    }
}
