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
package br.ufmg.dees.insane.commons.command;

import java.awt.Point;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.RotationInX;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.RotationInY;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.Translation;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * Command which prepares the Interface to receive data to add lines.
 * @author Penna, Samuel & Pitangueira, Roque
 * @since november 2006
 * @version 15/05/2007
 */
public class RotationMouseCommand implements Command {
	
	private final InternalInterface intFrame;
	private double iniX;
	private double iniY;
	private double cX;
	private double cY;
	private double cZ;
	private boolean first = true;
	
	/** Creates new RotationMouseCommand.
	 * @param parent The parent InternalInterface
	 */
	public RotationMouseCommand(InternalInterface parent) {
		this.intFrame = parent;
		cX = (intFrame.getView().getController()).getBarycenter().getCoords().getX();
		cY = (intFrame.getView().getController()).getBarycenter().getCoords().getY();
		cZ = (intFrame.getView().getController()).getBarycenter().getCoords().getZ();
	}
	
	/** {@inheritDoc} */
	public void execute() {
		intFrame.getView().getDrawingArea().setRepainting(true);
		
		IPoint3d p = new IPoint3d();
		double th = p.getX();
		double tv = p.getY();
		
		intFrame.getView().getViewState().setInAction(true);
		
		if (first) {
			IPoint3d pIni = new IPoint3d(intFrame.getView().getDrawingArea().getWorldPoint(new Point(intFrame.getView().getDrawingArea().getPCX(), intFrame.getView().getDrawingArea().getPCY())));
			
			iniX = pIni.getX();
			iniY = pIni.getY();
			
			p = new IPoint3d(intFrame.getView().getDrawingArea().getWorldPoint(new Point(intFrame.getView().getDrawingArea().getDCX(), intFrame.getView().getDrawingArea().getDCY())));
			
			th = p.getX();
			tv = p.getY();
			
			p = new IPoint3d(intFrame.getView().getDrawingArea().getWorldPoint(new Point(intFrame.getView().getDrawingArea().getDCX(), intFrame.getView().getDrawingArea().getDCY())));
			
			iniX = p.getX();
			iniY = p.getY();
			
			intFrame.getView().getController().compose();
			intFrame.getView().getDrawingArea().repaint();
			
			first = false;
		} else {
			p = new IPoint3d(intFrame.getView().getDrawingArea().getWorldPoint(new Point(intFrame.getView().getDrawingArea().getDCX(), intFrame.getView().getDrawingArea().getDCY())));
			
			th = p.getX();
			tv = p.getY();
			
			IPoint3d b = (intFrame.getView().getController()).computeBarycenter().getCoords();
			cX = b.getX();
			cY = b.getY();
			cZ = b.getZ();
			
			(intFrame.getView().getViewState()).getGeoTransform().addTransformation(new Translation(-cX, -cY, -cZ));
			
			(intFrame.getView().getViewState()).getGeoTransform().addTransformation(new RotationInX(20 * (-tv + iniY)));
			
			(intFrame.getView().getViewState()).getGeoTransform().addTransformation(new RotationInY((20 * (th - iniX))));
			
			(intFrame.getView().getViewState()).getGeoTransform().addTransformation(new Translation(cX, cY, cZ));
			
			p = new IPoint3d(intFrame.getView().getDrawingArea().getWorldPoint(new Point(intFrame.getView().getDrawingArea().getDCX(), intFrame.getView().getDrawingArea().getDCY())));
			iniX = p.getX();
			iniY = p.getY();
			
			intFrame.getView().getController().compose();
			intFrame.getView().getDrawingArea().repaint();
			
		}
	}
	
	/** Impossible to redo - Not implemented. */
	public void redo() {
	}
	
	/** Impossible to undo - Not implemented. */
	public void undo() {
	}
	
}
