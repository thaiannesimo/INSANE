package br.ufmg.dees.insane.solution.globallocal.localsetuper;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.mesh.consistence.Divisions;
import br.ufmg.dees.insane.model.mesh.transfinitemapping.mesh.TransfiniteMapping;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.solution.globallocal.solutionmanager.GlobalLocalStrategy;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * This class prepares (sets-up) a GFEM Model, known as local model, in the so-called Global-Local
 * Analysis. Basically, it builds the local model (when needed) and configures it with any further
 * specific properties (for GFEM).
 * 
 * @see LocalProblemSetuper
 * 
 * @author Humberto Monteiro and Gabriela Fonseca
 *
 */
public class LocalSetuperGfem implements LocalProblemSetuper {

  // # BEGIN ATTRIBUTES #

  /** The data manager (the link between different models). */
  private GlobalLocalDataManager globalLocalDataManager;

  /** Height of the adaptive local problem polygon - provided by user. */
  private double localProblemHeight;

  /** Width of the adaptive local problem polygon - provided by user. */
  private double localProblemWidth;

  /** Center point of the adaptive local problem - initially provided by user. */
  private IPoint3d localProblemCenterPoint;

  /** Number of edge divisions for the adaptive local problem mesh refinement. */
  private int divisionsNumber;

  /**
   * Integer that identifies the type of boundary conditions to be transferred to the adaptive local
   * problem: 3 = Dirichlet, 5 = Cauchy, 0 = none.
   */
  private int boundaryInformationNumber;

  /** AnalysisModel of the local adaptive model . */
  private AnalysisModel localAnalysisModel;

  /** AnalysisModel of the local adaptive model. */
  private ProblemDriver localProblemDriver;

  /** Material of the local adaptive model. */
  private Material localMaterial;

  /** Degeneration of the local adaptive model. */
  private Degeneration localDegeneration;

  /** ConstitutiveModel of the local adaptive model. */
  private ConstitutiveModel localConstitutiveModel;

  /** Label of the local adaptive model. */
  private String localLabel;

  /** LoadCombination of the local adaptive model. */
  private LoadCombination localLoadCombination;

  /** EnrichmentList of the local adaptive model. */
  private ArrayList<EnrichmentType> localEnrichmentsList;

  /** Default Load of the adaptive local model. */
  private FemLoading localLoad;

  /** Kappa parameter for transfer of boundary conditions from the global model. */
  private double kappaParameter;

  /** Penalty parameter for transfer of boundary conditions from the global model. */
  private double penaltyParameter;

  /** SolverType for the local model. */
  private int localSolverType;

  // # END ATTRIBUTES #

  // # BEGIN LOCAL SETUPER METHODS #

  /**
   * Given a global model, this method extracts the local model to be solved later on. The
   * constructed local model is stored in the GlobalLocalDataManager object.
   * 
   * @author Gabriela Fonseca
   * 
   */
  public void buildLocalModel() {

    GFemModel localModel = LocalProblemParser.buildFemModel(this.getLocalModelTfmHeds(), this.getLocalLabel(),
        this.getLocalAnalysisModel(), this.getLocalProblemDriver(), this.getLocalMaterial(),
        this.getLocalDegeneration(), this.getLocalConstitutiveModel(), this.getLocalLoadCombination(),
        this.getLocalEnrichmentsList(), this.getLoad(), this.getKappaParameter(), this.getPenaltyParameter());

    ArrayList<Model> localModelsList = new ArrayList<Model>();
    localModelsList.add(localModel);
    this.getGlobalLocalDataManager().setLocalModelsList(localModelsList);

  }

  /**
   * This method is responsible for the configuration of the GFEM local adaptive model.
   * 
   * @author Gabriela Fonseca
   */
  public void setUpLocalModel() {

    this.setGlobalElement();
    this.setBoundaryInformation();
    this.setLocalElementsStage2();
  }

