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
package br.ufmg.dees.insane.model.prep.mesh.shape;

import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.model.prep.mesh.node.MeshElementArea;
import br.ufmg.dees.insane.model.prep.mesh.node.MeshElementLine;
import br.ufmg.dees.insane.model.prep.mesh.node.MeshElementNode;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;


/**
 * A class representing a shape function for the H8 hexahedral element.
 * @author Marcelo Lucas, Samuel Penna, Roque Pitangueira
 * @since August 2004, last modified September 2007
 */
public class H8 extends NCSHexahedral implements Serializable  {

	private static final long serialVersionUID = 1L;

	@Override
	public IVector getShapeFunction(double[] g, IMatrix cN) {
		double a = g[0];
		double b = g[1];
		double c = g[2];

		IVector n = new IVector(8);

		double n0 = ((0.125)*(1-a)*(1-b)*(1-c));
		double n1 = ((0.125)*(1+a)*(1-b)*(1-c));
		double n2 = ((0.125)*(1+a)*(1+b)*(1-c));
		double n3 = ((0.125)*(1-a)*(1+b)*(1-c));
		double n4 = ((0.125)*(1-a)*(1-b)*(1+c));
		double n5 = ((0.125)*(1+a)*(1-b)*(1+c));
		double n6 = ((0.125)*(1+a)*(1+b)*(1+c));
		double n7 = ((0.125)*(1-a)*(1+b)*(1+c));

		n.setElement(0,n0);
		n.setElement(1,n1);
		n.setElement(2,n2);
		n.setElement(3,n3);
		n.setElement(4,n4);
		n.setElement(5,n5);
		n.setElement(6,n6);
		n.setElement(7,n7);

		return (n);
	}

	@Override
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
		double a = g[0];
		double b = g[1];
		double c = g[2];

		IMatrix dl = new IMatrix(3,8);

		//derivadas em relacao a xi (a = xi e b = eta e c = zeta)
		double dl0 = ((0.125)*(-1)*(1-b)*(1-c));
		double dl1 = ((0.125)*(1-b)*(1-c));
		double dl2 = ((0.125)*(1+b)*(1-c));
		double dl3 = ((0.125)*(-1)*(1+b)*(1-c));
		double dl4 = ((0.125)*(-1)*(1-b)*(1+c));
		double dl5 = ((0.125)*(1-b)*(1+c));
		double dl6 = ((0.125)*(1+b)*(1+c));
		double dl7 = ((0.125)*(-1)*(1+b)*(1+c));
		//derivadas em relacao a eta (a = xi e b = eta e c = zeta)	
		double dl8 = ((0.125)*(-1)*(1-a)*(1-c));
		double dl9 = ((0.125)*(-1)*(1+a)*(1-c));
		double dl10 = ((0.125)*(1+a)*(1-c));
		double dl11 = ((0.125)*(1-a)*(1-c));
		double dl12 = ((0.125)*(-1)*(1-a)*(1+c));
		double dl13 = ((0.125)*(-1)*(1+a)*(1+c));
		double dl14 = ((0.125)*(1+a)*(1+c));
		double dl15 = ((0.125)*(1-a)*(1+c));
		//derivadas em relacao a zeta (a = xi e b = eta e c = zeta)		
		double dl16 = ((0.125)*(-1)*(1-a)*(1-b));
		double dl17 = ((0.125)*(-1)*(1+a)*(1-b));
		double dl18 = ((0.125)*(-1)*(1+a)*(1+b));
		double dl19 = ((0.125)*(-1)*(1-a)*(1+b));
		double dl20 = ((0.125)*(1-a)*(1-b));
		double dl21 = ((0.125)*(1+a)*(1-b));
		double dl22 = ((0.125)*(1+a)*(1+b));
		double dl23 = ((0.125)*(1-a)*(1+b));

