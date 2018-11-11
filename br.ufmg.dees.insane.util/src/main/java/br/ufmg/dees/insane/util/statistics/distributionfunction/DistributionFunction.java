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

import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing alpha function of a nonlocal analysis.
 * 
 * @author Samuel Silva Penna
 * @since October 2010 (11/10/2010)
 */
public abstract class DistributionFunction {

  private IPoint3d origin;
  private double diml;
  private double constant;

  /** 
   * Chave relativa ao valor do raio de influencia da funcao.
   */
  public static final String L = "L";

  /** 
   * Chave relativa ao valor da constante que muda a suavidade da curva. 
   */
  public static final String K = "K";

  /**
   * The method returns the alpha value.
   * 
   * @param dist
   *          the parameter distance from the "origin" point.
   * @return the alhpa value.
   */
  public abstract double getValue(IPoint3d dist);

  /**
   * Return the IPoint3d.
   * 
   * @return the origin the IPoint3d.
   */
  public IPoint3d getOrigin() {
    return origin;
  }

  /**
   * Set the IPoint3d to origin.
   * 
   * @param origin
   *          the origin to set
   */
  public void setOrigin(IPoint3d origin) {
    this.origin = origin;
  }

  /**
   * Return the double.
   * 
   * @return the diml the double.
   */
  public double getDimL() {
    return diml;
  }

  /**
   * Set the double to diml.
   * 
   * @param diml
   *          the diml to set
   */
  public void setDiml(double diml) {
    this.diml = diml;
  }

  /**
   * Return the double.
   * 
   * @return the cstk the double.
   */
  public double getConstant() {
    return constant;
  }

  /**
   * Set the double to cstk.
   * 
   * @param cstk
   *          the cstk to set
   */
  public void setConstant(double cstk) {
    this.constant = cstk;
  }

  public abstract HashMap<String, Double> getParametersMap();

  public abstract void setParameters(Double[] parameters);

  /**
   * Generates a list of the functions model.
   */
  public static ArrayList<DistributionFunction> getInstanciables() {
    ArrayList<DistributionFunction> functionsList = new ArrayList<DistributionFunction>();
    functionsList.add(new GaussianDistribution(0.0, 1.0));
    functionsList.add(new BellDistribution(0.0, 1.0));
    functionsList.add(new ConstantDistribution(0.0, 1.0));
    functionsList.add(new LinearDistribution(0.0));
    functionsList.add(new StepDistribution(0.0, 1.0));
    return functionsList;
  }

  /**
   * Returns the ArrayfunctionsName.
   * @return the ArrayfunctionsName
   */
  public static String[] getArrayfunctionsName() {
    String[] functionslabel = new String[5];
    functionslabel[0] = "BellDistribution";
    functionslabel[1] = "ConstantDistribution";
    functionslabel[2] = "GaussianDistribution";
    functionslabel[3] = "StepDistribution";
    functionslabel[4] = "LinearDistribution";
    return functionslabel;
  }

  /**
   * Returns the name of instance.
   * @param label the instance label
   * @return the name of instance
   */
  public static Object getNameOfInstance(String label) {

    // TODO Auto-generated method stub
    return null;
  }

}
