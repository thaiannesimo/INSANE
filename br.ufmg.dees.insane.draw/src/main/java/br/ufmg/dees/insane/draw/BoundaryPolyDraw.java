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
package br.ufmg.dees.insane.draw;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Stroke;
import java.util.ArrayList;
import java.util.Vector;

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.model.geo.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * This class is used to draw a boundary of a region.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since	03/12/2007
 * @version 03/12/2007
 */
public class BoundaryPolyDraw extends Draw {

    private Polygon shape;
    private final ArrayList<IPoint3d> points;
	private Float lineWidth = 2.0f;
    private Color color = Color.CYAN;

//  ****************************************************************************
    
    /**
     * The constructor.
     * @param points a list of IPoints3d.
     * @param view the current view.
     * @param represents the object to be represented.
     */
    public BoundaryPolyDraw(ArrayList<IPoint3d> points, IView view, Object represents) {
        this.points = points;
        this.setView(view);
        this.setRepresents(represents);
    }

//  ****************************************************************************
    
    /**
     * Draws in a given Graphics.
     * @see java.awt.Graphics
     * @param g2 the Graphics2D
     */
    @Override
	public void draw(Graphics2D g2) {
        shape = new Polygon();
        for (int j = 0; j < points.size(); j++) {
            Point p = this.transform(points.get(j));
            shape.addPoint(p.x, p.y);
        }

        g2.setStroke(new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(this.color);
        g2.draw(shape);

        Stroke currentStroke = g2.getStroke();
        if (isSelected()) {
            selectedDraw(g2);
        }
        g2.setStroke(currentStroke);
    }

//  ****************************************************************************
    
    /** 
      * @param g2 the Graphics2D
      */
    private void selectedDraw(Graphics2D g2) {
        shape = new Polygon();
        for (int j = 0; j < points.size(); j++) {
            Point p = this.transform(points.get(j));
            shape.addPoint(p.x, p.y);
        }
		g2.setStroke(new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g2.setColor(Color.RED);
		g2.draw(shape);
    }

//  ****************************************************************************
    
    /** {@inheritDoc} */
    @Override
	public Rectangle getBounds() {
        return shape.getBounds();
    }

//  ****************************************************************************
    
    /** {@inheritDoc} */
	@Override
	public boolean contains(Point p) {
		
		double xCenter = shape.getBounds().getCenterX();
		double yCenter = shape.getBounds().getCenterY();
		double w = shape.getBounds().getWidth();
		double h = shape.getBounds().getHeight();
		
		if (w == 0) { w = 20; }
		if (h == 0) { h = 20; }

		Polygon shape2 = new Polygon();
		shape2.addPoint((int) (xCenter - w / 2), (int) (yCenter - h / 2));
		shape2.addPoint((int) (xCenter + w / 2), (int) (yCenter - h / 2));
		shape2.addPoint((int) (xCenter + w / 2), (int) (yCenter + h / 2));
		shape2.addPoint((int) (xCenter - w / 2), (int) (yCenter + h / 2));
		
		return ComputationalGeometry.pointInPolygon(p, shape2);

     }

//  ****************************************************************************
	
	/** {@inheritDoc} */
	@Override
	public Vector<Object> getShapes() {
		return null;
	}
	
//	****************************************************************************	
	
	/**
	 * @return color
	 */
    public Color getColor() {
        return color;
    }

	/** 
	 * @param color the color of the boundary.
	 */
    public void setColor(Color color) {
        this.color = color;
    }
	
	
	/**
	 * @return lineWidth
	 */
	public Float getLineWidth() {
		return lineWidth;
	}
		
	/** 
	 * @param lineWidth the width of the line.
	 */
	public void setLineWidth(Float lineWidth) {
		this.lineWidth = lineWidth;
	}

	/**
	 * @return the points
	 */
	public ArrayList<IPoint3d> getPoints() {
		return points;
	}	
	

//  ****************************************************************************	
}
