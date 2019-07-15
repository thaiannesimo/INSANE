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
 * The class {@link TestWendland2d3dC2} represents a unit test for the 
 * class {@link Wendland2d3dC2}.
 * @author Lapo Gori
 * @since january 2018
 *
 */
public class TestWendland2d3dC2 {

  private RadialFunction radialFunction;
  private double radius;
  private final double toll = 1E-14;
  
  /**
   * Setup.
   * @throws Exception e
   */
  @Before
  public void setUp() throws Exception {
    this.radialFunction = new Wendland2d3dC2();
    ((UnitaryRadius) this.radialFunction).setSupportSize(2.5);
    this.radius = 1.42536258954560E-01;
  }

  @Test
  public void testGetRadialFunction() {
    assertEquals(9.7104406045844700E-01, this.radialFunction.getRadialFunction(this.radius), toll);
  }

  @Test
  public void testGetDerivedRadialFunction() {
    assertEquals(-3.8246383347189400E-01, this.radialFunction.getDerivedRadialFunction(this.radius), toll);
  }

}
