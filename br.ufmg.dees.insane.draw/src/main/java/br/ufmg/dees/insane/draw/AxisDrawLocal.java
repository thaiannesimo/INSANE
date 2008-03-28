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
import java.util.Iterator;
import java.util.Vector;

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Flavio Fonseca, Roque Pitangueira
 * @since June 2004
 */
public class AxisDrawLocal extends Draw {

	private String label1 = "";
	private String label2 = "";
	private String label3 = "";
	private final IPoint3d vo;

	/**
	 * Constructor.
	 * @param vo vo
	 * @param view view
	 * @param represents represents
	 */
	public AxisDrawLocal(IPoint3d vo, IView view, Object represents) {
		this.vo = vo;
		this.setView(view);
		this.setRepresents(represents);
	}

	/**
	 * Sets label1.
	 * @param label label
	 */
	public void setLabel1(String label) {
		this.label1 = label;
	}

	/**
	 * Returns label1.
	 * @return label1
	 */
	public String getLabel1() {
		return label1;
	}

	/**
	 * Sets label2.
	 * @param label label
	 */
	public void setLabel2(String label) {
		this.label2 = label;
	}

	/**
	 * Returns label2.
	 * @return label2
	 */
	public String getLabel2() {
		return label2;
	}
	
	/** {@inheritDoc} */
	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if ((obj == null) || (obj.getClass() != this.getClass())) {
			return false;
		}
		AxisDrawLocal d = (AxisDrawLocal) obj;
		
		if (d.getLabel1().equals(this.getLabel1())) {
			return true;
		}
		if (d.getLabel2().equals(this.getLabel2())) {
			return true;
		}
		if (d.getLabel3().equals(this.getLabel3())) {
			return true;
		}
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public int hashCode() {
		int hash = 6;
		hash = 20 * hash + (int) this.getLocation().getX();
		hash = 20 * hash + (int) this.getLocation().getY();
		hash = 20 * hash + (int) this.getSize().getHeight();
		hash = 20 * hash + (int) this.getSize().getWidth();
		hash = 20 * hash + (int) this.getAngle();

		return hash;
	}
	
