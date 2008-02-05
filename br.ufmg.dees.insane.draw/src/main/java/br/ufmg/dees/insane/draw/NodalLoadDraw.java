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
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Vector;

import br.ufmg.dees.insane.commons.view.GeometricTransformation;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.RotationInX;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.RotationInY;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.RotationInZ;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * @author Flavio Fonseca, Roque Pitangueira, Samuel Penna, Reginaldo Ferreira
 * @since April 2004
 * @version 15/01/2008
 */
public abstract class NodalLoadDraw extends Draw {

	private Color loadColor = Color.GREEN;
	private IPoint3d vo;
	private double scale = 1.0;
	private double labelAngle = 0;

	/** arrow height. */
	private double h = 3;

	/** arrow width. */
	private double o = 10;

	/** delta factor. */
	private double n = 3;

	/** arrow length. */
	private double l = 1;

	private double[] angles = { 0, 0, 0 };

	/**
	 * Inner class FX.
	 */
	public static class FX extends NodalLoadDraw {

		/**
		 * Constructor.
		 * 
		 * @param vo vo
		 * @param view view
		 * @param represents represents
		 */
		public FX(IPoint3d vo, IView view, Object represents) {
			this.setVo(vo);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public Vector<Object> getShapes() {
			return null;
		}

		/** {@inheritDoc} */
		@Override
		public void draw(Graphics2D g2) {
			// compute the delta value
			IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
			Point auxView = this.getView().getDrawingArea().getViewPoint(
					aux.getX(), aux.getY());
			Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
			IPoint3d aux2 = new IPoint3d(this.getView().getDrawingArea()
					.getWorldPoint(auxView2));
			double delta = this.getN() * aux2.distance(aux);

			ArrayList<IPoint3d> points = new ArrayList<IPoint3d>(6);
			IPoint3d pw0 = new IPoint3d(this.getVo().getX() - delta
					* this.getScale() * this.getL(), this.getVo().getY(), this
					.getVo().getZ());
			points.add(pw0);
			IPoint3d pw1 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY(), this.getVo().getZ());
			points.add(pw1);
			IPoint3d pw2 = new IPoint3d(this.getVo().getX() - delta
					/ this.getH(), this.getVo().getY() + delta / this.getO(),
					this.getVo().getZ());
			points.add(pw2);
			IPoint3d pw3 = new IPoint3d(this.getVo().getX() - delta
					/ this.getH(), this.getVo().getY() - delta / this.getO(),
					this.getVo().getZ());
			points.add(pw3);
			IPoint3d pw4 = new IPoint3d(this.getVo().getX() - delta
					/ this.getH(), this.getVo().getY(), this.getVo().getZ()
					+ delta / this.getO());
			points.add(pw4);
			IPoint3d pw5 = new IPoint3d(this.getVo().getX() - delta
					/ this.getH(), this.getVo().getY(), this.getVo().getZ()
					- delta / this.getO());
			points.add(pw5);
			IPoint3d pw6 = new IPoint3d(this.getVo().getX() - delta
					/ this.getH(), this.getVo().getY(), this.getVo().getZ());
			points.add(pw6);

			ArrayList<Point> pointsView = this.toLocal(points);

			Point p0 = pointsView.get(0);
			Point p1 = pointsView.get(1);
			Point p2 = pointsView.get(2);
			Point p3 = pointsView.get(3);
			Point p4 = pointsView.get(4);
			Point p5 = pointsView.get(5);
			Point p6 = pointsView.get(6);

			g2.rotate(this.getAngle(), p1.x, p1.y);

			int[] x1 = { p1.x, p2.x, p4.x };
			int[] y1 = { p1.y, p2.y, p4.y };
			int[] x2 = { p1.x, p4.x, p3.x };
			int[] y2 = { p1.y, p4.y, p3.y };
			int[] x3 = { p1.x, p3.x, p5.x };
			int[] y3 = { p1.y, p3.y, p5.y };
			int[] x4 = { p1.x, p5.x, p2.x };
			int[] y4 = { p1.y, p5.y, p2.y };
			int[] x5 = { p2.x, p4.x, p3.x, p5.x };
			int[] y5 = { p2.y, p4.y, p3.y, p5.y };
			Shape s1 = new Polygon(x1, y1, 3);
			Shape s2 = new Polygon(x2, y2, 3);
			Shape s3 = new Polygon(x3, y3, 3);
			Shape s4 = new Polygon(x4, y4, 3);
			Shape s5 = new Polygon(x5, y5, 4);

			Color temp = g2.getColor();
			Color green = new Color(this.getLoadColor().getRed() / 255f, this
					.getLoadColor().getGreen() / 255f, this.getLoadColor()
					.getBlue() / 255f, 0.4f);
			g2.setColor(green);
			g2.fill(s1);
			g2.fill(s2);
			g2.fill(s3);
			g2.fill(s4);
			g2.fill(s5);

			g2.setColor(this.getLoadColor());
			g2.setStroke(new BasicStroke((float) 1.0, BasicStroke.CAP_ROUND,
					BasicStroke.JOIN_ROUND));

			g2.drawLine(p0.x, p0.y, p6.x, p6.y);
			g2.drawLine(p1.x, p1.y, p2.x, p2.y);
			g2.drawLine(p1.x, p1.y, p3.x, p3.y);
			g2.drawLine(p1.x, p1.y, p4.x, p4.y);
			g2.drawLine(p1.x, p1.y, p5.x, p5.y);
			g2.drawLine(p4.x, p4.y, p2.x, p2.y);
			g2.drawLine(p2.x, p2.y, p5.x, p5.y);
			g2.drawLine(p5.x, p5.y, p3.x, p3.y);
			g2.drawLine(p3.x, p3.y, p4.x, p4.y);

			g2.setColor(temp);

			g2.rotate(-this.getAngle(), p1.x, p1.y);

			if (this.isLabelOn()) {
				drawLabel(g2, p0);
			}
		}

