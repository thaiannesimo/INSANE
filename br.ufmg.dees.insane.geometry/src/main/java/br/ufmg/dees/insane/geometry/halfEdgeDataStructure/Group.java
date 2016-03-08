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
package br.ufmg.dees.insane.geometry.halfEdgeDataStructure;

import java.io.Serializable;
import java.util.HashMap;
import java.util.LinkedList;

import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.LinearCurve;

/**
 * @author gabriel
 *
 */
public class Group extends Curve  implements Serializable {

	private static final long serialVersionUID = 1L;

	private String id;
	private LinkedList<Edge> edgeList;
	private HashMap<String, Object> values;
	private boolean isOuterEdge = false;
	private boolean invert = false;
	private IPoint3d pIni;
	private IPoint3d pEnd;


	/**
	 * @return the isOuterEdge
	 */
	public boolean isOuterEdge() {
		return isOuterEdge;
	}

	/**
	 * @param isOuterEdge the isOuterEdge to set
	 */
	public void setOuterEdge(boolean isOuterEdge) {
		this.isOuterEdge = isOuterEdge;
	}

	/**
	 * The constructor default.
	 */
	public Group() {
		this.values = new HashMap<String, Object>();
	}


	/**
	 * The constructor of this class.
	 * @param id The group id.
	 * @param list The edgeList.
	 */
	public Group(String id, LinkedList<Edge> list) {
		super();
		this.id = id;
		this.edgeList = list;


		for (int i = 0; i < this.edgeList.size(); i++) {      //-------------------> Mudar depois
			edgeList.get(i).setValue("group", this);
		}
		pIni = edgeList.getFirst().getVStart().getCoords();   //-------------------> Mudar depois
		pEnd = edgeList.getLast().getVEnd().getCoords();






		for (int i = 0; i < list.size(); i++) {
			if (list.get(i).getShapeCurve() == null) {
				list.get(i).setShapeCurve(new LinearCurve(list.get(i).getVStart().getCoords(), list.get(i).getVEnd().getCoords()));    //-------------------> Mudar depois
			}
		}

		int index = 0;
		IPoint3d last = null;


		for (int i = 0; i < list.size(); i++) {

			IPoint3d candidate = null;
			int cont = 0;

			for (int j = 0; j < list.size(); j++) {

				if (i != j) {

					if (list.get(i).getVStart().isTheSame(list.get(j).getVStart()) || list.get(i).getVStart().isTheSame(list.get(j).getVEnd())) {						
						last = list.get(i).getVStart().getCoords();
						candidate = list.get(i).getVEnd().getCoords();
						cont++;
					} else if (list.get(i).getVEnd().isTheSame(list.get(j).getVEnd()) || list.get(i).getVEnd().isTheSame(list.get(j).getVStart())) {			
						last = list.get(i).getVEnd().getCoords();
						candidate = list.get(i).getVStart().getCoords();
						cont++;
					}						
				}
			}

			if (cont == 1) {
				pIni = candidate;
				index = i;
				break;
			}
		}


		LinkedList<Edge> orderedList = new LinkedList<Edge>();
		orderedList.add(list.get(index));
		list.remove(index);


		while (list.size() != 0) {

			boolean foundNext = false;
			boolean isVStart = true;
			int i = 0;			

			while (!foundNext) {				
				if (list.get(i).getVStart().getCoords().isTheSame(last)) {
					index = i;
					foundNext = true;
				} else if (list.get(i).getVEnd().getCoords().isTheSame(last)) {
					index = i;
					foundNext = true;
					isVStart = false;
				}
				i++;
			}

			if (isVStart) {
				last = list.get(index).getVEnd().getCoords();
			} else {
				last = list.get(index).getVStart().getCoords();
			}

			orderedList.add(list.get(index));
			list.remove(index);
		}

		pEnd = last;
		edgeList = orderedList;
		
	}



	/**
	 * The constructor of this class.
	 * @param iD The vertex id.
	 */
	public Group(String iD) {
		this.id = iD;
		this.values = new HashMap<String, Object>();
	}	


	/**
	 * @return the initial point.
	 */
	public IPoint3d getPIni() {
		return pIni;
	}

	/**
	 * @param pIni The initial point to be set.
	 */
	public void setPIni(IPoint3d pIni) {
		this.pIni = pIni;
	}

	/**
	 * @return the final point.
	 */
	public IPoint3d getPEnd() {
		return pEnd;
	}

	/**
	 * @param pEnd The initial point to be set.
	 */
	public void setpEnd(IPoint3d pEnd) {
		this.pEnd = pEnd;
	}

	/**
	 * @return Returns the id.
	 */
	public String getId() {
		return id;
	}

	/**
	 * @param id The id to set.
	 */
	public void setId(String id) {
		this.id = id;	
	}

	/**
	 * @return Returns the edgeList.
	 */
	public LinkedList<Edge> getEdgeList() {
		return edgeList;
	}

