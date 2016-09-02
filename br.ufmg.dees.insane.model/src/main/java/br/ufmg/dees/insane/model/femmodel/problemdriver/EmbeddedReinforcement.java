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

package br.ufmg.dees.insane.model.femmodel.problemdriver;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.CompositeReinforcedConcrete;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysismodel.KirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.Line;
import br.ufmg.dees.insane.analysismodel.Plane;
import br.ufmg.dees.insane.analysismodel.PolarPlane;
import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.analysismodel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.ReinforcedElement;
import br.ufmg.dees.insane.model.femmodel.element.ReinforcedLayer;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ListIterator;

/**
 * A class defining a parametric physically non-linear embedded reinforcemente
 * mech problem driver.
 * 
 * @author Saulo Silvestre de Castro
 * @since January 2013, last modified -,-.
 */
public class EmbeddedReinforcement extends Parametric {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  public String getLabel() {
    return "EmbeddedReinforcement";
  }

  /**
   * Method responsible for mounting the sub matrix kbb.
   * 
   * @param e Embedded element
   * @param i index of layer
   * @return kbb
   * @throws Exception
   */
  public IMatrix getIncrementalKbb(Element e, int i) throws Exception {

    ReinforcedElement el = (ReinforcedElement) e;
    CompositeReinforcedConcrete analysisModel = (CompositeReinforcedConcrete) (el
        .getAnalysisModel());
    ListIterator<Degeneration> gnsBond = (ListIterator<Degeneration>) ((ReinforcedLayer) el
        .getLayer(i)).getBondDegenerations().listIterator();
    ListIterator<Degeneration> gnsEmbedded = (ListIterator<Degeneration>) el.getLayer(i)
        .getDegenerations().listIterator();
    IMatrix cN = el.getLayerCartesianNodalCoordsMatrix(i);
    String bonAm = ((ReinforcedLayer) el.getLayer(i)).getBondAnalysisModel().getLabel();
    Shape embeddedShape = el.getLayer(i).getShape();
    int bondNDF = el.getLayer(i).getShape().getNumberOfNodes();
    IMatrix stiffnessMatrix = new IMatrix(bondNDF, bondNDF);
    IMatrix finalStiffnessMatrix = new IMatrix(bondNDF, bondNDF);

    while (gnsBond.hasNext()) {

      Degeneration bondDegeneration = gnsBond.next();
      Degeneration embeddedDegeneration = gnsEmbedded.next();
      double[] naturalCoords = bondDegeneration.getRepresentation().getNaturalcoords().toDouble();

      IVector shapeFunction = embeddedShape.getShapeFunction(naturalCoords, cN);
      IMatrix shapeFunctionColuna = new IMatrix(shapeFunction.getSize(), 1);
      IMatrix shapeFunctionLinha = new IMatrix(1, shapeFunction.getSize());
      shapeFunctionColuna.setColumn(0, shapeFunction);
      shapeFunctionLinha.setRow(0, shapeFunction);
      IMatrix d = embeddedShape.getDerivedShapeFunction(naturalCoords, cN);
      IMatrix bBLinha = analysisModel.getBondInternalVariablesOperator(d, cN, bonAm);
      IMatrix bBColuna = bBLinha.transpose3();
      IMatrix eB = bondDegeneration.mountCt();
      IMatrix eS = embeddedDegeneration.mountCt();
      double j = 1 / el.getLayerTransformation(naturalCoords, i);
      double weight = bondDegeneration.getRepresentation().getWeight();
      double intFactor = 1;
      double oS = bondDegeneration.getGeometricProperties().getArea();

      shapeFunctionColuna.mul(eB);
      shapeFunctionColuna.mul(shapeFunctionLinha);
      stiffnessMatrix.add(shapeFunctionColuna);
      stiffnessMatrix.scale(oS);

      bBColuna.mul(eS);
      bBColuna.mul(bBLinha);
      stiffnessMatrix.add(bBColuna);

      stiffnessMatrix.scale(j * weight * intFactor);
      finalStiffnessMatrix.add(stiffnessMatrix);
      stiffnessMatrix.setZero();
    }

    return finalStiffnessMatrix;
  }

