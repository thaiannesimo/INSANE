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

package br.ufmg.dees.insane.ui.rich.geoJOGL.view.command;

import java.awt.Point;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * Command to move the drawing using the mouse.
 * 
 * @author Vilela, Carlos Henrique Belém
 * @since 19 nov 2008
 */
public class MoveMouseCommand implements Command {

	private final InternalInterfaceGeoJOGL intFrame;
	private double iniX;
	private double iniY;
	private boolean first = true;

	/**
	 * Cancel all commands and sets the cursor to the selection mode.
	 * @param parent The parent InternalInterface
	 */
	public MoveMouseCommand(InternalInterface parent) {
		this.intFrame = (InternalInterfaceGeoJOGL) parent;
	}

	/** {@inheritDoc} */
	public void execute() {
		IPoint3d p = new IPoint3d();
		double th = p.getX();
		double tv = p.getY();

		if (first) {

			IPoint3d pIni = new IPoint3d(((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().getWorldPoint(
					new Point(((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().getPCX(), 
							((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().getPCY())));

			iniX = pIni.getX();
			iniY = pIni.getY();

			p = new IPoint3d(((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().getWorldPoint(
					new Point(((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().getDCX(), 
							((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().getDCY())));

			th = p.getX();
			tv = p.getY();

			p = new IPoint3d(((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().getWorldPoint(
					new Point(((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().getDCX(), 
							((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().getDCY())));

			iniX = p.getX();
			iniY = p.getY();
			((GeoJOGLView) intFrame.getView()).getViewStateJOGL().setLimitsHasChanged(false);
			((GeoJOGLView) intFrame.getView()).getViewStateJOGL().setTranslating(true);
			first = false;
		} else {
			p = new IPoint3d(((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().getWorldPoint(
					new Point(((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().getDCX(), 
							((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().getDCY())));

			th = p.getX();
			tv = p.getY();

			double movX = -iniX + th;
			double movY = -iniY + tv;
			// Using limits and reseting zoom
			((GeoJOGLView) intFrame.getView()).getViewStateJOGL().setMovX(movX);
			((GeoJOGLView) intFrame.getView()).getViewStateJOGL().setMovY(movY);
			((GeoJOGLView) intFrame.getView()).getViewStateJOGL().setMovZ(0.0);

			// ((GeoJOGLView)intFrame.getView()).getDrawingAreaJOGL().setLimits(
			// xMin+movX, xMax+movX, yMin+movY, yMax+movY, 0, 0,null);

			p = new IPoint3d(((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().getWorldPoint(
					new Point(((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().getDCX(), 
							((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().getDCY())));
			iniX = p.getX();
			iniY = p.getY();

			((GeoJOGLView) intFrame.getView()).getViewStateJOGL().setTranslating(true);
		}
		((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().display();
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
