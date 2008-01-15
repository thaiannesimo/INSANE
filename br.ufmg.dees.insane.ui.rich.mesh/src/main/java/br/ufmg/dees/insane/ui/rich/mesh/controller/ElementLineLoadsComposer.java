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

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.ElementLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.ElementLoadDraw;
import br.ufmg.dees.insane.draw.StringLoadDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshElementLoad;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshPointLoad;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IValue;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/**
 * The line loads composer for the Mesh model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 09/01/2008
 * @version 09/01/2008
 */
public class ElementLineLoadsComposer implements Composable {

	private IView					view;
	private MeshPrepModel			meshPrepModel;
	private ArrayList<Draw>			lineLoadsDrawList;
	private ElementLoadVisualizable	lineLoadVisualizable;
	private int nPoints;
	public static final String		LINELOADS_COMPOSER	= "LINELOADS_COMPOSER";

// ****************************************************************************

	/** The default constructor. */
	public ElementLineLoadsComposer() {
	}

// ****************************************************************************

	/** 
	 * This constructor receives the view and the meshModel.
	 * @param view The IView.
	 * @param mdl The MeshPrepModel.
	 */
	public ElementLineLoadsComposer(IView view, MeshPrepModel mdl) {
		this.view = view;
		this.meshPrepModel = mdl;
		this.lineLoadVisualizable = view.getViewState().getElementLoadVisualizable();
		this.nPoints = 8;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void compose() {
		lineLoadsDrawList = new ArrayList<Draw>();
		
		PlanarSubdivision plnSub = meshPrepModel.getDataStructure().getPlanarSubdivision();

		// Composing the loads applied on boundaries of plane elements.
		ListIterator<Edge> itr1 = plnSub.getEdgeList().listIterator();
		while (itr1.hasNext()) {
			Edge elem = itr1.next();
			this.makeLineLoadsDraw(elem.getId());
		} 
		
		// Composing the loads applied on elements.
		ListIterator<Face> itr2 = plnSub.getFaceList().listIterator();
		while (itr2.hasNext()) {
			Face elem = itr2.next();
			this.makeLineLoadsDraw(elem.getId());
		}
	}

// ****************************************************************************
	
	/**
	 * Makes the line loads draw list.
	 * @param idElem The id of the element.
	 */
	private void makeLineLoadsDraw(String idElem) {
		ArrayList<MeshLoading> loadingList = meshPrepModel.getLoadingList();
		
		int nLoads = loadingList.size();
		for (int i = 0; i < nLoads; i++) {
			MeshLoading currentLoading = loadingList.get(i);
			
			if (currentLoading.getIsVisible()) {
				ArrayList<MeshElementLoad> elemLineLoadList = currentLoading.getElmLineLoads().get(idElem);
				if (elemLineLoadList != null) {
					int nLineLoads = elemLineLoadList.size();
					for (int j = 0; j < nLineLoads; j++) {
						MeshElementLoad elemLoad = elemLineLoadList.get(j);

						ArrayList<MeshPointLoad> pointLoadList = elemLoad.getPointLoadsList();
						MeshPointLoad mpl1 = pointLoadList.get(0);
						MeshPointLoad mpl2 = pointLoadList.get(1);
						ArrayList<IValue> valueList = getPointLoadValues(mpl1, mpl2);
						
						if (!valueList.isEmpty()) {
							for (int m = 0; m < valueList.size(); m++) {
								IValue value = valueList.get(m);
								ElementLoadDraw draw = new ElementLoadDraw(value, this.view);
								draw.setLoadColor(currentLoading.getColor());
								lineLoadsDrawList.add(draw);
							}
						}
					} 
				} 
			}
		} 
	}
	
// ****************************************************************************
	
	/**
	 * Returns a list of load values by each MeshPointLoad.
	 * @param mpl1 The first MeshPointLoad
	 * @param mpl2 The second MeshPointLoad
	 * @return valueList
	 * 
	 */
	private ArrayList<IValue> getPointLoadValues(MeshPointLoad mpl1, MeshPointLoad mpl2) {

		double f1 = 0.0;
		double f2 = 0.0;
		IValue value = null;
		ArrayList<IValue> valueList = new ArrayList<IValue>();
		
		DoublePointValues loadsP1 = mpl1.getLoads();
		DoublePointValues loadsP2 = mpl2.getLoads();
		
		IPoint3d p1 = mpl1.getCoord();
		IPoint3d p2 = mpl2.getCoord();
		
		if ((loadsP1 != null) && (loadsP2 != null)) {
			
			// fn[i] = 0=Fx | 1=Fy | 2=Fz | 3=Mx | 4=My | 5=Mz
			String[] key = { "Dx", "Dy", "Dz", "Mx", "My", "Mz" };
	    	
			for (int i = 0; i < 6; i++) {
				f1 = loadsP1.getDoublePointValue(i);
				f2 = loadsP2.getDoublePointValue(i);
				value = new IValue();
				value.setLabel(key[i]);
				value.setPoints(this.getAuxLoadPoints(p1, p2));
				value.setValues(this.getAuxLoad(f1, f2));
				valueList.add(value);
	    	}
		}
		
		return valueList;
	}
	
//  ****************************************************************************

    /**
     * Returns an ArrayList of points that represents a line load. 
     * @param p1 The start point load
     * @param p2 The end point load
     * @return auxLoadPoints
     */
    private ArrayList<IPoint3d> getAuxLoadPoints(IPoint3d p1, IPoint3d p2) {
    	
    	ArrayList<IPoint3d> auxLoadPoints = new ArrayList<IPoint3d>();
    	
    	double deltaX = p2.getX() - p1.getX();
    	double deltaY = p2.getY() - p1.getY();
    	double deltaZ = p2.getZ() - p1.getZ();

    	double px = deltaX / this.nPoints;
    	double py = deltaY / this.nPoints;
    	double pz = deltaZ / this.nPoints;

    	for (int i = 0; i < this.nPoints + 1; i++) {
    		double incrX = (px * i);
    		double incrY = (py * i);
    		double incrZ = (pz * i);
    		IPoint3d p3d = new IPoint3d(p1.getX() + incrX, p1.getY() + incrY, p1.getZ() + incrZ);
    		auxLoadPoints.add(p3d);
    	}
    	
    	return auxLoadPoints;
    }
    
//  ****************************************************************************

    /**
     * Returns an ArrayList of values that represents a line load. 
     * @param f1 The start load
     * @param f2 The end load
     * @return auxLoads
     */
    private ArrayList<Double> getAuxLoad(double f1, double f2) {
    	
    	ArrayList<Double> auxLoads = new ArrayList<Double>();
    	
    	if (Math.abs(f2 - f1) == 0.0) {
        	for (int i = 0; i < this.nPoints + 1; i++) {
        		auxLoads.add(f1);
        	}
    	} else {
        	double deltaF = Math.abs(f2 - f1) / this.nPoints;

        	for (int i = 0; i < this.nPoints + 1; i++) {
        		
        		if (Math.abs(f2) > Math.abs(f1)) {
            		auxLoads.add(f1 - (i * deltaF));
        		} else {
            		auxLoads.add(f1 + (i * deltaF));
        		}
        	}
    	}

    	return auxLoads;
    }	    

// ****************************************************************************

	/** {@inheritDoc} */
	public void draw(Graphics2D g) {
		ListIterator<Draw> itr = lineLoadsDrawList.listIterator();
		while (itr.hasNext()) {
			ElementLoadDraw draw = (ElementLoadDraw) itr.next();
			draw.draw(g);
			
			// Drawing the label
			IValue value = draw.getValue();
			String key = value.getLabel();
			double fx = value.getValues().get(0);
			double fy = value.getValues().get(1);
			Point p0 = InquiryView.getPointTransformed(this.view, value.getPoints().get(0));
			Point p1 = InquiryView.getPointTransformed(this.view, value.getPoints().get(value.getPoints().size() - 1));
			Point pc = new Point((p0.x + p1.x) / 2, (p0.y + p1.y) / 2);

			if ((key.equals("Dx")) && (fx != 0 && fy != 0)) {
				double angle = Math.PI / 2;
				String loadTxt = "Fx= " + value.getValues().get(0) + " / " + value.getValues().get(1);
				this.drawLabel(g, loadTxt, angle, draw.getLoadColor(), pc);
			}
			
			if ((key.equals("Dy")) && (fx != 0 && fy != 0)) {
				double angle = 0;
				String loadTxt = "Fy= " + value.getValues().get(0) + " / " + value.getValues().get(1);
				this.drawLabel(g, loadTxt, angle, draw.getLoadColor(), pc);
			}
		}
	}
	
// ****************************************************************************
	
	
	/**
	 * Draws the load value.
	 * @param g The Graphics2D
	 * @param loadTxt The load text
	 * @param angle The angle
	 * @param loadColor The Color
	 * @param pc The center point
	 */
	private void drawLabel(Graphics2D g, String loadTxt, double angle, 
			               Color loadColor, Point pc) {
		
		StringLoadDraw strLoad = new StringLoadDraw();
		strLoad.setString(loadTxt);
		strLoad.setCentre(pc);
		
		FontMetrics metrics = g.getFontMetrics();
		int txtWidth = metrics.stringWidth(loadTxt);
		if (angle == 0) {
			strLoad.setLocation(new Point(pc.x - txtWidth / 2, pc.y - 50));
		} else {
			strLoad.setLocation(new Point(pc.x - txtWidth / 2, pc.y + 60));
		}

		strLoad.setLabelOn(lineLoadVisualizable.isLabelOn());
		strLoad.setFontSize(lineLoadVisualizable.getLabelSize());
		strLoad.setStrColor(loadColor);
		strLoad.setAngle(angle);
		strLoad.draw(g);
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void select(Point p) {
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void selectAll() {
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void unSelectAll() {
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public String getLabel() {
		return ElementLineLoadsComposer.LINELOADS_COMPOSER;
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
	 * @return the restraintsDrawList
	 */
	public ArrayList<Draw> getLineLoadsDrawList() {
		return lineLoadsDrawList;
	}

	/** {@inheritDoc} */
	public Visualizable getVisualizable() {
		return lineLoadVisualizable;
	}

	/** {@inheritDoc} */
	public void setVisualizable(Visualizable visualizable) {
		this.lineLoadVisualizable = (ElementLoadVisualizable) visualizable;

	}

// ****************************************************************************
}
