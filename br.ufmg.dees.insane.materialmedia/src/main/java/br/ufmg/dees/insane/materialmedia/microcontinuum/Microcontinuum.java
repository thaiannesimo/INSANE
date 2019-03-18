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

package br.ufmg.dees.insane.materialmedia.microcontinuum;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing a microcontinuum (RVE) assigned to the material particle.
 * @author Leandro Lopes
 * @since 16/03/2019, last modified March 2019
 */
public abstract class Microcontinuum implements Serializable {

  private static final long serialVersionUID = 1L;
  
  /**
   * Assign a microcontinuum (RVE) to the material particles.
   * 
   * @param degenerations The material particles of an element.
   * @param geometry The geometry of the microcontinuum.
   */
  public static void assignMicrocontinuumToTheMaterialParticles(ArrayList<Degeneration> degenerations, String geometry) {
    
    if (geometry.equals(SquareMicrocontinuum.DESCRIPTION)) {
      for (int i = 0; i < degenerations.size(); i++) {
        degenerations.get(i).getRepresentation().setMicrocontinuum(new SquareMicrocontinuum(degenerations.get(i), 2));
      }
    }
    
  }
  
  /**
   * Returns a list with description of all instanciable microcontinuum.
   * 
   * @return A list with description of all instanciable microcontinuum.
   */
  public static ArrayList<String> getInstanciables() {
    ArrayList<String> instanciables = new ArrayList<String>();
    instanciables.add(SquareMicrocontinuum.DESCRIPTION);
    return instanciables;
  }

}
