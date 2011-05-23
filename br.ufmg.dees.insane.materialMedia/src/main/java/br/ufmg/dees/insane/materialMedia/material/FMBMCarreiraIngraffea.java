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

import br.ufmg.dees.insane.util.documentation.Documentable;

/** 
 * A class representing Concrete with Ingrafea tension law and Carreira compression law.
 * @author Samuel Silva Penna  
 * @since 12/06/2008
 */
public class FMBMCarreiraIngraffea extends FractureMechanicsBasedMaterials implements Serializable, Documentable {
	//XML tags
	static public String Poisson 	 = "Poisson coeficient";
	static public String Fc 		 = "Compressive Strength";
	static public String Ft 		 = "Tensile Strength";
	static public String ec			 = "Strain related to maximum compressive stress";
	static public String et   		 = "Strain related to maximum tensile stress";
	static public String E0 		 = "Yang Modulus";
	static public String gf			 = "Fracture Energy";
	static public String LC          = "Characteristic length";
	static public String Bth  		 = "Shear retention ratio";
	static public String Description = "\nMaterial baseado nas leis de Carreira e Ingrafea (1990). Implementado no" +
									   "sistema por Samuel Silva Pena como parte de sua tese de doutorado.\n";

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a Concrete bilinear Material and sets its poisson to 0.2 
	 * and its shear factor to 1.
	 */
	public FMBMCarreiraIngraffea() {
		this.setLabel("FMBMCarreiraIngrafea");
		this.setMaterialValues(new HashMap<String, Double>(6, 1));
	}

