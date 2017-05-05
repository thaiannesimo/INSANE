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
import br.ufmg.dees.insane.analysismodel.FrameElmAnalysis;
import br.ufmg.dees.insane.analysismodel.GeometricallyNonLinearAnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.CoRotationalBar;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import java.util.ListIterator;

/**
 * Problem Driver for coupled physically-geometrically non-linear problems using the CoRotational Formulation.
 * The model divides the stiffness matrix in three parts: the Elastic, the Geometric and the Geometric of
 * higher order terms. The first two are mandatory for every co-rotational formulation.
 * The third appears when the approximation applied for any generalized strain is of quadratic order or higher.
 * More details in Yshii (2002).
 * 
 * Element: CoRotationalBar
 * AnalysisModel: GeometricallyNonLinearAnalysisModel
 *   
 * @author Joao Felipe Melo, Roque Pitangueira
 * @since April 2017
 */
public class GeometricallyPhysicallyNonLinearCR extends Parametric {

  private static final long serialVersionUID = 1L;


  public String getLabel() {
    return "GeometricallyPhysicallyNonLinearCR";
  }


  public IMatrix getIncrementalC(Element e) throws Exception {
    IMatrix k = new IMatrix(6, 6);
    k.add(this.getConstitutiveStiffnessMatrix(e));
    k.add(this.getGeometricStiffnessMatrix(e));
    k.add(this.getHigherOrderGeometricStiffnessMatrix(e));
    return k;
  }

  /**
   * @param e element
   * @return matrix
   * @throws Exception 
   */
  public IMatrix getConstitutiveStiffnessMatrix(Element e) throws Exception {
    
    AnalysisModel am = e.getAnalysisModel();
    IMatrix cn = e.getCartesianNodalCoordsMatrix();
    IMatrix u = e.getCartesianNodalDisplacementsMatrix();
    double alfa = ((CoRotationalBar) e).getAlfa();
    IVector coRotRot = ((CoRotationalBar) e).getCoRotatedRotations();
    IMatrix corottransf = ((GeometricallyNonLinearAnalysisModel) am).getCoRotationalTransformationMatrix(u, cn, alfa);

    IMatrix kelastic = new IMatrix(6, 6);
    
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    
    while (gns.hasNext()) {
      
        Degeneration dg = gns.next();
          IMatrix matrixC = dg.mountCt();
          double nc = dg.getRepresentation().getNaturalcoords().getCsi1();
          IMatrix b = ((GeometricallyNonLinearAnalysisModel) am).getInternalVariablesOperator(u, cn, nc, coRotRot);
                
        IMatrix klocalaux = new IMatrix(3, 2);
        klocalaux.mulTransposeLeft(b, matrixC);
        IMatrix klocal = new IMatrix(3, 3);
        klocal.mul(klocalaux, b);
        
        IMatrix kglobalaux = new IMatrix(6, 3);
        kglobalaux.mulTransposeLeft(corottransf, klocal);
        IMatrix kelasticglobal = new IMatrix(6, 6);
        kelasticglobal.mul(kglobalaux, corottransf);
        
        double jac = ((GeometricallyNonLinearAnalysisModel) am).getJacobianTransformation(cn);
        double weight = dg.getRepresentation().getWeight();
        double coeff = e.getElmCoefficient();
        double integrationCoef = (weight * jac * coeff);
        
        kelasticglobal.scale(integrationCoef);
        
        kelastic.add(kelasticglobal);
    }

    return kelastic;
  }

  /**
   * @param e element
   * @return matrix
   * @throws Exception 
   */
  public IMatrix getGeometricStiffnessMatrix(Element e) throws Exception {

    double l = ((CoRotationalBar) e).getL();
    AnalysisModel am = e.getAnalysisModel();
    IMatrix cn = e.getCartesianNodalCoordsMatrix();
    IMatrix u = e.getCartesianNodalDisplacementsMatrix();
    double alfa = ((CoRotationalBar) e).getAlfa();
    IVector coRotRot = ((CoRotationalBar) e).getCoRotatedRotations();
    
    IVector fc = new IVector(3);
    
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    
    while (gns.hasNext()) {
      
      Degeneration dg = gns.next();
      
      double nc = dg.getRepresentation().getNaturalcoords().getCsi1();
    
      IVector v = ((GeometricallyNonLinearAnalysisModel) am).getInternalVariablesVector(u, cn, nc, coRotRot);

      IVector sigma = dg.mountDualInternalVariableVector(v);
      
      IMatrix b = ((GeometricallyNonLinearAnalysisModel) am).getInternalVariablesOperator(u, cn, nc, coRotRot);
      
      b.transpose();
      
      IVector f = b.mul(sigma);
      
      double jac = ((GeometricallyNonLinearAnalysisModel) am).getJacobianTransformation(cn);
      double weight = dg.getRepresentation().getWeight();
      double coeff = e.getElmCoefficient();
      double integrationCoef = (weight * jac * coeff);

      f.scale(integrationCoef);
      
      fc.add(f);
  }
    
    double fc1 = fc.getElement(0);
    double fc2 = fc.getElement(1);
    double fc3 = fc.getElement(2);
    
    IMatrix r = ((GeometricallyNonLinearAnalysisModel) am).getR(alfa);
    IMatrix z = ((GeometricallyNonLinearAnalysisModel) am).getZ(alfa);

    IMatrix rtranspose = new IMatrix(r);
    rtranspose.transpose();

    IMatrix ztranspose = new IMatrix(z);
    ztranspose.transpose();

    IMatrix aux1 = new IMatrix(6, 6);
    aux1.mul(z, ztranspose);
    aux1.scale(fc1 / l);

    IMatrix aux2 = new IMatrix(6, 6);
    aux2.mul(r, ztranspose);

    IMatrix aux3 = new IMatrix(6, 6);
    aux3.mul(z, rtranspose);
    aux3.add(aux2);
    aux3.scale((fc2 + fc3) / (l * l));

    IMatrix kg = new IMatrix(6, 6);
    kg.add(aux1, aux3);

    return kg;
  }
  
