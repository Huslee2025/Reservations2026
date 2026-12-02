package be.iccbxl.pid.reservationsspringboot.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Entity
@Table(name="representations")
public class Representation{

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @ManyToOne(optional=false)
  @JoinColumn(name="show_id", nullable=false)
  private Show show;

  @Setter
  private LocalDateTime when;

  @ManyToOne
  @JoinColumn(name="location_id", nullable=true)
  private Location location;

  @OneToMany(mappedBy = "representation")
  private List<RepresentationReservation> representationReservations = new ArrayList<>();

  //Constructeur nécessaire à JPA
  public Representation(){
  }

  //Constructeur personnalisé
  public Representation(Show show, LocalDateTime when, Location location){
    setShow(show);
    this.when = when;
    setLocation(location);
  }

  //Modifier le spectacle
  public void setShow(Show show){
    
    if(show == null){
      throw new IllegalArgumentException(
        "Le spectacle est obligatoire"
      );
    }

    if(this.show == show){
      return;
    }

    Show previousShow = this.show;
    this.show = show;

    if(previousShow != null){
      previousShow.getRepresentations().remove(this);
    }

    if(!show.getRepresentations().contains(this)){
      show.getRepresentations().add(this);
    }
  }

  //Modifier le lieu
  public void setLocation(Location location){

    if(this.location == location){
      return;
    }

    Location previousLocation = this.location;
    this.location = location;

    if(previousLocation != null){
      previousLocation.getRepresentations().remove(this);
    }

    if(location != null && !location.getRepresentations().contains(this)){
      location.getRepresentations().add(this);
    }
    
  }

  public void addRepresentationReservation(RepresentationReservation ligne){

    if(ligne != null){
      ligne.setRepresentation(this);
    }

  }

  @Override
  public String toString(){
    return "Representation [id=" + id
            + ", show=" + show
            + ", when=" + when
            + ", location=" + location + "]";
  }

}

