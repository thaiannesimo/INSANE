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
 * An interface defining a Fatigue crack growth Life Cycle Estimation Law.
 * @author Mohammad Malekan
 * @since June 2020
 */
public interface FatigueLaw {

  /**
   * Returns fatigue law type
   * @return fatigue law type
   */
  public String getFatigueLawType();

  /**
   * Sets fatigue law type.
   * @param lawType fatigue law type
   */
  public void setFatigueLawType(String lawType);
  
  /**
   * Returns C parameter
   * @return C parameter
   */
  public double getParameterC();
  
  /**
   * Sets C parameter
   * @param paramC C parameter
   */
  public void setParameterC(double paramC);
  
  /**
   * Returns M parameter
   * @return M parameter
   */
  public double getParameterM();
  
  /**
   * Sets M parameter
   * @param paramM M parameter
   */
  public void setParameterM(double paramM);

  /**
   * Returns deltaKthreshold
   * @return deltaKthreshold
   */
  public double getDeltaKthreshold();

  /**
   * Sets deltaKthreshold
   * @param deltaKthreshold
   */
  public void setDeltaKthreshold(double deltaKthreshold);
  
  /**
   * Returns load ratio
   * @return loadRatio
   */
  public double getLoadRatio();

  /**
   * Sets loadRatio
   * @param loadRatio
   */
  public void setLoadRatio(double loadRatio);
  
}
