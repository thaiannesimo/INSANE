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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * A class representing a combined material (concrete and smeared reinforcement).
 *
 * @author Pamela Nogueira, Leandro Lopes and Roque Pitangueira
 * @since 30/09/2019
 * @version September, 2019
 */
public class CombinedMaterial extends Material {
  
  private Material mSteel;
  private Material mConcrete;
  private IMatrix eigenVectors;
  private double reinforRate;

  private static final long serialVersionUID = 1L;
  
  
  /**
   * Class constructor
   */
  public CombinedMaterial() {
    
  }
  

  /**
   * @return the steel material
   */
  public Material getmSteel() {
    return mSteel;
  }

  /**
   * Modify the reinforcement material 
   * @param mSteel the material for the reinforcement to set
   */
  public void setmSteel(Material mSteel) {
    this.mSteel = mSteel;
  }

  /**
   * @return the concrete material
   */
  public Material getmConcrete() {
    return mConcrete;
  }

  /**
   * Modify the matrix material
   * @param mConcrete the material for the concrete to set
   */
  public void setmConcrete(Material mConcrete) {
    this.mConcrete = mConcrete;
  }

  /**
   * @return the eigenvectors that define the orientation of the reinforcement
   */
  public IMatrix getEigenVectors() {
    return eigenVectors;
  }

  /**
   * Modify the eigenvectors that define the orientation of the reinforcement
   * @param eigenVectors 
   */
  public void setEigenVectors(IMatrix eigenVectors) {
    this.eigenVectors = eigenVectors;
  }

  /**
   * @return the reinforcement rate
   */
  public double getReinforRate() {
    return reinforRate;
  }

  /**
   * Modify the reinforcement rate
   * @param reinforRate the reinforcement rate to set
   */
  public void setReinforRate(double reinforRate) {
    this.reinforRate = reinforRate;
  }


  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    // TODO Auto-generated method stub
    return null;
  }


  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    // TODO Auto-generated method stub
    return false;
  }


  public IMatrix getPt() {
   return null;
  }
  


  
  






 

}
