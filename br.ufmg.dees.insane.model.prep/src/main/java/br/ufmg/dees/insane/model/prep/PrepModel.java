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
package br.ufmg.dees.insane.model.prep;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.util.geometry.Curve;

/**
 * This class represents the model for the pre-processor.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 17/08/2007
 * @version 11/09/2007
 */
public class PrepModel extends Observable implements Serializable {

	private static final long		serialVersionUID	= 1L;
	private String					name;
	private String					path				= new String();
	private String					fileParent			= new String();
	private Boolean					hasFile				= false;
	private Boolean					isModified			= false;
	private HalfEdgeDataStructure	dataStructure		= new HalfEdgeDataStructure();
	private ArrayList<Curve>		tempCurveList		= new ArrayList<Curve>();

// ****************************************************************************

	/** 
	 * Sets the path where the model is saved.
	 * @param ph The path.
	 */
	public void setPath(String ph) {
		this.path = ph;
	}


	/** 
	 * Gets the path where the model is saved.
	 * @return path
	 */
	public String getPath() {
		return this.path;
	}
	
// ****************************************************************************	
	
	/**
	 * @return the fileParent
	 */
	public String getFileParent() {
		return fileParent;
	}

	/**
	 * @param fileParent the fileParent to set
	 */
	public void setFileParent(String fileParent) {
		this.fileParent = fileParent;
	}	

// ****************************************************************************

	/** 
	 * Sets the name of the model.
	 * @param name The name of the model.
	 */
	public void setName(String name) {
		this.name = name;
	}

// ****************************************************************************

	/**
	 * Returns the name of the model.
	 * @return name
	 */
	public String getName() {
		return this.name;
	}

	/** 
	 * Informs the model that it has a file saved on disk.
	 * @param s The value true or false.
	 */
	public void setHasFile(Boolean s) {
		this.hasFile = s;
	}

// ****************************************************************************

	/** 
	 * Verify if the model has a file.
	 * @return hasFile
	 */
	public Boolean hasFile() {
		return this.hasFile;
	}

// ****************************************************************************

	/** 
	 * Informs the model that it has changes. 
	 * @param m The value true or false.
	 */
	public void setIsModified(Boolean m) {
		this.isModified = m;
	}

// ****************************************************************************

	/** 
	 * Verify if the model has changes.
	 * @return isModified
	 */
	public Boolean isModified() {
		return this.isModified;
	}

// ****************************************************************************

	/** 
	 * Returns the data structure (HalfEdge) of the model.
	 * @return dataStructure
	 */
	public HalfEdgeDataStructure getDataStructure() {
		return this.dataStructure;
	}

// ****************************************************************************

	/** It sets the data structure (HalfEdge) to the model.
	 * @param heds The HalfEdgeDataStructure.
	 */
	public void setDataStructure(HalfEdgeDataStructure heds) {
		this.dataStructure = heds;
	}

// ****************************************************************************

	/** Updates the model. */
	public void update() {
		this.setChanged();
		this.hasChanged();
		this.notifyObservers();
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public synchronized void addObserver(Observer arg0) {
		super.addObserver(arg0);
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public synchronized void deleteObserver(Observer arg0) {
		super.deleteObserver(arg0);
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public synchronized void deleteObservers() {
		super.deleteObservers();
	}

// ****************************************************************************

	/**
	 * @return the tempCurveList
	 */
	public ArrayList<Curve> getTempCurveList() {
		return tempCurveList;
	}

// ****************************************************************************
	/**
	 * @param tempCurveList the tempCurveList to set
	 */
	public void setTempCurveList(ArrayList<Curve> tempCurveList) {
		this.tempCurveList = tempCurveList;
	}

// ****************************************************************************
}
