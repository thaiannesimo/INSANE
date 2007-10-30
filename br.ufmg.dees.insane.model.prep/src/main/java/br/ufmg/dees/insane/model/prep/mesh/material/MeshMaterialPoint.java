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
package br.ufmg.dees.insane.model.prep.mesh.material;

import java.io.Serializable;

import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVolume;

/**
 *A class representing MaterialPoint.<p>
 *
 *@author CENOURA!!!
 *@version 1.0
 *@since 04/05/2005
 */
public class MeshMaterialPoint implements Serializable{

	private static final long serialVersionUID = 1L;
	
	/** The label of this MaterialPoint. */
	protected String label;
    /** The IPoint3d of this MaterialPoint.*/
	protected IPoint3d point;
    /** The Material of this MaterialPoint.*/
	protected MeshMaterial material;
    /** The Volume of this MaterialPoint.*/
	protected IVolume volume;

    
    /**Constructs a MaterialPoint and sets its Ipoint3d, its constitutiveModel and its material.
     * @param p The IPoint3d of this MaterialPoint.
     * @param constm The constitutiveModel of this MaterialPoint.
     * @param mat The material of this MaterialPoint.
     */
    public MeshMaterialPoint(IPoint3d p, MeshMaterial mat) {
        this.point=p;
        this.material=mat;
        this.volume = new IVolume();
    }

    
    /**Returns the label of this MaterialPoint.
     * @return Returns the label of this MaterialPoint.
     */
    public String getLabel() {
        return label;
    }

    /** Sets the label of this MaterialPoint.
     * @param label The label to set.
     */
    public void setLabel(String label) {
        this.label = label;
    }

	
    /** Returns the material of this MaterialPoint.
     * @return Returns the material.
     */
    public MeshMaterial getMaterial() {
        return material;
    }
    /** Sets the material of this MaterialPoint.
     * @param material The material to set.
     */
    public void setMaterial(MeshMaterial material) {
        this.material = material;
    }
    /** Returns the IPoint3d of this MaterialPoint.
     * @return The IPoint3d of this MaterialPoint.
     */
    public IPoint3d getPoint() {
        return point;
    }
    /** Sets the IPoint3d of this MaterialPoint.
     * @param p The IPoint3d of this MaterialPoint.
     */
    public void setPoint(IPoint3d p) {
        this.point = p;
    }

    /** Sets the coordinates of this MaterialPoint.
     * @param p The array with this MaterialPoint coordinates.
     */
    public void setPoint(double y, double z) {
        IPoint3d p = new IPoint3d(0, y, z);
        this.point=p;
    }
    /** Returns the Volume of this MaterialPoint.
     * @return The Volume.
     */
    public IVolume getVolume() {
        return this.volume;
    }
    
    /** Returns the Volume Value of this MaterialPoint.
     * @return The Volume Value.
     */
    public double getVolumeValue() {
        return this.volume.volume();
    }
    
    /** Sets the volume of this MaterialPoint.
     * @param volume The volume of this MaterialPoint.
     */
    public void setVolume(double dx, double dy, double dz) {
        this.volume = new IVolume(dx, dy, dz);
    }
    
    /** Sets the volume of this MaterialPoint.
     * @param volume The volume of this MaterialPoint.
     */
    public void setVolume(IVolume v) {
        this.volume = v;
    }
    /** Sets the area of this MaterialPoint.
     * @param dx One side of this MaterialPoint area.
     * @param dy Other side of this MaterialPoint area.
     */
    public void setArea(double dy, double dz) {
        this.volume = new IVolume(dy, dz);
    }
    
    /** Sets the area of this MaterialPoint.
     * @param a The area of this MaterialPoint.
     */
    public void setArea(double a) {
        this.volume = new IVolume(a);
    }
}
