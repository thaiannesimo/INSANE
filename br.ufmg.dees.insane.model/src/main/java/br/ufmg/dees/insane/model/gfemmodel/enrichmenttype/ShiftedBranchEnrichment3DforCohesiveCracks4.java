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

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Vector;

import CGAL.Kernel.Point_3;

/**
 * A class representing a shifted branch enrichment for 3D cohesive cracks.
 * @author Kelson Wolff e Roque Pitangueira
 * @since June 2025
 * @see Günther Meschke, Peter Dumstorff,
   Energy-based modeling of cohesive and cohesionless cracks via X-FEM,
   Computer Methods in Applied Mechanics and Engineering,
   Volume 196, Issues 21–24,
   2007,
   Pages 2338-2357,
   ISSN 0045-7825,
   https://doi.org/10.1016/j.cma.2006.11.016.
   (http://www.sciencedirect.com/science/article/pii/S0045782507000230)
 */
public class ShiftedBranchEnrichment3DforCohesiveCracks4 extends BranchEnrichment3DforCohesiveCracks4 {

  /**
   * 
   */
  public ShiftedBranchEnrichment3DforCohesiveCracks4() {
    // TODO Auto-generated constructor stub
  }
  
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
    
    double b1 = r * Math.sin(phi / 2);
    double b2 = r * Math.cos(phi / 2);
    double b3 = r * Math.sin(phi) * Math.sin(phi / 2);
    double b4 = r * Math.sin(phi) * Math.cos(phi / 2);
    
    Point_3 pointNode = new Point_3(currentNode.getNode().getX(), currentNode.getNode().getY(), currentNode.getNode().getZ());
    HashMap<String, Object> rAndPhiNode = this.getRAndPhiAndXAndY(pointNode); 
    double rNode = (double) rAndPhiNode.get("r");
    double phiNode = (double) rAndPhiNode.get("phi");
    double b1N = rNode * Math.sin(phiNode / 2);
    double b2N = rNode * Math.cos(phiNode / 2);
    double b3N = rNode * Math.sin(phiNode) * Math.sin(phiNode / 2);
    double b4N = rNode * Math.sin(phiNode) * Math.cos(phiNode / 2);
    
    
    ArrayList<Double> multipliersB1 = new ArrayList<Double>();
    multipliersB1.add(b1 - b1N);
    multipliersB1.add(b2 - b2N);
    multipliersB1.add(b3 - b3N);
    multipliersB1.add(b4 - b4N);
    
    ArrayList<Double> multipliersB2 = new ArrayList<Double>();
    multipliersB2.add(b1 - b1N);
    multipliersB2.add(b2 - b2N);
    multipliersB2.add(b3 - b3N);
    multipliersB2.add(b4 - b4N);
    
    ArrayList<Double> multipliersB3 = new ArrayList<Double>();
    multipliersB3.add(b1 - b1N);
    multipliersB3.add(b2 - b2N);
    multipliersB3.add(b3 - b3N);
    multipliersB3.add(b4 - b4N);
    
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
    
    double b1 = r * Math.sin(phi / 2);
    double b2 = r * Math.cos(phi / 2);
    double b3 = r * Math.sin(phi) * Math.sin(phi / 2);
    double b4 = r * Math.sin(phi) * Math.cos(phi / 2);
    
    Point_3 pointNode = new Point_3(currentNode.getNode().getX(), currentNode.getNode().getY(), currentNode.getNode().getZ());
    HashMap<String, Object> rAndPhiNode = this.getRAndPhiAndXAndY(pointNode); 
    double rNode = (double) rAndPhiNode.get("r");
    double phiNode = (double) rAndPhiNode.get("phi");
    double b1N = rNode * Math.sin(phiNode / 2);
    double b2N = rNode * Math.cos(phiNode / 2);
    double b3N = rNode * Math.sin(phiNode) * Math.sin(phiNode / 2);
    double b4N = rNode * Math.sin(phiNode) * Math.cos(phiNode / 2);
    
    
    ArrayList<Double> multipliersB1 = new ArrayList<Double>();
    multipliersB1.add(b1 - b1N);
    multipliersB1.add(b2 - b2N);
    multipliersB1.add(b3 - b3N);
    multipliersB1.add(b4 - b4N);
    
