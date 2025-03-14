
package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.persistence.sqlentity.DatabaseInfoDb;
import br.ufmg.dees.insane.persistence.sqlentity.ElementDb;
import br.ufmg.dees.insane.persistence.sqlentity.ElementNodeDb;
import br.ufmg.dees.insane.persistence.sqlentity.ExtrapolatedNodeResult2DDb;
import br.ufmg.dees.insane.persistence.sqlentity.GaussPointDb;
import br.ufmg.dees.insane.persistence.sqlentity.GaussPointResult2DDb;
import br.ufmg.dees.insane.persistence.sqlentity.NodeDb;
import br.ufmg.dees.insane.persistence.sqlentity.NodeResult2DDb;
import br.ufmg.dees.insane.persistence.sqlentity.NodeResultPfDb;
import br.ufmg.dees.insane.persistence.sqlentity.StepDb;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.leastsquareanalysis.ValuesExtrapolator;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;

import org.apache.poi.ss.formula.eval.NotImplementedException;
import org.hibernate.Session;
import org.hibernate.Transaction;

import tech.tablesaw.api.DoubleColumn;
import tech.tablesaw.api.Row;
import tech.tablesaw.api.StringColumn;
import tech.tablesaw.api.Table;

/**
 * Persistência SQL
 * 
 * @author Hugo Mouro Leão
 * @since November, 16th, 2023
 */
public class PersistenceAsSql extends Observable implements Persistence, Observer, Serializable {

  private Model model;

  private Solution solution;

  private String path;

  private String name;

  private Session dbSession;

  private static final String driver = HibernateConfig.SQLITE;
  
  private static final int batchSize = 50;

  public PersistenceAsSql(String path, String name) {
    this.path = path;
    this.name = name + ".db";
    HibernateUtil.ClearDatabase(getDbPath());
  }

  public void ConfigureDatabaseSession() {
    this.dbSession = HibernateUtil.GetSession(this.getDbPath(), driver, getClasses());
    HibernateUtil.SetDatabaseInfo(dbSession, getClasses());
  }

  @Override
  public void update(Observable o, Object arg) {

    if (this.getStep() == 0) {
      this.fillDatabaseByModelInputData();
    }

    this.fillFileFromModelOutputData();

    this.setChanged();
    this.notifyObservers();
  }

  @Override
  public void fillFileFromModelOutputData() {
    Transaction transaction = this.dbSession.beginTransaction();
    try
    {
      this.fillStep();
      this.fillNodesResults();
      this.fillIntegrationPointsResults();
      this.fillExtrapolatedResuts();
      transaction.commit();      
    }
    catch (Exception e) {
      transaction.rollback();
      throw e;
    }
    finally {
      this.dbSession.clear();
    }
  }

  @Override
  public void fillInsaneFromFile(String file) throws Exception {
    throw new NotImplementedException("Método não implementado");
  }

  /**
   * Fill database from input data.
   */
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
    Transaction transaction = null;

