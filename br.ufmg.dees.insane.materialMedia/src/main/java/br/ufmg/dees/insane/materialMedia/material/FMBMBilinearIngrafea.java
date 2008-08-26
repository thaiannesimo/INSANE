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
import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.SmearedCrackingConstitutiveModel;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** 
 * A class representing Concrete with Ingrafea tension law and Bilinear compression law.
 * @author Samuel Silva Penna  
 * @since 12/06/2008
 */
public class FMBMBilinearIngrafea extends FractureMechanicsBasedMaterials implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The label of this Material.*/
	private String label;

	/** The zero value of this Material.*/
	private static final double ZERO = 0.0001;

	/** The values of this Material. */
	private final HashMap<String, Double> materialValues;

	/**
	 * Constructs a Concrete bilinear Material and sets its poisson to 0.2 
	 * and its shear factor to 1.
	 */
	public FMBMBilinearIngrafea() {
		this.label = "FMBMBilinearIngrafea";
		this.materialValues = new HashMap<String, Double>(6, 1);
		this.setMaterialValues(Material.POISSON, 0.2);
		this.setMaterialValues(Material.SHEAR_FACTOR, 1.0);
	}

	/**
	 * Constructs a Concrete bilinear Material and sets its keys.
	 * @param e0 e0
	 * @param e2 e2
	 * @param fc fc
	 * @param ec ec
	 * @param ft ft
	 * @param et et
	 * @param ni ni
	 * @param shearfactor shearfactor
	 * @param h h
	 * @param gf gf
	 */
	public FMBMBilinearIngrafea(double e0, double e2, double fc, double ec, double ft, double et, double ni, double shearfactor, double h, double gf) {
		this.label = "FMBMBilinearIngrafea";
		this.materialValues = new HashMap<String, Double>(8, 1);
		this.setMaterialValues(FractureMechanicsBasedMaterials.E0, e0);
		this.setMaterialValues(FractureMechanicsBasedMaterials.E2, e2);
		this.setMaterialValues(FractureMechanicsBasedMaterials.F_C, fc);
		this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
		this.setMaterialValues(FractureMechanicsBasedMaterials.F_T, ft);
		this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
		this.setMaterialValues(Material.POISSON, ni);
		this.setMaterialValues(Material.SHEAR_FACTOR, shearfactor);
		this.setMaterialValues(FractureMechanicsBasedMaterials.H, h);
		this.setMaterialValues(FractureMechanicsBasedMaterials.GF, gf);
	}	

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return label;
	}

	/** {@inheritDoc} */
	@Override
	public void setLabel(String m) {
		this.label = m;
	}

	/** {@inheritDoc} */
	@Override
	public Double getMaterialValues(String key) {
		return materialValues.get(key);
	}

	/** {@inheritDoc} */
	@Override
	public boolean materialValuesContainsKey(String key) {
		return materialValues.containsKey(key);
	}

	/** {@inheritDoc} */
	@Override
	public void setMaterialValues(String key, double d) {
		Double od = new Double(d);
		materialValues.put(key, od);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPt() {
		IMatrix pt = new IMatrix(6, 6);
		pt.setElement(0, 0, this.getMaterialValues(Concrete.E0).doubleValue());
		pt.setElement(0, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(0, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(1, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(1, 1, this.getMaterialValues(Concrete.E0).doubleValue());
		pt.setElement(1, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(2, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(2, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(2, 2, this.getMaterialValues(Concrete.E0).doubleValue());
		pt.setElement(3, 3, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		pt.setElement(4, 4, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		pt.setElement(5, 5, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		pt.setElement(3, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		pt.setElement(3, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		pt.setElement(4, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		pt.setElement(4, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		pt.setElement(5, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		pt.setElement(5, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		return pt;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPt(IMatrix e) {
		IMatrix pt = new IMatrix(6, 6);
		pt.setElement(0, 0, getPt(e.getElement(0, 0)));
		pt.setElement(0, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(0, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(1, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(1, 1, getPt(e.getElement(1, 1)));
		pt.setElement(1, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(2, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(2, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(2, 2, getPt(e.getElement(2, 2)));
		pt.setElement(3, 3, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		pt.setElement(4, 4, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		pt.setElement(5, 5, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		pt.setElement(3, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		pt.setElement(3, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		pt.setElement(4, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		pt.setElement(4, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		pt.setElement(5, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		pt.setElement(5, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		return pt;
	}

	/**
	 * 
	 * @param e11 e11
	 * @return pt
	 */
	private double getPt(double e11) {
		double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
		double e2 = this.getMaterialValues(FractureMechanicsBasedMaterials.E2).doubleValue();
		double et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T).doubleValue();
		double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
		double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
		double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
		double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
		double k = (h * ft) / gf;
		double x = 0;
		
		//tension law Ingrafea and compression law Bilinear
		if (e11 > 0) {
			if (e11 < et) {
				x = e0;
			}
			if (e11 > et) {
				x = -k * ft * Math.exp(-k * (e11 - et));
			}
			if (x < ZERO) {
				x = ZERO;
			}
		} 

		if (e11 <= 0) {
			if (e11 < ec) {
				x = e0;
			}
			if (e11 > ec) {
				x = -e2;
			}
			if (x < ZERO) {
				x = ZERO;
			}
		}
		
		return x;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs() {
		IMatrix ps = new IMatrix(6, 6);
		ps.setElement(0, 0, this.getMaterialValues(Concrete.E0).doubleValue());
		ps.setElement(0, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(0, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(1, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(1, 1, this.getMaterialValues(Concrete.E0).doubleValue());
		ps.setElement(1, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(2, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(2, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(2, 2, this.getMaterialValues(Concrete.E0).doubleValue());
		ps.setElement(3, 3, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		ps.setElement(4, 4, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		ps.setElement(5, 5, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		ps.setElement(3, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		ps.setElement(3, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		ps.setElement(4, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		ps.setElement(4, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		ps.setElement(5, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		ps.setElement(5, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		return ps;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs(IMatrix e) {
		IMatrix ps = new IMatrix(6, 6);
		ps.setElement(0, 0, getPs(e.getElement(0, 0)));
		ps.setElement(0, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(0, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(1, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(1, 1, getPs(e.getElement(1, 1)));
		ps.setElement(1, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(2, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(2, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(2, 2, getPs(e.getElement(2, 2)));
		ps.setElement(3, 3, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		ps.setElement(4, 4, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		ps.setElement(5, 5, this.getMaterialValues(Concrete.E0).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		ps.setElement(3, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		ps.setElement(3, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		ps.setElement(4, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		ps.setElement(4, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		ps.setElement(5, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		ps.setElement(5, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
		return ps;
	}

	/**
	 * 
	 * @param e11 e11
	 * @return ps
	 */
	private double getPs(double e11) {
		double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
		double e2 = this.getMaterialValues(FractureMechanicsBasedMaterials.E2).doubleValue();
		double et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T).doubleValue();
		double ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C).doubleValue();
		double h = this.getMaterialValues(FractureMechanicsBasedMaterials.H).doubleValue();
		double gf = this.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
		double ft = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T).doubleValue();
		double fc = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C).doubleValue();
		double k = (h * ft) / gf;
		double x = 0;
		
		//tension law Ingrafea and compression law Bilinear
		if (e11 > 0) {
			if (e11 < et) {
				x = e0;
			}
			if (e11 > et) {
				x = (ft * Math.exp(-k * (e11 - et))) / e11;
			}
			if (x < ZERO) {
				x = ZERO;
			}
		} 
		
		if (e11 <= 0) {
			if (e11 < ec) {
				x = e0;
			}
			if (e11 > ec) {
				x = (fc - e2 * (e11 - et)) / e11;
			}
			if (x < ZERO) {
				x = ZERO;
			}
		}
		return x;
	}

	/** {@inheritDoc} */
	@Override
	public HashMap<String, Double> getMaterialValues() {
		return this.materialValues;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<ConstitutiveModel> getConstitutiveModels() {
		ArrayList<ConstitutiveModel> constModels = new ArrayList<ConstitutiveModel>();
		constModels.add(new SmearedCrackingConstitutiveModel());
		return constModels;
	}
}
