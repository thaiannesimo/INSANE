/**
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

package br.ufmg.dees.insane.model.gfemmodel.enrichmenttype;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.SurfaceDiscontinuityByGfem;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import java.util.ArrayList;

/**
 * A class representing a branch enrichment.
 * @author Kelson Wolff
 * @since May 2017
 * @see Insane GitLab GFEM_3D branch
 */
public class BranchEnrichment3D extends EnrichmentType {
  
  /** The surface discontinuity associated to this branch enrichment. */
  private SurfaceDiscontinuityByGfem discontinuity;

  /**
   * 
   */
  public BranchEnrichment3D() {
    // TODO Auto-generated constructor stub
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#setEnrichmentParameters(java.util.ArrayList, java.util.ArrayList, java.util.ArrayList)
   */
  @Override
  public void setEnrichmentParameters(ArrayList<Integer> parX, ArrayList<Integer> parY, ArrayList<Integer> parZ) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#setEnrichmentParameterX(java.util.ArrayList)
   */
  @Override
  public void setEnrichmentParameterX(ArrayList<Integer> parX) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#setEnrichmentParameterY(java.util.ArrayList)
   */
  @Override
  public void setEnrichmentParameterY(ArrayList<Integer> parY) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#setEnrichmentParameterZ(java.util.ArrayList)
   */
  @Override
  public void setEnrichmentParameterZ(ArrayList<Integer> parZ) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getXDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getYDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getZDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getXDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<Double> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getYDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<Double> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getZDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<Double> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#setLabel(java.lang.String)
   */
  @Override
  public void setLabel(String label) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getLabel()
   */
  @Override
  public String getLabel() {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getNumberOfParameters()
   */
  @Override
  public int getNumberOfParameters() {
    // TODO Auto-generated method stub
    return 0;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getXDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getYDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getZDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getXDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getYDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getZDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode, br.ufmg.dees.insane.model.femmodel.element.Element, br.ufmg.dees.insane.model.femmodel.element.ParametricElement, br.ufmg.dees.insane.analysismodel.AnalysisModel)
   */
  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode currentMfreeNode,
      Element element, ParametricElement parametricElement, AnalysisModel analysisModel) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getXDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode, br.ufmg.dees.insane.model.femmodel.element.Element, br.ufmg.dees.insane.model.femmodel.element.ParametricElement)
   */
  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode,
      Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getYDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode, br.ufmg.dees.insane.model.femmodel.element.Element, br.ufmg.dees.insane.model.femmodel.element.ParametricElement)
   */
  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode,
      Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getZDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode, br.ufmg.dees.insane.model.femmodel.element.Element, br.ufmg.dees.insane.model.femmodel.element.ParametricElement)
   */
  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode,
      Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, double[], br.ufmg.dees.insane.model.femmodel.node.ElementNode, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getXDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, double[], br.ufmg.dees.insane.model.femmodel.node.ElementNode, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getYDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, double[], br.ufmg.dees.insane.model.femmodel.node.ElementNode, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getZDerivedEnrichmentMultipliers(br.ufmg.dees.insane.util.linearalgebra.IVector, double[], br.ufmg.dees.insane.model.femmodel.node.ElementNode, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getOriginalShape()
   */
  @Override
  public Shape getOriginalShape() {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#setOriginalShape(br.ufmg.dees.insane.model.femmodel.shape.Shape)
   */
  @Override
  public void setOriginalShape(Shape originalShape) {
    // TODO Auto-generated method stub

  }
  
  /**
   * Sets the surface discontinuity associated to this branch enrichment. 
   * @param discontinuity the surface discontinuity to set
   */
  public void setDiscontinuity(SurfaceDiscontinuityByGfem discontinuity) {
    this.discontinuity = discontinuity;
  }

}
