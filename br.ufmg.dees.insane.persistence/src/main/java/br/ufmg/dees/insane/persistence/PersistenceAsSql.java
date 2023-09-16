
package br.ufmg.dees.insane.persistence;
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.persistence.sqlentity.ElementDb;
import br.ufmg.dees.insane.persistence.sqlentity.ElementNodeDb;
import br.ufmg.dees.insane.persistence.sqlentity.NodeDb;
import br.ufmg.dees.insane.persistence.sqlentity.NodeResult2DDb;
import br.ufmg.dees.insane.persistence.sqlentity.NodeResultPfDb;
import br.ufmg.dees.insane.persistence.sqlentity.StepDb;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;

import org.apache.poi.ss.formula.eval.NotImplementedException;
import org.hibernate.Session;
import org.hibernate.Transaction;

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
  }
  
  public void ConfigureDatabaseSession() {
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
    fillElementsFromInputData();
    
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
      NodeDb nodeDb = new NodeDb(Integer.parseInt(node.getLabel()));
      nodeDb.setX(node.getX());
      nodeDb.setY(node.getY());
      nodeDb.setZ(node.getZ());
      this.dbSession.persist(nodeDb);
    }
    transaction.commit();
  }
  
  private void fillElementsFromInputData() {
    ListIterator<Element> elementList = this.getModel().getElementsList().listIterator();
    Transaction transaction = this.dbSession.beginTransaction();
    while (elementList.hasNext()) {
      // This element
      Element element = elementList.next();
      ElementDb elementDb = new ElementDb(Integer.parseInt(element.getLabel()));
      ListIterator<ElementNode> elementNodes = element.getIncidence().listIterator();
      while(elementNodes.hasNext()) {
        ElementNode elementNode = elementNodes.next();
        ElementNodeDb elementNodeDb = new ElementNodeDb();
        elementNodeDb.setNode(new NodeDb(Integer.parseInt(elementNode.getLabel())));
        elementNodeDb.setElement(elementDb);
        elementDb.getNodes().add(elementNodeDb);
    }
    this.dbSession.persist(elementDb);
    transaction.commit();
  }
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
      NodeDb nodeDb = new NodeDb(Integer.parseInt(node.getLabel()));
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
    classList.add(ElementDb.class);
    classList.add(ElementNodeDb.class);
    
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