  /**
   * Method responsible for mounting the sub matrix kbb(propriedades secantes).
   * 
   * @param e Embedded element
   * @param i index of layer
   * @return kbb
   * @throws Exception
   */
  public IMatrix getTotalKbb(Element e, int i) throws Exception {

    ReinforcedElement el = (ReinforcedElement) e;
    CompositeReinforcedConcrete analysisModel = (CompositeReinforcedConcrete) (el
        .getAnalysisModel());
    ListIterator<Degeneration> gnsBond = (ListIterator<Degeneration>) ((ReinforcedLayer) el
        .getLayer(i)).getBondDegenerations().listIterator();
    ListIterator<Degeneration> gnsEmbedded = (ListIterator<Degeneration>) el.getLayer(i)
        .getDegenerations().listIterator();
    IMatrix cN = el.getLayerCartesianNodalCoordsMatrix(i);
    String bonAm = ((ReinforcedLayer) el.getLayer(i)).getBondAnalysisModel().getLabel();
    Shape embeddedShape = el.getLayer(i).getShape();
    int bondNDF = el.getLayer(i).getShape().getNumberOfNodes();
    IMatrix stiffnessMatrix = new IMatrix(bondNDF, bondNDF);
    IMatrix finalStiffnessMatrix = new IMatrix(bondNDF, bondNDF);

    while (gnsBond.hasNext()) {

      Degeneration bondDegeneration = gnsBond.next();
      Degeneration embeddedDegeneration = gnsEmbedded.next();
      double[] naturalCoords = bondDegeneration.getRepresentation().getNaturalcoords().toDouble();

      IVector shapeFunction = embeddedShape.getShapeFunction(naturalCoords, cN);
      IMatrix shapeFunctionColuna = new IMatrix(shapeFunction.getSize(), 1);
      IMatrix shapeFunctionLinha = new IMatrix(1, shapeFunction.getSize());
      shapeFunctionColuna.setColumn(0, shapeFunction);
      shapeFunctionLinha.setRow(0, shapeFunction);
      IMatrix d = embeddedShape.getDerivedShapeFunction(naturalCoords, cN);
      IMatrix bBLinha = analysisModel.getBondInternalVariablesOperator(d, cN, bonAm);
      IMatrix bBColuna = bBLinha.transpose3();
      IMatrix eB = bondDegeneration.mountCs();
      IMatrix eS = embeddedDegeneration.mountCs();
      double j = 1 / el.getLayerTransformation(naturalCoords, i);
      double weight = bondDegeneration.getRepresentation().getWeight();
      double intFactor = 1;
      double oS = bondDegeneration.getGeometricProperties().getArea();

      shapeFunctionColuna.mul(eB);
      shapeFunctionColuna.mul(shapeFunctionLinha);
      stiffnessMatrix.add(shapeFunctionColuna);
      stiffnessMatrix.scale(oS);

      bBColuna.mul(eS);
      bBColuna.mul(bBLinha);
      stiffnessMatrix.add(bBColuna);

      stiffnessMatrix.scale(j * weight * intFactor);
      finalStiffnessMatrix.add(stiffnessMatrix);
      stiffnessMatrix.setZero();
    }

    return finalStiffnessMatrix;
  }

