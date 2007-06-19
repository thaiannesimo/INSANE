/*
 * > /*
 >  * INSANE - Interactive Structural Analysis Environment
 >  *
 >  * Copyright (C) 2003-2004
 >  * Universidade Federal de Minas Gerais
 >  * Escola de Engenharia
 >  * Departamento de Engenharia de Estruturas
 >  *
 >  * Author's email :     insane@dees.ufmg.br
 >  * Author's Website :   http://www.dees.ufmg.br/insane
 >  *
 >  * This program is free software; you can redistribute it and/or
 >  * modify it under the terms of the GNU General Public License
 >  * as published by the Free Software Foundation; either version 2
 >  * of the License, or any later version.
 >  *
 >  * This program is distributed in the hope that it will be useful,
 >  * but WITHOUT ANY WARRANTY; without even the implied warranty of
 >  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 >  * GNU General Public License for more details.
 >  *
 >  * You should have received a copy of the GNU General Public License
 >  * along with this program; if not, write to the Free Software
 >  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
 > 1307, USA.
 *
 */
package br.ufmg.dees.insane.ui.rich.learn.learn_controller;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.view.Interface;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.EquationsDraw;
import br.ufmg.dees.insane.draw.FaceDraw;
import br.ufmg.dees.insane.draw.PointDraw;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnView;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnViewState;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * The post-processor controller for this application.
 * @author Penna, Samuel & Pitangueira, Roque
 * @since april 2005
 */
public class LearnController implements Controller{

	private IView view;
	private FemModel model;
	private Assembler assembler;

	protected ArrayList<Draw> nodes = new ArrayList<Draw>();
	protected ArrayList<Draw> elements = new ArrayList<Draw>();
	protected ArrayList<Draw> equations = new ArrayList<Draw>();

	/**
	 * The constructor method xyplot_controller, inicializes xymodel
	 * @param model a model
	 * @see XYPlotInterface
	 */
	public LearnController(FemModel model) {
		this.model = model;
	}
	/**
	 * The constructor method EquationsController, inicializes XYPlot, IView 
	 * @param model a XYPlot model
	 * @param vs a IView
	 * @see XYPlotInterface
	 */
	public LearnController(FemModel model, IView vs) {
		this.model = model;
		this.view = vs;
	}

	/**
	 * The constructor method EquationsController, inicializes IView 
	 * @param vs a IView
	 * @see Interface
	 */
	public LearnController(IView vs) {
		this.view = vs;
	}


	public LearnController() {}

//	**************************************************************************************

	public void setModel(FemModel model) {
		this.model = model;
	}

	public FemModel getModel() {

		return model;
	}

	public void setAssembler(Assembler assembler) 
	{
		this.assembler = assembler;
		this.model = (FemModel)assembler.getModel();
	}

	public Assembler getAssembler() {

		return assembler;
	}

	/**
	 * The method set LearnView 
	 * @param newView a new LearnView 
	 */
	public IView getView( ) {
		return this.view;
	}

	/**
	 * The method get LearnView 
	 * @param newView a new LearnView 
	 */
	public void setView(LearnView newView){
		this.view = newView;
	}
	public void add(Object arg0) {
		// TODO Auto-generated method stub

	}

