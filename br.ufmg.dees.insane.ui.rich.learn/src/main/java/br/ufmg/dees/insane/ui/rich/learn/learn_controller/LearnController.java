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
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.draw.GaussPointDraw;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.geo.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnView;
import br.ufmg.dees.insane.util.IPoint3d;

//********************************************************************************************************

/**
 * The learn processor controller for this application.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since july 2007
 */
public class LearnController implements Controller{
	
	private Assembler assembler;
	private IView view;
	
	private ArrayList<Composable> composers = new ArrayList<Composable>();
	private ArrayList<Object> selections = new ArrayList<Object>();
	
	private Vertex barycenter; 

//********************************************************************************************************
	
	public LearnController() {
	}
	
//********************************************************************************************************
	
	public LearnController(IView view,Assembler assembler) {
		this.view = view;
		this.assembler = assembler;
		this.assembler.init();
		computeBarycenter();
	}
	
//********************************************************************************************************
	
	public LearnController(IView view) {
		this.view = view;
	}
	
	public void setDefault() {
		this.clearComposers();
		
		RestraintsComposer restraintsComposer = new RestraintsComposer(this.view,this.assembler);
		restraintsComposer.setIsOn(true);
		this.addComposer(restraintsComposer);
		
		ElementsComposer elementsComposer = new ElementsComposer(this.view,this.assembler);
		elementsComposer.setIsOn(true);
		this.addComposer(elementsComposer);
		
		NodesComposer nodesComposer = new NodesComposer(this.view,this.assembler);
		nodesComposer.setIsOn(true);
		this.addComposer(nodesComposer);
		
		GaussComposer gaussComposer = new GaussComposer(this.view,this.assembler);
		gaussComposer.setIsOn(false);
		this.addComposer(gaussComposer);
		
		EquationsComposer equationsComposer = new EquationsComposer(this.view,this.assembler);
		equationsComposer.setIsOn(false);
		this.addComposer(equationsComposer);
	}
	
//********************************************************************************************************

	public Vertex computeBarycenter(){
		ArrayList<Node> nodes = this.getAssembler().getModel().getNodesList();
		ArrayList<Vertex> vertices = new ArrayList<Vertex>();
		Iterator<Node> it = nodes.iterator();
		int cont = 0;
		while(it.hasNext()){
			Node node = it.next();
			Vertex v = new Vertex(""+cont++,node.getPoint());
			vertices.add(v);
		}
		this.barycenter = ComputationalGeometry.barycentre(vertices);
		 
		return this.barycenter;
	}
	
//********************************************************************************************************
	
	public void add(Object arg0) {
	}

//********************************************************************************************************
	
	public void compose() {
		Iterator<Composable> it = composers.iterator();
		while(it.hasNext()){
			Composable composable = it.next();
			if(composable.isOn()){
				composable.compose();
			}
		}
	}

//********************************************************************************************************
	
	public boolean contains(Point2D p2d) {
		boolean b = false; 
		Iterator<Composable> it = composers.iterator();
		while(it.hasNext()){
			it.next().contains(p2d);
		}
		
		return b;
	}
	
//********************************************************************************************************	
	
	public boolean contains(IPoint3d p3d) {
//		IPoint3d p;
//        ListIterator itr = model.getNodesList().listIterator();
//        while(itr.hasNext())
//        {
//            p = ((Node)itr.next()).getPoint();
//            if ((p.x == p3d.x) & (p.y == p3d.y) & (p.z == p3d.z))
//            {
//            	return true;
//            }
//        }
		return false;
	}
	
//********************************************************************************************************
	
	public void draw(Graphics2D g) {
		Composable composable;
		Iterator<Composable> it = composers.iterator();
		while(it.hasNext()){
			composable = it.next();
			if(composable.isOn()){
				composable.draw(g);
			}
		}
	}

//********************************************************************************************************
	
	public void fit() {
		
		Rectangle2D.Double limits = findMinMax();
		limits.x = limits.x-0.15*limits.getWidth();
		limits.y = limits.y-0.15*limits.getHeight();
		limits.width =  1.15*limits.width;
		limits.height = 1.15*limits.height;
		((LearnView)this.view).getViewState().setLimits(limits);
		((LearnView)this.view).getDrawingArea().setZoom(limits);
	}
	
