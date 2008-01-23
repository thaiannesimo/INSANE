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
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Vector;

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * This class draws a closed area to represents an area load.
 * @author Reginaldo Ferreira, Roque Pitangueira
 * @since 18/01/2008
 * @version 18/01/2008
 */

public class ElementAreaLoadDraw extends Draw {

	private Polygon shape;
	private ArrayList<IPoint3d> point3dList;
	private byte fillType = 2;
	private float intensity = 0.5f;
	private Float lineWidth = 0.5f;
	private Color fillColor = Color.GREEN;

//  ****************************************************************************
	/**
	 * 
	 * Default constructor.
	 * @param point3dList The list of 3d points
	 * @param view view
	 * @param represents The Object
	 */
	public ElementAreaLoadDraw(ArrayList<IPoint3d> point3dList, IView view, Object represents) {
		this.point3dList = point3dList;
		this.setView(view);
		this.setRepresents(represents);
	}

//  ****************************************************************************
	/** {@inheritDoc} */

	public void draw(Graphics2D g2) {
		shape = new Polygon();
		for (int i = 0; i < point3dList.size(); i++) {
			Point p = this.transform(point3dList.get(i));
			shape.addPoint(p.x, p.y);
		}
		Color color = this.fillColor;
		float red = (color.getRed() / 255f);
		float green = (color.getGreen() / 255f);
		float blue = (color.getBlue() / 255f);
		Color trans = new Color(red, green, blue, intensity);
		g2.setPaint(trans);
		g2.fill(shape);
		
		g2.setStroke(new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g2.setColor(this.fillColor);
		g2.draw(shape);
		
		if (this.isCoordsOn()) {
			drawLabel(g2);
		}
	}
	
//  ****************************************************************************
	
	/**
	 * Drawing the label.
	 * @param g2 The Graphics
	 */
	protected void drawLabel(Graphics2D g2) {
		NumberFormat nf = NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(2);
		nf.setMinimumFractionDigits(2);
		Point p;
		
		for (int i = 0; i < shape.npoints; i++) {
			p = new Point(shape.xpoints[i], shape.ypoints[i]);
			int x = p.x;
			int y = p.y;
			int xc, yc;
			
			IPoint3d p3d = this.point3dList.get(i);
			String coords = (i + 1) + " (" + nf.format(p3d.getX()) + "," + nf.format(p3d.getY()) + "," + nf.format(p3d.getZ()) + ")";

			FontMetrics metrics = g2.getFontMetrics();
			int txtWidth = metrics.stringWidth(coords);
			xc = x - (txtWidth / 2);
			yc = y + 15;

			g2.setColor(this.getFillColor());
			g2.setFont(new Font(this.getLabelFont(), this.getLabelStyle(), this.getCoordsSize()));
			g2.drawString(coords, xc, yc);
		}
	}	

//  ****************************************************************************	
	
	/** {@inheritDoc} */
	public Rectangle getBounds() {
		return null;
	}
	
//  ****************************************************************************	
	
	/** {@inheritDoc} */
	public Vector<Object> getShapes() {
		return null;
	}	

//  ****************************************************************************
	
	/**
	 * REturns fill color.
	 * @return fill color.
	 */
	public Color getFillColor() {
		return fillColor;
	}

//  ****************************************************************************	
	
	/**
	 * Sets fill color.
	 * @param fillColor fill color
	 */
	public void setFillColor(Color fillColor) {
		this.fillColor = fillColor;
	}

//  ****************************************************************************
	
	/**
	 * Returns fill type.
	 * @return fill type
	 */
	public byte getFillType() {
		return fillType;
	}

//  ****************************************************************************
	
	/**
	 * Sets fill type.
	 * @param fillType fill type
	 */
	public void setFillType(byte fillType) {
		this.fillType = fillType;
	}

//  ****************************************************************************	
	
	/**
	 * Returns intensity.
	 * @return intensity
	 */
	public float getIntensity() {
		return intensity;
	}

//  ****************************************************************************
	
	/**
	 * Sets intensity.
	 * @param intensity intensity
	 */
	public void setIntensity(float intensity) {
		this.intensity = intensity;
	}

//  ****************************************************************************
	
	/**
	 * Returns line width.
	 * @return line width
	 */
	public Float getLineWidth() {
		return lineWidth;
	}

//  ****************************************************************************	
	
	/**
	 * Sets line width.
	 * @param lineWidth line width
	 */
	public void setLineWidth(Float lineWidth) {
		this.lineWidth = lineWidth;
	}

//  ****************************************************************************
	
	/**
	 * @return the point3dList
	 */
	public ArrayList<IPoint3d> getPoint3dList() {
		return point3dList;
	}

//  ****************************************************************************
	
	/**
	 * @param point3dList the point3dList to set
	 */
	public void setPoint3dList(ArrayList<IPoint3d> point3dList) {
		this.point3dList = point3dList;
	}
	
//  ****************************************************************************	
}
