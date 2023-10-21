package br.ufmg.dees.insane.persistence.sqlentity;

import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * Represents a Step in Database Persistence
 * @author Hugo Mouro Leão, Saulo Silvestre de Castro
 * @since October 2023
 */
@Entity
@Table(name="tblSteps",
indexes = {
    @Index(name = "IX_StepDb_id", columnList = "id"),
})
public class StepDb {
  
  public StepDb() {
    
  }
  
  public StepDb(int id) {
    this.id = id;
  }
  
  @Id
  private int id;
  
  @Column(name="load_factor")
  private double loadFactor;
  
  @OneToMany
  @JoinColumn(name = "step_id")
  private Set<NodeResult2DDb> results;

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public double getLoadFactor() {
    return loadFactor;
  }

  public void setLoadFactor(double loadFactor) {
    this.loadFactor = loadFactor;
  }
  
  
}
