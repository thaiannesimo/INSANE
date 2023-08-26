package br.ufmg.dees.insane.ui.rich.solution;
import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Environment;

import java.util.HashMap;
import java.util.Map;

public class HibernateUtil {

  
  private static SessionFactory sessionFactory;

  public static SessionFactory getSessionFactory(String dbPath) {
      if (sessionFactory == null) {
          try {
              StandardServiceRegistryBuilder registryBuilder = 
                    new StandardServiceRegistryBuilder();

              Map<String, String> settings = new HashMap<>();
              settings.put(Environment.DRIVER, "org.h2.Driver");
              settings.put(Environment.URL, "jdbc:h2:" + dbPath);
              settings.put(Environment.USER, "sa");
              settings.put(Environment.PASS, "");
              settings.put(Environment.DIALECT, "org.hibernate.dialect.H2Dialect");
              settings.put(Environment.HBM2DDL_AUTO, "update");
              settings.put(Environment.SHOW_SQL, "true");

              registryBuilder.applySettings(settings);

              StandardServiceRegistry registry = registryBuilder.build();

              MetadataSources sources = new MetadataSources(registry)
                      .addAnnotatedClass(Pessoa.class);

              Metadata metadata = sources.getMetadataBuilder().build();
              sessionFactory = metadata.getSessionFactoryBuilder().build();
          } catch (Exception e) {
              e.printStackTrace();
          }
      }
      return sessionFactory;
  }
}
