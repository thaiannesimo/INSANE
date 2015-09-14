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

package br.ufmg.dees.insane.ui.rich.mesh.constructors;

import java.util.ArrayList;

import br.ufmg.dees.insane.commons.controller.ControllerJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.mesh.refinement.LineBasedRefinement;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.GeneratingMeshDialog;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The constructor od point based mesh refinement.
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel Silva Penna.
 * @since July, 2015.
 */
public class LBRefinementMeshConstructor implements Runnable {

	private ControllerJOGL controller;
	private HalfEdgeDataStructure originalDataStructure = null;
	private HalfEdgeDataStructure originalMesh = null;
	private HalfEdgeDataStructure newDataStructure = null;
	private IPoint3d p1;
	private IPoint3d p2;
	private ArrayList<IPoint3d> TESTE;
	private double range;
	private double rate;
	private double smoothLevel;
	private boolean exp;
	private GeneratingMeshDialog dlg = null;

	/**
	 * The default constructor.
	 * @param controller The controller to be set.
	 * @param originalMesh The originalMesh to be set.
	 * @param center The refinement point.
	 * @param range The range of the refinement.
	 * @param rate The rate of the refinement.
	 * @param exp The boolean to set the refining method.
	 */
	public LBRefinementMeshConstructor(ControllerJOGL controller, HalfEdgeDataStructure originalMesh, IPoint3d p1, IPoint3d p2, double range, double rate, double smoothLevel) {
		super();
		this.controller = controller;
		this.originalMesh = originalMesh;
		if (originalMesh.getValues().containsKey("originalDataStructure")) {
			originalDataStructure = (HalfEdgeDataStructure) originalMesh.getValue("originalDataStructure");
		} else {
			originalDataStructure = originalMesh;
		}
		this.p1 = p1;
		this.p2 = p2;
		this.range = range;
		this.rate = rate;
		this.exp = exp;		
		this.smoothLevel = smoothLevel;

	}
	
	public LBRefinementMeshConstructor(ControllerJOGL controller, HalfEdgeDataStructure originalMesh, ArrayList<IPoint3d> TESTE, double range, double rate, double smoothLevel) {
		super();
		this.controller = controller;
		this.originalMesh = originalMesh;
		if (originalMesh.getValues().containsKey("originalDataStructure")) {
			originalDataStructure = (HalfEdgeDataStructure) originalMesh.getValue("originalDataStructure");
		} else {
			originalDataStructure = originalMesh;
		}
		this.TESTE = TESTE;
		this.range = range;
		this.rate = rate;
		this.exp = exp;		
		this.smoothLevel = smoothLevel;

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
			controller.getModel().setValue("originalmesh", originalMesh);
			controller.getModel().setValue("smooth", smoothLevel);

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
	 * A method to refine the mesh.
	 */
	public void generateMesh() {

		//LineBasedRefinement lbr = new LineBasedRefinement(originalMesh, p1, p2, range, rate, smoothLevel);
		LineBasedRefinement lbr = new LineBasedRefinement(originalMesh, TESTE, range, rate, smoothLevel);
		lbr.refineMesh();
		newDataStructure = lbr.getNewDataStructure();
		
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