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

public class BemCsda3DCornerCrack2 extends BemModelInstance {

  private static double dE = 100.0;
  private static double dNu = 0.2;
  private static double ft = 1.0;         
  private static double gf = 0.02;
  private static double chLength = 400.0;
  private static double[] matVonParams0 = new double[] { 2.0, +0.05 * dE};
  // ----------------------------------------------
  private static Double lengthx = 10.0;     // -- crack plane XY
  private static Double lengthy = 10.0;     // -- crack plane XY
  private static Double lengthz = 20.0;     // -- total hight
  private static double notchW = 0.50;      // -- between notches faces
  private static double notchA = 2.5;       // -- notch dimension
  // ----------------------------------------------
  private static int nunDivRadial = 4;      // -- num divisions of notch A (numDivRadial x 2)
  private static int nunDivNotchToCorner = 15;
  private static int nunDivHigth = 3;       // -- num divisions from botton (top) to notch strip
  // ----------------------------------------------
  private static Double[] dispCtrlParameters = new Double[] { 31., 3., +0.4 };  // +0.5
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
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
      MaterialSelector.setLinearVonMises(model, 0, dE, dNu, matVonParams0);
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
    GeometryCorner c2A = new GeometryCorner("c2A", Mesh.BPV_TTT, new IPoint3d(notchA / 2.0, 0.0, 0.5 * -lengthz));
    GeometryCorner c3A = new GeometryCorner("c3A", Mesh.BPV_TTT, new IPoint3d(notchA, 0.0, 0.5 * -lengthz));
    GeometryCorner c4A = new GeometryCorner("c4A", Mesh.BPV_TTT, new IPoint3d(lengthx, 0.0, 0.5 * -lengthz));
    GeometryCorner c5A = new GeometryCorner("c5A", Mesh.BPV_TTT, new IPoint3d(lengthx, lengthy, 0.5 * -lengthz));
    GeometryCorner c6A = new GeometryCorner("c6A", Mesh.BPV_TTT, new IPoint3d(0.0, lengthy, 0.5 * -lengthz));
    GeometryCorner c7A = new GeometryCorner("c7A", Mesh.BPV_TTT, new IPoint3d(0.0, notchA, 0.5 * -lengthz));
    GeometryCorner c8A = new GeometryCorner("c8A", Mesh.BPV_TTT, new IPoint3d(0.0, notchA / 2.0, 0.5 * -lengthz));
    GeometryCorner cc1A = new GeometryCorner("cc1A", Mesh.BPV_TTT, new IPoint3d(0.5 * 0.75 * notchA, 0.375 * notchA, 0.5 * -lengthz));
    GeometryCorner cc2A = new GeometryCorner("cc2A", Mesh.BPV_TTT, new IPoint3d(notchA * Math.cos(Math.PI / 4.0), notchA * Math.sin(Math.PI / 4.0) , 0.5 * -lengthz));
    GeometryCorner c1B = new GeometryCorner("c1B", Mesh.BPV_FFF, new IPoint3d(0.0, 0.0, -notchW / 2.0));
    GeometryCorner c2B = new GeometryCorner("c2B", Mesh.BPV_FFF, new IPoint3d(notchA / 2.0, 0.0, -notchW / 2.0));
    GeometryCorner c3B = new GeometryCorner("c3B", Mesh.BPV_FFF, new IPoint3d(notchA, 0.0, -notchW / 2.0));
    GeometryCorner c4B = new GeometryCorner("c4B", Mesh.BPV_FFF, new IPoint3d(lengthx, 0.0, -notchW / 2.0));
    GeometryCorner c5B = new GeometryCorner("c5B", Mesh.BPV_FFF, new IPoint3d(lengthx, lengthy, -notchW / 2.0));
    GeometryCorner c6B = new GeometryCorner("c6B", Mesh.BPV_FFF, new IPoint3d(0.0, lengthy, -notchW / 2.0));
    GeometryCorner c7B = new GeometryCorner("c7B", Mesh.BPV_FFF, new IPoint3d(0.0, notchA, -notchW / 2.0));
    GeometryCorner c8B = new GeometryCorner("c8B", Mesh.BPV_FFF, new IPoint3d(0.0, notchA / 2.0, -notchW / 2.0));
    GeometryCorner cc1B = new GeometryCorner("cc1B", Mesh.BPV_FFF, new IPoint3d(0.5 * 0.75 * notchA, 0.375 * notchA, -notchW / 2.0));
    GeometryCorner cc2B = new GeometryCorner("cc2B", Mesh.BPV_FFF, new IPoint3d(notchA * Math.cos(Math.PI / 4.0), notchA * Math.sin(Math.PI / 4.0), -notchW / 2.0));
    GeometryCorner c1C = new GeometryCorner("c1C", Mesh.BPV_FFF, new IPoint3d(0.0, 0.0, +notchW / 2.0));
    GeometryCorner c2C = new GeometryCorner("c2C", Mesh.BPV_FFF, new IPoint3d(notchA / 2.0, 0.0, +notchW / 2.0));
    GeometryCorner c3C = new GeometryCorner("c3C", Mesh.BPV_FFF, new IPoint3d(notchA, 0.0, +notchW / 2.0));
    GeometryCorner c4C = new GeometryCorner("c4C", Mesh.BPV_FFF, new IPoint3d(lengthx, 0.0, +notchW / 2.0));
    GeometryCorner c5C = new GeometryCorner("c5C", Mesh.BPV_FFF, new IPoint3d(lengthx, lengthy, +notchW / 2.0));
    GeometryCorner c6C = new GeometryCorner("c6C", Mesh.BPV_FFF, new IPoint3d(0.0, lengthy, +notchW / 2.0));
    GeometryCorner c7C = new GeometryCorner("c7C", Mesh.BPV_FFF, new IPoint3d(0.0, notchA, +notchW / 2.0));
    GeometryCorner c8C = new GeometryCorner("c8C", Mesh.BPV_FFF, new IPoint3d(0.0, notchA / 2.0, +notchW / 2.0));
    GeometryCorner cc1C = new GeometryCorner("cc1C", Mesh.BPV_FFF, new IPoint3d(0.5 * 0.75 * notchA , 0.375 * notchA, +notchW / 2.0));
    GeometryCorner cc2C = new GeometryCorner("cc2C", Mesh.BPV_FFF, new IPoint3d(notchA * Math.cos(Math.PI / 4.0), notchA * Math.sin(Math.PI / 4.0), +notchW / 2.0));
    GeometryCorner c1D = new GeometryCorner("c1D", Mesh.BPV_FFF, new IPoint3d(0.0, 0.0, 0.5 * +lengthz));
    GeometryCorner c2D = new GeometryCorner("c2D", Mesh.BPV_FFF, new IPoint3d(notchA / 2.0, 0.0, 0.5 * +lengthz));
    GeometryCorner c3D = new GeometryCorner("c3D", Mesh.BPV_FFF, new IPoint3d(notchA, 0.0, 0.5 * +lengthz));
    GeometryCorner c4D = new GeometryCorner("c4D", Mesh.BPV_FFF, new IPoint3d(lengthx, 0.0, 0.5 * +lengthz));
    GeometryCorner c5D = new GeometryCorner("c5D", Mesh.BPV_FFF, new IPoint3d(lengthx, lengthy, 0.5 * +lengthz));
    GeometryCorner c6D = new GeometryCorner("c6D", Mesh.BPV_FFF, new IPoint3d(0.0, lengthy, 0.5 * +lengthz));
    GeometryCorner c7D = new GeometryCorner("c7D", Mesh.BPV_FFF, new IPoint3d(0.0, notchA, 0.5 * +lengthz));
    GeometryCorner c8D = new GeometryCorner("c8D", Mesh.BPV_FFF, new IPoint3d(0.0, notchA / 2.0, 0.5 * +lengthz));
    GeometryCorner cc1D = new GeometryCorner("cc1D", Mesh.BPV_FFF, new IPoint3d(0.5 * 0.75 * notchA, 0.375 * notchA, 0.5 * +lengthz));
    GeometryCorner cc2D = new GeometryCorner("cc2D", Mesh.BPV_FFF, new IPoint3d(notchA * Math.cos(Math.PI / 4.0), notchA * Math.sin(Math.PI / 4.0), 0.5 * +lengthz));
    
