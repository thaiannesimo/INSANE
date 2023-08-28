package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.persistence.sqlentity.*;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.NativeQuery;

import java.util.ArrayList;
import java.util.Random;



public class TestePersistence {

  public static void main(String[] args) {
      
  
          String [] dbPath  = {"c://temp//SQLite", "c://temp//H2","c://temp//Derby"};
          String [] driver = {HibernateConfig.SQLITE, HibernateConfig.H2,HibernateConfig.DERBY};
          
          //HibernateUtil.ClearDatabase(dbPath, driver);
          for (int i = 0; i < driver.length; i++) {
            System.out.println("============================================================");
            System.out.println("Testando Banco de Dados: " + driver[i]);
            
            Session session = HibernateUtil.GetSession(dbPath[i], driver[i]);
            RunTest(session);
            
            //Pessoa saulo = session.get(Pessoa.class, 10);
            session.close();
            System.out.println("============================================================");
          }



  }
  
  private static NodeDb[] GetNodes(int nNodes) {
    NodeDb[] nodes = new NodeDb[nNodes];
    Random r = new Random();
    for (int i = 0; i < nNodes; i++) {
      NodeDb no = new NodeDb();
      no.setId(i+1);
      no.setX(r.nextDouble());
      no.setY(r.nextDouble());
      no.setZ(r.nextDouble());
      nodes[i] = no;
    }
    return nodes;
  }
  
  private static StepDb[] GetSteps(int nSteps) {
    StepDb[] steps = new StepDb[nSteps];
    for(int i = 0; i < nSteps; i++) {
      StepDb step = new StepDb();
      step.setId(i);
      step.setLoadFactor(i*0.0001);
      steps[i] = step;
    }
    return steps;
  }
  
  private static NodeResultDb[] GetResults(NodeDb[] nodes, StepDb[] steps) {
    NodeResultDb[] results = new NodeResultDb[steps.length * nodes.length];
    int resultId = 0;
    Random r = new Random();
    for(int i = 0; i < steps.length; i++) {
      StepDb step = steps[i];
      for(int j = 0; j < nodes.length; j++) {
        NodeDb node = nodes[j];
        NodeResultDb result = new NodeResultDb();
        result.setId(resultId);
        result.setNode(node);
        result.setStep(step);
        result.setDisplacementX(r.nextDouble());
        result.setDisplacementY(r.nextDouble());
        result.setDisplacementZ(r.nextDouble());
        results[resultId] = result;
        resultId++;
      }
    }
    return results;
  }
  
  
  private static void RunTest(Session session) {
    int nSteps = 270;
    int nNodes = 11629;
    
    NodeDb[] nodes = GetNodes(nNodes);
    StepDb[] steps = GetSteps(nSteps);
    NodeResultDb[] results = GetResults(nodes, steps);
    
    System.out.println("==SALVANDO BANCO DE DADOS==");
    long startTime = System.currentTimeMillis();
    
    Transaction t = session.beginTransaction();
    // Filling steps
    for(int i = 0; i < steps.length; i++) {
      session.save(steps[i]);
    }
    
    // Filling nodes    
    for (int i = 0; i < nodes.length; i++) {
      session.save(nodes[i]);
    }
    
    //Filling results
    for(int i = 0; i < results.length; i++) {
      session.save(results[i]);
    }
    t.commit();
    
    long endTime = System.currentTimeMillis();
    System.out.println("==BANCO DE DADOS SALVO==");
    System.out.println("Tempo da operação " + (endTime - startTime) + " ms");
  }

}
