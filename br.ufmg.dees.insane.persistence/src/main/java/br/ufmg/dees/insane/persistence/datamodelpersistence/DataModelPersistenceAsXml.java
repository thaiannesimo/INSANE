/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.persistence.datamodelpersistence;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMElement;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructFace;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.CreateHole;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DiscreteValues;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomainStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.Pim2dStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.topology.NodalDistributionStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.topology.RandomDistribution;
import br.ufmg.dees.insane.model.modeldatamanager.MeshfreeDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.ModelDataManager;
import br.ufmg.dees.insane.model.physicalmodel.PhysicalModel;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.L3Curve;
import br.ufmg.dees.insane.util.geometry.L4Curve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

/**
 * A class for the persistence of a data model, composed by a physical model, 
 * a solution, and a set of parameters for the discretization procedure of 
 * the physical model.
 * 
 * @author Lapo Gori
 * @since july 2017
 *
 */
public class DataModelPersistenceAsXml extends Persistence {

  /**
   * A data model.
   */
  private DataModel dataModel;
  
  /**
   * A data manager.
   */
  private MeshfreeDataManager dataManager;

  /**
   * Default empty constructor.
   */
  public DataModelPersistenceAsXml() {
  }
  
  /**
   * Fills the data model from an input file.
   * @param path the path of the input file
   */
  public void fillDataModelFromFile(String path) {
    
    try {
      
      OMElement root = readXmlFile(path);
      String ns = root.getNamespace().getNamespaceURI();
      
      this.dataModel = new DataModel();

      //Fill the solution
      this.dataModel.setSolution(this.fillSolutionFromFile(root, ns));

      //Fill the physical model
      this.dataModel.setPhysicalModel(this.fillPhysicalModelFromFile(root, ns));
      
      //Fill the data manager
      this.dataManager = this.fillDataManager(root, ns);
      
    } catch (Exception e) {
      // TODO: handle exception
    }
    
  }
  
  /**
   * Fill a model data manager with the discretization strategy defined in the 
   * input file.
   * @param omElement the xml input file
   * @param ns the namespace
   * @return the data manager
   * @throws Exception 
   */
  public MeshfreeDataManager fillDataManager(OMElement omElement, String ns) throws Exception {
    
    //Read the discretization strategy
    OMElement discretizationStrategyElement = omElement.getFirstChildWithName(new QName(ns, Persistence.DISCRETIZATION_STRATEGY));
    
    //Data manager
    MeshfreeDataManager dataManager;
    
    //The nodal distribution strategy
    NodalDistributionStrategy nodesStrategy;
    
    //The integration domains strategy
    IntegrationDomainStrategy intDomStrategy;
    
    if (!(discretizationStrategyElement == null)) {
      dataManager = new MeshfreeDataManager();
      
      //Reading the nodal distribution strategy
      OMElement nodesStrategyElement = discretizationStrategyElement.getFirstChildWithName(new QName(ns, Persistence.NODAL_DISTRIBUTION_STRATEGY));
      if (nodesStrategyElement.getAttributeValue(new QName(null, "type")).trim().equals("random")) {
        nodesStrategy = new RandomDistribution();
        ((RandomDistribution) nodesStrategy).setSubdivisionSize(Double.parseDouble(nodesStrategyElement.getAttributeValue(new QName(null, "size")).trim()));
      } else {
        throw new Exception("Invalid NodalDistributionStrategy Class");
      }
      
      //Reading the integration domains strategy
      OMElement intDomStrategyElement = discretizationStrategyElement.getFirstChildWithName(new QName(ns, Persistence.INTEGRATION_DOMAINS_STRATEGY));
      if (intDomStrategyElement.getAttributeValue(new QName(null, "type")).trim().equals("Pim2D")) {
        intDomStrategy = new Pim2dStrategy();
        //The integration order
        
      }
      
    } else {
      throw new Exception("Error filling the data manager");
    }
   
    return dataManager;
  }

