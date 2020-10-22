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

package br.ufmg.dees.insane.model.meshfreemodel.problemdriver;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A problem driver for a physically nonlinear smoothed PIM model.
 * 
 * <p>
 * //TODO This class should be generalized, since it currently works only for plane problems
 * 
 * @author Lapo Gori
 * @since october 2017
 *
 */
public class PhysicallyNonlinearSmoothedPim extends SmoothedPim {

  private static final long serialVersionUID = 1L;

  /**
   * Default constructor.
   */
  public PhysicallyNonlinearSmoothedPim() {
  }

  @Override
  public String getLabel() {
    return "PhysicallyNonlinearSmoothedPim";
  }

  @Override
  public IMatrix getIncrementalC(SmoothingDomain smoothDom) throws Exception {
    //The general support domain of the smoothing domain
    SupportDomain generalSd = (SupportDomain) smoothDom.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);

    //The smoothed internal variables operator
    IMatrix smoothedB = (IMatrix) smoothDom.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SMOOTHED_INTVAR_OPERATOR);

    //The smoothing area
    double smoothingArea = (double) smoothDom.getValues().get(SmoothingDomain.SMOOTHING_AREA);

    //The integration factor
    IMatrix shape = (IMatrix) smoothDom.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);
    double intFactor = generalSd.getAnalysisModel().getMeshfreeIntegrationFactor(shape, 
        null, generalSd.getDegeneration().getGeometricProperties());
    
    //Mount the stiffnesss matrix

    //The constitutive matrix
    IMatrix matrixC = generalSd.getDegeneration().mountCt();
    IMatrix stiffnessMatrix = new IMatrix(generalSd.getNumberOfDegreesOfFreedom(), generalSd.getNumberOfDegreesOfFreedom());

    IMatrix k1 = new IMatrix(generalSd.getNumberOfDegreesOfFreedom(), matrixC.getNumCol());
    k1.mulTransposeLeft(smoothedB, matrixC);
    stiffnessMatrix.mul(k1, smoothedB);
    stiffnessMatrix.scale(smoothingArea * intFactor);

    return stiffnessMatrix;
  }

  @Override
  public IMatrix getTotalC(SmoothingDomain smoothDom) throws Exception {
    //The general support domain of the smoothing domain
    SupportDomain generalSd = (SupportDomain) smoothDom.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);

    //The smoothed internal variables operator
    IMatrix smoothedB = (IMatrix) smoothDom.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SMOOTHED_INTVAR_OPERATOR);

    //The smoothing area
    double smoothingArea = (double) smoothDom.getValues().get(SmoothingDomain.SMOOTHING_AREA);

    //The integration factor
    double intFactor = generalSd.getAnalysisModel().getMeshfreeIntegrationFactor(null, 
        null, generalSd.getDegeneration().getGeometricProperties());
    
    //Mount the stiffnesss matrix

    //The constitutive matrix
    IMatrix matrixC = generalSd.getDegeneration().mountCs();
    IMatrix stiffnessMatrix = new IMatrix(generalSd.getNumberOfDegreesOfFreedom(), generalSd.getNumberOfDegreesOfFreedom());

    IMatrix k1 = new IMatrix(generalSd.getNumberOfDegreesOfFreedom(), matrixC.getNumCol());
    k1.mulTransposeLeft(smoothedB, matrixC);
    stiffnessMatrix.mul(k1, smoothedB);
    stiffnessMatrix.scale(smoothingArea * intFactor);

    return stiffnessMatrix;
  }

  @Override
  public IVector getF(SmoothingDomain smoothDom) throws Exception {
    
    //The general support domain of the smoothing domain
    SupportDomain generalSd = (SupportDomain) smoothDom.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);

    //The smoothed internal variables operator
    IMatrix smoothedB = (IMatrix) smoothDom.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SMOOTHED_INTVAR_OPERATOR);
    IMatrix transposedSmoothedB = smoothedB.transpose3();

    //The smoothing area
    double smoothingArea = (double) smoothDom.getValues().get(SmoothingDomain.SMOOTHING_AREA);
    
    //The integration factor
    double intFactor = generalSd.getAnalysisModel().getMeshfreeIntegrationFactor(null, 
        null, generalSd.getDegeneration().getGeometricProperties());
    
    //Initialization of the vector 
    IVector internalForces = new IVector(generalSd.getNumberOfDegreesOfFreedom());
    
    //Filling the vector f with the product between the transpose of the matrix B and the stress vector
    internalForces.mul(transposedSmoothedB, smoothDom.getPointDualInternalVariables());
    
    internalForces.scale(smoothingArea * intFactor);
    
    return internalForces;
  }



}
