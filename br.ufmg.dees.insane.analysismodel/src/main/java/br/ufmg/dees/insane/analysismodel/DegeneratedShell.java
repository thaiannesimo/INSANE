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

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing a curved 3D shell elements.
 * 
 * @author Danilo Bento Oliveira, Samuel Silva Penna
 * @since 25/03/2021
 */
public class DegeneratedShell extends Solid implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * Constructs an Degenerated Shell analysis model.
   */
  public DegeneratedShell() {
    super();
  }

  @Override
  public String getLabel() {
    return "DegeneratedShell";
  }
  
  @Override
  public int getNumberOfDualInternalVariables() {
    return 5;
  }

  @Override
  public int getNumberOfInternalVariables() {
    return 5;
  }
 
  @Override
  public String[] getDualInternalVariablesLabels() {
    // "sigmaXX", "sigmaYY", "sigmaZZ", "tauXY", "tauXZ", "tauYZ"
    String[] dLabels = { "Stress_Sxx", "Stress_Syy", "Stress_Sxy", "Stress_Sxz", "Stress_Syz" };
    // String[] dLabels = {"\u03c3xx", "\u03c3yy", "\u03c3zz", "\u03c3xy", "\u03c3xz", "\u03c3yz"};
    return dLabels;
  }

  @Override
  public String[] getInternalVariablesLabels() {
    // "epsilonXX", "epsilonYY", "epsilonZZ", "gammaXY", "gammaXZ", "gammaYZ"
    String[] dLabels = { "Strain_exx", "Strain_eyy", "Strain_2exy", "Strain_2exz", "Strain_2eyz" };
    // String[] dLabels = {"\u03b5xx", "\u03b5yy", "\u03b5zz", "2\u03b5xy", "2\u03b5xz", "2\u03b5yz"};
    return dLabels;
  }


  @Override
  public int getDominion() {
    return 3;
  }
  
  @Override
  public IMatrix getGeometricOperator(IVector n) {
    IMatrix matrixN = new IMatrix(3, (3 * (n.getSize())));
    for (int i = 0; i < (n.getSize()); i++) {
      for (int j = 0; j < 3; j++) {
        matrixN.setElement(j, ((3 * i) + j), (n.getElement(i)));
      }
    }
    return matrixN;
  }

  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    
    IMatrix j1 = this.getJacobian(dl, cN);
    int i = 0;
    int j = 1;
    double xi = j1.getElement(i, 0);
    double yi = j1.getElement(i, 1);
    double zi = j1.getElement(i, 2);
    double xj = j1.getElement(j, 0);
    double yj = j1.getElement(j, 1);
    double zj = j1.getElement(j, 2);
    
    IVector z = new IVector(3);
    
    z.setElement(0, yi * zj - yj * zi);
    z.setElement(1, xj * zi - xi * zj);
    z.setElement(2, xi * yj - xj * yi);
    
    IVector n = z.scale2(1.0 / z.norm());
    
    IVector x = new IVector(3);
    
    x.setElement(0, xi);
    x.setElement(1, yi);
    x.setElement(2, zi);
    
    IVector l = x.scale2(1.0 / x.norm());
  
    IVector m = n.cross(l);
    
    IMatrix transf = new IMatrix(5, 6);
    transf.setElement(0, 0, l.getElement(0) * l.getElement(0));
    transf.setElement(0, 1, l.getElement(1) * l.getElement(1));
    transf.setElement(0, 2, l.getElement(2) * l.getElement(2));
    transf.setElement(0, 3, l.getElement(0) * l.getElement(1));
    transf.setElement(0, 4, l.getElement(0) * l.getElement(2));
    transf.setElement(0, 5, l.getElement(1) * l.getElement(2));
    transf.setElement(1, 0, m.getElement(0) * m.getElement(1));
    transf.setElement(1, 1, m.getElement(1) * m.getElement(1));
    transf.setElement(1, 2, m.getElement(2) * m.getElement(2));
    transf.setElement(1, 3, m.getElement(0) * m.getElement(1));
    transf.setElement(1, 4, m.getElement(0) * m.getElement(2));
    transf.setElement(1, 5, m.getElement(1) * m.getElement(2));
    transf.setElement(2, 0, 2 * l.getElement(0) * m.getElement(0));
    transf.setElement(2, 1, 2 * l.getElement(1) * m.getElement(1));
    transf.setElement(2, 2, 2 * l.getElement(2) * m.getElement(2));
    transf.setElement(2, 3, l.getElement(0) * m.getElement(1) + l.getElement(1) * m.getElement(0));
    transf.setElement(2, 4, l.getElement(0) * m.getElement(2) + l.getElement(2) * m.getElement(0));
    transf.setElement(2, 5, l.getElement(1) * m.getElement(2) + l.getElement(2) * m.getElement(1));
    transf.setElement(3, 0, 2 * l.getElement(0) * n.getElement(0));
    transf.setElement(3, 1, 2 * l.getElement(1) * n.getElement(1));
    transf.setElement(3, 2, 2 * l.getElement(2) * n.getElement(2));
    transf.setElement(3, 3, l.getElement(0) * n.getElement(1) + l.getElement(1) * n.getElement(0));
    transf.setElement(3, 4, l.getElement(0) * n.getElement(2) + l.getElement(2) * n.getElement(0));
    transf.setElement(3, 5, l.getElement(1) * n.getElement(2) + l.getElement(2) * n.getElement(1));
    transf.setElement(4, 0, 2 * m.getElement(0) * n.getElement(0));
    transf.setElement(4, 1, 2 * m.getElement(1) * n.getElement(1));
    transf.setElement(4, 2, 2 * m.getElement(2) * n.getElement(2));
    transf.setElement(4, 3, m.getElement(0) * n.getElement(1) + m.getElement(1) * n.getElement(0));
    transf.setElement(4, 4, m.getElement(0) * n.getElement(2) + m.getElement(2) * n.getElement(0));
    transf.setElement(4, 5, m.getElement(1) * n.getElement(2) + m.getElement(2) * n.getElement(1));
    
    return (transf);
  }

  @Override
  public int getNumberOfDof(int n) {
    return 5 * n;
  }

  @Override
  public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
    int i = 0;
    int j = 1;
    int m = cN.getNumRow() - 1;
    double xi = cN.getElement(i, 0);
    double yi = cN.getElement(i, 1);
    double zi = cN.getElement(i, 2);
    double xj = cN.getElement(j, 0);
    double yj = cN.getElement(j, 1);
    double zj = cN.getElement(j, 2);
    double xm = cN.getElement(m, 0);
    double ym = cN.getElement(m, 1);
    double zm = cN.getElement(m, 2);

    // Calculates the direction cosines of the z local axis
    double xim = xm - xi;
    double yim = ym - yi;
    double zim = zm - zi;
    double xij = xj - xi;
    double yij = yj - yi;
    double zij = zj - zi;
    double lzx = yij * zim - zij * yim;
    double lzy = xim * zij - zim * xij;
    double lzz = xij * yim - yij * xim;
    double dz = Math.sqrt(lzx * lzx + lzy * lzy + lzz * lzz);
    lzx = lzx / dz;
    lzy = lzy / dz;
    lzz = lzz / dz;

    double lxx = 0.0;
    double lxy = 0.0;
    double lxz = 0.0;
    double lyx = 0.0;
    double lyy = 0.0;
    double lyz = 0.0;

    // Calculates the direction cosines of the x local axis
    if (lzx == 0.0 && lzy == 0) {
      lxx = 1.0;
      lxy = 0.0;
      lxz = 0.0;
    } else {
      lxx = -1.0 / Math.sqrt(1.0 + (lzx / lzy) * (lzx / lzy));
      lxy = 1.0 / Math.sqrt(1.0 + (lzy / lzx) * (lzy / lzx));
      lxz = 0.0;
    }

    // Calculates the direction cosines of the y local axis
    if (lzx == 0.0 && lzy == 0) {
      lyx = 0.0;
      lyy = 1.0;
      lyz = 0.0;
    } else {
      lyx = -lxy * lzz;
      lyy = lzz * lxx;
      lyz = lzx * lxy - lzy * lxx;
      double dy = Math.sqrt(lyx * lyx + lyy * lyy + lyz * lyz);
      lyx = lyx / dy;
      lyy = lyy / dy;
      lyz = lyz / dy;
    }

    IMatrix l = new IMatrix(3, 3);
    l.setElement(0, 0, lxx);
    l.setElement(0, 1, lxy);
    l.setElement(0, 2, lxz);
    l.setElement(1, 0, lyx);
    l.setElement(1, 1, lyy);
    l.setElement(1, 2, lyz);
    l.setElement(2, 0, lzx);
    l.setElement(2, 1, lzy);
    l.setElement(2, 2, lzz);

    return l;
  }
  
  @Override
  public StringPointValues getDofLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("Dz");
    spv.addPointValue("Rx");
    spv.addPointValue("Ry");
    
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
    } else if (s.trim().equals("Dz")) {
      return 2;
    } else if (s.trim().equals("Rx")) {
      return 3;
    } else if (s.trim().equals("Ry")) {
      return 4;
    } else {
      return -1;
    }
  }

  @Override
  public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(this.getDominion(), this.getDominion());
    jacobian.mul(dl, cN);
    return jacobian.determinantLu();
  }

  /**
   * Returns the jacobian matrix.
   * 
   * @param dl The matrix of local derivates.
   * @param cN The matrix of nodal coordinates.
   * @return dl * cN The jacobian matrix.
   */
  public IMatrix getJacobian(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(this.getDominion(), this.getDominion());
    jacobian.mul(dl, cN);
    return jacobian;
  }

  /**
   * Return the inverse of jacobian matrix.
   * 
   * @param a The jacobian matrix.
   * @return the inverse of jacobian matrix.
   */
  protected IMatrix invertJacobian(IMatrix a) {
    IMatrix b = new IMatrix(3, 3);

    b.setElement(0, 0, (((a.getElement(1, 1)) * (a.getElement(2, 2))) - ((a.getElement(1, 2)) * (a.getElement(2, 1)))));
    b.setElement(0, 1, (-1) * (((a.getElement(1, 0)) * (a.getElement(2, 2))) - ((a.getElement(1, 2)) * (a.getElement(2, 0)))));
    b.setElement(0, 2, (((a.getElement(1, 0)) * (a.getElement(2, 1))) - ((a.getElement(1, 1)) * (a.getElement(2, 0)))));
    b.setElement(1, 0, (-1) * (((a.getElement(0, 1)) * (a.getElement(2, 2))) - ((a.getElement(0, 2)) * (a.getElement(2, 1)))));
    b.setElement(1, 1, (((a.getElement(0, 0)) * (a.getElement(2, 2))) - ((a.getElement(0, 2)) * (a.getElement(2, 0)))));
    b.setElement(1, 2, (-1) * (((a.getElement(0, 0)) * (a.getElement(2, 1))) - ((a.getElement(0, 1)) * (a.getElement(2, 0)))));
    b.setElement(2, 0, (((a.getElement(0, 1)) * (a.getElement(1, 2))) - ((a.getElement(0, 2)) * (a.getElement(1, 1)))));
    b.setElement(2, 1, (-1) * (((a.getElement(0, 0)) * (a.getElement(1, 2))) - ((a.getElement(0, 2)) * (a.getElement(1, 0)))));
    b.setElement(2, 2, (((a.getElement(0, 0)) * (a.getElement(1, 1))) - ((a.getElement(0, 1)) * (a.getElement(1, 0)))));

    b.transpose();
    b.setScale((1.0 / (a.determinantLu())));

    return b;
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = d.getNumCol() / 2;

    IMatrix v1 = this.getcartesianNodalv1(c);
    IMatrix v2 = this.getcartesianNodalv2(c, v1);
    IVector t = this.getthickness(c);
    IMatrix b = new IMatrix(6, (5 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
    IMatrix dG = new IMatrix(3, d.getNumCol());
    dG.mul(j1, d);

    for (int i = 0; i < nNos; i++) {
      b.setElement(0, (5 * i), dG.getElement(0, i));
      b.setElement(0, (5 * i) + 3, dG.getElement(0, i + nNos) * t.getElement(i) * v1.getElement(i, 0));
      b.setElement(0, (5 * i) + 4, -dG.getElement(0, i + nNos) * t.getElement(i) * v2.getElement(i, 0));

      b.setElement(1, (5 * i) + 1, dG.getElement(1, i));
      b.setElement(1, (5 * i) + 3, dG.getElement(1, i + nNos) * t.getElement(i) * v1.getElement(i, 1));
      b.setElement(1, (5 * i) + 4, -dG.getElement(1, i + nNos) * t.getElement(i) * v2.getElement(i, 1));

      b.setElement(2, (5 * i) + 2, dG.getElement(2, i));
      b.setElement(2, (5 * i) + 3, dG.getElement(2, i + nNos) * t.getElement(i) * v1.getElement(i, 2));
      b.setElement(2, (5 * i) + 4, -dG.getElement(2, i + nNos) * t.getElement(i) * v2.getElement(i, 2));

      b.setElement(3, (5 * i), dG.getElement(1, i));
      b.setElement(3, (5 * i) + 1, dG.getElement(0, i));
      b.setElement(3, (5 * i) + 3, t.getElement(i) * (dG.getElement(1, i + nNos) * v1.getElement(i, 0) + dG.getElement(0, i + nNos) * v1.getElement(i, 1)));
      b.setElement(3, (5 * i) + 4, - t.getElement(i) * (dG.getElement(1, i + nNos) * v2.getElement(i, 0) + dG.getElement(0, i + nNos) * v2.getElement(i, 1)));

      b.setElement(4, (5 * i), dG.getElement(2, i));
      b.setElement(4, (5 * i) + 2, dG.getElement(0, i));
      b.setElement(4, (5 * i) + 3, t.getElement(i) * (dG.getElement(2, i + nNos) * v1.getElement(i, 0) + dG.getElement(0, i + nNos) * v1.getElement(i, 2)));
      b.setElement(4, (5 * i) + 4, - t.getElement(i) * (dG.getElement(2, i + nNos) * v2.getElement(i, 0) + dG.getElement(0, i + nNos) * v2.getElement(i, 1)));

      b.setElement(5, (5 * i) + 1, dG.getElement(2, i));
      b.setElement(5, (5 * i) + 2, dG.getElement(1, i));
      b.setElement(5, (5 * i) + 3, t.getElement(i) * (dG.getElement(2, i + nNos) * v1.getElement(i, 1) + dG.getElement(1, i + nNos) * v1.getElement(i, 2)));
      b.setElement(5, (5 * i) + 4, - t.getElement(i) * (dG.getElement(2, i + nNos) * v2.getElement(i, 1) + dG.getElement(1, i + nNos) * v2.getElement(i, 2)));

    }
    
    return b;
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
    
    int nNos = d.getNumCol() / 2;
    
    IMatrix v1 = this.getcartesianNodalv1(c);
    IMatrix v2 = this.getcartesianNodalv2(c, v1);
    IVector t = this.getthickness(c);
    
    IMatrix dG = new IMatrix(3, d.getNumCol());
    IMatrix b = new IMatrix(6, (5 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(j1, d);
    
    IMatrix aux = new IMatrix(3, nNos);

    for (int i = 0; i < aux.getNumCol(); i++) {
      aux.setElement(0, i, dG.getElement(0, i));
      aux.setElement(1, i, dG.getElement(1, i));
      aux.setElement(2, i, dG.getElement(2, i));
    }
    IMatrix l = new IMatrix(3, 5);
    l.mul(aux, u);
    for (int i = 0; i < aux.getNumCol(); i++) {
      aux.setElement(0, i, dG.getElement(0, i+ nNos));
      aux.setElement(1, i, dG.getElement(1, i+ nNos ));
      aux.setElement(2, i, dG.getElement(2, i+ nNos));
    }
    IMatrix l2 = new IMatrix(3, 5);
    l2.mul(aux, u);
    //l.add(l2);
                
    for (int i = 0; i < nNos; i++) {
      b.setElement(0, (5 * i) + 0, dG.getElement(0, i) * l.getElement(0, 0));
      b.setElement(0, (5 * i) + 1, dG.getElement(0, i) * l.getElement(0, 1));
      b.setElement(0, (5 * i) + 2, dG.getElement(0, i) * l.getElement(0, 2));
      b.setElement(0, (5 * i) + 3, 3 * dG.getElement(0, i + nNos) * t.getElement(i) * v1.getElement(i, 0) * l2.getElement(0, 3));
      b.setElement(0, (5 * i) + 4, -3 * dG.getElement(0, i + nNos) * t.getElement(i) * v2.getElement(i, 0) * l2.getElement(1, 4));
      // b.setElement(0, (5 * i) + 3, dG.getElement(0, i + nNos) * t.getElement(i) * (v1.getElement(i, 0) * l.getElement(0, 0) + v1.getElement(i, 1) * l.getElement(0, 1) + v1.getElement(i, 2) * l.getElement(0, 2)));
      //b.setElement(0, (5 * i) + 4, -dG.getElement(0, i + nNos) * t.getElement(i) * (v2.getElement(i, 0) * l.getElement(0, 0) + v2.getElement(i, 1) * l.getElement(0, 1) + v2.getElement(i, 2) * l.getElement(0, 2)));
            
      b.setElement(1, (5 * i) + 0, dG.getElement(1, i) * l.getElement(1, 0));
      b.setElement(1, (5 * i) + 1, dG.getElement(1, i) * l.getElement(1, 1));
      b.setElement(1, (5 * i) + 2, dG.getElement(1, i) * l.getElement(1, 2));
      b.setElement(1, (5 * i) + 3, 3 * dG.getElement(1, i+ nNos) * t.getElement(i) * v1.getElement(i, 1) * l2.getElement(1, 3));
      b.setElement(1, (5 * i) + 4, -3 * dG.getElement(1, i+ nNos) * t.getElement(i) * v2.getElement(i, 1) * l2.getElement(1, 4));
      //b.setElement(1, (5 * i) + 3, dG.getElement(1, i + nNos) * t.getElement(i) * (v1.getElement(i, 0) * l.getElement(1, 0) + v1.getElement(i, 1) * l.getElement(1, 1) + v1.getElement(i, 2) * l.getElement(1, 2)));
      //b.setElement(1, (5 * i) + 4, -dG.getElement(1, i + nNos) * t.getElement(i) * (v2.getElement(i, 0) * l.getElement(1, 0) + v2.getElement(i, 1) * l.getElement(1, 1) + v2.getElement(i, 2) * l.getElement(1, 2)));
      
      b.setElement(2, (5 * i) + 0, dG.getElement(2, i) * l.getElement(2, 0));
      b.setElement(2, (5 * i) + 1, dG.getElement(2, i) * l.getElement(2, 1));
      b.setElement(2, (5 * i) + 2, dG.getElement(2, i) * l.getElement(2, 2));
      b.setElement(2, (5 * i) + 3, 3 * dG.getElement(2, i+ nNos) * t.getElement(i) * v1.getElement(i, 2) * l2.getElement(1, 3));
      b.setElement(2, (5 * i) + 4, -3 * dG.getElement(2, i+ nNos) * t.getElement(i) * v2.getElement(i, 2) * l2.getElement(1, 4));
      //b.setElement(2, (5 * i) + 3, dG.getElement(2, i + nNos) * t.getElement(i) * (v1.getElement(i, 0) * l.getElement(2, 0) + v1.getElement(i, 1) * l.getElement(2, 1) + v1.getElement(i, 2) * l.getElement(2, 2)));
      //b.setElement(2, (5 * i) + 4, -dG.getElement(2, i + nNos) * t.getElement(i) * (v2.getElement(i, 0) * l.getElement(2, 0) + v2.getElement(i, 1) * l.getElement(2, 1) + v2.getElement(i, 2) * l.getElement(2, 2)));
      
      b.setElement(3, (5 * i) + 0, dG.getElement(0, i) * l.getElement(1, 0) + dG.getElement(1, i) * l.getElement(0, 0));
      b.setElement(3, (5 * i) + 1, dG.getElement(0, i) * l.getElement(1, 1) + dG.getElement(1, i) * l.getElement(0, 1));
      b.setElement(3, (5 * i) + 2, dG.getElement(0, i) * l.getElement(1, 2) + dG.getElement(1, i) * l.getElement(0, 2));
      //b.setElement(3, (5 * i) + 3, dG.getElement(0, i + nNos) * t.getElement(i) * (v1.getElement(i, 0) * l.getElement(1, 0) + v1.getElement(i, 1) * l.getElement(1, 1) + v1.getElement(i, 2) * l.getElement(1, 2)) +
      //dG.getElement(1, i + nNos) * t.getElement(i) * (v1.getElement(i, 0) * l.getElement(0, 0) + v1.getElement(i, 1) * l.getElement(0, 1) + v1.getElement(i, 2) * l.getElement(0, 2)));;
      //b.setElement(3, (5 * i) + 4, - dG.getElement(0, i + nNos) * t.getElement(i) * (v2.getElement(i, 0) * l.getElement(1, 0) + v2.getElement(i, 1) * l.getElement(1, 1) + v2.getElement(i, 2) * l.getElement(1, 2)) -
      //dG.getElement(1, i + nNos) * t.getElement(i) * (v2.getElement(i, 0) * l.getElement(0, 0) + v2.getElement(i, 1) * l.getElement(0, 1) + v2.getElement(i, 2) * l.getElement(0, 2)));
                  
      b.setElement(4, (5 * i) + 0, dG.getElement(0, i) * l.getElement(2, 0) + dG.getElement(2, i) * l.getElement(0, 0));
      b.setElement(4, (5 * i) + 1, dG.getElement(0, i) * l.getElement(2, 1) + dG.getElement(2, i) * l.getElement(0, 1));
      b.setElement(4, (5 * i) + 2, dG.getElement(0, i) * l.getElement(2, 2) + dG.getElement(2, i) * l.getElement(0, 2));
     // b.setElement(4, (5 * i) + 3, dG.getElement(0, i + nNos) * t.getElement(i) * (v1.getElement(i, 0) * l.getElement(2, 0) + v1.getElement(i, 1) * l.getElement(2, 1) + v1.getElement(i, 2) * l.getElement(2, 2)) +
     // dG.getElement(2, i + nNos) * t.getElement(i) * (v1.getElement(i, 0) * l.getElement(0, 0) + v1.getElement(i, 1) * l.getElement(0, 1) + v1.getElement(i, 2) * l.getElement(0, 2)));;
     // b.setElement(4, (5 * i) + 4, - dG.getElement(0, i + nNos) * t.getElement(i) * (v2.getElement(i, 0) * l.getElement(1, 0) + v2.getElement(i, 1) * l.getElement(1, 1) + v2.getElement(i, 2) * l.getElement(1, 2)) -
     // dG.getElement(2, i + nNos) * t.getElement(i) * (v2.getElement(i, 0) * l.getElement(0, 0) + v2.getElement(i, 1) * l.getElement(0, 1) + v2.getElement(i, 2) * l.getElement(0, 2)));
          
      b.setElement(5, (5 * i) + 0, dG.getElement(1, i) * l.getElement(2, 0) + dG.getElement(2, i) * l.getElement(1, 0));
      b.setElement(5, (5 * i) + 1, dG.getElement(1, i) * l.getElement(2, 1) + dG.getElement(2, i) * l.getElement(1, 1));
      b.setElement(5, (5 * i) + 2, dG.getElement(1, i) * l.getElement(2, 2) + dG.getElement(2, i) * l.getElement(1, 2));
     // b.setElement(5, (5 * i) + 3, dG.getElement(1, i + nNos) * t.getElement(i) * (v1.getElement(i, 0) * l.getElement(2, 0) + v1.getElement(i, 1) * l.getElement(2, 1) + v1.getElement(i, 2) * l.getElement(2, 2)) +
     // dG.getElement(2, i + nNos) * t.getElement(i) * (v1.getElement(i, 0) * l.getElement(1, 0) + v1.getElement(i, 1) * l.getElement(1, 1) + v1.getElement(i, 2) * l.getElement(1, 2)));;
     // b.setElement(5, (5 * i) + 4, - dG.getElement(1, i + nNos) * t.getElement(i) * (v2.getElement(i, 0) * l.getElement(2, 0) + v2.getElement(i, 1) * l.getElement(2, 1) + v2.getElement(i, 2) * l.getElement(2, 2)) -
     // dG.getElement(2, i + nNos) * t.getElement(i) * (v2.getElement(i, 0) * l.getElement(1, 0) + v2.getElement(i, 1) * l.getElement(1, 1) + v2.getElement(i, 2) * l.getElement(1, 2)));
    }
    
    return b;
  }

  @Override
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = d.getNumCol() / 2;
    IMatrix v1 = this.getcartesianNodalv1(c);
    IMatrix v2 = this.getcartesianNodalv2(c, v1);
    IVector t = this.getthickness(c);

    IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
    IMatrix dG = new IMatrix(3, d.getNumCol());
    dG.mul(j1, d);

    IMatrix b = new IMatrix(9, (5 * nNos));

    int i = 0;
    int j = 0;
    while (i < b.getNumRow()) {
      for (int nCol = 0; nCol < nNos; nCol++) {
        b.setElement(i, 5 * nCol + j, dG.getElement(0, nCol)); // du/dx
        b.setElement(i + 1, 5 * nCol + j, dG.getElement(1, nCol)); // dv/dy
        b.setElement(i + 2, 5 * nCol + j, dG.getElement(2, nCol)); // dw/dz
      }
      i = i + 3;
      j++;
    }
    int p = 0;
    while (p < 3) {
      for (int nCol = 0; nCol < nNos; nCol++) {
        b.setElement(p, 5 * nCol + 3, -dG.getElement(0, nCol + nNos) * t.getElement(nCol) * v1.getElement(nCol, 0));
        b.setElement(p, 5 * nCol + 4, dG.getElement(0, nCol + nNos) * t.getElement(nCol) * v2.getElement(nCol, 0));
        b.setElement(p + 3, 5 * nCol + 3, -dG.getElement(1, nCol + nNos) * t.getElement(nCol) * v1.getElement(nCol, 1));
        b.setElement(p + 3, 5 * nCol + 4, dG.getElement(1, nCol + nNos) * t.getElement(nCol) * v2.getElement(nCol, 1));
        b.setElement(p + 6, 5 * nCol + 3, -dG.getElement(2, nCol + nNos) * t.getElement(nCol) * v1.getElement(nCol, 2));
        b.setElement(p + 6, 5 * nCol + 4, dG.getElement(2, nCol + nNos) * t.getElement(nCol) * v2.getElement(nCol, 2));
      }
      p++;
    }
    return b;
  }

  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(5, 5);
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

    d.setElement(3, 3, (5 * gxz / 6));
    d.setElement(4, 4, (5 * gyz / 6));
    return d;
  }

  public IMatrix getcartesianNodalv1(IMatrix cN) {
    IMatrix v1 = new IMatrix(cN.getNumRow() / 2, cN.getNumCol());
    IVector aux1 = new IVector(3);
    IVector aux2 = new IVector(3);
    IVector e = new IVector(3);

    int position = cN.getNumRow() / 2;
    int i = 0;
    while (position < cN.getNumRow()) {

      aux1.setElement(0, cN.getElement(position, 0));
      aux1.setElement(1, cN.getElement(position, 1));
      aux1.setElement(2, cN.getElement(position, 2));
      if (aux1.getElement(1) == 0) {
        e.setElement(1, 1.0);
        aux2 = e.cross(aux1);
        aux2.normalize();
      } else {
        e.setElement(0, 1.0);
        aux2 = e.cross(aux1);
        aux2.normalize();
      }
      v1.setElement(i, 0, aux2.getElement(0));
      v1.setElement(i, 1, aux2.getElement(1));
      v1.setElement(i, 2, aux2.getElement(2));

      position++;
      i++;
    }
    return v1;
  }

  public IMatrix getcartesianNodalv2(IMatrix cN, IMatrix v1) {
    IMatrix v2 = new IMatrix(v1.getNumRow(), v1.getNumCol());
    IVector aux1 = new IVector(3);
    IVector aux2 = new IVector(3);
    IVector aux3 = new IVector(3);
    int position = 0;
    int position2 = cN.getNumRow() / 2;
    while (position < v2.getNumRow()) {
      aux1.setElement(0, v1.getElement(position, 0));
      aux1.setElement(1, v1.getElement(position, 1));
      aux1.setElement(2, v1.getElement(position, 2));
      aux2.setElement(0, cN.getElement(position2, 0));
      aux2.setElement(1, cN.getElement(position2, 1));
      aux2.setElement(2, cN.getElement(position2, 2));
      aux3 = aux2.cross(aux1);
      aux3.normalize();
      v2.setElement(position, 0, aux3.getElement(0));
      v2.setElement(position, 1, aux3.getElement(1));
      v2.setElement(position, 2, aux3.getElement(2));

      position++;
      position2++;
    }
    return v2;
  }

  public IVector getthickness(IMatrix cN) {
    IVector aux1 = new IVector(3);
    IVector t = new IVector(cN.getNumRow() / 2);
    int position = cN.getNumRow() / 2;
    int i = 0;
    while (position < cN.getNumRow()) {
      aux1.setElement(0, cN.getElement(position, 0));
      aux1.setElement(1, cN.getElement(position, 1));
      aux1.setElement(2, cN.getElement(position, 2));

      t.setElement(i, aux1.norm());

      position++;
      i++;
    }
    return t;
  }
  
  @Override
  public IVector getGreenInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
    IVector displ = new IVector(u.getNumRow() * u.getNumCol());
    int k = 0;
    for (int i = 0; i < u.getNumRow(); i++) {
      for (int j = 0; j < u.getNumCol(); j++) {
        displ.setElement(k, u.getElement(i, j));
        k++;
      }
    }
   
    IMatrix t = this.getTransformationMatrix(d, c);
    IMatrix matrixB = t.mul2(this.getInternalVariablesOperator(d, d2, n, c));
    this.modifyInternalVariablesOperator(matrixB, null);
    IMatrix matrixB1 = t.mul2(this.getInternalVariablesOperator(d, d2, n, c, u));
    this.modifyInternalVariablesOperator(matrixB1, null);

    
    IVector linearIntVar = new IVector(matrixB.getNumRow());
    linearIntVar = matrixB.mul(displ);
    IVector nonLinearIntVar = new IVector(matrixB.getNumRow());
    nonLinearIntVar = matrixB1.mul(displ);
    nonLinearIntVar.scale(0.5);
    linearIntVar.add(nonLinearIntVar);

    return linearIntVar;

  }
  
  @Override
  public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {

    IMatrix mat = new IMatrix(9, 9);
    IMatrix matTilde = new IMatrix(3, 3);

    matTilde.setElement(0, 0, a.getElement(0));
    matTilde.setElement(0, 1, a.getElement(2));
    matTilde.setElement(0, 2, a.getElement(3));
    matTilde.setElement(1, 0, a.getElement(2));
    matTilde.setElement(1, 1, a.getElement(1));
    matTilde.setElement(1, 2, a.getElement(4));
    matTilde.setElement(2, 0, a.getElement(3));
    matTilde.setElement(2, 1, a.getElement(4));
    

    matTilde.copySubMatrix(0, 0, 3, 3, 0, 0, mat);
    matTilde.copySubMatrix(0, 0, 3, 3, 3, 3, mat);
    matTilde.copySubMatrix(0, 0, 3, 3, 6, 6, mat);

    return mat;
  }

}
