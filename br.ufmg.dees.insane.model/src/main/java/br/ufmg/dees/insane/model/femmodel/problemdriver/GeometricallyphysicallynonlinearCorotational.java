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
import br.ufmg.dees.insane.analysismodel.GeometricallynonlinearAnalysismodel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.CoRotationalBar;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import java.util.ListIterator;

/**
 * Problem Driver for coupled physically-geometrically non-linear problems using 
 * the CoRotational Formulation.
 * The model divides the stiffness matrix in three parts: the Elastic, the Geometric 
 * and the Geometric of higher order terms. The first two are mandatory 
 * for every co-rotational formulation.
 * The third appears when the approximation applied for any generalized strain 
 * is of quadratic order or higher.
 * More details in Yshii (2002).
 * Element: CoRotationalBar
 * AnalysisModel: GeometricallyNonLinearAnalysisModel
 *   
 * @author Joao Felipe Melo, Roque Pitangueira
 * @since April 2017
 */
public class GeometricallyphysicallynonlinearCorotational extends Parametric {

  private static final long serialVersionUID = 1L;


  public String getLabel() {
    return "GeometricallyphysicallynonlinearCorotational";
  }

  /** {@inheritDoc}
  */  
  public IMatrix getIncrementalC(Element e) throws Exception {
    IMatrix k = new IMatrix(6, 6);
    k.add(this.getConstitutiveStiffnessMatrix(e));
    k.add(this.getGeometricStiffnessMatrix(e));
    k.add(this.getHigherOrderGeometricStiffnessMatrix(e));
    return k;
  }

