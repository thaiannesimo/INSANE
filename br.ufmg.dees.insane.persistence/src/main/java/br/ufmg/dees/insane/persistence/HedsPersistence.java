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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructFace;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.CreateHole;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.L3Curve;
import br.ufmg.dees.insane.util.geometry.L4Curve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

import org.apache.axiom.om.OMAbstractFactory;
import org.apache.axiom.om.OMDocument;
import org.apache.axiom.om.OMElement;
import org.apache.axiom.om.OMFactory;
import org.apache.axiom.om.OMNamespace;
import org.apache.axiom.om.impl.builder.StAXOMBuilder;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.StringTokenizer;

import javax.swing.JOptionPane;
import javax.xml.namespace.QName;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamWriter;

import javanet.staxutils.StaxUtilsXMLOutputFactory;

/**
 * A class representing PersistenceAsXML using XML Schema for validation and
 * Axiom (Axis2) to handle XML files.
 * 
 * The Class ValidateSAXStream, validates the XML file against the Insane XML
 * Schema
 * 
 * @author Neves, Gabriel & Procopio, Carlos & Amorim, Maria & Sales, Gabriel &
 *         Dolabela, Mateus & Bernis, Anna.
 * @since 2015
 */

public class HedsPersistence implements Serializable {

  private static final long serialVersionUID = 1L;

  private static HalfEdgeDataStructure heds;
  private String path;
  private String name;
  private HashMap<String, Vertex> verticesMap = new HashMap<String, Vertex>();
  private HashMap<String, Edge> edgesMap = new HashMap<String, Edge>();
  private String extension = ".xml";
  private HalfEdgeDataStructure originalHeds = null;

  /** creating the axiom factory. */
  private static OMFactory fac;

  /** creating a namespace. */
  private static OMNamespace omNs;

  /** Creating root element "Model". */
  private static OMElement elmModel;

  /** Creating root element "Insane". */
  private static OMElement root;

  /** The OMElement (root xml element=insane) which will be serialized. */
  private static OMElement docOutput;

  /**
   * Default Constructor.
   */

  public HedsPersistence() {
  }

  /**
   * Constructor.
   * 
   * @param heds the dataStructure
   * @param path the name of the file
   */
  public HedsPersistence(HalfEdgeDataStructure heds, String path) {
    super();
    this.heds = heds;
    this.path = path;
  }

  /**
   * @return The dataStructure of this application.
   */

  public HalfEdgeDataStructure getDataStructure() {
    return heds;
  }

  /**
   * @param oheds The original dataStructure of this application before applied
   *          the mesh command.
   */

  public void setOriginalHeds(HalfEdgeDataStructure oheds) {
    this.originalHeds = oheds;
  }

  /**
   * @return the fileName
   */

  public String getFileName() {
    return path;
  }

  /**
   * @param fileName the fileName to set
   */

  public void setFileName(String fileName) {
    this.path = fileName;
  }

  /**
   * @param name the fileName to set
   */

  public void setName(String name) {
    this.name = name;
  }

  /**
   * Initialize this persistence.
   */

  private void init() {

    // creating the axiom factory
    fac = OMAbstractFactory.getOMFactory();

    // creating a namespace
    omNs = fac.createOMNamespace("http://www.dees.ufmg.br", "");

    // Creating root element "InsaneHEDS"
    root = fac.createOMElement("InsaneHEDS", "http://www.dees.ufmg.br", null);
    root.declareNamespace(omNs);
    root.declareNamespace("http://www.w3.org/2001/XMLSchema-instance", "xsi");
    root.addAttribute("xsi:schemaLocation", "http://www.dees.ufmg.br insaneHEDS.xsd", null);

    // Creating root element "DataStructure"
    elmModel = fac.createOMElement("DataStructure", "http://www.dees.ufmg.br", null);
    elmModel.addAttribute("name", name, null);
    root.addChild(elmModel);
    docOutput = root;
  }

  /**
   * Initialize this persistence.
   */

  private void initDegeneration() {

    // creating the axiom factory
    fac = OMAbstractFactory.getOMFactory();

    // creating a namespace
    omNs = fac.createOMNamespace("http://www.dees.ufmg.br", "");

    // Creating root element "Insane"
    root = fac.createOMElement("Insane", "http://www.dees.ufmg.br", null);
    root.declareNamespace(omNs);
    root.declareNamespace("http://www.w3.org/2001/XMLSchema-instance", "xsi");
    root.addAttribute("xsi:schemaLocation", "http://www.dees.ufmg.br insane.xsd", null);

    // Creating root element "Model"
    elmModel = fac.createOMElement("Model", "http://www.dees.ufmg.br", null);
    elmModel.addAttribute("class", "Discretized Cross Section", null);
    root.addChild(elmModel);
    docOutput = root;
  }

