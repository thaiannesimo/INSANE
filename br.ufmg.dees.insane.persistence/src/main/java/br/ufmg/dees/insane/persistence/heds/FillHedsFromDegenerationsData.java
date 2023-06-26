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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMElement;

/**
 * FillHedsFromDegenerationsData class.
 * @author Samuel Silva Penna
 */
public class FillHedsFromDegenerationsData {

  /**
   * fillDegenerationsListFromFile.
   * @param degenerationListElement xmlElement
   * @param ns namespace
   * @param heModel data structure.
   * @throws Exception Exception The exception.
   */
  @SuppressWarnings("unchecked")
  public static void fillDegenerationsListFromFile(HalfEdgeDataStructure heModel, OMElement degenerationListElement, String ns) throws Exception {
    // todos os labels das degeneracoes existentes no modelo.
    ArrayList<String> degenerationsList = new ArrayList<String>();
    String label = "";

    try {
      String text;
      OMElement xmlElement;

      // Read "<DegenerationList ...>"
      if (!(degenerationListElement == null)) {
        Iterator<OMElement> degenerationListIter = degenerationListElement.getChildElements();
        while (degenerationListIter.hasNext()) {
          OMElement degenerationNode = (OMElement) degenerationListIter.next();
          // read each Degeneration
          if (!(degenerationNode == null) && (degenerationNode.getLocalName().trim().equals("Degeneration"))) {
            label = degenerationNode.getAttributeValue(new QName(null, "label")).trim();
            degenerationsList.add(label);
            if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("PrescribedDegeneration")) {
              heModel.setValue("Degeneration" + "-" + label, "PrescribedDegeneration");
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("PhaseFieldPrescribedDegeneration")) {
              heModel.setValue("Degeneration" + "-" + label, "PhaseFieldPrescribedDegeneration");
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("NonLinearPrescribedDegeneration")) {
              heModel.setValue("Degeneration" + "-" + label, "NonLinearPrescribedDegeneration");
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("UnifiedMicroplaneDegeneration")) {
              heModel.setValue("Degeneration" + "-" + label, "UnifiedMicroplaneDegeneration");
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationOzbolt")) {
              heModel.setValue("Degeneration" + "-" + label, "MicroplaneDegenerationOzbolt");
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationLeukartVree")) {
              heModel.setValue("Degeneration" + "-" + label, "MicroplaneDegenerationLeukartVree");
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationLeukartSimo")) {
              heModel.setValue("Degeneration" + "-" + label, "MicroplaneDegenerationLeukartSimo");
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationMicrostretchVree")) {
              heModel.setValue("Degeneration" + "-" + label, "MicroplaneDegenerationMicrostretchVree");
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationMicrostretchSimo")) {
              heModel.setValue("Degeneration" + "-" + label, "MicroplaneDegenerationMicrostretchSimo");
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationMicropolarVree")) {
              heModel.setValue("Degeneration" + "-" + label, "MicroplaneDegenerationMicropolarVree");
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationMicropolarSimo")) {
              heModel.setValue("Degeneration" + "-" + label, "MicroplaneDegenerationMicropolarSimo");
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("CrossSection")) {
              heModel.setValue("Degeneration" + "-" + label, "CrossSection");
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("Thickness")) {
              heModel.setValue("Degeneration" + "-" + label, "Thickness");
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("XFEMPrescribedDegeneration")) {
              heModel.setValue("Degeneration" + "-" + label, "XFEMPrescribedDegeneration");
            } else {
              throw new Exception("Invalid Degeneration Class");
            }

            // Read all the "<DegenerationPoint ...>"
            Iterator<OMElement> degenerationPointListIter = degenerationNode.getChildElements();
            while (degenerationPointListIter.hasNext()) {
              OMElement dpElement = (OMElement) degenerationPointListIter.next();

              // read each Degeneration Point
              if (!(dpElement == null) && (dpElement.getLocalName().trim().equals("DegenerationPoint"))) {
                text = dpElement.getText().trim();
                String mpLabel = dpElement.getAttributeValue(new QName(null, "label")).trim();
                if (dpElement.getAttributeValue(new QName(null, "SectionCoord")) != null) {
                  StringTokenizer stk = new StringTokenizer(dpElement.getAttributeValue(new QName(null, "SectionCoord")).trim(), " ");
                  double x = Double.parseDouble(stk.nextToken());
                  double y = Double.parseDouble(stk.nextToken());
                  heModel.setValue("Degeneration" + "-" + label + "-" + "MP-" + mpLabel, new IPoint3d(x, y));
                }

                // Read "<PointConstitutiveModel ...>"
                xmlElement = dpElement.getFirstChildWithName(new QName(ns, "PointConstitutiveModel"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  heModel.setValue("PointConstitutiveModel" + "-" + label + "-" + "MP-" + mpLabel, text);
                } // end of Read "<PointConstitutiveModel...>"

                // Read "<PointAnalysisModel ...>"
                xmlElement = dpElement.getFirstChildWithName(new QName(ns, "PointAnalysisModel"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  String key = "PointAnalysisModel" + "-" + label + "-" + "MP-" + mpLabel;
                  heModel.setValue(key, "text");
                } // end of Read "<PointAnalysisModel ...>"

                // Read "<PointMaterial ...>"
                xmlElement = dpElement.getFirstChildWithName(new QName(ns, "PointMaterial"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                } // end of Read "<PointMaterial ...>"

                // Read "<Area ...>"
                xmlElement = dpElement.getFirstChildWithName(new QName(ns, "Area"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                } // end of Read "<Area ...>"

              } // end of Read each "<DegenerationPoint ...>"
            } // end of while (DegenerationPointListIter.hasNext())

            // Read "<Area ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Area"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + "Area", Double.parseDouble(text));
            } // end of Read "<Area ...>"

            // Read "<Ix ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Ix"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + "Ix", Double.parseDouble(text));
            } // end of Read "<Ix ...>"

            // Read "<Iy ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Iy"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + "Iy", Double.parseDouble(text));
            } // end of Read "<Iy ...>"

            // Read "<Iz ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Iz"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + "Iz", Double.parseDouble(text));
            } // end of Read "<Iz ...>"

            // Read "<Height ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Height"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + "Height", Double.parseDouble(text));
            } // end of Read "<Height ...>"

            // Read "<Thickness ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Thickness"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + "Thickness", Double.parseDouble(text));
            } // end of Read "<Thickness ...>"

            // Read "<CSMaterial ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "CSMaterial"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + "CSMaterial", text);
            } // end of Read "<CSMaterial ...>"

            // Read "<FormFactorY ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "FormFactorY"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + "FormFactorY", Double.parseDouble(text));
            } // end of Read "<FormFactorY ...>"

