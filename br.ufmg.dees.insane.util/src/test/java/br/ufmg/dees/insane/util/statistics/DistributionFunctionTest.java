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

package br.ufmg.dees.insane.util.statistics;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.statistics.distributionfunction.BellDistribution;
import br.ufmg.dees.insane.util.statistics.distributionfunction.GaussianDistribution;
import br.ufmg.dees.insane.util.statistics.distributionfunction.LinearDistribution;
import br.ufmg.dees.insane.util.statistics.distributionfunction.StepDistribution;

import junit.framework.TestCase;

/**
 * A class to test the alpha distribution function.
 * 
 * @author Samuel Silva Penna
 * @since October 2010 (11/10/2010)
 */
public class DistributionFunctionTest extends TestCase {

  @Override
  protected void setUp() throws Exception {
    super.setUp();
  }

  /**
   * testGaussianDistribution.
   * @throws Exception exception.
   */
  public void testGaussianDistribution() throws Exception {
    GaussianDistribution gd = new GaussianDistribution();

    // Unidimensional case
    gd.setConstant(Math.sqrt(Math.PI));
    gd.setDiml(10.0);
    gd.setOrigin(new IPoint3d(3.2, 0.0, 0.0));

    double gd1 = gd.getValue(new IPoint3d(3.2, 0.0, 0.0));
    assertEquals("error", 1.00000000, gd1, 0.00000001);
    
    double gd2 = gd.getValue(new IPoint3d(5.4, 0.0, 0.0));
    assertEquals("error", 0.85894268, gd2, 0.00000001);
    
    double gd3 = gd.getValue(new IPoint3d(9.1, 0.0, 0.0));
    assertEquals("error", 0.33501218, gd3, 0.00000001);
    
    double gd4 = gd.getValue(new IPoint3d(13.2, 0.0, 0.0));
    assertEquals("error", 0.04321392, gd4, 0.00000001);

    // Bidimensional case
    gd.setConstant(2.0);
    gd.setDiml(9.0);
    gd.setOrigin(new IPoint3d(0.54, 2.1, 0.0));

    gd1 = gd.getValue(new IPoint3d(3.2, 0.0, 0.0));
    gd2 = gd.getValue(new IPoint3d(5.4, 1.1, 0.0));
    gd3 = gd.getValue(new IPoint3d(7.1, 0.0, 0.0));
    gd4 = gd.getValue(new IPoint3d(0.2, 5.3, 0.0));

    assertEquals("error", 0.56711673, gd1, 0.00000001);
    assertEquals("error", 0.29647786, gd2, 0.00000001);
    assertEquals("error", 0.09604929, gd3, 0.00000001);
    assertEquals("error", 0.59966288, gd4, 0.00000001);

    // Tridimensional case
    gd.setConstant(Math.cbrt(6.0 * Math.sqrt(Math.PI)));
    gd.setDiml(100.0);
    gd.setOrigin(new IPoint3d(0.0, 0.0, 0.0));

    gd1 = gd.getValue(new IPoint3d(20.2, 15.0, 4.0));
    gd2 = gd.getValue(new IPoint3d(50.4, 16.1, 0.0));
    gd3 = gd.getValue(new IPoint3d(70.1, 0.0, 2.0));
    gd4 = gd.getValue(new IPoint3d(0.2, 5.3, 0.0));

    assertEquals("error", 0.73061095, gd1, 0.00000001);
    assertEquals("error", 0.25826513, gd2, 0.00000001);
    assertEquals("error", 0.09270455, gd3, 0.00000001);
    assertEquals("error", 0.98648851, gd4, 0.00000001);
  }

