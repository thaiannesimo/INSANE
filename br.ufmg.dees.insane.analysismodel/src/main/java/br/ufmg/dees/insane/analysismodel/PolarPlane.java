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
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/**
 * A class representing a PolarPlane.
 * 
 * @author Jamile Fuina
 * @since 17/11/2005
 */
public abstract class PolarPlane extends MicromorphicPlane {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Polar Plane Analysis Model to Cosserat continuum.
   */
  public PolarPlane() {
  }

  /** {@inheritDoc} */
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

  /** {@inheritDoc} */
  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix transf = new IMatrix(dl.getNumCol() * 3, dl.getNumCol() * 3);
    transf.setIdentity();
    return transf;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix r = new IMatrix(3, 3);
    r.setIdentity();
    return r;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getTranslationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix r = new IMatrix(3, 3);
    return r;
  }

  /** {@inheritDoc} */
  @Override
  public StringPointValues getDOFLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("MRz");
    return spv;
  }

  /** {@inheritDoc} */
  @Override
  public int getDOFindex(String s, int nDOF) {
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

  /** {@inheritDoc} */
  @Override
  public boolean containsDOFlabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dx") || s.trim().equals("Dy") || s.trim().equals("MRz")) {
      b = true;
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDOF(int n) {
    return 3 * n;
  }

  // The methods below are mentioned only to class PolarPlaneStrainMicroplane
  // and
  // PolarPlaneStressMicroplane.
  // Those that is common to the too much children of PolarPlane are override
  // for them.

  /** {@inheritDoc} */
  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(9, 9);
    double g = e.getElement(3, 3);
    double elast = e.getElement(0, 0);
    double ni = e.getElement(0, 1);
    double alpha = e.getElement(3, 1);
    double lambda = (elast * ni) / ((1.0 - 2.0 * ni) * (1.0 + ni));
    double eta = e.getElement(0, 4);
    double lf = e.getElement(3, 0);
    double a = (2.0 * eta * eta) / (lf * lf * (2.0 * eta - g * lf * lf));
    double b = (2.0 * eta) * (g * lf * lf - eta) / (lf * lf * (2.0 * eta - g * lf * lf));
    d.setElement(0, 0, lambda + 2.0 * g);
    d.setElement(0, 3, lambda);
    d.setElement(0, 4, lambda);
    d.setElement(1, 1, g + alpha);
    d.setElement(1, 2, g - alpha);
    d.setElement(2, 1, g - alpha);
    d.setElement(2, 2, g + alpha);
    d.setElement(3, 0, lambda);
    d.setElement(3, 3, lambda + 2.0 * g);
    d.setElement(3, 4, lambda);
    d.setElement(4, 0, lambda);
    d.setElement(4, 3, lambda);
    d.setElement(4, 4, lambda + 2.0 * g);
    d.setElement(5, 5, a);
    d.setElement(5, 7, b);
    d.setElement(6, 6, a);
    d.setElement(6, 8, b);
    d.setElement(7, 5, b);
    d.setElement(7, 7, a);
    d.setElement(8, 6, b);
    d.setElement(8, 8, a);
    return d;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfInternalVariables() {
    return 9;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDualInternalVariables() {
    return 9;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getInternalVariablesLabels() {
    String[] dLabels = { "Strain_gxx", "Strain_gxy", "Strain_gyx", "Strain_gyy", "Strain_gzz", "Strain_kxzLf",
        "Strain_kyzLf", "Strain_kzxLf", "Strain_kzyLf" };
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "Stress_Sxx", "Stress_Sxy", "Stress_Syx", "Stress_Syy", "Stress_Szz", "Stress_Sxz/Lf",
        "Stress_Syz/Lf", "Stress_Szx/Lf", "Stress_Szy/Lf" };
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public IVector expandVector(IVector a) {
    IVector vector = new IVector(18);
    vector.setElement(0, a.getElement(0));
    vector.setElement(1, a.getElement(1));
    vector.setElement(3, a.getElement(2));
    vector.setElement(4, a.getElement(3));
    vector.setElement(8, a.getElement(4));
    vector.setElement(11, a.getElement(5));
    vector.setElement(14, a.getElement(6));
    vector.setElement(15, a.getElement(7));
    vector.setElement(16, a.getElement(8));
    return vector;
  }

  /** {@inheritDoc} */
  @Override
  public IVector reducedVector(IVector a) {
    IVector vector = new IVector(9);
    vector.setElement(0, a.getElement(0));
    vector.setElement(1, a.getElement(1));
    vector.setElement(2, a.getElement(3));
    vector.setElement(3, a.getElement(4));
    vector.setElement(4, a.getElement(8));
    vector.setElement(5, a.getElement(11));
    vector.setElement(6, a.getElement(14));
    vector.setElement(7, a.getElement(15));
    vector.setElement(8, a.getElement(16));
    return vector;
  }

  /** {@inheritDoc} */
  public IVector groupVectorMicropolar(IVector stress, IVector couplestress) {
    IVector group = new IVector(9);
    group.setElement(0, stress.getElement(0));
    group.setElement(1, stress.getElement(1));
    group.setElement(2, stress.getElement(2));
    group.setElement(3, stress.getElement(3));
    group.setElement(4, stress.getElement(4));
    group.setElement(5, couplestress.getElement(0));
    group.setElement(6, couplestress.getElement(1));
    group.setElement(7, couplestress.getElement(2));
    group.setElement(8, couplestress.getElement(3));
    return group;
  }

  /** {@inheritDoc} */
  public IMatrix groupIMatrixMicropolar(IMatrix ctStress, IMatrix ctCouplestress) {
    IMatrix group = new IMatrix(9, 9);
    ctStress.copySubMatrix(0, 0, 5, 5, 0, 0, group);
    ctCouplestress.copySubMatrix(0, 0, 4, 4, 5, 5, group);
    return group;
  }

}
