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

import java.util.HashMap;

import br.ufmg.dees.insane.util.IMatrix;

/**
*A class representing a spring material.
*
*@author Fonseca, Flavio & Pitangueira, Roque
*@version 1.0
*@since September 2003
*/

public class MSpring  implements Material {
	
    /** The label of this Material.*/
	protected String label;
    
    /** The values of this Material. */
    protected HashMap materialValues;
   
	/** The stiffness of this MSpring.
	* They are related to these displacements: <i>Dx, Dy, Dz, Rx, Ry, Rz</i>*/
	protected double[] stiffness = new double[6];
	
	
	/** Constructs a MSpring material and sets its type to "MSpring".*/
	public MSpring() {
		label = "MSpring";
	};
	
	
	/** Returns the stiffness of this MSpring at the specified position.
	*@return The stiffness of this MSpring at the specified position.
	*/
	public double getStiffness(int a){
		return (stiffness[a]);
	};
	
	/** Sets the stiffness of this MSpring at the specified position.
	*@param a The position of the desired stiffness.
	*@param b The stiffness of this MSpring at the specified position.
	*/
	public void setStiffness(int a, double b){
		stiffness[a] = b;
	}

    
//	********************************************************************************
	
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt()
     */
    public IMatrix getPt() {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPt(br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getPt(IMatrix e) {
        // TODO Auto-generated method stub
        return null;
    }

 
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs()
     */
    public IMatrix getPs() {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getPs(br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getPs(IMatrix e) {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getUnload()
     */
    public IMatrix getUnload() {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getUnload(br.ufmg.dees.insane.util.IMatrix)
     */
    public IMatrix getUnload(IMatrix e) {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getLabel()
     */
    public String getLabel() {
        return label;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#setLabel(java.lang.String)
     */
    public void setLabel(String m) {
        this.label = m;
    };

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getMaterialValues(java.lang.String)
     */
    public Double getMaterialValues(String key) {
        // TODO Auto-generated method stub
        return null;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#materialValuesContainsKey(java.lang.String)
     */
    public boolean materialValuesContainsKey(String key) {
        // TODO Auto-generated method stub
        return false;
    }
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#setMaterialValues(java.lang.String, double)
     */
    public void setMaterialValues(String key, double d) {
        // TODO Auto-generated method stub
    }


//	/* (non-Javadoc)
//	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getColor()
//	 */
//	public Color getColor() {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//
//	/* (non-Javadoc)
//	 * @see br.ufmg.dees.insane.materialMedia.material.Material#setColor(java.awt.Color)
//	 */
//	public void setColor(Color color) {
//		// TODO Auto-generated method stub
//		
//	}
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.materialMedia.material.Material#getMaterialValues()
     */
    public HashMap getMaterialValues() {
        return this.materialValues;
    }


	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPsDev(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPsDev(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}


	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPsShear(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPsShear(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}


	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPsVol(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPsVol(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}


	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPtDev(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPtDev(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}


	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPtShear(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPtShear(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}


	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPtVol(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPtVol(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}


	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPuDev(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPuDev(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}


	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPuShear(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPuShear(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}


	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getPuVol(br.ufmg.dees.insane.util.IMatrix)
	 */
	public IMatrix getPuVol(IMatrix e) {
		// TODO Auto-generated method stub
		return null;
	}

}