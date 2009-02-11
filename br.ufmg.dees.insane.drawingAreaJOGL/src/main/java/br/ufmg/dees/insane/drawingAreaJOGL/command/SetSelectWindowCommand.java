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

import java.awt.Point;
import java.awt.Polygon;
import java.util.LinkedList;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This class is a implementation of the interface Command.
 * @author Debora Cordeiro, Samuel Penna, Carlos Henrique
 * @see br.ufmg.dees.insane.commons.command.Commad
 */
public class SetSelectWindowCommand implements Command {

	private InternalInterface parent;
	private int click = 0;
	private IPoint3d po;
	
	/**
	 * The constructor.
	 * @param parent the InternalInterfaceCrossSection
	 */
	public SetSelectWindowCommand(InternalInterface parent) {
		this.parent = parent;
	}

	/**
	 * 
	 */
	public void execute() {
		//((IViewJOGL) parent.getView()).getControllerJOGL().deSelectAll();
		
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", parent.getOwner().getLocale());
		IPoint3d point = ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().getWorldPoint();
		click++;
		
		if (click % 2 != 0) {
			po = point;
			PreviewZoomCommand pz = new PreviewZoomCommand(parent);
			//pz.execute();
			pz.setInitialPoint(((IViewJOGL) parent.getView()).getDrawingAreaJOGL().getWorldPoint());
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setMovedCommand(pz);
			((InsaneInterface) parent.getOwner()).getStatusBar().addText(bundle.getString("cmdZoomWindow_msg2"));
		}
						
			IPoint3d[] shp = ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().getShape();
			//IPoint3d[] shp = pz.getShape();
			
			Polygon poly = new Polygon();
			for (int i = 0; i < 4; i++) {
				Point p = new Point(((IViewJOGL) parent.getView()).getDrawingAreaJOGL().getViewPoint(shp[i]));
				poly.addPoint(p.x, p.y);
			}
			
			HalfEdgeDataStructure ds = ((IViewJOGL) parent.getView()).getControllerJOGL().getDataStructure();
			
			for (int i = 0; i < ds.getVerticesList().size(); i++) {
				Point p = ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().getViewPoint(ds.getVerticesList().get(i).getCoords());
				if (poly.contains(p)) {
					((IViewJOGL) parent.getView()).getControllerJOGL().getSelectedVerticesList().add(ds.getVerticesList().get(i));
					LinkedList<Edge> eList =  ds.getEdges(ds.getVerticesList().get(i));
						for (int j = 0; j < eList.size(); j++) {
							((IViewJOGL) parent.getView()).getControllerJOGL().getSelectedEdgesList().add(eList.get(i));
												
						}
				}
			}
			
//			double minX = poly.getBounds().getMinX();
//			double minY = poly.getBounds().getMinY();
//			double w = poly.getBounds().getWidth();
//			double h = poly.getBounds().getHeight();
//			double dx = w / 100.0;
//			double dy = h / 100.0;
//			
//			
//			((IViewJOGL) parent.getView()).getControllerJOGL().select(p);
						
			double movX = -(po.getX() + ((point.getX() - po.getX()) / 2.0));
			double movY = -(po.getY() + ((point.getY() - po.getY()) / 2.0));
			double movZ = 0.0;

			((IViewJOGL) parent.getView()).getViewStateJOGL().setMovX(movX);
			((IViewJOGL) parent.getView()).getViewStateJOGL().setMovY(movY);
			((IViewJOGL) parent.getView()).getViewStateJOGL().setMovZ(movZ);
			
			((IViewJOGL) parent.getView()).getViewStateJOGL().setTranslating(true);
			
			
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().removeAllCommands();
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setClickedCommand(null);
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setRightClickedCommand(new CancelCommandJOGL(parent));
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setCursor();

			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setMovedCommand(null);
			//((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setShape(null);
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
