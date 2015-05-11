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

package br.ufmg.dees.insane.ui.rich.mesh.transfiniteMapping.mesh;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;

import br.ufmg.dees.insane.commons.controller.ControllerJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.mesh.isoparametricMapping.consistence.Divisions;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.GeneratingMeshDialog;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.L3Curve;
import br.ufmg.dees.insane.util.geometry.L4Curve;
import br.ufmg.dees.insane.util.geometry.LinearCurve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 * A class to organize the transfinite mapping mesh generator.
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel Silva Penna.
 * @since September, 2014.
 */
public class TransfiniteMeshConstructor implements Runnable {

	private ControllerJOGL controller;
	private HalfEdgeDataStructure newDataStructure = null;
	private HalfEdgeDataStructure originalDataStructure = null;
	private LinkedList<Edge> outerEdges = null;
	private GeneratingMeshDialog dlg = null;


	/**
	 * A constructor for this class.
	 * @param originalDataStructure The originalDataStructure to be set.
	 * @param controller The controller to be set.
	 */
	public TransfiniteMeshConstructor(ControllerJOGL controller, HalfEdgeDataStructure originalDataStructure) {
		super();
		this.controller = controller;
		this.newDataStructure = new HalfEdgeDataStructure();
		this.originalDataStructure = originalDataStructure;
		this.outerEdges = new LinkedList<Edge>();
	}


	/**
	 * A constructor for this class.
	 * @param originalDataStructure The originalDataStructure to be set.
	 */
	public TransfiniteMeshConstructor(HalfEdgeDataStructure originalDataStructure) {
		super();
		this.newDataStructure = new HalfEdgeDataStructure();
		this.originalDataStructure = originalDataStructure;
		this.outerEdges = new LinkedList<Edge>();
	}


	/**
	 * @param dlg The associated dialog to be set.
	 */
	public void setDlg(GeneratingMeshDialog dlg) {
		this.dlg = dlg;
	}

	/**
	 * @return originalDataStructure
	 */
	public HalfEdgeDataStructure getOriginalDataStructure() {
		return originalDataStructure;
	}

	/**
	 * @return newDataStructure
	 */
	public HalfEdgeDataStructure getNewDataStructure() {
		return newDataStructure;
	}

	/**
	 * @return outerEdges
	 */
	public LinkedList<Edge> getOuterEdges() {
		return outerEdges;
	}

	/**
	 * @param outerEdges 
	 */
	public void setOuterEdges(LinkedList<Edge> outerEdges) {
		this.outerEdges = outerEdges;
	}


	/**
	 * A method to call the mesh generator and the dialog.
	 */
	@SuppressWarnings("deprecation")
	public void generateMeshWithDialog() {

		Thread threadDlg = new Thread(dlg);

		try {		

			dlg.run();

		} catch (Exception e) {
			// TODO: handle exception

			generateMesh();
			controller.setModel(newDataStructure);

			controller.deSelectAll();
			controller.getView().getDrawingAreaJOGL().recompose();
			controller.getView().getDrawingAreaJOGL().display();


			try {
				dlg.dispose();
				threadDlg.stop();
			} catch (Exception e2) {
				// TODO: handle exception
			}

		}
	}


