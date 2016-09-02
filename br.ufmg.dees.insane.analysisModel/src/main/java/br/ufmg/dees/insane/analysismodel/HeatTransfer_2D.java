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
 * A class representing an two-dimentional Heat Transfer analysis model of.
 * 
 * @author Guilherme Botelho, Roque Pitangueira
 * @since December 2010, last modified march 2011
 */
public class HeatTransfer_2D extends HeatTransferAM {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "HeatTransfer_2D";
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix invertJacobian(IMatrix a) {
    IMatrix b = new IMatrix(2, 2);
    double det = a.getElement(0, 0) * a.getElement(1, 1) - a.getElement(0, 1) * a.getElement(1, 0);
    b.setZero();
    b.setElement(0, 0, a.getElement(1, 1));
    b.setElement(0, 1, -1.0 * a.getElement(1, 0));
    b.setElement(1, 0, -1.0 * a.getElement(0, 1));
    b.setElement(1, 1, a.getElement(0, 0));
    b.transpose();
    b.setScale(1.0 / det);
    return b;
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
    String[] dLabels = { "dT/dx", "dT/dy" };
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "qx", "qy" };
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    int n = this.getDominion();
    IMatrix d = new IMatrix(n, n);

    double ex = e.getElement(0, 0);
    double ey = e.getElement(1, 1);

    d.setElement(0, 0, ex);
    d.setElement(1, 1, ey);

    return d;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDualInternalVariables() {
    return 2;
  }

  /** {@inheritDoc} */
  @Override
  public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
    return (gps.getThickness());
  }

}
