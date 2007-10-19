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
import java.util.ArrayList;

import br.ufmg.dees.insane.model.femModel.node.ElementArea;
import br.ufmg.dees.insane.model.femModel.node.ElementLine;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;


/**
 * A class representing a shape function for the T4 tetrahedral element.
 * @author Marcelo Lucas, Samuel Penna, Roque Pitangueira
 * @since August 2004, last modified September 2007
 */
public class Tetra4 extends NCSTetrahedral implements Serializable{
	
	private static final long serialVersionUID = 1L;

	@Override
	public IVector getShapeFunction(double[] g, IMatrix cN) {
		double a = g[0];
		double b = g[1];
		double c = g[2];

		IVector n = new IVector(4);

		double n0 = (1-a-b-c);
		double n1 = (a);
		double n2 = (b);
		double n3 = (c);

		n.setElement(0,n0);
		n.setElement(1,n1);
		n.setElement(2,n2);
		n.setElement(3,n3);

		return (n);
	}

	@Override
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
		IMatrix dl = new IMatrix(3,4);

		//derivadas em relacao a xi (a = xi e b = eta e c = zeta)
		double dl0 = (-1);
		double dl1 = (1);
		double dl2 = (0);
		double dl3 = (0);
		//derivadas em relacao a eta (a = xi e b = eta e c = zeta)
		double dl4 = (-1);
		double dl5 = (0);
		double dl6 = (1);
		double dl7 = (0);
		//derivadas em relacao a zeta (a = xi e b = eta e c = zeta)
		double dl8 = (-1);
		double dl9 = (0);
		double dl10 = (0);
		double dl11 = (1);

		//derivadas em relacao a xi na linha 0 da IMatrix
		dl.setElement(0,0,dl0);
		dl.setElement(0,1,dl1);
		dl.setElement(0,2,dl2);
		dl.setElement(0,3,dl3);
		//derivadas em relacao a eta na linha 1 da IMatrix
		dl.setElement(1,0,dl4);
		dl.setElement(1,1,dl5);
		dl.setElement(1,2,dl6);
		dl.setElement(1,3,dl7);
		//derivadas em relacao a zeta na linha 2 da IMatrix
		dl.setElement(2,0,dl8);
		dl.setElement(2,1,dl9);
		dl.setElement(2,2,dl10);
		dl.setElement(2,3,dl11);

