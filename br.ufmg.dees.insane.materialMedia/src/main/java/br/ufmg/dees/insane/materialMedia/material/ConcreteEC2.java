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

import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.OnePointConstModel;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** 
 * A class representing ConcreteEC2.
 * @author Marcos Fonseca, Flavio Fonseca
 * @since 21/04/2006, last modified September 2007
 */
public class ConcreteEC2  extends Concrete implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The label of this Material.*/
	private String label;

	/** The zero value of this Material.*/
	private static final double ZERO = 0.0001; 

	/** The values of this Material. */
	private final HashMap<String, Double> materialValues;

	/**
	 * Constructs a Concrete NB1 Material and sets its poisson to 0.2.
	 */
	public ConcreteEC2() {
		this.label = "ConcreteEC2";
		this.materialValues = new HashMap<String, Double>(6, 1);
		this.setMaterialValues(Material.POISSON, 0.2);
	}

	/**
	 * Constructs a Concrete NB1 Material and sets its keys.
	 * @param ecm ecm
	 * @param fcm fcm
	 * @param dc1 dc1
	 * @param dcu dcu
	 * @param ni ni
	 * @param shearfactor shearfactor
	 */
	public ConcreteEC2(double ecm, double fcm, double dc1, double dcu, double ni, double shearfactor) {
		this.label = "ConcreteEC2";
		this.materialValues = new HashMap<String, Double>(6, 1);
		this.setMaterialValues(Concrete.E_CM, ecm);
		this.setMaterialValues(Concrete.F_CM, fcm);
		this.setMaterialValues(Concrete.D_C1, dc1);
		this.setMaterialValues(Concrete.D_CU, dcu);
		this.setMaterialValues(Material.POISSON, ni);
		this.setMaterialValues(Material.SHEAR_FACTOR, shearfactor);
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
		pt.setElement(0, 0, this.getMaterialValues(Concrete.E_CM).doubleValue());
		pt.setElement(0, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(0, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(1, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(1, 1, this.getMaterialValues(Concrete.E_CM).doubleValue());
		pt.setElement(1, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(2, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(2, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		pt.setElement(2, 2, this.getMaterialValues(Concrete.E_CM).doubleValue());
		pt.setElement(3, 3, this.getMaterialValues(Concrete.E_CM).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		pt.setElement(4, 4, this.getMaterialValues(Concrete.E_CM).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		pt.setElement(5, 5, this.getMaterialValues(Concrete.E_CM).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		return pt;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPt(IMatrix e) {
		IMatrix pt = new IMatrix(6, 6);
		pt.setElement(0, 0, getPt11(e.getElement(0, 0)));
		pt.setElement(0, 1, getPt12(e.getElement(0, 1)));
		pt.setElement(0, 2, getPt13(e.getElement(0, 2)));
		pt.setElement(1, 0, getPt21(e.getElement(1, 0)));
		pt.setElement(1, 1, getPt22(e.getElement(1, 1)));
		pt.setElement(1, 2, getPt23(e.getElement(1, 2)));
		pt.setElement(2, 0, getPt31(e.getElement(2, 0)));
		pt.setElement(2, 1, getPt32(e.getElement(2, 1)));
		pt.setElement(2, 2, getPt33(e.getElement(2, 2)));
		pt.setElement(3, 3, getPt44(e.getElement(0, 1)));
		pt.setElement(4, 4, getPt55(e.getElement(0, 2)));
		pt.setElement(5, 5, getPt66(e.getElement(1, 2)));
		return pt;
	}

	/**
	 * 
	 * @param e11 e11
	 * @return pt11
	 */
	private double getPt11(double e11) {
		double fcm = this.getMaterialValues(Concrete.F_CM).doubleValue();
		double ecm = this.getMaterialValues(Concrete.E_CM).doubleValue();
		double dc1 = -this.getMaterialValues(Concrete.D_C1).doubleValue();
		double dcu = -this.getMaterialValues(Concrete.D_CU).doubleValue();
		double n = e11 / dc1;
		double k = -1.1 * ecm * (dc1 / fcm);

		double x = 0;
		if (e11 < dcu) {
			x = ZERO;
		}
		if (e11 >= dcu & e11 < 0) {
			x = -fcm * ((k * (1 - n * n) + 2 * n * (n * n - 1)) / ((1 + k * n - 2 * n) * (1 + k * n - 2 * n)));
			if (x == 0) {
				x = ZERO;
			}
		}
		if (e11 == 0) {
			x = ZERO;
		}
		if (e11 > 0) {
			x = ZERO;
		}
		return x;
	}

	/**
	 * 
	 * @param e12 e12
	 * @return pt12
	 */
	private double getPt12(double e12) {
		return this.getMaterialValues(Material.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e13 e13
	 * @return pt13
	 */
	private double getPt13(double e13) {
		return this.getMaterialValues(Material.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e21 e21
	 * @return pt21
	 */
	private double getPt21(double e21) {
		return this.getMaterialValues(Material.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e22 e22
	 * @return pt22
	 */
	private double getPt22(double e22) {
		double fcm = this.getMaterialValues(Concrete.F_CM).doubleValue();
		double ecm = this.getMaterialValues(Concrete.E_CM).doubleValue();
		double dc1 = -this.getMaterialValues(Concrete.D_C1).doubleValue();
		double dcu = -this.getMaterialValues(Concrete.D_CU).doubleValue();
		double n = e22 / dc1;
		double k = -1.1 * ecm * (dc1 / fcm);

		double x = 0;
		if (e22 < dcu) {
			x = ZERO;
		}
		if (e22 >= dcu & e22 < 0) {
			x = -fcm * ((k * (1 - n * n) + 2 * n * (n * n - 1)) / ((1 + k * n - 2 * n) * (1 + k * n - 2 * n)));
			if (x == 0) {
				x = ZERO;
			}
		}
		if (e22 == 0) {
			x = ZERO;
		}
		if (e22 > 0) {
			x = ZERO;
		}
		return x;
	}

	/**
	 * 
	 * @param e23 e23
	 * @return pt23
	 */
	private double getPt23(double e23) {
		return this.getMaterialValues(Material.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e31 e31
	 * @return pt31
	 */
	private double getPt31(double e31) {
		return this.getMaterialValues(Material.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e32 e32
	 * @return pt32
	 */
	private double getPt32(double e32) {
		return this.getMaterialValues(Material.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e33 e33
	 * @return pt33
	 */
	private double getPt33(double e33) {
		double fcm = this.getMaterialValues(Concrete.F_CM).doubleValue();
		double ecm = this.getMaterialValues(Concrete.E_CM).doubleValue();
		double dc1 = -this.getMaterialValues(Concrete.D_C1).doubleValue();
		double dcu = -this.getMaterialValues(Concrete.D_CU).doubleValue();
		double n = e33 / dc1;
		double k = -1.1 * ecm * (dc1 / fcm);

		double x = 0;
		if (e33 < dcu) {
			x = ZERO;
		}
		if (e33 >= dcu & e33 < 0) {
			x = -fcm * ((k * (1 - n * n) + 2 * n * (n * n - 1)) / ((1 + k * n - 2 * n) * (1 + k * n - 2 * n)));
			if (x == 0) {
				x = ZERO;
			}
		}
		if (e33 == 0) {
			x = ZERO;
		}
		if (e33 > 0) {
			x = ZERO;
		}
		return x;
	}

	/**
	 * 
	 * @param e44 e44
	 * @return pt44
	 */
	private double getPt44(double e44) {
		return this.getMaterialValues(Concrete.E_CM).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue()));
	}

	/**
	 * 
	 * @param e55 e55
	 * @return pt55
	 */
	private double getPt55(double e55) {
		return this.getMaterialValues(Concrete.E_CM).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue()));
	}

	/**
	 * 
	 * @param e66 e66
	 * @return pt66
	 */
	private double getPt66(double e66) {
		return this.getMaterialValues(Concrete.E_CM).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue()));
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs() {
		IMatrix ps = new IMatrix(6, 6);
		ps.setElement(0, 0, this.getMaterialValues(Concrete.E_CM).doubleValue());
		ps.setElement(0, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(0, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(1, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(1, 1, this.getMaterialValues(Concrete.E_CM).doubleValue());
		ps.setElement(1, 2, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(2, 0, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(2, 1, this.getMaterialValues(Material.POISSON).doubleValue());
		ps.setElement(2, 2, this.getMaterialValues(Concrete.E_CM).doubleValue());
		ps.setElement(3, 3, this.getMaterialValues(Concrete.E_CM).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		ps.setElement(4, 4, this.getMaterialValues(Concrete.E_CM).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		ps.setElement(5, 5, this.getMaterialValues(Concrete.E_CM).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		return ps;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getPs(IMatrix e) {
		IMatrix ps = new IMatrix(6, 6);
		ps.setElement(0, 0, getPs11(e.getElement(0, 0)));
		ps.setElement(0, 1, getPs12(e.getElement(0, 1)));
		ps.setElement(0, 2, getPs13(e.getElement(0, 2)));
		ps.setElement(1, 0, getPs21(e.getElement(1, 0)));
		ps.setElement(1, 1, getPs22(e.getElement(1, 1)));
		ps.setElement(1, 2, getPs23(e.getElement(1, 2)));
		ps.setElement(2, 0, getPs31(e.getElement(2, 0)));
		ps.setElement(2, 1, getPs32(e.getElement(2, 1)));
		ps.setElement(2, 2, getPs33(e.getElement(2, 2)));
		ps.setElement(3, 3, getPs44(e.getElement(0, 1)));
		ps.setElement(4, 4, getPt55(e.getElement(0, 2)));
		ps.setElement(5, 5, getPt66(e.getElement(1, 2)));
		return ps;
	}

	/**
	 * 
	 * @param e11 e11
	 * @return ps11
	 */
	private double getPs11(double e11) {
		double fcm = this.getMaterialValues(Concrete.F_CM).doubleValue();
		double ecm = this.getMaterialValues(Concrete.E_CM).doubleValue();
		double dc1 = -this.getMaterialValues(Concrete.D_C1).doubleValue();
		double dcu = -this.getMaterialValues(Concrete.D_CU).doubleValue();
		double n = e11 / dc1;
		double k = -1.1 * ecm * (dc1 / fcm);

		double x = 0;
		if (e11 < dcu) {
			x = ZERO;
		}
		if (e11 >= dcu & e11 < 0) {
			x = -fcm * (k * n - n * n) / (1 + k * n - 2 * n) / e11;
			if (x == 0) {
				x = ZERO;
			}
		}
		if (e11 == 0) {
			x = ecm;
		}
		if (e11 > 0) {
			x = ZERO;
		}
		return x;
	}

	/**
	 * 
	 * @param e12 e12
	 * @return ps12
	 */
	private double getPs12(double e12) {
		return this.getMaterialValues(Material.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e13 e13
	 * @return ps13
	 */
	private double getPs13(double e13) {
		return this.getMaterialValues(Material.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e21 e21
	 * @return ps21
	 */
	private double getPs21(double e21) {
		return this.getMaterialValues(Material.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e22 e22
	 * @return ps22
	 */
	private double getPs22(double e22) {
		double fcm = this.getMaterialValues(Concrete.F_CM).doubleValue();
		double ecm = this.getMaterialValues(Concrete.E_CM).doubleValue();
		double dc1 = -this.getMaterialValues(Concrete.D_C1).doubleValue();
		double dcu = -this.getMaterialValues(Concrete.D_CU).doubleValue();
		double n = e22 / dc1;
		double k = -1.1 * ecm * (dc1 / fcm);

		double x = 0;
		if (e22 < dcu) {
			x = ZERO;
		}
		if (e22 >= dcu & e22 < 0) {
			x = -fcm * (k * n - n * n) / (1 + k * n - 2 * n) / e22;
			if (x == 0) {
				x = ZERO;
			}
		}
		if (e22 == 0) {
			x = ecm;
		}
		if (e22 > 0) {
			x = ZERO;
		}
		return x;
	}

	/**
	 * 
	 * @param e23 e23
	 * @return ps23
	 */
	private double getPs23(double e23) {
		return this.getMaterialValues(Material.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e31 e31
	 * @return ps31
	 */
	private double getPs31(double e31) {
		return this.getMaterialValues(Material.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e32 e32
	 * @return ps32
	 */
	private double getPs32(double e32) {
		return this.getMaterialValues(Material.POISSON).doubleValue();
	}

	/**
	 * 
	 * @param e33 e33
	 * @return ps33
	 */
	private double getPs33(double e33) {
		double fcm = this.getMaterialValues(Concrete.F_CM).doubleValue();
		double ecm = this.getMaterialValues(Concrete.E_CM).doubleValue();
		double dc1 = -this.getMaterialValues(Concrete.D_C1).doubleValue();
		double dcu = -this.getMaterialValues(Concrete.D_CU).doubleValue();
		double n = e33 / dc1;
		double k = -1.1 * ecm * (dc1 / fcm);

		double x = 0;
		if (e33 < dcu) {
			x = ZERO;
		}
		if (e33 >= dcu & e33 < 0) {
			x = -fcm * (k * n - n * n) / (1 + k * n - 2 * n) / e33;
			if (x == 0) {
				x = ZERO;
			}
		}
		if (e33 == 0) {
			x = ecm;
		}
		if (e33 > 0) {
			x = ZERO;
		}
		return x;
	}

	/**
	 * 
	 * @param e44 e44
	 * @return ps44
	 */
	private double getPs44(double e44) {
		return this.getMaterialValues(Concrete.E_CM).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue()));
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getUnload() {
		IMatrix unload = new IMatrix(6, 6);
		unload.setElement(0, 0, this.getMaterialValues(Concrete.E_CM).doubleValue());
		unload.setElement(1, 1, this.getMaterialValues(Concrete.E_CM).doubleValue());
		unload.setElement(2, 2, this.getMaterialValues(Concrete.E_CM).doubleValue());
		unload.setElement(3, 3, this.getMaterialValues(Concrete.E_CM).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		unload.setElement(4, 4, this.getMaterialValues(Concrete.E_CM).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		unload.setElement(5, 5, this.getMaterialValues(Concrete.E_CM).doubleValue() / (2.0 * (1 + this.getMaterialValues(Material.POISSON).doubleValue())));
		return unload;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getUnload(IMatrix e) {
		return this.getUnload();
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
	public HashMap<String, Double> getMaterialValues() {
		return this.materialValues;
	}

	/** {@inheritDoc} */
	@Override
	public ConstitutiveModel getConstitutiveModel() {
		return new OnePointConstModel();
	}
}
