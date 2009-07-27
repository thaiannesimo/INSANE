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
package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.PreviewZoomCommand;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.draw.AreaGPDraw;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/**
 * This command is used to select elements by window.
 * @author Ferreira, Reginaldo & Pitangueira, Roque & Penna, Samuel
 * @since 07/05/2007
 * @version 26/12/2007
 */
public class SelectByWindowCommand implements Command {

	private InternalInterfaceMesh	intFrame;
	private InsaneInterface			frame;
	private MeshPrepController		controller;
	private DrawingArea				da;
	private ArrayList<Draw>			pointsDrawList;
	private ArrayList<Draw>			closefacesDrawList, openfacesDrawList;
	private ArrayList<Object>		selection;
	private Rectangle2D				rec2d;
	private int						clicks	= 0;
	private Point					pV1, pV2;
	private ResourceBundle			bundle;

// *****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The current InternalInterfaceMesh.
	 */
	public SelectByWindowCommand(InternalInterfaceMesh parent) {
		this.intFrame = parent;
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.da = this.intFrame.getView().getDrawingArea();
		this.controller = (MeshPrepController) this.intFrame.getView().getController();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.selection = this.controller.getSelection();
		this.pointsDrawList = this.controller.getPointsDraw();
		this.closefacesDrawList = this.controller.getClosedFacesDraw();
		this.openfacesDrawList 	= this.controller.getOpenedFacesDraw();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void execute() {
		clicks++;
		Point pView = new Point();
		pView = da.getViewPoint();

		if (clicks == 1) {
			pV1 = pView;
			PreviewZoomCommand pz = new PreviewZoomCommand(intFrame);
			pz.setInitialPoint(pView);
			da.setMovedCommand(pz);
			da.setRepainting(true);
			frame.getStatusBar().addText(bundle.getString("cmdSelect_msg7"));
		}
		if (clicks == 2) {
			pV2 = pView;
			da.setMovedCommand(null);
			da.setRepainting(false);
			da.setShape(null);
			rec2d = new Rectangle((int) Math.min(pV1.getX(), pV2.getX()), (int) Math.min(pV1.getY(), pV2.getY()), (int) Math.abs(pV1.getX() - pV2.getX()), (int) Math.abs(pV1.getY() - pV2.getY()));
			this.selectObjects();
			String msg = controller.getSelection().size() + bundle.getString("cmdSelect_msg14") + "  ";
			frame.getStatusBar().addText(msg + bundle.getString("cmdSelect_msg1"));
			frame.getStatusBar().addText(bundle.getString("cmdSelect_msg6"));
			clicks = 0;
		}
	}

// ****************************************************************************

	/**
	 * Selects the objects that are inside of a rectangle.
	 */
	private void selectObjects() {
		int cont = 0;
		Draw draw;
		PrepViewState state = (PrepViewState) intFrame.getView().getViewState();

		// Verifying the vertex.
		if (state.getVertexVisualizable().isSelectable()) {
			ListIterator<Draw> itrP = pointsDrawList.listIterator();
			while (itrP.hasNext()) {
				draw = itrP.next();
				if (rec2d.contains(draw.getLocation())) {
					if (draw.isSelected()) {
						this.removeSelect(draw);
					} else {
						this.addSelect(draw);
					}
					cont++;
				}
			}
		}
		
		
		// Verifying the opened faces.
		if (state.getFaceVisualizable().isSelectable()) {
			Point p;
			int nPoints;
			ListIterator<Draw> itrF = openfacesDrawList.listIterator();
			while (itrF.hasNext()) {
				nPoints = 0;
				draw = itrF.next();
				ArrayList<Point> faceViewPoints = new ArrayList<Point>();
				faceViewPoints = ((AreaGPDraw) draw).getPoints();
				for (int i = 0; i < faceViewPoints.size(); i++) {
					p = faceViewPoints.get(i);
					if (rec2d.contains(p)) {
						nPoints++;
					}
				}

				if (nPoints != 0) {
					if (draw.isSelected()) {
						this.removeSelect(draw);
					} else {
						this.addSelect(draw);
					}
					cont++;
				}
			}
		}

		
		// Verifying the closed faces.
		if (state.getFaceVisualizable().isSelectable()) {
			Point p;
			int nPoints;
			ListIterator<Draw> itrF = closefacesDrawList.listIterator();
			while (itrF.hasNext()) {
				nPoints = 0;
				draw = itrF.next();
				ArrayList<Point> faceViewPoints = new ArrayList<Point>();
				faceViewPoints = ((AreaGPDraw) draw).getPoints();
				for (int i = 0; i < faceViewPoints.size(); i++) {
					p = faceViewPoints.get(i);
					if (rec2d.contains(p)) {
						nPoints++;
					}
				}

				if (nPoints == faceViewPoints.size()) {
					if (draw.isSelected()) {
						this.removeSelect(draw);
					} else {
						this.addSelect(draw);
					}
					cont++;
				}
			}
		}
	}

// ****************************************************************************

	/** 
	 * Selects the draw.
	 * @param draw A kind of draw.
	 */
	private void addSelect(Draw draw) {
		draw.setSelected(true);
		selection.add(draw.getRepresents());
	}

// ****************************************************************************

	/** 
	 * Removes the selection of the draw.
	 * @param draw A kind of draw.
	 */
	private void removeSelect(Draw draw) {
		int index;
		draw.setSelected(false);
		index = selection.indexOf(draw.getRepresents());
		selection.remove(index);
	}

// ****************************************************************************

	/**
	 * Sets the clicks variable. 
	 * @param n The number of mouse clicks.
	 */
	public void setClick(int n) {
		this.clicks = n;
	}

// ****************************************************************************

	/**
	 * Impossible to undo - not implemented.
	 */
	public void undo() {
	}

// *****************************************************************************

	/**
	 * Impossible to redo - not implemented.
	 */
	public void redo() {
	}

// ****************************************************************************
} // end of this class
