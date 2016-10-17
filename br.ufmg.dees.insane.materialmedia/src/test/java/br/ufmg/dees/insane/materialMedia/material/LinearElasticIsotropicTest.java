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
 * A class representing LinearElasticIsotropicTest.
 * 
 * @author Marcos Fonseca
 * @since 10/06/2005
 */
public class LinearElasticIsotropicTest extends TestCase {

  private Material mat;
  private IMatrix ep;

  /** {@inheritDoc} */
  @Override
  public void setUp() {
    // mat = new LinearElasticIsotropic(100.0, 5.0, .2, 6.0);
    mat = new LinearElasticIsotropic();
    mat.setMaterialValues(Material.ELASTICITY, 100.0);
    mat.setMaterialValues(Material.SHEAR_MODULUS, 5.0);
    mat.setMaterialValues(Material.POISSON, 0.2);
    mat.setMaterialValues(Material.SHEAR_FACTOR, 6.0);
    ep = new IMatrix(3, 3);
    ep.setElement(0, 0, 0.1);
    ep.setElement(0, 1, 0.1);
    ep.setElement(0, 2, 0.1);
    ep.setElement(1, 0, 0.1);
    ep.setElement(1, 1, 0.1);
    ep.setElement(1, 2, 0.1);
    ep.setElement(2, 0, 0.1);
    ep.setElement(2, 1, 0.1);
    ep.setElement(2, 2, 0.1);
  }

  /**
   * Class under test for IMatrix getPs().
   * 
   * @throws Exception An Exception can be thrown.
   */
  public void testGetPs0() throws Exception {
    IMatrix ps0 = new IMatrix(6, 6);
    ps0.setElement(0, 0, 100);
    ps0.setElement(0, 1, .2);
    ps0.setElement(0, 2, .2);
    ps0.setElement(1, 0, .2);
    ps0.setElement(1, 1, 100);
    ps0.setElement(1, 2, .2);
    ps0.setElement(2, 0, .2);
    ps0.setElement(2, 1, .2);
    ps0.setElement(2, 2, 100);
    ps0.setElement(3, 3, 5);
    ps0.setElement(4, 4, 5);
    ps0.setElement(5, 5, 5);
    ps0.setElement(3, 4, 6);
    ps0.setElement(3, 5, 6);
    ps0.setElement(4, 3, 6);
    ps0.setElement(4, 5, 6);
    ps0.setElement(5, 3, 6);
    ps0.setElement(5, 4, 6);
    assertEquals(mat.getPs(), ps0);
  }

  /**
   * Class under test for IMatrix getPt().
   * 
   * @throws Exception An Exception can be thrown.
   */
  public void testGetPt0() throws Exception {
    IMatrix pt0 = new IMatrix(6, 6);
    pt0.setElement(0, 0, 100);
    pt0.setElement(0, 1, .2);
    pt0.setElement(0, 2, .2);
    pt0.setElement(1, 0, .2);
    pt0.setElement(1, 1, 100);
    pt0.setElement(1, 2, .2);
    pt0.setElement(2, 0, .2);
    pt0.setElement(2, 1, .2);
    pt0.setElement(2, 2, 100);
    pt0.setElement(3, 3, 5);
    pt0.setElement(4, 4, 5);
    pt0.setElement(5, 5, 5);
    pt0.setElement(3, 4, 6);
    pt0.setElement(3, 5, 6);
    pt0.setElement(4, 3, 6);
    pt0.setElement(4, 5, 6);
    pt0.setElement(5, 3, 6);
    pt0.setElement(5, 4, 6);
    assertEquals(mat.getPt(), pt0);
  }

  /**
   * Class under test for IMatrix getPs(e positiva).
   * 
   * @throws Exception An Exception can be thrown.
   */
  public void testGetPsPositiva() throws Exception {
    IMatrix ps = new IMatrix(6, 6);
    ps.setElement(0, 0, 100);
    ps.setElement(0, 1, .2);
    ps.setElement(0, 2, .2);
    ps.setElement(1, 0, .2);
    ps.setElement(1, 1, 100);
    ps.setElement(1, 2, .2);
    ps.setElement(2, 0, .2);
    ps.setElement(2, 1, .2);
    ps.setElement(2, 2, 100);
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
   * Class under test for IMatrix getPs(e negativa).
   * 
   * @throws Exception An Exception can be thrown.
   */
  public void testGetPsNegativa() throws Exception {
    IMatrix ps = new IMatrix(6, 6);
    ps.setElement(0, 0, 100);
    ps.setElement(0, 1, .2);
    ps.setElement(0, 2, .2);
    ps.setElement(1, 0, .2);
    ps.setElement(1, 1, 100);
    ps.setElement(1, 2, .2);
    ps.setElement(2, 0, .2);
    ps.setElement(2, 1, .2);
    ps.setElement(2, 2, 100);
    ps.setElement(3, 3, 5);
    ps.setElement(4, 4, 5);
    ps.setElement(5, 5, 5);
    ps.setElement(3, 4, 6);
    ps.setElement(3, 5, 6);
    ps.setElement(4, 3, 6);
    ps.setElement(4, 5, 6);
    ps.setElement(5, 3, 6);
    ps.setElement(5, 4, 6);
    ep.negate();
    assertEquals(mat.getPs(ep), ps);
  }

  /**
   * Class under test for IMatrix getPt(e positiva).
   * 
   * @throws Exception An Exception can be thrown.
   */
  public void testGetPtPositiva() throws Exception {
    IMatrix ps = new IMatrix(6, 6);
    ps.setElement(0, 0, 100);
    ps.setElement(0, 1, .2);
    ps.setElement(0, 2, .2);
    ps.setElement(1, 0, .2);
    ps.setElement(1, 1, 100);
    ps.setElement(1, 2, .2);
    ps.setElement(2, 0, .2);
    ps.setElement(2, 1, .2);
    ps.setElement(2, 2, 100);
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
   * Class under test for IMatrix getPt(e negativa).
   * 
   * @throws Exception An Exception can be thrown.
   */
  public void testGetPtNegativa() throws Exception {
    IMatrix ps = new IMatrix(6, 6);
    ps.setElement(0, 0, 100);
    ps.setElement(0, 1, .2);
    ps.setElement(0, 2, .2);
    ps.setElement(1, 0, .2);
    ps.setElement(1, 1, 100);
    ps.setElement(1, 2, .2);
    ps.setElement(2, 0, .2);
    ps.setElement(2, 1, .2);
    ps.setElement(2, 2, 100);
    ps.setElement(3, 3, 5);
    ps.setElement(4, 4, 5);
    ps.setElement(5, 5, 5);
    ps.setElement(3, 4, 6);
    ps.setElement(3, 5, 6);
    ps.setElement(4, 3, 6);
    ps.setElement(4, 5, 6);
    ps.setElement(5, 3, 6);
    ps.setElement(5, 4, 6);
    ep.negate();
    assertEquals(mat.getPt(ep), ps);
  }
}
