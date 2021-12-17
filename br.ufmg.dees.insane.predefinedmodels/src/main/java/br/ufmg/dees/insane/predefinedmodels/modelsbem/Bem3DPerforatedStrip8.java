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

/**
 * Bem3DPerforatedStrip8 class.
 **/
public class Bem3DPerforatedStrip8 extends BemModelInstance {

  private static double w = 1.0;

  private static double dE = 70000.0;
  private static double dNu = 0.2;
  private static double ft = 243.0;   // 2.0
  private static double gf = 0.1;
  private static double chLength = 40.0;

  private static Double thickness = 0.5 * w;      // 0.5 * w
  private static Double radius = 5.0 * w;         // 2.5 * w
  private static Double halfbase = 5.0 * w;       // 2.5 * w
  private static Double halfheight = 18.0 * w;     // 9.0 * w

  private static Double q = 0.47 * 243.0;

  private static double[] matVonParams0 = new double[] { 243.0, +0.032 * dE};    //{ 243.0, +0.032 * dE }
  
  private static Double[] dispCtrlParameters = new Double[] { 10., 2., 0.1 };  // {9., 2., 0.051}

  private static int numberElementsHalfSemiCircle = 16;
  private static int numberElementsBases = 16;
  private static int numberElementsHalfHeights = 16;
  private static int numberElementsThickness = 1;
 
  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "b" + halfbase.intValue() + "h" + halfheight.intValue() + "t" + thickness.intValue() + "r" + radius.intValue());

    setFactorLessCode("" + numberElementsHalfSemiCircle + numberElementsBases + numberElementsHalfHeights + numberElementsThickness);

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

