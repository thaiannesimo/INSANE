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

import java.util.ArrayList;

import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/**
 * A class representing an analysis model for a micro-polar continuum in a plane state.
 * @author Lapo Gori
 * @since March 2016
 */
public abstract class MicroPolarPlane extends MicroPolar {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs an analysis model for a micro-polar continuum in a plane state.
   */
  public MicroPolarPlane() {
    super();
  }

  /**
   * Returns the inverse of jacobian matrix.
   * @param a The jacobian matrix.
   * @return the inverse of jacobian matrix.
   */
  protected IMatrix invertJacobian(IMatrix a) {
    IMatrix b = new IMatrix(2, 2);
    b.setElement(0, 0, a.getElement(1, 1));
    b.setElement(0, 1, ((-1) * (a.getElement(1, 0))));
    b.setElement(1, 0, ((-1) * (a.getElement(0, 1))));
    b.setElement(1, 1, a.getElement(0, 0));
    b.transpose();
    b.setScale(1.0 / a.determinantLu());
    return (b);
  }

  @Override
  public int getDominion() {
    return 2;
  }

  @Override
  public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
    return (gps.getThickness());
  }

  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
    IMatrix matrixN = new IMatrix(3, (3 * (n.getSize())));
    for (int i = 0; i < (n.getSize()); i++) {
      for (int j = 0; j < 3; j++) {
        matrixN.setElement(j, (3 * i) + j, (n.getElement(i)));
      }
    }
    return matrixN;
  }

  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix transf = new IMatrix(dl.getNumCol() * 3, dl.getNumCol() * 3);
    transf.setIdentity();
    return transf;
  }

  @Override
  public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix r = new IMatrix(3, 3);
    r.setIdentity();
    return r;
  }

  @Override
  public IMatrix getTranslationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix r = new IMatrix(3, 3);
    return r;
  }

  @Override
  public StringPointValues getDofLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("MRz");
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
  public int getDofIndex(String s, int nDof) {
    if (s.trim().equals("Dx")) {
      return 0;
    } else if (s.trim().equals("Dy")) {
      return 1;
    } else if (s.trim().equals("MRz")) {
      return 2;
    } else {
      return -1;
    }
  }

  @Override
  public boolean containsDofLabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dx") || s.trim().equals("Dy") || s.trim().equals("MRz")) {
      b = true;
    }
    return b;
  }

  @Override
  public int getNumberOfDof(int n) {
    return 3 * n;
  }

}