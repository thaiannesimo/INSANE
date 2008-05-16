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

import java.awt.Point;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * AddPointsBarCommand is a command for adding points.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class AddPointsBarCommand implements Command {

	private InternalInterfaceLearn parent;
	private ResourceBundle bundle;

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public AddPointsBarCommand(InternalInterfaceLearn parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
	}    

	/** {@inheritDoc} */
	public void execute() {
		this.parent = (InternalInterfaceLearn) parent.getOwner().getDesktop().getSelectedFrame();
		
		Point p = parent.getView().getDrawingArea().getViewPoint();
		((LearnController) parent.getView().getController()).getNode(p);
		int count = ((LearnController) parent.getView().getController()).getNodeList().size();
		if (count == 1) {
			((InsaneInterface) parent.getOwner()).getStatusBar().addText(bundle.getString("uiMsgSelectSecondPoint"));
		} else if (count == 2) {
			String dialog = JOptionPane.showInputDialog(parent.getOwner(), bundle.getString("uiMsgEnterTheDistance"), bundle.getString("uiMsgDistance"), JOptionPane.QUESTION_MESSAGE);
			if (dialog == null) {
				new CancelCommand(parent).execute();
			} else {
				IPoint3d coordFirstNode = ((LearnController) parent.getView().getController()).getNodeList().get(0).getPoint();
				IPoint3d coordSecondNode = ((LearnController) parent.getView().getController()).getNodeList().get(1).getPoint();
				double distance = Double.parseDouble(dialog);
				double coef = distance / (coordFirstNode.distance(coordSecondNode));
				double x = coordFirstNode.getX() + coef * (coordSecondNode.getX() - coordFirstNode.getX());
				double y = coordFirstNode.getY() + coef * (coordSecondNode.getY() - coordFirstNode.getY());
				double z = coordFirstNode.getZ() + coef * (coordSecondNode.getZ() - coordFirstNode.getZ());
				IPoint3d coordPoint = new IPoint3d(x, y, z);
				Vertex point = new Vertex(bundle.getString("uiMsgPoint") + " (" + formatNumber().format(coordPoint.getX()) + "," + formatNumber().format(coordPoint.getY()) + ")", coordPoint);
				((LearnController) parent.getView().getController()).addPoint(point);
				((InsaneInterface) parent.getOwner()).getStatusBar().addText(bundle.getString("uiMsgSelectFirstPoint"));
			} 
			((LearnController) parent.getView().getController()).clearNodeList();
		}

		parent.getView().getController().compose();
		parent.getView().getDrawingArea().repaint();
	}
	
	/**
	 * The method return a NumberFormat.
	 * @return fmt The Number Format.
	 */
	public NumberFormat formatNumber() {
		DecimalFormat fmt = new DecimalFormat();
		DecimalFormatSymbols fsym = new DecimalFormatSymbols();
		fsym.setDecimalSeparator('.');
		fmt.setDecimalFormatSymbols(fsym);
		fmt.applyPattern("0.000");
		return fmt;
	}

	/** {@inheritDoc} */
	public void undo() {
	}

	/** {@inheritDoc} */
	public void redo() {
	}
}
