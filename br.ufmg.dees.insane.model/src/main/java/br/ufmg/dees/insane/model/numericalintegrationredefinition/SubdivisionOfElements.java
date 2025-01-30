package br.ufmg.dees.insane.model.numericalintegrationredefinition;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.Delaunay;
import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.Triangulation;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CohesiveCrackTipEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableEnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElementDiscreteCrack;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModelDiscreteCrack;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.AreaGaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.numericalintegration.TriangularGaussPoint;
import br.ufmg.dees.insane.util.statistics.distributionfunction.DistributionFunction;
import br.ufmg.dees.insane.util.statistics.distributionfunction.GaussianDistribution;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;

/**
 * A class representing a numerical integration strategy by subdivision of
 * elements. Can be used for elements which are splitted by a crack.
 * 
 * @author Bruna Caroline
 * @since April 2019 (04/04/2019)
 */
public class SubdivisionOfElements extends NumericalIntegrationRedefinition {

  /** List of vertices for triangulation on the SIDE 1 of the crack. */
  private LinkedList<Vertex> nodesSide1Crack;

  /** List of vertices for triangulation on the SIDE 2 of the crack. */
  private LinkedList<Vertex> nodesSide2Crack;

  /** List of vertices for triangulation for crack propagation. */
  private LinkedList<Vertex> allNodes;

  /** Intersections points between crack and element edges. */
  private LinkedList<Vertex> intersectionPoints;

  /** Triangulation on the SIDE 1 of the crack */
  private Triangulation triangulationSide1;

  /** Triangulation on the SIDE 2 of the crack */
  private Triangulation triangulationSide2;

  /**
   * Triangulation for cohesive crack propagation
   */

  private Triangulation triangulation;

  /** List of faces created after triangulation */
  private ArrayList<Face> facesList;

  /** List of previous degenerations, before applying subdivision method */
  private ArrayList<Degeneration> previousDegenerations;

  /**
   * The constructor of this class.
   */
  public SubdivisionOfElements() {
  }

  @Override
  public void setup() {
    nodesSide1Crack = new LinkedList<Vertex>();
    nodesSide2Crack = new LinkedList<Vertex>();
    allNodes = new LinkedList<Vertex>();
    
    if (((GFemElementDiscreteCrack) this.getElementToRedefine()).isProceedOnSubdivision()) {

    if (((GFemModelDiscreteCrack) this.getModel()).isWithCrackPropagation()) {
      fillCrackVerticesForCohesivePropagation();
    } else {

      fillIntersectionVertices();
    }
    fillIncidenceVertices();
    // fillBarycentreVertices();
    fillTriangulationData();
    createFictitiousElements();
    if (!(this.getElementToRedefine().getConstitutiveModel() instanceof LinearElasticConstModel)
        || (this.getElementToRedefine().getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey("SDAMAGE"))) {
      extrapolateNonLinearData();
    }
    ((GFemElementDiscreteCrack) getElementToRedefine()).setRedefined(true);
    this.getElementToRedefine().setSubdivided(true);
    }
  }

