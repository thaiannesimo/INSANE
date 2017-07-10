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
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DiscreteAreaValue;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DiscreteDomainValue;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DiscreteLineValue;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DiscretePointValue;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DiscreteValues;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DiscreteVolumeValue;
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
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;
import br.ufmg.dees.insane.util.values.DomainAreaValue;
import br.ufmg.dees.insane.util.values.DomainLineValue;
import br.ufmg.dees.insane.util.values.DomainPointValue;
import br.ufmg.dees.insane.util.values.DomainValue;
import br.ufmg.dees.insane.util.values.DomainVolumeValue;
import br.ufmg.dees.insane.util.values.PointValue;
import br.ufmg.dees.insane.util.values.ValuesSet;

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
   * A list of loadings.
   */
  private ArrayList<ValuesSet> loadingsList = new ArrayList<>();

  /**
   * A list of restraints.
   */
  private ArrayList<ValuesSet> restraintsList = new ArrayList<>();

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

    //Data manager
    MeshfreeDataManager dataManager;

    //The nodal distribution strategy
    NodalDistributionStrategy nodesStrategy;

    //The integration domains strategy
    IntegrationDomainStrategy intDomStrategy;

    //Auxiliary string attribute
    String text;

    //Read the discrete model parameters
    OMElement discreteModelParametersElement = omElement.getFirstChildWithName(new QName(ns, Persistence.DISCRETE_MODEL_PARAMETERS));  

    if (!(discreteModelParametersElement == null)) {

      //Initialization of the data manager
      dataManager = new MeshfreeDataManager();

      //Method and domain
      String method = discreteModelParametersElement.getAttributeValue(new QName(null, "method")).trim();
      String domain = discreteModelParametersElement.getAttributeValue(new QName(null, "domain"));
      dataManager.addDiscreteModelParameters(MeshfreeDataManager.METHOD, method);
      dataManager.addDiscreteModelParameters(MeshfreeDataManager.DOMAIN, domain);

      //Read the <DiscretizationStrategy>
      OMElement discretizationStrategyElement = discreteModelParametersElement.getFirstChildWithName(new QName(ns, Persistence.DISCRETIZATION_STRATEGY));

      if (!(discretizationStrategyElement == null)) {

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
          int[] intOrder = {0, 0, 0};
          if (!(intDomStrategyElement.getAttributeValue(new QName(null, "intOrd")) == null)) {
            intOrder[0] = Integer.parseInt(intDomStrategyElement.getAttributeValue(new QName(null, "intOrd")).trim());
          }
          intDomStrategy.setIntegrationOrder(intOrder);
        }
      } //End of <DiscretizationStrategy>
      
      //Read the <MeshfreeShapeFunctions> 
      OMElement meshfreeShapeElement = discreteModelParametersElement.getFirstChildWithName(new QName(ns, MeshfreeDataManager.SHAPE_FUNCTION));
      
      if (!(meshfreeShapeElement == null)) {
        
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
    ArrayList<ValuesSet> loadings = this.fillLoadingsFromFile(attributesElement, ns);
    ListIterator<ValuesSet> loadValues = loadings.listIterator();
    while (loadValues.hasNext()) {
      phmod.addLoading(loadValues.next());
    }

    //Fill the restraints
    ArrayList<ValuesSet> restraints = this.fillRestraintsFromFile(attributesElement, ns);
    ListIterator<ValuesSet> rValues = restraints.listIterator();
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
   * Return an ArrayList of Values objects representing a set of loadings, as defined in the 
   * input file.
   * @param omElement a child of the XML input file
   * @param ns the namespace
   */
  @SuppressWarnings("unchecked")
  public ArrayList<ValuesSet> fillLoadingsFromFile(OMElement omElement, String ns) {

    //Initialization of a values object to fill the loadings list
    ValuesSet values;

    //Initialization of the loadings list
    ArrayList<ValuesSet> loadingsList;

    //Set an auxiliary OMElement attribute for the identification of a loading (Values object)
    OMElement loading;

    //Set an auxiliary String attribute
    String text;

    //Set and auxiliary DomainValue
    DomainValue value;

    //Set an auxiliary PointValue
    PointValue pointValue;

    //Read the <LoadingList> (List of Values objects)
    OMElement loadingsListElement = omElement.getFirstChildWithName(new QName(ns, Persistence.LOADING_LIST));

    if (!(loadingsListElement == null)) {

      //Initialization of the loading list
      loadingsList = new ArrayList<>();

      //Iteration over the sets of loadings
      Iterator<OMElement> loadingsIterator = loadingsListElement.getChildElements();
      while (loadingsIterator.hasNext()) {

        OMElement loadingElement = loadingsIterator.next();
        //Read each child <Loading> (object Values)
        if (!(loadingElement == null) && loadingElement.getLocalName().trim().equals(Persistence.LOADING)) {

          //Initialize of a new values object and set its label
          values = new ValuesSet();
          values.setLabel(loadingElement.getAttributeValue(new QName(null, "label")));
          //Read the each value of this set of loadings (read the elements inside the Values object)
          Iterator<OMElement> loadsIterator = loadingElement.getChildElements();
          while (loadsIterator.hasNext()) {

            loading = loadsIterator.next();
            if (!(loading == null)) {

              //Read a <PointLoad>
              if (loading.getLocalName().trim().equals(Persistence.POINT_LOAD)) {
                pointValue = new PointValue();
                //Read the coordinates
                OMElement coords = loading.getFirstChildWithName(new QName(ns, Persistence.POINT));
                if (!(coords == null)) {
                  text = coords.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  double x = Double.parseDouble(stk.nextToken());
                  double y = Double.parseDouble(stk.nextToken());
                  double z = Double.parseDouble(stk.nextToken());
                  pointValue.setCoord(new IPoint3d(x, y, z));
                }
                //Read the point load
                OMElement loadValue = loading.getFirstChildWithName(new QName(ns, Persistence.VALUE));
                if (!(loadValue == null)) {
                  text = loadValue.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  DoublePointValues dpv = new DoublePointValues();
                  while (stk.hasMoreTokens()) {
                    dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                  }
                  pointValue.addValue(dpv);
                }
                //Add a DomainPointValue to the object Values
                value = new DomainPointValue(pointValue);
                value.setNature(DiscreteDomainValue.POINT_DUAL_VARIABLE);
                values.addPointValue((DomainPointValue) value);
              } //End reading <PointLoad>

              //Reading a <LineLoad>
              if (loading.getLocalName().trim().equals(Persistence.LINE_LOAD)) {
                //Read the integration order
                //                int[] intOrder = {0, 0, 0};
                //                if (!(loading.getAttributeValue(new QName(null, "intOrd")) == null)) {
                //                  intOrder[0] = Integer.parseInt(loading.getAttributeValue(new QName(null, "intOrd")));
                //                }
                //Setting the ArrayList for the point loads
                ArrayList<PointValue> pointValues = new ArrayList<>();
                //Read the point loads of this line
                Iterator<OMElement> pointValuesIterator = loading.getChildElements();
                while (pointValuesIterator.hasNext()) {
                  //Read the <PointLoad>
                  OMElement aux = pointValuesIterator.next();
                  if (!(aux == null) && aux.getLocalName().trim().equals(Persistence.POINT_LOAD)) {
                    pointValue = new PointValue();
                    //Read the coordinates
                    OMElement coords = loading.getFirstChildWithName(new QName(ns, Persistence.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Read the point load
                    OMElement loadValue = loading.getFirstChildWithName(new QName(ns, Persistence.VALUE));
                    if (!(loadValue == null)) {
                      text = loadValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      DoublePointValues dpv = new DoublePointValues();
                      while (stk.hasMoreTokens()) {
                        dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                      }
                      pointValue.addValue(dpv);
                    }
                    //Add the point value to the list
                    pointValues.add(pointValue);
                  }
                }
                //Setting the DomainLineValue
                value = new DomainLineValue(pointValues);
                value.setNature(DiscreteDomainValue.FIELD_DUAL_VARIABLE);
                values.addLineValue((DomainLineValue) value);
              }
              if (loading.getLocalName().trim().equals(Persistence.AREA_LOAD)) {
                //Read the integration order
                //                int[] intOrder = {0, 0, 0};
                //                if (!(loading.getAttributeValue(new QName(null, "intOrd")) == null)) {
                //                  text = loading.getAttributeValue(new QName(null, "intOrd")).trim();
                //                  StringTokenizer stk = new StringTokenizer(text, " ");
                //                  intOrder[0] = Integer.parseInt(stk.nextToken());
                //                  intOrder[1] = Integer.parseInt(stk.nextToken());
                //                }
                //Setting the ArrayList for the point loads
                ArrayList<PointValue> pointValues = new ArrayList<>();
                //Read the point loads of this area
                Iterator<OMElement> pointValuesIterator = loading.getChildElements();
                while (pointValuesIterator.hasNext()) {
                  //Read the <PointLoad>
                  OMElement aux = pointValuesIterator.next();
                  if (!(aux == null) && aux.getLocalName().trim().equals(Persistence.POINT_LOAD)) {
                    pointValue = new PointValue();
                    //Read the coordinates
                    OMElement coords = loading.getFirstChildWithName(new QName(ns, Persistence.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Read the point load
                    OMElement loadValue = loading.getFirstChildWithName(new QName(ns, Persistence.VALUE));
                    if (!(loadValue == null)) {
                      text = loadValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      DoublePointValues dpv = new DoublePointValues();
                      while (stk.hasMoreTokens()) {
                        dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                      }
                      pointValue.addValue(dpv);
                    }
                    //Add the point value to the list
                    pointValues.add(pointValue);
                  }
                }
                //Setting the DomainAreaValue
                value = new DomainAreaValue(pointValues);
                value.setNature(DiscreteDomainValue.FIELD_DUAL_VARIABLE);
                values.addAreaValue((DomainAreaValue) value);
              }
              if (loading.getLocalName().trim().equals(Persistence.VOLUME_LOAD)) {
                //Read the integration order
                //                int[] intOrder = {0, 0, 0};
                //                if (!(loading.getAttributeValue(new QName(null, "intOrd")) == null)) {
                //                  text = loading.getAttributeValue(new QName(null, "intOrd")).trim();
                //                  StringTokenizer stk = new StringTokenizer(text, " ");
                //                  intOrder[0] = Integer.parseInt(stk.nextToken());
                //                  intOrder[1] = Integer.parseInt(stk.nextToken());
                //                  intOrder[2] = Integer.parseInt(stk.nextToken());
                //                }
                //Setting the ArrayList for the point loads
                ArrayList<PointValue> pointValues = new ArrayList<>();
                //Read the point loads of this area
                Iterator<OMElement> pointValuesIterator = loading.getChildElements();
                while (pointValuesIterator.hasNext()) {
                  //Read the <PointLoad>
                  OMElement aux = pointValuesIterator.next();
                  if (!(aux == null) && aux.getLocalName().trim().equals(Persistence.POINT_LOAD)) {
                    pointValue = new PointValue();
                    //Read the coordinates
                    OMElement coords = loading.getFirstChildWithName(new QName(ns, Persistence.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Read the point load
                    OMElement loadValue = loading.getFirstChildWithName(new QName(ns, Persistence.VALUE));
                    if (!(loadValue == null)) {
                      text = loadValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      DoublePointValues dpv = new DoublePointValues();
                      while (stk.hasMoreTokens()) {
                        dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                      }
                      pointValue.addValue(dpv);
                    }
                    //Add the point value to the list
                    pointValues.add(pointValue);
                  }
                }
                //Setting the DomainAreaValue
                value = new DomainVolumeValue(pointValues);
                value.setNature(DiscreteDomainValue.FIELD_DUAL_VARIABLE);
                values.addVolumeValue((DomainVolumeValue) value);
              }
            }
          } //End of the iterations over the loads of a loadingElement
          loadingsList.add(values);
        }
      } //End of the iterations over the loadings

    } else {
      loadingsList = null;
    }
    this.loadingsList = loadingsList;
    return loadingsList;
  }

  /**
   * Return an ArrayList of Values objects representing a set of restraints, as defined in the 
   * input file.
   * @param omElement a child of the XML input file
   * @param ns the namespace
   */
  @SuppressWarnings("unchecked")
  public ArrayList<ValuesSet> fillRestraintsFromFile(OMElement omElement, String ns) {

    //Initialization of a values object to fill the restraints list
    ValuesSet values;

    //Initialization of the restraints list
    ArrayList<ValuesSet> restraintsList;

    //Set an auxiliary OMElement attribute for the identification of a restraints set (Values object)
    OMElement restraint;

    //Set an auxiliary String attribute
    String text;

    //Set and auxiliary DomainValue
    DomainValue value;

    //Set an auxiliary PointValue
    PointValue pointValue;

    //Read the <RestraintList> (List of Values objects)
    OMElement restraintsListElement = omElement.getFirstChildWithName(new QName(ns, Persistence.RESTRAINT_LIST));

    if (!(restraintsListElement == null)) {

      //Initialization of the restaints list
      restraintsList = new ArrayList<>();

      //Iteration over the set of restraints
      Iterator<OMElement> restraintsIterator = restraintsListElement.getChildElements();
      while (restraintsIterator.hasNext()) {

        OMElement restraintElement = restraintsIterator.next();
        //Read each child <Reastraint> (Values object)
        if (!(restraintElement == null) && restraintElement.getLocalName().trim().equals(Persistence.RESTRAINT)) {

          //Initialization of a new Values object and set its label
          values = new ValuesSet();
          values.setLabel(restraintElement.getAttributeValue(new QName(null, "label")));

          //Read the each value of this set of restraints (read the elements inside the Values object)
          Iterator<OMElement> valuesIterator = restraintElement.getChildElements();
          while (valuesIterator.hasNext()) {

            //Read the current restraint
            restraint = valuesIterator.next();
            if (!(restraint == null)) {

              //Read a <PointRestraint>
              if (restraint.getLocalName().trim().equals(Persistence.POINT_RESTRAINT)) {
                pointValue = new PointValue();
                //Reading the <Point>
                OMElement coords = restraint.getFirstChildWithName(new QName(ns, Persistence.POINT));
                if (!(coords == null)) {
                  text = coords.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  double x = Double.parseDouble(stk.nextToken());
                  double y = Double.parseDouble(stk.nextToken());
                  double z = Double.parseDouble(stk.nextToken());
                  pointValue.setCoord(new IPoint3d(x, y, z));
                }
                //Reading the <Value>
                OMElement restValue = restraint.getFirstChildWithName(new QName(ns, Persistence.VALUE));
                if (!(restValue == null)) {
                  text = restValue.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  DoublePointValues dpv = new DoublePointValues();
                  while (stk.hasMoreTokens()) {
                    dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                  }
                  pointValue.setValue(dpv);
                }
                //Reading the <Nature> of this restraint
                OMElement restNature = restraint.getFirstChildWithName(new QName(ns, Persistence.NATURE));
                if (!(restNature == null)) {
                  text = restNature.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  BooleanPointValues bpv = new BooleanPointValues();
                  while (stk.hasMoreTokens()) {
                    bpv.addPointValue(Boolean.parseBoolean(stk.nextToken()));
                  }
                  pointValue.setNature(bpv);
                }
                //Add this restraint to the Values object
                value = new DomainPointValue(pointValue);
                value.setNature(DiscreteDomainValue.POINT_RESTRAINT);
                value.setId(restraint.getAttributeValue(new QName(null, "label")));
                values.addPointValue((DomainPointValue) value);
              } //End reading <PointRestraint>

              //Read a <LineRestraint>
              if (restraint.getLocalName().trim().equals(Persistence.LINE_RESTRAINT)) {
                //Read the integration order
                //                int[] intOrder = {0, 0, 0};
                //                if (!(restraint.getAttributeValue(new QName(null, "intOrd")) == null)) {
                //                  intOrder[0] = Integer.parseInt(restraint.getAttributeValue(new QName(null, "intOrd")));
                //                }
                //Setting the ArrayList for the point loads
                ArrayList<PointValue> pointValues = new ArrayList<>();
                //Read the point loads of this line
                Iterator<OMElement> pointValuesIterator = restraint.getChildElements();
                while (pointValuesIterator.hasNext()) {
                  //Read the <PointLoad>
                  OMElement aux = pointValuesIterator.next();
                  if (!(aux == null) && aux.getLocalName().trim().equals(Persistence.POINT_RESTRAINT)) {
                    pointValue = new PointValue();
                    //Read the <Point>
                    OMElement coords = restraint.getFirstChildWithName(new QName(ns, Persistence.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Reading the <Value>
                    OMElement restValue = restraint.getFirstChildWithName(new QName(ns, Persistence.VALUE));
                    if (!(restValue == null)) {
                      text = restValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      DoublePointValues dpv = new DoublePointValues();
                      while (stk.hasMoreTokens()) {
                        dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                      }
                      pointValue.setValue(dpv);
                    }
                    //Reading the <Nature> of this restraint
                    OMElement restNature = restraint.getFirstChildWithName(new QName(ns, Persistence.NATURE));
                    if (!(restNature == null)) {
                      text = restNature.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      BooleanPointValues bpv = new BooleanPointValues();
                      while (stk.hasMoreTokens()) {
                        bpv.addPointValue(Boolean.parseBoolean(stk.nextToken()));
                      }
                      pointValue.setNature(bpv);
                    }
                  }
                }
                //Adding this line restraint to the list
                value = new DomainLineValue(pointValues);
                value.setNature(DiscreteDomainValue.LINE_RESTRAINT);
                value.setId(restraint.getAttributeValue(new QName(null, "label")));
                values.addLineValue((DomainLineValue) value);
              } //End reading <LineRestraint>

              //Read an <AreaRestraint>
              if (restraint.getLocalName().trim().equals(Persistence.AREA_RESTRAINT)) {
                //Read the integration order
                //                int[] intOrder = {0, 0, 0};
                //                if (!(restraint.getAttributeValue(new QName(null, "intOrd")) == null)) {
                //                  text = restraint.getAttributeValue(new QName(null, "intOrd")).trim();
                //                  StringTokenizer stk = new StringTokenizer(text, " ");
                //                  intOrder[0] = Integer.parseInt(stk.nextToken());
                //                  intOrder[1] = Integer.parseInt(stk.nextToken());
                //                }
                //Setting the ArrayList for the point loads
                ArrayList<PointValue> pointValues = new ArrayList<>();
                //Read the point loads of this line
                Iterator<OMElement> pointValuesIterator = restraint.getChildElements();
                while (pointValuesIterator.hasNext()) {
                  //Read the <PointLoad>
                  OMElement aux = pointValuesIterator.next();
                  if (!(aux == null) && aux.getLocalName().trim().equals(Persistence.POINT_RESTRAINT)) {
                    pointValue = new PointValue();
                    //Read the <Point>
                    OMElement coords = restraint.getFirstChildWithName(new QName(ns, Persistence.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Reading the <Value>
                    OMElement restValue = restraint.getFirstChildWithName(new QName(ns, Persistence.VALUE));
                    if (!(restValue == null)) {
                      text = restValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      DoublePointValues dpv = new DoublePointValues();
                      while (stk.hasMoreTokens()) {
                        dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                      }
                      pointValue.setValue(dpv);
                    }
                    //Reading the <Nature> of this restraint
                    OMElement restNature = restraint.getFirstChildWithName(new QName(ns, Persistence.NATURE));
                    if (!(restNature == null)) {
                      text = restNature.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      BooleanPointValues bpv = new BooleanPointValues();
                      while (stk.hasMoreTokens()) {
                        bpv.addPointValue(Boolean.parseBoolean(stk.nextToken()));
                      }
                      pointValue.setNature(bpv);
                    }
                  }
                }
                //Adding this line restraint to the list
                value = new DomainAreaValue(pointValues);
                value.setNature(DiscreteDomainValue.AREA_RESTRAINT);
                value.setId(restraint.getAttributeValue(new QName(null, "label")));
                values.addAreaValue((DomainAreaValue) value);
              } //End reading <AreaRestraint>

              //Read a <VolumeRestraint>
              if (restraint.getLocalName().trim().equals(Persistence.VOLUME_RESTRAINT)) {
                //Read the integration order
                //                int[] intOrder = {0, 0, 0};
                //                if (!(restraint.getAttributeValue(new QName(null, "intOrd")) == null)) {
                //                  text = restraint.getAttributeValue(new QName(null, "intOrd")).trim();
                //                  StringTokenizer stk = new StringTokenizer(text, " ");
                //                  intOrder[0] = Integer.parseInt(stk.nextToken());
                //                  intOrder[1] = Integer.parseInt(stk.nextToken());
                //                  intOrder[2] = Integer.parseInt(stk.nextToken());
                //                }
                //Setting the ArrayList for the point loads
                ArrayList<PointValue> pointValues = new ArrayList<>();
                //Read the point loads of this line
                Iterator<OMElement> pointValuesIterator = restraint.getChildElements();
                while (pointValuesIterator.hasNext()) {
                  //Read the <PointLoad>
                  OMElement aux = pointValuesIterator.next();
                  if (!(aux == null) && aux.getLocalName().trim().equals(Persistence.POINT_RESTRAINT)) {
                    pointValue = new PointValue();
                    //Read the <Point>
                    OMElement coords = restraint.getFirstChildWithName(new QName(ns, Persistence.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Reading the <Value>
                    OMElement restValue = restraint.getFirstChildWithName(new QName(ns, Persistence.VALUE));
                    if (!(restValue == null)) {
                      text = restValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      DoublePointValues dpv = new DoublePointValues();
                      while (stk.hasMoreTokens()) {
                        dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                      }
                      pointValue.setValue(dpv);
                    }
                    //Reading the <Nature> of this restraint
                    OMElement restNature = restraint.getFirstChildWithName(new QName(ns, Persistence.NATURE));
                    if (!(restNature == null)) {
                      text = restNature.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      BooleanPointValues bpv = new BooleanPointValues();
                      while (stk.hasMoreTokens()) {
                        bpv.addPointValue(Boolean.parseBoolean(stk.nextToken()));
                      }
                      pointValue.setNature(bpv);
                    }
                  }
                }
                //Adding this volume restraint to the list
                value = new DomainVolumeValue(pointValues);
                value.setNature(DiscreteDomainValue.VOLUME_RESTRAINT);
                value.setId(restraint.getAttributeValue(new QName(null, "label")));
                values.addVolumeValue((DomainVolumeValue) value);
              } //End <VolumeRestraint>
            }
          } //End of the iterations over the restraints of a restraintsElement
          restraintsList.add(values);
        }
      } //End of the iterations over the restraints
    } else {
      restraintsList = null;
    }
    this.restraintsList = restraintsList;
    return restraintsList;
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

  /**
   * Return the loadings list.
   * @return the loadings list
   */
  public ArrayList<ValuesSet> getLoadingsList() {
    return loadingsList;
  }

  /**
   * Set the loadings list.
   * @param loadingsList the loadings list to set
   */
  public void setLoadingsList(ArrayList<ValuesSet> loadingsList) {
    this.loadingsList = loadingsList;
  }

  /**
   * Return the restraints list.
   * @return the restraints list
   */
  public ArrayList<ValuesSet> getRestraintsList() {
    return restraintsList;
  }

  /**
   * Set the restraints list.
   * @param restraintsList the restraints list to set
   */
  public void setRestraintsList(ArrayList<ValuesSet> restraintsList) {
    this.restraintsList = restraintsList;
  }

}
