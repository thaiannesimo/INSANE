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
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.geom.Line2D;
import java.util.Vector;

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.model.geo.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque & Penna, Samuel 
 * @since	April 2004
 */
public class LineDraw extends Draw {

    private IPoint3d p1;
    private IPoint3d p2;
    private Color color;
    private float width;

    public LineDraw(){
        
    }
    
    public LineDraw(IPoint3d p1,IPoint3d p2,IView view, Object represents) {
        this.setView(view);
        this.p1 = p1;
        this.p2 = p2;
        this.setRepresents(represents);
    }

    @Override
    public boolean equals(Object obj) {
        return false;
    }

    public double getLength() {
        double dx = this.p2.getX() - this.p1.getX();
        double dy = this.p2.getY() - this.p1.getY();
        double l = Math.sqrt(Math.pow(dx, 2) + Math.pow(dy, 2));
        return l;
    }

    @Override
    public Vector<Object> getShapes() {
        return null;
    }

    @Override
    public double getAngle() {
        double theta;
        double dx = this.p2.getX() - this.p1.getX();
        double dy = this.p2.getY() - this.p1.getY();
        theta = Math.atan2(dy, dx);
        return theta;
    }

    /**
     * Draws in a given Graphics.
     *
     * @see   java.awt.Graphics
     */
    @Override
    public void draw(Graphics2D g2) {
        Point pv1 = this.transform(this.p1);
        Point pv2 = this.transform(this.p2);
        
        this.setLocation(pv1);
        this.setSize(new Dimension(Math.abs(pv2.x - pv1.x), Math.abs(pv2.y - pv1.y)));
        
        int x1 = pv1.x;
        int y1 = pv1.y;
        int x2 = pv2.x;
        int y2 = pv2.y;

        g2.setStroke(new BasicStroke(this.width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(this.color);
        g2.draw(new Line2D.Double(x1, y1, x2, y2));
        
        if (this.isLabelOn()) {
            double ang = this.getAngle();
            double ang2 = Math.atan2(15, (this.getLength()/2));
            double l = 15/Math.sin(ang2);
            double x = x1 + l*Math.cos(ang+ang2);
            double y = y1 + l*Math.sin(ang+ang2);
            g2.drawString(this.getLabel(), (int)x, (int)y);
        }

        Color currentColor = g2.getColor();
        if (isSelected()) {
        	g2.setStroke(new BasicStroke(this.width+2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(255, 0, 0));
            g2.draw(new Line2D.Double(x1, y1, x2, y2));
        }
        g2.setColor(currentColor);
    } 

    /**
     * Returns the draw bounds in device units.
     *
     * @return the draw bounds
     */
    @Override
    public Rectangle getBounds() {

        Point pv1 = this.transform(this.p1);
        Point pv2 = this.transform(this.p2);
        int x1 = pv1.x;
        int y1 = pv1.y;
        int x2 = pv2.x;
        int y2 = pv2.y;

        Rectangle rect = new Rectangle(x1, y1, x2 - x1, y2 - y1);

        return rect;
    }

    @Override
    public boolean contains(Point p) {

        Point pv1 = this.transform(this.p1);
        Point pv2 = this.transform(this.p2);
        Point pc = new Point(((pv1.x + pv2.x) / 2), ((pv1.y + pv2.y) / 2));
        
		double w = this.getSize().getWidth();
		double h = this.getSize().getHeight();
		if (w == 0) { w = 20; }
		if (h == 0) { h = 20; }
			
		int xCenter = pc.x;
		int yCenter = pc.y;
		double factor = 0.40;
		
		Polygon shape2 = new Polygon();
		shape2.addPoint((int) (xCenter - w * factor), (int) (yCenter - h * factor));
		shape2.addPoint((int) (xCenter + w * factor), (int) (yCenter - h * factor));
		shape2.addPoint((int) (xCenter + w * factor), (int) (yCenter + h * factor));
		shape2.addPoint((int) (xCenter - w * factor), (int) (yCenter + h * factor));
		return ComputationalGeometry.pointInPolygon(p, shape2);
    	
//        int x1 = this.getLocation().x;
//        int y1 = this.getLocation().y;
//        int x2 = this.getSize().width;
//        int y2 = this.getSize().height;
//
//        Line2D.Double line = new Line2D.Double(x1, y1, x2, y2);
//        return line.intersects(p.x - 3, p.y -3, 6, 6);
    }
    
    public Point getP1(){
	return this.getView().getDrawingArea().getViewPoint(p1.getX(), p1.getY());
    }
    
    public Point getP2(){
	return this.getView().getDrawingArea().getViewPoint(p2.getX(), p2.getY());
    }
    
    public int getX1(){
	return getP1().x;
    }
    
    public int getY1(){
	return getP1().y;
    }
    
    public int getX2(){
	return getP2().x;
    }
    
    public int getY2(){
	return getP2().x;
    }
    
    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public float getWidth() {
        return width;
    }

    public void setWidth(float width) {
        this.width = width;
    }

}//End Of This Class