	/**
	 * The Constructor method for this class.
	 * @param e0 e0
	 * @param ni ni
	 * @param fc fc
	 * @param ec ec
	 * @param kc kc
	 * @param ft ft
	 */
	public FMBMCarreiraIngraffea(double e0, double ni, double fc, double ec, double kc, double ft) {
		this.setLabel("FMBMCarreiraIngrafea");
		this.setMaterialValues(new HashMap<String, Double>(8, 1));
		this.setMaterialValues(FractureMechanicsBasedMaterials.E0, e0);
		this.setMaterialValues(FractureMechanicsBasedMaterials.F_C, fc);
		this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
		this.setMaterialValues(FractureMechanicsBasedMaterials.KC, kc);
		this.setMaterialValues(FractureMechanicsBasedMaterials.F_T, ft);
		this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, ft / e0);
		this.setMaterialValues(Material.POISSON, ni);
	}

	/**{@inheritDoc} */
	@Override
	protected double getPt(double e11) {
		double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
		double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
		double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
		double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
		double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
		double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
		double et = ft / e0;
		this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
		double k = (h * ft) / gf;
		double x = 0.0;

		double kc;
		if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
			kc = 1.0 / (1.0 - (fc / (e0 * ec)));
		} else {
			kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
		}

		//Ingrafea
		if (e11 > 0.0) {

			if (Math.abs(e11 - et) <= FractureMechanicsBasedMaterials.getZERO()) {
				e11 = et;
			}

			if (e11 < ft / e0) {
				x = e0;
			}
			if (e11 >= ft / e0) {
				x = -k * ft * Math.exp(-k * (e11 - et));
			}
		}

		// Carreira
		if (e11 < 0) {
			x = (fc * kc / ec) * (((-kc * Math.pow((-e11 / ec), kc)) / Math.pow((kc - 1.0 + Math.pow((-e11 / ec), kc)), 2.0)) + 1.0 / (kc - 1.0 + Math.pow((-e11 / ec), kc)));
		}

		if (Math.abs(e11) < FractureMechanicsBasedMaterials.getZERO()) {
			x = e0;
		}

		if (Math.abs(x) < FractureMechanicsBasedMaterials.getZERO()) {
			x = FractureMechanicsBasedMaterials.getZERO();
		}

		return x;
	}

	/**{@inheritDoc} */
	public double getDamageT(double e11) {
		double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
		double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
		double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
		double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
		double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
		double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
		double et = ft / e0;
		this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
		double k = (h * ft) / gf;
		double x = 0.0;

		double kc;
		if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
			kc = 1.0 / (1.0 - (fc / (e0 * ec)));
		} else {
			kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
		}

		//Ingrafea
		if (e11 > 0.0) {

			if (Math.abs(e11 - et) <= FractureMechanicsBasedMaterials.getZERO()) {
				e11 = et;
			}

			if (e11 < ft / e0) {
				x = 0.0;
			}
			if (e11 >= ft / e0) {
				x = (ft * Math.exp(-k * (e11 - et))) / (e0 * (e11 * e11)) + ((k * ft * Math.exp(-k * (e11 - et))) / (e0 * e11));
			}
		}

		// Carreira
		if (e11 < 0) {
			x = (fc * (kc * kc) * Math.pow(((-e11) / ec), kc - 1.0)) / (e0 * (ec * ec) * Math.pow(kc - 1.0 + Math.pow((-e11) / ec, kc), 2));
		}

		if (Math.abs(e11) < FractureMechanicsBasedMaterials.getZERO()) {
			x = 0.0;
		}

		if (Math.abs(x) < FractureMechanicsBasedMaterials.getZERO()) {
			x = FractureMechanicsBasedMaterials.getZERO();
		}

		return x;
	}

	/**{@inheritDoc} */
	@Override
	protected double getPs(double e11) {
		double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
		double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
		double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
		double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
		double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
		double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
		double k = (h * ft) / gf;
		double x = 0.0;
		double et = ft / e0;

		double kc;
		if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
			kc = 1.0 / (1.0 - (fc / (e0 * ec)));
		} else {
			kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
		}

		//tension law Ingrafea
		if (e11 > 0.0) {
			if (e11 < ft / e0) {
				x = e0;
			}
			if (e11 >= ft / e0) {
				x = (ft * Math.exp(-k * (e11 - et))) / e11;
			}
		}

		//Carreira
		if (e11 < 0.0) {
			x = ((fc * kc * (-e11 / ec)) / (kc - 1.0 + Math.pow((-e11 / ec), kc))) / -e11;
		}

		if (Math.abs(e11) < FractureMechanicsBasedMaterials.getZERO()) {
			x = e0;
		}

		if (Math.abs(x) < FractureMechanicsBasedMaterials.getZERO()) {
			x = FractureMechanicsBasedMaterials.getZERO();
		}

		return x;
	}

	/**{@inheritDoc} */
	public double getDamageS(double e11) {
		double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
		double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
		double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
		double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
		double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
		double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
		double k = (h * ft) / gf;
		double x = 0.0;
		double et = ft / e0;
		this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);

		double kc;
		if (this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC) == null) {
			kc = 1.0 / (1.0 - (fc / (e0 * ec)));
		} else {
			kc = this.getMaterialValues().get(FractureMechanicsBasedMaterials.KC).doubleValue();
		}

		//tension law Ingrafea
		if (e11 > 0.0) {
			if (e11 < ft / e0) {
				x = 0.0;
			}
			if (e11 >= ft / e0) {
				x = 1.0 - ((1.0 / (e0 * e11)) * (ft * Math.exp(-k * (e11 - et))));
			}
		}

		//Carreira
		if (e11 < 0.0) {
			x = 1.0 - (1.0 / (e0 * (-e11))) * ((fc * kc * ((-e11) / (ec))) / (kc - 1.0 + Math.pow((-e11) / ec, kc)));
		}

		if (Math.abs(e11) < FractureMechanicsBasedMaterials.getZERO()) {
			x = 0.0;
		}

		if (Math.abs(x) < FractureMechanicsBasedMaterials.getZERO()) {
			x = FractureMechanicsBasedMaterials.getZERO();
		}

		return x;
	}

	public HashMap<String, String> getDocument(){
		HashMap<String, String> map = new HashMap<String, String>();
		map.put(this.getClass().getSimpleName(), FMBMCarreiraIngraffea.Description);
		map.put("Bth", FMBMCarreiraIngraffea.Bth);
		map.put("E0", FMBMCarreiraIngraffea.E0);
		map.put("ec", FMBMCarreiraIngraffea.ec);
		map.put("et", FMBMCarreiraIngraffea.et);
		map.put("Fc", FMBMCarreiraIngraffea.Fc);
		map.put("Ft", FMBMCarreiraIngraffea.Ft);
		map.put("gf", FMBMCarreiraIngraffea.gf);
		map.put("LC", FMBMCarreiraIngraffea.LC);
		map.put("Poisson", FMBMCarreiraIngraffea.Poisson);
		return map;
	}

}
