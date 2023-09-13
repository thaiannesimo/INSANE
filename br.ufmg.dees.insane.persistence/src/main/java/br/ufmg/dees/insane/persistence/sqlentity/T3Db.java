package br.ufmg.dees.insane.persistence.sqlentity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="tblT3")
public class T3Db {

  @Id
  private int id;
  
  @ManyToOne
  @JoinColumn(name = "node1_id")
  private NodeDb node1;
  
  @ManyToOne
  @JoinColumn(name = "node2_id")
  private NodeDb node2;
  
  @ManyToOne
  @JoinColumn(name = "node3_id")
  private NodeDb node3;

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public NodeDb getNode1() {
    return node1;
  }

  public void setNode1(NodeDb node1) {
    this.node1 = node1;
  }

  public NodeDb getNode2() {
    return node2;
  }

  public void setNode2(NodeDb node2) {
    this.node2 = node2;
  }

  public NodeDb getNode3() {
    return node3;
  }

  public void setNode3(NodeDb node3) {
    this.node3 = node3;
  }
}
