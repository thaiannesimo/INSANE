package br.ufmg.dees.insane.ui.rich.solution;

import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.service.ServiceRegistry;

import java.util.Properties;

public class HibernateConfig {
  
  private static final SessionFactory sessionFactory;

  static {
      try {
          Properties settings = new Properties();
          settings.put("hibernate.connection.driver_class", "org.h2.Driver");
          settings.put("hibernate.connection.username", "sa");
          settings.put("hibernate.connection.password", "");
          settings.put("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
          settings.put("hibernate.show_sql", "true");
          settings.put("hibernate.hbm2ddl.auto", "update");

          ServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder()
                  .applySettings(settings).build();
          MetadataSources sources = new MetadataSources(serviceRegistry)
                  .addAnnotatedClass(Pessoa.class);
          Metadata metadata = sources.getMetadataBuilder().build();
          sessionFactory = metadata.getSessionFactoryBuilder().build();
      } catch (Exception e) {
          throw new ExceptionInInitializerError("Falha na inicialização do SessionFactory");
      }
  }

  public static SessionFactory getSessionFactory(String url) {
      sessionFactory.getProperties().put("hibernate.connection.url", url);
      return sessionFactory;
  }
  

}