  /**
   * Fill a physical model from the input file.
   * @param omElement the xml child representing the solution
   * @param ns the namespace
   * @return an instance of the class PhysicalModel
   * @throws Exception exception
   */
  public PhysicalModel fillPhysicalModelFromFile(OMElement omElement, String ns) throws Exception {

    //Read the <PhysicalModel>
    OMElement physicalModelElement = omElement.getFirstChildWithName(new QName(ns, Persistence.PHYSICAL_MODEL));

    //The physical model
    PhysicalModel phmod = new PhysicalModel();

    //Fill the geometric model
    phmod.setDomainTopology(this.fillGeometricModelFromFile(physicalModelElement, ns));

    //Fill the attributes
    OMElement attributesElement = physicalModelElement.getFirstChildWithName(new QName(ns, Persistence.ATTRIBUTES));

    //Fill the loadings
    ArrayList<DiscreteValues> loadings = this.fillLoadingsFromFile(attributesElement, ns);
    ListIterator<DiscreteValues> loadValues = loadings.listIterator();
    while (loadValues.hasNext()) {
      phmod.addLoading(loadValues.next());
    }

    //Fill the restraints
    ArrayList<DiscreteValues> restraints = this.fillRestraintsFromFile(attributesElement, ns);
    ListIterator<DiscreteValues> rValues = restraints.listIterator();
    while (rValues.hasNext()) {
      phmod.addRestraints(rValues.next());
    }

    //Fill the scalar functions
    ArrayList<ScalarFunction> scalarFunctionsList = this.fillScalarFunctionsFromFile(attributesElement, ns);
    ListIterator<ScalarFunction> scalarFunctions = scalarFunctionsList.listIterator();
    while (scalarFunctions.hasNext()) {
      phmod.addScalarFunction(scalarFunctions.next());
    }

    //Fill the load combinations
    ArrayList<LoadCombination> loadCombinationsList = this.fillLoadCombinationsFromFile(attributesElement, ns);
    ListIterator<LoadCombination> loadCombinations = loadCombinationsList.listIterator();
    while (loadCombinations.hasNext()) {
      phmod.addLoadCombination(loadCombinations.next());
    }
    
    return phmod;
  }
  
