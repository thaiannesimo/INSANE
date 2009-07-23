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

import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.dialog.BreakEdgeRelativeDialog;

/**
 * A command to break edges (at relative position).
 * @author Vilela, Carlos Henrique Belem
 * @since 24 abr 2009
 */
public class BreakEdgeRelativeCommand implements Command {

	private InternalInterface	intFrame;
	private ControllerJOGL		controller;
	private DrawingAreaJOGL		da;
	private ResourceBundle		bundle;

	/**
	 * 
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public BreakEdgeRelativeCommand(InternalInterface parent) {
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.DrawingAreaJOGL", intFrame.getLocale());
	}

	/**
	 * The execute method.<br>
	 */
	public void execute() {
		boolean v = controller.getSelectedVerticesList().size() == 0;
		boolean e = controller.getSelectedEdgesList().size() == 0;
		boolean f = controller.getSelectedFacesList().size() == 0;
		
		da.removeAllCommands();

		if (!e && v && f && controller.getSelectedEdgesList().size() == 1) {
			if (controller.getSelectedEdgesList().get(0).getShapeCurve() == null) {
				BreakEdgeRelativeDialog dlg = new BreakEdgeRelativeDialog(intFrame, false);
				dlg.setVisible(true);
			} else {
				JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdBERMsg1"), "Ooops...", 1);
			}
		} else if (e) {
			JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdBERMsg2"), "Ooops...", 1);
		} else if (!v || !f || controller.getSelectedEdgesList().size() > 1) {
			JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdBERMsg3"), "Ooops...", 1);
		}

		da.setRightClickedCommand(new CancelCommandJOGL(intFrame));
		da.setCursor();
		da.setShape(null);
		da.setMovedCommand(new DoesNothingCommand());
	}

	/** Impossible to undo - not implemented. */
	public void undo() {
	}

	/** Impossible to redo - not implemented. */
	public void redo() {
	}

} // end of this class