            // Read "<FormFactorZ ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "FormFactorZ"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + "FormFactorZ", Double.parseDouble(text));
            } // end of Read "<FormFactorZ ...>"

            // Read "<Position ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Position"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + "Position", Integer.parseInt(text));
            } // end of Read "<Position ...>"

            // Read "<numMaxMicroplanes ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "numMaxMicroplanes"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + "numMaxMicroplanes", Integer.parseInt(text));
              // Decidir como fazer a persistencia de microplanos
            } // end of Read "<numMaxMicroplanes ...>"

            // Read "<symmetric ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "symmetric"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              if (Boolean.parseBoolean(text)) {
                heModel.setValue(label + "-" + "symmetric", Integer.parseInt(text));
                // Decidir como fazer a persistencia de microplanos
              }
            } // end of Read "<symmetric ...>"

            // Read "<radius ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "radius"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + "radius", Integer.parseInt(text));
              // Decidir como fazer a persistencia de microplanos
            } // end of Read "<radius ...>"

            // Read "<thickness ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Thickness"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue("Thickness", Double.parseDouble(text));
            } // end of Read "<thickness ...>"

            // Read "<pmaterial ...>" MicrpPlaneMaterial
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "MPmaterial"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              heModel.setValue(label + "-" + "MPmaterial", Integer.parseInt(text));
              // Decidir como fazer a persistencia de microplanos
            } // end of Read "<pmaterial ...>"
          } // end of each Degeneration
          heModel.setValue("DegenerationList", degenerationsList);
        } // end of while (DegenerationListIter.hasNext())
      }
    } catch (Exception e) {
      System.out.println("Error fill Cross sections");
    }
  }

  /**
   * This method fill the cross sections list.
   * @param root root tag.
   * @param ns namespace.
   * @throws Exception The exception.
   */
  public void fillMaterialPointGeometryFromFile(OMElement root, String ns) throws Exception {

  }

  /**
   * This method fill the cross sections list.
   * @throws Exception The exception.
   * @param root root tag
   * @param ns namespace.
   */
  @SuppressWarnings("unchecked")
  public void fillDegenerationGeometryFromFile(OMElement root, String ns) throws Exception {
    HashMap<String, HashMap<String, Vertex>> dgGeoMap = new HashMap<String, HashMap<String, Vertex>>();
    HashMap<String, Vertex> dgVerticesMap = new HashMap<String, Vertex>();
    Vertex vertex;
    IPoint3d coord;

    try {
      String text;

      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "DegenerationGeometry"));
      OMElement xmlElement;
      String sectionLabel = (modelElement.getAttributeValue(new QName(null, "label"))).trim();

      if (!dgGeoMap.containsKey(sectionLabel)) {
        // Read "<DGVerticesList ...>"
        OMElement dgVerticesListElement = modelElement.getFirstChildWithName(new QName(ns, "DGVerticesList"));
        if (!(dgVerticesListElement == null)) {
          Iterator<OMElement> dgvListIter = dgVerticesListElement.getChildElements();
          while (dgvListIter.hasNext()) {
            OMElement isVertex = (OMElement) dgvListIter.next();
            // read each dgv
            if (!(isVertex == null) && (isVertex.getLocalName().trim().equals("DGVertex"))) {
              vertex = new Vertex();
              vertex.setId((isVertex.getAttributeValue(new QName(null, "label"))).trim());
              // Each node has "Coord" and "NodeValues" elements
              // Read "<Coord ...>"
              xmlElement = isVertex.getFirstChildWithName(new QName(ns, "Coord"));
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
              dgVerticesMap.put(vertex.getId(), vertex);
            } // end of each node
          } // end of node list
        }
        dgGeoMap.put(sectionLabel, dgVerticesMap);
      }

    } catch (Exception e) {
      System.out.println("Error fill node list");
    }
  }

}
