
package br.ufmg.dees.insane.persistence;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;
import java.util.StringTokenizer;
import javax.xml.namespace.QName;
import org.apache.axiom.om.OMElement;
import org.apache.poi.ss.formula.eval.NotImplementedException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

import net.bytebuddy.asm.Advice.This;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneStrainPhaseFieldStaggeredSolver;
import br.ufmg.dees.insane.analysismodel.PlaneStressPhaseFieldStaggeredSolver;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.persistence.datamodelpersistence.VtkWriter;
import br.ufmg.dees.insane.persistence.sqlentity.NodeDb;
import br.ufmg.dees.insane.persistence.sqlentity.NodeResult2DDb;
import br.ufmg.dees.insane.persistence.sqlentity.NodeResultPfDb;
import br.ufmg.dees.insane.persistence.sqlentity.StepDb;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

public class PersistenceAsSql extends Observable implements Persistence, Observer, Serializable {
  
  private Model model;
  
  private Solution solution;
  
  private String path;
  
  private String name;
  
  private Session dbSession;
  
  private static final String driver = HibernateConfig.SQLITE;
  
  public PersistenceAsSql(String path, String name) {
    this.path = path;
    this.name = name;
    HibernateUtil.ClearDatabase(getDbPath());
    this.dbSession = HibernateUtil.GetSession(this.getDbPath(), driver, getClasses());
  }
  
  @Override
  public void update(Observable o, Object arg) {

    this.fillFileFromModelOutputData();
    
    this.setChanged();
    this.notifyObservers();
  }
  
  @Override
  public void fillFileFromModelOutputData() {
    Transaction transaction = this.dbSession.beginTransaction();
    this.fillStep();
    this.fillNodesResults();
    transaction.commit();
  }
  
  @Override
  public void fillInsaneFromFile(String file) throws Exception {
    throw new NotImplementedException("Método não implementado");
  }
  
  public void fillDatabaseByModelInputData() {
    System.out.println("----------------------------------------------------");
    System.out.println("Saving input in database from the discrete model");
    System.out.println("----------------------------------------------------");
    final long startTimeTot = System.currentTimeMillis();

    fillNodesFromInputData();
    
    final long endTimeTot = System.currentTimeMillis();
    System.out.println("OPERATION SUCCEEDED");
    System.out.println("Total time:");
    System.out.println(endTimeTot - startTimeTot + " ms");
    System.out.println("----------------------------------------------------");
  }
  
  private void fillNodesFromInputData() {
    ListIterator<Node> nodesList = this.getModel().getNodesList().listIterator();
    Transaction transaction = this.dbSession.beginTransaction();
    while (nodesList.hasNext()) {
      // This node
      Node node = nodesList.next();
      NodeDb nodeDb = new NodeDb();
      nodeDb.setId(Integer.parseInt(node.getLabel()));
      nodeDb.setX(node.getX());
      nodeDb.setY(node.getY());
      nodeDb.setZ(node.getZ());
      this.dbSession.persist(nodeDb);
    }
    transaction.commit();
  }
  
  private void fillStep() {
    StepDb stepDb = new StepDb();
    stepDb.setId(this.getStep());
    stepDb.setLoadFactor(this.getLoadFactor());
    this.dbSession.persist(stepDb);
  }
  
  private int getStep() {
    if (this.getSolution() instanceof StaticEquilibriumPath) {
      return ((StaticEquilibriumPath)this.getSolution()).getStep().getLabel();
    }
    return 0;
  }
  
  private double getLoadFactor() {
    if (this.getSolution() instanceof StaticEquilibriumPath) {
      return ((StaticEquilibriumPath)this.getSolution()).getStep().getLabel();
    }
    return 1;
  }
  
  private void fillNodesResults() {
    ListIterator<Node> nodesList = this.getModel().getNodesList().listIterator();
    
    while (nodesList.hasNext()) {
      Node node = nodesList.next();
      
      NodeResult2DDb result = new NodeResult2DDb();
      NodeDb nodeDb = this.dbSession.get(NodeDb.class, Integer.parseInt(node.getLabel()));
      result.setNode(nodeDb);
      StepDb stepDb = this.dbSession.get(StepDb.class, getStep());
      result.setStep(stepDb);
      
      ArrayList<Double> stateVariables = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue();
      
      result.setDisplacementX(stateVariables.get(0));
      result.setDisplacementY(stateVariables.get(1));
      this.dbSession.persist(result);
      
      //Phase Field
      if ((this.model.getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel)) {
        double phi = node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);
        NodeResultPfDb pfResult = new NodeResultPfDb();
        pfResult.setNode(nodeDb);
        pfResult.setStep(stepDb);
        pfResult.setPhi(phi);
        this.dbSession.persist(pfResult);
      } 
    }
  }
  
  public ArrayList<Class<?>> getClasses() {
    ArrayList<Class<?>> classList = new ArrayList<Class<?>>();
    classList.add(NodeDb.class);
    classList.add(NodeResult2DDb.class);
    classList.add(StepDb.class);
    
    if(this.getModel().getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
      classList.add(NodeResultPfDb.class);
    }
    return classList;
  }
  
  private String getDbPath() {
    return this.path + "//" + this.name;
  }
  
  public Model getModel() {
    return model;
  }

  public void setModel(Model model) {
    this.model = model;
  }

  public Solution getSolution() {
    return solution;
  }

  public void setSolution(Solution solution) {
    this.solution = solution;
  }

  public String getPath() {
    return path;
  }

  public String getName() {
    return name;
  }

  public Session getDbSession() {
    return dbSession;
  }

}
