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
import br.ufmg.dees.insane.analysismodel.CompositAnalysisModel;
import br.ufmg.dees.insane.analysismodel.CompositeReinforcedConcrete;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationLeukart;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationLeukartSimo;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationLeukartVree;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationMicropolar;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationMicrostretch;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationOzbolt;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Thickness;
import br.ufmg.dees.insane.materialMedia.degeneration.UnifiedMicroplaneDegeneration;
import br.ufmg.dees.insane.materialMedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a Composite elemente with layers.
 * 
 * @author Saulo Silvestre, Roque Pitangueira
 * @since January 2013
 */
public abstract class CompositeElement extends ParametricElement {

  private static final long serialVersionUID = 1L;

  /** The insidence of parent element. */
  private ArrayList<ElementNode> parentIncidence = new ArrayList<ElementNode>();

  /** The Embedded Degeneration list of this Element. */
  private ArrayList<Layer> layers = new ArrayList<Layer>();

  /** The Integration Order of this Element. */
  private int[] integrationOrder;

  /** construtor sem parâmetros. */
  public CompositeElement() {

    integrationOrder = new int[3];

  }

  /** {@inheritDoc} */
  public double getElmCoefficient() {
    return 1.0;
  }

  /**
   * Adiciona um elemento node na incidencia.
   * 
   * @param n n
   */
  public void addNode(ElementNode n) {
    this.getIncidence().add(n);
  };

  /**
   * @return the parentIncidence
   */
  public ArrayList<ElementNode> getParentIncidence() {
    return parentIncidence;
  }

  /**
   * @param parentIncidence the parentIncidence to set
   */
  public void setParentIncidence(ArrayList<ElementNode> parentIncidence) {
    this.parentIncidence = parentIncidence;
  }

  /**
   * Adds the specified Node to the parentincidence.
   * 
   * @param a The Node to be added to the incidence.
   */
  public void addParentNode(Node a) {
    parentIncidence.add(new ElementNode(a));
  }

  /**
   * Adds the specified Node to the parentincidence.
   * 
   * @param a The Node to be added to the incidence.
   */
  public void addParentNode(ElementNode a) {
    parentIncidence.add(a);
  }

  /**
   * Gets the integration order of this element.
   * 
   * @return Returns the integration order of this element.
   */
  public int[] getIntegrationOrder() {
    return this.integrationOrder;
  }

  /**
   * Sets the integration order of this element.
   * 
   * @param io The IntegrationOrder to set.
   */
  public void setIntegrationOrder(int[] io) {
    this.integrationOrder = io;
  }

  /**
   * Add a new layer to this element.
   * 
   * @param layer The Degeneration to clone.
   */
  public void addLayer(Layer layer) {
    layers.add(layer);
  };

