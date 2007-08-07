/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2005
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.commons.command;

import java.awt.Point;
import java.awt.geom.Rectangle2D;

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.util.IPoint3d;

/** The redraw command.
 *
 * @since March 2007
 * @version 23/05/2007
 */
public class ZoomAutoCommand implements Command {

	private InternalInterface parent;
	double iniX ;
	double iniY;
	double cX ;
	double cY;
	double cZ;
	boolean first = true;
//	*****************************************************************************

	/** Cancel all commands and sets the cursor to the selection mode. */
	public ZoomAutoCommand(InternalInterface parent)
	{
		this.parent = parent;
		cX = ((Controller)parent.getView().getController()).getBaricenter().getCoords().x;
		cY = ((Controller)parent.getView().getController()).getBaricenter().getCoords().y;
		cZ = ((Controller)parent.getView().getController()).getBaricenter().getCoords().z;
	}

//	*****************************************************************************

	/** The execute method. */
	public void execute()
	{
		parent.getView().getDrawingArea().setRepainting(true);
		
		IPoint3d p = new IPoint3d(); 
		double th = p.x;
		double tv = p.y;

		if(first){
			IPoint3d pIni = new IPoint3d(parent.getView().getDrawingArea().getWorldPoint(
					new Point(parent.getView().getDrawingArea().getPCX(),
							parent.getView().getDrawingArea().getPCY())));

			iniX = pIni.x;
			iniY = pIni.y; 

			p = new IPoint3d(parent.getView().getDrawingArea().getWorldPoint(
					new Point(parent.getView().getDrawingArea().getDCX(),
							parent.getView().getDrawingArea().getDCY()))); 

			th = p.x;
			tv = p.y;

			p = new IPoint3d(parent.getView().getDrawingArea().getWorldPoint(
					new Point(parent.getView().getDrawingArea().getDCX(),
							parent.getView().getDrawingArea().getDCY())));

			iniX = p.x; 
			iniY = p.y;

			parent.getView().getController().compose();
			parent.getView().getDrawingArea().repaint();
			
			first = false;
		}else{
			p = new IPoint3d(parent.getView().getDrawingArea().getWorldPoint(
					new Point(parent.getView().getDrawingArea().getDCX(),
							parent.getView().getDrawingArea().getDCY()))); 

			th = p.x;
			tv = p.y;
			
			Rectangle2D curr = parent.getView().getDrawingArea().getCurrentZoom();
			double w = (curr.getWidth() - (-th+iniX+tv-iniY))/8;
			double h = (curr.getHeight() - (-th+iniX+tv-iniY))/8; 
			
			if((-th+iniX+tv-iniY)>0){
				curr = new Rectangle2D.Double(curr.getX() - w, curr.getY() - h, curr.getWidth() + w, curr.getHeight() + h);
				parent.getView().getDrawingArea().setZoom(curr);
			}else{
				curr = new Rectangle2D.Double(curr.getX() + w, curr.getY() + h, curr.getWidth() - w, curr.getHeight() - h);
				parent.getView().getDrawingArea().setZoom(curr);
			}
			
			p = new IPoint3d(parent.getView().getDrawingArea().getWorldPoint(
					new Point(parent.getView().getDrawingArea().getDCX(),
							parent.getView().getDrawingArea().getDCY())));
			iniX = p.x; 
			iniY = p.y;
		}
	}

//	*****************************************************************************

	/** Impossible to redo - Not implemented */
	public void redo() {
	}

//	*****************************************************************************

	/** Impossible to undo - Not implemented */
	public void undo() {
	}

	public InternalInterface getParent() {
		return parent;
	}

	public void setParent(InternalInterface parent) {
		this.parent = parent;
	}

//	****************************************************************************    
}