  /**
   * Return the vertices of the adaptive local problem polygon, based on the height, width and
   * center point. These properties are initially informed by the user.
   * 
   * @author Gabriela Fonseca
   * 
   * @return A list with the boundary vertices of the local problem polygon.
   * 
   */
  public ArrayList<IPoint3d> getLocalProblemPolygon() {

    ArrayList<IPoint3d> polygonVertices = new ArrayList<IPoint3d>();

    IPoint3d v1 = new IPoint3d(this.getLocalCenterPoint().getX() - this.getWidth() / 2.0,
        this.getLocalCenterPoint().getY() - this.getHeight() / 2.0, 0.0);
    IPoint3d v2 = new IPoint3d(this.getLocalCenterPoint().getX() + this.getWidth() / 2.0,
        this.getLocalCenterPoint().getY() - this.getHeight() / 2.0, 0.0);
    IPoint3d v3 = new IPoint3d(this.getLocalCenterPoint().getX() + this.getWidth() / 2.0,
        this.getLocalCenterPoint().getY() + this.getHeight() / 2.0, 0.0);
    IPoint3d v4 = new IPoint3d(this.getLocalCenterPoint().getX() - this.getWidth() / 2.0,
        this.getLocalCenterPoint().getY() + this.getHeight() / 2.0, 0.0);

    polygonVertices.add(v1);
    polygonVertices.add(v2);
    polygonVertices.add(v3);
    polygonVertices.add(v4);

    return polygonVertices;

  }

  /**
   * Returns the global elements that will form the adaptive local problem, to be refined later.
   * 
   * @author Gabriela Fonseca
   * 
   * @return globalElementsForLocalModel A list with global elements that will form the local model.
   */
  public ArrayList<Element> getGlobalElementsForLocalModel() {

    ArrayList<Element> globalElementsForLocalModel = new ArrayList<Element>();

    ArrayList<IPoint3d> polygonVertices = this.getLocalProblemPolygon();

    ArrayList<Element> globalElements = this.getGlobalLocalDataManager().getAllGlobalElements();

    for (Element globalElement : globalElements) {

      for (int i = 0; i < globalElement.getIncidence().size(); i++) {

        // If the element has at least one node inside the polygon, it is added
        // to globalElementsForLocalModel.

        if (ComputationalGeometry.isPointInPolygonByRayCast2(polygonVertices, globalElement.getNode(i))) {
          globalElementsForLocalModel.add(globalElement);
          break;
        }

      }
    }

    return globalElementsForLocalModel;

  }

  /**
   * Returns a Half Edge Data Structure (HEDS) of the adaptive local problem, after mesh refinement
   * using Transfinite Mapping (TFM).
   * 
   * @author Gabriela Fonseca
   * 
   * @return localProblemHeds HalfEdgeDataStructure of the local problem.
   *
   */
  public HalfEdgeDataStructure getLocalModelTfmHeds() {

    ArrayList<Element> globalElements = this.getGlobalElementsForLocalModel();
    HalfEdgeDataStructure globalElementsHeds = this.getGlobalLocalDataManager()
        .getElementsListHalfEdgeDataStructure(globalElements);

    // Divide the edges
    for (int i = 0; i < globalElementsHeds.getEdgesList().size(); i++) {
      Edge auxEdge = globalElementsHeds.getEdgesList().get(i);
      Divisions.setNumberOfDivisions(auxEdge, this.getDivisionsNumber());

    }

    // Generates the mesh through TFM
    TransfiniteMapping tfm = new TransfiniteMapping(globalElementsHeds);
    tfm.generateMesh();

    HalfEdgeDataStructure localProblemHeds = tfm.getNewDataStructure();

    //System.out.println(localProblemHeds.getSummary());

    for (int i = 0; i < localProblemHeds.getFacesList().size(); i++) {
      Face face = localProblemHeds.getFacesList().get(i);

      Degeneration deg = this.getGlobalLocalDataManager().getGlobalModel().getDegenerationsList().get(0);

      face.setValue("DEGENERATION", deg.getOriginalLabel());

    }

    return localProblemHeds;

  }

