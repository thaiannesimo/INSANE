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
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a generalized TimoSpaceFrame.
 * @author Felicio Bruzzi, Phillipe Alves, Roque Pitangueira
 * @since 2/05/2011, last modified May 2011
 */
public class GFemTimoSpaceFrame extends TimoshenkoSpaceFrame implements GFemAnalysisModel {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a GFem Solid Analysis Model.
   */
  public GFemTimoSpaceFrame() {
    super();
  }

  @Override
  public String getLabel() {
    return "GFemTimoSpaceFrame";
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix b = new IMatrix(6, 6 * d.getNumCol());
    for (int i = 0; i < d.getNumCol(); i++) {
      b.setElement(0, 6 * i, d.getElement(0, i));
      b.setElement(1, 6 * i + 1, d.getElement(0, i));
      b.setElement(1, 6 * i + 5, -n.getElement(i));
      b.setElement(2, 6 * i + 2, d.getElement(0, i));
      b.setElement(2, 6 * i + 4, n.getElement(i));
      b.setElement(3, 6 * i + 3, d.getElement(0, i));
      b.setElement(4, 6 * i + 4, d.getElement(0, i));
      b.setElement(5, 6 * i + 5, d.getElement(0, i));
    }
    return b;
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IMatrix n, IMatrix c) {
    IMatrix b = new IMatrix(6, 6 * d.getNumCol());
    for (int i = 0; i < d.getNumCol(); i++) {
      b.setElement(0, 6 * i, d.getElement(0, i));
      b.setElement(1, 6 * i + 1, d.getElement(0, i));
      b.setElement(1, 6 * i + 5, -n.getElement(0, i));
      b.setElement(2, 6 * i + 2, d.getElement(0, i));
      b.setElement(2, 6 * i + 4, n.getElement(0, i));
      b.setElement(3, 6 * i + 3, d.getElement(0, i));
      b.setElement(4, 6 * i + 4, d.getElement(0, i));
      b.setElement(5, 6 * i + 5, d.getElement(0, i));
    }
    return b;
  }

  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
//    IMatrix t = new IMatrix(dl.getNumCol() * 6, dl.getNumCol() * 6);
//    t.setIdentity();
//    return t;
    
//classe TimoshenkoSpaceFrame 
    IMatrix transf = new IMatrix(dl.getNumCol() * 6, dl.getNumCol() * 6);
    IMatrix r = new IMatrix(1, 3);
    r.mul(dl, cN);
    double moduloR = Math.sqrt(Math.pow(r.getElement(0, 0), 2.0) + Math.pow(r.getElement(0, 1), 2.0) + Math.pow(r.getElement(0, 2), 2.0));
    double n = (r.getElement(0, 2) / moduloR);
    IMatrix aux = new IMatrix(3, 3);

    // Setting the value of the matrix for an element whose local x axis is not parallel to the global z axis
    if (n != 1 && n != -1) {

      // Setting the value of the variable l, m, n and d
      double l = (r.getElement(0, 0) / moduloR);
      double m = (r.getElement(0, 1) / moduloR);
      double d = Math.sqrt(Math.pow(l, 2) + Math.pow(m, 2));

      // Setting the value of the aux matrix
      aux.setElement(0, 0, l);
      aux.setElement(0, 1, m);
      aux.setElement(0, 2, n);
      aux.setElement(1, 0, -m / d);
      aux.setElement(1, 1, l / d);
      aux.setElement(2, 0, -l * n / d);
      aux.setElement(2, 1, -m * n / d);
      aux.setElement(2, 2, d);

      // Setting the value of the matrix for an element whose positive local x axis is parallel to the global positive z axis
    } else if (n == 1) {
      // Setting the value of the aux matrix
      aux.setElement(0, 2, 1);
      aux.setElement(1, 1, 1);
      aux.setElement(2, 0, -1);

      // Setting the value of the matrix for an element whose positive local x axis opposites the global positive z axis
    } else {
      // Setting the value of the aux matrix
      aux.setElement(0, 2, -1);
      aux.setElement(1, 1, 1);
      aux.setElement(2, 0, 1);

    }

    // Inserting the aux matrix at the positions (0,0) til (dl.getNumCol()*this.getNdf()-3,dl.getNumCol()*this.getNdf()-3) of the matrix
    for (int i = 0; i < (dl.getNumCol() * 6) / 3; i++) {
      aux.copySubMatrix(0, 0, 3, 3, 3 * i, 3 * i, transf);
    }
    return (transf);
  
  }

  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IMatrix n, IMatrix c) {
    IMatrix n1 = new IMatrix(6, 6 * (n.getNumCol()));
    for (int i = 0; i < n.getNumCol(); i++) {
      n1.setElement(0, 6 * i, n.getElement(0, i));
      n1.setElement(1, 6 * i + 1, n.getElement(0, i));
      n1.setElement(2, 6 * i + 2, n.getElement(0, i));
      n1.setElement(3, 6 * i + 3, n.getElement(0, i));
      n1.setElement(4, 6 * i + 4, n.getElement(0, i));
      n1.setElement(5, 6 * i + 5, n.getElement(0, i));
    }
    return n1;
  }
  

  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IMatrix n) {
    // TODO Auto-generated method stub
    return null;
  }

  
}