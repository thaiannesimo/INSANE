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

@Entity
@Table(name = "tblGaussPoints",
indexes = {
    @Index(name = "IX_GaussPointDb_Element", columnList = "element_id"),
    @Index(name = "IX_GaussPointDb_LocalId", columnList = "local_id"),
    @Index(name = "IX_GaussPointDb_Element_LocalId", columnList = "element_id, local_id")
}
)
public class GaussPointDb {
  
  @Id
  @GenericGenerator(name="kaugen" , strategy="increment")
  @GeneratedValue(generator="kaugen")
  private int id;
  
  @Column(name="local_id")
  private int localId;
  
  @ManyToOne
  @JoinColumn(name = "element_id")
  private ElementDb element;
  
  public int getLocalId() {
    return localId;
  }

  public void setLocalId(int localId) {
    this.localId = localId;
  }

  @Column(name="csi1")
  private double csi1;
  
  @Column(name="csi2")
  private double csi2;
  
  @Column(name="csi3")
  private double csi3;
  
  @Column(name="csi4")
  private double csi4;
  
  @Column(name="x")
  private double x;
  
  @Column(name="y")
  private double y;
 
  @Column(name="z")
  private double z;

  public int getId() {
    return id;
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
  
  public double getCsi4() {
    return csi4;
  }

  public void setCsi4(double csi4) {
    this.csi4 = csi4;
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

  public ElementDb getElement() {
    return element;
  }

  public void setElement(ElementDb element) {
    this.element = element;
  }
  
}
