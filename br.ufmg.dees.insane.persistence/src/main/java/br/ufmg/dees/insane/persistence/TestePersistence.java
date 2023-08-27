package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.persistence.sqlentity.*;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.NativeQuery;
import java.util.Random;



public class TestePersistence {

  public static void main(String[] args) {
      
  
          String dbPath = "c://temp//testeH2_3";
          String driver = HibernateConfig.H2;
          
          long initTime = System.currentTimeMillis();
          HibernateUtil.ClearDatabase(dbPath, driver);
          Session session = HibernateUtil.GetSession(dbPath, driver);
          Transaction transaction = session.beginTransaction();
  
          RunTest(session);

          transaction.commit();
          long endTime = System.currentTimeMillis();
          //Pessoa saulo = session.get(Pessoa.class, 10);
          System.out.println("Concluido em " +  (endTime - initTime) +"ms");
          session.close();


  }
  
  private static void RunTest(Session session) {
    Random r = new Random();
    
    int nSteps = 1000;
    int nNodes = 60000;
    
    // Filling steps
    for(int i = 0; i < nSteps; i++) {
      StepDb step = new StepDb();
      step.setId(i);
      step.setLoadFactor(i*0.0001);
      session.save(step);
    }
    
    // Filling nodes    
    for (int i = 0; i < nNodes; i++) {
      NodeDb  no = new NodeDb();
      no.setId(i+1);
      no.setX(r.nextDouble());
      no.setY(r.nextDouble());
      no.setZ(r.nextDouble());
      session.save(no);
    }
    
    //Filling results
    int resultId = 0;
    for(int i = 0; i < nSteps; i++) {
      StepDb step = session.get(StepDb.class, i);
      for(int j = 0; i < nNodes; i++) {
        NodeDb node = session.get(NodeDb.class, j+1);
        NodeResultDb result = new NodeResultDb();
        result.setId(resultId);
        result.setNode(node);
        result.setStep(step);
        result.setDisplacementX(r.nextDouble());
        result.setDisplacementY(r.nextDouble());
        result.setDisplacementZ(r.nextDouble());
        session.save(result);
        resultId++;
      }
    }
  }

}
