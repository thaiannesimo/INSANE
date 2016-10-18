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

import br.ufmg.dees.insane.persistence.pdfreport.PdfReportTools;
import br.ufmg.dees.insane.util.diagrams.BarDiagrams;
import br.ufmg.dees.insane.util.diagrams.SectionProperties;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.plotmodel.ISequence;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValueArray;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.scalarfunction.Increment;

import org.apache.axiom.om.OMElement;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

/**
 * A class to construct force and displacement diagrams from XML file data.
 * 
 * @author Pitangueira, Roque
 * @since 15.05.2011
 * @version 1.0
 * @see IVector, PointValues, PointValueArray, OMElement
 *
 */
public class BarDiagramsFromXml {

  /**
   * The XML file.
   */
  private String xmlFile = null;
  private IMatrix rotationMatrix = null;

  /**
   * Constructs a instance.
   * 
   * @param xmlFile The xml file
   */
  public BarDiagramsFromXml(String xmlFile) {
    super();
    this.xmlFile = xmlFile;
  }

  /**
   * @return the xmlFile
   */
  public String getXmlFile() {
    return xmlFile;
  }

  /**
   * @param xmlFile the xmlFile to set
   */
  public void setXmlFile(String xmlFile) {
    this.xmlFile = xmlFile;
  }

  /**
   * Returns a bar deformed shape.
   * 
   * @param bar The bar label
   * @param displacementDiagrams The displacement diagrams.
   * @return A bar deformed shape.
   */
  public Increment getDeformedShape(String bar, HashMap<String, ISequence> displacementDiagrams) {
    Increment deformedShape = null;
    try {
      OMElement root = PdfReportTools.readXmlFile(this.xmlFile);
      String ns = root.getNamespace().getNamespaceURI();
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      // Read "<ElementList ...>"
      OMElement barListElement = modelElement.getFirstChildWithName(new QName(ns, "ElementList"));
      OMElement barElement = this.getOneBarFromXML(bar, barListElement);
      String analysisModel = barElement.getFirstChildWithName(new QName(ns, "AnalysisModel")).getText().trim();
      BarDiagrams barDiagram = BarDiagrams.createInstance(analysisModel);
      deformedShape = barDiagram.getDeformedShape(displacementDiagrams);
    } catch (Exception e) {
      System.out.println(
          "Error in BarDiagramsFromXML->getDeformedShape(String bar, HashMap<String, ArrayList<IPoint3d>> displacementDiagrams)");
    }
    return deformedShape;
  }

