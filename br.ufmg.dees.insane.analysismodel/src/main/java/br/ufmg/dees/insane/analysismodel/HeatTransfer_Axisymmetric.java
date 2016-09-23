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

package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing an axisymmetric Heat Transfer analysis model of.
 * 
 * @author Guilherme Botelho, Roque Pitangueira
 * @since October 2015
 */
public class HeatTransfer_Axisymmetric extends HeatTransferAM {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "HeatTransfer_Axisymmetric";
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfInternalVariables() {
    return 2;
  }

  /** {@inheritDoc} */
  @Override
  public int getDominion() {
    return 2;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getInternalVariablesLabels() {
    String[] dLabels = { "dT/dr", "dT/dz" };
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "qr\"", "qz\"" };
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    int n = this.getDominion();
    IMatrix d = new IMatrix(n, n);
    double k = e.getElement(0, 0);
    d.setElement(0, 0, k);
    d.setElement(1, 1, k);
    return d;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDualInternalVariables() {
    return 2;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix invertJacobian(IMatrix jac) {
    IMatrix b = new IMatrix(2, 2);
    b.setElement(0, 0, jac.getElement(1, 1));
    b.setElement(0, 1, -1.0 * jac.getElement(1, 0));
    b.setElement(1, 0, -1.0 * jac.getElement(0, 1));
    b.setElement(1, 1, jac.getElement(0, 0));
    b.transpose();
    b.setScale(1.0 / jac.determinantLU());
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
    int nNos = n.getSize();
    IVector r = new IVector(nNos);
    r.zero();
    cN.getColumn(0, r); // nodal r-coordinates
    double radius = r.dot(n); // radius at the integration point
    // r acts like the element's thickness for dVe=(1 rad)*r dx dy
    return radius;
    // return (2*Math.PI*radius);
  }

}
