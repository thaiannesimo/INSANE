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
import br.ufmg.dees.insane.model.bemmodel.element.CellActivatorCriteria;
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

/** A class to represent a prismatic bar under traction and cells with embedded discontinuity
 *   inside the domain, without contact with the contour surfaces. Just as a test. */

public class BemCsda3DBar2 extends BemModelInstance {

  private static double dE = 100.0;
  private static double dNu = 0.0;
  private static double ft = 1.0;   
  private static double gf = 0.02;
  private static double chLength = 400.0;
  // ----------------------------------------------

  private static Double lx = 1.0;
  private static Double ly = 1.0;
  private static Double lz = 1.0;
  private static Double strip = 0.16;
  private static Double gapYt = 0.005;
  private static Double gapYb = 0.005;
  private static Double gapZl = 0.005;
  private static Double gapZr = 0.005;
  
  private static Double[] dispCtrlParameters = new Double[] { 5., 1., +0.10 };
  
  private static double[] matVonParams0 = new double[] { 2.0, +0.05 * dE};
  // ----------------------------------------------

  private static int nBElemX = 6;
  private static int nBElemY = 6;
  private static int nBElemZ = 6;
  private static int nCellsY = 6;
  private static int nCellsZ = 6;
  // ----------------------------------------------
  
  private static boolean tensionLoad = true;
  private static Double f1 = 1.0 / (ly * lz);

  private static boolean shearLoad = false;              // *************** carga vertical na extremidade
  private static Double f2 = -10.0 / (ly * lz);

