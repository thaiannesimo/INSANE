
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
 * A class representing a MeshISection
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 30/10/2006
 */
public class MeshISection extends MeshSection implements Serializable {

	private static final long serialVersionUID = 1L;
	
	private double bf;
	private double d;
	private double tf;
	private double tw;
	private double h1;
	/**
	 * @return the bf
	 */
	public double getBf() {
		return bf;
	}
	/**
	 * @param bf the bf to set
	 */
	public void setBf(double bf) {
		this.bf = bf;
	}
	/**
	 * @return the h
	 */
	public double getD() {
		return d;
	}
	/**
	 * @param h the h to set
	 */
	public void setD(double d) {
		this.d = d;
	}
	/**
	 * @return the tf
	 */
	public double getTf() {
		return tf;
	}
	/**
	 * @param tf the tf to set
	 */
	public void setTf(double tf) {
		this.tf = tf;
	}
	/**
	 * @return the tw
	 */
	public double getTw() {
		return tw;
	}
	/**
	 * @param tw the tw to set
	 */
	public void setTw(double tw) {
		this.tw = tw;
	}
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.prep.mesh.section.MeshSection#getArea()
	 */
	public double getArea()
	{
		h1 = d - 2 * tf;
	    double area = (bf * d) - (h1 * (bf - tw));
	    return area;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.prep.mesh.section.MeshSection#getIx()
	 */
	public double getIx()
	{
	    double Ix = 0.0;
	    return Ix;
	}
	  

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.prep.mesh.section.MeshSection#getIy()
	 */
	public double getIy()
	{
		h1 = d - 2 * tf;
	    double t1, t2, t3;
	    t1 = tw*Math.pow(h1,3)/12;
	    t2 = bf*Math.pow(tf,3)/12;
	    t3 = (h1 + tf) / 2;
	    double Iy = t1 + 2*(t2 + bf*tf*Math.pow(t3,2));    
	    return Iy;
	} 
	

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.prep.mesh.section.MeshSection#getIz()
	 */
	public double getIz()
	{
		h1 = d - 2 * tf;
	    double Iz = (2*tf*Math.pow(bf,3)/12) + (h1*Math.pow(tw,3)/12);
	    return Iz;
	}	
}
