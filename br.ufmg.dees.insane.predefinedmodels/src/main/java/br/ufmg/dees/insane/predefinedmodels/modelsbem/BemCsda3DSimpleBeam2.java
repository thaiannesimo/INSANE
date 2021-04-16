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

package br.ufmg.dees.insane.predefinedmodels.modelsbem;

import br.ufmg.dees.insane.analysismodel.BemSolidElasticity;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin3D;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.Bem3dCellWithEmbeddedDiscont;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryVolume;
import br.ufmg.dees.insane.predefinedmodels.loadings.BemLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh3D;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;

import java.util.ArrayList;

/** A class to represent a prismatic bar under traction and cell with embedded discontinuity. */
/** Cells are placed inside the domain, independet from the boundary mesh */

public class BemCsda3DSimpleBeam2 extends BemModelInstance {

  private static double dE = 30000.0;
  private static double dNu = 0.2;
  private static double ft = 3.33;
  private static double gf = 0.124;
  private static double chLength = 400.0;
  private static double[] matVonParams0 = new double[] { 2.0, +0.05 * dE};
  
  // ---------------------------------------------- boundary
  private static Double lengthx = 1000.0;
  private static Double lengthy = 200.0;
  private static Double lengthz = 100.0;
  private static double loadStrip = 50;   // -- central strip for load application

  private static int neX = 4;    // -- num. boundary elem. longitudinal direction (each side of load strip)
  private static int neY = 4;    // -- num. boundary elem. vertical direction
  private static int neZ = 3;    // -- num. boundary elem. transversal direction
  private static int neISX = 2;  // -- num. bound. elem. inside load strip in beam longitudinal direction
  
  // ---------------------------------------------- domain region
  private static double w = 10;         // -- width of region with cells
  private static Double gapYb = 10.0;   // -- between botton of beam and region with cells
  private static Double gapYt = 10.0;   // -- between top of beam and region with cells
  private static Double gapZl = 10.0;   // -- between left (x-) face of beam and region with cells
  private static Double gapZr = 10.0;   // -- between left (x+) face of beam and region with cells

  private static int ncY = 8;    // -- num. cells in vertical direction
  private static int ncZ = 8;    // -- num. cells in transversal direction
  
  // ---------------------------------------------- load
  private static boolean centralLoad = true;
  private static boolean distributedLoad = false;
  private static Double load = 1000.0;
  
