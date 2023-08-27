package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.persistence.sqlentity.*;

import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.Random;
public class TestePersistence {

  public static void main(String[] args) {
      
    // Testando a performasse do H2
    String dbPath [] = {"c://temp//Derby", "c://temp//testeH2"};
    String drives [] = {HibernateConfig.DERBY, HibernateConfig.H2};
    Random r = new Random();
    long endTime;
    long initTime;
    HibernateConfig hibConf  = new HibernateConfig();
    for (int i = 0; i < dbPath.length; i++) {
      
      initTime = System.currentTimeMillis();
      Session session = hibConf.getSessionFactory(dbPath[i], drives[i]).openSession();
      Transaction transaction = session.beginTransaction();
      
      for (int j = 0; j < 60000; j++) {
        
        NodeDb  no = new NodeDb();
        no.setId(j+1);
        no.setX(r.nextDouble());
        no.setY(r.nextDouble());
        no.setZ(r.nextDouble());
        session.save(no);
      }

      transaction.commit();
      session.close();
      
      endTime = System.currentTimeMillis();
      System.out.println("#####################################################");
      System.out.println("Análise de performasse do DB " +  dbPath[i]);
      System.out.println("Tempo de processamento:" +  (endTime - initTime) +"ms");
    }
  }

}
