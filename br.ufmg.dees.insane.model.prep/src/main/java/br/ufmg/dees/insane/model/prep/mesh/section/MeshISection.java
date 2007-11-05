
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

/** 
 * A class representing a MeshISection
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 30/10/2006
 */
public class MeshISection extends MeshSection {

	private static final long serialVersionUID = 1L;
	
	private double bf;
	private double h;
	private double tf;
	private double tw;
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
	public double getH() {
		return h;
	}
	/**
	 * @param h the h to set
	 */
	public void setH(double h) {
		this.h = h;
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


}
