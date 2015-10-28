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
package br.ufmg.dees.insane.util.geometry;

import java.io.Serializable;

/**
 * A class representing a curve.
 *
 */
public class Curve implements Serializable, Cloneable {

	private static final long serialVersionUID = 1L;
	private IPoint3d[] discrete;
	private int nParts = 1;
	private IPoint3d control;
	/**
	 * @return the control
	 */
	public IPoint3d getControl() {
		return control;
	}

	/**
	 * @param control the control to set
	 */
	public void setControl(IPoint3d control) {
		this.control = control;
	}

	/** 
	 * The default constructor.
	 */
	public Curve() {
	}

	/** 
	 * Sets the number of parts to discrete this curve.
	 * @param np number of parts
	 */
	public void setNParts(int np) {
		this.nParts = np;
	}

	/** 
	 * It returns the number of parts to discrete this curve.
	 * @return number of parts
	 */
	public int getNParts() {
		return nParts;
	}

	/** 
	 * Sets the discrete of this curve. 
	 * @param discret an array of IPoint3d.
	 */
	public void setDiscrete(IPoint3d[] discret) {
		this.discrete = new IPoint3d[this.getNParts() + 1];
		this.discrete = discret;
	}

	/** 
	 * Returns an array of IPoint3d with the discrete points of this curve.
	 * @return an array of IPoint3d with the discrete points of this curve
	 */
	public IPoint3d[] getDiscrete() {
		return discrete;
	}

	/**
	 * @param curve curve
	 * @return true or false
	 */
	public boolean isSimilar(Curve curve) {	
		return true;	
	}

	/** {@inheritDoc} */
	@Override
	public Object clone() {
		try {
			Curve newCurve = (Curve) super.clone();
			return newCurve;
		} catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}

}