	/** {@inheritDoc} */
	@Override
	public Vector<Object> getShapes() {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g) {
		// computing delta value;
		IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
		Point auxView = this.getView().getDrawingArea().getViewPoint(aux.getX(), aux.getY());
		Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
		IPoint3d aux2 = new IPoint3d(this.getView().getDrawingArea().getWorldPoint(auxView2));
		double delta = aux2.distance(aux);

		IPoint3d vb = vo;
		ArrayList<IPoint3d> points = new ArrayList<IPoint3d>(6);
		ArrayList<Point> viewPoints = new ArrayList<Point>(6);

		// Drawing Local X axis
		IPoint3d p0 = new IPoint3d(vb.getX(), vb.getY(), vb.getZ());
		points.add(p0);
		IPoint3d p1 = new IPoint3d(vb.getX() + 2 * delta - delta / 3, vb.getY() - delta / 10, vb.getZ());
		points.add(p1);
		IPoint3d p2 = new IPoint3d(vb.getX() + 2 * delta - delta / 3, vb.getY() + delta / 10, vb.getZ());
		points.add(p2);
		IPoint3d p3 = new IPoint3d(vb.getX() + 2 * delta - delta / 3, vb.getY(), vb.getZ() - delta / 10);
		points.add(p3);
		IPoint3d p4 = new IPoint3d(vb.getX() + 2 * delta - delta / 3, vb.getY(), vb.getZ() + delta / 10);
		points.add(p4);
		IPoint3d p5 = new IPoint3d(vb.getX() + 2 * delta, vb.getY(), vb.getZ());
		points.add(p5);

		Iterator<IPoint3d> it = points.iterator();
		while (it.hasNext()) {
			IPoint3d p3d = it.next();
			Point pd = this.transform(p3d);
			viewPoints.add(pd);
		}
		g.setStroke(new BasicStroke((float) 2.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(new Color(0, 0, 255));
		g.drawLine(viewPoints.get(0).x, viewPoints.get(0).y, viewPoints.get(5).x, viewPoints.get(5).y);
		g.drawLine(viewPoints.get(5).x, viewPoints.get(5).y, viewPoints.get(4).x, viewPoints.get(4).y);
		g.drawLine(viewPoints.get(5).x, viewPoints.get(5).y, viewPoints.get(3).x, viewPoints.get(3).y);
		g.drawLine(viewPoints.get(5).x, viewPoints.get(5).y, viewPoints.get(2).x, viewPoints.get(2).y);
		g.drawLine(viewPoints.get(5).x, viewPoints.get(5).y, viewPoints.get(1).x, viewPoints.get(1).y);

		// Drawing local Y Axis
		points.clear();
		viewPoints.clear();
		p0 = new IPoint3d(vb.getX(), vb.getY(), vb.getZ());
		points.add(p0);
		p1 = new IPoint3d(vb.getX() - delta / 10, vb.getY() + 2 * delta - delta / 3, vb.getZ());
		points.add(p1);
		p2 = new IPoint3d(vb.getX() + delta / 10, vb.getY() + 2 * delta - delta / 3, vb.getZ());
		points.add(p2);
		p3 = new IPoint3d(vb.getX(), vb.getY() + 2 * delta - delta / 3, vb.getZ() - delta / 10);
		points.add(p3);
		p4 = new IPoint3d(vb.getX(), vb.getY() + 2 * delta - delta / 3, vb.getZ() + delta / 10);
		points.add(p4);
		p5 = new IPoint3d(vb.getX(), vb.getY() + 2 * delta, vb.getZ());
		points.add(p5);

		it = points.iterator();
		while (it.hasNext()) {
			IPoint3d p3d = it.next();
			Point pd = this.transform(p3d);
			viewPoints.add(pd);
		}
		g.setStroke(new BasicStroke((float) 2.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(new Color(255, 0, 0));
		g.drawLine(viewPoints.get(0).x, viewPoints.get(0).y, viewPoints.get(5).x, viewPoints.get(5).y);
		g.drawLine(viewPoints.get(5).x, viewPoints.get(5).y, viewPoints.get(4).x, viewPoints.get(4).y);
		g.drawLine(viewPoints.get(5).x, viewPoints.get(5).y, viewPoints.get(3).x, viewPoints.get(3).y);
		g.drawLine(viewPoints.get(5).x, viewPoints.get(5).y, viewPoints.get(2).x, viewPoints.get(2).y);
		g.drawLine(viewPoints.get(5).x, viewPoints.get(5).y, viewPoints.get(1).x, viewPoints.get(1).y);

		// Drawing Local z axis
		points.clear();
		viewPoints.clear();
		p0 = new IPoint3d(vb.getX(), vb.getY(), vb.getZ());
		points.add(p0);
		p1 = new IPoint3d(vb.getX() - delta / 10, vb.getY(), vb.getZ() + 2 * delta - delta / 3);
		points.add(p1);
		p2 = new IPoint3d(vb.getX() + delta / 10, vb.getY(), vb.getZ() + 2 * delta - delta / 3);
		points.add(p2);
		p3 = new IPoint3d(vb.getX(), vb.getY() + delta / 10, vb.getZ() + 2 * delta - delta / 3);
		points.add(p3);
		p4 = new IPoint3d(vb.getX(), vb.getY() - delta / 10, vb.getZ() + 2 * delta - delta / 3);
		points.add(p4);
		p5 = new IPoint3d(vb.getX(), vb.getY(), vb.getZ() + 2 * delta);
		points.add(p5);

		it = points.iterator();
		while (it.hasNext()) {
			IPoint3d p3d = it.next();
			Point pd = this.transform(p3d);
			viewPoints.add(pd);
		}
		g.setStroke(new BasicStroke((float) 2.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(new Color(0, 255, 0));
		g.drawLine(viewPoints.get(0).x, viewPoints.get(0).y, viewPoints.get(5).x, viewPoints.get(5).y);
		g.drawLine(viewPoints.get(5).x, viewPoints.get(5).y, viewPoints.get(4).x, viewPoints.get(4).y);
		g.drawLine(viewPoints.get(5).x, viewPoints.get(5).y, viewPoints.get(3).x, viewPoints.get(3).y);
		g.drawLine(viewPoints.get(5).x, viewPoints.get(5).y, viewPoints.get(2).x, viewPoints.get(2).y);
		g.drawLine(viewPoints.get(5).x, viewPoints.get(5).y, viewPoints.get(1).x, viewPoints.get(1).y);
	}

	/** {@inheritDoc} */
	@Override
	public Rectangle getBounds() {
		return null;
	}

	/**
	 * Returns label3.
	 * @return label3
	 */
	public String getLabel3() {
		return label3;
	}

	/**
	 * Sets label3.
	 * @param label3 label3
	 */
	public void setLabel3(String label3) {
		this.label3 = label3;
	}

}
