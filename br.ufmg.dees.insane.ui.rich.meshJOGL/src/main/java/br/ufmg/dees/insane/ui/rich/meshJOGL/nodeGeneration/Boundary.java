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

package br.ufmg.dees.insane.ui.rich.meshJOGL.nodeGeneration;

import java.util.ArrayList;
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.construction.ConstructVertex;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.L3Curve;
import br.ufmg.dees.insane.util.geometry.L4Curve;
import br.ufmg.dees.insane.util.geometry.LinearCurve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 * A class to represent the boundary of a plane region.
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel Silva Penna.
 * @since February, 2015.
 */
public class Boundary {

	private HalfEdgeDataStructure dataStructure;
	private Face initial;
	private HalfEdgeDataStructure newDataStructure;
	private LinkedList<IPoint3d> newNodes = new LinkedList<IPoint3d>();

	/**
	 * The default constructor.
	 * @param initial The initial to be set.
	 * @param dataStructure The dataStructure to be set.
	 */
	public Boundary(Face initial, HalfEdgeDataStructure dataStructure) {
		super();
		this.initial = initial;
		this.dataStructure = dataStructure;
	}

	/**
	 * @return dataStructure
	 */
	public HalfEdgeDataStructure getDataStructure() {
		return dataStructure;
	}