//    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
//      model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
//      model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
//      return true;
//    }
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
    return false;
  }

  
  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

    IPoint3d fc = new IPoint3d(0.0, 0.0, 0.5 * +thickness);
    IPoint3d bc = new IPoint3d(0.0, 0.0, 0.5 * -thickness);

    // ------------------------------------

    ArrayList<GeometryCorner> cornersGeometry = new ArrayList<GeometryCorner>();

    GeometryCorner fp1 = new GeometryCorner("fp1", Mesh.BPV_FTF, new IPoint3d(radius, 0.0, 0.5 * +thickness));
    GeometryCorner bp1 = new GeometryCorner("bp1", Mesh.BPV_FTT, new IPoint3d(radius, 0.0, 0.5 * -thickness));
    GeometryCorner fp2 = new GeometryCorner("fp2", Mesh.BPV_FTF, new IPoint3d(radius + halfbase, 0.0, 0.5 * +thickness));
    GeometryCorner bp2 = new GeometryCorner("bp2", Mesh.BPV_FTT, new IPoint3d(radius + halfbase, 0.0, 0.5 * -thickness));
    GeometryCorner fp3 = new GeometryCorner("fp3", Mesh.BPV_FFF, new IPoint3d(radius + halfbase, radius + halfbase, 0.5 * +thickness));
    GeometryCorner bp3 = new GeometryCorner("bp3", Mesh.BPV_FFT, new IPoint3d(radius + halfbase, radius + halfbase, 0.5 * -thickness));
    GeometryCorner fp4 = new GeometryCorner("fp4", Mesh.BPV_FFF, new IPoint3d(radius + halfbase, halfheight, 0.5 * +thickness));
    GeometryCorner bp4 = new GeometryCorner("bp4", Mesh.BPV_FFT, new IPoint3d(radius + halfbase, halfheight, 0.5 * -thickness));
    GeometryCorner fp5 = new GeometryCorner("fp5", Mesh.BPV_TFF, new IPoint3d(0.0, halfheight, 0.5 * +thickness));
    GeometryCorner bp5 = new GeometryCorner("bp5", Mesh.BPV_TFT, new IPoint3d(0.0, halfheight, 0.5 * -thickness));
    GeometryCorner fp6 = new GeometryCorner("fp6", Mesh.BPV_TFF, new IPoint3d(0.0, radius + halfbase, 0.5 * +thickness));
    GeometryCorner bp6 = new GeometryCorner("bp6", Mesh.BPV_TFT, new IPoint3d(0.0, radius + halfbase, 0.5 * -thickness));
    GeometryCorner fp7 = new GeometryCorner("fp7", Mesh.BPV_TFF, new IPoint3d(0.0, radius, 0.5 * +thickness));
    GeometryCorner bp7 = new GeometryCorner("bp7", Mesh.BPV_TFT, new IPoint3d(0.0, radius, 0.5 * -thickness));
    GeometryCorner fp8 = new GeometryCorner("fp8", Mesh.BPV_FFF, new IPoint3d(radius * Math.cos(Math.PI / 4.0), radius * Math.sin(Math.PI / 4.0), 0.5 * +thickness));
    GeometryCorner bp8 = new GeometryCorner("bp8", Mesh.BPV_FFT, new IPoint3d(radius * Math.cos(Math.PI / 4.0), radius * Math.sin(Math.PI / 4.0), 0.5 * -thickness));

    cornersGeometry.add(fp1);
    cornersGeometry.add(bp1);
    cornersGeometry.add(fp2);
    cornersGeometry.add(bp2);
    cornersGeometry.add(fp3);
    cornersGeometry.add(bp3);
    cornersGeometry.add(fp4);
    cornersGeometry.add(bp4);
    cornersGeometry.add(fp5);
    cornersGeometry.add(bp5);
    cornersGeometry.add(fp6);
    cornersGeometry.add(bp6);
    cornersGeometry.add(fp7);
    cornersGeometry.add(bp7);
    cornersGeometry.add(fp8);
    cornersGeometry.add(bp8);

    GeometryEdge fedge12 = new GeometryLine("fedge12", Mesh.BPV_FTF, fp1, fp2, numberElementsBases, Shapes.QUADRATIC);
    GeometryEdge fedge23 = new GeometryLine("fedge23", Mesh.BPV_FFF, fp2, fp3, numberElementsHalfSemiCircle, Shapes.QUADRATIC);
    GeometryEdge fedge34 = new GeometryLine("fedge34", Mesh.BPV_FFF, fp3, fp4, numberElementsHalfHeights, Shapes.QUADRATIC);
    GeometryEdge fedge45 = new GeometryLine("fedge45", Mesh.BPV_FFF, fp4, fp5, numberElementsHalfSemiCircle, Shapes.QUADRATIC);
    GeometryEdge fedge56 = new GeometryLine("fedge56", Mesh.BPV_TFF, fp5, fp6, numberElementsHalfHeights, Shapes.QUADRATIC);
    GeometryEdge fedge67 = new GeometryLine("fedge67", Mesh.BPV_TFF, fp6, fp7, numberElementsBases, Shapes.QUADRATIC);
    GeometryEdge fedge78 = new GeometryCircle("fedge78", Mesh.BPV_FFF, fp7, fp8, radius, fc, Math.PI / 2.0, Math.PI / 4.0, numberElementsHalfSemiCircle, Shapes.QUADRATIC);
    GeometryEdge fedge81 = new GeometryCircle("fedge81", Mesh.BPV_FFF, fp8, fp1, radius, fc, Math.PI / 4.0, 0.0, numberElementsHalfSemiCircle, Shapes.QUADRATIC);

    GeometryEdge fedge63 = new GeometryLine("fedge63", Mesh.BPV_FFF, fp6, fp3, numberElementsHalfSemiCircle, Shapes.QUADRATIC);
    GeometryEdge fedge83 = new GeometryLine("fedge83", Mesh.BPV_FFF, fp8, fp3, numberElementsBases, Shapes.QUADRATIC);

    GeometryEdge bedge12 = new GeometryLine("bedge12", Mesh.BPV_FTT, bp1, bp2, numberElementsBases, Shapes.QUADRATIC);
    GeometryEdge bedge23 = new GeometryLine("bedge23", Mesh.BPV_FFT, bp2, bp3, numberElementsHalfSemiCircle, Shapes.QUADRATIC);
    GeometryEdge bedge34 = new GeometryLine("bedge34", Mesh.BPV_FFT, bp3, bp4, numberElementsHalfHeights, Shapes.QUADRATIC);
    GeometryEdge bedge45 = new GeometryLine("bedge45", Mesh.BPV_FFT, bp4, bp5, numberElementsHalfSemiCircle, Shapes.QUADRATIC);
    GeometryEdge bedge56 = new GeometryLine("bedge56", Mesh.BPV_TFT, bp5, bp6, numberElementsHalfHeights, Shapes.QUADRATIC);
    GeometryEdge bedge67 = new GeometryLine("bedge67", Mesh.BPV_TFT, bp6, bp7, numberElementsBases, Shapes.QUADRATIC);
    GeometryEdge bedge78 = new GeometryCircle("bedge78", Mesh.BPV_FFT, bp7, bp8, radius, bc, Math.PI / 2.0, Math.PI / 4.0, numberElementsHalfSemiCircle, Shapes.QUADRATIC);
    GeometryEdge bedge81 = new GeometryCircle("bedge81", Mesh.BPV_FFT, bp8, bp1, radius, bc, Math.PI / 4.0, 0.0, numberElementsHalfSemiCircle, Shapes.QUADRATIC);

    GeometryEdge bedge63 = new GeometryLine("bedge63", Mesh.BPV_FFT, bp6, bp3, numberElementsHalfSemiCircle, Shapes.QUADRATIC);
    GeometryEdge bedge83 = new GeometryLine("bedge83", Mesh.BPV_FFT, bp8, bp3, numberElementsBases, Shapes.QUADRATIC);

    GeometryEdge sedge1 = new GeometryLine("sedge1", Mesh.BPV_FTF, bp1, fp1, numberElementsThickness, Shapes.QUADRATIC);
    GeometryEdge sedge2 = new GeometryLine("sedge2", Mesh.BPV_FTF, bp2, fp2, numberElementsThickness, Shapes.QUADRATIC);
    GeometryEdge sedge3 = new GeometryLine("sedge3", Mesh.BPV_FFF, bp3, fp3, numberElementsThickness, Shapes.QUADRATIC);
    GeometryEdge sedge4 = new GeometryLine("sedge4", Mesh.BPV_FFF, bp4, fp4, numberElementsThickness, Shapes.QUADRATIC);
    GeometryEdge sedge5 = new GeometryLine("sedge5", Mesh.BPV_TFF, bp5, fp5, numberElementsThickness, Shapes.QUADRATIC);
    GeometryEdge sedge6 = new GeometryLine("sedge6", Mesh.BPV_TFF, bp6, fp6, numberElementsThickness, Shapes.QUADRATIC);
    GeometryEdge sedge7 = new GeometryLine("sedge7", Mesh.BPV_TFF, bp7, fp7, numberElementsThickness, Shapes.QUADRATIC);
    GeometryEdge sedge8 = new GeometryLine("sedge8", Mesh.BPV_FFF, bp8, fp8, numberElementsThickness, Shapes.QUADRATIC);

    ArrayList<GeometryEdge> edgesGeometry = new ArrayList<GeometryEdge>();
    edgesGeometry.add(fedge12);
    edgesGeometry.add(bedge12);
    edgesGeometry.add(sedge1);
    edgesGeometry.add(fedge23);
    edgesGeometry.add(bedge23);
    edgesGeometry.add(sedge2);
    edgesGeometry.add(fedge34);
    edgesGeometry.add(bedge34);
    edgesGeometry.add(sedge3);
    edgesGeometry.add(fedge45);
    edgesGeometry.add(bedge45);
    edgesGeometry.add(sedge4);
    edgesGeometry.add(fedge56);
    edgesGeometry.add(bedge56);
    edgesGeometry.add(sedge5);
    edgesGeometry.add(fedge67);
    edgesGeometry.add(bedge67);
    edgesGeometry.add(sedge6);
    edgesGeometry.add(fedge78);
    edgesGeometry.add(bedge78);
    edgesGeometry.add(sedge7);
    edgesGeometry.add(fedge81);
    edgesGeometry.add(bedge81);
    edgesGeometry.add(sedge8);
    edgesGeometry.add(fedge63);
    edgesGeometry.add(bedge63);
    edgesGeometry.add(fedge83);
    edgesGeometry.add(bedge83);

    GeometrySurface faceA = new GeometrySurface("faceA", Mesh.BPV_FTF, bedge12, sedge2, fedge12, sedge1, +1, +1, -1, -1);
    GeometrySurface faceB = new GeometrySurface("faceB", Mesh.BPV_FFF, bedge23, sedge3, fedge23, sedge2, +1, +1, -1, -1);
    GeometrySurface faceC = new GeometrySurface("faceC", Mesh.BPV_FFF, bedge34, sedge4, fedge34, sedge3, +1, +1, -1, -1);
    GeometrySurface faceD = new GeometrySurface("faceD", Mesh.BPV_FFF, bedge45, sedge5, fedge45, sedge4, +1, +1, -1, -1);
    GeometrySurface faceE = new GeometrySurface("faceE", Mesh.BPV_TFF, bedge56, sedge6, fedge56, sedge5, +1, +1, -1, -1);
    GeometrySurface faceF = new GeometrySurface("faceF", Mesh.BPV_TFF, bedge67, sedge7, fedge67, sedge6, +1, +1, -1, -1);
    GeometrySurface faceG = new GeometrySurface("faceG", Mesh.BPV_FFF, bedge78, sedge8, fedge78, sedge7, +1, +1, -1, -1);
    GeometrySurface faceH = new GeometrySurface("faceH", Mesh.BPV_FFF, bedge81, sedge1, fedge81, sedge8, +1, +1, -1, -1);

    GeometrySurface ffaceA = new GeometrySurface("ffaceA", Mesh.BPV_FFF, fedge81, fedge12, fedge23, fedge83, +1, +1, +1, -1);
    GeometrySurface ffaceB = new GeometrySurface("ffaceB", Mesh.BPV_FFF, fedge78, fedge83, fedge63, fedge67, +1, +1, -1, +1);
    GeometrySurface ffaceC = new GeometrySurface("ffaceC", Mesh.BPV_FFF, fedge63, fedge34, fedge45, fedge56, +1, +1, +1, +1);

    GeometrySurface bfaceA = new GeometrySurface("bfaceA", Mesh.BPV_FFT, bedge81, bedge83, bedge23, bedge12, -1, +1, -1, -1);
    GeometrySurface bfaceB = new GeometrySurface("bfaceB", Mesh.BPV_FFT, bedge78, bedge67, bedge63, bedge83, -1, -1, +1, -1);
    GeometrySurface bfaceC = new GeometrySurface("bfaceC", Mesh.BPV_FFT, bedge63, bedge56, bedge45, bedge34, -1, -1, -1, -1);

    // ------------------------- internal surfaces that delimit a volume
    String internal = new String();
    GeometrySurface faceInternal1 = new GeometrySurface("faceInternal1", sedge8, fedge83, sedge3, bedge83, 1, 1, -1, -1, internal);
    GeometrySurface faceInternal2 = new GeometrySurface("faceInternal1", sedge6, fedge63, sedge3, bedge63, 1, 1, -1, -1, internal);
    
    
    ArrayList<GeometrySurface> surfaceGeometry = new ArrayList<GeometrySurface>();
    
    surfaceGeometry.add(faceA);
    surfaceGeometry.add(faceB);
    surfaceGeometry.add(faceC);
    surfaceGeometry.add(faceD);
    surfaceGeometry.add(faceE);
    surfaceGeometry.add(faceF);
    surfaceGeometry.add(faceG);
    surfaceGeometry.add(faceH);

    surfaceGeometry.add(ffaceA);
    surfaceGeometry.add(bfaceA);
    surfaceGeometry.add(ffaceB);
    surfaceGeometry.add(bfaceB);
    surfaceGeometry.add(ffaceC);
    surfaceGeometry.add(bfaceC);

    surfaceGeometry.add(faceInternal1);
    surfaceGeometry.add(faceInternal2);
    
    // ------------------------- volumes (to be discretized in cells) : in order: a surface and its opposite surfface
    
    ArrayList<GeometryVolume> volumeGeometry = new ArrayList<GeometryVolume>();
    