  /**
   * .
   * @throws Exception exception
   */
  public void testLinearDistribution() throws Exception {
    LinearDistribution ld = new LinearDistribution();

    // First case
    ld.setDiml(10.0);
    ld.setOrigin(new IPoint3d(3.2, 0.0, 0.0));

    double ld1 = ld.getValue(new IPoint3d(3.2, 0.0, 0.0));
    assertEquals("error", 1.00000000, ld1, 0.00000001);

    double ld2 = ld.getValue(new IPoint3d(5.4, 0.0, 0.0));
    assertEquals("error", 0.78000000, ld2, 0.00000001);
    
    double ld3 = ld.getValue(new IPoint3d(9.1, 0.0, 0.0));
    assertEquals("error", 0.41000000, ld3, 0.00000001);
    
    double ld4 = ld.getValue(new IPoint3d(13.2, 0.0, 0.0));
    assertEquals("error", 0.00000000, ld4, 0.00000001);

    // Second case
    ld.setDiml(9.0);
    ld.setOrigin(new IPoint3d(0.54, 2.1, 0.0));

    ld1 = ld.getValue(new IPoint3d(3.2, 0.0, 0.0));
    ld2 = ld.getValue(new IPoint3d(5.4, 1.1, 0.0));
    ld3 = ld.getValue(new IPoint3d(7.1, 0.0, 0.0));
    ld4 = ld.getValue(new IPoint3d(0.2, 5.3, 0.0));

    assertEquals("error", 0.62343987, ld1, 0.00000001);
    assertEquals("error", 0.44868731, ld2, 0.00000001);
    assertEquals("error", 0.23467428, ld3, 0.00000001);
    assertEquals("error", 0.64244313, ld4, 0.00000001);

    // Third case
    ld.setDiml(100.0);
    ld.setOrigin(new IPoint3d(0.0, 0.0, 0.0));

    ld1 = ld.getValue(new IPoint3d(20.2, 15.0, 4.0));
    ld2 = ld.getValue(new IPoint3d(50.4, 16.1, 0.0));
    ld3 = ld.getValue(new IPoint3d(70.1, 0.0, 2.0));
    ld4 = ld.getValue(new IPoint3d(0.2, 5.3, 0.0));

    assertEquals("error", 0.74523737, ld1, 0.00000001);
    assertEquals("error", 0.47090927, ld2, 0.00000001);
    assertEquals("error", 0.29871475, ld3, 0.00000001);
    assertEquals("error", 0.94696228, ld4, 0.00000001);
  }

  /**
   * .
   * @throws Exception exception
   */
  public void testStepDistribution() throws Exception {
    StepDistribution sd = new StepDistribution();

    // First case
    sd.setConstant(10);
    sd.setDiml(10.0);
    sd.setOrigin(new IPoint3d(3.2, 0.0, 0.0));

    double sd1 = sd.getValue(new IPoint3d(3.2, 0.0, 0.0));
    assertEquals("error", 1.00000000, sd1, 0.00000001);
    
    double sd2 = sd.getValue(new IPoint3d(5.4, 0.0, 0.0));
    assertEquals("error", 0.80000000, sd2, 0.00000001);
    
    double sd3 = sd.getValue(new IPoint3d(9.1, 0.0, 0.0));
    assertEquals("error", 0.50000000, sd3, 0.00000001);
    
    double sd4 = sd.getValue(new IPoint3d(13.2, 0.0, 0.0));
    assertEquals("error", 0.00000000, sd4, 0.00000001);

    // Second case
    sd.setConstant(4);
    sd.setDiml(9.0);
    sd.setOrigin(new IPoint3d(0.54, 2.1, 0.0));

    sd1 = sd.getValue(new IPoint3d(3.2, 0.0, 0.0));
    sd2 = sd.getValue(new IPoint3d(5.4, 1.1, 0.0));
    sd3 = sd.getValue(new IPoint3d(7.1, 0.0, 0.0));
    sd4 = sd.getValue(new IPoint3d(0.2, 5.3, 0.0));

    assertEquals("error", 0.75000000, sd1, 0.00000001);
    assertEquals("error", 0.50000000, sd2, 0.00000001);
    assertEquals("error", 0.25000000, sd3, 0.00000001);
    assertEquals("error", 0.75000000, sd4, 0.00000001);

    // Third case
    sd.setConstant(30);
    sd.setDiml(100.0);
    sd.setOrigin(new IPoint3d(0.0, 0.0, 0.0));

    sd1 = sd.getValue(new IPoint3d(20.2, 15.0, 4.0));
    sd2 = sd.getValue(new IPoint3d(50.4, 16.1, 0.0));
    sd3 = sd.getValue(new IPoint3d(70.1, 0.0, 2.0));
    sd4 = sd.getValue(new IPoint3d(0.2, 5.3, 0.0));

    assertEquals("error", 0.76666666, sd1, 0.00000001);
    assertEquals("error", 0.50000000, sd2, 0.00000001);
    assertEquals("error", 0.30000000, sd3, 0.00000001);
    assertEquals("error", 0.96666666, sd4, 0.00000001);
  }

