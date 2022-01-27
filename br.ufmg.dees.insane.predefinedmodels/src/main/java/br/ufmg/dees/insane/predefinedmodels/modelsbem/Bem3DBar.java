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
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryVolume;
//import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryVolume;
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

/** .
 */
public class Bem3DBar extends BemModelInstance {

  private static double dE = 100.0;    // 2500.0
  private static double dNu = 0.0;    // 0.3

  // ----------------------------------------------

  private static Double lengthx = 1.0;  // 100.0
  private static Double lengthy = 1.0;   // 20.0
  private static Double lengthz = 1.0;   // 10.0
  private static double strip = 0.2;  // -- central strip, relative to total lenght (0 < strip < 1)

  private static Double[] dispCtrlParameters = new Double[] { 13., 1., +0.1 };
  
  // ----------------------------------------------

  private static boolean tensionLoad = true;
  private static Double f1 = 1.0 / (lengthy * lengthz);  // 5000.0

  private static boolean shearLoad = false;
  private static Double f2 = -300.0 / (lengthy * lengthz);

  // ----------------------------------------------

  private static int nunFactorlessElementsX = 8;
  private static int nunFactorlessElementsY = 8;
  private static int nunFactorlessElementsZ = 8;
  private static int nunFactorlessElemAlongStrip = 1;

