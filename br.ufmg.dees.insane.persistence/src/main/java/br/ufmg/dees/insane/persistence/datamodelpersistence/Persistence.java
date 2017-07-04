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
import java.util.Iterator;
import java.util.ListIterator;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMElement;

import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DomainAreaValue;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DomainLineValue;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DomainPointValue;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DomainValue;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DomainVolumeValue;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.Values;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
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
 * A class for the persistence to or from XML files.
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class Persistence {

  /**
   * A solution.
   */
  private Solution solution;

  /**
   * A list of scalar functions.
   */
  private ArrayList<ScalarFunction> scalarFunctionsList = new ArrayList<>();

  /**
   * A list of load combinations.
   */
  private ArrayList<LoadCombination> loadCombinationsList = new ArrayList<>();

  /**
   * A list of loadings.
   */
  private ArrayList<Values> loadingsList = new ArrayList<>();

  /**
   * A list of restraints.
   */
  private ArrayList<Values> restraintsList = new ArrayList<>();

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
   * Default empty constructor.
   */
  public Persistence() {
  }

  /**
   * Fill a solution from the input file.
   * @param omElement the xml child representing the solution
   * @param ns the namespace
   * @throws Exception exception
   */
  public void fillSolutionFromFile(OMElement omElement, String ns) throws Exception {

    //Read the <Solution>
    OMElement solutionElement = omElement.getFirstChildWithName(new QName(ns, PersistenceMethods.SOLUTION));

    //Initialize the solution
    if ((solutionElement.getAttributeValue(new QName(null, "class"))).trim().equals(PersistenceMethods.STEADY_STATE)) {
      this.solution = new SteadyState();
    } else {
      throw new Exception("Invalid Solution Class");
    }
  }

  /**
   * Return an ArrayList of Values objects representing a set of loadings, as defined in the 
   * input file.
   * @param omElement a child of the XML input file
   * @param ns the namespace
   */
  @SuppressWarnings("unchecked")
  public void fillLoadingsFromFile(OMElement omElement, String ns) {

    //Initialization of a values object to fill the loadings list
    Values values;

    //Set an auxiliary OMElement attribute for the identification of a loading (Values object)
    OMElement loading;

    //Set an auxiliary String attribute
    String text;

    //Set and auxiliary DomainValue
    DomainValue value;

    //Set an auxiliary PointValue
    PointValue pointValue;

    //Read the <LoadingList> (List of Values objects)
    OMElement loadingsListElement = omElement.getFirstChildWithName(new QName(ns, PersistenceMethods.LOADING_LIST));

    if (!(loadingsListElement == null)) {

      //Iteration over the sets of loadings
      Iterator<OMElement> loadingsIterator = loadingsListElement.getChildElements();
      while (loadingsIterator.hasNext()) {

        OMElement loadingElement = loadingsIterator.next();
        //Read each child <Loading> (object Values)
        if (!(loadingElement == null) && loadingElement.getLocalName().trim().equals(PersistenceMethods.LOADING)) {

          //Initialize of a new values object and set its label
          values = new Values();
          values.setLabel(loadingElement.getAttributeValue(new QName(null, PersistenceMethods.LABEL)));
          //Read the each value of this set of loadings (read the elements inside the Values object)
          Iterator<OMElement> loadsIterator = loadingElement.getChildElements();
          while (loadsIterator.hasNext()) {

            loading = loadsIterator.next();
            if (!(loading == null)) {

              //Read a <NodeLoad>
              if (loading.getLocalName().trim().equals(PersistenceMethods.NODE_LOAD)) {
                /* TODO How to temporary store this information to fill the model later? */
              }

              //Read a <PointLoad>
              if (loading.getLocalName().trim().equals(PersistenceMethods.POINT_LOAD)) {
                pointValue = new PointValue();
                //Read the coordinates
                OMElement coords = loading.getFirstChildWithName(new QName(ns, PersistenceMethods.POINT));
                if (!(coords == null)) {
                  text = coords.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  double x = Double.parseDouble(stk.nextToken());
                  double y = Double.parseDouble(stk.nextToken());
                  double z = Double.parseDouble(stk.nextToken());
                  pointValue.setCoord(new IPoint3d(x, y, z));
                }
                //Read the point load
                OMElement loadValue = loading.getFirstChildWithName(new QName(ns, PersistenceMethods.VALUE));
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
                value.setNature(DomainValue.POINT_DUAL_VARIABLE);
                values.addPointValue((DomainPointValue) value);
              } //End reading <PointLoad>

              //Reading a <LineLoad>
              if (loading.getLocalName().trim().equals(PersistenceMethods.LINE_LOAD)) {
                //Read the integration order
                int[] intOrder = {0, 0, 0};
                if (!(loading.getAttributeValue(new QName(null, PersistenceMethods.INTEGRATION_ORDER)) == null)) {
                  intOrder[0] = Integer.parseInt(loading.getAttributeValue(new QName(null, PersistenceMethods.INTEGRATION_ORDER)));
                }
                //Setting the ArrayList for the point loads
                ArrayList<PointValue> pointValues = new ArrayList<>();
                //Read the point loads of this line
                Iterator<OMElement> pointValuesIterator = loading.getChildElements();
                while (pointValuesIterator.hasNext()) {
                  //Read the <PointLoad>
                  OMElement aux = pointValuesIterator.next();
                  if (!(aux == null) && aux.getLocalName().trim().equals(PersistenceMethods.POINT_LOAD)) {
                    pointValue = new PointValue();
                    //Read the coordinates
                    OMElement coords = loading.getFirstChildWithName(new QName(ns, PersistenceMethods.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Read the point load
                    OMElement loadValue = loading.getFirstChildWithName(new QName(ns, PersistenceMethods.VALUE));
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
                value = new DomainLineValue(pointValues, intOrder);
                value.setNature(DomainValue.FIELD_DUAL_VARIABLE);
                values.addLineValue((DomainLineValue) value);
              }
              if (loading.getLocalName().trim().equals(PersistenceMethods.AREA_LOAD)) {
                //Read the integration order
                int[] intOrder = {0, 0, 0};
                if (!(loading.getAttributeValue(new QName(null, PersistenceMethods.INTEGRATION_ORDER)) == null)) {
                  text = loading.getAttributeValue(new QName(null, PersistenceMethods.INTEGRATION_ORDER)).trim();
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
                  if (!(aux == null) && aux.getLocalName().trim().equals(PersistenceMethods.POINT_LOAD)) {
                    pointValue = new PointValue();
                    //Read the coordinates
                    OMElement coords = loading.getFirstChildWithName(new QName(ns, PersistenceMethods.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Read the point load
                    OMElement loadValue = loading.getFirstChildWithName(new QName(ns, PersistenceMethods.VALUE));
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
                value = new DomainAreaValue(pointValues, intOrder);
                value.setNature(DomainValue.FIELD_DUAL_VARIABLE);
                values.addAreaValue((DomainAreaValue) value);
              }
              if (loading.getLocalName().trim().equals(PersistenceMethods.VOLUME_LOAD)) {
                //Read the integration order
                int[] intOrder = {0, 0, 0};
                if (!(loading.getAttributeValue(new QName(null, PersistenceMethods.INTEGRATION_ORDER)) == null)) {
                  text = loading.getAttributeValue(new QName(null, PersistenceMethods.INTEGRATION_ORDER)).trim();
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
                  if (!(aux == null) && aux.getLocalName().trim().equals(PersistenceMethods.POINT_LOAD)) {
                    pointValue = new PointValue();
                    //Read the coordinates
                    OMElement coords = loading.getFirstChildWithName(new QName(ns, PersistenceMethods.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Read the point load
                    OMElement loadValue = loading.getFirstChildWithName(new QName(ns, PersistenceMethods.VALUE));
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
                value = new DomainVolumeValue(pointValues, intOrder);
                value.setNature(DomainValue.FIELD_DUAL_VARIABLE);
                values.addVolumeValues((DomainVolumeValue) value);
              }
            }
          } //End of the iterations over the loads of a loadingElement
          this.loadingsList.add(values);
        }
      } //End of the iterations over the loadings
    }
  }

  /**
   * Return an ArrayList of Values objects representing a set of restraints, as defined in the 
   * input file.
   * @param omElement a child of the XML input file
   * @param ns the namespace
   */
  @SuppressWarnings("unchecked")
  public void fillRestraintsFromFile(OMElement omElement, String ns) {

    //Initialization of a values object to fill the restraints list
    Values values;

    //Set an auxiliary OMElement attribute for the identification of a restraints set (Values object)
    OMElement restraint;

    //Set an auxiliary String attribute
    String text;

    //Set and auxiliary DomainValue
    DomainValue value;

    //Set an auxiliary PointValue
    PointValue pointValue;

    //Read the <RestraintList> (List of Values objects)
    OMElement restraintsListElement = omElement.getFirstChildWithName(new QName(ns, PersistenceMethods.RESTRAINT_LIST));

    if (!(restraintsListElement == null)) {

      //Iteration over the set of restraints
      Iterator<OMElement> restraintsIterator = restraintsListElement.getChildElements();
      while (restraintsIterator.hasNext()) {

        OMElement restraintElement = restraintsIterator.next();
        //Read each child <Reastraint> (Values object)
        if (!(restraintElement == null) && restraintElement.getLocalName().trim().equals(PersistenceMethods.RESTRAINT)) {

          //Initialization of a new Values object and set its label
          values = new Values();
          values.setLabel(restraintElement.getAttributeValue(new QName(null, PersistenceMethods.LABEL)));

          //Read the each value of this set of restraints (read the elements inside the Values object)
          Iterator<OMElement> valuesIterator = restraintElement.getChildElements();
          while (valuesIterator.hasNext()) {

            //Read the current restraint
            restraint = valuesIterator.next();
            if (!(restraint == null)) {

              //Read a <PointRestraint>
              if (restraint.getLocalName().trim().equals(PersistenceMethods.POINT_RESTRAINT)) {
                pointValue = new PointValue();
                //Reading the <Point>
                OMElement coords = restraint.getFirstChildWithName(new QName(ns, PersistenceMethods.POINT));
                if (!(coords == null)) {
                  text = coords.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  double x = Double.parseDouble(stk.nextToken());
                  double y = Double.parseDouble(stk.nextToken());
                  double z = Double.parseDouble(stk.nextToken());
                  pointValue.setCoord(new IPoint3d(x, y, z));
                }
                //Reading the <Value>
                OMElement restValue = restraint.getFirstChildWithName(new QName(ns, PersistenceMethods.VALUE));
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
                OMElement restNature = restraint.getFirstChildWithName(new QName(ns, PersistenceMethods.NATURE));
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
                value.setNature(DomainValue.POINT_RESTRAINT);
                values.addPointValue((DomainPointValue) value);
              } //End reading <PointRestraint>

              //Read a <LineRestraint>
              if (restraint.getLocalName().trim().equals(PersistenceMethods.LINE_RESTRAINT)) {
                //Read the integration order
                int[] intOrder = {0, 0, 0};
                if (!(restraint.getAttributeValue(new QName(null, PersistenceMethods.INTEGRATION_ORDER)) == null)) {
                  intOrder[0] = Integer.parseInt(restraint.getAttributeValue(new QName(null, PersistenceMethods.INTEGRATION_ORDER)));
                }
                //Setting the ArrayList for the point loads
                ArrayList<PointValue> pointValues = new ArrayList<>();
                //Read the point loads of this line
                Iterator<OMElement> pointValuesIterator = restraint.getChildElements();
                while (pointValuesIterator.hasNext()) {
                  //Read the <PointLoad>
                  OMElement aux = pointValuesIterator.next();
                  if (!(aux == null) && aux.getLocalName().trim().equals(PersistenceMethods.POINT_RESTRAINT)) {
                    pointValue = new PointValue();
                    //Read the <Point>
                    OMElement coords = restraint.getFirstChildWithName(new QName(ns, PersistenceMethods.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Reading the <Value>
                    OMElement restValue = restraint.getFirstChildWithName(new QName(ns, PersistenceMethods.VALUE));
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
                    OMElement restNature = restraint.getFirstChildWithName(new QName(ns, PersistenceMethods.NATURE));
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
                value = new DomainLineValue(pointValues, intOrder);
                value.setNature(DomainValue.LINE_RESTRAINT);
                values.addLineValue((DomainLineValue) value);
              } //End reading <LineRestraint>

              //Read an <AreaRestraint>
              if (restraint.getLocalName().trim().equals(PersistenceMethods.AREA_RESTRAINT)) {
                //Read the integration order
                int[] intOrder = {0, 0, 0};
                if (!(restraint.getAttributeValue(new QName(null, PersistenceMethods.INTEGRATION_ORDER)) == null)) {
                  text = restraint.getAttributeValue(new QName(null, PersistenceMethods.INTEGRATION_ORDER)).trim();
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
                  if (!(aux == null) && aux.getLocalName().trim().equals(PersistenceMethods.POINT_RESTRAINT)) {
                    pointValue = new PointValue();
                    //Read the <Point>
                    OMElement coords = restraint.getFirstChildWithName(new QName(ns, PersistenceMethods.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Reading the <Value>
                    OMElement restValue = restraint.getFirstChildWithName(new QName(ns, PersistenceMethods.VALUE));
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
                    OMElement restNature = restraint.getFirstChildWithName(new QName(ns, PersistenceMethods.NATURE));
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
                value = new DomainAreaValue(pointValues, intOrder);
                value.setNature(DomainValue.AREA_RESTRAINT);
                values.addAreaValue((DomainAreaValue) value);
              } //End reading <AreaRestraint>

              //Read a <VolumeRestraint>
              if (restraint.getLocalName().trim().equals(PersistenceMethods.VOLUME_RESTRAINT)) {
                //Read the integration order
                int[] intOrder = {0, 0, 0};
                if (!(restraint.getAttributeValue(new QName(null, PersistenceMethods.INTEGRATION_ORDER)) == null)) {
                  text = restraint.getAttributeValue(new QName(null, PersistenceMethods.INTEGRATION_ORDER)).trim();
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
                  if (!(aux == null) && aux.getLocalName().trim().equals(PersistenceMethods.POINT_RESTRAINT)) {
                    pointValue = new PointValue();
                    //Read the <Point>
                    OMElement coords = restraint.getFirstChildWithName(new QName(ns, PersistenceMethods.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Reading the <Value>
                    OMElement restValue = restraint.getFirstChildWithName(new QName(ns, PersistenceMethods.VALUE));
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
                    OMElement restNature = restraint.getFirstChildWithName(new QName(ns, PersistenceMethods.NATURE));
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
                value = new DomainVolumeValue(pointValues, intOrder);
                value.setNature(DomainValue.VOLUME_RESTRAINT);
                values.addVolumeValues((DomainVolumeValue) value);
              } //End <VolumeRestraint>
            }
          } //End of the iterations over the restraints of a restraintsElement
          this.restraintsList.add(values);
        }
      } //End of the iterations over the restraints
    }
  }

  /**
   * Return an ArrayList of ScalarFunction objects.
   * @param omElement the child of the XML input file containing the scalar functions
   * @param ns the namespace
   * @return an ArrayList containing the ScalarFunction objects
   * @throws Exception exception
   */
  @SuppressWarnings("unchecked")
  public void fillScalarFunctionsFromFile(OMElement omElement, String ns) throws Exception {

    //Set an auxiliary ScalarFunction attribute for the identification of a scalar function
    ScalarFunction scalarFunction;

    //Set an auxiliary String attribute
    String text;

    //Auxiliary OMElement
    OMElement aux;

    //Read the <ScalarFunctions>
    OMElement scalarFunctionsListElement = omElement.getFirstChildWithName(new QName(ns, PersistenceMethods.SCALAR_FUNCTIONS));
    if (!(scalarFunctionsListElement == null)) {

      //Iteration over the scalar functions
      Iterator<OMElement> scalarFunctionsIterator = scalarFunctionsListElement.getChildElements();
      while (scalarFunctionsIterator.hasNext()) {

        //Read each scalar function
        OMElement scalarFunctionElement = scalarFunctionsIterator.next();
        if (!(scalarFunctionElement == null) && (scalarFunctionElement.getLocalName().trim().equals(PersistenceMethods.SCALAR_FUNCTION))) {
          text = scalarFunctionElement.getAttributeValue(new QName(null, PersistenceMethods.TYPE)).trim();
          String label = scalarFunctionElement.getAttributeValue(new QName(null, PersistenceMethods.LABEL)).trim();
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
          this.scalarFunctionsList.add(scalarFunction);
        } // end of read each ScalarFunction
      } // end of while (scalarFunctionsIterator.hasNext())
    } // end of scalarFunctionsElement
  }

  /**
   * Returns an ArrayList containing the load combinations.
   * @param omElement a child of the XML input file defining the load combinations
   * @param ns the namespace
   * @return the ArrayList containing the load combinations
   */
  @SuppressWarnings("unchecked")
  public void fillLoadCombinationsFromFile(OMElement omElement, String ns) {

    //Set an auxiliary LoadCombination attribute for the identification of a load combination
    LoadCombination loadCombination;
    
    //Set an auxiliary LoadCase attribute
    LoadCase loadCase;

    //Set an auxiliary String attribute
    String text;

    //Auxiliary OMElement
    OMElement aux;

    //Reading the <LoadCombination>
    OMElement loadCombinationsListElement = omElement.getFirstChildWithName(new QName(ns, PersistenceMethods.LOAD_COMBINATIONS));
    if (!(loadCombinationsListElement == null)) {
      
      //Reading each child of the load combinations list
      Iterator<OMElement> loadCombinationIterator = loadCombinationsListElement.getChildElements();
      while (loadCombinationIterator.hasNext()) {
        
        OMElement loadCombinationElement = loadCombinationIterator.next();
        // read each LoadCombination
        if (!(loadCombinationElement == null) && (loadCombinationElement.getLocalName().trim().equals(PersistenceMethods.LOAD_COMBINATION))) {
          loadCase = null;
          loadCombination = new LoadCombination();
          loadCombination.setLabel(loadCombinationElement.getAttributeValue(new QName(null, PersistenceMethods.LABEL)).trim());
          // read all LoadCases
          Iterator<OMElement> loadCaseIter = loadCombinationElement.getChildElements();
          while (loadCaseIter.hasNext()) {
            // Read each "<LoadCase ...>"
            aux = loadCaseIter.next();
            if (!(aux == null) && (aux.getLocalName().trim().equals(PersistenceMethods.LOAD_CASE))) {
              text = aux.getText().trim();
              loadCase = new LoadCase();
              loadCase.setLabel(aux.getAttributeValue(new QName(null, PersistenceMethods.LOADING)).trim());
              loadCase.setIsIncremental(Boolean.parseBoolean(aux.getAttributeValue(new QName(null, PersistenceMethods.IS_INCREMENTAL)).trim()));
              ListIterator<ScalarFunction> scalarFunctionsList = this.scalarFunctionsList.listIterator();
              while (scalarFunctionsList.hasNext()) {
                ScalarFunction sf = scalarFunctionsList.next();
                if (sf.getLabel().equals(aux.getAttributeValue(new QName(null, PersistenceMethods.SCALAR_FUNCTION)))) {
                  loadCase.setScalarFunction(sf);
                }
              }
              loadCombination.add(loadCase);
            } // end of Read each "<LoadCase ...>"
          } // end of while (LoadCaseIter.hasNext()) {
          loadCombinationsList.add(loadCombination);
        } // end of each LoadCombination
      } // end of while (LoadCombinationIter.hasNext()) {
    } // end of LoadCombinationsElement
  }
  
  /**
   * Returns the solution.
   * @return the solution
   */
  public Solution getSolution() {
    return solution;
  }

  /**
   * Set the solution.
   * @param solution the solution to set
   */
  public void setSolution(Solution solution) {
    this.solution = solution;
  }

  /**
   * Returns the list of scalar functions.
   * @return the list of scalar functions
   */
  public ArrayList<ScalarFunction> getScalarFunctionsList() {
    return scalarFunctionsList;
  }

  /**
   * Set the list of scalar functions
   * @param scalarFunctions the scalar functions to set
   */
  public void setScalarFunctionsList(ArrayList<ScalarFunction> scalarFunctions) {
    this.scalarFunctionsList = scalarFunctions;
  }

  /**
   * Returns the list of load combinations.
   * @return the list of load combinations
   */
  public ArrayList<LoadCombination> getLoadCombinationsList() {
    return loadCombinationsList;
  }

  /**
   * Set the list of load combinations.
   * @param loadCombinations the load combinations to set
   */
  public void setLoadCombinationsList(ArrayList<LoadCombination> loadCombinations) {
    this.loadCombinationsList = loadCombinations;
  }

  /**
   * Returns the list of loadings.
   * @return the list of loadings
   */
  public ArrayList<Values> getLoadingsList() {
    return loadingsList;
  }

  /**
   * Set the list of loadings.
   * @param loadings the loadings to set
   */
  public void setLoadingsList(ArrayList<Values> loadings) {
    this.loadingsList = loadings;
  }

  /**
   * Returns the list of restraints.
   * @return the list of restraints
   */
  public ArrayList<Values> getRestraintsList() {
    return restraintsList;
  }

  /**
   * Set the list of restraints.
   * @param restraints the restraints to set
   */
  public void setRestraintsList(ArrayList<Values> restraints) {
    this.restraintsList = restraints;
  }

}
