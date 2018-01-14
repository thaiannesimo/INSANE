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

package br.ufmg.dees.insane.parser.transcriptor.modeldata;

/**
 * A class that represents the data model of ANSYS.
 * @author Igor Silva & Samuel Penna
 * @since 14/12/2011
 * @version last modified November 2017
 */

public class TranscriptionModel {

  private NodeTranscription[] nodes;
  private MaterialTranscription[] materials;
  private SectionTranscription[] sections;
  private ElementTranscription[] elements;
  private ElementTypeTranscription[] elementsTypes;
  private EnrichedTranscription[] enrichment;
  private String classC;
  private String problemP;
  private String analysis;
  private LoadingTranscription[] car;
  private SurfaceDiscontinuityTranscription surfaceDiscontinuity;
  private CrackTranscription crack;

  /**
   * The constructor of this class.
   * @param nodes nodes
   * @param materials materials
   * @param sections sections
   * @param elements elements
   * @param elementTypes element types
   * @param classe class
   * @param problem problem
   * @param analysis analysis
   * @param car load.
   */
  public TranscriptionModel(NodeTranscription[] nodes, MaterialTranscription[] materials, SectionTranscription[] sections, ElementTranscription[] elements, ElementTypeTranscription[] elementTypes,
      String classe, String problem, String analysis, LoadingTranscription[] car) {
    this.nodes = nodes;
    this.materials = materials;
    this.sections = sections;
    this.elements = elements;
    this.elementsTypes = elementTypes;
    this.classC = classe;
    this.problemP = problem;
    this.analysis = analysis;
    this.car = car;
  }

  /**
   * The constructor of this class.
   * @param nN num nodes
   * @param nM num materials
   * @param nS num sections
   * @param nE n um elements
   * @param nC num
   * @param classe class
   * @param problem problem
   * @param analysis analysis
   */
  public TranscriptionModel(int nN, int nM, int nS, int nE, int nC, String classe, String problem, String analysis) {
    this.nodes = new NodeTranscription[nN];
    this.materials = new MaterialTranscription[nM];
    this.sections = new SectionTranscription[nS];
    this.elements = new ElementTranscription[nE];
    this.car = new LoadingTranscription[nC];
    this.classC = classe;
    this.problemP = problem;
    this.analysis = analysis;
  }

  /**
   * The constructor of this class.
   * @param classe class
   * @param problem problem
   */
  public TranscriptionModel(String classe, String problem) {
    this.classC = classe;
    this.problemP = problem;
  }

  /**
   * The constructor of this class.
   */
  public TranscriptionModel() {

  }

  /**
   * getNode method.
   * @param id id
   * @return node
   */
  public NodeTranscription getNode(String id) {
    for (int i = 0; i < nodes.length; i++) {
      if (nodes[i].getId().equalsIgnoreCase(id)) {
        return nodes[i];
      }
    }
    return null;
  }

  /**
   * getMaterial method.
   * @param id id
   * @return material
   */
  public MaterialTranscription getMaterial(String id) {
    for (int i = 0; i < materials.length; i++) {
      if (materials[i].getId().equalsIgnoreCase(id)) {
        return materials[i];
      }
    }
    return null;
  }

  /**
   * getElement method.
   * @param id id
   * @return element
   */
  public ElementTranscription getElement(String id) {
    for (int i = 0; i < elements.length; i++) {
      if (elements[i].getId().equalsIgnoreCase(id)) {
        return elements[i];
      }
    }
    return null;
  }

  /**
   * getElementType method.
   * @param id id
   * @return element
   */
  public ElementTypeTranscription getElementType(String id) {
    for (int i = 0; i < elementsTypes.length; i++) {
      if (elementsTypes[i].getId().equalsIgnoreCase(id)) {
        return elementsTypes[i];
      }
    }
    return null;
  }

  /**
   * getSection method.
   * @param id id
   * @return sections
   */
  public SectionTranscription getSection(String id) {
    for (int i = 0; i < sections.length; i++) {
      if (sections[i].getId().equalsIgnoreCase(id)) {
        return sections[i];
      }
    }
    return null;
  }

  /**
   * getEnrichment method.
   * @param id id
   * @return enrichement
   */
  public EnrichedTranscription getEnrichment(String id) {
    for (int i = 0; i < enrichment.length; i++) {
      if (enrichment[i].getId().equalsIgnoreCase(id)) {
        return enrichment[i];
      } else if (id.equalsIgnoreCase("Tipo 0")) {
        EnrichedTranscription enr0 = new EnrichedTranscription("Tipo 0");
        return enr0;
      }
    }
    return null;
  }

  /**
   * Return the EnrichedTranscription[].
   * @return the enrichment the EnrichedTranscription[].
   */
  public EnrichedTranscription[] getEnrichment() {
    return enrichment;
  }

  /**
   * setNode method.
   * @param p position
   * @param n node
   */
  public void setNode(int p, NodeTranscription n) {
    if ((p >= 0) && (p < nodes.length)) {
      nodes[p] = n;
    }
  }

