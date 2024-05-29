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

import br.ufmg.dees.insane.materialmedia.constitutivemodel.material.bondlaw.EligehausenBondLaw;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import junit.framework.TestCase;

/**
 * EligehausenBondLawTest.
 * @author Saulo Silvestre
 * @since August 2012
 */
public class EligehausenBondLawTest extends TestCase {

  private EligehausenBondLaw eligehausenTest;
  private IVector slip;
  private IVector stress;
  private IVector tagMod;
  private IVector secMod;

  @Override
  protected void setUp() {

    eligehausenTest = new EligehausenBondLaw();
    slip = new IVector(4);
    stress = new IVector(4);
    tagMod = new IVector(4);
    secMod = new IVector(4);

    eligehausenTest.setS1(1);
    eligehausenTest.setS2(3);
    eligehausenTest.setS3(11);
    eligehausenTest.setTmax(13.5);
    eligehausenTest.setTf(5);
    eligehausenTest.setAlpha(0.4);

    slip.setElement(0, 0.5);
    slip.setElement(1, 2);
    slip.setElement(2, 7);
    slip.setElement(3, 12);

    stress.setElement(0, 10.2310868);
    stress.setElement(1, 13.50);
    stress.setElement(2, 9.25);
    stress.setElement(3, 5);

    tagMod.setElement(0, 8.1848695);
    tagMod.setElement(1, 0);
    tagMod.setElement(2, -1.0625);
    tagMod.setElement(3, 0);

    secMod.setElement(0, 20.4621736);
    secMod.setElement(1, 6.75);
    secMod.setElement(2, 1.3214286);
    secMod.setElement(3, 0.4166667);

  }

  /**
   * Class under test for double getStress(double slip).
   * @throws Exception An Exception can be thrown
   */
  public void testGetStress() throws Exception {

    IVector resp = new IVector(4);

    for (int i = 0; i < resp.getSize(); i++) {
      resp.setElement(i, eligehausenTest.getStress(slip.getElement(i)));
    }

    assertEquals(resp.getElement(0), stress.getElement(0), 0.0000001);
    assertEquals(resp.getElement(1), stress.getElement(1), 0.0000001);
    assertEquals(resp.getElement(2), stress.getElement(2), 0.0000001);
    assertEquals(resp.getElement(3), stress.getElement(3), 0.0000001);
  }

  /**
   * Class under test for double getTangentModulus().
   * @throws Exception An Exception can be thrown
   */
  public void testgetTangentModulus() throws Exception {

    IVector resp = new IVector(4);

    for (int i = 0; i < resp.getSize(); i++) {
      resp.setElement(i, eligehausenTest.getTangentModulus(slip.getElement(i)));
    }

    assertEquals(resp.getElement(0), tagMod.getElement(0), 0.0000001);
    assertEquals(resp.getElement(1), tagMod.getElement(1), 0.0000001);
    assertEquals(resp.getElement(2), tagMod.getElement(2), 0.0000001);
    assertEquals(resp.getElement(3), tagMod.getElement(3), 0.0000001);
  }

  /**
   * Class under test for double getSecantModulus().
   * @throws Exception An Exception can be thrown
   */
  public void testGetSecantModulus() throws Exception {

    IVector resp = new IVector(4);

    for (int i = 0; i < resp.getSize(); i++) {
      resp.setElement(i, eligehausenTest.getSecantModulus(slip.getElement(i)));
    }

    assertEquals(resp.getElement(0), secMod.getElement(0), 0.0000001);
    assertEquals(resp.getElement(1), secMod.getElement(1), 0.0000001);
    assertEquals(resp.getElement(2), secMod.getElement(2), 0.0000001);
    assertEquals(resp.getElement(3), secMod.getElement(3), 0.0000001);
  }

}