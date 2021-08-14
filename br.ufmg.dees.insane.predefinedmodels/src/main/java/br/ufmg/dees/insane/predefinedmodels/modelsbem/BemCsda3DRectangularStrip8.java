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
import br.ufmg.dees.insane.model.bemmodel.element.BemElementWithEmbeddedDiscont;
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
import java.util.ArrayList;

/**
 * BemCsda3DRectangularStrip8 class.
 **/

public class BemCsda3DRectangularStrip8 extends BemModelInstance {

  private static double w = 1.0;

  private static double dE = 100.0 * w;    //= 20000.0 * w
  private static double dNu = 0.0;           
  private static double ft = 1.0;       //= 2.0         
  private static double gf = 0.02;      //= 0.2
  private static double chLength = 400.0;

  private static Double lengthx = 1.0 * w;
  private static Double lengthy = 1.0 * w;
  private static Double lengthz = 1.0 * w;

  private static Double q = 1.0;

  private static int nunFactorlessElementsX = 1;
  private static int nunFactorlessElementsY = 1;
  private static int nunFactorlessElementsZ = 1;
  
  private static double[] matVonParams0 = new double[] { 2.0, +0.05 * dE};
  
  private static Double[] dispCtrlParameters = new Double[] { 3., 1., +0.1 * w };  //@  {3., 1., +0.001*w}

  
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
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
      MaterialSelector.setLinearVonMises(model, 0, dE, dNu, matVonParams0);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_MAZARS)) {
      MaterialSelector.setMazars(model, 0, dE, dNu, new double[] { 0.0001, 0.95, 10000.0, 1.0, 3000.0 });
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
      double[] param = new double[] {gf, (ft / Math.sqrt(dE)), 0.01, 0.9};
      MaterialSelector.setExponentialForCsdaSimoJu(model, 0, dE, dNu, param, sd);
      return true;
    }
    
    return false;
   
  }

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

    // ------------------------------------

    ArrayList<GeometryCorner> cornersGeometry = new ArrayList<GeometryCorner>();

    GeometryCorner fp1 = new GeometryCorner("fp1", Mesh.BPV_TFF, new IPoint3d(0.0, 0.0, 0.5 * +lengthz));
    GeometryCorner bp1 = new GeometryCorner("bp1", Mesh.BPV_TFF, new IPoint3d(0.0, 0.0, 0.5 * -lengthz));
    GeometryCorner fp2 = new GeometryCorner("fp2", Mesh.BPV_FFF, new IPoint3d(lengthx, 0.0, 0.5 * +lengthz));
    GeometryCorner bp2 = new GeometryCorner("bp2", Mesh.BPV_FFF, new IPoint3d(lengthx, 0.0, 0.5 * -lengthz));
    GeometryCorner fp3 = new GeometryCorner("fp3", Mesh.BPV_FFF, new IPoint3d(lengthx, lengthy, 0.5 * +lengthz));
    GeometryCorner bp3 = new GeometryCorner("bp3", Mesh.BPV_FFF, new IPoint3d(lengthx, lengthy, 0.5 * -lengthz));
    GeometryCorner fp4 = new GeometryCorner("fp4", Mesh.BPV_TFF, new IPoint3d(0.0, lengthy, 0.5 * +lengthz));
    GeometryCorner bp4 = new GeometryCorner("bp4", Mesh.BPV_TFF, new IPoint3d(0.0, lengthy, 0.5 * -lengthz));
    
