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
import br.ufmg.dees.insane.model.femmodel.element.CoRotationalFrameElement;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.FrameElement;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * Problem driver for geometrically non-linear analysis of Euler-Bernoulli plane frame elements with
 * both linear and nonlinear strain parcel. For more details: Yshii (2002).
 * Element: CoRotationalFrameElement
 * AnalysisModel: CoRotationalNLStrainPlaneFrameModel
 * 
 * @author Jonatas Medeiros, Joao Felipe Melo, and Roque Pitangueira
 * @since May 2010, last modified May 2017
 */
public class GeometricallynonlineareulernlstrainplaneframemodelCorotational 
    extends GeometricallynonlinearplaneframemodelCorotational {

  private static final long serialVersionUID = 1L;


  public String getLabel() {
    return "GeometricallynonlineareulernlstrainplaneframemodelCorotational";
  }

  /** {@inheritDoc}
  */  
  public IMatrix getConstitutiveStiffnessMatrix(Element e) {
    
    FrameElement e1 = (FrameElement) e;
    double elasticity = e1.getPropertiesArray()[1];
    double i = e1.getPropertiesArray()[6];
    double a = e1.getPropertiesArray()[7];
    
    double lo = ((CoRotationalFrameElement) e).getL0();
    double alfa = ((CoRotationalFrameElement) e).getAlfa();
    
    IMatrix u = e.getCartesianNodalDisplacementsMatrix();
    IMatrix cn = e.getCartesianNodalCoordsMatrix();
    
    AnalysisModel am = e.getAnalysisModel();
    
    IVector coRotRot = ((CoRotationalFrameElement) e).getCoRotatedRotations();
    double thetaZ1 = coRotRot.getElement(0);
    double thetaZ2 = coRotRot.getElement(1);
    double thetaZ12 = thetaZ1 * thetaZ1;
    double thetaZ22 = thetaZ2 * thetaZ2;

    IMatrix kelasticaux1 = new IMatrix(3, 3);

    kelasticaux1.setElement(0, 0, a);
    kelasticaux1.setElement(0, 1, ((a * lo) / 30) * (4 * thetaZ1 - thetaZ2));
    kelasticaux1.setElement(0, 2, ((a * lo) / 30) * (4 * thetaZ2 - thetaZ1));

    kelasticaux1.setElement(1, 0, ((a * lo) / 30) * (4 * thetaZ1 - thetaZ2));
    kelasticaux1.setElement(1, 1, 4 * i + ((a * lo * lo) / (900)) 
        * (16 * thetaZ12 - 8 * thetaZ1 * thetaZ2 + thetaZ22));
    kelasticaux1.setElement(1, 2, 2 * i + ((a * lo * lo) / (900)) 
        * (4 * thetaZ1 - thetaZ2) * (4 * thetaZ2 - thetaZ1));

    kelasticaux1.setElement(2, 0, ((a * lo) / 30) * (4 * thetaZ2 - thetaZ1));
    kelasticaux1.setElement(2, 1, 2 * i + ((a * lo * lo) / (900)) 
        * (4 * thetaZ1 - thetaZ2) * (4 * thetaZ2 - thetaZ1));
    kelasticaux1.setElement(2, 2, 4 * i + ((a * lo * lo) / (900)) 
        * (16 * thetaZ22 - 8 * thetaZ1 * thetaZ2 + thetaZ12));

    double scalar = elasticity / lo;
    kelasticaux1.scale(scalar);

    IMatrix coRotTransfMatrix = ((GeometricallynonlinearAnalysismodel) am)
        .getCoRotationalTransformationMatrix(u, cn, alfa);
    
    IMatrix coRotTransfMatrixTranspose = coRotTransfMatrix.transpose3();

    IMatrix kelastic = new IMatrix(6, 3);
    kelastic.mul(coRotTransfMatrixTranspose, kelasticaux1);
    kelastic.mul(coRotTransfMatrix);

    return kelastic;
  }

  /** {@inheritDoc}
  */  
  public IMatrix getGeometricStiffnessMatrix(Element e) {
    
    FrameElement e1 = (FrameElement) e;
    double elasticity;
    elasticity = e1.getPropertiesArray()[1];
    double iz;
    iz = e1.getPropertiesArray()[6];
    double a = e1.getPropertiesArray()[7];
    
    double l = ((CoRotationalFrameElement) e).getL();
    double lo = ((CoRotationalFrameElement) e).getL0();
    double alfa;
    alfa = ((CoRotationalFrameElement) e).getAlfa();
    AnalysisModel am;
    am = e.getAnalysisModel();
    
    IVector thetas = ((CoRotationalFrameElement) e).getCoRotatedRotations();
    double thetaZ1 = thetas.getElement(0);
    double thetaZ2 = thetas.getElement(1);

    double thetaZ12 = thetaZ1 * thetaZ1;
    double thetaZ13 = thetaZ1 * thetaZ1 * thetaZ1;
    double thetaZ22 = thetaZ2 * thetaZ2;
    double thetaZ23 = thetaZ2 * thetaZ2 * thetaZ2;

    double u2 = l - lo;
    double fc1;
    double fc2;
    double fc3;
    fc1 = elasticity * a * (u2 / lo + (2 * thetaZ12 - thetaZ1 
        * thetaZ2 + 2 * thetaZ22) / 30);
    fc2 = elasticity * ((a * u2 / 30) * (4 * thetaZ1 - thetaZ2) 
        + a * (lo / 900) * (8 * thetaZ13 - 6 * thetaZ12 * thetaZ2 
            + 9 * thetaZ1 * thetaZ22 - 2 * thetaZ23) + (2 * iz / lo) * (2 * thetaZ1 + thetaZ2));
    fc3 = elasticity * ((a * u2 / 30) * (4 * thetaZ2 - thetaZ1) 
        + a * (lo / 900) * (8 * thetaZ23 - 6 * thetaZ22 * thetaZ1 
            + 9 * thetaZ12 * thetaZ2 - 2 * thetaZ13) + (2 * iz / lo) * (2 * thetaZ2 + thetaZ1));

    IMatrix r = ((GeometricallynonlinearAnalysismodel) am).getR(alfa);
    IMatrix z = ((GeometricallynonlinearAnalysismodel) am).getZ(alfa);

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
  
  /** {@inheritDoc}
  */  
  public IMatrix getHigherOrderGeometricStiffnessMatrix(Element e) {
    
    FrameElement e1 = (FrameElement) e;
    double a = e1.getPropertiesArray()[7];
    double elasticity = e1.getPropertiesArray()[1];
    
    double l = ((CoRotationalFrameElement) e).getL();
    double lo = ((CoRotationalFrameElement) e).getL0();

    double alfa = ((CoRotationalFrameElement) e).getAlfa();
    IMatrix u = e.getCartesianNodalDisplacementsMatrix();
    IMatrix cn = e.getCartesianNodalCoordsMatrix();
    
    AnalysisModel am = e.getAnalysisModel();
    
    IVector thetas = ((CoRotationalFrameElement) e).getCoRotatedRotations();
    double thetaZ1 = thetas.getElement(0);
    double thetaZ2 = thetas.getElement(1);

    double thetaZ12 = thetaZ1 * thetaZ1;
    double thetaZ22 = thetaZ2 * thetaZ2;

    double u2 = l - lo;
    
    double generalizedNormalStress = elasticity * a * ((u2 / lo) 
        + (thetaZ12 / 15) + (thetaZ22 / 15) - (thetaZ1 * thetaZ2 / 30)); 
    
    IMatrix derivativeMatrix = new IMatrix(3, 3);
    
    derivativeMatrix.setElement(1, 1,  4);
    derivativeMatrix.setElement(1, 2, -1);
    derivativeMatrix.setElement(2, 1, -1);
    derivativeMatrix.setElement(2, 2,  4);
    
    derivativeMatrix.scale(generalizedNormalStress * lo / 30);

    IMatrix coRotTransf = ((GeometricallynonlinearAnalysismodel) am)
        .getCoRotationalTransformationMatrix(u, cn, alfa);

    IMatrix coRotTransfTranspose = coRotTransf.transpose3();

    IMatrix khigherorder = new IMatrix(6, 3);
    khigherorder.mul(coRotTransfTranspose, derivativeMatrix);
    khigherorder.mul(coRotTransf);

    return khigherorder;
  }

  /** {@inheritDoc}
  */  
  public IVector getF(Element e) {
    
    FrameElement e1 = (FrameElement) e;
    double iz = e1.getPropertiesArray()[6];
    double a = e1.getPropertiesArray()[7];
    double elasticity = e1.getPropertiesArray()[1];
    
    double alfa = ((CoRotationalFrameElement) e).getAlfa();
    double l = ((CoRotationalFrameElement) e).getL();
    double lo = ((CoRotationalFrameElement) e).getL0();
    
    AnalysisModel am = e.getAnalysisModel();
    
    IVector coRotRot = ((CoRotationalFrameElement) e).getCoRotatedRotations();
    double thetaZ1 = coRotRot.getElement(0);
    double thetaZ2 = coRotRot.getElement(1);

    double thetaZ12 = thetaZ1 * thetaZ1;
    double thetaZ13 = thetaZ1 * thetaZ1 * thetaZ1;
    double thetaZ22 = thetaZ2 * thetaZ2;
    double thetaZ23 = thetaZ2 * thetaZ2 * thetaZ2;

    double u2 = l - lo;

    double fc1 = elasticity * a * (u2 / lo 
        + (2 * thetaZ12 - thetaZ1 * thetaZ2 + 2 * thetaZ22) / 30);
    double fc2 = elasticity * ((a * u2 / 30) * (4 * thetaZ1 - thetaZ2) 
        + a * (lo / 900) * (8 * thetaZ13 - 6 * thetaZ12 * thetaZ2 
            + 9 * thetaZ1 * thetaZ22 - 2 * thetaZ23) + (2 * iz / lo) * (2 * thetaZ1 + thetaZ2));
    double fc3 = elasticity * ((a * u2 / 30) * (4 * thetaZ2 - thetaZ1) 
        + a * (lo / 900) * (8 * thetaZ23 - 6 * thetaZ22 * thetaZ1 
            + 9 * thetaZ12 * thetaZ2 - 2 * thetaZ13) + (2 * iz / lo) * (2 * thetaZ2 + thetaZ1));
    
    IVector flocal = new IVector(6);
    flocal.zero();

    flocal.setElement(0, -fc1);
    flocal.setElement(1, (fc2 + fc3) / l);
    flocal.setElement(2, fc2);
    flocal.setElement(3, fc1);
    flocal.setElement(4, -(fc2 + fc3) / l);
    flocal.setElement(5, fc3);

    IMatrix ttranspose = new IMatrix(((GeometricallynonlinearAnalysismodel) am)
        .getTransformationMatrix(alfa));
    ttranspose.transpose();

    IVector f = new IVector(6);
    f.zero();
    f.mul(ttranspose, flocal);

    e1.setActionsAtExtremities(f);
    e1.setActionsAtExtremitiesPreviousIteration();

    return f;
  }
  
}