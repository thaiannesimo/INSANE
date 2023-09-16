package br.ufmg.dees.insane.persistence.sqlentity;

import org.hibernate.annotations.GenericGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="tblPfNodeResults")
public class NodeResultPfDb {
  
  @Id
  @GenericGenerator(name="kaugen" , strategy="increment")
  @GeneratedValue(generator="kaugen")
  private int id;
  
  @ManyToOne
  @JoinColumn(name = "step_id")
  private StepDb step;
  
  @ManyToOne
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
