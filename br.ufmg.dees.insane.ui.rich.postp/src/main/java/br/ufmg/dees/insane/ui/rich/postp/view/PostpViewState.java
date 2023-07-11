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

import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.commons.visualizable.CrackPathVisualizable;
import br.ufmg.dees.insane.geometry.geometrictransformations.projections.Axonometric;
import br.ufmg.dees.insane.geometry.geometrictransformations.projections.Projection;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing the view state of the model.
 * 
 * @author Penna, Samuel & Pitangueira, Roque
 * @since october 2008
 */
public class PostpViewState extends ViewState implements Serializable {

  private static final long serialVersionUID = 1L;

  private DiagramVisualizable diagramViewState;
  private InfluenceLineVisualizable influenceLineViewState;
  private ContoursNodalResultsVisualizable nodalsPlotContoursViewState;
  private ContoursElementsResultsVisualizable elementsPlotContoursViewState;
  private ScaleColorsVisualizable scaleColorsViewState;
  private CrackPathVisualizable crackPathVisualizable;
  private MeshVisualizable meshVisualizable;
  private DirectionDiscontinuitySurfaceVisualizable directionDiscontinuitySurfaceVisualizable = new DirectionDiscontinuitySurfaceVisualizable();
  private boolean isBackgroundDefault = true;
  private boolean isElementsSelected = false;
  private boolean isNodesSelected = false;
  private boolean isGaussSelected = false;
  private boolean allStepsOpt = true;
  private String name;
  private String path;
  private int stepGap = 1;
  private ArrayList<String> stepLoaded = new ArrayList<String>();
  private String currentStep;
  private boolean isAnimationActiveted = false;
  private boolean isModelExist = false;
  private boolean isDeformedOn = false;
  private boolean isGlobalAxisOn = true;
  private boolean isLocalAxisOn = false;
  private float rangeWidth = 10.0f;
  private int fracDigits = 6;
  private double delta = 0;

  private Projection projection = new Axonometric(-30, 30);

  /**
   * The class constructor.
   */
  public PostpViewState() {
    currentStep = "0";
    diagramViewState = new DiagramVisualizable();
    influenceLineViewState = new InfluenceLineVisualizable();
    nodalsPlotContoursViewState = new ContoursNodalResultsVisualizable();
    elementsPlotContoursViewState = new ContoursElementsResultsVisualizable();
    scaleColorsViewState = new ScaleColorsVisualizable();
    meshVisualizable = new MeshVisualizable();
    crackPathVisualizable = new CrackPathVisualizable();
  }

  @Override
  public Projection getProjection() {
    return projection;
  }