  /**
   * .
   * @throws Exception exception
   */
  public void testBellDistribution() throws Exception {
//    BellDistribution bd = new BellDistribution();
//
//    // Unidimensional case
//    bd.setConstant(15.0 / 16.0);
//    bd.setDiml(10.0);
//    bd.setOrigin(new IPoint3d(3.2, 0.0, 0.0));
//
//    double bd1 = bd.getValue(new IPoint3d(3.2, 0.0, 0.0));
//    assertEquals("error", 1.00000000, bd1, 0.00000001);
//    
//    double bd2 = bd.getValue(new IPoint3d(5.4, 0.0, 0.0));
//    assertEquals("error", 0.89289564, bd2, 0.00000001);
//    
//    double bd3 = bd.getValue(new IPoint3d(9.1, 0.0, 0.0));
//    assertEquals("error", 0.36474299, bd3, 0.00000001);
//    
//    double bd4 = bd.getValue(new IPoint3d(13.2, 0.0, 0.0));
//    assertEquals("error", 0.01898272, bd4, 0.00000001);
//
//    // Bidimensional case
//    bd.setConstant(Math.cbrt(3.0 / 4.0));
//    bd.setDiml(9.0);
//    bd.setOrigin(new IPoint3d(0.54, 2.1, 0.0));
//
//    bd1 = bd.getValue(new IPoint3d(3.2, 0.0, 0.0));
//    bd2 = bd.getValue(new IPoint3d(5.4, 1.1, 0.0));
//    bd3 = bd.getValue(new IPoint3d(7.1, 0.0, 0.0));
//    bd4 = bd.getValue(new IPoint3d(0.2, 5.3, 0.0));
//
//    assertEquals("error", 0.68595586, bd1, 0.00000001);
//    assertEquals("error", 0.39916623, bd2, 0.00000001);
//    assertEquals("error", 0.08435921, bd3, 0.00000001);
//    assertEquals("error", 0.71423541, bd4, 0.00000001);
//
//    // Tridimensional case
//    bd.setConstant(Math.cbrt(105.0 / 192.0));
//    bd.setDiml(100.0);
//    bd.setOrigin(new IPoint3d(0.0, 0.0, 0.0));
//
//    bd1 = bd.getValue(new IPoint3d(20.2, 15.0, 4.0));
//    bd2 = bd.getValue(new IPoint3d(50.4, 16.1, 0.0));
//    bd3 = bd.getValue(new IPoint3d(70.1, 0.0, 2.0));
//    bd4 = bd.getValue(new IPoint3d(0.2, 5.3, 0.0));
//
//    assertEquals("error", 0.81531176, bd1, 0.00000001);
//    assertEquals("error", 0.33802330, bd2, 0.00000001);
//    assertEquals("error", 0.07000683, bd3, 0.00000001);
//    assertEquals("error", 0.99160489, bd4, 0.00000001);
  }

}