	/**
	 * @param edgeList The edgeList to set.
	 */
	public void setEdgeList(LinkedList<Edge> edgeList) {
		this.edgeList = edgeList;
	}

	/**
	 * @return the values
	 */
	public HashMap<String, Object> getValues() {
		return values;
	}

	/**
	 * Returns a value.
	 * @param key The key of the value.
	 * @return The vertex value.
	 */
	public Object getValue(String key) {
		return this.values.get(key);
	}

	/**
	 * @param values the values to set
	 */
	public void setValues(HashMap<String, Object> values) {
		this.values = values;
	}

	/**
	 * The method set a value at a key of the edge values.
	 * @param key The key of the value.
	 * @param value The value.
	 */
	public void setValue(String key, Object value) {
		this.values.put(key, value);
	}

	/** {@inheritDoc} */
	@Override
	public void setNParts(int np) {
		super.setNParts(np);
		this.discrete();
	}

	/** 
	 * Discretizes this curve.
	 */
	public void discrete() {		

		double[] edgeslenght = new double[edgeList.size()];
		double lTotal = 0;
		int largerEdgeIndex = 0;
		double largerEdgeLenght = 0;

		for (int i = 0; i < edgeslenght.length; i++) {
			edgeList.get(i).getShapeCurve().setNParts(100);
			IPoint3d[] pList = edgeList.get(i).getShapeCurve().getDiscrete();
			double l = 0;
			for (int j = 0; j < 100; j++) {
				l += pList[j].distance(pList[j + 1]);
			}
			lTotal += l;
			edgeslenght[i] = l;
			if (l > largerEdgeLenght) {
				largerEdgeLenght = l;
				largerEdgeIndex = i;
			}
		}		

		int[] edgesDivisions = new int[edgeList.size()];
		int nAux = 0;

		for (int i = 0; i < edgesDivisions.length; i++) {
			double np = (double) this.getNParts();
			edgesDivisions[i] = (int) Math.round(np * (edgeslenght[i] / lTotal));
			nAux += edgesDivisions[i];
		}

		if (nAux != this.getNParts()) {
			edgesDivisions[largerEdgeIndex] += (this.getNParts() - nAux);
		}
		

		IPoint3d[] discrete = new IPoint3d[this.getNParts() + 1];
		int aux = 0;
		Curve curve0 = edgeList.get(0).getShapeCurve();
		curve0.setNParts(edgesDivisions[0]);
		IPoint3d last;

		if (curve0.getDiscrete()[0].isTheSame(pIni)) {
			last = curve0.getDiscrete()[edgesDivisions[0]];
			for (int i = 0; i < curve0.getDiscrete().length; i++) {
				discrete[i] = curve0.getDiscrete()[i];
			}
		} else {
			last = curve0.getDiscrete()[0];
			int k = 0;
			for (int i = curve0.getDiscrete().length - 1; i >= 0; i--) {
				discrete[k] = curve0.getDiscrete()[i];
				k++;
			}
		}
		
		aux += edgesDivisions[0];

		for (int i = 1; i < edgesDivisions.length; i++) {

			Curve curveI = edgeList.get(i).getShapeCurve();
			curveI.setNParts(edgesDivisions[i]);

			if (curveI.getDiscrete()[0].isTheSame(last)) {
				last = curveI.getDiscrete()[edgesDivisions[i]];
				for (int j = 1; j < curveI.getDiscrete().length; j++) {
					discrete[j + aux] = curveI.getDiscrete()[j];			
				}
			} else {
				last = curveI.getDiscrete()[0];
				int k = 1;
				for (int j = curveI.getDiscrete().length - 2; j >= 0; j--) {
					discrete[k + aux] = curveI.getDiscrete()[j];
					k++;
				}
			}		

			aux += edgesDivisions[i];
		}

//		if (invert) {
//			Collections.reverse(Arrays.asList(discrete));
//		}

		this.setDiscrete(discrete);

	}

	private void organize() {

		LinkedList<Vertex> vL = new LinkedList<Vertex>();

		for (int i = 0; i < edgeList.size(); i++) {			
			if (vL.contains(edgeList.get(i).getVStart())) {
				vL.remove(edgeList.get(i).getVStart());
			} else {
				vL.add(edgeList.get(i).getVStart());
			}			
			if (vL.contains(edgeList.get(i).getVEnd())) {
				vL.remove(edgeList.get(i).getVEnd());
			} else {
				vL.add(edgeList.get(i).getVEnd());
			}
		}



	}

	/**
	 *  A method that inverts the curve.
	 */
	public void invert() {
		IPoint3d aux = pEnd;
		pEnd = pIni;
		pIni = aux;
		invert = !invert;
	}

	/**
	 * The unGroup method.
	 */
	public void unGroup() {
		for (int i = 0; i < this.edgeList.size(); i++) {
			edgeList.get(i).getValues().remove("group");
		}
		this.edgeList = null;
	}

}
