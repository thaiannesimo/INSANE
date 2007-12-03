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
package br.ufmg.dees.insane.model.prep.mesh.mapping;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing a bilinear region.
 * @author	Ferreira, Reginaldo & Pitangueira, Roque
 * @since   03/12/2007
 * @version 03/12/2007
 */
public class RegionBilinear extends Region implements Serializable {
	
	private static final long serialVersionUID = 1L;
	private ArrayList<Boundary> bilinearBoundary;
	
//  ****************************************************************************
	
	/** The default constructor. */
	public RegionBilinear() {
		this.bilinearBoundary = new ArrayList<Boundary>();
	}

//  ****************************************************************************
	
	/**
	 * @return the bilinearBoundary
	 */
	public ArrayList<Boundary> getBilinearBoundary() {
		return bilinearBoundary;
	}
	
	/**
	 * @param b the boundary to be add.
	 */
	public void addBoundary(Boundary b) {
		this.getBilinearBoundary().add(b);
	}

	/**
	 * @param bilinearBoundary the bilinearBoundary to set
	 */
	public void setBilinearBoundary(ArrayList<Boundary> bilinearBoundary) {
		this.bilinearBoundary = bilinearBoundary;
	}

	
//  ****************************************************************************
	
	/** Returns the first boundary.
	 * @return the first boundary of this bilinear region.
	 */
	public Boundary getBoundary1() {
		return this.getBilinearBoundary().get(0);
	}
	
	/** Returns the second boundary.
	 * @return the second boundary of this bilinear region.
	 */
	public Boundary getBoundary2() {
		return this.getBilinearBoundary().get(1);
	}
	
	/** Returns the third boundary.
	 * @return the third boundary of this bilinear region.
	 */
	public Boundary getBoundary3() {
		return this.getBilinearBoundary().get(2);
	}
	
	/** Returns the fourth boundary.
	 * @return the fourth boundary of this bilinear region.
	 */
	public Boundary getBoundary4() {
		return this.getBilinearBoundary().get(3);
	}

	
//  ****************************************************************************
}
