package be.iccbxl.pid.reservationsspringboot.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import be.iccbxl.pid.reservationsspringboot.model.Artist;
import be.iccbxl.pid.reservationsspringboot.repository.ArtistRepository;

@Service
public class ArtistService {

  @Autowired
  private ArtistRepository artistRepository;

  public List<Artist> getAllArtists() {

    List<Artist> artists = new ArrayList<>();

    artistRepository.findAll().forEach(artists::add);

    return artists;
  }

  public Artist getArtist(Integer id) {
    return artistRepository.findById(id).orElse(null);
  }

  @PreAuthorize("hasRole('ADMIN')")
  public Artist addArtist(Artist artist) {
    return artistRepository.save(artist);
  }

  @PreAuthorize("hasRole('ADMIN')")
  public Artist updateArtist(Integer id, Artist artist) {

    Artist existing = artistRepository.findById(id).orElse(null);

    if (existing == null) {
      throw new IllegalArgumentException("Artiste introuvable : " + id);
    }

    existing.setFirstname(artist.getFirstname());
    existing.setLastname(artist.getLastname());

    return artistRepository.save(existing);
  }

  @PreAuthorize("hasRole('ADMIN')")
  public void deleteArtist(Integer id) {
    artistRepository.deleteById(id);
  }
}
