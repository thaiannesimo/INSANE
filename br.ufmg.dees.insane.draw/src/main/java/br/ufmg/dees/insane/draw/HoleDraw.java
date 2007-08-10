/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2006
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.dees.ufmg.br/insane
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
 *
 */
 
package br.ufmg.dees.insane.draw;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.util.Vector;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since	16/06/2007
 * @version 18/06/2007
 */
public class HoleDraw extends Draw{
	
	private Polygon facePolygon; 
	private int loopNumber;
    
//  ****************************************************************************	
	
	public HoleDraw(Object represents, Polygon facePolygon, int loopNumber) 
	{
		this.facePolygon = facePolygon;
		this.loopNumber = loopNumber;
		this.setRepresents(represents);
	}
	
//  *****************************************************************************
	
    @Override
	public Vector<Object> getShapes() 
    {
        return null;
    }
    
//  *****************************************************************************
	
    /**
     * Draws in a given Graphics.
     *
     * @see   java.awt.Graphics
     */
    @Override
	public void draw(Graphics2D g2)
    {
    	g2.setPaint(Color.green);
    	g2.setStroke(new BasicStroke(0.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    	
		Point pt, ptcen;
		LineDraw lineX;
		
		for (int i=0; i<facePolygon.npoints; i++)
		{
			ptcen = getCenterPolygon(facePolygon);
			pt = new Point(facePolygon.xpoints[i], facePolygon.ypoints[i]);
			lineX = new LineDraw(pt,ptcen);
			lineX.draw(g2);
		}
		if (isSelected()) { selectedDraw(g2); }
    } 
    
//	*****************************************************************************
	
    /** Fills the selected region. */
	public void selectedDraw(Graphics2D g2)
	{
		Polygon shape = this.facePolygon;
		Color trans = new Color(0.0f,1.0f,1.0f,0.5f);
		g2.setPaint(trans);
		g2.fill(shape);
	} 
	
	
//	****************************************************************************
	
	/** Returns the center point of the polygon. */
	private Point getCenterPolygon(Polygon poly)
	{
		int x = 0;
		int y = 0;
		for (int i=0; i<poly.npoints; i++)
		{
			x += poly.xpoints[i];
			y += poly.ypoints[i];
		}
		Point cen = new Point(x/poly.npoints, y/poly.npoints);
		
		return cen;
	}	
	
//	****************************************************************************
	
	/** Verify if the area contains a point. */
	@Override
	public boolean contains(Point p) 
	{
		Polygon shape = this.facePolygon;
		double xCenter = shape.getBounds().getCenterX();
		double yCenter = shape.getBounds().getCenterY();
		
		double w = shape.getBounds().getWidth();
		double h = shape.getBounds().getHeight();
		
		if(w==0) { w=h; }
		if(h==0) { h=w; }
		if(w==0 && h==0) { w=1; h=1; }
		
		Polygon shape2 = new Polygon();
		
		shape2.addPoint((int)(xCenter-w*0.25),(int)(yCenter-h*0.25));
		shape2.addPoint((int)(xCenter+w*0.25),(int)(yCenter-h*0.25));
		shape2.addPoint((int)(xCenter+w*0.25),(int)(yCenter+h*0.25));
		shape2.addPoint((int)(xCenter-w*0.25),(int)(yCenter+h*0.25));
		
		return shape2.contains(p);
	}	
    
//  ****************************************************************************
	
    /** Returns the draw bounds in device units. */
    @Override
	public Rectangle getBounds()
    {
        return this.facePolygon.getBounds();
    }
	
//  ****************************************************************************
	/**
	 * @return the loopNumber
	 */
	public int getLoopNumber() {
		return loopNumber;
	}

//*****************************************************************************
}
