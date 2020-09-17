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

package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * This class represents a filter of the constitutive model. It can be applied to select the correct characteristic of
 * the respective constitutive model.
 * @author Samuel Silva Penna
 */
public abstract class ConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * The default constructor.
   */
  public ConstitutiveModelFilter() {

  }

  /**
   * getConstitutiveMatrix.
   * @param am the analysis model.
   * @param mat the material.
   * @param cv the constitutive variables.
   * @return the constitutive matrix.
   */
  public IMatrix getConstitutiveMatrix(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }

  /**
   * getTangetOperatorMatrix.
   * @param am the analysis model.
   * @param mat the material.
   * @param cv the constitutive variables.
   * @return the constitutive matrix.
   */
  public IMatrix getTangetOperatorMatrix(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }
  
  /**
   * @param dgn current degeneration where data will be stored.
   * @param previousDegenerations the previous degenerations.
   */
  public abstract void getDegenerationAverageValues(Degeneration dgn, ArrayList<Degeneration> previousDegenerations);
  
  public abstract void extrapolate(Degeneration dgn, ArrayList<Degeneration> previousDegenerations);
}