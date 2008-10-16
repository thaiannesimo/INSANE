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
package br.ufmg.dees.insane.ui.rich.crossSection.model;

import java.util.ArrayList;

import br.ufmg.dees.insane.materialMedia.degeneration.CrossSection;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.util.geometry.IPolygon;


/**
 * @author Débora Cordeiro
 *
 */
public class DiscreteCrossSectionModel {
	
	Degeneration DG = new CrossSection();
	ArrayList<IPolygon> polyList = new ArrayList<IPolygon>();
	
	public DiscreteCrossSectionModel() {
		
	}
	
	/**
	 * @param dg
	 * @param polyList
	 */
	public DiscreteCrossSectionModel(Degeneration dg, ArrayList<IPolygon> polyList) {
		DG = dg;
		this.polyList = polyList;
	}
	
	
	/**
	 * @param dg
	 */
	public DiscreteCrossSectionModel(Degeneration dg) {
		DG = dg;
	}

	/**
	 * @return the dG
	 */
	public Degeneration getDG() {
		return DG;
	}

	/**
	 * @param dg the dG to set
	 */
	public void setDG(Degeneration dg) {
		DG = dg;
	}
	/**
	 * @return the polyList
	 */
	public ArrayList<IPolygon> getPolyList() {
		return polyList;
	}
	/**
	 * @param polyList the polyList to set
	 */
	public void setPolyList(ArrayList<IPolygon> polyList) {
		this.polyList = polyList;
	}
	
}