	/**
	 * @param dataStructure The dataStructure to be set.
	 */
	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		this.dataStructure = dataStructure;
	}

	/**
	 * @return initial
	 */
	public Face getInitial() {
		return initial;
	}

	/**
	 * @param initial The initial to be set.
	 */
	public void setInitial(Face initial) {
		this.initial = initial;
	}

	/**
	 * @return newDataStructure
	 */
	public HalfEdgeDataStructure getNewDataStructure() {
		return newDataStructure;
	}

	/**
	 * @return newNodes
	 */
	public LinkedList<IPoint3d> getNewNodes() {
		return newNodes;
	}

	/**
	 * A method to divide the boundary of a region in edges of size l.
	 * @param l The size of the edges of the new boundary.
	 */
	public void divideBoundary(double l) {

		ArrayList<Edge> edgeList = new ArrayList<Edge>();

		for (int t = 0; t < initial.getLoopList().getFirst().getHalfEdgeList().size(); t++) {
			edgeList.add(initial.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge());
		}
		
		for (int i = 0; i < edgeList.size(); i++) {
			System.out.println(edgeList.get(i).getVStart().getId() + "-" + edgeList.get(i).getVEnd().getId());
		}

		if (initial.getLoopList().getFirst().getHalfEdgeList().get(0).getEdge().getShapeCurve() instanceof Circle) {

			Circle curve = (Circle) initial.getLoopList().getFirst().getHalfEdgeList().get(0).getEdge().getShapeCurve().clone();
			int np = (int) Math.round(curve.getRadius() * 2 * Math.PI / l);

			if (np < 3) {
				np = 3;
			}
			curve.setNParts(np);
			for (int k = 0; k < np; k++) {
				boolean add = false;
				if (newNodes.isEmpty()) {
					add = true;
				} else {
					if (!(curve.getDiscrete()[k].distance(newNodes.getFirst()) < 0.000000000001
							|| curve.getDiscrete()[k].distance(newNodes.getLast()) < 0.000000000001)) {
						add = true;
					}
				}
				if (add) {
					newNodes.add(curve.getDiscrete()[k]);
				}
			}

		} else {

			LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
			heList = this.dataStructure.getHalfEdgesToFace(edgeList);

			Loop loop = new Loop();
			loop.setHalfEdgeList(heList);

			Face faceAux = new Face("", loop);
			
			System.out.println("");
			System.out.println("FaceAux");
			
			for (int i = 0; i < faceAux.getLoopList().getFirst().getHalfEdgeList().size(); i++) {
				System.out.println(faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getVStart().getId() + "-" + faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getVEnd().getId());
			}

				Curve[] curveList = new Curve[faceAux.getLoopList().getFirst().getHalfEdgeList().size()];
				for (int i = 0; i < faceAux.getLoopList().getFirst().getHalfEdgeList().size(); i++) {

					double edgeLenght = faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getLength();

					int np = (int) Math.round(edgeLenght / l);

					if (np == 0) {
						np = 1;
					}

					IPoint3d pIni = faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getVStart().getCoords();
					IPoint3d pEnd = faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getVEnd().getCoords();

					try {
						faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().setNParts(1);
						pIni = faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().getDiscrete()[0];
						pEnd = faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().getDiscrete()[1];
					} catch (Exception e) {
						// TODO: handle exception
					}

					Vertex vAux1Start = new Vertex();
					Vertex vAux1End = new Vertex();
					vAux1Start.setCoords(pIni);
					vAux1End.setCoords(pEnd);

					boolean invert;

					if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getVertex().isTheSame(vAux1Start)) {
						invert = false;
					} else {
						invert = true;
					}

					if (invert) {
						if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof L4Curve) {
							L4Curve curve = (L4Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
							curve.invert();
							curve.setNParts(np);
							curveList[i] = curve;

						} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof L3Curve) {
							L3Curve curve = (L3Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
							curve.invert();
							curve.setNParts(np);
							curveList[i] = curve;

						} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof CubicCurve) {
							CubicCurve curve = (CubicCurve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
							curve.invert();
							curve.setNParts(np);
							curveList[i] = curve;

						} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof QuadraticCurve) {
							QuadraticCurve curve = (QuadraticCurve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
							curve.invert();
							curve.setNParts(np);
							curveList[i] = curve;

						} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof Arc) {
							Arc curve = (Arc) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
							curve.invert();
							curve.setNParts(np);
							curveList[i] = curve;

						} else {
							LinearCurve curve = new LinearCurve(pIni, pEnd);
							curve.invert();
							curve.setNParts(np);
							curveList[i] = curve;
						}

					} else {

						if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof L4Curve) {
							L4Curve curve = (L4Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
							curve.setNParts(np);
							curveList[i] = curve;

						} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof L3Curve) {
							L3Curve curve = (L3Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
							curve.setNParts(np);
							curveList[i] = curve;

						} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof CubicCurve) {
							CubicCurve curve = (CubicCurve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
							curve.setNParts(np);
							curveList[i] = curve;

						} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof QuadraticCurve) {
							QuadraticCurve curve = (QuadraticCurve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
							curve.setNParts(np);
							curveList[i] = curve;

						} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve() instanceof Arc) {
							Arc curve = (Arc) faceAux.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().clone();
							curve.setNParts(np);
							curveList[i] = curve;

						} else {
							LinearCurve curve = new LinearCurve(pIni, pEnd);
							curve.setNParts(np);
							curve.setNParts(np);
							curveList[i] = curve;
						}

					}

					for (int k = 0; k <= np; k++) {
						boolean add = false;
						if (newNodes.isEmpty()) {
							add = true;
						} else {
							if (!(curveList[i].getDiscrete()[k].distance(newNodes.getFirst()) < 0.000000000001
									|| curveList[i].getDiscrete()[k].distance(newNodes.getLast()) < 0.000000000001)) {
								add = true;
							}
						}
						if (add) {
							newNodes.add(curveList[i].getDiscrete()[k]);
						}

					}

				}

				//				Curve[] curveList = new Curve[1];
				//				
				//				if (initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getShapeCurve() instanceof L4Curve) {
				//					L4Curve curve = (L4Curve) initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getShapeCurve().clone();
				//					curveList[0] = curve;
				//
				//				} else if (initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getShapeCurve() instanceof L3Curve) {
				//					L3Curve curve = (L3Curve) initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getShapeCurve().clone();
				//					curveList[0] = curve;
				//
				//				} else if (initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getShapeCurve() instanceof CubicCurve) {
				//					CubicCurve curve = (CubicCurve) initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getShapeCurve().clone();
				//					curveList[0] = curve;
				//
				//				} else if (initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getShapeCurve() instanceof QuadraticCurve) {
				//					QuadraticCurve curve = (QuadraticCurve) initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getShapeCurve().clone();
				//					curveList[0] = curve;
				//
				//				} else if (initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getShapeCurve() instanceof Arc) {
				//					Arc curve = (Arc) initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getShapeCurve().clone();
				//					curveList[0] = curve;
				//
				//				} else {
				//					IPoint3d pIni = initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getVStart().getCoords();
				//					IPoint3d pEnd = initial.getLoopList().get(i).getHalfEdgeList().get(j).getEdge().getVEnd().getCoords();
				//					LinearCurve curve = new LinearCurve(pIni, pEnd);
				//					curveList[0] = curve;
				//				}
				//				
				//				curveList[0].setNParts(np);
				//				
				//				boolean invert;
				//				if (newNodes.isEmpty()) {
				//					invert = false;
				//				}else {
				//					invert = !newNodes.getLast().equals(curveList[0].getDiscrete()[0]);
				//				}			
				//				
				//				if (!invert) {
				//					for (int k = 0; k <= np; k++) {
				//						if (!newNodes.contains(curveList[0].getDiscrete()[k])) {
				//							newNodes.add(curveList[0].getDiscrete()[k]);
				//						}
				//					}
				//				} else {
				//					for (int k = np; k <= 0;) {
				//						if (!newNodes.contains(curveList[0].getDiscrete()[k])) {
				//							newNodes.add(curveList[0].getDiscrete()[k]);
				//						}
				//						k = k - 1;
				//					}
				//				}
			

		}

		newDataStructure = new HalfEdgeDataStructure();
		ConstructVertex opMV = new ConstructVertex(newDataStructure);
		for (int i = 0; i < newNodes.size(); i++) {
			opMV.addVertex(newNodes.get(i));
		}

		for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
			boolean add = true;
			if (dataStructure.getVerticesList().get(i).isCtrlVertex()) {
				add = false;
			}
			for (int j = 0; j < newDataStructure.getVerticesList().size(); j++) {
				if (dataStructure.getVerticesList().get(i).isTheSame(newDataStructure.getVerticesList().get(j))) {
					add = false;
					if (!add) {
						break;
					}
				}
			}
			if (add) {
				newDataStructure.getVerticesList().add(i, dataStructure.getVerticesList().get(i));
			}
		}

	}

}
