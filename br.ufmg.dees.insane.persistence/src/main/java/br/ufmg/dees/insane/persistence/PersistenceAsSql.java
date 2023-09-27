
package br.ufmg.dees.insane.persistence;
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.persistence.sqlentity.ElementDb;
import br.ufmg.dees.insane.persistence.sqlentity.ElementNodeDb;
import br.ufmg.dees.insane.persistence.sqlentity.GaussPointDb;
import br.ufmg.dees.insane.persistence.sqlentity.GaussPointResultPfDb;
import br.ufmg.dees.insane.persistence.sqlentity.NodeDb;
import br.ufmg.dees.insane.persistence.sqlentity.NodeResult2DDb;
import br.ufmg.dees.insane.persistence.sqlentity.NodeResultPfDb;
import br.ufmg.dees.insane.persistence.sqlentity.StepDb;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;

import org.apache.poi.ss.formula.eval.NotImplementedException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import org.hibernate.query.criteria.JpaCriteriaQuery;

import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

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
    this.fillIntegrationPointsResults();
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

    this.fillNodesFromInputData();
    this.fillElementsFromInputData();
    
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
      this.fillElementNodesFromInputData(elementDb, element);
      this.fillElementGaussPointsFromInputData(elementDb, element);
      this.dbSession.persist(elementDb);
    }
    transaction.commit();
  }
   
  private void fillElementNodesFromInputData(ElementDb elementDb, Element element) {
    ListIterator<ElementNode> elementNodes = element.getIncidence().listIterator();
    while(elementNodes.hasNext()) {
      ElementNode elementNode = elementNodes.next();
      ElementNodeDb elementNodeDb = new ElementNodeDb();
      elementNodeDb.setNode(new NodeDb(Integer.parseInt(elementNode.getLabel())));
      elementNodeDb.setElement(elementDb);
      elementDb.getNodes().add(elementNodeDb);
    }
  }
  
  private void fillElementGaussPointsFromInputData(ElementDb elementDb, Element element) {
    ListIterator<Degeneration> degenerations = element.getDegenerations().listIterator();
    while(degenerations.hasNext()) {
      Degeneration dg = degenerations.next();
      IPoint3d cartesian = dg.getRepresentation().getCartesianCoords();
      INaturalCoords nc = dg.getRepresentation().getNaturalcoords();
      GaussPointDb gp = new GaussPointDb();
      gp.setElement(elementDb);
      gp.setLocalId(Integer.parseInt(dg.getLabel().substring(3)));
      gp.setX(cartesian.getX());
      gp.setY(cartesian.getY());
      gp.setZ(cartesian.getZ());
      gp.setCsi1(nc.getCsi1());
      gp.setCsi2(nc.getCsi2());
      gp.setCsi3(nc.getCsi3());
      gp.setCsi4(nc.getCsi4());
      elementDb.getGaussPoints().add(gp);
    }
  }
  
  private void fillStep() {
    StepDb stepDb = new StepDb(this.getStep());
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
      return ((StaticEquilibriumPath)this.getSolution()).getStep().getLoadFactorTotal();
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
  
  public void fillIntegrationPointsResults() {
    ListIterator<Element> elementList = this.getModel().getElementsList().listIterator();
    while(elementList.hasNext()) {
      Element element = elementList.next();
      int elementId = Integer.parseInt(element.getLabel());
      ListIterator<Degeneration> degenerations = element.getDegenerations().listIterator();
      while(degenerations.hasNext()) {
        var init = System.currentTimeMillis();
        Degeneration dg = degenerations.next();
        
        int localId = Integer.parseInt(dg.getLabel().substring(3));
        var cb = this.dbSession.getCriteriaBuilder();
        
        JpaCriteriaQuery<GaussPointDb> cq = cb.createQuery(GaussPointDb.class);
        Root<GaussPointDb> root = cq.from(GaussPointDb.class);
        
        Predicate condition1 = cb.equal(root.get("localId"), localId);
        Predicate condition2 = cb.equal(root.get("element").get("id"), elementId);
        Predicate finalCondition = cb.and(condition1, condition2);
        
        cq.where(finalCondition);
        Query<GaussPointDb> criteria = this.dbSession.createQuery(cq);
        GaussPointDb gp = criteria.uniqueResult();
        var end = System.currentTimeMillis();
        System.out.println("Elm " + elementId + " - Dg " + localId + " - Time: " + (end - init) + " ms");
        IVector stressVector = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.DIVAR);
        IVector strainVector = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.IVAR);
        GaussPointResultPfDb result = new GaussPointResultPfDb();
        result.setStep(new StepDb(this.getStep()));
        result.setGaussPoint(gp);
        result.setStress_xx(stressVector.getElement(0));
        result.setStress_yy(stressVector.getElement(1));
        result.setStress_xy(stressVector.getElement(2));
        result.setStrain_xx(strainVector.getElement(0));
        result.setStrain_yy(strainVector.getElement(1));
        result.setStrain_xy(strainVector.getElement(2));
        this.dbSession.persist(result);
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
    classList.add(GaussPointDb.class);
    classList.add(GaussPointResultPfDb.class);
    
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
