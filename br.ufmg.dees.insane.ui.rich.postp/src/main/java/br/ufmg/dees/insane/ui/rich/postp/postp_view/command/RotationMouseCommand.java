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
package br.ufmg.dees.insane.ui.rich.postp.postp_view.command;

import java.awt.Point;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.RotationInX;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.RotationInY;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.Translation;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.postp_controller.PostpController;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.PostpViewState;
import br.ufmg.dees.insane.util.IPoint3d;

/** The redraw command.
 *
 * @since March 2007
 * @version 23/05/2007
 */
public class RotationMouseCommand implements Command {

	private InternalInterfacePostp intFrame;
	double iniX ;
	double iniY;
	double cX ;
	double cY;
	double cZ;
	boolean first = true;
//	*****************************************************************************

	/** Cancel all commands and sets the cursor to the selection mode. */
	public RotationMouseCommand(InternalInterfacePostp parent)
	{
		this.intFrame = parent;
		cX = ((PostpController)intFrame.getView().getController()).getBaricenter().getCoords().x;
		cY = ((PostpController)intFrame.getView().getController()).getBaricenter().getCoords().y;
		cZ = ((PostpController)intFrame.getView().getController()).getBaricenter().getCoords().z;
	}

//	*****************************************************************************

	/** The execute method. */
	public void execute()
	{
		intFrame.getView().getDrawingArea().setRepainting(true);
		
		IPoint3d p = new IPoint3d(); 
		double th = p.x;
		double tv = p.y;

		if(first){
//			Image img = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ZoomExtents16.gif"));
//			try{
//				intFrame.getView().getDrawingArea().setCursor(Toolkit.getDefaultToolkit().createCustomCursor(img, new Point(0, 0), new String()));
//			}catch(IndexOutOfBoundsException obe){
//				System.out.println(obe.toString());
//			}

			IPoint3d pIni = new IPoint3d(intFrame.getView().getDrawingArea().getWorldPoint(
					new Point(intFrame.getView().getDrawingArea().getPCX(),
							intFrame.getView().getDrawingArea().getPCY())));

			iniX = pIni.x;
			iniY = pIni.y; 

			p = new IPoint3d(intFrame.getView().getDrawingArea().getWorldPoint(
					new Point(intFrame.getView().getDrawingArea().getDCX(),
							intFrame.getView().getDrawingArea().getDCY()))); 

			th = p.x;
			tv = p.y;

			p = new IPoint3d(intFrame.getView().getDrawingArea().getWorldPoint(
					new Point(intFrame.getView().getDrawingArea().getDCX(),
							intFrame.getView().getDrawingArea().getDCY())));

			iniX = p.x; 
			iniY = p.y;

			intFrame.getView().getController().compose();
			intFrame.getView().getDrawingArea().repaint();
			
			first = false;
		}else{
			p = new IPoint3d(intFrame.getView().getDrawingArea().getWorldPoint(
					new Point(intFrame.getView().getDrawingArea().getDCX(),
							intFrame.getView().getDrawingArea().getDCY()))); 

			th = p.x;
			tv = p.y;
			
			IPoint3d b =  ((PostpController)intFrame.getView().getController()).computeBaricenter().getCoords();
			cX = b.x;
			cY = b.y;
			cZ = b.z;
			
			((PostpViewState)intFrame.getView().getViewState()).getGeoTransformViewState()
			.getGeoTransform().addTransformation(new Translation(-cX,-cY,-cZ));
			
			((PostpViewState)intFrame.getView().getViewState()).getGeoTransformViewState()
			.getGeoTransform().addTransformation(new RotationInX(20*(-tv+iniY)));
			
			((PostpViewState)intFrame.getView().getViewState()).getGeoTransformViewState()
			.getGeoTransform().addTransformation(new RotationInY((20*(th-iniX))));

			
			((PostpViewState)intFrame.getView().getViewState()).getGeoTransformViewState()
			.getGeoTransform().addTransformation(new Translation(cX,cY,cZ));
			
			p = new IPoint3d(intFrame.getView().getDrawingArea().getWorldPoint(
					new Point(intFrame.getView().getDrawingArea().getDCX(),
							intFrame.getView().getDrawingArea().getDCY())));
			iniX = p.x; 
			iniY = p.y;

			intFrame.getView().getController().compose();
			intFrame.getView().getDrawingArea().repaint();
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

//	****************************************************************************    
}

