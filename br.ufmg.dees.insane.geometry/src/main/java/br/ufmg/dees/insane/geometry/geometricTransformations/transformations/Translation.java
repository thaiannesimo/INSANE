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

package br.ufmg.dees.insane.geometry.geometricTransformations.transformations;

import java.io.Serializable;

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * The class represents a translation.
 * @author Ferraz, Rafaela & Penna, Samuel
 * @version 1.0
 */
public class Translation extends Transformation implements Serializable {

	private static final long serialVersionUID = 1L;

	private double tx;
	private double ty;
	private double tz;

	/**
	 * The Constructor method for this class.
	 * @param tx The translation factor in x.
	 * @param ty The translation factor in y.
	 * @param tz The translation factor in z.
	 */
	public Translation(double tx, double ty, double tz) {
		this.tx = tx;
		this.ty = ty;
		this.tz = tz;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getMatrix() {
		IMatrix t = new IMatrix(4, 4);
		t.setElement(0, 0, 1);
		t.setElement(0, 1, 0);
		t.setElement(0, 2, 0);
		t.setElement(0, 3, 0);
		t.setElement(1, 0, 0);
		t.setElement(1, 1, 1);
		t.setElement(1, 2, 0);
		t.setElement(1, 3, 0);
		t.setElement(2, 0, 0);
		t.setElement(2, 1, 0);
		t.setElement(2, 2, 1);
		t.setElement(2, 3, 0);
		t.setElement(3, 0, tx);
		t.setElement(3, 1, ty);
		t.setElement(3, 2, tz);
		t.setElement(3, 3, 1);
		
//		t.setElement(0, 0, 1);
//		t.setElement(0, 1, 0);
//		t.setElement(0, 2, 0);
//		t.setElement(0, 3, tx);
//		t.setElement(1, 0, 0);
//		t.setElement(1, 1, 1);
//		t.setElement(1, 2, 0);
//		t.setElement(1, 3, ty);
//		t.setElement(2, 0, 0);
//		t.setElement(2, 1, 0);
//		t.setElement(2, 2, 1);
//		t.setElement(2, 3, tz);
//		t.setElement(3, 0, 0);
//		t.setElement(3, 1, 0);
//		t.setElement(3, 2, 0);
//		t.setElement(3, 3, 1);
		
		
		
		return t;
	}

	/**The method return the getTx.
	 * @return the tx
	 */
	public double getTx() {
		return tx;
	}

	/**The method sets the double.
	 * @param tx the tx to set
	 */
	public void setTx(double tx) {
		this.tx = tx;
	}

	/**The method return the getTy.
	 * @return the ty
	 */
	public double getTy() {
		return ty;
	}

	/**The method sets the double.
	 * @param ty the ty to set
	 */
	public void setTy(double ty) {
		this.ty = ty;
	}

	/**The method return the getTz.
	 * @return the tz
	 */
	public double getTz() {
		return tz;
	}

	/**The method sets the double.
	 * @param tz the tz to set
	 */
	public void setTz(double tz) {
		this.tz = tz;
	}

}