		/** {@inheritDoc} */
		@Override
		public Rectangle getBounds() {
			return null;
		}

	}

	/**
	 * Inner class FY.
	 */
	public static class FY extends NodalLoadDraw {

		/**
		 * Constructor.
		 * 
		 * @param vo vo
		 * @param view view
		 * @param represents represents
		 */
		public FY(IPoint3d vo, IView view, Object represents) {
			this.setVo(vo);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public Vector<Object> getShapes() {
			return null;
		}

		/** {@inheritDoc} */
		@Override
		public void draw(Graphics2D g2) {
			// compute the delta value
			IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
			Point auxView = this.getView().getDrawingArea().getViewPoint(
					aux.getX(), aux.getY());
			Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
			IPoint3d aux2 = new IPoint3d(this.getView().getDrawingArea()
					.getWorldPoint(auxView2));
			double delta = this.getN() * aux2.distance(aux);

			ArrayList<IPoint3d> points = new ArrayList<IPoint3d>(6);
			IPoint3d pw0 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY()
					- delta * this.getScale() * this.getL(), this.getVo()
					.getZ());
			points.add(pw0);
			IPoint3d pw1 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY(), this.getVo().getZ());
			points.add(pw1);
			IPoint3d pw2 = new IPoint3d(this.getVo().getX() + delta
					/ this.getO(), this.getVo().getY() - delta / this.getH(),
					this.getVo().getZ());
			points.add(pw2);
			IPoint3d pw3 = new IPoint3d(this.getVo().getX() - delta
					/ this.getO(), this.getVo().getY() - delta / this.getH(),
					this.getVo().getZ());
			points.add(pw3);
			IPoint3d pw4 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY()
					- delta / this.getH(), this.getVo().getZ() + delta
					/ this.getO());
			points.add(pw4);
			IPoint3d pw5 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY()
					- delta / this.getH(), this.getVo().getZ() - delta
					/ this.getO());
			points.add(pw5);
			IPoint3d pw6 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY()
					- delta / this.getH(), this.getVo().getZ());
			points.add(pw6);

			ArrayList<Point> pointsView = this.toLocal(points);

			Point p0 = pointsView.get(0);
			Point p1 = pointsView.get(1);
			Point p2 = pointsView.get(2);
			Point p3 = pointsView.get(3);
			Point p4 = pointsView.get(4);
			Point p5 = pointsView.get(5);
			Point p6 = pointsView.get(6);

			g2.rotate(this.getAngle(), p1.x, p1.y);

			int[] x1 = { p1.x, p2.x, p4.x };
			int[] y1 = { p1.y, p2.y, p4.y };
			int[] x2 = { p1.x, p4.x, p3.x };
			int[] y2 = { p1.y, p4.y, p3.y };
			int[] x3 = { p1.x, p3.x, p5.x };
			int[] y3 = { p1.y, p3.y, p5.y };
			int[] x4 = { p1.x, p5.x, p2.x };
			int[] y4 = { p1.y, p5.y, p2.y };
			int[] x5 = { p2.x, p4.x, p3.x, p5.x };
			int[] y5 = { p2.y, p4.y, p3.y, p5.y };
			Shape s1 = new Polygon(x1, y1, 3);
			Shape s2 = new Polygon(x2, y2, 3);
			Shape s3 = new Polygon(x3, y3, 3);
			Shape s4 = new Polygon(x4, y4, 3);
			Shape s5 = new Polygon(x5, y5, 4);

			Color temp = g2.getColor();
			Color green = new Color(this.getLoadColor().getRed() / 255f, this
					.getLoadColor().getGreen() / 255f, this.getLoadColor()
					.getBlue() / 255f, 0.4f);
			g2.setColor(green);
			g2.fill(s1);
			g2.fill(s2);
			g2.fill(s3);
			g2.fill(s4);
			g2.fill(s5);

			g2.setColor(this.getLoadColor());
			g2.setStroke(new BasicStroke((float) 1.0, BasicStroke.CAP_ROUND,
					BasicStroke.JOIN_ROUND));

			g2.drawLine(p0.x, p0.y, p6.x, p6.y);
			g2.drawLine(p1.x, p1.y, p2.x, p2.y);
			g2.drawLine(p1.x, p1.y, p3.x, p3.y);
			g2.drawLine(p1.x, p1.y, p4.x, p4.y);
			g2.drawLine(p1.x, p1.y, p5.x, p5.y);
			g2.drawLine(p4.x, p4.y, p2.x, p2.y);
			g2.drawLine(p2.x, p2.y, p5.x, p5.y);
			g2.drawLine(p5.x, p5.y, p3.x, p3.y);
			g2.drawLine(p3.x, p3.y, p4.x, p4.y);

			g2.setColor(temp);

			g2.rotate(-this.getAngle(), p1.x, p1.y);

			if (this.isLabelOn()) {
				drawLabel(g2, p0);
			}
		}

		/** {@inheritDoc} */
		@Override
		public Rectangle getBounds() {
			return null;
		}

	}

	/**
	 * Inner class FZ.
	 */
	public static class FZ extends NodalLoadDraw {

		/**
		 * Constructor.
		 * 
		 * @param vo vo
		 * @param view view
		 * @param represents represents
		 */
		public FZ(IPoint3d vo, IView view, Object represents) {
			this.setVo(vo);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public Vector<Object> getShapes() {
			return null;
		}

		/** {@inheritDoc} */
		@Override
		public void draw(Graphics2D g2) {
			// compute the delta value
			IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
			Point auxView = this.getView().getDrawingArea().getViewPoint(
					aux.getX(), aux.getY());
			Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
			IPoint3d aux2 = new IPoint3d(this.getView().getDrawingArea()
					.getWorldPoint(auxView2));
			double delta = this.getN() * aux2.distance(aux);

			ArrayList<IPoint3d> points = new ArrayList<IPoint3d>(6);
			IPoint3d pw0 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY(), this.getVo().getZ() - delta * this.getScale()
					* this.getL());
			points.add(pw0);
			IPoint3d pw1 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY(), this.getVo().getZ());
			points.add(pw1);
			IPoint3d pw2 = new IPoint3d(this.getVo().getX() + delta
					/ this.getO(), this.getVo().getY(), this.getVo().getZ()
					- delta / this.getH());
			points.add(pw2);
			IPoint3d pw3 = new IPoint3d(this.getVo().getX() - delta
					/ this.getO(), this.getVo().getY(), this.getVo().getZ()
					- delta / this.getH());
			points.add(pw3);
			IPoint3d pw4 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY()
					+ delta / this.getO(), this.getVo().getZ() - delta
					/ this.getH());
			points.add(pw4);
			IPoint3d pw5 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY()
					- delta / this.getO(), this.getVo().getZ() - delta
					/ this.getH());
			points.add(pw5);
			IPoint3d pw6 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY(), this.getVo().getZ() - delta / this.getH());
			points.add(pw6);

			ArrayList<Point> pointsView = this.toLocal(points);

			Point p0 = pointsView.get(0);
			Point p1 = pointsView.get(1);
			Point p2 = pointsView.get(2);
			Point p3 = pointsView.get(3);
			Point p4 = pointsView.get(4);
			Point p5 = pointsView.get(5);
			Point p6 = pointsView.get(6);

			g2.rotate(this.getAngle(), p1.x, p1.y);

			int[] x1 = { p1.x, p2.x, p4.x };
			int[] y1 = { p1.y, p2.y, p4.y };
			int[] x2 = { p1.x, p4.x, p3.x };
			int[] y2 = { p1.y, p4.y, p3.y };
			int[] x3 = { p1.x, p3.x, p5.x };
			int[] y3 = { p1.y, p3.y, p5.y };
			int[] x4 = { p1.x, p5.x, p2.x };
			int[] y4 = { p1.y, p5.y, p2.y };
			int[] x5 = { p2.x, p4.x, p3.x, p5.x };
			int[] y5 = { p2.y, p4.y, p3.y, p5.y };
			Shape s1 = new Polygon(x1, y1, 3);
			Shape s2 = new Polygon(x2, y2, 3);
			Shape s3 = new Polygon(x3, y3, 3);
			Shape s4 = new Polygon(x4, y4, 3);
			Shape s5 = new Polygon(x5, y5, 4);

			Color temp = g2.getColor();
			Color green = new Color(this.getLoadColor().getRed() / 255f, this
					.getLoadColor().getGreen() / 255f, this.getLoadColor()
					.getBlue() / 255f, 0.4f);
			g2.setColor(green);
			g2.fill(s1);
			g2.fill(s2);
			g2.fill(s3);
			g2.fill(s4);
			g2.fill(s5);

			g2.setColor(this.getLoadColor());
			g2.setStroke(new BasicStroke((float) 1.0, BasicStroke.CAP_ROUND,
					BasicStroke.JOIN_ROUND));

			g2.drawLine(p0.x, p0.y, p6.x, p6.y);
			g2.drawLine(p1.x, p1.y, p2.x, p2.y);
			g2.drawLine(p1.x, p1.y, p3.x, p3.y);
			g2.drawLine(p1.x, p1.y, p4.x, p4.y);
			g2.drawLine(p1.x, p1.y, p5.x, p5.y);
			g2.drawLine(p4.x, p4.y, p2.x, p2.y);
			g2.drawLine(p2.x, p2.y, p5.x, p5.y);
			g2.drawLine(p5.x, p5.y, p3.x, p3.y);
			g2.drawLine(p3.x, p3.y, p4.x, p4.y);

			g2.setColor(temp);

			g2.rotate(-this.getAngle(), p1.x, p1.y);

			if (this.isLabelOn()) {
				drawLabel(g2, p0);
			}
		}

		/** {@inheritDoc} */
		@Override
		public Rectangle getBounds() {
			return null;
		}

	}

	/**
	 * Inner class MX.
	 */
	public static class MX extends NodalLoadDraw {

		/**
		 * Constructor.
		 * 
		 * @param vo vo
		 * @param view view
		 * @param represents represents
		 */
		public MX(IPoint3d vo, IView view, Object represents) {
			this.setVo(vo);
			this.setView(view);
			// this.rotationMatrix = new IMatrix(3,3);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public Vector<Object> getShapes() {
			return null;
		}

		/** {@inheritDoc} */
		@Override
		public void draw(Graphics2D g2) {
			// compute the delta value
			IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
			Point auxView = this.getView().getDrawingArea().getViewPoint(
					aux.getX(), aux.getY());
			Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
			IPoint3d aux2 = new IPoint3d(this.getView().getDrawingArea()
					.getWorldPoint(auxView2));
			double delta = this.getN() * aux2.distance(aux);

			ArrayList<IPoint3d> points = new ArrayList<IPoint3d>(6);
			IPoint3d pw0 = new IPoint3d(this.getVo().getX() - delta
					* this.getScale() * this.getL(), this.getVo().getY(), this
					.getVo().getZ());
			points.add(pw0);
			IPoint3d pw1 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY(), this.getVo().getZ());
			points.add(pw1);
			IPoint3d pw2 = new IPoint3d(this.getVo().getX() - delta
					/ this.getH(), this.getVo().getY() + delta / this.getO(),
					this.getVo().getZ());
			points.add(pw2);
			IPoint3d pw3 = new IPoint3d(this.getVo().getX() - delta
					/ this.getH(), this.getVo().getY() - delta / this.getO(),
					this.getVo().getZ());
			points.add(pw3);
			IPoint3d pw4 = new IPoint3d(this.getVo().getX() - delta
					/ this.getH(), this.getVo().getY(), this.getVo().getZ()
					+ delta / this.getO());
			points.add(pw4);
			IPoint3d pw5 = new IPoint3d(this.getVo().getX() - delta
					/ this.getH(), this.getVo().getY(), this.getVo().getZ()
					- delta / this.getO());
			points.add(pw5);
			IPoint3d pw6 = new IPoint3d(this.getVo().getX() - delta
					/ this.getH(), this.getVo().getY(), this.getVo().getZ());
			points.add(pw6);
			IPoint3d pw7 = new IPoint3d(this.getVo().getX() - 2 * delta
					/ this.getH(), this.getVo().getY() + delta / this.getO(),
					this.getVo().getZ());
			points.add(pw7);
			IPoint3d pw8 = new IPoint3d(this.getVo().getX() - 2 * delta
					/ this.getH(), this.getVo().getY() - delta / this.getO(),
					this.getVo().getZ());
			points.add(pw8);
			IPoint3d pw9 = new IPoint3d(this.getVo().getX() - 2 * delta
					/ this.getH(), this.getVo().getY(), this.getVo().getZ()
					+ delta / this.getO());
			points.add(pw9);
			IPoint3d pw10 = new IPoint3d(this.getVo().getX() - 2 * delta
					/ this.getH(), this.getVo().getY(), this.getVo().getZ()
					- delta / this.getO());
			points.add(pw10);
			IPoint3d pw11 = new IPoint3d(this.getVo().getX() - 2 * delta
					/ this.getH(), this.getVo().getY(), this.getVo().getZ());
			points.add(pw11);

			ArrayList<Point> pointsView = this.toLocal(points);

			Point p0 = pointsView.get(0);
			Point p1 = pointsView.get(1);
			Point p2 = pointsView.get(2);
			Point p3 = pointsView.get(3);
			Point p4 = pointsView.get(4);
			Point p5 = pointsView.get(5);
			Point p6 = pointsView.get(6);
			Point p7 = pointsView.get(7);
			Point p8 = pointsView.get(8);
			Point p9 = pointsView.get(9);
			Point p10 = pointsView.get(10);
			Point p11 = pointsView.get(11);

			g2.rotate(this.getAngle(), p1.x, p1.y);

			int[] x1 = { p1.x, p2.x, p4.x };
			int[] y1 = { p1.y, p2.y, p4.y };
			int[] x2 = { p1.x, p4.x, p3.x };
			int[] y2 = { p1.y, p4.y, p3.y };
			int[] x3 = { p1.x, p3.x, p5.x };
			int[] y3 = { p1.y, p3.y, p5.y };
			int[] x4 = { p1.x, p5.x, p2.x };
			int[] y4 = { p1.y, p5.y, p2.y };
			int[] x5 = { p6.x, p7.x, p9.x };
			int[] y5 = { p6.y, p7.y, p9.y };
			int[] x6 = { p6.x, p9.x, p8.x };
			int[] y6 = { p6.y, p9.y, p8.y };
			int[] x7 = { p6.x, p8.x, p10.x };
			int[] y7 = { p6.y, p8.y, p10.y };
			int[] x8 = { p6.x, p10.x, p7.x };
			int[] y8 = { p6.y, p10.y, p7.y };
			int[] xb1 = { p2.x, p4.x, p3.x, p5.x };
			int[] yb1 = { p2.y, p4.y, p3.y, p5.y };
			int[] xb2 = { p7.x, p9.x, p8.x, p10.x };
			int[] yb2 = { p7.y, p9.y, p8.y, p10.y };

			Shape s1 = new Polygon(x1, y1, 3);
			Shape s2 = new Polygon(x2, y2, 3);
			Shape s3 = new Polygon(x3, y3, 3);
			Shape s4 = new Polygon(x4, y4, 3);
			Shape s5 = new Polygon(x5, y5, 3);
			Shape s6 = new Polygon(x6, y6, 3);
			Shape s7 = new Polygon(x7, y7, 3);
			Shape s8 = new Polygon(x8, y8, 3);
			Shape sb1 = new Polygon(xb1, yb1, 4);
			Shape sb2 = new Polygon(xb2, yb2, 4);

			Color temp = g2.getColor();
			Color green = new Color(this.getLoadColor().getRed() / 255f, this
					.getLoadColor().getGreen() / 255f, this.getLoadColor()
					.getBlue() / 255f, 0.4f);
			g2.setColor(green);
			g2.fill(s1);
			g2.fill(s2);
			g2.fill(s3);
			g2.fill(s4);
			g2.fill(s5);
			g2.fill(s6);
			g2.fill(s7);
			g2.fill(s8);
			g2.fill(sb1);
			g2.fill(sb2);

			g2.setColor(this.getLoadColor());
			g2.setStroke(new BasicStroke((float) 1.0, BasicStroke.CAP_ROUND,
					BasicStroke.JOIN_ROUND));

			g2.drawLine(p0.x, p0.y, p11.x, p11.y);
			g2.drawLine(p1.x, p1.y, p2.x, p2.y);
			g2.drawLine(p1.x, p1.y, p3.x, p3.y);
			g2.drawLine(p1.x, p1.y, p4.x, p4.y);
			g2.drawLine(p1.x, p1.y, p5.x, p5.y);
			g2.drawLine(p4.x, p4.y, p2.x, p2.y);
			g2.drawLine(p2.x, p2.y, p5.x, p5.y);
			g2.drawLine(p5.x, p5.y, p3.x, p3.y);
			g2.drawLine(p3.x, p3.y, p4.x, p4.y);
			g2.drawLine(p6.x, p6.y, p7.x, p7.y);
			g2.drawLine(p6.x, p6.y, p8.x, p8.y);
			g2.drawLine(p6.x, p6.y, p9.x, p9.y);
			g2.drawLine(p6.x, p6.y, p10.x, p10.y);
			g2.drawLine(p9.x, p9.y, p7.x, p7.y);
			g2.drawLine(p7.x, p7.y, p10.x, p10.y);
			g2.drawLine(p10.x, p10.y, p8.x, p8.y);
			g2.drawLine(p8.x, p8.y, p9.x, p9.y);

			g2.setColor(temp);

			g2.rotate(-this.getAngle(), p1.x, p1.y);

			if (this.isLabelOn()) {
				drawLabel(g2, p0);
			}
		}

		/** {@inheritDoc} */
		@Override
		public Rectangle getBounds() {
			return null;
		}

	}

	/**
	 * Inner class MY.
	 */
	public static class MY extends NodalLoadDraw {

		/**
		 * Constructor.
		 * 
		 * @param vo vo
		 * @param view view
		 * @param represents represents
		 */
		public MY(IPoint3d vo, IView view, Object represents) {
			this.setVo(vo);
			this.setView(view);
			// this.rotationMatrix = new IMatrix(3,3);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public Vector<Object> getShapes() {
			return null;
		}

		/** {@inheritDoc} */
		@Override
		public void draw(Graphics2D g2) {
			// compute the delta value
			IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
			Point auxView = this.getView().getDrawingArea().getViewPoint(
					aux.getX(), aux.getY());
			Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
			IPoint3d aux2 = new IPoint3d(this.getView().getDrawingArea()
					.getWorldPoint(auxView2));
			double delta = this.getN() * aux2.distance(aux);

			ArrayList<IPoint3d> points = new ArrayList<IPoint3d>(6);
			IPoint3d pw0 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY()
					- delta * this.getScale() * this.getL(), this.getVo()
					.getZ());
			points.add(pw0);
			IPoint3d pw1 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY(), this.getVo().getZ());
			points.add(pw1);
			IPoint3d pw2 = new IPoint3d(this.getVo().getX() + delta
					/ this.getO(), this.getVo().getY() - delta / this.getH(),
					this.getVo().getZ());
			points.add(pw2);
			IPoint3d pw3 = new IPoint3d(this.getVo().getX() - delta
					/ this.getO(), this.getVo().getY() - delta / this.getH(),
					this.getVo().getZ());
			points.add(pw3);
			IPoint3d pw4 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY()
					- delta / this.getH(), this.getVo().getZ() + delta
					/ this.getO());
			points.add(pw4);
			IPoint3d pw5 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY()
					- delta / this.getH(), this.getVo().getZ() - delta
					/ this.getO());
			points.add(pw5);
			IPoint3d pw6 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY()
					- delta / this.getH(), this.getVo().getZ());
			points.add(pw6);
			IPoint3d pw7 = new IPoint3d(this.getVo().getX() + delta
					/ this.getO(), this.getVo().getY() - 2 * delta
					/ this.getH(), this.getVo().getZ());
			points.add(pw7);
			IPoint3d pw8 = new IPoint3d(this.getVo().getX() - delta
					/ this.getO(), this.getVo().getY() - 2 * delta
					/ this.getH(), this.getVo().getZ());
			points.add(pw8);
			IPoint3d pw9 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY()
					- 2 * delta / this.getH(), this.getVo().getZ() + delta
					/ this.getO());
			points.add(pw9);
			IPoint3d pw10 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY()
					- 2 * delta / this.getH(), this.getVo().getZ() - delta
					/ this.getO());
			points.add(pw10);
			IPoint3d pw11 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY()
					- 2 * delta / this.getH(), this.getVo().getZ());
			points.add(pw11);

			ArrayList<Point> pointsView = this.toLocal(points);

			Point p0 = pointsView.get(0);
			Point p1 = pointsView.get(1);
			Point p2 = pointsView.get(2);
			Point p3 = pointsView.get(3);
			Point p4 = pointsView.get(4);
			Point p5 = pointsView.get(5);
			Point p6 = pointsView.get(6);
			Point p7 = pointsView.get(7);
			Point p8 = pointsView.get(8);
			Point p9 = pointsView.get(9);
			Point p10 = pointsView.get(10);
			Point p11 = pointsView.get(11);

			g2.rotate(this.getAngle(), p1.x, p1.y);

			int[] x1 = { p1.x, p2.x, p4.x };
			int[] y1 = { p1.y, p2.y, p4.y };
			int[] x2 = { p1.x, p4.x, p3.x };
			int[] y2 = { p1.y, p4.y, p3.y };
			int[] x3 = { p1.x, p3.x, p5.x };
			int[] y3 = { p1.y, p3.y, p5.y };
			int[] x4 = { p1.x, p5.x, p2.x };
			int[] y4 = { p1.y, p5.y, p2.y };
			int[] x5 = { p6.x, p7.x, p9.x };
			int[] y5 = { p6.y, p7.y, p9.y };
			int[] x6 = { p6.x, p9.x, p8.x };
			int[] y6 = { p6.y, p9.y, p8.y };
			int[] x7 = { p6.x, p8.x, p10.x };
			int[] y7 = { p6.y, p8.y, p10.y };
			int[] x8 = { p6.x, p10.x, p7.x };
			int[] y8 = { p6.y, p10.y, p7.y };
			int[] xb1 = { p2.x, p4.x, p3.x, p5.x };
			int[] yb1 = { p2.y, p4.y, p3.y, p5.y };
			int[] xb2 = { p7.x, p9.x, p8.x, p10.x };
			int[] yb2 = { p7.y, p9.y, p8.y, p10.y };

			Shape s1 = new Polygon(x1, y1, 3);
			Shape s2 = new Polygon(x2, y2, 3);
			Shape s3 = new Polygon(x3, y3, 3);
			Shape s4 = new Polygon(x4, y4, 3);
			Shape s5 = new Polygon(x5, y5, 3);
			Shape s6 = new Polygon(x6, y6, 3);
			Shape s7 = new Polygon(x7, y7, 3);
			Shape s8 = new Polygon(x8, y8, 3);
			Shape sb1 = new Polygon(xb1, yb1, 4);
			Shape sb2 = new Polygon(xb2, yb2, 4);

			Color temp = g2.getColor();
			Color green = new Color(this.getLoadColor().getRed() / 255f, this
					.getLoadColor().getGreen() / 255f, this.getLoadColor()
					.getBlue() / 255f, 0.4f);
			g2.setColor(green);
			g2.fill(s1);
			g2.fill(s2);
			g2.fill(s3);
			g2.fill(s4);
			g2.fill(s5);
			g2.fill(s6);
			g2.fill(s7);
			g2.fill(s8);
			g2.fill(sb1);
			g2.fill(sb2);

			g2.setColor(this.getLoadColor());
			g2.setStroke(new BasicStroke((float) 1.0, BasicStroke.CAP_ROUND,
					BasicStroke.JOIN_ROUND));

			g2.drawLine(p0.x, p0.y, p11.x, p11.y);
			g2.drawLine(p1.x, p1.y, p2.x, p2.y);
			g2.drawLine(p1.x, p1.y, p3.x, p3.y);
			g2.drawLine(p1.x, p1.y, p4.x, p4.y);
			g2.drawLine(p1.x, p1.y, p5.x, p5.y);
			g2.drawLine(p4.x, p4.y, p2.x, p2.y);
			g2.drawLine(p2.x, p2.y, p5.x, p5.y);
			g2.drawLine(p5.x, p5.y, p3.x, p3.y);
			g2.drawLine(p3.x, p3.y, p4.x, p4.y);
			g2.drawLine(p6.x, p6.y, p7.x, p7.y);
			g2.drawLine(p6.x, p6.y, p8.x, p8.y);
			g2.drawLine(p6.x, p6.y, p9.x, p9.y);
			g2.drawLine(p6.x, p6.y, p10.x, p10.y);
			g2.drawLine(p9.x, p9.y, p7.x, p7.y);
			g2.drawLine(p7.x, p7.y, p10.x, p10.y);
			g2.drawLine(p10.x, p10.y, p8.x, p8.y);
			g2.drawLine(p8.x, p8.y, p9.x, p9.y);

			g2.setColor(temp);

			g2.rotate(-this.getAngle(), p1.x, p1.y);

			if (this.isLabelOn()) {
				drawLabel(g2, p0);
			}
		}

		/** {@inheritDoc} */
		@Override
		public Rectangle getBounds() {
			return null;
		}

	}

	/**
	 * Inner class MZ.
	 */
	public static class MZ extends NodalLoadDraw {

		/**
		 * Constructor.
		 * 
		 * @param vo vo
		 * @param view view
		 * @param represents represents
		 */
		public MZ(IPoint3d vo, IView view, Object represents) {
			this.setVo(vo);
			this.setView(view);
			this.setRepresents(represents);
		}

		/** {@inheritDoc} */
		@Override
		public Vector<Object> getShapes() {
			return null;
		}

		/** {@inheritDoc} */
		@Override
		public void draw(Graphics2D g2) {
			// compute the delta value
			IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
			Point auxView = this.getView().getDrawingArea().getViewPoint(
					aux.getX(), aux.getY());
			Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
			IPoint3d aux2 = new IPoint3d(this.getView().getDrawingArea()
					.getWorldPoint(auxView2));
			double delta = this.getN() * aux2.distance(aux);

			ArrayList<IPoint3d> points = new ArrayList<IPoint3d>(6);
			IPoint3d pw0 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY(), this.getVo().getZ() - delta * this.getScale()
					* this.getL());
			points.add(pw0);
			IPoint3d pw1 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY(), this.getVo().getZ());
			points.add(pw1);
			IPoint3d pw2 = new IPoint3d(this.getVo().getX() + delta
					/ this.getO(), this.getVo().getY(), this.getVo().getZ()
					- delta / this.getH());
			points.add(pw2);
			IPoint3d pw3 = new IPoint3d(this.getVo().getX() - delta
					/ this.getO(), this.getVo().getY(), this.getVo().getZ()
					- delta / this.getH());
			points.add(pw3);
			IPoint3d pw4 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY()
					+ delta / this.getO(), this.getVo().getZ() - delta
					/ this.getH());
			points.add(pw4);
			IPoint3d pw5 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY()
					- delta / this.getO(), this.getVo().getZ() - delta
					/ this.getH());
			points.add(pw5);
			IPoint3d pw6 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY(), this.getVo().getZ() - delta / this.getH());
			points.add(pw6);
			IPoint3d pw7 = new IPoint3d(this.getVo().getX() + delta
					/ this.getO(), this.getVo().getY(), this.getVo().getZ() - 2
					* delta / this.getH());
			points.add(pw7);
			IPoint3d pw8 = new IPoint3d(this.getVo().getX() - delta
					/ this.getO(), this.getVo().getY(), this.getVo().getZ() - 2
					* delta / this.getH());
			points.add(pw8);
			IPoint3d pw9 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY()
					+ delta / this.getO(), this.getVo().getZ() - 2 * delta
					/ this.getH());
			points.add(pw9);
			IPoint3d pw10 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY()
					- delta / this.getO(), this.getVo().getZ() - 2 * delta
					/ this.getH());
			points.add(pw10);
			IPoint3d pw11 = new IPoint3d(this.getVo().getX(), this.getVo()
					.getY(), this.getVo().getZ() - 2 * delta / this.getH());
			points.add(pw11);

			ArrayList<Point> pointsView = this.toLocal(points);

			Point p0 = pointsView.get(0);
			Point p1 = pointsView.get(1);
			Point p2 = pointsView.get(2);
			Point p3 = pointsView.get(3);
			Point p4 = pointsView.get(4);
			Point p5 = pointsView.get(5);
			Point p6 = pointsView.get(6);
			Point p7 = pointsView.get(7);
			Point p8 = pointsView.get(8);
			Point p9 = pointsView.get(9);
			Point p10 = pointsView.get(10);
			Point p11 = pointsView.get(11);

			g2.rotate(this.getAngle(), p1.x, p1.y);

			int[] x1 = { p1.x, p2.x, p4.x };
			int[] y1 = { p1.y, p2.y, p4.y };
			int[] x2 = { p1.x, p4.x, p3.x };
			int[] y2 = { p1.y, p4.y, p3.y };
			int[] x3 = { p1.x, p3.x, p5.x };
			int[] y3 = { p1.y, p3.y, p5.y };
			int[] x4 = { p1.x, p5.x, p2.x };
			int[] y4 = { p1.y, p5.y, p2.y };
			int[] x5 = { p6.x, p7.x, p9.x };
			int[] y5 = { p6.y, p7.y, p9.y };
			int[] x6 = { p6.x, p9.x, p8.x };
			int[] y6 = { p6.y, p9.y, p8.y };
			int[] x7 = { p6.x, p8.x, p10.x };
			int[] y7 = { p6.y, p8.y, p10.y };
			int[] x8 = { p6.x, p10.x, p7.x };
			int[] y8 = { p6.y, p10.y, p7.y };
			int[] xb1 = { p2.x, p4.x, p3.x, p5.x };
			int[] yb1 = { p2.y, p4.y, p3.y, p5.y };
			int[] xb2 = { p7.x, p9.x, p8.x, p10.x };
			int[] yb2 = { p7.y, p9.y, p8.y, p10.y };

			Shape s1 = new Polygon(x1, y1, 3);
			Shape s2 = new Polygon(x2, y2, 3);
			Shape s3 = new Polygon(x3, y3, 3);
			Shape s4 = new Polygon(x4, y4, 3);
			Shape s5 = new Polygon(x5, y5, 3);
			Shape s6 = new Polygon(x6, y6, 3);
			Shape s7 = new Polygon(x7, y7, 3);
			Shape s8 = new Polygon(x8, y8, 3);
			Shape sb1 = new Polygon(xb1, yb1, 4);
			Shape sb2 = new Polygon(xb2, yb2, 4);

			Color temp = g2.getColor();
			Color green = new Color(this.getLoadColor().getRed() / 255f, this
					.getLoadColor().getGreen() / 255f, this.getLoadColor()
					.getBlue() / 255f, 0.4f);
			g2.setColor(green);
			g2.fill(s1);
			g2.fill(s2);
			g2.fill(s3);
			g2.fill(s4);
			g2.fill(s5);
			g2.fill(s6);
			g2.fill(s7);
			g2.fill(s8);
			g2.fill(sb1);
			g2.fill(sb2);

			g2.setColor(this.getLoadColor());
			g2.setStroke(new BasicStroke((float) 1.0, BasicStroke.CAP_ROUND,
					BasicStroke.JOIN_ROUND));

			g2.drawLine(p0.x, p0.y, p11.x, p11.y);
			g2.drawLine(p1.x, p1.y, p2.x, p2.y);
			g2.drawLine(p1.x, p1.y, p3.x, p3.y);
			g2.drawLine(p1.x, p1.y, p4.x, p4.y);
			g2.drawLine(p1.x, p1.y, p5.x, p5.y);
			g2.drawLine(p4.x, p4.y, p2.x, p2.y);
			g2.drawLine(p2.x, p2.y, p5.x, p5.y);
			g2.drawLine(p5.x, p5.y, p3.x, p3.y);
			g2.drawLine(p3.x, p3.y, p4.x, p4.y);
			g2.drawLine(p6.x, p6.y, p7.x, p7.y);
			g2.drawLine(p6.x, p6.y, p8.x, p8.y);
			g2.drawLine(p6.x, p6.y, p9.x, p9.y);
			g2.drawLine(p6.x, p6.y, p10.x, p10.y);
			g2.drawLine(p9.x, p9.y, p7.x, p7.y);
			g2.drawLine(p7.x, p7.y, p10.x, p10.y);
			g2.drawLine(p10.x, p10.y, p8.x, p8.y);
			g2.drawLine(p8.x, p8.y, p9.x, p9.y);

			g2.setColor(temp);

			g2.rotate(-this.getAngle(), p1.x, p1.y);

			if (this.isLabelOn()) {
				drawLabel(g2, p0);
			}
		}

		/** {@inheritDoc} */
		@Override
		public Rectangle getBounds() {
			return null;
		}

	}

	/**
	 * Returns load color.
	 * 
	 * @return load color
	 */
	public Color getLoadColor() {
		return loadColor;
	}

	/**
	 * Sets load color.
	 * 
	 * @param loadColor load color
	 */
	public void setLoadColor(Color loadColor) {
		this.loadColor = loadColor;
	}