    cornersGeometry.add(c1A);
    cornersGeometry.add(c2A);
    cornersGeometry.add(c3A);
    cornersGeometry.add(c4A);
    cornersGeometry.add(c5A);
    cornersGeometry.add(c6A);
    cornersGeometry.add(c7A);
    cornersGeometry.add(c8A);
    cornersGeometry.add(cc1A);
    cornersGeometry.add(cc2A);
    cornersGeometry.add(c1B);
    cornersGeometry.add(c2B);
    cornersGeometry.add(c3B);
    cornersGeometry.add(c4B);
    cornersGeometry.add(c5B);
    cornersGeometry.add(c6B);
    cornersGeometry.add(c7B);
    cornersGeometry.add(c8B);
    cornersGeometry.add(cc1B);
    cornersGeometry.add(cc2B);
    cornersGeometry.add(c1C);
    cornersGeometry.add(c2C);
    cornersGeometry.add(c3C);
    cornersGeometry.add(c4C);
    cornersGeometry.add(c5C);
    cornersGeometry.add(c6C);
    cornersGeometry.add(c7C);
    cornersGeometry.add(c8C);
    cornersGeometry.add(cc1C);
    cornersGeometry.add(cc2C);
    cornersGeometry.add(c1D);
    cornersGeometry.add(c2D);
    cornersGeometry.add(c3D);
    cornersGeometry.add(c4D);
    cornersGeometry.add(c5D);
    cornersGeometry.add(c6D);
    cornersGeometry.add(c7D);
    cornersGeometry.add(c8D);
    cornersGeometry.add(cc1D);
    cornersGeometry.add(cc2D);
    
