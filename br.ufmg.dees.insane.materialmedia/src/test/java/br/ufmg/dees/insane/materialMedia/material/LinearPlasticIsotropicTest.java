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

package br.ufmg.dees.insane.materialMedia.material;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import junit.framework.TestCase;

/**
 * A class representing LinearPlasticIsotropicTest.
 * 
 * @author Marcos Fonseca
 * @since 16/06/2005
 */
public class LinearPlasticIsotropicTest extends TestCase {

  private Material mat;
  private IMatrix ep;

  /** {@inheritDoc} */
  @Override
  protected void setUp() {
    mat = new LinearPlasticIsotropic(10, 5, .2, 5, 6);
  }

  /**
   * Class under test for IMatrix getPs().
   * 
   * @throws Exception An Exception can be thrown
   */
  public void testGetPs0() throws Exception {
    IMatrix ps = new IMatrix(6, 6);
    ps.setElement(0, 0, 10);
    ps.setElement(0, 1, .2);
    ps.setElement(0, 2, .2);
    ps.setElement(1, 0, .2);
    ps.setElement(1, 1, 10);
    ps.setElement(1, 2, .2);
    ps.setElement(2, 0, .2);
    ps.setElement(2, 1, .2);
    ps.setElement(2, 2, 10);
    ps.setElement(3, 3, 5);
    ps.setElement(4, 4, 5);
    ps.setElement(5, 5, 5);
    ps.setElement(3, 4, 6);
    ps.setElement(3, 5, 6);
    ps.setElement(4, 3, 6);
    ps.setElement(4, 5, 6);
    ps.setElement(5, 3, 6);
    ps.setElement(5, 4, 6);
    assertEquals(mat.getPs(), ps);
  }

  /**
   * Class under test for IMatrix getPt().
   * 
   * @throws Exception An Exception can be thrown
   */
  public void testGetPt0() throws Exception {
    IMatrix ps = new IMatrix(6, 6);
    ps.setElement(0, 0, 10);
    ps.setElement(0, 1, .2);
    ps.setElement(0, 2, .2);
    ps.setElement(1, 0, .2);
    ps.setElement(1, 1, 10);
    ps.setElement(1, 2, .2);
    ps.setElement(2, 0, .2);
    ps.setElement(2, 1, .2);
    ps.setElement(2, 2, 10);
    ps.setElement(3, 3, 5);
    ps.setElement(4, 4, 5);
    ps.setElement(5, 5, 5);
    ps.setElement(3, 4, 6);
    ps.setElement(3, 5, 6);
    ps.setElement(4, 3, 6);
    ps.setElement(4, 5, 6);
    ps.setElement(5, 3, 6);
    ps.setElement(5, 4, 6);
    assertEquals(mat.getPt(), ps);
  }

  /**
   * Class under test for IMatrix getPs(e < lim).
   * 
   * @throws Exception An Exception can be thrown
   */
  public void testGetPsPosLin() throws Exception {
    ep = new IMatrix(6, 6);
    ep.setElement(0, 0, 0.1);
    ep.setElement(0, 1, 0.1);
    ep.setElement(0, 2, 0.1);
    ep.setElement(1, 0, 0.1);
    ep.setElement(1, 1, 0.1);
    ep.setElement(1, 2, 0.1);
    ep.setElement(2, 0, 0.1);
    ep.setElement(2, 1, 0.1);
    ep.setElement(2, 2, 0.1);
    ep.setElement(3, 3, 0.1);
    ep.setElement(4, 4, 0.1);
    ep.setElement(5, 5, 0.1);
    IMatrix ps = new IMatrix(6, 6);
    ps.setElement(0, 0, 10);
    ps.setElement(0, 1, .2);
    ps.setElement(0, 2, .2);
    ps.setElement(1, 0, .2);
    ps.setElement(1, 1, 10);
    ps.setElement(1, 2, .2);
    ps.setElement(2, 0, .2);
    ps.setElement(2, 1, .2);
    ps.setElement(2, 2, 10);
    ps.setElement(3, 3, 5);
    ps.setElement(4, 4, 5);
    ps.setElement(5, 5, 5);
    ps.setElement(3, 4, 6);
    ps.setElement(3, 5, 6);
    ps.setElement(4, 3, 6);
    ps.setElement(4, 5, 6);
    ps.setElement(5, 3, 6);
    ps.setElement(5, 4, 6);
    assertEquals(mat.getPs(ep), ps);
  }

