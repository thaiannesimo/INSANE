package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.persistence.sqlentity.*;

import java.util.HashMap;
import java.util.Map;

import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Environment;

/**
 * Configures Hibernate for either H2 or Derby database.
 *
 * <p>This class provides a utility method to obtain a SessionFactory based on the provided database
 * path and driver.
 * 
 * @author Castro, Saulo; Leão, hugo
 * @since 26.08.2023
 * @version 1.0
 */
public class HibernateConfig {
  
  //SessionFactory instance.
  private SessionFactory sessionFactory;

  public static final String H2 = "H2";
  public static final String DERBY = "Derby";
  public static final String SQLITE = "SQLlite";
  public static final String Firebird = "Firebird";
  private String drive;
  private String dbPath;
  
  /**
   * Retrieves the SessionFactory for a given database path and driver.
   *
   * @param dbPath the database path to connect to or create.
   * @param driver the driver to use, either "H2" or "Derby".
   * @return the SessionFactory.
   * @throws IllegalArgumentException if an unsupported driver is provided.
   */
  public HibernateConfig(String dbPath, String drive) {
    this.drive = drive;
    this.dbPath = dbPath;
  }
  
  public SessionFactory getSessionFactory() {
    
      if (sessionFactory == null) {
          try {
              StandardServiceRegistryBuilder registryBuilder = new StandardServiceRegistryBuilder();
              
              Map<String, Object> settings = new HashMap<>();
              
              // Configure settings based on the driver.
              switch(this.drive) {
                
                case "H2":
                  settings.put(Environment.DRIVER, "org.h2.Driver");
                  settings.put(Environment.URL, "jdbc:h2:" + this.dbPath + ";DB_CLOSE_DELAY=-1");
                  settings.put(Environment.DIALECT, "org.hibernate.dialect.H2Dialect");
                  break;
                  
                case "Derby":
                  settings.put(Environment.DRIVER, "org.apache.derby.jdbc.EmbeddedDriver");
                  settings.put(Environment.URL, "jdbc:derby:" + this.dbPath + ";create=true");
                  settings.put(Environment.DIALECT, "org.hibernate.dialect.DerbyDialect");
                  break;
                  
                case "SQLlite":
                  settings.put(Environment.DRIVER, "org.sqlite.JDBC");
                  settings.put(Environment.URL, "jdbc:sqlite:" + this.dbPath);
                  settings.put(Environment.DIALECT, "org.hibernate.community.dialect.SQLiteDialect");
                  break;
                  
                case "Firebird":
                  settings.put(Environment.DRIVER, "org.firebirdsql.jdbc.FBDriver");
                  settings.put(Environment.URL, "jdbc:firebirdsql:" + this.dbPath);
                  settings.put(Environment.DIALECT, "org.hibernate.community.dialect.FirebirdDialect");
                  
                  break;     
                  
                default:
                  throw new IllegalArgumentException("Unsupported driver");
              }
              
              // Common settings.
              settings.put(Environment.LOG_JDBC_WARNINGS, "false");
              settings.put(Environment.HBM2DDL_AUTO, "update");
              settings.put(Environment.SHOW_SQL, "false");
              settings.put(Environment.GENERATE_STATISTICS,"false");
              
              registryBuilder.applySettings(settings);

              StandardServiceRegistry registry = registryBuilder.build();
              
              // Adicionar as classe de anotação
              MetadataSources sources = new MetadataSources(registry);
              sources.addAnnotatedClass(NodeDb.class);
              sources.addAnnotatedClass(NodeResult2DDb.class);
              sources.addAnnotatedClass(StepDb.class);

              Metadata metadata = sources.getMetadataBuilder().build();
              sessionFactory = metadata.getSessionFactoryBuilder().build();
              
          } catch (Exception e) {
              e.printStackTrace();
              throw new RuntimeException("Failed to establish a session factory", e);
          }
      }
      return sessionFactory;
  }
  
  public String getDrive() {
    return drive;
  }

  public void setDrive(String drive) {
    this.drive = drive;
  }

}
