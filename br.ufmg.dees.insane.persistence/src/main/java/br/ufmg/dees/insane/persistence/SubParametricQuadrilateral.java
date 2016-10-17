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

package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class that represents a quadrilateral sub-parametric element.
 * 
 * @author Lapo Gori
 * @since december 2014
 *
 */
public abstract class SubParametricQuadrilateral extends SubParametricElement {

  private IVector xQ4 = new IVector(4);
  private IVector yQ4 = new IVector(4);

  /**
   * @param nNodes number of nodes
   */
  public SubParametricQuadrilateral(int nNodes) {
    super(nNodes);
    // TODO Auto-generated constructor stub
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.persistence.SubParametricElement#init()
   */
  @Override
  public void init() {

    for (int i = 0; i < 4; i++) {
      xQ4.setElement(i, this.getNode(i).getX());
      yQ4.setElement(i, this.getNode(i).getY());
    }
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.persistence.SubParametricElement#
   * getGeometryInterpolation(double, double)
   */
  @Override
  public double[] getGeometryInterpolation(double a, double b) {

    double n0 = 0.25 * (1 - a) * (1 - b);
    double n1 = 0.25 * (1 + a) * (1 - b);
    double n2 = 0.25 * (1 + a) * (1 + b);
    double n3 = 0.25 * (1 - a) * (1 + b);

    double[] coords = new double[2];
    coords[0] = n0 * this.xQ4.getElement(0) + n1 * this.xQ4.getElement(1) + n2 * this.xQ4.getElement(2)
        + n3 * this.xQ4.getElement(3);
    coords[1] = n0 * this.yQ4.getElement(0) + n1 * this.yQ4.getElement(1) + n2 * this.yQ4.getElement(2)
        + n3 * this.yQ4.getElement(3);

    return coords;
  }

  /*
   * (non-Javadoc)
   * 
   * @see
   * br.ufmg.dees.insane.persistence.SubParametricElement#setBoundaryNodes(int,
   * int, double[], double[])
   */
  // @Override
  // public void setBoundaryNodes(int nodeInd1, int nodeInd2, double[] a,
  // double[] b) {
  // /*
  // * In order to avoid conflicts in the nodes generation and labeling,
  // * for each side of the quadrilateral, the generation of new nodes
  // * is performed taking as initial node the extremity node that
  // * presents the minor value in the list "initialNodesList".
  // * Once the index of the extremity nodes in the list "initialIncidence"
  // * is informed, the indexes in the list "initialNodesList" are
  // * compared, and the order of the two nodes is eventually changed
  // * in such a way to have the initial node characterized by a minor
  // * value in the list "initialNodesList".
  // */
  //
  // int iNode = nodeInd1;
  // int fNode = nodeInd2;
  //
  // /*
  // * The index, in the initialNodesList, of the first node
  // */
  // int d1 =
  // getInitialNodesList().lastIndexOf(this.getInitialIncidence().get(nodeInd1));
  //
  // /*
  // * The index, in the initialNodesList, of the second node
  // */
  // int d2 =
  // getInitialNodesList().lastIndexOf(this.getInitialIncidence().get(nodeInd2));
  //
  // if (d1 > d2) {
  // iNode = nodeInd2;
  // fNode = nodeInd1;
  // }
  //
  // //Number of nodes to be added to this side
  // int k = a.length;
  //
  //
  // if (iNode < fNode) {
  // if ((iNode == 0) && (fNode == 3)) {
  // for (int i = k; i > 0; i--) {
  // this.setBoundaryNode(iNode, fNode, i, a[i - 1], b[i - 1]);
  // }
  // } else {
  // for (int i = 0; i < k; i++) {
  // this.setBoundaryNode(iNode, fNode, i + 1, a[i], b[i]);
  // }
  // }
  // } else {
  // if ((iNode == 3) && (fNode == 0)) {
  // for (int i = 0; i < k; i++) {
  // this.setBoundaryNode(iNode, fNode, i + 1, a[i], b[i]);
  // }
  // } else {
  // for (int i = k; i > 0; i--) {
  // this.setBoundaryNode(iNode, fNode, i, a[i - 1], b[i - 1]);
  // }
  // }
  // }
  // } //End of setBoundaryNodes

}
