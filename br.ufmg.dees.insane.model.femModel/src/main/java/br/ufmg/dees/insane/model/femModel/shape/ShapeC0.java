/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2005
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.model.femModel.shape;

import java.io.Serializable;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/** 
 * A class representing Shape functions of C0 continuity
 * @author Marcos Fonseca & Roque Pitanguiera
 * @since December 2005, last modified September 2007
 */
public abstract class ShapeC0 implements Shape, Serializable {

	@Override
	public IMatrix getSecondDerivedShapeFunction(double[] g, IMatrix c) {
		return null;
	}

	/** 
	 * Returns the natural coordinates of the points to exact integration of this shape function times itself.
	 * @return The matrix with the natural coordinates per column.
	 */
	public abstract IMatrix getIntegrationPointsNaturalCoords();
	
	/** 
	 * Returns the weights of the points to exact integration of this shape function times itself.
	 * @return The vector with the weights per column.
	 */
	public abstract IVector getIntegrationPointsWeights();
	
	/**
	 * Returns the number of points in one direction to exact integration of this shape function times itself.
	 * @return The number of points to exact integration
	 */
//	public abstract int getIntegrationOrder();
	
	/** 
	 * Returns the integration order to exact integration of the derived of this shape function times itself.
	 * @return An array of 3 positions with the integration orders.
	 */
//	public abstract int[] getDerivedIntegrationOrder();

}