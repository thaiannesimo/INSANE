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
 * Bem3DPressurizedCylinder4 class.
 **/
public class Bem3DPressurizedCylinder4 extends BemModelInstance {

  private static double w = 100.0;

  private static double dE = 120000.0;
  private static double dNu = 0.3;

  private static Double innerRadius = 1.0 * w;
  private static Double outerRadius = 2.0 * w;
  private static Double lengthz = 0.05 * w;

  private static Double q = 180.5;

  private static int nunFactorlessElementsR = 12;  //. num. divisões direção radial
  private static int nunFactorlessElementsC = 24;  //. num. divisões no perímetro
  private static int nunFactorlessElementsZ = 2;  //. num. divisões na espessura

  private static double[] matVonParams0 = new double[] { 240.0, +1E-8 * dE};    //{ 243.0, +0.032 * dE }
  
  private static Double[] dispCtrlParameters = new Double[] { 2., 1., 0.1 };  // {9., 2., 0.051}
  
  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "r" + innerRadius.intValue() + "r" + outerRadius.intValue() + "z"
        + lengthz.intValue());

    setFactorLessCode("" + nunFactorlessElementsR + nunFactorlessElementsC + nunFactorlessElementsZ);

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
    return false;

  }

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

    IPoint3d fc = new IPoint3d(0.0, 0.0, 0.5 * +lengthz);
    IPoint3d bc = new IPoint3d(0.0, 0.0, 0.5 * -lengthz);

    // ------------------------------------

    ArrayList<GeometryCorner> cornersGeometry = new ArrayList<GeometryCorner>();

    GeometryCorner fp1 = new GeometryCorner("fp1", Mesh.BPV_FTT, new IPoint3d(innerRadius, 0.0, 0.5 * +lengthz));
    GeometryCorner bp1 = new GeometryCorner("bp1", Mesh.BPV_FTT, new IPoint3d(innerRadius, 0.0, 0.5 * -lengthz));
    GeometryCorner fp2 = new GeometryCorner("fp2", Mesh.BPV_FTT, new IPoint3d(outerRadius, 0.0, 0.5 * +lengthz));
    GeometryCorner bp2 = new GeometryCorner("bp2", Mesh.BPV_FTT, new IPoint3d(outerRadius, 0.0, 0.5 * -lengthz));
    GeometryCorner fp3 = new GeometryCorner("fp3", Mesh.BPV_TFT, new IPoint3d(0.0, outerRadius, 0.5 * +lengthz));
    GeometryCorner bp3 = new GeometryCorner("bp3", Mesh.BPV_TFT, new IPoint3d(0.0, outerRadius, 0.5 * -lengthz));
    GeometryCorner fp4 = new GeometryCorner("fp4", Mesh.BPV_TFT, new IPoint3d(0.0, innerRadius, 0.5 * +lengthz));
    GeometryCorner bp4 = new GeometryCorner("bp4", Mesh.BPV_TFT, new IPoint3d(0.0, innerRadius, 0.5 * -lengthz));
    cornersGeometry.add(fp1);
    cornersGeometry.add(bp1);
    cornersGeometry.add(fp2);
    cornersGeometry.add(bp2);
    cornersGeometry.add(fp3);
    cornersGeometry.add(bp3);
    cornersGeometry.add(fp4);
    cornersGeometry.add(bp4);
    GeometryEdge fedge12 = new GeometryLine("fedge12", Mesh.BPV_FTT, fp1, fp2, nunFactorlessElementsR, Shapes.QUADRATIC);
    GeometryEdge fedge23 = new GeometryCircle("fedge23", Mesh.BPV_FFT, fp2, fp3, outerRadius, fc, 0.0, Math.PI / 2.0,
        nunFactorlessElementsC, Shapes.QUADRATIC);
    GeometryEdge fedge34 = new GeometryLine("fedge34", Mesh.BPV_TFT, fp3, fp4, nunFactorlessElementsR, Shapes.QUADRATIC);
    GeometryEdge fedge41 = new GeometryCircle("fedge41", Mesh.BPV_FFT, fp4, fp1, innerRadius, fc, Math.PI / 2.0, 0.0,
        nunFactorlessElementsC, Shapes.QUADRATIC);
    GeometryEdge bedge12 = new GeometryLine("bedge12", Mesh.BPV_FTT, bp1, bp2, nunFactorlessElementsR, Shapes.QUADRATIC);
    GeometryEdge bedge23 = new GeometryCircle("bedge23", Mesh.BPV_FFT, bp2, bp3, outerRadius, bc, 0.0, Math.PI / 2.0,
        nunFactorlessElementsC, Shapes.QUADRATIC);
    GeometryEdge bedge34 = new GeometryLine("bedge34", Mesh.BPV_TFT, bp3, bp4, nunFactorlessElementsR, Shapes.QUADRATIC);
    GeometryEdge bedge41 = new GeometryCircle("bedge41", Mesh.BPV_FFT, bp4, bp1, innerRadius, bc, Math.PI / 2.0, 0.0,
        nunFactorlessElementsC, Shapes.QUADRATIC);
    GeometryEdge sedge1 = new GeometryLine("sedge1", Mesh.BPV_FTF, bp1, fp1, nunFactorlessElementsZ, Shapes.QUADRATIC);
    GeometryEdge sedge2 = new GeometryLine("sedge2", Mesh.BPV_FTF, bp2, fp2, nunFactorlessElementsZ, Shapes.QUADRATIC);
    GeometryEdge sedge3 = new GeometryLine("sedge3", Mesh.BPV_TFF, bp3, fp3, nunFactorlessElementsZ, Shapes.QUADRATIC);
    GeometryEdge sedge4 = new GeometryLine("sedge4", Mesh.BPV_TFF, bp4, fp4, nunFactorlessElementsZ, Shapes.QUADRATIC);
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
    edgesGeometry.add(fedge41);
    edgesGeometry.add(bedge41);
    edgesGeometry.add(sedge4);
    GeometrySurface faceA = new GeometrySurface("faceA", Mesh.BPV_FTF, bedge12, sedge2, fedge12, sedge1, +1, +1, -1, -1);
    GeometrySurface faceB = new GeometrySurface("faceB", Mesh.BPV_FFF, bedge23, sedge3, fedge23, sedge2, +1, +1, -1, -1);
    GeometrySurface faceC = new GeometrySurface("faceC", Mesh.BPV_TFF, bedge34, sedge4, fedge34, sedge3, +1, +1, -1, -1);
    GeometrySurface faceD = new GeometrySurface("faceD", Mesh.BPV_FFF, bedge41, sedge1, fedge41, sedge4, +1, +1, -1, -1);
    GeometrySurface ffaceA = new GeometrySurface("ffaceA", Mesh.BPV_FFT, fedge41, fedge12, fedge23, fedge34, +1, +1, +1, +1);
    GeometrySurface bfaceA = new GeometrySurface("bfaceA", Mesh.BPV_FFT, bedge41, bedge34, bedge23, bedge12, -1, -1, -1, -1);
    ArrayList<GeometrySurface> surfaceGeometry = new ArrayList<GeometrySurface>();
    surfaceGeometry.add(faceA);
    surfaceGeometry.add(faceB);
    surfaceGeometry.add(faceC);
    surfaceGeometry.add(faceD);
    surfaceGeometry.add(ffaceA);
    surfaceGeometry.add(bfaceA);
    GeometryVolume volumA = new GeometryVolume("volumA", faceB, faceD, bfaceA, ffaceA, faceC, faceA);
    ArrayList<GeometryVolume> volumeGeometry = new ArrayList<GeometryVolume>();
    volumeGeometry.add(volumA);

    
    
    BemMesh boundaryI = new BemMesh3D(model, discretizationFactor, cornersGeometry, edgesGeometry, surfaceGeometry, volumeGeometry);


    // ------------------------------------

    bemMesh.add(boundaryI);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometrySurface> surfaceGeometry = bemMesh.get(0).getSurfaceGeometry();

    // -----------------------------------------------------------------------------------

//    double[] dLoad1 = new double[] { q, 0.0, 0.0 };
//    BemLoadings.applyConstantLoad(dLoad1, Geometry.getGeometrySurface("faceB", surfaceGeometry), model);
    BemLoadings.applyConstantLoadOnSurfaceNormalDirection(-q, Geometry.getGeometrySurface("faceD", surfaceGeometry), model);

    // -----------------------------------------------------------------------------------

  }
  
  @Override
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

    if (SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
      IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(solution, dispCtrlParameters);
      return true;
    }

    return false;

  }
  

}