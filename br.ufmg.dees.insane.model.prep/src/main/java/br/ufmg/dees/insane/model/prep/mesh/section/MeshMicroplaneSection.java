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
package br.ufmg.dees.insane.model.prep.mesh.section;

import java.io.Serializable;

/** 
 * A class representing a MeshMicroplaneSection.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 18/04/2008
 */
public class MeshMicroplaneSection extends MeshSection implements Serializable {

	private static final long serialVersionUID = 1L;
	
	private int numMicroplanes;
	private double radius;
	private double thickness;

	/**
	 * @return the numMicroplanes
	 */
	public int getNumMicroplanes() {
		return numMicroplanes;
	}

	/**
	 * @param numMicroplanes the numMicroplanes to set
	 */
	public void setNumMicroplanes(int numMicroplanes) {
		this.numMicroplanes = numMicroplanes;
	}

	/**
	 * @return the radius
	 */
	public double getRadius() {
		return radius;
	}

	/**
	 * @param radius the radius to set
	 */
	public void setRadius(double radius) {
		this.radius = radius;
	}
	
	/**
	 * @return the thickness
	 */
	public double getThickness() {
		return thickness;
	}

	/**
	 * @param thickness the thickness to set
	 */
	public void setThickness(double thickness) {
		this.thickness = thickness;
	}	
}
