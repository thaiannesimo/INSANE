package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.geometry.particlegenerator.Particle;
import br.ufmg.dees.insane.parser.parserRVE.RVE;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map.Entry;

public class SQLiteManager {
  
  /**
   * Create a new SQLite database
   *  @param url
   */
  public static void createNewDatabase(String url) {

      try (Connection conn = DriverManager.getConnection(url)) {
          if (conn != null) {
              DatabaseMetaData meta = conn.getMetaData();
              System.out.println("The driver name is " + meta.getDriverName());
              System.out.println("Connection established.");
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
   * Create a new db to persist experiment information
   * @param url
   */
  public static void createEvrDB(String url) {
	    createNewDatabase(url);
	    String [] tables = new String[3];
	    // Table to persist information regarding the evr experiments
	    tables[0] = "CREATE TABLE IF NOT EXISTS evr_setup (\n"
	        + " id INTEGER PRIMARY KEY,\n"
	        + " grading_curve CHAR NOT NULL,\n"
	        + " evr_size_factor,\n"
	        + " sample_size REAL NOT NULL,\n"
	        + " evr_size REAL NOT NULL,\n"
	        + " evr_xcg REAL NOT NULL,\n"
	        + " evr_ycg REAL NOT NULL,\n"
	        + " sample_aggregate_percentage REAL NOT NULL,\n"
	        + " itz_thickness,\n"
	        + " max_spacing,\n"
	        + " min_spacing,\n"
	        + " mean_spacing,\n"
	        + " median_spacing,\n"
	        + " characteristic_spacing"
	        + ");";
	    
	    // Table to persist information regarding the distribution of aggregates
	    tables[1] = "CREATE TABLE IF NOT EXISTS sample_distribution_aggregates (\n"
	      + " id INTEGER PRIMARY KEY,\n"
	      + " x REAL NOT NULL,\n"
	      + " y REAL NOT NULL, \n"
	      + " d REAL NOT NULL, \n"
	      + " area REAL NOT NULL\n"
	      + ");";  
	    
	    // Table to persist information regarding the distribution of aggregates
	    tables[2] = "CREATE TABLE IF NOT EXISTS evr_distribution_aggregates (\n"
	      + " id INTEGER PRIMARY KEY,\n"
	      + " x REAL NOT NULL,\n"
	      + " y REAL NOT NULL, \n"
	      + " d REAL NOT NULL, \n"
	      + " area REAL NOT NULL\n"
	      + ");";  
	    
	    for (String table : tables) {
	        createNewTable(url, table);
	      }
  }
  
  public static void percistEver(String url, RVE rve, String class_cg) {
	  
      try {
		insertEVR(url, class_cg, rve.getEvrSizeFactor(), rve.getSize(), rve.getEvr_size(), rve.getEvr_xcg(), rve.getEvr_yxg(), rve.getParticleFraction(), rve.getItzThickness(),
				  rve.getMaxSpacingBetweenAggregates(),	rve.getMinSpacingBetweenAggregates(), rve.getMeanSpacingBetweenAggregates(), rve.getMedianSpacingBetweenAggregates(),
				  rve.getCharacteristicSpacingBetweenAggregates());
	} catch (SQLException e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
	}
      fillDistributionAggregatesTable(url, rve.getSampleParticleList(), "sample");
      fillDistributionAggregatesTable(url, rve.getParticleList(), "evr");
  }
  
  /**
   * Inserts a specimen record into the database.
   *
   * @param gradingCurve                   non-null
   * @param evrSizeFactor                  nullable
   * @param sampleSize                     non-null
   * @param evrSize                        non-null
   * @param evrXcg                         non-null
   * @param evrYcg                         non-null
   * @param sampleAggregatePercentage      non-null
   * @param itzThickness                   nullable
   * @throws SQLException if any SQL operation fails
   */
  public static void insertEVR(String url, String gradingCurve,
                             Double evrSizeFactor,
                             double sampleSize,
                             double evrSize,
                             double evrXcg,
                             double evrYcg,
                             double sampleAggregatePercentage,
                             Double itzThickness, double maxSpacing, double minSpacing,
                             double meanSpacing, double medianSpacing, double carcateristcSpacing) throws SQLException {

      String sql = "INSERT INTO evr_setup (grading_curve, evr_size_factor, sample_size, evr_size, evr_xcg, evr_ycg, sample_aggregate_percentage, itz_thickness,"
    		  + "max_spacing, min_spacing, mean_spacing,  median_spacing, characteristic_spacing)"
    		  + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"; 

      try (Connection conn = DriverManager.getConnection(url);
           PreparedStatement pstmt = conn.prepareStatement(sql)) {

          pstmt.setString(1, gradingCurve);
          if (evrSizeFactor != null) {
              pstmt.setDouble(2, evrSizeFactor);
          } else {
              pstmt.setNull(2, java.sql.Types.REAL);
          }

          pstmt.setDouble(3, sampleSize);
          pstmt.setDouble(4, evrSize);
          pstmt.setDouble(5, evrXcg);
          pstmt.setDouble(6, evrYcg);
          pstmt.setDouble(7, sampleAggregatePercentage);

          if (itzThickness != null) {
              pstmt.setDouble(8, itzThickness);
          } else {
              pstmt.setNull(8, java.sql.Types.REAL);
          }
          pstmt.setDouble(9, maxSpacing);
          pstmt.setDouble(10, minSpacing);
          pstmt.setDouble(11, meanSpacing);
          pstmt.setDouble(12, medianSpacing);
          pstmt.setDouble(13, carcateristcSpacing);
          pstmt.executeUpdate();
      }
  }

  
  /**
   * Create a new db to persist experiment information
   * @param url
   */
  public static void createEvrExperimentsDB(String url) {
    
    createNewDatabase(url);
    String [] tables = new String[9];
   

    // Table to persist information regarding the evr experiments
    tables[0] = "CREATE TABLE IF NOT EXISTS evr_tests (\n"
        + " id CHAR PRIMARY KEY,\n"
        + " sample_size REAL NOT NULL,\n"
        + " EVR_size REAL NOT NULL,\n"
        + " EVR_xcg REAL NOT NULL,\n"
        + " EVR_ycg REAL NOT NULL,\n"
        + " mortar_features CHAR NOT NULL,\n"
        + " aggregate_rock_features CHAR NOT NULL,\n"
        + " grading_curve CHAR NOT NULL,\n"
        + " sample_aggregate_percentage REAL NOT NULL,\n"
        + " evr_aggregate_percentage REAL NOT NULL"
        + ");";

    // Table to persist information regarding the rock used as aggregate
    tables[1] = "CREATE TABLE IF NOT EXISTS aggregate_rock_features (\n"
      + " id CHAR PRIMARY KEY,\n"
      + " fc REAL,\n"
      + " ft REAL NOT NULL, \n"
      + " elasticity REAL NOT NULL, \n"
      + " poisson REAL NOT NULL,\n"
      + " gf REAL NOT NULL, \n"
      + " l0 REAL NOT NULL \n"
      + ");";
    
    // Table to persist information regarding the rock used as aggregate
    tables[2] = "CREATE TABLE IF NOT EXISTS mortar_features (\n"
      + " id CHAR PRIMARY KEY,\n"
      + " fc REAL,\n"
      + " ft REAL NOT NULL, \n"
      + " elasticity REAL NOT NULL, \n"
      + " poisson REAL NOT NULL,\n"
      + " gf REAL NOT NULL, \n"
      + " l0 REAL NOT NULL \n"
      + ");";
    
    // Table to persist information regarding the gradation curve of aggregate
    tables[3] = "CREATE TABLE IF NOT EXISTS grading_curves (\n"
        + " id CHAR PRIMARY KEY, \n"
        + " class CHAR NOT NULL, \n"
        + " d_max NOT NULL, \n"
        + " d_min NOT NULL \n"
        + ");";
    
    // Table to persist information regarding the distribution of aggregates
    tables[4] = "CREATE TABLE IF NOT EXISTS sample_distribution_aggregates (\n"
      + " id CHAR PRIMARY KEY,\n"
      + " grading_curve,\n"  
      + " x REAL NOT NULL,\n"
      + " y REAL NOT NULL, \n"
      + " d REAL NOT NULL, \n"
      + " area REAL NOT NULL\n"
      + ");";   
    
    // Table to persist information regarding the distribution of spacing between aggregates
    tables[5] = "CREATE TABLE IF NOT EXISTS sample_spacing_between_aggregates (\n"
      + " id CHAR PRIMARY KEY,\n"
      + " grading_curve,\n" 
      + " aggregate_i CHAR NOT NULL,\n"
      + " aggregate_j CHAR NOT NULL, \n"
      + " spacing REAL NOT NULL \n"
      + ");";
    
    // Table to persist information regarding the distribution of aggregates
    tables[6] = "CREATE TABLE IF NOT EXISTS evr_distribution_aggregates (\n"
      + " id CHAR PRIMARY KEY,\n"
      + " grading_curve,\n"  
      + " x REAL NOT NULL,\n"
      + " y REAL NOT NULL, \n"
      + " d REAL NOT NULL, \n"
      + " area REAL NOT NULL\n"
      + ");";  
    
    // Table to persist information regarding the distribution of aggregates
    tables[7] = "CREATE TABLE IF NOT EXISTS evr_spacing_between_aggregates (\n"
      + " id CHAR PRIMARY KEY,\n"
      + " grading_curve,\n" 
      + " aggregate_i CHAR NOT NULL,\n"
      + " aggregate_j CHAR NOT NULL, \n"
      + " spacing REAL NOT NULL \n"
      + ");";
    
    // Table to persist information regarding the evr experiments
    tables[8] = "CREATE TABLE IF NOT EXISTS stress_strain_curves (\n"
        + " id CHAR PRIMARY KEY,\n"
        + " curve_id CHAR NOT NULL,\n"
        + " step INT NOT NULL, \n"
        + " strain_exx REAL NOT NULL,\n"
        + " strain_eyy REAL NOT NULL,\n"
        + " Strain_exy REAL NOT NULL,\n"
        + " stress_sxx REAL NOT NULL,\n"
        + " stress_syy REAL NOT NULL,\n"
        + " stress_sxy REAL NOT NULL"
        + ");";
    
    for (String table : tables) {
      createNewTable(url, table);
    }
  }
  
  /**
   * Insert a New Aggregate
   *
   * @param name
   * @param capacity
   */
  public static void insertNewAggregate(String url, String id, double [] coords, double d) {
    
      String sql = "INSERT INTO distribution_aggregates(id, grading_curves, x,y,d,area) VALUES(?,?,?,?,?,?)";
      double area = round(Math.pow(d, 2)* Math.PI/4, 4);
     
      try (Connection conn = SQLiteManager.getConnection(url);
          PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.setDouble(2, round(coords[0], 4));
            pstmt.setDouble(3, round(coords[1], 4));
            pstmt.setDouble(4, round(d, 4));
            pstmt.setDouble(5, area);
            pstmt.executeUpdate();
      } catch (SQLException e) {
          System.out.println(e.getMessage());
      }
  }
 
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
   * This method inserts a new material into the database.
   *
   * @param url The database address.
   * @param table the table identifier.
   * @param id the material identifier.
   * @param features The the features of the material.
   */
  public static void insertMaterial(String url, String table, String id, double[] features) {
     
    String sql = "INSERT INTO " + table +" ("
        + "id, fc, ft, e0, poison, gf) values (?, ?, ?, ?, ?, ?)";
    
    int i = 2;
    
    try (Connection conn = SQLiteManager.getConnection(url);
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
      
      pstmt.setString(1, id);
      for (double feature : features) {
        pstmt.setDouble(i, round(feature, 4));
        i += 1;
      }
      pstmt.executeUpdate();
      
    } catch (SQLException e) {
        System.out.println(e.getMessage());
    }     
  }
  
  /**
   * insert New Spacing Between Aggregates
   *
   * @param name
   * @param capacity
   */
  public static void insertNewSpacingBetweenAggregates(String url, String id, String aggregateI, String aggregateJ, double s) {
    
      String sql = "INSERT INTO spacing_between_aggregates(id, aggregate_i, aggregate_j, spacing) VALUES(?,?,?,?)";
     
      try (Connection conn = SQLiteManager.getConnection(url);
          PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
        pstmt.setString(1, id);
        pstmt.setString(2, aggregateI);
        pstmt.setString(3, aggregateJ);
        pstmt.setDouble(4, round(s, 4));
        pstmt.executeUpdate();
            
      } catch (SQLException e) {
          System.out.println(e.getMessage());
      }
  }
  
  
  /**
   * This method check if a table is empty.
   * 
   * @param url The database address.
   * @param table the table id.
   * @return <code>true</code> if there are any overlapping or
   *         <code>false</code> otherwise.
   */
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
   * This method fills in the table that characterizes the test..
   * 
   * @param url The database address.
   * @param type_test Specifies the type of test.
   * @param mortarFeatures Dictionary with the mechanical characteristics of mortar.
   * @param aggregateRockFeatures Dictionary with the mechanical characteristics of the rock used as aggregate.
   * @param aggregatePercentage Fraction of aggregates used in concrete 
   */
  public static void insertEVRExperiment(String url, double length, double EVR_size, double EVR_xcg, double EVR_ycg, String type_test,HashMap<String, Double> morarFeatures, 
      HashMap<String, Double> aggregate_rock_features, double sample_aggregate_percentage, double evr_aggregate_percentage) {

    int i;  
    String sql = "INSERT INTO evr_tests(id, type_test, mortar_features, aggregate_rock_features, grading_curve, "
        + "sample_aggregate_percentage, evr_aggregate_percentage, sample_size, EVR_size, EVR_xcg, EVR_ycg) VALUES(?,?,?,?,?,?,?,?,?,?,?)";
    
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
    featuresTest[4] = getLastValue(url, "grading_curves", "id");
       
    // insert new record    
    try (Connection conn = SQLiteManager.getConnection(url);
        PreparedStatement pst = conn.prepareStatement(sql)) {
      
      i = 1;
      for (String feature : featuresTest) {
        pst.setString(i, feature);
        i += 1;
      }
      
      pst.setDouble(i, sample_aggregate_percentage);
      i += 1;  
      pst.setDouble(i, evr_aggregate_percentage);
      i += 1;
      pst.setDouble(i, length);
      i += 1;
      pst.setDouble(i, EVR_size);
      i += 1;
      pst.setDouble(i, EVR_xcg);
      i += 1;
      pst.setDouble(i, EVR_ycg);
      
      pst.executeUpdate();
        
    }catch (SQLException e) {
      System.out.println(e.getMessage());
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
  public static void insertEVRExperiment(String url, String type_test, double[] morarFeatures, double[] aggregate_rock_features,
      double aggregate_percentage) {
    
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
    featuresTest[4] = getLastValue(url, "grading_curves", "id");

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
    
  /**
   * Fills the aggregate distribution table
   *
   * @param url
   * @param prefix
   * @param particleList
   * @throws SQLException 
   */
  public static void fillGradingCurveOfAggregateTable(String url, String class_cg, double d_max, double d_min) throws SQLException {
    
    int i;
    String id="";
    String sql = "INSERT INTO grading_curves(id, class, d_max, d_min) VALUES(?,?,?,?)";
    
    // Checking if the table is empty and what is the next id
    if (checkIfTableIsEmpty(url, "grading_curves")) {
      i = 1; 
      id = "GC" + String.format("%04d" , i);
    } else {
      id = getLastValue(url, "grading_curves", "id");
      i = Integer.parseInt(id.split("(?<=\\D)(?=\\d)|(?<=\\d)(?=\\D)")[1])+1;
      id = "GC" + String.format("%04d" , i);
    }
      
    try (Connection conn = SQLiteManager.getConnection(url);
        PreparedStatement pstmt = conn.prepareStatement(sql)) {

        pstmt.setString(1, id);
        pstmt.setString(2, class_cg);
        pstmt.setDouble(3, round(d_max, 4));
        pstmt.setDouble(4, round(d_min, 4));
        
        pstmt.executeUpdate();
        
    }catch (SQLException e) {
      System.out.println(e.getMessage());
    }
  }
   
  
  /**
   * Fills the aggregate distribution table
   *
   * @param url
 * @param particleList
 * @param prefix
   * @throws SQLException 
   */
  public static void fillDistributionAggregatesTable(String url, ArrayList<Particle> particleList, String idT) {
    
    String sql = "INSERT INTO "+ idT +"_distribution_aggregates(id, x, y, d, area) VALUES(?,?,?,?,?)";
  
    try (Connection conn = SQLiteManager.getConnection(url);
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
      
          for (int i = 0; i < particleList.size(); i++) {
            
            Particle p = particleList.get(i);
            int id = p.getLabel();
            double d = round(p.getCharacteristicDimension()*2, 4);
            double [] coords = {round(p.getPosition().getX(), 4), round(p.getPosition().getY(), 4)};
            double area = round(Math.pow(d, 2)* Math.PI/4,3);
            pstmt.setInt(1, i+1);
            pstmt.setDouble(2, coords[0]);
            pstmt.setDouble(3, coords[1]);
            pstmt.setDouble(4, d);
            pstmt.setDouble(5, area);
            
            pstmt.executeUpdate();
          }
    } catch (SQLException e) {
        System.out.println(e.getMessage());
    }
  }
  
  public static void fillSpacingDistributionTable(String url, HashMap<String, Double> spacing, String idT) throws SQLException {
    
    String id_gc = getLastValue(url, "grading_curves", "id");
    fillSpacingDistributionTable(url, spacing, id_gc, idT);
    
  }

  public static void fillSpacingDistributionTable(String url, HashMap<String, Double> spacing, String prefix_c, String idT) throws SQLException {
    
    String sql = "INSERT INTO "+ idT +"_spacing_between_aggregates(id, grading_curve, aggregate_i, aggregate_j, spacing) VALUES(?,?,?,?,?)";
    
    try (Connection conn = SQLiteManager.getConnection(url);
        PreparedStatement pst = conn.prepareStatement(sql)) {
      
          int i = 1;
          for (Entry<String, Double> entry : spacing.entrySet()) {
            
            String[] aggregates = entry.getKey().split("(?<=\\D)(?=\\d)|(?<=\\d)(?=\\D)");
            
            String id = prefix_c + "S" + String.format("%03d" , i);  
            String aggregateI;
            String aggregateJ;
            try {  
              aggregateI = prefix_c + "A" + String.format("%04d" , Integer.parseInt(aggregates[0])); 
            } catch (NumberFormatException e) {  
             aggregateI = prefix_c + aggregates[0]; 
            }
            
            try {  
              aggregateJ = prefix_c + "A" + String.format("%04d" , Integer.parseInt(aggregates[2])); 
            } catch (NumberFormatException e) {  
             aggregateJ = prefix_c + aggregates[2]; 
            }
            
            double val = entry.getValue();

            pst.setString(1, id);
            pst.setString(2, prefix_c);
            pst.setString(3, aggregateI);
            pst.setString(4, aggregateJ);
            pst.setDouble(5, round(val, 4));
            
            pst.executeUpdate();
            i+=1;
          }
    } catch (SQLException e) {
        System.out.println(e.getMessage());
    }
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
    String sql = "SELECT id FROM " + table + " WHERE \n";
    
    for (HashMap.Entry<String, Double> entry :features.entrySet()) {
      String key = entry.getKey();
      sql += key + " == ? AND \n";
    }
    sql = sql.substring(0, sql.lastIndexOf(" AND \n")); 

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
   * This method returns the identifier of a material based on its characteristics..
   *
   * @param url The database address.
   * @param table the table identifier.
   * @param features The the features of the material.
   * @return Material identifier.
   */
  public static String getMaterialId(String url, String table, double[] features) {
     
    int i = 1;
    String id;
    String sql = "SELECT id FROM " + table
        + " WHERE fc == ? AND"
        + " ft == ? AND \n"
        + " e0 == ? AND \n"
        + " poison == ? AND \n"
        + " gf == ?; \n";

    // Checks if the material specified has already been registered in the bank
    if (materialTableCheck(url, table, features)) {
      
      try(Connection conn = SQLiteManager.getConnection(url);
          PreparedStatement pst  = conn.prepareStatement(sql)) {
        
        for (double feature : features) {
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
    sql =sql.substring(0, sql.lastIndexOf(" AND \n"));
    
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
   * This method checks whether a material with the listed characteristics exists in the database.
   *
   * @param url The database address.
   * @param table the table id.
   * @param features The the features of the material.
   * @return <code>true</code> if there are any overlapping or
   *         <code>false</code> otherwise.
   */
  public static boolean materialTableCheck(String url, String table, double[] features) {
    
    String sql = "SELECT (count(*) > 0) as found FROM " +  table
        + " WHERE fc = ? AND"
        + " ft = ? AND \n"
        + " e0 = ? AND \n"
        + " poison = ? AND \n"
        + " gf = ? \n";
    
    int cont = 1;
    
    try(Connection conn = SQLiteManager.getConnection(url);
        PreparedStatement pst  = conn.prepareStatement(sql)) {
      
      for (double feature : features) {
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
  
  public static Object getValueFromTable(String dbPath, String tableName, String columnName, int idValue) {
      String url = "jdbc:sqlite:" + dbPath;
      String query = "SELECT " + columnName + " FROM " + tableName + " WHERE id = ?";
      
      try (Connection conn = SQLiteManager.getConnection(url);
           PreparedStatement pstmt = conn.prepareStatement(query)) {

          pstmt.setInt(1, idValue);
          ResultSet rs = pstmt.executeQuery();

          if (rs.next()) {
              return rs.getObject(columnName);
          } else {
              return null; // Nenhum resultado encontrado
          }
      } catch (SQLException e) {
          e.printStackTrace();
          return null;
      }
  }
  
}
