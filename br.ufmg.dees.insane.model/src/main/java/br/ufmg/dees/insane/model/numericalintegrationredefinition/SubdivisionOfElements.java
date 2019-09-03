package br.ufmg.dees.insane.model.numericalintegrationredefinition;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.Delaunay;
import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.Triangulation;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.AreaGaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.numericalintegration.TriangularGaussPoint;

import java.util.LinkedList;
import java.util.ListIterator;

/**
 * A class representing a numerical integration strategy by subdivision of elements.
 * Can be used for elements which are splitted by a crack.
 * 
 * @author Bruna Caroline
 * @since April 2019 (04/04/2019)
 */
public class SubdivisionOfElements extends NumericalIntegrationRedefinition {

  /** List of vertices for triangulation on SIDE 1 of the crack. */
  private LinkedList<Vertex> nodesS1Crack;
  
  /** List of vertices for triangulation on SIDE 2 of the crack. */
  private LinkedList<Vertex> nodesS2Crack;
  
  /** List of vertices for triangulation on SIDE 3 of the crack. */
  private LinkedList<Vertex> nodesS3Crack;
  
  /** List of vertices for triangulation on SIDE 4 of the crack. */
  private LinkedList<Vertex> nodesS4Crack;
  
  /** Intersections points between crack and element edges. */
  private LinkedList<Vertex> intersectionPoints;
  
  /** Kink point (if it exists). */
  private IPoint3d kink;
  
  /**
   * The constructor of this class. 
   */
  public SubdivisionOfElements() {
  }
  
  @Override
  public void setup() {     
    
    // creating an auxiliary degeneration for copying essential data for new ones
    Degeneration auxDgn = this.getElementToRedefine().getDegenerations().get(0);
    
    // removing existing degenerations
    this.getElementToRedefine().getDegenerations().clear();
    
    fillIntersectionVertices();
    fillIncidenceVertices();
    fillTriangulationsData(auxDgn);
    System.out.println("REDEFINED element " + this.getElementToRedefine().getLabel());
  }
  
