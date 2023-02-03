package br.ufmg.dees.insane.ui.rich.solution;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class testeSQlite {
  
  /**
   * Connect to a sample database
   *
   * @param fileName the database file name
   */
  public static void createNewDatabase(String url) {

      try (Connection conn = DriverManager.getConnection(url)) {
          if (conn != null) {
              DatabaseMetaData meta = conn.getMetaData();
              System.out.println("The driver name is " + meta.getDriverName());
              System.out.println("A new database has been created.");
          }

      } catch (SQLException e) {
          System.out.println(e.getMessage());
      }
  }
  
  /**
   * Create a new table in the test database
   *
   */
  public static void createNewTable(String url, String sql) {
          
      try (Connection conn = DriverManager.getConnection(url);
              Statement stmt = conn.createStatement()) {
          // create a new table
          stmt.execute(sql);
      } catch (SQLException e) {
          System.out.println(e.getMessage());
      }
  }
  
  
  public static void main(String[] args) {
    
    String url = "jdbc:sqlite:D:\\UFMG\\Doutorado Saulo\\Doc_Experimentos_ML\\ExperimentesTable.db";
    createNewDatabase(url);
    String [] tables = new String[4];
   
    
    // Table to persist information regarding the evr experiments
    tables[0] = "CREATE TABLE IF NOT EXISTS evr_experiment (\n"
        + " id CHAR PRIMARY KEY,\n"
        + " type_test CHAR NOT NULL,\n"
        + " mortar_id CHAR NOT NULL,\n"
        + " aggregate_id CHAR NOT NULL,\n"
        + " aggregate_distribution_id CHAR NOT NULL,\n"
        + " aggregate_percentage REAL NOT NULL\n"
        + ");";
    
    // Table to persist information regarding the rock used as aggregate
    tables[1] = "CREATE TABLE IF NOT EXISTS aggregate_rock_feature (\n"
      + " id CHAR PRIMARY KEY,\n"
      + " fc REAL NOT NULL,\n"
      + " ft REAL NOT NULL, \n"
      + " e0 REAL NOT NULL, \n"
      + " poison REAL NOT NULL,\n"
      + " gf REAL NOT NULL \n"
      + ");";
    
    // Table to persist information regarding the rock used as aggregate
    tables[2] = "CREATE TABLE IF NOT EXISTS mortar_feature (\n"
      + " id CHAR PRIMARY KEY,\n"
      + " fc REAL NOT NULL,\n"
      + " ft REAL NOT NULL, \n"
      + " e0 REAL NOT NULL, \n"
      + " poison REAL NOT NULL,\n"
      + " gf REAL NOT NULL \n"
      + ");";
    
    // Table to persist information regarding the distribution of aggregates
    tables[3] = "CREATE TABLE IF NOT EXISTS distribution_aggregates (\n"
      + " id CHAR PRIMARY KEY,\n"
      + " x REAL NOT NULL,\n"
      + " y REAL NOT NULL, \n"
      + " d REAL NOT NULL, \n"
      + " distance_max REAL NOT NULL,\n"
      + " distance_min REAL NOT NULL \n"
      + ");";   
    
    for (String table : tables) {
      createNewTable(url, table);
    }
    
 }

}