  /**
   * Returns a bar displacement Diagrams.
   * 
   * @param bar The label of the bar
   * @param forceDiagrams The force diagrams
   * @return A bar displacement Diagrams
   */
  public HashMap<String, ISequence> getDisplacementDiagram(String bar, HashMap<String, ISequence> forceDiagrams) {
    HashMap<String, ISequence> dispDriagram = null;
    try {
      OMElement root = PdfReportTools.readXmlFile(this.xmlFile);
      String ns = root.getNamespace().getNamespaceURI();
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      // Read "<ElementList ...>"
      OMElement barListElement = modelElement.getFirstChildWithName(new QName(ns, "ElementList"));
      OMElement barElement = this.getOneBarFromXML(bar, barListElement);
      String analysisModel = barElement.getFirstChildWithName(new QName(ns, "AnalysisModel")).getText().trim();
      // get nodes as string
      String incidence = barElement.getFirstChildWithName(new QName(ns, "Incidence")).getText().trim();
      StringTokenizer stk = new StringTokenizer(incidence);
      String initialNode = stk.nextToken();
      String finalNode = stk.nextToken();

      OMElement nodeListElement = modelElement.getFirstChildWithName(new QName(ns, "NodeList"));
      OMElement iNode = this.getOneNodeFromXML(initialNode, nodeListElement);
      OMElement fNode = this.getOneNodeFromXML(finalNode, nodeListElement);

      // get initial node coordinates
      String sin = iNode.getFirstChildWithName(new QName(ns, "Coord")).getText().trim();
      IPoint3d iNodePoint = this.getNodeCoord(sin);

      // get final node coordinates
      String sfn = fNode.getFirstChildWithName(new QName(ns, "Coord")).getText().trim();
      IPoint3d fNodePoint = this.getNodeCoord(sfn);

      // Create an instance of BarDiagram
      BarDiagrams barDiagram = BarDiagrams.createInstance(analysisModel);
      barDiagram.setInitialPoint(iNodePoint);
      barDiagram.setFinalPoint(fNodePoint);

      // get displacements at the initial node
      OMElement dispINode = iNode.getFirstChildWithName(new QName(ns, "NodeValues"));
      String sDispINode = dispINode.getFirstChildWithName(new QName(ns, "Displacements")).getText().trim();
      // get displacements at the final node
      OMElement dispFNode = fNode.getFirstChildWithName(new QName(ns, "NodeValues"));
      String sDispFNode = dispFNode.getFirstChildWithName(new QName(ns, "Displacements")).getText().trim();

      String[] dispElem = new String[2];
      dispElem[0] = sDispINode;
      dispElem[1] = sDispFNode;

      IVector dispVector = this.getVectorFromString(dispElem);

      // get Cross section properties
      String sectionlabel = barElement.getFirstChildWithName(new QName(ns, "ElmDegenerations")).getText().trim();
      OMElement sectionsElement = modelElement.getFirstChildWithName(new QName(ns, "DegenerationList"));
      ArrayList<OMElement> sectionListElement = this.getAllPrescribedSectionFromXML(sectionsElement);
      OMElement sectionElement = this.getOMElementByLabel(sectionlabel, sectionListElement);

      // get Material properties
      String materialLabel = sectionElement.getFirstChildWithName(new QName(ns, "CSMaterial")).getText().trim();
      OMElement materialsElement = modelElement.getFirstChildWithName(new QName(ns, "MaterialList"));
      ArrayList<OMElement> materialListElement = this.getAllElasticMaterialFromXML(materialsElement);
      OMElement materialElement = this.getOMElementByLabel(materialLabel, materialListElement);

      // creates a instance of SectionProperties
      OMElement elasticity = materialElement.getFirstChildWithName(new QName(ns, "Elasticity"));
      double e = 1.0;
      if (!(elasticity == null)) {
        e = Double.parseDouble(elasticity.getText().trim());
      }
      OMElement shearModulus = materialElement.getFirstChildWithName(new QName(ns, "ShearModulus"));
      double g = 1.0;
      if (!(shearModulus == null)) {
        g = Double.parseDouble(shearModulus.getText().trim());
      }
      OMElement area = sectionElement.getFirstChildWithName(new QName(ns, "Area"));
      double a = 1.0;
      if (!(area == null)) {
        a = Double.parseDouble(area.getText().trim());
      }
      OMElement ix = sectionElement.getFirstChildWithName(new QName(ns, "Ix"));
      double dix = 1.0;
      if (!(ix == null)) {
        dix = Double.parseDouble(ix.getText().trim());
      }
      OMElement iy = sectionElement.getFirstChildWithName(new QName(ns, "Iy"));
      double diy = 1.0;
      if (!(iy == null)) {
        diy = Double.parseDouble(iy.getText().trim());
      }
      OMElement iz = sectionElement.getFirstChildWithName(new QName(ns, "Iz"));
      double diz = 1.0;
      if (!(iz == null)) {
        diz = Double.parseDouble(iz.getText().trim());
      }
      SectionProperties secProperties = new SectionProperties(a, dix, diy, diz, e, g);

      dispDriagram = barDiagram.getDisplacementDiagrams(forceDiagrams, dispVector, secProperties);
    } catch (Exception e) {
      System.out.println(
          "Error in BarDiagramsFromXML->getDisplacementDiagram(String bar, HashMap<String, ArrayList<IPoint3d>> forceDiagrams): "
              + e.getMessage());
    }
    return dispDriagram;
  }