  /**
   * Class under test for IMatrix getPs(e > lim).
   * 
   * @throws Exception An Exception can be thrown
   */
  public void testGetPsPosConst() throws Exception {
    ep = new IMatrix(6, 6);
    ep.setElement(0, 0, 1);
    ep.setElement(0, 1, 1);
    ep.setElement(0, 2, 1);
    ep.setElement(1, 0, 1);
    ep.setElement(1, 1, 1);
    ep.setElement(1, 2, 1);
    ep.setElement(2, 0, 1);
    ep.setElement(2, 1, 1);
    ep.setElement(2, 2, 1);
    ep.setElement(3, 3, 1);
    ep.setElement(4, 4, 1);
    ep.setElement(5, 5, 1);
    IMatrix ps = new IMatrix(6, 6);
    ps.setElement(0, 0, 5);
    ps.setElement(0, 1, .2);
    ps.setElement(0, 2, .2);
    ps.setElement(1, 0, .2);
    ps.setElement(1, 1, 5);
    ps.setElement(1, 2, .2);
    ps.setElement(2, 0, .2);
    ps.setElement(2, 1, .2);
    ps.setElement(2, 2, 5);
    ps.setElement(3, 3, 5);
    ps.setElement(4, 4, 5);
    ps.setElement(5, 5, 5);
    ps.setElement(3, 4, 6);
    ps.setElement(3, 5, 6);
    ps.setElement(4, 3, 6);
    ps.setElement(4, 5, 6);
    ps.setElement(5, 3, 6);
    ps.setElement(5, 4, 6);
    assertEquals(mat.getPs(ep), ps);
  }

  /**
   * Class under test for IMatrix getPs(e < lim).
   * 
   * @throws Exception An Exception can be thrown
   */
  public void testGetPsNegLin() throws Exception {
    ep = new IMatrix(6, 6);
    ep.setElement(0, 0, 0.1);
    ep.setElement(0, 1, 0.1);
    ep.setElement(0, 2, 0.1);
    ep.setElement(1, 0, 0.1);
    ep.setElement(1, 1, 0.1);
    ep.setElement(1, 2, 0.1);
    ep.setElement(2, 0, 0.1);
    ep.setElement(2, 1, 0.1);
    ep.setElement(2, 2, 0.1);
    ep.setElement(3, 3, 0.1);
    ep.setElement(4, 4, 0.1);
    ep.setElement(5, 5, 0.1);
    ep.negate();
    IMatrix ps = new IMatrix(6, 6);
    ps.setElement(0, 0, 10);
    ps.setElement(0, 1, .2);
    ps.setElement(0, 2, .2);
    ps.setElement(1, 0, .2);
    ps.setElement(1, 1, 10);
    ps.setElement(1, 2, .2);
    ps.setElement(2, 0, .2);
    ps.setElement(2, 1, .2);
    ps.setElement(2, 2, 10);
    ps.setElement(3, 3, 5);
    ps.setElement(4, 4, 5);
    ps.setElement(5, 5, 5);
    ps.setElement(3, 4, 6);
    ps.setElement(3, 5, 6);
    ps.setElement(4, 3, 6);
    ps.setElement(4, 5, 6);
    ps.setElement(5, 3, 6);
    ps.setElement(5, 4, 6);
    assertEquals(mat.getPs(ep), ps);
  }