  /**
   * Add a degeneration to the Parent Element(cloned from model).
   * 
   * @param dg The Degeneration to clone.
   */
  public void addDegeneration(Degeneration dg) {
    if (dg instanceof PrescribedDegeneration) {
      try {
        this.getDegenerations().add((PrescribedDegeneration) (((PrescribedDegeneration) dg).clone()));
      } catch (CloneNotSupportedException e) {
        e.printStackTrace();
      }
    } else if (dg instanceof UnifiedMicroplaneDegeneration) {
      UnifiedMicroplaneDegeneration dgn = (UnifiedMicroplaneDegeneration) dg;
      try {
        dgn = (UnifiedMicroplaneDegeneration) ((UnifiedMicroplaneDegeneration) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getDegenerations().add(dgn);
    } else if (dg instanceof MicroplaneDegenerationOzbolt) {
      MicroplaneDegenerationOzbolt dgn = (MicroplaneDegenerationOzbolt) dg;
      try {
        dgn = (MicroplaneDegenerationOzbolt) ((MicroplaneDegenerationOzbolt) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getDegenerations().add(dgn);
    } else if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {
      MicroplaneDegenerationLeukart dgn = (MicroplaneDegenerationLeukart) dg;
      try {
        dgn = (MicroplaneDegenerationLeukart) ((MicroplaneDegenerationLeukart) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getDegenerations().add(dgn);
    } else if (dg instanceof MicroplaneDegenerationMicrostretch) {
      MicroplaneDegenerationMicrostretch dgn = (MicroplaneDegenerationMicrostretch) dg;
      try {
        dgn = (MicroplaneDegenerationMicrostretch) ((MicroplaneDegenerationMicrostretch) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getDegenerations().add(dgn);
    } else if (dg instanceof MicroplaneDegenerationMicropolar) {
      MicroplaneDegenerationMicropolar dgn = (MicroplaneDegenerationMicropolar) dg;
      try {
        dgn = (MicroplaneDegenerationMicropolar) ((MicroplaneDegenerationMicropolar) dg).clone();
        for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
          try {
            dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
          } catch (CloneNotSupportedException e) {
            e.printStackTrace();
          }
        }
      } catch (CloneNotSupportedException e1) {
        e1.printStackTrace();
      }
      this.getDegenerations().add(dgn);
    } else {
      Degeneration dgn = new Thickness();
      dgn.setOriginalLabel(dg.getOriginalLabel());

      for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
        try {
          (dgn).add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
        } catch (CloneNotSupportedException e) {
          e.printStackTrace();
        }
      }
      this.getDegenerations().add(dgn);
    }
  }

  /**
   * @return the layers
   */
  public ArrayList<Layer> getLayers() {
    return layers;
  }

  /**
   * @return the layer
   * @param i index of layer
   */
  public Layer getLayer(int i) {
    return layers.get(i);
  }

  /**
   * Returns the cartesian nodal coordinates matrix of the embedded layer.
   * 
   * @param i index of layer
   * @return The cartesian nodal coordinates matrix.
   */
  public IMatrix getLayerCartesianNodalCoordsMatrix(int i) {
    return this.getLayer(i).getCartesianNodalCoordsMatrix();
  }

  /**
   * Method responsible for returning a vector with the nodal coordinates of the
   * reinforced layer.
   * 
   * @param i index of layer
   * @return layerCoor.
   */
  public IVector getLayerCartesianNodalCoordsVector(int i) {
    return this.getLayer(i).getCartesianNodalCoordsVector();
  }

  /**
   * Return the number of degrees of freedom of this Layer "i".
   * 
   * @param i
   * @return The number of degrees of freedom.
   */
  public int getlayerNumberOfDegreesOfFreedom(int i) {

    Layer l = this.getLayer(i);
    return (this.getAnalysisModel().getNumberOfDOF(l.getIncidence().size()));
  }

  /**
   * Return the number of degrees of freedom of this Layer "i".
   * 
   * @return The number of degrees of freedom.
   */
  public int getParentNumberOfDegreesOfFreedom() {

    return ((CompositAnalysisModel) this.getAnalysisModel()).getParentAnalysisModel()
        .getNumberOfDOF(this.getParentIncidence().size());
  }

  /**
   * Method responsible for returning a vector with the directors cosines of any
   * point of the embedded layer.
   * 
   * @param g g
   * @param i index of layer
   * @return cosines
   */
  public IVector getLayerDirectorsCosines(double[] g, int i) {

    return this.getLayer(i).getDirectorsCosines(g);
  }

  /**
   * Returns the embedded layer transformation.
   * 
   * @param g g
   * @param i index of layer
   * @return The incidence of this layer Element.
   */
  public double getLayerTransformation(double[] g, int i) {
    return this.getLayer(i).getCoordTransformation(g);
  }

  /**
   * Inits the integration order of this element with the default integration
   * order informed by the shape. If another integration order was previously
   * informed, as to reduce it, this method does nothing.
   */
  public void initIntegrationOrder() {
    if (integrationOrder == null) {
      integrationOrder = this.getShape().getDerivedIntegrationOrder();
    }
    if (integrationOrder[0] == 0) {
      int[] defaultIO = this.getShape().getDerivedIntegrationOrder();
      for (int i = 0; i < defaultIO.length; i++) {
        integrationOrder[i] = defaultIO[i];
      }
    }
  }

  /** Init composite Element. */
  public void initLayers() {

    ListIterator<Layer> layer = this.getLayers().listIterator();
    while (layer.hasNext()) {
      Layer l = layer.next();
      l.init();
      l.setDominion(this.getAnalysisModel().getDominion());
    }
  };

  /**
   * Returns the parent cartesian nodal coordinates matrix of this Element.
   * 
   * @return The cartesian nodal coordinates matrix.
   */
  public IMatrix getParentCartesianNodalCoordsMatrix() {

    IMatrix cN = new IMatrix(this.getParentIncidence().size(),
        ((CompositeReinforcedConcrete) this.getAnalysisModel()).getParentAnalysisModel().getDominion());
    ListIterator<ElementNode> nds = this.getParentIncidence().listIterator();
    int position = 0;
    while (nds.hasNext()) {
      Node node = nds.next();
      for (int i = 0; i < ((CompositeReinforcedConcrete) this.getAnalysisModel()).getParentAnalysisModel()
          .getDominion(); i++) {
        cN.setElement((position), i, node.getCoords()[i]);
      }
      position++;
    }
    return (cN);
  }

  /**
   * Returns the cartesian nodal coordinates vector of this Element.
   * 
   * @return The cartesian nodal coordinates vector.
   */
  public IVector getParentCartesianNodalCoordsVector() {

    IVector elmNodeCoords = new IVector(3 * this.getParentIncidence().size());
    ListIterator<ElementNode> nodes = this.getParentIncidence().listIterator();
    int j = 0;
    while (nodes.hasNext()) {
      ElementNode node = nodes.next();
      for (int i = 0; i < 3; i++) {
        elmNodeCoords.setElement(i + j, node.getCoords()[i]);
      }
      j = j + 3;
    }
    return (elmNodeCoords);
  }

  /**
   * Return the IMatrix containing the Extrapolated Internal Variables in all
   * element nodes. This method places all Extrapolated Internal Variables at
   * each node in one column of output matrix.
   * 
   * @param key The key of the internal values of the element (ex: strains ->
   *          Key = IVAR, stresses -> Key = DIVAR).
   * @param nRow number of values
   * @param nCols number of integration points
   * @param isNormalized indicates if the extrapolated values are normalized
   * @param supValue superior value of normalization
   * @param infValue inferior value of normalization
   * @return nodalInternalVar The Extrapolated Internal Variables in all element
   *         nodes.
   */
  public IMatrix getExtrapolatedValues(String key, int nRow, int nCols, boolean isNormalized, double supValue,
      double infValue) {
    ArrayList<INaturalCoords> coords = new ArrayList<INaturalCoords>();
    IMatrix allValues = new IMatrix(nRow, nCols);
    for (int i = 0; i < nCols; i++) {
      Degeneration dg = (this.getDegenerations().get(i));
      coords.add(dg.getRepresentation().getNaturalcoords());
      IVector iv = (IVector) dg.getRepresentation().getConstitutiveVariables().get(key);
      for (int j = 0; j < iv.getSize(); j++) {
        allValues.setElement(j, i, iv.getElement(j));
      }
    }

    IMatrix values = new IMatrix(nRow, this.getParentIncidence().size());
    for (int i = 0; i < allValues.getNumRow(); i++) {
      ArrayList<Double> a = allValues.getRow(i);
      IVector extrapolated = extrapolatesToNodes(coords, a);
      if (isNormalized) {
        double[] normalizing = new double[extrapolated.getSize()];
        for (int cont = 0; cont < extrapolated.getSize(); cont++) {
          double value = extrapolated.getElement(cont);
          if (value > supValue) {
            value = supValue;
          }
          if (value < infValue) {
            value = infValue;
          }
          normalizing[cont] = value;
        }
        extrapolated = new IVector(normalizing);
      }
      values.setRow(i, extrapolated);
    }

    return values;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getCartesianPointCoords(double[] point) {
    IMatrix matrixN = ((CompositAnalysisModel) this.getAnalysisModel()).getParentAnalysisModel()
        .getGeometricOperator(this.getShape().getShapeFunction(point, this.getCartesianNodalCoordsMatrix()));
    IVector pointCoords = new IVector(matrixN.getNumRow());
    this.getParentCartesianNodalCoordsMatrix();
    pointCoords.mul(matrixN, this.getParentCartesianNodalCoordsVector());
    return pointCoords;
  }

  /**
   * Return the parent nodal state variable of this Element.
   * 
   * @return state variables array
   */
  public double[] getParentStateVariables() {

    double[] elmNodeStateVariables = new double[((CompositeReinforcedConcrete) this.getAnalysisModel())
        .getParentAnalysisModel().getNumberOfDOF(this.getParentIncidence().size())];
    ListIterator<ElementNode> nodes = this.getParentIncidence().listIterator();
    int j = 0;
    while (nodes.hasNext()) {
      int k = 0;
      ElementNode node = nodes.next();
      StringPointValues dofLabels = node.getDofLables();
      int nDOF = dofLabels.getSize();
      for (int i = 0; i < nDOF; i++) {
        if (nDOF == this.getGlobalAnalysisModel().getNumberOfDOF(1)) {
          elmNodeStateVariables[k + j] = node.getNode().getNodeValues(Node.STATE_VARIABLE)
              .getDoublePointValue(node.getGlobalDOFIndexes().getIntPointValue(i));
        } else {
          elmNodeStateVariables[k + j] = node.getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i);
        }
        k++;
      }
      j = (j + nDOF);
    }
    return (elmNodeStateVariables);
  }

  /**
   * Return the Internal Variables in a provided point.
   * 
   * @param dg The Degeneration located in the point.
   * @return The IVector containing the Internal Variables in a provided point
   */
  public IVector getPointInternalVariables(Degeneration dg) {

    AnalysisModel analysisModel = ((CompositAnalysisModel) this.getAnalysisModel()).getParentAnalysisModel();
    Shape shape = this.getShape();
    double[] a = dg.getRepresentation().getNaturalcoords().toDouble();
    IMatrix b = this.getParentCartesianNodalCoordsMatrix();
    IVector displ = new IVector(this.getParentStateVariables());
    IMatrix t = analysisModel.getTransformationMatrix(shape.getDerivedShapeFunction(a, b), b);
    IMatrix matrixB = analysisModel.getInternalVariablesOperator(shape.getDerivedShapeFunction(a, b),
        shape.getSecondDerivedShapeFunction(a, b), shape.getShapeFunction(a, b), b);
    matrixB = dg.internalVariableOperatorModifier(matrixB);
    IVector res = (matrixB.mul(t.mul(displ)));
    return res;
  }

  /** Init composite Element. */
  public abstract void init();

  /** Init composite AnalysisModel. */
  public abstract void initAnalysisModel();

}
