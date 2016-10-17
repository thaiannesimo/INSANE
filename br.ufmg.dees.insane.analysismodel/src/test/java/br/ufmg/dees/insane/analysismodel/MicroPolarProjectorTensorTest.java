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

import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import junit.framework.TestCase;

import org.junit.Before;
import org.junit.Test;

/**
 * Test for the volumetric and deviatoric projectors for the micro-polar
 * plane-stress case.
 * 
 * @author Lapo Gori
 *
 */
public class MicroPolarProjectorTensorTest extends TestCase {

  /**
   * @throws java.lang.Exception .
   */
  @Before
  public void setUp() throws Exception {
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.analysisModel.MicroPolarPlaneStress#getVolumetricProjector()}.
   */
  @Test
  public void testGetVolumetricProjector() {

    System.out.println("------------------------------------------------- \n");
    System.out.println("Volumetric Projector \n");

    MicroPolarPlaneStress am = new MicroPolarPlaneStress();

    Tensor pV = am.getVolumetricProjector();

    System.out.println("pV = " + pV);

    assertEquals(0.5, pV.getValue(1, 1, 1, 1), 0.0);
    assertEquals(0.5, pV.getValue(1, 1, 2, 2), 0.0);
    assertEquals(0.5, pV.getValue(2, 2, 1, 1), 0.0);
    assertEquals(0.5, pV.getValue(2, 2, 2, 2), 0.0);
  }

  /**
   * Test method for
   * {@link br.ufmg.dees.insane.analysisModel.MicroPolarPlaneStress#getDeviatoricProjector()}.
   */
  @Test
  public void testGetDeviatoricProjector() {

    System.out.println("------------------------------------------------- \n");
    System.out.println("Deviatoric Projector \n");

    MicroPolarPlaneStress am = new MicroPolarPlaneStress();

    Tensor pD = am.getDeviatoricProjector();

    System.out.println("pD = " + pD);

    assertEquals(0.5, pD.getValue(1, 1, 1, 1), 0.0);
    assertEquals(-0.5, pD.getValue(1, 1, 2, 2), 0.0);
    assertEquals(-0.5, pD.getValue(2, 2, 1, 1), 0.0);
    assertEquals(0.5, pD.getValue(2, 2, 2, 2), 0.0);

    assertEquals(0.5, pD.getValue(1, 2, 2, 1), 0.0);
    assertEquals(0.5, pD.getValue(2, 1, 1, 2), 0.0);
    assertEquals(0.5, pD.getValue(1, 2, 1, 2), 0.0);
    assertEquals(0.5, pD.getValue(2, 1, 2, 1), 0.0);

  }

}
