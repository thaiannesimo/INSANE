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
package br.ufmg.dees.insane.materialMedia.material;


/**
 * A class representing Damage Material.
 * 
 * @author Samuel Silva Penna
 * @since May 2009
 */
public interface Damagable {

	/** The tension resistance limit of this Material . */
	public static final String KAPPA_0 = "KAPPA_0";
	
	/** The tension resistance limit of this Material . */
	public static final String KAPPA_0_T = "KAPPA_0_T";
	
	/**
	 * Return an specified secant material properties.
	 * @param eps equivalente strain.
	 * @return an secant material properties
	 */
	public double getDamageS(double eps); 

	/**
	 * Return an specified tangent material properties.
	 * @param eps equivalente strain.
	 * @return an tangent material properties
	 */
	public double getDamageT(double eps);
	
	/**
	 * Return an specified secant material properties.
	 * @param eps the current equivalent strain.
	 * @param alpha the maximum damage.
	 * @param betha the variational damage
	 * @param ko the limit.
	 * @return the secant damage propertie
	 */
	public double getDamageS(double eps, double alpha, double betha, double ko); 

	/**
	 * Return an specified secant material properties.
	 * @param eps the current equivalent strain.
	 * @param alpha the maximum damage.
	 * @param betha the variational damage
	 * @param ko the limit.
	 * @return the tangent damage propertie
	 */
	public double getDamageT(double eps, double alpha, double betha, double ko);

	

}
