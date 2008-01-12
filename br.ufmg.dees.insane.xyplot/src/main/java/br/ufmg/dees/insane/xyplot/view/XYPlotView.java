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
package br.ufmg.dees.insane.xyplot.view;

import java.io.Serializable;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.xyplot.controller.XYPlotController;

/**
 * XYPlotView.
 * @author Samuel Penna, Roque Pitangueira
 */
public class XYPlotView extends IView implements Serializable {

	private static final long serialVersionUID = 1L;

	private InternalInterfaceXYPlot parent;

	/**
	 * Constructor method.
	 * @param parent parent interface
	 */
	public XYPlotView(InternalInterfaceXYPlot parent) {
		this.parent = parent;
		super.setViewState(new XYPlotViewState());
		super.setDrawingArea(new DrawingArea(this));
		super.setController(new XYPlotController(this));
	}

	/**
	 * Returns parent interface.
	 * @return parent interface
	 */
	public JInternalFrame getInterface() {
		return this.parent;
	}

	/**
	 * Sets parente interface.
	 * @param par parent inteface
	 */
	public void setInterface(JInternalFrame par) {
		this.parent = (InternalInterfaceXYPlot) par;
	}

	/** {@inheritDoc} */
	@Override
	public void setCoord(String x, String y) {
		this.parent.setCoord(x, y);
	}

	/**
	 * Sets message.
	 * @param m message
	 */
	public void setMessage(String m) {
	}

}
