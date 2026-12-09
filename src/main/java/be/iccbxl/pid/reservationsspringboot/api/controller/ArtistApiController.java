package be.iccbxl.pid.reservationsspringboot.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import be.iccbxl.pid.reservationsspringboot.model.Artist;
import be.iccbxl.pid.reservationsspringboot.service.ArtistService;

@RestController
@RequestMapping("/api")
public class ArtistApiController{

  private final ArtistService service;

  public ArtistApiController(ArtistService service){
    this.service = service;
  }

  //Get all artists
  @GetMapping("/artists")
  public List<Artist> all(){
    return service.getAllArtists();
  }

  //Get a single artist
  @GetMapping("/artists/{id}")
  public Artist one(@PathVariable Integer id){

    Artist artist = service.getArtist(id);

    if(artist == null){
      throw new ResponseStatusException(
          HttpStatus.NOT_FOUND, "Artist not found");
    }

    return artist;
  }

  //Post a new artist
  @PostMapping("/admin/artists")
  public Artist newArtist(@RequestBody Artist newArtist){
    service.addArtist(newArtist);
    return newArtist;
  }

  //Put (update) an artist
  @PutMapping("/admin/artists/{id}")
  public Artist replaceArtist(@RequestBody Artist newArtist,
                              @PathVariable Integer id){
      
     Artist artist = service.getArtist(id);

     if(artist == null){
       throw new ResponseStatusException(
           HttpStatus.NOT_FOUND, "Artist not found");
     }

     artist.setFirstname(newArtist.getFirstname());
     artist.setLastname(newArtist.getLastname());

     service.updateArtist(id, artist);

     return artist;

  }

  //Delete an artist
  @DeleteMapping("/admin/artists/{id}")
  public void deleteArtist(@PathVariable Integer id){
    service.deleteArtist(id);
  }

  //Get CSRF token
  @GetMapping("/admin/csrf")
  public CsrfToken csrf(CsrfToken token){
    return token;
  }


}
