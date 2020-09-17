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

package br.ufmg.dees.insane.model.femmodel.element;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing an emdedded layer.
 * @author Saulo Silvestre de castro
 * @since Mar�o 2013
 */
public abstract class Layer implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  /** The label of this layer. */
  private String label;

  /** The label of this info. */
  private String info;

  /** The incidence of this layer. */
  private ArrayList<ElementNode> incidence = new ArrayList<ElementNode>();

  /** The ConstitutiveModel of this layer. */
  private ConstitutiveModel constitutiveModel;

  /** The Shape of this layer. */
  private Shape shape;

  /** The AnalysisModel of this Layer. */
  private AnalysisModel analysisModel;

  /** Dominion of this layer. */
  private int dominion = 2;

  /** The Degeneration list of this layer. */
  private final ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();

  /**
   * Returns the dominion.
   * @return the dominion
   */
  public int getDominion() {
    return dominion;
  }

  /**
   * Sets the dominion.
   * @param dominion the dominion to set
   */
  public void setDominion(int dominion) {
    this.dominion = dominion;
  }

  /**
   * Returns the label.
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * Sets the label.
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns the incidence.
   * @return the incidence
   */
  public ArrayList<ElementNode> getIncidence() {
    return incidence;
  }

  /**
   * Sets the incidence.
   * @param incidence the incidence to set
   */
  public void setIncidence(ArrayList<ElementNode> incidence) {
    this.incidence = incidence;
  }

  /**
   * Returns the constitutiveModel.
   * @return the constitutiveModel
   */
  public ConstitutiveModel getConstitutiveModel() {
    return constitutiveModel;
  }

  /**
   * Sets the constitutiveModel.
   * @param constitutiveModel the constitutiveModel to set
   */
  public void setConstitutiveModel(ConstitutiveModel constitutiveModel) {
    this.constitutiveModel = constitutiveModel;
  }

  /**
   * Returns the shape.
   * @return the shape
   */
  public Shape getShape() {
    return shape;
  }

  /**
   * Sets the shape.
   * @param shape the shape to set
   */
  public void setShape(Shape shape) {
    this.shape = shape;
  }

  /**
   * Returns the analysisModel.
   * @return the analysisModel
   */
  public AnalysisModel getAnalysisModel() {
    return analysisModel;
  }

  /**
   * Sets the analysisModel.
   * @param analysisModel the analysisModel to set
   */
  public void setAnalysisModel(AnalysisModel analysisModel) {
    this.analysisModel = analysisModel;
  }

  /**
   * Returns the degenerations.
   * @return the degenerations
   */
  public ArrayList<Degeneration> getDegenerations() {
    return degenerations;
  }

  /**
   * Adds the specified Node to the incidence.
   * @param a The Node to be added to the incidence.
   */
  public void addNode(Node a) {
    incidence.add(new ElementNode(a));
  }

  /**
   * Add a degeneration to this Layer(cloned from model).
   * @param dg The Degeneration to clone.
   */
  public abstract void addDegeneration(Degeneration dg);

  /** Init Degenerations of this Element. */
  public abstract void initDegenerations();

  /**
   * Returns the cartesian nodal coordinates matrix of the layer.
   * @return The cartesian nodal coordinates matrix.
   */
  public IMatrix getCartesianNodalCoordsMatrix() {

    int position = 0;
    IMatrix cN = new IMatrix(this.getIncidence().size(), this.getDominion());
    ListIterator<ElementNode> nds = this.getIncidence().listIterator();

    while (nds.hasNext()) {
      Node node = nds.next();
      for (int j = 0; j < this.getDominion(); j++) {
        cN.setElement((position), j, node.getCoords()[j]);
      }
      position++;
    }
    return (cN);

  }

  /**
   * Method responsible for returning a vector with the nodal coordinates of the reinforced layer.
   * @return layerCoorVector .
   */
  public IVector getCartesianNodalCoordsVector() {

    ListIterator<ElementNode> nds = this.getIncidence().listIterator();
    IVector layerCoor = new IVector(this.getIncidence().size() * this.getDominion());
    int k = 0;

    while (nds.hasNext()) {

      Node node = nds.next();
      double x = node.getCoords()[0];
      double y = node.getCoords()[1];
      double z = node.getCoords()[2];

      layerCoor.setElement(k, x);
      layerCoor.setElement(k + this.getIncidence().size(), y);
      if (this.getDominion() > 2) {
        layerCoor.setElement(k + this.getIncidence().size() * 2, z);
      }
      k++;
    }

    return layerCoor;

  }

  /**
   * Creates a instance of Layer according with its label.
   * @param s The string label of the Layer to be created
   * @return A instance of layer according with its label
   */
  public static Layer createInstance(String s) {

    if (s.equals("ReinforcedLayer")) {
      return new ReinforcedLayer();
    }
    return null;

  }

  /**
   * Updates all variables of this element based on the nodal variables state.
   */
  public abstract void update();

  /**
   * Returns the embedded layer transformation.
   * @param g g
   * @return j jacobian transformation.
   */
  public abstract double getCoordTransformation(double[] g);

  /**
   * Method responsible for returning a vector with the directors cosines of any point of the embedded layer.
   * @param g g
   * @return cosines
   */
  public abstract IVector getDirectorsCosines(double[] g);

  /** Method init the layer. */
  public abstract void init();

  /**
   * Return the nodal state variable of this layer.
   * @param gNOfDof gNOfDOF o numero de graus de liberdade globlal do elemento
   * @return state variables array
   */
  public abstract double[] getStateVariables(int gNOfDof);

  /**
   * Returns info of this element.
   * @return info of this element
   */
  public String getInfo() {
    return info;
  }

  /**
   * Sets info of this element.
   * @param info return info of this element
   */
  public void setInfo(String info) {
    this.info = info;
  }

}