  /**
   * Method responsible for mounting the sub matrix kss.
   * 
   * @param e Embedded element
   * @param id id
   * @return kss
   * @throws Exception
   */
  public IMatrix getIncrementalKss(Element e, int id) throws Exception {

    ReinforcedElement el = (ReinforcedElement) e;
    int parentNDF = el.getParentNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrix = new IMatrix(parentNDF, parentNDF);

    ListIterator<Degeneration> gnsEmbedded = (ListIterator<Degeneration>) el.getLayer(id)
        .getDegenerations().listIterator();
    CompositeReinforcedConcrete analysisModel = (CompositeReinforcedConcrete) (el
        .getAnalysisModel());
    IMatrix parentCn = el.getParentCartesianNodalCoordsMatrix();

    while (gnsEmbedded.hasNext()) {

      Degeneration embeddedDegeneration = gnsEmbedded.next();
      double[] embeddedNaturalCoords = embeddedDegeneration.getRepresentation().getNaturalcoords()
          .toDouble();
      double[] parentNaturalCoords = el.getPointInParentelLocalsystem(id, embeddedNaturalCoords);
      IMatrix patentD = el.getShape().getDerivedShapeFunction(parentNaturalCoords, null);
      IVector cosDir = el.getLayerDirectorsCosines(embeddedNaturalCoords, id);
      IMatrix bSLinha = analysisModel.getBs(patentD, parentCn, cosDir);
      IMatrix bSColuna = bSLinha.transpose3();
      IMatrix eS = embeddedDegeneration.mountCt();
      double weight = embeddedDegeneration.getRepresentation().getWeight();
      double j = 1 / el.getLayerTransformation(embeddedNaturalCoords, id);
      bSColuna.mul(eS);
      bSColuna.mul(bSLinha);
      bSColuna.scale(weight * j);
      finalStiffnessMatrix.add(bSColuna);

    }

    return finalStiffnessMatrix;

  }

  /**
   * Method responsible for mounting the sub matrix kss(propriedades secantes).
   * 
   * @param e Embedded element
   * @param id id
   * @return kss
   * @throws Exception
   */
  public IMatrix getTotalKss(Element e, int id) throws Exception {

    ReinforcedElement el = (ReinforcedElement) e;
    int parentNDF = el.getParentNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrix = new IMatrix(parentNDF, parentNDF);

    ListIterator<Degeneration> gnsEmbedded = (ListIterator<Degeneration>) el.getLayer(id)
        .getDegenerations().listIterator();
    CompositeReinforcedConcrete analysisModel = (CompositeReinforcedConcrete) (el
        .getAnalysisModel());
    IMatrix parentCn = el.getParentCartesianNodalCoordsMatrix();

    while (gnsEmbedded.hasNext()) {

      Degeneration embeddedDegeneration = gnsEmbedded.next();
      double[] embeddedNaturalCoords = embeddedDegeneration.getRepresentation().getNaturalcoords()
          .toDouble();
      double[] parentNaturalCoords = el.getPointInParentelLocalsystem(id, embeddedNaturalCoords);
      IMatrix patentD = el.getShape().getDerivedShapeFunction(parentNaturalCoords, null);
      IVector cosDir = el.getLayerDirectorsCosines(embeddedNaturalCoords, id);
      IMatrix bSLinha = analysisModel.getBs(patentD, parentCn, cosDir);
      IMatrix bSColuna = bSLinha.transpose3();
      IMatrix eS = embeddedDegeneration.mountCs();
      double weight = embeddedDegeneration.getRepresentation().getWeight();
      double j = 1 / el.getLayerTransformation(embeddedNaturalCoords, id);
      bSColuna.mul(eS);
      bSColuna.mul(bSLinha);
      bSColuna.scale(weight * j);
      finalStiffnessMatrix.add(bSColuna);

    }

    return finalStiffnessMatrix;

  }

