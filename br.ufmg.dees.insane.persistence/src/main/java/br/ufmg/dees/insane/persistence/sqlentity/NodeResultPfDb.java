package br.ufmg.dees.insane.persistence.sqlentity;

import org.hibernate.annotations.GenericGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Represents a Phase-Field Node Result in Database Persistence
 * @author Hugo Mouro Leão, Saulo Silvestre de Castro
 * @since October 2023
 */
@Entity
@Table(name="tblPfNodeResults",
indexes = {
    @Index(name = "IX_NodeResultPfDb_id", columnList = "id"),
    @Index(name = "IX_NodeResultPfDb_step", columnList = "step_id"),
    @Index(name = "IX_NodeResultPfDb_node", columnList = "node_id"),
    @Index(name = "IX_NodeResultPfDb_step_node", columnList = "step_id,node_id")
}
)
public class NodeResultPfDb {
  
  @Id
  @GenericGenerator(name="kaugen" , strategy="increment")
  @GeneratedValue(generator="kaugen")
  private int id;
  
  @ManyToOne(targetEntity = StepDb.class, fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "step_id")
  private StepDb step;
  
  @ManyToOne(targetEntity = NodeDb.class, fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "node_id")
  private NodeDb node;
  
  @Column(name="phi")
  private double phi;

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public StepDb getStep() {
    return step;
  }

  public void setStep(StepDb step) {
    this.step = step;
  }

  public NodeDb getNode() {
    return node;
  }

  public void setNode(NodeDb node) {
    this.node = node;
  }

  public double getPhi() {
    return phi;
  }

  public void setPhi(double phi) {
    this.phi = phi;
  }

  
}