  /** 
   * Sets the intersection vertices between edges and the crack on the vertices list.
   */
  public void fillIntersectionVertices() {
    intersectionPoints = new LinkedList<Vertex>();
    
    int k = 1;
    ListIterator<NewLefmCrackGrowthByGfem> discList = ((GFemModel) this.getModel()).getDiscontinuitiesNewLefmCrack().listIterator(); 
    while (discList.hasNext()){
      NewLefmCrackGrowthByGfem discItem = discList.next();
      IPoint3d int1 = (IPoint3d) this.getElementToRedefine().getParametricElm().getElementValues(discItem.getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
      IPoint3d int2 = (IPoint3d) this.getElementToRedefine().getParametricElm().getElementValues(discItem.getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);
      if(int1 != null && ComputationalGeometry.isPointOnPolygon(int1, this.getElementToRedefine().getParametricElm().getVertices())) {
        Vertex intVertex = new Vertex();
        intVertex.setId("I-" + k);
        intVertex.setCoords(int1);
        intersectionPoints.add(intVertex);
        k++;
      }
      if(int2 != null && ComputationalGeometry.isPointOnPolygon(int2, this.getElementToRedefine().getParametricElm().getVertices())) {
        Vertex intVertex = new Vertex();
        intVertex.setId("I-" + k);
        intVertex.setCoords(int2);
        intersectionPoints.add(intVertex);
        k++;
      }
    }
    
    nodesS1Crack = new LinkedList<Vertex>();
    nodesS2Crack = new LinkedList<Vertex>();
    
    // Case 1: element without kink, 2 sides
    if(!this.getElementToRedefine().isKinkInside()) {
      
      // storing nodes to triangulation on each side
      nodesS1Crack.addAll(intersectionPoints);  
      nodesS2Crack.addAll(intersectionPoints);     
    } 
    
    // Case 2: element with kink, 4 sides
    else {
      
      nodesS3Crack = new LinkedList<Vertex>();
      nodesS4Crack = new LinkedList<Vertex>();
      
      nodesS1Crack.clear();
      nodesS2Crack.clear();     
      
      // storing kink vertex
      kink = (IPoint3d) this.getElementToRedefine().getParametricElm().getElementValues(NewLefmCrackGrowthByGfem.ELM_KINK_POINT);
      Vertex kinkVertex = new Vertex();
      kinkVertex.setId("Kink");
      kinkVertex.setCoords(kink);
      
      // getting other intersections
      Vertex int1ExtVertex = new Vertex();
      Vertex int2ExtVertex = new Vertex();
      
      IPoint3d pIni = new IPoint3d();
      IPoint3d pFin = new IPoint3d();
      int m = 1;
      IPoint3d extensionPoint = new IPoint3d();
      Vertex int1 = intersectionPoints.get(0);
      Vertex int2 = intersectionPoints.get(1);
      IPoint3d int1Point = int1.getCoords();
      IPoint3d int2Point = int2.getCoords();
      
      for (int j = 0; j < this.getElementToRedefine().getIncidence().size(); j++) {
        pIni = this.getElementToRedefine().getParametricElm().getIncidence().get(j).getNode().getPoint();
        if ((j + 1) != this.getElementToRedefine().getParametricElm().getIncidence().size()) {
          pFin = this.getElementToRedefine().getParametricElm().getIncidence().get(j + 1).getNode().getPoint();
        } else {
          pFin = this.getElementToRedefine().getParametricElm().getIncidence().get(0).getNode().getPoint();
        }
        extensionPoint = ComputationalGeometry.intersectionIncludingExtension(kink, int1Point, pIni, pFin);
        
        if(! (extensionPoint == null) && !extensionPoint.isTheSame(int1Point) && ComputationalGeometry.isPointOnStraightLine(extensionPoint, pIni, pFin)) {  
          int1ExtVertex.setCoords(extensionPoint);
          int1ExtVertex.setId("IE-" + m);
          m++;
          break;
        }
      }
      
      for (int j = 0; j < this.getElementToRedefine().getIncidence().size(); j++) {
        pIni = this.getElementToRedefine().getParametricElm().getIncidence().get(j).getNode().getPoint();
        if ((j + 1) != this.getElementToRedefine().getParametricElm().getIncidence().size()) {
          pFin = this.getElementToRedefine().getParametricElm().getIncidence().get(j + 1).getNode().getPoint();
        } else {
          pFin = this.getElementToRedefine().getParametricElm().getIncidence().get(0).getNode().getPoint();
        }
        extensionPoint = ComputationalGeometry.intersectionIncludingExtension(kink, int2Point, pIni, pFin);
        
        if(! (extensionPoint == null) && !extensionPoint.isTheSame(int2Point) && ComputationalGeometry.isPointOnStraightLine(extensionPoint, pIni, pFin)) {  
          int2ExtVertex.setCoords(extensionPoint);
          int2ExtVertex.setId("IE-" + m);
          m++;
          break;
        }
      }
      
      // storing nodes to triangulation on each side
      if(ComputationalGeometry.isPointRight(kink, int1Point, int2Point)) {
        nodesS1Crack.add(int2ExtVertex);
        nodesS1Crack.add(int1ExtVertex);
        nodesS1Crack.add(kinkVertex);
        
        nodesS2Crack.add(int1ExtVertex);
        nodesS2Crack.add(int2);
        nodesS2Crack.add(kinkVertex);
        
        nodesS3Crack.add(int2);
        nodesS3Crack.add(int1);
        nodesS3Crack.add(kinkVertex);
        
        nodesS4Crack.add(int1);
        nodesS4Crack.add(int2ExtVertex);
        nodesS4Crack.add(kinkVertex);
      } else {
        nodesS1Crack.add(int1);
        nodesS1Crack.add(int2);
        nodesS1Crack.add(kinkVertex);
        
        nodesS2Crack.add(int2);
        nodesS2Crack.add(int1ExtVertex);
        nodesS2Crack.add(kinkVertex);
        
        nodesS3Crack.add(int1ExtVertex);
        nodesS3Crack.add(int2ExtVertex);
        nodesS3Crack.add(kinkVertex);
        
        nodesS4Crack.add(int2ExtVertex);
        nodesS4Crack.add(int1);
        nodesS4Crack.add(kinkVertex);
      }
    }
  }
  
  /** 
   * Sets the incidence vertices for each triangulation (both sides of the crack) 
   * on the vertices list.
   */
  public void fillIncidenceVertices() {
    for(int i=0; i<this.getElementToRedefine().getParametricElm().getIncidence().size(); i++) {
      Node node = this.getElementToRedefine().getParametricElm().getIncidence().get(i).getNode();
      Vertex elmNode = new Vertex();
      double [] coords = new double [3];
      coords[0] = node.getPoint().getX();
      coords[1] = node.getPoint().getY();
      coords[2] = node.getPoint().getZ();
      elmNode.setCoords(coords);
      elmNode.setId(node.getLabel());
       
      // verifying which side of the discontinuity the element node is
      // Case 1: element without kink
      if(!this.getElementToRedefine().isKinkInside()) {
        if(ComputationalGeometry.isPointRight(elmNode.getCoords(), intersectionPoints.getFirst().getCoords(), intersectionPoints.getLast().getCoords())) {
          nodesS1Crack.add(elmNode);
        }else {
          nodesS2Crack.add(elmNode);
        }
      } 
      
      // Case 2: element with kink
      else {
        Vertex int1Vertex = intersectionPoints.get(0);
        IPoint3d int1 = int1Vertex.getCoords();
        Vertex int2Vertex = intersectionPoints.get(1);
        IPoint3d int2 = int2Vertex.getCoords();
        
        if(ComputationalGeometry.isPointRight(kink, int1, int2)) {
          if(ComputationalGeometry.isPointRight(node, int1, kink) && ComputationalGeometry.isPointRight(node, kink, int2)) {
            nodesS1Crack.add(elmNode);
          } else if(!ComputationalGeometry.isPointRight(node, int1, kink) && ComputationalGeometry.isPointRight(node, kink, int2)){
            nodesS2Crack.add(elmNode);
          } else if(ComputationalGeometry.isPointRight(node, int1, kink) && !ComputationalGeometry.isPointRight(node, kink, int2)) {
            nodesS4Crack.add(elmNode);
          } else if(!ComputationalGeometry.isPointRight(node, int1, kink) && !ComputationalGeometry.isPointRight(node, kink, int2)) {
            nodesS3Crack.add(elmNode);
          }
        } else {
          if(ComputationalGeometry.isPointRight(node, int1, kink) && ComputationalGeometry.isPointRight(node, kink, int2)) {
            nodesS1Crack.add(elmNode);
          } else if(!ComputationalGeometry.isPointRight(node, int1, kink) && ComputationalGeometry.isPointRight(node, kink, int2)){
            nodesS4Crack.add(elmNode);
          } else if(ComputationalGeometry.isPointRight(node, int1, kink) && !ComputationalGeometry.isPointRight(node, kink, int2)) {
            nodesS2Crack.add(elmNode);
          } else if(!ComputationalGeometry.isPointRight(node, int1, kink) && !ComputationalGeometry.isPointRight(node, kink, int2)) {
            nodesS3Crack.add(elmNode);
          }
        }
      }
    }
  }
  
  /** Sets triangulation data for elements with and without a kink inside.
   * @param auxDgn Auxiliary degeneration
   */
  public void fillTriangulationsData(Degeneration auxDgn) {
    int k = 1;
    
    fillTriangulation(k, nodesS1Crack, auxDgn);
    k++;
    fillTriangulation(k, nodesS2Crack, auxDgn);
    k++;
    
    // Case 2: element with kink
    if(this.getElementToRedefine().isKinkInside()) {
      fillTriangulation(k, nodesS3Crack, auxDgn);
      k++;
      fillTriangulation(k, nodesS4Crack, auxDgn);
      k++;
    }
  }
  
  /** Computes the triangulation from a vertices list and stores data on a half edge data structure.
   * @param numberOfTriangulation Number ID of the triangulation
   * @param nodesToTriangulation List of nodes to triangulation
   * @param auxDgn Auxiliary degeneration
   */
  public void fillTriangulation(int numberOfTriangulation, LinkedList<Vertex> nodesToTriangulation, Degeneration auxDgn){   
    Triangulation triangulation = new Triangulation(nodesToTriangulation);
    Delaunay delaunay = new Delaunay(nodesToTriangulation);
    triangulation.setDelaunay(delaunay);
    triangulation.compute();
    triangulation.fillHalfEdge();
    triangulation.getHalfEdge().setId("S" + numberOfTriangulation);
    //System.out.println(triangulation.getHalfEdge().getSummary());
    
    createFictitiousElements(triangulation, auxDgn);
  }
  
  /**
   * Creates fictitious elements from faces stored in the half edge data structure, obtained
   * from triangulation method. The aim of this method is to access the natural coordinates
   * from the element.
   * 
   * All fictitious elements are triangular, according to the proposal of the subdivision 
   * of elements strategy.
   * @param triangulation Triangulation
   * @param auxDgn Auxiliary degeneration
   */
  public void createFictitiousElements(Triangulation triangulation, Degeneration auxDgn) {
    
    for(int i=0; i < triangulation.getHalfEdge().getFacesList().size(); i++) {
      Face face = triangulation.getHalfEdge().getFacesList().get(i); 
      ParametricElement fictitiousElm = new Triangular();
      Shape shp = new T3();
      fictitiousElm.setShape(shp);
      fictitiousElm.setLabel(face.getId() + "-" + triangulation.getHalfEdge().getId());
      fictitiousElm.setAnalysisModel(this.getElementToRedefine().getAnalysisModel());
      
      // associating vertices to element nodes
      for (int j=0; j < triangulation.getHalfEdge().getVertices(face).size(); j++) {
        Node node = new Node();
        Vertex vertex = triangulation.getHalfEdge().getVertices(face).get(j);
        node.setPoint(vertex.getCoords());
        node.setLabel(vertex.getId());
        fictitiousElm.addNode(node);
      }
      
      // initializing a fictitious element
      initFictitiousDegenerations(fictitiousElm, auxDgn);
      initFictitiousElement(fictitiousElm, auxDgn);    
      
      // changing fictitious natural coordinates to element natural coordinates
      for (int k=0; k<fictitiousElm.getDegenerations().size(); k++) {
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
  
  /** Sets the integration order and initialize the correct degenerations
   * Default integration order for mapping method: 2 x 2 Gauss points
   * @param elm Fictitious element that has its degenerations initialized
   * @param auxDgn auxiliary degeneration to provide its previous properties
   */
  public void initFictitiousDegenerations(ParametricElement elm, Degeneration auxDgn) {
    elm.addDegeneration(auxDgn);
    int dgNumber = 0;   
    if(this.getIPNumber() == null) {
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
    // Element with kink inside
    if(this.getElementToRedefine().isKinkInside()) {
      dgNumber = 6;
    }
    for (int i = 1; i < dgNumber; i++) {
      elm.addDegeneration(elm.getDegenerations().get(0));
    }
    
    elm.setIntegrationOrder(this.getIPNumber());
  }
  
  /** Initializes a fictitious element, creating new degenerations and associating them
   * with proper weights for the element stiffness matrix to be correctly computed.
   * @param elm Fictitious element to be initiated
   * @param auxDgn Auxiliary degeneration
   */
  public void initFictitiousElement(ParametricElement elm, Degeneration auxDgn) {   
    
    double elmNaturalArea = this.getNaturalArea(elm);
    
    int k = 1;
    IntegrationPoint ip = new AreaGaussPoint();
    IntegrationPoint tip = new TriangularGaussPoint();
        
    int ipNumber = elm.getIntegrationOrder()[0];
    
    // Element with kink inside
    if(this.getElementToRedefine().isKinkInside()) {
      ipNumber = 6;
    }
    for (int i = 0; i < ipNumber; i++) {
      Representation repr = new Representation();
      INaturalCoords nc = new INaturalCoords();
      
      // case with 3 integration points
      if(ipNumber == 3) {
        nc.setCsi1(tip.getCoord(ipNumber - 1, (2 * i)));
        nc.setCsi2(tip.getCoord(ipNumber - 1, (2 * i + 1)));
        repr.setWeight((tip.getWeight(ipNumber - 1, i)) * elmNaturalArea);
      } else {
      nc.setCsi1(ip.getCoord(ipNumber - 1, (3 * i)));
      nc.setCsi2(ip.getCoord(ipNumber - 1, (3 * i + 1)));
      repr.setWeight((ip.getWeight(ipNumber - 1, i)) * elmNaturalArea);
      }
      repr.setNaturalcoords(nc);
      
      repr.setAnalysisModel(this.getElementToRedefine().getAnalysisModel());
      repr.setCm(this.getElementToRedefine().getConstitutiveModel());
      repr.init();
      repr.getCm().init(repr.getPreviousVariables(), repr.getConstitutiveVariables(), repr.getAnalysisModel(),
          elm.getDegenerations().get(i).getMaterial());   
      
      (elm.getDegenerations().get(k - 1)).setRepresentation(repr);
      (elm.getDegenerations().get(k - 1)).setLabel("IP-" + k + "-" +elm.getLabel());
      k++;
    }
  }
  
  /** Returns the natural area of a given fictitious element (face).
   * @param elm Element to have its area calculated
   * @return area
   */
  public double getNaturalArea(Element elm) {
    double area = 0.0;
    LinkedList<Vertex> verticesNaturalCoords = new LinkedList<Vertex>();

    for (int i=0; i < elm.getIncidence().size(); i++) {
      Node node = elm.getIncidence().get(i).getNode();
      Vertex vertex = new Vertex();
      IPoint3d naturalCoordsGlobal = this.getElementToRedefine().getNaturalCoords(node.getPoint());     
      vertex.setCoords(naturalCoordsGlobal);
      verticesNaturalCoords.add(vertex);
    }
    area = ComputationalGeometry.getPolygonArea(verticesNaturalCoords, elm.getVertices().size());
  
    return area;
  }
}
