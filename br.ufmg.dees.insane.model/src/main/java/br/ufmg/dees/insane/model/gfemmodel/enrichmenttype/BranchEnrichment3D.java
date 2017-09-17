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

import CGAL.AABB_tree.AABB_tree_Segment_3_soup;
import CGAL.AABB_tree.Point_and_Integer;
import CGAL.Kernel.Point_3;
import CGAL.Kernel.Segment_3;
import CGAL.Kernel.Vector_3;
import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.SurfaceDiscontinuityByGfem;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Vector;
import jeigen.DenseMatrix;

import static jeigen.Shortcuts.eye;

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
   * The default constructor of this class.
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
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    
    HashMap<String, Object> rAndPhi = this.getRAndPhiAndXAndY(point);
    
    double r = (double) rAndPhi.get("r");
    double phi = (double) rAndPhi.get("phi");
    
    double b1 = Math.sqrt(r) * Math.sin(phi / 2);
    double b2 = Math.sqrt(r) * Math.cos(phi / 2);
    double b3 = Math.sqrt(r) * Math.sin(phi) * Math.sin(phi / 2);
    double b4 = Math.sqrt(r) * Math.sin(phi) * Math.cos(phi / 2);
    
    ArrayList<Double> multipliersB1 = new ArrayList<Double>();
    multipliersB1.add(b1);
    multipliersB1.add(b2);
    multipliersB1.add(b3);
    multipliersB1.add(b4);
    
    ArrayList<Double> multipliersB2 = new ArrayList<Double>();
    multipliersB2.add(b1);
    multipliersB2.add(b2);
    multipliersB2.add(b3);
    multipliersB2.add(b4);
    
    ArrayList<Double> multipliersB3 = new ArrayList<Double>();
    multipliersB3.add(b1);
    multipliersB3.add(b2);
    multipliersB3.add(b3);
    multipliersB3.add(b4);
    
    ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();
    multipliers.add(multipliersB1);
    multipliers.add(multipliersB2);
    multipliers.add(multipliersB3);
    
    return multipliers;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode, 
   * br.ufmg.dees.insane.model.femmodel.element.Element, br.ufmg.dees.insane.model.femmodel.element.ParametricElement, 
   * br.ufmg.dees.insane.analysismodel.AnalysisModel)
   */
  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode currentMfreeNode,
      Element element, ParametricElement parametricElement, AnalysisModel analysisModel) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, double[], br.ufmg.dees.insane.model.femmodel.node.ElementNode, 
   * br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getXDerivedEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getXDerivedEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<Double> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getXDerivedEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getXDerivedEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getXDerivedEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode, 
   * br.ufmg.dees.insane.model.femmodel.element.Element, br.ufmg.dees.insane.model.femmodel.element.ParametricElement)
   */
  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode,
      Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getXDerivedEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, double[], br.ufmg.dees.insane.model.femmodel.node.ElementNode, 
   * br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }
  
  
  @SuppressWarnings("unchecked")
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement, int nodeCounter, double[] lIp) {
    
    IMatrix xGlobalIp = new IMatrix(naturalCoordsInGlobalCoords.getSize(), 1);
    for (int i = 0; i < naturalCoordsInGlobalCoords.getSize(); i++) {
      xGlobalIp.setElement(i, 0, naturalCoordsInGlobalCoords.getElement(i));
    }
    Vector<Double> currentShapeFunctionGiP = new Vector<Double>();
    Vector<IMatrix> mPoints = (Vector<IMatrix>)localElement.getElementValues("mPoints");
    IMatrix mGlobalToLocal = (IMatrix)localElement.getElementValues("mGlobalToLocal");
    this.discontinuity.getShapeFunction(xGlobalIp, currentShapeFunctionGiP, mPoints, mGlobalToLocal);
    
    IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
    IVector currentShapeFunctionLocalIp = localElement.getShape().getOriginalShape().getShapeFunction(lIp, cN);
    
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    
    HashMap<String, Object> rAndPhiAndXAndY = this.getRAndPhiAndXAndY(point);
    
    double r = (double) rAndPhiAndXAndY.get("r");
    double phi = (double) rAndPhiAndXAndY.get("phi");
    double x = (double) rAndPhiAndXAndY.get("x");  
    double y = (double) rAndPhiAndXAndY.get("y");
    int idClosest = (int) rAndPhiAndXAndY.get("idClosest");
    
    Vector<IMatrix> dActFs = getDerivativeActFs(r, phi, x, y, idClosest);

    ArrayList<Double> multipliersD1 = new ArrayList<Double>();
    for (int i = 0; i < 4; i++) {
      double correctionFactor = currentShapeFunctionGiP.get(i) / currentShapeFunctionLocalIp.getElement(i);
      multipliersD1.add(dActFs.get(i).getElement(0, 0) * correctionFactor);
    }
    
    ArrayList<ArrayList<Double>> xDerivedMult = new ArrayList<ArrayList<Double>>();
    xDerivedMult.add(multipliersD1);
    xDerivedMult.add(multipliersD1);
    xDerivedMult.add(multipliersD1);
    
    return xDerivedMult;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getYDerivedEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getYDerivedEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<Double> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getYDerivedEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getYDerivedEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getYDerivedEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode, 
   * br.ufmg.dees.insane.model.femmodel.element.Element, br.ufmg.dees.insane.model.femmodel.element.ParametricElement)
   */
  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode,
      Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getYDerivedEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, double[], br.ufmg.dees.insane.model.femmodel.node.ElementNode, 
   * br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getZDerivedEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getZDerivedEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<Double> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element element) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getZDerivedEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.femmodel.node.ElementNode, br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getZDerivedEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode)
   */
  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getZDerivedEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode, 
   * br.ufmg.dees.insane.model.femmodel.element.Element, br.ufmg.dees.insane.model.femmodel.element.ParametricElement)
   */
  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode,
      Element element, ParametricElement parametricElement) {
    // TODO Auto-generated method stub
    return null;
  }
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType#getZDerivedEnrichmentMultipliers
   * (br.ufmg.dees.insane.util.linearalgebra.IVector, double[], br.ufmg.dees.insane.model.femmodel.node.ElementNode, 
   * br.ufmg.dees.insane.model.femmodel.element.Element)
   */
  @Override
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element localElement) {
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
  
  

  @SuppressWarnings("unchecked")
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement, int nodeCounter, double[] lIp) {

    IMatrix xGlobalIp = new IMatrix(naturalCoordsInGlobalCoords.getSize(), 1);
    for (int i = 0; i < naturalCoordsInGlobalCoords.getSize(); i++) {
      xGlobalIp.setElement(i, 0, naturalCoordsInGlobalCoords.getElement(i));
    }
    Vector<Double> currentShapeFunctionGiP = new Vector<Double>();
    Vector<IMatrix> mPoints = (Vector<IMatrix>)localElement.getElementValues("mPoints");
    IMatrix mGlobalToLocal = (IMatrix)localElement.getElementValues("mGlobalToLocal");
    this.discontinuity.getShapeFunction(xGlobalIp, currentShapeFunctionGiP, mPoints, mGlobalToLocal);

    IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
    IVector currentShapeFunctionLocalIp = localElement.getShape().getOriginalShape().getShapeFunction(lIp, cN);

    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());

    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());

    HashMap<String, Object> rAndPhiAndXAndY = this.getRAndPhiAndXAndY(point);

    double r = (double) rAndPhiAndXAndY.get("r");
    double phi = (double) rAndPhiAndXAndY.get("phi");
    double x = (double) rAndPhiAndXAndY.get("x");  
    double y = (double) rAndPhiAndXAndY.get("y");
    int idClosest = (int) rAndPhiAndXAndY.get("idClosest");

    Vector<IMatrix> dActFs = getDerivativeActFs(r, phi, x, y, idClosest);

    ArrayList<Double> multipliersD2 = new ArrayList<Double>();
    for (int i = 0; i < 4; i++) {
      double correctionFactor = currentShapeFunctionGiP.get(i) / currentShapeFunctionLocalIp.getElement(i);
      multipliersD2.add(dActFs.get(i).getElement(1, 0) * correctionFactor);
    }

    ArrayList<ArrayList<Double>> yDerivedMult = new ArrayList<ArrayList<Double>>();
    yDerivedMult.add(multipliersD2);
    yDerivedMult.add(multipliersD2);
    yDerivedMult.add(multipliersD2);

    return yDerivedMult;
  }

  @SuppressWarnings("unchecked")
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement, int nodeCounter, double[] lIp) {

    IMatrix xGlobalIp = new IMatrix(naturalCoordsInGlobalCoords.getSize(), 1);
    for (int i = 0; i < naturalCoordsInGlobalCoords.getSize(); i++) {
      xGlobalIp.setElement(i, 0, naturalCoordsInGlobalCoords.getElement(i));
    }
    Vector<Double> currentShapeFunctionGiP = new Vector<Double>();
    Vector<IMatrix> mPoints = (Vector<IMatrix>)localElement.getElementValues("mPoints");
    IMatrix mGlobalToLocal = (IMatrix)localElement.getElementValues("mGlobalToLocal");
    this.discontinuity.getShapeFunction(xGlobalIp, currentShapeFunctionGiP, mPoints, mGlobalToLocal);

    IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
    IVector currentShapeFunctionLocalIp = localElement.getShape().getOriginalShape().getShapeFunction(lIp, cN);

    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());

    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());

    HashMap<String, Object> rAndPhiAndXAndY = this.getRAndPhiAndXAndY(point);

    double r = (double) rAndPhiAndXAndY.get("r");
    double phi = (double) rAndPhiAndXAndY.get("phi");
    double x = (double) rAndPhiAndXAndY.get("x");  
    double y = (double) rAndPhiAndXAndY.get("y");
    int idClosest = (int) rAndPhiAndXAndY.get("idClosest");

    Vector<IMatrix> dActFs = getDerivativeActFs(r, phi, x, y, idClosest);

    ArrayList<Double> multipliersD3 = new ArrayList<Double>();
    for (int i = 0; i < 4; i++) {
      double correctionFactor = currentShapeFunctionGiP.get(i) / currentShapeFunctionLocalIp.getElement(i);
      multipliersD3.add(dActFs.get(i).getElement(2, 0) * correctionFactor);
    }

    ArrayList<ArrayList<Double>> zDerivedMult = new ArrayList<ArrayList<Double>>();
    zDerivedMult.add(multipliersD3);
    zDerivedMult.add(multipliersD3);
    zDerivedMult.add(multipliersD3);

    return zDerivedMult;
  }
  
  private HashMap<String, Object> getRAndPhiAndXAndY(Point_3 point) {
    AABB_tree_Segment_3_soup cutBoundaryAaBbTree = new AABB_tree_Segment_3_soup(this.discontinuity.getGeometryHandler().getM_cutBoundary().listIterator());
    Point_and_Integer closestPointToCutBoundaryAndIdOfClosestSegmentOfCutBoundary = cutBoundaryAaBbTree.closest_point_and_primitive(point);
    Point_3 closestPoint = closestPointToCutBoundaryAndIdOfClosestSegmentOfCutBoundary.getFirst();

    Vector_3 connectionVectorBetweenPointAndReferencePoint = point.minus(closestPoint);
    double squaredLengthOfVector = connectionVectorBetweenPointAndReferencePoint.squared_length();
    double r = Math.sqrt(squaredLengthOfVector);
    
    HashMap<String, Object> rAndPhiAndXAndY = new HashMap<String, Object>();
    rAndPhiAndXAndY.put("r", r);

    int primitiveIdOfClosestSegmentOfCutBoundary = closestPointToCutBoundaryAndIdOfClosestSegmentOfCutBoundary.getSecond();
    Segment_3 iteratorOfClosestSegmentOfCutBoundary = this.discontinuity.getGeometryHandler().getM_cutBoundary().elementAt(primitiveIdOfClosestSegmentOfCutBoundary);
    int idOfClosestSegmentOfCutBoundary = this.discontinuity.getGeometryHandler().getM_cutBoundary().indexOf(iteratorOfClosestSegmentOfCutBoundary);

    int idClosest = idOfClosestSegmentOfCutBoundary;
    rAndPhiAndXAndY.put("idClosest", idClosest);

    double currentX = 0;
    for (int i = 0; i < 3; i++) {
      currentX += connectionVectorBetweenPointAndReferencePoint.cartesian(i)
          * (this.discontinuity.getGeometryHandler().getM_cutBoundaryTransformationMatrices().get(idOfClosestSegmentOfCutBoundary)).getElement(i, 0);
    }
    double x = currentX;
    rAndPhiAndXAndY.put("x", x);

    double currentY = 0;
    for (int i = 0; i < 3; i++) {
      currentY += connectionVectorBetweenPointAndReferencePoint.cartesian(i)
          * (this.discontinuity.getGeometryHandler().getM_cutBoundaryTransformationMatrices().get(idOfClosestSegmentOfCutBoundary)).getElement(i, 1);
    }
    double y = currentY;
    rAndPhiAndXAndY.put("y", y);

    double curXLessThanZero = 0;
    if (currentX < 0) {
      curXLessThanZero = 1;
    }
    double curXGreaterThanZero = 0;
    if (currentX > 0) {
      curXGreaterThanZero = 1;
    }
    double curXEqualToZero = 0;
    if (currentX == 0) {
      curXEqualToZero = 1;
    }
    double curYLessThanZero = 0;
    if (currentY < 0) {
      curYLessThanZero = 1;
    }
    double curYGreaterThanZero = 0;
    if (currentY > 0) {
      curYGreaterThanZero = 1;
    }
    double curYEqualToZero = 0;
    if (currentY == 0) {
      curYEqualToZero = 1;
    }
    double phi = 0;
    if (currentX != 0) {
      double auxV = (curXLessThanZero) * (Math.atan(currentY / currentX) + (-(curYLessThanZero) + (curYGreaterThanZero)
          + (curYEqualToZero) * (curXLessThanZero)) * Math.atan(1.0) * 4) + (curXGreaterThanZero) * Math.atan(currentY / currentX);
      phi = auxV;
    } else {
      if (currentY != 0) {
        phi = (curXEqualToZero) * (((curYGreaterThanZero) - (curYLessThanZero)) * Math.atan(1.0) * 2);
      } else {
        phi = 0.0;
      }
    }

    rAndPhiAndXAndY.put("phi", phi);
    
    return rAndPhiAndXAndY;
  }
  
  private Vector<IMatrix> getDerivativeActFs(double r, double phi, double x, double y, int idClosest) {
    
    Vector<Vector<Double>> dActFsDrdphi = new Vector<Vector<Double>>();
    // avoid dividing by zero
    if (Math.abs(r) < 1e-300) {
      int test1 = 0;
      if (r >= 0) {
        test1 = 1;
      }
      int test2 = 0;
      if (r < 0) {
        test2 = 1;
      }
      r = 1e-20 * ((test1) - (test2));
    }

    derivativeActFsWithRespectToRAndPhi(r, phi, dActFsDrdphi);

    IMatrix currentCutBoundaryTransformationMatrix = this.discontinuity.getGeometryHandler().getM_cutBoundaryTransformationMatrices().get(idClosest);
    IMatrix cIcbtm; 
    
    DenseMatrix dm1 = new DenseMatrix(3, 3);
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        dm1.set(i, j, currentCutBoundaryTransformationMatrix.getElement(i, j));
      }
    }
    DenseMatrix dm2 = eye(3);
    DenseMatrix inverseDenseMatrix = dm1.fullPivHouseholderQRSolve(dm2);
    IMatrix inverse = new IMatrix(3, 3);
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        inverse.setElement(i, j, inverseDenseMatrix.get(i, j));
      }
    }

    cIcbtm = inverse;

    Vector<IMatrix> dActFs = new Vector<IMatrix>();
    dActFs.setSize(4);
    for (int actfNumber = 0; actfNumber < 4; actfNumber++) {
      IMatrix currentDactfs = new IMatrix(4, 1);
      if (Double.isFinite(1 / r)) {  // ensures that we do not divide by 0 !
        double dActFsdr = (dActFsDrdphi.get(actfNumber)).get(0);
        double dActFsdphi = (dActFsDrdphi.get(actfNumber)).get(1);
        for (int j = 0; j < 3; j++) {
          double drdxj = (cIcbtm.getElement(0, j) * x + cIcbtm.getElement(1, j) * y) / r;
          double dphidxj = (-cIcbtm.getElement(0, j) * y + cIcbtm.getElement(1, j) * x) / (r * r);

          currentDactfs.setElement(j, 0, dActFsdr * drdxj + dActFsdphi * dphidxj);
        }
      }
      dActFs.set(actfNumber, currentDactfs);
    }
    return dActFs;
  }
  
  private void derivativeActFsWithRespectToRAndPhi(double r, double phi, Vector<Vector<Double>> dActFsDrdphi) {
    // initialization of the derivative
    dActFsDrdphi.setSize(4);

    // fill the entries of the derivative
    Vector<Double> currentDactF0 = new Vector<Double>();
    currentDactF0.setSize(2);

    currentDactF0.set(0, Math.sin(phi / 2) / (2 * Math.sqrt(r)));
    currentDactF0.set(1, 0.5 * Math.sqrt(r) * Math.cos(phi / 2));
    dActFsDrdphi.set(0, currentDactF0);

    Vector<Double> currentDactF1 = new Vector<Double>();
    currentDactF1.setSize(2);

    currentDactF1.set(0, Math.cos(phi / 2) / (2 * Math.sqrt(r)));
    currentDactF1.set(1, -0.5 * Math.sqrt(r) * Math.sin(phi / 2));
    dActFsDrdphi.set(1, currentDactF1);

    Vector<Double> currentDactF2 = new Vector<Double>();
    currentDactF2.setSize(2);

    currentDactF2.set(0, Math.sin(phi / 2) * Math.sin(phi) / (2 * Math.sqrt(r)));
    currentDactF2.set(1, Math.sqrt(r) * (0.5 * Math.cos(phi / 2) * Math.sin(phi) + Math.sin(phi / 2) * Math.cos(phi)));
    dActFsDrdphi.set(2, currentDactF2);

    Vector<Double> currentDactF3 = new Vector<Double>();
    currentDactF3.setSize(2);

    currentDactF3.set(0, Math.cos(phi / 2) * Math.sin(phi) / (2 * Math.sqrt(r)));
    currentDactF3.set(1, Math.sqrt(r) * (-0.5 * Math.sin(phi / 2) * Math.sin(phi) + Math.cos(phi / 2) * Math.cos(phi)));
    dActFsDrdphi.set(3, currentDactF3);
  }

}
