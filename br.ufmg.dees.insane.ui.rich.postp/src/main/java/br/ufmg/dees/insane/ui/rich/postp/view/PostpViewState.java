/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.insane.dees.ufmg.br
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
 *
 */
package br.ufmg.dees.insane.ui.rich.postp.view;

import java.awt.Color;
import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.model.geo.geometricTransformations.projections.Axonometric;
import br.ufmg.dees.insane.model.geo.geometricTransformations.projections.Projection;

/**
 * A class representing the state of the model.
 * @author Penna, Samuel & Pitangueira, Roque
 * @see postp.DesktopPostp
 * @see postp.DrawingArea
 * @since april 2005
 */
public class PostpViewState extends ViewState implements Serializable{

    /**
     * Comment for <code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1L;

    private ContoursElementsResultsVisualizable elementsPlotContoursViewState;
    private ContoursNodalResultsVisualizable nodalsPlotContoursViewState;
    private ScaleColorsVisualizable scaleColorsViewState;
    private MeshVisualizable meshVisualizable;

    private boolean isElementsSelected = false;
    private boolean isNodesSelected = true;
    private boolean isGaussSelected = true;

    private boolean onDiskOpt = false;
    private boolean onMemoryOpt = true;
    private boolean allStepsOpt = true;
    private String name;
    private String path;
    private int stepGap = 1;
    private ArrayList<String> stepLoaded = new ArrayList<String>();

    public int currentStep = 1;
    private boolean isAnimationActiveted = false;

    private boolean isModelExist = false;
    private boolean isDeformedOn = false;
    private boolean isGlobalAxisOn = true;
    private boolean isLocalAxisOn = true;
    private double rangeWidth = 2.0;
    private int fracDigits = 6;

    private Projection projection = new Axonometric(-30, 30);

    /**
     * The class constructor
     */
    public PostpViewState(){
	super.bgcolor = Color.BLACK;
	super.gridColor = Color.GRAY;
	super.setGridIncrements(0.5, 0.5);
	super.setSnap(true);
	super.setGrid(true);
	elementsPlotContoursViewState = new ContoursElementsResultsVisualizable();
	nodalsPlotContoursViewState = new ContoursNodalResultsVisualizable();
	scaleColorsViewState = new ScaleColorsVisualizable();
	meshVisualizable = new MeshVisualizable();
    }

    public boolean isDeformedOn(){
	return isDeformedOn;
    }

    public void setDeformedOn(boolean isDeformedOn){
	this.isDeformedOn = isDeformedOn;
    }

    public boolean isModelExist(){
	return isModelExist;
    }

    public void setModelExist(boolean isModelExist){
	this.isModelExist = isModelExist;
    }

    public Projection getProjection(){
	return projection;
    }

    public void setProjection(Projection projection){
	this.projection = projection;
    }

    public void setElementsPlotContoursViewState(ContoursElementsResultsVisualizable elementsPlotContoursViewState){
	this.elementsPlotContoursViewState = elementsPlotContoursViewState;
    }

    public ContoursNodalResultsVisualizable getNodalsPlotContoursViewState(){
	return nodalsPlotContoursViewState;
    }

    public void setNodalsPlotContoursViewState(ContoursNodalResultsVisualizable nodalsPlotContoursViewState){
	this.nodalsPlotContoursViewState = nodalsPlotContoursViewState;
    }

    public int getFracDigits(){
	return fracDigits;
    }

    public void setFracDigits(int fracDigits){
	this.fracDigits = fracDigits;
    }

    public ScaleColorsVisualizable getScaleColorsViewState(){
	return scaleColorsViewState;
    }

    public void setScaleColorsViewState(ScaleColorsVisualizable scaleColorsViewState){
	this.scaleColorsViewState = scaleColorsViewState;
    }

    public ContoursElementsResultsVisualizable getElementsPlotContoursViewState(){
	return elementsPlotContoursViewState;
    }

    public boolean isGlobalAxisOn(){
	return isGlobalAxisOn;
    }

    public void setGlobalAxisOn(boolean isGlobalAxisOn){
	this.isGlobalAxisOn = isGlobalAxisOn;
    }

    public boolean isLocalAxisOn(){
	return isLocalAxisOn;
    }

    public void setLocalAxisOn(boolean isLocalAxisOn){
	this.isLocalAxisOn = isLocalAxisOn;
    }

    public double getRangeWidth(){
	return rangeWidth;
    }

    public void setRangeWidth(double rangeWidth){
	this.rangeWidth = rangeWidth;
    }

    public boolean isElementsSelected() {
	return isElementsSelected;
    }

    public void setElementsSelected(boolean isElementsSelected) {
	this.isElementsSelected = isElementsSelected;
    }

    public boolean isNodesSelected() {
	return isNodesSelected;
    }

    public void setNodesSelected(boolean isNodesSelected) {
	this.isNodesSelected = isNodesSelected;
    }

    public boolean isGaussSelected() {
	return isGaussSelected;
    }

    public void setGaussSelected(boolean isGaussSelected) {
	this.isGaussSelected = isGaussSelected;
    }

    public boolean isOnDiskOpt() {
	return onDiskOpt;
    }

    public void setOnDiskOpt(boolean onDiskOpt) {
	this.onDiskOpt = onDiskOpt;
    }

    public boolean isOnMemoryOpt() {
	return onMemoryOpt;
    }

    public void setOnMemoryOpt(boolean onMemoryOpt) {
	this.onMemoryOpt = onMemoryOpt;
    }

    public boolean isAllStepsOpt() {
	return allStepsOpt;
    }

    public void setAllStepsOpt(boolean allStepsOpt) {
	this.allStepsOpt = allStepsOpt;
    }

    @Override
	public String getName() {
	return name;
    }

    @Override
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

    public int getStepGap() {
	return stepGap;
    }

    public void setStepGap(int stepGap) {
	this.stepGap = stepGap;
    }

    public ArrayList<String> getStepLoaded() {
	return stepLoaded;
    }

    public void setStepLoaded(ArrayList<String> stepLoaded) {
	this.stepLoaded = stepLoaded;
    }

    public boolean isAnimationActiveted() {
        return isAnimationActiveted;
    }

    public void setAnimationActiveted(boolean isAnimationActiveted) {
        this.isAnimationActiveted = isAnimationActiveted;
    }

    public MeshVisualizable getMeshVisualizable() {
        return meshVisualizable;
    }

    public void setMeshVisualizable(MeshVisualizable meshVisualizable) {
        this.meshVisualizable = meshVisualizable;
    }

}//End Of This Class