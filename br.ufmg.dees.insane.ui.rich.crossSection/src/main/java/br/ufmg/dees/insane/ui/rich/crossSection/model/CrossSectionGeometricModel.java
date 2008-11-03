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

import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

public abstract class CrossSectionGeometricModel {

	private Degeneration degeneration;
	private ArrayList<IPoint3d> pointList = new ArrayList<IPoint3d>();

	/**
	 * The Constructor method for this class.
	 */
	public CrossSectionGeometricModel() {

	}

	/**
	 * The Constructor method for this class.
	 * @param pointList the point list
	 */
	public CrossSectionGeometricModel(ArrayList<IPoint3d> pointList) {
		this.pointList = pointList;
	}

	public abstract PrescribedDegeneration calculateProperties();

	/**
	 * @return the pointList
	 */
	public ArrayList<IPoint3d> getPointList() {
		return pointList;
	}

	/**
	 * @param pointList the pointList to set
	 */
	public void setPointList(ArrayList<IPoint3d> pointList) {
		this.pointList = pointList;
	}

	/**
	 * @return the degeneration
	 */
	public Degeneration getDegeneration() {
		return degeneration;
	}

	/**
	 * @param degeneration the degeneration to set
	 */
	public void setDegeneration(Degeneration degeneration) {
		this.degeneration = degeneration;
	}

}