		//derivadas em relacao a xi na linha 0 da IMatrix
		dl.setElement(0,0,dl0);
		dl.setElement(0,1,dl1);
		dl.setElement(0,2,dl2);
		dl.setElement(0,3,dl3);
		dl.setElement(0,4,dl4);
		dl.setElement(0,5,dl5);
		dl.setElement(0,6,dl6);
		dl.setElement(0,7,dl7);
		//derivadas em relacao a eta na linha 1 da IMatrix		
		dl.setElement(1,0,dl8);
		dl.setElement(1,1,dl9);
		dl.setElement(1,2,dl10);
		dl.setElement(1,3,dl11);
		dl.setElement(1,4,dl12);
		dl.setElement(1,5,dl13);
		dl.setElement(1,6,dl14);
		dl.setElement(1,7,dl15);
		//derivadas em relacao a zeta na linha 2 da IMatrix		
		dl.setElement(2,0,dl16);
		dl.setElement(2,1,dl17);
		dl.setElement(2,2,dl18);
		dl.setElement(2,3,dl19);
		dl.setElement(2,4,dl20);
		dl.setElement(2,5,dl21);
		dl.setElement(2,6,dl22);
		dl.setElement(2,7,dl23);

		return (dl);
	}

	@Override
	public IMatrix getNaturalNodalCoords() {
		IMatrix natCoords = new IMatrix(3,8);

		//coordenadas naturais de xi
		natCoords.setElement(0,0,-1);
		natCoords.setElement(0,1,1);
		natCoords.setElement(0,2,1);
		natCoords.setElement(0,3,-1);
		natCoords.setElement(0,4,-1);
		natCoords.setElement(0,5,1);
		natCoords.setElement(0,6,1);
		natCoords.setElement(0,7,-1);

		//coordenadas naturais de eta
		natCoords.setElement(1,0,-1);
		natCoords.setElement(1,1,-1);
		natCoords.setElement(1,2,1);
		natCoords.setElement(1,3,1);
		natCoords.setElement(1,4,-1);
		natCoords.setElement(1,5,-1);
		natCoords.setElement(1,6,1);
		natCoords.setElement(1,7,1);

		//coordenadas naturais de zeta
		natCoords.setElement(2,0,-1);
		natCoords.setElement(2,1,-1);
		natCoords.setElement(2,2,-1);
		natCoords.setElement(2,3,-1);
		natCoords.setElement(2,4,1);
		natCoords.setElement(2,5,1);
		natCoords.setElement(2,6,1);
		natCoords.setElement(2,7,1);

		return (natCoords);
	}

	@Override
	public String getType() {
		return "H8";
	}

	@Override
	public NaturalCoordsShape getLineShape() {
		return new L2();
	}

	@Override
	public NaturalCoordsShape getAreaShape() {
		return new Q4();
	}

	@Override
	public NaturalCoordsShape getVolumeShape() {
		return this;
	}

	@Override
	public int getIntegrationOrder() {
		return 2;
	}

	@Override
	public int[] getDerivedIntegrationOrder() {
		int[] a = {2, 2, 2};
		return a;
	}

	@Override
	public int getNumberOfNodes() {
		return 8;
	}




	
	//The following private methods generate the twelve lines of this H8 hexahedral shape
	protected MeshElementLine getL1(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<MeshElementNode> nodes = new ArrayList<MeshElementNode>(2);
		nodes.add(incidence.get(0)); nodes.add(incidence.get(1));
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, integrationCoords.getElement(0,k));
			coords.setElement(1, k, -1.0);
			coords.setElement(2, k, -1.0);
		}
		MeshElementLine L = new MeshElementLine();
		L.setNodes(nodes);
		L.setIntegrationPoints(coords);
		return L;
	}
	protected MeshElementLine getL2(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<MeshElementNode> nodes = new ArrayList<MeshElementNode>(2);
		nodes.add(incidence.get(1)); nodes.add(incidence.get(2));
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, 1.0);
			coords.setElement(1, k, integrationCoords.getElement(0,k));
			coords.setElement(2, k, -1.0);
		}
		MeshElementLine L = new MeshElementLine();
		L.setNodes(nodes);
		L.setIntegrationPoints(coords);
		return L;
	}
	protected MeshElementLine getL3(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<MeshElementNode> nodes = new ArrayList<MeshElementNode>(2);
		nodes.add(incidence.get(2)); nodes.add(incidence.get(3));
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, integrationCoords.getElement(0,k));
			coords.setElement(1, k, 1.0);
			coords.setElement(2, k, -1.0);
		}
		MeshElementLine L = new MeshElementLine();
		L.setNodes(nodes);
		L.setIntegrationPoints(coords);
		return L;
	}
	protected MeshElementLine getL4(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<MeshElementNode> nodes = new ArrayList<MeshElementNode>(2);
		nodes.add(incidence.get(3)); nodes.add(incidence.get(0));
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, -1.0);
			coords.setElement(1, k, integrationCoords.getElement(0,k));
			coords.setElement(2, k, -1.0);
		}
		MeshElementLine L = new MeshElementLine();
		L.setNodes(nodes);
		L.setIntegrationPoints(coords);
		return L;
	}
	protected MeshElementLine getL5(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<MeshElementNode> nodes = new ArrayList<MeshElementNode>(2);
		nodes.add(incidence.get(4)); nodes.add(incidence.get(5));
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, integrationCoords.getElement(0,k));
			coords.setElement(1, k, -1.0);
			coords.setElement(2, k, 1.0);
		}
		MeshElementLine L = new MeshElementLine();
		L.setNodes(nodes);
		L.setIntegrationPoints(coords);
		return L;
	}
	protected MeshElementLine getL6(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<MeshElementNode> nodes = new ArrayList<MeshElementNode>(2);
		nodes.add(incidence.get(5)); nodes.add(incidence.get(6));
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, 1.0);
			coords.setElement(1, k, integrationCoords.getElement(0,k));
			coords.setElement(2, k, 1.0);
		}
		MeshElementLine L = new MeshElementLine();
		L.setNodes(nodes);
		L.setIntegrationPoints(coords);
		return L;
	}
	protected MeshElementLine getL7(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<MeshElementNode> nodes = new ArrayList<MeshElementNode>(2);
		nodes.add(incidence.get(6)); nodes.add(incidence.get(7));
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, integrationCoords.getElement(0,k));
			coords.setElement(1, k, 1.0);
			coords.setElement(2, k, 1.0);
		}
		MeshElementLine L = new MeshElementLine();
		L.setNodes(nodes);
		L.setIntegrationPoints(coords);
		return L;
	}
	protected MeshElementLine getL8(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<MeshElementNode> nodes = new ArrayList<MeshElementNode>(2);
		nodes.add(incidence.get(0)); nodes.add(incidence.get(1));
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, -1.0);
			coords.setElement(1, k, integrationCoords.getElement(0,k));
			coords.setElement(2, k, 1.0);
		}
		MeshElementLine L = new MeshElementLine();
		L.setNodes(nodes);
		L.setIntegrationPoints(coords);
		return L;
	}
	protected MeshElementLine getL9(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<MeshElementNode> nodes = new ArrayList<MeshElementNode>(2);
		nodes.add(incidence.get(2)); nodes.add(incidence.get(6));
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, 1.0);
			coords.setElement(1, k, 1.0);
			coords.setElement(2, k, integrationCoords.getElement(0,k));
		}
		MeshElementLine L = new MeshElementLine();
		L.setNodes(nodes);
		L.setIntegrationPoints(coords);
		return L;
	}
	protected MeshElementLine getL10(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<MeshElementNode> nodes = new ArrayList<MeshElementNode>(2);
		nodes.add(incidence.get(1)); nodes.add(incidence.get(5));
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, 1.0);
			coords.setElement(1, k, -1.0);
			coords.setElement(2, k, integrationCoords.getElement(0,k));
		}
		MeshElementLine L = new MeshElementLine();
		L.setNodes(nodes);
		L.setIntegrationPoints(coords);
		return L;
	}
	protected MeshElementLine getL11(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<MeshElementNode> nodes = new ArrayList<MeshElementNode>(2);
		nodes.add(incidence.get(3)); nodes.add(incidence.get(7));
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, -1.0);
			coords.setElement(1, k, 1.0);
			coords.setElement(2, k, integrationCoords.getElement(0,k));
		}
		MeshElementLine L = new MeshElementLine();
		L.setNodes(nodes);
		L.setIntegrationPoints(coords);
		return L;
	}
	protected MeshElementLine getL12(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<MeshElementNode> nodes = new ArrayList<MeshElementNode>(2);
		nodes.add(incidence.get(0)); nodes.add(incidence.get(4));
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, -1.0);
			coords.setElement(1, k, -1.0);
			coords.setElement(2, k, integrationCoords.getElement(0,k));
		}
		MeshElementLine L = new MeshElementLine();
		L.setNodes(nodes);
		L.setIntegrationPoints(coords);
		return L;
	}
	
	//The following private methods generate the six areas of this H8 hexahedral shape
	protected MeshElementArea getA1(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<MeshElementNode> nodes = new ArrayList<MeshElementNode>(4);
		nodes.add(incidence.get(4)); nodes.add(incidence.get(5)); nodes.add(incidence.get(6)); nodes.add(incidence.get(7));
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, integrationCoords.getElement(0,k));
			coords.setElement(1, k, integrationCoords.getElement(1,k));
			coords.setElement(2, k, 1.0);
		}
		MeshElementArea A = new MeshElementArea();
		A.setNodes(nodes);
		A.setIntegrationPoints(coords);
		return A;
	}
	protected MeshElementArea getA2(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<MeshElementNode> nodes = new ArrayList<MeshElementNode>(4);
		nodes.add(incidence.get(0)); nodes.add(incidence.get(3)); nodes.add(incidence.get(2)); nodes.add(incidence.get(1));
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, integrationCoords.getElement(1,k));
			coords.setElement(1, k, integrationCoords.getElement(0,k));
			coords.setElement(2, k, -1.0);
		}
		MeshElementArea A = new MeshElementArea();
		A.setNodes(nodes);
		A.setIntegrationPoints(coords);
		return A;
	}
	protected MeshElementArea getA3(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<MeshElementNode> nodes = new ArrayList<MeshElementNode>(4);
		nodes.add(incidence.get(5)); nodes.add(incidence.get(6)); nodes.add(incidence.get(2)); nodes.add(incidence.get(1));
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, 1.0);
			coords.setElement(1, k, integrationCoords.getElement(1,k));
			coords.setElement(2, k, integrationCoords.getElement(0,k));
		}
		MeshElementArea A = new MeshElementArea();
		A.setNodes(nodes);
		A.setIntegrationPoints(coords);
		return A;
	}
	protected MeshElementArea getA4(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<MeshElementNode> nodes = new ArrayList<MeshElementNode>(4);
		nodes.add(incidence.get(0)); nodes.add(incidence.get(4)); nodes.add(incidence.get(7)); nodes.add(incidence.get(3));
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, -1.0);
			coords.setElement(1, k, integrationCoords.getElement(1,k));
			coords.setElement(2, k, integrationCoords.getElement(0,k));
		}
		MeshElementArea A = new MeshElementArea();
		A.setNodes(nodes);
		A.setIntegrationPoints(coords);
		return A;
	}
	protected MeshElementArea getA5(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<MeshElementNode> nodes = new ArrayList<MeshElementNode>(4);
		nodes.add(incidence.get(2)); nodes.add(incidence.get(3)); nodes.add(incidence.get(7)); nodes.add(incidence.get(6));
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, integrationCoords.getElement(0,k));
			coords.setElement(1, k, 1.0);
			coords.setElement(2, k, integrationCoords.getElement(1,k));
		}
		MeshElementArea A = new MeshElementArea();
		A.setNodes(nodes);
		A.setIntegrationPoints(coords);
		return A;
	}
	protected MeshElementArea getA6(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords) {
		ArrayList<MeshElementNode> nodes = new ArrayList<MeshElementNode>(4);
		nodes.add(incidence.get(0)); nodes.add(incidence.get(1)); nodes.add(incidence.get(5)); nodes.add(incidence.get(4));
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, integrationCoords.getElement(0,k));
			coords.setElement(1, k, -1.0);
			coords.setElement(2, k, integrationCoords.getElement(1,k));
		}
		MeshElementArea A = new MeshElementArea();
		A.setNodes(nodes);
		A.setIntegrationPoints(coords);
		return A;
	}
}