    try {
      if (!this.dbSession.isOpen()) {
        throw new IllegalStateException("A sessão Hibernate está fechada!");
      }

      transaction = this.dbSession.beginTransaction();

      ListIterator<Node> nodesList = this.getModel().getNodesList().listIterator();
      int count = 0;

      while (nodesList.hasNext()) {
        Node node = nodesList.next();
        NodeDb nodeDb = new NodeDb(Integer.parseInt(node.getLabel()));
        nodeDb.setX(node.getX());
        nodeDb.setY(node.getY());
        nodeDb.setZ(node.getZ());

        this.dbSession.persist(nodeDb);

        if (++count % batchSize == 0) {
          this.dbSession.flush();
          this.dbSession.clear();
        }
      }

      transaction.commit();
    } catch (Exception e) {
      if (transaction != null) {
        transaction.rollback();
      }
      throw e;
    } finally {
      this.dbSession.clear();
    }
  }

  private void fillElementsFromInputData() {
    Transaction transaction = null;

    try {
      if (!this.dbSession.isOpen()) {
        throw new IllegalStateException("A sessão Hibernate está fechada!");
      }

      transaction = this.dbSession.beginTransaction();

      ListIterator<Element> elementList = this.getModel().getElementsList().listIterator();
      int count = 0;

      while (elementList.hasNext()) {
        Element element = elementList.next();
        ElementDb elementDb = new ElementDb(element.getLabel());
        this.fillElementNodesFromInputData(elementDb, element);
        this.fillElementGaussPointsFromInputData(elementDb, element);
        this.dbSession.persist(elementDb);

        if (++count % batchSize == 0) {
          this.dbSession.flush();
          this.dbSession.clear();
        }
      }

      transaction.commit();
    } catch (Exception e) {
      if (transaction != null) {
        transaction.rollback();
      }
      throw e;
    } finally {
      this.dbSession.clear();
    }
  }

  private void fillElementNodesFromInputData(ElementDb elementDb, Element element) {
    ListIterator<ElementNode> elementNodes = element.getIncidence().listIterator();
    while (elementNodes.hasNext()) {
      ElementNode elementNode = elementNodes.next();
      ElementNodeDb elementNodeDb = new ElementNodeDb();
      elementNodeDb.setNode(new NodeDb(Integer.parseInt(elementNode.getLabel())));
      elementNodeDb.setElement(elementDb);
      elementDb.getNodes().add(elementNodeDb);
    }
  }

  private void fillElementGaussPointsFromInputData(ElementDb elementDb, Element element) {
    ListIterator<Degeneration> degenerations = element.getDegenerations().listIterator();
    while (degenerations.hasNext()) {
      Degeneration dg = degenerations.next();
      IPoint3d cartesian = dg.getRepresentation().getCartesianCoords();
      INaturalCoords nc = dg.getRepresentation().getNaturalcoords();
      GaussPointDb gp = new GaussPointDb(dg.getLabel());
      gp.setElement(elementDb);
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
    stepDb.setDateTime(new Date(System.currentTimeMillis()));
    this.dbSession.persist(stepDb);
    this.dbSession.flush();
    this.dbSession.clear();
  }

  private int getStep() {
    if (this.getSolution() instanceof StaticEquilibriumPath) {
      return ((StaticEquilibriumPath) this.getSolution()).getStep().getLabel();
    }
    return 0;
  }

  private double getLoadFactor() {
    if (this.getSolution() instanceof StaticEquilibriumPath) {
      return ((StaticEquilibriumPath) this.getSolution()).getStep().getLoadFactorTotal();
    }
    return 1;
  }

  /**
   * Fill nodes results
   */
  private void fillNodesResults() {
    ListIterator<Node> nodesList = this.getModel().getNodesList().listIterator();
    StepDb stepDb = this.dbSession.get(StepDb.class, getStep());
    int count = 0;

    while (nodesList.hasNext()) {
        Node node = nodesList.next();

        NodeDb nodeDb = this.dbSession.get(NodeDb.class, Integer.parseInt(node.getLabel()));
        if (nodeDb == null) {
            nodeDb = new NodeDb(Integer.parseInt(node.getLabel()));
            this.dbSession.persist(nodeDb);
        }

        NodeResult2DDb result = new NodeResult2DDb();
        result.setNode(nodeDb);
        result.setStep(stepDb);

        List<Double> stateVariables = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue();
        result.setDisplacementX(stateVariables.get(0));
        result.setDisplacementY(stateVariables.get(1));

        this.dbSession.persist(result);

        if (this.model.getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
            double phi = node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);
            NodeResultPfDb pfResult = new NodeResultPfDb();
            pfResult.setNode(nodeDb);
            pfResult.setStep(stepDb);
            pfResult.setPhi(phi);
            this.dbSession.persist(pfResult);
        }

        // Batch insert optimization
        if (++count % batchSize == 0) {
            this.dbSession.flush();
            this.dbSession.clear();
        }
    }

    this.dbSession.flush();
    this.dbSession.clear();
  }

  /**
   * Fills the integration point results
   */
  private void fillIntegrationPointsResults() {
    ListIterator<Element> elementList = this.getModel().getElementsList().listIterator();
    StepDb stepDb = this.dbSession.get(StepDb.class, this.getStep());
    int count = 0;

    while (elementList.hasNext()) {
        Element element = elementList.next();
        ListIterator<Degeneration> degenerations = element.getDegenerations().listIterator();

        while (degenerations.hasNext()) {
            Degeneration dg = degenerations.next();

            GaussPointDb gp = new GaussPointDb(dg.getLabel());

            IVector stressVector = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.DIVAR);
            IVector strainVector = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.IVAR);

            GaussPointResult2DDb result = new GaussPointResult2DDb();
            result.setStep(stepDb); 
            result.setGaussPoint(gp);

            result.setStress_xx(stressVector.getElement(0));
            result.setStress_yy(stressVector.getElement(1));
            result.setStress_xy(stressVector.getElement(2));
            result.setStrain_xx(strainVector.getElement(0));
            result.setStrain_yy(strainVector.getElement(1));
            result.setStrain_xy(strainVector.getElement(2));

            this.dbSession.persist(result);

            if (++count % batchSize == 0) {
                this.dbSession.flush();
                this.dbSession.clear();
            }
        }
    }

    this.dbSession.flush();
    this.dbSession.clear();
  }

  /**
   * Fills extrapolated results in database
   */
  private void fillExtrapolatedResuts() {
    ValuesExtrapolator ve = new ValuesExtrapolator(3);
    Table elmNodes = getElementNodesTable();
    Table integrationPoints = getIntegrationPointsTable();
    
    StepDb stepDb = this.dbSession.get(StepDb.class, getStep());
    int count = 0;

    for (Node node : model.getNodesList()) {
        int nodeId = Integer.parseInt(node.getLabel());
        NodeDb nodeDb = new NodeDb(nodeId);

        IMatrix values = calculateExtrapolatedResults(node, elmNodes, integrationPoints, ve);

        ExtrapolatedNodeResult2DDb result = new ExtrapolatedNodeResult2DDb();
        result.setStep(stepDb);
        result.setNode(nodeDb);

        result.setStrain_xx(values.getElement(0, 0));
        result.setStrain_yy(values.getElement(1, 0));
        result.setStrain_xy(values.getElement(2, 0));
        result.setStress_xx(values.getElement(0, 1));
        result.setStress_yy(values.getElement(1, 1));
        result.setStress_xy(values.getElement(2, 1));

        this.dbSession.persist(result);

        if (++count % batchSize == 0) {
            this.dbSession.flush();
            this.dbSession.clear();
        }
    }

    this.dbSession.flush();
    this.dbSession.clear();
  }

  /**
   * Calculates the extrapolated results.
   * 
   * @param node Interest node.
   * @param elmNodes Relation between nodes and elements.
   * @param integrationPoints Integration points list.
   * @param ve Values extrapolator.
   * @return IMatrix with extrapolated results.
   */
  @SuppressWarnings("unchecked")
  private IMatrix calculateExtrapolatedResults(Node node, Table elmNodes, Table integrationPoints, ValuesExtrapolator ve) {
    AnalysisModel am = model.getGlobalAnalysisModel();
    String[] intVarLabels = am.getInternalVariablesLabels();
    String[] dualIntVarLabels = am.getDualInternalVariablesLabels();

    // Getting a stream of elements with current node
    List<String> elementIds = (List<String>) elmNodes.where(t -> t.stringColumn("node_id").isEqualTo(node.getLabel())).column("element_id").asList();

    // Getting gauss points results
    Table values = integrationPoints.where(t -> t.stringColumn("element_id").isIn(elementIds));

    // Defining interest point
    IPoint3d ip = new IPoint3d(node.getX(), node.getY(), node.getZ());

    // Defining interpolation points and values
    IPoint3d[] points = new IPoint3d[values.rowCount()];
    IMatrix[] pointValues = new IMatrix[values.rowCount()];
    for (int i = 0; i < values.rowCount(); i++) {
      Row row = values.row(i);
      IPoint3d point3d = new IPoint3d(row.getDouble("x"), row.getDouble("y"), row.getDouble("z"));
      points[i] = point3d;

      IMatrix matrix = new IMatrix(intVarLabels.length, 2);
      // Saving variable values
      for (int j = 0; j < intVarLabels.length; j++) {
        matrix.setElement(j, 0, row.getDouble(intVarLabels[j]));
        matrix.setElement(j, 1, row.getDouble(dualIntVarLabels[j]));
      }
      pointValues[i] = matrix;
    }

    IMatrix interpolatedValues = ve.recoverExtrapolatedValue(ip, points, pointValues);

    return interpolatedValues;
  }

  private Table getElementNodesTable() {
    ArrayList<String> elementIds = new ArrayList<String>();
    ArrayList<String> nodeIds = new ArrayList<String>();

    ListIterator<Element> elementList = this.getModel().getElementsList().listIterator();
    while (elementList.hasNext()) {
      Element element = elementList.next();
      ListIterator<ElementNode> nodes = element.getIncidence().listIterator();
      while (nodes.hasNext()) {
        Node node = nodes.next();
        elementIds.add(element.getLabel());
        nodeIds.add(node.getLabel());
      }
    }

    Table table = Table.create("ElementNodes").addColumns(StringColumn.create("element_id", elementIds), StringColumn.create("node_id", nodeIds));
    return table;
  }

  private Table getIntegrationPointsTable() {
    AnalysisModel am = model.getGlobalAnalysisModel();

    // Initializing variables
    ArrayList<String> gpIds = new ArrayList<String>();
    ArrayList<Double> x = new ArrayList<Double>();
    ArrayList<Double> y = new ArrayList<Double>();
    ArrayList<Double> z = new ArrayList<Double>();
    ArrayList<String> elementIds = new ArrayList<String>();

    // Initializing variables for internal variables values
    String[] intVarLabels = am.getInternalVariablesLabels();
    ArrayList<ArrayList<Double>> intVar = new ArrayList<ArrayList<Double>>();
    for (int i = 0; i < intVarLabels.length; i++) {
      intVar.add(new ArrayList<Double>());
    }

    // Initializing variables for dual internal variables values
    String[] dualIntVarLabels = am.getDualInternalVariablesLabels();
    ArrayList<ArrayList<Double>> dualIntVar = new ArrayList<ArrayList<Double>>();
    for (int i = 0; i < dualIntVarLabels.length; i++) {
      dualIntVar.add(new ArrayList<Double>());
    }

    ListIterator<Element> elementList = this.getModel().getElementsList().listIterator();
    while (elementList.hasNext()) {
      Element element = elementList.next();
      ListIterator<Degeneration> degenerations = element.getDegenerations().listIterator();
      while (degenerations.hasNext()) {
        Degeneration dg = degenerations.next();
        elementIds.add(element.getLabel());
        gpIds.add(dg.getLabel());
        x.add(dg.getRepresentation().getCartesianCoords().getX());
        y.add(dg.getRepresentation().getCartesianCoords().getY());
        z.add(dg.getRepresentation().getCartesianCoords().getZ());

        // Saving internal variables values in arraylist
        IVector strainVector = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.IVAR);
        for (int i = 0; i < strainVector.getSize(); i++) {
          intVar.get(i).add(strainVector.getElement(i));
        }

        // Saving dual internal variables values in arraylist
        IVector stressVector = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.DIVAR);
        for (int i = 0; i < stressVector.getSize(); i++) {
          dualIntVar.get(i).add(stressVector.getElement(i));
        }
      }
    }

    Table table = Table.create("IntegrationPoints");
    table.addColumns(StringColumn.create("integrationpoint_id", gpIds));
    table.addColumns(StringColumn.create("element_id", elementIds));
    table.addColumns(DoubleColumn.create("x", x));
    table.addColumns(DoubleColumn.create("y", y));
    table.addColumns(DoubleColumn.create("z", z));

    // Saving internal variables values in table
    for (int i = 0; i < intVarLabels.length; i++) {
      String label = intVarLabels[i];
      table.addColumns(DoubleColumn.create(label, intVar.get(i)));
    }

    // Saving dual internal variables values in table
    for (int i = 0; i < dualIntVarLabels.length; i++) {
      String label = dualIntVarLabels[i];
      table.addColumns(DoubleColumn.create(label, dualIntVar.get(i)));
    }

    return table;
  }

  private ArrayList<Class<?>> getClasses() {
    ArrayList<Class<?>> classList = new ArrayList<Class<?>>();
    classList.add(DatabaseInfoDb.class);
    classList.add(NodeDb.class);
    classList.add(NodeResult2DDb.class);
    classList.add(ExtrapolatedNodeResult2DDb.class);
    classList.add(StepDb.class);
    classList.add(ElementDb.class);
    classList.add(ElementNodeDb.class);
    classList.add(GaussPointDb.class);
    classList.add(GaussPointResult2DDb.class);

    if (this.getModel().getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
      classList.add(NodeResultPfDb.class);
    }
    return classList;
  }

  private String getDbPath() {
    return this.path + "\\" + this.name;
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
