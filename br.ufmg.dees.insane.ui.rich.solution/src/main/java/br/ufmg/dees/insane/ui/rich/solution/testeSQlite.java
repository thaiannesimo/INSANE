package br.ufmg.dees.insane.ui.rich.solution;
import br.ufmg.dees.insane.persistence.SQLiteManager;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.sql.ResultSet;

public class testeSQlite {
  

  /**
   * Create a new SQLite database
   *  @param url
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
   * @param url
   * @param tableId
   */
  public static void createNewTable(String url, String tableId) {
          
      try (Connection conn = DriverManager.getConnection(url);
              Statement stmt = conn.createStatement()) {
          // create a new table
          stmt.execute(tableId);
      } catch (SQLException e) {
          System.out.println(e.getMessage());
      }
  }
  
  /**
  * Establishes a connection to the database
  * @param url
  * @param driver set default drive
  */
  public static Connection getConnection(String url) {

    Connection conn = null;
    try {
        conn = DriverManager.getConnection(url);
    } catch (SQLException e) {
        System.out.println(e.getMessage());
    }
    return conn;
  }
  
  /**
   * Get the warehouse whose capacity greater than a specified capacity
   * @param capacity 
   */
  public static String getLastDistributionAggregatesID(String url){
      
    String sql = "SELECT * FROM distribution_aggregates ORDER BY rowid DESC LIMIT 1";
             
      try (Connection conn = SQLiteManager.getConnection(url);
           PreparedStatement pstmt  = conn.prepareStatement(sql)){
          
          ResultSet rs  = pstmt.executeQuery();
          return rs.getString("id");
                    
      } catch (SQLException e) {
          System.out.println(e.getMessage());
          return null;
      }
  }
  
  public static boolean checkIfTableIsEmpty(String url, String table) {
    
    String query = "select count(*) from " + table;
    
    try (Connection conn = SQLiteManager.getConnection(url);
        PreparedStatement pstmt = conn.prepareStatement(query)) {

      ResultSet rs = pstmt.executeQuery();
      rs.next();
      
      if (rs.getInt(1) ==0) {
        return true;
      }else {
        return false;
      }

    }catch (SQLException e) {
      System.out.println(e.getMessage());
  }
    return false;      
  }
  
  /**
   * Get value of column of the last record
   * 
   * @param url The database address.
   * @param table the table id.
   * @param column
   * @return The last value from column
   */
  public static String getLastValue(String url, String table, String column){
    
    String sql = "SELECT * FROM " + table +" ORDER BY rowid DESC LIMIT 1";
    
    try (Connection conn = SQLiteManager.getConnection(url);
        PreparedStatement pstmt  = conn.prepareStatement(sql)){
          ResultSet rs  = pstmt.executeQuery();
          return rs.getString(column);
                    
      } catch (SQLException e) {
          System.out.println(e.getMessage());
          return null;
      }
  }
  
  /**
   * Function to round values of a double or float.
   * 
   * @param value The value to be rounded.
   * @param place The number of decimals.
   *
   * @return rounded value
   */
  private static double round(double value, int places) {
    
    if (places < 0) throw new IllegalArgumentException();
    BigDecimal bd = new BigDecimal(Double.toString(value));
    bd = bd.setScale(places, RoundingMode.HALF_UP);
    return bd.doubleValue();
  }
  
 //========================================================================================================================
  
  
  /**
   * This method inserts a new material into the database.
   *
   * @param url The database address.
   * @param table the table identifier.
   * @param id the material identifier.
   * @param features The the features of the material.
   */
  public static void insertMaterial(String url, String table, String id, HashMap<String, Double> features) {
    
    int i = 2;
    String sql =  "INSERT INTO " + table + " (id";
    String sqlCompl = ") values (?";
    
    for (String key : features.keySet()) {
      sql += ", " + key;
      sqlCompl += ",? ";
    };
    
    sql += sqlCompl + ")";
   
    try (Connection conn = SQLiteManager.getConnection(url);
        PreparedStatement pst = conn.prepareStatement(sql)) {
      
      pst.setString(1, id);      
      for (double feature : features.values()) {
        pst.setDouble(i, round(feature,4));
        i += 1;
      }
      pst.executeUpdate();
      
    } catch (SQLException e) {
        System.out.println(e.getMessage());
    }     
  }
  
