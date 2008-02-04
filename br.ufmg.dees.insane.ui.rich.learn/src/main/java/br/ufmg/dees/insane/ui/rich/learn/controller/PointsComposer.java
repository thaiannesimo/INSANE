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

package br.ufmg.dees.insane.ui.rich.learn.controller;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.MarkDraw;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.learn.view.LearnViewState;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * PointsComposer is a class responsible to compose the points.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class PointsComposer implements Composable {

	private Assembler assembler;
	private IView view;
	private ArrayList<Draw> points  = new ArrayList<Draw>();
	public static final String POINTS_COMPOSER = "POINTS_COMPOSER";
	private VertexVisualizable vertexVisualizable;

	/**
	 * The Constructor method for this class.
	 */
	public PointsComposer() {
	}

	/**
	 * The Constructor method for this class.
	 * @param view The view
	 * @param assembler The assembler
	 */
	public PointsComposer(IView view, Assembler assembler) {
		this.view = view;
		this.assembler = assembler;
		this.vertexVisualizable = ((LearnViewState) view.getViewState()).getPointVisualizable();
	}

	/** {@inheritDoc} */
	@Override
	public void compose() {
		points = new ArrayList<Draw>();
		ListIterator<Vertex> it = ((LearnController) view.getController()).getPoints().listIterator();
		while (it.hasNext()) {
			Vertex point = it.next();
			
			MarkDraw draw = new MarkDraw();
			if (view.getController().getSelection().contains(point)) {
				draw.setSelected(true);
			}
			draw.setLocation(transform(point.getCoords()));
		    draw.setLabel(point.getId());
		    draw.setRepresents(point);

			points.add(draw);	
		}
	}

	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g) {
		ListIterator<Draw> pts = points.listIterator();
		while (pts.hasNext()) {
			MarkDraw pd = (MarkDraw) pts.next();
			
			pd.setSize(new Dimension(vertexVisualizable.getMarkSize(), vertexVisualizable.getMarkSize()));
			pd.setMarkColor(vertexVisualizable.getColor());
			pd.setType(vertexVisualizable.getMarkType());
			pd.setLabelOn(vertexVisualizable.isLabelOn());
			pd.setLabelPlace(vertexVisualizable.getLabelPlace());
			pd.setLabelSize(vertexVisualizable.getLabelSize());
		    pd.setLabelStyle(vertexVisualizable.getLabelStyle());
		    pd.setLabelFont(vertexVisualizable.getLabelFontType());
		    pd.setLabelColor(vertexVisualizable.getLabelColor());
		    
			pd.draw(g);
		}

	}
	
	/**
	 * The method that transform a point.
	 * @param p3d The first point
	 * @return this.view.getDrawingArea().getViewPoint(new Point2D.Double(x, y)) The resulting point
	 */
	private Point transform(IPoint3d p3d) {
		IMatrix m = view.getViewState().getGeoTransform().getMatrix();
		IMatrix pt = new IMatrix(1, 4);
		pt.setElement(0, 0, p3d.getX());
		pt.setElement(0, 1, p3d.getY());
		pt.setElement(0, 2, p3d.getZ());
		pt.setElement(0, 3, 1);
		pt.mul(m);
		double x = pt.getElement(0, 0);
		double y = pt.getElement(0, 1);
		//double z = pt.getElement(0,2);
		
		return this.view.getDrawingArea().getViewPoint(new Point2D.Double(x, y));
	}

	/** {@inheritDoc} */
	@Override
	public void select(Point p) {
		if (vertexVisualizable.isSelectable()) {
			ListIterator<Draw> nodesDrawIt = points.listIterator();
			while (nodesDrawIt.hasNext()) {
				Draw draw = nodesDrawIt.next();
				if (draw.contains(p)) {
					if (view.getController().getSelection().contains(draw.getRepresents())) {
						view.getController().getSelection().remove(draw.getRepresents());
						draw.setSelected(false);
					} else {
						view.getController().getSelection().add(draw.getRepresents());
						draw.setSelected(true);
					}
				}
			}
		}
	}

	/** {@inheritDoc} */
	@Override
	public void selectAll() {
		ListIterator<Draw> pts = points.listIterator();
		while (pts.hasNext()) {
			Draw draw = pts.next();
			draw.setSelected(true);
			view.getController().getSelection().add(draw.getRepresents());
		}
	}

	/**
	 * Verifies if any draw contains a given point.
	 * @param p2d The given point
	 * @return true if contains and false if else
	 */
	public boolean contains(Point2D p2d) {
		Point p = view.getDrawingArea().getViewPoint(p2d);

		ListIterator<Draw> pts = points.listIterator();
		while (pts.hasNext()) {
			Draw draw = pts.next();
			if (draw.contains(p)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Return the assembler.
	 * @return assembler The assembler
	 */
	public Assembler getAssembler() {
		return assembler;
	}

	/**
	 * Set the assembler.
	 * @param assembler The assembler
	 */
	public void setAssembler(Assembler assembler) {
		this.assembler = assembler;
	}

	/**
	 * Return the view.
	 * @return view The view
	 */
	public IView getView() {
		return view;
	}

	/**
	 * Set the view.
	 * @param view The view
	 */
	public void setView(IView view) {
		this.view = view;
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return PointsComposer.POINTS_COMPOSER;
	}

	/** {@inheritDoc} */
	@Override
	public boolean contains(IPoint3d arg0) {
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public void unSelectAll() {
		ListIterator<Draw> pts = points.listIterator();
		while (pts.hasNext()) {
			Draw draw = pts.next();
			draw.setSelected(false);
			view.getController().getSelection().remove(draw.getRepresents());
		}
	}

	/** {@inheritDoc} */
	@Override
	public Visualizable getVisualizable() {
		return vertexVisualizable;
	}

	/** {@inheritDoc} */
	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.vertexVisualizable = (VertexVisualizable) visualizable;
		
	}
}
