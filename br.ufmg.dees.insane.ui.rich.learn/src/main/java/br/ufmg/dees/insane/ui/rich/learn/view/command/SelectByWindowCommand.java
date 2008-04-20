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
import java.awt.Rectangle;
import java.awt.geom.Rectangle2D;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.PreviewZoomCommand;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;

/**
 * This command is used to select elements by window.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */
public class SelectByWindowCommand implements Command {

	private InternalInterfaceLearn		parent;
	private Rectangle2D				rec2d;
	private int						clicks	= 0;
	private Point					pV1, pV2;

	/**
	 * Default constructor.
	 * @param parent The current InternalInterfaceMesh.
	 */
	public SelectByWindowCommand(InternalInterfaceLearn parent) {
		this.parent = parent;
	}

	/** {@inheritDoc} */
	public void execute() {
		clicks++;
		Point pView = new Point();
		pView = parent.getView().getDrawingArea().getViewPoint();

		if (clicks == 1) {
			pV1 = pView;
			PreviewZoomCommand pz = new PreviewZoomCommand(parent);
			pz.setInitialPoint(pView);
			parent.getView().getDrawingArea().setMovedCommand(pz);
			parent.getView().getDrawingArea().setRepainting(true);
		}
		if (clicks == 2) {
			pV2 = pView;
			parent.getView().getDrawingArea().setMovedCommand(null);
			parent.getView().getDrawingArea().setRepainting(false);
			parent.getView().getDrawingArea().setShape(null);
			rec2d = new Rectangle((int) Math.min(pV1.getX(), pV2.getX()), (int) Math.min(pV1.getY(), pV2.getY()), (int) Math.abs(pV1.getX() - pV2.getX()), (int) Math.abs(pV1.getY() - pV2.getY()));
			this.selectObjects();
			clicks = 0;
		}
	}

	/**
	 * Selects the objects that are inside of a rectangle.
	 */
	private void selectObjects() {
		((LearnController) parent.getView().getController()).select(rec2d);
	}

	/**
	 * Sets the clicks variable. 
	 * @param n The number of mouse clicks.
	 */
	public void setClick(int n) {
		this.clicks = n;
	}

	/**
	 * Impossible to undo - not implemented.
	 */
	public void undo() {
	}

	/**
	 * Impossible to redo - not implemented.
	 */
	public void redo() {
	}
} // end of this class
