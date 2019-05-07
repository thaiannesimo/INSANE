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
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;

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
  
  /** Intersection vertex between crack and element edges. */
  private LinkedList<Vertex> intersectionVertices;
  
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
    getElementToRedefine().setRedefined(true);
    createFictitiousElements();  
  }
  
  /** 
   * Sets the intersection vertices between edges and the crack on the vertices list.
   */
  public void fillIntersectionVertices() {
    intersectionVertices = new LinkedList<Vertex>();
    Vertex crackTip = new Vertex();
    IPoint3d firstCrackPoint = new IPoint3d();
    IPoint3d lastCrackPoint = new IPoint3d();
      
    // getting first and last point of the discontinuity corresponding to this element
    ListIterator<DiscontinuityByGfem> disc = this.getModel().getDiscontinuities().listIterator(); 
    while (disc.hasNext()){
      DiscontinuityByGfem discItem = disc.next();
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
    
    // adding crack tip to nodes to triangulation
    crackTip.setId("CrackTip");
    if(ComputationalGeometry.isPointInPolygon(firstCrackPoint, this.getElementToRedefine().getVertices())) {
      crackTip.setCoords(firstCrackPoint);
      verticesList.add(crackTip);
    } else {
      crackTip.setCoords(lastCrackPoint);
      verticesList.add(crackTip);
    }

    // getting element edges
    IPoint3d pIni = new IPoint3d();
    IPoint3d pFin = new IPoint3d();    
    
    IPoint3d pIni2 = new IPoint3d();
    IPoint3d pFin2 = new IPoint3d(); 
    
    int k = 1;
    
    for (int j = 0; j < this.getElementToRedefine().getIncidence().size(); j++) {
      pIni = this.getElementToRedefine().getParametricElm().getIncidence().get(j).getNode().getPoint();
      if ((j + 1) != this.getElementToRedefine().getParametricElm().getIncidence().size()) {
        pFin = this.getElementToRedefine().getParametricElm().getIncidence().get(j + 1).getNode().getPoint();
      } else {
        pFin = this.getElementToRedefine().getParametricElm().getIncidence().get(0).getNode().getPoint();
      }

      // verifying if the crack intersects the edge
      if(ComputationalGeometry.intersects(pIni, pFin, firstCrackPoint, lastCrackPoint)) {  
        IPoint3d inter = ComputationalGeometry.intersection(pIni, pFin, firstCrackPoint, lastCrackPoint);
        Vertex interVertex = new Vertex();
        interVertex.setId("I-"+k);
        interVertex.setCoords(inter);
        intersectionVertices.add(interVertex);
        k++;
        
        // extending the crack and storing this intersection
        for (int m = 0; m < this.getElementToRedefine().getIncidence().size(); m++) {
          pIni2 = this.getElementToRedefine().getParametricElm().getIncidence().get(m).getNode().getPoint();
          if ((m + 1) != this.getElementToRedefine().getParametricElm().getIncidence().size()) {
            pFin2 = this.getElementToRedefine().getParametricElm().getIncidence().get(m + 1).getNode().getPoint();
          } else {
            pFin2 = this.getElementToRedefine().getParametricElm().getIncidence().get(0).getNode().getPoint();
          } 
          IPoint3d interExt = ComputationalGeometry.intersectionIncludingExtension(pIni2, pFin2, firstCrackPoint, lastCrackPoint);
          
          // verifying if there is an intersection and if this intersection is already stored
          if((! (interExt == null)) && ((interExt.getX() != inter.getX()) || (interExt.getY() != inter.getY()) || (interExt.getZ() != inter.getZ())) ) {
            Vertex interExtVertex = new Vertex();
            interExtVertex.setCoords(interExt);
              interExtVertex.setId("I-"+k);
              intersectionVertices.add(interExtVertex);
              k++;
              break;
          }
        }
        break;
      }     
    }
    
    // adding intersection vertices to list for triangulation
    verticesList.addAll(intersectionVertices);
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
      
      // mapping method
      setModifiedParametricCoords(elm);
      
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
    IntegrationPoint ip = new GaussPoint();
    for (int i = 0; i < elm.getIntegrationOrder()[0]; i++) {
      for (int j = 0; j < elm.getIntegrationOrder()[1]; j++) {
        Representation representation = new Representation();
        INaturalCoords nc = new INaturalCoords();
        nc.setCsi1(ip.getCoord(this.getIPNumber()[0] - 1, i));
        nc.setCsi2(ip.getCoord(this.getIPNumber()[0] - 1, j));
        representation.setNaturalcoords(nc);
        representation.setWeight(
            ip.getWeight(elm.getIntegrationOrder()[0] - 1, i) * ip.getWeight(this.getIPNumber()[0] - 1, j) * elmNaturalArea);
        representation.setAnalysisModel(this.getElementToRedefine().getAnalysisModel());
        representation.setCm(this.getElementToRedefine().getConstitutiveModel());
        // initializing hash maps
        representation.init();
        (elm.getDegenerations().get(k - 1)).setRepresentation(representation);
        (elm.getDegenerations().get(k - 1)).setLabel("IP-" + k + "-" +elm.getLabel());
        k++;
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
      integrationOrderDefault[0] = 2;
      integrationOrderDefault[1] = 2;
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
  
  /** Modifies the natural coordinates according to the chosen mapping method
   * @param elm Fictitious element with degenerations to be modified
   */
  public void setModifiedParametricCoords(Element elm) {

    double area = 0.5;
    double jac = Math.PI / 8;
    double rho = 0.0;
    double theta = 0.0;
    
    IVector coordRho = new IVector(4);
    IVector coordTheta = new IVector(4);
    
    coordRho.setElement(1, 1.0);
    coordRho.setElement(2, 1.0);
    coordTheta.setElement(2, (Math.PI/2));
    coordTheta.setElement(3, (Math.PI/2));
    
    for (int i=0; i< elm.getDegenerations().size(); i++) {
      Degeneration dgn = elm.getDegenerations().get(i);
      
      double[] naturalCoords = dgn.getRepresentation().getNaturalcoords().toDouble();
      IMatrix cartesianNodalCoords = elm.getCartesianNodalCoordsMatrix();
      Representation representation = dgn.getRepresentation();
      INaturalCoords nc = dgn.getRepresentation().getNaturalcoords();
      double oldWeight = dgn.getRepresentation().getWeight();
      IVector shapeFunction = this.getElementToRedefine().getShape().getShapeFunction(naturalCoords, cartesianNodalCoords);

      rho = IVector.mul(shapeFunction, coordRho);
      theta = IVector.mul(shapeFunction, coordTheta);
      
      nc.setCsi1(rho * Math.pow(Math.cos(theta), 2));
      //System.out.println("\nr " + (i+1) + " -T "+ elm.getLabel() + ": \n");
      //System.out.println(rho * Math.pow(Math.cos(theta), 2));
      nc.setCsi2(rho * Math.pow(Math.sin(theta), 2));
      //System.out.println("\ns " + (i+1) + " -T "+ elm.getLabel() + ": \n");
      //System.out.println(rho * Math.pow(Math.sin(theta), 2));
      representation.setWeight(Math.sin(2 * theta) * rho * jac * oldWeight / area);
      //System.out.println("\nweight " + (i+1) + " -T "+ elm.getLabel() + ": \n");
      //System.out.println(Math.sin(2 * theta) * rho * jac * oldWeight / area);
    }
    
  }
  
  
  
  
  
  
  
  
  
  
}
