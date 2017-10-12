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

package br.ufmg.dees.insane.assembler.bemdiagonalevaluation;

import br.ufmg.dees.insane.analysismodel.BemPlaneElasticity;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin2D;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin3D;
import br.ufmg.dees.insane.fundamentalsolution.Potential2D;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/**
 * A auxiliary class to assemble the diagonal terms of the first BIE using the classical formulation.
 * @author Filipe Emanuel
 * @since July 2012
 */
public class DiagonalTermsClassical extends DiagonalTerms {

  @Override
  public void contributionForBoundaryDiagonalClassicalFreeTerm(IMatrix matCuu, IMatrix matCup,
      BemNode ccp, ArrayList<BemElement> nbnElements) {

    IMatrix matCij = this.getFreeTermCij(ccp, nbnElements);

    contributionForBoundaryDiagonal(matCij, matCuu, matCup, ccp, nbnElements);

  }

  /**
   * Evaluates the free term Cij for the given node considering the elements which share it.
   * @param ccp temp
   * @param nbnElements temp.
   * @return The Cij free term.
   */
  public IMatrix getFreeTermCij(BemNode ccp, ArrayList<BemElement> nbnElements) {

    if (((BemProblemDriver) nbnElements.get(0).getProblemDriver())
        .getFundamentalSolution() instanceof Potential2D) {

      double numElements = nbnElements.size();

      IMatrix matFreeTerm = new IMatrix(1, 1);

      if (numElements == 1) {

        matFreeTerm.setElement(0, 0, 0.5);

      } else {

        boundaryElementsCounterClockwiseOrdering2D(ccp, nbnElements);

        IVector normal1 = nbnElements.get(0).getNodeNormal(ccp);
        IVector normal2 = nbnElements.get(1).getNodeNormal(ccp);

        double dtheta1 = Math.atan2(normal1.getElement(1), normal1.getElement(0));
        double dtheta2 = Math.atan2(normal2.getElement(1), normal2.getElement(0));
        double dtheta = dtheta2 - dtheta1;

        if ((Math.abs(dtheta) - Math.PI) > 1.0E-5) {
          if (dtheta >= 0.0) {
            dtheta = dtheta - 2.0 * Math.PI;
          } else {
            dtheta = dtheta + 2.0 * Math.PI;
          }
        }

        matFreeTerm.setElement(0, 0, (Math.PI - dtheta) / (2.0 * Math.PI));

      }

      return (matFreeTerm);
    }

    // ---------------------------------------------------------------------------------

    if (((BemProblemDriver) nbnElements.get(0).getProblemDriver())
        .getFundamentalSolution() instanceof Kelvin2D) {

      double numElements = nbnElements.size();

      IMatrix matFreeTerm = new IMatrix(2, 2);

      if (numElements == 1) {

        matFreeTerm.setElement(0, 0, 0.5);
        matFreeTerm.setElement(0, 1, 0.0);
        matFreeTerm.setElement(1, 0, 0.0);
        matFreeTerm.setElement(1, 1, 0.5);

      } else {

        boundaryElementsCounterClockwiseOrdering2D(ccp, nbnElements);

        IVector normal1 = nbnElements.get(0).getNodeNormal(ccp);
        IVector normal2 = nbnElements.get(1).getNodeNormal(ccp);

        double dtheta1 = Math.atan2(normal1.getElement(1), normal1.getElement(0));
        double dtheta2 = Math.atan2(normal2.getElement(1), normal2.getElement(0));
        double dtheta = dtheta2 - dtheta1;

        if ((Math.abs(dtheta) - Math.PI) > 1.0E-5) {
          if (dtheta >= 0.0) {
            dtheta = dtheta - 2.0 * Math.PI;
          } else {
            dtheta = dtheta + 2.0 * Math.PI;
          }
        }

        double nu = ccp.getDgn().getMaterial().getMaterialValues().get(Material.POISSON);

        // (* OBS. Considering the altered Nu (Poisson's coefficient) to
        // evaluate the Cij taking in account Plane Stress. *)
        if (nbnElements.get(0).getAnalysisModel() instanceof BemPlaneElasticity) {
          nu = ((BemPlaneElasticity) nbnElements.get(0)
              .getAnalysisModel()).getPoissonCoefficient(nu);
        }

        double aux = -1.0 / (8.0 * Math.PI * (1.0 - nu));

        matFreeTerm.setElement(0, 0,
            1.0 + aux * (4.0 * (1.0 - nu) * (Math.PI + dtheta) 
                + Math.sin(2.0 * dtheta1) - Math.sin(2.0 * dtheta2)));
        
        matFreeTerm.setElement(0, 1, aux * (-Math.cos(2.0 * dtheta1) + Math.cos(2.0 * dtheta2)));
        
        matFreeTerm.setElement(1, 0, matFreeTerm.getElement(0, 1));
        
        matFreeTerm.setElement(1, 1,
            1.0 + aux * (4.0 * (1.0 - nu) * (Math.PI + dtheta) 
                - Math.sin(2.0 * dtheta1) + Math.sin(2.0 * dtheta2)));

      }

      return matFreeTerm;

    }

    // ---------------------------------------------------------------------------------

    if (((BemProblemDriver) nbnElements.get(0).getProblemDriver()).getFundamentalSolution() instanceof Kelvin3D) {

      IMatrix mFreeTerm = new IMatrix(3, 3);

      boolean borderStatus = false;

      this.boundaryElementsCounterClockwiseOrdering3D(ccp, nbnElements, borderStatus);
      // (* Yet to check this case where the node is located on a 'truncated
      // border'. *)

      // (* Calculation of the free term according to: *)
      // (* V. Mantic, A new formula for the C-matrix in the Somigliana
      // identity. Journal of Elasticity, 1993. *)
      // (* Yet to re-check reference. *)

      ArrayList<IVector> vNormal = new ArrayList<IVector>();
      ArrayList<IVector> vEdge = new ArrayList<IVector>();
      this.getNormalEdgeVectors(ccp, nbnElements, vNormal, vEdge);

      double dNu = ccp.getDgn().getMaterial().getMaterialValues().get(Material.POISSON);

      double dAux1 = 1.0 / (4.0 * Math.PI);
      double dAux2 = -1.0 / (8.0 * Math.PI * (1.0 - dNu));

      IMatrix mI = new IMatrix(3, 3);
      mI.setIdentity();
      mI.scale(dAux1);

      double dFac = 0.0;

      double nElements = nbnElements.size();
      
      for (int i = 0; i < nElements; ++i) {

        double dAux3 = (vNormal.get(i).cross(vNormal.get(i + 1))).dot(vEdge.get(i));

        if (dAux3 != 0.0) {
          dAux3 = dAux3 / Math.abs(dAux3);
        }

        dAux3 = dAux3 * Math.acos(vNormal.get(i).dot(vNormal.get(i + 1)));

        IMatrix mAuxI = (vEdge.get(i + 1).sub2(vEdge.get(i))).cross(vNormal.get(i + 1)).dyadic(vNormal.get(i + 1));

        mFreeTerm = mFreeTerm.add2(mAuxI.scale2(dAux2));

        dFac = dFac + dAux3;

      }

      mFreeTerm = mFreeTerm.add2(mI.scale2((2.0 * Math.PI) + dFac));

      return mFreeTerm;

    }

    // ---------------------------------------------------------------------------------

    throw new UnsupportedOperationException("Error evaluating Cij free term for dislacement BIE.");

  }

