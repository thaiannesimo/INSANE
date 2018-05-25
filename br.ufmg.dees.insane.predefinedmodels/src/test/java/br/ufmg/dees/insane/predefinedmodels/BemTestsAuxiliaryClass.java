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

package br.ufmg.dees.insane.predefinedmodels;

import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.text.DecimalFormat;

import junit.framework.TestCase;

/**
 * A auxiliary test class for PreDefinedModels test classes.
 * @since January 2014
 */
public class BemTestsAuxiliaryClass {

  /**
   * Verify two vector with an error margin.
   * @param ref reference vector.
   * @param v test vector.
   * @param tol precision [unit].
   * @param print display on console, true or false.
   */
  public static void compareTwoVectors(IVector ref, IVector v, double tol, boolean print) {

    TestCase.assertEquals("error", ref.getSize(), v.getSize());

    for (int i = 0; i < ref.getSize(); i++) {

      double dref = ref.getElement(i);
      double dv = v.getElement(i);

      compareTwoValues(dref, dv, tol, print);

    }

    if (print) {
      System.out.println();
    }

  }

  /**
   * Verify two vector with an error margin.
   * @param ref reference double.
   * @param d test double.
   * @param tol precision [unit].
   * @param print display on console, true or false.
   */
  private static void compareTwoValues(double ref, double d, double tol, boolean print) {

    if (Math.abs(ref) >= tol) {

      double diff = Math.abs((d - ref) / ref);

      if (print) {
        System.out.print((new DecimalFormat("0E00")).format(diff) + "\t");
      }
      TestCase.assertEquals("error", 0.0, diff, tol);

    } else {

      if (print) {
        System.out.print((new DecimalFormat("0E00")).format(0.0) + "\t");
      }
      TestCase.assertEquals("error", 0.0, d, tol);

    }
  }

  /**
   * assembleUniformVector.
   * @param v A IVector.
   * @param n A int.
   * @return A vector.
   */
  public static IVector assembleUniformVector(IVector v, int n) {

    int r = v.getSize();

    IVector toReturn = new IVector(r * n);

    for (int i = 0; i < n; i++) {
      for (int j = 0; j < r; j++) {
        toReturn.setElement(r * i + j, v.getElement(j));
      }
    }

    return toReturn;

  }

  /**
   * Prints TestHeader.
   * @param print A boolean
   * @param test A String
   */
  public static void printTestHeader(boolean print, String test) {
    if (print) {
      System.out.println("\n--------------------------\n" + test + "\n--------------------------");
    }
  }

}