  /**
   * The Constitutive Stiffness Matrix of the Co-Rotational element.
   * @param e element
   * @return matrix
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getConstitutiveStiffnessMatrix(Element e) throws Exception {
    AnalysisModel am = e.getAnalysisModel();
    IMatrix cn = e.getCartesianNodalCoordsMatrix();
    IMatrix u = e.getCartesianNodalDisplacementsMatrix();
    IMatrix corottransf = ((GeometricallynonlinearAnalysismodel) am)
        .getCoRotationalTransformationMatrix(u, cn, ((CoRotationalBar) e).getAlfa());
    IMatrix kelastic = new IMatrix(6, 6);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    while (gns.hasNext()) {
      Degeneration dg = gns.next();
      IMatrix matrixC = dg.mountCt();
      double nc = dg.getRepresentation().getNaturalcoords().getCsi1();
      IMatrix b = ((GeometricallynonlinearAnalysismodel) am)
          .getInternalVariablesOperator(u, cn, nc, ((CoRotationalBar) e).getCoRotatedRotations());
      IMatrix klocalaux = new IMatrix(3, 2);
      klocalaux.mulTransposeLeft(b, matrixC);
      IMatrix klocal = new IMatrix(3, 3);
      klocal.mul(klocalaux, b);
      IMatrix kglobalaux = new IMatrix(6, 3);
      kglobalaux.mulTransposeLeft(corottransf, klocal);
      IMatrix kelasticglobal = new IMatrix(6, 6);
      kelasticglobal.mul(kglobalaux, corottransf);
      double jac = ((GeometricallynonlinearAnalysismodel) am).getJacobianTransformation(cn);
      double weight = dg.getRepresentation().getWeight();
      double coeff = e.getElmCoefficient();
      double intFactor = ((GeometricallynonlinearAnalysismodel) am).getIntegrationFactor();
      double integrationCoef = (weight * jac * coeff * intFactor);
      kelasticglobal.scale(integrationCoef);
      kelastic.add(kelasticglobal);
    }
    return kelastic;
  }

  /**
   * The Geometric Stiffness Matrix of the Co-Rotational element.
   * @param e element
   * @return matrix
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getGeometricStiffnessMatrix(Element e) throws Exception {
    AnalysisModel am = e.getAnalysisModel();
    IMatrix cn = e.getCartesianNodalCoordsMatrix();
    IMatrix u = e.getCartesianNodalDisplacementsMatrix();
    IVector fc = new IVector(3);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    while (gns.hasNext()) {
      Degeneration dg = gns.next();
      double nc = dg.getRepresentation().getNaturalcoords().getCsi1();
      IVector v = ((GeometricallynonlinearAnalysismodel) am)
          .getInternalVariablesVector(u, cn, nc, ((CoRotationalBar) e).getCoRotatedRotations());
      IVector sigma = dg.mountDualInternalVariableVector(v);
      IMatrix b = ((GeometricallynonlinearAnalysismodel) am)
          .getInternalVariablesOperator(u, cn, nc, ((CoRotationalBar) e).getCoRotatedRotations());
      b.transpose();
      IVector f = b.mul(sigma);
      double jac = ((GeometricallynonlinearAnalysismodel) am).getJacobianTransformation(cn);
      double weight = dg.getRepresentation().getWeight();
      double coeff = e.getElmCoefficient();
      double intFactor = ((GeometricallynonlinearAnalysismodel) am).getIntegrationFactor();
      double integrationCoef = (weight * jac * coeff * intFactor);
      f.scale(integrationCoef);
      fc.add(f);
    }
    IMatrix r = ((GeometricallynonlinearAnalysismodel) am).getR(((CoRotationalBar) e).getAlfa());
    IMatrix z = ((GeometricallynonlinearAnalysismodel) am).getZ(((CoRotationalBar) e).getAlfa());
    IMatrix rtranspose = new IMatrix(r);
    rtranspose.transpose();
    IMatrix ztranspose = new IMatrix(z);
    ztranspose.transpose();
    IMatrix aux1 = new IMatrix(6, 6);
    aux1.mul(z, ztranspose);
    aux1.scale(fc.getElement(0) / ((CoRotationalBar) e).getL());
    IMatrix aux2 = new IMatrix(6, 6);
    aux2.mul(r, ztranspose);
    IMatrix aux3 = new IMatrix(6, 6);
    aux3.mul(z, rtranspose);
    aux3.add(aux2);
    aux3.scale((fc.getElement(1) + fc.getElement(2)) 
        / (((CoRotationalBar) e).getL() * ((CoRotationalBar) e).getL()));
    IMatrix kg = new IMatrix(6, 6);
    kg.add(aux1, aux3);
    return kg;
  }
  
  /**
   * The Higher Order Geometric Stiffness Matrix of the Co-Rotational element.
   * @param e element
   * @return matrix
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getHigherOrderGeometricStiffnessMatrix(Element e) throws Exception {
    AnalysisModel am = e.getAnalysisModel();
    IMatrix cn = e.getCartesianNodalCoordsMatrix();
    IMatrix u = e.getCartesianNodalDisplacementsMatrix();
    IMatrix khigherorder = new IMatrix(6, 6);
    IVector order = ((GeometricallynonlinearAnalysismodel) am)
        .getStressStrainApproximationOrder();
    for (int i = 0; i < order.getSize(); i++) {
      if (order.getElement(i) >= 2) {
        double generalizedStress = 0;
        ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
        while (gns.hasNext()) {
          Degeneration dg = gns.next();
          double nc = dg.getRepresentation().getNaturalcoords().getCsi1();
          IVector v = ((GeometricallynonlinearAnalysismodel) am)
              .getInternalVariablesVector(u, cn, nc, ((CoRotationalBar) e).getCoRotatedRotations());
          IVector sigma = dg.mountDualInternalVariableVector(v);
          double jac = ((GeometricallynonlinearAnalysismodel) am).getJacobianTransformation(cn);
          double weight = dg.getRepresentation().getWeight();
          double coeff = e.getElmCoefficient();
          double intFactor = ((GeometricallynonlinearAnalysismodel) am).getIntegrationFactor();
          double integrationCoef = (weight * jac * coeff * intFactor);
          generalizedStress = generalizedStress + sigma.getElement(i) * integrationCoef;
        }
        IMatrix derivativeMatrix = ((GeometricallynonlinearAnalysismodel) am)
            .getSecondDerivativeOfStrains(i);
        derivativeMatrix.scale(generalizedStress);
        IMatrix coRotTransf = ((GeometricallynonlinearAnalysismodel) am)
            .getCoRotationalTransformationMatrix(u, cn, ((CoRotationalBar) e).getAlfa());
        IMatrix coRotTransfTranspose = coRotTransf.transpose3();
        IMatrix k = new IMatrix(6, 3);
        k.mul(coRotTransfTranspose, derivativeMatrix);
        k.mul(coRotTransf);
        khigherorder.add(k);
      }
    }
    return khigherorder;
  }

  /** {@inheritDoc}
   */
  public IVector getF(Element e) throws Exception {
    IMatrix u = e.getCartesianNodalDisplacementsMatrix();
    IMatrix cn = e.getCartesianNodalCoordsMatrix();
    AnalysisModel am = e.getAnalysisModel();
    IVector fc = new IVector(3);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    while (gns.hasNext()) {
      Degeneration dg = gns.next();
      double nc = dg.getRepresentation().getNaturalcoords().getCsi1();
      IVector v = ((GeometricallynonlinearAnalysismodel) am)
          .getInternalVariablesVector(u, cn, nc, ((CoRotationalBar) e).getCoRotatedRotations());
      IVector sigma = dg.mountDualInternalVariableVector(v);
      IMatrix b = ((GeometricallynonlinearAnalysismodel) am)
          .getInternalVariablesOperator(u, cn, nc, ((CoRotationalBar) e).getCoRotatedRotations());
      b.transpose();
      IVector f = b.mul(sigma);
      double jac = ((GeometricallynonlinearAnalysismodel) am).getJacobianTransformation(cn);
      double weight = dg.getRepresentation().getWeight();
      double coeff = e.getElmCoefficient();
      double intFactor = ((GeometricallynonlinearAnalysismodel) am).getIntegrationFactor();
      double integrationCoef = (weight * jac * coeff * intFactor);
      f.scale(integrationCoef);
      fc.add(f);
    }
    IVector flocal = new IVector(6);
    flocal.zero();
    flocal.setElement(0, -fc.getElement(0));
    flocal.setElement(1, (fc.getElement(1) + fc.getElement(2)) / ((CoRotationalBar) e).getL());
    flocal.setElement(2, fc.getElement(1));
    flocal.setElement(3, fc.getElement(0));
    flocal.setElement(4, -(fc.getElement(1) + fc.getElement(2)) / ((CoRotationalBar) e).getL());
    flocal.setElement(5, fc.getElement(2));
    IMatrix ttranspose = new IMatrix(((GeometricallynonlinearAnalysismodel) am)
        .getTransformationMatrix(((CoRotationalBar) e).getAlfa()));
    ttranspose.transpose();
    IVector f = new IVector(6);
    f.zero();
    f.mul(ttranspose, flocal);
    return f;
  }
  
