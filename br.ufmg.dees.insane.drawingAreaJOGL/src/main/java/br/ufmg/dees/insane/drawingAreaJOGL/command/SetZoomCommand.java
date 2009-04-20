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
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This class is a implementation of the interface Command.
 * @author Debora Cordeiro, Samuel Penna, Roque Pitangueira
 * @see br.ufmg.dees.insane.commons.command.Commad
 */
public class SetZoomCommand implements Command {

	private InternalInterface parent;
	private  int click = 0;
	private IPoint3d po;

	/**
	 * The constructor.
	 * @param parent the InternalInterfaceCrossSection
	 */
	public SetZoomCommand(InternalInterface parent) {
		this.parent = parent;
	}

	/**
	 * 
	 */
	public void execute() {
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", parent.getOwner().getLocale());
		IPoint3d point = new IPoint3d(((IViewJOGL) parent.getView()).getDrawingAreaJOGL().getWorldPoint());
		click++;
		
				
		if (click % 2 != 0) {
			po = point;
			PreviewZoomCommand pz = new PreviewZoomCommand(parent);
			pz.setInitialPoint(po);
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setMovedCommand(pz);
			((InsaneInterface) parent.getOwner()).getStatusBar().addText(bundle.getString("cmdZoomWindow_msg2"));
		} else {
			double width = Math.abs(point.getX() - po.getX());
			double heigth = Math.abs(point.getY() - po.getY());

//			if (width / 2.0 < heigth / 2.0) {
//				width = heigth;
//			} else {
//				heigth = width;
//			}
//				
			
			IPoint3d fin = ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().getWorldPoint();
			ArrayList<Vertex> vList = new ArrayList<Vertex>();
			
			Vertex p1 = new Vertex("", po);
			Vertex p2 = new Vertex("", new IPoint3d(fin.getX(), po.getY(), 0.0));
			Vertex p3 = new Vertex("", new IPoint3d(fin));
			Vertex p4 = new Vertex("", new IPoint3d(po.getX(), fin.getY(), 0.0));
			
			vList.add(p1);
			vList.add(p2);
			vList.add(p3);
			vList.add(p4);
					
			((IViewJOGL) parent.getView()).getControllerJOGL().setBarycenter(ComputationalGeometry.barycentre(vList));
			
			((IViewJOGL) parent.getView()).getViewStateJOGL().setLimits(width, heigth, ((IViewJOGL) parent.getView()).getViewStateJOGL().getLimits()[5]);
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setLimits(width, heigth, ((IViewJOGL) parent.getView()).getViewStateJOGL().getLimits()[5]);
			
			
//			double[] limits = new double[6];
//			limits[0] = 0.0;
//			limits[1] = 0.0;
//			limits[2] = ((IViewJOGL) parent.getView()).getViewStateJOGL().getLimits()[2];
//			limits[3] = width;
//			limits[4] = heigth;
//			limits[5] = ((IViewJOGL) parent.getView()).getViewStateJOGL().getLimits()[5];
			
//			((IViewJOGL) parent.getView()).getViewStateJOGL().setLimits(limits);
			((IViewJOGL) parent.getView()).getViewStateJOGL().setLimitsHasChanged(true);
//			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setLimits(limits);
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().recompose();

			
		//	double movX = -(po.getX() + ((point.getX() - po.getX()) / 2.0));
		//	double movY = -(po.getY() + ((point.getY() - po.getY()) / 2.0));
		//	double movZ = 0.0;
			
			double movX = -(point.getX() - po.getX());
			double movY = -(point.getY() - po.getY());
			double movZ = 0.0;

			((IViewJOGL) parent.getView()).getViewStateJOGL().setMovX(movX);
			((IViewJOGL) parent.getView()).getViewStateJOGL().setMovY(movY);
			((IViewJOGL) parent.getView()).getViewStateJOGL().setMovZ(movZ);
		
			((IViewJOGL) parent.getView()).getViewStateJOGL().setTranslating(true);
			
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().removeAllCommands();
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setClickedCommand(new SelectCommandJOGL(parent));
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setRightClickedCommand(new SelectCommandJOGL(parent));
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setCursor();

			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setMovedCommand(null);
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setShape(null);
			
		
		}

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
