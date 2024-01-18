package br.ufmg.dees.insane.persistence.sqlentity;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.GenericGenerator;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * Represents an Element in Database Persistence
 * @author Hugo Mouro Leão, Saulo Silvestre de Castro, Roque Pitangueira
 * @since October 2023
 *
 */
@Entity
@Table(name="tblElements",
indexes = {
    @Index(name = "IX_ElementDb_id", columnList = "id"),
}
)
public class ElementDb {
  
  public ElementDb() {
    
  }
  
  public ElementDb(String id) {
    this.id = id;
  }
  
  @Id
  private String id;
  
  @OneToMany(mappedBy = "element", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private List<ElementNodeDb> nodes = new ArrayList<>();

  @OneToMany(mappedBy = "element", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private List<GaussPointDb> gaussPoints = new ArrayList<>();
  
  public String getId() {
    return id;
  }

  public List<ElementNodeDb> getNodes() {
    return nodes;
  }

  public void setNodes(List<ElementNodeDb> nodes) {
    this.nodes = nodes;
  }

  public List<GaussPointDb> getGaussPoints() {
    return gaussPoints;
  }

  public void setGaussPoints(List<GaussPointDb> gaussPoints) {
    this.gaussPoints = gaussPoints;
  }
}
