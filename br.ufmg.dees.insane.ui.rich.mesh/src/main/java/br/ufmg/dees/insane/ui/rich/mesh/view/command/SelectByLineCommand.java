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
import java.awt.Polygon;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.PreviewLineCommand;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.draw.AreaGPDraw;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This command is used to select the objects crossed by a line.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 07/05/2007
 * @version 30/10/2007
 */
public class SelectByLineCommand implements Command {

	private InternalInterfaceMesh	intFrame;
	private InsaneInterface			frame;
	private MeshPrepController		controller;
	private DrawingArea				da;
	private ArrayList<Draw>			openFacesDrawList, linesDrawList;
	private ArrayList<Object>		selection;
	private Line2D.Double			ln2d, ln2dTemp;
	private int						clicks	= 0;
	private Point2D					lnP1, lnP2;
	private ResourceBundle			bundle;
	private int						cont;

// *****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceGeo.
	 */
	public SelectByLineCommand(InternalInterfaceMesh parent) {
		this.intFrame = parent;
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.da = this.intFrame.getView().getDrawingArea();
		this.controller = (MeshPrepController) this.intFrame.getView().getController();
		this.selection = this.controller.getSelection();
		this.openFacesDrawList = this.controller.getOpenedFacesDraw();
		this.linesDrawList = this.controller.getLinesDraw();
		this.cont = 0;
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void execute() {
		clicks++;

		if (clicks == 1) {
			IPoint3d p3d = new IPoint3d(da.getWorldPoint());
			lnP1 = new Point2D.Double(p3d.getX(), p3d.getY());

			PreviewLineCommand pl = new PreviewLineCommand(intFrame);
			pl.setInitialPoint(da.getViewPoint());
			da.setMovedCommand(pl);
			da.setRepainting(true);
			frame.getStatusBar().addText(bundle.getString("cmdSelect_msg3"));
		}
		if (clicks == 2) {
			IPoint3d p3d = new IPoint3d(da.getWorldPoint());
			lnP2 = new Point2D.Double(p3d.getX(), p3d.getY());
			ln2dTemp = new Line2D.Double(lnP1, lnP2);

			da.setMovedCommand(null);
			da.setRepainting(false);
			da.setShape(null);

			this.selectObjects();
			frame.getStatusBar().addText(bundle.getString("cmdSelect_msg1"));
			frame.getStatusBar().addText(bundle.getString("cmdSelect_msg2"));
			clicks = 0;
		}
	}

// ****************************************************************************

	/**
	 * Selects the objects intercepted by a line.
	 */
	private void selectObjects() {
		PrepViewState state = (PrepViewState) intFrame.getView().getViewState();

		if (state.getFaceVisualizable().isSelectable()) {
			ListIterator<Draw> itr;
			itr = openFacesDrawList.listIterator();
			while (itr.hasNext()) {
				verifyFacesDraw(itr.next());
			}
		}
		
		if (state.getFaceVisualizable().isSelectable()) {
			ListIterator<Draw> itr;
			itr = linesDrawList.listIterator();
			while (itr.hasNext()) {
				verifyEdgesDraw(itr.next());
			}
		}
		
		if (cont > 0) {
			frame.getStatusBar().addText(cont + bundle.getString("cmdSelect_msg4"));
		} else {
			frame.getStatusBar().addText(bundle.getString("cmdSelect_msg5"));
		}
	}

// ****************************************************************************

	/** 
	 * Verify if the line intercepts the draw.
	 * @param draw A kind of draw
	 */
	private void verifyFacesDraw(Draw draw) {
		ArrayList<Polygon> facePolygons   = ((AreaGPDraw) draw).getFacePolygons();
		ArrayList<Point>   polygonsPoints = ((AreaGPDraw) draw).getPolygonPoints(facePolygons.get(0));
		
		Point p1 = polygonsPoints.get(0);
		Point p2 = polygonsPoints.get(polygonsPoints.size() - 1);
		ln2d = new Line2D.Double(da.getWorldPoint(p1), da.getWorldPoint(p2));

		if (ln2dTemp.intersectsLine(ln2d)) {
			if (draw.isSelected()) {
				draw.setSelected(false);
				selection.remove(draw.getRepresents());
			} else {
				draw.setSelected(true);
				selection.add(draw.getRepresents());
			}
			cont++;
		}
	}
	
	// ****************************************************************************

	/** 
	 * Verify if the line intercepts the draw.
	 * @param draw A kind of draw
	 */
	private void verifyEdgesDraw(Draw draw) {
		Point p1, p2;
		Edge edge;
		int index;

		edge = (Edge) draw.getRepresents();
		p1 = InquiryView.getPointTransformed(intFrame.getView(), edge.getVStart().getCoords());
		p2 = InquiryView.getPointTransformed(intFrame.getView(), edge.getVEnd().getCoords());
		ln2d = new Line2D.Double(da.getWorldPoint(p1), da.getWorldPoint(p2));
		if (ln2dTemp.intersectsLine(ln2d)) {
			if (draw.isSelected()) {
				draw.setSelected(false);
				index = selection.indexOf(draw.getRepresents());
				selection.remove(index);
			} else {
				draw.setSelected(true);
				selection.add(draw.getRepresents());
			}
			cont++;
		}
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
