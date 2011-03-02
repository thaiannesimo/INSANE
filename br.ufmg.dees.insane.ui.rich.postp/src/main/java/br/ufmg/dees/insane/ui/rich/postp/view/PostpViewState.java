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
package br.ufmg.dees.insane.ui.rich.postp.view;

import java.awt.Color;
import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.commons.visualizable.CrackPathVisualizable;
import br.ufmg.dees.insane.geometry.geometricTransformations.projections.Axonometric;
import br.ufmg.dees.insane.geometry.geometricTransformations.projections.Projection;

/**
 * A class representing the state of the model.
 * @author Samuel Penna, Roque Pitangueira
 * @see postp.DesktopPostp
 * @see postp.DrawingArea
 * @since april 2005
 */
public class PostpViewState extends ViewState implements Serializable {

	private static final long serialVersionUID = 1L;

	private ContoursElementsResultsVisualizable elementsPlotContoursViewState;
	private DiagramVisualizable diagramViewState;
	private ContoursNodalResultsVisualizable nodalsPlotContoursViewState;
	private ScaleColorsVisualizable scaleColorsViewState;
	private MeshVisualizable meshVisualizable;
	private CrackPathVisualizable crackPathVisualizable;
	private MeshTriangleVisualizable meshTriangleVisualizable;
	private boolean isElementsSelected = false;
	private boolean isNodesSelected = false;
	private boolean isGaussSelected = false;
	private boolean allStepsOpt = true;
	private String name;
	private String path;
	private int stepGap = 1;
	private ArrayList<String> stepLoaded = new ArrayList<String>();
	private int currentStep;
	private boolean isAnimationActiveted = false;
	private boolean isModelExist = false;
	private boolean isDeformedOn = false;
	private boolean isGlobalAxisOn = true;
	private boolean isLocalAxisOn = false;
	private double rangeWidth = 2.0;
	private int fracDigits = 6;
	

	private Projection projection = new Axonometric(-30, 30);

	/**
	 * The class constructor.
	 */
	public PostpViewState() {
		super.setBgcolor(Color.BLACK);
		super.setGridColor(Color.GRAY);
		super.setGridIncrements(0.5, 0.5);
		super.setSnap(true);
		super.setGrid(true);
		currentStep = 0;
		elementsPlotContoursViewState = new ContoursElementsResultsVisualizable();
		diagramViewState = new DiagramVisualizable();
		nodalsPlotContoursViewState = new ContoursNodalResultsVisualizable();
		scaleColorsViewState = new ScaleColorsVisualizable();
		meshVisualizable = new MeshVisualizable();
		crackPathVisualizable = new CrackPathVisualizable();
		meshTriangleVisualizable = new MeshTriangleVisualizable();
	}

	/** {@inheritDoc} */
	public Projection getProjection() {
		return projection;
	}

	/** {@inheritDoc} */
	public void setProjection(Projection projection) {
		this.projection = projection;
	}

	/** {@inheritDoc} */
	public String getName() {
		return name;
	}

	/** {@inheritDoc} */
	public void setName(String name) {
		this.name = name;
	}

	/** {@inheritDoc} */
	public String getPath() {
		return path;
	}

	/** {@inheritDoc} */
	public void setPath(String path) {
		this.path = path;
	}

	/**
	 * The method returns the elementsPlotContoursViewState.
	 * @return the elementsPlotContoursViewState
	 */
	public ContoursElementsResultsVisualizable getElementsPlotContoursViewState() {
		return elementsPlotContoursViewState;
	}

	/**
	 * Set ContoursElementsResultsVisualizable to elementsPlotContoursViewState. 
	 * @param elementsPlotContoursViewState the elementsPlotContoursViewState to set
	 */
	public void setElementsPlotContoursViewState(ContoursElementsResultsVisualizable elementsPlotContoursViewState) {
		this.elementsPlotContoursViewState = elementsPlotContoursViewState;
	}

	/**
	 * The method returns the nodalsPlotContoursViewState.
	 * @return the nodalsPlotContoursViewState
	 */
	public ContoursNodalResultsVisualizable getNodalsPlotContoursViewState() {
		return nodalsPlotContoursViewState;
	}

