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

import br.ufmg.dees.insane.model.discretevalues.DiscreteAreaValue;
import br.ufmg.dees.insane.model.discretevalues.DiscreteDomainValue;
import br.ufmg.dees.insane.model.discretevalues.DiscreteLineValue;
import br.ufmg.dees.insane.model.discretevalues.DiscretePointValue;
import br.ufmg.dees.insane.model.discretevalues.DiscreteValues;
import br.ufmg.dees.insane.model.discretevalues.DiscreteVolumeValue;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.DiscontinuousEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.values.PointValue;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Observable;
import java.util.StringTokenizer;
import javax.xml.namespace.QName;
import org.apache.axiom.om.OMAbstractFactory;
import org.apache.axiom.om.OMElement;
import org.apache.axiom.om.OMFactory;

/**
 * A class for the persistence of a discrete model.
 * @author Lapo Gori
 * @since july 2017
 */
public class DiscreteModelPersistenceAsXml extends Persistence {
  
  /**
   * The discrete model.
   */
  private MeshfreeModel discreteModel;
  
  /**
   * A list of loadings.
   */
  private ArrayList<DiscreteValues> loadingsList = new ArrayList<>();

  /**
   * A list of restraints.
   */
  private ArrayList<DiscreteValues> restraintsList = new ArrayList<>();
  
  /**
   * The child for discrete model.
   */
  private OMElement elmDiscreteModel;

  /**
   * Default empty constructor.
   */
  public DiscreteModelPersistenceAsXml() {
  }
  
