package br.ufmg.dees.insane.persistence.sqlentity;

import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.Table;

@Entity
@Table(name="tblSteps")
public class StepDb {
  
  @Id
  private int id;
  
  @Column(name="load_factor")
  private double loadFactor;
  
  @OneToMany
  @JoinColumn(name = "step_id")
  private Set<NodeResultDb> results;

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
