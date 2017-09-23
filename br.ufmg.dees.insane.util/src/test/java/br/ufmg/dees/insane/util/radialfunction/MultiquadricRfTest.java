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

package br.ufmg.dees.insane.util.radialfunction;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

/**
 * A JUnite test for the class MultiquadricRf (multiquadric radial function).
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class MultiquadricRfTest {

  private double radius;
  private MultiquadricRf rf;

  @Before
  public void setUp() throws Exception {
    this.radius = 2.0;
    this.rf = new MultiquadricRf(1.0, 0.5);
  }

  @Test
  public void testGetRadialFunction() {
    double f = this.rf.getRadialFunction(this.radius);
    assertEquals(2.236068, f, 0.00001);
  }

  @Test
  public void testGetDerivedRadialFunction() {
    double df = this.rf.getDerivedRadialFunction(this.radius);
    assertEquals(0.894427, df, 0.00001);
  }

}
