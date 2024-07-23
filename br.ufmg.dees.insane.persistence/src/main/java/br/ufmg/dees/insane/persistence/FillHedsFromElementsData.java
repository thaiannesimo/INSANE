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

package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Solid;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.plotmodel.ISequence;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.scalarfunction.Increment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMElement;

/**
 * FillHedsFromElementsData class.
 * 
 * @author Samuel Silva Penna
 */
public class FillHedsFromElementsData {

  /**
   * fillElementsListFromFile.
   * 
   * @param elementListElement xmlElement
   * @param ns namespace
   * @param heModel data structure.
   * @param verticesMap auxiliary map.
   * @throws Exception Exception The exception.
   */
  @SuppressWarnings("unchecked")
  public static void fillElementsListFromFile(HalfEdgeDataStructure heModel, HashMap<String, Vertex> verticesMap, OMElement elementListElement, String ns) throws Exception {
    LinkedList<Solid> solids = heModel.getSolidsList();
    LinkedList<Vertex> vertices = heModel.getVerticesList();
    Solid solid;
    String label = "";
    String info = "";
    ArrayList<String> incidence;
    StringPointValues intVar = new StringPointValues();
    StringPointValues intDualVar = new StringPointValues();
    StringPointValues damageVar = new StringPointValues();
    StringPointValues constVar = new StringPointValues();
    // GMF BEGIN
    StringPointValues errorVar = new StringPointValues();
    StringPointValues dualErrorVar = new StringPointValues();
    StringPointValues exactErrorVar = new StringPointValues();
    StringPointValues localDomainVar = new StringPointValues();
    StringPointValues localEffectivityVar = new StringPointValues();
    StringPointValues recovErrorVar = new StringPointValues();

    StringPointValues geErrorVar = new StringPointValues();

    // GMF END
    ProblemDriver prbDriver = ProblemDriver.createInstance((String) heModel.getValue("ProblemDriver"));
    try {
      String text;
      OMElement xmlElement;

      // Read "<ElementList ...>"
      if (!(elementListElement == null)) {

        Iterator<OMElement> elementListIter = elementListElement.getChildElements();
        while (elementListIter.hasNext()) {
          OMElement elementNode = elementListIter.next();
          label = elementNode.getAttributeValue(new QName(null, "label")).trim();

          if (elementNode.getAttribute(new QName(null, "info")) != null) {
            info = elementNode.getAttributeValue(new QName(null, "info")).trim();
          }

          // Read "<Incidence ...>"
          incidence = new ArrayList<String>();
          xmlElement = elementNode.getFirstChildWithName(new QName(ns, "Incidence"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
            while (stk.hasMoreTokens()) {
              incidence.add(stk.nextToken().trim());
            }
          } // end of Read "<Incidence ...>"

          // read each Element
          solid = new Solid(label);
          if (!(elementNode == null) && (elementNode.getLocalName().trim().equals("Element"))) {
            if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q4")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShellQ4")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.AxiQ4")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.QuadrilateralCell.Q4")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.HpCloudMfreeCell.Q4")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Quadrilateral.QuadrilateralCell.Q4")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CompositeElement.ReinforcedElement.Q4")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.HpQuadrilateralCell.Q4")) {
              solid.setValue("Shape", "Q4");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);

            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.NodalIntegrationCell.L2")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.HpCloudNodalIntegrationCell.L2")) {
              solid.setValue("Shape", "SCNIcell");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              // for (int i = 0; i < incidence.size(); i++) {
              // Vertex v = verticesMap.get(incidence.get(i));
              // v.getFacesID().add(label);
              // vList.add(v);
              // }

              // Read "<VoronoiVertices ...>"
              ArrayList<String> voronoiVertices = new ArrayList<String>();
              xmlElement = elementNode.getFirstChildWithName(new QName(ns, "VoronoiVertices"));
              Iterator<OMElement> xmlElements = xmlElement.getChildElements();

              while (xmlElements.hasNext()) {
                OMElement v = xmlElements.next();
                voronoiVertices.add(v.getAttributeValue(new QName(null, "label")).trim());
              }

              // solid.setValue("Shape", "SCNIcell");
              // LinkedList<Vertex> vList = new LinkedList<Vertex>();

              for (int i = 0; i < voronoiVertices.size(); i++) {
                Vertex v = verticesMap.get(voronoiVertices.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);

            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.ContactQ4")) {
              solid.setValue("Shape", "ContactQ4");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.ContactQ8")) {
              solid.setValue("Shape", "ContactQ8");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.RmCiQ4")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShellRmCiQ4")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RmCiQ4")) {
              solid.setValue("Shape", "RmCiQ4");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q8")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShellQ8")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.AxiQ8")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.QuadrilateralCell.Q8")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.HpQuadrilateralCell.Q8")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.HpCloudMfreeCell.Q8")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Quadrilateral.QuadrilateralCell.Q8")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CompositeElement.ReinforcedElement.Q8")) {
              solid.setValue("Shape", "Q8");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q12")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShellQ12")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.AxiQ12")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.QuadrilateralCell.Q12")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Quadrilateral.QuadrilateralCell.Q12")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CompositeElement.ReinforcedElement.Q12")) {
              solid.setValue("Shape", "Q12");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q8QP1")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.AxiQ8QP1")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q8QP1")) {
              solid.setValue("Shape", "Q8QP1");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q8QPC")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.AxiQ8QPC")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q8QPC")) {
              solid.setValue("Shape", "Q8QPC");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q8QP2")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.AxiQ8QP2")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q8QP2")) {
              solid.setValue("Shape", "Q8QP2");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.RmCiQ8")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShellRmCiQ8")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RmCiQ8")) {
              solid.setValue("Shape", "RmCiQ8");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q9")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShellQ9")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.AxiQ9")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.QuadrilateralCell.Q9")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.HpQuadrilateralCell.Q9")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.HpCloudMfreeCell.Q9")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Quadrilateral.QuadrilateralCell.Q9")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CompositeElement.ReinforcedElement.Q9")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CompositeElement.ReinforcedElement.Q9")) {
              solid.setValue("Shape", "Q9");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size() - 1; i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              // identifying the last vertex
              Vertex v = verticesMap.get(incidence.get(incidence.size() - 1));
              v.getFacesId().add(label);

              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q16")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShellQ16")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.AxiQ16")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.QuadrilateralCell.Q16")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Quadrilateral.QuadrilateralCell.Q16")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CompositeElement.ReinforcedElement.Q16")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CompositeElement.ReinforcedElement.Q16")) {
              solid.setValue("Shape", "Q16");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size() - 4; i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              // identifying the other vertices
              for (int i = (incidence.size() - 4); i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
              }

              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.RmCiQ9")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShellRmCiQ9")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RmCiQ9")) {
              solid.setValue("Shape", "RmCiQ9");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size() - 1; i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              // identifying the last vertex
              Vertex v = verticesMap.get(incidence.get(incidence.size() - 1));
              v.getFacesId().add(label);

              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q9H")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q9H")) {
              solid.setValue("Shape", "Q9H");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size() - 1; i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              // identifying the last vertex
              Vertex v = verticesMap.get(incidence.get(incidence.size() - 1));
              v.getFacesId().add(label);

              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q12")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShellQ12")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.AxiQ12")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.QuadrilateralCell.Q12")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Quadrilateral.QuadrilateralCell.Q12")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CompositeElement.ReinforcedElement.Q12")) {
              solid.setValue("Shape", "Q12");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.MZC")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q4")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ThinPlateElement.ThinPlateElementQuadrilateral.MZC")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("MZC")) {
              solid.setValue("Shape", "MZC");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.BFS")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("BFS")) {
              solid.setValue("Shape", "BFS");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.DKQ")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("DKQ")) {
              solid.setValue("Shape", "Q8");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.DKT")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("DKT")) {
              solid.setValue("Shape", "T6");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.Q4")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q4")) {
              solid.setValue("Shape", "Q4");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.RmCiQ4")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RmCiQ4")) {
              solid.setValue("Shape", "Q4");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.RmCiQ8")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RmCiQ8")) {
              solid.setValue("Shape", "Q8");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.RmCiQ9")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RmCiQ9")) {
              solid.setValue("Shape", "Q9");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size() - 1; i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              // identifying the last vertex
              Vertex v = verticesMap.get(incidence.get(incidence.size() - 1));
              v.getFacesId().add(label);

              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.FlatShell.RmCiT6")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q4")) {
              solid.setValue("Shape", "T6");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.RMSIQ4")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMSIQ4")) {
              solid.setValue("Shape", "Q4");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.RMSIQ8")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMSIQ8")) {
              solid.setValue("Shape", "Q8");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.RMSIQ9")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMSIQ9")) {
              solid.setValue("Shape", "Q9");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size() - 1; i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              // identifying the last vertex
              Vertex v = verticesMap.get(incidence.get(incidence.size() - 1));
              v.getFacesId().add(label);

              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.Q8")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q8")) {
              solid.setValue("Shape", "Q8");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.Q9")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q9")) {
              solid.setValue("Shape", "Q9");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size() - 1; i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              // identifying the last vertex
              Vertex v = verticesMap.get(incidence.get(incidence.size() - 1));
              v.getFacesId().add(label);

              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.FlatShell.T3")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("T3")) {
              solid.setValue("Shape", "T3");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.FlatShell.T6")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("T6")) {
              solid.setValue("Shape", "T6");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.FlatShell.T10")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("T10")) {
              solid.setValue("Shape", "T10");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size() - 1; i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              // identifying the last vertex
              Vertex v = verticesMap.get(incidence.get(incidence.size() - 1));
              v.getFacesId().add(label);

              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.DKQ")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("DKQ")) {
              solid.setValue("Shape", "Q4");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.MZC")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("MZC")) {
              solid.setValue("Shape", "Q4");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.FlatShell.DKT")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("DKT")) {
              solid.setValue("Shape", "T3");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.FlatShell.CKZ")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CKZ")) {
              solid.setValue("Shape", "T3");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.T3")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("T3")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Triangular.TriangularCell.T3")) {
              solid.setValue("Shape", "T3");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.T6")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("T6")) {
              solid.setValue("Shape", "T6");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.T6QP")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("T6QP")) {
              solid.setValue("Shape", "T6QP");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.RmCiT6")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RmCiT6")) {
              solid.setValue("Shape", "RmCiT6");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.T10")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("T10")) {
              solid.setValue("Shape", "T10");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size() - 1; i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              // identifying the last vertex
              Vertex v = verticesMap.get(incidence.get(incidence.size() - 1));
              v.getFacesId().add(label);

              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.CKZ")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CKZ")) {
              solid.setValue("Shape", "CKZ");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Hexahedral.H8")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.HexahedralCell.H8")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Hexahedral.HexahedralCell.H8")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.HpCloudHexahedralCell.H8")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.HpCloudMfreeCell.H8")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("H8")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CompositeElement.ReinforcedElement.H8")) {
              solid.setValue("Shape", "H8");
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
              }

              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(4)));
              vList.add(verticesMap.get(incidence.get(5)));
              vList.add(verticesMap.get(incidence.get(6)));
              vList.add(verticesMap.get(incidence.get(7)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(3)));
              vList.add(verticesMap.get(incidence.get(2)));
              vList.add(verticesMap.get(incidence.get(1)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(5)));
              vList.add(verticesMap.get(incidence.get(1))); // 6
              vList.add(verticesMap.get(incidence.get(2))); // 2
              vList.add(verticesMap.get(incidence.get(6))); // 1
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(4)));
              vList.add(verticesMap.get(incidence.get(7)));
              vList.add(verticesMap.get(incidence.get(3)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(2)));
              vList.add(verticesMap.get(incidence.get(3)));
              vList.add(verticesMap.get(incidence.get(7)));
              vList.add(verticesMap.get(incidence.get(6)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(1)));
              vList.add(verticesMap.get(incidence.get(5)));
              vList.add(verticesMap.get(incidence.get(4)));
              createFace(heModel, vList, label, solid);

            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Hexahedral.H20")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.HexahedralCell.H20")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Hexahedral.HexahedralCell.H20")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CompositeElement.ReinforcedElement.H20")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("H20")) {
              solid.setValue("Shape", "H20");
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
              }

              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(12)));
              vList.add(verticesMap.get(incidence.get(13)));
              vList.add(verticesMap.get(incidence.get(14)));
              vList.add(verticesMap.get(incidence.get(15)));
              vList.add(verticesMap.get(incidence.get(16)));
              vList.add(verticesMap.get(incidence.get(17)));
              vList.add(verticesMap.get(incidence.get(18)));
              vList.add(verticesMap.get(incidence.get(19)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(7)));
              vList.add(verticesMap.get(incidence.get(6)));
              vList.add(verticesMap.get(incidence.get(5)));
              vList.add(verticesMap.get(incidence.get(4)));
              vList.add(verticesMap.get(incidence.get(3)));
              vList.add(verticesMap.get(incidence.get(2)));
              vList.add(verticesMap.get(incidence.get(1)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(2)));
              vList.add(verticesMap.get(incidence.get(3)));
              vList.add(verticesMap.get(incidence.get(4)));
              vList.add(verticesMap.get(incidence.get(10)));
              vList.add(verticesMap.get(incidence.get(16)));
              vList.add(verticesMap.get(incidence.get(15)));
              vList.add(verticesMap.get(incidence.get(14)));
              vList.add(verticesMap.get(incidence.get(9)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(8)));
              vList.add(verticesMap.get(incidence.get(12)));
              vList.add(verticesMap.get(incidence.get(19)));
              vList.add(verticesMap.get(incidence.get(18)));
              vList.add(verticesMap.get(incidence.get(11)));
              vList.add(verticesMap.get(incidence.get(6)));
              vList.add(verticesMap.get(incidence.get(7)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(4)));
              vList.add(verticesMap.get(incidence.get(5)));
              vList.add(verticesMap.get(incidence.get(6)));
              vList.add(verticesMap.get(incidence.get(11)));
              vList.add(verticesMap.get(incidence.get(18)));
              vList.add(verticesMap.get(incidence.get(17)));
              vList.add(verticesMap.get(incidence.get(16)));
              vList.add(verticesMap.get(incidence.get(10)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(1)));
              vList.add(verticesMap.get(incidence.get(2)));
              vList.add(verticesMap.get(incidence.get(9)));
              vList.add(verticesMap.get(incidence.get(14)));
              vList.add(verticesMap.get(incidence.get(13)));
              vList.add(verticesMap.get(incidence.get(12)));
              vList.add(verticesMap.get(incidence.get(8)));
              createFace(heModel, vList, label, solid);

            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Tetrahedral.Tetra4")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Tetra4")) {
              solid.setValue("Shape", "Tetra4");
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
              }

              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(2)));
              vList.add(verticesMap.get(incidence.get(1)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(3)));
              vList.add(verticesMap.get(incidence.get(2)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(1)));
              vList.add(verticesMap.get(incidence.get(2)));
              vList.add(verticesMap.get(incidence.get(3)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(1)));
              vList.add(verticesMap.get(incidence.get(3)));
              createFace(heModel, vList, label, solid);

            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Tetrahedral.Tetra10")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Tetra10")) {
              solid.setValue("Shape", "Tetra10");
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
              }

              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(6)));
              vList.add(verticesMap.get(incidence.get(2)));
              vList.add(verticesMap.get(incidence.get(5)));
              vList.add(verticesMap.get(incidence.get(1)));
              vList.add(verticesMap.get(incidence.get(4)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(7)));
              vList.add(verticesMap.get(incidence.get(3)));
              vList.add(verticesMap.get(incidence.get(9)));
              vList.add(verticesMap.get(incidence.get(2)));
              vList.add(verticesMap.get(incidence.get(6)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(3)));
              vList.add(verticesMap.get(incidence.get(8)));
              vList.add(verticesMap.get(incidence.get(1)));
              vList.add(verticesMap.get(incidence.get(5)));
              vList.add(verticesMap.get(incidence.get(2)));
              vList.add(verticesMap.get(incidence.get(9)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(4)));
              vList.add(verticesMap.get(incidence.get(1)));
              vList.add(verticesMap.get(incidence.get(8)));
              vList.add(verticesMap.get(incidence.get(3)));
              vList.add(verticesMap.get(incidence.get(7)));
              createFace(heModel, vList, label, solid);

            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Bar.L2")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("L2")) {
              solid.setValue("Shape", "L2");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Bar.L3")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("L3")) {
              solid.setValue("Shape", "L3");

              verticesMap.get(incidence.get(0)).getFacesId().add(label);
              verticesMap.get(incidence.get(1)).getFacesId().add(label);
              verticesMap.get(incidence.get(2)).getFacesId().add(label);

              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(1)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(1)));
              vList.add(verticesMap.get(incidence.get(2)));
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Bar.L4")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("L4")) {
              solid.setValue("Shape", "L4");

              verticesMap.get(incidence.get(0)).getFacesId().add(label);
              verticesMap.get(incidence.get(1)).getFacesId().add(label);
              verticesMap.get(incidence.get(2)).getFacesId().add(label);
              verticesMap.get(incidence.get(3)).getFacesId().add(label);

              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(1)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(1)));
              vList.add(verticesMap.get(incidence.get(2)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(2)));
              vList.add(verticesMap.get(incidence.get(3)));
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Bar.ContactL2")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ContactL2")) {
              solid.setValue("Shape", "ContactL2");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Bar.ContactL3")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ContactL3")) {
              solid.setValue("Shape", "ContactL3");
              verticesMap.get(incidence.get(0)).getFacesId().add(label);
              verticesMap.get(incidence.get(1)).getFacesId().add(label);
              verticesMap.get(incidence.get(2)).getFacesId().add(label);

              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(1)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(1)));
              vList.add(verticesMap.get(incidence.get(2)));
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Bar.ContactL4")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ContactL4")) {
              solid.setValue("Shape", "ContactL4");
              verticesMap.get(incidence.get(0)).getFacesId().add(label);
              verticesMap.get(incidence.get(1)).getFacesId().add(label);
              verticesMap.get(incidence.get(2)).getFacesId().add(label);
              verticesMap.get(incidence.get(3)).getFacesId().add(label);

              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(1)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(1)));
              vList.add(verticesMap.get(incidence.get(2)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(2)));
              vList.add(verticesMap.get(incidence.get(3)));
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Bar.HermiteL2")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("HermiteL2")) {
              solid.setValue("Shape", "HermiteL2");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ThinPlateElement.ThinPlateElementQuadrilateral.MZC")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ThinPlateElement.MZC") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("MZC")) {
              solid.setValue("Shape", "MZC");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ThinPlateElement.ThinPlateElementQuadrilateral.BFS")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ThinPlateElement.BFS") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("BFS")) {
              solid.setValue("Shape", "BFS");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ThinPlateElement.ThinPlateElementTriangular.CKZ")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ThinPlateElement.CKZ") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CKZ")) {
              solid.setValue("Shape", "CKZ");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ThinPlateElement.ThinPlateElementTriangular.Cowper")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ThinPlateElement.Cowper")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Cowper")) {
              solid.setValue("Shape", "Cowper");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("FrameElement.LinearCubic1DCart")) {
              solid.setValue("Shape", "LinearCubic1DCart");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.XFEMElement.XFEMTriangular.XFEMElementT6")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("XFEMElementT6")) {
              solid.setValue("Shape", "T6");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.BemElement.BL2")) {
              solid.setValue("Shape", "BL2");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.BemElement.BL3")) {
              solid.setValue("Shape", "BL3");

              verticesMap.get(incidence.get(0)).getFacesId().add(label);
              verticesMap.get(incidence.get(2)).getFacesId().add(label);
              verticesMap.get(incidence.get(1)).getFacesId().add(label);

              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(2)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(2)));
              vList.add(verticesMap.get(incidence.get(1)));
              createFace(heModel, vList, label, solid);

            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.BemElement.BQ4")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.BemCell.BQ4")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.BQ4")) {
              solid.setValue("Shape", "BQ4");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);

            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("BemElement.BemCell.BQ1")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("BemConstantElement.BemCell.BQ1")) {
              solid.setValue("Shape", "BQ1");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);

            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.BemElement.BT3")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.BemCell.BT3")) {
              solid.setValue("Shape", "BT3");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);

            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.BemElement.BQ8")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.BemCell.BQ8")
                || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.BQ8")) {
              solid.setValue("Shape", "BQ8");
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
              }
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(4)));
              vList.add(verticesMap.get(incidence.get(1)));
              vList.add(verticesMap.get(incidence.get(5)));
              vList.add(verticesMap.get(incidence.get(2)));
              vList.add(verticesMap.get(incidence.get(6)));
              vList.add(verticesMap.get(incidence.get(3)));
              vList.add(verticesMap.get(incidence.get(7)));
              createFace(heModel, vList, label, solid);

            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.BemCell.BU1")) {
              // TODO
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.BemCell.BL2")) {
              solid.setValue("Shape", "BL2");
              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
                vList.add(v);
              }
              createFace(heModel, vList, label, solid);
            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.BemCell.BL3")) {
              solid.setValue("Shape", "BL3");

              verticesMap.get(incidence.get(0)).getFacesId().add(label);
              verticesMap.get(incidence.get(2)).getFacesId().add(label);
              verticesMap.get(incidence.get(1)).getFacesId().add(label);

              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(2)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(2)));
              vList.add(verticesMap.get(incidence.get(1)));
              createFace(heModel, vList, label, solid);

            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.BemCell.BH8")) {
              solid.setValue("Shape", "BH8");

              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
              }

              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(4)));
              vList.add(verticesMap.get(incidence.get(5)));
              vList.add(verticesMap.get(incidence.get(6)));
              vList.add(verticesMap.get(incidence.get(7)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(3)));
              vList.add(verticesMap.get(incidence.get(2)));
              vList.add(verticesMap.get(incidence.get(1)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(5)));
              vList.add(verticesMap.get(incidence.get(1)));
              vList.add(verticesMap.get(incidence.get(2)));
              vList.add(verticesMap.get(incidence.get(6)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(4)));
              vList.add(verticesMap.get(incidence.get(7)));
              vList.add(verticesMap.get(incidence.get(3)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(2)));
              vList.add(verticesMap.get(incidence.get(3)));
              vList.add(verticesMap.get(incidence.get(7)));
              vList.add(verticesMap.get(incidence.get(6)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(1)));
              vList.add(verticesMap.get(incidence.get(5)));
              vList.add(verticesMap.get(incidence.get(4)));
              createFace(heModel, vList, label, solid);

            } else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.BemCell.BH20")) {
              solid.setValue("Shape", "BH20");
              for (int i = 0; i < incidence.size(); i++) {
                Vertex v = verticesMap.get(incidence.get(i));
                v.getFacesId().add(label);
              }

              LinkedList<Vertex> vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(11)));
              vList.add(verticesMap.get(incidence.get(3)));
              vList.add(verticesMap.get(incidence.get(10)));
              vList.add(verticesMap.get(incidence.get(2)));
              vList.add(verticesMap.get(incidence.get(9)));
              vList.add(verticesMap.get(incidence.get(1)));
              vList.add(verticesMap.get(incidence.get(8)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(4)));
              vList.add(verticesMap.get(incidence.get(12)));
              vList.add(verticesMap.get(incidence.get(5)));
              vList.add(verticesMap.get(incidence.get(13)));
              vList.add(verticesMap.get(incidence.get(6)));
              vList.add(verticesMap.get(incidence.get(14)));
              vList.add(verticesMap.get(incidence.get(7)));
              vList.add(verticesMap.get(incidence.get(15)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(8)));
              vList.add(verticesMap.get(incidence.get(1)));
              vList.add(verticesMap.get(incidence.get(17)));
              vList.add(verticesMap.get(incidence.get(5)));
              vList.add(verticesMap.get(incidence.get(12)));
              vList.add(verticesMap.get(incidence.get(4)));
              vList.add(verticesMap.get(incidence.get(16)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(3)));
              vList.add(verticesMap.get(incidence.get(19)));
              vList.add(verticesMap.get(incidence.get(7)));
              vList.add(verticesMap.get(incidence.get(14)));
              vList.add(verticesMap.get(incidence.get(6)));
              vList.add(verticesMap.get(incidence.get(18)));
              vList.add(verticesMap.get(incidence.get(2)));
              vList.add(verticesMap.get(incidence.get(10)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(3)));
              vList.add(verticesMap.get(incidence.get(11)));
              vList.add(verticesMap.get(incidence.get(0)));
              vList.add(verticesMap.get(incidence.get(16)));
              vList.add(verticesMap.get(incidence.get(4)));
              vList.add(verticesMap.get(incidence.get(15)));
              vList.add(verticesMap.get(incidence.get(7)));
              vList.add(verticesMap.get(incidence.get(19)));
              createFace(heModel, vList, label, solid);

              vList = new LinkedList<Vertex>();
              vList.add(verticesMap.get(incidence.get(1)));
              vList.add(verticesMap.get(incidence.get(9)));
              vList.add(verticesMap.get(incidence.get(2)));
              vList.add(verticesMap.get(incidence.get(18)));
              vList.add(verticesMap.get(incidence.get(6)));
              vList.add(verticesMap.get(incidence.get(13)));
              vList.add(verticesMap.get(incidence.get(5)));
              vList.add(verticesMap.get(incidence.get(17)));
              createFace(heModel, vList, label, solid);

            } else {
              throw new Exception("Invalid Element Class");
            }

            // Input info in solid HEDS
            if (info != "") {
              solid.getValues().put("info", info);
            }

            // Read "<IntegrationOrder>"
            xmlElement = elementNode.getFirstChildWithName(new QName(ns, "IntegrationOrder"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
              int[] io = new int[stk.countTokens()];
              int i = 0;
              while (stk.hasMoreTokens()) {
                io[i] = Integer.parseInt(stk.nextToken());
                i++;
              }
              solid.setValue("IntegrationOrder" + "-" + label, io);
            } // end of Read "<IntegrationOrder>"

            // Read "<ConstitutiveModel>"
            xmlElement = elementNode.getFirstChildWithName(new QName(ns, "ConstitutiveModel"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              solid.setValue("ConstitutiveModel", text);
            } // end of Read "<ConstitutiveModel>"

            // Read "<AnalysisModel ...>"
            xmlElement = elementNode.getFirstChildWithName(new QName(ns, "AnalysisModel"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              solid.setValue("AnalysisModel", text);
            } // end of Read "<AnalysisModel>"

            intVar = new StringPointValues();
            intDualVar = new StringPointValues();
            errorVar = new StringPointValues();
            dualErrorVar = new StringPointValues();
            localEffectivityVar = new StringPointValues();
            recovErrorVar = new StringPointValues();
            geErrorVar = new StringPointValues();

            // Read <ElementInternalValues>
            xmlElement = elementNode.getFirstChildWithName(new QName(ns, "ElementInternalValues"));
            if (!(xmlElement == null)) {
              Iterator<OMElement> elmIntValIter = xmlElement.getChildElements();
              while (elmIntValIter.hasNext()) {
                OMElement elmIntVal = elmIntValIter.next();

                // Read <IntVarLabels>
                if (!(elmIntVal == null) && (elmIntVal.getLocalName().trim().equals("IntVarLabels"))) {
                  text = elmIntVal.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    intVar.addPointValue(stk.nextToken());
                  }
                } // End of <IntVarLabels>

                // Read <IntVarLabels>
                if (!(elmIntVal == null) && (elmIntVal.getLocalName().trim().equals("DualIntVarLabels"))) {
                  text = elmIntVal.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    intDualVar.addPointValue(stk.nextToken());
                  }
                } // End of <IntVarLabels>

                // GMF BEGIN
                // Read <ErrorLabels>
                if (!(elmIntVal == null) && (elmIntVal.getLocalName().trim().equals("ErrorLabels"))) {
                  text = elmIntVal.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    errorVar.addPointValue(stk.nextToken());
                  }
                } // End of <ErrorLabels>

                // Read <ErrorLabels>
                if (!(elmIntVal == null) && (elmIntVal.getLocalName().trim().equals("DualErrorLabels"))) {
                  text = elmIntVal.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    dualErrorVar.addPointValue(stk.nextToken());
                  }
                } // End of <ErrorLabels>

                // Read <GoalOrientedErrorLabels>
                if (!(elmIntVal == null) && (elmIntVal.getLocalName().trim().equals("GoalOrientedErrorLabels"))) {
                  text = elmIntVal.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    geErrorVar.addPointValue(stk.nextToken());
                  }
                } // End of <ErrorLabels>

                // Read <ExactErrorLabels>
                if (!(elmIntVal == null) && (elmIntVal.getLocalName().trim().equals("ExactErrorLabels"))) {
                  text = elmIntVal.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    exactErrorVar.addPointValue(stk.nextToken());
                  }
                } // End of <ExactErrorLabels>

                // Read <ExactErrorLabels>
                if (!(elmIntVal == null) && (elmIntVal.getLocalName().trim().equals("LocalDomainLabels"))) {
                  text = elmIntVal.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    localDomainVar.addPointValue(stk.nextToken());
                  }
                } // End of <ExactErrorLabels>

                // Read <LocalEffectivity>
                if (!(elmIntVal == null) && (elmIntVal.getLocalName().trim().equals("LocalEffectivityLabels"))) {
                  text = elmIntVal.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    localEffectivityVar.addPointValue(stk.nextToken());
                  }
                } // End of <LocalEffectivity>

                // Read <RecovSolutionError>
                if (!(elmIntVal == null) && (elmIntVal.getLocalName().trim().equals("RecovSolutionErrorLabels"))) {
                  text = elmIntVal.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    recovErrorVar.addPointValue(stk.nextToken());
                  }
                } // End of <RecovSolutionError>
                // GMF END

                // Read <DamageVarLabels>
                if (!(elmIntVal == null) && (elmIntVal.getLocalName().trim().equals("DamageVarLabels"))) {
                  damageVar = new StringPointValues();
                  text = elmIntVal.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    damageVar.addPointValue(stk.nextToken());
                  }
                } // End of <DamageVarLabels>

                // Read <ConstitutiveVarLabels>
                if (!(elmIntVal == null) && (elmIntVal.getLocalName().trim().equals("ConstitutiveVariablesLabels"))) {
                  constVar = new StringPointValues();
                  text = elmIntVal.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    constVar.addPointValue(stk.nextToken());
                  }
                } // End of <ConstitutiveVarLabels>

              }
            }

            // Read <ElementNodeValues>
            xmlElement = elementNode.getFirstChildWithName(new QName(ns, "ElementNodeValues"));
            if (!(xmlElement == null)) {
              Iterator<OMElement> elmNodeValIter = xmlElement.getChildElements();
              while (elmNodeValIter.hasNext()) {
                OMElement elmNodeVal = elmNodeValIter.next();

                // Read <ElmNode>
                if (!(elmNodeVal == null) && (elmNodeVal.getLocalName().trim().equals("ElmNode"))) {
                  Iterator<OMElement> elmNodeIter = elmNodeVal.getChildElements();
                  String nodeId = (elmNodeVal.getAttributeValue(new QName(null, "label"))).trim();

                  Vertex v = verticesMap.get(nodeId);

                  // v = getVertex(nodeID, solid);

                  if (v.getValues().containsKey("cont")) {
                    int value = (Integer) v.getValue("cont") + 1;
                    v.getValues().put("cont", value);
                  } else {
                    v.getValues().put("cont", 1);
                  }

                  while (elmNodeIter.hasNext()) {
                    OMElement elmNode = elmNodeIter.next();
                    // Read <NodalGeneralizedStrains>
                    if (!(elmNode == null) && (elmNode.getLocalName().trim().equals("Nodal" + prbDriver.getInternalVariableLabel()))) {
                      text = elmNode.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " \t");
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        String key = intVar.getPointValue(i);
                        double token = Double.parseDouble(stk.nextToken());
                        if (v.getValues().containsKey(key)) {
                          double value = (Double) v.getValue(key) + token;
                          v.setValue(key, value);
                        } else {
                          double value = token;
                          v.setValue(key, value);
                        }

                        if (solid.getValues().containsKey(key)) {
                          double value = token;
                          ArrayList<Double> elmIntVar = (ArrayList<Double>) solid.getValue(key);
                          elmIntVar.add(value);
                          solid.setValue(key, elmIntVar);
                        } else {
                          double value = token;
                          ArrayList<Double> elmIntVar = new ArrayList<Double>();
                          elmIntVar.add(value);
                          solid.setValue(key, elmIntVar);
                        }

                      }
                    } // End of <NodalGeneralizedStrains>

                    // Read <NodalGeneralizedStresses>
                    if (!(elmNode == null) && (elmNode.getLocalName().trim().equals("Nodal" + prbDriver.getInternalDualVariableLabel()))) {
                      text = elmNode.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " \t");
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        String key = intDualVar.getPointValue(i);
                        double token = Double.parseDouble(stk.nextToken());

                        if (v.getValues().containsKey(key)) {
                          double value = (Double) v.getValue(key) + token;
                          v.setValue(key, value);
                        } else {
                          double value = token;
                          v.setValue(key, value);
                        }

                        if (solid.getValues().containsKey(key)) {
                          double value = token;
                          ArrayList<Double> elmDualIntVar = (ArrayList<Double>) solid.getValue(key);
                          elmDualIntVar.add(value);
                          solid.setValue(key, elmDualIntVar);
                        } else {
                          double value = token;
                          ArrayList<Double> elmDualIntVar = new ArrayList<Double>();
                          elmDualIntVar.add(value);
                          solid.setValue(key, elmDualIntVar);
                        }

                      }
                    } // End of <NodalGeneralizedStresses>

                    // Read <NodalConstitutiveVariables>
                    if (!(elmNode == null) && (elmNode.getLocalName().trim().equals("NodalConstitutiveVariables"))) {
                      text = elmNode.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        String key = constVar.getPointValue(i);
                        double token = Double.parseDouble(stk.nextToken());
                        if (v.getValues().containsKey(key)) {
                          double value = (Double) v.getValue(key);
                          if (token > value) {
                            v.setValue(key, token);
                          } else {
                            v.setValue(key, value);
                          }
                        } else {
                          double value = token;
                          v.setValue(key, value);
                        }

                        if (solid.getValues().containsKey(key)) {
                          double value = token;
                          ArrayList<Double> elmConstVar = (ArrayList<Double>) solid.getValue(key);
                          elmConstVar.add(value);
                          solid.setValue(key, elmConstVar);
                        } else {
                          double value = token;
                          ArrayList<Double> elmConstVar = new ArrayList<Double>();
                          elmConstVar.add(value);
                          solid.setValue(key, elmConstVar);
                        }

                      }
                    } // End of <NodalConstitutiveVariables>

                    // Read <NodalDamage>
                    if (!(elmNode == null) && (elmNode.getLocalName().trim().equals("NodalDamage"))) {
                      text = elmNode.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        String key = damageVar.getPointValue(i);
                        double token = Double.parseDouble(stk.nextToken());
                        if (v.getValues().containsKey(key)) {
                          double value = (Double) v.getValue(key);
                          if (token > value) {
                            v.setValue(key, token);
                          } else {
                            v.setValue(key, value);
                          }
                        } else {
                          double value = token;
                          v.setValue(key, value);
                        }

                        if (solid.getValues().containsKey(key)) {
                          double value = token;
                          ArrayList<Double> elmDamageVar = (ArrayList<Double>) solid.getValue(key);
                          elmDamageVar.add(value);
                          solid.setValue(key, elmDamageVar);
                        } else {
                          double value = token;
                          ArrayList<Double> elmDamageVar = new ArrayList<Double>();
                          elmDamageVar.add(value);
                          solid.setValue(key, elmDamageVar);
                        }

                      }
                    } // End of <NodalGeneralizedDamage>

                    // GMF BEGIN
                    // Read <NodalErrorEnergyNorm>
                    if (!(elmNode == null) && (elmNode.getLocalName().trim().equals("NodalErrorEnergyNorm"))) {
                      text = elmNode.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " \t");
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        String key = errorVar.getPointValue(i);
                        double token = Double.parseDouble(stk.nextToken());

                        if (v.getValues().containsKey(key)) {
                          double value = (Double) v.getValue(key) + token;
                          v.setValue(key, value);
                        } else {
                          double value = token;
                          v.setValue(key, value);
                        }

                        if (solid.getValues().containsKey(key)) {
                          double value = token;
                          ArrayList<Double> elmDualIntVar = (ArrayList<Double>) solid.getValue(key);
                          elmDualIntVar.add(value);
                          solid.setValue(key, elmDualIntVar);
                        } else {
                          double value = token;
                          ArrayList<Double> elmDualIntVar = new ArrayList<Double>();
                          elmDualIntVar.add(value);
                          solid.setValue(key, elmDualIntVar);
                        }

                      }
                    } // End of <NodalErrorEnergyNorm>

                    // Read <NodalErrorEnergyNormDualProblem>
                    if (!(elmNode == null) && (elmNode.getLocalName().trim().equals("NodalErrorEnergyNormDualProblem"))) {
                      text = elmNode.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " \t");
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        String key = dualErrorVar.getPointValue(i);
                        double token = Double.parseDouble(stk.nextToken());

                        if (v.getValues().containsKey(key)) {
                          double value = (Double) v.getValue(key) + token;
                          v.setValue(key, value);
                        } else {
                          double value = token;
                          v.setValue(key, value);
                        }

                        if (solid.getValues().containsKey(key)) {
                          double value = token;
                          ArrayList<Double> elmDualIntVar = (ArrayList<Double>) solid.getValue(key);
                          elmDualIntVar.add(value);
                          solid.setValue(key, elmDualIntVar);
                        } else {
                          double value = token;
                          ArrayList<Double> elmDualIntVar = new ArrayList<Double>();
                          elmDualIntVar.add(value);
                          solid.setValue(key, elmDualIntVar);
                        }

                      }
                    } // End of <NodalErrorEnergyNormDualProblem>

                    // Read <NodalErrorGoalOriented>
                    if (!(elmNode == null) && (elmNode.getLocalName().trim().equals("NodalErrorGoalOriented"))) {
                      text = elmNode.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " \t");
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        String key = geErrorVar.getPointValue(i);
                        double token = Double.parseDouble(stk.nextToken());

                        if (v.getValues().containsKey(key)) {
                          double value = (Double) v.getValue(key) + token;
                          v.setValue(key, value);
                        } else {
                          double value = token;
                          v.setValue(key, value);
                        }

                        if (solid.getValues().containsKey(key)) {
                          double value = token;
                          ArrayList<Double> elmDualIntVar = (ArrayList<Double>) solid.getValue(key);
                          elmDualIntVar.add(value);
                          solid.setValue(key, elmDualIntVar);
                        } else {
                          double value = token;
                          ArrayList<Double> elmDualIntVar = new ArrayList<Double>();
                          elmDualIntVar.add(value);
                          solid.setValue(key, elmDualIntVar);
                        }

                      }
                    } // End of <NodalErrorGoalOriented>

                    // Read <ExactNodalErrorEnergyNorm>
                    if (!(elmNode == null) && (elmNode.getLocalName().trim().equals("ExactNodalErrorEnergyNorm"))) {
                      text = elmNode.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " \t");
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        String key = exactErrorVar.getPointValue(i);
                        double token = Double.parseDouble(stk.nextToken());

                        if (v.getValues().containsKey(key)) {
                          double value = (Double) v.getValue(key) + token;
                          v.setValue(key, value);
                        } else {
                          double value = token;
                          v.setValue(key, value);
                        }

                        if (solid.getValues().containsKey(key)) {
                          double value = token;
                          ArrayList<Double> elmDualIntVar = (ArrayList<Double>) solid.getValue(key);
                          elmDualIntVar.add(value);
                          solid.setValue(key, elmDualIntVar);
                        } else {
                          double value = token;
                          ArrayList<Double> elmDualIntVar = new ArrayList<Double>();
                          elmDualIntVar.add(value);
                          solid.setValue(key, elmDualIntVar);
                        }

                      }
                    } // End of <ExactNodalErrorEnergyNorm>

                    // Read <ExactNodalErrorEnergyNorm>
                    if (!(elmNode == null) && (elmNode.getLocalName().trim().equals("NodalLocalDomain"))) {
                      text = elmNode.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " \t");
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        String key = localDomainVar.getPointValue(i);
                        double token = Double.parseDouble(stk.nextToken());

                        if (v.getValues().containsKey(key)) {
                          double value = (Double) v.getValue(key) + token;
                          v.setValue(key, value);
                        } else {
                          double value = token;
                          v.setValue(key, value);
                        }

                        if (solid.getValues().containsKey(key)) {
                          double value = token;
                          ArrayList<Double> elmDualIntVar = (ArrayList<Double>) solid.getValue(key);
                          elmDualIntVar.add(value);
                          solid.setValue(key, elmDualIntVar);
                        } else {
                          double value = token;
                          ArrayList<Double> elmDualIntVar = new ArrayList<Double>();
                          elmDualIntVar.add(value);
                          solid.setValue(key, elmDualIntVar);
                        }

                      }
                    } // End of <ExactNodalErrorEnergyNorm>

                    // Read <NodalLocalEffectivityIndex>
                    if (!(elmNode == null) && (elmNode.getLocalName().trim().equals("NodalLocalEffectivityIndex"))) {
                      text = elmNode.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " \t");
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        String key = localEffectivityVar.getPointValue(i);
                        double token = Double.parseDouble(stk.nextToken());

                        if (v.getValues().containsKey(key)) {
                          double value = (Double) v.getValue(key) + token;
                          v.setValue(key, value);
                        } else {
                          double value = token;
                          v.setValue(key, value);
                        }

                        if (solid.getValues().containsKey(key)) {
                          double value = token;
                          ArrayList<Double> elmDualIntVar = (ArrayList<Double>) solid.getValue(key);
                          elmDualIntVar.add(value);
                          solid.setValue(key, elmDualIntVar);
                        } else {
                          double value = token;
                          ArrayList<Double> elmDualIntVar = new ArrayList<Double>();
                          elmDualIntVar.add(value);
                          solid.setValue(key, elmDualIntVar);
                        }

                      }
                    }

                    // Read <NodalRecovSolutionError>
                    if (!(elmNode == null) && (elmNode.getLocalName().trim().equals("NodalRecovSolutionError"))) {
                      text = elmNode.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " \t");
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        String key = recovErrorVar.getPointValue(i);
                        double token = Double.parseDouble(stk.nextToken());

                        if (v.getValues().containsKey(key)) {
                          double value = (Double) v.getValue(key) + token;
                          v.setValue(key, value);
                        } else {
                          double value = token;
                          v.setValue(key, value);
                        }

                        if (solid.getValues().containsKey(key)) {
                          double value = token;
                          ArrayList<Double> elmDualIntVar = (ArrayList<Double>) solid.getValue(key);
                          elmDualIntVar.add(value);
                          solid.setValue(key, elmDualIntVar);
                        } else {
                          double value = token;
                          ArrayList<Double> elmDualIntVar = new ArrayList<Double>();
                          elmDualIntVar.add(value);
                          solid.setValue(key, elmDualIntVar);
                        }

                      }
                    }
                  }
                  // GMF END

                } // End of <ElmNode>

                // Read <Liberations>
                if (!(elmNodeVal == null) && (elmNodeVal.getLocalName().trim().equals("Liberations"))) {
                  text = elmNodeVal.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  BooleanPointValues bpv = new BooleanPointValues();
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    bpv.addPointValue(Boolean.parseBoolean(stk.nextToken()));
                  }
                  solid.setValue("Liberations" + "-" + label, bpv);
                } // End of <Liberations>

                // Read <ElmPreDisplacements>
                if (!(elmNodeVal == null) && (elmNodeVal.getLocalName().trim().equals("ElmPre" + prbDriver.getStateVariableLabel()))) {
                  text = elmNodeVal.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  DoublePointValues dpv = new DoublePointValues();
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                  }
                  solid.setValue("ElmPreDisplacements" + "-" + label, dpv);
                } // End of <ElmPreDisplacements>

              }
            } // end of Read "<ElementNodeValues>"

            // Read "<ElmDegenerations>"
            xmlElement = elementNode.getFirstChildWithName(new QName(ns, "ElmDegenerations"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              solid.setValue("ElmDegenerations", text);
            } // end of Read "<ElmDegenerations>"

            // Read <ElmDegenerationList>
            LinkedList<Vertex> gaussPoints = new LinkedList<Vertex>();
            xmlElement = elementNode.getFirstChildWithName(new QName(ns, "ElmDegenerationList"));
            if (!(xmlElement == null)) {
              Iterator<OMElement> elmDgIter = xmlElement.getChildElements();

              while (elmDgIter.hasNext()) {
                OMElement elmDgVal = elmDgIter.next();

                Vertex gaussPoint = new Vertex();
                // Read <ElmDegeneration>
                if (!(elmDgVal == null) && (elmDgVal.getLocalName().trim().equals("ElmDegeneration"))) {
                  Iterator<OMElement> dgIter = elmDgVal.getChildElements();

                  String gpId = label + "-" + (elmDgVal.getAttributeValue(new QName(null, "label"))).trim();
                  gaussPoint.setId(gpId);
                  while (dgIter.hasNext()) {
                    OMElement dgValue = dgIter.next();

                    // Read <IPCoord>
                    if (!(dgValue == null) && (dgValue.getLocalName().trim().equals("IPCoord"))) {
                      text = dgValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      IPoint3d ipCoord = new IPoint3d(x, y, z);
                      gaussPoint.setCoords(ipCoord);
                    } // End of <IPCoord>

                    // Read <GeneralizedStrains>
                    if (!(dgValue == null) && (dgValue.getLocalName().trim().equals(prbDriver.getInternalVariableLabel()))) {
                      text = dgValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                      int tokens = stk.countTokens();
                      for (int i = 0; i < tokens; i++) {
                        gaussPoint.setValue(intVar.getPointValue(i), Double.parseDouble(stk.nextToken()));
                      }
                    } // End of <GeneralizedStrains>

                    // Read <GeneralizedStresses>
                    if (!(dgValue == null) && (dgValue.getLocalName().trim().equals(prbDriver.getInternalDualVariableLabel()))) {
                      text = dgValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                      int tokens = stk.countTokens();
                      for (int i = 0; i < tokens; i++) {
                        gaussPoint.setValue(intDualVar.getPointValue(i), Double.parseDouble(stk.nextToken()));
                      }
                    } // End of <GeneralizedStresses>
                  }
                } // End of <ElmDegeneration>
                gaussPoints.add(gaussPoint);
              }
            }
            solid.getValues().put("DegenerationsPoints", gaussPoints);

            // Read <ElementCrackPropagation>
            LinkedList<Vertex> crackPoints = new LinkedList<Vertex>();
            xmlElement = elementNode.getFirstChildWithName(new QName(ns, "ElementCrackPropagation"));
            if (!(xmlElement == null)) {
              // Read <CrackFirstPoint>
              OMElement elmCrackFirstPoint = xmlElement.getFirstChildWithName(new QName(ns, "CrackFirstPoint"));
              if (!(elmCrackFirstPoint == null)) {
                text = elmCrackFirstPoint.getText().trim();
                IPoint3d coord = new IPoint3d();
                StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                coord.setX(Double.parseDouble(stk.nextToken()));
                coord.setY(Double.parseDouble(stk.nextToken()));
                if (stk.hasMoreTokens()) {
                  coord.setZ(Double.parseDouble(stk.nextToken()));
                }
                Vertex vertex = new Vertex("CrackFirstPoint", coord);
                crackPoints.add(vertex);
              } // end of Read "<CrackFirstPoint>"

              // Read <CrackSecondPoint>
              OMElement elmCrackSecondPoint = xmlElement.getFirstChildWithName(new QName(ns, "CrackSecondPoint"));
              if (!(elmCrackSecondPoint == null)) {
                text = elmCrackSecondPoint.getText().trim();
                IPoint3d coord = new IPoint3d();
                StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                coord.setX(Double.parseDouble(stk.nextToken()));
                coord.setY(Double.parseDouble(stk.nextToken()));
                if (stk.hasMoreTokens()) {
                  coord.setZ(Double.parseDouble(stk.nextToken()));
                }
                Vertex vertex = new Vertex("CrackSecondPoint", coord);
                crackPoints.add(vertex);
              } // end of Read "<CrackSecondPoint>"
              solid.setValue("ElementCrackPropagation", crackPoints);
            } // end of Read "<ElementCrackPropagation>"
          } // end of each Element

          // // ********************
          // // Read "<LayerList>"
          // // ********************
          // xmlElement = elementNode.getFirstChildWithName(new
          // QName(ns, "LayerList"));
          // if (!(xmlElement == null)) {
          // FillHEDSFromElementLayersData.fillElementsLayersListFromFile(heModel,
          // solid, verticesMap, xmlElement, ns);
          // }

          //
          //
          // Drawing The Efforts Diagrams
          //
          //
          // computing diagrams for framed elements
          if (solid.getValue("AnalysisModel").equals("Grid") || solid.getValue("AnalysisModel").equals("Beam") || solid.getValue("AnalysisModel").equals("PlaneFrame")
              || solid.getValue("AnalysisModel").equals("PlaneTruss") || solid.getValue("AnalysisModel").equals("SpaceFrame") || solid.getValue("AnalysisModel").equals("SpaceTruss")) {

            BarDiagramsFromXml bd = new BarDiagramsFromXml(PersistenceHalfEdgeAsXml.getFileName());
            String solidLabel = solid.getId().trim();
            // force diagrams
            HashMap<String, ISequence> forceDiagrams = bd.getForceDiagram(solidLabel, 0.001);
            if (!(forceDiagrams == null)) {
              Iterator<String> itLabels = forceDiagrams.keySet().iterator();
              while (itLabels.hasNext()) {
                String s = itLabels.next();
                ISequence diagram = forceDiagrams.get(s);
                String diagramLabel = "DIAGRAM_" + s;
                solid.setValue(diagramLabel, diagram);
                solid.setValue("RotationMatrix", bd.getRotationMatrix());
              }
            }

            // displacement diagrams
            HashMap<String, ISequence> displacementDiagrams = bd.getDisplacementDiagram(solidLabel, forceDiagrams);
            if (!(displacementDiagrams == null)) {
              Iterator<String> itLabels = displacementDiagrams.keySet().iterator();
              while (itLabels.hasNext()) {
                String s = itLabels.next();
                ISequence diagram = displacementDiagrams.get(s);
                String diagramLabel = "DIAGRAM_" + s;
                solid.setValue(diagramLabel, diagram);
              }
            }

            // deformed shape
            Increment deformed = bd.getDeformedShape(solidLabel, displacementDiagrams);
            if (!(deformed == null)) {
              solid.setValue("DeformedShape", deformed);
            }
          }

          solids.add(solid);

        } // end of while (ElementListIter.hasNext())

        heModel.setSolidsList(solids);

        // Smoothing node internal variables and dual variables by node
        // average.

        // if(){
        //
        // }
        

        for (int i = 0; i < vertices.size(); i++) {
          Vertex v = vertices.get(i);
           
          double cont = v.getFacesId().size();
          for (int j = 0; j < intVar.getSize(); j++) {
            String key = intVar.getPointValue(j);
            if (v.getValues().containsKey(key)) {
              double value = ((Double) v.getValue(key)) / cont;
              v.getValues().put(new String(key), value);
            } else {
              // v.getValues().put(new String(key), 0.0);
            }

          }
          for (int j = 0; j < intDualVar.getSize(); j++) {
            String key = intDualVar.getPointValue(j);
            if (v.getValues().containsKey(key)) {
              double value = ((Double) v.getValue(key)) / cont;
              v.getValues().put(new String(key), value);
              } else {
              // v.getValues().put(new String(key), 0.0);
            }

          }
        }

        // // Smoothing node damage by max value.
        // for (int i = 0; i < vertices.size(); i++) {
        // Vertex v = vertices.get(i);
        // double cont = v.getFacesID().size();
        // for (int j = 0; j < damageVar.getSize(); j++) {
        // String key = damageVar.getPointValue(j);
        // if (v.getValues().containsKey(key)) {
        // double value = ((Double) v.getValue(key)) / cont;
        // v.getValues().put(new String(key), new Double(value));
        // } else {
        // v.getValues().put(new String(key), 0.0);
        // }
        //
        // }
        // }

      } // end of ElementListElement
    } catch (Exception e) {
      System.out.println("Error fill Elements list.");
    }

  }

  /**
   * The method fill a face through their vertices and the face id and put it in
   * the planar subdivision. Edges list of the face are filled, as well as the
   * half-Edges list and Loops list. At last the face is added in the model.
   * 
   * @param heModel data structure.
   * @param vertices The List of vertices of this face.
   * @param faceId The identification of this face.
   * @param solid heds.
   */
  public static void createFace(HalfEdgeDataStructure heModel, LinkedList<Vertex> vertices, String faceId, Solid solid) {
    LinkedList<Edge> edges = heModel.getEdgesList();

    int i;
    Edge edge;
    HalfEdge he;
    // a loop is created
    Loop loop = new Loop(faceId);
    // this for creates the edges and halfeEdges and add them to the model.
    for (i = 0; i < vertices.size(); i++) {
      // Check if the vertice was added. If it does, search the respective
      // vertex and put it
      // on the list.
      // If it doesn't just put it on the list.
      if (checkVertex(vertices.get(i), solid.getVerticesList())) {
        Vertex v = (searchVertex(vertices.get(i), solid.getVerticesList()));
        // this.addVertex(v);
        // Vertex v = this.verticesMap.get(vertices.get(i).getId());
        int cont = vertices.indexOf(vertices.get(i));
        vertices.remove(vertices.get(i));
        vertices.add(cont, v);
      } else {
        solid.getVerticesList().add(vertices.get(i));
      }
      // Starts creating the data structure
      if ((i + 1) == vertices.size()) {
        // A edge is create.
        edge = new Edge(vertices.get(i), vertices.getFirst());
        edge.getRightHalfEdge().setLoop(loop);
        edge.getLeftHalfEdge().setLoop(loop);
        // Check if the edge exist. If it does, search the respective
        // edge and put it on the
        // list.
        // If it doesn't create the edge and put it on the list.
        if (checkEdge(edge, solid.getEdgesList())) {
          edge = searchEdge(edge, solid.getEdgesList());
          he = new HalfEdge(vertices.get(i), loop, edge);
          // The halfEdegs are created and add in the loop list of
          // this face.
          loop.getHalfEdgeList().add(he);
        } else {
          he = new HalfEdge(vertices.get(i), loop, edge);
          loop.getHalfEdgeList().add(he);
          solid.getEdgesList().add(edge);
          edges.add(edge);
        }
      } else {
        edge = new Edge(vertices.get(i), vertices.get(i + 1));
        edge.getRightHalfEdge().setLoop(loop);
        edge.getLeftHalfEdge().setLoop(loop);
        if (checkEdge(edge, solid.getEdgesList())) {
          edge = searchEdge(edge, solid.getEdgesList());
          he = new HalfEdge(vertices.get(i), loop, edge);
          loop.getHalfEdgeList().add(he);
        } else {
          he = new HalfEdge(vertices.get(i), loop, edge);
          loop.getHalfEdgeList().add(he);
          solid.getEdgesList().add(edge);
          edges.add(edge);
        }
      }

    }
    Face face = new Face(faceId, loop);
    face.setPlanarSubdivision(solid);
    loop.setFace(face);
    solid.getFacesList().add(face);

    LinkedList<Face> faces = heModel.getFacesList();
    faces.add(face);
  }

  /**
   * Returns the vertex.
   * 
   * @param solid The heds.
   * @param id The vertex identification.
   * @return the specified vertex
   */
  public static Vertex getVertex(String id, Solid solid) {
    Vertex v = new Vertex();
    for (int i = 0; i < solid.getVerticesList().size(); i++) {
      if (id.equals((solid.getVerticesList().get(i)).getId())) {
        v = (solid.getVerticesList().get(i));
      }
    }
    return v;
  }

  /**
   * Returns the vertex.
   * 
   * @param vertices the vertices list.
   * @param id The vertex identification.
   * @return the specified vertex
   */
  public static Vertex getVertex(LinkedList<Vertex> vertices, String id) {
    Vertex v = null;
    for (int i = 0; i < vertices.size(); i++) {
      if (id.equals(vertices.get(i).getId())) {
        v = vertices.get(i);
      }
    }
    return v;
  }

  /**
   * The method check if a vertex exist in a linkedList. If they are equals
   * return true if are not return false.
   * 
   * @param vertex The vertex.
   * @param verticesList The linkedList
   * @return compare true or false.
   */
  public static boolean checkVertex(Vertex vertex, LinkedList<Vertex> verticesList) {
    boolean compare = false;
    ListIterator<Vertex> itr = verticesList.listIterator();
    while (itr.hasNext()) {
      Vertex v = itr.next();
      if (v.getId().equals(vertex.getId())) {
        return true;
      } else {
        continue;
      }
    }
    return compare;
  }

  /**
   * The method search in a linkedList a vertex equals to the vertex passed as
   * parameter.
   * 
   * @param vertex The vertex
   * @param verticesList The linkedList
   * @return The vertex founded
   */
  public static Vertex searchVertex(Vertex vertex, LinkedList<Vertex> verticesList) {
    Vertex v = new Vertex();
    ListIterator<Vertex> itr = verticesList.listIterator();
    while (itr.hasNext()) {
      v = itr.next();
      if (v.getId().equals(vertex.getId())) {
        return v;
      } else {
        continue;
      }
    }
    return null;
  }

  /**
   * The method check if an edges exist in a linkedlist. If they are equals
   * return true if are not return false.
   * 
   * @param edge The edge.
   * @param edgesList The linkedList.
   * @return compare true or false.
   */
  public static boolean checkEdge(Edge edge, LinkedList<Edge> edgesList) {
    boolean compare = false;
    ListIterator<Edge> itr = edgesList.listIterator();
    while (itr.hasNext()) {
      Edge ed = itr.next();
      if (ed.getVStart().getId().equals(edge.getVStart().getId()) && ed.getVEnd().getId().equals(edge.getVEnd().getId())) {
        return true;
      } else if (ed.getVStart().getId().equals(edge.getVEnd().getId()) && ed.getVEnd().getId().equals(edge.getVStart().getId())) {
        return true;
      } else {
        continue;
      }
    }
    return compare;
  }

  /**
   * The method search in a linkedList an edge equals to the edge passed as
   * parameter.
   * 
   * @param edge The edge.
   * @param edgesList The linkedList.
   * @return The edge founded.
   */
  public static Edge searchEdge(Edge edge, LinkedList<Edge> edgesList) {
    Edge edgeReturn = edge;
    ListIterator<Edge> itr = edgesList.listIterator();
    while (itr.hasNext()) {
      Edge ed = itr.next();
      if (ed.getVStart().getId().equals(edge.getVStart().getId()) && ed.getVEnd().getId().equals(edge.getVEnd().getId())) {
        edgeReturn = ed;
      } else if (ed.getVStart().getId().equals(edge.getVEnd().getId()) && ed.getVEnd().getId().equals(edge.getVStart().getId())) {
        edgeReturn = ed;
      }
    }
    return edgeReturn;
  }

}
