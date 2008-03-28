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

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Vector;

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.scalarFunction.IValue;

/**
 * @author Samuel Penna
 * @since October 2007
 * 
 * Changed at 11/01/2008 by Reginaldo (see draw.setLoadColor() )
 */
public class ElementLoadDraw extends Draw {

	private Color loadColor = Color.red;
	private IValue value;
	private ArrayList<Draw> drawList = new ArrayList<Draw>();
	private double[] angles = { 0, 0, 0 };

	/**
	 * Constructor.
	 * @param value value
	 * @param view view
	 */
	public ElementLoadDraw(IValue value, IView view) {
		this.value = value;
		this.setView(view);
		this.setRepresents(value);
	}

	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g) {

		String key = value.getLabel();
		double[] minMax = this.computeScaleFactor();

		if (key.equals("Dx")) {
			for (int i = 0; i < value.getPoints().size(); i++) {
				IPoint3d pnt = value.getPoints().get(i);
				NodalLoadDraw draw = new NodalLoadDraw.FX(pnt, this.getView(), pnt);
				draw.setLoadColor(this.getLoadColor());
				draw.setAngles(this.angles);
				if (Math.abs(value.getValues().get(i)) > 0.0000000001) {
					draw.setScale(Math.abs(value.getValues().get(i)) / minMax[1]);
					draw.setH(10);
					draw.setO(15);
					drawList.add(draw);
					if (value.getValues().get(i) > 0) {
						draw.setAngle(0);
					} else if (value.getValues().get(i) < 0) {
						draw.setAngle(Math.PI);
					}
					draw.draw(g);
				} else {
					MarkDraw pds = new MarkDraw(this.transform(pnt), "", 3, (byte) 1, (byte) 9);
					pds.setMarkColor((draw).getLoadColor());
					pds.draw(g);
				}
			}
		}
		if (key.equals("Dy")) {
			for (int i = 0; i < value.getPoints().size(); i++) {
				IPoint3d pnt = value.getPoints().get(i);
				NodalLoadDraw draw = new NodalLoadDraw.FY(pnt, this.getView(), pnt);
				draw.setLoadColor(this.getLoadColor());
				draw.setAngles(this.angles);
				if (Math.abs(value.getValues().get(i)) > 0.0000000001) {
					draw.setScale(Math.abs(value.getValues().get(i)) / minMax[1]);
					draw.setH(10);
					draw.setO(15);
					drawList.add(draw);
					if (value.getValues().get(i) > 0) {
						draw.setAngle(0);
					} else if (value.getValues().get(i) < 0) {
						draw.setAngle(Math.PI);
					}
					draw.draw(g);
				} else {
					MarkDraw pds = new MarkDraw(this.transform(pnt), "", 3, (byte) 1, (byte) 9);
					pds.setMarkColor((draw).getLoadColor());
					pds.draw(g);
				}
			}
		}
		if (key.equals("Dz")) {
			for (int i = 0; i < value.getPoints().size(); i++) {
				IPoint3d pnt = value.getPoints().get(i);
				NodalLoadDraw draw = new NodalLoadDraw.FZ(pnt, this.getView(), pnt);
				draw.setLoadColor(this.getLoadColor());
				draw.setAngles(this.angles);
				if (Math.abs(value.getValues().get(i)) > 0.0000000001) {
					draw.setH(10);
					draw.setO(15);
					draw.setScale(Math.abs(value.getValues().get(i)) / minMax[1]);
					drawList.add(draw);
					if (value.getValues().get(i) > 0) {
						draw.setAngle(0);
					} else if (value.getValues().get(i) < 0) {
						draw.setAngle(Math.PI);
					}
					draw.draw(g);
				} else {
					MarkDraw pds = new MarkDraw(this.transform(pnt), "", 3, (byte) 1, (byte) 9);
					pds.setMarkColor((draw).getLoadColor());
					pds.draw(g);
				}
			}
		}
		if (key.equals("Rx")) {
			for (int i = 0; i < value.getPoints().size(); i++) {
				IPoint3d pnt = value.getPoints().get(i);
				NodalLoadDraw draw = new NodalLoadDraw.MX(pnt, this.getView(), pnt);
				draw.setLoadColor(this.getLoadColor());
				draw.setAngles(this.angles);
				if (Math.abs(value.getValues().get(i)) > 0.0000000001) {
					draw.setH(10);
					draw.setO(15);
					draw.setScale(Math.abs(value.getValues().get(i)) / minMax[1]);
					drawList.add(draw);
					if (value.getValues().get(i) > 0) {
						draw.setAngle(0);
					} else if (value.getValues().get(i) < 0) {
						draw.setAngle(Math.PI);
					}
					draw.draw(g);
				} else {
					MarkDraw pds = new MarkDraw(this.transform(pnt), "", 3, (byte) 1, (byte) 9);
					pds.setMarkColor((draw).getLoadColor());
					pds.draw(g);
				}
			}
		}
		if (key.equals("Ry")) {
			for (int i = 0; i < value.getPoints().size(); i++) {
				IPoint3d pnt = value.getPoints().get(i);
				NodalLoadDraw draw = new NodalLoadDraw.MY(pnt, this.getView(), pnt);
				draw.setLoadColor(this.getLoadColor());
				draw.setAngles(this.angles);
				if (Math.abs(value.getValues().get(i)) > 0.0000000001) {
					draw.setH(10);
					draw.setO(15);
					draw.setScale(Math.abs(value.getValues().get(i)) / minMax[1]);
					drawList.add(draw);
					if (value.getValues().get(i) > 0) {
						draw.setAngle(0);
					} else if (value.getValues().get(i) < 0) {
						draw.setAngle(Math.PI);
					}
					draw.draw(g);
				} else {
					MarkDraw pds = new MarkDraw(this.transform(pnt), "", 3, (byte) 1, (byte) 9);
					pds.setMarkColor((draw).getLoadColor());
					pds.draw(g);
				}
			}
		}
		if (key.equals("Rz")) {
			for (int i = 0; i < value.getPoints().size(); i++) {
				IPoint3d pnt = value.getPoints().get(i);
				NodalLoadDraw draw = new NodalLoadDraw.MZ(pnt, this.getView(), pnt);
				draw.setLoadColor(this.getLoadColor());
				draw.setAngles(this.angles);
				if (Math.abs(value.getValues().get(i)) > 0.0000000001) {
					draw.setH(10);
					draw.setO(15);
					draw.setScale(Math.abs(value.getValues().get(i)) / minMax[1]);
					drawList.add(draw);
					if (value.getValues().get(i) > 0) {
						draw.setAngle(0);
					} else if (value.getValues().get(i) < 0) {
						draw.setAngle(Math.PI);
					}
					draw.draw(g);
				} else {
					MarkDraw pds = new MarkDraw(this.transform(pnt), "", 3, (byte) 1, (byte) 9);
					pds.setMarkColor((draw).getLoadColor());
					pds.draw(g);
				}
			}
		}

	}

	/**
	 * Computes scale factor.
	 * @return scale factor
	 */
	private double[] computeScaleFactor() {
		double min = Math.abs(value.getValues().get(0));
		double max = Math.abs(value.getValues().get(0));
		for (int i = 0; i < this.value.getValues().size(); i++) {
			double comp = this.value.getValues().get(i);
			if (Math.abs(comp) <= Math.abs(min)) {
				min = Math.abs(comp);
			}
			if (Math.abs(comp) >= Math.abs(max)) {
				max = Math.abs(comp);
			}
		}

		double[] result = { min, max };
		return result;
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

	/**
	 * Inner class PontualLoadDraw.
	 */
	public static class PontualLoadDraw extends ElementLoadDraw {

		/**
		 * Constructor.
		 * @param value value
		 * @param view view
		 */
		public PontualLoadDraw(IValue value, IView view) {
			super(value, view);
		}

		/** {@inheritDoc} */
		@Override
		public void draw(Graphics2D g) {
			String key = this.getValue().getLabel();

			if (key.equals("Dx")) {
				IPoint3d pnt = ((IValue.PontualValue) this.getValue()).getPoint();
				NodalLoadDraw draw = new NodalLoadDraw.FX(pnt, this.getView(), pnt);
				draw.setLoadColor(this.getLoadColor());
				draw.setAngles(this.getAngles());
				if (((IValue.PontualValue) this.getValue()).getValue() > 0) {
					draw.setAngle(0);
				} else if (((IValue.PontualValue) this.getValue()).getValue() < 0) {
					draw.setAngle(Math.PI);
				}
				draw.draw(g);
				return;
			}
			
			if (key.equals("Dy")) {
				IPoint3d pnt = ((IValue.PontualValue) this.getValue()).getPoint();
				NodalLoadDraw draw = new NodalLoadDraw.FY(pnt, this.getView(), pnt);
				draw.setLoadColor(this.getLoadColor());
				draw.setAngles(this.getAngles());
				if (((IValue.PontualValue) this.getValue()).getValue() > 0) {
					draw.setAngle(0);
				} else if (((IValue.PontualValue) this.getValue()).getValue() < 0) {
					draw.setAngle(Math.PI);
				}
				draw.draw(g);
				return;
			}
			
			if (key.equals("Dz")) {
				IPoint3d pnt = ((IValue.PontualValue) this.getValue()).getPoint();
				NodalLoadDraw draw = new NodalLoadDraw.FZ(pnt, this.getView(), pnt);
				draw.setLoadColor(this.getLoadColor());
				draw.setAngles(this.getAngles());
				if (((IValue.PontualValue) this.getValue()).getValue() > 0) {
					draw.setAngle(0);
				} else if (((IValue.PontualValue) this.getValue()).getValue() < 0) {
					draw.setAngle(Math.PI);
				}
				draw.draw(g);
				return;
			}
			
			if (key.equals("Rx")) {
				IPoint3d pnt = ((IValue.PontualValue) this.getValue()).getPoint();
				NodalLoadDraw draw = new NodalLoadDraw.MX(pnt, this.getView(), pnt);
				draw.setLoadColor(this.getLoadColor());
				draw.setAngles(this.getAngles());
				if (((IValue.PontualValue) this.getValue()).getValue() > 0) {
					draw.setAngle(0);
				} else if (((IValue.PontualValue) this.getValue()).getValue() < 0) {
					draw.setAngle(Math.PI);
				}
				draw.draw(g);
				return;
			}
			
			if (key.equals("Ry")) {
				IPoint3d pnt = ((IValue.PontualValue) this.getValue()).getPoint();
				NodalLoadDraw draw = new NodalLoadDraw.MY(pnt, this.getView(), pnt);
				draw.setLoadColor(this.getLoadColor());
				draw.setAngles(this.getAngles());
				if (((IValue.PontualValue) this.getValue()).getValue() > 0) {
					draw.setAngle(0);
				} else if (((IValue.PontualValue) this.getValue()).getValue() < 0) {
					draw.setAngle(Math.PI);
				}
				draw.draw(g);
				return;
			}
			
			if (key.equals("Rz")) {
				IPoint3d pnt = ((IValue.PontualValue) this.getValue()).getPoint();
				NodalLoadDraw draw = new NodalLoadDraw.MZ(pnt, this.getView(), pnt);
				draw.setLoadColor(this.getLoadColor());
				draw.setAngles(this.getAngles());
				if (((IValue.PontualValue) this.getValue()).getValue() > 0) {
					draw.setAngle(0);
				} else if (((IValue.PontualValue) this.getValue()).getValue() < 0) {
					draw.setAngle(Math.PI);
				}
				draw.draw(g);
				return;
			}
			
		}
	}

	/**
	 * @return the loadColor
	 */
	public Color getLoadColor() {
		return loadColor;
	}

	/**
	 * @param loadColor the loadColor to set
	 */
	public void setLoadColor(Color loadColor) {
		this.loadColor = loadColor;
	}

	/**
	 * @return the value
	 */
	public IValue getValue() {
		return value;
	}

	/**
	 * @param value the value to set
	 */
	public void setValue(IValue value) {
		this.value = value;
	}

	/**
	 * @return the drawList
	 */
	public ArrayList<Draw> getDrawList() {
		return drawList;
	}

	/**
	 * @param drawList the drawList to set
	 */
	public void setDrawList(ArrayList<Draw> drawList) {
		this.drawList = drawList;
	}

}