  /**
   * Reorganizes the boundary elements which share the collocation point in an counterclockwise sense. Attention: 2D
   * boundary elements.
   * @param ccp temp
   * @param nbnElements temp.
   */
  public void boundaryElementsCounterClockwiseOrdering2D(BemNode ccp, ArrayList<BemElement> nbnElements) {

    if (nbnElements.size() == 2) {
      int[] localNumbers = new int[nbnElements.size()];
      for (int k = 0; k < nbnElements.size(); ++k) {
        localNumbers[k] = nbnElements.get(0).coincidesWithWhichIncidence(ccp);
      }
      if (localNumbers[0] != 1) {
        ArrayList<BemElement> dummy = new ArrayList<BemElement>();
        dummy.add(0, nbnElements.get(1));
        dummy.add(1, nbnElements.get(0));
        nbnElements.set(0, dummy.get(0));
        nbnElements.set(1, dummy.get(1));
      }
    } else {
      throw new UnsupportedOperationException("Operation not supported");
    }

  }

  /**
   * Reorganizes the boundary elements which share the collocation point in an counterclockwise sense. Attention: 3D
   * boundary elements.
   * @param ccp temp
   * @param nbnElements temp.
   * @param borderStatus temp (Attention: Is changed).
   */
  private void boundaryElementsCounterClockwiseOrdering3D(BemNode ccp, ArrayList<BemElement> nbnElements, boolean borderStatus) {

    int nElements = nbnElements.size();

    if (nElements < 2) {
      borderStatus = true;
      return;
    }

    ArrayList<BemElement> sortednbnElements = new ArrayList<BemElement>();

    sortednbnElements.add(nbnElements.get(0));
    nbnElements.remove(nbnElements.get(0));

    int iLocNd = 0;
    String iEdgeNode = "";
    boolean bFound = false;
    int iSide = 0;
    int iDirection = 0;

    for (int i = 0; i < nElements - 1; i++) {

      BemElement currentBe = sortednbnElements.get(i);

      bFound = false;
      iLocNd = currentBe.coincidesWithWhichIncidence(ccp);
      iSide = (int) this.getConnectingElementSides(iLocNd).getElement(iDirection);
      iLocNd = (int) this.getLocalNodesOnSide(iSide).getElement(iDirection);
      iEdgeNode = currentBe.getIncidence().get(iLocNd).getNode().getLabel();

      int j = 0;
      while (j < nbnElements.size() && !bFound) {

        BemElement secondBe = nbnElements.get(j);

        for (int k = 0; k < secondBe.getIncidence().size(); ++k) {

          if (iEdgeNode.equals(secondBe.getIncidence().get(k).getNode().getLabel())) {

            bFound = true;
            sortednbnElements.add(i + 1, secondBe);
            nbnElements.remove(secondBe);
            break;

          }
        }
        j++;
      }

      if (!bFound) {
        borderStatus = true;
        throw new UnsupportedOperationException("Border element");
      }

    }

    nbnElements.clear();
    for (int n = 0; n < nElements; ++n) {
      nbnElements.add(n, sortednbnElements.get(n));
    }

  }

