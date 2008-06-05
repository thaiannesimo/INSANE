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
package br.ufmg.dees.insane.ui.rich.geo.controller;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.geom.GeneralPath;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.AreaGPDraw;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.HoleGPDraw;
import br.ufmg.dees.insane.draw.StringDraw;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.prep.PrepModel;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.ui.rich.prep.view.command.auxiliar.FaceTools;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The edges composer for the geometric model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 03/10/2007
 * @version 20/12/2007
 */

// ****************************************************************************
public class FacesComposer implements Composable {

	private IView				view;
	private PrepModel			prepModel;
	private ArrayList<Draw>		facesDrawList;
	private ArrayList<Draw>		holesDrawList;
	private EdgeVisualizable	edgeViewState;
	private FaceVisualizable	faceViewState;
	public static final String	FACES_COMPOSER	= "FACES_COMPOSER";

// ****************************************************************************

	/** The default constructor. */
	public FacesComposer() {
	}

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param view The view
	 * @param mdl The prepModel
	 */
	public FacesComposer(IView view, PrepModel mdl) {
		this.view = view;
		this.prepModel = mdl;
		this.facesDrawList = new ArrayList<Draw>();
		this.holesDrawList = new ArrayList<Draw>();
		this.edgeViewState = ((PrepViewState) view.getViewState()).getEdgeVisualizable();
		this.faceViewState = ((PrepViewState) view.getViewState()).getFaceVisualizable();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void compose() {
		PlanarSubdivision plnSub = prepModel.getDataStructure().getPlanarSubdivision();

		facesDrawList = new ArrayList<Draw>();
		holesDrawList = new ArrayList<Draw>();

		Face face;
		ListIterator<Face> itr = plnSub.getFaceList().listIterator();
		while (itr.hasNext()) {
			face = itr.next();

			if (!this.faceViewState.getInvisibleList().contains(face)) {
				ArrayList<GeneralPath> facePaths = new ArrayList<GeneralPath>();
				facePaths = FaceTools.getFacePaths(view, face);

				ArrayList<Polygon> facePolygons = new ArrayList<Polygon>();
				facePolygons = FaceTools.getFacePolygons(view, face, prepModel);

				AreaGPDraw areaDraw = new AreaGPDraw(facePolygons, facePaths, face);
				if (view.getController().getSelection().contains(face)) {
					areaDraw.setSelected(true);
				}
				facesDrawList.add(areaDraw);

				for (int i = 1; i < facePaths.size(); i++) {
					HoleGPDraw hole = new HoleGPDraw(face, facePaths.get(i), i);
					holesDrawList.add(hole);
				}
			}
		}
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void draw(Graphics2D g) {
		g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		Face face;

		ListIterator<Draw> fcs = facesDrawList.listIterator();
		while (fcs.hasNext()) {
			AreaGPDraw areaDraw = (AreaGPDraw) fcs.next();
			face = (Face) areaDraw.getRepresents();

			areaDraw.setFaceColor(edgeViewState.getColor());
			areaDraw.setFillColor(faceViewState.getColor());
			areaDraw.setLineWidth(0.0f);

			if (faceViewState.getFillType() == "NONE") {
				areaDraw.setFillType((byte) 1);
				areaDraw.setLineWidth(edgeViewState.getWidth());
				areaDraw.setFaceColor(faceViewState.getLabelColor());
			}
			if (faceViewState.getFillType() == "TRANSPARENT") {
				areaDraw.setFillType((byte) 2);
				areaDraw.setIntensity(faceViewState.getIntensity());
			}
			if (faceViewState.getFillType() == "OPAQUE") {
				areaDraw.setFillType((byte) 3);
			}

			areaDraw.setSelectColor(this.view.getViewState().getGeneralVisualizable().getSelectColor());
			areaDraw.draw(g);
			
			if (view.getController().getSelection().contains(face)) {
				areaDraw.setSelected(true);
			}

			if (this.faceViewState.isLabelOn()) {
				g.setColor(this.faceViewState.getLabelColor());
				StringDraw label = new StringDraw();
				label.setString(face.getId());
				label.setFontSize(faceViewState.getLabelSize());
				Point pc = FaceTools.getCenterFace(view, face, prepModel);
				label.setCentre(pc);
				label.setLocation(new Point(pc.x, pc.y));
				Draw drawLbl = label;
				drawLbl.draw(g);
			}
		}

		// ----------------------------------------------------------------------
		// Drawing the holes
		g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

		ListIterator<Draw> hls = holesDrawList.listIterator();
		while (hls.hasNext()) {
			HoleGPDraw drawHole = (HoleGPDraw) hls.next();
			drawHole.draw(g);
		}
	}

// ****************************************************************************


	/** {@inheritDoc} */
	public void select(Point p) {
		ArrayList<Object> selections = this.view.getController().getSelection();
		Draw draw;
		int index;

		if (faceViewState.isSelectable()) {
			ListIterator<Draw> fcs = facesDrawList.listIterator();
			while (fcs.hasNext()) {
				draw = fcs.next();
				if (draw.contains(p)) {
					if (draw.isSelected()) {
						draw.setSelected(false);
						index = selections.indexOf(draw.getRepresents());
						selections.remove(index);
						return;
					} else {
						draw.setSelected(true);
						selections.add(draw.getRepresents());
						return;
					}
				}
			}
		} // selection faces

		HoleGPDraw drawHole;
		ListIterator<Draw> hls = holesDrawList.listIterator();
		while (hls.hasNext()) {
			drawHole = (HoleGPDraw) hls.next();
			if (drawHole.contains(p)) {
				if (drawHole.isSelected()) {
					drawHole.setSelected(false);
					index = selections.indexOf(drawHole);
					selections.remove(index);
					return;
				} else {
					drawHole.setSelected(true);
					selections.add(drawHole);
					return;
				}
			}
		}
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void selectAll() {
		ArrayList<Object> selections = this.view.getController().getSelection();

		ListIterator<Draw> itr = facesDrawList.listIterator();
		while (itr.hasNext()) {
			Draw draw = itr.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void deSelectAll() {
		ArrayList<Object> selections = this.view.getController().getSelection();
		Draw draw;

		ListIterator<Draw> fcs = facesDrawList.listIterator();
		while (fcs.hasNext()) {
			draw = fcs.next();
			draw.setSelected(false);
		}

		ListIterator<Draw> hls = holesDrawList.listIterator();
		while (hls.hasNext()) {
			draw = hls.next();
			draw.setSelected(false);
		}

		selections.clear();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public String getLabel() {
		return FacesComposer.FACES_COMPOSER;
	}

// ****************************************************************************

	/**
	 * Verifies if contains a 2d point.
	 * @param p2d The Point2D.
	 * @return false
	 */
	public boolean contains(Point2D p2d) {
		return false;
	}

// ****************************************************************************

	/**
	 * Verifies if contains a 3d point.
	 * @param p3d The IPoint3d.
	 * @return false
	 */
	public boolean contains(IPoint3d p3d) {

		return false;
	}

// ****************************************************************************

	/**
	 * @return the facesDrawList
	 */
	public ArrayList<Draw> getFacesDrawList() {
		return facesDrawList;
	}

	/**
	 * @return the holesDrawList
	 */
	public ArrayList<Draw> getHolesDrawList() {
		return holesDrawList;
	}

	/**
	 * {@inheritDoc}
	 */
	public Visualizable getVisualizable() {
		// TODO Auto-generated method stub
		return faceViewState;
	}

	/**
	 * {@inheritDoc}
	 */
	public void setVisualizable(Visualizable visualizable) {
		this.faceViewState = (FaceVisualizable) visualizable;

	}

// ****************************************************************************
}
