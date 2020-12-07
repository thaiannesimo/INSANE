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

package br.ufmg.dees.insane.materialmedia.material.damageablematerial;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * This class represents a material applied to bimodular damage models.
 * @author Guilherme Ribeiro Caetano
 * @since november 2020
 */
public class DamageableMaterialBimodularBehavior extends Material implements Damageable, Serializable {

	 private static final long serialVersionUID = 1L;

	  private InelasticLaw tensionDamageLaw;
	  private InelasticLaw compressionDamageLaw;

	  /**
	   * Constructs a Concrete bilinear Material.
	   */
	  public DamageableMaterialBimodularBehavior() {
	    String label = this.getClass().getSimpleName();
	    this.setLabel(label);
	    this.setMaterialValues(new HashMap<String, Double>(4, 1));
	  }

	  /**
	   * The Constructor method for this class.
	   * @param e0 e0
	   * @param ni ni
	   * @param shearFactor shearFactor
	   */
	  public DamageableMaterialBimodularBehavior(double e0, double ni, double shearFactor) {
	    String label = this.getClass().getSimpleName();
	    this.setLabel(label);
	    this.setMaterialValues(new HashMap<String, Double>(3));
	    this.setMaterialValues(Material.ELASTICITY, e0);
	    this.setMaterialValues(Material.POISSON, ni);
	  }

	  @Override
	  public IMatrix getPs() {
		    IMatrix ps = new IMatrix(6, 6);
		    double e0 = this.getMaterialValues(Material.E0).doubleValue();
		    double e1 = e0;
		    double e2 = e0;
		    double e3 = e0;
		    double v = this.getMaterialValues(Material.POISSON).doubleValue();
		    double g12 = (e0 * e1 * e2) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
		    double g13 = (e0 * e1 * e3) / (e0 * e1 + e0 * e3 + 2.0 * v * e1 * e3);
		    double g23 = (e0 * e2 * e3) / (e0 * e2 + e0 * e3 + 2.0 * v * e2 * e3);

		    ps.setElement(0, 0, e1);
		    ps.setElement(0, 1, v);
		    ps.setElement(0, 2, v);
		    ps.setElement(1, 0, v);
		    ps.setElement(1, 1, e2);
		    ps.setElement(1, 2, v);
		    ps.setElement(2, 0, v);
		    ps.setElement(2, 1, v);
		    ps.setElement(2, 2, e3);
		    ps.setElement(3, 3, g12);
		    ps.setElement(4, 4, g13);
		    ps.setElement(5, 5, g23);

		    return ps;
	  }

	  @Override
	  public IMatrix getPs(IMatrix e) {
		  return this.getPs();
	  }

	  /**
	   * getPs.
	   * @param e11 e11
	   * @return ps
	   */
	  protected double getPs(double e11) {
	    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
	    return e0;
	  }

	  @Override
	  public IMatrix getPt() {
		  return this.getPs();
	  }

	  @Override
	  public IMatrix getPt(IMatrix e) {
		  return this.getPt();
	  }

	  /**
	   * getPt.
	   * @param e11 e11
	   * @return pt
	   */
	  protected double getPt(double e11) {
	    return 0.0;
	  }

	  /**
	   * Return the Secant Tension Damage.
	   * @param eps strain.
	   * @return damage
	   */
	  public double getTensionDamage(double eps) {
	    return tensionDamageLaw.getDamage(eps);
	  }
	  
	  /**
	   * Return the Secant Compression Damage.
	   * @param eps strain.
	   * @return damage
	   */
	  public double getCompressionDamage(double eps) {
	    return compressionDamageLaw.getDamage(eps);
	  }

	  /**
	   * Return the Tangent  Tension Damage.
	   * @param eps strain.
	   * @return damage
	   */
	  public double getTensionInelasticModulus(double eps) {
	    return tensionDamageLaw.getInelasticModulus(eps);
	  }
	  
	  /**
	   * Return the Tangent  Compression Damage.
	   * @param eps strain.
	   * @return damage
	   */
	  public double getCompressionInelasticModulus(double eps) {
	    return compressionDamageLaw.getInelasticModulus(eps);
	  }

	  /**
	   * Return the TensionDamageLaw.
	   * @return the tensiondamageLaw.
	   */
	  public InelasticLaw getTensionDamageLaw() {
	    return tensionDamageLaw;
	  }

	  /**
	   * Set the TensionDamageLaw to tensiondamageLaw.
	   * @param damageLaw the damageLaw to set
	   */
	  public void setTensionDamageLaw(InelasticLaw damageLaw) {
	    this.tensionDamageLaw = damageLaw;
	  }
	  
	  /**
	   * Return the CompressionDamageLaw.
	   * @return the compressiondamageLaw.
	   */
	  public InelasticLaw getCompressionDamageLaw() {
	    return compressionDamageLaw;
	  }

	  /**
	   * Set the CompressionDamageLaw to compressiondamageLaw.
	   * @param compressiondamageLaw the compressiondamageLaw to set
	   */
	  public void setCompressionDamageLaw(InelasticLaw damageLaw) {
	    this.compressionDamageLaw = damageLaw;
	  }

	  @Override
	  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
	    // TODO Auto-generated method stub
	    return null;
	  }

	  @Override
	  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
	    return false;
	  }

	@Override
	public double getDamage(double eps) {
		double d = 0.0;
		if(eps>=0) {
		  d = this.tensionDamageLaw.getDamage(eps);
		}else if(eps<0) {
		  d = this.compressionDamageLaw.getDamage(Math.abs(eps));
		}
		return d;
	}

	@Override
	public double getInelasticModulus(double eps) {
    double im = 0.0;
    if(eps>=0) {
      im = this.tensionDamageLaw.getInelasticModulus(eps);
    }else if(eps<0) {
      im = this.compressionDamageLaw.getInelasticModulus(Math.abs(eps));
    }
    return im;
	}

}