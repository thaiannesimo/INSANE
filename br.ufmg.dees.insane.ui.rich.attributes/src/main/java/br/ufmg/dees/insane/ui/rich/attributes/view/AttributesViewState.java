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

package br.ufmg.dees.insane.ui.rich.attributes.view;

import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.ElementLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.commons.visualizable.NodalLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.PreDisplacementsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.PreStrainVisualizable;
import br.ufmg.dees.insane.commons.visualizable.ReleasesVisualizable;
import br.ufmg.dees.insane.commons.visualizable.RestraintsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.SpringsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.TemperatureVisualizable;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing the state of the model.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 31 July 2009
 */
public class AttributesViewState extends ViewState implements Serializable {

  private FaceVisualizable faceVisualizable = new FaceVisualizable();
  private EdgeVisualizable edgeVisualizable = new EdgeVisualizable();
  private VertexVisualizable vertexVisualizable = new VertexVisualizable();
  private RestraintsVisualizable restraintsVisualizable = new RestraintsVisualizable();
  private SpringsVisualizable springsVisualizable = new SpringsVisualizable();
  private PreDisplacementsVisualizable preDispVisualizable = new PreDisplacementsVisualizable();
  private ReleasesVisualizable releasesVisualizable = new ReleasesVisualizable();
  private TemperatureVisualizable temperatureVisualizable = new TemperatureVisualizable();
  private PreStrainVisualizable preStrainVisualizable = new PreStrainVisualizable();
  private NodalLoadVisualizable nodalLoadVisualizable = new NodalLoadVisualizable();
  private ElementLoadVisualizable elementLoadVisualizable = new ElementLoadVisualizable();

  private HashMap<String, ArrayList<String>> visibleLoads = new HashMap<String, ArrayList<String>>();
  private String visibleLoadCombination = "";
  private double maxLoadValue = 0.0;
  private double minLoadValue = 0.0;
  
  private static final long serialVersionUID = 1L;

  /**
   * The class constructor.
   */
  public AttributesViewState() {
    setSnap(false);
    setGrid(false);
    super.setAxisMarkSize(0.5);
    super.setAxisAtBarycenter(true);
    super.setAxisXPosition(0.0);
    super.setAxisYPosition(0.0);
    super.setAxisZPosition(0.0);
  }

  /**
   * Returns the faceVisualizable.
   * @return the faceVisualizable
   */
  public FaceVisualizable getFaceVisualizable() {
    return faceVisualizable;
  }

  /**
   * Sets the faceVisualizable.
   * @param faceVisualizable the faceVisualizable to set
   */
  public void setFaceVisualizable(FaceVisualizable faceVisualizable) {
    this.faceVisualizable = faceVisualizable;
  }

  /**
   * Returns the edgeVisualizable.
   * @return the edgeVisualizable
   */
  public EdgeVisualizable getEdgeVisualizable() {
    return edgeVisualizable;
  }

  /**
   * Sets the edgeVisualizable.
   * @param edgeVisualizable the edgeVisualizable to set
   */
  public void setEdgeVisualizable(EdgeVisualizable edgeVisualizable) {
    this.edgeVisualizable = edgeVisualizable;
  }

  /**
   * Returns the vertexVisualizable.
   * @return the vertexVisualizable
   */
  public VertexVisualizable getVertexVisualizable() {
    return vertexVisualizable;
  }

  /**
   * Sets the vertexVisualizable.
   * @param vertexVisualizable the vertexVisualizable to set
   */
  public void setVertexVisualizable(VertexVisualizable vertexVisualizable) {
    this.vertexVisualizable = vertexVisualizable;
  }

  /**
   * Returns the restraintsVisualizable.
   * @return the restraintsVisualizable
   */
  public RestraintsVisualizable getRestraintsVisualizable() {
    return restraintsVisualizable;
  }

  /**
   * Sets the restraintsVisualizable.
   * @param restraintsVisualizable the restraintsVisualizable to set
   */
  public void setRestraintsVisualizable(RestraintsVisualizable restraintsVisualizable) {
    this.restraintsVisualizable = restraintsVisualizable;
  }

  /**
   * Returns the springsVisualizable.
   * @return the springsVisualizable
   */
  public SpringsVisualizable getSpringsVisualizable() {
    return springsVisualizable;
  }

  /**
   * Sets the springsVisualizable.
   * @param springsVisualizable the springsVisualizable to set
   */
  public void setSpringsVisualizable(SpringsVisualizable springsVisualizable) {
    this.springsVisualizable = springsVisualizable;
  }

  /**
   * Returns the preDispVisualizable.
   * @return the preDispVisualizable
   */
  public PreDisplacementsVisualizable getPreDispVisualizable() {
    return preDispVisualizable;
  }

  /**
   * Sets the preDispVisualizable.
   * @param preDispVisualizable the preDispVisualizable to set
   */
  public void setPreDispVisualizable(PreDisplacementsVisualizable preDispVisualizable) {
    this.preDispVisualizable = preDispVisualizable;
  }

