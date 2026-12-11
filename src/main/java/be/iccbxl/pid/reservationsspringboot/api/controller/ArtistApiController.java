package be.iccbxl.pid.reservationsspringboot.api.controller;

import java.util.List;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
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
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;
import org.springframework.http.ResponseEntity;


import be.iccbxl.pid.reservationsspringboot.api.hateoas.ArtistModelAssembler;
import be.iccbxl.pid.reservationsspringboot.model.Artist;
import be.iccbxl.pid.reservationsspringboot.service.ArtistService;

@RestController
@RequestMapping("/api")
public class ArtistApiController{

  private final ArtistService service;
  private final ArtistModelAssembler assembler;

  public ArtistApiController(ArtistService service, ArtistModelAssembler assembler){
    this.service = service;
    this.assembler = assembler;
  }

  //Get all artists
  @GetMapping("/artists")
  public CollectionModel<EntityModel<Artist>> all(){
    
    List<EntityModel<Artist>> artists = service.getAllArtists()
      .stream()
      .map(assembler::toModel)
      .toList();

    return CollectionModel.of(artists,
        linkTo(methodOn(ArtistApiController.class)
          .all()).withSelfRel());
  }

  //Get a single artist
  @GetMapping("/artists/{id}")
  public EntityModel<Artist> one(@PathVariable Integer id){

    Artist artist = service.getArtist(id);

    if(artist == null){
      throw new ResponseStatusException(
          HttpStatus.NOT_FOUND, "Artist not found");
    }

    return assembler.toModel(artist);
  }

  //Post a new artist
  @PostMapping("/admin/artists")
  public ResponseEntity<EntityModel<Artist>> newArtist(@RequestBody Artist newArtist){

    Artist savedArtist = service.addArtist(newArtist);

    return ResponseEntity
      .created(linkTo(methodOn(ArtistApiController.class)
            .one(savedArtist.getId())).toUri())
      .body(assembler.toModel(savedArtist));
  }

  //Put (update) an artist
  @PutMapping("/admin/artists/{id}")
  public ResponseEntity<EntityModel<Artist>> replaceArtist(
                              @RequestBody Artist newArtist,
                              @PathVariable Integer id){
      
     Artist artist = service.getArtist(id);

     if(artist == null){
       throw new ResponseStatusException(
           HttpStatus.NOT_FOUND, "Artist not found");
     }

     artist.setFirstname(newArtist.getFirstname());
     artist.setLastname(newArtist.getLastname());

     Artist updatedArtist = service.updateArtist(id, artist);

     return ResponseEntity
       .ok(assembler.toModel(updatedArtist));

  }

  //Delete an artist
  @DeleteMapping("/admin/artists/{id}")
  public ResponseEntity<Void> deleteArtist(@PathVariable Integer id){

    service.deleteArtist(id);

    return ResponseEntity.noContent().build();
  }

  //Get CSRF token
  @GetMapping("/admin/csrf")
  public CsrfToken csrf(CsrfToken token){
    return token;
  }


}
