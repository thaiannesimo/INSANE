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

package br.ufmg.dees.insane.materialMedia.material;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.ElastoPlasticConstModel;
import br.ufmg.dees.insane.materialMedia.material.inelasticlaw.Hardenable;
import br.ufmg.dees.insane.materialMedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * A class representing Elasto Plastic Material.
 *
 * @author Jamile Fuina
 * @since 12/06/2008
 * @version 11/11/2012, Anelize Monteiro
 */
public abstract class ElastoPlasticMaterial extends Material implements Hardenable {

  private static final long serialVersionUID = 1L;

  /* The keys for the Map. */
  /** The isotropic hardening modulus of this Material. */
  public static final String HARDENING_MODULUS = "HARDENING_MODULUS";

  public static final String KINEMATIC_HARDENING_MODULUS = "KINEMATIC_MODULUS";

  /** The yielding stress of this Material. */
  public static final String YIELDING = "YIELDING";

  private InelasticLaw inelasticLaw;

  /** {@inheritDoc} */
  @Override
  public IMatrix getPt() {
    IMatrix pt = new IMatrix(6, 6);
    pt.setElement(0, 0, this.getMaterialValues(Material.ELASTICITY).doubleValue());
    pt.setElement(0, 1, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(0, 2, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(1, 0, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(1, 1, this.getMaterialValues(Material.ELASTICITY).doubleValue());
    pt.setElement(1, 2, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(2, 0, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(2, 1, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(2, 2, this.getMaterialValues(Material.ELASTICITY).doubleValue());
    pt.setElement(3, 3, this.getShearModulus());
    pt.setElement(4, 4, this.getShearModulus());
    pt.setElement(5, 5, this.getShearModulus());
    return pt;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(ConstitutiveModel a, AnalysisModel am) {
    if (a instanceof ElastoPlasticConstModel) {
      return true;
    }
    return false;
  }

  /** {@inheritDoc} */
  public double getInelasticModulus(double eps) {
    return inelasticLaw.getInelasticModulus(eps);
  }

  /** {@inheritDoc} */
  public double getKinematicModulus(double eps) {
    return this.getMaterialValues(VonMises.KINEMATIC_HARDENING_MODULUS);
  }

  /**
   * @return return the hardening evolution law.
   */
  public InelasticLaw getInelasticLaw() {
    return inelasticLaw;
  }

  /**
   * @param inelasticLaw the hardening evolution law to set.
   */
  public void setInelasticLaw(InelasticLaw inelasticLaw) {
    this.inelasticLaw = inelasticLaw;
  }

  /**
   * Return the inelasticLaw.
   * 
   * @return the inelasticLaw the inelasticLaw.
   */
  public InelasticLaw getDamageLaw() {
    return inelasticLaw;
  }

  /**
   * Set the inelasticLaw to inelasticLaw.
   * 
   * @param inelasticLaw the inelasticLaw to set
   */
  public void setDamageLaw(InelasticLaw inelasticLaw) {
    this.inelasticLaw = inelasticLaw;
  }

  /**
   * @return f
   */
  public double getBulkModulus() {
    throw new UnsupportedOperationException("Operation not supported");
  }

}