  /**
   * Fills a geometric model from the input file.
   * @param omElement the xml child representing the geometric model
   * @param ns the namespace
   * @return an instance of the class HalfEdgeDataStructure
   */
  /* TODO to be reviewed */
  @SuppressWarnings("unchecked")
  public HalfEdgeDataStructure fillGeometricModelFromFile(OMElement omElement, String ns) {

    HashMap<String, Vertex> verticesMap = new HashMap<String, Vertex>();
    HashMap<String, Edge> edgesMap = new HashMap<String, Edge>();

    //Initialization of the half-edge data structure
    HalfEdgeDataStructure heds = new HalfEdgeDataStructure();

    //Read the <GeometricModel>
    OMElement geomModelElement = omElement.getFirstChildWithName(new QName(ns, Persistence.GEOMETRIC_MODEL));

    //Fills the vertices list
    OMElement verticesListElement = geomModelElement.getFirstChildWithName(new QName(ns, Persistence.VERTEX_LIST));
    LinkedList<Vertex> vertices = new LinkedList<>();

    String text;
    IPoint3d coord;
    OMElement aux;

    if (!(verticesListElement == null)) {
      Iterator<Vertex> verticesListIter = verticesListElement.getChildElements();
      while (verticesListIter.hasNext()) {
        OMElement isVertex = (OMElement) verticesListIter.next();
        // read each vertex
        if (!(isVertex == null) && (isVertex.getLocalName().trim().equals(Persistence.VERTEX))) {
          Vertex vertex = new Vertex();
          vertex.setId((isVertex.getAttributeValue(new QName(null, "label"))).trim());
          // Read "<Coord>"
          aux = isVertex.getFirstChildWithName(new QName(ns, Persistence.COORDINATES));
          if (!(aux == null)) {
            text = aux.getText().trim();
            coord = new IPoint3d();
            StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
            coord.setX(Double.parseDouble(stk.nextToken()));
            coord.setY(Double.parseDouble(stk.nextToken()));
            if (stk.hasMoreTokens()) {
              coord.setZ(Double.parseDouble(stk.nextToken()));
            }
            vertex.setCoords(coord);
            vertices.add(vertex);
            verticesMap.put(vertex.getId(), vertex);
          } // end of Read "<Coord>"
        }
      } // end of read each vertex.
    } // end of read vertex list.


    //Fills the edges list
    OMElement edgeListElement = geomModelElement.getFirstChildWithName(new QName(ns, Persistence.EDGE_LIST));

    ConstructEdge opMe = new ConstructEdge(heds);
    OMElement aux2;

    // Read <EdgesList>
    if (!(edgeListElement == null)) {
      Iterator<Edge> edgeListIter = edgeListElement.getChildElements();
      while (edgeListIter.hasNext()) {
        OMElement isEdge = (OMElement) edgeListIter.next();
        // read each edge
        if (!(isEdge == null) && (isEdge.getLocalName().trim().equals(Persistence.EDGE))) {
          String label = (isEdge.getAttributeValue(new QName(null, "label"))).trim();
          // Each edge has "Incidence"
          // Read "<Incidence>"
          aux = isEdge.getFirstChildWithName(new QName(ns, Persistence.VERTEX_INCIDENCE));
          aux2 = isEdge.getFirstChildWithName(new QName(ns, Persistence.SHAPE));
          if (!(aux == null)) {
            text = aux.getText().trim();
            String shape = aux2.getText().trim();
            StringTokenizer stk = new StringTokenizer(text, " \t\n\r");

            if (shape.equals(Persistence.EDGE)) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());

              opMe.addEdge(start, end, label);
              edgesMap.put(label, opMe.getEdge());

            } else if (shape.equals(Persistence.CIRCLE)) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex center = verticesMap.get(stk.nextToken());
              center.setCtrlVertex(true);

              Circle circle = new Circle(center.getCoords(), start.getCoords());
              opMe.addEdge(start, end, center, circle, label);

              edgesMap.put(label, opMe.getEdge());

            } else if (shape.equals(Persistence.ARC)) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex center = verticesMap.get(stk.nextToken());
              IPoint3d iP3D = new IPoint3d(center.getCoords().getX() + 15.0, center.getCoords().getY(), center.getCoords().getZ());
              center.setCtrlVertex(true);

              Arc arc = new Arc(center.getCoords(), start.getCoords(), end.getCoords(), iP3D);
              opMe.addEdge(start, end, center, arc, label);
              edgesMap.put(label, opMe.getEdge());

            } else if (shape.equals(Persistence.L3_CURVE)) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex ctrl = verticesMap.get(stk.nextToken());
              ctrl.setCtrlVertex(true);

              L3Curve l3curve = new L3Curve(start.getCoords(), ctrl.getCoords(), end.getCoords());
              opMe.addEdge(start, end, ctrl, l3curve, label);
              edgesMap.put(label, opMe.getEdge());

            } else if (shape.equals(Persistence.QUADRATIC_CURVE)) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex ctrl = verticesMap.get(stk.nextToken());
              ctrl.setCtrlVertex(true);