  // ---------------------------------------------- control
  private static Double[] dispCtrlParameters = new Double[] { 13., 1., +1.0 };  
  
  
  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "x" + lengthx.intValue() + "y" + lengthy.intValue() + "z" + lengthz.intValue());
    setFactorLessCode("" + neX + neY + neZ);
  }

  @Override
  public void setUpModelParameters(BemModel model) {

    BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
    pd.setFundamentalSolution(new Kelvin3D());
    model.setGlobalAnalysisModel(new BemSolidElasticity());
    model.setLabel(this.getClass().getSimpleName());
  }

  @Override
  public boolean setUpMaterialParameters(BemModel model) {

    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
      model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_MAZARS)) {
      MaterialSelector.setMazars(model, 0, dE, dNu, new double[] { 0.0001, 0.95, 10000.0, 1.0, 3000.0 });
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
      MaterialSelector.setLinearVonMises(model, 0, dE, dNu, matVonParams0);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_SIMO_JU)) {
      double[] param = new double[] {(ft / Math.sqrt(dE)), 0.999, chLength * ft / (gf * Math.sqrt(dE))};
      MaterialSelector.setExponentialSimoJu(model, 0, dE, dNu, param);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT) 
        || SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_OLIVER_WITH_STRONG_DISCONT)) {
      // params[0] = Gf, params[1] = ro, params[2] = k, params[3] = beta.
      // If sd = true, strong discontinuity regime directly begins after the elastic regime and no bifurcation analysis is performed.
      boolean sd = true;
      double[] param = new double[] {gf, (ft / Math.sqrt(dE)), 0.01, 0.9};    //{gf, (ft / Math.sqrt(dE)), 0.01, 0.9}
      MaterialSelector.setExponentialForCsdaSimoJu(model, 0, dE, dNu, param, sd);
      return true;
    }
    return false;
  }

    
  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

    // ------------------------- corner points (vertices)

    ArrayList<GeometryCorner> cornersGeometry = new ArrayList<GeometryCorner>();

    GeometryCorner vrb1 = new GeometryCorner("vrb1", Mesh.BPV_FFF, new IPoint3d(0.0, 0.5 * -lengthy, 0.5 * +lengthz));
    GeometryCorner vlb1 = new GeometryCorner("vlb1", Mesh.BPV_FFF, new IPoint3d(0.0, 0.5 * -lengthy, 0.5 * -lengthz));
    GeometryCorner vrt1 = new GeometryCorner("vrt1", Mesh.BPV_FFF, new IPoint3d(0.0, 0.5 * +lengthy, 0.5 * +lengthz));
    GeometryCorner vlt1 = new GeometryCorner("vlt1", Mesh.BPV_FFF, new IPoint3d(0.0, 0.5 * +lengthy, 0.5 * -lengthz));
    GeometryCorner vrb2 = new GeometryCorner("vrb2", Mesh.BPV_FFF, new IPoint3d(0.5 * lengthx - 0.5 * loadStrip, 0.5 * -lengthy, 0.5 * +lengthz));
    GeometryCorner vlb2 = new GeometryCorner("vlb2", Mesh.BPV_FFF, new IPoint3d(0.5 * lengthx - 0.5 * loadStrip, 0.5 * -lengthy, 0.5 * -lengthz));
    GeometryCorner vrt2 = new GeometryCorner("vrt2", Mesh.BPV_FFF, new IPoint3d(0.5 * lengthx - 0.5 * loadStrip, 0.5 * +lengthy, 0.5 * +lengthz));
    GeometryCorner vlt2 = new GeometryCorner("vlt2", Mesh.BPV_FFF, new IPoint3d(0.5 * lengthx - 0.5 * loadStrip, 0.5 * +lengthy, 0.5 * -lengthz));
    GeometryCorner vrb3 = new GeometryCorner("vrb3", Mesh.BPV_FFF, new IPoint3d(0.5 * lengthx + 0.5 * loadStrip, 0.5 * -lengthy, 0.5 * +lengthz));
    GeometryCorner vlb3 = new GeometryCorner("vlb3", Mesh.BPV_FFF, new IPoint3d(0.5 * lengthx + 0.5 * loadStrip, 0.5 * -lengthy, 0.5 * -lengthz));
    GeometryCorner vrt3 = new GeometryCorner("vrt3", Mesh.BPV_FFF, new IPoint3d(0.5 * lengthx + 0.5 * loadStrip, 0.5 * +lengthy, 0.5 * +lengthz));
    GeometryCorner vlt3 = new GeometryCorner("vlt3", Mesh.BPV_FFF, new IPoint3d(0.5 * lengthx + 0.5 * loadStrip, 0.5 * +lengthy, 0.5 * -lengthz));  
    GeometryCorner vrb4 = new GeometryCorner("vrb4", Mesh.BPV_FFF, new IPoint3d(lengthx, 0.5 * -lengthy, 0.5 * +lengthz));
    GeometryCorner vlb4 = new GeometryCorner("vlb4", Mesh.BPV_FFF, new IPoint3d(lengthx, 0.5 * -lengthy, 0.5 * -lengthz));
    GeometryCorner vrt4 = new GeometryCorner("vrt4", Mesh.BPV_FFF, new IPoint3d(lengthx, 0.5 * +lengthy, 0.5 * +lengthz));
    GeometryCorner vlt4 = new GeometryCorner("vlt4", Mesh.BPV_FFF, new IPoint3d(lengthx, 0.5 * +lengthy, 0.5 * -lengthz));
        
    GeometryCorner ivrb1 = new GeometryCorner("ivrb1", new IPoint3d(0.5 * lengthx - 0.5 * w, 0.5 * -lengthy + gapYb, 0.5 * +lengthz - gapZr));
    GeometryCorner ivlb1 = new GeometryCorner("ivlb1", new IPoint3d(0.5 * lengthx - 0.5 * w, 0.5 * -lengthy + gapYb, 0.5 * -lengthz + gapZl));
    GeometryCorner ivrt1 = new GeometryCorner("ivrt1", new IPoint3d(0.5 * lengthx - 0.5 * w, 0.5 * +lengthy - gapYt, 0.5 * +lengthz - gapZr));
    GeometryCorner ivlt1 = new GeometryCorner("ivlt1", new IPoint3d(0.5 * lengthx - 0.5 * w, 0.5 * +lengthy - gapYt, 0.5 * -lengthz + gapZl));
    GeometryCorner ivrb2 = new GeometryCorner("ivrb2", new IPoint3d(0.5 * lengthx + 0.5 * w, 0.5 * -lengthy + gapYb, 0.5 * +lengthz - gapZr));
    GeometryCorner ivlb2 = new GeometryCorner("ivlb2", new IPoint3d(0.5 * lengthx + 0.5 * w, 0.5 * -lengthy + gapYb, 0.5 * -lengthz + gapZl));
    GeometryCorner ivrt2 = new GeometryCorner("ivrt2", new IPoint3d(0.5 * lengthx + 0.5 * w, 0.5 * +lengthy - gapYt, 0.5 * +lengthz - gapZr));
    GeometryCorner ivlt2 = new GeometryCorner("ivlt2", new IPoint3d(0.5 * lengthx + 0.5 * w, 0.5 * +lengthy - gapYt, 0.5 * -lengthz + gapZl));
    
    cornersGeometry.add(vrb1);
    cornersGeometry.add(vlb1);
    cornersGeometry.add(vlt1);
    cornersGeometry.add(vrt1);
    cornersGeometry.add(vrb2);
    cornersGeometry.add(vlb2);
    cornersGeometry.add(vlt2);
    cornersGeometry.add(vrt2);
    cornersGeometry.add(vrb3);
    cornersGeometry.add(vlb3);
    cornersGeometry.add(vlt3);
    cornersGeometry.add(vrt3);
    cornersGeometry.add(vrb4);
    cornersGeometry.add(vlb4);
    cornersGeometry.add(vlt4);
    cornersGeometry.add(vrt4);
    cornersGeometry.add(ivrb1);
    cornersGeometry.add(ivlb1);
    cornersGeometry.add(ivlt1);
    cornersGeometry.add(ivrt1);
    cornersGeometry.add(ivrb2);
    cornersGeometry.add(ivlb2);
    cornersGeometry.add(ivlt2);
    cornersGeometry.add(ivrt2);
    
    // ------------------------- edges lines
    
    ArrayList<GeometryEdge> edgesGeometry = new ArrayList<GeometryEdge>();

    GeometryEdge bedge1 = new GeometryLine("bedge1", Mesh.BPV_FFF, vrb1, vlb1, neZ, Shapes.LINEAR);
    GeometryEdge ledge1 = new GeometryLine("ledge1", Mesh.BPV_FFF, vlb1, vlt1, neY, Shapes.LINEAR);
    GeometryEdge tedge1 = new GeometryLine("tedge1", Mesh.BPV_FFF, vlt1, vrt1, neZ, Shapes.LINEAR);
    GeometryEdge redge1 = new GeometryLine("redge1", Mesh.BPV_FFF, vrt1, vrb1, neY, Shapes.LINEAR);

    GeometryEdge bedge2 = new GeometryLine("bedge2", Mesh.BPV_FFF, vrb2, vlb2, neZ, Shapes.LINEAR);
    GeometryEdge ledge2 = new GeometryLine("ledge2", Mesh.BPV_FFF, vlb2, vlt2, neY, Shapes.LINEAR);
    GeometryEdge tedge2 = new GeometryLine("tedge2", Mesh.BPV_FFF, vlt2, vrt2, neZ, Shapes.LINEAR);
    GeometryEdge redge2 = new GeometryLine("redge2", Mesh.BPV_FFF, vrt2, vrb2, neY, Shapes.LINEAR);   
    
    GeometryEdge bedge3 = new GeometryLine("bedge3", Mesh.BPV_FFF, vrb3, vlb3, neZ, Shapes.LINEAR);
    GeometryEdge ledge3 = new GeometryLine("ledge3", Mesh.BPV_FFF, vlb3, vlt3, neY, Shapes.LINEAR);
    GeometryEdge tedge3 = new GeometryLine("tedge3", Mesh.BPV_FFF, vlt3, vrt3, neZ, Shapes.LINEAR);
    GeometryEdge redge3 = new GeometryLine("redge3", Mesh.BPV_FFF, vrt3, vrb3, neY, Shapes.LINEAR);    
    
    GeometryEdge bedge4 = new GeometryLine("bedge4", Mesh.BPV_FFF, vrb4, vlb4, neZ, Shapes.LINEAR);
    GeometryEdge ledge4 = new GeometryLine("ledge4", Mesh.BPV_FFF, vlb4, vlt4, neY, Shapes.LINEAR);
    GeometryEdge tedge4 = new GeometryLine("tedge4", Mesh.BPV_FFF, vlt4, vrt4, neZ, Shapes.LINEAR);
    GeometryEdge redge4 = new GeometryLine("redge4", Mesh.BPV_FFF, vrt4, vrb4, neY, Shapes.LINEAR);
    
    GeometryEdge rbedge12 = new GeometryLine("rbedge12", Mesh.BPV_FFF, vrb1, vrb2, neX, Shapes.LINEAR);
    GeometryEdge rbedge23 = new GeometryLine("rbedge23", Mesh.BPV_FFF, vrb2, vrb3, neISX, Shapes.LINEAR);
    GeometryEdge rbedge34 = new GeometryLine("rbedge34", Mesh.BPV_FFF, vrb3, vrb4, neX, Shapes.LINEAR);
    GeometryEdge lbedge12 = new GeometryLine("lbedge12", Mesh.BPV_FFF, vlb1, vlb2, neX, Shapes.LINEAR);
    GeometryEdge lbedge23 = new GeometryLine("lbedge23", Mesh.BPV_FFF, vlb2, vlb3, neISX, Shapes.LINEAR);
    GeometryEdge lbedge34 = new GeometryLine("lbedge34", Mesh.BPV_FFF, vlb3, vlb4, neX, Shapes.LINEAR);
    GeometryEdge ltedge12 = new GeometryLine("ltedge12", Mesh.BPV_FFF, vlt1, vlt2, neX, Shapes.LINEAR);
    GeometryEdge ltedge23 = new GeometryLine("ltedge23", Mesh.BPV_FFF, vlt2, vlt3, neISX, Shapes.LINEAR);
    GeometryEdge ltedge34 = new GeometryLine("ltedge34", Mesh.BPV_FFF, vlt3, vlt4, neX, Shapes.LINEAR);    
    GeometryEdge rtedge12 = new GeometryLine("rtedge12", Mesh.BPV_FFF, vrt1, vrt2, neX, Shapes.LINEAR);
    GeometryEdge rtedge23 = new GeometryLine("rtedge23", Mesh.BPV_FFF, vrt2, vrt3, neISX, Shapes.LINEAR);
    GeometryEdge rtedge34 = new GeometryLine("rtedge34", Mesh.BPV_FFF, vrt3, vrt4, neX, Shapes.LINEAR);
    
    GeometryEdge bEdg1i = new GeometryLine("bEdg1i", ivrb1, ivlb1, ncZ, Shapes.LINEAR);
    GeometryEdge lEdg1i = new GeometryLine("lEdg1i", ivlb1, ivlt1, ncY, Shapes.LINEAR);
    GeometryEdge tEdg1i = new GeometryLine("tEdg1i", ivlt1, ivrt1, ncZ, Shapes.LINEAR);
    GeometryEdge rEdg1i = new GeometryLine("rEdg1i", ivrt1, ivrb1, ncY, Shapes.LINEAR);
    GeometryEdge bEdg2i = new GeometryLine("bEdg2i", ivrb2, ivlb2, ncZ, Shapes.LINEAR);
    GeometryEdge lEdg2i = new GeometryLine("lEdg2i", ivlb2, ivlt2, ncY, Shapes.LINEAR);
    GeometryEdge tEdg2i = new GeometryLine("tEdg2i", ivlt2, ivrt2, ncZ, Shapes.LINEAR);
    GeometryEdge rEdg2i = new GeometryLine("rEdg2i", ivrt2, ivrb2, ncY, Shapes.LINEAR);
    GeometryEdge rbEdg12i = new GeometryLine("rbEdg12i", ivrb1, ivrb2, 1, Shapes.LINEAR);
    GeometryEdge lbEdg12i = new GeometryLine("lbEdg12i", ivlb1, ivlb2, 1, Shapes.LINEAR);
    GeometryEdge ltEdg12i = new GeometryLine("ltEdg12i", ivlt1, ivlt2, 1, Shapes.LINEAR);
    GeometryEdge rtEdg12i = new GeometryLine("rtEdg12i", ivrt1, ivrt2, 1, Shapes.LINEAR);

    
    edgesGeometry.add(bedge1);
    edgesGeometry.add(ledge1);
    edgesGeometry.add(tedge1);
    edgesGeometry.add(redge1);
    edgesGeometry.add(bedge2);
    edgesGeometry.add(ledge2);
    edgesGeometry.add(tedge2);
    edgesGeometry.add(redge2);
    edgesGeometry.add(bedge3);
    edgesGeometry.add(ledge3);
    edgesGeometry.add(tedge3);
    edgesGeometry.add(redge3);
    edgesGeometry.add(bedge4);
    edgesGeometry.add(ledge4);
    edgesGeometry.add(tedge4);
    edgesGeometry.add(redge4);
    edgesGeometry.add(rbedge12);
    edgesGeometry.add(rbedge23);
    edgesGeometry.add(rbedge34);
    edgesGeometry.add(lbedge12);
    edgesGeometry.add(lbedge23);
    edgesGeometry.add(lbedge34);
    edgesGeometry.add(ltedge12);
    edgesGeometry.add(ltedge23);
    edgesGeometry.add(ltedge34);
    edgesGeometry.add(rtedge12);
    edgesGeometry.add(rtedge23);
    edgesGeometry.add(rtedge34);
    edgesGeometry.add(bEdg1i);
    edgesGeometry.add(lEdg1i);
    edgesGeometry.add(tEdg1i);
    edgesGeometry.add(rEdg1i);
    edgesGeometry.add(bEdg2i);
    edgesGeometry.add(lEdg2i);
    edgesGeometry.add(tEdg2i);
    edgesGeometry.add(rEdg2i);
    edgesGeometry.add(rbEdg12i);
    edgesGeometry.add(lbEdg12i);
    edgesGeometry.add(ltEdg12i);
    edgesGeometry.add(rtEdg12i);
    
    // ------------------------- boundary surfaces
    
    ArrayList<GeometrySurface> surfaceGeometry = new ArrayList<GeometrySurface>();
    
    GeometrySurface faceBack = new GeometrySurface("faceBack", Mesh.BPV_FFF, bedge1, redge1, tedge1, ledge1, -1, -1, -1, -1);
    GeometrySurface faceFront = new GeometrySurface("faceFront", Mesh.BPV_FFF, bedge4, ledge4, tedge4, redge4, +1, +1, +1, +1);
    GeometrySurface faceB1 = new GeometrySurface("faceB1", Mesh.BPV_FFF, lbedge12, bedge2, rbedge12, bedge1, +1, -1, -1, +1);
    GeometrySurface faceB2 = new GeometrySurface("faceB2", Mesh.BPV_FFF, lbedge23, bedge3, rbedge23, bedge2, +1, -1, -1, +1);
    GeometrySurface faceB3 = new GeometrySurface("faceB3", Mesh.BPV_FFF, lbedge34, bedge4, rbedge34, bedge3, +1, -1, -1, +1);
    GeometrySurface faceL1 = new GeometrySurface("faceL1", Mesh.BPV_FFF, ltedge12, ledge2, lbedge12, ledge1, +1, -1, -1, +1);
    GeometrySurface faceL2 = new GeometrySurface("faceL2", Mesh.BPV_FFF, ltedge23, ledge3, lbedge23, ledge2, +1, -1, -1, +1);
    GeometrySurface faceL3 = new GeometrySurface("faceL3", Mesh.BPV_FFF, ltedge34, ledge4, lbedge34, ledge3, +1, -1, -1, +1);
    GeometrySurface faceR1 = new GeometrySurface("faceR1", Mesh.BPV_FFF, rbedge12, redge2, rtedge12, redge1, +1, -1, -1, +1);
    GeometrySurface faceR2 = new GeometrySurface("faceR2", Mesh.BPV_FFF, rbedge23, redge3, rtedge23, redge2, +1, -1, -1, +1);
    GeometrySurface faceR3 = new GeometrySurface("faceR3", Mesh.BPV_FFF, rbedge34, redge4, rtedge34, redge3, +1, -1, -1, +1);
    GeometrySurface faceT1 = new GeometrySurface("faceT1", Mesh.BPV_FFF, rtedge12, tedge2, ltedge12, tedge1, +1, -1, -1, +1);
    GeometrySurface faceT2 = new GeometrySurface("faceT2", Mesh.BPV_FFF, rtedge23, tedge3, ltedge23, tedge2, +1, -1, -1, +1);
    GeometrySurface faceT3 = new GeometrySurface("faceT3", Mesh.BPV_FFF, rtedge34, tedge4, ltedge34, tedge3, +1, -1, -1, +1);

    // ------------------------- internal surfaces that delimit a volume
    String internal = new String();
    GeometrySurface ifcBack = new GeometrySurface("ifcBack", bEdg1i, lEdg1i, tEdg1i, rEdg1i, +1, +1, +1, +1, internal);
    GeometrySurface ifcFront = new GeometrySurface("ifcFront", bEdg2i, lEdg2i, tEdg2i, rEdg2i, +1, +1, +1, +1, internal);
    GeometrySurface ifcB1 = new GeometrySurface("ifcB1", lbEdg12i, bEdg2i, rbEdg12i, bEdg1i, +1, -1, -1, +1, internal);
    GeometrySurface ifcL1 = new GeometrySurface("ifcL1", ltEdg12i, lEdg2i, lbEdg12i, lEdg1i, +1, -1, -1, +1, internal);
    GeometrySurface ifcR1 = new GeometrySurface("ifcR1", rbEdg12i, rEdg2i, rtEdg12i, rEdg1i, +1, -1, -1, +1, internal);
    GeometrySurface ifcT1 = new GeometrySurface("ifcT1", rtEdg12i, tEdg2i, ltEdg12i, tEdg1i, +1, -1, -1, +1, internal);

    surfaceGeometry.add(faceBack);
    surfaceGeometry.add(faceFront);
    surfaceGeometry.add(faceB1);
    surfaceGeometry.add(faceL1);
    surfaceGeometry.add(faceT1);
    surfaceGeometry.add(faceR1);
    surfaceGeometry.add(faceB2);
    surfaceGeometry.add(faceL2);
    surfaceGeometry.add(faceT2);
    surfaceGeometry.add(faceR2);
    surfaceGeometry.add(faceB3);
    surfaceGeometry.add(faceL3);
    surfaceGeometry.add(faceT3);
    surfaceGeometry.add(faceR3);
    surfaceGeometry.add(ifcBack);
    surfaceGeometry.add(ifcFront);
    surfaceGeometry.add(ifcB1);
    surfaceGeometry.add(ifcL1);
    surfaceGeometry.add(ifcR1);
    surfaceGeometry.add(ifcT1);

    // ------------------------- volumes (to be discretized in cells) : in order -> a surface followed by its opposite surface
    
    ArrayList<GeometryVolume> volumeGeometry = new ArrayList<GeometryVolume>();
    GeometryVolume volumA = new GeometryVolume("volumA", ifcL1, ifcR1, ifcBack, ifcFront, ifcT1, ifcB1);
    volumeGeometry.add(volumA);
  
    // ------------------------- 

    BemMesh boundaryI = new BemMesh3D(model, discretizationFactor, cornersGeometry, edgesGeometry, surfaceGeometry, volumeGeometry);
    bemMesh.add(boundaryI);

  } // ------------------------- end of:  setUpGeometryAndDiscretizationParameters


  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometrySurface> surfaceGeometry = bemMesh.get(0).getSurfaceGeometry();

    if (centralLoad) {
      double q1 = load / ((loadStrip * lengthx) * lengthz);
      double[] load1 = new double[] { 0.0, -1.0 * q1, 0.0 };
      BemLoadings.applyConstantLoad(load1, Geometry.getGeometrySurface("faceT2", surfaceGeometry), model);
    } else if (distributedLoad) {
      double q2 = load / (lengthx * lengthz);
      double[] load2 = new double[] { 0.0, -1.0 * q2, 0.0 };
      BemLoadings.applyConstantLoad(load2, Geometry.getGeometrySurface("faceT1", surfaceGeometry), model);
      BemLoadings.applyConstantLoad(load2, Geometry.getGeometrySurface("faceT2", surfaceGeometry), model);
      BemLoadings.applyConstantLoad(load2, Geometry.getGeometrySurface("faceT3", surfaceGeometry), model);
    } else {
      System.out.println("\n\n @----> Load definition error, on model BemCsda3DSimpleBeam2 ! \n\n");
    }
  }  // ------------------------ end setUpLoadings
  
  
  @Override
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

    if (SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
      IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(solution, dispCtrlParameters);
      return true;
    }
    return false;
  }

  
  @Override
  public void activateParticularCells(BemModel model) {

    double tol = 0.001;
    double x1 = 0.5 * lengthx - 0.5 * w * lengthx - tol;
    double x2 = 0.5 * lengthx + 0.5 * w * lengthx + tol;
    double y1 = - 0.5 * lengthy + gapYb - tol;
    double y2 = - 0.5 * lengthy + gapYb + tol;
    double z1 = - 0.5 * lengthz + gapYb - tol;
    double z2 = + 0.5 * lengthz - gapYb + tol;
        
    for (int i = 0; i < model.getElementsList().size(); i++) {
      BemElement elem = (BemElement) model.getElementsList().get(i);
      if (elem.isInternal() && elem instanceof Bem3dCellWithEmbeddedDiscont) {
        int count = 0;
        ArrayList<ElementNode> initDiscontElemFace = new ArrayList<ElementNode>();
                
        for (int j = 0; j < elem.getIncidence().size(); j++) {
          
          IPoint3d pt = elem.getIncidence().get(j).getNode().getPoint();
//          if (pt.getX() > x1 && pt.getX() < x2 && pt.getY() > y1 && pt.getY() < y2 && pt.getZ() > z1 && pt.getZ() < z2) {
//            count++;
//            initDiscontElemFace.add(elem.getIncidence().get(j));
//          }
          
          
          // trecho temporário, que arbitra face de início de descontinuidade no fundo de cada célula. Esse procedimento
          //  é útil para ativação da descontinuidade em várias céluas simultaneamente, sem o mecanismo de propagação. 
          //  Deve ser apagado, quando o tal mecanismo for implementado!
          // *****************************************************************************
          if ((pt.getY() > (0.5 * lengthy + gapYb - 0.0001)) && (pt.getY() < (0.5 * lengthy + gapYb + 0.0001)) ){
            count++;
            initDiscontElemFace.add(elem.getIncidence().get(j));
          }
          // *****************************************************************************    
          
          if (count > 3) {    // mín. 4 ptos para definir face de uma célula hexaedrica

            elem.setActive(true);
            for (int k = 0; k < elem.getIncidence().size(); k++) {
              ((BemNode) elem.getIncidence().get(k).getNode()).setActive(true);
            }

            ((Bem3dCellWithEmbeddedDiscont) elem).setGeomIncOfDiscontInitialFace(initDiscontElemFace);
            initDiscontElemFace.clear();
          }
        }
      }
    }
  }
  
  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();

    BemMesh.setParticularNodeBoundaryConditionAlongArbitraryLine(model, new IPoint3d(0.0, 0.5 * -lengthy, 0.5 * -lengthz), 
        new IPoint3d(0.0, 0.5 * -lengthy, 0.5 * +lengthz), Mesh.BPV_TTF);
    BemMesh.setParticularNodeBoundaryConditionAlongArbitraryLine(model, new IPoint3d(lengthx, 0.5 * -lengthy, 0.5 * -lengthz), 
        new IPoint3d(lengthx, 0.5 * -lengthy, 0.5 * +lengthz), Mesh.BPV_FTF);    
    
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0, 0.5 * -lengthy, 0.5 * -lengthz), Mesh.BPV_TTF);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0, 0.5 * -lengthy, 0.5 * +lengthz), Mesh.BPV_TTT);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(lengthx, 0.5 * -lengthy, 0.5 * +lengthz), Mesh.BPV_FTT);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(lengthx, 0.5 * -lengthy, 0.5 * -lengthz), Mesh.BPV_FTF);
    
  }
  
  
}  // ======================================================================  end of class BemCsda3DSimpleBeam2
