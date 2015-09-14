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
package br.ufmg.dees.insane.commons.command;

import java.util.ArrayList;
import java.util.LinkedList;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.controller.ControllerJOGL;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.construction.ConstructFace;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.construction.CreateHole;

/**
 * A command to add cubic edges.
 * @author Gabriel Neves A. Ferreira, Roque Pitangueira, Samuel Silva Penna
 * @since 18 dez 2008
 */
public class MakeHoleCommand implements Command {

	private InternalInterface	intFrame;
	private boolean hasFaces;
	private ControllerJOGL controller;


// *****************************************************************************

	/** This constructor default. */
	public MakeHoleCommand() {
	}

	/**
	 * 
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 * @param hasFaces a boolean indicating whether the model has faces or not
	 */
	public MakeHoleCommand(InternalInterface parent) {
		this.intFrame = parent;
		this.hasFaces = hasFaces;
		this.controller = intFrame.getView().getControllerJOGL();
	}

// ***************************************************************************

	/**
	 * The execute method.<br>
	 * Prepares the Interface to receive data to add points.
	 */
	public void execute() {
		
		ArrayList<Edge> eList = controller.getSelectedEdgesList();
		Face faceOriginal = controller.getSelectedFacesList().get(0);
		HalfEdgeDataStructure dataStructure = controller.getModel();
		
			if (eList.size() > 2) {
				LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
				heList = dataStructure.getHalfEdgesToFace(eList);
				
				ConstructFace opMF = new ConstructFace(dataStructure);
				opMF.addFace(heList);
				Face faceHole = dataStructure.getFacesList().getLast();
				
				// kills the internal face and creates the hole on the original face
				CreateHole opKFMH = new CreateHole(dataStructure);
				opKFMH.makeHole(faceOriginal, faceHole);

				controller.setModel(dataStructure);
				controller.getView().getDrawingAreaJOGL().recompose();
				controller.getView().getDrawingAreaJOGL().display();
				
				controller.deSelectAll();
				heList.clear();
			} else {
				//JOptionPane.showMessageDialog(intFrame, bundle.getString("dlgMPHMsg"), "Ooops...", 1);
			}
		
	}

// ****************************************************************************

	/** Impossible to undo - not implemented. */
	public void undo() {
	}

// ****************************************************************************

	/** Impossible to redo - not implemented. */
	public void redo() {
	}

// ****************************************************************************

} // end of this class
