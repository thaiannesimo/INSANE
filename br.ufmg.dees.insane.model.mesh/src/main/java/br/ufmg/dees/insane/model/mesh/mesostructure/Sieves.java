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

package br.ufmg.dees.insane.model.mesh.mesostructure;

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
   * Returns the ABNT normal sieve serie (in mm). 
   * 
   * @return normalSieveSerie List containing the sizes.
   */
  public static ArrayList<Double> getNormalSieveSerie() {
    Double[] sieves = {75.0, 37.5, 19.0, 9.5, 4.75, 2.36, 1.18, 0.60, 0.30, 0.15};
    ArrayList<Double> normalSieveSerie =  new ArrayList<>(Arrays.asList(sieves));
    return normalSieveSerie;
  }
  
  /**
   * Returns the ABNT intermidiate sieve serie (in mm). 
   * 
   * @return intermidiateSieveSerie List containing the sizes.
   */
  public static ArrayList<Double> getIntermidiateSieveSerie() {
    Double[] sieves = {63.0, 50.0, 31.5, 25.0, 12.5, 6.3};
    ArrayList<Double> intermidiateSieveSerie =  new ArrayList<>(Arrays.asList(sieves));
    return intermidiateSieveSerie;
  }

  /**
   * Returns the ABNT complete sieve serie (in mm). 
   * 
   * @return completeSieveSerie List containing the sizes.
   */
  public static ArrayList<Double> getCompleteSieveSerie() {
    Double[] sieves = {75.0, 63.0, 50.0, 37.5, 31.5, 25.0, 19.0, 12.5, 9.5, 6.3, 
        4.75, 2.36, 1.18, 0.60, 0.30, 0.15};
    ArrayList<Double> completeSieveSerie =  new ArrayList<>(Arrays.asList(sieves));
    return completeSieveSerie;
  }

}