              QuadraticCurve qcurve = new QuadraticCurve(start.getCoords(), ctrl.getCoords(), end.getCoords());
              opMe.addEdge(start, end, ctrl, null, qcurve, label);
              edgesMap.put(label, opMe.getEdge());

            } else if (shape.equals(Persistence.L4_CURVE)) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex ctrl1 = verticesMap.get(stk.nextToken());
              Vertex ctrl2 = verticesMap.get(stk.nextToken());
              ctrl1.setCtrlVertex(true);
              ctrl2.setCtrlVertex(true);

              L4Curve l4curve = new L4Curve(start.getCoords(), ctrl1.getCoords(), ctrl2.getCoords(), end.getCoords());
              opMe.addEdge(start, end, ctrl1, ctrl2, l4curve, label);
              edgesMap.put(label, opMe.getEdge());

            } else if (shape.equals(Persistence.CUBIC_CURVE)) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex ctrl1 = verticesMap.get(stk.nextToken());
              Vertex ctrl2 = verticesMap.get(stk.nextToken());
              ctrl1.setCtrlVertex(true);
              ctrl2.setCtrlVertex(true);

              CubicCurve cubiccurve = new CubicCurve(start.getCoords(), ctrl1.getCoords(), ctrl2.getCoords(), end.getCoords());
              opMe.addEdge(start, end, ctrl1, ctrl2, cubiccurve, label);
              edgesMap.put(label, opMe.getEdge());

            }
          } // end of Read "<Incidence>"
        }
      } // end of read each edge
    } // end of read edges list.


    //Fills the faces list
    OMElement faceListElement = geomModelElement.getFirstChildWithName(new QName(ns, Persistence.FACE_LIST));

    ConstructFace opMf = new ConstructFace(heds);
    OMElement xmlElement;
    OMElement xmlElementHole;

    if (!(faceListElement == null)) {
      Iterator<Face> faceListIter = faceListElement.getChildElements();
      while (faceListIter.hasNext()) {
        OMElement isFace = (OMElement) faceListIter.next();
        // read each face
        if (!(isFace == null) && (isFace.getLocalName().trim().equals(Persistence.FACE))) {
          // Face face = new Face();
          // face.setId((isFace.getAttributeValue(new QName(null,
          // "label"))).trim());

          // Each face has "Incidence"
          // Read "<Incidence>"
          xmlElement = isFace.getFirstChildWithName(new QName(ns, Persistence.EDGE_INCIDENCE));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
            ArrayList<Edge> edgesList = new ArrayList<Edge>();

            // If it a circular face
            int i = stk.countTokens();
            if (i == 1) {
              String auxEdgeString = stk.nextToken();
              Edge edge = edgesMap.get(auxEdgeString);
              edgesList.add(edge);
              // Adds the original face to the HEDS.
              opMf.addCircularFace(edge);

            } else {

              int j = 0;

              while (j < i) {
                String auxEdgeString = stk.nextToken();
                Edge edge = edgesMap.get(auxEdgeString);
                edgesList.add(edge);
                j++;
              }

              // Adds the original face to the HEDS.
              LinkedList<HalfEdge> hEdgesOriginalFaceList = heds.getHalfEdgesToFace(edgesList);
              opMf.addFace(hEdgesOriginalFaceList);
            }
            // end of Read "<Incidence>"

            // Read "<Hole>"
            Iterator<Edge> holeChildren = isFace.getChildrenWithName(new QName(ns, Persistence.HOLE));

            while (holeChildren.hasNext()) {
              xmlElementHole = (OMElement) holeChildren.next();

              if (!(xmlElementHole == null)) {

                text = xmlElementHole.getText().trim();
                StringTokenizer ltk = new StringTokenizer(text, " \t\n\r");
                int hIncidenceLenght = ltk.countTokens();
                ArrayList<Edge> holeEdgeList = new ArrayList<Edge>();
                Face originalFace = heds.getFacesList().getLast();

                // If it's not a circular hole
                if (hIncidenceLenght != 1) {
                  int m = 0;
                  while (m < hIncidenceLenght) {
                    String auxEdgeString = ltk.nextToken();
                    Edge edge = edgesMap.get(auxEdgeString);
                    holeEdgeList.add(edge);
                    m++;
                  }

                  LinkedList<HalfEdge> holeHEdgesList = heds.getHalfEdgesToFace(holeEdgeList);

                  // Adds the face of the hole to the HEDS
                  opMf.addFace(holeHEdgesList);
                  Face faceHole = heds.getFacesList().getLast();

                  // Kills the internal face and creates the hole on the
                  // original face
                  CreateHole opKfme = new CreateHole(heds);
                  opKfme.makeHole(originalFace, faceHole);

                } else {

                  String auxEdgeString = ltk.nextToken();
                  Edge edge = edgesMap.get(auxEdgeString);

                  // Kills the internal face and creates the hole on the
                  // original face
                  CreateHole opKfme = new CreateHole(heds);
                  opKfme.makeCircularHole(originalFace, edge);

                }
              }
            } // end of read each hole.
          }
        }
      } // end read each face.
    } // end of read faces list.

    return heds;
  }

  /**
   * Returns the data model.
   * @return the data model
   */
  public DataModel getDataModel() {
    return dataModel;
  }

  /**
   * Set the data model.
   * @param dataModel the data model to set
   */
  public void setDataModel(DataModel dataModel) {
    this.dataModel = dataModel;
  }

  /**
   * Returns the model data manager.
   * @return the model data manager
   */
  public MeshfreeDataManager getDataManager() {
    return dataManager;
  }

  /**
   * Set the model data manager.
   * @param dataManager the model data manager to set
   */
  public void setDataManager(MeshfreeDataManager dataManager) {
    this.dataManager = dataManager;
  }

}
