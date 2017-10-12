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
 * A unitary test for the class representing an exponential radial function.
 * 
 * @author Lapo Gori
 * @since october 2017
 *
 */
public class ExponentialRfTest {

  private double radius;
  private RadialFunction rf;
  
  @Before
  public void setUp() throws Exception {
    this.radius = 2.0;
    this.rf = new ExponentialRf(0.01);
  }

  @Test
  public void testGetRadialFunction() {
    double radialFunction = this.rf.getRadialFunction(radius);
    assertEquals(0.960789, radialFunction, 0.000001);
  }

  @Test
  public void testGetDerivedRadialFunction() {
    double radialFuncDer = this.rf.getDerivedRadialFunction(radius);
    assertEquals(-0.038432, radialFuncDer, 0.000001);
  }

}
