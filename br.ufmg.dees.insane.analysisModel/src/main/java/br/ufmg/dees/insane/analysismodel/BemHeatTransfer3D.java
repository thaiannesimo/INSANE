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

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/**
 * A abstract class for BemHeatTransfer3D analysis models.
 * 
 * @author Filipe Emanuel.
 * @since December 2012.
 */
public class BemHeatTransfer3D extends BemSolid {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return this.getClass().getSimpleName();
  }

  @Override
  public int getNumberOfDOF(int n) {
    return 1 * n;
  }

  @Override
  public int getNumberOfInternalVariables() {
    return 3;
  }

  @Override
  public int getNumberOfDualInternalVariables() {
    return 3;
  }

  @Override
  public StringPointValues getDOFLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("T");
    return spv;
  }

  @Override
  public String[] getInternalVariablesLabels() {
    String[] dLabels = { "dT/dx", "dT/dy", "dT/dz" };
    return dLabels;
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "qx", "qy", "qz" };
    return dLabels;
  }

  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {

    int n = getDominion();
    IMatrix d = new IMatrix(n, n);

    double ex = e.getElement(0, 0);
    double ey = e.getElement(1, 1);
    double ez = e.getElement(2, 2);

    d.setElement(0, 0, ex);
    d.setElement(1, 1, ey);
    d.setElement(2, 2, ez);

    return d;

  }

}
