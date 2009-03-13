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
package br.ufmg.dees.insane.drawJOGL;

import java.awt.Color;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;
import java.util.ArrayList;

import javax.media.opengl.GL;

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * This class makes a load line draw.
 * @author Penna, Samuel
 * @since May 2008
 */
public class DiagramDraw extends Draw {

	private Color color = Color.red;
	//private ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
	private IPoint3d vi;
	//private IPoint3d vf;
	/** Factor used to compute the scale of this draw. */
	private double factor;
	private IMatrix rotationMatrix;
	private int pixelSize;
	private double delta;
	private float width = 1.0f;
	private boolean fillOnOff = false;
	private boolean lineOnOff = true;
	//private GeneralPath path;

	/**
	 * @param points points
	 * @param vi initial point
	 * @param vf final point
	 * @param view view
	 */
	public DiagramDraw(ArrayList<IPoint3d> points, IPoint3d vi, IPoint3d vf, IView view) {
		this.setView(view);
		this.setRepresents(points);
		//this.points = points;
		this.vi = vi;
		//this.vf = vf;
	}
	
	/** {@inheritDoc} */
	public void draw(GL gl) {
//		IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
//		Point auxView = this.getView().getDrawingArea().getViewPoint(aux.getX(), aux.getY());
//		Point auxView2 = new Point(auxView.x + pixelSize, auxView.y + pixelSize);
//		IPoint3d aux2 = new IPoint3d(this.getView().getDrawingArea().getWorldPoint(auxView2));
//		delta = aux2.distance(aux);
//		
//		ArrayList<Point> pointsView = this.toView(points);
//		IPoint3d pwi = new IPoint3d(vi.getX(), vi.getY(), vi.getZ());
//		IPoint3d pwf = new IPoint3d(vf.getX(), vf.getY(), vf.getZ());
//		Point pi = transform(pwi);
//		Point pf = transform(pwf);
//
//		g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
//		g.setColor(this.color);
//		
//		path = new GeneralPath();
//		path.moveTo(pi.x, pi.y);
//		for (int i = 0; i < pointsView.size(); i++) {
//			Point p = pointsView.get(i);
//			path.lineTo(p.x, p.y);
//		}
//		path.lineTo(pf.x, pf.y);
//
//		if (lineOnOff) {
//			g.draw(path);
//		}
//		if (fillOnOff) {
//			Color c = new Color(color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, 0.4f);
//			g.setColor(c);
//			g.fill(path);
//		}
//		
	}
	
	/** Transforms a point from local to global coordinate system.
	 * @param point A point in local coordinate system
	 * @return The point in global coordinate system.
	 */
	public IPoint3d toGlobal(IPoint3d point) {
		double scale = 1.0;
		if (Math.abs(factor) > 0.00000000001) {
			scale = delta / Math.abs(factor);
		}
		IPoint3d p = new IPoint3d(point.getX(), point.getY() * scale, point.getZ());
		IVector pVector = p.toVector();
		IPoint3d initialNode = new IPoint3d(vi);
		IMatrix rot = new IMatrix(this.getRotationMatrix());
		rot.transpose();
		IVector temp = new IVector(pVector.getSize()); 
		temp.mul(rot, pVector);
		IVector ini = initialNode.toVector();
		temp.add(ini);
		return (new IPoint3d(temp.getElement(0), temp.getElement(1), temp.getElement(2)));
	}
	
//	/**
//	 * To view.
//	 * @param points points.
//	 * @return to local points
//	 */
//	protected ArrayList<Point> toView(ArrayList<IPoint3d> points) {
//		ArrayList<Point> pointsView = new ArrayList<Point>();
//		for (int i = 0; i < points.size(); i++) {
//			IPoint3d p = toGlobal(points.get(i));
//			pointsView.add(this.transform(p));
//		}
//		return pointsView;
//	}
	
	/** {@inheritDoc} */
	@Override
	public Rectangle getBounds() {
		return null;
	}
	

	/**
	 * The method return the rotationMatrix.
	 * @return the rotationMatrix.
	 */
	public IMatrix getRotationMatrix() {
		return rotationMatrix;
	}

	/**
	 * Set the rotationMatrix to rotationMatrix. 
	 * @param rotationMatrix the rotationMatrix to set
	 */
	public void setRotationMatrix(IMatrix rotationMatrix) {
		this.rotationMatrix = rotationMatrix;
	}

	/**
	 * The method return the factor.
	 * @return the factor.
	 */
	public double getFactor() {
		return factor;
	}

	/**
	 * Set the factor to factor. 
	 * @param factor the factor to set
	 */
	public void setFactor(double factor) {
		this.factor = factor;
	}

	/**
	 * The method return the size.
	 * @return the size.
	 */
	public int getPixelSize() {
		return pixelSize;
	}

	/**
	 * Set the size to size. 
	 * @param size the size to set
	 */
	public void setPixelSize(int size) {
		this.pixelSize = size;
	}

	/**
	 * The method return the color.
	 * @return the color.
	 */
	public Color getColor() {
		return color;
	}

	/**
	 * Set the color to color. 
	 * @param color the color to set
	 */
	public void setColor(Color color) {
		this.color = color;
	}

	/**
	 * The method return the width.
	 * @return the width.
	 */
	public float getWidth() {
		return width;
	}

	/**
	 * Set the width to width. 
	 * @param width the width to set
	 */
	public void setWidth(float width) {
		this.width = width;
	}

	/**
	 * The method return the fillOnOff.
	 * @return the fillOnOff.
	 */
	public boolean isFillOnOff() {
		return fillOnOff;
	}

	/**
	 * Set the fillOnOff to fillOnOff. 
	 * @param fillOnOff the fillOnOff to set
	 */
	public void setFillOnOff(boolean fillOnOff) {
		this.fillOnOff = fillOnOff;
	}

	/**
	 * The method return the lineOnOff.
	 * @return the lineOnOff.
	 */
	public boolean isLineOnOff() {
		return lineOnOff;
	}

	/**
	 * Set the lineOnOff to lineOnOff. 
	 * @param lineOnOff the lineOnOff to set
	 */
	public void setLineOnOff(boolean lineOnOff) {
		this.lineOnOff = lineOnOff;
	}


	/** {@inheritDoc} */
	public Point getLocation() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public int getOrientation() {
		// TODO Auto-generated method stub
		return 0;
	}

	/** {@inheritDoc} */
	public Shape getRotatedBounds() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public void setLocation(Point loc) {
		// TODO Auto-generated method stub
		
	}

	/** {@inheritDoc} */
	public void setOrientation(int orient) {
		// TODO Auto-generated method stub
		
	}

}
