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

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Stroke;
import java.awt.geom.Area;
import java.awt.geom.GeneralPath;
import java.util.ArrayList;
import java.util.Vector;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since	13/06/2007
 * @version 03/10/2007
 */
public class AreaGPDraw extends Draw {
	
	private Area faceArea;
	private ArrayList<Point> points;
	private ArrayList<GeneralPath> faceGenPaths;
	private ArrayList<Polygon> facePolygons;
	private boolean isBoundaryOn = false;
	private boolean isFillOn = false;
	public static final byte NONE = 1;
	public static final byte TRANSPARENT = 2;
	public static final byte OPAQUE	= 3;
	private byte fillType = 2;
	private float intensity = 0.5f;
	private Float lineWidth = 2.0f;
	private Color faceColor = Color.GREEN;
	private Color fillColor = Color.GREEN;
	
//	****************************************************************************
	
	public AreaGPDraw(ArrayList<Polygon> facePolygons, 
			          ArrayList<GeneralPath> faceGenPaths, Object represents) 
	{
		this.facePolygons = facePolygons;
		this.faceGenPaths = faceGenPaths;
		this.setRepresents(represents);
		this.getPoints();
	}
	
//	****************************************************************************
	
	@Override
	public Vector<Object> getShapes() 
	{
		return null;
	}
	
//	****************************************************************************
	
