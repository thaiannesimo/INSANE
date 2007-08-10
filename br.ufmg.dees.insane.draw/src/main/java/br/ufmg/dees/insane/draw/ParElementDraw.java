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
package br.ufmg.dees.insane.draw;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.GeneralPath;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.model.disc.element.ParametricElement;
import br.ufmg.dees.insane.model.disc.node.Node;
import br.ufmg.dees.insane.util.IPoint3d;

public class ParElementDraw extends ElementDraw {
	
	double xMedium = 0;
	double yMedium = 0;
	
//*****************************************************************************
	
	public ParElementDraw(DrawingArea da, Object represents) {
		super(da, represents);
		ArrayList<Node> incid = ((ParametricElement)represents).getIncidence();
		IPoint3d p3d = (incid.get(0)).getCoord();
		Point p1 = da.getViewPoint( new Point2D.Double(p3d.x, p3d.y) );
		this.setLocation(p1);
	}
	
//*****************************************************************************
	
    /**
     * Draws in a given Graphics.
     *
     * @see   java.awt.Graphics
     */
	@Override
	public void draw(Graphics2D g2) {
		GeneralPath element = getElement();
		g2.fill(element);
		
		Color currentColor = g2.getColor();
		if (isSelected()) {
			g2.setColor( Color.red );
			g2.fill(element);
			g2.setColor( Color.black );
			this.drawLabel(g2);
		}
		g2.setColor(currentColor);
		
	}
	
//*****************************************************************************
	
	/**
	 * Draws labels in a given Graphics.
	 *
	 * @see   java.awt.Graphics
	 */
	@Override
	public void drawLabel(Graphics2D g2) {
		ParametricElement me = (ParametricElement)getRepresents();
		GeneralPath element = getElement();
		if ( element.contains(mediumX,mediumY) ) {
			g2.drawString( me.getLabel(), mediumX, mediumY );
		}
	}
	
//*****************************************************************************
	
	@Override
	public GeneralPath getElement() {
		ParametricElement me = (ParametricElement)this.getRepresents();
		ArrayList<Node> incid = me.getIncidence();
		int sideDeg = incid.size();
		if ( me.getType(1)=='S' ) {
			if ( me.getType(0)=='T' ) {
				sideDeg = (sideDeg/3);
			} else {
				sideDeg = (sideDeg/4);
			}
		} else {
			if ( me.getType(0)=='T' ) {
				sideDeg = (int)(((Math.sqrt(1+8*sideDeg)-1)/2)-1);
			} else {
				sideDeg = (int)(Math.sqrt(sideDeg)-1);
			}
		}
		switch ( sideDeg ) {
			case 2:
				return getElementQuad();
			case 3:
				return getElementCubic();
		}
		return getElementLinear();
	}
	
//*****************************************************************************
	
	/**
	 * Returns the boundary of the element draw in device units.
	 *
	 * @see   java.awt.geom.GeneralPath
	 *
	 * @return the boundary of the element draw.
	 */
	private final GeneralPath getElementLinear() {
		ParametricElement me = (ParametricElement)this.getRepresents();
		ArrayList<Node> incid = me.getIncidence();
		int boundNos = incid.size();
		if ( me.getType(1)=='L' ) {
			if ( me.getType(0)=='T' ) {
				boundNos = (int)(((Math.sqrt(1+8*boundNos)-1)/2)-1)*3;
			} else {
				boundNos = (int)(Math.sqrt(boundNos)-1)*4;
			}
		}
		int count = 0;
		ArrayList<Object> bound = new ArrayList<Object>();
		ListIterator<Node> nds = incid.listIterator();
		while(nds.hasNext()) {
			Node nd = nds.next();
			if ( count<boundNos ) {
				bound.add(nd);
			}
			count++;
		}
		GeneralPath element = new GeneralPath();
		int nNodes = 0;
		int x = 0;
		int y = 0;
		ListIterator<Object> nds2 = bound.listIterator();
		while(nds.hasNext()) {
			Node nd = (Node)nds2.next();
			IPoint3d p3d = nd.getCoord();
			Point p1 = da.getViewPoint( new Point2D.Double(p3d.x, p3d.y) );
			if (nNodes==0)
				element.moveTo( p1.x, p1.y );
			else
				element.lineTo( p1.x, p1.y );
			x = x + (int)p1.getX();
			y = y + (int)p1.getY();
			nNodes++;
		}
		mediumX = (x/nNodes) - 5;
		mediumY = (y/nNodes) + 5;
		element.closePath();
		return element;
	}
	
//*****************************************************************************
	
