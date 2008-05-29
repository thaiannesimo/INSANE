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
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Vector;

import br.ufmg.dees.insane.commons.view.GeometricTransformation;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.RotationInX;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.RotationInY;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.RotationInZ;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * This class makes a load line draw.
 * @author Penna, Samuel && Ferreira, Reginaldo
 * @since October 2007
 * @version 16/01/2008
 */
public class DeformedShapeDraw extends Draw {

	private Color color = Color.red;
	private ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
	private IPoint3d vi;
	private IPoint3d vf;
	private double[] angles = { 0, 0, 0 };
	private double[] minMax;
	private NumberFormat nf = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);

	/**
	 * @param points points
	 * @param vi initial point
	 * @param vf final point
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

		minMax = this.computeScaleFactor();
		nf.setMaximumFractionDigits(3);
		nf.setMinimumFractionDigits(3);

		ArrayList<Point> pointsView = this.toLocal(points);

		Point pi = this.transform(vi);
		Point pf = this.transform(vf);

		g.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(this.color);
		
		//g.drawLine(pi.x, pi.y, pointsView.get(0).x, pointsView.get(0).y);
		for (int i = 0; i < pointsView.size() - 1; i++) {
			Point p1 = pointsView.get(i);
			Point p2 = pointsView.get(i + 1);
			g.drawLine(p1.x, p1.y, p2.x, p2.y);

		}
	//	g.drawLine(pointsView.get(pointsView.size() - 1).x, pointsView.get(pointsView.size() - 1).y, pf.x, pf.y);

	}

	/**
	 * Translates.
	 * 
	 * @param p p
	 * @return translated point
	 */
	protected IPoint3d translate(IPoint3d p) {
		IPoint3d pt = new IPoint3d(p.getX() - this.vi.getX(), p.getY() - this.vi.getY(), p.getZ() - this.vi.getZ());
		return pt;
	}

	/**
	 * Translates back.
	 * 
	 * @param p p
	 * @return back translated point
	 */
	protected IPoint3d translateBack(IPoint3d p) {
		IPoint3d pt = new IPoint3d(p.getX() + this.vi.getX(), p.getY() + this.vi.getY(), p.getZ() + this.vi.getZ());
		return pt;
	}

	/**
	 * Rotates.
	 * 
	 * @param p3d p3d
	 * @return rotated point
	 */
	protected IPoint3d rotate(IPoint3d p3d) {
		GeometricTransformation trans = new GeometricTransformation();
		trans.addTransformation(new RotationInX(angles[0] * 180 / Math.PI));
		trans.addTransformation(new RotationInY(angles[1] * 180 / Math.PI));
		trans.addTransformation(new RotationInZ(angles[2] * 180 / Math.PI));

		IMatrix m = trans.getMatrix();
		IMatrix pt = new IMatrix(1, 4);
		pt.setElement(0, 0, p3d.getX());
		pt.setElement(0, 1, p3d.getY());
		pt.setElement(0, 2, p3d.getZ());
		pt.setElement(0, 3, 1);
		pt.mul(m);
		double x = pt.getElement(0, 0);
		double y = pt.getElement(0, 1);
		double z = pt.getElement(0, 2);
		IPoint3d p = new IPoint3d(x, y, z);

		return p;
	}

	/**
	 * To local.
	 * 
	 * @param points points.
	 * @return to local points
	 */
	protected ArrayList<Point> toLocal(ArrayList<IPoint3d> points) {
		ArrayList<Point> pointsView = new ArrayList<Point>();
		for (int i = 0; i < points.size(); i++) {
			IPoint3d p = points.get(i);
			//p = translate(p);
			//p = rotate(p);
			//p = translateBack(p);
			pointsView.add(this.transform(p));
		}
		return pointsView;
	}

	/**
	 * Computes scale factor.
	 * @return scale factor
	 */
	private double[] computeScaleFactor() {
		return null;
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
	 * Returns angles.
	 * @return angles
	 */
	public double[] getAngles() {
		return angles;
	}

	/**
	 * Sets angles.
	 * @param angles angles
	 */
	public void setAngles(double[] angles) {
		this.angles = angles;
	}

}
