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
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;

/**
 * A class representing a line analysis model in 1D.
 * @author Marcelo Lucas, Roque Pitangueira, Flavio Fonseca, Jamile Fuina
 * @since September 2004, last modified June 2008
 */
public class Line1D extends Line {

  private static final long serialVersionUID = 1L;

  @Override
  protected int getNdf() {
    return 1;
  }

  @Override
  public String getLabel() {
    return "Line1D";
  }

  @Override
  public StringPointValues getDofLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");

    return spv;
  }

  @Override
  public ArrayList<StringPointValues> getDofLabels(int n) {
    ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
    StringPointValues spv = this.getDofLabels();
    for (int i = 0; i < n; i++) {
      al.add(i, spv);
    }
    return al;
  }

  @Override
  public boolean containsDofLabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dx")) {
      b = true;
    }
    return b;
  }

  @Override
  public int getDofIndex(String s, int nDof) {
    if (s.trim().equals("Dx")) {
      return 0;
    } else {
      return -1;
    }
  }

  @Override
  public int getNumberOfDof(int n) {
    return n;
  }

  @Override
  public int getDominion() {
    return 1;
  }

  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cn) {
    IMatrix t = new IMatrix(this.getNdf() * cn.getNumRow(), this.getNdf() * cn.getNumRow());
    t.setIdentity();
    return t;
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix b = new IMatrix(1, d.getNumCol());
    for (int i = 0; i < b.getNumCol(); i++) {
      b.setElement(0, i, d.getElement(0, i));
    }

    double jacobian = this.getJacobianTransformation(d, c);
    b.scale(1 / jacobian);

    return b;
  }
  
  @Override
  public BooleanPointValues getTemperatureAffectedInternalVariables() {
    BooleanPointValues temperatureAffectedInternalVariables = new BooleanPointValues();
      temperatureAffectedInternalVariables.addPointValue(true);
    return temperatureAffectedInternalVariables;
  }

}