  /**
   * 
   * Returns a bar Force Diagrams into a hash.
   * 
   * @param bar The label of the bar
   * @param inc The precision of the diagram related to the bar length (in
   *          percent)
   * @return the bar Force Diagrams.
   */
  public HashMap<String, ISequence> getForceDiagram(String bar, double inc) {
    HashMap<String, ISequence> aBarForceDiagrams = null;
    try {
      OMElement root = PdfReportTools.readXmlFile(this.xmlFile);
      String ns = root.getNamespace().getNamespaceURI();
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      // Read "<ElementList ...>"
      OMElement barListElement = modelElement.getFirstChildWithName(new QName(ns, "ElementList"));
      OMElement barElement = this.getOneBarFromXML(bar, barListElement);
      String analysisModel = barElement.getFirstChildWithName(new QName(ns, "AnalysisModel")).getText().trim();
      // get nodes as string
      String incidence = barElement.getFirstChildWithName(new QName(ns, "Incidence")).getText().trim();
      StringTokenizer stk = new StringTokenizer(incidence);
      String initialNode = stk.nextToken();
      String finalNode = stk.nextToken();

      OMElement nodeListElement = modelElement.getFirstChildWithName(new QName(ns, "NodeList"));
      OMElement iNode = this.getOneNodeFromXML(initialNode, nodeListElement);
      OMElement fNode = this.getOneNodeFromXML(finalNode, nodeListElement);

      // get initial node coordinates
      String sin = iNode.getFirstChildWithName(new QName(ns, "Coord")).getText().trim();
      IPoint3d iNodePoint = this.getNodeCoord(sin);

      // get final node coordinates
      String sfn = fNode.getFirstChildWithName(new QName(ns, "Coord")).getText().trim();
      IPoint3d fNodePoint = this.getNodeCoord(sfn);

      // get forces at initial node
      OMElement nodalValues = barElement.getFirstChildWithName(new QName(ns, "ElementNodeValues"));
      OMElement node = nodalValues.getFirstChildWithName(new QName(ns, "ElmNode"));
      OMElement forceValue = node.getFirstChildWithName(new QName(ns, "NodalGeneralizedStresses"));
      IVector initialForces = this.getInitialForceVector(forceValue);

      BarDiagrams barDiagram = BarDiagrams.createInstance(analysisModel);
      barDiagram.setInitialForces(initialForces);
      barDiagram.setInitialPoint(iNodePoint);
      barDiagram.setFinalPoint(fNodePoint);
      this.setRotatioMatrix(barDiagram.getRotationMatrix());

      // get current load combination
      OMElement loadCombElement = root.getFirstChildWithName(new QName(ns, "LoadCombinations"));
      OMElement loadCombination = loadCombElement.getFirstChildWithName(new QName(ns, "LoadCombination"));

      // get load cases from the load combination in case
      ArrayList<OMElement> loadCases = this.getAllValidChild(loadCombination); // each
                                                                               // load
                                                                               // case
                                                                               // has
                                                                               // one
                                                                               // loading
                                                                               // and
                                                                               // one
                                                                               // load
                                                                               // function

      // get loading list
      OMElement loadingsElement = root.getFirstChildWithName(new QName(ns, "LoadingList"));
      ArrayList<OMElement> loadings = this.getAllValidChild(loadingsElement);

      // get function load list
      OMElement functionsElement = root.getFirstChildWithName(new QName(ns, "ScalarFunctions"));
      ArrayList<OMElement> loadFunctions = this.getAllValidChild(functionsElement);

      // Mount the load combination into the diagrams
      ListIterator<OMElement> itLoadings = loadCases.listIterator();
      while (itLoadings.hasNext()) {
        OMElement lCase = (OMElement) itLoadings.next();
        String loadingLabel = lCase.getAttributeValue(new QName(null, "loading"));
        String functionLabel = lCase.getAttributeValue(new QName(null, "scalarFunction"));
        OMElement loadind = this.getOMElementByLabel(loadingLabel, loadings);
        OMElement loadFunction = this.getOMElementByLabel(functionLabel, loadFunctions);
        double loadScale = Double.parseDouble(loadFunction.getFirstChildWithName(new QName(ns, "Amplitude")).getText());

        // Add all point Loads on the bar diagrams
        ArrayList<OMElement> pointLoadsNode = this.getAllPointLoadsFromXML(loadind);
        if (!(pointLoadsNode == null)) {
          ListIterator<OMElement> itPointLoads = pointLoadsNode.listIterator();
          while (itPointLoads.hasNext()) {
            OMElement omElement = (OMElement) itPointLoads.next();
            String barLabel = omElement.getAttributeValue(new QName(null, "elm"));
            if (barLabel.equals(bar)) {
              PointValues pl = this.getPointLoad(omElement, loadScale, ns);
              barDiagram.getPointForces().add(pl);
            }
          }
        }
        // Add all line Loads on the bar diagrams
        ArrayList<OMElement> lineLoadsNode = this.getAllLineLoadsFromXML(loadind);
        if (!(lineLoadsNode == null)) {
          ListIterator<OMElement> itLineLoads = lineLoadsNode.listIterator();
          while (itLineLoads.hasNext()) {
            OMElement omElement = (OMElement) itLineLoads.next();
            String barLabel = omElement.getAttributeValue(new QName(null, "elm"));
            if (barLabel.equals(bar)) {
              PointValueArray ll = this.getLineLoad(omElement, loadScale, ns);
              barDiagram.getLineForces().add(ll);
            }
          }
        }
      }
      aBarForceDiagrams = barDiagram.getForceDiagrams(inc);
    } catch (Exception e) {
      System.out.println("No data to generate the diagram " + e.getMessage());
    }
    return aBarForceDiagrams;
  }