//v1
//    GeometryVolume volumA = new GeometryVolume("volumA", faceH, faceB, ffaceA, bfaceA, faceA, faceInternal1);
//    GeometryVolume volumB = new GeometryVolume("volumB", faceG, faceInternal2, ffaceB, bfaceB, faceInternal1, faceF);
//    GeometryVolume volumC = new GeometryVolume("volumC", faceInternal2, faceD, ffaceC, bfaceC, faceC, faceE);

//v2    
    GeometryVolume volumA = new GeometryVolume("volumA", faceB, faceH, bfaceA, ffaceA, faceInternal1, faceA);
//    GeometryVolume volumB = new GeometryVolume("volumB", faceInternal2, faceG, bfaceB, ffaceB, faceF, faceInternal1);
//    GeometryVolume volumC = new GeometryVolume("volumC", faceD, faceInternal2, bfaceC, ffaceC, faceE, faceC);
    
//v3    
//    GeometryVolume volumA = new GeometryVolume("volumA", bfaceA, ffaceA, faceInternal1, faceA, faceB, faceH);
//    GeometryVolume volumB = new GeometryVolume("volumB", bfaceB, ffaceB, faceF, faceInternal1, faceInternal2, faceG);
//    GeometryVolume volumC = new GeometryVolume("volumC", bfaceC, ffaceC, faceE, faceC, faceD, faceInternal2);    
    
    
//v4    
//  GeometryVolume volumA = new GeometryVolume("volumA", ffaceA, bfaceA, faceA, faceInternal1, faceH, faceB);
//  GeometryVolume volumB = new GeometryVolume("volumB", ffaceB, bfaceB, faceInternal1, faceF, faceG, faceInternal2);
//  GeometryVolume volumC = new GeometryVolume("volumC", ffaceC, bfaceC, faceC, faceE, faceInternal2, faceD);
    
    
    volumeGeometry.add(volumA);