  /**
   * This method checks whether a material with the listed characteristics exists in the database.
   *
   * @param url The database address.
   * @param table the table id.
   * @param features The the features of the material.
   * @return <code>true</code> if there are any overlapping or
   *         <code>false</code> otherwise.
   */
  public static boolean materialTableCheck(String url, String table, HashMap<String, Double> features) {
    
    String sql = "SELECT (count(*) > 0) as found FROM " +  table + " WHERE \n";
    int cont = 1;
    
    for (String key : features.keySet()) {
      sql += key + " == ? AND \n";
    };
    sql += ";";
    
    try(Connection conn = SQLiteManager.getConnection(url);
        PreparedStatement pst  = conn.prepareStatement(sql)) {
      
      for (double feature : features.values()) {
        pst.setDouble(cont, feature);
        cont += 1;
      }
      
      ResultSet rs = pst.executeQuery();
 
      if (rs.next()) {
        return rs.getBoolean(1);
      }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false;
  }
  
  /**
   * This method returns the identifier of a material based on its characteristics..
   *
   * @param url The database address.
   * @param table the table identifier.
   * @param features The the features of the material.
   * @return Material identifier.
   */
  public static String getMaterialId(String url, String table, HashMap<String, Double> features ) {
     
    int i = 1;
    String id;
    String sql = "SELECT id FROM WHERE " + table;
    
    for (HashMap.Entry<String, Double> entry :features.entrySet()) {
      String key = entry.getKey();

      sql += key + " == ? AND \n";
    }
    
    sql += ";";
    

    // Checks if the material specified has already been registered in the bank
    if (materialTableCheck(url, table, features)) {
      
      try(Connection conn = SQLiteManager.getConnection(url);
          PreparedStatement pst  = conn.prepareStatement(sql)) {
        
        for (double feature : features.values()) {
          pst.setDouble(i, feature);
          i += 1;
        }
        
        ResultSet rs = pst.executeQuery();
        return rs.getString("id");
      
      } catch (SQLException e) {
        e.printStackTrace();
        return null;
      }
      
    } else {
      
      // check if table is empty
      if (checkIfTableIsEmpty(url, table)) {
        i = 1;
      } else {
        id = getLastValue(url, table, "id");
        i = Integer.parseInt(id.split("(?<=\\D)(?=\\d)|(?<=\\d)(?=\\D)")[1]) + 1;
      }
      
      String suf;
      
      if (table.equals("mortar_features")){
        suf = "MorMat";
      }else {
        suf = "AggMat";
      }
      
      id = suf + String.format("%04d" , i);
      insertMaterial(url, table, id, features);
      return id;
    }
  }
  
  /**
   * This method fills in the table that characterizes the test..
   * 
   * @param url The database address.
   * @param type_test Specifies the type of test.
   * @param mortarFeatures Dictionary with the mechanical characteristics of mortar.
   * @param aggregateRockFeatures Dictionary with the mechanical characteristics of the rock used as aggregate.
   * @param aggregatePercentage Fraction of aggregates used in concrete 
   */
  public static void insertEVRExperiment(String url, String type_test,HashMap<String, Double> morarFeatures, 
      HashMap<String, Double> aggregate_rock_features, String grading_curve, double aggregate_percentage) {
    
    int i;  
    String sql = "INSERT INTO evr_tests(id, type_test, mortar_features, aggregate_rock_features, grading_curve, "
        + "aggregate_percentage) VALUES(?,?,?,?,?,?)";
    
    String [] featuresTest = new String[5];
    
    // Create an identifier for the test
    // check if table is empty
    if (checkIfTableIsEmpty(url, "evr_tests")) {
      i = 1;
    } else {
      String idEvrTest = getLastValue(url, "evr_tests", "id");
      i = Integer.parseInt(idEvrTest.split("(?<=\\D)(?=\\d)|(?<=\\d)(?=\\D)")[1]) + 1;
    }
    
    // Test identifier.
    featuresTest[0] = "EVR" + String.format("%04d" , i);
    // type test identifier.
    featuresTest[1] = type_test;
    // Mortar material identifier.
    featuresTest[2] = getMaterialId(url, "mortar_features", morarFeatures);
    // Mortar material identifier.
    featuresTest[3] = getMaterialId(url, "aggregate_rock_features", aggregate_rock_features);
    // Mortar material identifier.
    featuresTest[4] = grading_curve;
       
    // insert new record    
    try (Connection conn = SQLiteManager.getConnection(url);
        PreparedStatement pst = conn.prepareStatement(sql)) {
      
      i = 1;
      for (String feature : featuresTest) {
        pst.setString(i, feature);
        i += 1;
      }
        
      pst.setDouble(i, aggregate_percentage);
      pst.executeUpdate();
        
    }catch (SQLException e) {
      System.out.println(e.getMessage());
    }
  }
  
  public static void main(String[] args) {
    
    String url = "jdbc:sqlite:C:\\Users\\saull\\Desktop\\ExperimentesTable.db";
    HashMap<String, Double> mortarMaterial = new HashMap<>();
    mortarMaterial.put("ft", 3.78);
    mortarMaterial.put("elasticity", 40000.0);
    mortarMaterial.put("poisson", 0.20);
    mortarMaterial.put("gf", 0.018);
    mortarMaterial.put("l0", 1.0);

    SQLiteManager.createEvrExperimentsDB(url);
    SQLiteManager.insertEVRExperiment(url, "Traction", mortarMaterial, mortarMaterial, 30);
  
  }
}

