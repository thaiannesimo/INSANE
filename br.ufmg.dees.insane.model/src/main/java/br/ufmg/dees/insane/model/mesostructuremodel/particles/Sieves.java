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

package br.ufmg.dees.insane.model.mesostructuremodel.particles;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Class with the ABNT sieve series (in centimeters).
 * 
 * @author Humberto Monteiro
 *
 */
public class Sieves {
  

  /**
   * Returns the ABNT normal sieve serie (in centimeters). 
   * 
   * @return normalSieveSerie List containing the sizes.
   */
  public static ArrayList<Double> getNormalSieveSerie() {
    Double[] sieves = {7.50, 3.75, 1.90, 0.95, 0.475, 0.236, 0.118, 0.060, 0.030, 0.015};
    ArrayList<Double> normalSieveSerie =  new ArrayList<>(Arrays.asList(sieves));
    return normalSieveSerie;
  }
  
  /**
   * Returns the ABNT intermidiate sieve serie (in centimeters). 
   * 
   * @return intermidiateSieveSerie List containing the sizes.
   */
  public static ArrayList<Double> getIntermidiateSieveSerie() {
    Double[] sieves = {6.30, 5.00, 3.15, 2.50, 1.25, 0.63};
    ArrayList<Double> intermidiateSieveSerie =  new ArrayList<>(Arrays.asList(sieves));
    return intermidiateSieveSerie;
  }

  /**
   * Returns the ABNT complete sieve serie (in centimeters). 
   * 
   * @return completeSieveSerie List containing the sizes.
   */
  public static ArrayList<Double> getCompleteSieveSerie() {
    Double[] sieves = {7.50, 6.30, 5.00, 3.75, 3.15, 2.50, 1.90, 1.25, 0.90, 0.63, 
        0.475, 0.236, 0.118, 0.060, 0.030, 0.015};
    ArrayList<Double> completeSieveSerie =  new ArrayList<>(Arrays.asList(sieves));
    return completeSieveSerie;
  }

}
