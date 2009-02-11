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
package br.ufmg.dees.insane.drawingAreaJOGL.command;

import java.util.ArrayList;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;

/**
 * A command to show the info of the selected vertices and/or edges and/or faces.
 * @author Vilela, Carlos Henrique Belem
 * @since 11 fev 2009
 */
public class ObjectsInfoSelectedCommand implements Command {

	private InternalInterface			intFrame;
	private ControllerJOGL				controller;
	private HalfEdgeDataStructure		dataStructure;
	private ArrayList<Vertex>			vList;
	private ArrayList<Edge>				eList;
	private ArrayList<Face>				fList;
	private String						info;
	
	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public ObjectsInfoSelectedCommand(InternalInterface parent) {
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
		this.dataStructure = ((ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		this.execute();
	}

	/**
	 * The execute method.<br>
	 */
	public void execute() {
		fList = controller.getSelectedFacesList();
		eList = controller.getSelectedEdgesList();
		vList = controller.getSelectedVerticesList();
		
		int size = fList.size() + eList.size() + vList.size();
		
		info = "";
		info = info + "-- start --\n\n";
			
		if (size == 1) {
			info = info + size + " selected object.\n\n";
		} else {
			info = info + size + " selected objects.\n\n";	
		}
		
		
		if (vList.size() == 1) {
			info = info + "1 selected vertex, ";			
		} else {
			info = info + vList.size() + " selected vertices, ";
		}
		if (eList.size() == 1) {
			info = info + "1 selected edge, and ";			
		} else {
			info = info + eList.size() + " selected edges, and ";
		}
		if (fList.size() == 1) {
			info = info + "1 selected face.\n\n";			
		} else {
			info = info + fList.size() + " selected faces.\n\n";
		}
		
		if (vList.size() != 0) {
			for (int v = 0; v < vList.size(); v++) {
				info = info + "Vertex " + vList.get(v).getId() + " >> coords ( " + vList.get(v).getCoords().getX() + " , "
				+ vList.get(v).getCoords().getY() + " , " + vList.get(v).getCoords().getZ() + " ).\n";
			}
			info = info + "\n";
		}

		if (eList.size() != 0) {
			for (int e = 0; e < eList.size(); e++) {
				info = info + "Edge " + eList.get(e).getId() + " >> vertex 1 (ID: " + eList.get(e).getVStart().getId()
				+ "), vertex 2 (ID: " + eList.get(e).getVEnd().getId() + ").\n";
			}
			info = info + "\n";
		}
		
		if (fList.size() != 0) {
			for (int f = 0; f < fList.size(); f++) {
				String vID = "";
				for (int a = 0; a < dataStructure.getVerticesFace(fList.get(f)).size(); a++) {
					String temp = dataStructure.getVerticesFace(fList.get(f)).get(a).getId();
					if (temp != null) {
						vID = vID + temp + ", ";
					}
				}
				String eID = "";
				for (int b = 0; b < dataStructure.getEdges(fList.get(f)).size(); b++) {
					eID = eID + dataStructure.getEdges(fList.get(f)).get(b).getId() + ", ";
				}
				info = info + "Face " + fList.get(f).getId() + ">> edges "
				+ eID + "/ vertices " + vID + ".\n";
			}
		}
		
		info = info + "-- finish --";

		JOptionPane.showMessageDialog(intFrame, info, "INFO", 1);
		
		controller.deSelectAll();
		
	}

	/** The undo method. */
	public void undo() {
		
	}

	/** The redo method. */
	public void redo() {
		
	}
	
}