  /**
   * setMaterial method.
   * @param p position
   * @param m material
   */
  public void setMaterial(int p, MaterialTranscription m) {
    if ((p >= 0) && (p < materials.length)) {
      materials[p] = m;
    }
  }

  /**
   * setSection method.
   * @param p position
   * @param s sections
   */
  public void setSection(int p, SectionTranscription s) {
    if ((p >= 0) && (p < sections.length)) {
      sections[p] = s;
    }
  }

  /**
   * setElement method.
   * @param p position
   * @param el element
   */
  public void setElement(int p, ElementTranscription el) {
    if ((p >= 0) && (p < elements.length)) {
      elements[p] = el;
    }
  }

  /**
   * setLoading method.
   * @param p positions
   * @param c loading
   */
  public void setLoading(int p, LoadingTranscription c) {
    if ((p >= 0) && (p < car.length)) {
      car[p] = c;
    }
  }

  /**
   * Return the NodeTranscription[].
   * @return the nodes the NodeTranscription[].
   */
  public NodeTranscription[] getNodes() {
    return nodes;
  }

  /**
   * Set the NodeTranscription[] to nodes.
   * @param nodes the nodes to set
   */
  public void setNodes(NodeTranscription[] nodes) {
    this.nodes = nodes;
  }

  /**
   * Return the MaterialTranscription[].
   * @return the materials the MaterialTranscription[].
   */
  public MaterialTranscription[] getMaterials() {
    return materials;
  }

  /**
   * Set the MaterialTranscription[] to materials.
   * @param materials the materials to set
   */
  public void setMaterials(MaterialTranscription[] materials) {
    this.materials = materials;
  }

  /**
   * Return the SectionTranscription[].
   * @return the sections the SectionTranscription[].
   */
  public SectionTranscription[] getSections() {
    return sections;
  }

  /**
   * Set the SectionTranscription[] to sections.
   * @param sections the sections to set
   */
  public void setSections(SectionTranscription[] sections) {
    this.sections = sections;
  }

  /**
   * Return the ElementTranscription[].
   * @return the elements the ElementTranscription[].
   */
  public ElementTranscription[] getElements() {
    return elements;
  }

  /**
   * Set the ElementTranscription[] to elements.
   * @param elements the elements to set
   */
  public void setElements(ElementTranscription[] elements) {
    this.elements = elements;
  }

  /**
   * Return the ElementTypeTranscription[].
   * @return the elementsTypes the ElementTypeTranscription[].
   */
  public ElementTypeTranscription[] getElementsTypes() {
    return elementsTypes;
  }

  /**
   * Set the ElementTypeTranscription[] to elementsTypes.
   * @param elementsTypes the elementsTypes to set
   */
  public void setElementsTypes(ElementTypeTranscription[] elementsTypes) {
    this.elementsTypes = elementsTypes;
  }

  /**
   * Set the EnrichedTranscription[] to enrichment.
   * @param enrichment the enrichment to set
   */
  public void setEnrichment(EnrichedTranscription[] enrichment) {
    this.enrichment = enrichment;
  }

  /**
   * Return the String.
   * @return the classC the String.
   */
  public String getClassC() {
    return classC;
  }

  /**
   * Set the String to classC.
   * @param classC the classC to set
   */
  public void setClassC(String classC) {
    this.classC = classC;
  }

  /**
   * Return the String.
   * @return the problemP the String.
   */
  public String getProblemP() {
    return problemP;
  }

  /**
   * Set the String to problemP.
   * @param problemP the problemP to set
   */
  public void setProblemP(String problemP) {
    this.problemP = problemP;
  }

  /**
   * Return the String.
   * @return the analysis the String.
   */
  public String getAnalysis() {
    return analysis;
  }

  /**
   * Set the String to analysis.
   * @param analysis the analysis to set
   */
  public void setAnalysis(String analysis) {
    this.analysis = analysis;
  }

  /**
   * Return the LoadingTranscription[].
   * @return the car the LoadingTranscription[].
   */
  public LoadingTranscription[] getCar() {
    return car;
  }

  /**
   * Set the LoadingTranscription[] to car.
   * @param car the car to set
   */
  public void setCar(LoadingTranscription[] car) {
    this.car = car;
  }

  /**
   * Returns the surfaceDiscontinuity.
   * @return the surfaceDiscontinuity
   */
  public SurfaceDiscontinuityTranscription getSurfaceDiscontinuity() {
    return surfaceDiscontinuity;
  }

  /**
   * Sets the surfaceDiscontinuity.
   * @param surfaceDiscontinuity the surfaceDiscontinuity to set
   */
  public void setSurfaceDiscontinuity(SurfaceDiscontinuityTranscription surfaceDiscontinuity) {
    this.surfaceDiscontinuity = surfaceDiscontinuity;
  }

  /**
   * Returns the crack information of the Model.
   * @return the crack
   */
  public CrackTranscription getCrack() {
    return crack;
  }

  /**
   * Sets the crack information of the Model.
   * @param crack the crack to set
   */
  public void setCrack(CrackTranscription crack) {
    this.crack = crack;
  }

}