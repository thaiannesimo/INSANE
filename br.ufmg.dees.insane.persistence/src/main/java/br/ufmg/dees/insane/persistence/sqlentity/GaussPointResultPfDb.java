package br.ufmg.dees.insane.persistence.sqlentity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="tblPfGaussPointResults")
public class GaussPointResultPfDb {
  
  @Id
  private int id;
  
  @ManyToOne
  @JoinColumn(name = "step_id")
  private StepDb step;
  
  @ManyToOne
  @JoinColumn(name = "gaussPoint_id")
  private GaussPointDb gaussPoint;
  
  
  @Column(name="csi1")
  private double csi1;
  
  @Column(name="csi2")
  private double csi2;
  
  @Column(name="csi3")
  private double csi3;
  
  @Column(name="x")
  private double x;
  
  @Column(name="y")
  private double y;
 
  @Column(name="z")
  private double z;

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public double getCsi1() {
    return csi1;
  }

  public void setCsi1(double csi1) {
    this.csi1 = csi1;
  }

  public double getCsi2() {
    return csi2;
  }

  public void setCsi2(double csi2) {
    this.csi2 = csi2;
  }

  public double getCsi3() {
    return csi3;
  }

  public void setCsi3(double csi3) {
    this.csi3 = csi3;
  }

  public double getX() {
    return x;
  }

  public void setX(double x) {
    this.x = x;
  }

  public double getY() {
    return y;
  }

  public void setY(double y) {
    this.y = y;
  }

  public double getZ() {
    return z;
  }

  public void setZ(double z) {
    this.z = z;
  }
  
}
