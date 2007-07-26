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

import java.io.Serializable;

import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.model.geo.geometricTransformations.projections.Axonometric;
import br.ufmg.dees.insane.model.geo.geometricTransformations.projections.Projection;

//********************************************************************************************************
	
/**
 * A class representing the state of the model.
 * @author	Penna, Samuel & Pitangueira, Roque
 * @since   april 2005
 */
public class GeoTransformViewState extends ViewState implements Serializable {

    /**   */
	private static final long serialVersionUID = 1L;

	private GeometricTransformation geoTransform;
	private Projection projection = new Axonometric(0,0);
	private double angleStep = 5;

//********************************************************************************************************
		    
	/**
     * The class constructor 
     */
    public GeoTransformViewState() {  
    	geoTransform = new GeometricTransformation();
    	geoTransform.addTransformation(projection);
    }

//********************************************************************************************************
  	
	public GeometricTransformation getGeoTransform() {
		return geoTransform;
	}

//********************************************************************************************************
		
	public void setGeoTransform(GeometricTransformation geoTransform) {
		this.geoTransform = geoTransform;
	}

//********************************************************************************************************
		
	public double getAngleStep() {
		return angleStep;
	}

//********************************************************************************************************
		
	public void setAngleStep(double angleStep) {
		this.angleStep = angleStep;
	}
    

//********************************************************************************************************
}//end of this class