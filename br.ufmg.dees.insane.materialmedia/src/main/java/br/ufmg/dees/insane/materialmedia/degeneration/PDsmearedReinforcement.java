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

package br.ufmg.dees.insane.materialmedia.degeneration;

import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Plane;
import br.ufmg.dees.insane.materialmedia.material.Material;

/**
 * A class representing a smeared reinforcement whose properties are given by the user.
 * 
 * @author Pamela Nogueira, Leandro Lopes and Roque Pitangueira
 * @since 09 October 2019
 */
public class PDsmearedReinforcement extends PrescribedDegeneration implements java.io.Serializable {

  private static final long serialVersionUID = 1L;
  private Material matMatrix;
  private Material matReinforcement;

  /** Constructs a Prescribed Degeneration. */
  public PDsmearedReinforcement() { 
    super.setDegenerationValues(new HashMap<String, Double>(3));
    super.setDegenerationValues(Degeneration.REINFOR_RATE, 1.5e-3); 
    super.setDegenerationValues(Degeneration.REINFOR_ANGLE, 0.0);
    super.setDegenerationValues(Degeneration.THICKNESS, 1.0);
    super.setHeight(0.0);
    super.setThickness(1.0);
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    
    if (am instanceof Plane) {
      return true;      
    } else {
      return false;
    }
    
  }

  @Override
  public HashMap<String, Double> getDegenerationValues(AnalysisModel am) {
    HashMap<String, Double> degenerationValues = new HashMap<String, Double>();
    degenerationValues.put(Degeneration.REINFOR_RATE, super.getDegenerationValues().get(Degeneration.REINFOR_RATE));
    degenerationValues.put(Degeneration.REINFOR_ANGLE, super.getDegenerationValues().get(Degeneration.REINFOR_ANGLE));
    degenerationValues.put(Degeneration.THICKNESS, super.getDegenerationValues().get(Degeneration.THICKNESS));
    
    return degenerationValues;
  }

  /**
   * @return the matrix material
   */
  public Material getMatMatrix() {
    return matMatrix;
  }

  /**
   * Modify the matrix material
   * @param matMatrix
   */
  public void setMatMatrix(Material matMatrix) {
    this.matMatrix = matMatrix;
  }

  /**
   * @return the reinforcement material
   */
  public Material getMatReinforcement() {
    return matReinforcement;
  }

  /**
   * Modify the reinforcement material
   * @param matReinforcement
   */
  public void setMatReinforcement(Material matReinforcement) {
    this.matReinforcement = matReinforcement;
  }

}
