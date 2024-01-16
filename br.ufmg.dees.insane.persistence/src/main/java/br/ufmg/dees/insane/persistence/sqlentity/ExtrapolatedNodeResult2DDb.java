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
 * Represents a 2D Node Result in Database Persistence
 * @author Hugo Mouro Leão, Saulo Silvestre de Castro
 * @since October 2023
 */

@Entity
@Table(name="tblExtrapolated2dNodeResults",
indexes = {
    @Index(name = "IX_NodeResult2DDb_id", columnList = "id"),
    @Index(name = "IX_NodeResult2DDb_step", columnList = "step_id"),
    @Index(name = "IX_NodeResult2DDb_node", columnList = "node_id"),
    @Index(name = "IX_NodeResult2DDb_step_node", columnList = "step_id,node_id")
}
)
public class ExtrapolatedNodeResult2DDb {
  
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
  
  @Column(name="stress_xx")
  private double stress_xx;
  
  @Column(name="stress_yy")
  private double stress_yy;
  
  @Column(name="stress_xy")
  private double stress_xy;
  
  @Column(name="strain_xx")
  private double strain_xx;
  
  @Column(name="strain_yy")
  private double strain_yy;
  
  @Column(name="strain_xy")
  private double strain_xy;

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

  public double getStress_xx() {
    return stress_xx;
  }

  public void setStress_xx(double stress_xx) {
    this.stress_xx = stress_xx;
  }

  public double getStress_yy() {
    return stress_yy;
  }

  public void setStress_yy(double stress_yy) {
    this.stress_yy = stress_yy;
  }

  public double getStress_xy() {
    return stress_xy;
  }

  public void setStress_xy(double stress_xy) {
    this.stress_xy = stress_xy;
  }

  public double getStrain_xx() {
    return strain_xx;
  }

  public void setStrain_xx(double strain_xx) {
    this.strain_xx = strain_xx;
  }

  public double getStrain_yy() {
    return strain_yy;
  }

  public void setStrain_yy(double strain_yy) {
    this.strain_yy = strain_yy;
  }

  public double getStrain_xy() {
    return strain_xy;
  }

  public void setStrain_xy(double strain_xy) {
    this.strain_xy = strain_xy;
  }
  
}