  // ----------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "x" + lengthx.intValue() + "y" + lengthy.intValue() + "z" + lengthz.intValue());
    setFactorLessCode("" + nunFactorlessElementsX + nunFactorlessElementsY + nunFactorlessElementsZ);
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
    return false;
  }

    
  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

    // ------------------------- corner points (vertices)

    ArrayList<GeometryCorner> cornersGeometry = new ArrayList<GeometryCorner>();

    GeometryCorner vrb1 = new GeometryCorner("vrb1", Mesh.BPV_TTT, new IPoint3d(0.0, 0.5 * -lengthy, 0.5 * +lengthz));
    GeometryCorner vlb1 = new GeometryCorner("vlb1", Mesh.BPV_TTT, new IPoint3d(0.0, 0.5 * -lengthy, 0.5 * -lengthz));
    GeometryCorner vrt1 = new GeometryCorner("vrt1", Mesh.BPV_TTT, new IPoint3d(0.0, 0.5 * +lengthy, 0.5 * +lengthz));
    GeometryCorner vlt1 = new GeometryCorner("vlt1", Mesh.BPV_TTT, new IPoint3d(0.0, 0.5 * +lengthy, 0.5 * -lengthz));

    GeometryCorner vrb2 = new GeometryCorner("vrb2", Mesh.BPV_FFF, new IPoint3d(
        0.5 * lengthx - 0.5 * strip * lengthx, 0.5 * -lengthy, 0.5 * +lengthz));
    GeometryCorner vlb2 = new GeometryCorner("vlb2", Mesh.BPV_FFF, new IPoint3d(
        0.5 * lengthx - 0.5 * strip * lengthx, 0.5 * -lengthy, 0.5 * -lengthz));
    GeometryCorner vrt2 = new GeometryCorner("vrt2", Mesh.BPV_FFF, new IPoint3d(
        0.5 * lengthx - 0.5 * strip * lengthx, 0.5 * +lengthy, 0.5 * +lengthz));
    GeometryCorner vlt2 = new GeometryCorner("vlt2", Mesh.BPV_FFF, new IPoint3d(
        0.5 * lengthx - 0.5 * strip * lengthx, 0.5 * +lengthy, 0.5 * -lengthz));
    
    GeometryCorner vrb3 = new GeometryCorner("vrb3", Mesh.BPV_FFF, new IPoint3d(
        0.5 * lengthx + 0.5 * strip * lengthx, 0.5 * -lengthy, 0.5 * +lengthz));
    GeometryCorner vlb3 = new GeometryCorner("vlb3", Mesh.BPV_FFF, new IPoint3d(
        0.5 * lengthx + 0.5 * strip * lengthx, 0.5 * -lengthy, 0.5 * -lengthz));
    GeometryCorner vrt3 = new GeometryCorner("vrt3", Mesh.BPV_FFF, new IPoint3d(
        0.5 * lengthx + 0.5 * strip * lengthx, 0.5 * +lengthy, 0.5 * +lengthz));
    GeometryCorner vlt3 = new GeometryCorner("vlt3", Mesh.BPV_FFF, new IPoint3d(
        0.5 * lengthx + 0.5 * strip * lengthx, 0.5 * +lengthy, 0.5 * -lengthz));  
    
    GeometryCorner vrb4 = new GeometryCorner("vrb4", Mesh.BPV_FFF, new IPoint3d(lengthx, 0.5 * -lengthy, 0.5 * +lengthz));
    GeometryCorner vlb4 = new GeometryCorner("vlb4", Mesh.BPV_FFF, new IPoint3d(lengthx, 0.5 * -lengthy, 0.5 * -lengthz));
    GeometryCorner vrt4 = new GeometryCorner("vrt4", Mesh.BPV_FFF, new IPoint3d(lengthx, 0.5 * +lengthy, 0.5 * +lengthz));
    GeometryCorner vlt4 = new GeometryCorner("vlt4", Mesh.BPV_FFF, new IPoint3d(lengthx, 0.5 * +lengthy, 0.5 * -lengthz));
        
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

    
    // ------------------------- edges lines
    
    ArrayList<GeometryEdge> edgesGeometry = new ArrayList<GeometryEdge>();

    GeometryEdge bedge1 = new GeometryLine("bedge1", Mesh.BPV_TTT, vrb1, vlb1, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge ledge1 = new GeometryLine("ledge1", Mesh.BPV_TTT, vlb1, vlt1, nunFactorlessElementsY, Shapes.LINEAR);
    GeometryEdge tedge1 = new GeometryLine("tedge1", Mesh.BPV_TTT, vlt1, vrt1, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge redge1 = new GeometryLine("redge1", Mesh.BPV_TTT, vrt1, vrb1, nunFactorlessElementsY, Shapes.LINEAR);

    GeometryEdge bedge2 = new GeometryLine("bedge2", Mesh.BPV_FFF, vrb2, vlb2, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge ledge2 = new GeometryLine("ledge2", Mesh.BPV_FFF, vlb2, vlt2, nunFactorlessElementsY, Shapes.LINEAR);
    GeometryEdge tedge2 = new GeometryLine("tedge2", Mesh.BPV_FFF, vlt2, vrt2, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge redge2 = new GeometryLine("redge2", Mesh.BPV_FFF, vrt2, vrb2, nunFactorlessElementsY, Shapes.LINEAR);   
    
    GeometryEdge bedge3 = new GeometryLine("bedge3", Mesh.BPV_FFF, vrb3, vlb3, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge ledge3 = new GeometryLine("ledge3", Mesh.BPV_FFF, vlb3, vlt3, nunFactorlessElementsY, Shapes.LINEAR);
    GeometryEdge tedge3 = new GeometryLine("tedge3", Mesh.BPV_FFF, vlt3, vrt3, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge redge3 = new GeometryLine("redge3", Mesh.BPV_FFF, vrt3, vrb3, nunFactorlessElementsY, Shapes.LINEAR);    
    
    GeometryEdge bedge4 = new GeometryLine("bedge4", Mesh.BPV_FFF, vrb4, vlb4, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge ledge4 = new GeometryLine("ledge4", Mesh.BPV_FFF, vlb4, vlt4, nunFactorlessElementsY, Shapes.LINEAR);
    GeometryEdge tedge4 = new GeometryLine("tedge4", Mesh.BPV_FFF, vlt4, vrt4, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge redge4 = new GeometryLine("redge4", Mesh.BPV_FFF, vrt4, vrb4, nunFactorlessElementsY, Shapes.LINEAR);
    
    GeometryEdge rbedge12 = new GeometryLine("rbedge12", Mesh.BPV_FFF, vrb1, vrb2, nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge rbedge23 = new GeometryLine("rbedge23", Mesh.BPV_FFF, vrb2, vrb3, nunFactorlessElemAlongStrip, Shapes.LINEAR);
    GeometryEdge rbedge34 = new GeometryLine("rbedge34", Mesh.BPV_FFF, vrb3, vrb4, nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge lbedge12 = new GeometryLine("lbedge12", Mesh.BPV_FFF, vlb1, vlb2, nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge lbedge23 = new GeometryLine("lbedge23", Mesh.BPV_FFF, vlb2, vlb3, nunFactorlessElemAlongStrip, Shapes.LINEAR);
    GeometryEdge lbedge34 = new GeometryLine("lbedge34", Mesh.BPV_FFF, vlb3, vlb4, nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge ltedge12 = new GeometryLine("ltedge12", Mesh.BPV_FFF, vlt1, vlt2, nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge ltedge23 = new GeometryLine("ltedge23", Mesh.BPV_FFF, vlt2, vlt3, nunFactorlessElemAlongStrip, Shapes.LINEAR);
    GeometryEdge ltedge34 = new GeometryLine("ltedge34", Mesh.BPV_FFF, vlt3, vlt4, nunFactorlessElementsX, Shapes.LINEAR);    
    GeometryEdge rtedge12 = new GeometryLine("rtedge12", Mesh.BPV_FFF, vrt1, vrt2, nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge rtedge23 = new GeometryLine("rtedge23", Mesh.BPV_FFF, vrt2, vrt3, nunFactorlessElemAlongStrip, Shapes.LINEAR);
    GeometryEdge rtedge34 = new GeometryLine("rtedge34", Mesh.BPV_FFF, vrt3, vrt4, nunFactorlessElementsX, Shapes.LINEAR);
    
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

    
    // ------------------------- boundary surfaces
    
    ArrayList<GeometrySurface> surfaceGeometry = new ArrayList<GeometrySurface>();
    
    GeometrySurface faceBack = new GeometrySurface("faceBack", Mesh.BPV_TTT, bedge1, redge1, tedge1, ledge1, -1, -1, -1, -1);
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
    GeometrySurface faceInternal1 = new GeometrySurface("faceInternal1", bedge2, ledge2, tedge2, redge2, 1, 1, 1, 1, internal);
    GeometrySurface faceInternal2 = new GeometrySurface("faceInternal2", bedge3, ledge3, tedge3, redge3, 1, 1, 1, 1, internal);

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
    surfaceGeometry.add(faceInternal1);
    surfaceGeometry.add(faceInternal2);
    
    // ------------------------- volumes (to be discretized in cells) : in order: a surface and its opposite surfface
    
    ArrayList<GeometryVolume> volumeGeometry = new ArrayList<GeometryVolume>();
    
//    GeometryVolume volumA = new GeometryVolume("volumA", faceInternal1, faceInternal2, faceL2, faceR2, faceT2, faceB2);   //wrong version
    
    GeometryVolume volumA = new GeometryVolume("volumA", faceInternal2, faceInternal1, faceR2, faceL2, faceB2, faceT2);
//    GeometryVolume volumB = new GeometryVolume("volumB", faceInternal1, faceBack, faceR1, faceL1, faceB1, faceT1);
//    GeometryVolume volumC = new GeometryVolume("volumC", faceFront, faceInternal2, faceR3, faceL3, faceB3, faceT3);
    
    volumeGeometry.add(volumA);
//    volumeGeometry.add(volumB);
//   volumeGeometry.add(volumC);
    
    // ------------------------- 

    
    BemMesh boundaryI = new BemMesh3D(model, discretizationFactor, cornersGeometry, edgesGeometry, surfaceGeometry, volumeGeometry);
    bemMesh.add(boundaryI);

  } // ------------------------- end of:  setUpGeometryAndDiscretizationParameters

  
  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometrySurface> surfaceGeometry = bemMesh.get(0).getSurfaceGeometry();

    if (tensionLoad) {
      double[] deadLoad1 = new double[] { f1, 0.0, 0.0 };
      BemLoadings.applyConstantLoad(deadLoad1, Geometry.getGeometrySurface("faceFront", surfaceGeometry), model);
    } else if (shearLoad) {
      double[] deadLoad2 = new double[] { 0.0, f2, 0.0 };
      BemLoadings.applyConstantLoad(deadLoad2, Geometry.getGeometrySurface("faceFront", surfaceGeometry), model);
    } else {
      System.out.println("\n\n @----> Load type error, on Bem3DBar ! \n\n");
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
  
}// ======================================================================  end of class Bem3DBar

///*
// * INSANE - Interactive Structural Analysis Environment
// *
// * Copyright (C) 2003-2007
// * Universidade Federal de Minas Gerais
// * Escola de Engenharia
// * Departamento de Engenharia de Estruturas
// * 
// * Author's email :    insane@dees.ufmg.br
// * Author's website :  http://www.insane.dees.ufmg.br
// * 
// * This program is free software; you can redistribute it and/or
// * modify it under the terms of the GNU General Public License
// * as published by the Free Software Foundation; either version 2
// * of the License, or any later version.
// * 
// * This program is distributed in the hope that it will be useful,
// * but WITHOUT ANY WARRANTY; without even the implied warranty of
// * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
// * GNU General Public License for more details.
// * 
// * You should have received a copy of the GNU General Public License
// * along with this program; if not, write to the Free Software
// * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
// */
//
//package br.ufmg.dees.insane.predefinedmodels.modelsbem;
//
//import br.ufmg.dees.insane.analysismodel.BemSolidElasticity;
//import br.ufmg.dees.insane.fundamentalsolution.Kelvin3D;
//import br.ufmg.dees.insane.materialmedia.material.Material;
//import br.ufmg.dees.insane.model.bemmodel.BemModel;
//import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
//import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
//import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
//import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
//import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
//import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
//import br.ufmg.dees.insane.predefinedmodels.loadings.BemLoadings;
//import br.ufmg.dees.insane.predefinedmodels.main.Solver;
//import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
//import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
//import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;
//import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh3D;
//import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
//import br.ufmg.dees.insane.util.geometry.IPoint3d;
//
//import java.util.ArrayList;
//
///**
// * Bem3DBar class.
// **/
//public class Bem3DBar extends BemModelInstance {
//
//  private static double dE = 2900.0;
//  private static double dNu = 0.15;
//
//  private static Double lengthx = 10.0;
//  private static Double lengthy = 100.0;
//  private static Double lengthz = 20.0;
//
//  private static boolean tensionLoad = false;
//  private static Double f1 = 250.0 / (lengthx * lengthz);
//
//  private static boolean shearLoad = true;
//  private static Double f2 = -30.0 / (lengthx * lengthz);
//
//  private static int nunFactorlessElementsX = 1;
//  private static int nunFactorlessElementsY = 10;
//  private static int nunFactorlessElementsZ = 2;
//
//  @Override
//  public void setModelIdentification(BemModel model) {
//
//    model.setLabel(
//        model.getLabel() + "_" + "x" + lengthx.intValue() + "y" + lengthy.intValue() + "z" + lengthz.intValue());
//
//    setFactorLessCode("" + nunFactorlessElementsX + nunFactorlessElementsY + nunFactorlessElementsZ);
//
//  }
//
//  @Override
//  public void setUpModelParameters(BemModel model) {
//
//    BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
//    pd.setFundamentalSolution(new Kelvin3D());
//    model.setGlobalAnalysisModel(new BemSolidElasticity());
//
//    model.setLabel(this.getClass().getSimpleName());
//
//  }
//
//  @Override
//  public boolean setUpMaterialParameters(BemModel model) {
//
//    if (Solver.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
//      model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
//      model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
//      return true;
//    }
//
//    return false;
//
//  }
//
//  @Override
//  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
//      Integer discretizationFactor) {
//
//    // ------------------------------------
//
//    ArrayList<GeometryCorner> cornersGeometry = new ArrayList<GeometryCorner>();
//
//    GeometryCorner fp1 = new GeometryCorner("fp1", Mesh.BPV_TTT, new IPoint3d(0.0, 0.0, 0.5 * +lengthz));
//    GeometryCorner bp1 = new GeometryCorner("bp1", Mesh.BPV_TTT, new IPoint3d(0.0, 0.0, 0.5 * -lengthz));
//    GeometryCorner fp2 = new GeometryCorner("fp2", Mesh.BPV_TTT, new IPoint3d(lengthx, 0.0, 0.5 * +lengthz));
//    GeometryCorner bp2 = new GeometryCorner("bp2", Mesh.BPV_TTT, new IPoint3d(lengthx, 0.0, 0.5 * -lengthz));
//
//    GeometryCorner fp3 = new GeometryCorner("fp3", Mesh.BPV_FFF, new IPoint3d(lengthx, lengthy, 0.5 * +lengthz));
//    GeometryCorner bp3 = new GeometryCorner("bp3", Mesh.BPV_FFF, new IPoint3d(lengthx, lengthy, 0.5 * -lengthz));
//    GeometryCorner fp4 = new GeometryCorner("fp4", Mesh.BPV_FFF, new IPoint3d(0.0, lengthy, 0.5 * +lengthz));
//    GeometryCorner bp4 = new GeometryCorner("bp4", Mesh.BPV_FFF, new IPoint3d(0.0, lengthy, 0.5 * -lengthz));
//
//    cornersGeometry.add(fp1);
//    cornersGeometry.add(bp1);
//    cornersGeometry.add(fp2);
//    cornersGeometry.add(bp2);
//    cornersGeometry.add(fp3);
//    cornersGeometry.add(bp3);
//    cornersGeometry.add(fp4);
//    cornersGeometry.add(bp4);
//
//    GeometryEdge fedge12 = new GeometryLine("fedge12", Mesh.BPV_TTT, fp1, fp2, nunFactorlessElementsX, Shapes.LINEAR);
//    GeometryEdge fedge23 = new GeometryLine("fedge23", Mesh.BPV_FFF, fp2, fp3, nunFactorlessElementsY, Shapes.LINEAR);
//    GeometryEdge fedge34 = new GeometryLine("fedge34", Mesh.BPV_FFF, fp3, fp4, nunFactorlessElementsX, Shapes.LINEAR);
//    GeometryEdge fedge41 = new GeometryLine("fedge41", Mesh.BPV_FFF, fp4, fp1, nunFactorlessElementsY, Shapes.LINEAR);
//
//    GeometryEdge bedge12 = new GeometryLine("bedge12", Mesh.BPV_TTT, bp1, bp2, nunFactorlessElementsX, Shapes.LINEAR);
//    GeometryEdge bedge23 = new GeometryLine("bedge23", Mesh.BPV_FFF, bp2, bp3, nunFactorlessElementsY, Shapes.LINEAR);
//    GeometryEdge bedge34 = new GeometryLine("bedge34", Mesh.BPV_FFF, bp3, bp4, nunFactorlessElementsX, Shapes.LINEAR);
//    GeometryEdge bedge41 = new GeometryLine("bedge41", Mesh.BPV_FFF, bp4, bp1, nunFactorlessElementsY, Shapes.LINEAR);
//
//    GeometryEdge sedge1 = new GeometryLine("sedge1", Mesh.BPV_TTT, bp1, fp1, nunFactorlessElementsZ, Shapes.LINEAR);
//    GeometryEdge sedge2 = new GeometryLine("sedge2", Mesh.BPV_TTT, bp2, fp2, nunFactorlessElementsZ, Shapes.LINEAR);
//    GeometryEdge sedge3 = new GeometryLine("sedge3", Mesh.BPV_FFF, bp3, fp3, nunFactorlessElementsZ, Shapes.LINEAR);
//    GeometryEdge sedge4 = new GeometryLine("sedge4", Mesh.BPV_FFF, bp4, fp4, nunFactorlessElementsZ, Shapes.LINEAR);
//
//    ArrayList<GeometryEdge> edgesGeometry = new ArrayList<GeometryEdge>();
//    edgesGeometry.add(fedge12);
//    edgesGeometry.add(bedge12);
//    edgesGeometry.add(sedge1);
//    edgesGeometry.add(fedge23);
//    edgesGeometry.add(bedge23);
//    edgesGeometry.add(sedge2);
//    edgesGeometry.add(fedge34);
//    edgesGeometry.add(bedge34);
//    edgesGeometry.add(sedge3);
//    edgesGeometry.add(fedge41);
//    edgesGeometry.add(bedge41);
//    edgesGeometry.add(sedge4);
//
//    GeometrySurface faceA = new GeometrySurface("faceA", Mesh.BPV_TTT, bedge12, sedge2, fedge12, sedge1, +1, +1, -1,
//        -1);
//    GeometrySurface faceB = new GeometrySurface("faceB", Mesh.BPV_FFF, bedge23, sedge3, fedge23, sedge2, +1, +1, -1,
//        -1);
//    GeometrySurface faceC = new GeometrySurface("faceC", Mesh.BPV_FFF, bedge34, sedge4, fedge34, sedge3, +1, +1, -1,
//        -1);
//    GeometrySurface faceD = new GeometrySurface("faceD", Mesh.BPV_FFF, bedge41, sedge1, fedge41, sedge4, +1, +1, -1,
//        -1);
//
//    GeometrySurface ffaceA = new GeometrySurface("ffaceA", Mesh.BPV_FFF, fedge41, fedge12, fedge23, fedge34, +1, +1, +1,
//        +1);
//    GeometrySurface bfaceA = new GeometrySurface("bfaceA", Mesh.BPV_FFF, bedge41, bedge34, bedge23, bedge12, -1, -1, -1,
//        -1);
//
//    ArrayList<GeometrySurface> surfaceGeometry = new ArrayList<GeometrySurface>();
//    surfaceGeometry.add(faceA);
//    surfaceGeometry.add(faceB);
//    surfaceGeometry.add(faceC);
//    surfaceGeometry.add(faceD);
//    surfaceGeometry.add(ffaceA);
//    surfaceGeometry.add(bfaceA);
//
//    BemMesh boundaryI = new BemMesh3D(model, discretizationFactor, cornersGeometry, edgesGeometry, surfaceGeometry);
//
//    // ------------------------------------
//
//    bemMesh.add(boundaryI);
//
//  }
//
//  @Override
//  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {
//
//    BemModel model = bemMesh.get(0).getModel();
//    ArrayList<GeometrySurface> surfaceGeometry = bemMesh.get(0).getSurfaceGeometry();
//
//    // -----------------------------------------------------------------------------------
//
//    if (tensionLoad) {
//      double[] dLoad1 = new double[] { 0.0, f1, 0.0 };
//      BemLoadings.applyConstantLoad(dLoad1, Geometry.getGeometrySurface("faceC", surfaceGeometry), model);
//    }
//
//    if (shearLoad) {
//      double[] dLoad2 = new double[] { 0.0, 0.0, f2 };
//      BemLoadings.applyConstantLoad(dLoad2, Geometry.getGeometrySurface("faceC", surfaceGeometry), model);
//    }
//
//    // -----------------------------------------------------------------------------------
//
//  }
//
//}

