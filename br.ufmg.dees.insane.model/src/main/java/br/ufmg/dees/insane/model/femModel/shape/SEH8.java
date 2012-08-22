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

/** A class representing a shape function for the SEH8 element.
 * @author Filipe Emanuel, Roque Pitangueira
 * @since August 2012 */

public class SEH8 extends H8 implements SubElementable, Serializable  {
	
	private static final long serialVersionUID = 1L;
	
	/** {@inheritDoc} */
	public String getType() {
		return "SEH8";
	}
	
	/** {@inheritDoc} */
	public Shape getSubElementShape() {
		return new SEH8();
	}
	
	/** {@inheritDoc} */
	public ArrayList<ArrayList<Integer>> getSubElementsNodesNumbers(int n) {
		
		ArrayList<ArrayList<Integer>> subElements = new ArrayList<ArrayList<Integer>>();

		ArrayList<Integer> e1 = new ArrayList<Integer>();
		ArrayList<Integer> e2 = new ArrayList<Integer>();
		ArrayList<Integer> e3 = new ArrayList<Integer>();
		
		for (int i = 0; i < 4; i++) { e1.add(n); e2.add(n); e3.add(n); }
		
		switch (n) {
		case 1:			

			e1.add(5);
			e1.add(6);
			e1.add(7);
			e1.add(8);
			subElements.add(e1);

			e2.add(2);
			e2.add(3);
			e2.add(7);
			e2.add(6);
			subElements.add(e2);

			e3.add(4);
			e3.add(8);
			e3.add(7);
			e3.add(3);
			subElements.add(e3);	

			break;
		case 2:

			e1.add(6);
			e1.add(7);
			e1.add(8);
			e1.add(5);
			subElements.add(e1);

			e2.add(1);
			e2.add(5);
			e2.add(8);
			e2.add(4);
			subElements.add(e2);

			e3.add(3);
			e3.add(4);
			e3.add(8);
			e3.add(7);
			subElements.add(e3);	

			break;
		case 3:

			e1.add(7);
			e1.add(8);
			e1.add(5);
			e1.add(6);
			subElements.add(e1);

			e2.add(4);
			e2.add(1);
			e2.add(5);
			e2.add(8);
			subElements.add(e2);

			e3.add(2);
			e3.add(6);
			e3.add(5);
			e3.add(1);
			subElements.add(e3);	

			break;
		case 4:

			e1.add(8);
			e1.add(5);
			e1.add(6);
			e1.add(7);
			subElements.add(e1);

			e2.add(1);
			e2.add(2);
			e2.add(6);
			e2.add(5);
			subElements.add(e2);

			e3.add(3);
			e3.add(7);
			e3.add(6);
			e3.add(2);
			subElements.add(e3);	

			break;
		case 5:

			e1.add(1);
			e1.add(4);
			e1.add(3);
			e1.add(2);
			subElements.add(e1);

			e2.add(8);
			e2.add(7);
			e2.add(3);
			e2.add(4);
			subElements.add(e2);

			e3.add(6);
			e3.add(2);
			e3.add(3);
			e3.add(7);
			subElements.add(e3);		

			break;
		case 6:

			e1.add(7);
			e1.add(3);
			e1.add(4);
			e1.add(8);
			subElements.add(e1);

			e2.add(5);
			e2.add(8);
			e2.add(4);
			e2.add(1);
			subElements.add(e2);

			e3.add(2);
			e3.add(1);
			e3.add(4);
			e3.add(3);
			subElements.add(e3);	

			break;
		case 7:

			e1.add(3);
			e1.add(2);
			e1.add(1);
			e1.add(4);
			subElements.add(e1);

			e2.add(8);
			e2.add(4);
			e2.add(1);
			e2.add(5);
			subElements.add(e2);

			e3.add(6);
			e3.add(5);
			e3.add(1);
			e3.add(2);
			subElements.add(e3);	

			break;
		case 8:

			e1.add(5);
			e1.add(1);
			e1.add(2);
			e1.add(6);
			subElements.add(e1);

			e2.add(7);
			e2.add(6);
			e2.add(2);
			e2.add(3);
			subElements.add(e2);

			e3.add(4);
			e3.add(3);
			e3.add(2);
			e3.add(1);		
			subElements.add(e3);	

			break;
		default:			
			throw new UnsupportedOperationException("Operation not supported");			
		}

		return subElements;
		
	}
	
	/** {@inheritDoc} */
	public Shape getBoundaryShape() {
		return new SEQ4();
	}
	
	/** {@inheritDoc} */
	public  ArrayList<ArrayList<Integer>> getBoundariesNodesNumbers() {
		
		ArrayList<ArrayList<Integer>> eBoundary = new ArrayList<ArrayList<Integer>>();

		ArrayList<Integer> boundary1 = new ArrayList<Integer>();
		boundary1.add(1);
		boundary1.add(2);
		boundary1.add(6);
		boundary1.add(5);
		eBoundary.add(boundary1);
		
		ArrayList<Integer> boundary2 = new ArrayList<Integer>();
		boundary2.add(2);
		boundary2.add(3);
		boundary2.add(7);
		boundary2.add(6);
		eBoundary.add(boundary2);
		
		ArrayList<Integer> boundary3 = new ArrayList<Integer>();
		boundary3.add(3);
		boundary3.add(4);
		boundary3.add(8);
		boundary3.add(7);
		eBoundary.add(boundary3);
		
		ArrayList<Integer> boundary4 = new ArrayList<Integer>();
		boundary4.add(4);
		boundary4.add(1);
		boundary4.add(5);
		boundary4.add(8);
		eBoundary.add(boundary4);
		
		ArrayList<Integer> boundary5 = new ArrayList<Integer>();
		boundary5.add(1);
		boundary5.add(4);
		boundary5.add(3);
		boundary5.add(2);
		eBoundary.add(boundary5);
		
		ArrayList<Integer> boundary6 = new ArrayList<Integer>();
		boundary6.add(5);
		boundary6.add(6);
		boundary6.add(7);
		boundary6.add(8);
		eBoundary.add(boundary6);
		
		return eBoundary;
		
	}

}