	public void compose() {
		nodes = new ArrayList<Draw>();
		elements = new ArrayList<Draw>();
		equations = new ArrayList<Draw>();

		Node node;
		Point2D po;
		Point p;
		Iterator it = model.getNodesList().iterator();
		while(it.hasNext()){
			node = (Node)it.next();
			po = new Point2D.Double(node.getPoint().x, node.getPoint().y);
			p = view.getDrawingArea().getViewPoint(po);
			nodes.add(new PointDraw(p, node));	
		}

		Element element;
		it = model.getElementsList().iterator();
		while(it.hasNext()){
			element = (Element)it.next();
			Iterator incid = element.getIncidence().iterator();
			ArrayList<Point> points = new ArrayList<Point>();

			while(incid.hasNext()){
				node = (Node) incid.next();
				po = new Point2D.Double(node.getPoint().x, node.getPoint().y);
				p = view.getDrawingArea().getViewPoint(po);
				points.add(p);
			}
			elements.add(new FaceDraw(points, element));
		}

		ListIterator femnodes = model.getNodesList().listIterator();
		while (femnodes.hasNext()) {
			node = (Node) femnodes.next();
			if(node.getNodeValues(node.DOF_LABELS)!=null){
				StringPointValues doflabels = (StringPointValues)node.getNodeValues(node.DOF_LABELS);
				IntPointValues equs = (IntPointValues)node.getNodeValues(node.EQUATIONS);

				for(int i = 0;i<doflabels.getSize();i++){
					if(doflabels.getStringPointValue(i).equals("Dx")){
						//Fx equations
						if (equs.getIntPointValue(i) > 0) {
							Draw draw = new EquationsDraw.Out();
							draw.setRepresents(node);
							((EquationsDraw) draw).setValue(10);
							draw.setAngle(node.getAngle() * Math.PI / 180);
							draw.setLabel(String.valueOf(equs.getIntPointValue(i)));
							equations.add(draw);
						}
					}
					if(doflabels.getStringPointValue(i).equals("Dy")){
						//Fx equations
						if (equs.getIntPointValue(i) > 0) {
							Draw draw = new EquationsDraw.Out();
							draw.setRepresents(node);
							((EquationsDraw) draw).setValue(10);
							draw.setAngle(Math.toRadians(90) + node.getAngle() * Math.PI
									/ 180);
							draw.setLabel(String.valueOf(equs.getIntPointValue(i)));
							equations.add(draw);
						}
					}
				}
			}
			//End of adding equations
		}

	}//end of comnpose

	public boolean contains(Point2D arg0) {
		// TODO Auto-generated method stub
		return false;
	}
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}
	public void draw(Graphics2D g) {

		ListIterator elms = elements.listIterator();
		while(elms.hasNext()) {
			FaceDraw ed = (FaceDraw)elms.next();
			ed.setFaceColor(((LearnViewState)view.getViewState()).elementColor);
			ed.draw(g);
		}

		Node no;
		// Draws equations
		g.setColor(((LearnViewState)this.view.getViewState()).equationsColor);
		ListIterator ea = equations.listIterator();
		while (ea.hasNext()) {
			EquationsDraw eqDraw = (EquationsDraw) ea.next();
			no = (Node) eqDraw.getRepresents();
			IPoint3d p3 = no.getPoint();
			eqDraw.setLocation(this.view.getDrawingArea().getViewPoint(
					new Point2D.Double(p3.x, p3.y)));
			eqDraw.draw(g);
		}


		g.setColor(((LearnViewState)view.getViewState()).pointColor);
		ListIterator pts = nodes.listIterator();
		while(pts.hasNext()) {
			PointDraw pd = (PointDraw)pts.next();
			pd.setScale(((LearnViewState)view.getViewState()).nodeSize);
			pd.draw(g);
		}

	}
	public void fit() {
		// TODO Auto-generated method stub

	}
	public Object get(Point2D arg0) {
		// TODO Auto-generated method stub
		return null;
	}
	public ArrayList getSelection() {
		// TODO Auto-generated method stub
		return null;
	}
	public boolean isSelected() {
		// TODO Auto-generated method stub
		return false;
	}
	public Point pick(Point arg0) {
		// TODO Auto-generated method stub
		return null;
	}
	public void remove(Object arg0) {
		// TODO Auto-generated method stub

	}
	public void removeAll() {
		// TODO Auto-generated method stub

	}
	public List removeSelection() {
		// TODO Auto-generated method stub
		return null;
	}
	public void select(Point arg0) {
		// TODO Auto-generated method stub

	}
	public void selectAll() {
		// TODO Auto-generated method stub

	}
	public void unSelectAll() {
		// TODO Auto-generated method stub

	}

//	************************************************************************************
}