//	/**
//	 * Drawing the label.
//	 * @param g2 The Graphics
//	 */
//	protected void drawLabel(Graphics2D g2) {
//		Point pLabel = this.transform(vo);
//		int x = pLabel.x;
//		int y = pLabel.y;
//		int xc, yc;
//
//		g2.setColor(this.getLoadColor());
//		g2.setFont(new Font(this.getLabelFont(), this.getLabelStyle(), this.getLabelSize()));
//		
//		if (this.getAngle() == 0) {
//			FontMetrics metrics = g2.getFontMetrics();
//			int txtWidth = metrics.stringWidth(this.getLabel());
//			xc = x - (17 + txtWidth);
//			yc = y - 3;
//		} else {
//			xc = x + 17;
//			yc = y - 3;
//		}
//		
//		AffineTransform saved = g2.getTransform();
//		AffineTransform rotate = AffineTransform.getRotateInstance(this.getLabelAngle() * -1, x, y);
//		g2.transform(rotate);
//		g2.drawString(this.getLabel(), xc, yc);
//		g2.setTransform(saved);
//		
//		if (this.isCoordsOn()) {
//			NumberFormat nf = NumberFormat.getNumberInstance(Locale.UK);
//			nf.setMaximumFractionDigits(2);
//			nf.setMinimumFractionDigits(2);
//			String coords = " (" + nf.format(vo.getX()) + "," + nf.format(vo.getY()) + "," + nf.format(vo.getZ()) + ")";
//			FontMetrics metrics = g2.getFontMetrics();
//			int txtWidth = metrics.stringWidth(coords);
//			int xc2 = x - (txtWidth / 2);
//			int yc2 = y + 15;
//			g2.setFont(new Font(this.getLabelFont(), this.getLabelStyle(), this.getCoordsSize()));
//			g2.drawString(coords, xc2, yc2);
//		}
//	}
	
	
	/**
	 * Drawing the label.
	 * @param g2 The Graphics.
	 * @param p0 The point.
	 */
	protected void drawLabel(Graphics2D g2, Point p0) {
		int x = p0.x;
		int y = p0.y;
		int xc, yc;

		g2.setColor(this.getLabelColor());
		g2.setFont(new Font(this.getLabelFont(), this.getLabelStyle(), this
				.getLabelSize()));

		if (this.getAngle() == 0) {
			FontMetrics metrics = g2.getFontMetrics();
			int txtWidth = metrics.stringWidth(this.getLabel());
			xc = x - (17 + txtWidth);
			yc = y - 3;
		} else {
			xc = x + 17;
			yc = y - 3;
		}

		AffineTransform saved = g2.getTransform();
		AffineTransform rotate = AffineTransform.getRotateInstance(this
				.getLabelAngle()
				* -1, x, y);
		g2.transform(rotate);
		g2.drawString(this.getLabel(), xc, yc);
		g2.setTransform(saved);

		if (this.isCoordsOn()) {
			NumberFormat nf = NumberFormat.getNumberInstance(Locale.UK);
			nf.setMaximumFractionDigits(2);
			nf.setMinimumFractionDigits(2);
			String coords = " (" + nf.format(vo.getX()) + ","
					+ nf.format(vo.getY()) + "," + nf.format(vo.getZ()) + ")";
			FontMetrics metrics = g2.getFontMetrics();
			int txtWidth = metrics.stringWidth(coords);
			int xc2 = x - (txtWidth / 2);
			int yc2 = y + 15;
			g2.setFont(new Font(this.getLabelFont(), this.getLabelStyle(), this
					.getCoordsSize()));
			g2.drawString(coords, xc2, yc2);
		}
	}

	/** {@inheritDoc} */
	@Override
	public double getScale() {
		return scale;
	}

	/** {@inheritDoc} */
	@Override
	public void setScale(double scale) {
		this.scale = scale;
	}

	/**
	 * Translates.
	 * 
	 * @param p p
	 * @return translated point
	 */
	protected IPoint3d translate(IPoint3d p) {
		IPoint3d pt = new IPoint3d(p.getX() - this.vo.getX(), p.getY()
				- this.vo.getY(), p.getZ() - this.vo.getZ());
		return pt;
	}

	/**
	 * Translates back.
	 * 
	 * @param p p
	 * @return back translated point
	 */
	protected IPoint3d translateBack(IPoint3d p) {
		IPoint3d pt = new IPoint3d(p.getX() + this.vo.getX(), p.getY()
				+ this.vo.getY(), p.getZ() + this.vo.getZ());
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
			p = translate(p);
			p = rotate(p);
			p = translateBack(p);
			pointsView.add(this.transform(p));
		}
		return pointsView;
	}

	/**
	 * Returns angles.
	 * 
	 * @return angles
	 */
	public double[] getAngles() {
		return angles;
	}

	/**
	 * Sets angles.
	 * 
	 * @param angles angles
	 */
	public void setAngles(double[] angles) {
		this.angles = angles;
	}

	/**
	 * @return the vo
	 */
	public IPoint3d getVo() {
		return vo;
	}

	/**
	 * @param vo the vo to set
	 */
	public void setVo(IPoint3d vo) {
		this.vo = vo;
	}

	/**
	 * @return the h
	 */
	public double getH() {
		return h;
	}

	/**
	 * @param h the h to set
	 */
	public void setH(double h) {
		this.h = h;
	}

	/**
	 * @return the o
	 */
	public double getO() {
		return o;
	}

	/**
	 * @param o the o to set
	 */
	public void setO(double o) {
		this.o = o;
	}

	/**
	 * @return the n
	 */
	public double getN() {
		return n;
	}

	/**
	 * @param n the n to set
	 */
	public void setN(double n) {
		this.n = n;
	}

	/**
	 * @return the l
	 */
	public double getL() {
		return l;
	}

	/**
	 * @param l the l to set
	 */
	public void setL(double l) {
		this.l = l;
	}

	/**
	 * @return the labelAngle
	 */
	public double getLabelAngle() {
		return labelAngle;
	}

	/**
	 * @param labelAngle the labelAngle to set
	 */
	public void setLabelAngle(double labelAngle) {
		this.labelAngle = labelAngle;
	}
}
