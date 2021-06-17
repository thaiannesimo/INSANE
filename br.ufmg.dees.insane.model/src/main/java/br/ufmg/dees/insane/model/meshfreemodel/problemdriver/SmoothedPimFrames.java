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

import br.ufmg.dees.insane.analysismodel.meshfree.TimoshenkoPlaneFrameSPIM;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * <p>
 * A class representing a solid mechanics problem driver 
 * for smoothed point interpolation methods in frames 
 * <p>
 * @author Felipe Pereira
 * @since june 2021
 */
public class SmoothedPimFrames extends SmoothedPim{
  
  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "SmoothedPimFrames";
  }

  @Override
  public IMatrix getC(SmoothingDomain smoothingDomain) throws Exception {

    //The general support domain of the smoothing domain
    SupportDomain generalSupportDomain = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);

    //The shape functions associated to the central degeneration (evaluated for the local support domain)
    IMatrix shapeFunctions = (IMatrix) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);

    //The smoothed shape functions associated to the central degeneration (evaluated for the general support domain)
    IMatrix smoothedShapeFunctions = (IMatrix) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS_SMOOTHED_DERIVATIVES);

    //The coordinates of the nodes of the general support domain
    //IMatrix nodalCoordinates = generalSupportDomain.getLocalCartesianNodalCoordsMatrix();
    IMatrix nodalCoordinates = smoothingDomain.getAnalysisModel().getLocalCartesianNodalCoordsMatrix(this.getGlobalCartesianNodalCoordsMatrix(generalSupportDomain.getNodesList()));
    //The smoothed internal variables operator
    IMatrix smoothedBMatrix = generalSupportDomain.getAnalysisModel().getSmoothedInternalVariablesOperator(
        shapeFunctions, smoothedShapeFunctions, nodalCoordinates);

    //The smoothing area
    double smoothingArea = (double) smoothingDomain.getValues().get(SmoothingDomain.SMOOTHING_AREA);

    //The integration factor
    double intFactor = generalSupportDomain.getAnalysisModel().getMeshfreeIntegrationFactor(null, 
        null, generalSupportDomain.getDegeneration().getGeometricProperties());

    //The constitutive matrix
    IMatrix matrixC = generalSupportDomain.getDegeneration().mountC();

    //The stiffness matrix
    IMatrix stiffnessMatrix = new IMatrix(generalSupportDomain.getNumberOfDegreesOfFreedom(), generalSupportDomain.getNumberOfDegreesOfFreedom());
    IMatrix k1 = new IMatrix(generalSupportDomain.getNumberOfDegreesOfFreedom(), matrixC.getNumCol());
    k1.mulTransposeLeft(smoothedBMatrix, matrixC);
    stiffnessMatrix.mul(k1, smoothedBMatrix);
    stiffnessMatrix.scale(smoothingArea * intFactor);
    
    IMatrix auxTransform = ((TimoshenkoPlaneFrameSPIM) smoothingDomain.getAnalysisModel()).getRotationMatrixStiffness(this.getGlobalCartesianNodalCoordsMatrix(generalSupportDomain.getNodesList()));
    
    IMatrix transform = new IMatrix(stiffnessMatrix.getNumRow(),stiffnessMatrix.getNumCol());
    for(int i = 0;i < generalSupportDomain.getNodesList().size();i++) {
    transform.set(auxTransform, 3*i, 3*i);
    }
    
    IMatrix globalStiffnessMatrix = new IMatrix(stiffnessMatrix.getNumRow(),stiffnessMatrix.getNumCol());
    
    stiffnessMatrix.mul(transform);
    globalStiffnessMatrix.mulTransposeLeft(transform, stiffnessMatrix);
    
    return globalStiffnessMatrix;
  }
  
  protected IMatrix getGlobalCartesianNodalCoordsMatrix(ArrayList<MeshfreeNode> nodes) {
    // The number of columns refers to the number of coordinates (3)
    IMatrix cN = new IMatrix(nodes.size(), 3);
    ListIterator<MeshfreeNode> nodesList = nodes.listIterator();
    int position = 0;
    while (nodesList.hasNext()) {
      Node node = nodesList.next();
      // The number of columns refers to the number of coordinates (3)
      // for (int i = 0; i < 3; i++) {
      cN.setRow(position, node.getCoords());
      // }
      position++;
    }

    return (cN);
  }


}
