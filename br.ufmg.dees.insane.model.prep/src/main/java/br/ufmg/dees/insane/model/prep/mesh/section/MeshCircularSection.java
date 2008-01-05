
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
 * A class representing a MeshCircularSection
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 30/10/2006
 */
public class MeshCircularSection extends MeshSection implements Serializable {

	private static final long serialVersionUID = 1L;
	
	private double raio;

	/**
	 * @return the raio
	 */
	public double getRaio() {
		return raio;
	}

	/**
	 * @param raio the raio to set
	 */
	public void setRaio(double raio) {
		this.raio = raio;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.prep.mesh.section.MeshSection#getArea()
	 */
	public double getArea()
	{
	    return Math.PI * raio * raio;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.prep.mesh.section.MeshSection#getIx()
	 */
	public double getIx()
	{
		return Math.PI * Math.pow(raio,4) / 2;
	}
	  

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.prep.mesh.section.MeshSection#getIy()
	 */
	public double getIy()
	{
	    return Math.PI * Math.pow(raio,4) / 4;
	} 
	

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.prep.mesh.section.MeshSection#getIz()
	 */
	public double getIz()
	{
	    return Math.PI * Math.pow(raio,4) / 4;
	}	
}
