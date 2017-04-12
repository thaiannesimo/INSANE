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
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import org.apache.axiom.om.OMElement;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

/**
 * @author Samuel Silva Penna
 * 
 */
public class FillHedsFromElementLayersData {

  /**
   * @param heModel the half edge data structure of mesh
   * @param verticesMap auxiliar map.
   * @param elementListElement element list
   * @param ns namespace
   * @throws Exception e
   */
  @SuppressWarnings("unchecked")
  public static void fillElementsLayersListFromFile(HalfEdgeDataStructure heModel, HashMap<String, Vertex> verticesMap,
      OMElement elementListElement, String ns) throws Exception {
    // HalfEdgeDataStructure hemLayers = new HalfEdgeDataStructure();
    LinkedList<Solid> solids = heModel.getSolidsList();
    LinkedList<Vertex> vertices = heModel.getVerticesList();
    Solid solid;
    // Solid solidParent;
    String label = "";
    String info = "";
    ArrayList<String> incidence;
    StringPointValues intVar = new StringPointValues();
    StringPointValues intDualVar = new StringPointValues();
    try {
      String text;
      OMElement xmlElement;

      // Read "<ElementList ...>"
      if (!(elementListElement == null)) {

        Iterator<OMElement> elementListIter = elementListElement.getChildElements();
        while (elementListIter.hasNext()) {
          OMElement elementNode = elementListIter.next();
          label = elementNode.getAttributeValue(new QName(null, "label")).trim();

          // solidParent = heModel.getSolid(label);
          OMElement elementLayersListElement = elementNode.getFirstChildWithName(new QName(ns, "LayerList"));
          if (!(elementLayersListElement == null)) {

            Iterator<OMElement> layerListIter = elementLayersListElement.getChildElements();
            while (layerListIter.hasNext()) {
              OMElement elementLayerNode = layerListIter.next();
              label = elementLayerNode.getAttributeValue(new QName(null, "label")).trim();

              if (elementLayerNode.getAttribute(new QName(null, "info")) != null) {
                info = elementLayerNode.getAttributeValue(new QName(null, "info")).trim();
              }

              // Read "<Incidence ...>"
              incidence = new ArrayList<String>();
              xmlElement = elementLayerNode.getFirstChildWithName(new QName(ns, "Incidence"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                while (stk.hasMoreTokens()) {
                  incidence.add(stk.nextToken().trim());
                }
              } // end of Read "<Incidence ...>"

              // read each Element
              solid = new Solid(label);
              if (!(elementLayerNode == null) && (elementLayerNode.getLocalName().trim().equals("Layer"))) {
                xmlElement = elementLayerNode.getFirstChildWithName(new QName(ns, "Shape"));
                text = xmlElement.getText().trim();

                if (text.equals("L2")) {
                  solid.setValue("Shape", "L2");
                  LinkedList<Vertex> vList = new LinkedList<Vertex>();
                  for (int i = 0; i < incidence.size(); i++) {
                    Vertex v = verticesMap.get(incidence.get(i));
                    v.getFacesId().add(label);
                    vList.add(v);
                  }
                  createFace(heModel, vList, label, solid);
                } else if (text.equals("L3")) {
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

                } else if (text.equals("L4")) {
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
                } else {
                  throw new Exception("Invalid Element Class");
                }

                // Input info in solid HEDS
                if (info != "") {
                  solid.getValues().put("info", info);
                }

                // Read "<IntegrationOrder>"
                xmlElement = elementLayerNode.getFirstChildWithName(new QName(ns, "IntegrationOrder"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  int[] io = new int[stk.countTokens()];
                  int i = 0;
                  while (stk.hasMoreTokens()) {
                    io[i] = Integer.parseInt(stk.nextToken());
                    i++;
                  }
                  solid.setValue("IntegrationOrder" + "-" + label, io);
                } // end of Read "<IntegrationOrder>"

                // Read "<ConstitutiveModel>"
                xmlElement = elementLayerNode.getFirstChildWithName(new QName(ns, "ConstitutiveModel"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  solid.setValue("ConstitutiveModel", text);
                } // end of Read "<ConstitutiveModel>"

                // Read "<AnalysisModel ...>"
                xmlElement = elementLayerNode.getFirstChildWithName(new QName(ns, "AnalysisModel"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  solid.setValue("AnalysisModel", text);
                } // end of Read "<AnalysisModel>"

                // Read "<BondConstitutiveModel>"
                xmlElement = elementLayerNode.getFirstChildWithName(new QName(ns, "BondConstitutiveModel"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  solid.setValue("BondConstitutiveModel", text);
                } // end of Read "<BondConstitutiveModel>"

                // Read "<BondAnalysisModel ...>"
                xmlElement = elementLayerNode.getFirstChildWithName(new QName(ns, "BondAnalysisModel"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  solid.setValue("BondAnalysisModel", text);
                } // end of Read "<BondAnalysisModel>"

                intVar = new StringPointValues();
                intDualVar = new StringPointValues();

                // Read <LayerInternalValues>
                xmlElement = elementLayerNode.getFirstChildWithName(new QName(ns, "LayerInternalValues"));
                if (!(xmlElement == null)) {
                  Iterator<OMElement> elmLayerIntValIter = xmlElement.getChildElements();
                  while (elmLayerIntValIter.hasNext()) {
                    OMElement elmIntVal = elmLayerIntValIter.next();

                    // Read <IntVarLabels>
                    if (!(elmIntVal == null) && (elmIntVal.getLocalName().trim().equals("IntVarLabels"))) {
                      text = elmIntVal.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        intVar.addPointValue(stk.nextToken());
                      }
                    } // End of <IntVarLabels>

                    // Read <IntVarLabels>
                    if (!(elmIntVal == null) && (elmIntVal.getLocalName().trim().equals("DualIntVarLabels"))) {
                      text = elmIntVal.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        intDualVar.addPointValue(stk.nextToken());
                      }
                    } // End of <IntVarLabels>

                  }
                }

                // Read <ElementNodeValues>
                xmlElement = elementLayerNode.getFirstChildWithName(new QName(ns, "ElementLayerNodeValues"));
                if (!(xmlElement == null)) {
                  Iterator<OMElement> elmNodeValIter = xmlElement.getChildElements();
                  while (elmNodeValIter.hasNext()) {
                    OMElement elmNodeVal = elmNodeValIter.next();

                    // Read <ElmNode>
                    if (!(elmNodeVal == null) && (elmNodeVal.getLocalName().trim().equals("ElmLayerNode"))) {
                      Iterator<OMElement> elmNodeIter = elmNodeVal.getChildElements();
                      String nodeID = (elmNodeVal.getAttributeValue(new QName(null, "label"))).trim();

                      Vertex v = verticesMap.get(nodeID);

                      if (v.getValues().containsKey("cont")) {
                        int value = (Integer) v.getValue("cont") + 1;
                        v.getValues().put("cont", value);
                      } else {
                        v.getValues().put("cont", 1);
                      }

                      while (elmNodeIter.hasNext()) {
                        OMElement elmNode = elmNodeIter.next();
                        // Read <NodalStrains>
                        if (!(elmNode == null) && (elmNode.getLocalName().trim().equals("Nodal" + "Strains"))) {
                          text = elmNode.getText().trim();
                          StringTokenizer stk = new StringTokenizer(text, " ");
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
                        } // End of
                          // <NodalGeneralizedStrains>

                        // Read <NodalStresses>
                        if (!(elmNode == null) && (elmNode.getLocalName().trim().equals("Nodal" + "Stress"))) {
                          text = elmNode.getText().trim();
                          StringTokenizer stk = new StringTokenizer(text, " ");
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
                        } // End of <NodalStresses>

                      }
                    } // End of <ElmNode>

                  }
                } // end of Read "<ElementNodeValues>"

                // Read "<LayerDegenerations>"
                xmlElement = elementLayerNode.getFirstChildWithName(new QName(ns, "LayerDegenerations"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  solid.setValue("LayerDegenerations", text);
                } // end of Read "<LayerDegenerations>"

                // Read <ElmLayersDegenerationList>
                LinkedList<Vertex> gaussPoints = new LinkedList<Vertex>();
                xmlElement = elementLayerNode.getFirstChildWithName(new QName(ns, "ElmLayersDegenerationList"));
                if (!(xmlElement == null)) {
                  Iterator<OMElement> elmDGIter = xmlElement.getChildElements();

                  while (elmDGIter.hasNext()) {
                    OMElement elmDGVal = elmDGIter.next();

                    Vertex gaussPoint = new Vertex();
                    // Read <layerDegeneration>
                    if (!(elmDGVal == null) && (elmDGVal.getLocalName().trim().equals("layerDegeneration"))) {
                      Iterator<OMElement> dgIter = elmDGVal.getChildElements();

                      String gpID = label + "-" + (elmDGVal.getAttributeValue(new QName(null, "label"))).trim();
                      gaussPoint.setId(gpID);
                      while (dgIter.hasNext()) {
                        OMElement dgValue = dgIter.next();

                        // Read <IPCoord>
                        if (!(dgValue == null) && (dgValue.getLocalName().trim().equals("IPCoord"))) {
                          text = dgValue.getText().trim();
                          StringTokenizer stk = new StringTokenizer(text, " ");
                          double x = Double.parseDouble(stk.nextToken());
                          double y = Double.parseDouble(stk.nextToken());
                          double z = Double.parseDouble(stk.nextToken());
                          IPoint3d ipCoord = new IPoint3d(x, y, z);
                          gaussPoint.setCoords(ipCoord);
                        } // End of <IPCoord>

                        // Read <GeneralizedStrains>
                        if (!(dgValue == null) && (dgValue.getLocalName().trim().equals("LayerStrain"))) {
                          text = dgValue.getText().trim();
                          StringTokenizer stk = new StringTokenizer(text, " ");
                          int tokens = stk.countTokens();
                          for (int i = 0; i < tokens; i++) {
                            gaussPoint.setValue(intVar.getPointValue(i), Double.parseDouble(stk.nextToken()));
                          }
                        } // End of <GeneralizedStrains>

                        // Read <GeneralizedStresses>
                        if (!(dgValue == null) && (dgValue.getLocalName().trim().equals("LayerStress"))) {
                          text = dgValue.getText().trim();
                          StringTokenizer stk = new StringTokenizer(text, " ");
                          int tokens = stk.countTokens();
                          for (int i = 0; i < tokens; i++) {
                            gaussPoint.setValue(intDualVar.getPointValue(i), Double.parseDouble(stk.nextToken()));
                          }
                        } // End of
                          // <GeneralizedStresses>
                      }
                    } // End of <ElmDegeneration>
                    gaussPoints.add(gaussPoint);
                  }
                }
                solid.getValues().put("DegenerationsPoints", gaussPoints);
              } // end of each Element
              solids.add(solid);
            }
            heModel.setSolidsList(solids);
            // solidParent.setValue("LayersList", hemLayers);
          }
        }

        for (int i = 0; i < vertices.size(); i++) {
          Vertex v = vertices.get(i);
          double cont = v.getFacesId().size();
          for (int j = 0; j < intVar.getSize(); j++) {
            String key = intVar.getPointValue(j);
            if (v.getValues().containsKey(key)) {
              double value = ((Double) v.getValue(key)) / cont;
              v.getValues().put(new String(key), new Double(value));
              key = intDualVar.getPointValue(j);
              value = ((Double) v.getValue(key)) / cont;
              v.getValues().put(new String(key), new Double(value));
            }
          }
        }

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
   * @param planarSubdivision heds.
   */
  public static void createFace(HalfEdgeDataStructure heModel, LinkedList<Vertex> vertices, String faceId,
      Solid planarSubdivision) {
    LinkedList<Edge> edges = heModel.getEdgesList();
    LinkedList<Face> faces = heModel.getFacesList();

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
      if (checkVertex(vertices.get(i), planarSubdivision.getVerticesList())) {
        Vertex v = (searchVertex(vertices.get(i), planarSubdivision.getVerticesList()));
        // this.addVertex(v);
        // Vertex v = this.verticesMap.get(vertices.get(i).getId());
        int cont = vertices.indexOf(vertices.get(i));
        vertices.remove(vertices.get(i));
        vertices.add(cont, v);
      } else {
        planarSubdivision.getVerticesList().add(vertices.get(i));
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
        if (checkEdge(edge, planarSubdivision.getEdgesList())) {
          edge = searchEdge(edge, planarSubdivision.getEdgesList());
          he = new HalfEdge(vertices.get(i), loop, edge);
          // The halfEdegs are created and add in the loop list of
          // this face.
          loop.getHalfEdgeList().add(he);
        } else {
          he = new HalfEdge(vertices.get(i), loop, edge);
          loop.getHalfEdgeList().add(he);
          planarSubdivision.getEdgesList().add(edge);
          edges.add(edge);
        }
      } else {
        edge = new Edge(vertices.get(i), vertices.get(i + 1));
        edge.getRightHalfEdge().setLoop(loop);
        edge.getLeftHalfEdge().setLoop(loop);
        if (checkEdge(edge, planarSubdivision.getEdgesList())) {
          edge = searchEdge(edge, planarSubdivision.getEdgesList());
          he = new HalfEdge(vertices.get(i), loop, edge);
          loop.getHalfEdgeList().add(he);
        } else {
          he = new HalfEdge(vertices.get(i), loop, edge);
          loop.getHalfEdgeList().add(he);
          planarSubdivision.getEdgesList().add(edge);
          edges.add(edge);
        }
      }

    }
    Face face = new Face(faceId, loop);
    face.setPlanarSubdivision(planarSubdivision);
    loop.setFace(face);
    planarSubdivision.getFacesList().add(face);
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
      if (ed.getVStart().getId().equals(edge.getVStart().getId())
          && ed.getVEnd().getId().equals(edge.getVEnd().getId())) {
        return true;
      } else if (ed.getVStart().getId().equals(edge.getVEnd().getId())
          && ed.getVEnd().getId().equals(edge.getVStart().getId())) {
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
      if (ed.getVStart().getId().equals(edge.getVStart().getId())
          && ed.getVEnd().getId().equals(edge.getVEnd().getId())) {
        edgeReturn = ed;
      } else if (ed.getVStart().getId().equals(edge.getVEnd().getId())
          && ed.getVEnd().getId().equals(edge.getVStart().getId())) {
        edgeReturn = ed;
      }
    }
    return edgeReturn;
  }

}