	/**
	 * Set ContoursNodalResultsVisualizable to nodalsPlotContoursViewState. 
	 * @param nodalsPlotContoursViewState the nodalsPlotContoursViewState to set
	 */
	public void setNodalsPlotContoursViewState(ContoursNodalResultsVisualizable nodalsPlotContoursViewState) {
		this.nodalsPlotContoursViewState = nodalsPlotContoursViewState;
	}

	/**
	 * The method returns the scaleColorsViewState.
	 * @return the scaleColorsViewState
	 */
	public ScaleColorsVisualizable getScaleColorsViewState() {
		return scaleColorsViewState;
	}

	/**
	 * Set ScaleColorsVisualizable to scaleColorsViewState. 
	 * @param scaleColorsViewState the scaleColorsViewState to set
	 */
	public void setScaleColorsViewState(ScaleColorsVisualizable scaleColorsViewState) {
		this.scaleColorsViewState = scaleColorsViewState;
	}

	/**
	 * The method returns the meshVisualizable.
	 * @return the meshVisualizable
	 */
	public MeshVisualizable getMeshVisualizable() {
		return meshVisualizable;
	}

	/**
	 * Set MeshVisualizable to meshVisualizable. 
	 * @param meshVisualizable the meshVisualizable to set
	 */
	public void setMeshVisualizable(MeshVisualizable meshVisualizable) {
		this.meshVisualizable = meshVisualizable;
	}

	/**
	 * The method returns the isElementsSelected.
	 * @return the isElementsSelected
	 */
	public boolean isElementsSelected() {
		return isElementsSelected;
	}

	/**
	 * Set boolean to isElementsSelected. 
	 * @param isElementsSelected the isElementsSelected to set
	 */
	public void setElementsSelected(boolean isElementsSelected) {
		this.isElementsSelected = isElementsSelected;
	}

	/**
	 * The method returns the isNodesSelected.
	 * @return the isNodesSelected
	 */
	public boolean isNodesSelected() {
		return isNodesSelected;
	}

	/**
	 * Set boolean to isNodesSelected. 
	 * @param isNodesSelected the isNodesSelected to set
	 */
	public void setNodesSelected(boolean isNodesSelected) {
		this.isNodesSelected = isNodesSelected;
	}

	/**
	 * The method returns the isGaussSelected.
	 * @return the isGaussSelected
	 */
	public boolean isGaussSelected() {
		return isGaussSelected;
	}

	/**
	 * Set boolean to isGaussSelected. 
	 * @param isGaussSelected the isGaussSelected to set
	 */
	public void setGaussSelected(boolean isGaussSelected) {
		this.isGaussSelected = isGaussSelected;
	}

	/**
	 * The method returns the allStepsOpt.
	 * @return the allStepsOpt
	 */
	public boolean isAllStepsOpt() {
		return allStepsOpt;
	}

	/**
	 * Set boolean to allStepsOpt. 
	 * @param allStepsOpt the allStepsOpt to set
	 */
	public void setAllStepsOpt(boolean allStepsOpt) {
		this.allStepsOpt = allStepsOpt;
	}

	/**
	 * The method returns the stepGap.
	 * @return the stepGap
	 */
	public int getStepGap() {
		return stepGap;
	}

	/**
	 * Set int to stepGap. 
	 * @param stepGap the stepGap to set
	 */
	public void setStepGap(int stepGap) {
		this.stepGap = stepGap;
	}

	/**
	 * The method returns the stepLoaded.
	 * @return the stepLoaded
	 */
	public ArrayList<String> getStepLoaded() {
		return stepLoaded;
	}

	/**
	 * Set ArrayList to stepLoaded. 
	 * @param stepLoaded the stepLoaded to set
	 */
	public void setStepLoaded(ArrayList<String> stepLoaded) {
		this.stepLoaded = stepLoaded;
	}

	/**
	 * The method returns the currentStep.
	 * @return the currentStep
	 */
	public int getCurrentStep() {
		return currentStep;
	}

	/**
	 * Set int to currentStep. 
	 * @param currentStep the currentStep to set
	 */
	public void setCurrentStep(int currentStep) {
		this.currentStep = currentStep;
	}