  /**
   * Returns the releasesVisualizable.
   * @return the releasesVisualizable
   */
  public ReleasesVisualizable getReleasesVisualizable() {
    return releasesVisualizable;
  }

  /**
   * Sets the releasesVisualizable.
   * @param releasesVisualizable the releasesVisualizable to set
   */
  public void setReleasesVisualizable(ReleasesVisualizable releasesVisualizable) {
    this.releasesVisualizable = releasesVisualizable;
  }

  /**
   * Returns the temperatureVisualizable.
   * @return the temperatureVisualizable
   */
  public TemperatureVisualizable getTemperatureVisualizable() {
    return temperatureVisualizable;
  }

  /**
   * Sets the temperatureVisualizable.
   * @param temperatureVisualizable the temperatureVisualizable to set
   */
  public void setTemperatureVisualizable(TemperatureVisualizable temperatureVisualizable) {
    this.temperatureVisualizable = temperatureVisualizable;
  }

  /**
   * Returns the preStrainVisualizable.
   * @return the preStrainVisualizable
   */
  public PreStrainVisualizable getPreStrainVisualizable() {
    return preStrainVisualizable;
  }

  /**
   * Sets the preStrainVisualizable.
   * @param preStrainVisualizable the preStrainVisualizable to set
   */
  public void setPreStrainVisualizable(PreStrainVisualizable preStrainVisualizable) {
    this.preStrainVisualizable = preStrainVisualizable;
  }

  /**
   * Returns the nodalLoadVisualizable.
   * @return the nodalLoadVisualizable
   */
  public NodalLoadVisualizable getNodalLoadVisualizable() {
    return nodalLoadVisualizable;
  }

  /**
   * Sets the nodalLoadVisualizable.
   * @param nodalLoadVisualizable the nodalLoadVisualizable to set
   */
  public void setNodalLoadVisualizable(NodalLoadVisualizable nodalLoadVisualizable) {
    this.nodalLoadVisualizable = nodalLoadVisualizable;
  }

  /**
   * Returns the elementLoadVisualizable.
   * @return the elementLoadVisualizable
   */
  public ElementLoadVisualizable getElementLoadVisualizable() {
    return elementLoadVisualizable;
  }

  /**
   * Sets the elementLoadVisualizable.
   * @param elementLoadVisualizable the elementLoadVisualizable to set
   */
  public void setElementLoadVisualizable(ElementLoadVisualizable elementLoadVisualizable) {
    this.elementLoadVisualizable = elementLoadVisualizable;
  }

  /**
   * Returns the visibleLoads.
   * @return the visibleLoads
   */
  public HashMap<String, ArrayList<String>> getVisibleLoads() {
    return visibleLoads;
  }

  /**
   * Sets the visibleLoads.
   * @param visibleLoads the visibleLoads to set
   */
  public void setVisibleLoads(HashMap<String, ArrayList<String>> visibleLoads) {
    this.visibleLoads = visibleLoads;
  }

  /**
   * Returns the visibleLoadCombination.
   * @return the visibleLoadCombination
   */
  public String getVisibleLoadCombination() {
    return visibleLoadCombination;
  }

  /**
   * Sets the visibleLoadCombination.
   * @param visibleLoadCombination the visibleLoadCombination to set
   */
  public void setVisibleLoadCombination(String visibleLoadCombination) {
    this.visibleLoadCombination = visibleLoadCombination;
  }

  /**
   * Sets loadValue.
   * @param loadValue load
   */
  public void setLoadValue(double loadValue) {
    if (loadValue > this.maxLoadValue) {
      this.maxLoadValue = loadValue;
    } else if (loadValue < minLoadValue) {
      this.minLoadValue = loadValue;
    }
  }

  /**
   * Returns AbsMaxLoadValue.
   * @return AbsMaxLoadValue
   */
  public double getAbsMaxLoadValue() {
    if (Math.abs(maxLoadValue) > Math.abs(minLoadValue)) {
      return Math.abs(maxLoadValue);
    } else {
      return Math.abs(minLoadValue);
    }
  }

  /**
   * Returns the maxLoadValue.
   * @return the maxLoadValue
   */
  public double getMaxLoadValue() {
    return maxLoadValue;
  }

  /**
   * Sets MaxLoadValue.
   * @param maxLoadValue the maxLoadValue to set
   */
  public void setMaxLoadValue(double maxLoadValue) {
    this.maxLoadValue = maxLoadValue;
  }

  /**
   * Returns the minLoadValue.
   * @return the minLoadValue
   */
  public double getMinLoadValue() {
    return minLoadValue;
  }

  /**
   * Sets the minLoadValue.
   * @param minLoadValue the minLoadValue to set
   */
  public void setMinLoadValue(double minLoadValue) {
    this.minLoadValue = minLoadValue;
  }

}