  /**
   * Class under test for IMatrix getPs(e > lim).
   * 
   * @throws Exception An Exception can be thrown
   */
  public void testGetPsNegConst() throws Exception {
    ep = new IMatrix(6, 6);
    ep.setElement(0, 0, 1);
    ep.setElement(0, 1, 1);
    ep.setElement(0, 2, 1);
    ep.setElement(1, 0, 1);
    ep.setElement(1, 1, 1);
    ep.setElement(1, 2, 1);
    ep.setElement(2, 0, 1);
    ep.setElement(2, 1, 1);
    ep.setElement(2, 2, 1);
    ep.setElement(3, 3, 1);
    ep.setElement(4, 4, 1);
    ep.setElement(5, 5, 1);
    ep.negate();
    IMatrix ps = new IMatrix(6, 6);
    ps.setElement(0, 0, 5);
    ps.setElement(0, 1, .2);
    ps.setElement(0, 2, .2);
    ps.setElement(1, 0, .2);
    ps.setElement(1, 1, 5);
    ps.setElement(1, 2, .2);
    ps.setElement(2, 0, .2);
    ps.setElement(2, 1, .2);
    ps.setElement(2, 2, 5);
    ps.setElement(3, 3, 5);
    ps.setElement(4, 4, 5);
    ps.setElement(5, 5, 5);
    ps.setElement(3, 4, 6);
    ps.setElement(3, 5, 6);
    ps.setElement(4, 3, 6);
    ps.setElement(4, 5, 6);
    ps.setElement(5, 3, 6);
    ps.setElement(5, 4, 6);
    assertEquals(mat.getPs(ep), ps);
  }

  /**
   * Class under test for IMatrix getPs(e < lim).
   * 
   * @throws Exception An Exception can be thrown
   */
  public void testGetPtPosLin() throws Exception {
    ep = new IMatrix(6, 6);
    ep.setElement(0, 0, 0.1);
    ep.setElement(0, 1, 0.1);
    ep.setElement(0, 2, 0.1);
    ep.setElement(1, 0, 0.1);
    ep.setElement(1, 1, 0.1);
    ep.setElement(1, 2, 0.1);
    ep.setElement(2, 0, 0.1);
    ep.setElement(2, 1, 0.1);
    ep.setElement(2, 2, 0.1);
    ep.setElement(3, 3, 0.1);
    ep.setElement(4, 4, 0.1);
    ep.setElement(5, 5, 0.1);
    IMatrix ps = new IMatrix(6, 6);
    ps.setElement(0, 0, 10);
    ps.setElement(0, 1, .2);
    ps.setElement(0, 2, .2);
    ps.setElement(1, 0, .2);
    ps.setElement(1, 1, 10);
    ps.setElement(1, 2, .2);
    ps.setElement(2, 0, .2);
    ps.setElement(2, 1, .2);
    ps.setElement(2, 2, 10);
    ps.setElement(3, 3, 5);
    ps.setElement(4, 4, 5);
    ps.setElement(5, 5, 5);
    ps.setElement(3, 4, 6);
    ps.setElement(3, 5, 6);
    ps.setElement(4, 3, 6);
    ps.setElement(4, 5, 6);
    ps.setElement(5, 3, 6);
    ps.setElement(5, 4, 6);
    assertEquals(mat.getPt(ep), ps);
  }

  /**
   * Class under test for IMatrix getPs(e > lim).
   * 
   * @throws Exception An Exception can be thrown
   */
  public void testGetPtPosConst() throws Exception {
    ep = new IMatrix(6, 6);
    ep.setElement(0, 0, 1);
    ep.setElement(0, 1, 1);
    ep.setElement(0, 2, 1);
    ep.setElement(1, 0, 1);
    ep.setElement(1, 1, 1);
    ep.setElement(1, 2, 1);
    ep.setElement(2, 0, 1);
    ep.setElement(2, 1, 1);
    ep.setElement(2, 2, 1);
    ep.setElement(3, 3, 1);
    ep.setElement(4, 4, 1);
    ep.setElement(5, 5, 1);
    IMatrix ps = new IMatrix(6, 6);
    ps.setElement(0, 0, 0.0001);
    ps.setElement(0, 1, .2);
    ps.setElement(0, 2, .2);
    ps.setElement(1, 0, .2);
    ps.setElement(1, 1, 0.0001);
    ps.setElement(1, 2, .2);
    ps.setElement(2, 0, .2);
    ps.setElement(2, 1, .2);
    ps.setElement(2, 2, 0.0001);
    ps.setElement(3, 3, 5);
    ps.setElement(4, 4, 5);
    ps.setElement(5, 5, 5);
    ps.setElement(3, 4, 6);
    ps.setElement(3, 5, 6);
    ps.setElement(4, 3, 6);
    ps.setElement(4, 5, 6);
    ps.setElement(5, 3, 6);
    ps.setElement(5, 4, 6);
    assertEquals(mat.getPt(ep), ps);
  }

