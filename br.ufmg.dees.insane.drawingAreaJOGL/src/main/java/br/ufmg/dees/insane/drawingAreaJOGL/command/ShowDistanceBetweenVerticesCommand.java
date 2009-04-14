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

import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A command to show the distance between two vertices.
 * @author Vilela, Carlos Henrique Belem
 * @since 17 mar 2009
 */
public class ShowDistanceBetweenVerticesCommand implements Command {

	private InternalInterface	intFrame;
	private ControllerJOGL		controller;
	private DrawingAreaJOGL		da;
	private ResourceBundle		bundle;

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo
	 */
	public ShowDistanceBetweenVerticesCommand(InternalInterface parent) {
		this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
		//this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.DrawingAreaJOGL", intFrame.getOwner().getLocale());
	}

	/**
	 * The execute method.
	 */
	public void execute() {
		boolean v = controller.getSelectedVerticesList().size() == 0;
		boolean e = controller.getSelectedEdgesList().size() == 0;
		boolean f = controller.getSelectedFacesList().size() == 0;
		
		da.removeAllCommands();

		if (v && e && f) {
			JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdSDMsg1"), "Info", 1);
		} else {
			if ((!v && e && f) && (controller.getSelectedVerticesList().size() == 2)) {
				NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
				numberFormat.setMaximumFractionDigits(5);
				
				IPoint3d p1 = controller.getSelectedVerticesList().get(0).getCoords();
				IPoint3d p2 = controller.getSelectedVerticesList().get(1).getCoords();
				
				double distX = Double.parseDouble(numberFormat.format(Math.sqrt((p1.getX() - p2.getX()) * (p1.getX() - p2.getX()))));
				double distY = Double.parseDouble(numberFormat.format(Math.sqrt((p1.getY() - p2.getY()) * (p1.getY() - p2.getY()))));
				double distZ = Double.parseDouble(numberFormat.format(Math.sqrt((p1.getZ() - p2.getZ()) * (p1.getZ() - p2.getZ()))));
				double dist = Double.parseDouble(numberFormat.format(Math.sqrt(distX * distX + distY * distY + distZ * distZ)));
				
				String message = bundle.getString("cmdSDMsg2");
				message += "X: " + distX + "          Y: " + distY + "          Z: " + distZ + "\n";
				message += bundle.getString("cmdSDMsg3") + dist;
				
				((InsaneInterface) intFrame.getOwner()).getStatusBar().setText(message);
				((InsaneInterface) intFrame.getOwner()).getStatusBar().repaint();
			} else {
				JOptionPane.showMessageDialog(intFrame, bundle.getString("cmdSDMsg4"), "Info", 1);
			}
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
