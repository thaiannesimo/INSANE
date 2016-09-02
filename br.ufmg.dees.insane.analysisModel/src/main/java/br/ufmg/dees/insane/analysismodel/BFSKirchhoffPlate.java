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
 * A class representing analysis model referring to the rectangular plate-bending element conforming
 * of four node developed by Bogner, Fox and Schmit, called BFS.
 * 
 * @author Samir Silva
 * @since 26/07/2006
 */
public class BFSKirchhoffPlate extends KirchhoffPlate implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a new BFSKirchhoffPlate.
   */
  public BFSKirchhoffPlate() {
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "BFSKirchhoffPlate";
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix transf = new IMatrix(16, 16);
    transf.setIdentity();
    return transf;
  }

  /** {@inheritDoc} */
  @Override
  public StringPointValues getDOFLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dz");
    spv.addPointValue("Rx");
    spv.addPointValue("Ry");
    spv.addPointValue("Wxy");
    return spv;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<StringPointValues> getDOFLabels(int n) {
    ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
    StringPointValues spv = this.getDOFLabels();
    for (int i = 0; i < n; i++) {
      al.add(i, spv);
    }
    return al;
  }

  /** {@inheritDoc} */
  @Override
  public int getDOFindex(String s, int nDOF) {
    if (s.trim().equals("Dz")) {
      return 0;
    } else if (s.trim().equals("Rx")) {
      return 1;
    } else if (s.trim().equals("Ry")) {
      return 2;
    } else if (s.trim().equals("Wxy")) {
      return 3;
    } else {
      return -1;
    }
  }

  /** {@inheritDoc} */
  @Override
  public boolean containsDOFlabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dz") || s.trim().equals("Rx") || s.trim().equals("Ry")
        || s.trim().equals("Wxy")) {
      b = true;
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDOF(int n) {
    return 4 * n;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getGeometricOperator(IVector n1) {
    IMatrix n = new IMatrix(3, 12);
    for (int i = 0; i < 4; i++) {
      n.setElement(0, (i * 3), n1.getElement(i * 4));
      n.setElement(1, ((i * 3) + 1), n1.getElement(i * 4));
      n.setElement(2, ((i * 3) + 1), n1.getElement(i * 4));
    }
    return n;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getStiffnessMatrix(IMatrix cN, double[] properties) {
    int numberOfDegreesOfFreedom = this.getDOFLabels(1).get(0).getSize() * cN.getNumRow();
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    double a1 = (Math.abs(cN.getElement(1, 0) - cN.getElement(0, 0))
        + Math.abs(cN.getElement(3, 0) - cN.getElement(2, 0))) / 2;
    double a2 = (Math.abs(cN.getElement(1, 1) - cN.getElement(0, 1))
        + Math.abs(cN.getElement(3, 1) - cN.getElement(2, 1))) / 2;
    double b1 = (Math.abs(cN.getElement(3, 1) - cN.getElement(0, 1))
        + Math.abs(cN.getElement(2, 1) - cN.getElement(1, 1))) / 2;
    double b2 = (Math.abs(cN.getElement(3, 0) - cN.getElement(0, 0))
        + Math.abs(cN.getElement(2, 0) - cN.getElement(1, 0))) / 2;

    double a = this.getCte(a1, a2);
    double b = this.getCte(b1, b2);

    double t = properties[0];
    double elast = properties[1];
    double v = properties[2];

    double d = elast * t * t * t / (12 * (1 - (v * v)));

    finalStiffnessMatrix.add(this.getK(a, b, v));
    finalStiffnessMatrix.setScale(d);
    return (finalStiffnessMatrix);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getMassMatrix(IMatrix cN, double[] properties) {
    double a1 = (Math.abs(cN.getElement(1, 0) - cN.getElement(0, 0))
        + Math.abs(cN.getElement(3, 0) - cN.getElement(2, 0))) / 4;
    double a2 = (Math.abs(cN.getElement(1, 1) - cN.getElement(0, 1))
        + Math.abs(cN.getElement(3, 1) - cN.getElement(2, 1))) / 4;
    double b1 = (Math.abs(cN.getElement(3, 1) - cN.getElement(0, 1))
        + Math.abs(cN.getElement(2, 1) - cN.getElement(1, 1))) / 4;
    double b2 = (Math.abs(cN.getElement(3, 0) - cN.getElement(0, 0))
        + Math.abs(cN.getElement(2, 0) - cN.getElement(1, 0))) / 4;

    double a = this.getCte(a1, a2);
    double b = this.getCte(b1, b2);

    double t = properties[0];
    double d = properties[3];

    double c = d * t * a * b / 11025.0;

    IMatrix m = new IMatrix(16, 16);

    m.setElement(0, 0, 6084);
    m.setElement(1, 0, 1716 * a);
    m.setElement(1, 1, 624 * a * a);
    m.setElement(2, 0, 1716 * b);
    m.setElement(2, 1, 484 * a * b);
    m.setElement(2, 2, 624 * b * b);
    m.setElement(3, 0, 484 * a * b);
    m.setElement(3, 1, 176 * a * a * b);
    m.setElement(3, 2, 176 * b * b * a);
    m.setElement(3, 3, 64 * a * a * b * b);
    m.setElement(4, 0, 2106);
    m.setElement(4, 1, 1014 * a);
    m.setElement(4, 2, 594 * b);
    m.setElement(4, 3, 286 * a * b);
    m.setElement(4, 4, 6084);
    m.setElement(5, 0, -1014 * a);
    m.setElement(5, 1, -468 * a * a);
    m.setElement(5, 2, -286 * a * b);
    m.setElement(5, 3, -132 * a * a * b);
    m.setElement(5, 4, -1716 * a);
    m.setElement(5, 5, 624 * a * a);
    m.setElement(6, 0, 594 * b);
    m.setElement(6, 1, 286 * a * b);
    m.setElement(6, 2, 216 * b * b);
    m.setElement(6, 3, 104 * b * b * a);
    m.setElement(6, 4, 1716 * b);
    m.setElement(6, 5, -484 * a * b);
    m.setElement(6, 6, 624 * b * b);
    m.setElement(7, 0, -286 * a * b);
    m.setElement(7, 1, -132 * a * a * b);
    m.setElement(7, 2, -104 * b * b * a);
    m.setElement(7, 3, -48 * a * a * b * b);
    m.setElement(7, 4, -484 * a * b);
    m.setElement(7, 5, 176 * a * a * b);
    m.setElement(7, 6, -176 * b * b * a);
    m.setElement(7, 7, 64 * a * a * b * b);
    m.setElement(8, 0, 729);
    m.setElement(8, 1, 351 * a);
    m.setElement(8, 2, 351 * b);
    m.setElement(8, 3, 169 * a * b);
    m.setElement(8, 4, 2106);
    m.setElement(8, 5, -594 * a);
    m.setElement(8, 6, 1014 * b);
    m.setElement(8, 7, -286 * a * b);
    m.setElement(8, 8, 6084);
    m.setElement(9, 0, -351 * a);
    m.setElement(9, 1, -162 * a * a);
    m.setElement(9, 2, -169 * a * b);
    m.setElement(9, 3, -78 * a * a * b);
    m.setElement(9, 4, -594 * a);
    m.setElement(9, 5, 216 * a * a);
    m.setElement(9, 6, -286 * a * b);
    m.setElement(9, 7, 104 * a * a * b);
    m.setElement(9, 8, -1716 * a);
    m.setElement(9, 9, 624 * a * a);
    m.setElement(10, 0, -351 * b);
    m.setElement(10, 1, -169 * a * b);
    m.setElement(10, 2, -162 * b * b);
    m.setElement(10, 3, -78 * b * b * a);
    m.setElement(10, 4, -1014 * b);
    m.setElement(10, 5, 286 * a * b);
    m.setElement(10, 6, -468 * b * b);
    m.setElement(10, 7, 132 * b * b * a);
    m.setElement(10, 8, -1716 * b);
    m.setElement(10, 9, 484 * a * b);
    m.setElement(10, 10, 624 * b * b);
    m.setElement(11, 0, 169 * a * b);
    m.setElement(11, 1, 78 * a * a * b);
    m.setElement(11, 2, 78 * b * b * a);
    m.setElement(11, 3, 36 * a * a * b * b);
    m.setElement(11, 4, 286 * a * b);
    m.setElement(11, 5, -104 * a * a * b);
    m.setElement(11, 6, 132 * b * b * a);
    m.setElement(11, 7, -48 * a * a * b * b);
    m.setElement(11, 8, 484 * a * b);
    m.setElement(11, 9, -176 * a * a * b);
    m.setElement(11, 10, -176 * b * b * a);
    m.setElement(11, 11, 64 * a * a * b * b);
    m.setElement(12, 0, 2106);
    m.setElement(12, 1, 594 * a);
    m.setElement(12, 2, 1014 * b);
    m.setElement(12, 3, 286 * a * b);
    m.setElement(12, 4, 729);
    m.setElement(12, 5, -351 * a);
    m.setElement(12, 6, 351 * b);
    m.setElement(12, 7, -169 * a * b);
    m.setElement(12, 8, 2106);
    m.setElement(12, 9, -1014 * a);
    m.setElement(12, 10, -594 * b);
    m.setElement(12, 11, 286 * a * b);
    m.setElement(12, 12, 6084);
    m.setElement(13, 0, 594 * a);
    m.setElement(13, 1, 216 * a * a);
    m.setElement(13, 2, 286 * a * b);
    m.setElement(13, 3, 104 * a * a * b);
    m.setElement(13, 4, 351 * a);
    m.setElement(13, 5, -162 * a * a);
    m.setElement(13, 6, 169 * a * b);
    m.setElement(13, 7, -78 * a * a * b);
    m.setElement(13, 8, 1014 * a);
    m.setElement(13, 9, -468 * a * a);
    m.setElement(13, 10, -286 * a * b);
    m.setElement(13, 11, 132 * a * a * b);
    m.setElement(13, 12, 1716 * a);
    m.setElement(13, 13, 624 * a * a);
    m.setElement(14, 0, -1014 * b);
    m.setElement(14, 1, -286 * a * b);
    m.setElement(14, 2, -486 * b * b);
    m.setElement(14, 3, -132 * b * b * a);
    m.setElement(14, 4, -351 * b);
    m.setElement(14, 5, 169 * a * b);
    m.setElement(14, 6, -162 * b * b);
    m.setElement(14, 7, 78 * b * b * a);
    m.setElement(14, 8, -594 * b);
    m.setElement(14, 9, 286 * a * b);
    m.setElement(14, 10, 216 * b * b);
    m.setElement(14, 11, -104 * b * b * a);
    m.setElement(14, 12, -1716 * b);
    m.setElement(14, 13, -484 * a * b);
    m.setElement(14, 14, 624 * b * b);
    m.setElement(15, 0, -286 * a * b);
    m.setElement(15, 1, -104 * a * a * b);
    m.setElement(15, 2, -132 * b * b * a);
    m.setElement(15, 3, -48 * a * a * b * b);
    m.setElement(15, 4, -169 * a * b);
    m.setElement(15, 5, 78 * a * a * b);
    m.setElement(15, 6, -78 * b * b * a);
    m.setElement(15, 7, 36 * a * a * b * b);
    m.setElement(15, 8, -286 * a * b);
    m.setElement(15, 9, 132 * a * a * b);
    m.setElement(15, 10, 104 * b * b * a);
    m.setElement(15, 11, -48 * a * a * b * b);
    m.setElement(15, 12, -484 * a * b);
    m.setElement(15, 13, -176 * a * a * b);
    m.setElement(15, 14, 176 * b * b * a);
    m.setElement(15, 15, -286 * a * b);

    for (int i = 0; i < 16; i++) {
      for (int j = 0; j < 16; j++) {
        m.setElement(i, j, (m.getElement(j, i)));
      }
    }

    m.setScale(c);
    return m;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDampingMatrix(IMatrix cN, double[] properties) {
    double a1 = (Math.abs(cN.getElement(1, 0) - cN.getElement(0, 0))
        + Math.abs(cN.getElement(3, 0) - cN.getElement(2, 0))) / 4;
    double a2 = (Math.abs(cN.getElement(1, 1) - cN.getElement(0, 1))
        + Math.abs(cN.getElement(3, 1) - cN.getElement(2, 1))) / 4;
    double b1 = (Math.abs(cN.getElement(3, 1) - cN.getElement(0, 1))
        + Math.abs(cN.getElement(2, 1) - cN.getElement(1, 1))) / 4;
    double b2 = (Math.abs(cN.getElement(3, 0) - cN.getElement(0, 0))
        + Math.abs(cN.getElement(2, 0) - cN.getElement(1, 0))) / 4;

    double a = this.getCte(a1, a2);
    double b = this.getCte(b1, b2);

    double t = properties[0];
    double d = properties[4];

    double c = d * t * a * b / 11025.0;

    IMatrix m = new IMatrix(16, 16);

    m.setElement(0, 0, 6084);
    m.setElement(1, 0, 1716 * a);
    m.setElement(1, 1, 624 * a * a);
    m.setElement(2, 0, 1716 * b);
    m.setElement(2, 1, 484 * a * b);
    m.setElement(2, 2, 624 * b * b);
    m.setElement(3, 0, 484 * a * b);
    m.setElement(3, 1, 176 * a * a * b);
    m.setElement(3, 2, 176 * b * b * a);
    m.setElement(3, 3, 64 * a * a * b * b);
    m.setElement(4, 0, 2106);
    m.setElement(4, 1, 1014 * a);
    m.setElement(4, 2, 594 * b);
    m.setElement(4, 3, 286 * a * b);
    m.setElement(4, 4, 6084);
    m.setElement(5, 0, -1014 * a);
    m.setElement(5, 1, -468 * a * a);
    m.setElement(5, 2, -286 * a * b);
    m.setElement(5, 3, -132 * a * a * b);
    m.setElement(5, 4, -1716 * a);
    m.setElement(5, 5, 624 * a * a);
    m.setElement(6, 0, 594 * b);
    m.setElement(6, 1, 286 * a * b);
    m.setElement(6, 2, 216 * b * b);
    m.setElement(6, 3, 104 * b * b * a);
    m.setElement(6, 4, 1716 * b);
    m.setElement(6, 5, -484 * a * b);
    m.setElement(6, 6, 624 * b * b);
    m.setElement(7, 0, -286 * a * b);
    m.setElement(7, 1, -132 * a * a * b);
    m.setElement(7, 2, -104 * b * b * a);
    m.setElement(7, 3, -48 * a * a * b * b);
    m.setElement(7, 4, -484 * a * b);
    m.setElement(7, 5, 176 * a * a * b);
    m.setElement(7, 6, -176 * b * b * a);
    m.setElement(7, 7, 64 * a * a * b * b);
    m.setElement(8, 0, 729);
    m.setElement(8, 1, 351 * a);
    m.setElement(8, 2, 351 * b);
    m.setElement(8, 3, 169 * a * b);
    m.setElement(8, 4, 2106);
    m.setElement(8, 5, -594 * a);
    m.setElement(8, 6, 1014 * b);
    m.setElement(8, 7, -286 * a * b);
    m.setElement(8, 8, 6084);
    m.setElement(9, 0, -351 * a);
    m.setElement(9, 1, -162 * a * a);
    m.setElement(9, 2, -169 * a * b);
    m.setElement(9, 3, -78 * a * a * b);
    m.setElement(9, 4, -594 * a);
    m.setElement(9, 5, 216 * a * a);
    m.setElement(9, 6, -286 * a * b);
    m.setElement(9, 7, 104 * a * a * b);
    m.setElement(9, 8, -1716 * a);
    m.setElement(9, 9, 624 * a * a);
    m.setElement(10, 0, -351 * b);
    m.setElement(10, 1, -169 * a * b);
    m.setElement(10, 2, -162 * b * b);
    m.setElement(10, 3, -78 * b * b * a);
    m.setElement(10, 4, -1014 * b);
    m.setElement(10, 5, 286 * a * b);
    m.setElement(10, 6, -468 * b * b);
    m.setElement(10, 7, 132 * b * b * a);
    m.setElement(10, 8, -1716 * b);
    m.setElement(10, 9, 484 * a * b);
    m.setElement(10, 10, 624 * b * b);
    m.setElement(11, 0, 169 * a * b);
    m.setElement(11, 1, 78 * a * a * b);
    m.setElement(11, 2, 78 * b * b * a);
    m.setElement(11, 3, 36 * a * a * b * b);
    m.setElement(11, 4, 286 * a * b);
    m.setElement(11, 5, -104 * a * a * b);
    m.setElement(11, 6, 132 * b * b * a);
    m.setElement(11, 7, -48 * a * a * b * b);
    m.setElement(11, 8, 484 * a * b);
    m.setElement(11, 9, -176 * a * a * b);
    m.setElement(11, 10, -176 * b * b * a);
    m.setElement(11, 11, 64 * a * a * b * b);
    m.setElement(12, 0, 2106);
    m.setElement(12, 1, 594 * a);
    m.setElement(12, 2, 1014 * b);
    m.setElement(12, 3, 286 * a * b);
    m.setElement(12, 4, 729);
    m.setElement(12, 5, -351 * a);
    m.setElement(12, 6, 351 * b);
    m.setElement(12, 7, -169 * a * b);
    m.setElement(12, 8, 2106);
    m.setElement(12, 9, -1014 * a);
    m.setElement(12, 10, -594 * b);
    m.setElement(12, 11, 286 * a * b);
    m.setElement(12, 12, 6084);
    m.setElement(13, 0, 594 * a);
    m.setElement(13, 1, 216 * a * a);
    m.setElement(13, 2, 286 * a * b);
    m.setElement(13, 3, 104 * a * a * b);
    m.setElement(13, 4, 351 * a);
    m.setElement(13, 5, -162 * a * a);
    m.setElement(13, 6, 169 * a * b);
    m.setElement(13, 7, -78 * a * a * b);
    m.setElement(13, 8, 1014 * a);
    m.setElement(13, 9, -468 * a * a);
    m.setElement(13, 10, -286 * a * b);
    m.setElement(13, 11, 132 * a * a * b);
    m.setElement(13, 12, 1716 * a);
    m.setElement(13, 13, 624 * a * a);
    m.setElement(14, 0, -1014 * b);
    m.setElement(14, 1, -286 * a * b);
    m.setElement(14, 2, -486 * b * b);
    m.setElement(14, 3, -132 * b * b * a);
    m.setElement(14, 4, -351 * b);
    m.setElement(14, 5, 169 * a * b);
    m.setElement(14, 6, -162 * b * b);
    m.setElement(14, 7, 78 * b * b * a);
    m.setElement(14, 8, -594 * b);
    m.setElement(14, 9, 286 * a * b);
    m.setElement(14, 10, 216 * b * b);
    m.setElement(14, 11, -104 * b * b * a);
    m.setElement(14, 12, -1716 * b);
    m.setElement(14, 13, -484 * a * b);
    m.setElement(14, 14, 624 * b * b);
    m.setElement(15, 0, -286 * a * b);
    m.setElement(15, 1, -104 * a * a * b);
    m.setElement(15, 2, -132 * b * b * a);
    m.setElement(15, 3, -48 * a * a * b * b);
    m.setElement(15, 4, -169 * a * b);
    m.setElement(15, 5, 78 * a * a * b);
    m.setElement(15, 6, -78 * b * b * a);
    m.setElement(15, 7, 36 * a * a * b * b);
    m.setElement(15, 8, -286 * a * b);
    m.setElement(15, 9, 132 * a * a * b);
    m.setElement(15, 10, 104 * b * b * a);
    m.setElement(15, 11, -48 * a * a * b * b);
    m.setElement(15, 12, -484 * a * b);
    m.setElement(15, 13, -176 * a * a * b);
    m.setElement(15, 14, 176 * b * b * a);
    m.setElement(15, 15, -286 * a * b);

    for (int i = 0; i < 16; i++) {
      for (int j = 0; j < 16; j++) {
        m.setElement(i, j, (m.getElement(j, i)));
      }
    }

    m.setScale(c);
    return m;
  }

  /**
   * Mounts the stiffness matrix K.
   * 
   * @param a half of the length of the side of the element in direction x.
   * @param b half of the length of the side of the element in direction y.
   * @param v Poisson's ratio.
   * @return k1 matrix.
   */
  private IMatrix getK(double a, double b, double v) {
    double k = (1 - v) / 2;

    double k11 = (12.0 / (175 * b * b * b * a * a * a)) * (42 * b * b * v * a * a
        + 65 * b * b * b * b + 65 * a * a * a * a + 84 * k * a * a * b * b);
    double k12 = (2.0 / (175 * b * b * b * a * a)) * (126 * b * b * v * a * a + 195 * b * b * b * b
        + 55 * a * a * a * a + 42 * k * a * a * b * b);
    double k13 = (2.0 / (175 * b * b * a * a * a)) * (126 * b * b * v * a * a + 55 * b * b * b * b
        + 195 * a * a * a * a + 42 * k * a * a * b * b);
    double k14 = (1.0 / (350 * b * b * a * a)) * (77 * b * b * v * a * a + 110 * b * b * b * b
        + 110 * a * a * a * a + 14 * k * a * a * b * b);
    double k15 = (6.0 / (175 * b * b * b * a * a * a)) * (-84 * b * b * v * a * a
        - 130 * b * b * b * b + 45 * a * a * a * a - 168 * k * a * a * b * b);
    double k16 = (-1.0 / (175 * b * b * b * a * a)) * (-42 * b * b * v * a * a - 390 * b * b * b * b
        + 65 * a * a * a * a - 84 * k * a * a * b * b);
    double k17 = (1.0 / (175 * b * b * a * a * a)) * (-252 * b * b * v * a * a - 110 * b * b * b * b
        + 135 * a * a * a * a - 84 * k * a * a * b * b);
    double k18 = (-1.0 / (350 * b * b * a * a)) * (-42 * b * b * v * a * a - 110 * b * b * b * b
        + 65 * a * a * a * a - 14 * k * a * a * b * b);
    double k19 = (-18.0 / (175 * b * b * b * a * a * a)) * (-28 * b * b * v * a * a
        + 15 * b * b * b * b + 15 * a * a * a * a - 56 * k * a * a * b * b);
    double k110 = (1.0 / (175 * b * b * b * a * a)) * (-42 * b * b * v * a * a + 135 * b * b * b * b
        + 65 * a * a * a * a - 84 * k * a * a * b * b);
    double k111 = (1.0 / (175 * b * b * a * a * a)) * (-42 * b * b * v * a * a + 65 * b * b * b * b
        + 135 * a * a * a * a - 84 * k * a * a * b * b);
    double k112 = (-1.0 / (350 * b * b * a * a)) * (-7 * b * b * v * a * a + 65 * b * b * b * b
        + 65 * a * a * a * a - 14 * k * a * a * b * b);
    double k113 = (-6.0 / (175 * b * b * b * a * a * a)) * (84 * b * b * v * a * a
        - 45 * b * b * b * b + 130 * a * a * a * a + 168 * k * a * a * b * b);
    double k114 = (-1.0 / (175 * b * b * b * a * a)) * (252 * b * b * v * a * a
        - 135 * b * b * b * b + 110 * a * a * a * a + 84 * k * a * a * b * b);
    double k115 = (1.0 / (175 * b * b * a * a * a)) * (42 * b * b * v * a * a - 65 * b * b * b * b
        + 390 * a * a * a * a + 84 * k * a * a * b * b);
    double k116 = (1.0 / (350 * b * b * a * a)) * (42 * b * b * v * a * a - 65 * b * b * b * b
        + 110 * a * a * a * a + 14 * k * a * a * b * b);

    double k22 = (4.0 / (175 * b * b * b * a)) * (14 * b * b * v * a * a + 65 * b * b * b * b
        + 5 * a * a * a * a + 28 * k * a * a * b * b);
    double k23 = (1.0 / (350 * b * b * a * a)) * (427 * b * b * v * a * a + 110 * b * b * b * b
        + 110 * a * a * a * a + 14 * k * a * a * b * b);
    double k24 = (2.0 / (525 * b * b * a)) * (42 * b * b * v * a * a + 55 * b * b * b * b
        + 15 * a * a * a * a + 14 * k * a * a * b * b);
    double k25 = (1.0 / (175 * b * b * b * a * a)) * (-42 * b * b * v * a * a - 390 * b * b * b * b
        + 65 * a * a * a * a - 84 * k * a * a * b * b);
    double k26 = (-1.0 / (175 * b * b * b * a)) * (14 * b * b * v * a * a - 130 * b * b * b * b
        + 15 * a * a * a * a + 28 * k * a * a * b * b);
    double k27 = (1.0 / (350 * b * b * a * a)) * (-42 * b * b * v * a * a - 110 * b * b * b * b
        + 65 * a * a * a * a - 14 * k * a * a * b * b);
    double k28 = (-1.0 / (1050 * b * b * a)) * (42 * b * b * v * a * a - 110 * b * b * b * b
        + 45 * a * a * a * a + 14 * k * a * a * b * b);
    double k29 = (-1.0 / (175 * b * b * b * a * a)) * (-42 * b * b * v * a * a + 135 * b * b * b * b
        + 65 * a * a * a * a - 84 * k * a * a * b * b);
    double k210 = (1.0 / (175 * b * b * b * a)) * (14 * b * b * v * a * a + 45 * b * b * b * b
        + 15 * a * a * a * a + 28 * k * a * a * b * b);
    double k211 = (1.0 / (350 * b * b * a * a)) * (-7 * b * b * v * a * a + 65 * b * b * b * b
        + 65 * a * a * a * a - 14 * k * a * a * b * b);
    double k212 = (-1.0 / (1050 * b * b * a)) * (7 * b * b * v * a * a + 65 * b * b * b * b
        + 45 * a * a * a * a + 14 * k * a * a * b * b);
    double k213 = (-1.0 / (175 * b * b * b * a * a)) * (252 * b * b * v * a * a
        - 135 * b * b * b * b + 110 * a * a * a * a + 84 * k * a * a * b * b);
    double k214 = (-2.0 / (175 * b * b * b * a)) * (28 * b * b * v * a * a - 45 * b * b * b * b
        + 10 * a * a * a * a + 56 * k * a * a * b * b);
    double k215 = (1.0 / (350 * b * b * a * a)) * (42 * b * b * v * a * a - 65 * b * b * b * b
        + 110 * a * a * a * a + 14 * k * a * a * b * b);
    double k216 = (1.0 / (525 * b * b * a)) * (14 * b * b * v * a * a - 65 * b * b * b * b
        + 30 * a * a * a * a + 28 * k * a * a * b * b);

    double k33 = (4.0 / (175 * b * a * a * a)) * (14 * b * b * v * a * a + 5 * b * b * b * b
        + 65 * a * a * a * a + 28 * k * a * a * b * b);
    double k34 = (2.0 / (525 * b * a * a)) * (42 * b * b * v * a * a + 15 * b * b * b * b
        + 55 * a * a * a * a + 14 * k * a * a * b * b);
    double k35 = (1.0 / (175 * b * b * a * a * a)) * (-252 * b * b * v * a * a - 110 * b * b * b * b
        + 135 * a * a * a * a - 84 * k * a * a * b * b);
    double k36 = (-1.0 / (350 * b * b * a * a)) * (-42 * b * b * v * a * a - 110 * b * b * b * b
        + 65 * a * a * a * a - 14 * k * a * a * b * b);
    double k37 = (2.0 / (175 * b * a * a * a)) * (-28 * b * b * v * a * a - 10 * b * b * b * b
        + 45 * a * a * a * a - 56 * k * a * a * b * b);
    double k38 = (-1.0 / (525 * b * a * a)) * (-14 * b * b * v * a * a - 30 * b * b * b * b
        + 65 * a * a * a * a - 28 * k * a * a * b * b);
    double k39 = (-1.0 / (175 * b * b * a * a * a)) * (-42 * b * b * v * a * a + 65 * b * b * b * b
        + 135 * a * a * a * a - 84 * k * a * a * b * b);
    double k310 = (1.0 / (350 * b * b * a * a)) * (-7 * b * b * v * a * a + 65 * b * b * b * b
        + 65 * a * a * a * a - 14 * k * a * a * b * b);
    double k311 = (1.0 / (175 * b * a * a * a)) * (14 * b * b * v * a * a + 15 * b * b * b * b
        + 45 * a * a * a * a + 28 * k * a * a * b * b);
    double k312 = (-1.0 / (1050 * b * a * a)) * (7 * b * b * v * a * a + 45 * b * b * b * b
        + 65 * a * a * a * a + 14 * k * a * a * b * b);
    double k313 = (-1.0 / (175 * b * b * a * a * a)) * (42 * b * b * v * a * a - 65 * b * b * b * b
        + 390 * a * a * a * a + 84 * k * a * a * b * b);
    double k314 = (-1.0 / (350 * b * b * a * a)) * (42 * b * b * v * a * a - 65 * b * b * b * b
        + 110 * a * a * a * a + 14 * k * a * a * b * b);
    double k315 = (1.0 / (175 * b * a * a * a)) * (-14 * b * b * v * a * a - 15 * b * b * b * b
        + 130 * a * a * a * a - 28 * k * a * a * b * b);
    double k316 = (1.0 / (1050 * b * a * a)) * (-42 * b * b * v * a * a - 45 * b * b * b * b
        + 110 * a * a * a * a - 14 * k * a * a * b * b);

    double k44 = (4.0 / (1575 * b * a)) * (14 * b * b * v * a * a + 15 * b * b * b * b
        + 15 * a * a * a * a + 28 * k * a * a * b * b);
    double k45 = (1.0 / (350 * b * b * a * a)) * (-42 * b * b * v * a * a - 110 * b * b * b * b
        + 65 * a * a * a * a - 14 * k * a * a * b * b);
    double k46 = (-1.0 / (1050 * b * b * a)) * (42 * b * b * v * a * a - 110 * b * b * b * b
        + 45 * a * a * a * a + 14 * k * a * a * b * b);
    double k47 = (1.0 / (525 * b * a * a)) * (-14 * b * b * v * a * a - 30 * b * b * b * b
        + 65 * a * a * a * a - 28 * k * a * a * b * b);
    double k48 = (-1.0 / (1575 * b * a)) * (14 * b * b * v * a * a - 30 * b * b * b * b
        + 45 * a * a * a * a + 28 * k * a * a * b * b);
    double k49 = (-1.0 / (350 * b * b * a * a)) * (-7 * b * b * v * a * a + 65 * b * b * b * b
        + 65 * a * a * a * a - 14 * k * a * a * b * b);
    double k410 = (1.0 / (1050 * b * b * a)) * (7 * b * b * v * a * a + 65 * b * b * b * b
        + 45 * a * a * a * a + 14 * k * a * a * b * b);
    double k411 = (1.0 / (1050 * b * a * a)) * (7 * b * b * v * a * a + 45 * b * b * b * b
        + 65 * a * a * a * a + 14 * k * a * a * b * b);
    double k412 = (-1.0 / (3150 * b * a)) * (-7 * b * b * v * a * a + 45 * b * b * b * b
        + 45 * a * a * a * a - 14 * k * a * a * b * b);
    double k413 = (-1.0 / (350 * b * b * a * a)) * (42 * b * b * v * a * a - 65 * b * b * b * b
        + 110 * a * a * a * a + 14 * k * a * a * b * b);
    double k414 = (-1.0 / (525 * b * b * a)) * (14 * b * b * v * a * a - 65 * b * b * b * b
        + 30 * a * a * a * a + 28 * k * a * a * b * b);
    double k415 = (1.0 / (1050 * b * a * a)) * (-42 * b * b * v * a * a - 45 * b * b * b * b
        + 110 * a * a * a * a - 14 * k * a * a * b * b);
    double k416 = (1.0 / (1575 * b * a)) * (-14 * b * b * v * a * a - 45 * b * b * b * b
        + 30 * a * a * a * a - 28 * k * a * a * b * b);

    double k55 = (12.0 / (175 * b * b * b * a * a * a)) * (42 * b * b * v * a * a
        + 65 * b * b * b * b + 65 * a * a * a * a + 84 * k * a * a * b * b);
    double k56 = (-2.0 / (175 * b * b * b * a * a)) * (126 * b * b * v * a * a + 195 * b * b * b * b
        + 55 * a * a * a * a + 42 * k * a * a * b * b);
    double k57 = (2.0 / (175 * b * b * a * a * a)) * (126 * b * b * v * a * a + 55 * b * b * b * b
        + 195 * a * a * a * a + 42 * k * a * a * b * b);
    double k58 = (-1.0 / (350 * b * b * a * a)) * (77 * b * b * v * a * a + 110 * b * b * b * b
        + 110 * a * a * a * a + 14 * k * a * a * b * b);
    double k59 = (-6.0 / (175 * b * b * b * a * a * a)) * (84 * b * b * v * a * a
        - 45 * b * b * b * b + 130 * a * a * a * a + 168 * k * a * a * b * b);
    double k510 = (1.0 / (175 * b * b * b * a * a)) * (252 * b * b * v * a * a - 135 * b * b * b * b
        + 110 * a * a * a * a + 84 * k * a * a * b * b);
    double k511 = (1.0 / (175 * b * b * a * a * a)) * (42 * b * b * v * a * a - 65 * b * b * b * b
        + 390 * a * a * a * a + 84 * k * a * a * b * b);
    double k512 = (-1.0 / (350 * b * b * a * a)) * (42 * b * b * v * a * a - 65 * b * b * b * b
        + 110 * a * a * a * a + 14 * k * a * a * b * b);
    double k513 = (-18.0 / (175 * b * b * b * a * a * a)) * (-28 * b * b * v * a * a
        + 15 * b * b * b * b + 15 * a * a * a * a - 56 * k * a * a * b * b);
    double k514 = (-1.0 / (175 * b * b * b * a * a)) * (-42 * b * b * v * a * a
        + 135 * b * b * b * b + 65 * a * a * a * a - 84 * k * a * a * b * b);
    double k515 = (1.0 / (175 * b * b * a * a * a)) * (-42 * b * b * v * a * a + 65 * b * b * b * b
        + 135 * a * a * a * a - 84 * k * a * a * b * b);
    double k516 = (1.0 / (350 * b * b * a * a)) * (-7 * b * b * v * a * a + 65 * b * b * b * b
        + 65 * a * a * a * a - 14 * k * a * a * b * b);

    double k66 = (4.0 / (175 * b * b * b * a)) * (14 * b * b * v * a * a + 65 * b * b * b * b
        + 5 * a * a * a * a + 28 * k * a * a * b * b);
    double k67 = (-1.0 / (350 * b * b * a * a)) * (427 * b * b * v * a * a + 110 * b * b * b * b
        + 110 * a * a * a * a + 14 * k * a * a * b * b);
    double k68 = (2.0 / (525 * b * b * a)) * (42 * b * b * v * a * a + 55 * b * b * b * b
        + 15 * a * a * a * a + 14 * k * a * a * b * b);
    double k69 = (1.0 / (175 * b * b * b * a * a)) * (252 * b * b * v * a * a - 135 * b * b * b * b
        + 110 * a * a * a * a + 84 * k * a * a * b * b);
    double k610 = (-2.0 / (175 * b * b * b * a)) * (28 * b * b * v * a * a - 45 * b * b * b * b
        + 10 * a * a * a * a + 56 * k * a * a * b * b);
    double k611 = (-1.0 / (350 * b * b * a * a)) * (42 * b * b * v * a * a - 65 * b * b * b * b
        + 110 * a * a * a * a + 14 * k * a * a * b * b);
    double k612 = (1.0 / (525 * b * b * a)) * (14 * b * b * v * a * a - 65 * b * b * b * b
        + 30 * a * a * a * a + 28 * k * a * a * b * b);
    double k613 = (1.0 / (175 * b * b * b * a * a)) * (-42 * b * b * v * a * a + 135 * b * b * b * b
        + 65 * a * a * a * a - 84 * k * a * a * b * b);
    double k614 = (1.0 / (175 * b * b * b * a)) * (14 * b * b * v * a * a + 45 * b * b * b * b
        + 15 * a * a * a * a + 28 * k * a * a * b * b);
    double k615 = (-1.0 / (350 * b * b * a * a)) * (-7 * b * b * v * a * a + 65 * b * b * b * b
        + 65 * a * a * a * a - 14 * k * a * a * b * b);
    double k616 = (-1.0 / (1050 * b * b * a)) * (7 * b * b * v * a * a + 65 * b * b * b * b
        + 45 * a * a * a * a + 14 * k * a * a * b * b);

    double k77 = (4.0 / (175 * b * a * a * a)) * (14 * b * b * v * a * a + 5 * b * b * b * b
        + 65 * a * a * a * a + 28 * k * a * a * b * b);
    double k78 = (-2.0 / (525 * b * a * a)) * (42 * b * b * v * a * a + 15 * b * b * b * b
        + 55 * a * a * a * a + 14 * k * a * a * b * b);
    double k79 = (-1.0 / (175 * b * b * a * a * a)) * (42 * b * b * v * a * a - 65 * b * b * b * b
        + 390 * a * a * a * a + 84 * k * a * a * b * b);
    double k710 = (1.0 / (350 * b * b * a * a)) * (42 * b * b * v * a * a - 65 * b * b * b * b
        + 110 * a * a * a * a + 14 * k * a * a * b * b);
    double k711 = (1.0 / (175 * b * a * a * a)) * (-14 * b * b * v * a * a - 15 * b * b * b * b
        + 130 * a * a * a * a - 28 * k * a * a * b * b);
    double k712 = (-1.0 / (1050 * b * a * a)) * (-42 * b * b * v * a * a - 45 * b * b * b * b
        + 110 * a * a * a * a - 14 * k * a * a * b * b);
    double k713 = (-1.0 / (175 * b * b * a * a * a)) * (-42 * b * b * v * a * a + 65 * b * b * b * b
        + 135 * a * a * a * a - 84 * k * a * a * b * b);
    double k714 = (-1.0 / (350 * b * b * a * a)) * (-7 * b * b * v * a * a + 65 * b * b * b * b
        + 65 * a * a * a * a - 14 * k * a * a * b * b);
    double k715 = (1.0 / (175 * b * a * a * a)) * (14 * b * b * v * a * a + 15 * b * b * b * b
        + 45 * a * a * a * a + 28 * k * a * a * b * b);
    double k716 = (1.0 / (1050 * b * a * a)) * (7 * b * b * v * a * a + 45 * b * b * b * b
        + 65 * a * a * a * a + 14 * k * a * a * b * b);

    double k88 = (4.0 / (1575 * b * a)) * (14 * b * b * v * a * a + 15 * b * b * b * b
        + 15 * a * a * a * a + 28 * k * a * a * b * b);
    double k89 = (1.0 / (350 * b * b * a * a)) * (42 * b * b * v * a * a - 65 * b * b * b * b
        + 110 * a * a * a * a + 14 * k * a * a * b * b);
    double k810 = (-1.0 / (525 * b * b * a)) * (14 * b * b * v * a * a - 65 * b * b * b * b
        + 30 * a * a * a * a + 28 * k * a * a * b * b);
    double k811 = (-1.0 / (1050 * b * a * a)) * (-42 * b * b * v * a * a - 45 * b * b * b * b
        + 110 * a * a * a * a - 14 * k * a * a * b * b);
    double k812 = (1.0 / (1575 * b * a)) * (-14 * b * b * v * a * a - 45 * b * b * b * b
        + 30 * a * a * a * a - 28 * k * a * a * b * b);
    double k813 = (1.0 / (350 * b * b * a * a)) * (-7 * b * b * v * a * a + 65 * b * b * b * b
        + 65 * a * a * a * a - 14 * k * a * a * b * b);
    double k814 = (1.0 / (1050 * b * b * a)) * (7 * b * b * v * a * a + 65 * b * b * b * b
        + 45 * a * a * a * a + 14 * k * a * a * b * b);
    double k815 = (-1.0 / (1050 * b * a * a)) * (7 * b * b * v * a * a + 45 * b * b * b * b
        + 65 * a * a * a * a + 14 * k * a * a * b * b);
    double k816 = (-1.0 / (3150 * b * a)) * (-7 * b * b * v * a * a + 45 * b * b * b * b
        + 45 * a * a * a * a - 14 * k * a * a * b * b);

    double k99 = (12.0 / (175 * b * b * b * a * a * a)) * (42 * b * b * v * a * a
        + 65 * b * b * b * b + 65 * a * a * a * a + 84 * k * a * a * b * b);
    double k910 = (-2.0 / (175 * b * b * b * a * a)) * (126 * b * b * v * a * a
        + 195 * b * b * b * b + 55 * a * a * a * a + 42 * k * a * a * b * b);
    double k911 = (-2.0 / (175 * b * b * a * a * a)) * (126 * b * b * v * a * a + 55 * b * b * b * b
        + 195 * a * a * a * a + 42 * k * a * a * b * b);
    double k912 = (1.0 / (350 * b * b * a * a)) * (77 * b * b * v * a * a + 110 * b * b * b * b
        + 110 * a * a * a * a + 14 * k * a * a * b * b);
    double k913 = (6.0 / (175 * b * b * b * a * a * a)) * (-84 * b * b * v * a * a
        - 130 * b * b * b * b + 45 * a * a * a * a - 168 * k * a * a * b * b);
    double k914 = (1.0 / (175 * b * b * b * a * a)) * (-42 * b * b * v * a * a - 390 * b * b * b * b
        + 65 * a * a * a * a - 84 * k * a * a * b * b);
    double k915 = (-1.0 / (175 * b * b * a * a * a)) * (-252 * b * b * v * a * a
        - 110 * b * b * b * b + 135 * a * a * a * a - 84 * k * a * a * b * b);
    double k916 = (-1.0 / (350 * b * b * a * a)) * (-42 * b * b * v * a * a - 110 * b * b * b * b
        + 65 * a * a * a * a - 14 * k * a * a * b * b);

    double k1010 = (4.0 / (175 * b * b * b * a)) * (14 * b * b * v * a * a + 65 * b * b * b * b
        + 5 * a * a * a * a + 28 * k * a * a * b * b);
    double k1011 = (1.0 / (350 * b * b * a * a)) * (427 * b * b * v * a * a + 110 * b * b * b * b
        + 110 * a * a * a * a + 14 * k * a * a * b * b);
    double k1012 = (-2.0 / (525 * b * b * a)) * (42 * b * b * v * a * a + 55 * b * b * b * b
        + 15 * a * a * a * a + 14 * k * a * a * b * b);
    double k1013 = (-1.0 / (175 * b * b * b * a * a)) * (-42 * b * b * v * a * a
        - 390 * b * b * b * b + 65 * a * a * a * a - 84 * k * a * a * b * b);
    double k1014 = (-1.0 / (175 * b * b * b * a)) * (14 * b * b * v * a * a - 130 * b * b * b * b
        + 15 * a * a * a * a + 28 * k * a * a * b * b);
    double k1015 = (1.0 / (350 * b * b * a * a)) * (-42 * b * b * v * a * a - 110 * b * b * b * b
        + 65 * a * a * a * a - 14 * k * a * a * b * b);
    double k1016 = (1.0 / (1050 * b * b * a)) * (42 * b * b * v * a * a - 110 * b * b * b * b
        + 45 * a * a * a * a + 14 * k * a * a * b * b);

    double k1111 = (4.0 / (175 * b * a * a * a)) * (14 * b * b * v * a * a + 5 * b * b * b * b
        + 65 * a * a * a * a + 28 * k * a * a * b * b);
    double k1112 = (-2.0 / (525 * b * a * a)) * (42 * b * b * v * a * a + 15 * b * b * b * b
        + 55 * a * a * a * a + 14 * k * a * a * b * b);
    double k1113 = (-1.0 / (175 * b * b * a * a * a)) * (-252 * b * b * v * a * a
        - 110 * b * b * b * b + 135 * a * a * a * a - 84 * k * a * a * b * b);
    double k1114 = (-1.0 / (350 * b * b * a * a)) * (-42 * b * b * v * a * a - 110 * b * b * b * b
        + 65 * a * a * a * a - 14 * k * a * a * b * b);
    double k1115 = (2.0 / (175 * b * a * a * a)) * (-28 * b * b * v * a * a - 10 * b * b * b * b
        + 45 * a * a * a * a - 56 * k * a * a * b * b);
    double k1116 = (1.0 / (525 * b * a * a)) * (-14 * b * b * v * a * a - 30 * b * b * b * b
        + 65 * a * a * a * a - 28 * k * a * a * b * b);

    double k1212 = (4.0 / (1575 * b * a)) * (14 * b * b * v * a * a + 15 * b * b * b * b
        + 15 * a * a * a * a + 28 * k * a * a * b * b);
    double k1213 = (1.0 / (350 * b * b * a * a)) * (-42 * b * b * v * a * a - 110 * b * b * b * b
        + 65 * a * a * a * a - 14 * k * a * a * b * b);
    double k1214 = (1.0 / (1050 * b * b * a)) * (42 * b * b * v * a * a - 110 * b * b * b * b
        + 45 * a * a * a * a + 14 * k * a * a * b * b);
    double k1215 = (-1.0 / (525 * b * a * a)) * (-14 * b * b * v * a * a - 30 * b * b * b * b
        + 65 * a * a * a * a - 28 * k * a * a * b * b);
    double k1216 = (-1.0 / (1575 * b * a)) * (14 * b * b * v * a * a - 30 * b * b * b * b
        + 45 * a * a * a * a + 28 * k * a * a * b * b);

    double k1313 = (12.0 / (175 * b * b * b * a * a * a)) * (42 * b * b * v * a * a
        + 65 * b * b * b * b + 65 * a * a * a * a + 84 * k * a * a * b * b);
    double k1314 = (2.0 / (175 * b * b * b * a * a)) * (126 * b * b * v * a * a
        + 195 * b * b * b * b + 55 * a * a * a * a + 42 * k * a * a * b * b);
    double k1315 = (-2.0 / (175 * b * b * a * a * a)) * (126 * b * b * v * a * a
        + 55 * b * b * b * b + 195 * a * a * a * a + 42 * k * a * a * b * b);
    double k1316 = (-1.0 / (350 * b * b * a * a)) * (77 * b * b * v * a * a + 110 * b * b * b * b
        + 110 * a * a * a * a + 14 * k * a * a * b * b);

    double k1414 = (4.0 / (175 * b * b * b * a)) * (14 * b * b * v * a * a + 65 * b * b * b * b
        + 5 * a * a * a * a + 28 * k * a * a * b * b);
    double k1415 = (-1.0 / (350 * b * b * a * a)) * (427 * b * b * v * a * a + 110 * b * b * b * b
        + 110 * a * a * a * a + 14 * k * a * a * b * b);
    double k1416 = (-2.0 / (525 * b * b * a)) * (42 * b * b * v * a * a + 55 * b * b * b * b
        + 15 * a * a * a * a + 14 * k * a * a * b * b);

    double k1515 = (4.0 / (175 * b * a * a * a)) * (14 * b * b * v * a * a + 5 * b * b * b * b
        + 65 * a * a * a * a + 28 * k * a * a * b * b);
    double k1516 = (2.0 / (525 * b * a * a)) * (42 * b * b * v * a * a + 15 * b * b * b * b
        + 55 * a * a * a * a + 14 * k * a * a * b * b);

    double k1616 = (4.0 / (1575 * b * a)) * (14 * b * b * v * a * a + 15 * b * b * b * b
        + 15 * a * a * a * a + 28 * k * a * a * b * b);

    IMatrix k1 = new IMatrix(16, 16);

    k1.setElement(0, 0, k11);
    k1.setElement(0, 1, k12);
    k1.setElement(0, 2, k13);
    k1.setElement(0, 3, k14);
    k1.setElement(0, 4, k15);
    k1.setElement(0, 5, k16);
    k1.setElement(0, 6, k17);
    k1.setElement(0, 7, k18);
    k1.setElement(0, 8, k19);
    k1.setElement(0, 9, k110);
    k1.setElement(0, 10, k111);
    k1.setElement(0, 11, k112);
    k1.setElement(0, 12, k113);
    k1.setElement(0, 13, k114);
    k1.setElement(0, 14, k115);
    k1.setElement(0, 15, k116);

    k1.setElement(1, 0, k12);
    k1.setElement(1, 1, k22);
    k1.setElement(1, 2, k23);
    k1.setElement(1, 3, k24);
    k1.setElement(1, 4, k25);
    k1.setElement(1, 5, k26);
    k1.setElement(1, 6, k27);
    k1.setElement(1, 7, k28);
    k1.setElement(1, 8, k29);
    k1.setElement(1, 9, k210);
    k1.setElement(1, 10, k211);
    k1.setElement(1, 11, k212);
    k1.setElement(1, 12, k213);
    k1.setElement(1, 13, k214);
    k1.setElement(1, 14, k215);
    k1.setElement(1, 15, k216);

    k1.setElement(2, 0, k13);
    k1.setElement(2, 1, k23);
    k1.setElement(2, 2, k33);
    k1.setElement(2, 3, k34);
    k1.setElement(2, 4, k35);
    k1.setElement(2, 5, k36);
    k1.setElement(2, 6, k37);
    k1.setElement(2, 7, k38);
    k1.setElement(2, 8, k39);
    k1.setElement(2, 9, k310);
    k1.setElement(2, 10, k311);
    k1.setElement(2, 11, k312);
    k1.setElement(2, 12, k313);
    k1.setElement(2, 13, k314);
    k1.setElement(2, 14, k315);
    k1.setElement(2, 15, k316);

    k1.setElement(3, 0, k14);
    k1.setElement(3, 1, k24);
    k1.setElement(3, 2, k34);
    k1.setElement(3, 3, k44);
    k1.setElement(3, 4, k45);
    k1.setElement(3, 5, k46);
    k1.setElement(3, 6, k47);
    k1.setElement(3, 7, k48);
    k1.setElement(3, 8, k49);
    k1.setElement(3, 9, k410);
    k1.setElement(3, 10, k411);
    k1.setElement(3, 11, k412);
    k1.setElement(3, 12, k413);
    k1.setElement(3, 13, k414);
    k1.setElement(3, 14, k415);
    k1.setElement(3, 15, k416);

    k1.setElement(4, 0, k15);
    k1.setElement(4, 1, k25);
    k1.setElement(4, 2, k35);
    k1.setElement(4, 3, k45);
    k1.setElement(4, 4, k55);
    k1.setElement(4, 5, k56);
    k1.setElement(4, 6, k57);
    k1.setElement(4, 7, k58);
    k1.setElement(4, 8, k59);
    k1.setElement(4, 9, k510);
    k1.setElement(4, 10, k511);
    k1.setElement(4, 11, k512);
    k1.setElement(4, 12, k513);
    k1.setElement(4, 13, k514);
    k1.setElement(4, 14, k515);
    k1.setElement(4, 15, k516);

    k1.setElement(5, 0, k16);
    k1.setElement(5, 1, k26);
    k1.setElement(5, 2, k36);
    k1.setElement(5, 3, k46);
    k1.setElement(5, 4, k56);
    k1.setElement(5, 5, k66);
    k1.setElement(5, 6, k67);
    k1.setElement(5, 7, k68);
    k1.setElement(5, 8, k69);
    k1.setElement(5, 9, k610);
    k1.setElement(5, 10, k611);
    k1.setElement(5, 11, k612);
    k1.setElement(5, 12, k613);
    k1.setElement(5, 13, k614);
    k1.setElement(5, 14, k615);
    k1.setElement(5, 15, k616);

    k1.setElement(6, 0, k17);
    k1.setElement(6, 1, k27);
    k1.setElement(6, 2, k37);
    k1.setElement(6, 3, k47);
    k1.setElement(6, 4, k57);
    k1.setElement(6, 5, k67);
    k1.setElement(6, 6, k77);
    k1.setElement(6, 7, k78);
    k1.setElement(6, 8, k79);
    k1.setElement(6, 9, k710);
    k1.setElement(6, 10, k711);
    k1.setElement(6, 11, k712);
    k1.setElement(6, 12, k713);
    k1.setElement(6, 13, k714);
    k1.setElement(6, 14, k715);
    k1.setElement(6, 15, k716);

    k1.setElement(7, 0, k18);
    k1.setElement(7, 1, k28);
    k1.setElement(7, 2, k38);
    k1.setElement(7, 3, k48);
    k1.setElement(7, 4, k58);
    k1.setElement(7, 5, k68);
    k1.setElement(7, 6, k78);
    k1.setElement(7, 7, k88);
    k1.setElement(7, 8, k89);
    k1.setElement(7, 9, k810);
    k1.setElement(7, 10, k811);
    k1.setElement(7, 11, k812);
    k1.setElement(7, 12, k813);
    k1.setElement(7, 13, k814);
    k1.setElement(7, 14, k815);
    k1.setElement(7, 15, k816);

    k1.setElement(8, 0, k19);
    k1.setElement(8, 1, k29);
    k1.setElement(8, 2, k39);
    k1.setElement(8, 3, k49);
    k1.setElement(8, 4, k59);
    k1.setElement(8, 5, k69);
    k1.setElement(8, 6, k79);
    k1.setElement(8, 7, k89);
    k1.setElement(8, 8, k99);
    k1.setElement(8, 9, k910);
    k1.setElement(8, 10, k911);
    k1.setElement(8, 11, k912);
    k1.setElement(8, 12, k913);
    k1.setElement(8, 13, k914);
    k1.setElement(8, 14, k915);
    k1.setElement(8, 15, k916);

    k1.setElement(9, 0, k110);
    k1.setElement(9, 1, k210);
    k1.setElement(9, 2, k310);
    k1.setElement(9, 3, k410);
    k1.setElement(9, 4, k510);
    k1.setElement(9, 5, k610);
    k1.setElement(9, 6, k710);
    k1.setElement(9, 7, k810);
    k1.setElement(9, 8, k910);
    k1.setElement(9, 9, k1010);
    k1.setElement(9, 10, k1011);
    k1.setElement(9, 11, k1012);
    k1.setElement(9, 12, k1013);
    k1.setElement(9, 13, k1014);
    k1.setElement(9, 14, k1015);
    k1.setElement(9, 15, k1016);

    k1.setElement(10, 0, k111);
    k1.setElement(10, 1, k211);
    k1.setElement(10, 2, k311);
    k1.setElement(10, 3, k411);
    k1.setElement(10, 4, k511);
    k1.setElement(10, 5, k611);
    k1.setElement(10, 6, k711);
    k1.setElement(10, 7, k811);
    k1.setElement(10, 8, k911);
    k1.setElement(10, 9, k1011);
    k1.setElement(10, 10, k1111);
    k1.setElement(10, 11, k1112);
    k1.setElement(10, 12, k1113);
    k1.setElement(10, 13, k1114);
    k1.setElement(10, 14, k1115);
    k1.setElement(10, 15, k1116);

    k1.setElement(11, 0, k112);
    k1.setElement(11, 1, k212);
    k1.setElement(11, 2, k312);
    k1.setElement(11, 3, k412);
    k1.setElement(11, 4, k512);
    k1.setElement(11, 5, k612);
    k1.setElement(11, 6, k712);
    k1.setElement(11, 7, k812);
    k1.setElement(11, 8, k912);
    k1.setElement(11, 9, k1012);
    k1.setElement(11, 10, k1112);
    k1.setElement(11, 11, k1212);
    k1.setElement(11, 12, k1213);
    k1.setElement(11, 13, k1214);
    k1.setElement(11, 14, k1215);
    k1.setElement(11, 15, k1216);

    k1.setElement(12, 0, k113);
    k1.setElement(12, 1, k213);
    k1.setElement(12, 2, k313);
    k1.setElement(12, 3, k413);
    k1.setElement(12, 4, k513);
    k1.setElement(12, 5, k613);
    k1.setElement(12, 6, k713);
    k1.setElement(12, 7, k813);
    k1.setElement(12, 8, k913);
    k1.setElement(12, 9, k1013);
    k1.setElement(12, 10, k1113);
    k1.setElement(12, 11, k1213);
    k1.setElement(12, 12, k1313);
    k1.setElement(12, 13, k1314);
    k1.setElement(12, 14, k1315);
    k1.setElement(12, 15, k1316);

    k1.setElement(13, 0, k114);
    k1.setElement(13, 1, k214);
    k1.setElement(13, 2, k314);
    k1.setElement(13, 3, k414);
    k1.setElement(13, 4, k514);
    k1.setElement(13, 5, k614);
    k1.setElement(13, 6, k714);
    k1.setElement(13, 7, k814);
    k1.setElement(13, 8, k914);
    k1.setElement(13, 9, k1014);
    k1.setElement(13, 10, k1114);
    k1.setElement(13, 11, k1214);
    k1.setElement(13, 12, k1314);
    k1.setElement(13, 13, k1414);
    k1.setElement(13, 14, k1415);
    k1.setElement(13, 15, k1416);

    k1.setElement(14, 0, k115);
    k1.setElement(14, 1, k215);
    k1.setElement(14, 2, k315);
    k1.setElement(14, 3, k415);
    k1.setElement(14, 4, k515);
    k1.setElement(14, 5, k615);
    k1.setElement(14, 6, k715);
    k1.setElement(14, 7, k815);
    k1.setElement(14, 8, k915);
    k1.setElement(14, 9, k1015);
    k1.setElement(14, 10, k1115);
    k1.setElement(14, 11, k1215);
    k1.setElement(14, 12, k1315);
    k1.setElement(14, 13, k1415);
    k1.setElement(14, 14, k1515);
    k1.setElement(14, 15, k1516);

    k1.setElement(15, 0, k116);
    k1.setElement(15, 1, k216);
    k1.setElement(15, 2, k316);
    k1.setElement(15, 3, k416);
    k1.setElement(15, 4, k516);
    k1.setElement(15, 5, k616);
    k1.setElement(15, 6, k716);
    k1.setElement(15, 7, k816);
    k1.setElement(15, 8, k916);
    k1.setElement(15, 9, k1016);
    k1.setElement(15, 10, k1116);
    k1.setElement(15, 11, k1216);
    k1.setElement(15, 12, k1316);
    k1.setElement(15, 13, k1416);
    k1.setElement(15, 14, k1516);
    k1.setElement(15, 15, k1616);

    return k1;
  }

  /**
   * 
   * @param x x
   * @param y y
   * @return cte
   */
  private double getCte(double x, double y) {
    if (x > y) {
      return x;
    } else {
      return y;
    }
  }

}