    // ------------------------- edges lines
   
    ArrayList<GeometryEdge> edgesGeometry = new ArrayList<GeometryEdge>();

    GeometryEdge edA12 = new GeometryLine("edA12", Mesh.BPV_TTT, c1A, c2A, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edA23 = new GeometryLine("edA23", Mesh.BPV_TTT, c2A, c3A, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edA34 = new GeometryLine("edA34", Mesh.BPV_TTT, c3A, c4A, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edA45 = new GeometryLine("edA45", Mesh.BPV_TTT, c4A, c5A, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edA56 = new GeometryLine("edA56", Mesh.BPV_TTT, c5A, c6A, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edA67 = new GeometryLine("edA67", Mesh.BPV_TTT, c6A, c7A, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edA78 = new GeometryLine("edA78", Mesh.BPV_TTT, c7A, c8A, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edA81 = new GeometryLine("edA81", Mesh.BPV_TTT, c8A, c1A, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edA2c1 = new GeometryLine("edA2c1", Mesh.BPV_TTT, c2A, cc1A, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edA8c1 = new GeometryLine("edA8c1", Mesh.BPV_TTT, c8A, cc1A, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edAc1c2 = new GeometryLine("edAc1c2", Mesh.BPV_TTT, cc1A, cc2A, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edA5c2 = new GeometryLine("edA5c2", Mesh.BPV_TTT, c5A, cc2A, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edA3c2 = new GeometryCircle("edA3c2", Mesh.BPV_TTT, c3A, cc2A, notchA, centerA, 0.0, Math.PI / 4.0, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edA7c2 = new GeometryCircle("edA7c2", Mesh.BPV_TTT, c7A, cc2A, notchA, centerA, Math.PI / 2.0, Math.PI / 4.0, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edB12 = new GeometryLine("edB12", Mesh.BPV_FFF, c1B, c2B, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edB23 = new GeometryLine("edB23", Mesh.BPV_FFF, c2B, c3B, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edB34 = new GeometryLine("edB34", Mesh.BPV_FFF, c3B, c4B, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edB45 = new GeometryLine("edB45", Mesh.BPV_FFF, c4B, c5B, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edB56 = new GeometryLine("edB56", Mesh.BPV_FFF, c5B, c6B, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edB67 = new GeometryLine("edB67", Mesh.BPV_FFF, c6B, c7B, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edB78 = new GeometryLine("edB78", Mesh.BPV_FFF, c7B, c8B, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edB81 = new GeometryLine("edB81", Mesh.BPV_FFF, c8B, c1B, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edB2c1 = new GeometryLine("edB2c1", Mesh.BPV_FFF, c2B, cc1B, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edB8c1 = new GeometryLine("edB8c1", Mesh.BPV_FFF, c8B, cc1B, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edBc1c2 = new GeometryLine("edBc1c2", Mesh.BPV_FFF, cc1B, cc2B, nunDivRadial, Shapes.LINEAR);
//    GeometryEdge edB5c2 = new GeometryLine("edB5c2", Mesh.BPV_FFF, c5B, cc2B, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edB5c2 = new GeometryLine("edB5c2", c5B, cc2B, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edB3c2 = new GeometryCircle("edB3c2", Mesh.BPV_FFF, c3B, cc2B, notchA, centerB, 0.0, Math.PI / 4.0, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edB7c2 = new GeometryCircle("edB7c2", Mesh.BPV_FFF, c7B, cc2B, notchA, centerB, Math.PI / 2.0, Math.PI / 4.0, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edC12 = new GeometryLine("edC12", Mesh.BPV_FFF, c1C, c2C, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edC23 = new GeometryLine("edC23", Mesh.BPV_FFF, c2C, c3C, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edC34 = new GeometryLine("edC34", Mesh.BPV_FFF, c3C, c4C, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edC45 = new GeometryLine("edC45", Mesh.BPV_FFF, c4C, c5C, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edC56 = new GeometryLine("edC56", Mesh.BPV_FFF, c5C, c6C, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edC67 = new GeometryLine("edC67", Mesh.BPV_FFF, c6C, c7C, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edC78 = new GeometryLine("edC78", Mesh.BPV_FFF, c7C, c8C, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edC81 = new GeometryLine("edC81", Mesh.BPV_FFF, c8C, c1C, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edC2c1 = new GeometryLine("edC2c1", Mesh.BPV_FFF, c2C, cc1C, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edC8c1 = new GeometryLine("edC8c1", Mesh.BPV_FFF, c8C, cc1C, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edCc1c2 = new GeometryLine("edCc1c2", Mesh.BPV_FFF, cc1C, cc2C, nunDivRadial, Shapes.LINEAR);
//    GeometryEdge edC5c2 = new GeometryLine("edC5c2", Mesh.BPV_FFF, c5C, cc2C, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edC5c2 = new GeometryLine("edC5c2", c5C, cc2C, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edC3c2 = new GeometryCircle("edC3c2", Mesh.BPV_FFF, c3C, cc2C, notchA, centerC, 0.0, Math.PI / 4.0, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edC7c2 = new GeometryCircle("edC7c2", Mesh.BPV_FFF, c7C, cc2C, notchA, centerC, Math.PI / 2.0, Math.PI / 4.0, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edD12 = new GeometryLine("edD12", Mesh.BPV_FFF, c1D, c2D, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edD23 = new GeometryLine("edD23", Mesh.BPV_FFF, c2D, c3D, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edD34 = new GeometryLine("edD34", Mesh.BPV_FFF, c3D, c4D, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edD45 = new GeometryLine("edD45", Mesh.BPV_FFF, c4D, c5D, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edD56 = new GeometryLine("edD56", Mesh.BPV_FFF, c5D, c6D, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edD67 = new GeometryLine("edD67", Mesh.BPV_FFF, c6D, c7D, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edD78 = new GeometryLine("edD78", Mesh.BPV_FFF, c7D, c8D, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edD81 = new GeometryLine("edD81", Mesh.BPV_FFF, c8D, c1D, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edD2c1 = new GeometryLine("edD2c1", Mesh.BPV_FFF, c2D, cc1D, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edD8c1 = new GeometryLine("edD8c1", Mesh.BPV_FFF, c8D, cc1D, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edDc1c2 = new GeometryLine("edDc1c2", Mesh.BPV_FFF, cc1D, cc2D, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edD5c2 = new GeometryLine("edD5c2", Mesh.BPV_FFF, c5D, cc2D, nunDivNotchToCorner, Shapes.LINEAR);
    GeometryEdge edD3c2 = new GeometryCircle("edD3c2", Mesh.BPV_FFF, c3D, cc2D, notchA, centerD, 0.0, Math.PI / 4.0, nunDivRadial, Shapes.LINEAR);
    GeometryEdge edD7c2 = new GeometryCircle("edD7c2", Mesh.BPV_FFF, c7D, cc2D, notchA, centerD, Math.PI / 2.0, Math.PI / 4.0, nunDivRadial, Shapes.LINEAR);

    GeometryEdge edAB1 = new GeometryLine("edAB1", Mesh.BPV_FFF, c1A, c1B, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edAB2 = new GeometryLine("edAB2", Mesh.BPV_FFF, c2A, c2B, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edAB3 = new GeometryLine("edAB3", Mesh.BPV_FFF, c3A, c3B, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edAB4 = new GeometryLine("edAB4", Mesh.BPV_FFF, c4A, c4B, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edAB5 = new GeometryLine("edAB5", Mesh.BPV_FFF, c5A, c5B, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edAB6 = new GeometryLine("edAB6", Mesh.BPV_FFF, c6A, c6B, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edAB7 = new GeometryLine("edAB7", Mesh.BPV_FFF, c7A, c7B, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edAB8 = new GeometryLine("edAB8", Mesh.BPV_FFF, c8A, c8B, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edBC3 = new GeometryLine("edBC3", Mesh.BPV_FFF, c3B, c3C, 1, Shapes.LINEAR);
    GeometryEdge edBC4 = new GeometryLine("edBC4", Mesh.BPV_FFF, c4B, c4C, 1, Shapes.LINEAR);
    GeometryEdge edBC5 = new GeometryLine("edBC5", Mesh.BPV_FFF, c5B, c5C, 1, Shapes.LINEAR);
    GeometryEdge edBC6 = new GeometryLine("edBC6", Mesh.BPV_FFF, c6B, c6C, 1, Shapes.LINEAR);
    GeometryEdge edBC7 = new GeometryLine("edBC7", Mesh.BPV_FFF, c7B, c7C, 1, Shapes.LINEAR);
    GeometryEdge edBCc2 = new GeometryLine("edBCc2", Mesh.BPV_FFF, cc2B, cc2C, 1, Shapes.LINEAR);
    GeometryEdge edCD1 = new GeometryLine("edCD1", Mesh.BPV_FFF, c1C, c1D, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edCD2 = new GeometryLine("edCD2", Mesh.BPV_FFF, c2C, c2D, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edCD3 = new GeometryLine("edCD3", Mesh.BPV_FFF, c3C, c3D, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edCD4 = new GeometryLine("edCD4", Mesh.BPV_FFF, c4C, c4D, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edCD5 = new GeometryLine("edCD5", Mesh.BPV_FFF, c5C, c5D, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edCD6 = new GeometryLine("edCD6", Mesh.BPV_FFF, c6C, c6D, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edCD7 = new GeometryLine("edCD7", Mesh.BPV_FFF, c7C, c7D, nunDivHigth, Shapes.LINEAR);
    GeometryEdge edCD8 = new GeometryLine("edCD8", Mesh.BPV_FFF, c8C, c8D, nunDivHigth, Shapes.LINEAR);
  
    edgesGeometry.add(edA12);
    edgesGeometry.add(edA23);
    edgesGeometry.add(edA34);
    edgesGeometry.add(edA45);
    edgesGeometry.add(edA56);
    edgesGeometry.add(edA67);
    edgesGeometry.add(edA78);
    edgesGeometry.add(edA81);
    edgesGeometry.add(edA2c1);
    edgesGeometry.add(edA8c1);
    edgesGeometry.add(edAc1c2);
    edgesGeometry.add(edA5c2);
    edgesGeometry.add(edA3c2);
    edgesGeometry.add(edA7c2);
    edgesGeometry.add(edB12);
    edgesGeometry.add(edB23);
    edgesGeometry.add(edB34);
    edgesGeometry.add(edB45);
    edgesGeometry.add(edB56);
    edgesGeometry.add(edB67);
    edgesGeometry.add(edB78);
    edgesGeometry.add(edB81);
    edgesGeometry.add(edB2c1);
    edgesGeometry.add(edB8c1);
    edgesGeometry.add(edBc1c2);
    edgesGeometry.add(edB3c2);
    edgesGeometry.add(edB7c2);
    edgesGeometry.add(edC12);
    edgesGeometry.add(edC23);
    edgesGeometry.add(edC34);
    edgesGeometry.add(edC45);
    edgesGeometry.add(edC56);
    edgesGeometry.add(edC67);
    edgesGeometry.add(edC78);
    edgesGeometry.add(edC81);
    edgesGeometry.add(edC2c1);
    edgesGeometry.add(edC8c1);
    edgesGeometry.add(edCc1c2);
    edgesGeometry.add(edC3c2);
    edgesGeometry.add(edC7c2);
    edgesGeometry.add(edD12);
    edgesGeometry.add(edD23);
    edgesGeometry.add(edD34);
    edgesGeometry.add(edD45);
    edgesGeometry.add(edD56);
    edgesGeometry.add(edD67);
    edgesGeometry.add(edD78);
    edgesGeometry.add(edD81);
    edgesGeometry.add(edD2c1);
    edgesGeometry.add(edD8c1);
    edgesGeometry.add(edDc1c2);
    edgesGeometry.add(edD5c2);
    edgesGeometry.add(edD3c2);
    edgesGeometry.add(edD7c2);

    edgesGeometry.add(edAB1);
    edgesGeometry.add(edAB2);
    edgesGeometry.add(edAB3);
    edgesGeometry.add(edAB4);
    edgesGeometry.add(edAB5);
    edgesGeometry.add(edAB6);
    edgesGeometry.add(edAB7);
    edgesGeometry.add(edAB8);
    edgesGeometry.add(edBC3);
    edgesGeometry.add(edBC4);
    edgesGeometry.add(edBC5);
    edgesGeometry.add(edBC6);
    edgesGeometry.add(edBC7);
    edgesGeometry.add(edBCc2);
    edgesGeometry.add(edCD1);
    edgesGeometry.add(edCD2);
    edgesGeometry.add(edCD3);
    edgesGeometry.add(edCD4);
    edgesGeometry.add(edCD5);
    edgesGeometry.add(edCD6);
    edgesGeometry.add(edCD7);
    edgesGeometry.add(edCD8);
    
    edgesGeometry.add(edB5c2);
    edgesGeometry.add(edC5c2);
    
    // ------------------------- boundary surfaces
    
    ArrayList<GeometrySurface> surfaceGeometry = new ArrayList<GeometrySurface>();
    
    GeometrySurface gsA1 = new GeometrySurface("gsA1", Mesh.BPV_TTT, edA12, edA81, edA8c1, edA2c1, -1, -1, +1, -1);
    GeometrySurface gsA2 = new GeometrySurface("gsA2", Mesh.BPV_TTT, edA2c1, edAc1c2, edA3c2, edA23, +1, +1, -1, -1);
    GeometrySurface gsA3 = new GeometrySurface("gsA3", Mesh.BPV_TTT, edA3c2, edA5c2, edA45, edA34, +1, -1, -1, -1);
    GeometrySurface gsA4 = new GeometrySurface("gsA4", Mesh.BPV_TTT, edA56, edA5c2, edA7c2, edA67, -1, +1, -1, -1);
    GeometrySurface gsA5 = new GeometrySurface("gsA5", Mesh.BPV_TTT, edA8c1, edA78, edA7c2, edAc1c2, -1, -1, +1, -1);
    GeometrySurface gsB1 = new GeometrySurface("gsB1", Mesh.BPV_FFF, edB12, edB2c1, edB8c1, edB81, +1, +1, -1, +1);
    GeometrySurface gsB2 = new GeometrySurface("gsB2", Mesh.BPV_FFF, edB3c2, edBc1c2, edB2c1, edB23, +1, -1, -1, +1);
    GeometrySurface gsB5 = new GeometrySurface("gsB5", Mesh.BPV_FFF, edB8c1, edBc1c2, edB7c2, edB78, +1, +1, -1, +1);
    GeometrySurface gsC1 = new GeometrySurface("gsC1", Mesh.BPV_FFF, edC12, edC81, edC8c1, edC2c1, -1, -1, +1, -1);
    GeometrySurface gsC2 = new GeometrySurface("gsC2", Mesh.BPV_FFF, edC2c1, edCc1c2, edC3c2, edC23, +1, +1, -1, -1);
    GeometrySurface gsC5 = new GeometrySurface("gsC5", Mesh.BPV_FFF, edC7c2, edCc1c2, edC8c1, edC78, +1, -1, -1, -1);
    GeometrySurface gsD1 = new GeometrySurface("gsD1", Mesh.BPV_FFF, edD12, edD2c1, edD8c1, edD81, +1, +1, -1, +1);
    GeometrySurface gsD2 = new GeometrySurface("gsD2", Mesh.BPV_FFF, edD3c2, edDc1c2, edD2c1, edD23, +1, -1, -1, +1);
    GeometrySurface gsD3 = new GeometrySurface("gsD3", Mesh.BPV_FFF, edD45, edD5c2, edD3c2, edD34, +1, +1, -1, +1);
    GeometrySurface gsD4 = new GeometrySurface("gsD4", Mesh.BPV_FFF, edD7c2, edD5c2, edD56, edD67, +1, -1, +1, +1);
    GeometrySurface gsD5 = new GeometrySurface("gsD5", Mesh.BPV_FFF, edD8c1, edDc1c2, edD7c2, edD78, +1, +1, -1, +1);
    
    GeometrySurface gsAB1 = new GeometrySurface("gsAB1", Mesh.BPV_FFF, edA12, edAB2, edB12, edAB1, +1, +1, -1, -1);
    GeometrySurface gsAB2 = new GeometrySurface("gsAB2", Mesh.BPV_FFF, edA23, edAB3, edB23, edAB2, +1, +1, -1, -1);
    GeometrySurface gsAB3 = new GeometrySurface("gsAB3", Mesh.BPV_FFF, edA34, edAB4, edB34, edAB3, +1, +1, -1, -1);
    GeometrySurface gsAB4 = new GeometrySurface("gsAB4", Mesh.BPV_FFF, edA45, edAB5, edB45, edAB4, +1, +1, -1, -1);
    GeometrySurface gsAB5 = new GeometrySurface("gsAB5", Mesh.BPV_FFF, edA56, edAB6, edB56, edAB5, +1, +1, -1, -1);
    GeometrySurface gsAB6 = new GeometrySurface("gsAB6", Mesh.BPV_FFF, edA67, edAB7, edB67, edAB6, +1, +1, -1, -1);
    GeometrySurface gsAB7 = new GeometrySurface("gsAB7", Mesh.BPV_FFF, edA78, edAB8, edB78, edAB7, +1, +1, -1, -1);
    GeometrySurface gsAB8 = new GeometrySurface("gsAB8", Mesh.BPV_FFF, edA81, edAB1, edB81, edAB8, +1, +1, -1, -1);
    GeometrySurface gsBC3 = new GeometrySurface("gsBC3", Mesh.BPV_FFF, edB34, edBC4, edC34, edBC3, +1, +1, -1, -1);
    GeometrySurface gsBC4 = new GeometrySurface("gsBC4", Mesh.BPV_FFF, edB45, edBC5, edC45, edBC4, +1, +1, -1, -1);
    GeometrySurface gsBC5 = new GeometrySurface("gsBC5", Mesh.BPV_FFF, edB56, edBC6, edC56, edBC5, +1, +1, -1, -1);
    GeometrySurface gsBC6 = new GeometrySurface("gsBC6", Mesh.BPV_FFF, edB67, edBC7, edC67, edBC6, +1, +1, -1, -1);
    GeometrySurface gsBC9 = new GeometrySurface("gsBC9", Mesh.BPV_FFF, edB3c2, edBC3, edC3c2, edBCc2, -1, +1, +1, -1);
    GeometrySurface gsBC10 = new GeometrySurface("gsBC10", Mesh.BPV_FFF, edB7c2, edBCc2, edC7c2, edBC7, +1, +1, -1, -1);
    GeometrySurface gsCD1 = new GeometrySurface("gsCD1", Mesh.BPV_FFF, edC12, edCD2, edD12, edCD1, +1, +1, -1, -1);
    GeometrySurface gsCD2 = new GeometrySurface("gsCD2", Mesh.BPV_FFF, edC23, edCD3, edD23, edCD2, +1, +1, -1, -1);
    GeometrySurface gsCD3 = new GeometrySurface("gsCD3", Mesh.BPV_FFF, edC34, edCD4, edD34, edCD3, +1, +1, -1, -1);
    GeometrySurface gsCD4 = new GeometrySurface("gsCD4", Mesh.BPV_FFF, edC45, edCD5, edD45, edCD4, +1, +1, -1, -1);
    GeometrySurface gsCD5 = new GeometrySurface("gsCD5", Mesh.BPV_FFF, edC56, edCD6, edD56, edCD5, +1, +1, -1, -1);
    GeometrySurface gsCD6 = new GeometrySurface("gsCD6", Mesh.BPV_FFF, edC67, edCD7, edD67, edCD6, +1, +1, -1, -1);
    GeometrySurface gsCD7 = new GeometrySurface("gsCD7", Mesh.BPV_FFF, edC78, edCD8, edD78, edCD7, +1, +1, -1, -1);
    GeometrySurface gsCD8 = new GeometrySurface("gsCD8", Mesh.BPV_FFF, edC81, edCD1, edD81, edCD8, +1, +1, -1, -1);

    // ------------------------- internal surfaces that delimit a volume
    String internal = new String();

    GeometrySurface gsB3i = new GeometrySurface("gsB3i", edB3c2, edB34, edB45, edB5c2, -1, +1, +1, +1, internal);
    GeometrySurface gsB4i = new GeometrySurface("gsB4i", edB56, edB67, edB7c2, edB5c2, +1, +1, +1, -1, internal);
    GeometrySurface gsC3i = new GeometrySurface("gsC3i", edC45, edC34, edC3c2, edC5c2, -1, -1, +1, -1, internal);
    GeometrySurface gsC4i = new GeometrySurface("gsC4i", edC7c2, edC67, edC56, edC5c2, -1, -1, -1, +1, internal);
    GeometrySurface gsBCdiag = new GeometrySurface("gsBCdiag", edB5c2, edBC5, edC5c2, edBCc2, -1, +1, +1, -1, internal);

    surfaceGeometry.add(gsA1);
    surfaceGeometry.add(gsA2);
    surfaceGeometry.add(gsA3);
    surfaceGeometry.add(gsA4);
    surfaceGeometry.add(gsA5);
    surfaceGeometry.add(gsB1);
    surfaceGeometry.add(gsB2);
    surfaceGeometry.add(gsB5);
    surfaceGeometry.add(gsC1);
    surfaceGeometry.add(gsC2);
    surfaceGeometry.add(gsC5);
    surfaceGeometry.add(gsD1);
    surfaceGeometry.add(gsD2);
    surfaceGeometry.add(gsD3);
    surfaceGeometry.add(gsD4);
    surfaceGeometry.add(gsD5);
    surfaceGeometry.add(gsAB1);
    surfaceGeometry.add(gsAB2);    
    surfaceGeometry.add(gsAB3);
    surfaceGeometry.add(gsAB4);
    surfaceGeometry.add(gsAB5);
    surfaceGeometry.add(gsAB6);
    surfaceGeometry.add(gsAB7);
    surfaceGeometry.add(gsAB8);
    surfaceGeometry.add(gsBC3);
    surfaceGeometry.add(gsBC4);
    surfaceGeometry.add(gsBC5);
    surfaceGeometry.add(gsBC6);
    surfaceGeometry.add(gsBC9);
    surfaceGeometry.add(gsBC10);
    surfaceGeometry.add(gsCD1);
    surfaceGeometry.add(gsCD2);    
    surfaceGeometry.add(gsCD3);
    surfaceGeometry.add(gsCD4);
    surfaceGeometry.add(gsCD5);
    surfaceGeometry.add(gsCD6);
    surfaceGeometry.add(gsCD7);
    surfaceGeometry.add(gsCD8);
    surfaceGeometry.add(gsBCdiag);
    surfaceGeometry.add(gsB3i);
    surfaceGeometry.add(gsB4i);
    surfaceGeometry.add(gsC3i);
    surfaceGeometry.add(gsC4i);
    
    // ------------------------- volumes (to be discretized in cells) : in order -> a surface followed by its opposite surface
    
    ArrayList<GeometryVolume> volumeGeometry = new ArrayList<GeometryVolume>();
    
    GeometryVolume volumA = new GeometryVolume("volumA", gsBC9, gsBC4, gsC3i, gsB3i, gsBCdiag, gsBC3);
    GeometryVolume volumB = new GeometryVolume("volumB", gsBC10, gsBC5, gsBCdiag, gsBC6, gsC4i, gsB4i);
//    GeometryVolume volumB = new GeometryVolume("volumB", gsBC10, gsBC5, gsC4i, gsB4i, gsBCdiag, gsBC6);
//    GeometryVolume volumB = new GeometryVolume("volumB", gsBC5, gsBC10, gsB4i, gsC4i, gsBC6, gsBCdiag);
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
      double[] load1 = new double[] {0.0, 0.0, f1 };
      BemLoadings.applyConstantLoad(load1, Geometry.getGeometrySurface("gsD1", surfaceGeometry), model);
      BemLoadings.applyConstantLoad(load1, Geometry.getGeometrySurface("gsD2", surfaceGeometry), model);
      BemLoadings.applyConstantLoad(load1, Geometry.getGeometrySurface("gsD3", surfaceGeometry), model);
      BemLoadings.applyConstantLoad(load1, Geometry.getGeometrySurface("gsD4", surfaceGeometry), model);
      BemLoadings.applyConstantLoad(load1, Geometry.getGeometrySurface("gsD5", surfaceGeometry), model);
    } else {
      System.out.println("\n\n @----> Load type error, on BemCsda3DCornerCrack2 ! \n\n");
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
        elem.setActive(false);
        int count = 0;
        ArrayList<ElementNode> initDiscontElemFace = new ArrayList<ElementNode>();
        
        for (int j = 0; j < elem.getIncidence().size(); j++) {
          IPoint3d pt = elem.getIncidence().get(j).getNode().getPoint();

          if (((pt.distance(centerB) > radius1) && (pt.distance(centerB) < radius2)) 
              || ((pt.distance(centerC) > radius1) && (pt.distance(centerC) < radius2))) {
            count++;
            initDiscontElemFace.add(elem.getIncidence().get(j));
          }
          
          if (count > 3) {    // mín. 4 ptos para definir face de uma célula hexaedrica
            elem.setActive(true);
            for (int k = 0; k < elem.getIncidence().size(); k++) {
              ((BemNode) elem.getIncidence().get(k).getNode()).setActive(true);
            }

            ((Bem3dCellWithEmbeddedDiscont) elem).setGeomIncOfDiscontInitialFace(initDiscontElemFace);
            initDiscontElemFace.clear();
          }
        }  //-- loop for each element incidence
        
        
        if (!elem.isActive() && i != 0) {
          elem.setActive(true);
          count = 0;
          BemElement elemPrev = (BemElement) model.getElementsList().get(i - 1);
          ArrayList<ElementNode> oppositeInitDiscontElemFace = new ArrayList<ElementNode>();
          for (int j = 0; j < elemPrev.getIncidence().size(); j++) {
            ElementNode nodeRef = elemPrev.getIncidence().get(j);
            if (!((Bem3dCellWithEmbeddedDiscont) elemPrev).getGeomIncOfDiscontInitialFace().get(0).equals(nodeRef)) {
              if (!((Bem3dCellWithEmbeddedDiscont) elemPrev).getGeomIncOfDiscontInitialFace().get(1).equals(nodeRef)) {
                if (!((Bem3dCellWithEmbeddedDiscont) elemPrev).getGeomIncOfDiscontInitialFace().get(2).equals(nodeRef)) {
                  if (!((Bem3dCellWithEmbeddedDiscont) elemPrev).getGeomIncOfDiscontInitialFace().get(3).equals(nodeRef)) {
                    oppositeInitDiscontElemFace.add(nodeRef);
                  }
                }
              }
            }
//            for (int k = 0; k < elem.getIncidence().size(); k++) {
//              if (!elemPrev.getIncidence().get(k).equals(nodeRef)) {
//                oppositeInitDiscontElemFace.add(elemPrev.getIncidence().get(k));
//              }
//            }
          }
          for (int j = 0; j < oppositeInitDiscontElemFace.size(); j++) {
            ElementNode nodeRef = oppositeInitDiscontElemFace.get(j);
            for (int k = 0; k < elem.getIncidence().size(); k++) {
              if (elem.getIncidence().get(k).equals(nodeRef)) {
                initDiscontElemFace.add(elem.getIncidence().get(k));
              }
            }
          }
          ((Bem3dCellWithEmbeddedDiscont) elem).setGeomIncOfDiscontInitialFace(initDiscontElemFace);
          oppositeInitDiscontElemFace.clear();
          initDiscontElemFace.clear();
        }  // if : se o elemento ainda não foi ativado (definido pto inicial)
      }
    }   //-- loop for each element of the model 
  }
  
    
}  // ======================================================================  end of class BemCsda3DCornerCrack2