	/**
	 * Draws in a given Graphics.
	 * @see   java.awt.Graphics
	 */
	@Override
	public void draw(Graphics2D g2) 
	{
		faceArea = new Area();
		faceArea.add(new Area(faceGenPaths.get(0)));

		if (this.faceGenPaths.size() > 1)
		{
			for (int i=1; i<faceGenPaths.size(); i++)
			{
				Area ar = new Area(faceGenPaths.get(i));
				faceArea.subtract(ar);
			}
		}

		switch (this.fillType)
		{
		case NONE:
		{ 
			g2.setStroke(new BasicStroke(lineWidth+2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.setColor(faceColor);
			
			for (int k=0; k<faceGenPaths.size(); k++)
			{
				GeneralPath gPath = (faceGenPaths.get(k));
				g2.draw(gPath);
			}
			break; 
		}
		case TRANSPARENT:
		{
			Color color = this.fillColor;
			float red = (color.getRed()/255f);
			float green = (color.getGreen()/255f);
			float blue = (color.getBlue()/255f);
			Color trans = new Color(red,green,blue,intensity);
			g2.setPaint(trans);
			g2.setStroke(new BasicStroke(0.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.fill(faceArea);
			break;
		}
		case OPAQUE:
		{
			Color color = this.fillColor;
			g2.setPaint(color);
			g2.fill(faceArea);
			break;
		}
		}

		Stroke currentStroke = g2.getStroke();

		if (isSelected()) { selectedDraw(g2); }
		g2.setStroke(currentStroke);
	}
	
//	****************************************************************************
	
	/** Fills the selected area. */
	private void selectedDraw(Graphics2D g2)
	{
		Color trans = new Color(0.0f,1.0f,1.0f,0.5f);
		g2.setPaint(trans);
		g2.fill(faceArea);
		g2.draw(faceArea);
	}
	
//	****************************************************************************
	
	public ArrayList<Polygon> getFacePolygons()
	{
		return this.facePolygons;
	}	
	
//	****************************************************************************
	
	public ArrayList<GeneralPath> getFaceGenPaths()
	{
		return this.faceGenPaths;
	}
	
//	****************************************************************************
	
	public Area getFaceArea()
	{
		return this.faceArea;
	}	
		
//	****************************************************************************	
	
	/**
	 * Returns the draw bounds in device units.
	 * @return the draw bounds
	 */
	@Override
	public Rectangle getBounds() {
		return faceArea.getBounds();
	}
	
//	****************************************************************************
	
	/** Verify if the area contains a point. */
	public boolean contains(Point p)
	{
		Polygon shape = this.facePolygons.get(0);
		double xCenter = shape.getBounds().getCenterX();
		double yCenter = shape.getBounds().getCenterY();
		
		double w = shape.getBounds().getWidth();
		double h = shape.getBounds().getHeight();
		
		if(w==0) { w=h; }
		if(h==0) { h=w; }
		if(w==0 && h==0) { w=1; h=1; }
		
		Polygon shape2 = new Polygon();
		
		shape2.addPoint((int)(xCenter-w*0.15),(int)(yCenter-h*0.15));
		shape2.addPoint((int)(xCenter+w*0.15),(int)(yCenter-h*0.15));
		shape2.addPoint((int)(xCenter+w*0.15),(int)(yCenter+h*0.15));
		shape2.addPoint((int)(xCenter-w*0.15),(int)(yCenter+h*0.15));
		return shape2.contains(p);
				
//		Polygon shape = this.facePolygons.get(0);
//		if(shape.npoints<3){
//    		double xCenter = shape.getBounds().getCenterX(); 
//    		double yCenter = shape.getBounds().getCenterY(); 
//    		double w = shape.getBounds().getWidth(); 
//    		double h = shape.getBounds().getHeight(); 
//    		if(w == 0){ 
//    			w = 4; 
//    		} 
//    		if(h == 0){ 
//    			h = 4; 
//    		} 
//    		shape = new Polygon(); 
//    		shape.addPoint((int)(xCenter - w/2 ), (int)(yCenter - h/2 )); 
//    		shape.addPoint((int)(xCenter + w/2 ), (int)(yCenter - h/2 )); 
//    		shape.addPoint((int)(xCenter + w/2 ), (int)(yCenter + h/2 )); 
//    		shape.addPoint((int)(xCenter - w/2 ), (int)(yCenter + h/2 )); 
//    		return ComputationalGeometry.pointInPolygon(p, shape);
//    	} else {
//    		return ComputationalGeometry.pointInPolygon(p, shape);
//    	}
	}

	
//	****************************************************************************
	
	/** Return the list of points by polygon. */
	public ArrayList<Point> getPolygonPoints(Polygon poly)
	{
		ArrayList<Point> polygonPoints = new ArrayList<Point>();
		Point p;
		
		for (int i=0; i<poly.npoints; i++)
		{
			p = new Point(poly.xpoints[i], poly.ypoints[i]);
			polygonPoints.add(p);
		}

		return polygonPoints;
	}	
	
//	****************************************************************************
	
	/** Return the list of points of the area. */
	public ArrayList<Point> getPoints()
	{
		this.points = new ArrayList<Point>();
		Polygon poly;
		Point p;
		
		for (int i=0; i<facePolygons.size(); i++)
		{
			poly = new Polygon();
			poly = facePolygons.get(i);

			for (int j=0; j<poly.npoints; j++)
			{
				p = new Point(poly.xpoints[j], poly.ypoints[j]);
				points.add(p);
			}
		}
		return points;
	}		
	
//	****************************************************************************
	
	public Color getFaceColor() {
		return faceColor;
	}
	
//	****************************************************************************	
	
	public void setFaceColor(Color faceColor) {
		this.faceColor = faceColor;
	}
	
//	****************************************************************************	
	
	public Color getFillColor() {
		return fillColor;
	}
	
//	****************************************************************************	
	
	public void setFillColor(Color fillColor) {
		this.fillColor = fillColor;
	}
	
//	****************************************************************************	
	
	public byte getFillType() {
		return fillType;
	}
	
//	****************************************************************************	
	
	public void setFillType(byte fillType) {
		this.fillType = fillType;
	}
	
//	****************************************************************************	
	
	public float getIntensity() {
		return intensity;
	}
	
//	****************************************************************************	
	
	public void setIntensity(float intensity) {
		this.intensity = intensity;
	}
	
//	****************************************************************************	
	
	public boolean isFillOn() {
		return isFillOn;
	}
	
//	****************************************************************************	
	
	public void setFillOn(boolean isFill) {
		this.isFillOn = isFill;
	}
	
//	****************************************************************************	
	
	public Float getLineWidth() {
		return lineWidth;
	}
	
//	****************************************************************************	
	
	public void setLineWidth(Float lineWidth) {
		this.lineWidth = lineWidth;
	}

//	****************************************************************************	
	
	public boolean isBoundaryOn() {
		return isBoundaryOn;
	}
	
//	****************************************************************************	
	
	public void setBoundaryOn(boolean isBoundaryOn) {
		this.isBoundaryOn = isBoundaryOn;
	}
	
//	*****************************************************************************
}
