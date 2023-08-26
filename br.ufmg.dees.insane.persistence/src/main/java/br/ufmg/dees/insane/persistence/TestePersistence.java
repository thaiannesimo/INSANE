package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.persistence.sqlentity.*;

import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.Random;
public class TestePersistence {

  public static void main(String[] args) {
      
  
          String dbPath = "c://temp//testeH2_3";
          Random r = new Random();
          long initTime = System.currentTimeMillis();
          
          Session session = HibernateConfig.getSessionFactory(dbPath).openSession();
          Transaction transaction = session.beginTransaction();
  
          for (int i = 0; i < 60000; i++) {
            
            NodeDb  no = new NodeDb();
            no.setId(i+1);
            no.setX(r.nextDouble());
            no.setY(r.nextDouble());
            no.setZ(r.nextDouble());
            session.save(no);
          }

          transaction.commit();
          long endTime = System.currentTimeMillis();
          //Pessoa saulo = session.get(Pessoa.class, 10);
          System.out.println("Concluido em " +  (endTime - initTime) +"ms");
          session.close();
  
  
  

  }

}
