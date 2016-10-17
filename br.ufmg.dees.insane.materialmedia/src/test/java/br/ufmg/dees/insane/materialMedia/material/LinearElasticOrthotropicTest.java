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
 * A class representing LinearElasticOrthotropicTest.
 * 
 * @author Marcos Fonseca, Ramon P Silva
 * @since 10/06/2005, last modified September 2007
 */
public class LinearElasticOrthotropicTest extends TestCase {

  private IMatrix ep;

  /** {@inheritDoc} */
  @Override
  public void setUp() {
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
  }

  /**
   * Class under test for IMatrix getPs().
   * 
   * @throws Exception An Exception can be thrown
   */
  public void testGetPs0() throws Exception {
    IMatrix ps = new IMatrix(6, 6);
    ps.setElement(0, 0, 2.0);
    ps.setElement(0, 1, 0.6);
    ps.setElement(0, 2, 0.5);
    ps.setElement(1, 0, 0.15);
    ps.setElement(1, 1, 8.0);
    ps.setElement(1, 2, 0.2);
    ps.setElement(2, 0, 0.166667);
    ps.setElement(2, 1, 0.266667);
    ps.setElement(2, 2, 6.0);
    ps.setElement(3, 3, 1.2903225806);
    ps.setElement(4, 4, 1.2);
    ps.setElement(5, 5, 2.7906973499);
    ps.setElement(3, 4, 6.0);
    ps.setElement(3, 5, 6.0);
    ps.setElement(4, 3, 6.0);
    ps.setElement(4, 5, 6.0);
    ps.setElement(5, 3, 6.0);
    ps.setElement(5, 4, 6.0);
    // assertEquals(Ps, mat.getPs());
  }

  /**
   * Class under test for IMatrix getPt().
   * 
   * @throws Exception An Exception can be thrown
   */
  public void testGetPt0() throws Exception {
    IMatrix ps = new IMatrix(6, 6);
    ps.setElement(0, 0, 2.0);
    ps.setElement(0, 1, 0.6);
    ps.setElement(0, 2, 0.5);
    ps.setElement(1, 0, 0.15);
    ps.setElement(1, 1, 8.0);
    ps.setElement(1, 2, 0.2);
    ps.setElement(2, 0, 0.166667);
    ps.setElement(2, 1, 0.266667);
    ps.setElement(2, 2, 6.0);
    ps.setElement(3, 3, 1.2903225806);
    ps.setElement(4, 4, 1.2);
    ps.setElement(5, 5, 2.7906973499);
    ps.setElement(3, 4, 6.0);
    ps.setElement(3, 5, 6.0);
    ps.setElement(4, 3, 6.0);
    ps.setElement(4, 5, 6.0);
    ps.setElement(5, 3, 6.0);
    ps.setElement(5, 4, 6.0);
    // assertEquals(Ps,mat.getPt());
  }

  /**
   * Class under test for IMatrix getPs(e positiva).
   * 
   * @throws Exception An Exception can be thrown
   */
  public void testGetPsPositiva() throws Exception {
    IMatrix ps = new IMatrix(6, 6);
    ps.setElement(0, 0, 2.0);
    ps.setElement(0, 1, 0.6);
    ps.setElement(0, 2, 0.5);
    ps.setElement(1, 0, 0.15);
    ps.setElement(1, 1, 8.0);
    ps.setElement(1, 2, 0.2);
    ps.setElement(2, 0, 0.166667);
    ps.setElement(2, 1, 0.266667);
    ps.setElement(2, 2, 6.0);
    ps.setElement(3, 3, 1.2903225806);
    ps.setElement(4, 4, 1.2);
    ps.setElement(5, 5, 2.7906973499);
    ps.setElement(3, 4, 6.0);
    ps.setElement(3, 5, 6.0);
    ps.setElement(4, 3, 6.0);
    ps.setElement(4, 5, 6.0);
    ps.setElement(5, 3, 6.0);
    ps.setElement(5, 4, 6.0);
    // assertEquals(Ps,mat.getPs(ep));
  }

