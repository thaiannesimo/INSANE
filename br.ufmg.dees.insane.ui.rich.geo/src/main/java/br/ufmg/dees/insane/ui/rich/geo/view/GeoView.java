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
package br.ufmg.dees.insane.ui.rich.geo.view;

import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/**
 * This class makes the view for the preprocessor.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 * @version 27/12/2007
 */
public class GeoView extends IView {

	private InternalInterfaceGeo	parent;

// ****************************************************************************

	/**
	 * The default constructor.
	 * @param parent A InternalInterfaceGeo.
	 */
	public GeoView(InternalInterfaceGeo parent) {
		this.parent = parent;
		
		PrepViewState geoViewState = new PrepViewState();
		geoViewState.setSnap(true);
		geoViewState.setGrid(true);
		geoViewState.setDistort(false);
		geoViewState.initGeoVisualizables();
		
		super.setViewState(geoViewState);
		super.setDrawingArea(new DrawingArea(this));
		super.setController(new GeoPrepController(this));
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void setCoord(String x, String y) {
		parent.setCoord(x, y);
	}

// ****************************************************************************
} // end of this class
