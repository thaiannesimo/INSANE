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
package br.ufmg.dees.insane.model.femModel.shape;

import java.io.Serializable;
import java.util.ArrayList;

/** A class representing a shape function for the SET3 element.
 * @author Filipe Emanuel, Rodrigo Peixoto
 * @since April 2013 */
public class BT3 extends T3 implements SubElementable, Serializable  {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	public String getType() {
		return "BT3";
	}

	/** {@inheritDoc} */
	public Shape getSubElementShape() {
		return new BT3();
	}

	/** {@inheritDoc} */
	public ArrayList<ArrayList<Integer>> getSubElementsNodesNumbers(int n) {

		return null;

	}

	/** {@inheritDoc} */
	public Shape getBoundaryShape() {
		return new BL2();
	}

	/** {@inheritDoc} */
	public  ArrayList<ArrayList<Integer>> getBoundariesNodesNumbers() {

		ArrayList<ArrayList<Integer>> eBoundary = new ArrayList<ArrayList<Integer>>();

		ArrayList<Integer> boundary1 = new ArrayList<Integer>();
		boundary1.add(1);
		boundary1.add(2);
		eBoundary.add(boundary1);

		ArrayList<Integer> boundary2 = new ArrayList<Integer>();
		boundary2.add(2);
		boundary2.add(3);
		eBoundary.add(boundary2);

		ArrayList<Integer> boundary3 = new ArrayList<Integer>();
		boundary3.add(3);
		boundary3.add(1);
		eBoundary.add(boundary3);

		return eBoundary;

	}
	
	/** {@inheritDoc} */
	public int getNumberOfNaturalCoords() {
		return 2;
	}

}
