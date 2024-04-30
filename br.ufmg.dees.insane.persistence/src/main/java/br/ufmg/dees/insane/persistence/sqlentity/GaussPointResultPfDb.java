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
 * Represents a Gauss Point 2D Result and Phase-Field variables in Database Persistence
 * @author Hugo Mouro Leão, Saulo Silvestre de Castro
 * @since October 2023
 *
 */

@Entity
@Table(name="tblPfGaussPointResultsPf",
indexes = {
    @Index(name = "IX_GaussPointResultPfDb_id", columnList = "id"),
    @Index(name = "IX_GaussPointResultPfDb_stepId", columnList = "step_id"),
    @Index(name = "IX_GaussPointResultPfDb_gaussPointId", columnList = "gaussPoint_id"),
})

public class GaussPointResultPfDb {
  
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
  
  @Column(name="phi")
  private double phi;

  @Column(name="phix")
  private double phix;
  
  @Column(name="phiy")
  private double phiy;
  
  @Column(name="activeCrackDrivingForce")
  private double activeCrackDrivingForce;
  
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
  
  public double getPhi() {
    return phi;
  }

  public void setPhi(double phi) {
    this.phi = phi;
  }
  
  public double getPhix() {
    return phix;
  }

  public void setPhix(double phix) {
    this.phix = phix;
  }
  
  public double getPhiy() {
    return phiy;
  }

  public void setPhiy(double phiy) {
    this.phiy = phiy;
  }
 
  public double getActiveCrackDrivingForce() {
    return activeCrackDrivingForce;
  }

  public void setActiveCrackDrivingForce(double activeCrackDrivingForce) {
    this.activeCrackDrivingForce = activeCrackDrivingForce;
  }
  
  public int getId() {
    return id;
  }
}
  