  /** {@inheritDoc}
   */
  public IMatrix getC(Element e) throws Exception {
  
    AnalysisModel am = e.getAnalysisModel();
    IMatrix cn = e.getCartesianNodalCoordsMatrix();
    IMatrix u = e.getCartesianNodalDisplacementsMatrix();
    IMatrix corottransf = ((GeometricallynonlinearAnalysismodel) am)
        .getCoRotationalTransformationMatrix(u, cn, ((CoRotationalBar) e).getAlfa());
    IMatrix finalStiffnessMatrix = new IMatrix(6, 6);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    while (gns.hasNext()) {
      Degeneration dg = gns.next();
      IMatrix matrixC = dg.mountC();
      double nc = dg.getRepresentation().getNaturalcoords().getCsi1();
      IMatrix b = ((GeometricallynonlinearAnalysismodel) am)
          .getInternalVariablesOperator(u, cn, nc, ((CoRotationalBar) e).getCoRotatedRotations());
      IMatrix klocalaux = new IMatrix(3, 2);
      klocalaux.mulTransposeLeft(b, matrixC);
      IMatrix klocal = new IMatrix(3, 3);
      klocal.mul(klocalaux, b);
      IMatrix kglobalaux = new IMatrix(6, 3);
      kglobalaux.mulTransposeLeft(corottransf, klocal);
      IMatrix kglobal = new IMatrix(6, 6);
      kglobal.mul(kglobalaux, corottransf);
      double jac = ((GeometricallynonlinearAnalysismodel) am).getJacobianTransformation(cn);
      double weight = dg.getRepresentation().getWeight();
      double coeff = e.getElmCoefficient();
      double integrationCoef = (weight * jac * coeff);
      kglobal.scale(integrationCoef);
      finalStiffnessMatrix.add(kglobal);
    }
    return finalStiffnessMatrix;
  }
  
  /** {@inheritDoc}
   */
  public IMatrix getTotalC(Element e) throws Exception {
    int ndf = e.getNumberOfDegreesOfFreedom();
    IMatrix stiffnessMatrix = new IMatrix(ndf, ndf);
    IMatrix finalStiffnessMatrix = new IMatrix(ndf, ndf);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel am = e.getAnalysisModel();
    IMatrix cn = e.getCartesianNodalCoordsMatrix();
    IMatrix u = e.getCartesianNodalDisplacementsMatrix();
    while (gns.hasNext()) {
      Degeneration dg = gns.next();   
      double nc = dg.getRepresentation().getNaturalcoords().getCsi1();
      IMatrix matrixB = ((GeometricallynonlinearAnalysismodel) am)
          .getInternalVariablesOperator(u, cn, nc, ((CoRotationalBar) e).getCoRotatedRotations());
      matrixB = dg.internalVariableOperatorModifier(matrixB);
      IMatrix matrixC = dg.mountC();
      IMatrix kauxlinear = new IMatrix(ndf, matrixC.getNumCol());
      kauxlinear.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(kauxlinear, matrixB);
      IMatrix kglobal = new IMatrix(ndf, ndf);
      IMatrix matrixT = ((GeometricallynonlinearAnalysismodel) am)
          .getCoRotationalTransformationMatrix(u, cn, ((CoRotationalBar) e).getAlfa());
      kglobal.mulTransposeLeft(matrixT, stiffnessMatrix);
      kglobal.mul(matrixT);
      double weight = dg.getRepresentation().getWeight();
      double jac = ((GeometricallynonlinearAnalysismodel) am).getJacobianTransformation(cn);
      double intFactor = ((GeometricallynonlinearAnalysismodel) am).getIntegrationFactor();
      double integrationCoef = (weight * jac * intFactor * (e.getElmCoefficient()));
      kglobal.scale(integrationCoef);
      finalStiffnessMatrix.add(kglobal);
    }
    return finalStiffnessMatrix;
  }
  
  /** {@inheritDoc} 
  */
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof GeometricallynonlinearAnalysismodel) {
      return true;
    }
    return false;
  } 
}