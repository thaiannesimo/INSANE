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
 * only the linear strain parcel. For more details: Yshii (2002).
 * Element: CoRotationalFrameElement
 * AnalysisModel: CoRotationalLStrainPlaneFrameModel
 * 
 * @author Jonatas Medeiros, Joao Felipe Melo, and Roque Pitangueira
 * @since May 2010, last modified May 2017
 */
public class GeometricallynonlineareulerlstrainplaneframemodelCorotational 
    extends GeometricallynonlinearplaneframemodelCorotational {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "GeometricallynonlineareulerlstrainplaneframemodelCorotational";
  }

  /** {@inheritDoc}
  */  
  public IMatrix getConstitutiveStiffnessMatrix(Element e) {
    
    FrameElement e1 = (FrameElement) e;
    double elasticity = e1.getPropertiesArray()[1];
    double i = e1.getPropertiesArray()[6];
    double a = e1.getPropertiesArray()[7];

    double l = ((CoRotationalFrameElement) e).getL();
    double lo = ((CoRotationalFrameElement) e).getL0();
    double alfa = ((CoRotationalFrameElement) e).getAlfa();
  
    double s = Math.sin(alfa);
    double c = Math.cos(alfa);
    double c2 = c * c;
    double s2 = s * s;
    double al2 = a * l * l;
    double al = a * l;
    double escalar = (elasticity * a) / lo;

    IMatrix kelastic = new IMatrix(6, 6);

    kelastic.setElement(0, 0, (c2) + ((12 * i * s2) / al2));
    kelastic.setElement(0, 1, (c * s) - ((12 * i * c * s) / al2));
    kelastic.setElement(0, 2, -((6 * i * s) / al));
    kelastic.setElement(0, 3, -(c2) - ((12 * i * s2) / al2));
    kelastic.setElement(0, 4, -(c * s) + ((12 * i * c * s) / al2));
    kelastic.setElement(0, 5, -((6 * i * s) / al));

    kelastic.setElement(1, 0, (c * s) - ((12 * i * c * s) / al2));
    kelastic.setElement(1, 1, (s2) + ((12 * i * c2) / al2));
    kelastic.setElement(1, 2, ((6 * i * c) / al));
    kelastic.setElement(1, 3, -(c * s) + ((12 * i * c * s) / al2));
    kelastic.setElement(1, 4, -(s2) - ((12 * i * c2) / al2));
    kelastic.setElement(1, 5, ((6 * i * c) / al));

    kelastic.setElement(2, 0, -((6 * i * s) / al));
    kelastic.setElement(2, 1, ((6 * i * c) / al));
    kelastic.setElement(2, 2, ((4 * i) / a));
    kelastic.setElement(2, 3, ((6 * i * s) / al));
    kelastic.setElement(2, 4, -((6 * i * c) / al));
    kelastic.setElement(2, 5, ((2 * i) / a));

    kelastic.setElement(3, 0, -(c2) - ((12 * i * s2) / al2));
    kelastic.setElement(3, 1, -(c * s) + ((12 * i * c * s) / al2));
    kelastic.setElement(3, 2, ((6 * i * s) / al));
    kelastic.setElement(3, 3, (c2) + ((12 * i * s2) / al2));
    kelastic.setElement(3, 4, (c * s) - ((12 * i * c * s) / al2));
    kelastic.setElement(3, 5, ((6 * i * s) / al));

    kelastic.setElement(4, 0, -(c * s) + ((12 * i * c * s) / al2));
    kelastic.setElement(4, 1, -(s2) - ((12 * i * c2) / al2));
    kelastic.setElement(4, 2, -((6 * i * c) / al));
    kelastic.setElement(4, 3, (c * s) - ((12 * i * c * s) / al2));
    kelastic.setElement(4, 4, (s2) + ((12 * i * c2) / al2));
    kelastic.setElement(4, 5, -((6 * i * c) / al));

    kelastic.setElement(5, 0, -((6 * i * s) / al));
    kelastic.setElement(5, 1, ((6 * i * c) / al));
    kelastic.setElement(5, 2, ((2 * i) / a));
    kelastic.setElement(5, 3, ((6 * i * s) / al));
    kelastic.setElement(5, 4, -((6 * i * c) / al));
    kelastic.setElement(5, 5, ((4 * i) / a));

    kelastic.scale(escalar);
    return kelastic;
  }

  /** {@inheritDoc}
  */  
  public IMatrix getGeometricStiffnessMatrix(Element e) {

    FrameElement e1 = (FrameElement) e;
    double elasticity = e1.getPropertiesArray()[1];
    double iz = e1.getPropertiesArray()[6];
    double a = e1.getPropertiesArray()[7];
    double ea = elasticity * a;
    double ei = elasticity * iz;

    double l = ((CoRotationalFrameElement) e).getL();
    double lo = ((CoRotationalFrameElement) e).getL0();

    IMatrix u = e.getCartesianNodalDisplacementsMatrix();
    IMatrix cn = e.getCartesianNodalCoordsMatrix();

    AnalysisModel am = e.getAnalysisModel();

    double alfa = ((CoRotationalFrameElement) e).getAlfa();
    double s = Math.sin(alfa);
    double c = Math.cos(alfa);
    double s2 = s * s;
    double c2 = c * c;
    double l2 = l * l;

    IVector coRotRot = ((CoRotationalFrameElement) e).getCoRotatedRotations();
    double thetaZ1 = coRotRot.getElement(0);
    double thetaZ2 = coRotRot.getElement(1);

    double u2 = ((GeometricallynonlinearAnalysismodel) am).getCoRotatedAxialDeformation(u, cn);

    IMatrix kg = new IMatrix(6, 6);

    kg.setElement(0, 0, ((ea * s2 * u2) / (l * lo)) 
        - ((12 * ei * c * s * (thetaZ1 + thetaZ2)) / (l2 * lo)));
    kg.setElement(0, 1, ((6 * ei * (c2 - s2) * (thetaZ1 + thetaZ2)) 
        / (l2 * lo)) - ((ea * c * s * u2) / (l * lo)));
    kg.setElement(0, 3, ((12 * ei * c * s * (thetaZ1 + thetaZ2)) 
        / (l2 * lo)) - ((ea * s2 * u2) / (l * lo)));
    kg.setElement(0, 4, ((ea * c * s * u2) / (l * lo)) 
        - ((6 * ei * (c2 - s2) * (thetaZ1 + thetaZ2)) / (l2 * lo)));

    kg.setElement(1, 0, ((6 * ei * (c2 - s2) * (thetaZ1 + thetaZ2)) 
        / (l2 * lo)) - ((ea * c * s * u2) / (l * lo)));
    kg.setElement(1, 1, ((ea * c2 * u2) / (l * lo)) 
        + ((12 * ei * c * s * (thetaZ1 + thetaZ2)) / (l2 * lo)));
    kg.setElement(1, 3, ((ea * c * s * u2) / (l * lo)) 
        - ((6 * ei * (c2 - s2) * (thetaZ1 + thetaZ2)) / (l2 * lo)));
    kg.setElement(1, 4, (-(ea * c2 * u2) / (l * lo)) 
        - ((12 * ei * c * s * (thetaZ1 + thetaZ2)) / (l2 * lo)));

    kg.setElement(3, 0, ((12 * ei * c * s * (thetaZ1 + thetaZ2)) 
        / (l2 * lo)) - ((ea * s2 * u2) / (l * lo)));
    kg.setElement(3, 1, ((ea * c * s * u2) / (l * lo)) 
        - ((6 * ei * (c2 - s2) * (thetaZ1 + thetaZ2)) / (l2 * lo)));
    kg.setElement(3, 3, ((ea * s2 * u2) / (l * lo)) 
        - ((12 * ei * c * s * (thetaZ1 + thetaZ2)) / (l2 * lo)));
    kg.setElement(3, 4, ((6 * ei * (c2 - s2) * (thetaZ1 + thetaZ2)) 
        / (l2 * lo)) - ((ea * c * s * u2) / (l * lo)));

    kg.setElement(4, 0, ((ea * c * s * u2) / (l * lo)) 
        - ((6 * ei * (c2 - s2) * (thetaZ1 + thetaZ2)) / (l2 * lo)));
    kg.setElement(4, 1, (-(ea * c2 * u2) / (l * lo)) 
        - ((12 * ei * c * s * (thetaZ1 + thetaZ2)) / (l2 * lo)));
    kg.setElement(4, 3, ((6 * ei * (c2 - s2) * (thetaZ1 + thetaZ2)) 
        / (l2 * lo)) - ((ea * c * s * u2) / (l * lo)));
    kg.setElement(4, 4, ((ea * c2 * u2) / (l * lo)) 
        + ((12 * ei * c * s * (thetaZ1 + thetaZ2)) / (l2 * lo)));

    return kg;
  }

  @Override
  public IVector getF(Element e) {
    
    FrameElement e1 = (FrameElement) e;
    double elasticity = e1.getPropertiesArray()[1];
    double iz = e1.getPropertiesArray()[6];
    double a = e1.getPropertiesArray()[7];
    double ei = elasticity * iz;
    double ea = elasticity * a;

    AnalysisModel am = e.getAnalysisModel();

    double l = ((CoRotationalFrameElement) e).getL();
    double lo = ((CoRotationalFrameElement) e).getL0();

    IVector coRotRot = ((CoRotationalFrameElement) e).getCoRotatedRotations();
    double thetaZ1 = coRotRot.getElement(0);
    double thetaZ2 = coRotRot.getElement(1);

    double u2 = l - lo;

    IVector flocal = new IVector(6);
    flocal.zero();
    flocal.setElement(0, -(ea * u2) / lo);
    flocal.setElement(1, (6 * ei * (thetaZ1 + thetaZ2)) / (l * lo));
    flocal.setElement(2, (2 * ei * (2 * thetaZ1 + thetaZ2)) / lo);
    flocal.setElement(3, (ea * u2) / lo);
    flocal.setElement(4, -(6 * ei * (thetaZ1 + thetaZ2)) / (l * lo));
    flocal.setElement(5, (2 * ei * (thetaZ1 + 2 * thetaZ2)) / lo);

    double alfa = ((CoRotationalFrameElement) e).getAlfa();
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