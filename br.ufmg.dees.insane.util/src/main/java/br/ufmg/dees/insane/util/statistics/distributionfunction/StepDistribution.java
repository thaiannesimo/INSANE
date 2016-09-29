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

package br.ufmg.dees.insane.util.statistics.distributionfunction;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.HashMap;

/**
 * A class representing alpha function of a nonlocal analysis.
 * 
 * @author Samuel Silva Penna
 * @since October 2010 (11/10/2010)
 */
public class StepDistribution extends DistributionFunction {

  /**
   * The constructor of this class..
   */
  public StepDistribution() {

  }

  public StepDistribution(double dimL, double constant) {
    this.setDiml(dimL);
    this.setConstant(constant);
  }

  /**
   * The method returns the alpha value.
   * 
   * @param point
   *          the parameter distance from the "origin" point.
   * @return the alhpa value.
   */
  public double getValue(IPoint3d point) {
    int division = (int) this.getConstant();
    double diml = this.getDimL();
    double dist = point.distance(this.getOrigin());
    double inc = diml / division;
    double unit = 1.0 / division;
    double alpha = 0.0;
    for (int i = 0; i < division; i++) {
      double min = inc * i;
      double max = inc * (i + 1);
      if (max > diml) {
        max = diml;
      }
      if (dist >= min && dist < max) {
        alpha = 1.0 - unit * i;
        break;
      }
    }
    if (dist > diml) {
      alpha = 0.0;
    }
    return alpha;
  }

  @Override
  public HashMap<String, Double> getParametersMap() {
    HashMap<String, Double> parametersMap = new HashMap<String, Double>();
    parametersMap.put(DistributionFunction.L, this.getDimL());
    parametersMap.put(DistributionFunction.K, this.getConstant());
    return parametersMap;
  }

  @Override
  public void setParameters(Double[] parameters) {
    this.setConstant(parameters[0]);
    this.setDiml(parameters[1]);
    System.out.println(this.getClass().getSimpleName());
    System.out.println(" a constante é " + parameters[0]);
    System.out.println(" o L  é " + parameters[1]);

  }
}
