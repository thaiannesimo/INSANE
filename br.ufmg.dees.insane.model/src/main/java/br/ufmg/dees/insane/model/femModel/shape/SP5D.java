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

import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementArea;
import br.ufmg.dees.insane.model.femModel.node.ElementLine;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.ElementVolume;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A class representing square pyramid shape. With 5 nodes, degenerated from a H8.
 * @author Filipe Emanuel
 * @since August 2012 */
public class SP5D extends Shape implements Serializable {
	
	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	public IVector getShapeFunction(double[] g, IMatrix cN)	{

		IVector n = new IVector(5);		

		double dXsi = g[0];
		double dEta = g[1];
		double dZet = g[2];

		double dPxs = 1. + dXsi;
		double dMxs = 1. - dXsi;
		double dPet = 1. + dEta;
		double dMet = 1. - dEta;
		double dPze = 1. + dZet;
		double dMze = 1. - dZet;

		n.setElement(0, 0.125 * dPxs * dPet * dPze);
		n.setElement(1, 0.125 * dPxs * dMet * dPze);
		n.setElement(2, 0.125 * dPxs * dMet * dMze);
		n.setElement(3, 0.125 * dPxs * dPet * dMze);
		n.setElement(4, 0.125 * dMxs);

		return n;
		
	}

	/** {@inheritDoc} */	
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
		
		IMatrix n = new IMatrix(3, 5);

		double dXsi = g[0];
		double dEta = g[1];
		double dZet = g[2];

		double dPxs = 1. + dXsi;
		double dPet = 1. + dEta;
		double dMet = 1. - dEta;
		double dPze = 1. + dZet;
		double dMze = 1. - dZet;

		n.setElement(0, 0,  0.125 * dPet * dPze);
		n.setElement(0, 1,  0.125 * dMet * dPze);
		n.setElement(0, 2,  0.125 * dMet * dMze);
		n.setElement(0, 3,  0.125 * dPet * dMze); 
		n.setElement(0, 4, -0.125);

		n.setElement(1, 0,  0.125 * dPxs * dPze);
		n.setElement(1, 1, -0.125 * dPxs * dPze);
		n.setElement(1, 2, -0.125 * dPxs * dMze);
		n.setElement(1, 3,  0.125 * dPxs * dMze); 
		n.setElement(1, 4,  0.0);
		
		n.setElement(2, 0,  0.125 * dPxs * dPet);
		n.setElement(2, 1,  0.125 * dPxs * dMet);
		n.setElement(2, 2, -0.125 * dPxs * dMet);
		n.setElement(2, 3, -0.125 * dPxs * dPet); 
		n.setElement(2, 4,  0.0);

		return n;
		
	}

	/** {@inheritDoc} */
	public IMatrix getNaturalNodalCoords() {

		IMatrix natCoords = new IMatrix(3, 5);

		// (* 1st Node *)
		natCoords.setElement(0, 0, 1);
		natCoords.setElement(1, 0, -1);
		natCoords.setElement(2, 0, 0);
		
		// (* 2nd Node *)
		natCoords.setElement(0, 1, 1);
		natCoords.setElement(1, 1, 1);
		natCoords.setElement(2, 1, 0);
		
		// (* 3rd Node *)
		natCoords.setElement(0, 2, -1);		
		natCoords.setElement(1, 2, 0);
		natCoords.setElement(2, 2, 0);
		
		// (* 4th Node *)
		natCoords.setElement(0, 3, -1);		
		natCoords.setElement(1, 3, 0);
		natCoords.setElement(2, 3, 0);

		// (* 5th Node *)
		natCoords.setElement(0, 4, -1);		
		natCoords.setElement(1, 4, 0);
		natCoords.setElement(2, 4, 0);

		return natCoords;
	}

	/** {@inheritDoc} */
	public String getType() {
		return "T3B";
	}

	/** {@inheritDoc} */
	public int getNumberOfNodes() {
		return 3;
	}

	@Override
	public IMatrix getSecondDerivedShapeFunction(double[] g, IMatrix cN) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ElementLine> getLines(ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ElementArea> getAreas(ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ElementVolume> getVolumes(ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean isCombinable(Element a) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public Element getElement() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Shape getVolumeShape() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Shape getAreaShape() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Shape getLineShape() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int getIntegrationOrder() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int[] getDerivedIntegrationOrder() {
		// TODO Auto-generated method stub
		return null;
	}
	
}
