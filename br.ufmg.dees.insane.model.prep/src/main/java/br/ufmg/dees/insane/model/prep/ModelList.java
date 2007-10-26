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

package br.ufmg.dees.insane.model.prep;

import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.model.prep.geo.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;



/**
 * The class represents a ModelList, that is composed of many Models.
 * @author Samuel Silva Penna & Ferreira, Reginaldo
 * @since 13/06/2006
 * @version 17/08/2007
 */
public class ModelList implements Serializable{

	/**   */
	private static final long serialVersionUID = 1L;
 
	/** The list of models */

	public static ArrayList<GeoPrepModel> geoModelList = new ArrayList<GeoPrepModel>();
	
	public static ArrayList<MeshPrepModel> meshModelList = new ArrayList<MeshPrepModel>();

//******************************************************************************************
}//end of this class