  /**
   * Transforms a string in a vector of doubles.
   * 
   * @param s The string
   * @return A IVector of doubles with the numbers at string.
   */
  private IVector getVectorFromString(String s) {
    StringTokenizer stk = new StringTokenizer(s, " ");
    int cont = stk.countTokens();
    IVector vector = new IVector(cont);
    for (int i = 0; i < cont; i++) {
      vector.setElement(i, Double.parseDouble(stk.nextToken()));
    }
    return vector;
  }

  /**
   * Transforms an array of strings in a vector of doubles.
   * 
   * @param sArray The array of strings
   * @return A IVector of doubles with the numbers at string.
   */
  private IVector getVectorFromString(String[] sArray) {
    IVector all = this.getVectorFromString(sArray[0]);
    for (int i = 1; i < sArray.length; i++) {
      IVector v = this.getVectorFromString(sArray[i]);
      all.expands(v);
    }
    return all;
  }

  /**
   * Gets the force at the initial node of a bar from a xml file.
   * 
   * @param omElement The xml element with teh bar
   * @return The force at the initial node of a bar from a xml file
   */
  private IVector getInitialForceVector(OMElement omElement) {
    IVector initialForce = null;
    if (!(omElement == null)) {
      initialForce = getVectorFromString(omElement.getText().trim());
    }
    return initialForce;
  }

  /**
   * Gets the line load on a bar from a xml file.
   * 
   * @param omElement The xml element with the line load
   * @param scale The scale to be applied to load
   * @param ns The name space
   * @return The line load on a bar from a xml file.
   */
  @SuppressWarnings("rawtypes")
  private PointValueArray getLineLoad(OMElement omElement, double scale, String ns) {
    PointValueArray pva = null;
    if (!(omElement == null) && (omElement.getLocalName().trim().equals("LineLoad"))) {
      pva = new PointValueArray();
      ArrayList<PointValues> pv = new ArrayList<PointValues>();
      Iterator loadIter = omElement.getChildElements();
      while (loadIter.hasNext()) {
        OMElement oMElement = (OMElement) loadIter.next();
        PointValues ptLoad = this.getPointLoad(oMElement, scale, ns);
        pv.add(ptLoad);
      }
      pva.setPointValuesArray(pv);
    }
    return pva;
  }

