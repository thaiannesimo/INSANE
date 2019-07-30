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
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.numericalintegration.PolarMappingGaussPoint;

import java.util.LinkedList;
import java.util.ListIterator;

/**
 * A class representing a numerical integration strategy by subdivision of elements and
 * mapping of the integration points.
 * Can be used for elements which contains a crack tip in its interior.
 * 
 * @author Bruna Caroline
 * @since April 2019 (04/04/2019)
 */
public class MappingAndSubdivisionOfElements extends NumericalIntegrationRedefinition{

  /** List of vertices for triangulation. */
  private LinkedList<Vertex> verticesList;
  
  /** Triangulation. */
  private Triangulation triangulation;
  
  /**
   * The constructor of this class. 
   */
  public MappingAndSubdivisionOfElements() {
    
  }

  @Override
  public void setup() {
    verticesList = new LinkedList<Vertex>();
    
    fillIncidenceVertices();
    fillIntersectionVertices();
    fillTriangulation();
    createFictitiousElements(); 
    System.out.println("REDEFINED crack tip NUMINT on element " + this.getElementToRedefine().getLabel());
  }
  
  /** 
   * Sets the intersection vertices between edges and the crack on the vertices list.
   */
  public void fillIntersectionVertices() {
    IPoint3d crackTip = new IPoint3d();
    Vertex crackTipVertex = new Vertex();
    IPoint3d intersectionPoint = new IPoint3d();
    Vertex crackIntersectionVertex = new Vertex();
    IPoint3d firstCrackPoint = new IPoint3d();
    IPoint3d lastCrackPoint = new IPoint3d();
    
    // getting first and last point of the discontinuity corresponding to this element
    ListIterator<NewLefmCrackGrowthByGfem> disc = ((GFemModel) this.getModel()).getDiscontinuitiesNewLefmCrack().listIterator(); 
    while (disc.hasNext()){
      NewLefmCrackGrowthByGfem discItem = disc.next();
      ListIterator<Element> elmList = discItem.getElemDiscontinuity().listIterator();
      while(elmList.hasNext()) {
        Element elmWithDisc = elmList.next();
        Element pElm = elmWithDisc.getParametricElm();
        if(pElm.getLabel().equals(this.getElementToRedefine().getLabel())) {
          firstCrackPoint = discItem.getFirstPoint();
          lastCrackPoint = discItem.getLastPoint();
        }
      }
    }
    
    if(ComputationalGeometry.isPointInPolygon(firstCrackPoint, this.getElementToRedefine().getParametricElm().getIncidence())) {
      crackTip = firstCrackPoint;
    } else {
      crackTip = lastCrackPoint;
    }
    crackTipVertex.setCoords(crackTip);
    crackTipVertex.setId("CrackTip");
    verticesList.add(crackTipVertex);        
    
    // getting element edges
    IPoint3d pIni = new IPoint3d();
    IPoint3d pFin = new IPoint3d();

    for (int j = 0; j < this.getElementToRedefine().getIncidence().size(); j++) {
      pIni = this.getElementToRedefine().getParametricElm().getIncidence().get(j).getNode().getPoint();
      if ((j + 1) != this.getElementToRedefine().getParametricElm().getIncidence().size()) {
        pFin = this.getElementToRedefine().getParametricElm().getIncidence().get(j + 1).getNode().getPoint();
      } else {
        pFin = this.getElementToRedefine().getParametricElm().getIncidence().get(0).getNode().getPoint();
      }

      // verifying if the crack intersects the edge
      if(ComputationalGeometry.intersects(pIni, pFin, firstCrackPoint, lastCrackPoint)
          || ComputationalGeometry.isPointOnStraightLine(firstCrackPoint, pIni, pFin)
          || ComputationalGeometry.isPointOnStraightLine(lastCrackPoint, pIni, pFin)) {  
        intersectionPoint = ComputationalGeometry.intersectionIncludingExtension(pIni, pFin, firstCrackPoint, lastCrackPoint);
        crackIntersectionVertex.setId("CrackIntersection");
        crackIntersectionVertex.setCoords(intersectionPoint);
        verticesList.add(crackIntersectionVertex);
      }
    }
    
    IPoint3d crackExtensionPoint = new IPoint3d();
    Vertex crackExtensionVertex = new Vertex();
    
    // getting element edges
    for (int j = 0; j < this.getElementToRedefine().getIncidence().size(); j++) {
      pIni = this.getElementToRedefine().getParametricElm().getIncidence().get(j).getNode().getPoint();
      if ((j + 1) != this.getElementToRedefine().getParametricElm().getIncidence().size()) {
        pFin = this.getElementToRedefine().getParametricElm().getIncidence().get(j + 1).getNode().getPoint();
      } else {
        pFin = this.getElementToRedefine().getParametricElm().getIncidence().get(0).getNode().getPoint();
      }
      
      // getting crack extension point
      crackExtensionPoint = ComputationalGeometry.intersectionIncludingExtension(crackTip, intersectionPoint, pIni, pFin);
      
      // verifying if there is an intersection and if this intersection is already stored
      if((! (crackExtensionPoint == null)) && !crackExtensionPoint.isTheSame(intersectionPoint) ) {
        crackExtensionVertex.setCoords(crackExtensionPoint);
        crackExtensionVertex.setId("CrackExtension");
        verticesList.add(crackExtensionVertex);
        break;
      }
    }
  }

  
  /** 
   * Sets the incidence vertices for the triangulation on the vertices list.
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
      verticesList.add(elmNode);
    }
  }
  
  /** Computes the triangulation from a vertices list and stores data on a half edge data structure.
   */
  public void fillTriangulation(){   
    triangulation = new Triangulation(verticesList);
    Delaunay delaunay = new Delaunay(verticesList);
    triangulation.setDelaunay(delaunay);
    triangulation.compute();
    triangulation.fillHalfEdge();
    triangulation.getHalfEdge().getSummary();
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
   
    for(int i=0; i < triangulation.getHalfEdge().getFacesList().size(); i++) {
      Face face = triangulation.getHalfEdge().getFacesList().get(i); 
      ParametricElement elm = new Triangular();
      Shape shp = new T3();
      elm.setShape(shp);
      elm.setLabel(face.getId());
      elm.setAnalysisModel(this.getElementToRedefine().getAnalysisModel());
      
      // associating vertices to element nodes
      for (int j=0; j < triangulation.getHalfEdge().getVertices(face).size(); j++) {
        Node node = new Node();
        Vertex vertex = triangulation.getHalfEdge().getVertices(face).get(j);
        node.setPoint(vertex.getCoords());
        node.setLabel(vertex.getId());
        elm.addNode(node);
      }
      
      // initializing a fictitious element
      initFictitiousDegenerations(elm, auxDgn);
      initFictitiousElement(elm);  
      
      // changing fictitious natural coordinates to element natural coordinates
      for (int k=0; k<elm.getDegenerations().size(); k++) {
        Degeneration dgn = elm.getDegenerations().get(k);
 
        double[] dgnNaturalCoords = dgn.getRepresentation().getNaturalcoords().toDouble();
        IVector dgnCartesianCoordsVec = elm.getCartesianPointCoords(dgnNaturalCoords);
        IPoint3d dngCartesianCoords = new IPoint3d(dgnCartesianCoordsVec.toDoubleArray());       
        INaturalCoords dgnNaturalCoordsGlobal = this.getElementToRedefine().getNaturalCoords2(dngCartesianCoords);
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
  public void initFictitiousElement(ParametricElement elm) {
    
    double elmNaturalArea = this.getNaturalArea(elm);

    int k = 1;
    IntegrationPoint ip = new PolarMappingGaussPoint();
    int intNumber = elm.getIntegrationOrder()[0]*elm.getIntegrationOrder()[1];
    for (int i = 0; i < intNumber; i++) {
        Representation repr = new Representation();
        INaturalCoords nc = new INaturalCoords();
        nc.setCsi1(ip.getCoord(intNumber - 1, (2 * i)));
        nc.setCsi2(ip.getCoord(intNumber - 1, (2 * i +1)));
        repr.setNaturalcoords(nc);
        repr.setWeight(ip.getWeight(intNumber - 1, i) * elmNaturalArea);
        repr.setAnalysisModel(this.getElementToRedefine().getAnalysisModel());
        repr.setCm(this.getElementToRedefine().getConstitutiveModel());
        // initializing hash maps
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
      integrationOrderDefault[0] = 6;
      integrationOrderDefault[1] = 6;
      dgNumber = integrationOrderDefault[0] * integrationOrderDefault[1];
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