	/**
	 * The method returns the isAnimationActiveted.
	 * @return the isAnimationActiveted
	 */
	public boolean isAnimationActiveted() {
		return isAnimationActiveted;
	}

	/**
	 * Set boolean to isAnimationActiveted. 
	 * @param isAnimationActiveted the isAnimationActiveted to set
	 */
	public void setAnimationActiveted(boolean isAnimationActiveted) {
		this.isAnimationActiveted = isAnimationActiveted;
	}

	/**
	 * The method returns the isModelExist.
	 * @return the isModelExist
	 */
	public boolean isModelExist() {
		return isModelExist;
	}

	/**
	 * Set boolean to isModelExist. 
	 * @param isModelExist the isModelExist to set
	 */
	public void setModelExist(boolean isModelExist) {
		this.isModelExist = isModelExist;
	}

	/**
	 * The method returns the isDeformedOn.
	 * @return the isDeformedOn
	 */
	public boolean isDeformedOn() {
		return isDeformedOn;
	}

	/**
	 * Set boolean to isDeformedOn. 
	 * @param isDeformedOn the isDeformedOn to set
	 */
	public void setDeformedOn(boolean isDeformedOn) {
		this.isDeformedOn = isDeformedOn;
	}

	/**
	 * The method returns the isGlobalAxisOn.
	 * @return the isGlobalAxisOn
	 */
	public boolean isGlobalAxisOn() {
		return isGlobalAxisOn;
	}

	/**
	 * Set boolean to isGlobalAxisOn. 
	 * @param isGlobalAxisOn the isGlobalAxisOn to set
	 */
	public void setGlobalAxisOn(boolean isGlobalAxisOn) {
		this.isGlobalAxisOn = isGlobalAxisOn;
	}

	/**
	 * The method returns the isLocalAxisOn.
	 * @return the isLocalAxisOn
	 */
	public boolean isLocalAxisOn() {
		return isLocalAxisOn;
	}

	/**
	 * Set boolean to isLocalAxisOn. 
	 * @param isLocalAxisOn the isLocalAxisOn to set
	 */
	public void setLocalAxisOn(boolean isLocalAxisOn) {
		this.isLocalAxisOn = isLocalAxisOn;
	}

	/**
	 * The method returns the rangeWidth.
	 * @return the rangeWidth
	 */
	public double getRangeWidth() {
		return rangeWidth;
	}

	/**
	 * Set double to rangeWidth. 
	 * @param rangeWidth the rangeWidth to set
	 */
	public void setRangeWidth(double rangeWidth) {
		this.rangeWidth = rangeWidth;
	}

	/**
	 * The method returns the fracDigits.
	 * @return the fracDigits
	 */
	public int getFracDigits() {
		return fracDigits;
	}

	/**
	 * Set int to fracDigits. 
	 * @param fracDigits the fracDigits to set
	 */
	public void setFracDigits(int fracDigits) {
		this.fracDigits = fracDigits;
	}

	/**The method return the getMeshTriangleVisualizable.
	 * @return the meshTriangleVisualizable
	 */
	public MeshTriangleVisualizable getMeshTriangleVisualizable() {
		return meshTriangleVisualizable;
	}

	/**The method sets the MeshTriangleVisualizable.
	 * @param meshTriangleVisualizable the meshTriangleVisualizable to set
	 */
	public void setMeshTriangleVisualizable(MeshTriangleVisualizable meshTriangleVisualizable) {
		this.meshTriangleVisualizable = meshTriangleVisualizable;
	}

	/**
	 * @return the diagramViewState
	 */
	public DiagramVisualizable getDiagramViewState() {
		return diagramViewState;
	}

	/**
	 * @param diagramViewState the diagramViewState to set
	 */
	public void setDiagramViewState(DiagramVisualizable diagramViewState) {
		this.diagramViewState = diagramViewState;
	}

	/**
	 * @return v.
	 */
	public CrackPathVisualizable getCrackPathVisualizable() {
		return crackPathVisualizable;
	}

	/**
	 * @param crackPathVisualizable v
	 */
	public void setCrackPathVisualizable(CrackPathVisualizable crackPathVisualizable) {
		this.crackPathVisualizable = crackPathVisualizable;
	}

}