	/**
	 * Returns the boundary of the element draw in device units.
	 *
	 * @see   java.awt.geom.GeneralPath
	 *
	 * @return the boundary of the element draw.
	 */
	private final GeneralPath getElementQuad() {
		ParametricElement me = (ParametricElement)this.getRepresents();
		ArrayList<Node> incid = me.getIncidence();
		int boundNos = incid.size();
		if ( me.getType(1)=='L' ) {
			if ( me.getType(0)=='T' ) {
				boundNos = (int)(((Math.sqrt(1+8*boundNos)-1)/2)-1)*3;
			} else {
				boundNos = (int)(Math.sqrt(boundNos)-1)*4;
			}
		}
		int count = 0;
		ArrayList<Object> bound = new ArrayList<Object>();
		Node nd;
		ListIterator<Node> nds = incid.listIterator();
		while(nds.hasNext()) {
			nd = nds.next();
			if ( count<boundNos ) {
				bound.add(nd);
			}
			count++;
		}
		bound.add( bound.get(0) );
		GeneralPath element = new GeneralPath();
		int nNodes = 0;
		int xTot = 0;
		int yTot = 0;
		ListIterator<Object> nds2 = bound.listIterator();
		nd = (Node)nds2.next();
		IPoint3d p3d = nd.getCoord();
		Point p1 = da.getViewPoint( new Point2D.Double(p3d.x, p3d.y) );
		element.moveTo( p1.x, p1.y );
		while(nds.hasNext()) {
			nd = nds.next();
			p3d = nd.getCoord();
			Point p2 = da.getViewPoint( new Point2D.Double(p3d.x, p3d.y) );
			nd = nds.next();
			p3d = nd.getCoord();
			Point p3 = da.getViewPoint( new Point2D.Double(p3d.x, p3d.y) );
			int x = ((4*p2.x-p1.x-p3.x)/2);
			int y = ((4*p2.y-p1.y-p3.y)/2);
			element.quadTo( x, y, p3.x, p3.y );
			xTot = xTot + p2.x + p3.x;
			yTot = yTot + p2.y + p3.y;
			nNodes = nNodes + 2;
			p1 = p3;
		}
		mediumX = (xTot/nNodes) - 5;
		mediumY = (yTot/nNodes) + 5;
		element.closePath();
		return element;
	}
	
//*****************************************************************************
	
	/**
	 * Returns the boundary of the element draw in device units.
	 *
	 * @see   java.awt.geom.GeneralPath
	 *
	 * @return the boundary of the element draw.
	 */
	private final GeneralPath getElementCubic() {
		ParametricElement me = (ParametricElement)this.getRepresents();
		ArrayList<Node> incid = me.getIncidence();
		int boundNos = incid.size();
		if ( me.getType(1)=='L' ) {
			if ( me.getType(0)=='T' ) {
				boundNos = (int)(((Math.sqrt(1+8*boundNos)-1)/2)-1)*3;
			} else {
				boundNos = (int)(Math.sqrt(boundNos)-1)*4;
			}
		}
		int count = 0;
		ArrayList<Object> bound = new ArrayList<Object>();
		Node nd;
		ListIterator<Node> nds = incid.listIterator();
		while(nds.hasNext()) {
			nd = nds.next();
			if ( count<boundNos ) {
				bound.add(nd);
			}
			count++;
		}
		bound.add( bound.get(0) );
		GeneralPath element = new GeneralPath();
		int nNodes = 0;
		int xTot = 0;
		int yTot = 0;
		ListIterator<Object> nds2 = bound.listIterator();
		nd = (Node)nds2.next();
		IPoint3d p3d = nd.getCoord();
		Point p1 = da.getViewPoint( new Point2D.Double(p3d.x, p3d.y) );
		element.moveTo( p1.x, p1.y );
		while(nds.hasNext()) {
			nd = nds.next();
			p3d = nd.getCoord();
			Point p2 = da.getViewPoint( new Point2D.Double(p3d.x, p3d.y) );
			nd = nds.next();
			p3d = nd.getCoord();
			Point p3 = da.getViewPoint( new Point2D.Double(p3d.x, p3d.y) );
			nd = nds.next();
			p3d = nd.getCoord();
			Point p4 = da.getViewPoint( new Point2D.Double(p3d.x, p3d.y) );
			int x1 = (  (-5*p1.x+18*p2.x-9*p3.x+2*p4.x)/6  );
			int y1 = (  (-5*p1.y+18*p2.y-9*p3.y+2*p4.y)/6  );
			int x2 = (  (+2*p1.x-9*p2.x+18*p3.x-5*p4.x)/6  );
			int y2 = (  (+2*p1.y-9*p2.y+18*p3.y-5*p4.y)/6  );
			element.curveTo( x1, y1, x2, y2, p4.x, p4.y );
			xTot = xTot + p2.x + p3.x + p4.x;
			yTot = yTot + p2.y + p3.y + p4.y;
			nNodes = nNodes + 3;
			p1 = p4;
		}
		mediumX = (xTot/nNodes) - 5;
		mediumY = (yTot/nNodes) + 5;
		element.closePath();
		return element;
	}
	
//*****************************************************************************
	
	public double getXMedium() {
		ParametricElement me = (ParametricElement)this.getRepresents();
		ArrayList<Node> incid = me.getIncidence();
		xMedium = 0;
		ListIterator<Node> nds = incid.listIterator();
		while(nds.hasNext()) {
			Node nd = nds.next();
			IPoint3d p3d = nd.getCoord();
			xMedium = xMedium + p3d.x;
		}
		xMedium = xMedium/incid.size();
		return xMedium;
	}
	
//*****************************************************************************
	
	public double getYMedium() {
		ParametricElement me = (ParametricElement)this.getRepresents();
		ArrayList<Node> incid = me.getIncidence();
		yMedium = 0;
		ListIterator<Node> nds = incid.listIterator();
		while(nds.hasNext()) {
			Node nd = nds.next();
			IPoint3d p3d = nd.getCoord();
			yMedium = yMedium + p3d.y;
		}
		yMedium = yMedium/incid.size();
		return yMedium;
	}
	
//*****************************************************************************
}
