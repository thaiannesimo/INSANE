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

package br.ufmg.dees.insane.ui.rich.learn.learn_view;

import java.awt.Color;
import java.awt.geom.Rectangle2D;
import java.io.Serializable;

import br.ufmg.dees.insane.commons.view.ViewState;

//********************************************************************************************************
	
/**
 * A class representing the state of the model.
 * @author Penna, Samuel & Pitangueira, Roque
 * @see postp.DesktopPostp
 * @see postp.DrawingArea
 * @since april 2005
 */
public class LearnViewState extends ViewState implements Serializable {
    
	/**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;
	
	private ElementsViewState faceViewState = new ElementsViewState();
	private NodesViewState nodesViewState = new NodesViewState();
	//private GaussViewState gaussViewState = new GaussViewState();
	private EquationsViewState equationsViewState = new EquationsViewState();
	
	public Color pointColor = Color.RED;
	public Color equationsColor = Color.white;
	public int nodeSize = 5;

//********************************************************************************************************
		
	public LearnViewState(){
	    super.bgcolor = Color.BLACK;
        super.gridColor = Color.WHITE;
        super.setGridIncrements(1.0,1.0);
        super.setSnap(true);
        super.setGrid(true);
        super.setDistort(false);
        super.setLimits(new Rectangle2D.Double(0.0, 0.0, 15.0, 15.0));
        super.setLimitsInitial(new Rectangle2D.Double(0.0, 0.0, 15.0, 15.0));
	}
	
	public void setInitialGaussViewState(){
		this.getGaussViewState().setLabelOn(true);
	}

	public ElementsViewState getFaceViewState() {
		return faceViewState;
	}

	public void setFaceViewState(ElementsViewState faceViewState) {
		this.faceViewState = faceViewState;
	}

	public NodesViewState getNodesViewState() {
		return nodesViewState;
	}

	public void setNodesViewState(NodesViewState nodesViewState) {
		this.nodesViewState = nodesViewState;
	}

//	public GaussViewState getGaussViewState() {
//		return gaussViewState;
//	}
//
//	public void setGaussViewState(GaussViewState gaussViewState) {
//		this.gaussViewState = gaussViewState;
//	}
	
	public EquationsViewState getEquationsViewState() {
		return equationsViewState;
	}

	public void setEquationsViewState(EquationsViewState equationsViewState) {
		this.equationsViewState = equationsViewState;
	}

//********************************************************************************************************
}