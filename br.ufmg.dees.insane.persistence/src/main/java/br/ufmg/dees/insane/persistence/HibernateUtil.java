package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.persistence.sqlentity.DatabaseInfoDb;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.hibernate.FlushMode;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.annotations.FlushModeType;
import org.hibernate.query.Query;
import org.hibernate.query.criteria.HibernateCriteriaBuilder;
import org.hibernate.query.criteria.JpaCriteriaQuery;

/**
 * Has utilities methods to work with H2 database with Hibernate.
 * 
 * @author Saulo Silvestre, Hugo Mouro Leão
 * @since August, 26th, 2023
 */
public class HibernateUtil {

  private String databasePath;

  /**
   * Clear the database.
   * 
   * @param dbPath Path of database.
   */
  public static void ClearDatabase(String dbPath) {
    File db = new File(dbPath);
    try {
      Files.deleteIfExists(db.toPath());
    } catch (IOException e) {
      System.out.println("It was not possible to clear database. Please verify if it has an oppened connection...");
      System.exit(0);
    }
  };

  /**
   * Close all the connections of the database.
   * 
   * @param dbPath Path of database.
   */
  public static Session GetSession(String dbPath, String driver, ArrayList<Class<?>> entityClasses) {
    Session session = new HibernateConfig(dbPath, driver, entityClasses).getSessionFactory().openSession();
    // session.setHibernateFlushMode(FlushMode.MANUAL);
    return session;
  }

  /**
   * Sets the information of the database.
   * 
   * @param entityClasses Entity classes of the database.
   */
  public static void SetDatabaseInfo(Session session, ArrayList<Class<?>> entityClasses) {
    ArrayList<String> entities = new ArrayList<String>();
    for (Class<?> item : entityClasses) {
      entities.add(item.getTypeName());
    }
    DatabaseInfoDb info = new DatabaseInfoDb();
    info.setDbEntities(String.join(",", entities));
    Transaction t = session.beginTransaction();
    session.persist(info);
    t.commit();
  }

  /**
   * Return all items from database.
   * 
   * @param <T> Class type of the database.
   * @param session Database session.
   * @param classDb Class of the database.
   * @return List with all database items.
   */
  public static <T> List<T> GetAllItems(Session session, Class<T> classDb) {
    if (session == null || !session.isOpen()) {
      throw new IllegalArgumentException("Sessão inválida ou fechada");
    }

    HibernateCriteriaBuilder cb = session.getCriteriaBuilder();
    JpaCriteriaQuery<T> cq = cb.createQuery(classDb);
    cq.from(classDb);

    Query<T> query = session.createQuery(cq);
    List<T> items = query.getResultList();

    return items != null ? items : Collections.emptyList();
  }

  /**
   * Path of the current database.
   * 
   * @return Current database path.
   */
  public String getDatabasePath() {
    return databasePath;
  }

}