  /**
   * This method fills a XML file with cross section data.
   * 
   * @param heds The data structure.
   */

  private void fillFileFromHEDS(HalfEdgeDataStructure heds) {

    // Creating format
    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    fmt.applyPattern("0.000E00");

    OMElement elmVertexList = fac.createOMElement("VertexList", "http://www.dees.ufmg.br", null);
    OMElement elmEdgesList = fac.createOMElement("EdgeList", "http://www.dees.ufmg.br", null);
    OMElement elmFacesList = fac.createOMElement("FaceList", "http://www.dees.ufmg.br", null);
    // OMElement elmSolidList = fac.createOMElement("SolidList",
    // "http://www.dees.ufmg.br", null);

    for (int i = 0; i < heds.getVerticesList().size(); i++) {
      Vertex vertex = (Vertex) heds.getVerticesList().get(i);
      String label = heds.getVerticesList().get(i).getId();

      // Creating elements "Vertex"
      OMElement elmVertex = fac.createOMElement("Vertex", "http://www.dees.ufmg.br", null);
      elmVertex.addAttribute("label", "" + label, null);

      OMElement elmCoord = fac.createOMElement("Coord", "http://www.dees.ufmg.br", null);
      elmCoord.setText(String.valueOf(fmt.format(vertex.getCoords().getX())) + " "
          + (String.valueOf(fmt.format(vertex.getCoords().getY()))) + " "
          + (String.valueOf(fmt.format(vertex.getCoords().getZ()))));
      elmVertex.addChild(elmCoord);
      elmVertexList.addChild(elmVertex);
    }

    // Checks the edge`s shape
    for (int i = 0; i < heds.getEdgesList().size(); i++) {
      Edge edge = (Edge) heds.getEdgesList().get(i);
      String label = edge.getId();
      String shape = edge.toString();
      Vertex vS = edge.getVStart();
      Vertex vE = edge.getVEnd();
      String incidence = "";

      if (edge.getShapeCurve() == null) {
        incidence = vS.getId() + " " + vE.getId();
        shape = "Edge";
      } else if (edge.getShapeCurve() instanceof Circle) {
        Vertex vC = edge.getCenter();
        incidence = vS.getId() + " " + vE.getId() + " " + vC.getId();
        shape = "Circle";
      } else if (edge.getShapeCurve() instanceof Arc) {
        Vertex vC = edge.getCenter();
        incidence = vS.getId() + " " + vE.getId() + " " + vC.getId();
        shape = "Arc";
      } else if (edge.getShapeCurve() instanceof L3Curve) {
        Vertex vCtrl1 = edge.getCenter();
        incidence = vS.getId() + " " + vE.getId() + " " + vCtrl1.getId();
        shape = "L3Curve";
      } else if (edge.getShapeCurve() instanceof QuadraticCurve) {
        Vertex vCtrl1 = edge.getControl1();
        incidence = vS.getId() + " " + vE.getId() + " " + vCtrl1.getId();
        shape = "QuadraticCurve";
      } else if (edge.getShapeCurve() instanceof CubicCurve) {
        Vertex vCtrl1 = edge.getControl1();
        Vertex vCtrl2 = edge.getControl2();
        incidence = vS.getId() + " " + vE.getId() + " " + vCtrl1.getId() + " " + vCtrl2.getId();
        shape = "CubicCurve";
      } else if (edge.getShapeCurve() instanceof L4Curve) {
        Vertex vCtrl1 = edge.getControl1();
        Vertex vCtrl2 = edge.getControl2();
        incidence = vS.getId() + " " + vE.getId() + " " + vCtrl1.getId() + " " + vCtrl2.getId();
        shape = "L4Curve";
      }

      // Creating elements "Edge"
      OMElement elmEdge = fac.createOMElement("Edge", "http://www.dees.ufmg.br", null);
      OMElement elmIncidence = fac.createOMElement("VertexIncidence", "http://www.dees.ufmg.br", null);
      OMElement elmShape = fac.createOMElement("Shape", "http://www.dees.ufmg.br", null);
      elmIncidence.setText(incidence);
      elmEdge.addAttribute("label", "" + label, null);
      elmShape.setText(shape);
      elmEdge.addChild(elmIncidence);
      elmEdge.addChild(elmShape);
      elmEdgesList.addChild(elmEdge);
    }

    for (int i = 0; i < heds.getFacesList().size(); i++) {
      Face face = (Face) heds.getFacesList().get(i);
      String label = heds.getFacesList().get(i).getId();

      String facesIncidence = "";
      String auxFacesIncidence;

      LinkedList<Edge> edgesForHoleList = new LinkedList<Edge>();

      // Gets the loop of the original face
      for (int countHELSize = 0; countHELSize < face.getLoopList().get(0).getHalfEdgeList().size(); countHELSize++) {
        auxFacesIncidence = face.getLoopList().get(0).getHalfEdgeList().get(countHELSize).getEdge().getId();

        if (face.getLoopList().get(0).getHalfEdgeList().get(countHELSize).getEdge().getShapeCurve() instanceof Circle) {
          facesIncidence = " " + auxFacesIncidence;
        } else {
          facesIncidence = facesIncidence + " " + auxFacesIncidence;
        }
      }
      facesIncidence = facesIncidence.substring(1, facesIncidence.length()); // Deletes
                                                                             // the
                                                                             // initial
                                                                             // space.

      // Creating elements "Face"
      OMElement elmFace = fac.createOMElement("Face", "http://www.dees.ufmg.br", null);
      OMElement elmIncidence = fac.createOMElement("EdgeIncidence", "http://www.dees.ufmg.br", null);
      elmIncidence.setText(facesIncidence);
      elmFace.addAttribute("label", "" + label, null);
      elmFace.addChild(elmIncidence);
      elmFacesList.addChild(elmFace);

      // Gets the loops for the associated holes if existent
      for (int countLoopList = 1; countLoopList < face.getLoopList().size(); countLoopList++) {
        String incidenceEdgesHole = "";

        for (int countHELSize = 0; countHELSize < face.getLoopList().get(countLoopList).getHalfEdgeList()
            .size(); countHELSize++) {
          Edge e = face.getLoopList().get(countLoopList).getHalfEdgeList().get(countHELSize).getEdge();

          if (!edgesForHoleList.contains(e)) {
            edgesForHoleList.add(e);

            if (e.getShapeCurve() instanceof Circle) {
              incidenceEdgesHole = " " + e.getId();
            } else {
              incidenceEdgesHole = incidenceEdgesHole + " " + e.getId();
            }
          }
        }
        incidenceEdgesHole = incidenceEdgesHole.substring(1, incidenceEdgesHole.length()); // Deletes
                                                                                           // the
                                                                                           // initial
                                                                                           // space.

        // Creating elements "Hole"
        OMElement elmHole = fac.createOMElement("Hole", "http://www.dees.ufmg.br", null);
        elmHole.setText(incidenceEdgesHole);
        elmFace.addChild(elmHole);
      }
    }

    // Creating elements "Solid"
    // OMElement elmSolid = fac.createOMElement("Solid",
    // "http://www.dees.ufmg.br", null);
    //
    // OMElement elmIncidence = fac.createOMElement("FaceIncidence",
    // "http://www.dees.ufmg.br", null);
    // elmSolid.addChild(elmIncidence);
    // elmSolidList.addChild(elmSolid);

    elmModel.addChild(elmVertexList);
    elmModel.addChild(elmEdgesList);
    elmModel.addChild(elmFacesList);
    // elmModel.addChild(elmSolidList);

    docOutput = root;
  }

