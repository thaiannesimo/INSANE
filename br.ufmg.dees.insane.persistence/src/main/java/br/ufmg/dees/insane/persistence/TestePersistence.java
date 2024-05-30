package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.persistence.sqlentity.*;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.NativeQuery;

import java.util.ArrayList;
import java.util.Random;



public class TestePersistence {

  public static void main(String[] args) {
      
<<<<<<< HEAD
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
=======
  
          String [] dbPath  = {"c://temp//SQLite", "c://temp//H2","c://temp//Derby"};
          String [] driver = {HibernateConfig.SQLITE};
          
          //HibernateUtil.ClearDatabase(dbPath, driver);
          for (int i = 0; i < driver.length; i++) {
            System.out.println("============================================================");
            System.out.println("Testando Banco de Dados: " + driver[i]);
            
            Session session = HibernateUtil.GetSession(dbPath[i], driver[i], getClasses());
            //RunTest(session);
            
            NodeDb node = session.get(NodeDb.class, 1);
            session.close();
            System.out.println("============================================================");
          }
>>>>>>> refs/remotes/origin/PhaseFieldMultiscaleModeling

<<<<<<< HEAD
      transaction.commit();
      session.close();
      
      endTime = System.currentTimeMillis();
      System.out.println("#####################################################");
      System.out.println("Análise de performasse do DB " +  dbPath[i]);
      System.out.println("Tempo de processamento:" +  (endTime - initTime) +"ms");
    }
=======


  }
  
  private static NodeDb[] GetNodes(int nNodes) {
    NodeDb[] nodes = new NodeDb[nNodes];
    Random r = new Random();
    for (int i = 0; i < nNodes; i++) {
      NodeDb no = new NodeDb(i+1);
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
      StepDb step = new StepDb(i);
      step.setLoadFactor(i*0.0001);
      steps[i] = step;
    }
    return steps;
  }
  
  private static NodeResult2DDb[] GetResults(NodeDb[] nodes, StepDb[] steps) {
    NodeResult2DDb[] results = new NodeResult2DDb[steps.length * nodes.length];
    int resultId = 0;
    Random r = new Random();
    for(int i = 0; i < steps.length; i++) {
      StepDb step = steps[i];
      for(int j = 0; j < nodes.length; j++) {
        NodeDb node = nodes[j];
        NodeResult2DDb result = new NodeResult2DDb();
        result.setId(resultId);
        result.setNode(node);
        result.setStep(step);
        result.setDisplacementX(r.nextDouble());
        result.setDisplacementY(r.nextDouble());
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
    NodeResult2DDb[] results = GetResults(nodes, steps);
    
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
  
  public static ArrayList<Class<?>> getClasses(){
    ArrayList<Class<?>> classList = new ArrayList<Class<?>>();
    classList.add(NodeDb.class);
    classList.add(NodeResult2DDb.class);
    classList.add(StepDb.class);
    classList.add(NodeResultPfDb.class);
    return classList;
>>>>>>> refs/remotes/origin/PhaseFieldMultiscaleModeling
  }

}
