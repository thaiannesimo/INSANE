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

package br.ufmg.dees.insane.ui.rich.learn.view.command;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * NaturalCoordsToolTipCommand is a command for setting a tooltip with natural coords.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class NaturalCoordsToolTipCommand implements Command {

	private InternalInterfaceLearn parent;
	private ResourceBundle bundle;
	
	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public NaturalCoordsToolTipCommand(InternalInterfaceLearn parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
	}    

	/** {@inheritDoc} */
	public void execute() {
		this.parent = (InternalInterfaceLearn) parent.getOwner().getDesktop().getSelectedFrame();
		Point2D worldPoint = parent.getView().getDrawingArea().getWorldPoint();
		IPoint3d p3d = new IPoint3d(worldPoint);
		ArrayList<Element> elementList = ((LearnController) parent.getView().getController()).containsElements(p3d);
		if (elementList.size() > 0) {
			IPoint3d naturalCoord = elementList.get(0).getNaturalCoords(p3d);
			parent.getView().getDrawingArea().setToolTipText(bundle.getString("uiMsgElement") + elementList.get(0).getLabel() + ": (" + naturalCoord.getX() + "," + naturalCoord.getY() + "," + naturalCoord.getZ() + ")");
		} else {
			parent.getView().getDrawingArea().setToolTipText("");
		}
			
	}

	/** {@inheritDoc} */
	public void undo() {
	}

	/** {@inheritDoc} */
	public void redo() {
	}
}
