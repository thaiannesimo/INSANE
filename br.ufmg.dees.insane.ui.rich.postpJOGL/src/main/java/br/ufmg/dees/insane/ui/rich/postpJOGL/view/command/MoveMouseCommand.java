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

package br.ufmg.dees.insane.ui.rich.postpJOGL.view.command;

import java.awt.Point;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.ui.rich.postpJOGL.InternalInterfacePostpJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpJOGLView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * Command which prepares the Interface to receive data to add lines.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since november 2006
 * @version 15/05/2007
 */
public class MoveMouseCommand implements Command {

	private final InternalInterfacePostpJOGL intFrame;
	private double iniX;
	private double iniY;
	private boolean first = true;

	/**
	 * Cancel all commands and sets the cursor to the selection mode.
	 * @param parent The parent InternalInterface
	 */
	public MoveMouseCommand(InternalInterface parent) {
		this.intFrame = (InternalInterfacePostpJOGL)parent;
	}

	/** {@inheritDoc} */
	public void execute() {
		IPoint3d p = new IPoint3d();
		double th = p.getX();
		double tv = p.getY();
		
		if (first) {

			IPoint3d pIni = new IPoint3d( ((PostpJOGLView)intFrame.getView()).getDrawingAreaJOGL().getWorldPoint(
					new Point( ((PostpJOGLView)intFrame.getView()).getDrawingAreaJOGL().getPCX(),
							((PostpJOGLView)intFrame.getView()).getDrawingAreaJOGL().getPCY())));

			iniX = pIni.getX();
			iniY = pIni.getY();

			p = new IPoint3d(((PostpJOGLView)intFrame.getView()).getDrawingAreaJOGL().getWorldPoint(
					new Point(((PostpJOGLView)intFrame.getView()).getDrawingAreaJOGL().getDCX(),
							((PostpJOGLView)intFrame.getView()).getDrawingAreaJOGL().getDCY())));

			th = p.getX();
			tv = p.getY();

			p = new IPoint3d(((PostpJOGLView)intFrame.getView()).getDrawingAreaJOGL().getWorldPoint(
					new Point(((PostpJOGLView)intFrame.getView()).getDrawingAreaJOGL().getDCX(),
							((PostpJOGLView)intFrame.getView()).getDrawingAreaJOGL().getDCY())));

			iniX = p.getX();
			iniY = p.getY();

			((PostpJOGLView)intFrame.getView()).getViewStateJOGL().setIsTanslating(true);
			first = false;
		} else {
			p = new IPoint3d(((PostpJOGLView)intFrame.getView()).getDrawingAreaJOGL().getWorldPoint(
					new Point(((PostpJOGLView)intFrame.getView()).getDrawingAreaJOGL().getDCX(),
							((PostpJOGLView)intFrame.getView()).getDrawingAreaJOGL().getDCY())));

			th = p.getX();
			tv = p.getY();
			
			//double xMin = ((PostpJOGLView)intFrame.getView()).getDrawingAreaJOGL().getLimits()[0];
		//	double xMax = ((PostpJOGLView)intFrame.getView()).getDrawingAreaJOGL().getLimits()[1];
		//	double yMin = ((PostpJOGLView)intFrame.getView()).getDrawingAreaJOGL().getLimits()[2];
		//	double yMax = ((PostpJOGLView)intFrame.getView()).getDrawingAreaJOGL().getLimits()[3];
		
			double movX = -(iniX - th);
			double movY = -(iniY - tv);
			// Using limits and reseting zoom
			((PostpJOGLView)intFrame.getView()).getViewStateJOGL().setXMov(movX);
			((PostpJOGLView)intFrame.getView()).getViewStateJOGL().setYMov(movY);
			((PostpJOGLView)intFrame.getView()).getViewStateJOGL().setZMov(0.0);
			
		//	((PostpJOGLView)intFrame.getView()).getDrawingAreaJOGL().setLimits(
		//			xMin+movX, xMax+movX, yMin+movY, yMax+movY, 0, 0,null);
			
			p = new IPoint3d(((PostpJOGLView)intFrame.getView()).getDrawingAreaJOGL().getWorldPoint(
					new Point(((PostpJOGLView)intFrame.getView()).getDrawingAreaJOGL().getDCX(), 
							((PostpJOGLView)intFrame.getView()).getDrawingAreaJOGL().getDCY())));
			iniX = p.getX();
			iniY = p.getY();
			((PostpJOGLView)intFrame.getView()).getViewStateJOGL().setIsTanslating(true);
		}
		((PostpJOGLView)intFrame.getView()).getDrawingAreaJOGL().display();
	}

	/**
	 * Impossible to redo - Not implemented.
	 */
	public void redo() {
	}

	/**
	 * Impossible to undo - Not implemented.
	 */
	public void undo() {
	}

}
