package br.ufmg.dees.insane.persistence.sqlentity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="tblNodeResults")
public class NodeResult2DDb {
  
  @Id
  private int id;
  
  @ManyToOne
  @JoinColumn(name = "step_id")
  private StepDb step;
  
  @ManyToOne
  @JoinColumn(name = "node_id")
  private NodeDb node;
  
  @Column(name="dx")
  private double displacementX;
  
  @Column(name="dy")
  private double displacementY;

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

  public double getDisplacementX() {
    return displacementX;
  }

  public void setDisplacementX(double displacementX) {
    this.displacementX = displacementX;
  }

  public double getDisplacementY() {
    return displacementY;
  }

  public void setDisplacementY(double displacementY) {
    this.displacementY = displacementY;
  }
  
}