    ArrayList<Double> multipliersB2 = new ArrayList<Double>();
    multipliersB2.add(b1 - b1N);
    multipliersB2.add(b2 - b2N);
    multipliersB2.add(b3 - b3N);
    multipliersB2.add(b4 - b4N);
    
    ArrayList<Double> multipliersB3 = new ArrayList<Double>();
    multipliersB3.add(b1 - b1N);
    multipliersB3.add(b2 - b2N);
    multipliersB3.add(b3 - b3N);
    multipliersB3.add(b4 - b4N);
    
    ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();
    multipliers.add(multipliersB1);
    multipliers.add(multipliersB2);
    multipliers.add(multipliersB3);
    
    return multipliers;
  }
  
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersForDisplacedMesh(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, double r, double phi) {
    // TODO Auto-generated method stub
    
    double b1 = r * Math.sin(phi / 2);
    double b2 = r * Math.cos(phi / 2);
    double b3 = r * Math.sin(phi) * Math.sin(phi / 2);
    double b4 = r * Math.sin(phi) * Math.cos(phi / 2);
    
    Point_3 pointNode = new Point_3(currentNode.getNode().getX(), currentNode.getNode().getY(), currentNode.getNode().getZ());
    HashMap<String, Object> rAndPhiNode = this.getRAndPhiAndXAndY(pointNode); 
    double rNode = (double) rAndPhiNode.get("r");
    double phiNode = (double) rAndPhiNode.get("phi");
    double b1N = rNode * Math.sin(phiNode / 2);
    double b2N = rNode * Math.cos(phiNode / 2);
    double b3N = rNode * Math.sin(phiNode) * Math.sin(phiNode / 2);
    double b4N = rNode * Math.sin(phiNode) * Math.cos(phiNode / 2);
    
    
    ArrayList<Double> multipliersB1 = new ArrayList<Double>();
    multipliersB1.add(b1 - b1N);
    multipliersB1.add(b2 - b2N);
    multipliersB1.add(b3 - b3N);
    multipliersB1.add(b4 - b4N);
    
    ArrayList<Double> multipliersB2 = new ArrayList<Double>();
    multipliersB2.add(b1 - b1N);
    multipliersB2.add(b2 - b2N);
    multipliersB2.add(b3 - b3N);
    multipliersB2.add(b4 - b4N);
    
    ArrayList<Double> multipliersB3 = new ArrayList<Double>();
    multipliersB3.add(b1 - b1N);
    multipliersB3.add(b2 - b2N);
    multipliersB3.add(b3 - b3N);
    multipliersB3.add(b4 - b4N);
    
    ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();
    multipliers.add(multipliersB1);
    multipliers.add(multipliersB2);
    multipliers.add(multipliersB3);
    
    return multipliers;
  }
  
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
    
    double b1 = r * Math.sin(phi / 2);
    double b2 = r * Math.cos(phi / 2);
    double b3 = r * Math.sin(phi) * Math.sin(phi / 2);
    double b4 = r * Math.sin(phi) * Math.cos(phi / 2);
    double b1Node = rNode * Math.sin(phiNode / 2);
    double b2Node = rNode * Math.cos(phiNode / 2);
    double b3Node = rNode * Math.sin(phiNode) * Math.sin(phiNode / 2);
    double b4Node = rNode * Math.sin(phiNode) * Math.cos(phiNode / 2);
    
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
    
    double b1 = r * Math.sin(phi / 2) * rampFunction;
    double b2 = r * Math.cos(phi / 2) * rampFunction;
    double b3 = r * Math.sin(phi) * Math.sin(phi / 2) * rampFunction;
    double b4 = r * Math.sin(phi) * Math.cos(phi / 2) * rampFunction;
    
    Point_3 pointNode = new Point_3(currentNode.getNode().getX(), currentNode.getNode().getY(), currentNode.getNode().getZ());
    HashMap<String, Object> rAndPhiNode = this.getRAndPhiAndXAndY(pointNode); 
    double rNode = (double) rAndPhiNode.get("r");
    double phiNode = (double) rAndPhiNode.get("phi");
    double b1N = rNode * Math.sin(phiNode / 2) * rampFunction;
    double b2N = rNode * Math.cos(phiNode / 2) * rampFunction;
    double b3N = rNode * Math.sin(phiNode) * Math.sin(phiNode / 2) * rampFunction;
    double b4N = rNode * Math.sin(phiNode) * Math.cos(phiNode / 2) * rampFunction;
    
    ArrayList<Double> multipliersB1 = new ArrayList<Double>();
    multipliersB1.add(b1 - b1N);
    multipliersB1.add(b2 - b2N);
    multipliersB1.add(b3 - b3N);
    multipliersB1.add(b4 - b4N);
    
    ArrayList<Double> multipliersB2 = new ArrayList<Double>();
    multipliersB2.add(b1 - b1N);
    multipliersB2.add(b2 - b2N);
    multipliersB2.add(b3 - b3N);
    multipliersB2.add(b4 - b4N);
    
    ArrayList<Double> multipliersB3 = new ArrayList<Double>();
    multipliersB3.add(b1 - b1N);
    multipliersB3.add(b2 - b2N);
    multipliersB3.add(b3 - b3N);
    multipliersB3.add(b4 - b4N);
    
    ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();
    multipliers.add(multipliersB1);
    multipliers.add(multipliersB2);
    multipliers.add(multipliersB3);
    
    return multipliers;
  }
  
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
    
    double b1 = r * Math.sin(phi / 2);
    double b2 = r * Math.cos(phi / 2);
    double b3 = r * Math.sin(phi) * Math.sin(phi / 2);
    double b4 = r * Math.sin(phi) * Math.cos(phi / 2);
    double b1Node = rNode * Math.sin(phiNode / 2);
    double b2Node = rNode * Math.cos(phiNode / 2);
    double b3Node = rNode * Math.sin(phiNode) * Math.sin(phiNode / 2);
    double b4Node = rNode * Math.sin(phiNode) * Math.cos(phiNode / 2);
    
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
      ElementNode currentNode, Element element, double r, double phiCCWAboveFactor) {
    double b1 =  phiCCWAboveFactor * 2.0 * r;
    double b2 = 0.0;
    double b3 = 0.0;
    double b4 = 0.0;
    
    Point_3 pointNode = new Point_3(currentNode.getNode().getX(), currentNode.getNode().getY(), currentNode.getNode().getZ());
    HashMap<String, Object> rAndPhiNode = this.getRAndPhiAndXAndY(pointNode); 
    double rNode = (double) rAndPhiNode.get("r");
    double phiNode = (double) rAndPhiNode.get("phi");
    double b1N = rNode * Math.sin(phiNode / 2);
    double b2N = rNode * Math.cos(phiNode / 2);
    double b3N = rNode * Math.sin(phiNode) * Math.sin(phiNode / 2);
    double b4N = rNode * Math.sin(phiNode) * Math.cos(phiNode / 2);
    
    ArrayList<Double> multipliersB1 = new ArrayList<Double>();
    multipliersB1.add(b1 - b1N);
    multipliersB1.add(b2 - b2N);
    multipliersB1.add(b3 - b3N);
    multipliersB1.add(b4 - b4N);
    
    ArrayList<Double> multipliersB2 = new ArrayList<Double>();
    multipliersB2.add(b1 - b1N);
    multipliersB2.add(b2 - b2N);
    multipliersB2.add(b3 - b3N);
    multipliersB2.add(b4 - b4N);
    
    ArrayList<Double> multipliersB3 = new ArrayList<Double>();
    multipliersB3.add(b1 - b1N);
    multipliersB3.add(b2 - b2N);
    multipliersB3.add(b3 - b3N);
    multipliersB3.add(b4 - b4N);
    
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
    
    Point_3 pointNode = new Point_3(currentNode.getNode().getX(), currentNode.getNode().getY(), currentNode.getNode().getZ());
    HashMap<String, Object> rAndPhiNode = this.getRAndPhiAndXAndY(pointNode); 
    double rNode = (double) rAndPhiNode.get("r");
    double phiNode = (double) rAndPhiNode.get("phi");
    double b1N = rNode * Math.sin(phiNode / 2);
    double b2N = rNode * Math.cos(phiNode / 2);
    double b3N = rNode * Math.sin(phiNode) * Math.sin(phiNode / 2);
    double b4N = rNode * Math.sin(phiNode) * Math.cos(phiNode / 2);
    
    ArrayList<Double> multipliersB1 = new ArrayList<Double>();
    multipliersB1.add(b1 - b1N);
    multipliersB1.add(b2 - b2N);
    multipliersB1.add(b3 - b3N);
    multipliersB1.add(b4 - b4N);
    
    ArrayList<Double> multipliersB2 = new ArrayList<Double>();
    multipliersB2.add(b1 - b1N);
    multipliersB2.add(b2 - b2N);
    multipliersB2.add(b3 - b3N);
    multipliersB2.add(b4 - b4N);
    
    ArrayList<Double> multipliersB3 = new ArrayList<Double>();
    multipliersB3.add(b1 - b1N);
    multipliersB3.add(b2 - b2N);
    multipliersB3.add(b3 - b3N);
    multipliersB3.add(b4 - b4N);
    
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
    if (this.pointIsOnSurfaceDiscontinuity(phi) && pointIsAbove == 1) {
      phi = Math.PI;
    }
    if (this.pointIsOnSurfaceDiscontinuity(phi) && pointIsAbove == 0) {
      phi = -1.0 * Math.PI;;
    }
    
    double b1 = r * Math.sin(phi / 2);
    double b2 = r * Math.cos(phi / 2);
    double b3 = r * Math.sin(phi) * Math.sin(phi / 2);
    double b4 = r * Math.sin(phi) * Math.cos(phi / 2);
    
    Point_3 pointNode = new Point_3(currentNode.getNode().getX(), currentNode.getNode().getY(), currentNode.getNode().getZ());
    HashMap<String, Object> rAndPhiNode = this.getRAndPhiAndXAndY(pointNode); 
    double rNode = (double) rAndPhiNode.get("r");
    double phiNode = (double) rAndPhiNode.get("phi");
    double b1N = rNode * Math.sin(phiNode / 2);
    double b2N = rNode * Math.cos(phiNode / 2);
    double b3N = rNode * Math.sin(phiNode) * Math.sin(phiNode / 2);
    double b4N = rNode * Math.sin(phiNode) * Math.cos(phiNode / 2);
    
    ArrayList<Double> multipliersB1 = new ArrayList<Double>();
    multipliersB1.add(b1 - b1N);
    multipliersB1.add(b2 - b2N);
    multipliersB1.add(b3 - b3N);
    multipliersB1.add(b4 - b4N);
    
    ArrayList<Double> multipliersB2 = new ArrayList<Double>();
    multipliersB2.add(b1 - b1N);
    multipliersB2.add(b2 - b2N);
    multipliersB2.add(b3 - b3N);
    multipliersB2.add(b4 - b4N);
    
    ArrayList<Double> multipliersB3 = new ArrayList<Double>();
    multipliersB3.add(b1 - b1N);
    multipliersB3.add(b2 - b2N);
    multipliersB3.add(b3 - b3N);
    multipliersB3.add(b4 - b4N);
    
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
    
    double b1 = r * Math.sin(phi / 2);
    double b2 = r * Math.cos(phi / 2);
    double b3 = r * Math.sin(phi) * Math.sin(phi / 2);
    double b4 = r * Math.sin(phi) * Math.cos(phi / 2);
    
    Point_3 pointNode = new Point_3(currentNode.getNode().getX(), currentNode.getNode().getY(), currentNode.getNode().getZ());
    HashMap<String, Object> rAndPhiNode = this.getRAndPhiAndXAndY(pointNode); 
    double rNode = (double) rAndPhiNode.get("r");
    double phiNode = (double) rAndPhiNode.get("phi");
    double b1N = rNode * Math.sin(phiNode / 2);
    double b2N = rNode * Math.cos(phiNode / 2);
    double b3N = rNode * Math.sin(phiNode) * Math.sin(phiNode / 2);
    double b4N = rNode * Math.sin(phiNode) * Math.cos(phiNode / 2);
    
    ArrayList<Double> multipliersB1 = new ArrayList<Double>();
    multipliersB1.add(b1 - b1N);
    multipliersB1.add(b2 - b2N);
    multipliersB1.add(b3 - b3N);
    multipliersB1.add(b4 - b4N);
    
    ArrayList<Double> multipliersB2 = new ArrayList<Double>();
    multipliersB2.add(b1 - b1N);
    multipliersB2.add(b2 - b2N);
    multipliersB2.add(b3 - b3N);
    multipliersB2.add(b4 - b4N);
    
    ArrayList<Double> multipliersB3 = new ArrayList<Double>();
    multipliersB3.add(b1 - b1N);
    multipliersB3.add(b2 - b2N);
    multipliersB3.add(b3 - b3N);
    multipliersB3.add(b4 - b4N);
    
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
    
    double b1 = r * Math.sin(phi / 2);
    double b2 = r * Math.cos(phi / 2);
    double b3 = r * Math.sin(phi) * Math.sin(phi / 2);
    double b4 = r * Math.sin(phi) * Math.cos(phi / 2);
    
    Point_3 pointNode = new Point_3(currentNode.getNode().getX(), currentNode.getNode().getY(), currentNode.getNode().getZ());
    HashMap<String, Object> rAndPhiNode = this.getRAndPhiAndXAndY(pointNode); 
    double rNode = (double) rAndPhiNode.get("r");
    double phiNode = (double) rAndPhiNode.get("phi");
    double b1N = rNode * Math.sin(phiNode / 2);
    double b2N = rNode * Math.cos(phiNode / 2);
    double b3N = rNode * Math.sin(phiNode) * Math.sin(phiNode / 2);
    double b4N = rNode * Math.sin(phiNode) * Math.cos(phiNode / 2);
    
    ArrayList<Double> multipliersB1 = new ArrayList<Double>();
    multipliersB1.add(b1 - b1N);
    multipliersB1.add(b2 - b2N);
    multipliersB1.add(b3 - b3N);
    multipliersB1.add(b4 - b4N);
    
    ArrayList<Double> multipliersB2 = new ArrayList<Double>();
    multipliersB2.add(b1 - b1N);
    multipliersB2.add(b2 - b2N);
    multipliersB2.add(b3 - b3N);
    multipliersB2.add(b4 - b4N);
    
    ArrayList<Double> multipliersB3 = new ArrayList<Double>();
    multipliersB3.add(b1 - b1N);
    multipliersB3.add(b2 - b2N);
    multipliersB3.add(b3 - b3N);
    multipliersB3.add(b4 - b4N);
    
    ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();
    multipliers.add(multipliersB1);
    multipliers.add(multipliersB2);
    multipliers.add(multipliersB3);
    
    return multipliers;
  }
  
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement, int nodeCounter, double[] lIp) {
    
    ArrayList<ArrayList<Double>> xDerivedMult = this.getXDerivedEnrichmentMultipliersShifted(naturalCoordsInGlobalCoords, currentNode, localElement, nodeCounter, lIp);
  
    return xDerivedMult;
  }
  
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliersBlended(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement, int nodeCounter, double[] lIp) {
    
    ArrayList<ArrayList<Double>> xDerivedMult = this.getEnrichmentMultipliersBlendedShifted(naturalCoordsInGlobalCoords, lIp, currentNode, localElement);
    
    return xDerivedMult;
  }
  
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliersShifted(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement, int nodeCounter, double[] lIp) {
    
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
    
    ArrayList<ArrayList<Double>> xDerivedMult = this.getXDerivedEnrichmentMultipliersBlendedShifted(naturalCoordsInGlobalCoords,
        currentNode, localElement, nodeCounter, lIp);
    
    return xDerivedMult;
  }
  
  public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliersBlendedShifted(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement, int nodeCounter, double[] lIp) {
    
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
    
    double b1 = r * Math.sin(phi / 2);
    double b2 = r * Math.cos(phi / 2);
    double b3 = r * Math.sin(phi) * Math.sin(phi / 2);
    double b4 = r * Math.sin(phi) * Math.cos(phi / 2);
    
    IVector aCtFs = new IVector(4);
    aCtFs.setElement(0, b1);
    aCtFs.setElement(1, b2);
    aCtFs.setElement(2, b3);
    aCtFs.setElement(3, b4);
    
    double b1Node = rNode * Math.sin(phiNode / 2);
    double b2Node = rNode * Math.cos(phiNode / 2);
    double b3Node = rNode * Math.sin(phiNode) * Math.sin(phiNode / 2);
    double b4Node = rNode * Math.sin(phiNode) * Math.cos(phiNode / 2);
    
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
  
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement, int nodeCounter, double[] lIp) {

    ArrayList<ArrayList<Double>> yDerivedMult = this.getYDerivedEnrichmentMultipliersShifted(naturalCoordsInGlobalCoords, currentNode, localElement, nodeCounter, lIp);

    return yDerivedMult;
  }
  
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliersBlended(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement, int nodeCounter, double[] lIp) {

    ArrayList<ArrayList<Double>> yDerivedMult = this.getYDerivedEnrichmentMultipliersBlendedShifted(naturalCoordsInGlobalCoords, currentNode, localElement, nodeCounter, lIp);

    return yDerivedMult;
  }
  
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliersShifted(IVector naturalCoordsInGlobalCoords,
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
  
  public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliersBlendedShifted(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement, int nodeCounter, double[] lIp) {
    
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
    
    double b1 = r * Math.sin(phi / 2);
    double b2 = r * Math.cos(phi / 2);
    double b3 = r * Math.sin(phi) * Math.sin(phi / 2);
    double b4 = r * Math.sin(phi) * Math.cos(phi / 2);
    
    IVector aCtFs = new IVector(4);
    aCtFs.setElement(0, b1);
    aCtFs.setElement(1, b2);
    aCtFs.setElement(2, b3);
    aCtFs.setElement(3, b4);
    
    double b1Node = rNode * Math.sin(phiNode / 2);
    double b2Node = rNode * Math.cos(phiNode / 2);
    double b3Node = rNode * Math.sin(phiNode) * Math.sin(phiNode / 2);
    double b4Node = rNode * Math.sin(phiNode) * Math.cos(phiNode / 2);
    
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
  
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement, int nodeCounter, double[] lIp) {

    ArrayList<ArrayList<Double>> zDerivedMult = this.getZDerivedEnrichmentMultipliersShifted(naturalCoordsInGlobalCoords, currentNode, localElement, nodeCounter, lIp);

    return zDerivedMult;
  }
  
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliersBlended(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement, int nodeCounter, double[] lIp) {

    ArrayList<ArrayList<Double>> zDerivedMult = this.getZDerivedEnrichmentMultipliersBlendedShifted(naturalCoordsInGlobalCoords, currentNode, localElement, nodeCounter, lIp);

    return zDerivedMult;
  }
  
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliersShifted(IVector naturalCoordsInGlobalCoords,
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
  
  public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliersBlendedShifted(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element localElement, int nodeCounter, double[] lIp) {
    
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
    
    double b1 = r * Math.sin(phi / 2);
    double b2 = r * Math.cos(phi / 2);
    double b3 = r * Math.sin(phi) * Math.sin(phi / 2);
    double b4 = r * Math.sin(phi) * Math.cos(phi / 2);
    
    IVector aCtFs = new IVector(4);
    aCtFs.setElement(0, b1);
    aCtFs.setElement(1, b2);
    aCtFs.setElement(2, b3);
    aCtFs.setElement(3, b4);
    
    double b1Node = rNode * Math.sin(phiNode / 2);
    double b2Node = rNode * Math.cos(phiNode / 2);
    double b3Node = rNode * Math.sin(phiNode) * Math.sin(phiNode / 2);
    double b4Node = rNode * Math.sin(phiNode) * Math.cos(phiNode / 2);
    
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
  
  public ArrayList<ArrayList<Double>> getEnrichmentMultipliersOnSurfaceDiscontinuityForCohesiveCrack(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode, Element element, double phiCCWAboveFactor) {
    // TODO Auto-generated method stub
    IPoint3d analysisPoint = new IPoint3d(naturalCoordsInGlobalCoords.getVector());
    
    Point_3 point = new Point_3(analysisPoint.getX(), analysisPoint.getY(), analysisPoint.getZ());
    
    HashMap<String, Object> rAndPhi = this.getRAndPhiAndXAndY(point);
    
    double r = (double) rAndPhi.get("r");
    
    double b1 =  phiCCWAboveFactor * 2.0 * r;
    double b2 = 0.0; 
    double b3 = 0.0; 
    double b4 = 0.0;  
    
    Point_3 pointNode = new Point_3(currentNode.getNode().getX(), currentNode.getNode().getY(), currentNode.getNode().getZ());
    HashMap<String, Object> rAndPhiNode = this.getRAndPhiAndXAndY(pointNode); 
    double rNode = (double) rAndPhiNode.get("r");
    double phiNode = (double) rAndPhiNode.get("phi");
    double b1N = phiCCWAboveFactor * rNode * Math.sin(phiNode / 2);
    double b2N = phiCCWAboveFactor * rNode * Math.cos(phiNode / 2);
    double b3N = phiCCWAboveFactor * rNode * Math.sin(phiNode) * Math.sin(phiNode / 2);
    double b4N = phiCCWAboveFactor * rNode * Math.sin(phiNode) * Math.cos(phiNode / 2);
    
    ArrayList<Double> multipliersB1 = new ArrayList<Double>();
    multipliersB1.add(b1 - b1N);
    multipliersB1.add(b2 - b2N);
    multipliersB1.add(b3 - b3N);
    multipliersB1.add(b4 - b4N);
    
    ArrayList<Double> multipliersB2 = new ArrayList<Double>();
    multipliersB2.add(b1 - b1N);
    multipliersB2.add(b2 - b2N);
    multipliersB2.add(b3 - b3N);
    multipliersB2.add(b4 - b4N);
    
    ArrayList<Double> multipliersB3 = new ArrayList<Double>();
    multipliersB3.add(b1 - b1N);
    multipliersB3.add(b2 - b2N);
    multipliersB3.add(b3 - b3N);
    multipliersB3.add(b4 - b4N);
    
    ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();
    multipliers.add(multipliersB1);
    multipliers.add(multipliersB2);
    multipliers.add(multipliersB3);
    
    return multipliers;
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
    
    double b1 = r;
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
