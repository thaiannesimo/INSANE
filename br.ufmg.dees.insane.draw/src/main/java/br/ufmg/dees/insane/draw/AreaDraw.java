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
import java.util.ArrayList;
import java.util.Vector;

public class AreaDraw extends Draw {
	
	private Area faceArea;
	private ArrayList<Point> points;
	private ArrayList<Polygon> facePolygons;
	private boolean isBoundaryOn = true;
	private boolean isFillOn = false;
	public static final byte NONE = 1;
	public static final byte TRANSPARENT = 2;
	public static final byte OPAQUE	= 3;
	private byte fillType = 2;
	private float intensity = 0.5f;
	private Float lineWidth = 1.5f;
	private Color faceColor = Color.GREEN;
	private Color fillColor = Color.WHITE;
	
//	****************************************************************************
	
	public AreaDraw(ArrayList<Polygon> facePolygons, Object represents) 
	{
		this.facePolygons = facePolygons;
		this.setRepresents(represents);
		this.getPoints();
	}
	
//	****************************************************************************
	
	public Vector<Object> getShapes() 
	{
		return null;
	}
	
//	****************************************************************************
	
	/**
	 * Draws in a given Graphics.
	 * @see   java.awt.Graphics
	 */
	public void draw(Graphics2D g2) 
	{
		faceArea = new Area();
		faceArea.add(new Area((Polygon)facePolygons.get(0)));

		if (this.facePolygons.size() > 1)
		{
			for (int i=1; i<facePolygons.size(); i++)
			{
				Area ar = new Area(facePolygons.get(i));
				faceArea.subtract(ar);
			}
		}

		switch (this.fillType)
		{
		case NONE: { break; }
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
		
		LineDraw line = new LineDraw();
		
		if(isBoundaryOn)
		{
			g2.setStroke(new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.setColor(faceColor);
			
			ArrayList<Point> polyPts;
			for (int k=0; k<facePolygons.size(); k++)
			{
				polyPts = new ArrayList<Point>();
				polyPts = this.getPolygonPoints(facePolygons.get(k));
			
				for(int i=0;i<polyPts.size();i++)
				{
					if(i != polyPts.size()-1)
					{
						line = new LineDraw ((Point)polyPts.get(i),(Point)polyPts.get(i+1));
					}
					else if(i==polyPts.size()-1)
					{
						line = new LineDraw ((Point)polyPts.get(i),(Point)polyPts.get(0));
					}
					line.draw(g2);
				}
			}
		}
		
		Stroke currentStroke = g2.getStroke();
		
		Polygon poly;
		Rectangle bounds;
		Point p1, p2, p3, p4;
		LineDraw line1, line2;
		
		if (facePolygons.size() > 1)
		{
			g2.setPaint(Color.RED);
			g2.setStroke(new BasicStroke(0.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			for (int i=1; i<facePolygons.size(); i++)
			{
				poly = facePolygons.get(i);
				bounds = poly.getBounds();
				p1 = new Point(bounds.x, bounds.y);
				p2 = new Point(bounds.x, bounds.y + bounds.height);
				p3 = new Point(bounds.x + bounds.width, bounds.y + bounds.height);
				p4 = new Point(bounds.x + bounds.width, bounds.y);
				line1 = new LineDraw(p1,p3);
				line1.draw(g2);
				line2 = new LineDraw(p2,p4);
				line2.draw(g2);
			}
		}
		
		if (isSelected()) { selectedDraw(g2); }
		g2.setStroke(currentStroke);
	}
	
//	****************************************************************************
	
	/** Fill the selected area. */
	private void selectedDraw(Graphics2D g2)
	{
		Color trans = new Color(0.0f,1.0f,1.0f,0.5f);
		g2.setPaint(trans);
		g2.fill(faceArea);
		g2.draw(faceArea);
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
	
	/**
	 * Returns the draw bounds in device units.
	 * @return the draw bounds
	 */
	public Rectangle getBounds() {
		return faceArea.getBounds();
	}
	
//	****************************************************************************
	
	/** Verify if the area contains a point. */
	public boolean contains(Point p) 
	{

		double xCenter = faceArea.getBounds().getCenterX();
		double yCenter = faceArea.getBounds().getCenterY();
		
		double w = faceArea.getBounds().getWidth();
		double h = faceArea.getBounds().getHeight();
		
		if(w==0) { w=h; }
		if(h==0) { h=w; }
		if(w==0 && h==0) { w=1; h=1; }
		
		Polygon shape2 = new Polygon();
		
		shape2.addPoint((int)(xCenter-w*0.15),(int)(yCenter-h*0.15));
		shape2.addPoint((int)(xCenter+w*0.15),(int)(yCenter-h*0.15));
		shape2.addPoint((int)(xCenter+w*0.15),(int)(yCenter+h*0.15));
		shape2.addPoint((int)(xCenter-w*0.15),(int)(yCenter+h*0.15));
		
		return shape2.contains(p);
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
