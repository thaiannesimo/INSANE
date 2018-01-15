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

package br.ufmg.dees.insane.model.postp.effortsdiagrams;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.PointValueArray;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.scalarfunction.Increment;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * IDiagrams.
 * @author Samuel Silva Penna & Roque Pitangueira.
 * @since 18/06/2010
 */
public class IDiagrams implements Serializable {

  private static final long serialVersionUID = 1L;

  private String[] forceLabels;
  private StringPointValues displacementLabels;
  private IVector globalDisp;

  private String analysisModel = "";

  /**
   * The default constructor.
   */
  public IDiagrams() {

  }

  /**
   * Returns the forces in a cross section of a bar, accordingly to this
   * AnalysisModel type.
   * 
   * @param x The position of the section, in local coordinate system.
   * @param ifs The forces at the ends of the bar.
   * @param pfs The point forces in the bar.
   * @param lfs The line (only linear) forces in the bar.
   * @return The forces in a cross section of a bar, accordingly to this
   *         AnalysisModel type.
   */
  public IVector getLocalSectionForces(double x, IVector ifs, ArrayList<PointValues> pfs,
      ArrayList<PointValueArray> lfs) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the displacements at a section B of a bar, given the data at
   * section A.
   * 
   * @param dX The distance between the two sections.
   * @param fA The forces at section A.
   * @param fB The forces at section B.
   * @param dN The displacements of the nodes
   * @param dA The displacements at section A.
   * @param ps The geometric and material properties of the bar
   * @return The displacements at a section B of a bar, given the data at
   *         section A.
   */
  public PointValues getLocalSectionDisplacements(double dX, PointValues fA, PointValues fB, IVector dN, PointValues dA,
      double[] ps) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns a list of points in it's final position.
   * 
   * @param displacementDiagrams The displacements of a set of points.
   * @return A list of points in it's final position.
   */
  public Increment getDeformedShape(HashMap<String, ArrayList<IPoint3d>> displacementDiagrams) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the analysisModel.
   * @return the analysisModel
   */
  public String getAnalysisModel() {
    return analysisModel;
  }

  /**
   * Sets the analysisModel.
   * @param analysisModel the analysisModel to set
   */
  public void setAnalysisModel(String analysisModel) {
    this.analysisModel = analysisModel;
  }

  /**
   * getForceLabels.
   * @return Force labels.
   */
  public String[] getForceLabels() {
    return forceLabels;
  }

  /**
   * setForceLabels.
   * @param forceLabels labels.
   */
  public void setForceLabels(String[] forceLabels) {
    this.forceLabels = forceLabels;
  }

  /**
   * StringPointValues.
   * @return displacements.
   */
  public StringPointValues getDisplacementLabels() {
    return displacementLabels;
  }

  /**
   * Sets the displacements labels.
   * @param displacementLabels displacements
   */
  public void setDisplacementLabels(StringPointValues displacementLabels) {
    this.displacementLabels = displacementLabels;
  }

  /**
   * getGlobalDisp.
   * @return IVector.
   */
  public IVector getGlobalDisp() {
    return globalDisp;
  }

  /**
   * Sets the global displacements.
   * @param globalDisp displacements
   */
  public void setGlobalDisp(IVector globalDisp) {
    this.globalDisp = globalDisp;
  }

} // end of this class
