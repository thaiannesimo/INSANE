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
import java.util.LinkedList;
import java.util.Vector;

import br.ufmg.dees.insane.model.geo.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since	13/06/2007
 * @version 08/11/2007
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
	private Float lineWidth = 1.0f;
	private Color faceColor = Color.BLUE;
	private Color fillColor = Color.MAGENTA;
	private Face face;
	
//	****************************************************************************
	
	public AreaGPDraw(ArrayList<Polygon> facePolygons, 
			          ArrayList<GeneralPath> faceGenPaths, Object represents) 
	{
		this.facePolygons = facePolygons;
		this.faceGenPaths = faceGenPaths;
		this.setRepresents(represents);
		this.face = (Face)represents;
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
		
		if (faceArea.isEmpty())
		{
			g2.setStroke(new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.setColor(faceColor);
			GeneralPath gPath = (faceGenPaths.get(0));
			g2.draw(gPath);
		}
		else
		{
			// Verifica se existem geometrias internas (= furos)
			if (this.faceGenPaths.size() > 1)
			{
				for (int i=1; i<faceGenPaths.size(); i++)
				{
					Area ar = new Area(faceGenPaths.get(i));
					faceArea.subtract(ar);
					
					g2.setStroke(new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
					g2.setColor(faceColor);
					GeneralPath gPath = (faceGenPaths.get(i));
					g2.draw(gPath);
				}
			}

			// verifica se representa a geometria de um círculo.
			LinkedList<HalfEdge> heLoop = (LinkedList<HalfEdge>)face.getLoopList().get(0).getHalfEdgeList();
			int nHe = heLoop.size();
			if ((nHe == 2) && (heLoop.get(0).getVertex() == heLoop.get(1).getVertex()))
			{
				g2.setStroke(new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g2.setColor(faceColor);
				GeneralPath gPath = (faceGenPaths.get(0));
				g2.draw(gPath);
			}
			else
			{
				this.fillArea(g2);
			}
			

		} // else closed area

		Stroke currentStroke = g2.getStroke();

		if (isSelected()) { selectedDraw(g2); }
		g2.setStroke(currentStroke);
	}
	
//	****************************************************************************
	
	/** Fills the area. */
	private void fillArea(Graphics2D g2)
	{
		switch (this.fillType)
		{
			case NONE:
			{ 
				g2.setStroke(new BasicStroke(lineWidth*2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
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
	}
	
//	****************************************************************************
	
	/** Fills the selected area. */
	private void selectedDraw(Graphics2D g2)
	{
		if (faceArea.isEmpty())
		{
			g2.setStroke(new BasicStroke(lineWidth+1, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.setColor(Color.RED);
			GeneralPath gPath = (faceGenPaths.get(0));
			g2.draw(gPath);
		}
		else
		{	
			Color color = Color.RED;
			float red   = (color.getRed()/255f);
			float green = (color.getGreen()/255f);
			float blue  = (color.getBlue()/255f);
			Color selectColor = new Color(red,green,blue,0.5f);
			g2.setPaint(selectColor);
			g2.fill(faceArea);
		}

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
		
		if (this.getFaceArea().isEmpty())
		{
			Rectangle bounds = faceGenPaths.get(0).getBounds();
			
			if (bounds.getWidth() == 0 || bounds.getHeight() == 0)
			{
				if(w == 0) { w = 20; }
				if(h == 0) { h = 20; }
	
				Polygon shape2 = new Polygon();
				shape2.addPoint((int)(xCenter - w/2),(int)(yCenter - h/2));
				shape2.addPoint((int)(xCenter + w/2),(int)(yCenter - h/2));
				shape2.addPoint((int)(xCenter + w/2),(int)(yCenter + h/2));
				shape2.addPoint((int)(xCenter - w/2),(int)(yCenter + h/2));
				return ComputationalGeometry.pointInPolygon(p, shape2);
			}
			else
			{
				return bounds.contains(p);
			}
		}
		else
		{
			double factor = 0.20;
			Polygon shape2 = new Polygon();
			shape2.addPoint((int)(xCenter - w*factor),(int)(yCenter - h*factor));
			shape2.addPoint((int)(xCenter + w*factor),(int)(yCenter - h*factor));
			shape2.addPoint((int)(xCenter + w*factor),(int)(yCenter + h*factor));
			shape2.addPoint((int)(xCenter - w*factor),(int)(yCenter + h*factor));
			return shape2.contains(p);	
		}
	}

	
//	****************************************************************************
	
	/** Return the list of points by polygon. */
	public ArrayList<Point> getPolygonPoints(Polygon poly)
	{
		this.getPoints();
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

		if (this.getFaceArea().isEmpty())
		{
			Rectangle rec = faceGenPaths.get(0).getBounds();

			double xCenter = rec.getBounds().getCenterX();
			double yCenter = rec.getBounds().getCenterY();
			double w = rec.getBounds().getWidth();
			double h = rec.getBounds().getHeight();

			if(rec.getWidth() == 0)  { w = 20; }
			if(rec.getHeight() == 0) { h = 20; }

			points.add(new Point((int)(xCenter - w/2),(int)(yCenter - h/2)));
			points.add(new Point((int)(xCenter + w/2),(int)(yCenter - h/2)));
			points.add(new Point((int)(xCenter + w/2),(int)(yCenter + h/2)));
			points.add(new Point((int)(xCenter - w/2),(int)(yCenter + h/2)));
		}
		else
		{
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
		}
		return points;
		
	}		
	
//	****************************************************************************
	
	public Color getFaceColor() {
		return faceColor;
	}
	
	public void setFaceColor(Color faceColor) {
		this.faceColor = faceColor;
	}
	
//	****************************************************************************	
	
	public Color getFillColor() {
		return fillColor;
	}	
	
	public void setFillColor(Color fillColor) {
		this.fillColor = fillColor;
	}
	
//	****************************************************************************	
	
	public byte getFillType() {
		return fillType;
	}	
	
	public void setFillType(byte fillType) {
		this.fillType = fillType;
	}
	
//	****************************************************************************	
	
	public float getIntensity() {
		return intensity;
	}
	
	public void setIntensity(float intensity) {
		this.intensity = intensity;
	}
	
//	****************************************************************************	
	
	public boolean isFillOn() {
		return isFillOn;
	}	
	
	public void setFillOn(boolean isFill) {
		this.isFillOn = isFill;
	}
	
//	****************************************************************************	
	
	public Float getLineWidth() {
		return lineWidth;
	}
		
	public void setLineWidth(Float lineWidth) {
		this.lineWidth = lineWidth;
	}

//	****************************************************************************	
	
	public boolean isBoundaryOn() {
		return isBoundaryOn;
	}
		
	
	public void setBoundaryOn(boolean isBoundaryOn) {
		this.isBoundaryOn = isBoundaryOn;
	}

//	*****************************************************************************
}
