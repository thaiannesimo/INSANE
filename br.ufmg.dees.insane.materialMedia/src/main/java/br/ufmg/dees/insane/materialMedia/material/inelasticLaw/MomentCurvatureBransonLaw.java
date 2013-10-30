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
package br.ufmg.dees.insane.materialMedia.material.inelasticLaw;

/**
 * A class representing constitutiveModel for moment curvature models.
 * @author Leandro Mota Peres, Roque Pitangueira, Samuel Penna
 * @since September 2013
 */
public class MomentCurvatureBransonLaw implements MomentCurvatureLaw {

	private String label;
	private double kappa0;
	private double mr;
	private double my;
	private double mu;
	private double cr;
	private double cy;
	private double cu;
	private double mrn;
	private double myn;
	private double mun;
	private double crn;
	private double cyn;
	private double cun;

	/**
	 * Returns the value of tangent modulus for a given slip.
	 * 
	 * @param c curvature
	 * @return Tangent modulus
	 */
	public double getTangentModulus(double c) {
		
		double tangentModulus = 0.0;

		if (c >= crn) {
			tangentModulus = (mrn / crn);
		} else if (c >= cyn) {
			tangentModulus = ((myn - mrn) / (cyn - crn));
		} else if (c >= cun) {
			tangentModulus = ((mun - myn) / (cun - cyn));
		} else if (c <= cr) {
			tangentModulus = (mr / cr);
		} else if (c <= cy) {
			tangentModulus = ((my - mr) / (cy - cr));
		} else {
			tangentModulus = ((mu - my) / (cu - cy));
		}
		return tangentModulus;
	}

	/**
	 * Returns the value of secant modulus for a given slip.
	 * 
	 * @param c curvature
	 * @return Secant modulus
	 */
	public double getSecantModulus(double c) {
		double secantModulus = 0.0;
		
		if (c <= crn) {
			secantModulus = (mrn / crn);
		} else if (c <= cyn) {
			secantModulus = (((myn - mrn) * c + mrn * cyn - myn * crn) / (cyn - crn)) / c;
		} else if (c <= cun) {
			secantModulus = (((mun - myn) * c + myn * cun - mun * cyn) / (cun - cyn)) / c;
		}else if (c <= cr) {
			secantModulus = (mr / cr);
		} else if (c <= cy) {
			secantModulus = (((my - mr) * c + mr * cy - my * cr) / (cy - cr)) / c;
		} else {
			secantModulus = (((mu - my) * c + my * cu - mu * cy) / (cu - cy)) / c;
		}
		return secantModulus;
	};

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.material.inelasticLaw.MomentCurvatureLaw#getLabel()
	 * @return label
	 */
	public String getLabel() {
		return label;
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.material.inelasticLaw.MomentCurvatureLaw#setLabel(java.lang.String)
	 * @param label label
	 */
	public void setLabel(String label) {
		this.label = label;
	}

	/** {@inheritDoc} */
	public double getKappa0() {
		return this.kappa0;
	}

	/** {@inheritDoc} */
	public void setKappa0(double kappa0) {
		this.kappa0 = kappa0;	
	}
	
	/**
	 * @return mr.
	 */
	public double getMr() {
		return mr;
	}

	public void setMr(double mr) {
		this.mr = mr;
	}

	public double getMy() {
		return my;
	}

	public void setMy(double my) {
		this.my = my;
	}

	public double getMu() {
		return mu;
	}

	public void setMu(double mu) {
		this.mu = mu;
	}

	public double getCr() {
		return cr;
	}

	public void setCr(double cr) {
		this.cr = cr;
	}

	public double getCy() {
		return cy;
	}

	public void setCy(double cy) {
		this.cy = cy;
	}

	public double getCu() {
		return cu;
	}

	public void setCu(double cu) {
		this.cu = cu;
	}

	public double getMrn() {
		return mrn;
	}

	public void setMrn(double mrn) {
		this.mrn = mrn;
	}

	public double getMyn() {
		return myn;
	}

	public void setMyn(double myn) {
		this.myn = myn;
	}

	public double getMun() {
		return mun;
	}

	public void setMun(double mun) {
		this.mun = mun;
	}

	public double getCrn() {
		return crn;
	}

	public void setCrn(double crn) {
		this.crn = crn;
	}

	public double getCyn() {
		return cyn;
	}

	public void setCyn(double cyn) {
		this.cyn = cyn;
	}

	public double getCun() {
		return cun;
	}

	public void setCun(double cun) {
		this.cun = cun;
	}

}
