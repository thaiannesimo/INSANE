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
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DiscreteLineValue;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DiscretePointValue;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DiscreteDomainValue;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DiscreteVolumeValue;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DiscreteValues;
import br.ufmg.dees.insane.model.physicalmodel.PhysicalModel;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.L3Curve;
import br.ufmg.dees.insane.util.geometry.L4Curve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.HarmonicFunction;
import br.ufmg.dees.insane.util.scalarfunction.RampFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;
import br.ufmg.dees.insane.util.values.PointValue;

/**
 * A container of static methods for the persistence of 
 * different objects.
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class PersistenceMethodsTest {

  public static final String LABEL = "Label";
  public static final String TYPE = "Type";

  public static final String SOLUTION = "Solution";
  public static final String STEADY_STATE = "SteadyState";

  public static final String PHYSICAL_MODEL = "PhysicalModel";
  public static final String ATTRIBUTES = "Attributes";

  public static final String GEOMETRIC_MODEL = "GeometricModel";
  public static final String VERTEX_LIST = "VertexList";
  public static final String VERTEX = "Vertex";
  public static final String COORDINATES = "Coord";

  public static final String EDGE_LIST = "EdgeList";
  public static final String EDGE = "Edge";
  public static final String VERTEX_INCIDENCE = "VertexIncidence";
  public static final String SHAPE = "Shape";
  public static final String CIRCLE = "Circle";
  public static final String ARC = "Arc";
  public static final String L3_CURVE = "L3Curve";
  public static final String QUADRATIC_CURVE = "QuadraticCurve";
  public static final String L4_CURVE = "L4Curve";
  public static final String CUBIC_CURVE = "CubicCurve";
  public static final String FACE_LIST = "FaceList";
  public static final String FACE = "Face";
  public static final String EDGE_INCIDENCE = "EdgeIncidence";
  public static final String HOLE = "Hole";

  public static final String LOADING_LIST = "LoadingList";
  public static final String LOADING = "Loading";
  public static final String NODE_LOAD = "NodeLoad";
  public static final String POINT_LOAD = "PointLoad";
  public static final String LINE_LOAD = "LineLoad";
  public static final String AREA_LOAD = "AreaLoad";
  public static final String VOLUME_LOAD = "VolumeLoad";
  public static final String POINT = "Point";
  public static final String VALUE = "Value";
  public static final String INTEGRATION_ORDER = "intOrder";

  public static final String RESTRAINT_LIST = "RestraintList";
  public static final String RESTRAINT = "Restraint";
  public static final String POINT_RESTRAINT = "PointRestraint";
  public static final String LINE_RESTRAINT = "LineRestraint";
  public static final String AREA_RESTRAINT = "AreaRestraint";
  public static final String VOLUME_RESTRAINT = "VolumeRestraint";
  public static final String NATURE = "Nature";

  public static final String SCALAR_FUNCTIONS = "ScalarFunctions";
  public static final String SCALAR_FUNCTION = "ScalarFunction";
  
  public static final String LOAD_COMBINATIONS = "LoadCombinations";
  public static final String LOAD_COMBINATION = "LoadCombination";
  public static final String LOAD_CASE = "LoadCase";
  public static final String IS_INCREMENTAL = "inc";
  





  /**
   * Fill a solution from the input file.
   * @param omElement the xml child representing the solution
   * @param ns the namespace
   * @return an instance of the class Solution
   * @throws Exception exception
   */
  public static Solution fillSolutionFromFile(OMElement omElement, String ns) throws Exception {

    //Read the <Solution>
    OMElement solutionElement = omElement.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.SOLUTION));

    //The solution
    Solution solution;

    //Initialize the solution
    if ((solutionElement.getAttributeValue(new QName(null, "class"))).trim().equals(PersistenceMethodsTest.STEADY_STATE)) {
      solution = new SteadyState();
    } else {
      throw new Exception("Invalid Solution Class");
    }

    return solution;
  }

  /**
   * Fill a physical model from the input file.
   * @param omElement the xml child representing the solution
   * @param ns the namespace
   * @return an instance of the class PhysicalModel
   * @throws Exception exception
   */
  public static PhysicalModel fillPhysicalModelFromFile(OMElement omElement, String ns) throws Exception {

    /* TODO set possible controls to check if some child is null ? */

    //Read the <PhysicalModel>
    OMElement physicalModelElement = omElement.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.PHYSICAL_MODEL));

    //The physical model
    PhysicalModel phmod = new PhysicalModel();

    //Fill the geometric model
    phmod.setDomainTopology(PersistenceMethodsTest.fillGeometricModelFromFile(physicalModelElement, ns));

    //Fill the attributes
    OMElement attributesElement = physicalModelElement.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.ATTRIBUTES));

    //Fill the loadings
    ArrayList<DiscreteValues> loadings = PersistenceMethodsTest.fillLoadingsFromFile(attributesElement, ns);
    ListIterator<DiscreteValues> loadValues = loadings.listIterator();
    while (loadValues.hasNext()) {
      phmod.addLoading(loadValues.next());
    }

    //Fill the restraints
    ArrayList<DiscreteValues> restraints = PersistenceMethodsTest.fillRestraintsFromFile(attributesElement, ns);
    ListIterator<DiscreteValues> rValues = restraints.listIterator();
    while (rValues.hasNext()) {
      phmod.addRestraints(rValues.next());
    }

    //Fill the scalar functions
    ArrayList<ScalarFunction> scalarFunctionsList = PersistenceMethodsTest.fillScalarFunctionsFromFile(attributesElement, ns);
    ListIterator<ScalarFunction> scalarFunctions = scalarFunctionsList.listIterator();
    while (scalarFunctions.hasNext()) {
      phmod.addScalarFunction(scalarFunctions.next());
    }

    //Fill the load combinations
    ArrayList<LoadCombination> loadCombinationsList = PersistenceMethodsTest.fillLoadCombinationsFromFile(attributesElement, ns, scalarFunctionsList);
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
  public static HalfEdgeDataStructure fillGeometricModelFromFile(OMElement omElement, String ns) {

    HashMap<String, Vertex> verticesMap = new HashMap<String, Vertex>();
    HashMap<String, Edge> edgesMap = new HashMap<String, Edge>();

    //Initialization of the half-edge data structure
    HalfEdgeDataStructure heds = new HalfEdgeDataStructure();

    //Read the <GeometricModel>
    OMElement geomModelElement = omElement.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.GEOMETRIC_MODEL));

    //Fills the vertices list
    OMElement verticesListElement = geomModelElement.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.VERTEX_LIST));
    LinkedList<Vertex> vertices = new LinkedList<>();

    String text;
    IPoint3d coord;
    OMElement aux;

    if (!(verticesListElement == null)) {
      Iterator<Vertex> verticesListIter = verticesListElement.getChildElements();
      while (verticesListIter.hasNext()) {
        OMElement isVertex = (OMElement) verticesListIter.next();
        // read each vertex
        if (!(isVertex == null) && (isVertex.getLocalName().trim().equals(PersistenceMethodsTest.VERTEX))) {
          Vertex vertex = new Vertex();
          vertex.setId((isVertex.getAttributeValue(new QName(null, PersistenceMethodsTest.LABEL))).trim());
          // Read "<Coord>"
          aux = isVertex.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.COORDINATES));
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
    OMElement edgeListElement = geomModelElement.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.EDGE_LIST));

    ConstructEdge opMe = new ConstructEdge(heds);
    OMElement aux2;

    // Read <EdgesList>
    if (!(edgeListElement == null)) {
      Iterator<Edge> edgeListIter = edgeListElement.getChildElements();
      while (edgeListIter.hasNext()) {
        OMElement isEdge = (OMElement) edgeListIter.next();
        // read each edge
        if (!(isEdge == null) && (isEdge.getLocalName().trim().equals(PersistenceMethodsTest.EDGE))) {
          String label = (isEdge.getAttributeValue(new QName(null, "label"))).trim();
          // Each edge has "Incidence"
          // Read "<Incidence>"
          aux = isEdge.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.VERTEX_INCIDENCE));
          aux2 = isEdge.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.SHAPE));
          if (!(aux == null)) {
            text = aux.getText().trim();
            String shape = aux2.getText().trim();
            StringTokenizer stk = new StringTokenizer(text, " \t\n\r");

            if (shape.equals(PersistenceMethodsTest.EDGE)) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());

              opMe.addEdge(start, end, label);
              edgesMap.put(label, opMe.getEdge());

            } else if (shape.equals(PersistenceMethodsTest.CIRCLE)) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex center = verticesMap.get(stk.nextToken());
              center.setCtrlVertex(true);

              Circle circle = new Circle(center.getCoords(), start.getCoords());
              opMe.addEdge(start, end, center, circle, label);

              edgesMap.put(label, opMe.getEdge());

            } else if (shape.equals(PersistenceMethodsTest.ARC)) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex center = verticesMap.get(stk.nextToken());
              IPoint3d iP3D = new IPoint3d(center.getCoords().getX() + 15.0, center.getCoords().getY(), center.getCoords().getZ());
              center.setCtrlVertex(true);

              Arc arc = new Arc(center.getCoords(), start.getCoords(), end.getCoords(), iP3D);
              opMe.addEdge(start, end, center, arc, label);
              edgesMap.put(label, opMe.getEdge());

            } else if (shape.equals(PersistenceMethodsTest.L3_CURVE)) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex ctrl = verticesMap.get(stk.nextToken());
              ctrl.setCtrlVertex(true);

              L3Curve l3curve = new L3Curve(start.getCoords(), ctrl.getCoords(), end.getCoords());
              opMe.addEdge(start, end, ctrl, l3curve, label);
              edgesMap.put(label, opMe.getEdge());

            } else if (shape.equals(PersistenceMethodsTest.QUADRATIC_CURVE)) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex ctrl = verticesMap.get(stk.nextToken());
              ctrl.setCtrlVertex(true);

              QuadraticCurve qcurve = new QuadraticCurve(start.getCoords(), ctrl.getCoords(), end.getCoords());
              opMe.addEdge(start, end, ctrl, null, qcurve, label);
              edgesMap.put(label, opMe.getEdge());

            } else if (shape.equals(PersistenceMethodsTest.L4_CURVE)) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex ctrl1 = verticesMap.get(stk.nextToken());
              Vertex ctrl2 = verticesMap.get(stk.nextToken());
              ctrl1.setCtrlVertex(true);
              ctrl2.setCtrlVertex(true);

              L4Curve l4curve = new L4Curve(start.getCoords(), ctrl1.getCoords(), ctrl2.getCoords(), end.getCoords());
              opMe.addEdge(start, end, ctrl1, ctrl2, l4curve, label);
              edgesMap.put(label, opMe.getEdge());

            } else if (shape.equals(PersistenceMethodsTest.CUBIC_CURVE)) {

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
    OMElement faceListElement = geomModelElement.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.FACE_LIST));

    ConstructFace opMf = new ConstructFace(heds);
    OMElement xmlElement;
    OMElement xmlElementHole;

    if (!(faceListElement == null)) {
      Iterator<Face> faceListIter = faceListElement.getChildElements();
      while (faceListIter.hasNext()) {
        OMElement isFace = (OMElement) faceListIter.next();
        // read each face
        if (!(isFace == null) && (isFace.getLocalName().trim().equals(PersistenceMethodsTest.FACE))) {
          // Face face = new Face();
          // face.setId((isFace.getAttributeValue(new QName(null,
          // "label"))).trim());

          // Each face has "Incidence"
          // Read "<Incidence>"
          xmlElement = isFace.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.EDGE_INCIDENCE));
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
            Iterator<Edge> holeChildren = isFace.getChildrenWithName(new QName(ns, PersistenceMethodsTest.HOLE));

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

  //  public static LinkedList<Face> fillFacesListFromFile(OMElement geomModelElement, String ns) {
  //    // TODO Auto-generated method stub
  //    return null;
  //  }
  //
  //  public static LinkedList<Edge> fillEdgesListFromFile(OMElement geomModelElement, String ns) {
  //    // TODO Auto-generated method stub
  //    return null;
  //  }
  //
  //  /**
  //   * Fills a vertices list from an input file.
  //   * @param omElement the xml child representing the vertices list
  //   * @param ns the namespace
  //   * @return a linked list containing the vertices
  //   */
  //  public static LinkedList<Vertex> fillVerticesListFromFile(OMElement omElement, String ns) {
  //    // TODO Auto-generated method stub
  //    return null;
  //  }

  /**
   * Return an ArrayList of Values objects representing a set of loadings, as defined in the 
   * input file.
   * @param omElement a child of the XML input file
   * @param ns the namespace
   * @return the list of loadings
   */
  @SuppressWarnings("unchecked")
  public static ArrayList<DiscreteValues> fillLoadingsFromFile(OMElement omElement, String ns) {

    //Initialization of a values object to fill the loadings list
    DiscreteValues values;

    //Initialization of the loadings list
    ArrayList<DiscreteValues> loadingsList;

    //Set an auxiliary OMElement attribute for the identification of a loading (Values object)
    OMElement loading;

    //Set an auxiliary String attribute
    String text;

    //Set and auxiliary DomainValue
    DiscreteDomainValue value;

    //Set an auxiliary PointValue
    PointValue pointValue;

    //Read the <LoadingList> (List of Values objects)
    OMElement loadingsListElement = omElement.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.LOADING_LIST));

    if (!(loadingsListElement == null)) {

      //Initialization of the loading list
      loadingsList = new ArrayList<>();

      //Iteration over the sets of loadings
      Iterator<OMElement> loadingsIterator = loadingsListElement.getChildElements();
      while (loadingsIterator.hasNext()) {

        OMElement loadingElement = loadingsIterator.next();
        //Read each child <Loading> (object Values)
        if (!(loadingElement == null) && loadingElement.getLocalName().trim().equals(PersistenceMethodsTest.LOADING)) {

          //Initialize of a new values object and set its label
          values = new DiscreteValues();
          values.setLabel(loadingElement.getAttributeValue(new QName(null, PersistenceMethodsTest.LABEL)));
          //Read the each value of this set of loadings (read the elements inside the Values object)
          Iterator<OMElement> loadsIterator = loadingElement.getChildElements();
          while (loadsIterator.hasNext()) {

            loading = loadsIterator.next();
            if (!(loading == null)) {

              //Read a <NodeLoad>
              if (loading.getLocalName().trim().equals(PersistenceMethodsTest.NODE_LOAD)) {
                /* TODO How to temporary store this information to fill the model later? */
              }

              //Read a <PointLoad>
              if (loading.getLocalName().trim().equals(PersistenceMethodsTest.POINT_LOAD)) {
                pointValue = new PointValue();
                //Read the coordinates
                OMElement coords = loading.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.POINT));
                if (!(coords == null)) {
                  text = coords.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  double x = Double.parseDouble(stk.nextToken());
                  double y = Double.parseDouble(stk.nextToken());
                  double z = Double.parseDouble(stk.nextToken());
                  pointValue.setCoord(new IPoint3d(x, y, z));
                }
                //Read the point load
                OMElement loadValue = loading.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.VALUE));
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
                value = new DiscretePointValue(pointValue);
                value.setNature(DiscreteDomainValue.POINT_DUAL_VARIABLE);
                values.addPointValue((DiscretePointValue) value);
              } //End reading <PointLoad>

              //Reading a <LineLoad>
              if (loading.getLocalName().trim().equals(PersistenceMethodsTest.LINE_LOAD)) {
                //Read the integration order
                int[] intOrder = {0, 0, 0};
                if (!(loading.getAttributeValue(new QName(null, PersistenceMethodsTest.INTEGRATION_ORDER)) == null)) {
                  intOrder[0] = Integer.parseInt(loading.getAttributeValue(new QName(null, PersistenceMethodsTest.INTEGRATION_ORDER)));
                }
                //Setting the ArrayList for the point loads
                ArrayList<PointValue> pointValues = new ArrayList<>();
                //Read the point loads of this line
                Iterator<OMElement> pointValuesIterator = loading.getChildElements();
                while (pointValuesIterator.hasNext()) {
                  //Read the <PointLoad>
                  OMElement aux = pointValuesIterator.next();
                  if (!(aux == null) && aux.getLocalName().trim().equals(PersistenceMethodsTest.POINT_LOAD)) {
                    pointValue = new PointValue();
                    //Read the coordinates
                    OMElement coords = loading.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Read the point load
                    OMElement loadValue = loading.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.VALUE));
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
                value = new DiscreteLineValue(pointValues, intOrder);
                value.setNature(DiscreteDomainValue.FIELD_DUAL_VARIABLE);
                values.addLineValue((DiscreteLineValue) value);
              }
              if (loading.getLocalName().trim().equals(PersistenceMethodsTest.AREA_LOAD)) {
                //Read the integration order
                int[] intOrder = {0, 0, 0};
                if (!(loading.getAttributeValue(new QName(null, PersistenceMethodsTest.INTEGRATION_ORDER)) == null)) {
                  text = loading.getAttributeValue(new QName(null, PersistenceMethodsTest.INTEGRATION_ORDER)).trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  intOrder[0] = Integer.parseInt(stk.nextToken());
                  intOrder[1] = Integer.parseInt(stk.nextToken());
                }
                //Setting the ArrayList for the point loads
                ArrayList<PointValue> pointValues = new ArrayList<>();
                //Read the point loads of this area
                Iterator<OMElement> pointValuesIterator = loading.getChildElements();
                while (pointValuesIterator.hasNext()) {
                  //Read the <PointLoad>
                  OMElement aux = pointValuesIterator.next();
                  if (!(aux == null) && aux.getLocalName().trim().equals(PersistenceMethodsTest.POINT_LOAD)) {
                    pointValue = new PointValue();
                    //Read the coordinates
                    OMElement coords = loading.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Read the point load
                    OMElement loadValue = loading.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.VALUE));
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
                value = new DiscreteAreaValue(pointValues, intOrder);
                value.setNature(DiscreteDomainValue.FIELD_DUAL_VARIABLE);
                values.addAreaValue((DiscreteAreaValue) value);
              }
              if (loading.getLocalName().trim().equals(PersistenceMethodsTest.VOLUME_LOAD)) {
                //Read the integration order
                int[] intOrder = {0, 0, 0};
                if (!(loading.getAttributeValue(new QName(null, PersistenceMethodsTest.INTEGRATION_ORDER)) == null)) {
                  text = loading.getAttributeValue(new QName(null, PersistenceMethodsTest.INTEGRATION_ORDER)).trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  intOrder[0] = Integer.parseInt(stk.nextToken());
                  intOrder[1] = Integer.parseInt(stk.nextToken());
                  intOrder[2] = Integer.parseInt(stk.nextToken());
                }
                //Setting the ArrayList for the point loads
                ArrayList<PointValue> pointValues = new ArrayList<>();
                //Read the point loads of this area
                Iterator<OMElement> pointValuesIterator = loading.getChildElements();
                while (pointValuesIterator.hasNext()) {
                  //Read the <PointLoad>
                  OMElement aux = pointValuesIterator.next();
                  if (!(aux == null) && aux.getLocalName().trim().equals(PersistenceMethodsTest.POINT_LOAD)) {
                    pointValue = new PointValue();
                    //Read the coordinates
                    OMElement coords = loading.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Read the point load
                    OMElement loadValue = loading.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.VALUE));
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
                value = new DiscreteVolumeValue(pointValues, intOrder);
                value.setNature(DiscreteDomainValue.FIELD_DUAL_VARIABLE);
                values.addVolumeValues((DiscreteVolumeValue) value);
              }
            }
          } //End of the iterations over the loads of a loadingElement
          loadingsList.add(values);
        }
      } //End of the iterations over the loadings

    } else {
      loadingsList = null;
    }

    return loadingsList;
  }

  /**
   * Return an ArrayList of Values objects representing a set of restraints, as defined in the 
   * input file.
   * @param omElement a child of the XML input file
   * @param ns the namespace
   * @return the list of restraints
   */
  @SuppressWarnings("unchecked")
  public static ArrayList<DiscreteValues> fillRestraintsFromFile(OMElement omElement, String ns) {

    //Initialization of a values object to fill the restraints list
    DiscreteValues values;

    //Initialization of the restraints list
    ArrayList<DiscreteValues> restraintsList;

    //Set an auxiliary OMElement attribute for the identification of a restraints set (Values object)
    OMElement restraint;

    //Set an auxiliary String attribute
    String text;

    //Set and auxiliary DomainValue
    DiscreteDomainValue value;

    //Set an auxiliary PointValue
    PointValue pointValue;

    //Read the <RestraintList> (List of Values objects)
    OMElement restraintsListElement = omElement.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.RESTRAINT_LIST));

    if (!(restraintsListElement == null)) {

      //Initialization of the restaints list
      restraintsList = new ArrayList<>();

      //Iteration over the set of restraints
      Iterator<OMElement> restraintsIterator = restraintsListElement.getChildElements();
      while (restraintsIterator.hasNext()) {

        OMElement restraintElement = restraintsIterator.next();
        //Read each child <Reastraint> (Values object)
        if (!(restraintElement == null) && restraintElement.getLocalName().trim().equals(PersistenceMethodsTest.RESTRAINT)) {

          //Initialization of a new Values object and set its label
          values = new DiscreteValues();
          values.setLabel(restraintElement.getAttributeValue(new QName(null, PersistenceMethodsTest.LABEL)));

          //Read the each value of this set of restraints (read the elements inside the Values object)
          Iterator<OMElement> valuesIterator = restraintElement.getChildElements();
          while (valuesIterator.hasNext()) {

            //Read the current restraint
            restraint = valuesIterator.next();
            if (!(restraint == null)) {

              //Read a <PointRestraint>
              if (restraint.getLocalName().trim().equals(PersistenceMethodsTest.POINT_RESTRAINT)) {
                pointValue = new PointValue();
                //Reading the <Point>
                OMElement coords = restraint.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.POINT));
                if (!(coords == null)) {
                  text = coords.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  double x = Double.parseDouble(stk.nextToken());
                  double y = Double.parseDouble(stk.nextToken());
                  double z = Double.parseDouble(stk.nextToken());
                  pointValue.setCoord(new IPoint3d(x, y, z));
                }
                //Reading the <Value>
                OMElement restValue = restraint.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.VALUE));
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
                OMElement restNature = restraint.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.NATURE));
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
                value = new DiscretePointValue(pointValue);
                value.setNature(DiscreteDomainValue.POINT_RESTRAINT);
                values.addPointValue((DiscretePointValue) value);
              } //End reading <PointRestraint>

              //Read a <LineRestraint>
              if (restraint.getLocalName().trim().equals(PersistenceMethodsTest.LINE_RESTRAINT)) {
                //Read the integration order
                int[] intOrder = {0, 0, 0};
                if (!(restraint.getAttributeValue(new QName(null, PersistenceMethodsTest.INTEGRATION_ORDER)) == null)) {
                  intOrder[0] = Integer.parseInt(restraint.getAttributeValue(new QName(null, PersistenceMethodsTest.INTEGRATION_ORDER)));
                }
                //Setting the ArrayList for the point loads
                ArrayList<PointValue> pointValues = new ArrayList<>();
                //Read the point loads of this line
                Iterator<OMElement> pointValuesIterator = restraint.getChildElements();
                while (pointValuesIterator.hasNext()) {
                  //Read the <PointLoad>
                  OMElement aux = pointValuesIterator.next();
                  if (!(aux == null) && aux.getLocalName().trim().equals(PersistenceMethodsTest.POINT_RESTRAINT)) {
                    pointValue = new PointValue();
                    //Read the <Point>
                    OMElement coords = restraint.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Reading the <Value>
                    OMElement restValue = restraint.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.VALUE));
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
                    OMElement restNature = restraint.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.NATURE));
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
                value = new DiscreteLineValue(pointValues, intOrder);
                value.setNature(DiscreteDomainValue.LINE_RESTRAINT);
                values.addLineValue((DiscreteLineValue) value);
              } //End reading <LineRestraint>

              //Read an <AreaRestraint>
              if (restraint.getLocalName().trim().equals(PersistenceMethodsTest.AREA_RESTRAINT)) {
                //Read the integration order
                int[] intOrder = {0, 0, 0};
                if (!(restraint.getAttributeValue(new QName(null, PersistenceMethodsTest.INTEGRATION_ORDER)) == null)) {
                  text = restraint.getAttributeValue(new QName(null, PersistenceMethodsTest.INTEGRATION_ORDER)).trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  intOrder[0] = Integer.parseInt(stk.nextToken());
                  intOrder[1] = Integer.parseInt(stk.nextToken());
                }
                //Setting the ArrayList for the point loads
                ArrayList<PointValue> pointValues = new ArrayList<>();
                //Read the point loads of this line
                Iterator<OMElement> pointValuesIterator = restraint.getChildElements();
                while (pointValuesIterator.hasNext()) {
                  //Read the <PointLoad>
                  OMElement aux = pointValuesIterator.next();
                  if (!(aux == null) && aux.getLocalName().trim().equals(PersistenceMethodsTest.POINT_RESTRAINT)) {
                    pointValue = new PointValue();
                    //Read the <Point>
                    OMElement coords = restraint.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Reading the <Value>
                    OMElement restValue = restraint.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.VALUE));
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
                    OMElement restNature = restraint.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.NATURE));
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
                value = new DiscreteAreaValue(pointValues, intOrder);
                value.setNature(DiscreteDomainValue.AREA_RESTRAINT);
                values.addAreaValue((DiscreteAreaValue) value);
              } //End reading <AreaRestraint>

              //Read a <VolumeRestraint>
              if (restraint.getLocalName().trim().equals(PersistenceMethodsTest.VOLUME_RESTRAINT)) {
                //Read the integration order
                int[] intOrder = {0, 0, 0};
                if (!(restraint.getAttributeValue(new QName(null, PersistenceMethodsTest.INTEGRATION_ORDER)) == null)) {
                  text = restraint.getAttributeValue(new QName(null, PersistenceMethodsTest.INTEGRATION_ORDER)).trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  intOrder[0] = Integer.parseInt(stk.nextToken());
                  intOrder[1] = Integer.parseInt(stk.nextToken());
                  intOrder[2] = Integer.parseInt(stk.nextToken());
                }
                //Setting the ArrayList for the point loads
                ArrayList<PointValue> pointValues = new ArrayList<>();
                //Read the point loads of this line
                Iterator<OMElement> pointValuesIterator = restraint.getChildElements();
                while (pointValuesIterator.hasNext()) {
                  //Read the <PointLoad>
                  OMElement aux = pointValuesIterator.next();
                  if (!(aux == null) && aux.getLocalName().trim().equals(PersistenceMethodsTest.POINT_RESTRAINT)) {
                    pointValue = new PointValue();
                    //Read the <Point>
                    OMElement coords = restraint.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Reading the <Value>
                    OMElement restValue = restraint.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.VALUE));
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
                    OMElement restNature = restraint.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.NATURE));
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
                value = new DiscreteVolumeValue(pointValues, intOrder);
                value.setNature(DiscreteDomainValue.VOLUME_RESTRAINT);
                values.addVolumeValues((DiscreteVolumeValue) value);
              } //End <VolumeRestraint>
            }
          } //End of the iterations over the restraints of a restraintsElement
          restraintsList.add(values);
        }
      } //End of the iterations over the restraints
    } else {
      restraintsList = null;
    }
    return restraintsList;
  }

  /**
   * Return an ArrayList of ScalarFunction objects.
   * @param omElement the child of the XML input file containing the scalar functions
   * @param ns the namespace
   * @return an ArrayList containing the ScalarFunction objects
   * @throws Exception exception
   */
  @SuppressWarnings("unchecked")
  public static ArrayList<ScalarFunction> fillScalarFunctionsFromFile(OMElement omElement, String ns) throws Exception {

    //Initialization of the scalar functions list
    ArrayList<ScalarFunction> scalarFunctionsList;

    //Set an auxiliary ScalarFunction attribute for the identification of a scalar function
    ScalarFunction scalarFunction;

    //Set an auxiliary String attribute
    String text;

    //Auxiliary OMElement
    OMElement aux;

    //Read the <ScalarFunctions>
    OMElement scalarFunctionsListElement = omElement.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.SCALAR_FUNCTIONS));
    if (!(scalarFunctionsListElement == null)) {

      //Initilization of the scalar functions list
      scalarFunctionsList = new ArrayList<>();

      //Iteration over the scalar functions
      Iterator<OMElement> scalarFunctionsIterator = scalarFunctionsListElement.getChildElements();
      while (scalarFunctionsIterator.hasNext()) {

        //Read each scalar function
        OMElement scalarFunctionElement = scalarFunctionsIterator.next();
        if (!(scalarFunctionElement == null) && (scalarFunctionElement.getLocalName().trim().equals(PersistenceMethodsTest.SCALAR_FUNCTION))) {
          text = scalarFunctionElement.getAttributeValue(new QName(null, PersistenceMethodsTest.TYPE)).trim();
          String label = scalarFunctionElement.getAttributeValue(new QName(null, PersistenceMethodsTest.LABEL)).trim();
          if (text.equals("ConstantFunction")) {
            scalarFunction = new ConstantFunction();
          } else if (text.equals("RampFunction")) {
            scalarFunction = new RampFunction();
          } else if (text.equals("HarmonicFunction")) {
            scalarFunction = new HarmonicFunction();
          } else {
            scalarFunction = null;
            throw new Exception("Invalid ScalarFunction Element");
          }
          scalarFunction.setLabel(label);

          // Read "<Amplitude>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "Amplitude"));
          if (!(aux == null)) {
            scalarFunction.setAmplitude(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<Amplitude>"

          // Read "<PhaseAngle>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "PhaseAngle"));
          if (!(aux == null)) {
            scalarFunction.setPhaseAngle(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<PhaseAngle>"

          // Read "<Period>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "Period"));
          if (!(aux == null)) {
            scalarFunction.setPeriod(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<Period>"

          // Read "<Frequency>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "Frequency"));
          if (!(aux == null)) {
            ((HarmonicFunction) scalarFunction).setFrequency(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<Frequency>"

          // Read "<EndAmplitude>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "EndAmplitude"));
          if (!(aux == null)) {
            ((RampFunction) scalarFunction).setEndAmplitude(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<EndAmplitude>"

          // Read "<Duration>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "Duration"));
          if (!(aux == null)) {
            ((RampFunction) scalarFunction).setDuration(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<Duration>"

          // Read "<FunctionStart>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "FunctionStart"));
          if (!(aux == null)) {
            scalarFunction.setStart(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<FunctionStart>"

          // Read "<FunctionEnd>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "FunctionEnd"));
          if (!(aux == null)) {
            scalarFunction.setEnd(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<FunctionEnd>"
          //Adding this scalar function to the list
          scalarFunctionsList.add(scalarFunction);
        } // end of read each ScalarFunction
      } // end of while (scalarFunctionsIterator.hasNext())
    } else {
      scalarFunctionsList = null;
    } // end of scalarFunctionsElement
    return scalarFunctionsList;
  }

  /**
   * Returns an ArrayList containing the load combinations.
   * @param omElement a child of the XML input file defining the load combinations
   * @param ns the namespace
   * @return the ArrayList containing the load combinations
   */
  public static ArrayList<LoadCombination> fillLoadCombinationsFromFile(OMElement omElement, String ns, ArrayList<ScalarFunction> sfs) {

    //Initialization of the load combinations list
    ArrayList<LoadCombination> loadCombinationsList;

    //Set an auxiliary LoadCombination attribute for the identification of a load combination
    LoadCombination loadCombination;
    
    //Set an auxiliary LoadCase attribute
    LoadCase loadCase;

    //Set an auxiliary String attribute
    String text;

    //Auxiliary OMElement
    OMElement aux;

    //Reading the <LoadCombination>
    OMElement loadCombinationsListElement = omElement.getFirstChildWithName(new QName(ns, PersistenceMethodsTest.LOAD_COMBINATIONS));
    if (!(loadCombinationsListElement == null)) {
      //Initialization of the LoadCombination list
      loadCombinationsList = new ArrayList<>();
      
      //Reading each child of the load combinations list
      Iterator<OMElement> loadCombinationIterator = loadCombinationsListElement.getChildElements();
      while (loadCombinationIterator.hasNext()) {
        
        OMElement loadCombinationElement = loadCombinationIterator.next();
        // read each LoadCombination
        if (!(loadCombinationElement == null) && (loadCombinationElement.getLocalName().trim().equals(PersistenceMethodsTest.LOAD_COMBINATION))) {
          loadCase = null;
          loadCombination = new LoadCombination();
          loadCombination.setLabel(loadCombinationElement.getAttributeValue(new QName(null, PersistenceMethodsTest.LABEL)).trim());
          // read all LoadCases
          Iterator<OMElement> loadCaseIter = loadCombinationElement.getChildElements();
          while (loadCaseIter.hasNext()) {
            // Read each "<LoadCase ...>"
            aux = loadCaseIter.next();
            if (!(aux == null) && (aux.getLocalName().trim().equals(PersistenceMethodsTest.LOAD_CASE))) {
              text = aux.getText().trim();
              loadCase = new LoadCase();
              loadCase.setLabel(aux.getAttributeValue(new QName(null, PersistenceMethodsTest.LOADING)).trim());
              loadCase.setIsIncremental(Boolean.parseBoolean(aux.getAttributeValue(new QName(null, PersistenceMethodsTest.IS_INCREMENTAL)).trim()));
              ListIterator<ScalarFunction> scalarFunctionsList = sfs.listIterator();
              while (scalarFunctionsList.hasNext()) {
                ScalarFunction sf = scalarFunctionsList.next();
                if (sf.getLabel().equals(aux.getAttributeValue(new QName(null, PersistenceMethodsTest.SCALAR_FUNCTION)))) {
                  loadCase.setScalarFunction(sf);
                }
              }
              loadCombination.add(loadCase);
            } // end of Read each "<LoadCase ...>"
          } // end of while (LoadCaseIter.hasNext()) {
          loadCombinationsList.add(loadCombination);
        } // end of each LoadCombination
      } // end of while (LoadCombinationIter.hasNext()) {
    } else {
      loadCombinationsList = null;
    } // end of LoadCombinationsElement
    return loadCombinationsList;
  }


}
