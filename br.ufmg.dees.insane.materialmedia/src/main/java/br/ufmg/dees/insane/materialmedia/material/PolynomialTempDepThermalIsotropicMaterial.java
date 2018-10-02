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

import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.HeatTransferConstitutiveModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * A class representing non linear thermal materials.
 * @author Guilherme Botelho, Rodrigo Peixoto, Roque Pitangueira
 * @since Jan 2018.
 */
public class PolynomialTempDepThermalIsotropicMaterial extends PolynomialTempDepMaterial {

  private static final long serialVersionUID = 1L;

  
  /**
   * The constructor of this class.
   */
  public PolynomialTempDepThermalIsotropicMaterial() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
  }
  
  /**
   * Returns the matrix containing the secant properties of this material.
   * @param temperature The temperature on which the properties will be evaluated.
   * @return A IMatrix object containing the material secant properties at the informed temperature.
   */
  public IMatrix getPs() {
    setPropertiesAtTemperature();
    return material.getPs();    
  }
  
  /**
   * Returns the matrix containing the tangent properties of this material.
   * @param temperature The temperature on which the properties will be evaluated.
   * @return A IMatrix object containing the material tangent properties at the informed temperature.
   */
  public IMatrix getPt() {
    setDerivedPropertiesAtTemperature();
    return material.getPt();
  }

  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
    al.add(new HeatTransferConstitutiveModel());
    return al;
  }
  
  /**
   * isCombinable.
   * @param a cm
   * @return true or false
   */
  public boolean isCombinable(ConstitutiveModel a) {
    if (a instanceof HeatTransferConstitutiveModel) {
      return true;
    } else {    
      return false;
    }
  }

  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    if (constModel instanceof HeatTransferConstitutiveModel) {
      return true;
    } else {
      return false;
    }
  }

  @Override
  public HashMap<String, Double> getMaterialValues(AnalysisModel am) {
    setPropertiesAtTemperature();
    return super.getMaterialValues(am);
  }
  
  
  
}