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
package br.ufmg.dees.insane.model.femModel.spatialAverage;

import java.util.ArrayList;
import java.util.Iterator;

import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.weightFunction.alpha.Alpha;

/**
 * A class representing a spatial average applied to nonLocalModels, mfreeModels, xfemModel, gfemModels etc.
 * @author Samuel Silva Penna
 * @since October 2010 (12/10/2010)
 */
public class NonLocalModelAverage extends SpatialAverage{

	private IPoint3d origin;
	private ArrayList<Degeneration> degenerations;
	private String key;
	private Alpha distributionFunction;
	
	public NonLocalModelAverage(){
		
	}
	
	/**
	 * @return the vector containing the average values.
	 */
	public IVector getSpatialAverage() {
		IVector aux = (IVector)this.degenerations.get(0).getRepresentation().getConstitutiveVariables().get(this.getKey());
		IVector average = new IVector(aux.getSize());
		double volume = 0.0;
		Iterator<Degeneration> it = this.degenerations.iterator();
		while(it.hasNext()){
			Degeneration dg = it.next();
			IVector v = (IVector)dg.getRepresentation().getConstitutiveVariables().get(this.getKey());
			IPoint3d s = dg.getRepresentation().getCartesianCoords();
			distributionFunction.setOrigin(this.getOrigin());
			double alpha = distributionFunction.getValue(s);
			v.scale(alpha);
			average.add(v);
			volume+=alpha;
		}
		average.scale(1.0/volume);
		return average;
	}

	/**
	 * @return the volume of the spatial distribution.
	 */
	public double getVolume() {
		double volume = 0.0;
		Iterator<Degeneration> it = this.degenerations.iterator();
		while(it.hasNext()){
			Degeneration dg = it.next();
			IPoint3d s = dg.getRepresentation().getCartesianCoords();
			distributionFunction.setOrigin(this.getOrigin());
			double alpha = distributionFunction.getValue(s);
			volume+=alpha;
		}
		return volume;
	}

	/**
	 * Return the IPoint3d.
	 * @return the origin the IPoint3d.
	 */
	public IPoint3d getOrigin() {
		return origin;
	}

	/**
	 * Set the IPoint3d to origin.
	 * @param origin the origin to set
	 */
	public void setOrigin(IPoint3d origin) {
		this.origin = origin;
	}
	
	/**
	 * Return the ArrayList<Degeneration>.
	 * @return the degenerations the ArrayList<Degeneration>.
	 */
	public ArrayList<Degeneration> getDegenerations() {
		return degenerations;
	}

	/**
	 * Set the ArrayList<Degeneration> to degenerations.
	 * @param degenerations the degenerations to set
	 */
	public void setDegenerations(ArrayList<Degeneration> degenerations) {
		this.degenerations = degenerations;
	}

	/**
	 * Return the String.
	 * @return the key the String.
	 */
	public String getKey() {
		return key;
	}

	/**
	 * Set the String to key.
	 * @param key the key to set
	 */
	public void setKey(String key) {
		this.key = key;
	}

	/**
	 * Return the Alpha.
	 * @return the distributionFunction the Alpha.
	 */
	public Alpha getDistributionFunction() {
		return distributionFunction;
	}

	/**
	 * Set the Alpha to distributionFunction.
	 * @param distributionFunction the distributionFunction to set
	 */
	public void setDistributionFunction(Alpha distributionFunction) {
		this.distributionFunction = distributionFunction;
	}
	
}