//    GeometryCorner fp1 = new GeometryCorner("fp1", Mesh.BPV_TTF, new IPoint3d(0.0, 0.0, 0.5 * +lengthz));
//    GeometryCorner bp1 = new GeometryCorner("bp1", Mesh.BPV_TTT, new IPoint3d(0.0, 0.0, 0.5 * -lengthz));
//    GeometryCorner fp2 = new GeometryCorner("fp2", Mesh.BPV_FTF, new IPoint3d(lengthx, 0.0, 0.5 * +lengthz));
//    GeometryCorner bp2 = new GeometryCorner("bp2", Mesh.BPV_FTT, new IPoint3d(lengthx, 0.0, 0.5 * -lengthz));
//
//    GeometryCorner fp3 = new GeometryCorner("fp3", Mesh.BPV_FFF, new IPoint3d(lengthx, lengthy, 0.5 * +lengthz));
//    GeometryCorner bp3 = new GeometryCorner("bp3", Mesh.BPV_FFT, new IPoint3d(lengthx, lengthy, 0.5 * -lengthz));
//    GeometryCorner fp4 = new GeometryCorner("fp4", Mesh.BPV_TFF, new IPoint3d(0.0, lengthy, 0.5 * +lengthz));
//    GeometryCorner bp4 = new GeometryCorner("bp4", Mesh.BPV_TFT, new IPoint3d(0.0, lengthy, 0.5 * -lengthz));
    
    cornersGeometry.add(fp1);
    cornersGeometry.add(bp1);
    cornersGeometry.add(fp2);
    cornersGeometry.add(bp2);
    cornersGeometry.add(fp3);
    cornersGeometry.add(bp3);
    cornersGeometry.add(fp4);
    cornersGeometry.add(bp4);

    GeometryEdge fedge12 = new GeometryLine("fedge12", Mesh.BPV_FFF, fp1, fp2, nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge fedge23 = new GeometryLine("fedge23", Mesh.BPV_FFF, fp2, fp3, nunFactorlessElementsY, Shapes.LINEAR);
    GeometryEdge fedge34 = new GeometryLine("fedge34", Mesh.BPV_FFF, fp3, fp4, nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge fedge41 = new GeometryLine("fedge41", Mesh.BPV_TFF, fp4, fp1, nunFactorlessElementsY, Shapes.LINEAR);

    GeometryEdge bedge12 = new GeometryLine("bedge12", Mesh.BPV_FFF, bp1, bp2, nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge bedge23 = new GeometryLine("bedge23", Mesh.BPV_FFF, bp2, bp3, nunFactorlessElementsY, Shapes.LINEAR);
    GeometryEdge bedge34 = new GeometryLine("bedge34", Mesh.BPV_FFF, bp3, bp4, nunFactorlessElementsX, Shapes.LINEAR);
    GeometryEdge bedge41 = new GeometryLine("bedge41", Mesh.BPV_TFF, bp4, bp1, nunFactorlessElementsY, Shapes.LINEAR);

    GeometryEdge sedge1 = new GeometryLine("sedge1", Mesh.BPV_TFF, bp1, fp1, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge sedge2 = new GeometryLine("sedge2", Mesh.BPV_FFF, bp2, fp2, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge sedge3 = new GeometryLine("sedge3", Mesh.BPV_FFF, bp3, fp3, nunFactorlessElementsZ, Shapes.LINEAR);
    GeometryEdge sedge4 = new GeometryLine("sedge4", Mesh.BPV_TFF, bp4, fp4, nunFactorlessElementsZ, Shapes.LINEAR);

//    GeometryEdge fedge12 = new GeometryLine("fedge12", Mesh.BPV_FTF, fp1, fp2, nunFactorlessElementsX, Shapes.LINEAR);
//    GeometryEdge fedge23 = new GeometryLine("fedge23", Mesh.BPV_FFF, fp2, fp3, nunFactorlessElementsY, Shapes.LINEAR);
//    GeometryEdge fedge34 = new GeometryLine("fedge34", Mesh.BPV_FFF, fp3, fp4, nunFactorlessElementsX, Shapes.LINEAR);
//    GeometryEdge fedge41 = new GeometryLine("fedge41", Mesh.BPV_TFF, fp4, fp1, nunFactorlessElementsY, Shapes.LINEAR);
//
//    GeometryEdge bedge12 = new GeometryLine("bedge12", Mesh.BPV_FTT, bp1, bp2, nunFactorlessElementsX, Shapes.LINEAR);
//    GeometryEdge bedge23 = new GeometryLine("bedge23", Mesh.BPV_FFT, bp2, bp3, nunFactorlessElementsY, Shapes.LINEAR);
//    GeometryEdge bedge34 = new GeometryLine("bedge34", Mesh.BPV_FFT, bp3, bp4, nunFactorlessElementsX, Shapes.LINEAR);
//    GeometryEdge bedge41 = new GeometryLine("bedge41", Mesh.BPV_TFT, bp4, bp1, nunFactorlessElementsY, Shapes.LINEAR);
//
//    GeometryEdge sedge1 = new GeometryLine("sedge1", Mesh.BPV_TTF, bp1, fp1, nunFactorlessElementsZ, Shapes.LINEAR);
//    GeometryEdge sedge2 = new GeometryLine("sedge2", Mesh.BPV_FTF, bp2, fp2, nunFactorlessElementsZ, Shapes.LINEAR);
//    GeometryEdge sedge3 = new GeometryLine("sedge3", Mesh.BPV_FFF, bp3, fp3, nunFactorlessElementsZ, Shapes.LINEAR);
//    GeometryEdge sedge4 = new GeometryLine("sedge4", Mesh.BPV_TFF, bp4, fp4, nunFactorlessElementsZ, Shapes.LINEAR);
    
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

//    GeometrySurface faceA = new GeometrySurface("faceA", Mesh.BPV_FTF, bedge12, sedge2, fedge12, sedge1, +1, +1, -1, -1);
//    GeometrySurface faceB = new GeometrySurface("faceB", Mesh.BPV_FFF, bedge23, sedge3, fedge23, sedge2, +1, +1, -1, -1);
//    GeometrySurface faceC = new GeometrySurface("faceC", Mesh.BPV_FFF, bedge34, sedge4, fedge34, sedge3, +1, +1, -1, -1);
//    GeometrySurface faceD = new GeometrySurface("faceD", Mesh.BPV_TFF, bedge41, sedge1, fedge41, sedge4, +1, +1, -1, -1);
//
//    GeometrySurface ffaceA = new GeometrySurface("ffaceA", Mesh.BPV_FFF, fedge41, fedge12, fedge23, fedge34, +1, +1, +1, +1);
//    GeometrySurface bfaceA = new GeometrySurface("bfaceA", Mesh.BPV_FFT, bedge41, bedge34, bedge23, bedge12, -1, -1, -1, -1);

    GeometrySurface faceA = new GeometrySurface("faceA", Mesh.BPV_FFF, bedge12, sedge2, fedge12, sedge1, +1, +1, -1, -1);
    GeometrySurface faceB = new GeometrySurface("faceB", Mesh.BPV_FFF, bedge23, sedge3, fedge23, sedge2, +1, +1, -1, -1);
    GeometrySurface faceC = new GeometrySurface("faceC", Mesh.BPV_FFF, bedge34, sedge4, fedge34, sedge3, +1, +1, -1, -1);
    GeometrySurface faceD = new GeometrySurface("faceD", Mesh.BPV_TTT, bedge41, sedge1, fedge41, sedge4, +1, +1, -1, -1);
    GeometrySurface ffaceA = new GeometrySurface("ffaceA", Mesh.BPV_FFF, fedge41, fedge12, fedge23, fedge34, +1, +1, +1, +1);
    GeometrySurface bfaceA = new GeometrySurface("bfaceA", Mesh.BPV_FFF, bedge41, bedge34, bedge23, bedge12, -1, -1, -1, -1);
    
    ArrayList<GeometrySurface> surfaceGeometry = new ArrayList<GeometrySurface>();
    surfaceGeometry.add(faceA);
    surfaceGeometry.add(faceB);
    surfaceGeometry.add(faceC);
    surfaceGeometry.add(faceD);
    surfaceGeometry.add(ffaceA);
    surfaceGeometry.add(bfaceA);

    
    // ----------------------------------------- define the whole volume for discretization in internal cells
    
    ArrayList<GeometryVolume> volumeGeometry = new ArrayList<GeometryVolume>();
    GeometryVolume volumA = new GeometryVolume("volumA", faceA, faceC, faceB, faceD, ffaceA, bfaceA);
    volumeGeometry.add(volumA);

    
    //==========================
    
       
    BemMesh boundaryI = new BemMesh3D(model, discretizationFactor, cornersGeometry, edgesGeometry, surfaceGeometry, volumeGeometry);
    // -- This can be used instead, if no domain discretization is wanted:
    //BemMesh boundaryI = new BemMesh3D(model, discretizationFactor, cornersGeometry, edgesGeometry, surfaceGeometry);

    
    
    // ------------------------------------

    bemMesh.add(boundaryI);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometrySurface> surfaceGeometry = bemMesh.get(0).getSurfaceGeometry();

    // -----------------------------------------------------------------------------------

    double[] dLoad1 = new double[] { q, 0.0, 0.0 };
    BemLoadings.applyConstantLoad(dLoad1, Geometry.getGeometrySurface("faceB", surfaceGeometry), model);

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

  
  @Override
  public void activateParticularCells(BemModel model) {

    double tol = w * 0.001;
    double x1 = 0.0 - tol;
    double x2 = lengthx + tol;
    double y1 = 0.0 - tol;
    double y2 = 0.0 + tol;
    double z1 = 0.5 * -lengthz - tol;
    double z2 = 0.5 * +lengthz + tol;
        
    for (int i = 0; i < model.getElementsList().size(); i++) {

      BemElement elem = (BemElement) model.getElementsList().get(i);

      if (elem.isInternal() && elem instanceof Bem3dCellWithEmbeddedDiscont) {

        int count = 0;
        ArrayList<ElementNode> initDiscontElemFace = new ArrayList<ElementNode>();

        for (int j = 0; j < elem.getIncidence().size(); j++) {
          
          IPoint3d pt = elem.getIncidence().get(j).getNode().getPoint();
          if (pt.getX() > x1 && pt.getX() < x2 && pt.getY() > y1 && pt.getY() < y2 && pt.getZ() > z1 && pt.getZ() < z2) {
            count++;
            initDiscontElemFace.add(elem.getIncidence().get(j));
          }

          if (count > 3) {    // mín. 4 ptos para definir face de uma célula hexaedrica

            elem.setActive(true);
            for (int k = 0; k < elem.getIncidence().size(); k++) {
              ((BemNode) elem.getIncidence().get(k).getNode()).setActive(true);
            }

            ((Bem3dCellWithEmbeddedDiscont) elem).setGeomIncOfDiscontInitialFace(initDiscontElemFace);
//            ((BemElementWithEmbeddedDiscont) elem).setInitDiscontPos(0.5);
            initDiscontElemFace.clear();
          }
        }
      }
    }
  }
  
  
  
}   // end of class  BemCsda3DRectangularStrip8