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

package br.ufmg.dees.insane.model.mfreeModel;

import java.util.ArrayList;
import junit.framework.TestCase;
import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreeModel.weight.MfreeWeight;
import br.ufmg.dees.insane.model.mfreeModel.weight.Tensorial;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.weightFunction.CubicSpline;
import br.ufmg.dees.insane.util.weightFunction.WeightFunction;

/** 
 * Unit test for class MfreeNode.
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified May 2009
 **/

public class NodeTest extends TestCase {
	private ArrayList<MfreeNode> nodes;			// a list of nodes

	/** {@inheritDoc} */    
	@Override
	protected void setUp() throws Exception {
		super.setUp();
	}
	
	/**
	 * Unit test for class.
	 **/	
	public final void testNodeWeightFunction() {
		int nNodes = 0; 					// number of field nodes
		double x;							// node x Cartesian coordinate
		double y;							// node y Cartesian coordinate
		double xLength = 2.0;				// length in x direction
		double yLength = 2.0;				// length in y direction
		int nDivX = 4;						// number of divisions in x direction
		int nDivY = 4;						// number of divisions in y direction
		double xStep = xLength / nDivX;		// increment in x direction
		double yStep = yLength / nDivY;		// increment in y direction
		
		nodes = new ArrayList<MfreeNode>();	// list of nodes
		MfreeNode node;						// a node
		IPoint3d coord;						// node Cartesian coordinates
		IVector sd;
		MfreeWeight weight;
		WeightFunction wf;
		
		System.out.println("Test node with cubic spline weight function.");
		
		// Create the field nodes 
		for (int i = 0; i <= nDivX; i++) {
			x = -1.0 + xStep * i;
			for (int j = 0; j <= nDivY; j++) {
				y = -1.0 + yStep * j;
				node = new MfreeNode();
				node.setLabel(Integer.toString(nNodes));
				nNodes++;
				// set this node coordinates
				coord = new IPoint3d();
				coord.setX(x);
				coord.setY(y);
				node.setPoint(coord);
				
				// set this node support domain
				sd = new IVector(2);
				if (Math.abs(x - 1.0) < Math.abs(x + 1.0)) {
					sd.setElement(0, Math.abs(x + 1.0));
				} else {
					sd.setElement(0, Math.abs(x - 1.0));
				}
				if (Math.abs(y - 1.0) < Math.abs(y + 1.0)) {
					sd.setElement(1, Math.abs(y + 1.0));
				} else {
					sd.setElement(1, Math.abs(y - 1.0));
				}
				
				// set the this node's weight
				wf = new CubicSpline();
				weight = new Tensorial();
				weight.setInfluenceDomain(sd);
				weight.setWeightFunction(wf);
				node.setWeight(weight);

				// add this node to the list
				nodes.add(node);
			} // end j
		} // end i
		
		assertEquals("*** Error: number of field nodes ***", 25, nNodes);
	}
}
