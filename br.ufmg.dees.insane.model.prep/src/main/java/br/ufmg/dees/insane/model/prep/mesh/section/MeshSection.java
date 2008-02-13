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
package br.ufmg.dees.insane.model.prep.mesh.section;

import java.io.Serializable;

import br.ufmg.dees.insane.model.prep.mesh.material.MeshMaterial;

/**
 * A class representing a cross section whose properties are given by the user.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 30/10/2006
 */

public class MeshSection implements Serializable {

	private static final long	serialVersionUID	= 1L;

	/** The label of this Section. */
	private String	label;

	/** The type of this Section. */
	private String	sectionType;

	/** The material of this Section. */
	private MeshMaterial material;

	/** The area of this Section. */
	private double area = 1.0;

	/**
	 * The moment of inertia about the local X axis of this Section. It is also
	 * known as the torsional moment of the Section.
	 */
	private double	ix	= 1.0;

	/** The moment of inertia about the local Y axis of this Section. */
	private double	iy	= 1.0;

	/** The moment of inertia about the local Z axis of this Section. */
	private double	iz	= 1.0;

	/**
	 * The height of the Section.
	 * <p>
	 * It's is initialized with the value 1 to avoid problems when calculating
	 * the equivalent nodal force for temperature changes.
	 */
	private double height = 1.0;

	/**
	 * The form factor related to displament in y direction.
	 * <p>
	 * If its value is 0, the shear deformations are ignored.
	 */
	private double formFactorY = 0;

	/**
	 * The form factor related to displament in z direction.
	 * <p>
	 * If its value is 0, the shear deformations are ignored.
	 */
	private double	formFactorZ	= 0;

	/**
	 * Returns the area of this Section.
	 * @return The area of this Section.
	 */
	public double getArea() {
		return (area);
	}

	/**
	 * Sets the area of this Section.
	 * @param a The area of this Section.
	 */
	public void setArea(double a) {
		area = a;
	}

	/**
	 * Returns the moment of inertia about the local X axis of this Section.
	 * @return The moment of inertia about the local X axis of this Section.
	 */
	public double getIx() {
		return (ix);
	}

	/**
	 * Sets the moment of inertia about the local X axis of this Section.
	 * @param a The moment of inertia about the local X axis of this Section.
	 */
	public void setIx(double a) {
		ix = a;
	}

	/**
	 * Returns the moment of inertia about the local Y axis of this Section.
	 * @return The moment of inertia about the local Y axis of this Section.
	 */
	public double getIy() {
		return (iy);
	}

	/**
	 * Sets the moment of inertia about the local Y axis of this Section.
	 * @param a The moment of inertia about the local Y axis of this Section.
	 */
	public void setIy(double a) {
		iy = a;
	}

	/**
	 * Returns the moment of inertia about the local Z axis of this Section.
	 * @return The moment of inertia about the local Z axis of this Section.
	 */
	public double getIz() {
		return (iz);
	}

	/**
	 * Sets the moment of inertia about the local Z axis of this Section.
	 * @param a The moment of inertia about the local Z axis of this Section.
	 */
	public void setIz(double a) {
		iz = a;
	}

	/**
	 * Returns the height of the Section.
	 * @return The height of the Section.
	 */
	public double getHeight() {
		return (height);
	}

	/**
	 * Sets the height of the Section.
	 * @param a The height of the Section.
	 */
	public void setHeight(double a) {
		height = a;
	}

	/**
	 * Returns the form factor related to displacement in y direction of the
	 * Section.
	 * @return The form factor related to displacement in y direction of the
	 * Section.
	 */
	public double getFormFactorY() {
		return (formFactorY);
	}

	/**
	 * Sets the form factor related to displacement in y direction of the
	 * Section.
	 * @param a The form factor related to displacement in y direction of the
	 * Section.
	 */
	public void setFormFactorY(double a) {
		formFactorY = a;
	}

	/**
	 * Returns the form factor related to displacement in z direction of the
	 * Section.
	 * @return The form factor related to displacement in z direction of the
	 * Section.
	 */
	public double getFormFactorZ() {
		return (formFactorZ);
	}

	/**
	 * Sets the form factor related to displacement in z direction of the
	 * Section.
	 * @param a The form factor related to displacement in z direction of the
	 * Section.
	 */
	public void setFormFactorZ(double a) {
		formFactorZ = a;
	}

	/**
	 * @return the label
	 */
	public String getLabel() {
		return label;
	}

	/**
	 * @param label the label to set
	 */
	public void setLabel(String label) {
		this.label = label;
	}

	/**
	 * @return the material
	 */
	public MeshMaterial getMaterial() {
		return material;
	}

	/**
	 * @param material the material to set
	 */
	public void setMaterial(MeshMaterial material) {
		this.material = material;
	}

	/**
	 * @return the sectionType
	 */
	public String getType() {
		return sectionType;
	}

	/**
	 * @param sectionType the sectionType to set
	 */
	public void setType(String sectionType) {
		this.sectionType = sectionType;
	}
}
