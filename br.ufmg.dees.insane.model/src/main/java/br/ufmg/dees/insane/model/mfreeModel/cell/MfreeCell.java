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

package br.ufmg.dees.insane.model.mfreeModel.cell;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;


/**
 * A class representing a Mesh Free cell.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since May 2009, last modified September 2009
 **/
public abstract class MfreeCell extends Element {

	private static final long serialVersionUID = 1L;
	
//	/** {@inheritDoc} */
//	@Override
//	public void addDegeneration(Degeneration dg) {
//		// TODO Auto-generated constructor stub
//	}
//	
//	/** {@inheritDoc} */
//	@Override
//	public void initDegenerations() {
//		// TODO Auto-generated constructor stub
//	}
//	
//	/** {@inheritDoc} */
//	@Override
//	public double getElmCoefficient() {
//		return 1.0;
//	}
//	
//	/** {@inheritDoc} */
//	@Override
//	public IVector extrapolatesToNodes(ArrayList<INaturalCoords> natCoords, ArrayList<Double> value) {
//		// TODO Auto-generated constructor stub
//		return null;
//	}
//	
//	/** {@inheritDoc} */
//	@Override
//	public boolean isCombinable(AnalysisModel am) {
//		if (am instanceof Plane) {
//			return true;
//		}
//		return false;
//	}
//
//	/** {@inheritDoc} */
//	@Override
//	public void update() {
//		ListIterator<Degeneration> mps = getDegenerations().listIterator();
//		while (mps.hasNext()) {
//			Degeneration degeneration = mps.next();
//			degeneration.update();
//		}
//	}
	
	/**
	 *  
	 */
	public MfreeCell() {
		// TODO Auto-generated constructor stub
	}

	/**
	 * Cell's support domain, which is a list of all field nodes whose
	 * influence domains touch the cell's interior or boundaries.
	 */
	private ArrayList<MfreeNode> sd;
	
	/**
	 * Sets cell's support domain, which is comprised of all field nodes whose
	 * influence domains touch the cell's interior or boundaries.
	 * @param nodes The nodes.
	 */
	public void setSupportDomain(ArrayList<MfreeNode> nodes) {
		this.sd = nodes;
	}
	
	/**
	 * Gets cell's support domain.
	 * @return This cell's support domain.
	 */
	public  ArrayList<MfreeNode> getSupportDomain() {
		return this.sd;
	}
}