  /**
   * Method responsible for mounting the sub matrix kbs.
   * 
   * @param e Embedded element
   * @param id index of layer
   * @return kbs
   * @throws Exception
   */
  public IMatrix getIncrementalKbs(Element e, int id) throws Exception {

    ReinforcedElement el = (ReinforcedElement) e;
    int nOfPparenEquShapes = el.getShape().getNumberOfNodes();
    int nOfLayerEquShapes = el.getLayer(id).getShape().getNumberOfNodes();
    IMatrix finalStiffnessMatrix = new IMatrix(nOfLayerEquShapes, nOfPparenEquShapes * 2);

    ListIterator<Degeneration> gnsEmbedded = (ListIterator<Degeneration>) el.getLayer(id)
        .getDegenerations().listIterator();
    CompositeReinforcedConcrete analysisModel = (CompositeReinforcedConcrete) (el
        .getAnalysisModel());
    IMatrix parentCn = el.getParentCartesianNodalCoordsMatrix();
    IMatrix embeddedCn = el.getLayerCartesianNodalCoordsMatrix(id);

    while (gnsEmbedded.hasNext()) {

      Degeneration embeddedDegeneration = gnsEmbedded.next();
      double[] embeddedNaturalCoords = embeddedDegeneration.getRepresentation().getNaturalcoords()
          .toDouble();
      double[] parentNaturalCoords = el.getPointInParentelLocalsystem(id, embeddedNaturalCoords);
      IMatrix patentD = el.getShape().getDerivedShapeFunction(parentNaturalCoords, null);
      IVector cosDir = el.getLayerDirectorsCosines(embeddedNaturalCoords, id);
      IMatrix bS = analysisModel.getBs(patentD, parentCn, cosDir);
      IMatrix eS = embeddedDegeneration.mountCt();
      IMatrix embeddedD = el.getLayer(id).getShape().getDerivedShapeFunction(embeddedNaturalCoords,
          embeddedCn);
      String bonAm = ((ReinforcedLayer) el.getLayer(id)).getBondAnalysisModel().getLabel();
      IMatrix bB = (analysisModel.getBondInternalVariablesOperator(embeddedD, embeddedCn, bonAm))
          .transpose3();
      bB.mul(eS);
      bB.mul(bS);
      double weight = embeddedDegeneration.getRepresentation().getWeight();
      double j = 1 / el.getLayerTransformation(embeddedNaturalCoords, id);
      bB.scale(j * weight);
      finalStiffnessMatrix.add(bB);
    }
    return finalStiffnessMatrix;
  }

  /**
   * Method responsible for mounting the sub matrix kbs.
   * 
   * @param e Embedded element
   * @param id index of layer
   * @return kbs
   * @throws Exception
   */
  public IMatrix getTotalKbs(Element e, int id) throws Exception {

    ReinforcedElement el = (ReinforcedElement) e;
    CompositeReinforcedConcrete analysisModel = (CompositeReinforcedConcrete) (el
        .getAnalysisModel());
    int nDOFParent = analysisModel.getParentAnalysisModel()
        .getNumberOfDOF(el.getParentIncidence().size());
    int nDOFLayer = el.getLayer(id).getShape().getNumberOfNodes();
    IMatrix finalStiffnessMatrix = new IMatrix(nDOFLayer, nDOFParent);

    ListIterator<Degeneration> gnsEmbedded = (ListIterator<Degeneration>) el.getLayer(id)
        .getDegenerations().listIterator();
    IMatrix parentCn = el.getParentCartesianNodalCoordsMatrix();
    IMatrix embeddedCn = el.getLayerCartesianNodalCoordsMatrix(id);

    while (gnsEmbedded.hasNext()) {

      Degeneration embeddedDegeneration = gnsEmbedded.next();
      double[] embeddedNaturalCoords = embeddedDegeneration.getRepresentation().getNaturalcoords()
          .toDouble();
      double[] parentNaturalCoords = el.getPointInParentelLocalsystem(id, embeddedNaturalCoords);
      IMatrix patentD = el.getShape().getDerivedShapeFunction(parentNaturalCoords, null);
      IVector cosDir = el.getLayerDirectorsCosines(embeddedNaturalCoords, id);
      IMatrix bS = analysisModel.getBs(patentD, parentCn, cosDir);
      IMatrix eS = embeddedDegeneration.mountCs();
      IMatrix embeddedD = el.getLayer(id).getShape().getDerivedShapeFunction(embeddedNaturalCoords,
          embeddedCn);
      String bonAm = ((ReinforcedLayer) el.getLayer(id)).getBondAnalysisModel().getLabel();
      IMatrix bB = (analysisModel.getBondInternalVariablesOperator(embeddedD, embeddedCn, bonAm))
          .transpose3();
      bB.mul(eS);
      bB.mul(bS);
      double weight = embeddedDegeneration.getRepresentation().getWeight();
      double j = 1 / el.getLayerTransformation(embeddedNaturalCoords, id);
      bB.scale(j * weight);
      finalStiffnessMatrix.add(bB);
    }

    return finalStiffnessMatrix;
  }

