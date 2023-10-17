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

package br.ufmg.dees.insane.materialmedia.materialdescription;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**
 * A class representing distributed phase data
 * 
 * @author Matheus Moreno Fortes
 * @since October 2023 (09/10/2023)
 */
public abstract class PhaseData {

	private String basedSection;
	private String regionHeterogeneity;
	private String sectionPhase;
	private double percentage;
	private double areaBasedSection;
	private String typePhaseData;
	private String labelPhaseData;
	private ArrayList<Double> aggregateDiameters;
	private double fullerNumber;
	private String shapePhase;
	
	public PhaseData() {
	}
	
	public static PhaseData createInstance(String st) {
		PhaseData phaseData = null;
		
	    if (st.equals(FullerGranulometry.class.getSimpleName())) {
	        return new FullerGranulometry();
	     } 
		
		return phaseData;
	}
	
	
	public String getBasedSection() {
		return basedSection;
	}

	public void setBasedSection(String basedSection) {
		this.basedSection = basedSection;
	}

	public String getSectionPhase() {
		return sectionPhase;
	}

	public void setSectionPhase(String sectionPhase) {
		this.sectionPhase = sectionPhase;
	}

	public String getRegionHeterogeneity() {
		return regionHeterogeneity;
	}

	public void setRegionHeterogeneity(String regionHeterogeneity) {
		this.regionHeterogeneity = regionHeterogeneity;
	}

	public double getPercentage() {
		return percentage;
	}

	public void setPercentage(double percentage) {
		this.percentage = percentage;
	}
	
	public double getAreaBasedSection() {
		return areaBasedSection;
	}

	public void setAreaBasedSection(double areaBasedSection) {
		this.areaBasedSection = areaBasedSection;
	}

	public String getTypePhaseData() {
		return typePhaseData;
	}

	public void setTypePhaseData(String typePhaseData) {
		this.typePhaseData = typePhaseData;
	}
		
	public String getLabel() {
		return labelPhaseData;
	}

	public void setLabel(String labelPhaseData) {
		this.labelPhaseData = labelPhaseData;
	}

	public ArrayList<Double> getAggregateDiameters() {
		return aggregateDiameters;
	}
	
	public void setAggregateDiameters(ArrayList<Double> aggregateDiameters) {
		this.aggregateDiameters = aggregateDiameters;
	}
	
	public double getFullerNumber() {
		return fullerNumber;
	}
	
	public void setFullerNumber(double fullerNumber) {
		this.fullerNumber = fullerNumber;
	}

	public String getShapePhase() {
		return shapePhase;
	}
	public void setShapePhase(String shapePhase) {
		this.shapePhase = shapePhase;
	}
	
	public abstract ArrayList<Double> sizeGeneration();
	
}