  @Override
  public void setProjection(Projection projection) {
    this.projection = projection;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  @Override
  public String getPath() {
    return path;
  }

  @Override
  public void setPath(String path) {
    this.path = path;
  }

  /**
   * The method returns the nodalsPlotContoursViewState.
   * 
   * @return the nodalsPlotContoursViewState
   */
  public ContoursNodalResultsVisualizable getNodalsPlotContoursViewState() {
    return nodalsPlotContoursViewState;
  }

  /**
   * Set ContoursNodalResultsVisualizable to nodalsPlotContoursViewState.
   * 
   * @param nodalsPlotContoursViewState the nodalsPlotContoursViewState to set
   */
  public void setNodalsPlotContoursViewState(ContoursNodalResultsVisualizable nodalsPlotContoursViewState) {
    this.nodalsPlotContoursViewState = nodalsPlotContoursViewState;
  }

  /**
   * The method returns the scaleColorsViewState.
   * 
   * @return the scaleColorsViewState
   */
  public ScaleColorsVisualizable getScaleColorsViewState() {
    return scaleColorsViewState;
  }

  /**
   * Set ScaleColorsVisualizable to scaleColorsViewState.
   * 
   * @param scaleColorsViewState the scaleColorsViewState to set
   */
  public void setScaleColorsViewState(ScaleColorsVisualizable scaleColorsViewState) {
    this.scaleColorsViewState = scaleColorsViewState;
  }

  /**
   * The method returns the meshVisualizable.
   * 
   * @return the meshVisualizable
   */
  public MeshVisualizable getMeshVisualizable() {
    return meshVisualizable;
  }

  /**
   * Set MeshVisualizable to meshVisualizable.
   * 
   * @param meshVisualizable the meshVisualizable to set
   */
  public void setMeshVisualizable(MeshVisualizable meshVisualizable) {
    this.meshVisualizable = meshVisualizable;
  }

  /**
   * The method returns the isElementsSelected.
   * 
   * @return the isElementsSelected
   */
  public boolean isElementsSelected() {
    return isElementsSelected;
  }

  /**
   * Set boolean to isElementsSelected.
   * 
   * @param isElementsSelected the isElementsSelected to set
   */
  public void setElementsSelected(boolean isElementsSelected) {
    this.isElementsSelected = isElementsSelected;
  }

  /**
   * The method returns the isNodesSelected.
   * 
   * @return the isNodesSelected
   */
  public boolean isNodesSelected() {
    return isNodesSelected;
  }

  /**
   * Set boolean to isNodesSelected.
   * 
   * @param isNodesSelected the isNodesSelected to set
   */
  public void setNodesSelected(boolean isNodesSelected) {
    this.isNodesSelected = isNodesSelected;
  }

  /**
   * The method returns the isGaussSelected.
   * 
   * @return the isGaussSelected
   */
  public boolean isGaussSelected() {
    return isGaussSelected;
  }

  /**
   * Set boolean to isGaussSelected.
   * 
   * @param isGaussSelected the isGaussSelected to set
   */
  public void setGaussSelected(boolean isGaussSelected) {
    this.isGaussSelected = isGaussSelected;
  }

  /**
   * The method returns the allStepsOpt.
   * 
   * @return the allStepsOpt
   */
  public boolean isAllStepsOpt() {
    return allStepsOpt;
  }

  /**
   * Set boolean to allStepsOpt.
   * 
   * @param allStepsOpt the allStepsOpt to set
   */
  public void setAllStepsOpt(boolean allStepsOpt) {
    this.allStepsOpt = allStepsOpt;
  }

  /**
   * The method returns the stepGap.
   * 
   * @return the stepGap
   */
  public int getStepGap() {
    return stepGap;
  }

  /**
   * Set int to stepGap.
   * 
   * @param stepGap the stepGap to set
   */
  public void setStepGap(int stepGap) {
    this.stepGap = stepGap;
  }

  /**
   * The method returns the stepLoaded.
   * 
   * @return the stepLoaded
   */
  public ArrayList<String> getStepLoaded() {
    return stepLoaded;
  }

  /**
   * Set ArrayList to stepLoaded.
   * 
   * @param stepLoaded the stepLoaded to set
   */
  public void setStepLoaded(ArrayList<String> stepLoaded) {
    this.stepLoaded = stepLoaded;
  }

  /**
   * The method returns the currentStep.
   * 
   * @return the currentStep
   */
  public String getCurrentStep() {
    return currentStep;
  }

  /**
   * Set int to currentStep.
   * 
   * @param currentStep the currentStep to set
   */
  public void setCurrentStep(String currentStep) {
    this.currentStep = currentStep;
  }

  /**
   * The method returns the isAnimationActiveted.
   * 
   * @return the isAnimationActiveted
   */
  public boolean isAnimationActiveted() {
    return isAnimationActiveted;
  }

  /**
   * Set boolean to isAnimationActiveted.
   * 
   * @param isAnimationActiveted the isAnimationActiveted to set
   */
  public void setAnimationActiveted(boolean isAnimationActiveted) {
    this.isAnimationActiveted = isAnimationActiveted;
  }

  /**
   * The method returns the isModelExist.
   * 
   * @return the isModelExist
   */
  public boolean isModelExist() {
    return isModelExist;
  }

  /**
   * Set boolean to isModelExist.
   * 
   * @param isModelExist the isModelExist to set
   */
  public void setModelExist(boolean isModelExist) {
    this.isModelExist = isModelExist;
  }

  /**
   * The method returns the isDeformedOn.
   * 
   * @return the isDeformedOn
   */
  public boolean isDeformedOn() {
    return isDeformedOn;
  }

  /**
   * Set boolean to isDeformedOn.
   * 
   * @param isDeformedOn the isDeformedOn to set
   */
  public void setDeformedOn(boolean isDeformedOn) {
    this.isDeformedOn = isDeformedOn;
  }

  /**
   * The method returns the isGlobalAxisOn.
   * 
   * @return the isGlobalAxisOn
   */
  public boolean isGlobalAxisOn() {
    return isGlobalAxisOn;
  }

  /**
   * Set boolean to isGlobalAxisOn.
   * 
   * @param isGlobalAxisOn the isGlobalAxisOn to set
   */
  public void setGlobalAxisOn(boolean isGlobalAxisOn) {
    this.isGlobalAxisOn = isGlobalAxisOn;
  }

  /**
   * The method returns the isLocalAxisOn.
   * 
   * @return the isLocalAxisOn
   */
  public boolean isLocalAxisOn() {
    return isLocalAxisOn;
  }

  /**
   * Set boolean to isLocalAxisOn.
   * 
   * @param isLocalAxisOn the isLocalAxisOn to set
   */
  public void setLocalAxisOn(boolean isLocalAxisOn) {
    this.isLocalAxisOn = isLocalAxisOn;
  }

  /**
   * The method returns the rangeWidth.
   * 
   * @return the rangeWidth
   */
  public float getRangeWidth() {
    return rangeWidth;
  }

  /**
   * Set double to rangeWidth.
   * 
   * @param rangeWidth the rangeWidth to set
   */
  public void setRangeWidth(float rangeWidth) {
    this.rangeWidth = rangeWidth;
  }

  /**
   * The method returns the fracDigits.
   * 
   * @return the fracDigits
   */
  public int getFracDigits() {
    return fracDigits;
  }

  /**
   * Set int to fracDigits.
   * 
   * @param fracDigits the fracDigits to set
   */
  public void setFracDigits(int fracDigits) {
    this.fracDigits = fracDigits;
  }

  /**
   * Returns the diagramViewState.
   * @return the diagramViewState
   */
  public DiagramVisualizable getDiagramViewState() {
    return diagramViewState;
  }

  /**
   * Sets the diagramViewState.
   * @param diagramViewState the diagramViewState to set
   */
  public void setDiagramViewState(DiagramVisualizable diagramViewState) {
    this.diagramViewState = diagramViewState;
  }

  /**
   * Return the double.
   * 
   * @return the delta the double.
   */
  public double getDelta() {
    return delta;
  }

  /**
   * Set the double to delta.
   * 
   * @param delta the delta to set
   */
  public void setDelta(double delta) {
    this.delta = delta;
  }

  /**
   * Return the ContoursElementsResultsVisualizable.
   * 
   * @return the elementsPlotContoursViewState the
   *         ContoursElementsResultsVisualizable.
   */
  public ContoursElementsResultsVisualizable getElementsPlotContoursViewState() {
    return elementsPlotContoursViewState;
  }

  /**
   * Set the ContoursElementsResultsVisualizable to
   * elementsPlotContoursViewState.
   * 
   * @param elementsPlotContoursViewState the elementsPlotContoursViewState to
   *          set
   */
  public void setElementsPlotContoursViewState(ContoursElementsResultsVisualizable elementsPlotContoursViewState) {
    this.elementsPlotContoursViewState = elementsPlotContoursViewState;
  }

  /**
   * getInfluenceLineViewState.
   * @return influenceline vieew state.
   */
  public InfluenceLineVisualizable getInfluenceLineViewState() {
    return influenceLineViewState;
  }

  /**
   * setInfluenceLineViewState.
   * @param influenceLineViewState state.
   */
  public void setInfluenceLineViewState(InfluenceLineVisualizable influenceLineViewState) {
    this.influenceLineViewState = influenceLineViewState;
  }

  /**
   * Returns if the background is default.
   * @return true or false
   */
  public boolean isBackgroundDefault() {
    return isBackgroundDefault;
  }

  /**
   * Sets if the background is default.
   * @param isBackgroundDefault true or false
   */
  public void setBackgroundDefault(boolean isBackgroundDefault) {
    this.isBackgroundDefault = isBackgroundDefault;
  }

  public DirectionDiscontinuitySurfaceVisualizable getDirectionDiscontinuitySurfaceVisualizable() {
    return directionDiscontinuitySurfaceVisualizable;
  }

  public void setDirectionDiscontinuitySurfaceVisualizable(DirectionDiscontinuitySurfaceVisualizable directionDiscontinuitySurfaceVisualizable) {
    this.directionDiscontinuitySurfaceVisualizable = directionDiscontinuitySurfaceVisualizable;
  }

  public CrackPathVisualizable getCrackPathVisualizable() {
    return crackPathVisualizable;
  }

  public void setCrackPathVisualizable(CrackPathVisualizable crackPathVisualizable) {
    this.crackPathVisualizable = crackPathVisualizable;
  }
  
}
