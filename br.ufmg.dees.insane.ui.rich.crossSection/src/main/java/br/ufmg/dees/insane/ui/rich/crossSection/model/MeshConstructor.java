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

package br.ufmg.dees.insane.ui.rich.crossSection.model;

import java.text.DecimalFormat;
import java.util.Date;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.mesh.nodeGeneration.RandomMesh;
import br.ufmg.dees.insane.ui.rich.crossSection.view.dialog.CalculatingPropertiesDialog;

/**
 * A class to organize the random mesh generator.
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel Silva Penna.
 * @since April, 2015.
 */
public class MeshConstructor implements Runnable {

	private Controller controller;
	private HalfEdgeDataStructure originalDataStructure = null;
	private HalfEdgeDataStructure newDataStructure = null;
	private double elementSize;
	private CalculatingPropertiesDialog dlg = null;
	PhysicalProperties property;

	/**
	 * The default constructor.
	 * @param originalDataStructure The originalDataStructure to be set.
	 * @param controller The controller to be set.
	 * @param elementSize The average size of the sides of the triangular elements.
	 */
	public MeshConstructor(Controller controller, HalfEdgeDataStructure originalDataStructure, double elementSize) {
		super();
		this.controller = controller;
		this.originalDataStructure = originalDataStructure;
		this.elementSize = elementSize;
	}

	/**
	 * @param dlg The associated dialog to be set.
	 */
	public void setDlg(CalculatingPropertiesDialog dlg) {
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
			controller.getModel().setValue("elementSize", elementSize);	
			
			controller.deSelectAll();
			controller.getView().getDrawingArea().recompose();
			controller.getView().getDrawingArea().display();


			try {
				dlg.dispose();
				threadDlg.stop();
				
				DecimalFormat format = new DecimalFormat("0.000");
				
				JOptionPane.showMessageDialog(null, "Area: " + format.format(property.getArea())
						+ "\nMoment of Inertia - Centroid X: " 
						+ format.format(property.getMomentoInerciaCentroideX())
						+ "\nMoment of Inertia - Centroid Y: "
						+ format.format(property.getMomentoInerciaCentroideY())
						+ "\nMoment of Inertia referring to the Origin: "
						+ format.format(property.getMomentoInerciaOrigem())
						+ "\nMoment of Inertia referring to the X axis: "
						+ format.format(property.getMomentoInerciaX())
						+ "\nMoment of Inertia referring to the Y axis: "
						+ format.format(property.getMomentoInerciaY()) 
						+ "\nCoordinates of the centroid: (" + format.format(property.getCentroide().getX())
						+ "," + format.format(property.getCentroide().getY()) + ")");
				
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

		RandomMesh rm = new RandomMesh(originalDataStructure, elementSize);
		rm.generateMesh();
		newDataStructure = rm.getNewDataStructure();
		
		double tEnd = new Date().getTime();
		double executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("mesh: " + executionTime);
		
		tStart = new Date().getTime();

		property = new PhysicalProperties(newDataStructure);
		property.calcule();
		
		tEnd = new Date().getTime();
		executionTime = (tEnd - tStart) / 1000.0;
		System.out.println("properties: " + executionTime);
		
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