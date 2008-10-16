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

package br.ufmg.dees.insane.ui.rich.crossSection.view;

import java.awt.Color;
import java.io.Serializable;

import br.ufmg.dees.insane.drawingAreaJOGL.view.ViewStateJOGL;


/**
 * A class representing the state of the model.
 * @author Penna, Samuel & Pitangueira, Roque
 * @see postp.DesktopPostp
 * @see postp.DrawingArea
 * @since april 2005
 */
public class CrossSectionViewState extends ViewStateJOGL implements Serializable {

 private PolygonVisualizable polygonVisualizable = new PolygonVisualizable();
 
	/**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;
	
    /**
     * The class constructor 
     */
    public CrossSectionViewState() {   
        bgcolor = Color.BLACK;
        gridColor = Color.GRAY;
        setGridIncrements(0.5,0.5);
        setSnap(false);
        setGrid(false);
    }

	/**
	 * @return the polygonVisualizable
	 */
	public PolygonVisualizable getPolygonVisualizable() {
		return polygonVisualizable;
	}

	/**
	 * @param polygonVisualizable the polygonVisualizable to set
	 */
	public void setPolygonVisualizable(PolygonVisualizable polygonVisualizable) {
		this.polygonVisualizable = polygonVisualizable;
	}

}