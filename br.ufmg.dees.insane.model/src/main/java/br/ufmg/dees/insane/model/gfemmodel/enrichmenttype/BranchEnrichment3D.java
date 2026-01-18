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

import static jeigen.Shortcuts.eye;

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
    
    if (Math.abs(phi) > Math.PI) {
      System.out.println("PAY ATTENTION!!!   " + "r = " + r + "   phi = " + phi + " AT POINT: " + analysisPoint.getX() + "  " + analysisPoint.getY() + "  " + analysisPoint.getZ());
    }
   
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
  
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, int pointIsAbove) {
    // TODO Auto-generated method stub
    
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    
    HashMap<String, Object> rAndPhi = this.getRAndPhiAndXAndY(point, pointIsAbove);
    
    double r = (double) rAndPhi.get("r");
    double phi = (double) rAndPhi.get("phi");
    
    if (Math.abs(phi) > Math.PI) {
      System.out.println("PAY ATTENTION!!!   " + "r = " + r + "   phi = " + phi + " AT POINT: " + analysisPoint.getX() + "  " + analysisPoint.getY() + "  " + analysisPoint.getZ());
    }
   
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
  
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersForDisplacedMesh(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, double r, double phi) {
    // TODO Auto-generated method stub
    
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
  
  /**
   * Returns the enrichment multipliers shifted.
   * @param naturalCoordsInGlobalCoords the naturalCoordsInGlobalCoords
   * @param currentNode the currentNode
   * @param element the element
   * @return the enrichment multipliers shifted
   */
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersShifted(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    Point_3 nodePoint = new Point_3(currentNode.getNode().getX(), currentNode.getNode().getY(), currentNode.getNode().getZ());
    
    HashMap<String, Object> rAndPhi = this.getRAndPhiAndXAndY(point);
    HashMap<String, Object> rAndPhiNode = this.getRAndPhiAndXAndY(nodePoint);
    
    double r = (double) rAndPhi.get("r");
    double phi = (double) rAndPhi.get("phi");
    double rNode = (double) rAndPhiNode.get("r");
    double phiNode = (double) rAndPhiNode.get("phi");
    
    double b1 = Math.sqrt(r) * Math.sin(phi / 2);
    double b2 = Math.sqrt(r) * Math.cos(phi / 2);
    double b3 = Math.sqrt(r) * Math.sin(phi) * Math.sin(phi / 2);
    double b4 = Math.sqrt(r) * Math.sin(phi) * Math.cos(phi / 2);
    double b1Node = Math.sqrt(rNode) * Math.sin(phiNode / 2);
    double b2Node = Math.sqrt(rNode) * Math.cos(phiNode / 2);
    double b3Node = Math.sqrt(rNode) * Math.sin(phiNode) * Math.sin(phiNode / 2);
    double b4Node = Math.sqrt(rNode) * Math.sin(phiNode) * Math.cos(phiNode / 2);
    
    ArrayList<Double> multipliersB1 = new ArrayList<Double>();
    multipliersB1.add(b1 - b1Node);
    multipliersB1.add(b2 - b2Node);
    multipliersB1.add(b3 - b3Node);
    multipliersB1.add(b4 - b4Node);
    
    ArrayList<Double> multipliersB2 = new ArrayList<Double>();
    multipliersB2.add(b1 - b1Node);
    multipliersB2.add(b2 - b2Node);
    multipliersB2.add(b3 - b3Node);
    multipliersB2.add(b4 - b4Node);
    
    ArrayList<Double> multipliersB3 = new ArrayList<Double>();
    multipliersB3.add(b1 - b1Node);
    multipliersB3.add(b2 - b2Node);
    multipliersB3.add(b3 - b3Node);
    multipliersB3.add(b4 - b4Node);
    
    ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();
    multipliers.add(multipliersB1);
    multipliers.add(multipliersB2);
    multipliers.add(multipliersB3);
    
    return multipliers;
  }
  
  /**
   * Returns the enrichment multipliers blended.
   * @param naturalCoordsInGlobalCoords the naturalCoordsInGlobalCoords
   * @param g the provided g
   * @param currentNode the currentNode
   * @param element the element
   * @return the enrichment multipliers blended
   */
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersBlended(IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    
    HashMap<String, Object> rAndPhi = this.getRAndPhiAndXAndY(point);
    
    double r = (double) rAndPhi.get("r");
    double phi = (double) rAndPhi.get("phi");
    
    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = element.getShape().getOriginalShape().getShapeFunction(g, cN);
    double rampFunction = this.getRampFunctionForBlending(element, originalShapeFunction);
    
    double b1 = Math.sqrt(r) * Math.sin(phi / 2) * rampFunction;
    double b2 = Math.sqrt(r) * Math.cos(phi / 2) * rampFunction;
    double b3 = Math.sqrt(r) * Math.sin(phi) * Math.sin(phi / 2) * rampFunction;
    double b4 = Math.sqrt(r) * Math.sin(phi) * Math.cos(phi / 2) * rampFunction;
    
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
  
  /**
   * Returns the enrichment multipliers blended and shifted.
   * @param naturalCoordsInGlobalCoords the naturalCoordsInGlobalCoords
   * @param g the provided g
   * @param currentNode the currentNode
   * @param element the element
   * @return the enrichment multipliers blended and shifted
   */
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersBlendedShifted(IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    Point_3 nodePoint = new Point_3(currentNode.getNode().getX(), currentNode.getNode().getY(), currentNode.getNode().getZ());
    
    HashMap<String, Object> rAndPhi = this.getRAndPhiAndXAndY(point);
    HashMap<String, Object> rAndPhiNode = this.getRAndPhiAndXAndY(nodePoint);
    
    double r = (double) rAndPhi.get("r");
    double phi = (double) rAndPhi.get("phi");
    double rNode = (double) rAndPhiNode.get("r");
    double phiNode = (double) rAndPhiNode.get("phi");
    
    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = element.getShape().getOriginalShape().getShapeFunction(g, cN);
    double rampFunction = this.getRampFunctionForBlending(element, originalShapeFunction);
    
    double b1 = Math.sqrt(r) * Math.sin(phi / 2);
    double b2 = Math.sqrt(r) * Math.cos(phi / 2);
    double b3 = Math.sqrt(r) * Math.sin(phi) * Math.sin(phi / 2);
    double b4 = Math.sqrt(r) * Math.sin(phi) * Math.cos(phi / 2);
    double b1Node = Math.sqrt(rNode) * Math.sin(phiNode / 2);
    double b2Node = Math.sqrt(rNode) * Math.cos(phiNode / 2);
    double b3Node = Math.sqrt(rNode) * Math.sin(phiNode) * Math.sin(phiNode / 2);
    double b4Node = Math.sqrt(rNode) * Math.sin(phiNode) * Math.cos(phiNode / 2);
    
    ArrayList<Double> multipliersB1 = new ArrayList<Double>();
    multipliersB1.add((b1 - b1Node) * rampFunction);
    multipliersB1.add((b2 - b2Node) * rampFunction);
    multipliersB1.add((b3 - b3Node) * rampFunction);
    multipliersB1.add((b4 - b4Node) * rampFunction);
    
    ArrayList<Double> multipliersB2 = new ArrayList<Double>();
    multipliersB2.add((b1 - b1Node) * rampFunction);
    multipliersB2.add((b2 - b2Node) * rampFunction);
    multipliersB2.add((b3 - b3Node) * rampFunction);
    multipliersB2.add((b4 - b4Node) * rampFunction);
    
    ArrayList<Double> multipliersB3 = new ArrayList<Double>();
    multipliersB3.add((b1 - b1Node) * rampFunction);
    multipliersB3.add((b2 - b2Node) * rampFunction);
    multipliersB3.add((b3 - b3Node) * rampFunction);
    multipliersB3.add((b4 - b4Node) * rampFunction);
    
    ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();
    multipliers.add(multipliersB1);
    multipliers.add(multipliersB2);
    multipliers.add(multipliersB3);
    
    return multipliers;
  }
  
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersOnSurfaceDiscontinuity(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, double r) {
    // TODO Auto-generated method stub
    
    //IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    //Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    
    //HashMap<String, Object> rAndPhi = this.getRAndPhiAndXAndY(point);
    
    //double r = (double) rAndPhi.get("r");
    
    double b1 = 2.0 * Math.sqrt(r);
    double b2 = 0.0;
    double b3 = 0.0;
    double b4 = 0.0;
    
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
  
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersOnSurfaceDiscontinuityBlended(IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    
    HashMap<String, Object> rAndPhi = this.getRAndPhiAndXAndY(point);
    
    double r = (double) rAndPhi.get("r");
    
    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = element.getShape().getOriginalShape().getShapeFunction(g, cN);
    double rampFunction = this.getRampFunctionForBlending(element, originalShapeFunction);
    
    double b1 = Math.sqrt(r) * rampFunction;
    double b2 = 0.0;
    double b3 = 0.0;
    double b4 = 0.0;
    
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
  
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersOnSurfaceDiscontinuityBlendedShifted(IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    
    HashMap<String, Object> rAndPhi = this.getRAndPhiAndXAndY(point);
    
    double r = (double) rAndPhi.get("r");
    
    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = element.getShape().getOriginalShape().getShapeFunction(g, cN);
    double rampFunction = this.getRampFunctionForBlending(element, originalShapeFunction);
    
    double b1 = 2.0 * Math.sqrt(r) * rampFunction;
    double b2 = 0.0;
    double b3 = 0.0;
    double b4 = 0.0;
    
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
  
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersOnSurfaceDiscontinuityTip(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, double r) {
    // TODO Auto-generated method stub
    
    //IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    //Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    
    //HashMap<String, Object> rAndPhi = this.getRAndPhiAndXAndY(point);
    
    //double r = (double) rAndPhi.get("r");
    
    double b1 = 0.0;
    double b2 = 0.0;
    double b3 = 0.0;
    double b4 = 0.0;
    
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
  
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersOnSurfaceDiscontinuity(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, int pointIsAbove) {
    // TODO Auto-generated method stub
    
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    
    HashMap<String, Object> rAndPhi = this.getRAndPhiAndXAndY(point);
    
    double r = (double) rAndPhi.get("r");
    double phi = (double) rAndPhi.get("phi");
    if (this.pointIsOnSurfaceDiscontinuity(phi) && pointIsAbove == 0) {
      phi = -1.0 * (double) rAndPhi.get("phi");
    }
    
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
  
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersOnSurfaceDiscontinuityAbove(IVector naturalCoordsInGlobalCoords,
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
  
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersOnSurfaceDiscontinuityBelow(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    
    HashMap<String, Object> rAndPhi = this.getRAndPhiAndXAndY(point);
    
    double r = (double) rAndPhi.get("r");
    double phi = -1.0 * (double) rAndPhi.get("phi");
    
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
  
  
  /**
   * Returns the x derived enrichment multipliers.
   * @param naturalCoordsInGlobalCoords the naturalCoordsInGlobalCoords
   * @param currentNode the currentNode
   * @param localElement the localElement
   * @param lIp the lIp
   * @return the x derived enrichment multipliers
   */
  @SuppressWarnings("unchecked")
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] lIp,
      ElementNode currentNode, Element localElement) {
    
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
      double correctionFactor = 1.0;
      if (currentShapeFunctionLocalIp.getElement(i) != 0) {
        correctionFactor = currentShapeFunctionGiP.get(i) / currentShapeFunctionLocalIp.getElement(i);
      } else {
        if (currentShapeFunctionGiP.get(i) == 0) {
          correctionFactor = 0;
        }
      }
      multipliersD1.add((dActFs.get(i).getElement(0, 0)) * correctionFactor);
    }
    
    ArrayList<ArrayList<Double>> xDerivedMult = new ArrayList<ArrayList<Double>>();
    xDerivedMult.add(multipliersD1);
    xDerivedMult.add(multipliersD1);
    xDerivedMult.add(multipliersD1);
    
    return xDerivedMult;
  }
  
  /**
   * Returns the x derived enrichment multipliers blended.
   * @param naturalCoordsInGlobalCoords the naturalCoordsInGlobalCoords
   * @param currentNode the currentNode
   * @param localElement the localElement
   * @param lIp the lIp
   * @return the x derived enrichment multipliers blended
   */
  @SuppressWarnings("unchecked")
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliersBlended(IVector naturalCoordsInGlobalCoords, double[] lIp,
      ElementNode currentNode, Element localElement) {
    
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
    
    ////
    double rampFunction = this.getRampFunctionForBlending(localElement, currentShapeFunctionLocalIp);
    double derivedRampFunction = this.getXDerivedRampFunctionForBlending(localElement, lIp, cN);
    
    double b1 = Math.sqrt(r) * Math.sin(phi / 2);
    double b2 = Math.sqrt(r) * Math.cos(phi / 2);
    double b3 = Math.sqrt(r) * Math.sin(phi) * Math.sin(phi / 2);
    double b4 = Math.sqrt(r) * Math.sin(phi) * Math.cos(phi / 2);
    
    IVector aCtFs = new IVector(4);
    aCtFs.setElement(0, b1);
    aCtFs.setElement(1, b2);
    aCtFs.setElement(2, b3);
    aCtFs.setElement(3, b4);
    ////

    ArrayList<Double> multipliersD1 = new ArrayList<Double>();
    for (int i = 0; i < 4; i++) {
      double correctionFactor = 1.0;
      if (currentShapeFunctionLocalIp.getElement(i) != 0) {
        correctionFactor = currentShapeFunctionGiP.get(i) / currentShapeFunctionLocalIp.getElement(i);
      } else {
        if (currentShapeFunctionGiP.get(i) == 0) {
          correctionFactor = 0;
        }
      }
      multipliersD1.add((dActFs.get(i).getElement(0, 0) * correctionFactor * rampFunction + aCtFs.getElement(i) * derivedRampFunction));
    }
    
    ArrayList<ArrayList<Double>> xDerivedMult = new ArrayList<ArrayList<Double>>();
    xDerivedMult.add(multipliersD1);
    xDerivedMult.add(multipliersD1);
    xDerivedMult.add(multipliersD1);
    
    return xDerivedMult;
  }
  
  /**
   * Returns the x derived enrichment multipliers shifted.
   * @param naturalCoordsInGlobalCoords the naturalCoordsInGlobalCoords
   * @param currentNode the currentNode
   * @param localElement the localElement
   * @param lIp the lIp
   * @return the x derived enrichment multipliers shifted
   */
  @SuppressWarnings("unchecked")
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliersShifted(IVector naturalCoordsInGlobalCoords, double[] lIp,
      ElementNode currentNode, Element localElement) {
    
    IMatrix xGlobalIp = new IMatrix(naturalCoordsInGlobalCoords.getSize(), 1);
    for (int i = 0; i < naturalCoordsInGlobalCoords.getSize(); i++) {
      xGlobalIp.setElement(i, 0, naturalCoordsInGlobalCoords.getElement(i));
    }
    Vector<Double> currentShapeFunctionGiP = new Vector<Double>();
    Vector<IMatrix> mPoints = ((Vector<IMatrix>)localElement.getElementValues("mPoints"));
    IMatrix mGlobalToLocal = (IMatrix)localElement.getElementValues("mGlobalToLocal");
    this.discontinuity.getShapeFunction(xGlobalIp, currentShapeFunctionGiP, mPoints, mGlobalToLocal);
    
    IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
    IVector currentShapeFunctionLocalIp = localElement.getShape().getOriginalShape().getShapeFunction(lIp, cN);
    
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    IPoint3d analysisPointNode = currentNode.getNode().getPoint();
    
    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    Point_3 pointNode = new Point_3(analysisPointNode.getX(), analysisPointNode.getY(), analysisPointNode.getZ());
    
    HashMap<String, Object> rAndPhiAndXAndY = this.getRAndPhiAndXAndY(point);
    HashMap<String, Object> rAndPhiAndXAndYNode = this.getRAndPhiAndXAndY(pointNode);
    
    double r = (double) rAndPhiAndXAndY.get("r");
    double phi = (double) rAndPhiAndXAndY.get("phi");
    double x = (double) rAndPhiAndXAndY.get("x");  
    double y = (double) rAndPhiAndXAndY.get("y");
    int idClosest = (int) rAndPhiAndXAndY.get("idClosest");
    double rNode = (double) rAndPhiAndXAndYNode.get("r");
    double phiNode = (double) rAndPhiAndXAndYNode.get("phi");
    double xNode = (double) rAndPhiAndXAndYNode.get("x");  
    double yNode = (double) rAndPhiAndXAndYNode.get("y");
    int idClosestNode = (int) rAndPhiAndXAndYNode.get("idClosest");
    
    Vector<IMatrix> dActFs = getDerivativeActFs(r, phi, x, y, idClosest);
    Vector<IMatrix> dActFsNode = getDerivativeActFs(rNode, phiNode, xNode, yNode, idClosestNode);

    ArrayList<Double> multipliersD1 = new ArrayList<Double>();
    for (int i = 0; i < 4; i++) {
      double correctionFactor = 1.0;
      if (currentShapeFunctionLocalIp.getElement(i) != 0) {
        correctionFactor = currentShapeFunctionGiP.get(i) / currentShapeFunctionLocalIp.getElement(i);
      } else {
        if (currentShapeFunctionGiP.get(i) == 0) {
          correctionFactor = 0;
        }
      }
      multipliersD1.add((dActFs.get(i).getElement(0, 0) - dActFsNode.get(i).getElement(0, 0)) * correctionFactor);
    }
    
    ArrayList<ArrayList<Double>> xDerivedMult = new ArrayList<ArrayList<Double>>();
    xDerivedMult.add(multipliersD1);
    xDerivedMult.add(multipliersD1);
    xDerivedMult.add(multipliersD1);
    
    return xDerivedMult;
  }
  
  /**
   * Returns the x derived enrichment multipliers shifted and blended.
   * @param naturalCoordsInGlobalCoords the naturalCoordsInGlobalCoords
   * @param currentNode the currentNode
   * @param localElement the localElement
   * @param lIp the lIp
   * @return the x derived enrichment multipliers shifted and blended
   */
  @SuppressWarnings("unchecked")
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliersBlendedShifted(IVector naturalCoordsInGlobalCoords, double[] lIp,
      ElementNode currentNode, Element localElement) {
    
    IMatrix xGlobalIp = new IMatrix(naturalCoordsInGlobalCoords.getSize(), 1);
    for (int i = 0; i < naturalCoordsInGlobalCoords.getSize(); i++) {
      xGlobalIp.setElement(i, 0, naturalCoordsInGlobalCoords.getElement(i));
    }
    Vector<Double> currentShapeFunctionGiP = new Vector<Double>();
    Vector<IMatrix> mPoints = ((Vector<IMatrix>)localElement.getElementValues("mPoints"));
    IMatrix mGlobalToLocal = (IMatrix)localElement.getElementValues("mGlobalToLocal");
    this.discontinuity.getShapeFunction(xGlobalIp, currentShapeFunctionGiP, mPoints, mGlobalToLocal);
    
    IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
    IVector currentShapeFunctionLocalIp = localElement.getShape().getOriginalShape().getShapeFunction(lIp, cN);
    
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    IPoint3d analysisPointNode = currentNode.getNode().getPoint();
    
    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    Point_3 pointNode = new Point_3(analysisPointNode.getX(), analysisPointNode.getY(), analysisPointNode.getZ());
    
    HashMap<String, Object> rAndPhiAndXAndY = this.getRAndPhiAndXAndY(point);
    HashMap<String, Object> rAndPhiAndXAndYNode = this.getRAndPhiAndXAndY(pointNode);
    
    double r = (double) rAndPhiAndXAndY.get("r");
    double phi = (double) rAndPhiAndXAndY.get("phi");
    double x = (double) rAndPhiAndXAndY.get("x");  
    double y = (double) rAndPhiAndXAndY.get("y");
    int idClosest = (int) rAndPhiAndXAndY.get("idClosest");
    double rNode = (double) rAndPhiAndXAndYNode.get("r");
    double phiNode = (double) rAndPhiAndXAndYNode.get("phi");
    double xNode = (double) rAndPhiAndXAndYNode.get("x");  
    double yNode = (double) rAndPhiAndXAndYNode.get("y");
    int idClosestNode = (int) rAndPhiAndXAndYNode.get("idClosest");
    
    Vector<IMatrix> dActFs = getDerivativeActFs(r, phi, x, y, idClosest);
    Vector<IMatrix> dActFsNode = getDerivativeActFs(rNode, phiNode, xNode, yNode, idClosestNode);
    
    double rampFunction = this.getRampFunctionForBlending(localElement, currentShapeFunctionLocalIp);
    double derivedRampFunction = this.getXDerivedRampFunctionForBlending(localElement, lIp, cN);
    
    double b1 = Math.sqrt(r) * Math.sin(phi / 2);
    double b2 = Math.sqrt(r) * Math.cos(phi / 2);
    double b3 = Math.sqrt(r) * Math.sin(phi) * Math.sin(phi / 2);
    double b4 = Math.sqrt(r) * Math.sin(phi) * Math.cos(phi / 2);
    
    IVector aCtFs = new IVector(4);
    aCtFs.setElement(0, b1);
    aCtFs.setElement(1, b2);
    aCtFs.setElement(2, b3);
    aCtFs.setElement(3, b4);
    
    double b1Node = Math.sqrt(rNode) * Math.sin(phiNode / 2);
    double b2Node = Math.sqrt(rNode) * Math.cos(phiNode / 2);
    double b3Node = Math.sqrt(rNode) * Math.sin(phiNode) * Math.sin(phiNode / 2);
    double b4Node = Math.sqrt(rNode) * Math.sin(phiNode) * Math.cos(phiNode / 2);
    
    IVector aCtFsNode = new IVector(4);
    aCtFsNode.setElement(0, b1Node);
    aCtFsNode.setElement(1, b2Node);
    aCtFsNode.setElement(2, b3Node);
    aCtFsNode.setElement(3, b4Node);

    ArrayList<Double> multipliersD1 = new ArrayList<Double>();
    for (int i = 0; i < 4; i++) {
      double correctionFactor = 1.0;
      if (currentShapeFunctionLocalIp.getElement(i) != 0) {
        correctionFactor = currentShapeFunctionGiP.get(i) / currentShapeFunctionLocalIp.getElement(i);
      } else {
        if (currentShapeFunctionGiP.get(i) == 0) {
          correctionFactor = 0;
        }
      }
      double correctionFactorNode = 1.0;
      multipliersD1.add(((dActFs.get(i).getElement(0, 0) * correctionFactor) - (dActFsNode.get(i).getElement(0, 0) * correctionFactorNode))  * rampFunction 
          + (aCtFs.getElement(i) - aCtFsNode.getElement(i)) * derivedRampFunction);
    }
    
    ArrayList<ArrayList<Double>> xDerivedMult = new ArrayList<ArrayList<Double>>();
    xDerivedMult.add(multipliersD1);
    xDerivedMult.add(multipliersD1);
    xDerivedMult.add(multipliersD1);
    
    return xDerivedMult;
  }
  
  /**
   * Returns the x derived enrichment multipliers.
   * @param naturalCoordsInGlobalCoords the naturalCoordsInGlobalCoords
   * @param currentNode the currentNode
   * @param localElement the localElement
   * @param lIp the lIp
   * @return the x derived enrichment multipliers
   */
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliersOnCohesiveSurfaceDiscontinuityTip(IVector naturalCoordsInGlobalCoords, double[] lIp,
      ElementNode currentNode, Element localElement) {
    ArrayList<Double> multipliersD1 = new ArrayList<Double>();
    for (int i = 0; i < 4; i++) {
      multipliersD1.add(0.0);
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
  
  /**
   * Returns the y derived enrichment multipliers.
   * @param naturalCoordsInGlobalCoords the naturalCoordsInGlobalCoords
   * @param currentNode the currentNode
   * @param localElement the localElement
   * @param lIp the lIp
   * @return the y derived enrichment multipliers
   */
  @SuppressWarnings("unchecked")
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] lIp,
      ElementNode currentNode, Element localElement) {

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
      double correctionFactor = 1.0;
      if (currentShapeFunctionLocalIp.getElement(i) != 0) {
        correctionFactor = currentShapeFunctionGiP.get(i) / currentShapeFunctionLocalIp.getElement(i);
      } else {
        if (currentShapeFunctionGiP.get(i) == 0) {
          correctionFactor = 0;
        }
      }
      multipliersD2.add((dActFs.get(i).getElement(1, 0)) * correctionFactor);
    }

    ArrayList<ArrayList<Double>> yDerivedMult = new ArrayList<ArrayList<Double>>();
    yDerivedMult.add(multipliersD2);
    yDerivedMult.add(multipliersD2);
    yDerivedMult.add(multipliersD2);

    return yDerivedMult;
  }
  
  /**
   * Returns the y derived enrichment multipliers.
   * @param naturalCoordsInGlobalCoords the naturalCoordsInGlobalCoords
   * @param currentNode the currentNode
   * @param localElement the localElement
   * @param lIp the lIp
   * @return the y derived enrichment multipliers
   */
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliersOnCohesiveSurfaceDiscontinuityTip(IVector naturalCoordsInGlobalCoords, double[] lIp,
      ElementNode currentNode, Element localElement) {
    ArrayList<Double> multipliersD2 = new ArrayList<Double>();
    for (int i = 0; i < 4; i++) {
      multipliersD2.add(0.0);
    }
    
    ArrayList<ArrayList<Double>> yDerivedMult = new ArrayList<ArrayList<Double>>();
    yDerivedMult.add(multipliersD2);
    yDerivedMult.add(multipliersD2);
    yDerivedMult.add(multipliersD2);
    
    return yDerivedMult;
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
  
  /**
   * Returns the z derived enrichment multipliers.
   * @param naturalCoordsInGlobalCoords the naturalCoordsInGlobalCoords
   * @param currentNode the currentNode
   * @param localElement the localElement
   * @param lIp the lIp
   * @return the z derived enrichment multipliers
   */
  @SuppressWarnings("unchecked")
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, double[] lIp,
      ElementNode currentNode, Element localElement) {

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
      double correctionFactor = 1.0;
      if (currentShapeFunctionLocalIp.getElement(i) != 0) {
        correctionFactor = currentShapeFunctionGiP.get(i) / currentShapeFunctionLocalIp.getElement(i);
      } else {
        if (currentShapeFunctionGiP.get(i) == 0) {
          correctionFactor = 0;
        }
      }
      multipliersD3.add((dActFs.get(i).getElement(2, 0)) * correctionFactor);
    }

    ArrayList<ArrayList<Double>> zDerivedMult = new ArrayList<ArrayList<Double>>();
    zDerivedMult.add(multipliersD3);
    zDerivedMult.add(multipliersD3);
    zDerivedMult.add(multipliersD3);

    return zDerivedMult;
  }
  
  /**
   * Returns the z derived enrichment multipliers.
   * @param naturalCoordsInGlobalCoords the naturalCoordsInGlobalCoords
   * @param currentNode the currentNode
   * @param localElement the localElement
   * @param lIp the lIp
   * @return the z derived enrichment multipliers
   */
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliersOnCohesiveSurfaceDiscontinuityTip(IVector naturalCoordsInGlobalCoords, double[] lIp,
      ElementNode currentNode, Element localElement) {
    ArrayList<Double> multipliersD3 = new ArrayList<Double>();
    for (int i = 0; i < 4; i++) {
      multipliersD3.add(0.0);
    }
    
    ArrayList<ArrayList<Double>> zDerivedMult = new ArrayList<ArrayList<Double>>();
    zDerivedMult.add(multipliersD3);
    zDerivedMult.add(multipliersD3);
    zDerivedMult.add(multipliersD3);
    
    return zDerivedMult;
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
  
  /**
   * Returns the y derived enrichment multipliers blended.
   * @param naturalCoordsInGlobalCoords the naturalCoordsInGlobalCoords
   * @param currentNode the currentNode
   * @param localElement the localElement
   * @param lIp the lIp
   * @return the y derived enrichment multipliers blended
   */
  @SuppressWarnings("unchecked")
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliersBlended(IVector naturalCoordsInGlobalCoords, double[] lIp,
      ElementNode currentNode, Element localElement) {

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
    
    ////
    double rampFunction = this.getRampFunctionForBlending(localElement, currentShapeFunctionLocalIp);
    double derivedRampFunction = this.getYDerivedRampFunctionForBlending(localElement, lIp, cN);
    
    double b1 = Math.sqrt(r) * Math.sin(phi / 2);
    double b2 = Math.sqrt(r) * Math.cos(phi / 2);
    double b3 = Math.sqrt(r) * Math.sin(phi) * Math.sin(phi / 2);
    double b4 = Math.sqrt(r) * Math.sin(phi) * Math.cos(phi / 2);
    
    IVector aCtFs = new IVector(4);
    aCtFs.setElement(0, b1);
    aCtFs.setElement(1, b2);
    aCtFs.setElement(2, b3);
    aCtFs.setElement(3, b4);
    ////

    ArrayList<Double> multipliersD2 = new ArrayList<Double>();
    for (int i = 0; i < 4; i++) {
      double correctionFactor = 1.0;
      if (currentShapeFunctionLocalIp.getElement(i) != 0) {
        correctionFactor = currentShapeFunctionGiP.get(i) / currentShapeFunctionLocalIp.getElement(i);
      } else {
        if (currentShapeFunctionGiP.get(i) == 0) {
          correctionFactor = 0;
        }
      }
      multipliersD2.add((dActFs.get(i).getElement(1, 0) * correctionFactor * rampFunction + aCtFs.getElement(i) * derivedRampFunction));
    }

    ArrayList<ArrayList<Double>> yDerivedMult = new ArrayList<ArrayList<Double>>();
    yDerivedMult.add(multipliersD2);
    yDerivedMult.add(multipliersD2);
    yDerivedMult.add(multipliersD2);

    return yDerivedMult;
  }
  
  /**
   * Returns the y derived enrichment multipliers shifted.
   * @param naturalCoordsInGlobalCoords the naturalCoordsInGlobalCoords
   * @param currentNode the currentNode
   * @param localElement the localElement
   * @param lIp the lIp
   * @return the y derived enrichment multipliers shifted
   */
  @SuppressWarnings("unchecked")
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliersShifted(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement, double[] lIp) {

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
    IPoint3d analysisPointNode = currentNode.getNode().getPoint();
    
    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    Point_3 pointNode = new Point_3(analysisPointNode.getX(), analysisPointNode.getY(), analysisPointNode.getZ());
    
    HashMap<String, Object> rAndPhiAndXAndY = this.getRAndPhiAndXAndY(point);
    HashMap<String, Object> rAndPhiAndXAndYNode = this.getRAndPhiAndXAndY(pointNode);
    
    double r = (double) rAndPhiAndXAndY.get("r");
    double phi = (double) rAndPhiAndXAndY.get("phi");
    double x = (double) rAndPhiAndXAndY.get("x");  
    double y = (double) rAndPhiAndXAndY.get("y");
    int idClosest = (int) rAndPhiAndXAndY.get("idClosest");
    double rNode = (double) rAndPhiAndXAndYNode.get("r");
    double phiNode = (double) rAndPhiAndXAndYNode.get("phi");
    double xNode = (double) rAndPhiAndXAndYNode.get("x");  
    double yNode = (double) rAndPhiAndXAndYNode.get("y");
    int idClosestNode = (int) rAndPhiAndXAndYNode.get("idClosest");
    
    Vector<IMatrix> dActFs = getDerivativeActFs(r, phi, x, y, idClosest);
    Vector<IMatrix> dActFsNode = getDerivativeActFs(rNode, phiNode, xNode, yNode, idClosestNode);

    ArrayList<Double> multipliersD2 = new ArrayList<Double>();
    for (int i = 0; i < 4; i++) {
      double correctionFactor = 1.0;
      if (currentShapeFunctionLocalIp.getElement(i) != 0) {
        correctionFactor = currentShapeFunctionGiP.get(i) / currentShapeFunctionLocalIp.getElement(i);
      } else {
        if (currentShapeFunctionGiP.get(i) == 0) {
          correctionFactor = 0;
        }
      }
      multipliersD2.add((dActFs.get(i).getElement(1, 0) - dActFsNode.get(i).getElement(1, 0)) * correctionFactor);
    }

    ArrayList<ArrayList<Double>> yDerivedMult = new ArrayList<ArrayList<Double>>();
    yDerivedMult.add(multipliersD2);
    yDerivedMult.add(multipliersD2);
    yDerivedMult.add(multipliersD2);

    return yDerivedMult;
  }
  
  /**
   * Returns the y derived enrichment multipliers shifted and blended.
   * @param naturalCoordsInGlobalCoords the naturalCoordsInGlobalCoords
   * @param currentNode the currentNode
   * @param localElement the localElement
   * @param lIp the lIp
   * @return the y derived enrichment multipliers shifted and blended
   */
  @SuppressWarnings("unchecked")
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliersBlendedShifted(IVector naturalCoordsInGlobalCoords, double[] lIp, 
      ElementNode currentNode, Element localElement) {
    
    IMatrix xGlobalIp = new IMatrix(naturalCoordsInGlobalCoords.getSize(), 1);
    for (int i = 0; i < naturalCoordsInGlobalCoords.getSize(); i++) {
      xGlobalIp.setElement(i, 0, naturalCoordsInGlobalCoords.getElement(i));
    }
    Vector<Double> currentShapeFunctionGiP = new Vector<Double>();
    Vector<IMatrix> mPoints = ((Vector<IMatrix>)localElement.getElementValues("mPoints"));
    IMatrix mGlobalToLocal = (IMatrix)localElement.getElementValues("mGlobalToLocal");
    this.discontinuity.getShapeFunction(xGlobalIp, currentShapeFunctionGiP, mPoints, mGlobalToLocal);
    
    IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
    IVector currentShapeFunctionLocalIp = localElement.getShape().getOriginalShape().getShapeFunction(lIp, cN);
    
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    IPoint3d analysisPointNode = currentNode.getNode().getPoint();
    
    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    Point_3 pointNode = new Point_3(analysisPointNode.getX(), analysisPointNode.getY(), analysisPointNode.getZ());
    
    HashMap<String, Object> rAndPhiAndXAndY = this.getRAndPhiAndXAndY(point);
    HashMap<String, Object> rAndPhiAndXAndYNode = this.getRAndPhiAndXAndY(pointNode);
    
    double r = (double) rAndPhiAndXAndY.get("r");
    double phi = (double) rAndPhiAndXAndY.get("phi");
    double x = (double) rAndPhiAndXAndY.get("x");  
    double y = (double) rAndPhiAndXAndY.get("y");
    int idClosest = (int) rAndPhiAndXAndY.get("idClosest");
    double rNode = (double) rAndPhiAndXAndYNode.get("r");
    double phiNode = (double) rAndPhiAndXAndYNode.get("phi");
    double xNode = (double) rAndPhiAndXAndYNode.get("x");  
    double yNode = (double) rAndPhiAndXAndYNode.get("y");
    int idClosestNode = (int) rAndPhiAndXAndYNode.get("idClosest");
    
    Vector<IMatrix> dActFs = getDerivativeActFs(r, phi, x, y, idClosest);
    Vector<IMatrix> dActFsNode = getDerivativeActFs(rNode, phiNode, xNode, yNode, idClosestNode);
    
    double rampFunction = this.getRampFunctionForBlending(localElement, currentShapeFunctionLocalIp);
    double derivedRampFunction = this.getXDerivedRampFunctionForBlending(localElement, lIp, cN);
    
    double b1 = Math.sqrt(r) * Math.sin(phi / 2);
    double b2 = Math.sqrt(r) * Math.cos(phi / 2);
    double b3 = Math.sqrt(r) * Math.sin(phi) * Math.sin(phi / 2);
    double b4 = Math.sqrt(r) * Math.sin(phi) * Math.cos(phi / 2);
    
    IVector aCtFs = new IVector(4);
    aCtFs.setElement(0, b1);
    aCtFs.setElement(1, b2);
    aCtFs.setElement(2, b3);
    aCtFs.setElement(3, b4);
    
    double b1Node = Math.sqrt(rNode) * Math.sin(phiNode / 2);
    double b2Node = Math.sqrt(rNode) * Math.cos(phiNode / 2);
    double b3Node = Math.sqrt(rNode) * Math.sin(phiNode) * Math.sin(phiNode / 2);
    double b4Node = Math.sqrt(rNode) * Math.sin(phiNode) * Math.cos(phiNode / 2);
    
    IVector aCtFsNode = new IVector(4);
    aCtFsNode.setElement(0, b1Node);
    aCtFsNode.setElement(1, b2Node);
    aCtFsNode.setElement(2, b3Node);
    aCtFsNode.setElement(3, b4Node);

    ArrayList<Double> multipliersD1 = new ArrayList<Double>();
    for (int i = 0; i < 4; i++) {
      double correctionFactor = 1.0;
      if (currentShapeFunctionLocalIp.getElement(i) != 0) {
        correctionFactor = currentShapeFunctionGiP.get(i) / currentShapeFunctionLocalIp.getElement(i);
      } else {
        if (currentShapeFunctionGiP.get(i) == 0) {
          correctionFactor = 0;
        }
      }
      double correctionFactorNode = 1.0;
      multipliersD1.add(((dActFs.get(i).getElement(1, 0) * correctionFactor) - (dActFsNode.get(i).getElement(1, 0) * correctionFactorNode))  * rampFunction 
          + (aCtFs.getElement(i) - aCtFsNode.getElement(i)) * derivedRampFunction);
    }
    
    ArrayList<ArrayList<Double>> yDerivedMult = new ArrayList<ArrayList<Double>>();
    yDerivedMult.add(multipliersD1);
    yDerivedMult.add(multipliersD1);
    yDerivedMult.add(multipliersD1);
    
    return yDerivedMult;
  }

  /**
   * Returns the z derived enrichment multipliers blended.
   * @param naturalCoordsInGlobalCoords the naturalCoordsInGlobalCoords
   * @param currentNode the currentNode
   * @param localElement the localElement
   * @param lIp the lIp
   * @return the z derived enrichment multipliers blended
   */
  @SuppressWarnings("unchecked")
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliersBlended(IVector naturalCoordsInGlobalCoords, double[] lIp,
      ElementNode currentNode, Element localElement) {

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
    
    ////
    double rampFunction = this.getRampFunctionForBlending(localElement, currentShapeFunctionLocalIp);
    double derivedRampFunction = this.getZDerivedRampFunctionForBlending(localElement, lIp, cN);
    
    double b1 = Math.sqrt(r) * Math.sin(phi / 2);
    double b2 = Math.sqrt(r) * Math.cos(phi / 2);
    double b3 = Math.sqrt(r) * Math.sin(phi) * Math.sin(phi / 2);
    double b4 = Math.sqrt(r) * Math.sin(phi) * Math.cos(phi / 2);
    
    IVector aCtFs = new IVector(4);
    aCtFs.setElement(0, b1);
    aCtFs.setElement(1, b2);
    aCtFs.setElement(2, b3);
    aCtFs.setElement(3, b4);
    ////

    ArrayList<Double> multipliersD3 = new ArrayList<Double>();
    for (int i = 0; i < 4; i++) {
      double correctionFactor = 1.0;
      if (currentShapeFunctionLocalIp.getElement(i) != 0) {
        correctionFactor = currentShapeFunctionGiP.get(i) / currentShapeFunctionLocalIp.getElement(i);
      } else {
        if (currentShapeFunctionGiP.get(i) == 0) {
          correctionFactor = 0;
        }
      }
      multipliersD3.add((dActFs.get(i).getElement(2, 0) * correctionFactor * rampFunction + aCtFs.getElement(i) * derivedRampFunction));
    }

    ArrayList<ArrayList<Double>> zDerivedMult = new ArrayList<ArrayList<Double>>();
    zDerivedMult.add(multipliersD3);
    zDerivedMult.add(multipliersD3);
    zDerivedMult.add(multipliersD3);

    return zDerivedMult;
  }
  
  /**
   * Returns the z derived enrichment multipliers shifted.
   * @param naturalCoordsInGlobalCoords the naturalCoordsInGlobalCoords
   * @param currentNode the currentNode
   * @param localElement the localElement
   * @param lIp the lIp
   * @return the z derived enrichment multipliers shifted
   */
  @SuppressWarnings("unchecked")
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliersShifted(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement, double[] lIp) {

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
    IPoint3d analysisPointNode = currentNode.getNode().getPoint();
    
    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    Point_3 pointNode = new Point_3(analysisPointNode.getX(), analysisPointNode.getY(), analysisPointNode.getZ());
    
    HashMap<String, Object> rAndPhiAndXAndY = this.getRAndPhiAndXAndY(point);
    HashMap<String, Object> rAndPhiAndXAndYNode = this.getRAndPhiAndXAndY(pointNode);
    
    double r = (double) rAndPhiAndXAndY.get("r");
    double phi = (double) rAndPhiAndXAndY.get("phi");
    double x = (double) rAndPhiAndXAndY.get("x");  
    double y = (double) rAndPhiAndXAndY.get("y");
    int idClosest = (int) rAndPhiAndXAndY.get("idClosest");
    double rNode = (double) rAndPhiAndXAndYNode.get("r");
    double phiNode = (double) rAndPhiAndXAndYNode.get("phi");
    double xNode = (double) rAndPhiAndXAndYNode.get("x");  
    double yNode = (double) rAndPhiAndXAndYNode.get("y");
    int idClosestNode = (int) rAndPhiAndXAndYNode.get("idClosest");
    
    Vector<IMatrix> dActFs = getDerivativeActFs(r, phi, x, y, idClosest);
    Vector<IMatrix> dActFsNode = getDerivativeActFs(rNode, phiNode, xNode, yNode, idClosestNode);

    ArrayList<Double> multipliersD3 = new ArrayList<Double>();
    for (int i = 0; i < 4; i++) {
      double correctionFactor = 1.0;
      if (currentShapeFunctionLocalIp.getElement(i) != 0) {
        correctionFactor = currentShapeFunctionGiP.get(i) / currentShapeFunctionLocalIp.getElement(i);
      } else {
        if (currentShapeFunctionGiP.get(i) == 0) {
          correctionFactor = 0;
        }
      }
      multipliersD3.add((dActFs.get(i).getElement(2, 0) - dActFsNode.get(i).getElement(2, 0)) * correctionFactor);
    }

    ArrayList<ArrayList<Double>> zDerivedMult = new ArrayList<ArrayList<Double>>();
    zDerivedMult.add(multipliersD3);
    zDerivedMult.add(multipliersD3);
    zDerivedMult.add(multipliersD3);

    return zDerivedMult;
  }
  
  /**
   * Returns the z derived enrichment multipliers shifted and blended.
   * @param naturalCoordsInGlobalCoords the naturalCoordsInGlobalCoords
   * @param currentNode the currentNode
   * @param localElement the localElement
   * @param lIp the lIp
   * @return the z derived enrichment multipliers shifted and blended
   */
  @SuppressWarnings("unchecked")
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliersBlendedShifted(IVector naturalCoordsInGlobalCoords, double[] lIp,
      ElementNode currentNode, Element localElement) {
    
    IMatrix xGlobalIp = new IMatrix(naturalCoordsInGlobalCoords.getSize(), 1);
    for (int i = 0; i < naturalCoordsInGlobalCoords.getSize(); i++) {
      xGlobalIp.setElement(i, 0, naturalCoordsInGlobalCoords.getElement(i));
    }
    Vector<Double> currentShapeFunctionGiP = new Vector<Double>();
    Vector<IMatrix> mPoints = ((Vector<IMatrix>)localElement.getElementValues("mPoints"));
    IMatrix mGlobalToLocal = (IMatrix)localElement.getElementValues("mGlobalToLocal");
    this.discontinuity.getShapeFunction(xGlobalIp, currentShapeFunctionGiP, mPoints, mGlobalToLocal);
    
    IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();
    IVector currentShapeFunctionLocalIp = localElement.getShape().getOriginalShape().getShapeFunction(lIp, cN);
    
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    IPoint3d analysisPointNode = currentNode.getNode().getPoint();
    
    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    Point_3 pointNode = new Point_3(analysisPointNode.getX(), analysisPointNode.getY(), analysisPointNode.getZ());
    
    HashMap<String, Object> rAndPhiAndXAndY = this.getRAndPhiAndXAndY(point);
    HashMap<String, Object> rAndPhiAndXAndYNode = this.getRAndPhiAndXAndY(pointNode);
    
    double r = (double) rAndPhiAndXAndY.get("r");
    double phi = (double) rAndPhiAndXAndY.get("phi");
    double x = (double) rAndPhiAndXAndY.get("x");  
    double y = (double) rAndPhiAndXAndY.get("y");
    int idClosest = (int) rAndPhiAndXAndY.get("idClosest");
    double rNode = (double) rAndPhiAndXAndYNode.get("r");
    double phiNode = (double) rAndPhiAndXAndYNode.get("phi");
    double xNode = (double) rAndPhiAndXAndYNode.get("x");  
    double yNode = (double) rAndPhiAndXAndYNode.get("y");
    int idClosestNode = (int) rAndPhiAndXAndYNode.get("idClosest");
    
    Vector<IMatrix> dActFs = getDerivativeActFs(r, phi, x, y, idClosest);
    Vector<IMatrix> dActFsNode = getDerivativeActFs(rNode, phiNode, xNode, yNode, idClosestNode);
    
    double rampFunction = this.getRampFunctionForBlending(localElement, currentShapeFunctionLocalIp);
    double derivedRampFunction = this.getXDerivedRampFunctionForBlending(localElement, lIp, cN);
    
    double b1 = Math.sqrt(r) * Math.sin(phi / 2);
    double b2 = Math.sqrt(r) * Math.cos(phi / 2);
    double b3 = Math.sqrt(r) * Math.sin(phi) * Math.sin(phi / 2);
    double b4 = Math.sqrt(r) * Math.sin(phi) * Math.cos(phi / 2);
    
    IVector aCtFs = new IVector(4);
    aCtFs.setElement(0, b1);
    aCtFs.setElement(1, b2);
    aCtFs.setElement(2, b3);
    aCtFs.setElement(3, b4);
    
    double b1Node = Math.sqrt(rNode) * Math.sin(phiNode / 2);
    double b2Node = Math.sqrt(rNode) * Math.cos(phiNode / 2);
    double b3Node = Math.sqrt(rNode) * Math.sin(phiNode) * Math.sin(phiNode / 2);
    double b4Node = Math.sqrt(rNode) * Math.sin(phiNode) * Math.cos(phiNode / 2);
    
    IVector aCtFsNode = new IVector(4);
    aCtFsNode.setElement(0, b1Node);
    aCtFsNode.setElement(1, b2Node);
    aCtFsNode.setElement(2, b3Node);
    aCtFsNode.setElement(3, b4Node);

    ArrayList<Double> multipliersD1 = new ArrayList<Double>();
    for (int i = 0; i < 4; i++) {
      double correctionFactor = 1.0;
      if (currentShapeFunctionLocalIp.getElement(i) != 0) {
        correctionFactor = currentShapeFunctionGiP.get(i) / currentShapeFunctionLocalIp.getElement(i);
      } else {
        if (currentShapeFunctionGiP.get(i) == 0) {
          correctionFactor = 0;
        }
      }
      double correctionFactorNode = 1.0;
      multipliersD1.add(((dActFs.get(i).getElement(2, 0) * correctionFactor) - (dActFsNode.get(i).getElement(2, 0) * correctionFactorNode))  * rampFunction 
          + (aCtFs.getElement(i) - aCtFsNode.getElement(i)) * derivedRampFunction);
    }
    
    ArrayList<ArrayList<Double>> zDerivedMult = new ArrayList<ArrayList<Double>>();
    zDerivedMult.add(multipliersD1);
    zDerivedMult.add(multipliersD1);
    zDerivedMult.add(multipliersD1);
    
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
      double phiPositive = Math.abs(auxV) * this.discontinuity.getPhiCCWAboveFactor();
      if (this.discontinuity.getGeometryHandler().pointAbove(point) == 1) {
        phi = phiPositive;
      } else {
        phi = -1.0 * phiPositive;
      }
    } else {
      if (currentY != 0) {
        double auxW = (curXEqualToZero) * (((curYGreaterThanZero) - (curYLessThanZero)) * Math.atan(1.0) * 2);
        double phiPositive = Math.abs(auxW) * this.discontinuity.getPhiCCWAboveFactor();
        if (this.discontinuity.getGeometryHandler().pointAbove(point) == 1) {
          phi = phiPositive;
        } else {
          phi = -1.0 * phiPositive;
        }
      } else {
        phi = 0.0;
      }
    }

    rAndPhiAndXAndY.put("phi", phi);
    
    return rAndPhiAndXAndY;
  }
  
  private HashMap<String, Object> getRAndPhiAndXAndY(Point_3 point, int pointIsAbove) {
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
      double phiPositive = Math.abs(auxV) * this.discontinuity.getPhiCCWAboveFactor();
      if (pointIsAbove == 1) {
        phi = phiPositive;
      } else {
        phi = -1.0 * phiPositive;
      }
    } else {
      if (currentY != 0) {
        double auxW = (curXEqualToZero) * (((curYGreaterThanZero) - (curYLessThanZero)) * Math.atan(1.0) * 2);
        double phiPositive = Math.abs(auxW) * this.discontinuity.getPhiCCWAboveFactor();
        if (pointIsAbove == 1) {
          phi = phiPositive;
        } else {
          phi = -1.0 * phiPositive;
        }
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
  
  @SuppressWarnings({"unchecked" })
  private double getRampFunctionForBlending(Element element, IVector originalShapeFunction) {
    Vector<Integer> mBranchEnrichedVertexIds = (Vector<Integer>) element.getElementValues("mBranchEnrichedVertexIds");
    double rampFunction = 0;
    for (int i = 0; i < mBranchEnrichedVertexIds.size(); i++) {
      int id = mBranchEnrichedVertexIds.get(i);
      rampFunction += originalShapeFunction.getElement(id);
    }
    if (rampFunction <= 1.0e-12) {
      rampFunction = 0;
    }
    return rampFunction;
  }
  
  @SuppressWarnings("unchecked")
  private double getXDerivedRampFunctionForBlending(Element element, double[] lIp, IMatrix cN) {
    IMatrix currentDerivedShapeFunctionLocalIp = element.getShape().getOriginalShape().getDerivedShapeFunction(lIp, cN);
    IVector currentDerivedShapeXi = currentDerivedShapeFunctionLocalIp.getRowInVectorForm(0);
    Vector<Integer> mBranchEnrichedVertexIds = (Vector<Integer>) element.getElementValues("mBranchEnrichedVertexIds");
    double rampFunction = 0;
    for (int i = 0; i < mBranchEnrichedVertexIds.size(); i++) {
      int id = mBranchEnrichedVertexIds.get(i);
      rampFunction += currentDerivedShapeXi.getElement(id);
    }
    return rampFunction;
  }
  
  @SuppressWarnings("unchecked")
  private double getYDerivedRampFunctionForBlending(Element element, double[] lIp, IMatrix cN) {
    IMatrix currentDerivedShapeFunctionLocalIp = element.getShape().getOriginalShape().getDerivedShapeFunction(lIp, cN);
    IVector currentDerivedShapeYi = currentDerivedShapeFunctionLocalIp.getRowInVectorForm(1);
    Vector<Integer> mBranchEnrichedVertexIds = (Vector<Integer>) element.getElementValues("mBranchEnrichedVertexIds");
    double rampFunction = 0;
    for (int i = 0; i < mBranchEnrichedVertexIds.size(); i++) {
      int id = mBranchEnrichedVertexIds.get(i);
      rampFunction += currentDerivedShapeYi.getElement(id);
    }
    return rampFunction;
  }
  
  @SuppressWarnings("unchecked")
  private double getZDerivedRampFunctionForBlending(Element element, double[] lIp, IMatrix cN) {
    IMatrix currentDerivedShapeFunctionLocalIp = element.getShape().getOriginalShape().getDerivedShapeFunction(lIp, cN);
    IVector currentDerivedShapeZi = currentDerivedShapeFunctionLocalIp.getRowInVectorForm(2);
    Vector<Integer> mBranchEnrichedVertexIds = (Vector<Integer>) element.getElementValues("mBranchEnrichedVertexIds");
    double rampFunction = 0;
    for (int i = 0; i < mBranchEnrichedVertexIds.size(); i++) {
      int id = mBranchEnrichedVertexIds.get(i);
      rampFunction += currentDerivedShapeZi.getElement(id);
    }
    return rampFunction;
  }
  
  private boolean pointIsOnSurfaceDiscontinuity(double providedAngle) {
    double tolerance = 1.0E-4;
    double difference = Math.abs(Math.PI - providedAngle);
    return difference < tolerance;
  }
  
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersOnSurfaceDiscontinuityForCohesiveCrack(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, int pointIsAbove) {
    // TODO Auto-generated method stub
    
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    
    HashMap<String, Object> rAndPhi = this.getRAndPhiAndXAndY(point);
    
    double r = (double) rAndPhi.get("r");
    //double phi = (double) rAndPhi.get("phi");
    
    double b1 = 2.0 * Math.sqrt(r); // Math.sqrt(r) * Math.sin(phi / 2);
    double b2 = 0.0; // Math.sqrt(r) * Math.cos(phi / 2);
    double b3 = 0.0; // Math.sqrt(r) * Math.sin(phi) * Math.sin(phi / 2);
    double b4 = 0.0; // Math.sqrt(r) * Math.sin(phi) * Math.cos(phi / 2);
    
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

  @Override
  public int getAddedDofs() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public ArrayList<Double> getJumpAtEnrichmentFunctionOnCrack(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isThisACohesiveCrackEnrichment() {
    // TODO Auto-generated method stub
    return false;
  }
  
  public ArrayList<ArrayList<Double>> getStandardEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    
    HashMap<String, Object> rAndPhi = this.getRAndPhiAndXAndY(point);
    
    double r = (double) rAndPhi.get("r");
    double phi = (double) rAndPhi.get("phi");
    
    if (Math.abs(phi) > Math.PI) {
      System.out.println("PAY ATTENTION!!!   " + "r = " + r + "   phi = " + phi + " AT POINT: " + analysisPoint.getX() + "  " + analysisPoint.getY() + "  " + analysisPoint.getZ());
    }
   
    double b1 = 2.0 * Math.sqrt(r);
    double b2 = 0.0;
    double b3 = 0.0;
    double b4 = 0.0;
    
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
  
  public ArrayList<ArrayList<Double>> getStandardEnrichmentMultipliersBlended(IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    
    HashMap<String, Object> rAndPhi = this.getRAndPhiAndXAndY(point);
    
    double r = (double) rAndPhi.get("r");
    
    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = element.getShape().getOriginalShape().getShapeFunction(g, cN);
    double rampFunction = this.getRampFunctionForBlending(element, originalShapeFunction);
    
    double b1 = 2.0 * Math.sqrt(r) * rampFunction;
    double b2 = 0.0;
    double b3 = 0.0;
    double b4 = 0.0;
    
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
  
  public ArrayList<ArrayList<Double>> getStandardEnrichmentMultipliersBlendedShifted(IVector naturalCoordsInGlobalCoords, double[] g,
      ElementNode currentNode, Element element) {
    // TODO Auto-generated method stub
    
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    
    HashMap<String, Object> rAndPhi = this.getRAndPhiAndXAndY(point);
    
    double r = (double) rAndPhi.get("r");
    
    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
    IVector originalShapeFunction = element.getShape().getOriginalShape().getShapeFunction(g, cN);
    double rampFunction = this.getRampFunctionForBlending(element, originalShapeFunction);
    
    double b1 = 2.0 * Math.sqrt(r) * rampFunction;
    double b2 = 0.0;
    double b3 = 0.0;
    double b4 = 0.0;
    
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

}