  /**
   * Serializes the root OMElement into a XML file.
   * 
   * @param resultFile The name of the output file.
   */

  private void serializeTreeIntoXMLDocument(String resultFile) {
    try {
      // preparing to write the file
      OutputStream os = new FileOutputStream(resultFile);
      JOptionPane savingWarn = new JOptionPane();

      // setting output properties (indentation and so on...)
      XMLOutputFactory factory = new StaxUtilsXMLOutputFactory(XMLOutputFactory.newInstance());
      factory.setProperty(StaxUtilsXMLOutputFactory.INDENTING, Boolean.TRUE);
      XMLStreamWriter writer = factory.createXMLStreamWriter(os);

      // creating a factory
      OMFactory fac = OMAbstractFactory.getOMFactory();

      // creating a new documentElement
      OMDocument doc = fac.createOMDocument();

      // filling the document (xml header)
      doc.setXMLVersion("1.0");
      // doc.setCharsetEncoding("UTF-8");
      doc.setOMDocumentElement(docOutput);

      // write the xml headers
      doc.serialize(os);
      os.write("\n".getBytes());
      // write the root element
      doc.getOMDocumentElement().serializeAndConsume(writer);

      // close the file
      os.flush();
      os.close();

      int i = savingWarn.CLOSED_OPTION;
    } catch (Exception e) {
      System.out.println("Problem serializing The Insane OMElement ");
      System.out.println(e.getLocalizedMessage());
      System.exit(1);
    }
  } // end of serializeTreeIntoXMLDocument

