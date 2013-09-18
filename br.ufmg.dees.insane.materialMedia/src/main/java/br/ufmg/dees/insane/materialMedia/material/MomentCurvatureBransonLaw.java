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

/**
 * A class representing constitutiveModel for moment cuvature models.
 * @author Leandro Mota Peres, Roque Pitangueira, Samuel Penna
 * @since September 2013
 */
public class MomentCurvatureBransonLaw implements MomentCurvatureLaw {

	private String label;
	private double kappa0;
	private double ei;
	private double fck;
	private double d;

	/**
	 * Returns the value of tangent modulus for a given slip.
	 * 
	 * @param c curvature
	 * @return Tangent modulus
	 */
	public double getTangentModulus(double c) {
		
		double tangentModulus = 0.0;

		if(c>=0){
			tangentModulus = c*c +1.0;
		} else if(c<0){
			tangentModulus = c*c +1.0;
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
//		if(c>0){
			secantModulus = (c*c*c+c+fck*d);
//		} else if(c<0){
//			secantModulus = c*ei*d/fck;
//		} else if(c==0.0){
//			secantModulus = ei*d/fck;
//		}
		return secantModulus;
	};

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.material.MomentCurvatureLaw#getLabel()
	 * @return label
	 */
	public String getLabel() {
		return label;
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.material.MomentCurvatureLaw#setLabel(java.lang.String)
	 * @param label label
	 */
	public void setLabel(String label) {
		this.label = label;
	}

	/**
	 * @return ei parameter
	 */
	public double getEi() {
		return ei;
	}

	/**
	 * @param ei parameter.
	 */
	public void setEi(double ei) {
		this.ei = ei;
	}

	/** {@inheritDoc} */
	public double getKappa0() {
		return this.kappa0;
	}

	/** {@inheritDoc} */
	public void setKappa0(double kappa0) {
		this.kappa0 = kappa0;	
	}

	public double getD() {
		return d;
	}

	public void setD(double d) {
		this.d = d;
	}

	public double getFck() {
		return fck;
	}

	public void setFck(double fck) {
		this.fck = fck;
	}

}