		return (dl);
	}

	@Override
	public IMatrix getNaturalNodalCoords() {

		IMatrix natCoords = new IMatrix(3,4);

		//coordenadas naturais de xi
		natCoords.setElement(0,0,1);
		natCoords.setElement(0,1,0);
		natCoords.setElement(0,2,0);
		natCoords.setElement(0,3,0);
		//coordenadas naturais de eta
		natCoords.setElement(1,0,0);
		natCoords.setElement(1,1,1);
		natCoords.setElement(1,2,0);
		natCoords.setElement(1,3,0);
		//coordenadas naturais de zeta
		natCoords.setElement(2,0,0);
		natCoords.setElement(2,1,0);
		natCoords.setElement(2,2,1);
		natCoords.setElement(2,3,0);

		return natCoords;
	}

	@Override
	public String getType() {
		return "Tetra4";
	}

	@Override
	public NaturalCoordsShape getLineShape() {
		return new L2();
	}

	@Override
	public NaturalCoordsShape getAreaShape() {
		return new T3();
	}

	@Override
	public NaturalCoordsShape getVolumeShape() {
		return new Tetra4();
	}

	@Override
	public int getIntegrationOrder() {
		return 1;
	}

	@Override
	public int[] getDerivedIntegrationOrder() {
		int[] a = {4};
		return a;
	}

	@Override
	public int getNumberOfNodes() {
		return 4;
	}
	
	//The following private methods generate the twelve lines of this tetrahedral shape
	protected ElementLine getL1(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
		nodes.add(incidence.get(0)); nodes.add(incidence.get(1));
		IMatrix coords = new IMatrix(4,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, 0.5*(1-integrationCoords.getElement(0,k)));
			coords.setElement(1, k, 0.5*(1+integrationCoords.getElement(0,k)));
			coords.setElement(2, k, 0.0);
			coords.setElement(3, k, 0.0);
		}
		ElementLine L = new ElementLine();
		L.setNodes(nodes);
		L.setIntegrationPoints(coords);
		return L;
	}
	protected ElementLine getL2(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
		nodes.add(incidence.get(1)); nodes.add(incidence.get(3));
		IMatrix coords = new IMatrix(4,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, 0.0);
			coords.setElement(1, k, 0.5*(1-integrationCoords.getElement(0,k)));
			coords.setElement(2, k, 0.0);
			coords.setElement(3, k, 0.5*(1+integrationCoords.getElement(0,k)));
		}
		ElementLine L = new ElementLine();
		L.setNodes(nodes);
		L.setIntegrationPoints(coords);
		return L;
	}
	protected ElementLine getL3(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
		nodes.add(incidence.get(3)); nodes.add(incidence.get(0));
		IMatrix coords = new IMatrix(4,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, 0.5*(1+integrationCoords.getElement(0,k)));
			coords.setElement(1, k, 0.0);
			coords.setElement(2, k, 0.0);
			coords.setElement(3, k, 0.5*(1-integrationCoords.getElement(0,k)));
		}
		ElementLine L = new ElementLine();
		L.setNodes(nodes);
		L.setIntegrationPoints(coords);
		return L;
	}
	protected ElementLine getL4(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
		nodes.add(incidence.get(2)); nodes.add(incidence.get(3));
		IMatrix coords = new IMatrix(4,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, 0.0);
			coords.setElement(1, k, 0.0);
			coords.setElement(2, k, 0.5*(1-integrationCoords.getElement(0,k)));
			coords.setElement(3, k, 0.5*(1+integrationCoords.getElement(0,k)));
		}
		ElementLine L = new ElementLine();
		L.setNodes(nodes);
		L.setIntegrationPoints(coords);
		return L;
	}
	protected ElementLine getL5(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
		nodes.add(incidence.get(1)); nodes.add(incidence.get(2));
		IMatrix coords = new IMatrix(4,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, 0.0);
			coords.setElement(1, k, 0.5*(1-integrationCoords.getElement(0,k)));
			coords.setElement(2, k, 0.5*(1+integrationCoords.getElement(0,k)));
			coords.setElement(3, k, 0.0);
		}
		ElementLine L = new ElementLine();
		L.setNodes(nodes);
		L.setIntegrationPoints(coords);
		return L;
	}
	protected ElementLine getL6(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
		nodes.add(incidence.get(2)); nodes.add(incidence.get(0));
		IMatrix coords = new IMatrix(4,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, 0.5*(1+integrationCoords.getElement(0,k)));
			coords.setElement(1, k, 0.0);
			coords.setElement(2, k, 0.5*(1-integrationCoords.getElement(0,k)));
			coords.setElement(3, k, 0.0);
		}
		ElementLine L = new ElementLine();
		L.setNodes(nodes);
		L.setIntegrationPoints(coords);
		return L;
	}

	//The following private methods generate the six areas of this tetrahedral shape
	protected ElementArea getA1(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(3);
		nodes.add(incidence.get(0)); nodes.add(incidence.get(1)); nodes.add(incidence.get(3));
		IMatrix coords = new IMatrix(4,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, integrationCoords.getElement(0,k));
			coords.setElement(1, k, integrationCoords.getElement(1,k));
			coords.setElement(2, k, 0.0);
			coords.setElement(3, k, integrationCoords.getElement(2,k));
		}
		ElementArea A = new ElementArea();
		A.setNodes(nodes);
		A.setIntegrationPoints(coords);
		return A;
	}
	protected ElementArea getA2(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(3);
		nodes.add(incidence.get(1)); nodes.add(incidence.get(2)); nodes.add(incidence.get(3));
		IMatrix coords = new IMatrix(4,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, 0.0);
			coords.setElement(1, k, integrationCoords.getElement(0,k));
			coords.setElement(2, k, integrationCoords.getElement(1,k));
			coords.setElement(3, k, integrationCoords.getElement(2,k));
		}
		ElementArea A = new ElementArea();
		A.setNodes(nodes);
		A.setIntegrationPoints(coords);
		return A;
	}
	protected ElementArea getA3(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(4);
		nodes.add(incidence.get(4)); nodes.add(incidence.get(5)); nodes.add(incidence.get(6)); nodes.add(incidence.get(7));
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, integrationCoords.getElement(0,k));
			coords.setElement(1, k, integrationCoords.getElement(1,k));
			coords.setElement(2, k, 1.0);
		}
		ElementArea A = new ElementArea();
		A.setNodes(nodes);
		A.setIntegrationPoints(coords);
		return A;
	}
	protected ElementArea getA4(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(4);
		nodes.add(incidence.get(4)); nodes.add(incidence.get(5)); nodes.add(incidence.get(6)); nodes.add(incidence.get(7));
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, integrationCoords.getElement(0,k));
			coords.setElement(1, k, integrationCoords.getElement(1,k));
			coords.setElement(2, k, 1.0);
		}
		ElementArea A = new ElementArea();
		A.setNodes(nodes);
		A.setIntegrationPoints(coords);
		return A;
	}
}