  /**
   * This method fills a degeneration XML file with cross section data.
   * 
   * @param heds The data structure.
   */

  private void fillDegenerationFileFromHEDS(HalfEdgeDataStructure heds) {

    // Creating format
    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);

    OMElement elmDegeneration = fac.createOMElement("Degeneration", "http://www.dees.ufmg.br", null);

    for (int i = 0; i < heds.getFacesList().size(); i++) {

      IPoint3d baricenter;
      double area;

      try {
        baricenter = (IPoint3d) heds.getFacesList().get(i).getValue("baricenter");
        area = (Double) heds.getFacesList().get(i).getValue("area");

      } catch (Exception e) {
        baricenter = new IPoint3d(0, 0, 0);
        area = 0;
      }

      int label = i + 1;

      // Creating elements "DegenerationPoint"
      OMElement elmDegenerationPoint = fac.createOMElement("DegenerationPoint", "http://www.dees.ufmg.br", null);
      elmDegenerationPoint.addAttribute("SectionCoord",
          "" + (String.valueOf(fmt.format(baricenter.getX()))) + " " + (String.valueOf(fmt.format(baricenter.getY()))),
          null);
      elmDegenerationPoint.addAttribute("label", "" + label, null);
      elmDegeneration.addChild(elmDegenerationPoint);

      // Creating elements "Area"
      OMElement elmPointArea = fac.createOMElement("Area", "http://www.dees.ufmg.br", null);
      elmPointArea.addChild(fac.createOMText(String.valueOf(fmt.format(area)) + " " + 1));
      elmDegenerationPoint.addChild(elmPointArea);
    }

