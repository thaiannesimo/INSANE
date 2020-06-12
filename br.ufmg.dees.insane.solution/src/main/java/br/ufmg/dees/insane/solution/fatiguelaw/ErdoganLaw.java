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
package br.ufmg.dees.insane.solution.fatiguelaw;

/**
 * A class representing the Erdogan/Ratwani's Law for fatigue crack growth life cycle estimation.
 * @author Mohammad Malekan
 * @since June 2020
 */
public class ErdoganLaw implements FatigueLaw {
  
  private String fatigueLaw; //fatigue life estimation law type
  private double paramC;
  private double paramM;
  private double deltaKthreshold;
  private double paramQ;
  private double loadRatio;
  private double paramBeta;

  @Override
  public String getFatigueLawType() {
    return this.fatigueLaw;
  }

  @Override
  public void setFatigueLawType(String lawType) {
    this.fatigueLaw = lawType;
  }

  @Override
  public double getParameterC() {
    return this.paramC;
  }

  @Override
  public void setParameterC(double paramC) {
    this.paramC = paramC;
  }

  @Override
  public double getParameterM() {
    return this.paramM;
  }

  @Override
  public void setParameterM(double paramM) {
    this.paramM = paramM;
  }
  
  public double getParameterQ() {
    return this.paramQ;
  }

  public void setParameterQ(double paramQ) {
    this.paramQ = paramQ;
  }
  
  @Override
  public double getDeltaKthreshold() {
    return deltaKthreshold;
  }

  @Override
  public void setDeltaKthreshold(double deltaKthreshold) {
    this.deltaKthreshold = deltaKthreshold;
  }

  @Override
  public double getLoadRatio() {
    return loadRatio;
  }

  @Override
  public void setLoadRatio(double loadRatio) {
    this.loadRatio = loadRatio;
  }
  
  public double getParameterBeta() {
    return paramBeta;
  }

  public void setParameterBeta() {
    this.paramBeta = (1 + this.loadRatio) / (1 - this.loadRatio);
  }

}
