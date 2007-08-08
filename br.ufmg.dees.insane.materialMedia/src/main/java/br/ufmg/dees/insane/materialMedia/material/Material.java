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
import br.ufmg.dees.insane.util.IVector;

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
	public String getLabel()
	;
	
	
	/** Sets the label of this Material.
	*@param m The label of this Material.
	*/
	public abstract void setLabel(String m)
	;
    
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
	/** Returns a matrix with the material tangential volumetric, desviatoric and shear properties.
	* @param kv The most severe volumetric strain in the history of the microplane.
	* @param kd The most severe deviatoric strain in the history of the microplane.
	* @param kt The most severe shear strain vector in the history of the microplane.
	* @return a matrix with the material tangential volumetric, desviatoric and shear properties.
	*/
	public abstract IMatrix getTangComposedProperties(double kv, double kd, IVector kt)
	;
	/** Returns a matrix with the material secant volumetric, desviatoric and shear properties.
	* @param kv The most severe volumetric strain in the history of the microplane.
	* @param kd The most severe deviatoric strain in the history of the microplane.
	* @param kt The most severe shear strain vector in the history of the microplane.
	* @return a matrix with the material secant volumetric, desviatoric and shear properties.
	*/
	public abstract IMatrix getSecComposedProperties(double kv, double kd, IVector kt)
	;	
	/** Returns a matrix with the material unloading volumetric, desviatoric and shear properties.
	* @param kv The most severe volumetric strain in the history of the microplane.
	* @param kd The most severe deviatoric strain in the history of the microplane.
	* @param kt The most severe shear strain vector in the history of the microplane.
	* @return a matrix with the material unloading volumetric, desviatoric and shear properties.
	*/
	public abstract IMatrix getUnlComposedProperties(double kv, double kd, IVector kt)
	;
	/** Returns the partial derivative of the volumetric damage loading function w.r.t. their history parameters. 
     *@return The partial derivative of the volumetric damage loading function w.r.t. their history parameters.
     */
    public abstract double volDamageGrad(double ev)
    ;
    /** Returns the partial derivative of the deviatoric damage loading function w.r.t. their history parameters. 
     *@return The partial derivative of the deviatoric damage loading function w.r.t. their history parameters.
     */
    public abstract double devDamageGrad(double ed)
    ;
    /** Returns the partial derivative of the shear damage loading function w.r.t. their history parameters. 
     *@return The partial derivative of the shear damage loading function w.r.t. their history parameters.
     */
    public abstract double shearDamageGrad(IVector es)
    ;
    /** Returns the initial volumetric elasticity module.
     * @return The initial volumetric elasticity module.
     */
	public abstract double getEvo()
	;
	/** Returns the initial deviatoric elasticity module.
     * @return The initial deviatoric elasticity module.
     */
	public abstract double getEdo()
	;
	/** Returns the initial tangential elasticity module.
     * @return The initial tangential elasticity module.
     */
	public double getEto()
	;
	
}
