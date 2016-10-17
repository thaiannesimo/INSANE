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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.HeatTransferAM;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearHeatTransferConstitutiveModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * ThermalMaterial class.
 * 
 */
public class ThermalIsotropicMaterial extends Material implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * The constructor of this class.
   */
  public ThermalIsotropicMaterial() {
    this.setLabel("Thermal");
    this.setMaterialValues(new HashMap<String, Double>(4));
    double conductivity = 1.0;
    double density = 1.0;
    double specificHeat = 1.0;
    double emissivity = 1.0;

    this.setMaterialValues(Material.CONDUCTIVITY, conductivity);
    this.setMaterialValues(Material.DENSITY, density);
    this.setMaterialValues(Material.SPECIFC_HEAT, specificHeat);
    this.setMaterialValues(Material.EMISSIVITY, emissivity);
  }

  /**
   * The complete constructor of this class.
   */
  public ThermalIsotropicMaterial(double conductivity, double density, double specificHeat, double emissivity) {
    this.setLabel("Thermal");
    this.setMaterialValues(new HashMap<String, Double>(4));
    this.setMaterialValues(Material.CONDUCTIVITY, conductivity);
    this.setMaterialValues(Material.DENSITY, density);
    this.setMaterialValues(Material.SPECIFC_HEAT, specificHeat);
    this.setMaterialValues(Material.EMISSIVITY, emissivity);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getPt(IMatrix e) {
    return this.getPt();
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getPs(IMatrix e) {
    return this.getPt();
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.material.Material#getConstitutiveModels()
   * @return list.
   */
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
    al.add(new LinearHeatTransferConstitutiveModel());
    return al;
  }

  /**
   * @param a cm
   * @return true or false
   */
  public boolean isCombinable(ConstitutiveModel a) {
    if (a instanceof LinearElasticConstModel) {
      return true;
    } else if (a instanceof LinearHeatTransferConstitutiveModel) {
      return true;
    }
    return false;
  }

  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    if (constModel instanceof LinearElasticConstModel) {
      return true;
    } else if (constModel instanceof LinearHeatTransferConstitutiveModel) {
      return true;
    }
    return false;
  }

  public HashMap<String, Double> getMaterialValues(AnalysisModel am) {
    HashMap<String, Double> materialValues = new HashMap<String, Double>();
    if (am instanceof HeatTransferAM) {
      materialValues.put(Material.CONDUCTIVITY, this.getMaterialValues(Material.CONDUCTIVITY));
    } else {
      materialValues = this.getMaterialValues();
    }
    return materialValues;
  }

  public IMatrix getPt() {
    double conductivity = 0;
    if (this.getMaterialValues().containsKey(Material.CONDUCTIVITY)) {
      conductivity = this.getMaterialValues(Material.CONDUCTIVITY);
    }
    IMatrix pt = new IMatrix(3, 3);
    pt.setElement(0, 0, conductivity);
    pt.setElement(0, 1, 0);
    pt.setElement(0, 2, 0);
    pt.setElement(1, 0, 0);
    pt.setElement(1, 1, conductivity);
    pt.setElement(1, 2, 0);
    pt.setElement(2, 0, 0);
    pt.setElement(2, 1, 0);
    pt.setElement(2, 2, conductivity);
    return pt;
  }

}