  /**
   * Gets the point load on a bar from a xml file.
   * 
   * @param xmlElement The xml element with the point load
   * @param scale The scale to be applied to load
   * @param ns The name space
   * @return The point load on a bar from a xml file.
   */
  private PointValues getPointLoad(OMElement xmlElement, double scale, String ns) {
    PointValues ptLoad = null;
    if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("PointLoad"))) {
      ptLoad = new DoublePointValues();
      OMElement coords = xmlElement.getFirstChildWithName(new QName(ns, "Point"));
      if (!(coords == null)) {
        String text = coords.getText().trim();
        StringTokenizer stk = new StringTokenizer(text, " ");
        double x = Double.parseDouble(stk.nextToken());
        double y = Double.parseDouble(stk.nextToken());
        double z = Double.parseDouble(stk.nextToken());
        ptLoad.setPoint(new IPoint3d(x, y, z));
      }
      OMElement loadValue = xmlElement.getFirstChildWithName(new QName(ns, "Load"));
      if (!(loadValue == null)) {
        String text = loadValue.getText().trim();
        StringTokenizer stk = new StringTokenizer(text, " ");
        int cont = stk.countTokens();
        for (int i = 0; i < cont; i++) {
          ptLoad.addPointValue(Double.parseDouble(stk.nextToken()) * scale);
        }
      }
    }
    return ptLoad;
  }

  /**
   * Gets all point loads from a list of loads into a xml file.
   * 
   * @param loadind The list of loads
   * @return All point loads from a list of loads
   */
  @SuppressWarnings("rawtypes")
  private ArrayList<OMElement> getAllPointLoadsFromXML(OMElement loadind) {
    ArrayList<OMElement> list = null;
    if (!(loadind == null)) {
      list = new ArrayList<OMElement>();
      Iterator listIter = loadind.getChildElements();
      while (listIter.hasNext()) {
        OMElement load = (OMElement) listIter.next();
        if (!(load == null) && load.getLocalName().equals("PointLoad")) {
          list.add(load);
        }
      }
    }
    return list;
  }

  /**
   * Gets all line load from a list of loads into a xml file.
   * 
   * @param loadind The list of loads
   * @return All line load from a list of loads.
   */
  @SuppressWarnings("rawtypes")
  private ArrayList<OMElement> getAllLineLoadsFromXML(OMElement loadind) {
    ArrayList<OMElement> list = null;
    if (!(loadind == null)) {
      list = new ArrayList<OMElement>();
      Iterator listIter = loadind.getChildElements();
      while (listIter.hasNext()) {
        OMElement load = (OMElement) listIter.next();
        if (!(load == null) && load.getLocalName().equals("LineLoad")) {
          list.add(load);
        }
      }
    }
    return list;
  }

  /**
   * Gets a node from a list of nodes into a xml file.
   * 
   * @param node The node label
   * @param nodesElement The list of nodes
   * @return A node from a list of nodes
   */
  @SuppressWarnings("rawtypes")
  private OMElement getOneNodeFromXML(String node, OMElement nodesElement) {
    OMElement theNode = null;
    if (!(nodesElement == null)) {
      Iterator nodesIter = nodesElement.getChildElements();
      while (nodesIter.hasNext()) {
        OMElement nodeNode = (OMElement) nodesIter.next();
        if (!(nodeNode == null)) {
          String label = nodeNode.getAttributeValue(new QName(null, "label")).trim();
          if (node.equals(label)) {
            theNode = nodeNode;
            break;
          }
        }
      }
    }
    return theNode;
  }

  /**
   * Gets a bar from a list of bar into a xml file.
   * 
   * @param bar The bar label
   * @param barsNode The list of bars
   * @return A bar from a list of bar into a xml file.
   */
  @SuppressWarnings("rawtypes")
  private OMElement getOneBarFromXML(String bar, OMElement barsNode) {
    OMElement theBar = null;
    if (!(barsNode == null)) {
      Iterator elementListIter = barsNode.getChildElements();
      while (elementListIter.hasNext()) {
        OMElement elementNode = (OMElement) elementListIter.next();
        if (!(elementNode == null) && elementNode.getAttributeValue(new QName(null, "class")).trim()
            .equals("FrameElement.LinearCubic1DCart")) {
          String label = elementNode.getAttributeValue(new QName(null, "label")).trim();
          if (bar.equals(label)) {
            theBar = elementNode;
            break;
          }
        }
      }
    }
    return theBar;
  }

  /**
   * Gets all materials from a xml file.
   * 
   * @param materialsNode The material list
   * @return All materials from a xml file.
   */
  @SuppressWarnings("rawtypes")
  private ArrayList<OMElement> getAllElasticMaterialFromXML(OMElement materialsNode) {
    ArrayList<OMElement> materialList = new ArrayList<OMElement>();
    if (!(materialsNode == null)) {
      Iterator materialListIter = materialsNode.getChildElements();
      while (materialListIter.hasNext()) {
        OMElement matNode = (OMElement) materialListIter.next();
        if (!(matNode == null)
            && matNode.getAttributeValue(new QName(null, "class")).trim().equals("LinearElasticIsotropic")) {
          materialList.add(matNode);
        }
      }
    }
    return materialList;
  }

  /**
   * Gets all prescribed cross section from a xml file.
   * 
   * @param sectionsNode The section list
   * @return All prescribed cross section from a xml file
   */
  @SuppressWarnings("rawtypes")
  private ArrayList<OMElement> getAllPrescribedSectionFromXML(OMElement sectionsNode) {
    ArrayList<OMElement> sectionList = new ArrayList<OMElement>();
    if (!(sectionsNode == null)) {
      Iterator secListIter = sectionsNode.getChildElements();
      while (secListIter.hasNext()) {
        OMElement secNode = (OMElement) secListIter.next();
        if (!(secNode == null)
            && secNode.getAttributeValue(new QName(null, "class")).trim().equals("PrescribedDegeneration")) {
          sectionList.add(secNode);
        }
      }
    }
    return sectionList;
  }

  /**
   * Get all valid (not null) xml element from a header.
   * 
   * @param node The header
   * @return All valid (not null) xml element from a header
   */
  @SuppressWarnings("rawtypes")
  private ArrayList<OMElement> getAllValidChild(OMElement node) {
    ArrayList<OMElement> list = new ArrayList<OMElement>();
    if (!(node == null)) {
      Iterator iter = node.getChildElements();
      while (iter.hasNext()) {
        OMElement elm = (OMElement) iter.next();
        if (!(elm == null)) {
          list.add(elm);
        }
      }
    }
    return list;
  }

  /**
   * Get a xml element by its label.
   * 
   * @param label The label
   * @param list The list of xml element
   * @return A xml element by its label
   */
  private OMElement getOMElementByLabel(String label, ArrayList<OMElement> list) {
    ListIterator<OMElement> listIterator = list.listIterator();
    OMElement found = null;
    while (listIterator.hasNext()) {
      OMElement omElement = (OMElement) listIterator.next();
      if (omElement.getAttributeValue(new QName(null, "label")).trim().equals(label)) {
        found = omElement;
        break;
      }
    }
    return found;
  }

  /**
   * Get a IPoint3d from a string.
   * 
   * @param s The string
   * @return A IPoint3d from a string
   */
  private IPoint3d getNodeCoord(String s) {
    IPoint3d coord = new IPoint3d();
    StringTokenizer stk = new StringTokenizer(s, " \t\n\r");
    coord.setX(Double.parseDouble(stk.nextToken()));
    coord.setY(Double.parseDouble(stk.nextToken()));
    if (stk.hasMoreTokens()) {
      coord.setZ(Double.parseDouble(stk.nextToken()));
    }
    return coord;
  }

  /**
   * @return the rotatioMatrix
   */
  public IMatrix getRotationMatrix() {
    return rotationMatrix;
  }

  /**
   * @param rotatioMatrix the rotatioMatrix to set
   */
  public void setRotatioMatrix(IMatrix rotatioMatrix) {
    this.rotationMatrix = rotatioMatrix;
  }

}
