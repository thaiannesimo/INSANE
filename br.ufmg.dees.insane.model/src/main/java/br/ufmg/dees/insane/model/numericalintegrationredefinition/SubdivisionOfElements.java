package br.ufmg.dees.insane.model.numericalintegrationredefinition;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.Delaunay;
import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.Triangulation;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukart;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukartSimo;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukartVree;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicropolar;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicrostretch;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationOzbolt;
import br.ufmg.dees.insane.materialmedia.degeneration.PlaneShellThickness;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.degeneration.Thickness;
import br.ufmg.dees.insane.materialmedia.degeneration.UnifiedMicroplaneDegeneration;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.AreaGaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;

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
  
  private LinkedList<Face> facesList;
  
  /**
   * The constructor of this class. 
   */
  public SubdivisionOfElements() {
  }
  
  public void setup() { 
    nodesAboveCrack = new LinkedList<Vertex>();
    nodesBelowCrack = new LinkedList<Vertex>();
    
    fillIntersectionVertices();
    fillIncidenceVertices();
    fillBarycentreVertices();
    fillTriangulationAbove();
    fillTriangulationBelow();
    getElementToRedefine().setRedefined(true);
    
    createFictitiousElements();

  }
  
  /** 
   * Sets the intersection vertices between edges and the crack on the vertices list.
   */
  public void fillIntersectionVertices() {
    intersectionPoints = new LinkedList<Vertex>(); 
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

    // getting element edges
    int k = 1;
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
        IPoint3d intersection = ComputationalGeometry.intersectionIncludingExtension(pIni, pFin, firstCrackPoint, lastCrackPoint);
        Vertex intersectionVertex = new Vertex();
        intersectionVertex.setId("I-" + k);
        intersectionVertex.setCoords(intersection);
        intersectionPoints.add(intersectionVertex);
        k++;
      }
    }
    
    // adding both intersections points to nodes to triangulation above and below the crack
    nodesAboveCrack.add(intersectionPoints.get(0));
    nodesAboveCrack.add(intersectionPoints.get(1));
    
    nodesBelowCrack.add(intersectionPoints.get(0));
    nodesBelowCrack.add(intersectionPoints.get(1));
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
   * 
   * @param nodesAboveCrack List of vertices to triangulation ABOVE crack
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
   * 
   * @param nodesAboveCrack List of vertices to triangulation BELOW crack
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
    
    // creating fictitious elements ABOVE crack
    for(int i=0; i < triangulationAbove.getHalfEdge().getFacesList().size(); i++) {
      Face face = triangulationAbove.getHalfEdge().getFacesList().get(i); 
      ParametricElement elm = new Triangular();
      Shape shp = new T3();
      elm.setShape(shp);
      elm.setLabel(face.getId() + "-A");
      elm.setAnalysisModel(this.getElementToRedefine().getAnalysisModel());
      
      // associating vertices to element nodes
      for (int j=0; j < triangulationAbove.getHalfEdge().getVertices(face).size(); j++) {
        Node node = new Node();
        Vertex vertex = triangulationAbove.getHalfEdge().getVertices(face).get(j);
        node.setPoint(vertex.getCoords());
        node.setLabel(vertex.getId());
        elm.addNode(node);
      }
      
      // computing rate of areas
      double fictitiousElmArea = ComputationalGeometry.getPolygonArea(triangulationAbove.getHalfEdge().getVertices(face), 
          triangulationAbove.getHalfEdge().getEdges(face).size());
      double elmArea = getElmArea();
      double modifiedWeight = fictitiousElmArea/elmArea;
      
      // initializing a fictitious element
      initFictitiousElement(elm, face, modifiedWeight, auxDgn);   
      
      // changing fictitious natural coordinates to element natural coordinates
      for (int k=0; k<elm.getDegenerations().size(); k++) {
        Degeneration dgn = elm.getDegenerations().get(k);
        
        double[] dgnNaturalCoords = dgn.getRepresentation().getNaturalcoords().toDouble();
        IVector dgnCartesianCoordsVec = elm.getCartesianPointCoords(dgnNaturalCoords);
        IPoint3d dngCartesianCoords = new IPoint3d(dgnCartesianCoordsVec.toDoubleArray());       
        INaturalCoords dgnNaturalCoordsGlobal = this.getElementToRedefine().getNaturalCoords2(dngCartesianCoords);
        // setting general data
        //dgn.setMaterialPoints(auxDgn.getMaterialPoints());
        //dgn.setOriginalLabel(auxDgn.getOriginalLabel());
        //((PrescribedDegeneration) dgn).setMaterial(auxDgn.getMaterial());
        // setting new natural coordinates
        dgn.getRepresentation().setNaturalcoords(dgnNaturalCoordsGlobal);
        // adding to real element degenerations
        this.getElementToRedefine().addDegeneration(dgn);
      }
    }
    
    // creating fictitious elements BELOW crack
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
      
      // computing rate of areas
      double fictitiousElmArea = ComputationalGeometry.getPolygonArea(triangulationBelow.getHalfEdge().getVertices(face), 
          triangulationBelow.getHalfEdge().getEdges(face).size());
      double elmArea = getElmArea();
      double modifiedWeight = fictitiousElmArea/elmArea;
      
      // initializing a fictitious element
      initFictitiousElement(elm, face, modifiedWeight, auxDgn);   
      
      // changing fictitious natural coordinates to element natural coordinates
      for (int k=0; k<elm.getDegenerations().size(); k++) {
        Degeneration dgn = elm.getDegenerations().get(k);
        
        double[] dgnNaturalCoords = dgn.getRepresentation().getNaturalcoords().toDouble();
        IVector dgnCartesianCoordsVec = elm.getCartesianPointCoords(dgnNaturalCoords);
        IPoint3d dngCartesianCoords = new IPoint3d(dgnCartesianCoordsVec.toDoubleArray());
        INaturalCoords dgnNaturalCoordsGlobal = this.getElementToRedefine().getNaturalCoords2(dngCartesianCoords);
        // setting general data
        //dgn.setMaterialPoints(auxDgn.getMaterialPoints());
        //dgn.setOriginalLabel(auxDgn.getOriginalLabel());
        //((PrescribedDegeneration) dgn).setMaterial(auxDgn.getMaterial());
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
   * @param face Face associated with the fictitious element
   */
  public void initFictitiousElement(ParametricElement elm, Face face, double modifiedWeight, Degeneration auxDgn) {
    // adding a degeneration
    //Degeneration degeneration = cloneDegeneration(auxDgn);
    elm.addDegeneration(auxDgn);
    
    // setting integration order
    int[] integrationOrder = new int[3];
    integrationOrder[0] = this.getIpNumber();
    for (int i = 1; i < integrationOrder[0]; i++) {
      elm.addDegeneration(elm.getDegenerations().get(0));
    }
    elm.setIntegrationOrder(integrationOrder);

    // setting representations (natural coordinates and modified weights)
    int k = 1;
    IntegrationPoint ip = new AreaGaussPoint();
    for (int i = 0; i < integrationOrder[0]; i++) {
      Representation representation = new Representation();
      INaturalCoords nc = new INaturalCoords();
      nc.setCsi1(ip.getCoord(elm.getIntegrationOrder()[0] - 1, (3 * i)));
      nc.setCsi2(ip.getCoord(elm.getIntegrationOrder()[0] - 1, (3 * i + 1)));
      representation.setNaturalcoords(nc);
      double factor = ComputationalGeometry.getPolygonArea(triangulationBelow.getHalfEdge().getVertices(face), 
          triangulationBelow.getHalfEdge().getEdges(face).size());
      representation.setWeight((ip.getWeight(elm.getIntegrationOrder()[0] - 1, i))/2);
      representation.setAnalysisModel(this.getElementToRedefine().getAnalysisModel());
      representation.setCm(this.getElementToRedefine().getConstitutiveModel());
      representation.init();
      (elm.getDegenerations().get(k - 1)).setRepresentation(representation);
      (elm.getDegenerations().get(k - 1)).setLabel("IP-" + k + "-" +elm.getLabel());
      k++;
    }
  }
  
  /** Returns the area of the element to be modified
   * @return area
   */
  public double getElmArea() {
    double area = 0.0;
    double areaAbove = 0.0;
    double areaBelow = 0.0;
    // area ABOVE crack
    for(int m=0; m < triangulationAbove.getHalfEdge().getNumberOfFaces(); m++) {
      Face faceAux = triangulationAbove.getHalfEdge().getFacesList().get(m); 
      areaAbove += ComputationalGeometry.getPolygonArea(triangulationAbove.getHalfEdge().getVertices(faceAux), triangulationAbove.getHalfEdge().getEdges(faceAux).size());
    }
    // area BELOW crack
    for(int m=0; m < triangulationBelow.getHalfEdge().getNumberOfFaces(); m++) {
      Face faceAux = triangulationBelow.getHalfEdge().getFacesList().get(m); 
      areaBelow += ComputationalGeometry.getPolygonArea(triangulationBelow.getHalfEdge().getVertices(faceAux), triangulationAbove.getHalfEdge().getEdges(faceAux).size());
    }
    area = (areaAbove + areaBelow); 
    return area;
  }
  
  /**
   * This method clones a degeneration.
   * 
   * @param dg A degeneration.
   * @return The clone.
   */
  private Degeneration cloneDegeneration(Degeneration dg) {
    Degeneration dgn = null;
    if (dg instanceof PrescribedDegeneration) {
      try {
        dgn = (PrescribedDegeneration) ((PrescribedDegeneration) dg).clone();
      } catch (CloneNotSupportedException e) {
        e.printStackTrace();
      }
    } else if (dg instanceof UnifiedMicroplaneDegeneration) {
      try {
        dgn = (UnifiedMicroplaneDegeneration) ((UnifiedMicroplaneDegeneration) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
    } else if (dg instanceof MicroplaneDegenerationOzbolt) {
      try {
        dgn = (MicroplaneDegenerationOzbolt) ((MicroplaneDegenerationOzbolt) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
    } else if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {
      try {
        dgn = (MicroplaneDegenerationLeukart) ((MicroplaneDegenerationLeukart) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
    } else if (dg instanceof MicroplaneDegenerationMicrostretch) {
      try {
        dgn = (MicroplaneDegenerationMicrostretch) ((MicroplaneDegenerationMicrostretch) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
    } else if (dg instanceof MicroplaneDegenerationMicropolar) {
      try {
        dgn = (MicroplaneDegenerationMicropolar) ((MicroplaneDegenerationMicropolar) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
    } else if (dg instanceof Thickness) {
      dgn = new Thickness();
      dgn.setOriginalLabel(dg.getOriginalLabel());
      for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
        try {
          (dgn).add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
        } catch (CloneNotSupportedException e) {
          e.printStackTrace();
        }
      }
    } else if (dg instanceof PlaneShellThickness) {
      dgn = new PlaneShellThickness();
      dgn.setOriginalLabel(dg.getOriginalLabel());
      for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
        try {
          (dgn).add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
        } catch (CloneNotSupportedException e) {
          e.printStackTrace();
        }
      }
    }
    return dgn;
  }

}