  /**
   * Evaluates all normal and edge vectors for each element which shares the collocation point.
   * @param ccp temp
   * @param nbnElements temp.
   * @param vNormal temp (Attention: Is changed).
   * @param vEdge temp (Attention: Is changed).
   */
  private void getNormalEdgeVectors(BemNode ccp, ArrayList<BemElement> nbnElements, ArrayList<IVector> vNormal, ArrayList<IVector> vEdge) {

    for (int i = 0; i < nbnElements.size(); i++) {

      BemElement be = nbnElements.get(i);

      double[] nodeNaturalCoords = be.getShape().getNaturalNodalCoords().getColumn(i).toDoubleArray();
      IMatrix cartesianNodalCoordsMatrix = be.getCartesianNodalCoordsMatrix();
      IMatrix derivedShapeFunction = be.getShape().getDerivedShapeFunction(nodeNaturalCoords, cartesianNodalCoordsMatrix);

      IVector nodalNormalVector = be.getNormal(derivedShapeFunction, cartesianNodalCoordsMatrix);
      vNormal.add(nodalNormalVector);

      int localNode = be.coincidesWithWhichIncidence(ccp);
      int iDir = this.getTangentDirection(localNode);
      double dSign = this.getTangentDirectionSign(localNode);
      IMatrix nodalTangentVectors = derivedShapeFunction.mul2(cartesianNodalCoordsMatrix);
      IVector nodalEdgeVector = new IVector(nodalTangentVectors.getRowInVectorForm(iDir));
      nodalEdgeVector.scale(dSign / nodalEdgeVector.norm());
      vEdge.add(nodalEdgeVector);

    }

    vNormal.add(vNormal.get(0));
    vEdge.add(vEdge.get(0));

  }