	public Rectangle2D.Double findMinMax(){
		
		ArrayList<Node> nodesList = this.assembler.getModel().getNodesList();
		IPoint3d pI = nodesList.get(0).getPoint();
		
		double xMin = pI.x;
		double yMin = pI.y;
		double xMax = pI.x;
		double yMax = pI.y;
		
		Iterator<Node> it = nodesList.iterator();
		while(it.hasNext()){
			
			Node temp = it.next();
			
			if(temp.getPoint().x>xMax){
				xMax = temp.getPoint().x;
			}
			if(temp.getPoint().y>yMax){
				yMax = temp.getPoint().y;
			}
			
			if(temp.getPoint().x<xMin){
				xMin = temp.getPoint().x;
			}
			if(temp.getPoint().y<yMin){
				yMin = temp.getPoint().y;
			}
		}
		
		Rectangle2D.Double r = new Rectangle2D.Double(xMin, yMin, Math.abs(xMax-xMin), Math.abs(yMax-yMin));
		
		return r;
	}
	
	
	public Object get(Point2D arg0) {
		// TODO Auto-generated method stub
		return null;
	}
	
	public ArrayList<Object> getSelection() {
		return this.selections;
	}
	
	public ArrayList<Node> getNodesSelection() {
		ArrayList<Node> nodesSelection = new ArrayList<Node>();
		for(int count = 0; count < selections.size(); count++) 
		{
			if (selections.get(count) instanceof Node){
				nodesSelection.add((Node)selections.get(count));
			}
		}
		return nodesSelection;
	}
	
	public ArrayList<Element> getElementsSelection() {
		ArrayList<Element> elementsSelection = new ArrayList<Element>();
		for(int count = 0; count < selections.size(); count++) 
		{
			if (selections.get(count) instanceof Element){
				elementsSelection.add((Element) selections.get(count));
			}
		}
		return elementsSelection;
	}
	
	public ArrayList<Object> getGaussSelection() {
		ArrayList<Object> gaussSelection = new ArrayList<Object>();
		for(int count = 0; count < selections.size(); count++) 
		{
			if (selections.get(count) instanceof GaussPointDraw){
				gaussSelection.add(selections.get(count));
			}
		}
		return gaussSelection;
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
	public List<ArrayList<Object>> removeSelection() {
		// TODO Auto-generated method stub
		return null;
	}
	public void select(Point p) {
		Iterator<Composable> it = this.composers.iterator();
		while(it.hasNext()) 
		{
			it.next().select(p, this.selections);
		}
	}
	
	public void selectAll() {
		Iterator<Composable> it = this.composers.iterator();
		while(it.hasNext()) 
		{
			it.next().selectAll(this.selections);
		}
	}
	public void unSelectAll() {
		selections.clear();

	}
	
//********************************************************************************************************
	
	public void clearComposers(){
		this.composers.clear();
	}
	
//********************************************************************************************************
	
	public void addComposer(Composable c){
		this.composers.add(c);
	}
	
	
//********************************************************************************************************
	
	public Assembler getAssembler() {
		return assembler;
	}
	
//********************************************************************************************************
	

	public void setAssembler(Assembler assembler) {
		this.assembler = assembler;
		this.assembler.init();
		computeBarycenter();
	}

	public IView getView() {
		return view;
	}

	public void setView(IView view) {
		this.view = view;
	}

	public Composable getComposer(String label){
		Iterator<Composable> it = this.composers.iterator();
		while(it.hasNext()){
			Composable c = it.next();
			if(c.getLabel().trim().equals(label)){
				return c;
			}
		}
		return null;
	}
	
	public void removeComposer(String label){
		Iterator<Composable> it = this.composers.iterator();
		while(it.hasNext()){
			Composable c = it.next();
			if(c.getLabel().trim().equals(label)){
				this.composers.remove(c);
				break;
			}
		}
	}

	public Vertex getBarycenter() {
		return barycenter;
	}

	public void setBarycenter(Vertex barycenter) {
		this.barycenter = barycenter;
	}
	
//************************************************************************************************************************************
}
