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

package br.ufmg.dees.insane.persistence.heds;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.loads.DomainLineLoad;
import br.ufmg.dees.insane.util.loads.DomainLoad;
import br.ufmg.dees.insane.util.loads.DomainPontualLoad;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.Loading;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.HarmonicFunction;
import br.ufmg.dees.insane.util.scalarfunction.RampFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMElement;

/**
 * FillHedsFromLoadingsData class.
 * @author Samuel Silva Penna
 */
public class FillHedsFromLoadingsData {

  /**
   * fillLoadingsFromFile.
   * @param root omelement
   * @param ns namespace
   * @param heModel data structure.
   * @throws Exception Exception The exception.
   */
  @SuppressWarnings("unchecked")
  public static void fillLoadingsFromFile(HalfEdgeDataStructure heModel, OMElement root, String ns) throws Exception {
    // All the classes which will be instantiated are declared here
    ArrayList<Loading> loadingList = new ArrayList<Loading>();
    ArrayList<DomainLoad> domainLoads = new ArrayList<DomainLoad>();
    Loading loading;
    ArrayList<LoadCombination> loadCombs = new ArrayList<LoadCombination>();
    LoadCombination loadComb;
    ArrayList<ScalarFunction> scalarFunctions = new ArrayList<ScalarFunction>();
    ScalarFunction scalarFunction;
    LoadCase loadCase;
    PointLoad ptLoad;

    try {

      String text;

      OMElement xmlElement;

      // ***TAGS FOR LOADING DATA INPUT***
      // Read "<LoadingList ...>"
      OMElement loadingListElement = root.getFirstChildWithName(new QName(ns, "LoadingList"));
      if (!(loadingListElement == null)) {
        loadingList = new ArrayList<Loading>();
        Iterator<OMElement> loadingListIter = loadingListElement.getChildElements();
        while (loadingListIter.hasNext()) {
          OMElement loadingNode = (OMElement) loadingListIter.next();
          // read each Loading
          if (!(loadingNode == null) && (loadingNode.getLocalName().trim().equals("Loading"))) {
            loading = new Loading(loadingNode.getAttributeValue(new QName(null, "label")).trim());
            // read all Loads
            HashMap<String, DoublePointValues> nodalLoads = new HashMap<String, DoublePointValues>();
            Iterator<OMElement> loadIter = loadingNode.getChildElements();
            while (loadIter.hasNext()) {
              // Read each "<NodeLoad ...>"
              xmlElement = (OMElement) loadIter.next();
              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("NodeLoad"))) {
                text = xmlElement.getText().trim();
                String nodeLabel = xmlElement.getAttributeValue(new QName(null, "node")).trim();
                StringTokenizer stk = new StringTokenizer(text, " ");
                DoublePointValues dpv = new DoublePointValues();
                int cont = stk.countTokens();
                for (int i = 0; i < cont; i++) {
                  dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                }
                nodalLoads.put(nodeLabel, dpv);
              } // end of Read each "<NodeLoad ...>"
              loading.setNodalLoads(nodalLoads);

              // Read <InitialEquivalentNodalLoad>
              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("InitialEquivalentNodalLoad"))) {
                text = xmlElement.getText().trim();
                // String elmLabel =
                // xmlElement.getAttributeValue(new QName(null,
                // "elm")).trim();
                String nodeLabel = xmlElement.getAttributeValue(new QName(null, "node")).trim();

                StringTokenizer stk = new StringTokenizer(text, " ");
                DoublePointValues dpv = new DoublePointValues();
                int cont = stk.countTokens();
                for (int i = 0; i < cont; i++) {
                  dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                }
                HashMap<String, DoublePointValues> initialEquivalentNodalLoads = new HashMap<String, DoublePointValues>();
                initialEquivalentNodalLoads.put(nodeLabel, dpv);
                loading.setNodalLoads(initialEquivalentNodalLoads);

              } // End of <InitialEquivalentNodalLoad>

              // Read each "<PointLoad ...>"
              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("PointLoad"))) {
                text = xmlElement.getText().trim();
                final String elmLabel = xmlElement.getAttributeValue(new QName(null, "elm")).trim();
                ptLoad = new PointLoad();
                OMElement coords = xmlElement.getFirstChildWithName(new QName(ns, "Point"));
                if (!(coords == null)) {
                  text = coords.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  double x = Double.parseDouble(stk.nextToken());
                  double y = Double.parseDouble(stk.nextToken());
                  double z = Double.parseDouble(stk.nextToken());
                  ptLoad.setCoord(new IPoint3d(x, y, z));
                }
                OMElement loadValue = xmlElement.getFirstChildWithName(new QName(ns, "Load"));
                if (!(loadValue == null)) {
                  text = loadValue.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  DoublePointValues dpv = new DoublePointValues();
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                  }
                  ptLoad.setLoad(dpv);
                }
                DomainPontualLoad domainPontualLoad = new DomainPontualLoad();
                domainPontualLoad.setId(loading.getId());
                domainPontualLoad.getList().add(ptLoad);
                domainLoads.add(domainPontualLoad);
                loading.getElementLoads().put(elmLabel, domainLoads);
              } // end of Read each "<PointLoad ...>"

              // Read each "<LineLoad ...>"
              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("LineLoad"))) {
                ArrayList<PointLoad> pointsLoad = new ArrayList<PointLoad>();
                text = xmlElement.getText().trim();
                final String elmLabel = xmlElement.getAttributeValue(new QName(null, "elm")).trim();
                Iterator<OMElement> elmLoadIter = xmlElement.getChildElements();
                while (elmLoadIter.hasNext()) {
                  OMElement xmlElement2 = (OMElement) elmLoadIter.next();
                  if (!(xmlElement2 == null) && (xmlElement2.getLocalName().trim().equals("PointLoad"))) {
                    text = xmlElement2.getText().trim();
                    ptLoad = new PointLoad();
                    OMElement coords = xmlElement2.getFirstChildWithName(new QName(ns, "Point"));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      ptLoad.setCoord(new IPoint3d(x, y, z));
                    }
                    OMElement loadValue = xmlElement2.getFirstChildWithName(new QName(ns, "Load"));
                    if (!(loadValue == null)) {
                      text = loadValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      DoublePointValues dpv = new DoublePointValues();
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                      }
                      ptLoad.setLoad(dpv);
                    }
                    pointsLoad.add(ptLoad);
                  }
                }
                DomainLineLoad domainLineLoad = new DomainLineLoad();
                domainLineLoad.setList(pointsLoad);
                domainLoads.add(domainLineLoad);
                loading.getElementLoads().put(elmLabel, domainLoads);
              } // end of Read each "<LineLoad ...>"

              // Read each "<AreaLoad ...>"
              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("AreaLoad"))) {
                ArrayList<PointLoad> pointsLoad = new ArrayList<PointLoad>();
                text = xmlElement.getText().trim();
                final String elmLabel = xmlElement.getAttributeValue(new QName(null, "elm")).trim();
                Iterator<OMElement> elmLoadIter = xmlElement.getChildElements();
                while (elmLoadIter.hasNext()) {
                  OMElement xmlElement2 = (OMElement) elmLoadIter.next();
                  if (!(xmlElement2 == null) && (xmlElement2.getLocalName().trim().equals("PointLoad"))) {
                    text = xmlElement2.getText().trim();
                    ptLoad = new PointLoad();
                    OMElement coords = xmlElement2.getFirstChildWithName(new QName(ns, "Point"));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      ptLoad.setCoord(new IPoint3d(x, y, z));
                    }
                    OMElement loadValue = xmlElement2.getFirstChildWithName(new QName(ns, "Load"));
                    if (!(loadValue == null)) {
                      text = loadValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      DoublePointValues dpv = new DoublePointValues();
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                      }
                      ptLoad.setLoad(dpv);
                    }
                    pointsLoad.add(ptLoad);
                  }
                }
                DomainLoad domainAreaLoad = new DomainLoad();
                domainAreaLoad.setList(pointsLoad);
                domainLoads.add(domainAreaLoad);
                loading.getElementLoads().put(elmLabel, domainLoads);
              } // end of Read each "<AreaLoad ...>"

              // Read each "<VolumeLoad ...>"
              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("VolumeLoad"))) {
                ArrayList<PointLoad> pointsLoad = new ArrayList<PointLoad>();
                text = xmlElement.getText().trim();
                final String elmLabel = xmlElement.getAttributeValue(new QName(null, "elm")).trim();
                Iterator<OMElement> elmLoadIter = xmlElement.getChildElements();
                while (elmLoadIter.hasNext()) {
                  OMElement xmlElement2 = (OMElement) elmLoadIter.next();
                  if (!(xmlElement2 == null) && (xmlElement2.getLocalName().trim().equals("PointLoad"))) {
                    text = xmlElement2.getText().trim();
                    ptLoad = new PointLoad();
                    OMElement coords = xmlElement2.getFirstChildWithName(new QName(ns, "Point"));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      ptLoad.setCoord(new IPoint3d(x, y, z));
                    }
                    OMElement loadValue = xmlElement2.getFirstChildWithName(new QName(ns, "Load"));
                    if (!(loadValue == null)) {
                      text = loadValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      DoublePointValues dpv = new DoublePointValues();
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                      }
                      ptLoad.setLoad(dpv);
                    }
                    pointsLoad.add(ptLoad);
                  }
                }
                DomainLoad domainVolumeLoad = new DomainLoad();
                domainVolumeLoad.setList(pointsLoad);
                domainLoads.add(domainVolumeLoad);
                loading.getElementLoads().put(elmLabel, domainLoads);
              } // end of Read each "<VolumeLoad ...>"

              // Read each "<LineInitialInternalVariableLoad ...>"
              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("LineInitialInternalVariableLoad"))) {
                ArrayList<PointLoad> pointsLoad = new ArrayList<PointLoad>();
                text = xmlElement.getText().trim();
                final String elmLabel = xmlElement.getAttributeValue(new QName(null, "elm")).trim();
                Iterator<OMElement> elmLoadIter = xmlElement.getChildElements();
                while (elmLoadIter.hasNext()) {
                  OMElement xmlElement2 = (OMElement) elmLoadIter.next();
                  if (!(xmlElement2 == null) && (xmlElement2.getLocalName().trim().equals("PointLoad"))) {
                    text = xmlElement2.getText().trim();
                    ptLoad = new PointLoad();
                    OMElement coords = xmlElement2.getFirstChildWithName(new QName(ns, "Point"));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      ptLoad.setCoord(new IPoint3d(x, y, z));
                    }
                    OMElement loadValue = xmlElement2.getFirstChildWithName(new QName(ns, "Load"));
                    if (!(loadValue == null)) {
                      text = loadValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      DoublePointValues dpv = new DoublePointValues();
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                      }
                      ptLoad.setLoad(dpv);
                    }
                    pointsLoad.add(ptLoad);
                  }
                }
                DomainLoad domainLineInitialInternalVariableLoad = new DomainLoad();
                domainLineInitialInternalVariableLoad.setList(pointsLoad);
                domainLoads.add(domainLineInitialInternalVariableLoad);
                loading.getElementLoads().put(elmLabel, domainLoads);
              } // end of Read each "<LineInitialInternalVariableLoad ...>"

              // Read each "<AreaInitialInternalVariableLoad ...>"
              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("AreaInitialInternalVariableLoad"))) {
                ArrayList<PointLoad> pointsLoad = new ArrayList<PointLoad>();
                text = xmlElement.getText().trim();
                final String elmLabel = xmlElement.getAttributeValue(new QName(null, "elm")).trim();
                Iterator<OMElement> elmLoadIter = xmlElement.getChildElements();
                while (elmLoadIter.hasNext()) {
                  OMElement xmlElement2 = (OMElement) elmLoadIter.next();
                  if (!(xmlElement2 == null) && (xmlElement2.getLocalName().trim().equals("PointLoad"))) {
                    text = xmlElement2.getText().trim();
                    ptLoad = new PointLoad();
                    OMElement coords = xmlElement2.getFirstChildWithName(new QName(ns, "Point"));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      ptLoad.setCoord(new IPoint3d(x, y, z));
                    }
                    OMElement loadValue = xmlElement2.getFirstChildWithName(new QName(ns, "Load"));
                    if (!(loadValue == null)) {
                      text = loadValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      DoublePointValues dpv = new DoublePointValues();
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                      }
                      ptLoad.setLoad(dpv);
                    }
                    pointsLoad.add(ptLoad);
                  }
                }
                DomainLoad domainAreaInitialInternalVariableLoad = new DomainLoad();
                domainAreaInitialInternalVariableLoad.setList(pointsLoad);
                domainLoads.add(domainAreaInitialInternalVariableLoad);
                loading.getElementLoads().put(elmLabel, domainLoads);
              } // end of Read each "<AreaInitialInternalVariableLoad ...>"

              // Read each "<VolumeInitialInternalVariableLoad ...>"
              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("VolumeInitialInternalVariableLoad"))) {
                ArrayList<PointLoad> pointsLoad = new ArrayList<PointLoad>();
                text = xmlElement.getText().trim();
                final String elmLabel = xmlElement.getAttributeValue(new QName(null, "elm")).trim();
                Iterator<OMElement> elmLoadIter = xmlElement.getChildElements();
                while (elmLoadIter.hasNext()) {
                  OMElement xmlElement2 = (OMElement) elmLoadIter.next();
                  if (!(xmlElement2 == null) && (xmlElement2.getLocalName().trim().equals("PointLoad"))) {
                    text = xmlElement2.getText().trim();
                    ptLoad = new PointLoad();
                    OMElement coords = xmlElement2.getFirstChildWithName(new QName(ns, "Point"));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      ptLoad.setCoord(new IPoint3d(x, y, z));
                    }
                    OMElement loadValue = xmlElement2.getFirstChildWithName(new QName(ns, "Load"));
                    if (!(loadValue == null)) {
                      text = loadValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      DoublePointValues dpv = new DoublePointValues();
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                      }
                      ptLoad.setLoad(dpv);
                    }
                    pointsLoad.add(ptLoad);
                  }
                }
                DomainLoad domainVolumeInitialInternalVariableLoad = new DomainLoad();
                domainVolumeInitialInternalVariableLoad.setList(pointsLoad);
                domainLoads.add(domainVolumeInitialInternalVariableLoad);
                loading.getElementLoads().put(elmLabel, domainLoads);
              } // end of Read each "<VolumeInitialInternalVariableLoad ...>"

              // Read each "<LineTemperatureVariationLoad ...>"
              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("LineTemperatureVariationLoad"))) {
                ArrayList<PointLoad> pointsLoad = new ArrayList<PointLoad>();
                text = xmlElement.getText().trim();
                final String elmLabel = xmlElement.getAttributeValue(new QName(null, "elm")).trim();
                Iterator<OMElement> elmLoadIter = xmlElement.getChildElements();
                while (elmLoadIter.hasNext()) {
                  OMElement xmlElement2 = (OMElement) elmLoadIter.next();
                  if (!(xmlElement2 == null) && (xmlElement2.getLocalName().trim().equals("PointLoad"))) {
                    text = xmlElement2.getText().trim();
                    ptLoad = new PointLoad();
                    OMElement coords = xmlElement2.getFirstChildWithName(new QName(ns, "Point"));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      ptLoad.setCoord(new IPoint3d(x, y, z));
                    }
                    OMElement loadValue = xmlElement2.getFirstChildWithName(new QName(ns, "Load"));
                    if (!(loadValue == null)) {
                      text = loadValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      DoublePointValues dpv = new DoublePointValues();
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                      }
                      ptLoad.setLoad(dpv);
                    }
                    pointsLoad.add(ptLoad);
                  }
                }
                DomainLoad domainLineTemperatureVariationLoad = new DomainLoad();
                domainLineTemperatureVariationLoad.setList(pointsLoad);
                domainLoads.add(domainLineTemperatureVariationLoad);
                loading.getElementLoads().put(elmLabel, domainLoads);
              } // end of Read each "<LineTemperatureVariationLoad ...>"

              // Read each "<AreaTemperatureVariationLoad ...>"
              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("AreaTemperatureVariationLoad"))) {
                ArrayList<PointLoad> pointsLoad = new ArrayList<PointLoad>();
                text = xmlElement.getText().trim();
                final String elmLabel = xmlElement.getAttributeValue(new QName(null, "elm")).trim();
                Iterator<OMElement> elmLoadIter = xmlElement.getChildElements();
                while (elmLoadIter.hasNext()) {
                  OMElement xmlElement2 = (OMElement) elmLoadIter.next();
                  if (!(xmlElement2 == null) && (xmlElement2.getLocalName().trim().equals("PointLoad"))) {
                    text = xmlElement2.getText().trim();
                    ptLoad = new PointLoad();
                    OMElement coords = xmlElement2.getFirstChildWithName(new QName(ns, "Point"));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      ptLoad.setCoord(new IPoint3d(x, y, z));
                    }
                    OMElement loadValue = xmlElement2.getFirstChildWithName(new QName(ns, "Load"));
                    if (!(loadValue == null)) {
                      text = loadValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      DoublePointValues dpv = new DoublePointValues();
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                      }
                      ptLoad.setLoad(dpv);
                    }
                    pointsLoad.add(ptLoad);
                  }
                }
                DomainLoad domainAreaTemperatureVariationLoad = new DomainLoad();
                domainAreaTemperatureVariationLoad.setList(pointsLoad);
                domainLoads.add(domainAreaTemperatureVariationLoad);
                loading.getElementLoads().put(elmLabel, domainLoads);
              } // end of Read each "<AreaTemperatureVariationLoad ...>"

              // Read each "<VolumeTemperatureVariationLoad ...>"
              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("VolumeTemperatureVariationLoad"))) {
                ArrayList<PointLoad> pointsLoad = new ArrayList<PointLoad>();
                text = xmlElement.getText().trim();
                final String elmLabel = xmlElement.getAttributeValue(new QName(null, "elm")).trim();
                Iterator<OMElement> elmLoadIter = xmlElement.getChildElements();
                while (elmLoadIter.hasNext()) {
                  OMElement xmlElement2 = (OMElement) elmLoadIter.next();
                  if (!(xmlElement2 == null) && (xmlElement2.getLocalName().trim().equals("PointLoad"))) {
                    text = xmlElement2.getText().trim();
                    ptLoad = new PointLoad();
                    OMElement coords = xmlElement2.getFirstChildWithName(new QName(ns, "Point"));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      ptLoad.setCoord(new IPoint3d(x, y, z));
                    }
                    OMElement loadValue = xmlElement2.getFirstChildWithName(new QName(ns, "Load"));
                    if (!(loadValue == null)) {
                      text = loadValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      DoublePointValues dpv = new DoublePointValues();
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                      }
                      ptLoad.setLoad(dpv);
                    }
                    pointsLoad.add(ptLoad);
                  }
                }
                DomainLoad domainVolumeTemperatureVariationLoad = new DomainLoad();
                domainVolumeTemperatureVariationLoad.setList(pointsLoad);
                domainLoads.add(domainVolumeTemperatureVariationLoad);
                loading.getElementLoads().put(elmLabel, domainLoads);
              } // end of Read each "<VolumeTemperatureVariationLoad ...>"

              // Read each "<ThermalLoad ...>"
              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("ThermalLoad"))) {
                text = xmlElement.getText().trim();
                String elmLabel = xmlElement.getAttributeValue(new QName(null, "elm")).trim();
                StringTokenizer stk = new StringTokenizer(text, " ");
                DoublePointValues dpv = new DoublePointValues();
                int cont = stk.countTokens();
                for (int i = 0; i < cont; i++) {
                  dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                }

                HashMap<String, DoublePointValues> thermalLoads = new HashMap<String, DoublePointValues>();
                thermalLoads.put(elmLabel, dpv);
                loading.setTemperature(thermalLoads);
              } // end of Read each "<ThermalLoad ...>"

            } // end of while (loadIter.hasNext())
            loadingList.add(loading);
          } // end of each Loading
        } // end of while (LoadingListIter.hasNext())
      } // end of LoadingListElement

      // ***TAGS FOR LOADCOMBINATIONS DATA INPUT***

      // Read "<ScalarFunctions ...>"
      OMElement scalarFunctionsElement = root.getFirstChildWithName(new QName(ns, "ScalarFunctions"));
      if (!(scalarFunctionsElement == null)) {
        scalarFunctions = new ArrayList<ScalarFunction>();
        Iterator<OMElement> scalarFunctionsIter = scalarFunctionsElement.getChildElements();
        while (scalarFunctionsIter.hasNext()) {
          OMElement scalarFunctionNode = (OMElement) scalarFunctionsIter.next();
          // read each ScalarFunction
          if (!(scalarFunctionNode == null) && (scalarFunctionNode.getLocalName().trim().equals("ScalarFunction"))) {
            text = scalarFunctionNode.getAttributeValue(new QName(null, "type")).trim();
            String label = scalarFunctionNode.getAttributeValue(new QName(null, "label")).trim();
            scalarFunction = null;
            if (text.equals("ConstantFunction")) {
              scalarFunction = new ConstantFunction();
            } else if (text.equals("RampFunction")) {
              scalarFunction = new RampFunction();
            } else if (text.equals("HarmonicFunction")) {
              scalarFunction = new HarmonicFunction();
            } else {
              throw new Exception("Invalid ScalarFunction Element");
            }
            scalarFunction.setLabel(label);

            // Read "<Amplitude>"
            xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "Amplitude"));
            if (!(xmlElement == null)) {
              scalarFunction.setAmplitude(Double.parseDouble(xmlElement.getText().trim()));
            } // end of Read "<Amplitude>"

            // Read "<PhaseAngle>"
            xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "PhaseAngle"));
            if (!(xmlElement == null)) {
              scalarFunction.setPhaseAngle(Double.parseDouble(xmlElement.getText().trim()));
            } // end of Read "<PhaseAngle>"

            // Read "<Period>"
            xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "Period"));
            if (!(xmlElement == null)) {
              scalarFunction.setPeriod(Double.parseDouble(xmlElement.getText().trim()));
            } // end of Read "<Period>"

            // Read "<Frequency>"
            xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "Frequency"));
            if (!(xmlElement == null)) {
              ((HarmonicFunction) scalarFunction).setFrequency(Double.parseDouble(xmlElement.getText().trim()));
            } // end of Read "<Frequency>"

            // Read "<EndAmplitude>"
            xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "EndAmplitude"));
            if (!(xmlElement == null)) {
              ((RampFunction) scalarFunction).setEndAmplitude(Double.parseDouble(xmlElement.getText().trim()));
            } // end of Read "<EndAmplitude>"

            // Read "<Duration>"
            xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "Duration"));
            if (!(xmlElement == null)) {
              ((RampFunction) scalarFunction).setDuration(Double.parseDouble(xmlElement.getText().trim()));
            } // end of Read "<Duration>"

            // Read "<FunctionStart>"
            xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "FunctionStart"));
            if (!(xmlElement == null)) {
              scalarFunction.setStart(Double.parseDouble(xmlElement.getText().trim()));
            } // end of Read "<FunctionStart>"

            // Read "<FunctionEnd>"
            xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "FunctionEnd"));
            if (!(xmlElement == null)) {
              scalarFunction.setEnd(Double.parseDouble(xmlElement.getText().trim()));
            } // end of Read "<FunctionEnd>"

            scalarFunctions.add(scalarFunction);
          } // end of read each ScalarFunction
        } // end of while (scalarFunctionsIter.hasNext())
      } // end of scalarFunctionsElement

      // Read "<LoadCombinations ...>"
      OMElement loadCombinationsElement = root.getFirstChildWithName(new QName(ns, "LoadCombinations"));
      if (!(loadCombinationsElement == null)) {
        Iterator<OMElement> loadCombinationIter = loadCombinationsElement.getChildElements();
        while (loadCombinationIter.hasNext()) {
          OMElement loadCombinationNode = (OMElement) loadCombinationIter.next();
          // read each LoadCombination
          if (!(loadCombinationNode == null) && (loadCombinationNode.getLocalName().trim().equals("LoadCombination"))) {
            loadCase = null;
            loadComb = new LoadCombination();
            loadComb.setLabel(loadCombinationNode.getAttributeValue(new QName(null, "label")).trim());
            // read all LoadCases
            Iterator<OMElement> loadCaseIter = loadCombinationNode.getChildElements();
            while (loadCaseIter.hasNext()) {
              // Read each "<LoadCase ...>"
              xmlElement = (OMElement) loadCaseIter.next();
              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("LoadCase"))) {
                text = xmlElement.getText().trim();
                loadCase = new LoadCase();
                loadCase.setLabel(xmlElement.getAttributeValue(new QName(null, "loading")).trim());
                loadCase.setIsIncremental(Boolean.parseBoolean(xmlElement.getAttributeValue(new QName(null, "inc")).trim()));
                loadCase.setScalarFunction(getScalarFunction(scalarFunctions, xmlElement.getAttributeValue(new QName(null, "scalarFunction")).trim()));
                loadComb.add(loadCase);
              } // end of Read each "<LoadCase ...>"
            } // end of while (LoadCaseIter.hasNext()) {
            loadCombs.add(loadComb);
          } // end of each LoadCombination
        } // end of while (LoadCombinationIter.hasNext()) {
      } // end of LoadCombinationsElement

      heModel.getValues().put("LoadingList", loadingList);
      heModel.getValues().put("LoadCombinations", loadCombs);
      heModel.getValues().put("ScalarFunctions", scalarFunctions);

    } catch (Exception e) {
      System.out.println("Error fill loadings.");
    }
  }

  /**
   * Return the specified ScalarFunction.
   * @param scalarFunctions the of scalar functions
   * @param label the label of the specific scalar function.
   * @return ScalarFunction
   */
  private static ScalarFunction getScalarFunction(ArrayList<ScalarFunction> scalarFunctions, String label) {
    for (int i = 0; i < scalarFunctions.size(); i++) {
      ScalarFunction sf = scalarFunctions.get(i);
      if (sf.getLabel().equals(label)) {
        return sf;
      }
    }
    return null;
  }

}