  // ----------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "x" + lx.intValue() + "y" + ly.intValue() + "z" + lz.intValue());
    setFactorLessCode("" + nBElemX + nBElemY + nBElemZ);
  }

  @Override
  public void setUpModelParameters(BemModel model) {

    BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
    pd.setFundamentalSolution(new Kelvin3D());
    model.setGlobalAnalysisModel(new BemSolidElasticity());
    model.setLabel(this.getClass().getSimpleName());
    model.setCellGenCrit(new CellActivatorCriteria());
  }

  @Override
  public boolean setUpMaterialParameters(BemModel model) {

    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
      model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_MAZARS)) {
      MaterialSelector.setMazars(model, 0, dE, dNu, new double[] { 0.0001, 0.95, 10.0, 1.0, 3.0 });  //* { 0.0001, 0.95, 10000.0, 1.0, 3000.0 }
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

    GeometryCorner vrb1 = new GeometryCorner("vrb1", Mesh.BPV_TTT, new IPoint3d(0.0, 0.5 * -ly, 0.5 * +lz));
    GeometryCorner vlb1 = new GeometryCorner("vlb1", Mesh.BPV_TTT, new IPoint3d(0.0, 0.5 * -ly, 0.5 * -lz));
    GeometryCorner vrt1 = new GeometryCorner("vrt1", Mesh.BPV_TTT, new IPoint3d(0.0, 0.5 * +ly, 0.5 * +lz));
    GeometryCorner vlt1 = new GeometryCorner("vlt1", Mesh.BPV_TTT, new IPoint3d(0.0, 0.5 * +ly, 0.5 * -lz));
    GeometryCorner vrb2 = new GeometryCorner("vrb2", Mesh.BPV_FFF, new IPoint3d(lx, 0.5 * -ly, 0.5 * +lz));
    GeometryCorner vlb2 = new GeometryCorner("vlb2", Mesh.BPV_FFF, new IPoint3d(lx, 0.5 * -ly, 0.5 * -lz));
    GeometryCorner vrt2 = new GeometryCorner("vrt2", Mesh.BPV_FFF, new IPoint3d(lx, 0.5 * +ly, 0.5 * +lz));
    GeometryCorner vlt2 = new GeometryCorner("vlt2", Mesh.BPV_FFF, new IPoint3d(lx, 0.5 * +ly, 0.5 * -lz));
    GeometryCorner virb1 = new GeometryCorner("virb1", new IPoint3d(0.5 * (lx - strip), -0.5 * ly + gapYb, 0.5 * lz - gapZr));
    GeometryCorner vilb1 = new GeometryCorner("vilb1", new IPoint3d(0.5 * (lx - strip), -0.5 * ly + gapYb, -0.5 * lz + gapZr));
    GeometryCorner virt1 = new GeometryCorner("virt1", new IPoint3d(0.5 * (lx - strip), 0.5 * +ly - gapYt, 0.5 * lz - gapZr));
    GeometryCorner vilt1 = new GeometryCorner("vilt1", new IPoint3d(0.5 * (lx - strip), 0.5 * +ly - gapYt, -0.5 * lz + gapZl));
    GeometryCorner virb2 = new GeometryCorner("virb2", new IPoint3d(0.5 * (lx + strip), -0.5 * ly + gapYb, 0.5 * lz - gapZr));
    GeometryCorner vilb2 = new GeometryCorner("vilb2", new IPoint3d(0.5 * (lx + strip), -0.5 * ly + gapYb, -0.5 * lz + gapZr));
    GeometryCorner virt2 = new GeometryCorner("virt2", new IPoint3d(0.5 * (lx + strip), 0.5 * +ly - gapYt, 0.5 * lz - gapZr));
    GeometryCorner vilt2 = new GeometryCorner("vilt2", new IPoint3d(0.5 * (lx + strip), 0.5 * +ly - gapYt, -0.5 * lz + gapZl));
        
    cornersGeometry.add(vrb1);
    cornersGeometry.add(vlb1);
    cornersGeometry.add(vlt1);
    cornersGeometry.add(vrt1);
    cornersGeometry.add(vrb2);
    cornersGeometry.add(vlb2);
    cornersGeometry.add(vlt2);
    cornersGeometry.add(vrt2);
    cornersGeometry.add(virb1);
    cornersGeometry.add(vilb1);
    cornersGeometry.add(vilt1);
    cornersGeometry.add(virt1);
    cornersGeometry.add(virb2);
    cornersGeometry.add(vilb2);
    cornersGeometry.add(vilt2);
    cornersGeometry.add(virt2);   
    
    // ------------------------- edges lines
    
    ArrayList<GeometryEdge> edgesGeometry = new ArrayList<GeometryEdge>();

    GeometryEdge bedge1 = new GeometryLine("bedge1", Mesh.BPV_TTT, vrb1, vlb1, nBElemZ, Shapes.LINEAR);
    GeometryEdge ledge1 = new GeometryLine("ledge1", Mesh.BPV_TTT, vlb1, vlt1, nBElemY, Shapes.LINEAR);
    GeometryEdge tedge1 = new GeometryLine("tedge1", Mesh.BPV_TTT, vlt1, vrt1, nBElemZ, Shapes.LINEAR);
    GeometryEdge redge1 = new GeometryLine("redge1", Mesh.BPV_TTT, vrt1, vrb1, nBElemY, Shapes.LINEAR);
    GeometryEdge bedge2 = new GeometryLine("bedge2", Mesh.BPV_FFF, vrb2, vlb2, nBElemZ, Shapes.LINEAR);
    GeometryEdge ledge2 = new GeometryLine("ledge2", Mesh.BPV_FFF, vlb2, vlt2, nBElemY, Shapes.LINEAR);
    GeometryEdge tedge2 = new GeometryLine("tedge2", Mesh.BPV_FFF, vlt2, vrt2, nBElemZ, Shapes.LINEAR);
    GeometryEdge redge2 = new GeometryLine("redge2", Mesh.BPV_FFF, vrt2, vrb2, nBElemY, Shapes.LINEAR);   
    GeometryEdge bedge1i = new GeometryLine("bedge1i", virb1, vilb1, nCellsZ, Shapes.LINEAR);
    GeometryEdge ledge1i = new GeometryLine("ledge1i", vilb1, vilt1, nCellsY, Shapes.LINEAR);
    GeometryEdge tedge1i = new GeometryLine("tedge1i", vilt1, virt1, nCellsZ, Shapes.LINEAR);
    GeometryEdge redge1i = new GeometryLine("redge1i", virt1, virb1, nCellsY, Shapes.LINEAR);
    GeometryEdge bedge2i = new GeometryLine("bedge2i", virb2, vilb2, nCellsZ, Shapes.LINEAR);
    GeometryEdge ledge2i = new GeometryLine("ledge2i", vilb2, vilt2, nCellsY, Shapes.LINEAR);
    GeometryEdge tedge2i = new GeometryLine("tedge2i", vilt2, virt2, nCellsZ, Shapes.LINEAR);
    GeometryEdge redge2i = new GeometryLine("redge2i", virt2, virb2, nCellsY, Shapes.LINEAR);   
    
    GeometryEdge rbedge12 = new GeometryLine("rbedge12", Mesh.BPV_FFF, vrb1, vrb2, nBElemX, Shapes.LINEAR);
    GeometryEdge lbedge12 = new GeometryLine("lbedge12", Mesh.BPV_FFF, vlb1, vlb2, nBElemX, Shapes.LINEAR);
    GeometryEdge ltedge12 = new GeometryLine("ltedge12", Mesh.BPV_FFF, vlt1, vlt2, nBElemX, Shapes.LINEAR);
    GeometryEdge rtedge12 = new GeometryLine("rtedge12", Mesh.BPV_FFF, vrt1, vrt2, nBElemX, Shapes.LINEAR);
    GeometryEdge rbedge12i = new GeometryLine("rbedge12i", virb1, virb2, 1, Shapes.LINEAR);
    GeometryEdge lbedge12i = new GeometryLine("lbedge12i", vilb1, vilb2, 1, Shapes.LINEAR);
    GeometryEdge ltedge12i = new GeometryLine("ltedge12i", vilt1, vilt2, 1, Shapes.LINEAR);
    GeometryEdge rtedge12i = new GeometryLine("rtedge12i", virt1, virt2, 1, Shapes.LINEAR);
    
    edgesGeometry.add(bedge1);
    edgesGeometry.add(ledge1);
    edgesGeometry.add(tedge1);
    edgesGeometry.add(redge1);
    edgesGeometry.add(bedge2);
    edgesGeometry.add(ledge2);
    edgesGeometry.add(tedge2);
    edgesGeometry.add(redge2);
    edgesGeometry.add(rbedge12);
    edgesGeometry.add(lbedge12);
    edgesGeometry.add(ltedge12);
    edgesGeometry.add(rtedge12);
    edgesGeometry.add(bedge1i);
    edgesGeometry.add(ledge1i);
    edgesGeometry.add(tedge1i);
    edgesGeometry.add(redge1i);
    edgesGeometry.add(bedge2i);
    edgesGeometry.add(ledge2i);
    edgesGeometry.add(tedge2i);
    edgesGeometry.add(redge2i);
    edgesGeometry.add(rbedge12i);
    edgesGeometry.add(lbedge12i);
    edgesGeometry.add(ltedge12i);
    edgesGeometry.add(rtedge12i);
    
    // ------------------------- boundary surfaces
    
    ArrayList<GeometrySurface> surfaceGeometry = new ArrayList<GeometrySurface>();
    
    GeometrySurface faceBack = new GeometrySurface("faceBack", Mesh.BPV_TTT, bedge1, redge1, tedge1, ledge1, -1, -1, -1, -1);
    GeometrySurface faceFront = new GeometrySurface("faceFront", Mesh.BPV_FFF, bedge2, ledge2, tedge2, redge2, +1, +1, +1, +1);
    GeometrySurface faceB1 = new GeometrySurface("faceB1", Mesh.BPV_FFF, lbedge12, bedge2, rbedge12, bedge1, +1, -1, -1, +1);
    GeometrySurface faceL1 = new GeometrySurface("faceL1", Mesh.BPV_FFF, ltedge12, ledge2, lbedge12, ledge1, +1, -1, -1, +1);
    GeometrySurface faceR1 = new GeometrySurface("faceR1", Mesh.BPV_FFF, rbedge12, redge2, rtedge12, redge1, +1, -1, -1, +1);
    GeometrySurface faceT1 = new GeometrySurface("faceT1", Mesh.BPV_FFF, rtedge12, tedge2, ltedge12, tedge1, +1, -1, -1, +1);

    // ------------------------- internal surfaces that delimit a volume
    String internal = new String();
    GeometrySurface ifaceBack = new GeometrySurface("ifaceBack", bedge1i, redge1i, tedge1i, ledge1i, -1, -1, -1, -1, internal);
    GeometrySurface ifaceFront = new GeometrySurface("ifaceFront", bedge2i, ledge2i, tedge2i, redge2i, +1, +1, +1, +1, internal);
    GeometrySurface ifaceB = new GeometrySurface("ifaceB1", lbedge12i, bedge2i, rbedge12i, bedge1i, +1, -1, -1, +1, internal);
    GeometrySurface ifaceL = new GeometrySurface("ifaceL1", ltedge12i, ledge2i, lbedge12i, ledge1i, +1, -1, -1, +1, internal);
    GeometrySurface ifaceR = new GeometrySurface("ifaceR1", rbedge12i, redge2i, rtedge12i, redge1i, +1, -1, -1, +1, internal);
    GeometrySurface ifaceT = new GeometrySurface("ifaceT1", rtedge12i, tedge2i, ltedge12i, tedge1i, +1, -1, -1, +1, internal);
    
    surfaceGeometry.add(faceBack);
    surfaceGeometry.add(faceFront);
    surfaceGeometry.add(faceB1);
    surfaceGeometry.add(faceL1);
    surfaceGeometry.add(faceT1);
    surfaceGeometry.add(faceR1);
    surfaceGeometry.add(ifaceBack);
    surfaceGeometry.add(ifaceFront);
    surfaceGeometry.add(ifaceB);
    surfaceGeometry.add(ifaceL);
    surfaceGeometry.add(ifaceT);
    surfaceGeometry.add(ifaceR);
    
    // ------------------------- volumes (to be discretized in cells) : in order -> a surface followed by its opposite surface
    
    ArrayList<GeometryVolume> volumeGeometry = new ArrayList<GeometryVolume>();
    
    GeometryVolume volumA = new GeometryVolume("volumA", ifaceFront, ifaceBack, ifaceR, ifaceL, ifaceB, ifaceT);
    volumeGeometry.add(volumA);
  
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
      System.out.println("\n\n @----> Load type error, on BemCsda3DBar ! \n\n");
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

    
    if (SolverPreDefinedModel.getProgressiveCellActivation()) {      //-- for progressive activation of cells

      double tol = 0.001;
      double x1 = 0.5 * (lx - strip) - tol;
      double x2 = 0.5 * (lx + strip) + tol;
      double y1 = -0.5 * ly - tol;
      double y2 = -0.5 * ly + tol;
      double z1 = -0.5 * lz + gapZr - tol;
      double z2 =  0.5 * lz - gapZr + tol;
          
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
            if (count > 3) {    // mín. 4 points to compose a face of hexahedral cell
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
      
    } else {         //-- for activation of all cells non progressively
      
      for (int i = 0; i < model.getElementsList().size(); i++) {
        BemElement elem = (BemElement) model.getElementsList().get(i);
        if (elem.isInternal() && elem instanceof Bem3dCellWithEmbeddedDiscont) {
          int count = 0;
          ArrayList<ElementNode> initDiscontElemFace = new ArrayList<ElementNode>();
          double bottonZCoord = 1E+100;
          for (int j = 0; j < elem.getIncidence().size(); j++) {
            if (elem.getIncidence().get(j).getNode().getPoint().getY() < bottonZCoord) {
              bottonZCoord = elem.getIncidence().get(j).getNode().getPoint().getY();
            }
          }
          
          for (int j = 0; j < elem.getIncidence().size(); j++) {
            IPoint3d pt = elem.getIncidence().get(j).getNode().getPoint();
           
            if ((pt.getY() > bottonZCoord - 0.00001) && (pt.getY() < bottonZCoord + 0.00001) ){
              count++;
              initDiscontElemFace.add(elem.getIncidence().get(j));
            }
            
            if (count > 3) {    // mín. 4 points to compose a face of hexahedral cell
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
    }  // -- end if-else
    
  }  // ------------------------- end activateParticularCells
  
  
  
}  // ======================================================================  end of class BemCsda3DBar2
