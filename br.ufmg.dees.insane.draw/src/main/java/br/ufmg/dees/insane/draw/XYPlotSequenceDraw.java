/*
 * > /*
>  * INSANE - Interactive Structural Analysis Environment
>  *
>  * Copyright (C) 2003-2004
>  * Universidade Federal de Minas Gerais
>  * Escola de Engenharia
>  * Departamento de Engenharia de Estruturas
>  *
>  * Author's email :     insane@dees.ufmg.br
>  * Author's Website :   http://www.dees.ufmg.br/insane
>  *
>  * This program is free software; you can redistribute it and/or
>  * modify it under the terms of the GNU General Public License
>  * as published by the Free Software Foundation; either version 2
>  * of the License, or any later version.
>  *
>  * This program is distributed in the hope that it will be useful,
>  * but WITHOUT ANY WARRANTY; without even the implied warranty of
>  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
>  * GNU General Public License for more details.
>  *
>  * You should have received a copy of the GNU General Public License
>  * along with this program; if not, write to the Free Software
>  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
> 1307, USA.
 *
 */

package br.ufmg.dees.insane.draw;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.GeneralPath;
import java.util.ArrayList;
import java.util.Vector;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since	July 2004
 */
public class XYPlotSequenceDraw extends Draw {
	
	private double factor;
	private ArrayList<Point> points = new ArrayList<Point>();
	
	
//*****************************************************************************
	
    public XYPlotSequenceDraw(ArrayList<Point> points) {
		this.points = points;
    }
	
    public XYPlotSequenceDraw(ArrayList<Point> points, Object represents) {
    	this.points = points;
		this.setRepresents(represents);
    }
    
//*****************************************************************************
	
    public XYPlotSequenceDraw() {
    }
	
//*****************************************************************************
	
	public void setFactor(double a) {
		this.factor = a;
	}
	
//*****************************************************************************
	
	public double getFactor() {
		return factor;
	}
	
//*****************************************************************************
	
    @Override
	public boolean equals(Object obj) {
        return false;
    }
	
//*****************************************************************************
	
    @Override
	public Vector<Object> getShapes() {
        return null;
    }
	
//*****************************************************************************
	
    /**
     * Draws in a given Graphics.
     *
     * @see   java.awt.Graphics
     */
    @Override
	public void draw(Graphics2D g2) {
		float x1 = this.points.get(0).x;
        float y1 = this.points.get(0).y;
		double scale = 1.0;
		
		int n = this.points.size();
		
		GeneralPath gp = new GeneralPath();
		gp.moveTo(x1,y1);
		
		for (int i=0; i<n; i++) {
			
			float x = (float)(this.points.get(i).x * scale);
			float y = (float)(this.points.get(i).y * scale);
			gp.lineTo(x, y);
			
		}
		g2.draw(gp);
		
		Color currentColor = g2.getColor();
        if (isSelected()) {
            g2.setColor(new Color(255, 0, 0));
            g2.draw(gp);
        }
        g2.setColor(currentColor);
    } 
    
//*****************************************************************************
	
    /**
     * Returns the draw bounds in device units.
     *
     * @return the draw bounds
     */
    @Override
	public Rectangle getBounds() {
        
        int x1 = this.getLocation().x;
        int y1 = this.getLocation().y;
        int x2 = this.getSize().width;
        int y2 = this.getSize().height;
        
        Rectangle rect = new Rectangle(x1, y1, x2 - x1, y2 - y1);
        
        return rect;
    }
    
    @Override
	public Shape getRotatedBounds() {
        AffineTransform rot = new AffineTransform();
        rot.rotate(this.getAngle()*(-1), this.getLocation().x, this.getLocation().y);
        return rot.createTransformedShape(getSelection());
    }
    
    /**
     * Returns true if the point is inside draw bounds
     *
     * @return true if bounds contains a point
     */
    @Override
	public boolean contains(Point p){
        if (getSelection().contains(p)){
            return true;
        }else{
            return false;
        }
    }
    
    /**
     * Returns the draw bounds in device units.
     *
     * @return the draw bounds
     */
    public GeneralPath getSelection(){
    	float x1 = this.points.get(0).x;
        float y1 = this.points.get(0).y;
		
        //double scale = 1.0;
		
		int n = this.points.size();
		
		GeneralPath gp = new GeneralPath();
		gp.moveTo(x1,y1);
		
		for (int i=0; i<n; i++) {
			
			float x = (this.points.get(i).x);
			float y = (this.points.get(i).y);
			gp.lineTo(x, y);
			
		}
		return gp;
    }
    
//*****************************************************************************
}
