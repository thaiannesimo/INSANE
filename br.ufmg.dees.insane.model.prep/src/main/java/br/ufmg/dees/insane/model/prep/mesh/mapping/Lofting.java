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

/**
 * A class to represents a lofting mapping.
 * @author Brugiolo, Marcos & Ferreira, Reginaldo & Pitangueira, Roque
 * @since January, 2005
 * @version 14/12/2007
 */
public class Lofting extends Transfinite {
	
	private int transverseCurvePoints;
	private int nPointsPerElement;
	
//  ****************************************************************************
	
	/**
	 * A class to represents a bilinear mapping.
	 * @author Brugiolo, Marcos & Ferreira, Reginaldo & Pitangueira, Roque
	 * @since January, 2005
	 * @version 05/12/2007
	 */
	public Lofting() {
	}

	/**
	 * @return the transverseCurvePoints
	 */
	public int getTransverseCurvePoints() {
		return transverseCurvePoints;
	}

	/**
	 * @param transverseCurvePoints the transverseCurvePoints to set
	 */
	public void setTransverseCurvePoints(int transverseCurvePoints) {
		this.transverseCurvePoints = transverseCurvePoints;
	}

	/**
	 * @return the nPointsPerElement
	 */
	public int getNPointsPerElement() {
		return nPointsPerElement;
	}

	/**
	 * @param pointsPerElement the nPointsPerElement to set
	 */
	public void setNPointsPerElement(int pointsPerElement) {
		nPointsPerElement = pointsPerElement;
	}
	
//  ****************************************************************************
}
