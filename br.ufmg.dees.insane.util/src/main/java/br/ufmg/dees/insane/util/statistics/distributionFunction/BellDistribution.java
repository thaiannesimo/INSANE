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
package br.ufmg.dees.insane.util.statistics.distributionFunction;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A class representing alpha function of a nonlocal analysis.
 * @author Samuel Silva Penna
 * @since October 2010 (11/10/2010)
 */
public class BellDistribution extends Alpha{
	
	//cstk = 15.0/16.0;              in unidimensional case
	//cstk = Math.cbrt(3.0/4.0)      in bidimensional case
	//cstk = Math.cbrt(105.0/192.0); in tridimensional case
	private double cstk;
	
	/** The method returns the alpha value.
	 * @param dist the parameter distance from the "origin" point.
	 * @return the alhpa value.
	 */
	public double getValue(IPoint3d point){
		double diml = this.getDiml();
		double dist = point.distance(this.getOrigin());
		double alpha = Math.pow(1.0-(Math.pow(dist/(cstk*diml), 2)), 2);
		if(dist>diml){
			alpha = 0.0;
		}
		return alpha;
	}
	
	/**
	 * Return the double.
	 * @return the cstk the double.
	 */
	public double getCstk() {
		return cstk;
	}

	/**
	 * Set the double to cstk.
	 * @param cstk the cstk to set
	 */
	public void setCstk(double cstk) {
		this.cstk = cstk;
	}
	
}
