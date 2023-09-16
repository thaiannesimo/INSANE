package br.ufmg.dees.insane.persistence;
import br.ufmg.dees.insane.persistence.sqlentity.*;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.Random;

public class TestePerformance {

  
  public static void main(String[] args) {
    
    // Testando a performasse do H2
    String dbPath [] = {"c://temp//Derby", "c://temp//testeH2"};
    String drivers [] = {HibernateConfig.DERBY, HibernateConfig.H2};
    Random r = new Random();
    long endTime;
    long initTime;
    
    for (int i = 0; i < dbPath.length; i++) {
           
      Session session = HibernateUtil.GetSession(dbPath[i], drivers[i], getClasses());
      Transaction transaction = session.beginTransaction();
      
      for (int j = 0; j < 60000; j++) {
        
        NodeDb  no = new NodeDb();
        no.setId(j+1);
        no.setX(r.nextDouble());
        no.setY(r.nextDouble());
        no.setZ(r.nextDouble());
        session.save(no);
      }
      
      initTime = System.currentTimeMillis();
      transaction.commit();
      session.close();
      
      endTime = System.currentTimeMillis();
      System.out.println("#####################################################");
      System.out.println("Análise de performasse do DB " +  dbPath[i]);
      System.out.println("Tempo de processamento:" +  (endTime - initTime) +"ms");
    }
    System.out.println("#####################################################");
  }
  
  public static ArrayList<Class<?>> getClasses(){
    ArrayList<Class<?>> classList = new ArrayList<Class<?>>();
    classList.add(NodeDb.class);
    classList.add(NodeResult2DDb.class);
    classList.add(StepDb.class);
    classList.add(NodeResultPfDb.class);
    return classList;
  }
}