  /**
   * Sets the intersection vertices between edges and the crack on the vertices
   * list.
   */
  public void fillIntersectionVertices() {
    intersectionPoints = new LinkedList<Vertex>();

    int k = 1;
    ListIterator<DiscontinuityByGfem> discList = ((GFemModelDiscreteCrack) this.getModel()).getDiscontinuities().listIterator();
//     if (!((GFemElementDiscreteCrack)
//     this.getElementToRedefine()).getListOfCracks().isEmpty()) {
    while (discList.hasNext()) {
      DiscontinuityByGfem discItem = discList.next();
      IPoint3d int1 = (IPoint3d) this.getElementToRedefine().getParametricElm().getElementValues(discItem.getLabel() + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
      IPoint3d int2 = (IPoint3d) this.getElementToRedefine().getParametricElm().getElementValues(discItem.getLabel() + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
      if (int1 != null && ComputationalGeometry.isPointOnPolygon(int1, this.getElementToRedefine().getParametricElm().getVertices())) {
        Vertex intersectionVertex = new Vertex();
        intersectionVertex.setId("I-" + k);
        intersectionVertex.setCoords(int1);
        intersectionPoints.add(intersectionVertex);
        k++;
      }
      if (int2 != null && ComputationalGeometry.isPointOnPolygon(int2, this.getElementToRedefine().getParametricElm().getVertices())) {
        Vertex intersectionVertex = new Vertex();
        intersectionVertex.setId("I-" + k);
        intersectionVertex.setCoords(int2);
        intersectionPoints.add(intersectionVertex);
        k++;
      }
    }
//     } else {
//     EnrichmentType aux = ((GFemModelDiscreteCrack)
//     this.getModel()).getEnrichList().get(0);
//     if (aux instanceof StableEnrichmentType){
//     aux = ((StableEnrichmentType) aux).getEnrich();
//     }
//     IPoint3d int1 = new IPoint3d(((CohesiveCrackTipEnrichment)
//     aux).getCrackIntersectionPoint());
//     IPoint3d int2 = new IPoint3d(((CohesiveCrackTipEnrichment)
//     aux).getInitialPoint());
//     Vertex intersectionVertex = new Vertex();
//     intersectionVertex.setId("I-" + k);
//     intersectionVertex.setCoords(int1);
//     intersectionPoints.add(intersectionVertex);
//     k++;
//     intersectionVertex = new Vertex();
//     intersectionVertex.setId("I-" + k);
//     intersectionVertex.setCoords(int2);
//     intersectionPoints.add(intersectionVertex);
//     k++;
//     intersectionVertex = new Vertex();
//     intersectionVertex.setId("I-" + k);
//     intersectionVertex.setCoords(((GFemElementDiscreteCrack)
//     this.getElementToRedefine()).getCrackIntersection());
//     intersectionPoints.add(intersectionVertex);
//     }

    // adding intersections points to nodes to triangulation on both sides of
    // the crack
    nodesSide1Crack.addAll(intersectionPoints);
    nodesSide2Crack.addAll(intersectionPoints);
  }

  /**
   * Sets the crack vertices in the propagation context on the vertices list.
   */
  public void fillCrackVerticesForCohesivePropagation() {
    intersectionPoints = new LinkedList<Vertex>();
    ArrayList<IPoint3d> allElementCrackPoints = new ArrayList<IPoint3d>();

    ListIterator<DiscontinuityByGfem> discList = ((GFemElementDiscreteCrack) this.getElementToRedefine()).getListOfCracks().listIterator();
    while (discList.hasNext()) {
      DiscontinuityByGfem discItem = discList.next();
      IPoint3d int1 = (IPoint3d) this.getElementToRedefine().getParametricElm().getElementValues(discItem.getLabel() + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
      IPoint3d int2 = (IPoint3d) this.getElementToRedefine().getParametricElm().getElementValues(discItem.getLabel() + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
      if (!allElementCrackPoints.contains(int1)) {
        allElementCrackPoints.add(int1);
      }
      if (!allElementCrackPoints.contains(int2)) {
        allElementCrackPoints.add(int2);
      }
    }
    for (int i = 0; i < allElementCrackPoints.size(); i++) {
      Vertex intersectionVertex = new Vertex();
      intersectionVertex.setId("I-" + i + 1);
      intersectionVertex.setCoords(allElementCrackPoints.get(i));
      intersectionPoints.add(intersectionVertex);
    }

    // adding intersections points to nodes to triangulation on both sides of
    // the crack
    nodesSide1Crack.addAll(intersectionPoints);
    nodesSide2Crack.addAll(intersectionPoints);

    if (!(((GFemElementDiscreteCrack) this.getElementToRedefine()).isFullyDivided())) {
      Vertex intersectionVertex = new Vertex();
      intersectionVertex.setId("I-" + allElementCrackPoints.size() + 1);
      intersectionVertex.setCoords(((GFemElementDiscreteCrack) this.getElementToRedefine()).getCrackIntersection());
      intersectionPoints.add(intersectionVertex);
      nodesSide1Crack.add(intersectionVertex);
      nodesSide2Crack.add(intersectionVertex);

    }
  }

  /**
   * Sets the incidence vertices for each triangulation on the vertices list.
   */
  public void fillIncidenceVertices() {
    for (int i = 0; i < this.getElementToRedefine().getParametricElm().getCornerVertices().size(); i++) {
      Node node = this.getElementToRedefine().getParametricElm().getCornerVertices().get(i).getNode();
      IPoint3d nodeCoords = this.getElementToRedefine().getParametricElm().getCornerVertices().get(i).getNode();
      Vertex elmNode = new Vertex();
      double[] coords = new double[3];
      coords[0] = node.getPoint().getX();
      coords[1] = node.getPoint().getY();
      coords[2] = node.getPoint().getZ();
      elmNode.setCoords(coords);
      elmNode.setId(node.getLabel());

      // verifying which side of the discontinuity is the element node
      if (ComputationalGeometry.isPointLeft(elmNode.getCoords(), intersectionPoints.getFirst().getCoords(), intersectionPoints.getLast().getCoords())) {
        nodesSide1Crack.add(elmNode);
      } else {
        nodesSide2Crack.add(elmNode);
      }
    }
  }

  /**
   * Sets the incidence vertices for each triangulation on the vertices list.
   */
  public void fillIncidenceVerticesForCohesivePropagation() {
    for (int i = 0; i < this.getElementToRedefine().getParametricElm().getCornerVertices().size(); i++) {
      Node node = this.getElementToRedefine().getParametricElm().getCornerVertices().get(i).getNode();
      Vertex elmNode = new Vertex();
      double[] coords = new double[3];
      coords[0] = node.getPoint().getX();
      coords[1] = node.getPoint().getY();
      coords[2] = node.getPoint().getZ();
      elmNode.setCoords(coords);
      elmNode.setId(node.getLabel());

      allNodes.add(elmNode);

    }
  }

  /**
   * Sets the barycentre of each polygon (above and below the crack) on the
   * vertices list.
   */
  public void fillBarycentreVertices() {
    Vertex barycentreS1Crack = ComputationalGeometry.barycentre(nodesSide1Crack);
    nodesSide1Crack.add(barycentreS1Crack);
    Vertex barycentreS2Crack = ComputationalGeometry.barycentre(nodesSide2Crack);
    nodesSide2Crack.add(barycentreS2Crack);
  }

  /**
   * Computes the triangulation from a vertices list and stores data on a half
   * edge data structure.
   */
  public void fillTriangulationData() {

    facesList = new ArrayList<Face>();

    double elementArea = ComputationalGeometry.getPolygonArea(this.getElementToRedefine().getVertices(), this.getElementToRedefine().getVertices().size());

    triangulationSide1 = new Triangulation(nodesSide1Crack);
    Delaunay delaunay1 = new Delaunay(nodesSide1Crack);
    triangulationSide1.setDelaunay(delaunay1);
    triangulationSide1.compute();
    triangulationSide1.fillHalfEdge();
    triangulationSide1.getHalfEdge().setId("HE-Side 1");
    triangulationSide1.getHalfEdge().getSummary();

    triangulationSide2 = new Triangulation(nodesSide2Crack);
    Delaunay delaunay2 = new Delaunay(nodesSide2Crack);
    triangulationSide2.setDelaunay(delaunay2);
    triangulationSide2.compute();
    triangulationSide2.fillHalfEdge();
    triangulationSide2.getHalfEdge().setId("HE-Side 2");
    triangulationSide2.getHalfEdge().getSummary();

    for (int i = 0; i < triangulationSide1.getHalfEdge().getFacesList().size(); i++) {
      Face face = triangulationSide1.getHalfEdge().getFacesList().get(i);
      face.setInternalVertices(triangulationSide1.getHalfEdge().getVertices(face));
    }

    for (int i = 0; i < triangulationSide2.getHalfEdge().getFacesList().size(); i++) {
      Face face = triangulationSide2.getHalfEdge().getFacesList().get(i);
      face.setInternalVertices(triangulationSide2.getHalfEdge().getVertices(face));
    }

    facesList.addAll(triangulationSide1.getHalfEdge().getFacesList());
    facesList.addAll(triangulationSide2.getHalfEdge().getFacesList());
  }

  // }

  /**
   * Computes the triangulation from a vertices list and stores data on a half
   * edge data structure.
   */
  public void fillTriangulationDataForCohesivePropagation() {

    facesList = new ArrayList<Face>();

    triangulation = new Triangulation(allNodes);
    Delaunay delaunay = new Delaunay((allNodes));
    triangulation.setDelaunay(delaunay);
    triangulation.compute();
    triangulation.fillHalfEdge();
    triangulation.getHalfEdge().setId("HE");
    triangulation.getHalfEdge().getSummary();

    for (int i = 0; i < triangulation.getHalfEdge().getFacesList().size(); i++) {
      Face face = triangulation.getHalfEdge().getFacesList().get(i);
      face.setInternalVertices(triangulation.getHalfEdge().getVertices(face));
    }

    facesList.addAll(triangulation.getHalfEdge().getFacesList());

  }

  /**
   * Creates fictitious elements from faces stored in the half edge data
   * structure, obtained from triangulation method. The aim of this method is to
   * access the natural coordinates from the element.
   * 
   * All fictitious elements are triangular, according to the proposal of the
   * subdivision of elements strategy.
   */
  public void createFictitiousElements() {

    // creating an auxiliary degeneration for copying essential data for new
    // ones
    Degeneration auxDgn = this.getElementToRedefine().getDegenerations().get(0);

    // storing old degenerations
    previousDegenerations = new ArrayList<Degeneration>();
    previousDegenerations.addAll(this.getElementToRedefine().getDegenerations());

    // removing old degenerations from list
    this.getElementToRedefine().getDegenerations().clear();

    for (int i = 0; i < facesList.size(); i++) {
      Face face = facesList.get(i);
      ParametricElement fictitiousElm = new Triangular();
      Shape shp = new T3();
      fictitiousElm.setShape(shp);
      fictitiousElm.setLabel(face.getId());
      fictitiousElm.setAnalysisModel(this.getElementToRedefine().getAnalysisModel());

      // associating vertices to element nodes
      for (int j = 0; j < face.getInternalVertices().size(); j++) {
        Node node = new Node();
        Vertex vertex = face.getInternalVertices().get(j);
        node.setPoint(vertex.getCoords());
        node.setLabel(vertex.getId());
        fictitiousElm.addNode(node);
      }

      // initializing a fictitious element
      initFictitiousDegenerations(fictitiousElm, auxDgn);
      initFictitiousElement(fictitiousElm);

      // changing fictitious natural coordinates to element natural coordinates
      for (int k = 0; k < fictitiousElm.getDegenerations().size(); k++) {
        Degeneration dgn = fictitiousElm.getDegenerations().get(k);

        double[] dgnNaturalCoords = dgn.getRepresentation().getNaturalcoords().toDouble();
        IVector dgnCartesianCoordsVec = fictitiousElm.getCartesianPointCoords(dgnNaturalCoords);
        IPoint3d dgnCartesianCoords = new IPoint3d(dgnCartesianCoordsVec.toDoubleArray());
        INaturalCoords dgnNaturalCoordsGlobal = this.getElementToRedefine().getNaturalCoords2(dgnCartesianCoords);
        // setting new natural coordinates
        dgn.getRepresentation().setNaturalcoords(dgnNaturalCoordsGlobal);
        // adding to real element degenerations
        this.getElementToRedefine().addDegeneration(dgn);
      }
    }

  }

  /**
   * Sets the integration order and initialize the correct degenerations Default
   * integration order for mapping method: 2 x 2 Gauss points
   * @param elm Fictitious element that has its degenerations initialized
   * @param auxDgn auxiliary degeneration to provide its previous properties
   */
  public void initFictitiousDegenerations(ParametricElement elm, Degeneration auxDgn) {
    elm.addDegeneration(auxDgn);
    int dgNumber = 0;
    if (this.getIPNumber() == null) {
      int[] integrationOrderDefault = new int[3];
      integrationOrderDefault[0] = 3;
      dgNumber = 3;
      this.setIPNumber(integrationOrderDefault);
    } else {
      dgNumber = this.getIPNumber()[0];
      if (this.getIPNumber()[1] != 0) {
        dgNumber = dgNumber * this.getIPNumber()[1];
      }
      if (this.getIPNumber()[2] != 0) {
        dgNumber = dgNumber * this.getIPNumber()[2];
      }
    }
    for (int i = 1; i < dgNumber; i++) {
      elm.addDegeneration(elm.getDegenerations().get(0));
    }

    elm.setIntegrationOrder(this.getIPNumber());
  }

  /**
   * Initializes a fictitious element, creating new degenerations and
   * associating them with proper weights for the element stiffness matrix to be
   * correctly computed.
   * @param elm Fictitious element to be initiated
   */
  public void initFictitiousElement(ParametricElement elm) {

    double elmArea = ComputationalGeometry.getPolygonArea(elm.getVertices(), elm.getVertices().size());

    int k = 1;
    IntegrationPoint ip = new AreaGaussPoint();
    IntegrationPoint tip = new TriangularGaussPoint();

    for (int i = 0; i < elm.getIntegrationOrder()[0]; i++) {
      Representation repr = new Representation();
      INaturalCoords nc = new INaturalCoords();

      // case with 3 integration points
      if (this.getIPNumber()[0] == 3) {
        nc.setCsi1(tip.getCoord(elm.getIntegrationOrder()[0] - 1, (2 * i)));
        nc.setCsi2(tip.getCoord(elm.getIntegrationOrder()[0] - 1, (2 * i + 1)));
        repr.setWeight((tip.getWeight(elm.getIntegrationOrder()[0] - 1, i)) * elmArea);
      } else {
        nc.setCsi1(ip.getCoord(elm.getIntegrationOrder()[0] - 1, (3 * i)));
        nc.setCsi2(ip.getCoord(elm.getIntegrationOrder()[0] - 1, (3 * i + 1)));
        repr.setWeight((ip.getWeight(elm.getIntegrationOrder()[0] - 1, i)) * elmArea);
      }
      repr.setNaturalcoords(nc);

      repr.setAnalysisModel(this.getElementToRedefine().getAnalysisModel());
      
//      if (!(this.getElementToRedefine().getConstitutiveModel() instanceof LinearElasticConstModel)
//          || (this.previousDegenerations.get(0).getRepresentation().getConstitutiveVariables().containsKey("SDAMAGE"))) {
        if (!(((GFemElementDiscreteCrack) this.getElementToRedefine()).getPreviousCm() == null)) {
        repr.setCm(((GFemElementDiscreteCrack) this.getElementToRedefine()).getPreviousCm());
        repr.init();
        repr.getCm().init(repr.getPreviousVariables(), repr.getConstitutiveVariables(), repr.getAnalysisModel(), ((GFemElementDiscreteCrack) this.getElementToRedefine()).getPreviousMat());
        repr.setCm(this.previousDegenerations.get(0).getRepresentation().getCm());
      } else {

        repr.setCm(this.getElementToRedefine().getConstitutiveModel());
        repr.init();
        repr.getCm().init(repr.getPreviousVariables(), repr.getConstitutiveVariables(), repr.getAnalysisModel(), elm.getDegenerations().get(i).getMaterial());
      }

      (elm.getDegenerations().get(k - 1)).setRepresentation(repr);
      (elm.getDegenerations().get(k - 1)).setLabel("IP-" + k + "-" + elm.getLabel());
      k++;
    }
  }

  /**
   * Extrapolates non linear data from a list of previous degenerations to a new
   * degeneration
   */
  public void extrapolateNonLinearData() {

    double elmArea = ComputationalGeometry.getPolygonArea(this.getElementToRedefine().getVertices(), this.getElementToRedefine().getVertices().size());
    double dim = Math.sqrt(elmArea);
    
    // Storing data from the distribution function
    DistributionFunction distributionFunction = new GaussianDistribution();
//    DistributionFunction distributionFunction = new ConstantDistribution();
    distributionFunction.setConstant(1.0);
    distributionFunction.setDiml(dim);

    // Storing data on current degenerations
    ListIterator<Degeneration> currentDgnList = this.getElementToRedefine().getDegenerations().listIterator();
    while (currentDgnList.hasNext()) {
      Degeneration currentDgn = currentDgnList.next();
      double[] coords = currentDgn.getRepresentation().getNaturalcoords().toDouble();
      IVector v = this.getElementToRedefine().getCartesianPointCoords(coords);
      IPoint3d cartesianCoords = new IPoint3d(v.toDoubleArray());
      currentDgn.getRepresentation().setCartesianCoords(cartesianCoords);
      currentDgn.getRepresentation().setConstitutiveVariables(Degeneration.ALPHA_NUM_INTEGRATION, distributionFunction);
    }

    // Storing data on previous degenerations
    IMatrix cartesianNodalCoordsMatrix = this.getElementToRedefine().getLocalCartesianNodalCoordsMatrix();
    Shape shape = this.getElementToRedefine().getShape();
    ListIterator<Degeneration> previousDgnList = previousDegenerations.listIterator();
    while (previousDgnList.hasNext()) {
      Degeneration dgn = previousDgnList.next();
      double[] coords = dgn.getRepresentation().getNaturalcoords().toDouble();
      IVector v = this.getElementToRedefine().getCartesianPointCoords(coords);
      IPoint3d cartesianCoords = new IPoint3d(v.toDoubleArray());
      dgn.getRepresentation().setCartesianCoords(cartesianCoords);
      dgn.getRepresentation().setConstitutiveVariables(Degeneration.ALPHA_NUM_INTEGRATION, distributionFunction);
      double[] naturalCoords = dgn.getRepresentation().getNaturalcoords().toDouble();
      double weight = dgn.getRepresentation().getWeight();
      double jac = this.getElementToRedefine().getAnalysisModel().getJacobianTransformation(shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix), cartesianNodalCoordsMatrix);
      dgn.getRepresentation().setConstitutiveVariables(Degeneration.W, weight);
      dgn.getRepresentation().setConstitutiveVariables(Degeneration.J, jac);
    }

    // Getting degeneration average values
    for (int i = 0; i < this.getElementToRedefine().getDegenerations().size(); i++) {
      Degeneration dgn = this.getElementToRedefine().getDegenerations().get(i);
      UnifiedConstitutiveModelFilter filter;
      if (this.getElementToRedefine().getConstitutiveModel() instanceof LinearElasticConstModel) {
        filter = ((UnifiedConstitutiveModel) ((GFemElementDiscreteCrack) this.getElementToRedefine()).getPreviousCm()).getFilter();
      } else {
        filter = ((UnifiedConstitutiveModel) this.getElementToRedefine().getConstitutiveModel()).getFilter();
      }
      filter.getDegenerationAverageValues(dgn, previousDegenerations);
    }
    
    if (((GFemElementDiscreteCrack) this.getElementToRedefine()).isNotched()) {
      ((GFemElementDiscreteCrack) this.getElementToRedefine()).setProceedOnSubdivision(false);
    } else if (((GFemElementDiscreteCrack) this.getElementToRedefine()).isFullyDivided()) {
      ((GFemElementDiscreteCrack) this.getElementToRedefine()).setProceedOnSubdivision(false);
    }
  }

  /**
   * This methods orders the points of a side of an element intersected by a
   * crack, considering a convex polygon, by comparing the angles between
   * remaining vertices and a reference point. The goal here is to enable the
   * polygon area computation. For now, suitable only for T3 and Q4 elements.
   * @param vertexList list to be ordered
   * @return orderedList list of points ordered in a clock-wise or anti
   * clock-wise manner
   * 
   * Probably to be erased
   */

  public LinkedList<Vertex> orderPointsInACrackSide(LinkedList<Vertex> vertexList) {

    LinkedList<Vertex> orderedList = new LinkedList<Vertex>();

    // Setting crack points

    for (int i = 0; i < this.intersectionPoints.size(); i++) {
      orderedList.add(vertexList.get(i));
    }

    // Setting the next points -

    IPoint3d referencePoint = new IPoint3d(vertexList.get(this.intersectionPoints.size() - 1).getCoords().getX(), vertexList.get(this.intersectionPoints.size() - 1).getCoords().getY(),
        vertexList.get(this.intersectionPoints.size() - 1).getCoords().getZ());
    IPoint3d secondPoint;
    // ArrayList<Double> distances = new ArrayList<Double>();
    ArrayList<Double> angles = new ArrayList<Double>();

    // Only one element vertex

    if (vertexList.size() == this.intersectionPoints.size() + 1) {
      orderedList.add(vertexList.get(vertexList.size() - 1));
    } else {

      // Two element vertexes. Still to think how to generalize for more

      for (int i = this.intersectionPoints.size(); i < vertexList.size(); i++) {
        secondPoint = new IPoint3d(vertexList.get(i).getCoords().getX(), vertexList.get(i).getCoords().getY(), vertexList.get(i).getCoords().getZ());
        double angle = Math.atan2(secondPoint.getY() - referencePoint.getY(), secondPoint.getX() - referencePoint.getX());
        // double dist = referencePoint.distance(secondPoint);
        // distances.add(dist);
        angles.add(angle);
        if (i > this.intersectionPoints.size()) {
          if (angle > angles.get(0)) {
            orderedList.add(vertexList.get(i));
            orderedList.add(vertexList.get(i - 1));
          } else {
            orderedList.add(vertexList.get(i - 1));
            orderedList.add(vertexList.get(i));
          }
        }
      }
    }

    return orderedList;
  }

}
