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
import java.util.List;

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * The post-processor controller for this application.
 * @author Penna, Samuel & Pitangueira, Roque
 * @since april 2005
 */
public class LearnController implements Controller{

	
	private IView view;
	
	public LearnController(IView vs) {
		this.view = vs;
	}
	
	public void add(Object arg0) {
		// TODO Auto-generated method stub
		
	}

	public void compose() {
		// TODO Auto-generated method stub
		
	}

	public boolean contains(Point2D arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	public void draw(Graphics2D arg0) {
		// TODO Auto-generated method stub
		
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

	public IView getView() {
		return view;
	}

	public void setView(IView view) {
		this.view = view;
	}
	
//**************************************************************************************    
}// end of this class