  /**
   * Gets the direction of the edge vector considering the collocation point.
   * @param localNode temp
   * @return temp.
   */
  private int getTangentDirection(int localNode) {

    int iDir = 0;

    switch (localNode) {
      case 0:
        iDir = 1;
        break;
      case 1:
        iDir = 0;
        break;
      case 2:
        iDir = 1;
        break;
      case 3:
        iDir = 0;
        break;
      case 4:
        iDir = 0;
        break;
      case 5:
        iDir = 1;
        break;
      case 6:
        iDir = 0;
        break;
      case 7:
        iDir = 1;
        break;
      default:
        throw new UnsupportedOperationException("Tangent direction for dislacement BIE free term calculation could not be identified.");
    }

    return iDir;

  }

  /**
   * Gets the sign of the edge vector direction considering the collocation point.
   * @param localNode temp
   * @return temp.
   */
  private double getTangentDirectionSign(int localNode) {

    double dSign = 0;

    switch (localNode) {
      case 0:
        dSign = 1.0;
        break;
      case 1:
        dSign = -1.0;
        break;
      case 2:
        dSign = -1.0;
        break;
      case 3:
        dSign = 1.0;
        break;
      case 4:
        dSign = -1.0;
        break;
      case 5:
        dSign = -1.0;
        break;
      case 6:
        dSign = 1.0;
        break;
      case 7:
        dSign = 1.0;
        break;
      default:
        throw new UnsupportedOperationException("Tangent direction for dislacement BIE free term calculation could not be identified.");
    }

    return dSign;

  }

  /**
   * Gets the element sides which share the collocation point.
   * @param localNode temp
   * @return temp.
   */
  private IVector getConnectingElementSides(int localNode) {

    IVector conSides = new IVector(2);

    switch (localNode) {
      case 0:
        conSides.setElement(0, 3);
        conSides.setElement(1, 0);
        break;
      case 1:
        conSides.setElement(0, 0);
        conSides.setElement(1, 1);
        break;
      case 2:
        conSides.setElement(0, 1);
        conSides.setElement(1, 2);
        break;
      case 3:
        conSides.setElement(0, 2);
        conSides.setElement(1, 3);
        break;
      case 4:
        conSides.setElement(0, 0);
        conSides.setElement(1, 0);
        break;
      case 5:
        conSides.setElement(0, 1);
        conSides.setElement(1, 1);
        break;
      case 6:
        conSides.setElement(0, 2);
        conSides.setElement(1, 2);
        break;
      case 7:
        conSides.setElement(0, 3);
        conSides.setElement(1, 3);
        break;
      default:
        throw new UnsupportedOperationException("Connecting element sides for dislacement BIE free term calculation could not be identified.");
    }

    return conSides;

  }

  /**
   * Gets the the local number of nodes in each side.
   * @param iSide temp
   * @return temp.
   */
  private IVector getLocalNodesOnSide(int iSide) {

    IVector locNodSides = new IVector(3);

    switch (iSide) {
      case 0:
        locNodSides.setElement(0, 0);
        locNodSides.setElement(1, 1);
        locNodSides.setElement(2, 4);
        break;
      case 1:
        locNodSides.setElement(0, 1);
        locNodSides.setElement(1, 2);
        locNodSides.setElement(2, 5);
        break;
      case 2:
        locNodSides.setElement(0, 2);
        locNodSides.setElement(1, 3);
        locNodSides.setElement(2, 6);
        break;
      case 3:
        locNodSides.setElement(0, 3);
        locNodSides.setElement(1, 0);
        locNodSides.setElement(2, 7);
        break;
      default:
        throw new UnsupportedOperationException("Connecting element sides for dislacement BIE free term calculation could not be identified.");
    }

    return locNodSides;

  }

}
