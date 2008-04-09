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
package br.ufmg.dees.insane.ui.rich.mesh.controller;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.BoundaryVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.BoundaryGPDraw;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.StringDraw;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.mapping.Boundary;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The boundary composer for the Mesh model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 03/11/2007
 * @version 03/11/2007
 */

//  ****************************************************************************

public class BoundaryComposer implements Composable {
	
	private IView view;
	private MeshPrepModel meshPrepModel;
	private ArrayList<Draw> boundaryDrawList;
	private BoundaryVisualizable bondaryVisualizable;
	public static final String BOUNDARY_COMPOSER = "BOUNDARY_COMPOSER";
	
//	****************************************************************************	
	
    /** The default constructor. */
	public BoundaryComposer() {
	}
	
//	****************************************************************************
	
	/** This constructor receives the view and the meshModel.
	 * @param view the current view.
	 * @param mdl the MeshPrepModel.
	 */
	public BoundaryComposer(IView view, MeshPrepModel mdl) {
		this.view = view;
		this.meshPrepModel = mdl;
		this.bondaryVisualizable = ((PrepViewState) view.getViewState()).getBoundaryVisualizable();
	}
	
//	****************************************************************************
	
	/** {@inheritDoc} */
	public void compose() {
		boundaryDrawList = new ArrayList<Draw>(); 
		
        ArrayList<Boundary> boundaryList = meshPrepModel.getBoundaryList();

        ListIterator<Boundary> itr = boundaryList.listIterator();
		while (itr.hasNext()) {
			Boundary boundary = itr.next();
			BoundaryGPDraw draw = new BoundaryGPDraw(boundary.getPoints(), view, boundary);
			if (view.getController().getSelection().contains(boundary)) {
				draw.setSelected(true);
			}
			boundaryDrawList.add(draw);
		}
	}
	
//	****************************************************************************

	/** {@inheritDoc} */
	public void draw(Graphics2D g) {

        int cont = 1;
		ListIterator<Draw> itr = boundaryDrawList.listIterator();
		while (itr.hasNext()) {
			BoundaryGPDraw bDraw = (BoundaryGPDraw) itr.next();
			bDraw.setColor(bondaryVisualizable.getColor());
			bDraw.setLineWidth(bondaryVisualizable.getWidth());
			bDraw.setSelectColor(this.view.getViewState().getGeneralVisualizable().getSelectColor());
			bDraw.draw(g);
			if (view.getController().getSelection().contains(bDraw.getRepresents())) {
				bDraw.setSelected(true);
			}
			
			g.setColor(this.bondaryVisualizable.getLabelColor());
			StringDraw label = new StringDraw();
			label.setString("B" + cont);
			label.setFontSize(bondaryVisualizable.getLabelSize());
			ArrayList<IPoint3d> points = ((Boundary) bDraw.getRepresents()).getPoints();
            Point pb1 = InquiryView.getPointTransformed(this.view, points.get(0));
            label.setCentre(pb1);
            label.setLocation(new Point(pb1.x - 15, pb1.y + 20));
			Draw drawLbl = label;
			drawLbl.draw(g);
			
			cont++;
		}
	}

//	****************************************************************************
	
	/** {@inheritDoc} */
	public void select(Point p) {
        ArrayList<Object> selections = this.view.getController().getSelection();
        Draw draw;
        int index;
        
        if (bondaryVisualizable.isSelectable()) {
            ListIterator<Draw> itr = boundaryDrawList.listIterator();
            while (itr.hasNext()) {
            	draw = itr.next();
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
        }
	}

//	****************************************************************************
		
	/** {@inheritDoc} */
	public void selectAll() {
        ArrayList<Object> selections = this.view.getController().getSelection();
        Draw draw;

        ListIterator<Draw> itr = boundaryDrawList.listIterator();
        while (itr.hasNext()) {
        	draw = itr.next();
            draw.setSelected(true);
            selections.add(draw.getRepresents());
        }
	}
	
//	****************************************************************************	

	/** {@inheritDoc} */
	public void deSelectAll() {
		ArrayList<Object> selections = this.view.getController().getSelection();
	    Draw draw;

        ListIterator<Draw> itr = boundaryDrawList.listIterator();
        while (itr.hasNext()) {
            draw = itr.next();
            draw.setSelected(false);
        }
        
        selections.clear();
	}	

//	****************************************************************************
		
	/** {@inheritDoc} */
	public String getLabel() {
		return BoundaryComposer.BOUNDARY_COMPOSER;
	}
	
//	****************************************************************************
	
	/** {@inheritDoc} */
	public boolean contains(Point2D p2d) {
		return false;
	}	
	
//	****************************************************************************	

	/** {@inheritDoc} */
	public boolean contains(IPoint3d p3d) {
		return false;
	}

//	****************************************************************************	
	
	/**
	 * @return the boundaryDrawList
	 */
	public ArrayList<Draw> getBoundaryDrawList() {
		return boundaryDrawList;
	}

	/** {@inheritDoc} */
	public Visualizable getVisualizable() {
		return bondaryVisualizable;
	}

	/** {@inheritDoc} */
	public void setVisualizable(Visualizable visualizable) {
		this.bondaryVisualizable = (BoundaryVisualizable) visualizable;
	}
	
//  ****************************************************************************
}
