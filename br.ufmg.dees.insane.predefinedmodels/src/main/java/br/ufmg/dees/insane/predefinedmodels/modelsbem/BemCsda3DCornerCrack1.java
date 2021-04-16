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
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCircle;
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
import java.util.ArrayList;

/** A class to represent a prismatic bar under traction and cell with embedded discontinuity. */

public class BemCsda3DCornerCrack1 extends BemModelInstance {

  private static double dE = 100.0;
  private static double dNu = 0.2;
  private static double ft = 1.0;         
  private static double gf = 0.02;
  private static double chLength = 400.0;
  // ----------------------------------------------
  private static Double lengthx = 10.0;     // -- crack plane XY
  private static Double lengthy = 10.0;     // -- crack plane XY
  private static Double lengthz = 20.0;     // -- total hight
  private static double notchW = 0.50;      // -- between notches faces
  private static double notchA = 2.5;       // -- notch dimension
  // ----------------------------------------------
  private static int nunDivRadial = 5;
  private static int nunDivNotchToCorner = 8;
  private static int nunDivHigth = 4;
  // ----------------------------------------------
  private static Double[] dispCtrlParameters = new Double[] { 22., 3., +0.01 };   // { 13., 2., -1.0 };
  // ----------------------------------------------
  private static boolean tensionLoad = true;
  private static Double f1 = 100.0 / (lengthx * lengthy);
  // ----------------------------------------------
  
  IPoint3d centerA = new IPoint3d(0.0, 0.0, -lengthz / 2.0);
  IPoint3d centerB = new IPoint3d(0.0, 0.0, -notchW / 2.0);
  IPoint3d centerC = new IPoint3d(0.0, 0.0, +notchW / 2.0);
  IPoint3d centerD = new IPoint3d(0.0, 0.0, +lengthz / 2.0);
  
