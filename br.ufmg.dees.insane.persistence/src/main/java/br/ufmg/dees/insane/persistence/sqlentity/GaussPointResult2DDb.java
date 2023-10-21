package br.ufmg.dees.insane.persistence.sqlentity;

import org.hibernate.annotations.GenericGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Represents a Gauss Point 2D Result in Database Persistence
 * @author Hugo Mouro Leão, Saulo Silvestre de Castro
 * @since October 2023
 *
 */

@Entity
@Table(name="tbl2dGaussPointResults",
indexes = {
    @Index(name = "IX_GaussPointResult2DDb_id", columnList = "id"),
    @Index(name = "IX_GaussPointResult2DDb_stepId", columnList = "step_id"),
    @Index(name = "IX_GaussPointResult2DDb_gaussPointId", columnList = "gaussPoint_id"),
})
public class GaussPointResult2DDb {
  
  @Id
  @GenericGenerator(name="kaugen" , strategy="increment")
  @GeneratedValue(generator="kaugen")
  private int id;
  
  @ManyToOne
  @JoinColumn(name = "step_id")
  private StepDb step;
  
  @ManyToOne
  @JoinColumn(name = "gaussPoint_id")
  private GaussPointDb gaussPoint;
  
  @Column(name="strain_xx")
  private double strain_xx;
  
  @Column(name="strain_yy")
  private double strain_yy;
  
  @Column(name="strain_xy")
  private double strain_xy;
  
  @Column(name="stress_xx")
  private double stress_xx;

  @Column(name="stress_yy")
  private double stress_yy;

  @Column(name="stress_xy")
  private double stress_xy;

  public StepDb getStep() {
    return step;
  }

  public void setStep(StepDb step) {
    this.step = step;
  }

  public GaussPointDb getGaussPoint() {
    return gaussPoint;
  }

  public void setGaussPoint(GaussPointDb gaussPoint) {
    this.gaussPoint = gaussPoint;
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

  public int getId() {
    return id;
  }
}