  /**
   * Method responsible for mounting the sub matrix kc.
   * 
   * @param e Embedded element
   * @return kc
   * @throws Exception
   */
  public IMatrix getIncrementalKc(Element e) throws Exception {

    ReinforcedElement el = (ReinforcedElement) e;
    int numberOfDegreesOfFreedom = el.getParentNumberOfDegreesOfFreedom();
    IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    ListIterator<Degeneration> gns = el.getDegenerations().listIterator();
    AnalysisModel analysisModel = ((CompositeReinforcedConcrete) el.getAnalysisModel())
        .getParentAnalysisModel();
    Shape shape = el.getShape();
    IMatrix cartesianNodalCoordsMatrix = el.getParentCartesianNodalCoordsMatrix();

    while (gns.hasNext()) {

      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords,
          cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords,
          cartesianNodalCoordsMatrix);
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction,
          secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      IMatrix matrixC = degeneration.mountCt();
      IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);
      double intFactor = analysisModel.getIntegrationFactor(shapeFunction,
          cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction,
          cartesianNodalCoordsMatrix);
      double coeff = e.getElmCoefficient();
      stiffnessMatrix.setScale(weight * jac * intFactor * coeff);
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction,
          cartesianNodalCoordsMatrix);
      stiffnessMatrix.mul(matrixT);
      matrixT.transpose();
      matrixT.mul(stiffnessMatrix);
      finalStiffnessMatrix.add(matrixT);
    }
    return (finalStiffnessMatrix);

  };

  /**
   * Method responsible for mounting the sub matrix kc.
   * 
   * @param e Embedded element
   * @return kc
   * @throws Exception
   */
  public IMatrix getTotalKc(Element e) throws Exception {

    ReinforcedElement el = (ReinforcedElement) e;
    int numberOfDegreesOfFreedom = el.getParentNumberOfDegreesOfFreedom();
    IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    ListIterator<Degeneration> gns = el.getDegenerations().listIterator();
    AnalysisModel analysisModel = ((CompositeReinforcedConcrete) el.getAnalysisModel())
        .getParentAnalysisModel();
    Shape shape = el.getShape();
    IMatrix cartesianNodalCoordsMatrix = el.getParentCartesianNodalCoordsMatrix();

    while (gns.hasNext()) {

      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords,
          cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords,
          cartesianNodalCoordsMatrix);
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction,
          secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      IMatrix matrixC = degeneration.mountCs();
      IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);
      double intFactor = analysisModel.getIntegrationFactor(shapeFunction,
          cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction,
          cartesianNodalCoordsMatrix);
      double coeff = e.getElmCoefficient();
      stiffnessMatrix.setScale(weight * jac * intFactor * coeff);
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction,
          cartesianNodalCoordsMatrix);
      stiffnessMatrix.mul(matrixT);
      matrixT.transpose();
      matrixT.mul(stiffnessMatrix);
      finalStiffnessMatrix.add(matrixT);
    }
    return (finalStiffnessMatrix);

  };

  /** {@inheritDoc} */
  @Override
  public IMatrix getIncrementalC(Element e) throws Exception {

    ReinforcedElement el = (ReinforcedElement) e;
    int parentNDF = el.getParentNumberOfDegreesOfFreedom();
    int emdeddedNDF = 0;
    for (int i = 0; i < el.getLayers().size(); i++) {
      emdeddedNDF = emdeddedNDF + ((ReinforcedElement) (el)).getLayerNDOF(i);
    }

    IMatrix stiffnessMatrix = new IMatrix(parentNDF + emdeddedNDF, parentNDF + emdeddedNDF);

    stiffnessMatrix.add(this.getIncrementalK(el), 0, 0);
    stiffnessMatrix.add(this.getIncrementalKc(el), 0, 0);

    return stiffnessMatrix;
  }

  /** {@inheritDoc} */

  public IMatrix getTotalC(Element e) throws Exception {

    ReinforcedElement el = (ReinforcedElement) e;
    int parentNDF = el.getParentNumberOfDegreesOfFreedom();
    int emdeddedNDF = 0;

    for (int i = 0; i < el.getLayers().size(); i++) {
      emdeddedNDF = emdeddedNDF + ((ReinforcedElement) (el)).getLayerNDOF(i);
    }
    IMatrix stiffnessMatrix = new IMatrix(parentNDF + emdeddedNDF, parentNDF + emdeddedNDF);

    stiffnessMatrix.add(this.getTotalK(el), 0, 0);
    stiffnessMatrix.add(this.getTotalKc(el), 0, 0);

    return stiffnessMatrix;

  }

  /** {@inheritDoc} */
  public IMatrix getC(Element e) throws Exception {
    return this.getTotalC(e);
  }

  /** {@inheritDoc} */
  public IVector getQs(Element e, int i) throws Exception {

    ReinforcedElement el = (ReinforcedElement) e;
    int parentNDF = el.getParentNumberOfDegreesOfFreedom();
    IVector finalQs = new IVector(parentNDF);

    ListIterator<Degeneration> gnsEmbedded = (ListIterator<Degeneration>) el.getLayer(i)
        .getDegenerations().listIterator();
    CompositeReinforcedConcrete analysisModel = (CompositeReinforcedConcrete) (el
        .getAnalysisModel());
    IMatrix parentCn = el.getParentCartesianNodalCoordsMatrix();

    while (gnsEmbedded.hasNext()) {

      Degeneration embeddedDegeneration = gnsEmbedded.next();
      double[] embeddedNaturalCoords = embeddedDegeneration.getRepresentation().getNaturalcoords()
          .toDouble();
      double[] parentNaturalCoords = el.getPointInParentelLocalsystem(i, embeddedNaturalCoords);
      IMatrix patentD = el.getShape().getDerivedShapeFunction(parentNaturalCoords, null);
      IVector cosDir = el.getLayerDirectorsCosines(embeddedNaturalCoords, i);
      IMatrix bS = analysisModel.getBs(patentD, parentCn, cosDir).transpose3();
      IVector steelStress = el.getDegenerationDualInternalVariablesofLayer(embeddedDegeneration, i);
      double weight = embeddedDegeneration.getRepresentation().getWeight();
      double j = 1 / el.getLayerTransformation(embeddedNaturalCoords, i);

      IVector steelPart = bS.mul(steelStress);
      steelPart.scale(j * weight);
      finalQs.add(steelPart);
      steelPart.zero();
    }

    return finalQs;
  }

  /** {@inheritDoc} */
  public IVector getQb(Element e, int i) throws Exception {

    ReinforcedElement el = (ReinforcedElement) e;
    CompositeReinforcedConcrete analysisModel = (CompositeReinforcedConcrete) (el
        .getAnalysisModel());
    ListIterator<Degeneration> gnsBond = (ListIterator<Degeneration>) ((ReinforcedLayer) el
        .getLayer(i)).getBondDegenerations().listIterator();
    ListIterator<Degeneration> gnsEmbedded = (ListIterator<Degeneration>) el.getLayer(i)
        .getDegenerations().listIterator();
    IMatrix cN = el.getLayerCartesianNodalCoordsMatrix(i);
    String bonAm = ((ReinforcedLayer) el.getLayer(i)).getBondAnalysisModel().getLabel();
    Shape embeddedShape = el.getLayer(i).getShape();
    int bondNDF = el.getLayer(i).getShape().getNumberOfNodes();
    IVector qb = new IVector(bondNDF);
    IVector finalQb = new IVector(bondNDF);
    finalQb.zero();

    while (gnsBond.hasNext()) {

      Degeneration bondDegeneration = gnsBond.next();
      Degeneration embeddedDegeneration = gnsEmbedded.next();
      double[] naturalCoords = bondDegeneration.getRepresentation().getNaturalcoords().toDouble();

      IVector shapeFunction = embeddedShape.getShapeFunction(naturalCoords, cN);
      IMatrix shapeFunctionColuna = new IMatrix(shapeFunction.getSize(), 1);
      IMatrix shapeFunctionLinha = new IMatrix(1, shapeFunction.getSize());
      shapeFunctionColuna.setColumn(0, shapeFunction);
      shapeFunctionLinha.setRow(0, shapeFunction);
      IMatrix d = embeddedShape.getDerivedShapeFunction(naturalCoords, cN);
      IMatrix bB = analysisModel.getBondInternalVariablesOperator(d, cN, bonAm).transpose3();

      IVector steelStress = el.getDegenerationDualInternalVariablesofLayer(embeddedDegeneration, i);
      IVector bondStress = el.getDegenerationDualInternalVariablesofBond(bondDegeneration, i);

      double oS = bondDegeneration.getGeometricProperties().getArea();
      double j = 1 / el.getLayerTransformation(naturalCoords, i);
      double weight = bondDegeneration.getRepresentation().getWeight();

      IVector steelPart = bB.mul(steelStress);
      IVector bondPart = shapeFunctionColuna.mul(bondStress).scale2(oS);
      qb = steelPart.add2(bondPart);
      qb.scale(j * weight);
      finalQb.add(qb);
      qb.zero();
    }

    return finalQb;
  }

  /** {@inheritDoc} */
  public IMatrix getTotalK(Element e) throws Exception {

    ReinforcedElement el = (ReinforcedElement) e;
    int parentNDF = el.getParentNumberOfDegreesOfFreedom();
    int emdeddedNDF = 0;
    for (int i = 0; i < el.getLayers().size(); i++) {
      emdeddedNDF = emdeddedNDF + ((ReinforcedElement) (el)).getLayerNDOF(i);
    }
    IMatrix stiffnessMatrix = new IMatrix(parentNDF + emdeddedNDF, parentNDF + emdeddedNDF);

    int nlayers = ((ReinforcedElement) (el)).getLayers().size();
    int j = 0;

    // Locação das matrizes Kss
    for (int i = 0; i < nlayers; i++) {
      stiffnessMatrix.add(this.getTotalKss(el, i), 0, 0);
    }

    // Locação das matrizes Ksb
    j = parentNDF;
    for (int i = 0; i < nlayers; i++) {
      stiffnessMatrix.add(this.getTotalKbs(el, i).transpose3(), 0, j);
      j = j + ((ReinforcedElement) (el)).getLayerNDOF(i);
    }

    // Locação das matrizes Kbs
    j = 0;
    for (int i = 0; i < nlayers; i++) {
      stiffnessMatrix.add(this.getTotalKbs(el, i), parentNDF + j, 0);
      j = j + ((ReinforcedElement) (el)).getLayerNDOF(i);
    }

    // Locação das matrizes Kbb
    j = 0;
    for (int i = 0; i < nlayers; i++) {
      stiffnessMatrix.add(this.getTotalKbb(el, i), parentNDF + j, parentNDF + j);
      j = j + ((ReinforcedElement) (el)).getLayerNDOF(i);

    }
    return stiffnessMatrix;

  }

  /** {@inheritDoc} */
  public IMatrix getIncrementalK(Element e) throws Exception {

    ReinforcedElement el = (ReinforcedElement) e;
    int parentNDF = el.getParentNumberOfDegreesOfFreedom();
    int emdeddedNDF = 0;
    for (int i = 0; i < el.getLayers().size(); i++) {
      emdeddedNDF = emdeddedNDF + ((ReinforcedElement) (el)).getLayerNDOF(i);
    }
    IMatrix stiffnessMatrix = new IMatrix(parentNDF + emdeddedNDF, parentNDF + emdeddedNDF);

    int nlayers = ((ReinforcedElement) (el)).getLayers().size();
    int j = 0;

    // Locação das matrizes Kss
    for (int i = 0; i < nlayers; i++) {
      stiffnessMatrix.add(this.getIncrementalKss(el, i), 0, 0);
    }

    // Locação das matrizes Ksb
    j = parentNDF;
    for (int i = 0; i < nlayers; i++) {
      stiffnessMatrix.add(this.getIncrementalKbs(el, i).transpose3(), 0, j);
      j = j + ((ReinforcedElement) (el)).getLayerNDOF(i);
    }

    // Locação das matrizes Kbs
    j = 0;

    for (int i = 0; i < nlayers; i++) {
      stiffnessMatrix.add(this.getIncrementalKbs(el, i), parentNDF + j, 0);
      j = j + ((ReinforcedElement) (el)).getLayerNDOF(i);
    }

    // Locação das matrizes Kbb
    j = 0;
    for (int i = 0; i < nlayers; i++) {
      stiffnessMatrix.add(this.getIncrementalKbb(el, i), parentNDF + j, parentNDF + j);
      j = j + ((ReinforcedElement) (el)).getLayerNDOF(i);

    }
    return stiffnessMatrix;

  }

  /**
   * Mounts the problem equation's matrix F for parent part.
   * 
   * @return a matrix with the F values
   * @param e The element for which the matrix will be mounted
   * @throws Exception An Exception can be thrown
   */
  public IVector getFParent(Element e) throws Exception {

    ReinforcedElement el = (ReinforcedElement) e;
    int numberOfDegreesOfFreedom = el.getParentNumberOfDegreesOfFreedom();
    IVector internalForce = new IVector(numberOfDegreesOfFreedom);
    internalForce.zero();
    ListIterator<Degeneration> gns = el.getDegenerations().listIterator();
    AnalysisModel analysisModel = ((CompositeReinforcedConcrete) el.getAnalysisModel())
        .getParentAnalysisModel();
    Shape shape = el.getShape();
    IMatrix cartesianNodalCoordsMatrix = el.getParentCartesianNodalCoordsMatrix();

    while (gns.hasNext()) {

      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords,
          cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords,
          cartesianNodalCoordsMatrix);
      IVector f = new IVector(numberOfDegreesOfFreedom);
      double intFactor = analysisModel.getIntegrationFactor(shapeFunction,
          cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction,
          secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      matrixB.transpose();
      f.mul(matrixB, ((ParametricElement) el).getDegenerationDualInternalVariables(degeneration));
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction,
          cartesianNodalCoordsMatrix);
      double weight = degeneration.getRepresentation().getWeight();
      double integrationCoef = (weight * jac * intFactor * (el.getElmCoefficient()));
      f.scale(integrationCoef);
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction,
          cartesianNodalCoordsMatrix);
      matrixT.transpose();
      internalForce.add(matrixT.mul(f));
    }
    return internalForce;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getF(Element e) throws Exception {

    ReinforcedElement el = (ReinforcedElement) e;
    int nDOFLayer = 0;
    for (int i = 0; i < el.getLayers().size(); i++) {
      nDOFLayer = nDOFLayer + el.getLayerNDOF(i);
    }

    int nDOFParent = el.getParentNumberOfDegreesOfFreedom();
    IVector internalForce = new IVector(nDOFLayer + nDOFParent);
    internalForce.zero();

    internalForce.add(this.getFParent(el), 0);

    // Alocando os valores referentes as camadas de armadura
    for (int i = 0; i < el.getLayers().size(); i++) {
      internalForce.add(this.getQs(el, i), 0);
    }

    int j = nDOFParent;

    for (int i = 0; i < el.getLayers().size(); i++) {
      IVector aux = (this.getQb(el, i));
      internalForce.add2(aux, j);
      j = j + el.getLayerNDOF(i);
    }

    return internalForce;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Line || am instanceof Plane || am instanceof PolarPlane
        || am instanceof TimoshenkoSpaceFrame || am instanceof EulerSpaceFrame
        || am instanceof ReissnerMindlinPlate || am instanceof KirchhoffPlate
        || am instanceof Solid) {
      return true;
    }
    return false;
  }

}