  /**
   * Return an ArrayList of Values objects representing a set of loadings, as defined in the 
   * input file.
   * @param omElement a child of the XML input file
   * @param ns the namespace
   */
  @SuppressWarnings("unchecked")
  public ArrayList<DiscreteValues> fillLoadingsFromFile(OMElement omElement, String ns) {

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
          values = new DiscreteValues();
          values.setLabel(loadingElement.getAttributeValue(new QName(null, "label")));
          //Read the each value of this set of loadings (read the elements inside the Values object)
          Iterator<OMElement> loadsIterator = loadingElement.getChildElements();
          while (loadsIterator.hasNext()) {

            loading = loadsIterator.next();
            if (!(loading == null)) {

              //Read a <NodeLoad>
              if (loading.getLocalName().trim().equals(Persistence.NODE_LOAD)) {
                /* TODO How to temporary store this information to fill the model later? */
              }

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
                value = new DiscretePointValue(pointValue);
                value.setNature(DiscreteDomainValue.POINT_DUAL_VARIABLE);
                values.addPointValue((DiscretePointValue) value);
              } //End reading <PointLoad>

              //Reading a <LineLoad>
              if (loading.getLocalName().trim().equals(Persistence.LINE_LOAD)) {
                //Read the integration order
                int[] intOrder = {0, 0, 0};
                if (!(loading.getAttributeValue(new QName(null, "intOrd")) == null)) {
                  intOrder[0] = Integer.parseInt(loading.getAttributeValue(new QName(null, "intOrd")));
                }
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
                value = new DiscreteLineValue(pointValues, intOrder);
                value.setNature(DiscreteDomainValue.FIELD_DUAL_VARIABLE);
                values.addLineValue((DiscreteLineValue) value);
              }
              if (loading.getLocalName().trim().equals(Persistence.AREA_LOAD)) {
                //Read the integration order
                int[] intOrder = {0, 0, 0};
                if (!(loading.getAttributeValue(new QName(null, "intOrd")) == null)) {
                  text = loading.getAttributeValue(new QName(null, "intOrd")).trim();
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
                value = new DiscreteAreaValue(pointValues, intOrder);
                value.setNature(DiscreteDomainValue.FIELD_DUAL_VARIABLE);
                values.addAreaValue((DiscreteAreaValue) value);
              }
              if (loading.getLocalName().trim().equals(Persistence.VOLUME_LOAD)) {
                //Read the integration order
                int[] intOrder = {0, 0, 0};
                if (!(loading.getAttributeValue(new QName(null, "intOrd")) == null)) {
                  text = loading.getAttributeValue(new QName(null, "intOrd")).trim();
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
  public ArrayList<DiscreteValues> fillRestraintsFromFile(OMElement omElement, String ns) {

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
          values = new DiscreteValues();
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
                value = new DiscretePointValue(pointValue);
                value.setNature(DiscreteDomainValue.POINT_RESTRAINT);
                values.addPointValue((DiscretePointValue) value);
              } //End reading <PointRestraint>

              //Read a <LineRestraint>
              if (restraint.getLocalName().trim().equals(Persistence.LINE_RESTRAINT)) {
                //Read the integration order
                int[] intOrder = {0, 0, 0};
                if (!(restraint.getAttributeValue(new QName(null, "intOrd")) == null)) {
                  intOrder[0] = Integer.parseInt(restraint.getAttributeValue(new QName(null, "intOrd")));
                }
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
                value = new DiscreteLineValue(pointValues, intOrder);
                value.setNature(DiscreteDomainValue.LINE_RESTRAINT);
                values.addLineValue((DiscreteLineValue) value);
              } //End reading <LineRestraint>

              //Read an <AreaRestraint>
              if (restraint.getLocalName().trim().equals(Persistence.AREA_RESTRAINT)) {
                //Read the integration order
                int[] intOrder = {0, 0, 0};
                if (!(restraint.getAttributeValue(new QName(null, "intOrd")) == null)) {
                  text = restraint.getAttributeValue(new QName(null, "intOrd")).trim();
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
                value = new DiscreteAreaValue(pointValues, intOrder);
                value.setNature(DiscreteDomainValue.AREA_RESTRAINT);
                values.addAreaValue((DiscreteAreaValue) value);
              } //End reading <AreaRestraint>

              //Read a <VolumeRestraint>
              if (restraint.getLocalName().trim().equals(Persistence.VOLUME_RESTRAINT)) {
                //Read the integration order
                int[] intOrder = {0, 0, 0};
                if (!(restraint.getAttributeValue(new QName(null, "intOrd")) == null)) {
                  text = restraint.getAttributeValue(new QName(null, "intOrd")).trim();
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
    this.restraintsList = restraintsList;
    return restraintsList;
  }

  /**
   * Generates an XLM file containing the data of the discrete model. 
   */
  public void fillFileFromInputData() {
    
    System.out.println("----------------------------------------------------");
    System.out.println("Fill the XML file of the discrete model");
    System.out.println("----------------------------------------------------");
    final long startTimeTot = System.currentTimeMillis();
    
    //Fill the <Solution>
    this.fillFileFromSolution();
    
    //Fill the <GeometricModel>
    this.setHeds(this.discreteModel.getDomainTopology());
    this.fillFileFromGeometricModel();
    
    //Fill the <DiscreteModel>
    this.fillFileFromDiscreteModelInputData();
    
    final long endTimeTot = System.currentTimeMillis();
    System.out.println("OPERATION SUCCEEDED");
    System.out.println("Total time:");
    System.out.println(endTimeTot - startTimeTot + " ms");
    System.out.println("----------------------------------------------------");
    
  }
  
  /**
   * Fill the XML file using the data from the discrete model.
   */
  public void fillFileFromDiscreteModelInputData() {
    
    // Setting the data format
    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    
    //Initialization of the child for the discrete model
    this.elmDiscreteModel = Persistence.getFac().createOMElement("DiscreteModel", "http://www.dees.ufmg.br", null);
    Persistence.getRoot().addChild(elmDiscreteModel);
    
    //Fill the <DiscreteModelParameters>
    this.fillFileFromDiscreteModelParameters();
    
    //Fill the <NodesList>
    this.fillFileFromNodesInputData();
    
    //Fill the <IntegrationDomainsList>
    this.fillFileFromIntegrationDomainsInputData();
    
    //Setting the output
    Persistence.setDocOutput(Persistence.getRoot());
    
  }
  
  /**
   * Fill the XML file using the data of the discrete model parameters.
   */
  public void fillFileFromDiscreteModelParameters() {
    
    //Setting the data format
    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    
    OMElement elmDiscreteModelParameters = Persistence.getFac().createOMElement("DiscreteModelParameters", "http://www.dees.ufmg.br", null);
    
    //Fill the <ShapeFunction>
    OMElement elmShape = Persistence.getFac().createOMElement("ShapeFunction", "http://www.dees.ufmg.br", null);
    elmShape.addAttribute("type", this.getDiscreteModel().getShape().getClass().getSimpleName(), null);
    OMElement elmBasisFunc = Persistence.getFac().createOMElement("BasisFunctions", "http://www.dees.ufmg.br", null);
    elmBasisFunc.addChild(Persistence.getFac().createOMText(this.getDiscreteModel().getShape().getBasisFunction().getClass().getSimpleName()));
    elmShape.addChild(elmBasisFunc);
    elmDiscreteModelParameters.addChild(elmShape);
    
    //Fill the <SupportNodesSelection>
    OMElement elmSuppNodes = Persistence.getFac().createOMElement("SupportNodesSelection", "http://www.dees.ufmg.br", null);
    elmSuppNodes.addAttribute("type", this.discreteModel.getSupportNodesStrategy().getClass().getSimpleName(), null);
    elmDiscreteModelParameters.addChild(elmSuppNodes);
    
    this.elmDiscreteModel.addChild(elmDiscreteModelParameters);
    
  }
  
  /**
   * Fill the XML file using the data from the nodes list.
   */
  public void fillFileFromNodesInputData() {
    
    try {
      // Creating formator
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);
      
      // All the objects which will be serializes are referenced here
      Node node;
      OMFactory fac = Persistence.getFac();

      // ***NODES TREE***

      // Creating element "NodeList"
      OMElement elmNodeList = Persistence.getFac().createOMElement("NodeList", "http://www.dees.ufmg.br", null);
      this.elmDiscreteModel.addChild(elmNodeList);

      // Creating elements "Node"
      ListIterator<Node> nodes = this.discreteModel.getNodesList().listIterator();
      while (nodes.hasNext()) {
        node = nodes.next();

        int numberOfDegreesOfFreedom = node.getNumberOfDegreesOfFreedom();

        ArrayList<Integer> positionsOfInterest = new ArrayList<Integer>();
        for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
          positionsOfInterest.add(i);
        }

        OMElement elmNode = fac.createOMElement("Node", "http://www.dees.ufmg.br", null);
        elmNode.addAttribute("label", "" + node.getLabel(), null);
        elmNodeList.addChild(elmNode);

        // Creating elements "Coord"
        OMElement elmCoord = fac.createOMElement("Coord", "http://www.dees.ufmg.br", null);
        fmt.applyPattern("###0.000000"); // rps
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getX()))));
        elmCoord.addChild(fac.createOMText(" "));
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getY()))));
        elmCoord.addChild(fac.createOMText(" "));
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getZ()))));
        elmNode.addChild(elmCoord);

        // Creating element "NodeValues"
        OMElement elmNodeValues = fac.createOMElement("NodeValues", "http://www.dees.ufmg.br", null);
        elmNode.addChild(elmNodeValues);

        // Creating elements "Labels"
        if (node.nodeValuesContainsKey(Node.DOF_LABELS)) {
          OMElement elmLabels = fac.createOMElement("DOFLabels", "http://www.dees.ufmg.br", null);
          StringPointValues spvDofLabels = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
          positionsOfInterest.clear();
          for (int i = 0; i < spvDofLabels.getSize(); i++) {
            if (!spvDofLabels.getPointValue(i).contains("DiscontinuityByGFEM") || !spvDofLabels.getPointValue(i).contains("crackGrowthByGFEM")) {
              positionsOfInterest.add(i);
            }
          }
          numberOfDegreesOfFreedom = positionsOfInterest.size();
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmLabels.addChild(fac.createOMText(String.valueOf(node.getNodeValues(Node.DOF_LABELS).getStringPointValue(positionsOfInterest.get(i)))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmLabels.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmLabels);
        }

        // Creating elements "Restraints"
        if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
          OMElement elmRestraints = fac.createOMElement("Restraints", "http://www.dees.ufmg.br", null);
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmRestraints.addChild(fac.createOMText(String.valueOf(node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(positionsOfInterest.get(i)))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmRestraints.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmRestraints);
        }

        // Creating element "Stiffness"
        if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
          OMElement elmMySpring = fac.createOMElement(this.discreteModel.getProblemDriver().getCoefficientCLabel(), "http://www.dees.ufmg.br", null);
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmMySpring.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmMySpring.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmMySpring);
        }

        // Creating element "Mass"
        if (node.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
          OMElement elmMyMass = fac.createOMElement(this.discreteModel.getProblemDriver().getCoefficientALabel(), "http://www.dees.ufmg.br", null);
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmMyMass.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmMyMass.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmMyMass);
        }

        // Creating element "Damping"
        if (node.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
          OMElement elmMyDamping = fac.createOMElement(this.discreteModel.getProblemDriver().getCoefficientBLabel(), "http://www.dees.ufmg.br", null);
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmMyDamping.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmMyDamping.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmMyDamping);
        }

        // Creating elements "PreDisplacement"
        if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
          OMElement elmPreDisplacements = fac.createOMElement("Pre" + this.discreteModel.getProblemDriver().getStateVariableLabel(), "http://www.dees.ufmg.br", null);
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmPreDisplacements.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmPreDisplacements.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmPreDisplacements);
        }

        // Creating elements "PreVelocities"
        if (node.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
          OMElement elmPreVelocities = fac.createOMElement("Pre" + this.discreteModel.getProblemDriver().getDerivedStateVariableLabel(), "http://www.dees.ufmg.br", null);
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmPreVelocities.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.PRE_DERIVED_STATE_VARIABLE).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmPreVelocities.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmPreVelocities);
        }

        // Creating elements "EnrichmentType"
        if (node.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
          OMElement elmEnrichmentType = fac.createOMElement("EnrichmentType", "http://www.dees.ufmg.br", null);
          ArrayList<EnrichmentType> enrich = node.getArrayNodeValues(Node.ENRICHMENT_TYPE);
          ArrayList<EnrichmentType> auxEnrich = new ArrayList<EnrichmentType>();
          for (int i = 0; i < enrich.size(); i++) {
            if (!(enrich.get(i) instanceof DiscontinuousEnrichment)) {
              auxEnrich.add(enrich.get(i));
            }
          }
          for (int i = 0; i < auxEnrich.size(); i++) {
            elmEnrichmentType.addChild(fac.createOMText(String.valueOf(auxEnrich.get(i).getLabel())));
            if (i != auxEnrich.size() - 1) {
              elmEnrichmentType.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmEnrichmentType);
        }

        // Creating elements "ScalingFactor"
        if (node.nodeValuesContainsKey(Node.SCALING_FACTOR)) {
          OMElement elmScalingFactor = fac.createOMElement("ScalingFactor", "http://www.dees.ufmg.br", null);
          fmt.applyPattern("0.0000000000000000E00");
          DoublePointValues scalingFactor = (DoublePointValues) node.getNodeValues(Node.SCALING_FACTOR);
          for (int i = 0; i < scalingFactor.getSize(); i++) {
            elmScalingFactor.addChild(fac.createOMText(String.valueOf(fmt.format(scalingFactor.getDoublePointValue(i)))));
            if (i != scalingFactor.getSize() - 1) {
              elmScalingFactor.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmScalingFactor);
        }

      } // End of creating element "Node"

//      docOutput = root;

    } catch (Exception e) {
      System.out.println("Error fill file from nodes input data!");
    }
  }
  
  /**
   * Fill the list of integration domains.
   */
  public void fillFileFromIntegrationDomainsInputData() {
    try {
      // Creating formator
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);
      
      // All the objects which will be serializes are referenced here
      Node node;
      OMFactory fac = Persistence.getFac();
      
      //Creating the child <IntegrationDomainsList>
      OMElement elmIntegrationDomList = fac.createOMElement("IntegrationDomainsList", "http://www.dees.ufmg.br", null);
      this.elmDiscreteModel.addChild(elmIntegrationDomList);
      
      //Create each <IntegrationDomain>
      ListIterator<IntegrationDomain> intDoms = this.discreteModel.getIntegrationDomains().listIterator();
      IntegrationDomain intDom;
      while (intDoms.hasNext()) {
        intDom = intDoms.next();
        
        //Create the <IntegrationDomain>
        OMElement elmIntDom = fac.createOMElement("IntegrationDomain", "http://www.dees.ufmg.br", null);
        elmIntDom.addAttribute("label", intDom.getLabel(), null);
        elmIntegrationDomList.addChild(elmIntDom);
        
        //Set the integration order
        OMElement elmIntOrd = fac.createOMElement("IntegrationOrder", "http://www.dees.ufmg.br", null);
        for (int i = 0; i < intDom.getIntegrationOrder().length; i++) {
          elmIntOrd.addChild(fac.createOMText(String.valueOf(intDom.getIntegrationOrder()[i])));
          elmIntOrd.addChild(fac.createOMText(" "));
        }
        elmIntDom.addChild(elmIntOrd);
        
        //Set the values
        if (!intDom.getValues().isEmpty()) {
          OMElement elmValues = fac.createOMElement("Values", "http://www.dees.ufmg.br", null);
          
          //If it exists, set the smoothing area
          if (intDom.getValues().containsKey(IntegrationDomain.SMOOTHING_AREA)) {
            OMElement elmSmoothingArea = fac.createOMElement("SmoothingArea", "http://www.dees.ufmg.br", null);
            fmt.applyPattern("###0.000000");
            elmSmoothingArea.addChild(fac.createOMText(String.valueOf(fmt.format(intDom.getValues().get(IntegrationDomain.SMOOTHING_AREA)))));
            elmValues.addChild(elmSmoothingArea);
          }
          
          elmIntDom.addChild(elmValues);
        }
        
        //Set the <IntegrationCellsList>
        OMElement elmIntCellsList = fac.createOMElement("IntegrationCellsList", "http://www.dees.ufmg.br", null);
        elmIntDom.addChild(elmIntCellsList);
        //Loop over the integration cells of this integration domain
        ListIterator<IntegrationCell> intCellsList = intDom.getIntegrationCells().listIterator();
        IntegrationCell intCell;
        while (intCellsList.hasNext()) {
          intCell = intCellsList.next();
          //Create each <IntegrationCell>
          OMElement elmIntCell = fac.createOMElement("IntegrationCell", "http://www.dees.ufmg.br", null);
          elmIntCellsList.addChild(elmIntCell);
          
          //Set the <AnalysisModel>
          OMElement elmAnMod = fac.createOMElement("AnalysisModel", "http://www.dees.ufmg.br", null);
          elmAnMod.addChild(fac.createOMText(intCell.getAnalysisModel().getClass().getSimpleName()));
          elmIntCell.addChild(elmAnMod);
          
          //Set the <ConstitutiveModel>
          OMElement elmConstMod = fac.createOMElement("ConstitutiveModel", "http://www.dees.ufmg.br", null);
          elmConstMod.addChild(fac.createOMText(intCell.getConstitutiveModel().getClass().getSimpleName()));
          elmIntCell.addChild(elmConstMod);
          
          //Set the <Degeneration>
          OMElement elmDeg = fac.createOMElement("Degeneration", "http://www.dees.ufmg.br", null);
          elmDeg.addChild(fac.createOMText(intCell.getDegenerations().get(0).getOriginalLabel()));
          elmIntCell.addChild(elmDeg);
          
          //Set the <Incidence>
          OMElement elmIncidence = fac.createOMElement("Incidence", "http://www.dees.ufmg.br", null);
          elmIntCell.addChild(elmIncidence);
          //Loop over the points defining the incidence
          ListIterator<IPoint3d> incidencePoints = intCell.getIncidence().listIterator();
          IPoint3d point;
          while (incidencePoints.hasNext()) {
            point = incidencePoints.next();
            //Create each <Point>
            OMElement elmPoint = fac.createOMElement("Point", "http://www.dees.ufmg.br", null);
            elmIncidence.addChild(elmPoint);
            fmt.applyPattern("###0.000000");
            elmPoint.addChild(fac.createOMText(String.valueOf(fmt.format(point.getX()))));
            elmPoint.addChild(fac.createOMText(" "));
            elmPoint.addChild(fac.createOMText(String.valueOf(fmt.format(point.getY()))));
            elmPoint.addChild(fac.createOMText(" "));
            elmPoint.addChild(fac.createOMText(String.valueOf(fmt.format(point.getZ()))));    
          }
        } //End loop over integration cells
      } //End loop over integration domains   
    } catch (Exception e) {
      System.out.println("Error fill file from integration domains input data!");
    }
  }
  
  /**
   * Return the discrete model.
   * @return the discrete model
   */
  public MeshfreeModel getDiscreteModel() {
    return discreteModel;
  }

  /**
   * Set the discrete model.
   * @param discreteModel the discrete model to set
   */
  public void setDiscreteModel(MeshfreeModel discreteModel) {
    this.discreteModel = discreteModel;
  }

  /**
   * Returns the list of loadings.
   * @return the list of loadings
   */
  public ArrayList<DiscreteValues> getLoadingsList() {
    return loadingsList;
  }

  /**
   * Set the list of loadings.
   * @param loadings the loadings to set
   */
  public void setLoadingsList(ArrayList<DiscreteValues> loadings) {
    this.loadingsList = loadings;
  }

  /**
   * Returns the list of restraints.
   * @return the list of restraints
   */
  public ArrayList<DiscreteValues> getRestraintsList() {
    return restraintsList;
  }

  /**
   * Set the list of restraints.
   * @param restraints the restraints to set
   */
  public void setRestraintsList(ArrayList<DiscreteValues> restraints) {
    this.restraintsList = restraints;
  }

  @Override
  public void update(Observable o, Object arg) {
    // TODO Auto-generated method stub
    
  }
  
  /**
   * Initialize this persistence.
   */
  public void init() {
    // creating the axiom factory
    Persistence.setFac(OMAbstractFactory.getOMFactory());
    // creating a namespace
    Persistence.setOmNs(Persistence.getFac().createOMNamespace("http://www.dees.ufmg.br", ""));
    // Creating root element "Insane"
    Persistence.setRoot(Persistence.getFac().createOMElement("Insane", "http://www.dees.ufmg.br", null));
    Persistence.getRoot().declareNamespace(Persistence.getOmNs());
    Persistence.getRoot().declareNamespace("http://www.w3.org/2001/XMLSchema-instance", "xsi");
    Persistence.getRoot().addAttribute("xsi:schemaLocation", "http://www.dees.ufmg.br insane.xsd", null);
  }
  
  
  
  

}
