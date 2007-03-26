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

import br.ufmg.dees.insane.commons.view.ViewState;

/**
 * A class representing the state of the model.
 * @author	Penna, Samuel & Pitangueira, Roque
 * @since   april 2005
 */
public class NodalsPlotContoursViewState extends ViewState implements Serializable {

    /**   */
	private static final long serialVersionUID = 1L;

	private String keyValue = "";
	
    private boolean isContourOnOff = false;
    
    private boolean isContourMeshStateOnOff = false;
    
    private boolean isNodalsContoursComputed = false;
    
    /**
     * The class constructor 
     */
    public NodalsPlotContoursViewState() {   
    	
    	
    }

	public boolean isContourOnOff() {
		return isContourOnOff;
	}

	public void setContourOnOff(boolean isContourOnOff) {
		this.isContourOnOff = isContourOnOff;
	}

	public String getKeyValue() {
		return keyValue;
	}

	public void setKeyValue(String keyValue) {
		this.keyValue = keyValue;
	}

	public boolean isContourMeshStateOnOff() {
		return isContourMeshStateOnOff;
	}

	public void setContourMeshStateOnOff(boolean isContourMeshStateOnOff) {
		this.isContourMeshStateOnOff = isContourMeshStateOnOff;
	}

	public boolean isNodalsContoursComputed() {
		return isNodalsContoursComputed;
	}

	public void setNodalsContoursComputed(boolean isNodalsContoursComputed) {
		this.isNodalsContoursComputed = isNodalsContoursComputed;
	}

//	public int getFracDigits() {
//		return fracDigits;
//	}
//
//	public void setFracDigits(int fracDigits) {
//		this.fracDigits = fracDigits;
//	}
    
    
//**********************************************************************************************
}//end of this class