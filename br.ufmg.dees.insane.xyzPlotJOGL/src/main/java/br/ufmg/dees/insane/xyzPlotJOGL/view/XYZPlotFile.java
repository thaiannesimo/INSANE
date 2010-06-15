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
package br.ufmg.dees.insane.xyzPlotJOGL.view;

import java.io.Serializable;

import br.ufmg.dees.insane.util.plotModel.PlotModel;

/**
 * A class representing the state of the model.
 * @author  	Samuel Penna, Roque Pitangueira
 * @see xyplot_view.InternalInterfaceXYZPlotJOGL
 * @see xyplot_view.DrawingArea
 * @since    april 2005
 */
public class XYZPlotFile implements Serializable {

	private static final long serialVersionUID = 1L;

	private PlotModel model;
	private XYZPlotViewStateJOGL state;

	/**
	 * The class constructor. 
	 */
	public XYZPlotFile() {
	}

	/**
	 * Returns model.
	 * @return model
	 */
	public PlotModel getModel() {
		return model;
	}

	/**
	 * Sets model.
	 * @param model XYPlot
	 */
	public void setModel(PlotModel model) {
		this.model = model;
	}

	/**
	 * Returns view state.
	 * @return view state
	 */
	public XYZPlotViewStateJOGL getState() {
		return state;
	}

	/**
	 * Sets view state.
	 * @param state view state
	 */
	public void setState(XYZPlotViewStateJOGL state) {
		this.state = state;
	}

}
