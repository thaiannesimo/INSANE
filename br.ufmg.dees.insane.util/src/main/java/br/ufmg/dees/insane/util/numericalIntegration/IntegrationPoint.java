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
package br.ufmg.dees.insane.util.numericalIntegration;

/**
 * A class representing a IntegrationPoint.
 * @author Marcelo Lucas, Roque Pitangueira
 * @since May 2004
 */

public class IntegrationPoint {

	/** The two dimensional array containing the POSSIBLE coordinates of this GaussPoint. */
	private double[][] gaussCoords;

	/** The two dimensional array containing the product of POSSIBLE weights of this GaussPoint. */
	private double[][] gaussWeights;

	public static final int GAUSS = 1;
	public static final int AREA_GAUSS = 2;
	public static final int VOLUME_GAUSS = 3;
	public static final int LOGARITHMIC = 4;
	
	/** 
	 * Returns the gaussCoord of this IntegrationPoint.
	 * @param a The integration order which this IntegrationPoint will be used.
	 * @param b The number of AreaGaussPoint.
	 * @return the gaussCoord of this IntegrationPoint.
	 */
	public double getCoord(int a, int b) {
		return gaussCoords[a][b];
	}

	/** 
	 * Returns the weight of this IntegrationPoint.
	 * @param a The integration order which this IntegrationPoint will be used.
	 * @param b The number of AreaGaussPoint.
	 * @return the weight of this IntegrationPoint.
	 */
	public double getWeight(int a, int b) {
		return gaussWeights[a][b];
	}

	/**
	 * @return the gaussCoords
	 */
	public double[][] getGaussCoords() {
		return gaussCoords;
	}

	/**
	 * @param gaussCoords the gaussCoords to set
	 */
	public void setGaussCoords(double[][] gaussCoords) {
		this.gaussCoords = gaussCoords;
	}

	/**
	 * @return the gaussWeights
	 */
	public double[][] getGaussWeights() {
		return gaussWeights;
	}

	/**
	 * @param gaussWeights the gaussWeights to set
	 */
	public void setGaussWeights(double[][] gaussWeights) {
		this.gaussWeights = gaussWeights;
	}
	
	/**
	 * @param type The type instance to create.
	 * @return The instance asked.
	 */
	
	public static IntegrationPoint createInstance(int type) {
		IntegrationPoint ip = null;
		switch (type) {
		case 1:
			ip = new GaussPoint();
			break;
			
		case 2:
			ip = new AreaGaussPoint();
			break;
			
		case 3:
			ip = new VolumeGaussPoint();
			break;
			
		case 4:
			ip = new LogarithmicGaussPoint();
			break;
		default:
			break;
		}
		
		return ip;
	}
	
}
