package br.ufmg.dees.insane.persistence.sqlentity;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.GenericGenerator;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name="tblElements")
public class ElementDb {
  
  public ElementDb(int id) {
    this.id = id;
  }
  
  @Id
  private int id;
  
  @OneToMany(mappedBy = "element", cascade = CascadeType.ALL)
  private List<ElementNodeDb> nodes = new ArrayList<>();

  public int getId() {
    return id;
  }

  public List<ElementNodeDb> getNodes() {
    return nodes;
  }

  public void setNodes(List<ElementNodeDb> nodes) {
    this.nodes = nodes;
  }
 
}
