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

package br.ufmg.dees.insane.solution.jintegral;

import br.ufmg.dees.insane.model.parser.FemParser;

/**
 * A class representing a J integral calculation for LEFM crack propagation
 * process.
 * 
 * @author Mohammad Malekan, Samuel Penna, Felicio Barros, Roque Pitangueira
 * @since June 2016
 */
public class JIntegral {

  FemParser femParser;

  /**
   * jIntegralCalculator method.
   * @return jIntegral
   */
  public double jintegralCalculator() {
    double jIntegral = 10;

    // for (int i = 0; i < JpathPoints.getNodesOnOuterPoly().size(); i++) {
    // double[] point = {JpathPoints.getNodesOnOuterPoly().get(i).get(1),
    // JpathPoints.getNodesOnOuterPoly().get(i).get(2)};
    //// J_integral += ;
    // }
    return jIntegral;
  }

  public FemParser getFemParser() {
    return femParser;
  }

  public void setFemParser(FemParser femParser) {
    this.femParser = femParser;
  }
  
}