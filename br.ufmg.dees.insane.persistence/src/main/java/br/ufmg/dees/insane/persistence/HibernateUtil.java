package br.ufmg.dees.insane.persistence;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.NativeQuery;

/**
 * Has utilities methods to work with H2 database with Hibernate.
 * @author Saulo Silvestre, Hugo Mouro Leão
 * @since August, 26th, 2023
 *
 */
public class HibernateUtil {
  
  private String databasePath; 
  
  public HibernateUtil(String databasePath) {
    this.databasePath = databasePath;
  }
  
  /**
   * Clear the database.
   * @param dbPath Path of database.
   */
  public static void ClearDatabase(String dbPath, String driver) {
        
    Session session = GetSession(dbPath, driver);
    Transaction t = session.beginTransaction();
    String sql = "DROP ALL OBJECTS";
    NativeQuery<?> query = session.createNativeQuery(sql);
    query.executeUpdate();
    t.commit();
    session.close();
  };
  
  /**;
   * Close all the connections of the database.
   * @param dbPath Path of database.
   */
  public static Session GetSession(String dbPath, String driver) {
    return new HibernateConfig(dbPath, driver).getSessionFactory().openSession();
  }

  /**
   * Path of the current database.
   * @return Current database path.
   */
  public String getDatabasePath() {
    return databasePath;
  }
  
}
