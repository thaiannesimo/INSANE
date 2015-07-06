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

package br.ufmg.dees.insane.ui.rich.mesh.nodeGeneration;

import java.util.Date;
import java.util.LinkedList;

import br.ufmg.dees.insane.commons.controller.ControllerJOGL;
import br.ufmg.dees.insane.geometry.computationalGeometry.triangulation.Delaunay;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.GeneratingMeshDialog;

/**
 * A class to organize the random mesh generator.
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel Silva Penna.
 * @since April, 2015.
 */
public class VDCavendishMeshConstructor implements Runnable {

	private ControllerJOGL controller;
	private HalfEdgeDataStructure originalDataStructure;
	private HalfEdgeDataStructure newDataStructure;
	private int smoothLevelParam;
	private double smoothLevel;
	private boolean exp;
	private GeneratingMeshDialog dlg = null;

	/**
	 * The default constructor.
	 * @param originalDataStructure The originalDataStructure to be set.
	 * @param controller The controller to be set.
	 * @param exp The boolean to set the refining method.
	 * @param smoothLevelParam The transformed smooth level to fit a JSlider from 0 to 20.
	 */
	public VDCavendishMeshConstructor(ControllerJOGL controller, HalfEdgeDataStructure originalDataStructure, boolean exp, int smoothLevelParam) {
		super();
		this.controller = controller;
		this.originalDataStructure = originalDataStructure;
		this.exp = exp;
		this.smoothLevelParam = smoothLevelParam;
		double s = (double) 5 * smoothLevelParam;
		this.smoothLevel = 0.0005 * Math.pow(s, 2.0) - 0.015 * s + 0.5;
	}
	
	/**
	 * The default constructor.
	 * @param originalDataStructure The originalDataStructure to be set.
	 * @param exp The boolean to set the refining method.
	 * @param smoothLevelParam The transformed smooth level to fit a JSlider from 0 to 20.
	 */
	public VDCavendishMeshConstructor(HalfEdgeDataStructure originalDataStructure, boolean exp, int smoothLevelParam) {
		super();
		this.originalDataStructure = originalDataStructure;
		this.exp = exp;
		this.smoothLevelParam = smoothLevelParam;
		double s = (double) 5 * smoothLevelParam;
		this.smoothLevel = 0.0005 * Math.pow(s, 2.0) - 0.015 * s + 0.5;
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
			controller.getModel().setValue("originalDataStructure", originalDataStructure);
			controller.getModel().setValue("smooth", smoothLevelParam);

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

		VariableDistanceBoundary boundary = new VariableDistanceBoundary(originalDataStructure, exp, smoothLevel);
		boundary.divideBoundary();

		double tEnd = new Date().getTime();
		double executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("boundary: " + executionTime);

		tStart = new Date().getTime();

		VariableDistanceCavendish cavendish = new VariableDistanceCavendish(boundary);
		cavendish.fillNodes();
		cavendish.fillHEDS();

		//controller.setModel(cavendish.getNewDataStructure());

		tEnd = new Date().getTime();
		executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("cavendish: " + executionTime);

		tStart = new Date().getTime();

		LinkedList<Vertex> inverted = new LinkedList<Vertex>();
		int i = cavendish.getNewDataStructure().getVerticesList().size() - 1;
		do {
			inverted.add(cavendish.getNewDataStructure().getVerticesList().get(i));
			i += -1;
		} while (i >= 0);

		tEnd = new Date().getTime();
		executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("invert: " + executionTime);

		tStart = new Date().getTime();

		double tol = boundary.getMinDist() * 0.000000001;
		Delaunay delaunay = new Delaunay(inverted);
		delaunay.setTolerance(tol);
		delaunay.compute();


		tEnd = new Date().getTime();
		executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("delaunay: " + executionTime);

		tStart = new Date().getTime();

		for (int j = 0; j < delaunay.getTris().size(); j++) {
			if (!boundary.checkBoundary(delaunay.getTriBaricenter(j))) {
				delaunay.getTris().remove(j);
				j--;
			}
		}

		newDataStructure = delaunay.fillHalfEdge();

		tEnd = new Date().getTime();
		executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("remove: " + executionTime);
		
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