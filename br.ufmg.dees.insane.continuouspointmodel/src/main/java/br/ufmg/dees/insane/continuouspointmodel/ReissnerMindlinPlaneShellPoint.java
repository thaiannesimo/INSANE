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

package br.ufmg.dees.insane.continuouspointmodel;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;

/**
 * A class representing an ReissnerMindlinPlatePoint analysis model.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since 13/05/2013
 */
public class ReissnerMindlinPlaneShellPoint extends ReissnerMindlinPlatePoint implements Serializable {

  private static final long serialVersionUID = 1L;

  @Override
  public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix l = new IMatrix(5, 8);
    l.setElement(0, 0, 1.0);
    l.setElement(1, 1, 1.0);
    l.setElement(2, 2, 1.0);
    l.setElement(0, 3, c.getElement(2, 0));
    l.setElement(1, 4, c.getElement(2, 0));
    l.setElement(2, 5, c.getElement(2, 0));
    l.setElement(3, 6, 1.0);
    l.setElement(4, 7, 1.0);
    return l;
  }
  
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix l = new IMatrix(8, 12);
    l.setElement(0, 0, 1.0);
    l.setElement(1, 1, 1.0);
    l.setElement(2, 2, 1.0);
    l.setElement(3, 3, 1.0);
    l.setElement(0, 4, c.getElement(2, 0));
    l.setElement(1, 5, c.getElement(2, 0));
    l.setElement(2, 6, c.getElement(2, 0));
    l.setElement(3, 7, c.getElement(2, 0));
    l.setElement(4, 8, 1.0);
    l.setElement(5, 9, 1.0);
    l.setElement(6, 10, 1.0);
    l.setElement(7, 11, 1.0);
    return l;
  }
  
  @Override
  public IMatrix getDualInternalVariableOperator(IMatrix e) {
    IMatrix d = new IMatrix(5, 5);
    double ex = e.getElement(0, 0);
    double ey = e.getElement(1, 1);
    double vxy = e.getElement(0, 1);
    double vyx = vxy * ey/ex;
    double gxy = e.getElement(3, 3);
    double gxz = e.getElement(4, 4);
    double gyz = e.getElement(5, 5);
    double k = (1 / (1 - (vxy * vyx)));

    d.setElement(0, 0, (k * ex));
    d.setElement(0, 1, (k * vxy * ey));
    d.setElement(1, 0, (k * vxy * ey));
    d.setElement(1, 1, (k * ey));
    d.setElement(2, 2, (gxy));

    d.setElement(3, 3, (5 * gxz / 6));
    d.setElement(4, 4, (5 * gyz / 6));
    return (d);
  }

  /*public IMatrix getDualInternalVariableOperator(IMatrix e) {
    IMatrix d = new IMatrix(8, 8);
    double ex = e.getElement(0, 0);
    double ey = e.getElement(1, 1);
    double vxy = e.getElement(0, 1);
    double vyx = e.getElement(1, 0);
    double gxy = e.getElement(3, 3);
    double gxz = e.getElement(4, 4);
    double gyz = e.getElement(5, 5);
    double k = (1 / (1 - (vxy * vyx)));

    d.setElement(0, 0, (k * ex));
    d.setElement(0, 1, (k * vxy * ex));
    d.setElement(1, 0, (k * vyx * ex));
    d.setElement(1, 1, (k * ey));
    d.setElement(2, 2, (k * (1 - (vyx * vxy)) * gxy));

    d.setElement(3, 3, (k * ex) / 12);
    d.setElement(3, 4, (k * vxy * ex) / 12);
    d.setElement(4, 3, (k * vyx * ex) / 12);
    d.setElement(4, 4, (k * ey) / 12);
    d.setElement(5, 5, (k * (1 - (vyx * vxy)) * gxy) / 12);
    
    d.setElement(6, 6, (5 * gxz / 6));
    d.setElement(7, 7, (5 * gyz / 6));
    return (d);
  }*/
  
  @Override
  public IMatrix getMaterialDirectionMatrix(double angle) {

    // .................[ c*c s*s s*c 0 0 ]
    // .................[ s*s c*c -s*c 0 0 ]
    // transformation = [ -2*s*c 2*s*c c*c-s*s 0 0 ]
    // .................[ 0 0 0 1 0 ]
    // .................[ 0 0 0 0 1 ]

    double c = Math.cos(angle);
    double s = Math.sin(angle);

    if (Math.abs(c) < ContinuousPointModel.ZERO) {
      c = 0.0;
    }
    if (Math.abs(s) < ContinuousPointModel.ZERO) {
      s = 0.0;
    }

    IMatrix te = new IMatrix(5, 5);
    te.setElement(0, 0, c * c);
    te.setElement(0, 1, s * s);
    te.setElement(0, 2, s * c);

    te.setElement(1, 0, s * s);
    te.setElement(1, 1, c * c);
    te.setElement(1, 2, -s * c);

    te.setElement(2, 0, -2 * c * s);
    te.setElement(2, 1, 2 * c * s);
    te.setElement(2, 2, c * c - s * s);

    te.setElement(3, 3, 1.0);
    te.setElement(4, 4, 1.0);

    return te;
  }

  @Override
  public IVector getCurrentVariables(IVector v) {
    IVector aux = new IVector(5);
    aux.setElement(0, v.getElement(3));
    aux.setElement(1, v.getElement(4));
    aux.setElement(2, v.getElement(5));
    aux.setElement(3, v.getElement(6));
    aux.setElement(4, v.getElement(7));
    return aux;
  }
  
  @Override
  public IVector getActiveInternalVariablesVector(IMatrix a) {
    IVector vec = new IVector(5);
    vec.setElement(0, a.getElement(0, 0));
    vec.setElement(1, a.getElement(1, 1));
    vec.setElement(2, a.getElement(0, 1) + a.getElement(1, 0));
    vec.setElement(3, a.getElement(0, 2) + a.getElement(2, 0));
    vec.setElement(4, a.getElement(2, 1) + a.getElement(1, 2));
    return vec;
  }
  
  @Override
  public IVector getActiveDualInternalVariablesVector(IMatrix a) {
    IVector vec = new IVector(5);
    vec.setElement(0, a.getElement(0, 0));
    vec.setElement(1, a.getElement(1, 1));
    vec.setElement(2, a.getElement(0, 1));
    vec.setElement(3, a.getElement(0, 2));
    vec.setElement(4, a.getElement(1, 2));
    return vec;
  }

  @Override
  public String getLabel() {
    return "ReissnerMindlinPlaneShellPoint";
  }

}
