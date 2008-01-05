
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

/** 
 * A class representing a MeshRetangularSection
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 30/10/2006
 */
/**
 * @author Reginaldo
 *
 */
/**
 * @author Reginaldo
 *
 */
/**
 * @author Reginaldo
 *
 */
public class MeshRetangularSection extends MeshSection implements Serializable {

	private static final long serialVersionUID = 1L;
	
	private double b;
	private double h;
	
	/**
	 * @return the b
	 */
	public double getB() {
		return b;
	}
	/**
	 * @param b the b to set
	 */
	public void setB(double b) {
		this.b = b;
	}
	/**
	 * @return the h
	 */
	public double getH() {
		return h;
	}
	/**
	 * @param h the h to set
	 */
	public void setH(double h) {
		this.h = h;
	}
	

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.prep.mesh.section.MeshSection#getArea()
	 */
	public double getArea()
	{
	    double area = b * h;
	    return area;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.prep.mesh.section.MeshSection#getIx()
	 */
	public double getIx()
	{
	    double Ix = ((b * h) / 12) * ( Math.pow(b,2) + Math.pow(h,2) );
	    return Ix;
	}
	  

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.prep.mesh.section.MeshSection#getIy()
	 */
	public double getIy()
	{
	    double Iy = h * Math.pow(b,3) / 12;
	    return Iy;
	} 
	

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.prep.mesh.section.MeshSection#getIz()
	 */
	public double getIz()
	{
	    double Iz = b * Math.pow(h,3) / 12;
	    return Iz;
	}
}
