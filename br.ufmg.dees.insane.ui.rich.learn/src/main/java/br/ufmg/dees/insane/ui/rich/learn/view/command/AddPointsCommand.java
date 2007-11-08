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
package br.ufmg.dees.insane.ui.rich.learn.view.command;

import java.awt.geom.Point2D;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.IPoint3d;

/** Command which prepares the Interface to receive data to add points.
 *
 * @author Fern�ndez, Luiz
 * @since September 2007
 */
public class AddPointsCommand implements Command {

	private InternalInterfaceLearn parent;

	public AddPointsCommand(InternalInterfaceLearn parent)
	{
		this.parent = parent;
	}    

	/** The execute method.
	 * Prepares the Interface to receive data to add points.
	 */
	public void execute(){
		Point2D worldPoint = parent.getView().getDrawingArea().getWorldPoint();
		
		Vertex point = new Vertex("Point ("+worldPoint.getX()+","+worldPoint.getY()+")", new IPoint3d(worldPoint));
		((LearnController)parent.getView().getController()).addPoint(point);

		parent.getView().getController().compose();
		parent.getView().getDrawingArea().repaint();
	}

//	****************************************************************************

	/** Impossible to undo - not implemented. */
	public void undo() {
	}

//	****************************************************************************

	/** Impossible to redo - not implemented. */
	public void redo() {
	}

//	****************************************************************************    
}  // end of this class
