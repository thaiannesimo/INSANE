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

import java.io.Serializable;
import java.util.HashMap;

/** 
 * A class representing Fracture Mechanics Based Materail Bilinear.
 * @author Samuel Silva Penna  
 * @since 12/06/2008
 */
public class FMBMTrilinear extends FractureMechanicsBasedMaterials implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a Concrete bilinear Material.
	 */
	public FMBMTrilinear() {
		this.setLabel("FMBMBilinear");
		this.setMaterialValues(new HashMap<String, Double>(6, 1));
	}

	/**
	 * Constructs a Concrete bilinear Material and sets its keys.
	 * @param e0 e0
	 * @param e2 e2
	 * @param fc fc
	 * @param ft ft
	 * @param ni ni
	 */
	public FMBMTrilinear(double e0, double ni, double e2, double fc, double ft, double ftr1, double ftr3, double lcs) {
		this.setLabel("FMBMTrilinear");
		this.setMaterialValues(new HashMap<String, Double>(8, 1));
		this.setMaterialValues(FractureMechanicsBasedMaterials.E0, e0);
		this.setMaterialValues(FractureMechanicsBasedMaterials.E2, e2);
		this.setMaterialValues(FractureMechanicsBasedMaterials.F_C, fc);
		this.setMaterialValues(FractureMechanicsBasedMaterials.F_T, ft);
		this.setMaterialValues(Concrete.F_T_R1, ftr1);
		this.setMaterialValues(Concrete.F_T_R3, ftr3);
		this.setMaterialValues(Concrete.L_C_S, lcs);
		this.setMaterialValues(Material.POISSON, ni);
	}

	/**{@inheritDoc} */
	@Override
	protected double getPt(double e11) {
		double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
		double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
		double e2 = this.getMaterialValues(FractureMechanicsBasedMaterials.E2).doubleValue();
		double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
		double ftr1 = this.getMaterialValues(Concrete.F_T_R1).doubleValue();
		double ftr3 = this.getMaterialValues(Concrete.F_T_R3).doubleValue();
		double et = ft / e0;
		this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
		double ec = fc / e0;
		this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
		double lcs = this.getMaterialValues(Concrete.L_C_S).doubleValue();
		
		double ep1 = 0.1+1000*(ft/e0);
		double ep2 = 2.5/lcs;
		
		
		double eut = ep2;
		double euc = ec + fc / e2;
		double x = 0.0;
		
		
		double a = (ftr1-ft)/(ep1-et);
		double b = (ftr3-ftr1)/(ep2-ep1);
		

		if (e11 > 0.0) {

			if (Math.abs(e11 - et) <= FractureMechanicsBasedMaterials.getZERO()) {
				e11 = et;
			}

			if (e11 <= et) {
				x = e0;
			}
			if (e11 > et && e11 < ep1) {
				x = -(ft /(e11*e11))/(a); 
			}

			if (e11 > ep1) {
				x = -(ftr1 /(e11*e11))/(b); 
			}
			
			if (Math.abs(e11) > eut) {
				x = ftr3/ep2;
			}
			
		}

		if (e11 < 0.0) {

			if (Math.abs(-e11 - ec) <= FractureMechanicsBasedMaterials.getZERO()) {
				e11 = ec;
			}

			if (Math.abs(e11) < ec) {
				x = e0;
			}
			if (Math.abs(e11) > ec) {
				x = -e2;
			}

			if (Math.abs(e11) > euc) {
				x = FractureMechanicsBasedMaterials.getZERO();
			}
		}

		if (e11 == 0.0) {
			x = e0;
		}

		if (Math.abs(x) < FractureMechanicsBasedMaterials.getZERO()) {
			x = FractureMechanicsBasedMaterials.getZERO();
		}
		
		
		return x;
	}

	/**{@inheritDoc} */
	@Override
	protected double getPs(double e11) {
		double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
		double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
		double e2 = this.getMaterialValues(FractureMechanicsBasedMaterials.E2).doubleValue();
		double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
		double ftr1 = this.getMaterialValues(Concrete.F_T_R1).doubleValue();
		double ftr3 = this.getMaterialValues(Concrete.F_T_R3).doubleValue();
		double et = ft / e0;
		this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
		double ec = fc / e0;
		this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
		double lcs = this.getMaterialValues(Concrete.L_C_S).doubleValue();
		
		double ep1 = 0.1+1000*(ft/e0);
		double ep2 = 2.5/lcs;
		
		
		double eut = ep2;
		double euc = ec + fc / e2;
		double x = 0.0;
		
		
		double a = (ftr1-ft)/(ep1-et);
		double b = (ftr3-ftr1)/(ep2-ep1);

		if (e11 > 0.0) {

			if (Math.abs(e11 - et) <= FractureMechanicsBasedMaterials.getZERO()) {
				e11 = et;
			}

			if (e11 <= et) {
				x = e0;
			}
			if (e11 > et && e11 < ep1) {
				x = (ft/e11)/(a) -(ft/a)+et; 
			}

			if (e11 > ep1) {
				x = (ftr1/e11)/(b) -(ftr1/b)+ep1;
			}
			
			if (Math.abs(e11) > eut) {
				x = ftr3/ep2;
			}
			
		}

		if (e11 < 0.0) {

			if (Math.abs(-e11 - ec) <= FractureMechanicsBasedMaterials.getZERO()) {
				e11 = ec;
			}

			if (Math.abs(e11) < ec) {
				x = e0;
			}
			if (Math.abs(e11) > ec) {
				x = ((-e2) * (-e11 - ec * (1.0 - (e0 / (-e2))))) / (-e11);
			}
			if (Math.abs(e11) > euc) {
				x = FractureMechanicsBasedMaterials.getZERO();
			}

		}

		if (e11 == 0.0) {
			x = e0;
		}

		if (Math.abs(x) < FractureMechanicsBasedMaterials.getZERO()) {
			x = FractureMechanicsBasedMaterials.getZERO();
		}

		return x;
	}

}
