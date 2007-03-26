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

package br.ufmg.dees.insane.ui.rich.postp.postp_view;

import java.io.Serializable;

/**
 * A class representing the state of the model.
 * @author	Penna, Samuel & Pitangueira, Roque
 * @see     xyplot_view.DesktopPostp
 * @see     xyplot_view.DrawingArea
 * @since   april 2005
 */
public class StepViewState implements Serializable {

 	/**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;
	
	public int currentStep = 1;
	private boolean isAnimationActiveted = false;
	
	/**
     * The class constructor 
     */
    public StepViewState() {
    }

	/**
	 * The method return the isAnimationAticveted.
	 * @return Returns The isAnimationAticveted.
	 */
	public boolean isAnimationActiveted() {
		return isAnimationActiveted;
	}

	/**
	 * The method set the field isAnimationAticveted from the parameter isAnimationAticveted.
	 * @param isAnimationAticveted The isAnimationAticveted to set.
	 */
	public void setAnimationActiveted(boolean isAnimationAticveted) {
		this.isAnimationActiveted = isAnimationAticveted;
	}

//***********************************************************************    
}