  /**
   * @param e element
   * @return matrix
   * @throws Exception 
   */
  public IMatrix getHigherOrderGeometricStiffnessMatrix(Element e) throws Exception {
    
    AnalysisModel am = e.getAnalysisModel();
    IMatrix cn = e.getCartesianNodalCoordsMatrix();
    IMatrix u = e.getCartesianNodalDisplacementsMatrix();
    double alfa = ((CoRotationalBar) e).getAlfa();
    IVector coRotRot = ((CoRotationalBar) e).getCoRotatedRotations();
    
    IMatrix kHigherOrder = new IMatrix(6, 6);
    
    IVector order = ((GeometricallyNonLinearAnalysisModel) am).getStressStrainApproximationOrder();
    
    for (int i = 0; i < order.getSize(); i++) {
    if (order.getElement(i) >= 2) {

    double generalizedStress = 0;

    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    
    while (gns.hasNext()) {
      
        Degeneration dg = gns.next();
          
        double nc = dg.getRepresentation().getNaturalcoords().getCsi1();
        
        IVector v = ((GeometricallyNonLinearAnalysisModel) am).getInternalVariablesVector(u, cn, nc, coRotRot);

        IVector sigma = dg.mountDualInternalVariableVector(v);
        
        double jac = ((GeometricallyNonLinearAnalysisModel) am).getJacobianTransformation(cn);
        double weight = dg.getRepresentation().getWeight();
        double coeff = e.getElmCoefficient();
        double integrationCoef = (weight * jac * coeff);
        
        generalizedStress = generalizedStress + sigma.getElement(i) * integrationCoef;
        
    }

    IMatrix derivativeMatrix = ((GeometricallyNonLinearAnalysisModel) am).getSecondDerivativeOfStrains(i);
    
    derivativeMatrix.scale(generalizedStress);

    IMatrix coRotTransf = ((GeometricallyNonLinearAnalysisModel) am).getCoRotationalTransformationMatrix(u, cn, alfa);
    
    IMatrix coRotTransfTranspose = coRotTransf.transpose3();

    IMatrix k = new IMatrix(6, 3);
    k.mul(coRotTransfTranspose, derivativeMatrix);
    k.mul(coRotTransf);

    kHigherOrder.add(k);
    
    }
    }
    
    return kHigherOrder;
  }

  /**
   * @param e element
   * @return vector
   * @throws Exception 
   */
  public IVector getF(Element e) throws Exception {

    double l = ((CoRotationalBar) e).getL();

    double alfa = ((CoRotationalBar) e).getAlfa();
    IMatrix u = e.getCartesianNodalDisplacementsMatrix();
    IMatrix cn = e.getCartesianNodalCoordsMatrix();
    
    AnalysisModel am = e.getAnalysisModel();
    
    IVector coRotRot = ((CoRotationalBar) e).getCoRotatedRotations();
    
    IVector fc = new IVector(3);
    
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    
    while (gns.hasNext()) {
      
        Degeneration dg = gns.next();
        
        double nc = dg.getRepresentation().getNaturalcoords().getCsi1();
        
        IVector v = ((GeometricallyNonLinearAnalysisModel) am).getInternalVariablesVector(u, cn, nc, coRotRot);

        IVector sigma = dg.mountDualInternalVariableVector(v);
        
        IMatrix b = ((GeometricallyNonLinearAnalysisModel) am).getInternalVariablesOperator(u, cn, nc, coRotRot);
        
        b.transpose();
        
        IVector f = b.mul(sigma);
        
        double jac = ((GeometricallyNonLinearAnalysisModel) am).getJacobianTransformation(cn);
        double weight = dg.getRepresentation().getWeight();
        double coeff = e.getElmCoefficient();
        double integrationCoef = (weight * jac * coeff);

        f.scale(integrationCoef);
        
        fc.add(f);
    }
    
    double fc1 = fc.getElement(0);
    double fc2 = fc.getElement(1);
    double fc3 = fc.getElement(2);
    
    IVector flocal = new IVector(6);
    flocal.zero();

    flocal.setElement(0, -fc1);
    flocal.setElement(1, (fc2 + fc3) / l);
    flocal.setElement(2, fc2);
    flocal.setElement(3, fc1);
    flocal.setElement(4, -(fc2 + fc3) / l);
    flocal.setElement(5, fc3);

    IMatrix tTranspose = new IMatrix(((GeometricallyNonLinearAnalysisModel) am).getTransformationMatrix(alfa));
    tTranspose.transpose();

    IVector f = new IVector(6);
    f.zero();
    f.mul(tTranspose, flocal);

    return f;
  }
  
