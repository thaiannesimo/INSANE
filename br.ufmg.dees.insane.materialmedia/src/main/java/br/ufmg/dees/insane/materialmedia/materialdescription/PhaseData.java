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

import java.util.ArrayList;

/**
 * A class representing distributed phase data
 * 
 * @author Matheus Moreno Fortes
 * @since October 2023 (09/10/2023)
 */
public abstract class PhaseData {

	private String regionHeterogeneity;
	private String inclusionPhase;
	private String matrixPhase;
	private double percentage;
	private double areaRegionHeterogeneity;
	private String typePhaseData;
	private String labelPhaseData;
	private ShapePhase shapePhase;
	
	public PhaseData() {
	}
	
	public static PhaseData createInstance(String st) {
		PhaseData phaseData = null;
	    if (st.equals(FullerGranulometry.class.getSimpleName())) {
	        return new FullerGranulometry();
	     } 
	    if (st.equals(FixedAggregates.class.getSimpleName())) {
	        return new FixedAggregates();
	     } 
	    if (st.equals(IndirectMethod.class.getSimpleName())) {
	        return new IndirectMethod();
	     } 
		return phaseData;
	}

	public String getInclusionPhase() {
		return inclusionPhase;
	}

	public void setInclusionPhase(String sectionPhase) {
		this.inclusionPhase = sectionPhase;
	}
	
	public String getMatrixPhase() {
		return matrixPhase;
	}

	public void setMatrixPhase(String matrixPhase) {
		this.matrixPhase = matrixPhase;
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
	
	public double getAreaRegionHeterogeneity() {
		return areaRegionHeterogeneity;
	}

	public void setAreaRegionHeterogeneity(double areaRegionHeterogeneity) {
		this.areaRegionHeterogeneity = areaRegionHeterogeneity;
	}

	public String getTypePhaseData() {
		return typePhaseData;
	}

	public void setTypePhaseData(String typePhaseData) {
		this.typePhaseData = typePhaseData;
	}
	
	public String getLabelPhaseData() {
		return labelPhaseData;
	}

	public void setLabelPhaseData(String labelPhaseData) {
		this.labelPhaseData = labelPhaseData;
	}

	public ShapePhase getShapePhase() {
		return shapePhase;
	}

	public void setShapePhase(ShapePhase shapePhase) {
		this.shapePhase = shapePhase;
	}

	public abstract ArrayList<Double> sizeGeneration();
	
}
