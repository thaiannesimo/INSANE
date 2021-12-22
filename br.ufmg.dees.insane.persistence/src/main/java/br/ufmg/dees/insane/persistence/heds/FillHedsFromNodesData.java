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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMElement;

/**
 * FillHedsFromNodesData class.
 * 
 * @author Samuel Silva Penna
 */
public class FillHedsFromNodesData {

  /**
   * This method fill the nodes list.
   * 
   * @param modelElement tag.
   * @param ns namespace.
   * @param heModel data structure.
   * @param verticesMap auxiliary map.
   * @throws Exception The exception.
   */
  public static void fillNodesListFromFile(HalfEdgeDataStructure heModel, HashMap<String, Vertex> verticesMap, OMElement modelElement, String ns) throws Exception {
    if (!heModel.getId().equals("BemModel") && !heModel.getId().equals("NonLocalBemModel")) {
      // Read "<NodesList ...>"
      OMElement nodesListElement = modelElement.getFirstChildWithName(new QName(ns, "NodeList"));
      fillFemNodesListFromFile(heModel, verticesMap, nodesListElement, ns);

      if (modelElement.getFirstChildWithName(new QName(ns, "IntegrationScheme")) != null) {
        if (modelElement.getFirstChildWithName(new QName(ns, "IntegrationScheme")).getText().equals(Model.SCNI)) {
          // Read "<voronoiVerticesList ...>"
          OMElement cellsList = modelElement.getFirstChildWithName(new QName(ns, "ElementList"));
          fillVoronoiVerticesListFromFile(heModel, verticesMap, cellsList, ns);
        }
      }

    } else {
      // Read "<NodesList ...>"
      OMElement bemNodesListElement = modelElement.getFirstChildWithName(new QName(ns, "BemNodeList"));
      fillBemNodesListFromFile(heModel, verticesMap, bemNodesListElement, ns);
    }
  }

