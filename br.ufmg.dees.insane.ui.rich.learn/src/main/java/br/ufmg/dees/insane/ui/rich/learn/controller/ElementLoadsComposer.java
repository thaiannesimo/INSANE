/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.insane.dees.ufmg.br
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
 *
 */
package br.ufmg.dees.insane.ui.rich.learn.controller;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.ElementLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.ElementLoadDraw;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.FrameElement;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.PointLoad;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.parser.parserValues.ParserElementAreaValue;
import br.ufmg.dees.insane.parser.parserValues.ParserElementLineValue;
import br.ufmg.dees.insane.parser.parserValues.ParserElementVolumeValue;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IValue;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

public class ElementLoadsComposer implements Composable {

	private IView view;
	private ArrayList<Draw> elementValuesDraw = new ArrayList<Draw>();
	private Assembler assembler;
	private ElementLoadVisualizable elementLoadVisualizable;
	public static final String ELEMENT_LOAD_COMPOSER = "ELEMENT_LOAD_COMPOSER";

	public ElementLoadsComposer() {
	}

	public ElementLoadsComposer(IView view, Assembler assembler) {
		this.view = view;
		this.assembler = assembler;
		this.elementLoadVisualizable = view.getViewState().getElementLoadVisualizable();
	}

	@SuppressWarnings("unchecked")
	public void compose() {
		elementValuesDraw = new ArrayList<Draw>();
		ArrayList<Element> elements = this.assembler.getModel().getElementsList();
		for (int k = 0; k < elements.size(); k++) {
			Element element = elements.get(k);
			double[] angles;

			if (element instanceof FrameElement) {
				IPoint3d point1 = ((Node) element.getIncidence().get(0)).getPoint();
				IPoint3d point2 = ((Node) element.getIncidence().get(1)).getPoint();
				IMatrix cn = new IMatrix(3, 3);
				cn.setElement(0, 0, point1.getX());
				cn.setElement(0, 1, point1.getY());
				cn.setElement(0, 2, point1.getZ());
				cn.setElement(1, 0, point2.getX());
				cn.setElement(1, 1, point2.getY());
				cn.setElement(1, 2, point2.getZ());
				angles = element.getAnalysisModel().getSpaceAngles(null, cn);
			} else {
				angles = element.getAnalysisModel().getSpaceAngles(null, null);
			}

			if (element.getElementValues().containsKey(Element.POINT_DUAL_VARIABLE)) {
				StringPointValues doflabels = (StringPointValues) element.getIncidence().get(0).getNodeValues(Node.DOF_LABELS);
				ArrayList<PointLoad> loads = (ArrayList<PointLoad>) element.getElementValues().get(Element.POINT_DUAL_VARIABLE);
				ArrayList<IValue> valueList = new ArrayList<IValue>();
				for (int i = 0; i < loads.size(); i++) {
					PointLoad pointload = loads.get(i);
					for (int j = 0; j < pointload.getSize(); j++) {
						IValue value = new IValue.PontualValue(doflabels.getStringPointValue(j), pointload.getCoord(), pointload.getLoad(j));
						valueList.add(value);
					}
				}
				for (int i = 0; i < valueList.size(); i++) {
					IValue value = valueList.get(i);
					ElementLoadDraw.PontualLoadDraw draw = new ElementLoadDraw.PontualLoadDraw(value, this.view);
					draw.setAngles(angles);
					elementValuesDraw.add(draw);
				}
			}
			if (element.getElementValues().containsKey(Element.LINE_DUAL_VARIABLE)) {
				ParserElementLineValue parserElementLineValue = new ParserElementLineValue(element, (ArrayList<ElementLoad>) element.getElementValues().get(Element.LINE_DUAL_VARIABLE));
				ArrayList<IValue> valueList = parserElementLineValue.computeValues();
				for (int i = 0; i < valueList.size(); i++) {
					IValue value = valueList.get(i);
					ElementLoadDraw draw = new ElementLoadDraw(value, this.view);
					draw.setAngles(angles);
					elementValuesDraw.add(draw);
				}
			}
			if (element.getElementValues().containsKey(Element.AREA_DUAL_VARIABLE)) {
				ParserElementAreaValue parserElementAreaValue = new ParserElementAreaValue(element, (ArrayList<ElementLoad>) element.getElementValues().get(Element.AREA_DUAL_VARIABLE));
				ArrayList<IValue> valueList = parserElementAreaValue.computeValues();
				for (int i = 0; i < valueList.size(); i++) {
					IValue value = valueList.get(i);
					ElementLoadDraw draw = new ElementLoadDraw(value, this.view);
					draw.setAngles(angles);
					elementValuesDraw.add(draw);
				}
			}
			if (element.getElementValues().containsKey(Element.VOLUME_DUAL_VARIABLE)) {
				ParserElementVolumeValue parserElementAreaValue = new ParserElementVolumeValue(element, (ArrayList<ElementLoad>) element.getElementValues().get(Element.AREA_DUAL_VARIABLE));
				ArrayList<IValue> valueList = parserElementAreaValue.computeValues();
				for (int i = 0; i < valueList.size(); i++) {
					IValue value = valueList.get(i);
					ElementLoadDraw draw = new ElementLoadDraw(value, this.view);
					draw.setAngles(angles);
					elementValuesDraw.add(draw);
				}
			}
		}
	}

	public boolean contains(Point2D arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	public void draw(Graphics2D g) {
		ListIterator<Draw> evd = elementValuesDraw.listIterator();
		while (evd.hasNext()) {
			ElementLoadDraw draw = (ElementLoadDraw) evd.next();
			draw.draw(g);
		}
	}

	public void select(Point p) {

	}

	public void selectAll() {
		// TODO Auto-generated method stub

	}

	public String getLabel() {
		return ElementLoadsComposer.ELEMENT_LOAD_COMPOSER;
	}

	@Override
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public void unSelectAll() {
		// TODO Auto-generated method stub

	}

	@Override
	public Visualizable getVisualizable() {
		// TODO Auto-generated method stub
		return elementLoadVisualizable;
	}

	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.elementLoadVisualizable = (ElementLoadVisualizable) visualizable;

	}

}// end of this class
