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

import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.PreviewZoomCommand;
import br.ufmg.dees.insane.commons.command.SelectCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Débora Cordeiro
 * 
 */
public class ZoomWindowJOGLCommand implements Command {

	private InternalInterface parent;
	private int click = 0;
	private Point2D po;

	/**
	 * The constructor.
	 * @param parent the InternalInterfaceCrossSection
	 */
	public ZoomWindowJOGLCommand(InternalInterface parent) {
		this.parent = parent;
	}

	/**
	 * 
	 */
	public void execute() {
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", parent.getOwner().getLocale());

		Point2D point = ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().getWorldPoint();
		click++;
		if (click % 2 != 0) {
			po = point;
			PreviewZoomCommand pz = new PreviewZoomCommand(parent);
			//pz.setInitialPoint(po);
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setMovedCommand(pz);
			((InsaneInterface) parent.getOwner()).getStatusBar().addText(bundle.getString("cmdZoomWindow_msg2"));
		} else {
			IPoint3d p1 = new IPoint3d(po);
			IPoint3d p2 = new IPoint3d(point.getX(), po.getY(), 0.0);
			IPoint3d p3 = new IPoint3d(point);
			IPoint3d p4 = new IPoint3d(po.getX(), point.getY(), 0.0);

			double[] limits = new double[6];
			limits[0] = (po.getX() + point.getX()) / 2.0;
			limits[1] = (po.getY() + point.getY()) / 2.0;
			limits[2] = 0.0;
			limits[3] = Math.abs(point.getX() - po.getX());
			limits[4] = Math.abs(point.getY() - po.getY());
			limits[4] = ((IViewJOGL) parent.getView()).getViewStateJOGL().getLimits()[5];

			((IViewJOGL) parent.getView()).getViewStateJOGL().setLimits(limits);
			((IViewJOGL) parent.getView()).getViewStateJOGL().setLimitsHasChanged(true);
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setLimits(limits);
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().recompose();

			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().removeAllCommands();
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setClickedCommand(new SelectCommand(parent));
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setRightClickedCommand(new SelectCommand(parent));
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setCursor();

			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setMovedCommand(null);
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setRepainting(false);
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setShape(null);
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().recompose();
		}

//		// pressed
//		double pCX = ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().getPCX();
//		double pCY = ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().getPCY();
//		// dragged
//		double dCX = ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().getDCX();
//		double dCY = ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().getDCY();
//		// released
//		double rCX = ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().getRCX();
//		double rCY = ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().getRCY();

//		 GL gl;
//				
//		 gl.glBegin(GL.GL_LINE_LOOP);
//		 gl.glColor3f(1.0f, 1.0f, 1.0f);
//		 gl.glVertex3d(pCX, pCY, 0.0);
//		 gl.glVertex3d(dCX, pCY, 0.0);
//		 gl.glVertex3d(dCX, dCY, 0.0);
//		 gl.glVertex3d(pCX, dCY, 0.0);
//				
//		 gl.glEnd();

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

}