  /**
   * This method fill the nodes list.
   * 
   * @throws Exception The exception.
   * @param nodeListElement tag.
   * @param ns namespace.
   * @param heModel data structure.
   * @param verticesMap auxiliar map.
   */
  @SuppressWarnings("unchecked")
  public static void fillFemNodesListFromFile(HalfEdgeDataStructure heModel, HashMap<String, Vertex> verticesMap, OMElement nodeListElement, String ns) throws Exception {
    StringPointValues dofLabels;
    LinkedList<Vertex> vertices = heModel.getVerticesList();
    Vertex vertex;
    IPoint3d coord;

    ProblemDriver prbDriver = ProblemDriver.createInstance((String) heModel.getValue("ProblemDriver"));

    try {
      String text;
      OMElement xmlElement;

      // Read "<NodeList ...>"
      if (!(nodeListElement == null)) {
        Iterator<OMElement> nodeListIter = nodeListElement.getChildElements();
        while (nodeListIter.hasNext()) {
          OMElement isNode = (OMElement) nodeListIter.next();
          // read each node
          if (!(isNode == null) && (isNode.getLocalName().trim().equals("Node"))) {
            vertex = new Vertex();
            vertex.setId((isNode.getAttributeValue(new QName(null, "label"))).trim());
            // Each node has "Coord" and "NodeValues" elements
            // Read "<Coord ...>"
            xmlElement = isNode.getFirstChildWithName(new QName(ns, "Coord"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              coord = new IPoint3d();
              StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
              coord.setX(Double.parseDouble(stk.nextToken()));
              coord.setY(Double.parseDouble(stk.nextToken()));
              if (stk.hasMoreTokens()) {
                coord.setZ(Double.parseDouble(stk.nextToken()));
              }
              vertex.setCoords(coord);
            } // end of Read "<Coord ...>"

            // Read all the Node children
            Iterator<OMElement> nodeValuesIter = isNode.getChildElements();
            while (nodeValuesIter.hasNext()) {
              OMElement nodeValuesElement = (OMElement) nodeValuesIter.next();
              // read each NodeValues
              if (!(nodeValuesElement == null) && (nodeValuesElement.getLocalName().trim().equals("NodeValues"))) {
                // read the nodevalues: DOFLabels Restraints
                // PreDisplacements Coefficients

                // Read "<Angle ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Angle"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  vertex.setValue("Angle", Double.parseDouble(text));
                } // end of Read "<Angle ...>"

                // Read "<DOFLabels ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "DOFLabels"));
                StringPointValues dof = new StringPointValues();
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    String s = stk.nextToken();
                    dof.addPointValue(s);
                  }
                  dofLabels = dof;
                  vertex.setValue(Node.DOF_LABELS, dof);
                } else {
                  AnalysisModel anlModel = AnalysisModel.createInstance((String) heModel.getValue("GlobalAnalysisModel"));
                  dofLabels = anlModel.getDofLabels();
                  vertex.setValue(Node.DOF_LABELS, dof);
                } // end of Read "<DOFLabels ...>"

                // Read "<Restraints ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Restraints"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    if (stk.nextToken().toLowerCase().equals("true")) {
                      vertex.setValue(Node.RESTRAINTS + "-" + dofLabels.getStringPointValue(i), true);
                    } else {
                      vertex.setValue(Node.RESTRAINTS + "-" + dofLabels.getStringPointValue(i), false);
                    }
                  }
                } // end of Read "<Restraints ...>"

                // Read "<Stiffness ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getCoefficientCLabel()));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    vertex.setValue(prbDriver.getCoefficientCLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Stiffness ...>"

                // Read "<Mass ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getCoefficientALabel()));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    vertex.setValue(prbDriver.getCoefficientALabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Mass ...>"

                // Read "<Damping ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getCoefficientBLabel()));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    vertex.setValue(prbDriver.getCoefficientBLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Damping ...>"

                // Read "<PreDisplacements ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Pre" + prbDriver.getStateVariableLabel()));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    vertex.setValue("Pre" + prbDriver.getStateVariableLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<PreDisplacements ...>"

                // Read "<PreVelocities ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Pre" + prbDriver.getDerivedStateVariableLabel()));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    vertex.setValue("Pre" + prbDriver.getDerivedStateVariableLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<PreVelocities ...>"

                // Read "<Displacements ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getStateVariableLabel()));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    String key = prbDriver.getStateVariableLabel() + "-" + dofLabels.getStringPointValue(i);
                    vertex.setValue(key, Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Displacements ...>"

                // Tentativa de ler valores nodais para o método sem malha com
                // integração nodal SCNI. Código incompleto.
                // Read "<Strain ...>"
                // xmlElement = nodeValuesElement.getFirstChildWithName(new
                // QName(ns, prbDriver.getMPInternalVariableLabel()));
                // if (!(xmlElement == null)) {
                // text = xmlElement.getText().trim();
                // StringTokenizer stk = new StringTokenizer(text," \t\n\r");
                // int cont = stk.countTokens();
                // for (int i = 0; i < cont; i++) {

                // String key = prbDriver.getMPInternalVariableLabel() + "-" +
                // dofLabels.getStringPointValue(i);
                // vertex.setValue(key, Double.parseDouble(stk.nextToken()));
                // }
                // } // end of Read "<Strain ...>"

                // Read "<Velocities ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getDerivedStateVariableLabel()));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    vertex.setValue(prbDriver.getDerivedStateVariableLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Velocities ...>"

                // Read "<Accelerations ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getSecondDerivedStateVariableLabel()));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    vertex.setValue(prbDriver.getSecondDerivedStateVariableLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Accelerations ...>"

                // Read "<Reactions ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getUnknownDualVariableLabel()));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    vertex.setValue(prbDriver.getUnknownDualVariableLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Reactions ...>"

              } // end of Read "<NodeValues ...>
            } // end of while (nodeValuesIter.hasNext())

            verticesMap.put(vertex.getId(), vertex);
            vertices.add(vertex);
          } // end of each node
        } // end of node list
      }
    } catch (Exception e) {
      System.out.println("Error fill node list");
    }

  }

  /**
   * This method fill the nodes list.
   * 
   * @throws Exception The exception.
   * @param nodeListElement tag.
   * @param ns namespace.
   * @param heModel data structure.
   * @param verticesMap auxiliar map.
   */
  @SuppressWarnings("unchecked")
  public static void fillBemNodesListFromFile(HalfEdgeDataStructure heModel, HashMap<String, Vertex> verticesMap, OMElement nodeListElement, String ns) throws Exception {
    StringPointValues dofLabels;
    StringPointValues strainStressLabels = null;
    StringPointValues prStrainStressLabels = null;
    LinkedList<Vertex> vertices = heModel.getVerticesList();
    Vertex vertex;
    IPoint3d coord;

    ProblemDriver prbDriver = ProblemDriver.createInstance((String) heModel.getValue("ProblemDriver"));

    try {
      String text;
      OMElement xmlElement;

      // Read "<NodeList ...>"
      if (!(nodeListElement == null)) {
        Iterator<OMElement> nodeListIter = nodeListElement.getChildElements();
        while (nodeListIter.hasNext()) {
          OMElement isNode = (OMElement) nodeListIter.next();
          // read each node
          if (!(isNode == null) && (isNode.getLocalName().trim().equals("BemNode"))) {
            vertex = new Vertex();
            vertex.setId((isNode.getAttributeValue(new QName(null, "label"))).trim());
            // Each node has "Coord" and "NodeValues" elements
            // Read "<Coord ...>"
            xmlElement = isNode.getFirstChildWithName(new QName(ns, "Coord"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              coord = new IPoint3d();
              StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
              coord.setX(Double.parseDouble(stk.nextToken()));
              coord.setY(Double.parseDouble(stk.nextToken()));
              if (stk.hasMoreTokens()) {
                coord.setZ(Double.parseDouble(stk.nextToken()));
              }
              vertex.setCoords(coord);
            } // end of Read "<Coord ...>"

            // Read all the Node children
            Iterator<OMElement> nodeValuesIter = isNode.getChildElements();
            while (nodeValuesIter.hasNext()) {
              OMElement nodeValuesElement = (OMElement) nodeValuesIter.next();
              // read each NodeValues
              if (!(nodeValuesElement == null) && (nodeValuesElement.getLocalName().trim().equals("BemNodeValues"))) {
                // read the nodevalues: DOFLabels Restraints
                // PreDisplacements Coefficients

                // Read "<Internal ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Internal"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  vertex.setValue("Internal", Boolean.parseBoolean(text));
                } // end of Read "<Internal ...>"

                // Read "<Angle ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Angle"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  vertex.setValue("Angle", Double.parseDouble(text));
                } // end of Read "<Angle ...>"

                // Read "<DOFLabels ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "DOFLabels"));
                StringPointValues dof = new StringPointValues();
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    String s = stk.nextToken();
                    dof.addPointValue(s);
                  }
                  dofLabels = dof;
                  vertex.setValue(Node.DOF_LABELS, dof);
                } else {
                  AnalysisModel anlModel = AnalysisModel.createInstance((String) heModel.getValue("GlobalAnalysisModel"));
                  dofLabels = anlModel.getDofLabels();
                  vertex.setValue(Node.DOF_LABELS, dof);
                } // end of Read "<DOFLabels ...>"

                // Read "<Restraints ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Restraints"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    if (stk.nextToken().toLowerCase().equals("true")) {
                      vertex.setValue(Node.RESTRAINTS + "-" + dofLabels.getStringPointValue(i), true);
                    } else {
                      vertex.setValue(Node.RESTRAINTS + "-" + dofLabels.getStringPointValue(i), false);
                    }
                  }
                } // end of Read "<Restraints ...>"

                // Read "<Stiffness ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getCoefficientCLabel()));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    vertex.setValue(prbDriver.getCoefficientCLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Stiffness ...>"

                // Read "<Mass ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getCoefficientALabel()));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    vertex.setValue(prbDriver.getCoefficientALabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Mass ...>"

                // Read "<Damping ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getCoefficientBLabel()));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    vertex.setValue(prbDriver.getCoefficientBLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Damping ...>"

                // Read "<PreDisplacements ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Pre" + prbDriver.getStateVariableLabel()));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    vertex.setValue("Pre" + prbDriver.getStateVariableLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<PreDisplacements ...>"

                // Read "<PreVelocities ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Pre" + prbDriver.getDerivedStateVariableLabel()));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    vertex.setValue("Pre" + prbDriver.getDerivedStateVariableLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<PreVelocities ...>"

                // Read "<Displacements ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getStateVariableLabel()));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    String key = prbDriver.getStateVariableLabel() + "-" + dofLabels.getStringPointValue(i);
                    vertex.setValue(key, Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Displacements ...>"

                // Read "<Velocities ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getDerivedStateVariableLabel()));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    vertex.setValue(prbDriver.getDerivedStateVariableLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Velocities ...>"

                // Read "<Accelerations ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getSecondDerivedStateVariableLabel()));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    vertex.setValue(prbDriver.getSecondDerivedStateVariableLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Accelerations ...>"

                // Read "<Reactions ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, prbDriver.getUnknownDualVariableLabel()));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    vertex.setValue(prbDriver.getUnknownDualVariableLabel() + "-" + dofLabels.getStringPointValue(i), Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Reactions ...>"
                
                // Read "<Displ ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Displ"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    String key = "Displacements-" + dofLabels.getStringPointValue(i);
                    vertex.setValue(key, Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Displ ...>"
                
                // Read "<Tract ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Tract"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    String key = "Traction-" + dofLabels.getStringPointValue(i);
                    vertex.setValue(key, Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Tract ...>"
                
                // Read "<StrainStressLabels ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "StrainStressLabels"));
                StringPointValues str = new StringPointValues();
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    String s = stk.nextToken();
                    str.addPointValue(s);
                  }
                  strainStressLabels = str;
                } // end of Read "<StrainStressLabels ...>"
                
                // Read "<Strain ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Strain"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    String key = "Strain_" + strainStressLabels.getStringPointValue(i);
                    vertex.setValue(key, Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Strain ...>"
                
                // Read "<Stress ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Stress"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    String key = "Stress_" + strainStressLabels.getStringPointValue(i);
                    vertex.setValue(key, Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Stress ...>"
                
                // Read "<PrStrainStressLabels ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "PrStrainStressLabels"));
                StringPointValues pstr = new StringPointValues();
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    String s = stk.nextToken();
                    pstr.addPointValue(s);
                  }
                  prStrainStressLabels = pstr;
                } // end of Read "<PrStrainStressLabels ...>"
                
                // Read "<PrStrain ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "PrStrain"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    String key = "Princ_Strain_" + prStrainStressLabels.getStringPointValue(i);
                    vertex.setValue(key, Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<PrStrain ...>"
                
                // Read "<PrStress ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "PrStress"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    String key = "Princ_Stress_" + prStrainStressLabels.getStringPointValue(i);
                    vertex.setValue(key, Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<PrStress ...>"
                
             // Read "<VonMisesStress ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "VonMisesStress"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    String key = "VonMises_Stress";
                    vertex.setValue(key, Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<VonMisesStress ...>"
                
                // Read "<Pot ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Pot"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    String key = "Potential";
                    vertex.setValue(key, Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Pot ...>"
                
                // Read "<Flux ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Flux"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    String key = "Flux";
                    vertex.setValue(key, Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Flux ...>"
                
                // Read "<Pot_Grad_X ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Pot_Grad_X"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    String key = "Potential_Gradient_x";
                    vertex.setValue(key, Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Pot_Grad_X ...>"
                
                // Read "<Pot_Grad_Y ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Pot_Grad_Y"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    String key = "Potential_Gradient_y";
                    vertex.setValue(key, Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Pot_Grad_Y ...>"
                
              // Read "<Temperature ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Temperature"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    String key = "Temperature";
                    vertex.setValue(key, Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Temperature ...>"
                
              // Read "<Bound_Heat_Flux ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Bound_Heat_Flux"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    String key = "Bound_Heat_Flux";
                    vertex.setValue(key, Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Bound_Heat_Flux ...>"
                
                // Read "<Heat_Flux_X ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Heat_Flux_X"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    String key = "Heat_Flux_x";
                    vertex.setValue(key, Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Heat_Flux_X ...>"
                
               // Read "<Heat_Flux_Y ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Heat_Flux_Y"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    String key = "Heat_Flux_y";
                    vertex.setValue(key, Double.parseDouble(stk.nextToken()));
                  }
                } // end of Read "<Heat_Flux_Y ...>"

              } // end of Read "<NodeValues ...>
            } // end of while (nodeValuesIter.hasNext())

            verticesMap.put(vertex.getId(), vertex);
            vertices.add(vertex);
          } // end of each node
        } // end of node list
      }
    } catch (Exception e) {
      System.out.println("Error fill node list");
    }

  }

  /**
   * This method fill the Voronoi Vertices list.
   * 
   * @throws Exception The exception.
   * @param cellsList tag.
   * @param ns namespace.
   * @param heModel data structure.
   * @param verticesMap auxiliar map.
   */
  @SuppressWarnings("unchecked")
  public static void fillVoronoiVerticesListFromFile(HalfEdgeDataStructure heModel, HashMap<String, Vertex> verticesMap, OMElement cellsList, String ns) throws Exception {
    LinkedList<Vertex> vertices = heModel.getVerticesList();
    Vertex vertex;
    Vertex vertex1;
    IPoint3d coord;
    ArrayList<String> incidence;
    OMElement xmlIncidence;
    String nodeLabel = "";

    try {
      Iterator<OMElement> cellsListIter = cellsList.getChildElements();
      while (cellsListIter.hasNext()) {
        OMElement cellIter = cellsListIter.next();

        incidence = new ArrayList<String>();
        xmlIncidence = cellIter.getFirstChildWithName(new QName(ns, "Incidence"));
        if (!(xmlIncidence == null)) {
          nodeLabel = xmlIncidence.getText().trim();
          StringTokenizer stk = new StringTokenizer(nodeLabel, " \t\n\r");
          while (stk.hasMoreTokens()) {
            incidence.add(stk.nextToken().trim());
          }
        }

        OMElement voronoiVerticesList = cellIter.getFirstChildWithName(new QName(ns, "VoronoiVertices"));
        String text;
        OMElement xmlElement;
        // Read "<VoronoiVerticesList ...>"
        if (!(voronoiVerticesList == null)) {
          Iterator<OMElement> verticeListIter = voronoiVerticesList.getChildElements();
          while (verticeListIter.hasNext()) {
            OMElement vertice = (OMElement) verticeListIter.next();
            // read each voronoi vertice
            if (!(vertice == null)) {

              vertex1 = new Vertex();
              vertex1 = verticesMap.get(nodeLabel);

              ArrayList<String> facesId = new ArrayList<String>();
              for (int i = 0; i < vertex1.getFacesId().size(); ++i) {
                facesId.add(vertex1.getFacesId().get(i));
              }

              ArrayList<String> keys = new ArrayList<String>();
              for (int i = 0; i < vertex1.getKeys().size(); ++i) {
                keys.add(vertex1.getKeys().get(i));
              }

              HashMap<String, Object> values = new HashMap<String, Object>();
              for (int i = 0; i < vertex1.getValues().size(); ++i) {
                values.put(keys.get(i), vertex1.getValue(keys.get(i)));
              }

              vertex = new Vertex();
              vertex.setFacesId(facesId);
              vertex.setKeys(keys);
              vertex.setValues(values);

              vertex.setId(vertice.getAttributeValue(new QName(null, "label")).trim());
              // Read "<Coord ...>"
              xmlElement = vertice.getFirstChildWithName(new QName(ns, "VCoord"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                coord = new IPoint3d();
                StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                coord.setX(Double.parseDouble(stk.nextToken()));
                coord.setY(Double.parseDouble(stk.nextToken()));
                if (stk.hasMoreTokens()) {
                  coord.setZ(Double.parseDouble(stk.nextToken()));
                }
                vertex.setCoords(coord);
              } // end of Read "<Coord ...>"
              verticesMap.put(vertex.getId(), vertex);
              vertices.add(vertex);
            } // end of each node
          } // end of node list
        }
      }
    } catch (Exception e) {
      System.out.println("Error fill Voronoi vertices list");
    }
  }

}
