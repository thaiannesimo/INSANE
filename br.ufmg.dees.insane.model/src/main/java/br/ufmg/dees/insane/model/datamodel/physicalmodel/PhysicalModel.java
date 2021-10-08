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

package br.ufmg.dees.insane.model.datamodel.physicalmodel;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.map.IHashMap;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;
import br.ufmg.dees.insane.util.values.ValuesSet;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a generic physical model, composed by 
 * a geometry and a set of attributes.
 * 
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class PhysicalModel {
  
  /**
   * The half-edge data structure representing the geometry 
   * of this physical model.
   */
  private IHashMap<String, HalfEdgeDataStructure> domainTopologies;
  
//  /**
//   * The half-edge data structure representing the geometry 
//   * of the boundary of this physical model.
//   */
//  private HalfEdgeDataStructure boundaryTopology;
  
  /**
   * The half-edge data structure representing the interfaces 
   * of this physical model.
   */
  private HalfEdgeDataStructure interfaces;
  
  /**
   * The list of loadings.
   */
  private final ArrayList<ValuesSet> loadings = new ArrayList<ValuesSet>();
  
  /**
   * The list of restraints.
   */
  private final  ArrayList<ValuesSet> restraints = new ArrayList<ValuesSet>();
  
  /** 
   * The list of load combinations.
   */
  private final ArrayList<LoadCombination> loadCombinations = new ArrayList<LoadCombination>();

  /**
   * The list of scalar functions.
   */
  private final ArrayList<ScalarFunction> scalarFunctions = new ArrayList<ScalarFunction>();
  
  /**
   * The list of degenerations.
   */
  private final ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();

  /**
   * The list of materials.
   */
  private final ArrayList<Material> materials = new ArrayList<Material>();

  /**
   * The list of constitutive models.
   */
  private final ArrayList<ConstitutiveModel> constitutiveModels = new ArrayList<ConstitutiveModel>();

  /**
   * Constructs an empty physical model.
   */
  public PhysicalModel() {
    
  }

  /**
   * Returns the half-edge data structure representing the 
   * geometry of this physical model.
   * @return the half-edge data structure representing the geometry of this physical model
   */
  public IHashMap<String, HalfEdgeDataStructure> getDomainTopologies() {
    return domainTopologies;
  }

  /**
   * Set the half-edge data structure representing the geometry of this physical model
   * @param heds the half-edge data structure to set
   */
  public void setDomainTopologies(IHashMap<String, HalfEdgeDataStructure> domainTopologies) {
    this.domainTopologies = domainTopologies;
  }

  /**
   * Returns the list of loadings.
   * @return the loadings
   */
  public ArrayList<ValuesSet> getLoadings() {
    return loadings;
  }
  
  /**
   * Add a loading to the list
   * @param values the loading to add
   */
  public void addLoading(ValuesSet values) {
    this.loadings.add(values);
  }

  /**
   * Returns the list of restraints.
   * @return the restraints
   */
  public ArrayList<ValuesSet> getRestraints() {
    return restraints;
  }
  
  /**
   * Add a set of restraints.
   * @param values the restraints to add
   */
  public void addRestraints(ValuesSet values) {
    this.restraints.add(values);
  }

  /**
   * Returns the list of load combinations.
   * @return the load combinations
   */
  public ArrayList<LoadCombination> getLoadCombinations() {
    return loadCombinations;
  }
  
  /**
   * Add a load combination to the list.
   * @param lc a load combination
   */
  public void addLoadCombination(LoadCombination lc) {
    this.loadCombinations.add(lc);
  }
  
  /**
   * Add a list of load combinations.
   * @param lcs a list of load combinations
   */
  public void addLoadCombinations(ArrayList<LoadCombination> lcs) {
    this.loadCombinations.addAll(lcs);
  }

  /**
   * Returns the list of scalar functions.
   * @return the scalar functions
   */
  public ArrayList<ScalarFunction> getScalarFunctions() {
    return scalarFunctions;
  }
  
  /**
   * Add a scalar function to the list.
   * @param sf a scalar function
   */
  public void addScalarFunction(ScalarFunction sf) {
    this.scalarFunctions.add(sf);
  }
  
  /**
   * Add a list of scalar functions.
   * @param sfs a list of scalar functions
   */
  public void addScalarFunctions(ArrayList<ScalarFunction> sfs) {
    this.scalarFunctions.addAll(sfs);
  }

  /**
   * Return the list of degenerations.
   * @return the list of degenerations
   */
  public ArrayList<Degeneration> getDegenerations() {
    return degenerations;
  }
  
  /**
   * Return the degeneration corresponding to the informed label.
   * @param label a label
   * @return the degeneration corresponding to the informed label
   */
  public Degeneration getDegeneration(String label) {
    ListIterator<Degeneration> dgs = this.getDegenerations().listIterator();
    while (dgs.hasNext()) {
      Degeneration dg = dgs.next();
      if (label.equals(dg.getLabel())) {
        return dg;
      }
    }
    return null;
  }
  
  /**
   * Add a degeneration to the list.
   * @param dg a degeneration
   */
  public void addDegeneration(Degeneration dg) {
    this.degenerations.add(dg);
  }
  
  /**
   * Add a list of degenerations to this physical model.
   * @param dgs a list of degenerations
   */
  public void addDegenerations(ArrayList<Degeneration> dgs) {
    this.degenerations.addAll(dgs);
  }

  /**
   * Return the list of materials.
   * @return the list of materials
   */
  public ArrayList<Material> getMaterials() {
    return materials;
  }
  
  /**
   * Returns the material that correspond to the informed label.
   * @param label a label
   * @return the material corresponding to the informed label
   */
  public Material getMaterial(String label) {
    ListIterator<Material> mats = this.getMaterials().listIterator();
    while (mats.hasNext()) {
      Material mat = mats.next();
      if (mat.getLabel().equals(label)) {
        return mat;
      }
    }
    return null;
  }
  
  /**
   * Add a material to the list.
   * @param mat a material
   */
  public void addMaterial(Material mat) {
    this.materials.add(mat);
  }

  /**
   * Add a list of materials to this physical model.
   * @param materials a list of materials
   */
  public void addMaterials(ArrayList<Material> materials) {
    this.materials.addAll(materials);
  }
  
  /**
   * Return the list of constitutive models.
   * @return the list of constitutive models
   */
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    return constitutiveModels;
  }
  
//  /**
//   * Return the constitutive model corresponding to the informed label.
//   * @param label a label
//   * @return the constitutive model corresponding to the informed label
//   */
//  public ConstitutiveModel getConstitutiveModel(String label) {
//    ListIterator<ConstitutiveModel> cms = this.getConstitutiveModels().listIterator();
//    while (cms.hasNext()) {
//      ConstitutiveModel cm = cms.next();
//      if (label.equals(cm.getLabel())) {
//        return cm;
//      }
//    }
//    return null;
//  }
  
  /**
   * Add a constitutive model to the list.
   * @param cm a constitutive model
   */
  public void addConstitutiveModel(ConstitutiveModel cm) {
    this.constitutiveModels.add(cm);
  }

}
