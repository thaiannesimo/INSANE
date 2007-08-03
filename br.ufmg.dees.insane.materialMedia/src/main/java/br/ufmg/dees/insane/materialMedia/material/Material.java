/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.materialMedia.material;

import java.awt.Color;
import java.util.HashMap;

import br.ufmg.dees.insane.util.IMatrix;

/**
 *A class representing Material.<p>
 *
 *@author CENOURA!!!
 *@version 1.0
 *@since 04/05/2005
 */
public interface Material {

    /** Returns the label of this Material.
	*@return a The label of this Material.
	*/
	public abstract String getLabel()
	;
	
	
	/** Sets the label of this Material.
	*@param m The label of this Material.
	*/
	public abstract void setLabel(String m)
	;
	

//	public abstract Color getColor()
//	;
//	
//	public abstract void setColor(Color color);
    
    /** Returns the material values.
       * @return The material values.
       */
    public HashMap getMaterialValues();
	
	/** Returns the material value.
	   * @param key The key of the material value.
	   * @return The material value.
	   */
    public abstract Double getMaterialValues(String key);
	  
	  /** Returns true if the material has the material values for the key.
	   * @param key The key of the material values.
	   * @return True if the material has the material values for the key.
	   */
    public abstract boolean materialValuesContainsKey(String key);
	  
	  /** Sets a material value at a key of material Values.
	   * @param key The key to set the material values.
	   * @param pv The material values to set.
	   */
	public abstract void setMaterialValues(String key, double d);
	
    /** Returns a matrix with the tangent material properties at zero internal variable.
	*@return a matrix with the tangent material properties at zero internal variable.
	*/
	public abstract IMatrix getPt()
	;
	/** Returns a matrix with the tangent material properties at the informed internal variable e
	* @param e a matrix representing the material point internal variable.
	* @return a matrix with the tangent material properties at the informed internal variable e.
	*/
	public abstract IMatrix getPt(IMatrix e)
	;
		
	/** Returns a matrix with the secant material properties at zero internal variable.
	*@return a matrix with the secant material properties at zero internal variable.
	*/
	public abstract IMatrix getPs()
	;

	/** Returns a matrix with the secant material properties at the informed internal variable e
	* @param e a matrix representing the material point internal variable.
	* @return a matrix with the secant material properties at the informed internal variable e.
	*/
	public abstract IMatrix getPs(IMatrix e)
	;

	/** Returns the matrix with the material properties for unloading path of this Material at the informed internal variable e.
	*@return a The matrix with the material properties for unloading path of this Material at the informed internal variable e.
	*/
	public abstract IMatrix getUnload(IMatrix e)
	;
	/** Returns the matrix with the material properties for unloading path of this Material at zero internal variable e.
	*@return a The matrix with the material properties for unloading path of this Material at zero internal variable e.
	*/
	public abstract IMatrix getUnload()
	;
	/** Returns a matrix with the secant material volumetric properties at the informed internal variable e
	* @param e a matrix representing the material point internal variable.
	* @return a matrix with the secant material volumetric properties at the informed internal variable e.
	*/
	public abstract IMatrix getPsVol(IMatrix e)
	;
	/** Returns a matrix with the tangent material volumetric properties at the informed internal variable e
	* @param e a matrix representing the material point internal variable.
	* @return a matrix with the tangent material volumetric properties at the informed internal variable e.
	*/
	public abstract IMatrix getPtVol(IMatrix e)
	;
	/** Returns a matrix with the material volumetric properties for unloading path of this Material at the informed internal variable e
	* @param e a matrix representing the material point internal variable.
	* @return a matrix with the material volumetric properties for unloading path of this Material at the informed internal variable e.
	*/
	public abstract IMatrix getPuVol(IMatrix e)
	;
	/** Returns a matrix with the secant material deviatoric properties at the informed internal variable e
	* @param e a matrix representing the material point internal variable.
	* @return a matrix with the secant material deviatoric properties at the informed internal variable e.
	*/
	public abstract IMatrix getPsDev(IMatrix e)
	;
	/** Returns a matrix with the tangent material deviatoric properties at the informed internal variable e
	* @param e a matrix representing the material point internal variable.
	* @return a matrix with the tangent material deviatoric properties at the informed internal variable e.
	*/
	public abstract IMatrix getPtDev(IMatrix e)
	;
	/** Returns a matrix with the material deviatoric properties for unloading path of this Material at the informed internal variable e
	* @param e a matrix representing the material point internal variable.
	* @return a matrix with the material deviatoric properties for unloading path of this Material at the informed internal variable e.
	*/
	public abstract IMatrix getPuDev(IMatrix e)
	;
	/** Returns a matrix with the secant material shear properties at the informed internal variable e
	* @param e a matrix representing the material point internal variable.
	* @return a matrix with the secant material shear properties at the informed internal variable e.
	*/
	public abstract IMatrix getPsShear(IMatrix e)
	;
	/** Returns a matrix with the tangent material shear properties at the informed internal variable e
	* @param e a matrix representing the material point internal variable.
	* @return a matrix with the tangent material shear properties at the informed internal variable e.
	*/
	public abstract IMatrix getPtShear(IMatrix e)
	;
	/** Returns a matrix with the material shear properties for unloading path of this Material at the informed internal variable e
	* @param e a matrix representing the material point internal variable.
	* @return a matrix with the material shear properties for unloading path of this Material at the informed internal variable e.
	*/
	public abstract IMatrix getPuShear(IMatrix e)
	;
	
	
	
	
}
