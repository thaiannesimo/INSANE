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

package br.ufmg.dees.insane.fundamentalsolution;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

/**
 * An abstract class containing the signatures of the methods to access the
 * fundamental solutions.
 * 
 * @author Filipe Emanuel, Roque Pitangueira, Tatiana Ribeiro.
 * @since May 2011.
 */
public abstract class FundamentalSolution {

  // (* State Variable BIE coefficients. *)
  public static final int U = 0;
  public static final int T = 1;
  public static final int E = 2; // * Initial stress.
  public static final int R = 3; // * Initial strain.
  public static final int P = 4; // * Constant body force.

  // (* Internal Variable BIE coefficients. *)
  public static final int SE = 5;
  public static final int DE = 6;
  public static final int WE = 7;
  public static final int VE = 8;
  public static final int FE = 9;
  public static final int HE = 10;
  public static final int QE = 11;

  // (* Dual Internal Variable BIE coefficients. *)
  public static final int S = 12;
  public static final int D = 13;
  public static final int W = 14;
  public static final int V = 15;
  public static final int F = 16;
  public static final int H = 17;
  public static final int Q = 18;

  /**
   * Returns the requested kernel.
   * 
   * @param key The id key tag of the requested kernel.
   * @param nodeP The collocation point.
   * @param nodeQ The field point.
   * @param vnormal A vector containing the normal direction cosines of the
   *          surface at the field point.
   * @param matValues A map containing the material properties values.
   * @return The matrix containing the requested kernel.
   */
  public abstract IMatrix getKernel(int key, IPoint3d nodeP, IPoint3d nodeQ, IVector vnormal,
      HashMap<String, Double> matValues);

  /**
   * Returns the requested kernel size as a zeros matrix.
   * 
   * @param key The id key tag of the requested kernel size.
   * @return The zeros matrix with the size of the requested kernel.
   */
  public abstract IMatrix getKernelSize(int key);

  /**
   * Returns the requested kernel singularity order. - O(ln r) = 1 - O(r-1) = 2
   * - O(r-2) = 3 - O(r-3) = 4
   * 
   * @param key The id key tag of the requested kernel size.
   * @return The singularity order.
   */
  public abstract int getKernelSingularityOrder(int key);

  /**
   * Returns the requested free term.
   * 
   * @param key The id key tag of the requested kernel part.
   * @param matValues A map containing the material properties values.
   * @return The matrix containing the requested free term.
   */
  public IMatrix getSecondBieFreeTerm(int key, HashMap<String, Double> matValues) {
    throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
  }

  /**
   * Returns the requested constant.
   * 
   * @param matValues A map containing the material properties values.
   * @param le A double (element length).
   * @return The double containing the requested material constant.
   */
  public double getAnalyticalIntegrationConstant(HashMap<String, Double> matValues, double le) {
    throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
  }

  /**
   * Returns the requested kernel part.
   * 
   * @param key The id key tag of the requested kernel part.
   * @param nodeP The collocation point.
   * @param nodeQ The field point.
   * @param vnormal A vector containing the normal direction cosines of the
   *          surface at the field point.
   * @param matValues A map containing the material properties values.
   * @param dnonsing A constant to evaluate the part of the kernel.
   * @return The matrix containing the requested kernel part.
   */
  public IMatrix getKernelRegularPartFor1dWeaklyIntegration(int key, IPoint3d nodeP, IPoint3d nodeQ,
      IVector vnormal, HashMap<String, Double> matValues, double dnonsing) {
    throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
  }

  /**
   * Returns the requested kernel part.
   * 
   * @param key The id key tag of the requested kernel part.
   * @param nodeP The collocation point.
   * @param nodeQ The field point.
   * @param vnormal A vector containing the normal direction cosines of the
   *          surface at the field point.
   * @param matValues A map containing the material properties values.
   * @return The matrix containing the requested kernel part.
   */
  public IMatrix getKernelSingularPartFor1dWeaklyIntegration(int key, IPoint3d nodeP,
      IPoint3d nodeQ, IVector vnormal, HashMap<String, Double> matValues) {
    throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
  }

  /**
   * Returns the requested kernel part.
   * 
   * @param key The id key tag of the requested kernel part.
   * @param matValues A map containing the material properties values.
   * @return The matrix containing the requested kernel part.
   */
  public IMatrix getKernelPartFor1DStronglyIntegration(int key, HashMap<String, Double> matValues) {
    throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
  }

  /**
   * The method is a factory of the INSANE fundamental solutions.
   * 
   * @param str an string Identifying a fundamental solution.
   * @return a instance of an specified fundamental solution.
   */
  public static FundamentalSolution createInstance(String str) {
    if (str.equals(Potential2D.class.getSimpleName())) {
      return new Potential2D();
    }
    if (str.equals(Kelvin2DPlaneStrain.class.getSimpleName())) {
      return new Kelvin2DPlaneStrain();
    }
    if (str.equals(Kelvin2DPlaneStress.class.getSimpleName())) {
      return new Kelvin2DPlaneStress();
    }
    if (str.equals(Kelvin3D.class.getSimpleName())) {
      return new Kelvin3D();
    }
    if (str.equals(ReissnerMindlinPlate.class.getSimpleName())) {
      return new ReissnerMindlinPlate();
    }
    throw new UnsupportedOperationException("Undefined fundamental solution.");
  }

}