  /**
   * Class under test for IMatrix getPs(e < lim).
   * 
   * @throws Exception An Exception can be thrown
   */
  public void testGetPtNegLin() throws Exception {
    ep = new IMatrix(6, 6);
    ep.setElement(0, 0, 0.1);
    ep.setElement(0, 1, 0.1);
    ep.setElement(0, 2, 0.1);
    ep.setElement(1, 0, 0.1);
    ep.setElement(1, 1, 0.1);
    ep.setElement(1, 2, 0.1);
    ep.setElement(2, 0, 0.1);
    ep.setElement(2, 1, 0.1);
    ep.setElement(2, 2, 0.1);
    ep.setElement(3, 3, 0.1);
    ep.setElement(4, 4, 0.1);
    ep.setElement(5, 5, 0.1);
    ep.negate();
    IMatrix ps = new IMatrix(6, 6);
    ps.setElement(0, 0, 10);
    ps.setElement(0, 1, .2);
    ps.setElement(0, 2, .2);
    ps.setElement(1, 0, .2);
    ps.setElement(1, 1, 10);
    ps.setElement(1, 2, .2);
    ps.setElement(2, 0, .2);
    ps.setElement(2, 1, .2);
    ps.setElement(2, 2, 10);
    ps.setElement(3, 3, 5);
    ps.setElement(4, 4, 5);
    ps.setElement(5, 5, 5);
    ps.setElement(3, 4, 6);
    ps.setElement(3, 5, 6);
    ps.setElement(4, 3, 6);
    ps.setElement(4, 5, 6);
    ps.setElement(5, 3, 6);
    ps.setElement(5, 4, 6);
    assertEquals(mat.getPt(ep), ps);
  }

  /**
   * Class under test for IMatrix getPs(e > lim).
   * 
   * @throws Exception An Exception can be thrown
   */
  public void testGetPtNegConst() throws Exception {
    ep = new IMatrix(6, 6);
    ep.setElement(0, 0, 1);
    ep.setElement(0, 1, 1);
    ep.setElement(0, 2, 1);
    ep.setElement(1, 0, 1);
    ep.setElement(1, 1, 1);
    ep.setElement(1, 2, 1);
    ep.setElement(2, 0, 1);
    ep.setElement(2, 1, 1);
    ep.setElement(2, 2, 1);
    ep.setElement(3, 3, 1);
    ep.setElement(4, 4, 1);
    ep.setElement(5, 5, 1);
    ep.negate();
    IMatrix ps = new IMatrix(6, 6);
    ps.setElement(0, 0, 0.0001);
    ps.setElement(0, 1, .2);
    ps.setElement(0, 2, .2);
    ps.setElement(1, 0, .2);
    ps.setElement(1, 1, 0.0001);
    ps.setElement(1, 2, .2);
    ps.setElement(2, 0, .2);
    ps.setElement(2, 1, .2);
    ps.setElement(2, 2, 0.0001);
    ps.setElement(3, 3, 5);
    ps.setElement(4, 4, 5);
    ps.setElement(5, 5, 5);
    ps.setElement(3, 4, 6);
    ps.setElement(3, 5, 6);
    ps.setElement(4, 3, 6);
    ps.setElement(4, 5, 6);
    ps.setElement(5, 3, 6);
    ps.setElement(5, 4, 6);
    assertEquals(mat.getPt(ep), ps);
  }

}
