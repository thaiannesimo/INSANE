package br.ufmg.dees.insane.solution.globallocal.localsetuper;

import java.util.ArrayList;
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.mesh.consistence.Divisions;
import br.ufmg.dees.insane.model.mesh.transfinitemapping.mesh.TransfiniteMapping;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.solution.globallocal.solutionmanager.GlobalLocalStrategy;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This class prepares (sets-up) a GFEM Model, known as local model, in the
 * so-called Global-Local Analysis.
 * 
 * Basically, it builds the local model (when needed) and configures it with any
 * further specific properties (for GFEM).
 * 
 * @see LocalProblemSetuper
 * 
 * @author Humberto Monteiro e Gabriela Fonseca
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

  /*** Number of edge divisions for the adaptive local problem mesh refinement. */
  private int divisionsNumber;

  /**
   * Integer that identifies the type of boundary conditions to be transferred to
   * the adaptive local problem: 3 = Dirichlet, 5 = Cauchy, 0 = none.
   */
  private int boundaryInformationNumber;

  // # END ATTRIBUTES #

  // # BEGIN LOCAL SETUPER METHODS #

  /**
   * Given a global model, this method extracts the local model to be solved later
   * on. In a adaptive Global-Local strategy, the local model building is
   * performed inside the scope of this method.
   * 
   * @author Gabriela Fonseca
   * 
   * @return The local model
   */
  public Model buildLocalModel() {

    Model localModel = new GFemModel();

    this.getLocalProblemPolygon();
    this.getGlobalElementsForLocalModel();
    this.getLocalModelTFMHeds();

    // + método da classe "Parser" p/ transformar em modelo.

    return localModel;

  }

  /**
   * This method is responsible for the configuration of the GFEM local adaptive
   * model.
   * 
   * @author Gabriela Fonseca
   */
  public void setUpLocalModel() {

    this.setGlobalElement();
    this.setBoundaryInformation();
    this.setLocalElementsStage2();
  }

  /**
   * 
   * Return the vertices of the adaptive local problem polygon, based on the
   * height, width and center point. These properties are initially informed by
   * the user.
   * 
   * @author Gabriela Fonseca
   * 
   * @param localProblemHeight
   *          Height of the local problem polygon
   * 
   * @param localProblemWidth
   *          Width of the local problem polygon
   * 
   * @param centerPoint
   *          Center point of the local problem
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
   * Returns the global elements that will form the adaptive local problem, to be
   * refined later.
   * 
   * @author Gabriela Fonseca
   * 
   * @return globalElementsForLocalModel A list with global elements that will
   *         form the local model.
   */
  public ArrayList<Element> getGlobalElementsForLocalModel() {

    ArrayList<Element> globalElementsForLocalModel = new ArrayList<Element>();

    ArrayList<IPoint3d> polygonVertices = this.getLocalProblemPolygon();

    ArrayList<Element> globalElements = this.getGlobalLocalDataManager().getAllGlobalElements();

    for (Element globalElement : globalElements) {

      for (int i = 0; i < globalElement.getIncidence().size(); i++) {

        // Se o elemento global possui - pelo menos - 1 nó dentro do polígono, adicionar
        // em globalElementsForLocalModel

        if (ComputationalGeometry.isPointInPolygonByRayCast2(polygonVertices, globalElement.getNode(i))) {
          globalElementsForLocalModel.add(globalElement);
          break;
        }

      }
    }

    return globalElementsForLocalModel;

  }

  /**
   * Returns a Half Edge Data Structure (HEDS) of the adaptive local problem,
   * after mesh refinement using Transfinite Mapping (TFM)
   * 
   * @author Gabriela Fonseca
   * 
   * @return localProblemHeds HalfEdgeDataStructure of the local problem.
   *
   */
  public HalfEdgeDataStructure getLocalModelTFMHeds() {

    ArrayList<Element> globalElements = this.getGlobalElementsForLocalModel();
    HalfEdgeDataStructure globalElementsHeds = this.getGlobalLocalDataManager()
        .getElementsListHalfEdgeDataStructure(globalElements);

    // Divide as arestas
    for (int i = 0; i < globalElementsHeds.getEdgesList().size(); i++) {
      Edge auxEdge = globalElementsHeds.getEdgesList().get(i);
      Divisions.setNumberOfDivisions(auxEdge, this.getDivisionsNumber());

    }

    // Gera a malha via TFM
    TransfiniteMapping tfm = new TransfiniteMapping(globalElementsHeds);
    tfm.generateMesh();

    HalfEdgeDataStructure localProblemHeds = tfm.getNewDataStructure();

    System.out.println(localProblemHeds.getSummary());

    for (int i = 0; i < localProblemHeds.getFacesList().size(); i++) {
      Face face = localProblemHeds.getFacesList().get(i);

      Degeneration deg = this.getGlobalLocalDataManager().getGlobalModel().getDegenerationsList().get(0);

      face.setValue("DEGENERATION", deg.getOriginalLabel());

    }

    return localProblemHeds;

  }

  /**
   * 
   * Returns ArrayList<Integer> which determines the type of boundary conditions
   * to be transferred to the edges of a local element. The numbering follows the
   * order of the element's incidence.
   * 
   * @author Gabriela Fonseca
   * 
   * @param localElement
   *          Element from a local model
   * 
   * @return ArrayList<Integer> "BoundaryInformation". See "Estrategia
   *         Global-Local Aplicada ao Metodo dos Elementos Finitos Generalizados"
   *         - Phillipe Daniel Alves, 2012 - p. 98.
   * 
   */
  public void setBoundaryInformation() {

    for (Model localModel : this.getGlobalLocalDataManager().getLocalModelsList()) {

      for (Element localElement : localModel.getElementsList()) {

        ArrayList<Integer> boundaryInformation = new ArrayList<Integer>();

        // Heds do elemento local
        HalfEdgeDataStructure localElementHeds = this.getGlobalLocalDataManager()
            .getElementHalfEdgeDataStructure(localElement);

        // Todas as arestas do elemento local
        LinkedList<Edge> localElementEdges = localElementHeds.getEdgesList();

        // Todas as arestas de contorno dos modelos locais
        ArrayList<ArrayList<Edge>> allLocalModelBoundaryEdges = this.getGlobalLocalDataManager()
            .getAllLocalModelsBoundaryEdges();

        // Todas as arestas de contorno do modelo global
        ArrayList<Edge> allGlobalModelBoundaryEdges = this.getGlobalLocalDataManager().getGlobalModelBoundaryEdges();

        // Percorre as arestas do elemento local
        for (Edge localEdge : localElementEdges) {

          // Percorre o ArrayList<Edge> de arestas de contorno de cada modelo local
          for (ArrayList<Edge> localModelBoundaryEdges : allLocalModelBoundaryEdges) {

            // Se a aresta corrente não pertencer ao conjunto de arestas de contorno dos
            // modelos locais, não recebe as c.c. do problema global.
            if (!this.isLocalBoundaryEdge(localEdge, localModelBoundaryEdges)) {
              boundaryInformation.add(0);

            }

            // Se a aresta pertencer ao contorno local, verificar se pertence também ao
            // contorno global.
            else {

              // Vértices da aresta local corrente
              IPoint3d localPIni = localEdge.getVerticesList().get(0).getCoords();
              IPoint3d localPFin = localEdge.getVerticesList().get(1).getCoords();

              boolean isOuterEdge = false;
              // Percorre as arestas de contorno do modelo global
              for (Edge globalBoundaryEdge : allGlobalModelBoundaryEdges) {

                // Vértices da aresta global corrente
                IPoint3d globalPIni = globalBoundaryEdge.getVerticesList().get(0).getCoords();
                IPoint3d globalPFin = globalBoundaryEdge.getVerticesList().get(1).getCoords();

                // Retorna true se a aresta local pertencer à aresta global de contorno
                if (ComputationalGeometry.isPointOnStraightLine(localPIni, globalPIni, globalPFin)
                    && ComputationalGeometry.isPointOnStraightLine(localPFin, globalPIni, globalPFin)) {
                  isOuterEdge = true;
                  break;
                }
              }
              // Se a aresta local pertence ao contorno global, não recebe as c.c.
              if (isOuterEdge) {
                boundaryInformation.add(0);
                // Se a aresta local não pertence ao contorno global, recebe as c.c.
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
   * 
   * Checks whether an edge belongs to the boundary edges set of a local model.
   * 
   * @author Gabriela Fonseca
   * 
   * @param localEdge
   *          The edge to be checked
   * 
   * @param localModelBoundaryEdgesList
   *          The boundary edges set
   * 
   * @return <code>true</code> if the edge belongs to the set or
   *         <code>false</code> otherwise.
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
   * Fills the "GLOBAL_ELEMENT" field for each element that belongs to a local
   * model, stating the corresponding global (or "father") element.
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

            // localElement não está contido em globalElement se - pelo menos - um vértice
            // estiver fora do polígono definido pelos vértices de globalElement.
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
   * Fills the "LOCAL_ELEMENTS" field for the local model's elements in the second
   * stage of Global-Local analysis. Each local element is defined as his own
   * local element.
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

  // # END GETTERS AND SETTERS #

} // end class