//    volumeGeometry.add(volumB);
//    volumeGeometry.add(volumC);
    
    //  ----------------------
    
    BemMesh boundaryI = new BemMesh3D(model, discretizationFactor, cornersGeometry, edgesGeometry, surfaceGeometry, volumeGeometry);
    // -- This can be used instead, if no domain discretization is wanted
    //BemMesh boundaryI = new BemMesh3D(model, discretizationFactor, cornersGeometry, edgesGeometry, surfaceGeometry);

    // ------------------------------------

    bemMesh.add(boundaryI);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometrySurface> surfaceGeometry = bemMesh.get(0).getSurfaceGeometry();

    // -----------------------------------------------------------------------------------

    double[] dLoad1 = new double[] { 0.0, q, 0.0 };
    BemLoadings.applyConstantLoad(dLoad1, Geometry.getGeometrySurface("faceD", surfaceGeometry), model);

    // -----------------------------------------------------------------------------------

  }

  
//  @Override
//  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {
//
//    BemModel model = mesh.get(0).getModel();
//    
//    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, 
//        new IPoint3d(radius + halfbase, halfheight, 0.5 * -thickness), Mesh.BPV_FFT);
//    
//  }
  
  
  @Override
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

    if (SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
      IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(solution, dispCtrlParameters);
      return true;
    }

    return false;

  }
  
  
  
}