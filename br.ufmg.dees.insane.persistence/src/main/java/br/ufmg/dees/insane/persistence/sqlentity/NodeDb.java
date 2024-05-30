package br.ufmg.dees.insane.persistence.sqlentity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
<<<<<<< HEAD
=======
import jakarta.persistence.Index;
import jakarta.persistence.Table;

/**
 * Represents a Node in Database Persistence
 * @author Hugo Mouro Leão, Saulo Silvestre de Castro
 * @since October 2023
 *
 */
>>>>>>> refs/remotes/origin/PhaseFieldMultiscaleModeling

@Entity
@Table(name="tblNodes",
indexes = {
    @Index(name = "IX_NodeDb_id", columnList = "id")
})
public class NodeDb {
  
  public NodeDb() {
    
  }
  
  public NodeDb(int id) {
    this.id = id;
  }
  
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
