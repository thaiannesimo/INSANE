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
 * @see LocalSetuper
 * 
 *      <p>*NOTE*: Works only for two-dimensional problems.
 * 
 * @author Humberto Monteiro and Gabriela Fonseca
 *
 */
public class LocalSetuperGfem implements LocalSetuper {

  // # BEGIN ATTRIBUTES #

  /**
   * The Global-Local Simulation Manager.
   */
  private GlobalLocalStrategy gls;

  // # END ATTRIBUTES #

  /**
   * Default constructor.
   */
  public LocalSetuperGfem() {

  }
  
  public LocalSetuperGfem(GlobalLocalStrategy gls) {
    this.gls = gls;
  }

  // # BEGIN LOCAL SETUPER METHODS #

  /**
   * Given a global model, this method extracts the local model to be solved later on. The
   * constructed local model is stored in the GlobalLocalDataManager object.
   * 
   * @author Gabriela Fonseca
   * 
   */
  @Override
  public void buildLocalProblem() {

    GFemModel localModel = LocalProblemParser.buildFemModel(this.getLocalModelTfmHeds(), gls.getLocalLabel(),
        gls.getLocalAnalysisModel(), gls.getLocalProblemDriver(), gls.getLocalMaterial(), gls.getLocalDegeneration(),
        gls.getLocalConstitutiveModel(), gls.getLocalLoadCombination(), gls.getLocalEnrichmentsList(),
        gls.getKappaParameter(), gls.getPenaltyParameter());

    ArrayList<Model> localModelsList = new ArrayList<Model>();
    localModelsList.add(localModel);
    gls.getGlobalLocalDataManager().setLocalModelsList(localModelsList);

  }

  /**
   * This method is responsible for the configuration of the GFEM local adaptive model.
   * 
   * @author Gabriela Fonseca
   */
  @Override
  public void setUpLocalProblem() {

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

    IPoint3d v1 = new IPoint3d(gls.getLocalProblemCenterPoint().getX() - gls.getLocalProblemWidth() / 2.0,
        gls.getLocalProblemCenterPoint().getY() - gls.getLocalProblemHeight() / 2.0, 0.0);
    IPoint3d v2 = new IPoint3d(gls.getLocalProblemCenterPoint().getX() + gls.getLocalProblemWidth() / 2.0,
        gls.getLocalProblemCenterPoint().getY() - gls.getLocalProblemHeight() / 2.0, 0.0);
    IPoint3d v3 = new IPoint3d(gls.getLocalProblemCenterPoint().getX() + gls.getLocalProblemWidth() / 2.0,
        gls.getLocalProblemCenterPoint().getY() + gls.getLocalProblemHeight() / 2.0, 0.0);
    IPoint3d v4 = new IPoint3d(gls.getLocalProblemCenterPoint().getX() - gls.getLocalProblemWidth() / 2.0,
        gls.getLocalProblemCenterPoint().getY() + gls.getLocalProblemHeight() / 2.0, 0.0);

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

    ArrayList<Element> globalElements = gls.getGlobalLocalDataManager().getAllGlobalElements();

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
    HalfEdgeDataStructure globalElementsHeds = gls.getGlobalLocalDataManager()
        .getElementsListHalfEdgeDataStructure(globalElements);

    // Divide the edges
    for (int i = 0; i < globalElementsHeds.getEdgesList().size(); i++) {
      Edge auxEdge = globalElementsHeds.getEdgesList().get(i);
      Divisions.setNumberOfDivisions(auxEdge, gls.getDivisionsNumber());

    }

    // Generates the mesh through TFM
    TransfiniteMapping tfm = new TransfiniteMapping(globalElementsHeds);
    tfm.generateMesh();

    HalfEdgeDataStructure localProblemHeds = tfm.getNewDataStructure();

    // System.out.println(localProblemHeds.getSummary());

    for (int i = 0; i < localProblemHeds.getFacesList().size(); i++) {
      Face face = localProblemHeds.getFacesList().get(i);

      Degeneration deg = gls.getGlobalLocalDataManager().getGlobalModel().getDegenerationsList().get(0);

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

    for (Model localModel : gls.getGlobalLocalDataManager().getLocalModelsList()) {

      for (Element localElement : localModel.getElementsList()) {

        ArrayList<Integer> boundaryInformation = new ArrayList<Integer>();

        // Heds of the local element
        HalfEdgeDataStructure localElementHeds = gls.getGlobalLocalDataManager()
            .getElementHalfEdgeDataStructure(localElement);

        // All the edges of the local element
        LinkedList<Edge> localElementEdges = localElementHeds.getEdgesList();

        // All the boundary edges of the local models
        ArrayList<ArrayList<Edge>> allLocalModelBoundaryEdges = gls.getGlobalLocalDataManager()
            .getAllLocalModelsBoundaryEdges();

        // All the boundary edges of the global model
        ArrayList<Edge> allGlobalModelBoundaryEdges = gls.getGlobalLocalDataManager().getGlobalModelBoundaryEdges();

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
                boundaryInformation.add(gls.getBoundaryInformationNumber());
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

    for (Model localModel : gls.getGlobalLocalDataManager().getLocalModelsList()) {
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

    for (Model localModel : gls.getGlobalLocalDataManager().getLocalModelsList()) {

      for (Element localElement : localModel.getElementsList()) {
        ArrayList<Element> localElements = new ArrayList<Element>();
        localElements.add(localElement);
        ((Element) localElement).setElementValues("LOCAL_ELEMENTS", localElements);
      }

    }

  }

  // # END LOCAL SETUPER METHODS #

  // # BEGIN GETTERS AND SETTERS #

  @Override
  public void setGlobalLocalStrategy(GlobalLocalStrategy gls) {
    this.gls = gls;
  }

  public GlobalLocalStrategy getGlobalLocalStrategy() {
    return gls;

  }

  // # END GETTERS AND SETTERS #

} // end class