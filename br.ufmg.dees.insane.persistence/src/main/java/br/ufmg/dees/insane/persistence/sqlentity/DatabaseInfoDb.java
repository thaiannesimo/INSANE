package br.ufmg.dees.insane.persistence.sqlentity;

import org.hibernate.annotations.GenericGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;


@Entity
@Table(name="tblDatabaseInfo")
public class DatabaseInfoDb {
  
  @Id
  @GenericGenerator(name="kaugen" , strategy="increment")
  @GeneratedValue(generator="kaugen")
  private int id;
  
  @Column(name="db-entities")
  private String dbEntities;

  public int getId() {
    return id;
  }

  public String getDbEntities() {
    return dbEntities;
  }

  public void setDbEntities(String dbEntities) {
    this.dbEntities = dbEntities;
  }
  
}
