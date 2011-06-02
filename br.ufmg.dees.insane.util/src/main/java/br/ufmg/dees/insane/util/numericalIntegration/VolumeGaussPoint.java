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
 * A class representing a VolumeGaussPoint for Volume coordinates.
 * @author Marcelo Lucas, Roque Pitangueira
 * @since September 2004
 */
public class VolumeGaussPoint extends IntegrationPoint {
	
	/** The two dimensional array representing the volume coordinates for this VolumeGaussPoint. */
	private static final double[][] VOLUME_GAUSS_COORDS = {
		// 1 points
		{ 0.25, 0.25, 0.25, 0.25 },
		// 2 points
		{ 0, 0, 0, 0, 0, 0, 0, 0 },
		// 3 points
		{ 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
		// 4 points
		{ 0.58541020, 0.13819660, 0.13819660, 0.13819660, 0.13819660, 0.58541020, 0.13819660, 0.13819660, 0.13819660, 0.13819660, 0.58541020, 0.13819660, 0.13819660, 0.13819660, 0.13819660, 0.58541020 },
		// 5 points
		//{ 0.25, 0.25, 0.25, 0.25, 0.33333333333333333, 0.166666666666666667, 0.166666666666666667, 0.166666666666666667, 0.166666666666666667, 0.333333333333, 0.166666666666666667, 0.166666666666666667, 0.166666666666666667, 0.166666666666666667, 0.333333333333333, 0.166666666666666667, 0.166666666666666667, 0.166666666666666667, 0.166666666666666667, 0.33333333333333333 }, };
	    { 0.25, 0.25, 0.25, 0.25, 0.5, 0.166666666666666667, 0.166666666666666667, 0.166666666666666667, 0.166666666666666667, 0.5, 0.166666666666666667, 0.166666666666666667, 0.166666666666666667, 0.166666666666666667, 0.5, 0.166666666666666667, 0.166666666666666667, 0.166666666666666667, 0.166666666666666667, 0.5 },
		// 6 points
		{ 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
		// 7 points
		{ 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
		// 8 points
		{ 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
		// 9 points
		{ 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
		// 10 points
		{ 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
	    // 11 points	
	    { 0.25, 0.25, 0.25, 0.25, 0.785714285714286, 0.071428571428571, 0.071428571428571, 0.071428571428571, 0.071428571428571, 0.785714285714286, 0.071428571428571, 0.071428571428571, 0.071428571428571, 0.071428571428571, 0.785714285714286, 0.071428571428571, 0.071428571428571, 0.071428571428571, 0.071428571428571, 0.785714285714286, 0.399403576166799, 0.399403576166799, 0.100596423833201, 0.100596423833201, 0.399403576166799, 0.100596423833201, 0.399403576166799, 0.100596423833201, 0.399403576166799, 0.100596423833201, 0.100596423833201, 0.399403576166799, 0.100596423833201, 0.399403576166799, 0.399403576166799, 0.100596423833201, 0.100596423833201, 0.399403576166799, 0.100596423833201, 0.399403576166799, 0.100596423833201, 0.100596423833201, 0.399403576166799, 0.399403576166799}};
	
	
	/** The two dimensional array representing the weights related to the volume coordinates for this VolumeGaussPoint. */
	private static final double[][] VOLUME_GAUSS_WEIGHTS = {
		// 1 points
		{ 1 },
		// 2 points
		{ 0, 0 },
		// 3 points
		{ 0, 0, 0 },
		// 4 points
		{ 0.25, 0.25, 0.25, 0.25 },
		// 5 points
		{ -0.8, 0.45, 0.45, 0.45, 0.45 },
		// 6 points
		{ 0, 0, 0, 0, 0, 0 },
		// 7 points
		{ 0, 0, 0, 0, 0, 0, 0 },
		// 8 points
		{ 0, 0, 0, 0, 0, 0, 0, 0 },
		// 9 points
		{ 0, 0, 0, 0, 0, 0, 0, 0, 0 },
		// 10 points
		{ 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
       // 11 points
	    { -0.0131555555555555, 0.0076222222222222, 0.0076222222222222, 0.0076222222222222, 0.0076222222222222, 0.0248888888888888888, 0.0248888888888888888, 0.0248888888888888888, 0.0248888888888888888, 0.0248888888888888888, 0.0248888888888888888} };

	/** 
	 * Constructs an Volume Gauss point.
	 */
	public VolumeGaussPoint() {
		this.setGaussCoords(VOLUME_GAUSS_COORDS);
		this.setGaussWeights(VOLUME_GAUSS_WEIGHTS);
	}

}
