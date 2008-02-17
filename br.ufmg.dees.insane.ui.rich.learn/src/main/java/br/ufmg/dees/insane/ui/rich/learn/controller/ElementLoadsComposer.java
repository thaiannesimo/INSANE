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
import br.ufmg.dees.insane.model.femModel.load.LoadCase;
import br.ufmg.dees.insane.model.femModel.load.LoadCombination;
import br.ufmg.dees.insane.model.femModel.load.Loading;
import br.ufmg.dees.insane.model.femModel.load.LoadCase;
import br.ufmg.dees.insane.model.femModel.load.PointLoad;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.parser.parserValues.ParserElementAreaValue;
import br.ufmg.dees.insane.parser.parserValues.ParserElementLineValue;
import br.ufmg.dees.insane.parser.parserValues.ParserElementVolumeValue;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IValue;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * ElementLoadsComposer is a class responsible to compose the elements loads.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class ElementLoadsComposer implements Composable {

	private IView view;
	private ArrayList<Draw> elementValuesDraw = new ArrayList<Draw>();
	private Assembler assembler;
	private ElementLoadVisualizable elementLoadVisualizable;
	public static final String ELEMENT_LOAD_COMPOSER = "ELEMENT_LOAD_COMPOSER";

	/**
	 * The Constructor method for this class.
	 */
	public ElementLoadsComposer() {
	}

	/**
	 * The Constructor method for this class.
	 * @param view The view
	 * @param assembler The assembler
	 */
	public ElementLoadsComposer(IView view, Assembler assembler) {
		this.view = view;
		this.assembler = assembler;
		this.elementLoadVisualizable = view.getViewState().getElementLoadVisualizable();
	}

	/** {@inheritDoc} */
	@Override
	@SuppressWarnings("unchecked")
	public void compose() {
		elementValuesDraw = new ArrayList<Draw>();
		LoadCombination loadComb = assembler.getModel().getLoadCombination(assembler.getModel().getCurrentLoadCombination());
		for (int i = 0; i < loadComb.getNumberOfLoadCases(); i++) {
			LoadCase loadCase = loadComb.getLoadCasesList().get(i);

			String loadCaseLabel = loadCase.getLabel();
			Loading loading = assembler.getModel().getLoading(loadCaseLabel);

			//Fill the elements point dual variable
			for (int j = 0; j < loading.getElmPointLoads().keySet().size(); j++) {
				Element element = ((Element) loading.getElmPointLoads().keySet().toArray()[j]);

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
					ArrayList<PointLoad> loads = loading.getElmPointLoad(element);
					ArrayList<IValue> values = new ArrayList<IValue>();
					for (int l = 0; l < loads.size(); l++) {
						PointLoad pointload = loads.get(l);
						for (int k = 0; k < pointload.getSize(); k++) {
							IValue value = new IValue.PontualValue(doflabels.getStringPointValue(k), pointload.getCoord(), pointload.getLoad(k));
							values.add(value);
						}
					}
					for (int k = 0; k < values.size(); k++) {
						IValue value = values.get(k);
						ElementLoadDraw.PontualLoadDraw draw = new ElementLoadDraw.PontualLoadDraw(value, this.view);
						draw.setLoadColor(elementLoadVisualizable.getColorPointLoad());
						draw.setAngles(angles);
						elementValuesDraw.add(draw);
					}
				}
			}
<<<<<<< .mine

			for (int j = 0; j < loading.getElmLineLoads().keySet().size(); j++) {
				Element element = ((Element) loading.getElmLineLoads().keySet().toArray()[j]);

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
=======
			if (element.getElementValues().containsKey(Element.LINE_DUAL_VARIABLE)) {
				System.out.println(((ArrayList<ElementLoad>) element.getElementValues().get(Element.LINE_DUAL_VARIABLE)).size());
				ParserElementLineValue parserElementLineValue = new ParserElementLineValue((ArrayList<ElementLoad>) element.getElementValues().get(Element.LINE_DUAL_VARIABLE));
				parserElementLineValue.setDoflabels((StringPointValues) element.getIncidence().get(0).getNodeValues(Node.DOF_LABELS));
				parserElementLineValue.setRotation(getRotationMatrixToGlobal(element));
				parserElementLineValue.setTranslation(getTranslationMatrix(element));
				ArrayList<IValue> valueList = parserElementLineValue.computeValues();
				for (int i = 0; i < valueList.size(); i++) {
					IValue value = valueList.get(i);
					ElementLoadDraw draw = new ElementLoadDraw(value, this.view);
					draw.setLoadColor(elementLoadVisualizable.getColorLineLoad());
					draw.setAngles(angles);
					elementValuesDraw.add(draw);
>>>>>>> .r856
				}

				if (element.getElementValues().containsKey(Element.LINE_DUAL_VARIABLE)) {
					ParserElementLineValue parserElementLineValue = new ParserElementLineValue(loading.getElmLineLoad(element));
					parserElementLineValue.setDoflabels((StringPointValues) element.getIncidence().get(0).getNodeValues(Node.DOF_LABELS));
					parserElementLineValue.setRotation(getRotationMatrixToGlobal(element));
					parserElementLineValue.setTranslation(getTranslationMatrix(element));
					ArrayList<IValue> valueList = parserElementLineValue.computeValues();
					for (int k = 0; k < valueList.size(); k++) {
						IValue value = valueList.get(k);
						ElementLoadDraw draw = new ElementLoadDraw(value, this.view);
						draw.setLoadColor(elementLoadVisualizable.getColorLineLoad());
						draw.setAngles(angles);
						elementValuesDraw.add(draw);
					}
				}
			}
<<<<<<< .mine

			for (int j = 0; j < loading.getElmAreaLoads().keySet().size(); j++) {
				Element element = ((Element) loading.getElmAreaLoads().keySet().toArray()[j]);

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
=======
			if (element.getElementValues().containsKey(Element.AREA_DUAL_VARIABLE)) {
				ParserElementAreaValue parserElementAreaValue = new ParserElementAreaValue((ArrayList<ElementLoad>) element.getElementValues().get(Element.AREA_DUAL_VARIABLE));
				parserElementAreaValue.setDoflabels((StringPointValues) element.getIncidence().get(0).getNodeValues(Node.DOF_LABELS));
				parserElementAreaValue.setRotation(getRotationMatrixToGlobal(element));
				parserElementAreaValue.setTranslation(getTranslationMatrix(element));
				ArrayList<IValue> valueList = parserElementAreaValue.computeValues();
				for (int i = 0; i < valueList.size(); i++) {
					IValue value = valueList.get(i);
					ElementLoadDraw draw = new ElementLoadDraw(value, this.view);
					draw.setLoadColor(elementLoadVisualizable.getColorAreaLoad());
					draw.setAngles(angles);
					elementValuesDraw.add(draw);
>>>>>>> .r856
				}

				if (element.getElementValues().containsKey(Element.AREA_DUAL_VARIABLE)) {
					ParserElementAreaValue parserElementAreaValue = new ParserElementAreaValue(loading.getElmAreaLoad(element));
					parserElementAreaValue.setDoflabels((StringPointValues) element.getIncidence().get(0).getNodeValues(Node.DOF_LABELS));
					parserElementAreaValue.setRotation(getRotationMatrixToGlobal(element));
					parserElementAreaValue.setTranslation(getTranslationMatrix(element));
					ArrayList<IValue> valueList = parserElementAreaValue.computeValues();

					for (int k = 0; k < valueList.size(); k++) {
						IValue value = valueList.get(k);
						ElementLoadDraw draw = new ElementLoadDraw(value, this.view);
						draw.setLoadColor(elementLoadVisualizable.getColorAreaLoad());
						draw.setAngles(angles);
						elementValuesDraw.add(draw);
					}
				}
			}
<<<<<<< .mine

			//Fill the elements volume dual variable
			for (int j = 0; j < loading.getElmVolumeLoads().keySet().size(); j++) {
				Element element = ((Element) loading.getElmVolumeLoads().keySet().toArray()[j]);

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
=======
			if (element.getElementValues().containsKey(Element.VOLUME_DUAL_VARIABLE)) {
				ParserElementVolumeValue parserElementVolumeValue = new ParserElementVolumeValue((ArrayList<ElementLoad>) element.getElementValues().get(Element.AREA_DUAL_VARIABLE));
				parserElementVolumeValue.setDoflabels((StringPointValues) element.getIncidence().get(0).getNodeValues(Node.DOF_LABELS));
				parserElementVolumeValue.setRotation(getRotationMatrixToGlobal(element));
				parserElementVolumeValue.setTranslation(getTranslationMatrix(element));
				ArrayList<IValue> valueList = parserElementVolumeValue.computeValues();
				for (int i = 0; i < valueList.size(); i++) {
					IValue value = valueList.get(i);
					ElementLoadDraw draw = new ElementLoadDraw(value, this.view);
					draw.setLoadColor(elementLoadVisualizable.getColorVolumeLoad());
					draw.setAngles(angles);
					elementValuesDraw.add(draw);
>>>>>>> .r856
				}

				if (element.getElementValues().containsKey(Element.VOLUME_DUAL_VARIABLE)) {
					ParserElementVolumeValue parserElementVolumeValue = new ParserElementVolumeValue(loading.getElmVolumeLoad(element));
					parserElementVolumeValue.setDoflabels((StringPointValues) element.getIncidence().get(0).getNodeValues(Node.DOF_LABELS));
					parserElementVolumeValue.setRotation(getRotationMatrixToGlobal(element));
					parserElementVolumeValue.setTranslation(getTranslationMatrix(element));
					ArrayList<IValue> valueList = parserElementVolumeValue.computeValues();
					for (int k = 0; k < valueList.size(); k++) {
						IValue value = valueList.get(k);
						ElementLoadDraw draw = new ElementLoadDraw(value, this.view);
						draw.setLoadColor(elementLoadVisualizable.getColorVolumeLoad());
						draw.setAngles(angles);
						elementValuesDraw.add(draw);
					}
				}
			}
		}
	}

	/**
<<<<<<< .mine
	 * @param element the element.
	 * @return the translation matrix.
	 */
	public IMatrix getTranslationMatrix(Element element) {
		//Cartesian coordinates matrix
		IPoint3d point1 = ((Node) element.getIncidence().get(0)).getPoint();
		IPoint3d point2 = ((Node) element.getIncidence().get(1)).getPoint();
		IMatrix cn = new IMatrix(2, 3);
		cn.setZero();
		cn.setElement(0, 0, point1.getX());
		cn.setElement(0, 1, point1.getY());
		cn.setElement(0, 2, point1.getZ());
		cn.setElement(1, 0, point2.getX());
		cn.setElement(1, 1, point2.getY());
		cn.setElement(1, 2, point2.getZ());

		IMatrix t = element.getAnalysisModel().getTranslationMatrix(null, cn);

		return t;
	}

	/**
	 * @param element the element.
	 * @return the global rotation matrix.
	 */
	public IMatrix getRotationMatrixToGlobal(Element element) {
		//Cartesian coordinates matrix
		IPoint3d point1 = ((Node) element.getIncidence().get(0)).getPoint();
		IPoint3d point2 = ((Node) element.getIncidence().get(1)).getPoint();
		IMatrix cn = new IMatrix(2, 3);
		cn.setZero();
		cn.setElement(0, 0, point1.getX());
		cn.setElement(0, 1, point1.getY());
		cn.setElement(0, 2, point1.getZ());
		cn.setElement(1, 0, point2.getX());
		cn.setElement(1, 1, point2.getY());
		cn.setElement(1, 2, point2.getZ());

		IMatrix rt = element.getAnalysisModel().getRotationMatrix(null, cn);
		rt.transpose();

		return rt;
	}

	/**
=======
	 * @param element the element.
	 * @return the global rotation matrix.
	 */
	public IMatrix getRotationMatrixToGlobal(Element element) {
		//Cartesian coordinates matrix
		IPoint3d point1 = ((Node) element.getIncidence().get(0)).getPoint();
		IPoint3d point2 = ((Node) element.getIncidence().get(1)).getPoint();
		IMatrix cn = new IMatrix(2, 3);
		cn.setZero();
		cn.setElement(0, 0, point1.getX());
		cn.setElement(0, 1, point1.getY());
		cn.setElement(0, 2, point1.getZ());
		cn.setElement(1, 0, point2.getX());
		cn.setElement(1, 1, point2.getY());
		cn.setElement(1, 2, point2.getZ());

		IMatrix rt = element.getAnalysisModel().getRotationMatrix(null, cn);
		rt.transpose();

		return rt;
	}

	/**
	 * @param element the element.
	 * @return the local rotation matrix.
	 */
	public IMatrix getRotationMatrixToLocal(Element element) {
		//Cartesian coordinates matrix
		IPoint3d point1 = ((Node) element.getIncidence().get(0)).getPoint();
		IPoint3d point2 = ((Node) element.getIncidence().get(1)).getPoint();
		IMatrix cn = new IMatrix(2, 3);
		cn.setZero();
		cn.setElement(0, 0, point1.getX());
		cn.setElement(0, 1, point1.getY());
		cn.setElement(0, 2, point1.getZ());
		cn.setElement(1, 0, point2.getX());
		cn.setElement(1, 1, point2.getY());
		cn.setElement(1, 2, point2.getZ());

		IMatrix rt = element.getAnalysisModel().getRotationMatrix(null, cn);

		return rt;
	}

	/**
	 * @param element the element.
	 * @return the translation matrix.
	 */
	public IMatrix getTranslationMatrix(Element element) {
		//Cartesian coordinates matrix
		IPoint3d point1 = ((Node) element.getIncidence().get(0)).getPoint();
		IPoint3d point2 = ((Node) element.getIncidence().get(1)).getPoint();
		IMatrix cn = new IMatrix(2, 3);
		cn.setZero();
		cn.setElement(0, 0, point1.getX());
		cn.setElement(0, 1, point1.getY());
		cn.setElement(0, 2, point1.getZ());
		cn.setElement(1, 0, point2.getX());
		cn.setElement(1, 1, point2.getY());
		cn.setElement(1, 2, point2.getZ());

		IMatrix t = element.getAnalysisModel().getTranslationMatrix(null, cn);
		
		return t;
	}	
	
	/**
>>>>>>> .r856
	 * Verifies if any draw contains a given point.
	 * @param p2d The given point
	 * @return true if contains and false if else
	 */
	public boolean contains(Point2D p2d) {
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public void draw(Graphics2D g) {
		ListIterator<Draw> evd = elementValuesDraw.listIterator();
		while (evd.hasNext()) {
			ElementLoadDraw draw = (ElementLoadDraw) evd.next();
			draw.draw(g);
		}
	}

	/** {@inheritDoc} */
	@Override
	public void select(Point p) {
	}

	/** {@inheritDoc} */
	@Override
	public void selectAll() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return ElementLoadsComposer.ELEMENT_LOAD_COMPOSER;
	}

	/** {@inheritDoc} */
	@Override
	public boolean contains(IPoint3d arg0) {
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public void unSelectAll() {
	}

	/** {@inheritDoc} */
	@Override
	public Visualizable getVisualizable() {
		return elementLoadVisualizable;
	}

	/** {@inheritDoc} */
	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.elementLoadVisualizable = (ElementLoadVisualizable) visualizable;
	}
}
