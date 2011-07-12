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
 * A class representing a Gauss Point.
 * @author Marcelo Lucas, Roque Pitangueira
 * @since May 2004
 */
public class GaussPoint extends IntegrationPoint {

	/** The two dimensional array containing the POSSIBLE coordinates of this GaussPoint. */
	private static final double[][] POINT_GAUSS_COORDS = {
		// 1 point
		{ 0.0 },
		// 2 points
		{ -Math.sqrt(1.0 / 3.0), Math.sqrt(1.0 / 3.0) },
		// 3 points
		{ -0.7745966692, 0.0, 0.7745966692 },
		// 4 points
		{ -0.8611363116, -0.3399810436, 0.8611363116, 0.3399810436 },
		// 5 points
		{ -0.9061798459, -0.5384693101, 0.0, 0.9061798459, 0.5384693101 },
		// 6 points
		{ -0.9324695142, -0.6612093865, -0.2386191861, 0.9324695142, 0.6612093865, 0.2386191861 },
		// 7 points
		{ -0.9491079123, -0.7415311856, -0.4058451514, 0.0, 0.9491079123, 0.7415311856, 0.4058451514 },
		// 8 points
		{ -0.9602898565, -0.7966664774, -0.5255324099, -0.1834346425, 0.9602898565, 0.7966664774, 0.5255324099, 0.1834346425 },
		// 9 points
		{ -0.968160239507626, -0.836031107326637, -0.6133714327005903, -0.3242534234038088, 0.0, 0.3242534234038088, 0.6133714327005908, 0.836031107326635, 0.968160239507627 },
		// 10 points
		{ -0.973906528517172, -0.865063366688984, -0.6794095682990246, -0.433395394129247, -0.1488743389816312, 0.1488743389816312, 0.433395394129247, 0.6794095682990246, 0.865063366688984, 0.973906528517172 }, 
		// 11 points
		{ -0.97822865814604, -0.88706259976812, -0.7301520055740422, -0.5190961292068116, -0.2695431559523449, 0.0, 0.2695431559523449, 0.5190961292068117, 0.73015200557405, 0.887062599768093, 0.978228658146058 },
		// 12 points
		{ -0.981560634246732, -0.904117256370452, -0.7699026741943177, -0.5873179542866143, -0.3678314989981804, -0.1252334085114688, 0.1252334085114688, 0.3678314989981804, 0.5873179542866143, 0.7699026741943177, 0.904117256370452, 0.981560634246732 } };

	/** The vector containing the product of POSSIBLE weights of this GaussPoint. */
	private static final double[][] POINT_GAUSS_WEIGHTS = {
		// weight for 1 point
		{ 2.0 },
		// weights for 2 points
		{ 1.0, 1.0 },
		// weights for 3 points
		{ 0.5555555556, 0.8888888889, 0.5555555556 },
		// weights for 4 points
		{ 0.3478548451, 0.6521451549, 0.3478548451, 0.6521451549 },
		// weights for 5 points
		{ 0.2369268851, 0.4786286705, 0.5688888889, 0.2369268851, 0.4786286705 },
		// weights for 6 points
		{ 0.1713244924, 0.3607615730, 0.4679139346, 0.1713244924, 0.3607615730, 0.4679139346 },
		// weights for 7 points
		{ 0.1294849662, 0.2797053915, 0.3818300505, 0.4179591837, 0.1294849662, 0.2797053915, 0.3818300505 },
		// weights for 8 points
		{ 0.1012285363, 0.2223810345, 0.3137066459, 0.3626837834, 0.1012285363, 0.2223810345, 0.3137066459, 0.3626837834 },
		// weights for 9 points
		{0.0812743883615759, 0.1806481606948543, 0.2606106964029356, 0.3123470770400029, 0.3302393550012597, 0.3123470770400025, 0.2606106964029353, 0.1806481606948577, 0.0812743883615721 },
		// weights for 10 points
		{0.06667134430868681, 0.149451349150573, 0.2190863625159832, 0.2692667193099968, 0.2955242247147529, 0.2955242247147529, 0.2692667193099968, 0.2190863625159832, 0.149451349150573, 0.06667134430868681 },
		// weights for 11 points
		{0.05566856711621584, 0.1255803694648743, 0.1862902109277404, 0.2331937645919927, 0.2628045445102466, 0.2729250867779006, 0.2628045445102466, 0.2331937645919933, 0.1862902109277339, 0.1255803694649132, 0.05566856711616958 },
		// weights for 12 points
		{0.04717533638647547, 0.1069393259953637, 0.1600783285433586, 0.2031674267230672, 0.2334925365383534, 0.2491470458134027, 0.2491470458134027, 0.2334925365383534, 0.2031674267230672, 0.1600783285433586, 0.1069393259953637, 0.04717533638647547 } };
		

	/** 
	 * Constructs a Gauss point.
	 */
	public GaussPoint() {
		this.setGaussCoords(POINT_GAUSS_COORDS);
		this.setGaussWeights(POINT_GAUSS_WEIGHTS);
	}

}
