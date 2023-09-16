package br.ufmg.dees.insane.persistence.sqlentity;

import org.hibernate.annotations.GenericGenerator;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="tblElementNodes")
public class ElementNodeDb {
  
  @Id
  @GenericGenerator(name="kaugen" , strategy="increment")
  @GeneratedValue(generator="kaugen")
  private int id;
  
  @ManyToOne
  @JoinColumn(name = "element_id")
  private ElementDb element;
  
  @ManyToOne
  @JoinColumn(name = "node_id")
  private NodeDb node;

  public ElementDb getElement() {
    return element;
  }

  public void setElement(ElementDb element) {
    this.element = element;
  }

  public NodeDb getNode() {
    return node;
  }

  public void setNode(NodeDb node) {
    this.node = node;
  }

  public int getId() {
    return id;
  }
  
}