    elmModel.addChild(elmDegeneration);
    docOutput = root;
  }

  /**
   * This method creates the file.
   */

  public void fillFile() {

    init();
    File newdirPath = new File(path);
    fillFileFromHEDS(heds);
    serializeTreeIntoXMLDocument(newdirPath.getAbsolutePath() + extension);

  }

  /**
   * This method creates the file of the degeneration.
   */

  public void fillDegenerationFile() {

    initDegeneration();
    File newdirPath = new File(path);
    fillDegenerationFileFromHEDS(heds);
    serializeTreeIntoXMLDocument(newdirPath.getAbsolutePath() + extension);
  }

  /**
   * This method creates the file for the original data structure.
   */

  public void fillOriginalFile() {
    try {
      init();
      File newdirPath = new File(path + " (original geometry)");
      fillFileFromHEDS(originalHeds);
      serializeTreeIntoXMLDocument(newdirPath.getAbsolutePath() + extension);
    } catch (Exception e) {
      // TODO: handle exception
    }
  }

  /**
   * @param newdirPath file which contains the dataStructure.
   * @return Returns the HalfEdgeDataStructure
   */

  public HalfEdgeDataStructure fillInsaneFromFile(File newdirPath) {

    heds = new HalfEdgeDataStructure();

    try {

      OMElement root = readXmlFile(newdirPath.getAbsolutePath());
      String ns = root.getNamespace().getNamespaceURI();

      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "DataStructure"));

      OMElement vertexListElement = modelElement.getFirstChildWithName(new QName(ns, "VertexList"));
      fillVertexListFromFile(vertexListElement, this.verticesMap, ns);

      OMElement edgeListElement = modelElement.getFirstChildWithName(new QName(ns, "EdgeList"));
      fillEdgeListFromFile(edgeListElement, this.verticesMap, this.edgesMap, ns);

      OMElement faceListElement = modelElement.getFirstChildWithName(new QName(ns, "FaceList"));
      fillFaceListFromFile(faceListElement, this.edgesMap, ns);

    } catch (Exception e) {
    }

    return heds;
  }

  /**
   * This method fills the vertex list.
   * 
   * @param vertexListElement tag.
   * @param verticesMap auxiliar map.
   * @param ns namespace.
   */

  @SuppressWarnings("unchecked")
  public static void fillVertexListFromFile(OMElement vertexListElement, HashMap<String, Vertex> verticesMap,
      String ns) {

    String text;
    IPoint3d coord;
    OMElement xmlElement;

    // Read <VertexList>
    if (!(vertexListElement == null)) {
      Iterator<Vertex> vertexListIter = vertexListElement.getChildElements();
      LinkedList<Vertex> vertices = heds.getVerticesList();
      while (vertexListIter.hasNext()) {
        OMElement isVertex = (OMElement) vertexListIter.next();
        // read each vertex
        if (!(isVertex == null) && (isVertex.getLocalName().trim().equals("Vertex"))) {
          Vertex vertex = new Vertex();
          vertex.setId((isVertex.getAttributeValue(new QName(null, "label"))).trim());
          // Each vertex has "Coord"
          // Read "<Coord>"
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
            vertices.add(vertex);
            verticesMap.put(vertex.getId(), vertex);
          } // end of Read "<Coord>"
        }
      } // end of read each vertex.
    } // end of read vertex list.
  }

  /**
   * This method fills the edge list.
   * 
   * @param edgeListElement tag.
   * @param verticesMap auxiliar map.
   * @param edgesMap auxiliar map.
   * @param ns namespace.
   */

  @SuppressWarnings("unchecked")
  public static void fillEdgeListFromFile(OMElement edgeListElement, HashMap<String, Vertex> verticesMap,
      HashMap<String, Edge> edgesMap, String ns) {

    ConstructEdge opME = new ConstructEdge(heds);
    String text;
    OMElement xmlElement;
    OMElement xmlElementShape;

    // Read <EdgesList>
    if (!(edgeListElement == null)) {
      Iterator<Edge> edgeListIter = edgeListElement.getChildElements();
      while (edgeListIter.hasNext()) {
        OMElement isEdge = (OMElement) edgeListIter.next();
        // read each edge
        if (!(isEdge == null) && (isEdge.getLocalName().trim().equals("Edge"))) {
          String label = (isEdge.getAttributeValue(new QName(null, "label"))).trim();
          // Each edge has "Incidence"
          // Read "<Incidence>"
          xmlElement = isEdge.getFirstChildWithName(new QName(ns, "VertexIncidence"));
          xmlElementShape = isEdge.getFirstChildWithName(new QName(ns, "Shape"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            String shape = xmlElementShape.getText().trim();
            StringTokenizer stk = new StringTokenizer(text, " \t\n\r");

            if (shape.equals("Edge")) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());

              opME.addEdge(start, end, label);
              edgesMap.put(label, opME.getEdge());

            } else if (shape.equals("Circle")) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex center = verticesMap.get(stk.nextToken());
              center.setCtrlVertex(true);

              Circle circle = new Circle(center.getCoords(), start.getCoords());
              opME.addEdge(start, end, center, circle, label);

              edgesMap.put(label, opME.getEdge());

            } else if (shape.equals("Arc")) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex center = verticesMap.get(stk.nextToken());
              IPoint3d iP3D = new IPoint3d(center.getCoords().getX() + 15.0, center.getCoords().getY(),
                  center.getCoords().getZ());
              center.setCtrlVertex(true);

              Arc arc = new Arc(center.getCoords(), start.getCoords(), end.getCoords(), iP3D);
              opME.addEdge(start, end, center, arc, label);
              edgesMap.put(label, opME.getEdge());

            } else if (shape.equals("L3Curve")) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex ctrl = verticesMap.get(stk.nextToken());
              ctrl.setCtrlVertex(true);

              L3Curve l3curve = new L3Curve(start.getCoords(), ctrl.getCoords(), end.getCoords());
              opME.addEdge(start, end, ctrl, l3curve, label);
              edgesMap.put(label, opME.getEdge());

            } else if (shape.equals("QuadraticCurve")) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex ctrl = verticesMap.get(stk.nextToken());
              ctrl.setCtrlVertex(true);

              QuadraticCurve qcurve = new QuadraticCurve(start.getCoords(), ctrl.getCoords(), end.getCoords());
              opME.addEdge(start, end, ctrl, null, qcurve, label);
              edgesMap.put(label, opME.getEdge());

            } else if (shape.equals("L4Curve")) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex ctrl1 = verticesMap.get(stk.nextToken());
              Vertex ctrl2 = verticesMap.get(stk.nextToken());
              ctrl1.setCtrlVertex(true);
              ctrl2.setCtrlVertex(true);

              L4Curve l4curve = new L4Curve(start.getCoords(), ctrl1.getCoords(), ctrl2.getCoords(), end.getCoords());
              opME.addEdge(start, end, ctrl1, ctrl2, l4curve, label);
              edgesMap.put(label, opME.getEdge());

            } else if (shape.equals("CubicCurve")) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex ctrl1 = verticesMap.get(stk.nextToken());
              Vertex ctrl2 = verticesMap.get(stk.nextToken());
              ctrl1.setCtrlVertex(true);
              ctrl2.setCtrlVertex(true);

              CubicCurve cubiccurve = new CubicCurve(start.getCoords(), ctrl1.getCoords(), ctrl2.getCoords(),
                  end.getCoords());
              opME.addEdge(start, end, ctrl1, ctrl2, cubiccurve, label);
              edgesMap.put(label, opME.getEdge());

            }
          } // end of Read "<Incidence>"
        }
      } // end of read each edge
    } // end of read edges list.
  }

  /**
   * This method fills the face list.
   * 
   * @param faceListElement tag.
   * @param edgesMap auxiliar map.
   * @param ns namespace.
   */
  @SuppressWarnings("unchecked")
  public static void fillFaceListFromFile(OMElement faceListElement, HashMap<String, Edge> edgesMap, String ns) {

    ConstructFace opMF = new ConstructFace(heds);
    String text;
    OMElement xmlElement;
    OMElement xmlElementHole;

    if (!(faceListElement == null)) {
      Iterator<Face> faceListIter = faceListElement.getChildElements();
      while (faceListIter.hasNext()) {
        OMElement isFace = (OMElement) faceListIter.next();
        // read each face
        if (!(isFace == null) && (isFace.getLocalName().trim().equals("Face"))) {
          // Face face = new Face();
          // face.setId((isFace.getAttributeValue(new QName(null,
          // "label"))).trim());

          // Each face has "Incidence"
          // Read "<Incidence>"
          xmlElement = isFace.getFirstChildWithName(new QName(ns, "EdgeIncidence"));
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
              opMF.addCircularFace(edge);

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
              opMF.addFace(hEdgesOriginalFaceList);
            }
            // end of Read "<Incidence>"

            // Read "<Hole>"
            Iterator<Edge> holeChildren = isFace.getChildrenWithName(new QName(ns, "Hole"));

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
                  opMF.addFace(holeHEdgesList);
                  Face faceHole = heds.getFacesList().getLast();

                  // Kills the internal face and creates the hole on the
                  // original face
                  CreateHole opKFME = new CreateHole(heds);
                  opKFME.makeHole(originalFace, faceHole);

                } else {

                  String auxEdgeString = ltk.nextToken();
                  Edge edge = edgesMap.get(auxEdgeString);

                  // Kills the internal face and creates the hole on the
                  // original face
                  CreateHole opKFME = new CreateHole(heds);
                  opKFME.makeCircularHole(originalFace, edge);

                }
              }
            } // end of read each hole.
          }
        }
      } // end read each face.
    } // end of read faces list.
  }

  /**
   * Reads the root element from a xml file.
   * 
   * @param filename The File Name that will be read
   * @return The xml file root element - an Axiom OMElement object
   * @throws Exception An Exception can be thrown
   */

  public static OMElement readXmlFile(String filename) throws Exception {
    // create the parser
    XMLStreamReader parser;
    try {
      // Validates The XML file
      String validationMsg = ValidateSaxStream.validateXmlHEDS("file:///" + filename);
      if (validationMsg.startsWith("Not validated!")) {
        throw new Exception(validationMsg);
      }
      parser = XMLInputFactory.newInstance().createXMLStreamReader(new FileInputStream(filename));

      // create the builder
      StAXOMBuilder builder = new StAXOMBuilder(parser);
      // todo: discover how to use schema with this parser
      // load a W3C XML Schema Schema schema = schemaFac.newSchema(new
      // File("myschema.xsd"));

      // create the document element to send to the webservice (read from
      // the file)!
      OMElement elem = builder.getDocumentElement();
      // docElement=builder.getDocument();
      return elem;
    } catch (Exception e) {
      throw new Exception(e.getLocalizedMessage());
    }
  } // end of readXmlFile

  public String getExtension() {
    return extension;
  }

  public void setExtension(String extension) {
    this.extension = extension;
  }
}