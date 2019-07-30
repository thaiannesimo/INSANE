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

  /** List of vertices for triangulation above the crack. */
  private LinkedList<Vertex> nodesAboveCrack;
  
  /** List of vertices for triangulation below the crack. */
  private LinkedList<Vertex> nodesBelowCrack;
  
  /** Intersections points between crack and element edges. */
  private LinkedList<Vertex> intersectionPoints;
  
  /** Triangulation above the crack*/
  private Triangulation triangulationAbove;
  
  /** Triangulation below the crack*/
  private Triangulation triangulationBelow;
  
  /**
   * The constructor of this class. 
   */
  public SubdivisionOfElements() {
  }
  
  @Override
  public void setup() { 
    
    fillIntersectionVertices();
    if(this.getElementToRedefine().isKinkInside()) {
      fillKinkVertex();
    }
    fillIncidenceVertices();
    fillTriangulationAbove();
    fillTriangulationBelow();
    getElementToRedefine().setRedefined(true);
    System.out.println("Set REDEFINED on element " + this.getElementToRedefine().getLabel());
    createFictitiousElements();
  }
  
  /** 
   * Sets the intersection vertices between edges and the crack on the vertices list.
   */
  public void fillIntersectionVertices() {
    intersectionPoints = new LinkedList<Vertex>();
    nodesAboveCrack = new LinkedList<Vertex>();
    nodesBelowCrack = new LinkedList<Vertex>();
    
    //IPoint3d firstCrackPoint = new IPoint3d();
    //IPoint3d lastCrackPoint = new IPoint3d();
    
    // getting first and last point of the discontinuity corresponding to this element
    //ListIterator<NewLefmCrackGrowthByGfem> disc = ((GFemModel) this.getModel()).getDiscontinuitiesNewLefmCrack().listIterator(); 
    //while (disc.hasNext()){
     // NewLefmCrackGrowthByGfem discItem = disc.next();
      //ListIterator<Element> elmList = discItem.getElemDiscontinuity().listIterator();
      //while(elmList.hasNext()) {
        //Element elmWithDisc = elmList.next();
        //Element pElm = elmWithDisc.getParametricElm();
        //if(pElm.getLabel().equals(this.getElementToRedefine().getLabel())) {
          //firstCrackPoint = discItem.getFirstPoint();
          //lastCrackPoint = discItem.getLastPoint();   
        //}
      //}
    //}
    int k = 1;
    ListIterator<NewLefmCrackGrowthByGfem> disc1 = ((GFemModel) this.getModel()).getDiscontinuitiesNewLefmCrack().listIterator(); 
    while (disc1.hasNext()){
      NewLefmCrackGrowthByGfem discItem1 = disc1.next();
      IPoint3d int1 = (IPoint3d) this.getElementToRedefine().getParametricElm().getElementValues(discItem1.getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
      IPoint3d int2 = (IPoint3d) this.getElementToRedefine().getParametricElm().getElementValues(discItem1.getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);
      if(int1 != null && ComputationalGeometry.isPointOnPolygon(int1, this.getElementToRedefine().getParametricElm().getVertices())) {
        Vertex intersectionVertex = new Vertex();
        intersectionVertex.setId("I-" + k);
        intersectionVertex.setCoords(int1);
        intersectionPoints.add(intersectionVertex);
        k++;
      }
      if(int2 != null && ComputationalGeometry.isPointOnPolygon(int2, this.getElementToRedefine().getParametricElm().getVertices())) {
        Vertex intersectionVertex = new Vertex();
        intersectionVertex.setId("I-" + k);
        intersectionVertex.setCoords(int2);
        intersectionPoints.add(intersectionVertex);
        k++;
      }
    }

    // getting element edges
    //int k = 1;
    //IPoint3d pIni = new IPoint3d();
    //IPoint3d pFin = new IPoint3d();
    
    //for (int j = 0; j < this.getElementToRedefine().getIncidence().size(); j++) {
      //pIni = this.getElementToRedefine().getParametricElm().getIncidence().get(j).getNode().getPoint();
      //if ((j + 1) != this.getElementToRedefine().getParametricElm().getIncidence().size()) {
        //pFin = this.getElementToRedefine().getParametricElm().getIncidence().get(j + 1).getNode().getPoint();
      //} else {
        //pFin = this.getElementToRedefine().getParametricElm().getIncidence().get(0).getNode().getPoint();
      //}

      // verifying if the crack intersects the edge
      //if(ComputationalGeometry.intersects(pIni, pFin, firstCrackPoint, lastCrackPoint)
          //|| ComputationalGeometry.isPointOnStraightLine(firstCrackPoint, pIni, pFin)
          //|| ComputationalGeometry.isPointOnStraightLine(lastCrackPoint, pIni, pFin)) {  
        //IPoint3d intersection = ComputationalGeometry.intersectionIncludingExtension(pIni, pFin, firstCrackPoint, lastCrackPoint);
        //Vertex intersectionVertex = new Vertex();
        //intersectionVertex.setId("I-" + k);
        //intersectionVertex.setCoords(intersection);
        //intersectionPoints.add(intersectionVertex);
        //k++;
      //}
    //}
    
    // adding intersections points to nodes to triangulation above and below the crack
    nodesAboveCrack.addAll(intersectionPoints);  
    nodesBelowCrack.addAll(intersectionPoints);
  }
  
  /**
   * Sets the kink vertex that lies inside the element.
   */
  public void fillKinkVertex() {
    IPoint3d kink = (IPoint3d) this.getElementToRedefine().getParametricElm().getElementValues(NewLefmCrackGrowthByGfem.ELM_KINK_POINT);
    Vertex kinkVertex = new Vertex();
    kinkVertex.setId("Kink");
    kinkVertex.setCoords(kink);
    
    nodesAboveCrack.add(kinkVertex);
    nodesBelowCrack.add(kinkVertex);
  }
  
  /** 
   * Sets the incidence vertices for each triangulation (above and below the crack) 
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
      
      // verifying if the element node is above or below the discontinuity
      if(ComputationalGeometry.isPointAboveLine(elmNode.getCoords(), intersectionPoints.getFirst().getCoords(), intersectionPoints.getLast().getCoords())) {
        nodesAboveCrack.add(elmNode);
      }else {
        nodesBelowCrack.add(elmNode);
      }
    }
    //Vertex elm1A = new Vertex();
    //elm1A = nodesAboveCrack.get(2);
    //Vertex elm2A = new Vertex();
    //elm2A = nodesAboveCrack.get(1);
    //Vertex elm3A = new Vertex();
    //elm3A = nodesAboveCrack.get(3);
    //nodesAboveCrack.remove(3);
    //nodesAboveCrack.remove(2);
    //nodesAboveCrack.remove(1);
    //nodesAboveCrack.add(elm1A);
    //nodesAboveCrack.add(elm2A);
    //nodesAboveCrack.add(elm3A);
    
    //Vertex elm1B = new Vertex();
    //elm1B = nodesBelowCrack.get(2);
    //Vertex elm2B = new Vertex();
    //elm2B = nodesBelowCrack.get(1);
    //Vertex elm3B = new Vertex();
    //elm3B = nodesBelowCrack.get(3);
    //nodesBelowCrack.remove(3);
    //nodesBelowCrack.remove(2);
    //nodesBelowCrack.remove(1);
    //nodesBelowCrack.add(elm1B);
    //nodesBelowCrack.add(elm2B);
    //nodesBelowCrack.add(elm3B);
  }
  
  /** 
   * Sets the barycentre of each polygon (above and below the crack) on the
   * vertices list.
   */
  public void fillBarycentreVertices() {
    Vertex barycentreAboveCrack = ComputationalGeometry.barycentre(nodesAboveCrack);
    nodesAboveCrack.add(barycentreAboveCrack);
    Vertex barycentreBelowCrack = ComputationalGeometry.barycentre(nodesBelowCrack);
    nodesBelowCrack.add(barycentreBelowCrack);
  }
  
  /** Computes the triangulation ABOVE the crack from a vertices list and stores data on a 
   * half edge data structure.
   */
  public void fillTriangulationAbove(){   
    triangulationAbove = new Triangulation(nodesAboveCrack);
    Delaunay delaunay = new Delaunay(nodesAboveCrack);
    triangulationAbove.setDelaunay(delaunay);
    triangulationAbove.compute();
    triangulationAbove.fillHalfEdge();    
    triangulationAbove.getHalfEdge().setId("HE-AboveCrack");
    triangulationAbove.getHalfEdge().getSummary();
  }
  
  /** Computes the triangulation BELOW the crack from a vertices list and stores data on a 
   * half edge data structure.
   */
  public void fillTriangulationBelow(){   
    triangulationBelow = new Triangulation(nodesBelowCrack);
    Delaunay delaunay = new Delaunay(nodesBelowCrack);
    triangulationBelow.setDelaunay(delaunay);
    triangulationBelow.compute();
    triangulationBelow.fillHalfEdge();
    triangulationBelow.getHalfEdge().setId("HE-BelowCrack");
    triangulationBelow.getHalfEdge().getSummary();
  }
  
  /**
   * Creates fictitious elements from faces stored in the half edge data structure, obtained
   * from triangulation method. The aim of this method is to access the natural coordinates
   * from the element.
   * 
   * All fictitious elements are triangular, according to the proposal of the subdivision 
   * of elements strategy.
   */
  public void createFictitiousElements() {

    // creating an auxiliary degeneration for copying essential data for new ones
    Degeneration auxDgn = this.getElementToRedefine().getDegenerations().get(0);
    
    // removing existing degenerations
    this.getElementToRedefine().getDegenerations().clear();
    
    // CREATING FICTITIOUS ELEMENTS ABOVE CRACK
    for(int i=0; i < triangulationAbove.getHalfEdge().getFacesList().size(); i++) {
      Face face = triangulationAbove.getHalfEdge().getFacesList().get(i); 
      ParametricElement fictitiousElm = new Triangular();
      Shape shp = new T3();
      fictitiousElm.setShape(shp);
      fictitiousElm.setLabel(face.getId() + "-A");
      fictitiousElm.setAnalysisModel(this.getElementToRedefine().getAnalysisModel());
      
      // associating vertices to element nodes
      for (int j=0; j < triangulationAbove.getHalfEdge().getVertices(face).size(); j++) {
        Node node = new Node();
        Vertex vertex = triangulationAbove.getHalfEdge().getVertices(face).get(j);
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
    
    // CREATING FICTITIOUS ELEMENT BELOW CRACK
    for(int i=0; i < triangulationBelow.getHalfEdge().getFacesList().size(); i++) {
      Face face = triangulationBelow.getHalfEdge().getFacesList().get(i); 
      ParametricElement elm = new Triangular();
      Shape shp = new T3();
      elm.setShape(shp);
      elm.setLabel(face.getId() + "-B");
      elm.setAnalysisModel(this.getElementToRedefine().getAnalysisModel());
      
      // associating vertices to element nodes
      for (int j=0; j < triangulationBelow.getHalfEdge().getVertices(face).size(); j++) {
        Node node = new Node();
        Vertex vertex = triangulationBelow.getHalfEdge().getVertices(face).get(j);
        node.setPoint(vertex.getCoords());
        node.setLabel(vertex.getId());
        elm.addNode(node);
      }
      
      // initializing a fictitious element
      initFictitiousDegenerations(elm, auxDgn);
      initFictitiousElement(elm, auxDgn);   
      
      // changing fictitious natural coordinates to element natural coordinates
      for (int k=0; k<elm.getDegenerations().size(); k++) {
        Degeneration dgn = elm.getDegenerations().get(k);
        
        double[] dgnNaturalCoords = dgn.getRepresentation().getNaturalcoords().toDouble();
        IVector dgnCartesianCoordsVec = elm.getCartesianPointCoords(dgnNaturalCoords);
        IPoint3d dgnCartesianCoords = new IPoint3d(dgnCartesianCoordsVec.toDoubleArray());
        INaturalCoords dgnNaturalCoordsGlobal = this.getElementToRedefine().getNaturalCoords2(dgnCartesianCoords);
        // setting new natural coordinates
        dgn.getRepresentation().setNaturalcoords(dgnNaturalCoordsGlobal);
        // adding to real element degenerations
        this.getElementToRedefine().addDegeneration(dgn);
      }
    }
    
  }
  
  /** Initializes a fictitious element, creating new degenerations and associating them
   * with proper weights for the element stiffness matrix to be correctly computed.
   * @param elm Fictitious element to be initiated
   */
  public void initFictitiousElement(ParametricElement elm, Degeneration auxDgn) {   
    
    double elmNaturalArea = this.getNaturalArea(elm);
    
    int k = 1;
    IntegrationPoint ip = new AreaGaussPoint();
    IntegrationPoint tip = new TriangularGaussPoint();
        
    for (int i = 0; i < elm.getIntegrationOrder()[0]; i++) {
      Representation repr = new Representation();
      INaturalCoords nc = new INaturalCoords();
      
      // case with 3 integration points
      if(this.getIPNumber()[0] == 3) {
        nc.setCsi1(tip.getCoord(elm.getIntegrationOrder()[0] - 1, (2 * i)));
        nc.setCsi2(tip.getCoord(elm.getIntegrationOrder()[0] - 1, (2 * i + 1)));
        repr.setWeight((tip.getWeight(elm.getIntegrationOrder()[0] - 1, i)) * elmNaturalArea);
      } else {
      nc.setCsi1(ip.getCoord(elm.getIntegrationOrder()[0] - 1, (3 * i)));
      nc.setCsi2(ip.getCoord(elm.getIntegrationOrder()[0] - 1, (3 * i + 1)));
      repr.setWeight((ip.getWeight(elm.getIntegrationOrder()[0] - 1, i)) * elmNaturalArea);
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
    for (int i = 1; i < dgNumber; i++) {
      elm.addDegeneration(elm.getDegenerations().get(0));
    }
    
    elm.setIntegrationOrder(this.getIPNumber());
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