  @Override
  public IMatrix getC(Element e) throws Exception {
  
    AnalysisModel am = e.getAnalysisModel();
    IMatrix cn = e.getCartesianNodalCoordsMatrix();
    IMatrix u = e.getCartesianNodalDisplacementsMatrix();
    double alfa = ((CoRotationalBar) e).getAlfa();
    IVector coRotRot = ((CoRotationalBar) e).getCoRotatedRotations();
    IMatrix corottransf = ((GeometricallyNonLinearAnalysisModel) am).getCoRotationalTransformationMatrix(u, cn, alfa);
    
    IMatrix finalStiffnessMatrix = new IMatrix(6, 6);
    
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    
    while (gns.hasNext()) {
      
        Degeneration dg = gns.next();
        
          IMatrix matrixC = dg.mountC();

        double nc = dg.getRepresentation().getNaturalcoords().getCsi1();
        
        IMatrix b = ((GeometricallyNonLinearAnalysisModel) am).getInternalVariablesOperator(u, cn, nc, coRotRot);
        
        IMatrix kLocalAux = new IMatrix(3, 2);
        kLocalAux.mulTransposeLeft(b, matrixC);
        IMatrix kLocal = new IMatrix(3, 3);
        kLocal.mul(kLocalAux, b);
        
        IMatrix kGlobalAux = new IMatrix(6, 3);
        kGlobalAux.mulTransposeLeft(corottransf, kLocal);
        IMatrix kGlobal = new IMatrix(6, 6);
        kGlobal.mul(kGlobalAux, corottransf);
        
        double jac = ((GeometricallyNonLinearAnalysisModel) am).getJacobianTransformation(cn);
        double weight = dg.getRepresentation().getWeight();
        double coeff = e.getElmCoefficient();
        double integrationCoef = (weight * jac * coeff);
        
        kGlobal.scale(integrationCoef);
        
        finalStiffnessMatrix.add(kGlobal);
    }

    return finalStiffnessMatrix;
  }
  
  /** {@inheritDoc} */
  @Override
  public IMatrix getTotalC(Element e) throws Exception {
    int ndf = e.getNumberOfDegreesOfFreedom();
    IMatrix stiffnessMatrix = new IMatrix(ndf, ndf);
    IMatrix finalStiffnessMatrix = new IMatrix(ndf, ndf);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel aM = e.getAnalysisModel();
    IMatrix cn = e.getCartesianNodalCoordsMatrix();
    IMatrix u = e.getCartesianNodalDisplacementsMatrix();
    double alfa = ((CoRotationalBar) e).getAlfa();
    IVector coRotRot = ((CoRotationalBar) e).getCoRotatedRotations();
    
    while (gns.hasNext()) {
      Degeneration dg = gns.next();   
      double nc = dg.getRepresentation().getNaturalcoords().getCsi1();
      IMatrix matrixB = ((GeometricallyNonLinearAnalysisModel) aM).getInternalVariablesOperator(u, cn, nc, coRotRot);
      matrixB = dg.internalVariableOperatorModifier(matrixB);
      
      IMatrix matrixC = dg.mountC();
      
      IMatrix kAuxLinear = new IMatrix(ndf, matrixC.getNumCol());
      kAuxLinear.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(kAuxLinear, matrixB);
      IMatrix kGlobal = new IMatrix(ndf, ndf);
      
      IMatrix matrixT = ((GeometricallyNonLinearAnalysisModel) aM).getCoRotationalTransformationMatrix(u, cn, alfa);
      kGlobal.mulTransposeLeft(matrixT, stiffnessMatrix);
      kGlobal.mul(matrixT);
      double weight = dg.getRepresentation().getWeight();
      double jac = ((GeometricallyNonLinearAnalysisModel) aM).getJacobianTransformation(cn);
      double intFactor = ((GeometricallyNonLinearAnalysisModel) aM).getIntegrationFactor();
      double integrationCoef = (weight * jac * intFactor * (e.getElmCoefficient()));
      kGlobal.scale(integrationCoef);
      finalStiffnessMatrix.add(kGlobal);
    }
    return finalStiffnessMatrix;
  }
  
  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof FrameElmAnalysis) {
      return true;
    }
    return false;
  } 
}