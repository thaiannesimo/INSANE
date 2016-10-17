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
 * A class representing a StretchPlane.
 * 
 * @author Jamile Fuina
 * @since 09/06/2008
 */
public abstract class StretchPolarPlane extends MicromorphicPlane {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Stretch Plane Analysis Model to continuum with microstretch.
   */
  public StretchPolarPlane() {
    super();
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
    IMatrix matrixN = new IMatrix(4, (4 * (n.getSize())));
    for (int i = 0; i < (n.getSize()); i++) {
      for (int j = 0; j < 4; j++) {
        matrixN.setElement(j, (4 * i) + j, (n.getElement(i)));
      }
    }
    return matrixN;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix transf = new IMatrix(cN.getNumRow() * 4, cN.getNumRow() * 4);
    transf.setIdentity();
    return transf;
  }

  /** {@inheritDoc} */
  @Override
  public StringPointValues getDOFLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("MRz");
    spv.addPointValue("MS");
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
    } else if (s.trim().equals("MS")) {
      return 3;
    } else {
      return -1;
    }
  }

  /** {@inheritDoc} */
  @Override
  public boolean containsDOFlabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dx") || s.trim().equals("Dy") || s.trim().equals("MRz") || s.trim().equals("MS")) {
      b = true;
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDOF(int n) {
    return 4 * n;
  }

  // The methods below are mentioned only to class
  // StretchPolarPlaneStrainMicroplane and StretchPolarPlaneStressMicroplane.
  // Those that is common to the too much children of StretchPolarPlane are
  // override for them.

  /** {@inheritDoc} */
  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(12, 12);
    double g = e.getElement(3, 3);
    double elast = e.getElement(0, 0);
    double ni = e.getElement(0, 1);
    double alpha = e.getElement(3, 1);
    double h = e.getElement(3, 4);
    double c = e.getElement(3, 5);
    double lambda = (elast * ni) / ((1.0 - 2.0 * ni) * (1.0 + ni));
    double aux1 = lambda + (c * c / h) + 2.0 * g;
    double aux2 = lambda + (c * c / h);
    double lf = e.getElement(3, 0);
    double eta = e.getElement(0, 4);
    double a = (2.0 * eta * eta) / (lf * lf * (2.0 * eta - g * lf * lf));
    double b = (2.0 * eta) * (g * lf * lf - eta) / (lf * lf * (2.0 * eta - g * lf * lf));
    d.setElement(0, 0, aux1);
    d.setElement(0, 3, aux2);
    d.setElement(0, 4, aux2);
    d.setElement(0, 5, c);
    d.setElement(1, 1, g + alpha);
    d.setElement(1, 2, g - alpha);
    d.setElement(2, 1, g - alpha);
    d.setElement(2, 2, g + alpha);
    d.setElement(3, 0, aux2);
    d.setElement(3, 3, aux1);
    d.setElement(3, 4, aux2);
    d.setElement(3, 5, c);
    d.setElement(4, 0, aux2);
    d.setElement(4, 3, aux2);
    d.setElement(4, 4, aux1);
    d.setElement(4, 5, c);
    d.setElement(5, 0, c);
    d.setElement(5, 3, c);
    d.setElement(5, 4, c);
    d.setElement(5, 5, h);
    d.setElement(6, 6, 2.0 * g);
    d.setElement(7, 7, 2.0 * g);
    d.setElement(8, 8, a);
    d.setElement(8, 10, b);
    d.setElement(9, 9, a);
    d.setElement(9, 11, b);
    d.setElement(10, 8, b);
    d.setElement(10, 10, a);
    d.setElement(11, 9, b);
    d.setElement(11, 11, a);
    return d;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfInternalVariables() {
    return 12;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDualInternalVariables() {
    return 12;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getInternalVariablesLabels() {
    // GAMMAxx, GAMMAxy, GAMMAyx, GAMMAyy, GAMMAzz, PHI, PHIx*La, PHIy*La,
    // KAPPAxz*Lf, KAPPAyz*Lf, KAPPAzx*Lf, KAPPAzy*Lf
    String[] dLabels = { "Strain_gxx", "Strain_gxy", "Strain_gyx", "Strain_gyy", "Strain_gzz", "Strain_Phi",
        "Strain_Phi_x_X_La", "Strain_Phi_y_X_La", "Strain_kappa_xz_X_Lf", "Strain_kappa_yz_x_Lf",
        "Strain_kappa_zx_x_Lf", "Strain_kappa_zy_x_Lf" };
    // String[] dLabels = {"\u03b3xx", "\u03b3xy", "\u03b3yx", "\u03b3yy",
    // "\u03b3zz", "\u03c6", "\u03c6xLa", "\u03c6yLa", "\u03baxzLf",
    // "\u03bayzLf", "\u03bazxLf", "\u03bazyLf"};
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getDualInternalVariablesLabels() {
    // SIGMAxx, SIGMAxy, SIGMAyx, SIGMAyy, SIGMAzz, PSI, LAMBDAx/La, LAMBDAy/La,
    // MUxz/Lf, MUyz/Lf, MUzx/Lf, MUzy/Lf
    String[] dLabels = { "Stress_Sxx", "Stress_Sxy", "Stress_Syx", "Stress_Syy", "Stress_Szz", "Stress_Ps",
        "Stress_Lb_x/La", "Stress_Lb_y/La", "Stress_MU_xz/Lf", "Stress_MU_yz/Lf", "Stress_MU_zx/Lf",
        "Stress_MU_zy/Lf" };
    // String[] dLabels = {"\u03c3xx", "\u03c3xy", "\u03c3yx", "\u03c3yy",
    // "\u03c3zz", "\u03c8", "\u03bbx/La", "\u03bby/La", "\u03bcxz/Lf",
    // "\u03bcyz/Lf", "\u03bczx/Lf", "\u03bczy/Lf"};
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public IVector expandVector(IVector a) {
    IVector vector = new IVector(22);
    vector.setElement(0, a.getElement(0));
    vector.setElement(1, a.getElement(1));
    vector.setElement(3, a.getElement(2));
    vector.setElement(4, a.getElement(3));
    vector.setElement(8, a.getElement(4));
    vector.setElement(18, a.getElement(5));
    vector.setElement(19, a.getElement(6));
    vector.setElement(20, a.getElement(7));
    vector.setElement(11, a.getElement(8));
    vector.setElement(14, a.getElement(9));
    vector.setElement(15, a.getElement(10));
    vector.setElement(16, a.getElement(11));
    return vector;
  }

  /** {@inheritDoc} */
  @Override
  public IVector reducedVector(IVector a) {
    IVector vector = new IVector(12);
    vector.setElement(0, a.getElement(0));
    vector.setElement(1, a.getElement(1));
    vector.setElement(2, a.getElement(3));
    vector.setElement(3, a.getElement(4));
    vector.setElement(4, a.getElement(8));
    vector.setElement(5, a.getElement(18));
    vector.setElement(6, a.getElement(19));
    vector.setElement(7, a.getElement(20));
    vector.setElement(8, a.getElement(11));
    vector.setElement(9, a.getElement(14));
    vector.setElement(10, a.getElement(15));
    vector.setElement(11, a.getElement(16));
    return vector;
  }

  /** {@inheritDoc} */
  public IVector reducedStressXMicroexpansionOperator(IMatrix a) {
    IVector aux = new IVector(5);
    aux.setElement(0, a.getElement(0, 0));
    aux.setElement(3, a.getElement(1, 1));
    aux.setElement(4, a.getElement(2, 2));
    return aux;
  }

  /** {@inheritDoc} */
  public IMatrix reducedMicroStressXGradMicroexpansionOperator(IMatrix a) {
    IMatrix m = new IMatrix(2, 2);
    m.setElement(0, 0, a.getElement(0, 0));
    m.setElement(1, 1, a.getElement(1, 1));
    return m;
  }

  /** {@inheritDoc} */
  public IVector groupVectorMicrostretch(IVector stress, IVector couplestress, double microstress, IVector microforce) {
    IVector group = new IVector(12);
    group.setElement(0, stress.getElement(0));
    group.setElement(1, stress.getElement(1));
    group.setElement(2, stress.getElement(2));
    group.setElement(3, stress.getElement(3));
    group.setElement(4, stress.getElement(4));
    group.setElement(5, microstress);
    group.setElement(6, microforce.getElement(0));
    group.setElement(7, microforce.getElement(1));
    group.setElement(8, couplestress.getElement(0));
    group.setElement(9, couplestress.getElement(1));
    group.setElement(10, couplestress.getElement(2));
    group.setElement(11, couplestress.getElement(3));

    return group;
  }

  /** {@inheritDoc} */
  public IMatrix groupIMatrixMicrostretch(IMatrix ctStress, IVector eSigmaPhiTanV, IMatrix ctCouplestress,
      double eMicrostressTan, IVector eMicrostressGammaTanV, IMatrix eLambdaTanM2) {
    IMatrix group = new IMatrix(12, 12);
    ctStress.copySubMatrix(0, 0, 5, 5, 0, 0, group);
    for (int i = 0; i < eSigmaPhiTanV.getSize(); i++) {
      group.setElement(i, 5, eSigmaPhiTanV.getElement(i));
    }
    for (int i = 0; i < eMicrostressGammaTanV.getSize(); i++) {
      group.setElement(5, i, eMicrostressGammaTanV.getElement(i));
    }
    group.setElement(5, 5, eMicrostressTan);
    eLambdaTanM2.copySubMatrix(0, 0, 2, 2, 6, 6, group);
    ctCouplestress.copySubMatrix(0, 0, 4, 4, 8, 8, group);
    return group;
  }

  /** {@inheritDoc} */
  public IVector getMicroforceOrGradMicroexpansionVector(IVector a) {
    IVector aux = new IVector(2);
    aux.setElement(0, a.getElement(19));
    aux.setElement(1, a.getElement(20));
    return aux;
  }

}
