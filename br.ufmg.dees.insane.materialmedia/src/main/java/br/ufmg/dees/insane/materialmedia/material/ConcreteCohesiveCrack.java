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
import br.ufmg.dees.insane.analysismodel.MicromorphicMedia;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * ConcreteCohesiveCrack.
 * @author Kelson Wolff
 */
public class ConcreteCohesiveCrack extends LinearElasticIsotropic {

  private static final long serialVersionUID = 1L;

  /**
   * The fracture energy parameter for this material.
   */
  public static final String FRACTURE_ENERGY = "Gf";

  /**
   * The tensile strength for this material.
   */
  public static final String TENSILE_STRENGTH = "Ft";

  /**
   * The initial crack shear stiffness for this material.
   */
  public static final String INITIAL_CRACK_SHEAR_STIFFNESS = "dinit";
  
  /**
   * The intermediate crack shear stiffness for this material.
   */
  public static final String INTERMEDIATE_CRACK_SHEAR_STIFFNESS = "dkappa1";
  
  /**
   * The critical opening for this material.
   */
  public static final String CRITICAL_OPENING = "wc";

  private List<Double> kapaList;

  private double maxKapa;

  /**
   * Constructor.
   */
  public ConcreteCohesiveCrack() {
    String label = ConcreteCohesiveCrack.class.getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(8));
    this.kapaList = new ArrayList<Double>();
    this.maxKapa = 0.0;
  }
  
  /**
   * Constructor.
   * @param elast E
   * @param shearmod G
   * @param ni v
   * @param gf fracture energy
   * @param ft resitence limit
   * @param dint Initial Crack Shear Stiffness
   * @param dkappa1 Intermediate Crack Shear Stiffness
   */
  public ConcreteCohesiveCrack (double elast, double shearmod, double ni, double gf, double ft, double dint, double dkappa1, double wc) {
    // super(elast, shearmod, ni);
    this.setMaterialValues(ConcreteCohesiveCrack.ELASTICITY, elast);
    this.setMaterialValues(ConcreteCohesiveCrack.SHEAR_MODULUS, shearmod);
    this.setMaterialValues(ConcreteCohesiveCrack.POISSON, ni);
    this.setMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY, gf);
    this.setMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH, ft);
    this.setMaterialValues(ConcreteCohesiveCrack.INITIAL_CRACK_SHEAR_STIFFNESS, dint);
    this.setMaterialValues(ConcreteCohesiveCrack.INTERMEDIATE_CRACK_SHEAR_STIFFNESS, dkappa1);
    this.setMaterialValues(ConcreteCohesiveCrack.CRITICAL_OPENING, wc);
    this.setLabel("ConcreteCohesiveCrack");
  }

  /**
   * Constructor.
   * @param elast E
   * @param shearmod G
   * @param ni v
   * @param gf fracture energy
   * @param ft resitence limit
   * @param dint Initial Crack Shear Stiffness
   */
  public ConcreteCohesiveCrack(double elast, double shearmod, double ni, double gf, double ft, double dint) {
    // super(elast, shearmod, ni);
    this.setMaterialValues(ConcreteCohesiveCrack.ELASTICITY, elast);
    this.setMaterialValues(ConcreteCohesiveCrack.SHEAR_MODULUS, shearmod);
    this.setMaterialValues(ConcreteCohesiveCrack.POISSON, ni);
    this.setMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY, gf);
    this.setMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH, ft);
    this.setMaterialValues(ConcreteCohesiveCrack.INITIAL_CRACK_SHEAR_STIFFNESS, dint);
    this.setLabel("ConcreteCohesiveCrack");
  }

  /**
   * The constructor of this class.
   * @param elast E
   * @param shearmod G
   * @param ni v
   * @param thermalcoeff alpha
   * @param gf Gf
   * @param ft resistence limit
   * @param dint Initial Crack Shear Stiffness
   * @param dkappa1 Intermediate Crack Shear Stiffness
   */
  public ConcreteCohesiveCrack(double elast, double shearmod, double ni, double thermalcoeff, double gf, double ft, double dint, double dkappa1, double wc) {
    // super(elast, shearmod, ni, thermalcoeff);
    this.setMaterialValues(ConcreteCohesiveCrack.ELASTICITY, elast);
    this.setMaterialValues(ConcreteCohesiveCrack.SHEAR_MODULUS, shearmod);
    this.setMaterialValues(ConcreteCohesiveCrack.POISSON, ni);
    this.setMaterialValues(ConcreteCohesiveCrack.THERMAL_COEFF, thermalcoeff);
    this.setMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY, gf);
    this.setMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH, ft);
    this.setMaterialValues(ConcreteCohesiveCrack.INITIAL_CRACK_SHEAR_STIFFNESS, dint);
    this.setMaterialValues(ConcreteCohesiveCrack.INTERMEDIATE_CRACK_SHEAR_STIFFNESS, dkappa1);
    this.setMaterialValues(ConcreteCohesiveCrack.CRITICAL_OPENING, wc);
    this.setLabel("ConcreteCohesiveCrack");
  }

  /**
   * The constructor of this class.
   * @param elast Elasticity
   * @param ni Poisson
   * @param gf Fracture Energy
   * @param ft Tensile Strength
   * @param dint Initial Crack Shear Stiffness
   */
  public ConcreteCohesiveCrack(double elast, double ni, double gf, double ft, double dint) {
    this.setMaterialValues(ConcreteCohesiveCrack.ELASTICITY, elast);
    this.setMaterialValues(ConcreteCohesiveCrack.POISSON, ni);
    this.setMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY, gf);
    this.setMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH, ft);
    this.setMaterialValues(ConcreteCohesiveCrack.INITIAL_CRACK_SHEAR_STIFFNESS, dint);
    this.setLabel("ConcreteCohesiveCrack");
  }

  /**
   * getKapaList.
   * @param i index
   * @return value
   */
  public double getKapaList(int i) {
    return this.kapaList.get(i);
  }

  /**
   * Returns the kapaList.
   * @return the kapaList
   */
  public List<Double> getKapaList() {
    return kapaList;
  }

  /**
   * setKapaList.
   * @param i index
   * @param kapa value
   */
  public void setKapaList(int i, double kapa) {
    this.kapaList.add(i, kapa);
  }

  /**
   * Returns the maxKapa.
   * @return the maxKapa
   */
  public double getMaxKapa() {
    return maxKapa;
  }

  /**
   * Sets the maxKapa.
   * @param maxKapa the maxKapa to set
   */
  public void setMaxKapa(double maxKapa) {
    this.maxKapa = maxKapa;
  }

  @Override
  public HashMap<String, Double> getMaterialValues(AnalysisModel am) {
    return super.getMaterialValues();
  }
  
  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
    al.add(new LinearElasticConstModel());
    return al;
  }

  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    if (constModel instanceof LinearElasticConstModel && !(am instanceof MicromorphicMedia)) {
      return true;
    }
    return false;
  }

}