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
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Vector;

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * This class makes a load line draw.
 * @author Penna, Samuel
 * @since May 2008
 */
public class DeformedShapeDraw extends Draw {

	private Color color = Color.red;
	private ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
	private IPoint3d vi;
	private IPoint3d vf;
	/** Factor used to compute the scale of this draw. */
	private double factor;
//	private int size = 25;
//	private double delta;
	private IMatrix rotationMatrix;

	/**
	 * @param points points
	 * @param vi point i
	 * @param vf point f
	 * @param view view
	 */
	public DeformedShapeDraw(ArrayList<IPoint3d> points, IPoint3d vi, IPoint3d vf, IView view) {
		this.setView(view);
		this.setRepresents(points);
		this.points = points;
		this.vi = vi;
		this.vf = vf;
	}

	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g) {
//		IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
//		Point auxView = this.getView().getDrawingArea().getViewPoint(aux.getX(), aux.getY());
//		Point auxView2 = new Point(auxView.x + size, auxView.y + size);
//		IPoint3d aux2 = new IPoint3d(this.getView().getDrawingArea().getWorldPoint(auxView2));
//		delta = aux2.distance(aux);

		ArrayList<Point> pointsView = this.toView(points);

		g.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(this.color);
		for (int i = 0; i < pointsView.size() - 1; i++) {
			Point p1 = pointsView.get(i);
			Point p2 = pointsView.get(i + 1);
			g.drawLine(p1.x, p1.y, p2.x, p2.y);
		}
	}

	/** Transforms a point from local to global coordinate system.
	 * @param point A point in local coordinate system
	 * @return The point in global coordinate system.
	 */
	public IPoint3d toGlobal(IPoint3d point) {
//		double scale = 1.0;
//		if (Math.abs(factor) > 0.00000000001) {
//			scale = delta / Math.abs(factor);
//		}
		IPoint3d p = new IPoint3d(point.getX(), point.getY(), point.getZ());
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

	/**
	 * To view.
	 * @param points points.
	 * @return to local points
	 */
	protected ArrayList<Point> toView(ArrayList<IPoint3d> points) {
		ArrayList<Point> pointsView = new ArrayList<Point>();
		for (int i = 0; i < points.size(); i++) {
			IPoint3d p = toGlobal(points.get(i));
			pointsView.add(this.transform(p));
		}
		return pointsView;
	}

	/** {@inheritDoc} */
	@Override
	public Rectangle getBounds() {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public Vector<Object> getShapes() {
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
	 * The method return the vi.
	 * @return the vi.
	 */
	public IPoint3d getVi() {
		return vi;
	}

	/**
	 * Set the vi to vi. 
	 * @param vi the vi to set
	 */
	public void setVi(IPoint3d vi) {
		this.vi = vi;
	}

	/**
	 * The method return the vf.
	 * @return the vf.
	 */
	public IPoint3d getVf() {
		return vf;
	}

	/**
	 * Set the vf to vf. 
	 * @param vf the vf to set
	 */
	public void setVf(IPoint3d vf) {
		this.vf = vf;
	}

}
