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

package br.ufmg.dees.insane.materialmedia.material;

import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

/**
 * Specify the minimum requirements for temperature dependent materials.
 * @author Guilherme Botelho, Rodrigo Peixoto, Roque Pitangueira
 * @since July 2018
 *
 */
public interface TemperatureDependable {   
    
  /**
   * Set the temperature at which the physical properties should be evaluated. 
   * @param temperature The temperature at which the physical properties should be evaluated
   */
  void setTemperature(double temperature);
  
  /**
   * Get the temperature at which the physical properties should be evaluated. 
   */
  double getTemperature();
  
  /**
   * Get the maximum integration order of the functions that describes 
   */
  int getTemperatureDependenceIntegrationOrder();

  

  
  
}