	/**
	 * A method to generate the mesh.
	 */
	public void generateMesh() {

		double tStart = new Date().getTime();

		boolean ok = true;

		for (int i = 0; i < originalDataStructure.getFacesList().size(); i++) {
			if ((originalDataStructure.getFacesList().get(i).getLoopList().size() == 1) && ((originalDataStructure.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().size() == 3) || (originalDataStructure.getFacesList().get(i).getLoopList().getFirst().getHalfEdgeList().size() == 4))) {
			} else {
				ok = false;
			}
		}

		if (ok) {

			for (int i = 0; i < originalDataStructure.getFacesList().size(); i++) {

				Face face = originalDataStructure.getFacesList().get(i);

				if (face.getLoopList().getFirst().getHalfEdgeList().size() == 3) {

					Curve[] curveList = new Curve[3];

					for (int t = 0; t < 3; t++) {

						IPoint3d pIni = face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getVStart().getCoords();
						IPoint3d pEnd = face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getVEnd().getCoords();

						try {
							face.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge().getShapeCurve().setNParts(1);
							pIni = face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve().getDiscrete()[0];
							pEnd = face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve().getDiscrete()[1];
						} catch (Exception e) {
							// TODO: handle exception
						}

						Vertex vAux1Start = new Vertex();
						Vertex vAux1End = new Vertex();
						vAux1Start.setCoords(pIni);
						vAux1End.setCoords(pEnd);

						boolean invert;

						if (face.getLoopList().getFirst().getHalfEdgeList().get(t).getVertex().isTheSame(vAux1Start)) {
							invert = false;
						} else {
							invert = true;
						}

						if (invert) {
							if (face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve() instanceof L4Curve) {
								L4Curve curve = (L4Curve) face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve().clone();
								curve.invert();
								curveList[t] = curve;

							} else if (face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve() instanceof L3Curve) {
								L3Curve curve = (L3Curve) face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve().clone();
								curve.invert();
								curveList[t] = curve;

							} else if (face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve() instanceof CubicCurve) {
								CubicCurve curve = (CubicCurve) face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve().clone();
								curve.invert();
								curveList[t] = curve;

							} else if (face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve() instanceof QuadraticCurve) {
								QuadraticCurve curve = (QuadraticCurve) face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve().clone();
								curve.invert();
								curveList[t] = curve;

							} else if (face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve() instanceof Arc) {
								Arc curve = (Arc) face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve().clone();
								curve.invert();
								curveList[t] = curve;

							} else {
								LinearCurve curve = new LinearCurve(pIni, pEnd);
								curve.invert();
								curveList[t] = curve;
							}

						} else {

							if (face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve() instanceof L4Curve) {
								L4Curve curve = (L4Curve) face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve().clone();
								curveList[t] = curve;

							} else if (face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve() instanceof L3Curve) {
								L3Curve curve = (L3Curve) face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve().clone();
								curveList[t] = curve;

							} else if (face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve() instanceof CubicCurve) {
								CubicCurve curve = (CubicCurve) face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve().clone();
								curveList[t] = curve;

							} else if (face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve() instanceof QuadraticCurve) {
								QuadraticCurve curve = (QuadraticCurve) face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve().clone();
								curveList[t] = curve;

							} else if (face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve() instanceof Arc) {
								Arc curve = (Arc) face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve().clone();
								curveList[t] = curve;

							} else {
								LinearCurve curve = new LinearCurve(pIni, pEnd);
								curveList[t] = curve;
							}

						}

					}

					Trilinear constructor = new Trilinear(this);

					int d = Divisions.getNumberOfDivisions(face.getLoopList().getFirst().getHalfEdgeList().get(0).getEdge());

					constructor.generateMesh(curveList[0], curveList[1], curveList[2], d);

					newDataStructure = constructor.getDataStructure();
					outerEdges = constructor.getOuterEdges();

				}

				if (face.getLoopList().getFirst().getHalfEdgeList().size() == 4) {

					Curve[] curveList = new Curve[4];

					ArrayList<Edge> edgeList = new ArrayList<Edge>();

					for (int t = 0; t < 4; t++) {
						edgeList.add(face.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge());
					}

					LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
					heList = this.newDataStructure.getHalfEdgesToFace(edgeList);

					Loop loop = new Loop();
					loop.setHalfEdgeList(heList);

					Face faceAux = new Face("", loop);

					int h = Divisions.getNumberOfDivisions(faceAux.getLoopList().getFirst().getHalfEdgeList().get(0).getEdge());
					int v = Divisions.getNumberOfDivisions(faceAux.getLoopList().getFirst().getHalfEdgeList().get(1).getEdge());

					for (int t = 0; t < 4; t++) {

						IPoint3d pIni = faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getVStart().getCoords();
						IPoint3d pEnd = faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getVEnd().getCoords();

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

						if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getVertex().isTheSame(vAux1Start)) {
							invert = false;
						} else {
							invert = true;
						}

						if (invert) {
							if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve() instanceof L4Curve) {
								L4Curve curve = (L4Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve().clone();
								curve.invert();
								curveList[t] = curve;

							} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve() instanceof L3Curve) {
								L3Curve curve = (L3Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve().clone();
								curve.invert();
								curveList[t] = curve;

							} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve() instanceof CubicCurve) {
								CubicCurve curve = (CubicCurve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve().clone();
								curve.invert();
								curveList[t] = curve;

							} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve() instanceof QuadraticCurve) {
								QuadraticCurve curve = (QuadraticCurve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve().clone();
								curve.invert();
								curveList[t] = curve;

							} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve() instanceof Arc) {
								Arc curve = (Arc) faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve().clone();
								curve.invert();
								curveList[t] = curve;

							} else {
								LinearCurve curve = new LinearCurve(pIni, pEnd);
								curve.invert();
								curveList[t] = curve;
							}

						} else {

							if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve() instanceof L4Curve) {
								L4Curve curve = (L4Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve().clone();
								curveList[t] = curve;

							} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve() instanceof L3Curve) {
								L3Curve curve = (L3Curve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve().clone();
								curveList[t] = curve;

							} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve() instanceof CubicCurve) {
								CubicCurve curve = (CubicCurve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve().clone();
								curveList[t] = curve;

							} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve() instanceof QuadraticCurve) {
								QuadraticCurve curve = (QuadraticCurve) faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve().clone();
								curveList[t] = curve;

							} else if (faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve() instanceof Arc) {
								Arc curve = (Arc) faceAux.getLoopList().getFirst().getHalfEdgeList().get(t).getEdge().getShapeCurve().clone();
								curveList[t] = curve;

							} else {
								LinearCurve curve = new LinearCurve(pIni, pEnd);
								curveList[t] = curve;
							}

						}

					}

					Bilinear constructor = new Bilinear(this);

					constructor.generateMesh(curveList[0], curveList[1], curveList[2], curveList[3], h, v);

					newDataStructure = constructor.getDataStructure();
					outerEdges = constructor.getOuterEdges();

				}

			}

		}

		double tEnd = new Date().getTime();

		double executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("mesh Consturctor: " + executionTime);

	}
	
	
	/**
	 * The run method.
	 */
	public void run() {
		if (dlg == null) {
			generateMesh();
		} else {
			generateMeshWithDialog();

		}
	}
	
}
