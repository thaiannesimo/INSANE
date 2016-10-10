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

package br.ufmg.dees.insane.util;

import junit.framework.TestCase;

/**
 * A class representing sparse data structure test.
 * 
 * @author Ramon P Silva
 * @since July, 2015
 */
public class SparseDataStructureTest extends TestCase {
  int[] ai = { 0, 1, 0, 2, 4, 1, 2, 3, 4, 2, 1, 4 };
  int[] ap = { 0, 2, 5, 9, 10, 12 };
  double[] ax = { 2, 3, 3, -1, 4, 4, -3, 1, 2, 2, 6, 1 };
  int iCache = -1;
  int jCache = -1;
  int kCache = -1;

  @Override
  protected void setUp() throws Exception {
    super.setUp();
  }

  /**
   * Test binary search.
   */
  /**
   * Performs a binary search in order to locate an index in the sparse data
   * structure.
   * 
   * @param i
   *          the row index.
   * @param low
   *          the left index of the search range.
   * @param high
   *          the right index of the search range.
   * @return the index location in the row pointer ai int[] vector. If the row i
   *         is outside the range, returns -1.
   */
  private int binarySearch(int i, int low, int high) {
    int middle = low + (high - low) / 2;
    int imiddle = ai[middle];
    int ilow = ai[low];
    int ihigh = ai[high];

    if (i == imiddle && i == ilow && i == ihigh) {
      return middle;
    } else if (i <= imiddle && i >= ilow) {
      return binarySearch(i, low, middle);
    } else if (i >= imiddle && i <= ihigh) {
      return binarySearch(i, middle + 1, high);
    } else {
      return -1;
    }
  }

  private int binarySearch(int i, int j, int low, int high) {
    int middle = low + (high - low) / 2;
    int imiddle = ai[middle];
    int ilow = ai[low];
    int ihigh = ai[high];

    if (i == imiddle && i == ilow && i == ihigh) {
      iCache = i;
      jCache = j;
      kCache = middle;
      return middle;
    } else if (i <= imiddle && i >= ilow) {
      return binarySearch(i, j, low, middle);
    } else if (i >= imiddle && i <= ihigh) {
      return binarySearch(i, j, middle + 1, high);
    } else {
      return -1;
    }
  }

  /**
   * Performs a binary search in order to locate an index in the sparse data
   * structure.
   * 
   * @param i
   *          the row index.
   * @param j
   *          the column index.
   * @return the index location in the row pointer ai int[] vector. If the (i,
   *         j) is outside the range, returns -1.
   */
  private int binarySearch(int i, int j) {
    if (iCache == i && jCache == j) {
      return kCache;
    }
    int low = ap[j];
    int high = ap[j + 1] - 1;
    int middle = low + (high - low) / 2;
    int imiddle = ai[middle];
    int ilow = ai[low];
    int ihigh = ai[high];

    if (i == imiddle && i == ilow && i == ihigh) {
      iCache = i;
      jCache = j;
      kCache = middle;
      return middle;
    } else if (i <= imiddle && i >= ilow) {
      return binarySearch(i, j, low, middle);
    } else if (i >= imiddle && i <= ihigh) {
      return binarySearch(i, j, middle + 1, high);
    } else {
      return -1;
    }
  }

  public int locate(int i, int j) {
    return binarySearch(i, ap[j], ap[j + 1] - 1);
  }

  public int locate2(int i, int j) {
    return binarySearch(i, j);
  }

  public int locate3(int i, int j) {
    return binarySearch(i, j, ap[j], ap[j + 1] - 1);
  }

  /**
   * Test Locate.
   */
  public void testLocate() {

    int n = ap.length - 1;
    int[] v = { 0, 1, -1, -1, -1, 2, -1, 3, -1, 4, -1, 5, 6, 7, 8, -1, -1, 9, -1, -1, -1, 10, -1, -1, 11 };
    for (int j = 0; j < n; j++) {
      for (int i = 0; i < n; i++) {
        assertEquals("error sparse data structure ", v[n * j + i], locate(i, j));
      }
    }
  }

  /**
   * Test Locate 2.
   */
  public void testLocate2() {

    int n = ap.length - 1;
    int[] v = { 0, 1, -1, -1, -1, 2, -1, 3, -1, 4, -1, 5, 6, 7, 8, -1, -1, 9, -1, -1, -1, 10, -1, -1, 11 };
    for (int j = 0; j < n; j++) {
      for (int i = 0; i < n; i++) {
        assertEquals("error sparse data structure ", v[n * j + i], locate2(i, j));
      }
    }
  }

  /**
   * Test Locate 3.
   */
  public void testLocate3() {

    int n = ap.length - 1;
    int[] v = { 0, 1, -1, -1, -1, 2, -1, 3, -1, 4, -1, 5, 6, 7, 8, -1, -1, 9, -1, -1, -1, 10, -1, -1, 11 };
    for (int j = 0; j < n; j++) {
      for (int i = 0; i < n; i++) {
        assertEquals("error sparse data structure ", v[n * j + i], locate3(i, j));
      }
    }
  }

  // public void testBinary() {
  //
  // int n = ap.length - 1;
  // SparseMatrix sm = new SparseMatrix(ap, ai, ax);
  //
  // sm.getElement(0, 0);
  // sm.getElement(1, 2);
  // sm.getElement(1, 2);
  //
  // for (int j = 0; j < n; j++) {
  // for (int k = ap[j]; k < ap[j+1]; k++) {
  // assertEquals("error sparse data structure ", ax[k], sm.getElement(ai[k],
  // j));
  // }
  // }
  // }

}