  /**
   * Sets the field which determines the type of boundary conditions to be transferred to the edges
   * of a local element. The numbering follows the order of the element's incidence.
   * 
   * @author Gabriela Fonseca
   * 
   */
  public void setBoundaryInformation() {

    for (Model localModel : this.getGlobalLocalDataManager().getLocalModelsList()) {

      for (Element localElement : localModel.getElementsList()) {

        ArrayList<Integer> boundaryInformation = new ArrayList<Integer>();

        // Heds of the local element
        HalfEdgeDataStructure localElementHeds = this.getGlobalLocalDataManager()
            .getElementHalfEdgeDataStructure(localElement);

        // All the edges of the local element
        LinkedList<Edge> localElementEdges = localElementHeds.getEdgesList();

        // All the boundary edges of the local models
        ArrayList<ArrayList<Edge>> allLocalModelBoundaryEdges = this.getGlobalLocalDataManager()
            .getAllLocalModelsBoundaryEdges();

        // All the boundary edges of the global model
        ArrayList<Edge> allGlobalModelBoundaryEdges = this.getGlobalLocalDataManager().getGlobalModelBoundaryEdges();

        for (Edge localEdge : localElementEdges) {

          for (ArrayList<Edge> localModelBoundaryEdges : allLocalModelBoundaryEdges) {

            // If the edge does not belong to the local boundary, it will not
            // receive the boundary conditions from the global problem:
            if (!this.isLocalBoundaryEdge(localEdge, localModelBoundaryEdges)) {
              boundaryInformation.add(0);

              // If the edge belongs to the local boundary, check if it also
              // belongs to the global boundary:
            } else {

              IPoint3d localPIni = localEdge.getVerticesList().get(0).getCoords();
              IPoint3d localPFin = localEdge.getVerticesList().get(1).getCoords();

              boolean isOuterEdge = false;
              for (Edge globalBoundaryEdge : allGlobalModelBoundaryEdges) {

                IPoint3d globalPIni = globalBoundaryEdge.getVerticesList().get(0).getCoords();
                IPoint3d globalPFin = globalBoundaryEdge.getVerticesList().get(1).getCoords();

                if (ComputationalGeometry.isPointOnStraightLine(localPIni, globalPIni, globalPFin)
                    && ComputationalGeometry.isPointOnStraightLine(localPFin, globalPIni, globalPFin)) {
                  isOuterEdge = true;
                  break;
                }
              }
              // If the edge belongs to the global boundary, it will not receive
              // the boundary conditions from the global problem.
              if (isOuterEdge) {
                boundaryInformation.add(0);
                // If the edge does not belong to the global boundary, it will
                // receive the boundary conditions from the global problem.
              } else if (!isOuterEdge) {
                boundaryInformation.add(this.getBoundaryInformationNumber());
              }
            }

          }

        }
        localElement.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation);
      }
    }

  }

  /**
   * Checks whether an edge belongs to the boundary edges set of a local model.
   * 
   * @author Gabriela Fonseca
   * 
   * @param localEdge The edge to be checked
   * 
   * @param localModelBoundaryEdgesList The boundary edges set
   * 
   * @return <code>true</code> if the edge belongs to the set or <code>false</code> otherwise.
   * 
   * 
   */
  public boolean isLocalBoundaryEdge(Edge localEdge, ArrayList<Edge> localModelBoundaryEdgesList) {
    boolean a = false;
    String idLocalEdge = localEdge.getId();
    for (int i = 0; i < localModelBoundaryEdgesList.size(); i++) {
      Edge auxEdge = localModelBoundaryEdgesList.get(i);

      if (idLocalEdge.equals(auxEdge.getId())) {
        a = true;
        break;
      }
    }
    return a;
  }

  /**
   * Fills the "GLOBAL_ELEMENT" field for each element that belongs to a local model, stating the
   * corresponding global (or "father") element.
   * 
   * @author Gabriela Fonseca
   * 
   */
  public void setGlobalElement() {

    for (Model localModel : this.getGlobalLocalDataManager().getLocalModelsList()) {
      for (Element localElement : localModel.getElementsList()) {

        for (Element globalElement : this.getGlobalElementsForLocalModel()) {
          int cont = 0;

          ArrayList<IPoint3d> globalElementVertices = globalElement.getVertices2();

          for (int i = 0; i < localElement.getVertices2().size(); i++) {
            IPoint3d localVertex = localElement.getVertices2().get(i);

            // localElement is not contained in globalElement if at least one
            // vertex is outside the polygon defined by the globalElement
            // vertices.
            if (!ComputationalGeometry.isPointInOrOnPolygonByRayCast2(globalElementVertices, localVertex)) {
              cont++;
            }

          }

          if (cont == 0) {
            localElement.setElementValues("GLOBAL_ELEMENT", globalElement);
            break;

          }
        }

      }

    }
  }

  /**
   * Fills the "LOCAL_ELEMENTS" field for the local model's elements in the second stage of
   * Global-Local analysis. Each local element is defined as his own local element.
   * 
   * 
   * @author Gabriela Fonseca
   */
  public void setLocalElementsStage2() {

    for (Model localModel : this.getGlobalLocalDataManager().getLocalModelsList()) {

      for (Element localElement : localModel.getElementsList()) {
        ArrayList<Element> localElements = new ArrayList<Element>();
        localElements.add(localElement);
        ((Element) localElement).setElementValues("LOCAL_ELEMENTS", localElements);
      }

    }

  }

  @Override
  public Model buildLocalProblem(GlobalLocalStrategy gls) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setUpLocalProblem(GlobalLocalStrategy gls) {
    // TODO Auto-generated method stub

  }

  @Override
  public void applyBoundaryConditions(GlobalLocalStrategy gls) {
    // TODO Auto-generated method stub

  }

  // # END LOCAL SETUPER METHODS #

  // # BEGIN GETTERS AND SETTERS #

  public GlobalLocalDataManager getGlobalLocalDataManager() {
    return globalLocalDataManager;
  }

  public void setGlobalLocalDataManager(GlobalLocalDataManager globalLocalDataManager) {
    this.globalLocalDataManager = globalLocalDataManager;
  }

  public double getHeight() {
    return localProblemHeight;
  }

  public void setHeight(double height) {
    this.localProblemHeight = height;
  }

  public double getWidth() {
    return localProblemWidth;
  }

  public void setWidth(double width) {
    this.localProblemWidth = width;
  }

  public IPoint3d getLocalCenterPoint() {
    return localProblemCenterPoint;
  }

  public void setLocalCenterPoint(IPoint3d localCenterPoint) {
    localProblemCenterPoint = localCenterPoint;
  }

  public int getDivisionsNumber() {
    return divisionsNumber;
  }

  public void setDivisionsNumber(int divisionsNumber) {
    this.divisionsNumber = divisionsNumber;
  }

  public int getBoundaryInformationNumber() {
    return boundaryInformationNumber;
  }

  public void setBoundaryInformationNumber(int boundaryInformationNumber) {
    this.boundaryInformationNumber = boundaryInformationNumber;
  }

  public double getLocalProblemHeight() {
    return localProblemHeight;
  }

  public void setLocalProblemHeight(double localProblemHeight) {
    this.localProblemHeight = localProblemHeight;
  }

  public double getLocalProblemWidth() {
    return localProblemWidth;
  }

  public void setLocalProblemWidth(double localProblemWidth) {
    this.localProblemWidth = localProblemWidth;
  }

  public IPoint3d getLocalProblemCenterPoint() {
    return localProblemCenterPoint;
  }

  public void setLocalProblemCenterPoint(IPoint3d localProblemCenterPoint) {
    this.localProblemCenterPoint = localProblemCenterPoint;
  }

  public AnalysisModel getLocalAnalysisModel() {
    return localAnalysisModel;
  }

  public void setLocalAnalysisModel(AnalysisModel localAnalysisModel) {
    this.localAnalysisModel = localAnalysisModel;
  }

  public ProblemDriver getLocalProblemDriver() {
    return localProblemDriver;
  }

  public void setLocalProblemDriver(ProblemDriver localProblemDriver) {
    this.localProblemDriver = localProblemDriver;
  }

  public Material getLocalMaterial() {
    return localMaterial;
  }

  public void setLocalMaterial(Material localMaterial) {
    this.localMaterial = localMaterial;
  }

  public Degeneration getLocalDegeneration() {
    return localDegeneration;
  }

  public void setLocalDegeneration(Degeneration localDegeneration) {
    this.localDegeneration = localDegeneration;
  }

  public ConstitutiveModel getLocalConstitutiveModel() {
    return localConstitutiveModel;
  }

  public void setLocalConstitutiveModel(ConstitutiveModel localConstitutiveModel) {
    this.localConstitutiveModel = localConstitutiveModel;
  }

  public String getLocalLabel() {
    return localLabel;
  }

  public void setLocalLabel(String localLabel) {
    this.localLabel = localLabel;
  }

  public LoadCombination getLocalLoadCombination() {
    return localLoadCombination;
  }

  public void setLocalLoadCombination(LoadCombination localLoadCombination) {
    this.localLoadCombination = localLoadCombination;
  }

  public ArrayList<EnrichmentType> getLocalEnrichmentsList() {
    return localEnrichmentsList;
  }

  public void setLocalEnrichmentsList(ArrayList<EnrichmentType> localEnrichmentsList) {
    this.localEnrichmentsList = localEnrichmentsList;
  }

  public FemLoading getLoad() {
    return localLoad;
  }

  public void setLoad(FemLoading load) {
    this.localLoad = load;
  }

  public double getKappaParameter() {
    return kappaParameter;
  }

  public void setKappaParameter(double kappaParameter) {
    this.kappaParameter = kappaParameter;
  }

  public double getPenaltyParameter() {
    return penaltyParameter;
  }

  public void setPenaltyParameter(double penaltyParameter) {
    this.penaltyParameter = penaltyParameter;
  }

  public int getLocalSolverType() {
    return localSolverType;
  }

  public void setLocalSolverType(int localSolverType) {
    this.localSolverType = localSolverType;
  }

  // # END GETTERS AND SETTERS #

} // end class