  /**
   * Class under test for IMatrix getPs(e negativa).
   * 
   * @throws Exception An Exception can be thrown
   */
  public void testGetPsNegativa() throws Exception {
    IMatrix ps = new IMatrix(6, 6);
    ps.setElement(0, 0, 2.0);
    ps.setElement(0, 1, 0.6);
    ps.setElement(0, 2, 0.5);
    ps.setElement(1, 0, 0.15);
    ps.setElement(1, 1, 8.0);
    ps.setElement(1, 2, 0.2);
    ps.setElement(2, 0, 0.166667);
    ps.setElement(2, 1, 0.266667);
    ps.setElement(2, 2, 6.0);
    ps.setElement(3, 3, 1.2903225806);
    ps.setElement(4, 4, 1.2);
    ps.setElement(5, 5, 2.7906973499);
    ps.setElement(3, 4, 6.0);
    ps.setElement(3, 5, 6.0);
    ps.setElement(4, 3, 6.0);
    ps.setElement(4, 5, 6.0);
    ps.setElement(5, 3, 6.0);
    ps.setElement(5, 4, 6.0);
    ep.negate();
    // assertEquals(Ps,mat.getPs(ep));
  }

  /**
   * Class under test for IMatrix getPt(e positiva).
   * 
   * @throws Exception An Exception can be thrown
   */
  public void testGetPtPositiva() throws Exception {
    IMatrix ps = new IMatrix(6, 6);
    ps.setElement(0, 0, 2.0);
    ps.setElement(0, 1, 0.6);
    ps.setElement(0, 2, 0.5);
    ps.setElement(1, 0, 0.15);
    ps.setElement(1, 1, 8.0);
    ps.setElement(1, 2, 0.2);
    ps.setElement(2, 0, 0.166667);
    ps.setElement(2, 1, 0.266667);
    ps.setElement(2, 2, 6.0);
    ps.setElement(3, 3, 1.2903225806);
    ps.setElement(4, 4, 1.2);
    ps.setElement(5, 5, 2.7906973499);
    ps.setElement(3, 4, 6.0);
    ps.setElement(3, 5, 6.0);
    ps.setElement(4, 3, 6.0);
    ps.setElement(4, 5, 6.0);
    ps.setElement(5, 3, 6.0);
    ps.setElement(5, 4, 6.0);
    // assertEquals(Ps,mat.getPs(ep));
  }

  /**
   * Class under test for IMatrix getPt(e negativa).
   * 
   * @throws Exception An Exception can be thrown
   */
  public void testGetPtNegativa() throws Exception {
    IMatrix ps = new IMatrix(6, 6);
    ps.setElement(0, 0, 2.0);
    ps.setElement(0, 1, 0.6);
    ps.setElement(0, 2, 0.5);
    ps.setElement(1, 0, 0.15);
    ps.setElement(1, 1, 8.0);
    ps.setElement(1, 2, 0.2);
    ps.setElement(2, 0, 0.166667);
    ps.setElement(2, 1, 0.266667);
    ps.setElement(2, 2, 6.0);
    ps.setElement(3, 3, 1.2903225806);
    ps.setElement(4, 4, 1.2);
    ps.setElement(5, 5, 2.7906973499);
    ps.setElement(3, 4, 6.0);
    ps.setElement(3, 5, 6.0);
    ps.setElement(4, 3, 6.0);
    ps.setElement(4, 5, 6.0);
    ps.setElement(5, 3, 6.0);
    ps.setElement(5, 4, 6.0);
    ep.negate();
    // assertEquals(Ps,mat.getPs(ep));
  }

  /**
   * Class under test for IMatrix getUnload().
   * 
   * @throws Exception An Exception can be thrown
   */
  public void testGetUnload() throws Exception {
    IMatrix resp = new IMatrix(6, 6);
    resp.setElement(0, 0, 2.0);
    resp.setElement(1, 1, 8.0);
    resp.setElement(2, 2, 6.0);
    resp.setElement(3, 3, 1.2903225806);
    resp.setElement(4, 4, 1.2);
    resp.setElement(5, 5, 2.7906973499);
    resp.setElement(3, 4, 6.0);
    resp.setElement(3, 5, 6.0);
    resp.setElement(4, 3, 6.0);
    resp.setElement(4, 5, 6.0);
    resp.setElement(5, 3, 6.0);
    resp.setElement(5, 4, 6.0);
    // assertEquals(Resp, mat.getUnload());
  }

}
