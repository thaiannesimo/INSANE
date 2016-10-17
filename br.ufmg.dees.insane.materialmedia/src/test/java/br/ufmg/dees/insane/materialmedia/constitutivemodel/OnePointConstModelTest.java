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

package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.continuouspointmodel.TimoPoint;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.OnePointConstModel;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import junit.framework.TestCase;

import java.util.HashMap;

/**
 * A class representing OnePointConstModelTest.
 * 
 * @author Marcos Fonseca
 * @since 02/07/2005
 */
public class OnePointConstModelTest extends TestCase {

  private ContinuousPointModel am;
  private Material mat;
  private IPoint3d p;
  private OnePointConstModel cm;
  private HashMap<Object, Object> ep;
  private HashMap<Object, Object> pr;
  private IVector e;

  /** {@inheritDoc} */
  @Override
  protected void setUp() throws Exception {
    am = new TimoPoint();
    // mat = new LinearElasticIsotropic(100, 10, .2);
    mat = new LinearElasticIsotropic();
    mat.setMaterialValues(Material.ELASTICITY, 100.0);
    mat.setMaterialValues(Material.SHEAR_MODULUS, 10.0);
    mat.setMaterialValues(Material.POISSON, 0.2);
    mat.setMaterialValues(Material.SHEAR_FACTOR, 1.0);
    mat.setMaterialValues(Material.DENSITY, 0.0001);

    p = new IPoint3d(0, 10, 20);
    cm = new OnePointConstModel();
    ep = new HashMap<Object, Object>(2);
    e = new IVector(3);
    e.setElement(0, 0.1);
    e.setElement(1, 0.1);
    e.setElement(2, 0.1);
    ep.put("STRAINS", e);
    ep.put("COORDS", p);
  }

  /**
   * Class under test for IMatrix mountCt().
   */
  public void testMountCtCoords() {
    IMatrix resp = new IMatrix(3, 1);
    resp.setElement(0, 0, 0);
    resp.setElement(1, 0, 10);
    resp.setElement(2, 0, 20);
    IMatrix pointCoords = new IMatrix(3, 1);
    pointCoords.setElement(0, 0, this.p.getX());
    pointCoords.setElement(1, 0, this.p.getY());
    pointCoords.setElement(2, 0, this.p.getZ());
    assertEquals("error", resp.getElement(0, 0), pointCoords.getElement(0, 0), 0.0001);
    assertEquals("error", resp.getElement(1, 0), pointCoords.getElement(1, 0), 0.0001);
    assertEquals("error", resp.getElement(2, 0), pointCoords.getElement(2, 0), 0.0001);
  }

  /**
   * Class under test for IMatrix mountCt().
   * 
   * @throws Exception An Exception can be thrown
   */
  public void testMountCt() throws Exception {
    IMatrix resp = new IMatrix(6, 6);
    resp.setZero();
    resp.setElement(0, 0, 100.0);
    resp.setElement(0, 4, 2000.0);
    resp.setElement(0, 5, -1000.0);
    resp.setElement(1, 1, 10.0);
    resp.setElement(1, 3, -200.0);
    resp.setElement(2, 2, 10.0);
    resp.setElement(2, 3, 100.0);
    resp.setElement(3, 1, -200.0);
    resp.setElement(3, 2, 100.0);
    resp.setElement(3, 3, 5000.0);
    resp.setElement(4, 0, 2000.0);
    resp.setElement(4, 4, 40000.0);
    resp.setElement(4, 5, -20000.0);
    resp.setElement(5, 0, -1000.0);
    resp.setElement(5, 4, -20000.0);
    resp.setElement(5, 5, 10000.0);
    for (int i = 0; i < 6; i++) {
      for (int j = 0; j < 6; j++) {
        double r = resp.getElement(i, j);
        double c = cm.mountCt(am, mat, ep, pr).getElement(i, j);
        assertEquals("error", r, c, 0.0001);
      }
    }
  }

  /**
   * Class under test for IMatrix mountCs().
   * 
   * @throws Exception An Exception can be thrown
   */
  public void testMountCs() throws Exception {
    IMatrix resp = new IMatrix(6, 6);
    resp.setZero();
    resp.setElement(0, 0, 100.0);
    resp.setElement(0, 4, 2000.0);
    resp.setElement(0, 5, -1000.0);
    resp.setElement(1, 1, 10.0);
    resp.setElement(1, 3, -200.0);
    resp.setElement(2, 2, 10.0);
    resp.setElement(2, 3, 100.0);
    resp.setElement(3, 1, -200.0);
    resp.setElement(3, 2, 100.0);
    resp.setElement(3, 3, 5000.0);
    resp.setElement(4, 0, 2000.0);
    resp.setElement(4, 4, 40000.0);
    resp.setElement(4, 5, -20000.0);
    resp.setElement(5, 0, -1000.0);
    resp.setElement(5, 4, -20000.0);
    resp.setElement(5, 5, 10000.0);
    for (int i = 0; i < 6; i++) {
      for (int j = 0; j < 6; j++) {
        assertEquals("error", resp.getElement(i, j), cm.mountCs(am, mat, ep).getElement(i, j), 0.0001);
      }
    }
  }

  /**
   * Class under test for IVector mountDualInternalVariableVector().
   * 
   * @throws Exception An Exception can be thrown
   */
  public void testMountDualInternalVariableVector() throws Exception {
    IVector resp = new IVector(3);
    resp.setElement(0, 10.0);
    resp.setElement(1, 1.0);
    resp.setElement(2, 1.0);
    assertEquals("error", resp.getElement(0), cm.mountDualInternalVariableVector(e, am, mat, ep, pr).getElement(0),
        0.0001);
    assertEquals("error", resp.getElement(1), cm.mountDualInternalVariableVector(e, am, mat, ep, pr).getElement(1),
        0.0001);
    assertEquals("error", resp.getElement(2), cm.mountDualInternalVariableVector(e, am, mat, ep, pr).getElement(2),
        0.0001);
  }

  /**
   * Class under test for IMatrix mountC().
   * 
   * @throws Exception An Exception can be thrown
   */
  public void testMountC() throws Exception {
    IMatrix resp = new IMatrix(6, 6);
    resp.setZero();
    resp.setElement(0, 0, 100.0);
    resp.setElement(0, 4, 2000.0);
    resp.setElement(0, 5, -1000.0);
    resp.setElement(1, 1, 10.0);
    resp.setElement(1, 3, -200.0);
    resp.setElement(2, 2, 10.0);
    resp.setElement(2, 3, 100.0);
    resp.setElement(3, 1, -200.0);
    resp.setElement(3, 2, 100.0);
    resp.setElement(3, 3, 5000.0);
    resp.setElement(4, 0, 2000.0);
    resp.setElement(4, 4, 40000.0);
    resp.setElement(4, 5, -20000.0);
    resp.setElement(5, 0, -1000.0);
    resp.setElement(5, 4, -20000.0);
    resp.setElement(5, 5, 10000.0);
    for (int i = 0; i < 6; i++) {
      for (int j = 0; j < 6; j++) {
        assertEquals("error", resp.getElement(i, j), cm.mountC(am, mat, ep).getElement(i, j), 0.0001);
      }
    }
  }

}
