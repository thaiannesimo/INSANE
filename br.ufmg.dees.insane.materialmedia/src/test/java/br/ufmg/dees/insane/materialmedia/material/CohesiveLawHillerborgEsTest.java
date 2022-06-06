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

package br.ufmg.dees.insane.materialmedia.material;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.material.cohesivelaw.CohesiveLawHillerborgEs;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import junit.framework.TestCase;

/**
 * CohesiveLawHillerborgEsTest.
 * @author Saulo Silvestre de Castro
 * @since December 2012
 */
public class CohesiveLawHillerborgEsTest extends TestCase {

  private CohesiveLawHillerborgEs cohesiveLawHillerborgEsTest;
  private IVector w;
  private IVector stress;
  private IVector tagMod;
  private IVector secMod;

  @Override
  protected void setUp() {

    cohesiveLawHillerborgEsTest = new CohesiveLawHillerborgEs();
    w = new IVector(4);
    stress = new IVector(4);
    tagMod = new IVector(4);
    secMod = new IVector(4);

    cohesiveLawHillerborgEsTest.setFt(2.7);
    cohesiveLawHillerborgEsTest.setGf(0.1);
    cohesiveLawHillerborgEsTest.setWc(0.2);
    cohesiveLawHillerborgEsTest.setWe(0.001);

    w.setElement(0, 0.0005);
    w.setElement(1, 0.015);
    w.setElement(2, 0.1);
    w.setElement(3, 0.2);

    stress.setElement(0, 1.35000000);
    stress.setElement(1, 1.85012235);
    stress.setElement(2, 0.18642091);
    stress.setElement(3, 0.0);

    tagMod.setElement(0, 2700);
    tagMod.setElement(1, -49.95330350);
    tagMod.setElement(2, -5.03336446);
    tagMod.setElement(3, 0);

    secMod.setElement(0, 2700);
    secMod.setElement(1, 123.34149012);
    secMod.setElement(2, 1.86420906);
    secMod.setElement(3, 0);

  }

  /**
   * Class under test for double getStress(double w).
   * @throws Exception An Exception can be thrown
   */
  public void testGetStress() throws Exception {

    // IVector resp = new IVector(4);
    //
    // for (int i = 0; i < resp.getSize(); i++) {
    // resp.setElement(i,
    // cohesiveLawHillerborgESTest.getStress(w.getElement(i)));
    // }
    //
    // assertEquals(resp.getElement(0), stress.getElement(0), 0.00000001);
    // assertEquals(resp.getElement(1), stress.getElement(1), 0.00000001);
    // assertEquals(resp.getElement(2), stress.getElement(2), 0.00000001);
    // assertEquals(resp.getElement(3), stress.getElement(3), 0.00000001);
  }

  /**
   * Class under test for double getTangentModulus().
   * @throws Exception An Exception can be thrown
   */
  public void testgetTangentModulus() throws Exception {

    // IVector resp = new IVector(4);
    //
    // for (int i = 0; i < resp.getSize(); i++) {
    // resp.setElement(i,
    // cohesiveLawHillerborgESTest.getTangentModulus(w.getElement(i)));
    // }
    //
    // assertEquals(resp.getElement(0), tagMod.getElement(0), 0.00000001);
    // assertEquals(resp.getElement(1), tagMod.getElement(1), 0.00000001);
    // assertEquals(resp.getElement(2), tagMod.getElement(2), 0.00000001);
    // assertEquals(resp.getElement(3), tagMod.getElement(3), 0.00000001);
  }

  /**
   * Class under test for double getSecantModulus().
   * @throws Exception An Exception can be thrown
   */
  public void testGetSecantModulus() throws Exception {
    //
    // IVector resp = new IVector(4);
    //
    // for (int i = 0; i < resp.getSize(); i++) {
    // resp.setElement(i,
    // cohesiveLawHillerborgESTest.getSecantModulus(w.getElement(i)));
    // }
    //
    // assertEquals(resp.getElement(0), secMod.getElement(0), 0.00000001);
    // assertEquals(resp.getElement(1), secMod.getElement(1), 0.00000001);
    // assertEquals(resp.getElement(2), secMod.getElement(2), 0.00000001);
    // assertEquals(resp.getElement(3), secMod.getElement(3), 0.00000001);
  }

}