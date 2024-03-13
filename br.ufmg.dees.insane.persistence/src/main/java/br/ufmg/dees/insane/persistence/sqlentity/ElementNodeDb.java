package br.ufmg.dees.insane.persistence.sqlentity;

import org.hibernate.annotations.GenericGenerator;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Represents a relation between element and node in Database Persistence
 * @author Hugo Mouro Leão, Saulo Silvestre de Castro
 * @since October 2023
 *
 */
@Entity
@Table(name="tblElementNodes",
indexes = {
    @Index(name = "IX_ElementNodeDb_id", columnList = "id"),
    @Index(name = "IX_ElementNodeDb_elementId", columnList = "element_id"),
    @Index(name = "IX_ElementNodeDb_nodeId", columnList = "node_id"),
})
public class ElementNodeDb {
  
  @Id
  @GenericGenerator(name="kaugen" , strategy="increment")
  @GeneratedValue(generator="kaugen")
  private int id;
  
  @ManyToOne(targetEntity = ElementDb.class, fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "element_id")
  private ElementDb element;
  
  @ManyToOne(targetEntity = NodeDb.class, fetch = FetchType.LAZY, optional = false)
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
