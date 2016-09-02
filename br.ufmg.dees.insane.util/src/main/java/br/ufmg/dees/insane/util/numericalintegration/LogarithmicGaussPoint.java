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

package br.ufmg.dees.insane.util.numericalintegration;

/**
 * A class representing a Logarithmic Gauss Point.
 * 
 * @author Roque Pitangueira, Filipe Emanuel
 * @since June 2011
 */

public class LogarithmicGaussPoint extends IntegrationPoint {

  /**
   * The two dimensional array containing the POSSIBLE coordinates of this
   * LogarithmicGaussPoint.
   */
  private static final double[][] POINT_LOGARITHIMICGAUSS_COORDS = {

      // 1 point
      { 0.25 },
      // 2 points
      { 0.112008806166976, 0.602276908118738 },
      // 3 points
      { 0.063890793087325, 0.368997063715618, 0.766880303938942 },
      // 4 points
      { 0.041448480199383, 0.245274914320602, 0.556165453560278, 0.848982394532985 },
      // 5 points
      { 0.029134472151972, 0.173977213320897, 0.411702520284903, 0.677314174582818,
          0.894771361031010 },
      // 6 points
      { 0.021634005844117, 0.129583391154950, 0.314020449914765, 0.538657217351802,
          0.756915337377402, 0.922668851372120 },
      // 7 points
      { 0.016719355408259, 0.100185677915675, 0.246294246207929, 0.433463493257056,
          0.632350988047682, 0.811118626740230, 0.940848166743287 },
      // 8 points
      { 0.013320244160892, 0.079750429013895, 0.197871029326188, 0.354153994351909,
          0.529458575234917, 0.701814529939099, 0.849379320441106, 0.953326450056359 },
      // 9 points
      { 0.0108693360841755, 0.0649836663380079, 0.162229398023883, 0.293749903971675,
          0.446631881905468, 0.605481662776129, 0.754110137157164, 0.877265828835838,
          0.962250559410282 },
      // 10 points
      { 0.0090426309621997, 0.0539712662225006, 0.135311824639250, 0.247052416287159,
          0.380212539609332, 0.523792317971843, 0.665775205516424, 0.794190416011966,
          0.898161091219003, 0.968847988718633 },
      // 11 points
      { 0.0076439411746377, 0.0455418282565790, 0.114522297455124, 0.210378581227023,
          0.326695553221790, 0.455453246928638, 0.587648356357372, 0.713963850023046,
          0.825453217777127, 0.914193921640008, 0.973860256264123 },
      // 12 points
      { 0.0065487222790800, 0.0389468095604502, 0.098150263106005, 0.181138581590633,
          0.283220067667315, 0.398434435164983, 0.519952626779130, 0.640510916775482,
          0.752865011892611, 0.850240024421055, 0.926749682988251, 0.977756129778486 } };

  /**
   * The vector containing the product of POSSIBLE weights of this
   * LogarithmicGaussPoint.
   */
  private static final double[][] POINT_LOGARITHIMICGAUSS_WEIGHTS = {

      // weight for 1 point
      { 1. },
      // weights for 2 points
      { 0.718539319030384, 0.281460680969615 },
      // weights for 3 points
      { 0.513404552232363, 0.391980041201488, 0.094615406566148 },
      // weights for 4 points
      { 0.383464068145135, 0.386875317774762, 0.190435126950142, 0.039225487129960 },
      // weights for 5 points
      { 0.297893471782896, 0.349776226513224, 0.234488290044052, 0.098930459516636,
          0.018911552143195 },
      // weights for 6 points
      { 0.238763662578547, 0.308286573273946, 0.245317426563210, 0.142008756566476,
          0.055454622324886, 0.010168958692932 },
      // weights for 7 points
      { 0.196169389425248, 0.270302644247273, 0.239681873007687, 0.165775774810428,
          0.088943227137737, 0.033194304356457, 0.005932787015162 },
      // weights for 8 points
      { 0.164416604728002, 0.237525610023306, 0.226841984431919, 0.175754079006070,
          0.112924030246759, 0.057872210717782, 0.020979073742133, 0.003686407104028 },
      // weights for 9 points
      { 0.1400684387481339, 0.2097722052010308, 0.2114271498966010, 0.1771562339380667,
          0.1277992280331758, 0.07847890261203835, 0.03902250498417830, 0.01386729555074604,
          0.002408041036090773 },
      // weights for 10 points
      { 0.1209551319545700, 0.1863635425640733, 0.1956608732777627, 0.1735771421828997,
          0.1356956729954670, 0.09364675853784910, 0.05578772735275126, 0.02715981089692378,
          0.009515182604544420, 0.001638157633217673 },
      // weights for 11 points
      { 0.1056522560990997, 0.1665716806006314, 0.1805632182877528, 0.1672787367737502,
          0.1386970574017174, 0.10383343336507710, 0.06953669788988512, 0.04054160079499477,
          0.019435402495220130, 0.006737429326043388, 0.001152486965101561 },
      // weights for 12 points
      { 0.0931926914439300, 0.1497518275763289, 0.1665574543645730, 0.1596335594369941,
          0.1384248318647479, 0.11001657063605730, 0.07996182177673273, 0.05240695478097090,
          0.030071089000748630, 0.014249245402529160, 0.004899924710875609,
          0.000834029009809656 } };

  /** Constructs a Logarithmic Gauss point. */
  public LogarithmicGaussPoint() {
    this.setGaussCoords(POINT_LOGARITHIMICGAUSS_COORDS);
    this.setGaussWeights(POINT_LOGARITHIMICGAUSS_WEIGHTS);
  }

}
