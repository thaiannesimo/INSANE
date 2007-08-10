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
/*
 * Created on Apr 25, 2005
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package br.ufmg.dees.insane.xyplot.xyplot_view;

import java.io.Serializable;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.xyplot.xyplot_controller.XYPlotController;

/**
 * @author  roque  TODO To change the template for this generated type comment go to  Window - Preferences - Java - Code Style - Code Templates
 */
public class XYPlotView extends IView implements Serializable{

	/**   */
	private static final long serialVersionUID = 1L;

	private InternalInterfaceXYPlot parent; 

	public XYPlotView(InternalInterfaceXYPlot parent){
		this.parent = parent;
		super.setViewState(new XYPlotViewState());
		super.setDrawingArea(new DrawingArea(this));
		super.setController(new XYPlotController(this));
	}

	public  JInternalFrame getInterface(){
		return this.parent;
	}

	public void setInterface(JInternalFrame par){
		this.parent = (InternalInterfaceXYPlot)par;
	}

	@Override
	public void setCoord(String x, String y){
		this.parent.setCoord(x, y);
	}

	public void setMessage(String m){
		//this.parent.setMessage(m);
	}
//*************************************************************************************************************
}// end of this class