  @Override
  public void setModelIdentification(BemModel model) {
    model.setLabel(model.getLabel() + "_" + "x" + lengthx.intValue() + "y" + lengthy.intValue() + "z" + lengthz.intValue());
    setFactorLessCode("" + nunDivRadial + nunDivNotchToCorner + nunDivHigth);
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
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT) 
        || SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_OLIVER_WITH_STRONG_DISCONT)) {
      // params[0] = Gf, params[1] = ro, params[2] = k, params[3] = beta.
      // If sd = true, strong discontinuity regime directly begins after the elastic regime and no bifurcation analysis is performed.
      boolean sd = true;
      double[] param = new double[] {gf, (ft / Math.sqrt(dE)), 0.01, 0.9};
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

    GeometryCorner c1A = new GeometryCorner("c1A", Mesh.BPV_TTT, new IPoint3d(0.0, 0.0, 0.5 * -lengthz));
    GeometryCorner c2A = new GeometryCorner("c2A", Mesh.BPV_TTT, new IPoint3d(notchA, 0.0, 0.5 * -lengthz));
    GeometryCorner c3A = new GeometryCorner("c3A", Mesh.BPV_TTT, new IPoint3d(lengthx, 0.0, 0.5 * -lengthz));
    GeometryCorner c4A = new GeometryCorner("c4A", Mesh.BPV_TTT, new IPoint3d(lengthx, lengthy, 0.5 * -lengthz));
    GeometryCorner c5A = new GeometryCorner("c5A", Mesh.BPV_TTT, new IPoint3d(0.0, lengthy, 0.5 * -lengthz));
    GeometryCorner c6A = new GeometryCorner("c6A", Mesh.BPV_TTT, new IPoint3d(0.0, notchA, 0.5 * -lengthz));
    GeometryCorner ccA = new GeometryCorner("ccA", Mesh.BPV_TTT, new IPoint3d(notchA * Math.cos(Math.PI / 4.0), notchA * Math.sin(Math.PI / 4.0) , 0.5 * -lengthz));
    GeometryCorner c1B = new GeometryCorner("c1B", Mesh.BPV_FFF, new IPoint3d(0.0, 0.0, -notchW / 2.0));
    GeometryCorner c2B = new GeometryCorner("c2B", Mesh.BPV_FFF, new IPoint3d(notchA, 0.0, -notchW / 2.0));
    GeometryCorner c3B = new GeometryCorner("c3B", Mesh.BPV_FFF, new IPoint3d(lengthx, 0.0, -notchW / 2.0));
    GeometryCorner c4B = new GeometryCorner("c4B", Mesh.BPV_FFF, new IPoint3d(lengthx, lengthy, -notchW / 2.0));
    GeometryCorner c5B = new GeometryCorner("c5B", Mesh.BPV_FFF, new IPoint3d(0.0, lengthy, -notchW / 2.0));
    GeometryCorner c6B = new GeometryCorner("c6B", Mesh.BPV_FFF, new IPoint3d(0.0, notchA, -notchW / 2.0));
    GeometryCorner ccB = new GeometryCorner("ccB", Mesh.BPV_FFF, new IPoint3d(notchA * Math.cos(Math.PI / 4.0), notchA * Math.sin(Math.PI / 4.0) , -notchW / 2.0));
    GeometryCorner c1C = new GeometryCorner("c1C", Mesh.BPV_FFF, new IPoint3d(0.0, 0.0, +notchW / 2.0));
    GeometryCorner c2C = new GeometryCorner("c2C", Mesh.BPV_FFF, new IPoint3d(notchA, 0.0, +notchW / 2.0));
    GeometryCorner c3C = new GeometryCorner("c3C", Mesh.BPV_FFF, new IPoint3d(lengthx, 0.0, +notchW / 2.0));
    GeometryCorner c4C = new GeometryCorner("c4C", Mesh.BPV_FFF, new IPoint3d(lengthx, lengthy, +notchW / 2.0));
    GeometryCorner c5C = new GeometryCorner("c5C", Mesh.BPV_FFF, new IPoint3d(0.0, lengthy, +notchW / 2.0));
    GeometryCorner c6C = new GeometryCorner("c6C", Mesh.BPV_FFF, new IPoint3d(0.0, notchA, +notchW / 2.0));
    GeometryCorner ccC = new GeometryCorner("ccC", Mesh.BPV_FFF, new IPoint3d(notchA * Math.cos(Math.PI / 4.0), notchA * Math.sin(Math.PI / 4.0) , +notchW / 2.0));
    GeometryCorner c1D = new GeometryCorner("c1D", Mesh.BPV_FFF, new IPoint3d(0.0, 0.0, 0.5 * +lengthz));
    GeometryCorner c2D = new GeometryCorner("c2D", Mesh.BPV_FFF, new IPoint3d(notchA, 0.0, 0.5 * +lengthz));
    GeometryCorner c3D = new GeometryCorner("c3D", Mesh.BPV_FFF, new IPoint3d(lengthx, 0.0, 0.5 * +lengthz));
    GeometryCorner c4D = new GeometryCorner("c4D", Mesh.BPV_FFF, new IPoint3d(lengthx, lengthy, 0.5 * +lengthz));
    GeometryCorner c5D = new GeometryCorner("c5D", Mesh.BPV_FFF, new IPoint3d(0.0, lengthy, 0.5 * +lengthz));
    GeometryCorner c6D = new GeometryCorner("c6D", Mesh.BPV_FFF, new IPoint3d(0.0, notchA, 0.5 * +lengthz));
    GeometryCorner ccD = new GeometryCorner("ccD", Mesh.BPV_FFF, new IPoint3d(notchA * Math.cos(Math.PI / 4.0), notchA * Math.sin(Math.PI / 4.0) , 0.5 * +lengthz));
    
    cornersGeometry.add(c1A);
    cornersGeometry.add(c2A);
    cornersGeometry.add(c3A);
    cornersGeometry.add(c4A);
    cornersGeometry.add(c5A);
    cornersGeometry.add(c6A);
    cornersGeometry.add(ccA);
    cornersGeometry.add(c1B);
    cornersGeometry.add(c2B);
    cornersGeometry.add(c3B);
    cornersGeometry.add(c4B);
    cornersGeometry.add(c5B);
    cornersGeometry.add(c6B);
    cornersGeometry.add(ccB);
    cornersGeometry.add(c1C);
    cornersGeometry.add(c2C);
    cornersGeometry.add(c3C);
    cornersGeometry.add(c4C);
    cornersGeometry.add(c5C);
    cornersGeometry.add(c6C);
    cornersGeometry.add(ccC);
    cornersGeometry.add(c1D);
    cornersGeometry.add(c2D);
    cornersGeometry.add(c3D);
    cornersGeometry.add(c4D);
    cornersGeometry.add(c5D);
    cornersGeometry.add(c6D);
    cornersGeometry.add(ccD);
    
    // ------------------------- edges lines
   
    ArrayList<GeometryEdge> edgesGeometry = new ArrayList<GeometryEdge>();

    GeometryEdge edA12 = new GeometryLine("edA12", Mesh.BPV_TTT, c1A, c2A, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edA23 = new GeometryLine("edA23", Mesh.BPV_TTT, c2A, c3A, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edA34 = new GeometryLine("edA34", Mesh.BPV_TTT, c3A, c4A, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edA45 = new GeometryLine("edA45", Mesh.BPV_TTT, c4A, c5A, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edA56 = new GeometryLine("edA56", Mesh.BPV_TTT, c5A, c6A, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edA61 = new GeometryLine("edA61", Mesh.BPV_TTT, c6A, c1A, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edA2c = new GeometryCircle("edA2c", Mesh.BPV_TTT, c2A, ccA, notchA, centerA, 0.0, Math.PI / 4.0, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edA6c = new GeometryCircle("edA6c", Mesh.BPV_TTT, c6A, ccA, notchA, centerA, Math.PI / 2.0, Math.PI / 4.0, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edA4c = new GeometryLine("edA4c", Mesh.BPV_TTT, c4A, ccA, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edB12 = new GeometryLine("edB12", Mesh.BPV_FFF, c1B, c2B, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edB23 = new GeometryLine("edB23", Mesh.BPV_FFF, c2B, c3B, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edB34 = new GeometryLine("edB34", Mesh.BPV_FFF, c3B, c4B, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edB45 = new GeometryLine("edB45", Mesh.BPV_FFF, c4B, c5B, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edB56 = new GeometryLine("edB56", Mesh.BPV_FFF, c5B, c6B, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edB61 = new GeometryLine("edB61", Mesh.BPV_FFF, c6B, c1B, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edB2c = new GeometryCircle("edB2c", Mesh.BPV_FFF, c2B, ccB, notchA, centerB, 0.0, Math.PI / 4.0, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edB6c = new GeometryCircle("edB6c", Mesh.BPV_FFF, c6B, ccB, notchA, centerB, Math.PI / 2.0, Math.PI / 4.0, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edB4c = new GeometryLine("edB4c", Mesh.BPV_FFF, c4B, ccB, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edC12 = new GeometryLine("edC12", Mesh.BPV_FFF, c1C, c2C, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edC23 = new GeometryLine("edC23", Mesh.BPV_FFF, c2C, c3C, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edC34 = new GeometryLine("edC34", Mesh.BPV_FFF, c3C, c4C, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edC45 = new GeometryLine("edC45", Mesh.BPV_FFF, c4C, c5C, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edC56 = new GeometryLine("edC56", Mesh.BPV_FFF, c5C, c6C, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edC61 = new GeometryLine("edCb61", Mesh.BPV_FFF, c6C, c1C, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edC2c = new GeometryCircle("edC2c", Mesh.BPV_FFF, c2C, ccC, notchA, centerC, 0.0, Math.PI / 4.0, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edC6c = new GeometryCircle("edC6c", Mesh.BPV_FFF, c6C, ccC, notchA, centerC, Math.PI / 2.0, Math.PI / 4.0, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edC4c = new GeometryLine("edC4c", Mesh.BPV_FFF, c4C, ccC, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edD12 = new GeometryLine("edD12", Mesh.BPV_FFF, c1D, c2D, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edD23 = new GeometryLine("edD23", Mesh.BPV_FFF, c2D, c3D, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edD34 = new GeometryLine("edD34", Mesh.BPV_FFF, c3D, c4D, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edD45 = new GeometryLine("edD45", Mesh.BPV_FFF, c4D, c5D, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edD56 = new GeometryLine("edD56", Mesh.BPV_FFF, c5D, c6D, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edD61 = new GeometryLine("edD61", Mesh.BPV_FFF, c6D, c1D, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edD2c = new GeometryCircle("edD2c", Mesh.BPV_FFF, c2D, ccD, notchA, centerD, 0.0, Math.PI / 4.0, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edD6c = new GeometryCircle("edD6c", Mesh.BPV_FFF, c6D, ccD, notchA, centerD, Math.PI / 2.0, Math.PI / 4.0, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edD4c = new GeometryLine("edD4c", Mesh.BPV_FFF, c4D, ccD, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edAB1 = new GeometryLine("edAB1", Mesh.BPV_FFF, c1A, c1B, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edAB2 = new GeometryLine("edAB2", Mesh.BPV_FFF, c2A, c2B, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edAB3 = new GeometryLine("edAB3", Mesh.BPV_FFF, c3A, c3B, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edAB4 = new GeometryLine("edAB4", Mesh.BPV_FFF, c4A, c4B, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edAB5 = new GeometryLine("edAB5", Mesh.BPV_FFF, c5A, c5B, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edAB6 = new GeometryLine("edAB6", Mesh.BPV_FFF, c6A, c6B, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edBCc = new GeometryLine("edBCc", Mesh.BPV_FFF, ccB, ccC, 1, Shapes.LINEAR);
    GeometryEdge edBC2 = new GeometryLine("edBC2", Mesh.BPV_FFF, c2B, c2C, 1, Shapes.LINEAR);
    GeometryEdge edBC3 = new GeometryLine("edBC3", Mesh.BPV_FFF, c3B, c3C, 1, Shapes.LINEAR);
    GeometryEdge edBC4 = new GeometryLine("edBC4", Mesh.BPV_FFF, c4B, c4C, 1, Shapes.LINEAR);
    GeometryEdge edBC5 = new GeometryLine("edBC5", Mesh.BPV_FFF, c5B, c5C, 1, Shapes.LINEAR);
    GeometryEdge edBC6 = new GeometryLine("edBC6", Mesh.BPV_FFF, c6B, c6C, 1, Shapes.LINEAR);
    GeometryEdge edCD1 = new GeometryLine("edCD1", Mesh.BPV_FFF, c1C, c1D, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edCD2 = new GeometryLine("edCD2", Mesh.BPV_FFF, c2C, c2D, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edCD3 = new GeometryLine("edCD3", Mesh.BPV_FFF, c3C, c3D, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edCD4 = new GeometryLine("edCD4", Mesh.BPV_FFF, c4C, c4D, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edCD5 = new GeometryLine("edCD5", Mesh.BPV_FFF, c5C, c5D, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edCD6 = new GeometryLine("edCD6", Mesh.BPV_FFF, c6C, c6D, nunDivHigth, Shapes.LINEAR);
  
    edgesGeometry.add(edA12);
    edgesGeometry.add(edA23);
    edgesGeometry.add(edA34);
    edgesGeometry.add(edA45);
    edgesGeometry.add(edA56);
    edgesGeometry.add(edA61);    
    edgesGeometry.add(edA2c);
    edgesGeometry.add(edA6c);
    edgesGeometry.add(edA4c);
    edgesGeometry.add(edB12);
    edgesGeometry.add(edB23);
    edgesGeometry.add(edB34);
    edgesGeometry.add(edB45);
    edgesGeometry.add(edB56);
    edgesGeometry.add(edB61);
    edgesGeometry.add(edB2c);
    edgesGeometry.add(edB6c);
    edgesGeometry.add(edB4c);
    edgesGeometry.add(edC12);
    edgesGeometry.add(edC23);
    edgesGeometry.add(edC34);
    edgesGeometry.add(edC45);
    edgesGeometry.add(edC56);
    edgesGeometry.add(edC61);    
    edgesGeometry.add(edC2c);
    edgesGeometry.add(edC6c);
    edgesGeometry.add(edC4c);
    edgesGeometry.add(edD12);
    edgesGeometry.add(edD23);
    edgesGeometry.add(edD34);
    edgesGeometry.add(edD45);
    edgesGeometry.add(edD56);
    edgesGeometry.add(edD61);
    edgesGeometry.add(edD2c);
    edgesGeometry.add(edD6c);
    edgesGeometry.add(edD4c);
    edgesGeometry.add(edAB1);
    edgesGeometry.add(edAB2);
    edgesGeometry.add(edAB3);
    edgesGeometry.add(edAB4);
    edgesGeometry.add(edAB5);
    edgesGeometry.add(edAB6);
    edgesGeometry.add(edBCc);
    edgesGeometry.add(edBC2);
    edgesGeometry.add(edBC3);
    edgesGeometry.add(edBC4);
    edgesGeometry.add(edBC5);
    edgesGeometry.add(edBC6);
    edgesGeometry.add(edCD1);
    edgesGeometry.add(edCD2);
    edgesGeometry.add(edCD3);
    edgesGeometry.add(edCD4);
    edgesGeometry.add(edCD5);
    edgesGeometry.add(edCD6);
    
    // ------------------------- boundary surfaces
    
    ArrayList<GeometrySurface> surfaceGeometry = new ArrayList<GeometrySurface>();
    
    GeometrySurface gSA1 = new GeometrySurface("gSA1", Mesh.BPV_TTT, edA12, edA61, edA6c, edA2c, -1, -1, +1, -1);
    GeometrySurface gSA2 = new GeometrySurface("gSA2", Mesh.BPV_TTT, edA34, edA23, edA2c, edA4c, -1, -1, +1, -1);
    GeometrySurface gSA3 = new GeometrySurface("gSA3", Mesh.BPV_TTT, edA45, edA4c, edA6c, edA56, -1, +1, -1, -1);

    GeometrySurface gSD1 = new GeometrySurface("gSD1", Mesh.BPV_FFF, edD12, edD2c, edD6c, edD61, +1, +1, -1, +1);
    GeometrySurface gSD2 = new GeometrySurface("gSD2", Mesh.BPV_FFF, edD34, edD4c, edD2c, edD23, +1, +1, -1, +1);
    GeometrySurface gSD3 = new GeometrySurface("gSD3", Mesh.BPV_FFF, edD45, edD56, edD6c, edD4c, +1, +1, +1, -1);
    
    GeometrySurface gSAB1 = new GeometrySurface("gSAB1", Mesh.BPV_FFF, edA12, edAB2, edB12, edAB1, +1, +1, -1, -1);
    GeometrySurface gSAB2 = new GeometrySurface("gSAB2", Mesh.BPV_FFF, edA23, edAB3, edB23, edAB2, +1, +1, -1, -1);
    GeometrySurface gSAB3 = new GeometrySurface("gSAB3", Mesh.BPV_FFF, edA34, edAB4, edB34, edAB3, +1, +1, -1, -1);
    GeometrySurface gSAB4 = new GeometrySurface("gSAB4", Mesh.BPV_FFF, edA45, edAB5, edB45, edAB4, +1, +1, -1, -1);
    GeometrySurface gSAB5 = new GeometrySurface("gSAB5", Mesh.BPV_FFF, edA56, edAB6, edB56, edAB5, +1, +1, -1, -1);
    GeometrySurface gSAB6 = new GeometrySurface("gSAB6", Mesh.BPV_FFF, edA61, edAB1, edB61, edAB6, +1, +1, -1, -1);
    GeometrySurface gSBC2 = new GeometrySurface("gSBC2", Mesh.BPV_FFF, edB23, edBC3, edC23, edBC2, +1, +1, -1, -1);
    GeometrySurface gSBC3 = new GeometrySurface("gSBC3", Mesh.BPV_FFF, edB34, edBC4, edC34, edBC3, +1, +1, -1, -1);
    GeometrySurface gSBC4 = new GeometrySurface("gSBC4", Mesh.BPV_FFF, edB45, edBC5, edC45, edBC4, +1, +1, -1, -1);
    GeometrySurface gSBC5 = new GeometrySurface("gSBC5", Mesh.BPV_FFF, edB56, edBC6, edC56, edBC5, +1, +1, -1, -1);
    GeometrySurface gSCD1 = new GeometrySurface("gSCD1", Mesh.BPV_FFF, edC12, edCD2, edD12, edCD1, +1, +1, -1, -1);
    GeometrySurface gSCD2 = new GeometrySurface("gSCD2", Mesh.BPV_FFF, edC23, edCD3, edD23, edCD2, +1, +1, -1, -1);
    GeometrySurface gSCD3 = new GeometrySurface("gSCD3", Mesh.BPV_FFF, edC34, edCD4, edD34, edCD3, +1, +1, -1, -1);
    GeometrySurface gSCD4 = new GeometrySurface("gSCD4", Mesh.BPV_FFF, edC45, edCD5, edD45, edCD4, +1, +1, -1, -1);
    GeometrySurface gSCD5 = new GeometrySurface("gSCD5", Mesh.BPV_FFF, edC56, edCD6, edD56, edCD5, +1, +1, -1, -1);
    GeometrySurface gSCD6 = new GeometrySurface("gSCD6", Mesh.BPV_FFF, edC61, edCD1, edD61, edCD6, +1, +1, -1, -1);

    GeometrySurface gSB1 = new GeometrySurface("gSB1", Mesh.BPV_FFF, edB12, edB2c, edB6c, edB61, +1, +1, -1, +1);
    GeometrySurface gSC1 = new GeometrySurface("gSC1", Mesh.BPV_FFF, edC12, edC61, edC6c, edC2c, -1, -1, +1, -1);
    GeometrySurface gSBC2c = new GeometrySurface("gSBC2c", Mesh.BPV_FFF, edB2c, edBC2, edC2c, edBCc, -1, +1, +1, -1);
    GeometrySurface gSBC6c = new GeometrySurface("gSBC6c", Mesh.BPV_FFF, edB6c, edBCc, edC6c, edBC6, +1, +1, -1, -1);
    
    
    // ------------------------- internal surfaces that delimit a volume
    String internal = new String();
    
    GeometrySurface gSB2int = new GeometrySurface("gSB2internal", edB23, edB34, edB4c, edB2c, +1, +1, +1, -1, internal);
    GeometrySurface gSB3int = new GeometrySurface("gSB3internal", edB45, edB56, edB6c, edB4c, +1, +1, +1, -1, internal);    
    GeometrySurface gSC2int = new GeometrySurface("gSC2internal", edC23, edC2c, edC4c, edC34, -1, +1, -1, -1, internal);
    GeometrySurface gSC3int = new GeometrySurface("gSC3internal", edC45, edC4c, edC6c, edC56, -1, +1, -1, -1, internal);
    GeometrySurface gSBCcint = new GeometrySurface("gSCBCcinternal", edB4c, edBCc, edC4c, edBC4, -1, -1, +1, +1, internal);

    surfaceGeometry.add(gSA1);
    surfaceGeometry.add(gSA2);
    surfaceGeometry.add(gSA3);
    surfaceGeometry.add(gSD1);
    surfaceGeometry.add(gSD2);
    surfaceGeometry.add(gSD3);
    surfaceGeometry.add(gSB1);
    surfaceGeometry.add(gSC1);
    surfaceGeometry.add(gSBC2c);
    surfaceGeometry.add(gSBC6c);
    surfaceGeometry.add(gSAB1);
    surfaceGeometry.add(gSAB2);    
    surfaceGeometry.add(gSAB3);
    surfaceGeometry.add(gSAB4);
    surfaceGeometry.add(gSAB5);
    surfaceGeometry.add(gSAB6);
    surfaceGeometry.add(gSBC2);
    surfaceGeometry.add(gSBC3);
    surfaceGeometry.add(gSBC4);
    surfaceGeometry.add(gSBC5);
    surfaceGeometry.add(gSCD1);
    surfaceGeometry.add(gSCD2);    
    surfaceGeometry.add(gSCD3);
    surfaceGeometry.add(gSCD4);
    surfaceGeometry.add(gSCD5);
    surfaceGeometry.add(gSCD6);
    surfaceGeometry.add(gSB2int);
    surfaceGeometry.add(gSB3int);
    surfaceGeometry.add(gSC2int);
    surfaceGeometry.add(gSC3int);
    surfaceGeometry.add(gSBCcint);
    
    // ------------------------- volumes (to be discretized in cells) : in order -> a surface followed by its opposite surface
    
    ArrayList<GeometryVolume> volumeGeometry = new ArrayList<GeometryVolume>();
    
    GeometryVolume volumA = new GeometryVolume("volumA", gSBC3, gSBC2c, gSC2int, gSB2int, gSBC2, gSBCcint);
    GeometryVolume volumB = new GeometryVolume("volumB", gSBC4, gSBC6c, gSC3int, gSB3int, gSBC5, gSBCcint);
    volumeGeometry.add(volumA);
    volumeGeometry.add(volumB);
    
    // ------------------------- 

    BemMesh boundaryI = new BemMesh3D(model, discretizationFactor, cornersGeometry, edgesGeometry, surfaceGeometry, volumeGeometry);
    bemMesh.add(boundaryI);

  } // ------------------------- end of:  setUpGeometryAndDiscretizationParameters

  
  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometrySurface> surfaceGeometry = bemMesh.get(0).getSurfaceGeometry();

    if (tensionLoad) {
      double[] load1 = new double[] {f1, 0.0, 0.0 };
      BemLoadings.applyConstantLoad(load1, Geometry.getGeometrySurface("gSD1", surfaceGeometry), model);
      BemLoadings.applyConstantLoad(load1, Geometry.getGeometrySurface("gSD2", surfaceGeometry), model);
      BemLoadings.applyConstantLoad(load1, Geometry.getGeometrySurface("gSD3", surfaceGeometry), model);
    } else {
      System.out.println("\n\n @----> Load type error, on BemCsda3DCornerCrack1 ! \n\n");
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
    double radius1 = notchA - tol;
    double radius2 = notchA + tol;

        
    for (int i = 0; i < model.getElementsList().size(); i++) {

      BemElement elem = (BemElement) model.getElementsList().get(i);

      if (elem.isInternal() && elem instanceof Bem3dCellWithEmbeddedDiscont) {

        int count = 0;
        ArrayList<ElementNode> initDiscontElemFace = new ArrayList<ElementNode>();
        
        
        
        //******************** trecho temporário, a apagar *********************************
        double bottonZCoord = 1E+100;
        for (int j = 0; j < elem.getIncidence().size(); j++) {
          if (elem.getIncidence().get(j).getNode().getPoint().getY() < bottonZCoord) {
            bottonZCoord = elem.getIncidence().get(j).getNode().getPoint().getY();
          }
        }
        //*********************************************************************************
            
        
        
        for (int j = 0; j < elem.getIncidence().size(); j++) {
          
          IPoint3d pt = elem.getIncidence().get(j).getNode().getPoint();
//          if (pt.getX() > x1 && pt.getX() < x2 && pt.getY() > y1 && pt.getY() < y2 && pt.getZ() > z1 && pt.getZ() < z2) {
//            count++;
//            initDiscontElemFace.add(elem.getIncidence().get(j));
//          }

          
          // trecho temporário, que arbitra face de início de descontinuidade numa borda lateral de cada célula. Esse procedimento
          //  é útil para ativação da descontinuidade em várias céluas simultaneamente, sem o mecanismo de propagação. 
          //  Deve ser apagado, quando o tal mecanismo for implementado!
          // *****************************************************************************
          if (((pt.distance(centerB) > radius1) && (pt.distance(centerB) < radius2)) 
              || ((pt.distance(centerC) > radius1) && (pt.distance(centerC) < radius2))) {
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
  
  
  
}  // ======================================================================  end of class BemCsda3DCornerCrack1
