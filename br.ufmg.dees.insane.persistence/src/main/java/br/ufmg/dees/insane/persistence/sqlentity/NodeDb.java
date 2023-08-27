package br.ufmg.dees.insane.persistence.sqlentity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name="tblNodes")
public class NodeDb {
  
  @Id
  private int id;
  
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
