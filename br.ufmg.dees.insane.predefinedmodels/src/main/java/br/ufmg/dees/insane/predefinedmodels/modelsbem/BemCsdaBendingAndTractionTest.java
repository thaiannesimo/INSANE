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

import br.ufmg.dees.insane.analysismodel.BemPlaneStress;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin2DPlaneStress;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElementWithEmbeddedDiscont;
import br.ufmg.dees.insane.model.bemmodel.element.BemElementWithEmbeddedDiscontLinearDisplacements;
import br.ufmg.dees.insane.model.bemmodel.element.CellNewIncidencesGenerationCriteria;
import br.ufmg.dees.insane.model.bemmodel.element.CellWithEmbeddedDiscontinuityGenerationCriteria;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.loadings.BemLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/** This class represents a three point bending problem of a Notched beam.
 *  Reference: Petersson, P. E., (1981), Crack growth and development
 *              of fracture zones in plain concrete and similar materials,
 *              Tech. Report, TVBM-1006, Division of Building Materials,
 *              Lund Institute of Technology, Lund, Sweden.
 * */
public class BemCsdaBendingAndTractionTest extends BemModelInstance {

  private static double dE = 30000.0;
  private static double dNu = 0.1;

  private static double ft = 3.0;
  private static double gf = 0.1;

  private static Double l = 200.0;
  private static Double w = l/2;//l/12;//l/14;//l/16;//l/8;//l/4;

  private static int neL = 2;
  private static int neW = 1;

  private static double q = 1.00;

  private static Double[] dispCtrlParameters = new Double[] { 4., 1., +0.1 };
  
  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, 
      ArrayList<BemMesh> bemMesh, Integer discretizationFactor) {

    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner c01 = new GeometryCorner("c01", Mesh.BPV_TT, new IPoint3d(0.0, 0.0)); 
    cornersGeometryI.add(c01);
    
    GeometryCorner c02 = new GeometryCorner("c02", Mesh.BPV_FF, new IPoint3d((l-w)/4, 0.0)); 
    cornersGeometryI.add(c02);
    
    GeometryCorner c03 = new GeometryCorner("c03", Mesh.BPV_FF, new IPoint3d((l-w)/2, 0.0)); 
    cornersGeometryI.add(c03);
    
    GeometryCorner c04 = new GeometryCorner("c04", Mesh.BPV_FF, new IPoint3d((l-w)/2 + w, 0.0)); 
    cornersGeometryI.add(c04);
    
    GeometryCorner c05 = new GeometryCorner("c05", Mesh.BPV_FF, new IPoint3d((l-w)/2 + w + (l-w)/4, 0.0)); 
    cornersGeometryI.add(c05);
    
    GeometryCorner c06 = new GeometryCorner("c06", Mesh.BPV_TT, new IPoint3d(l, 0.0)); 
    cornersGeometryI.add(c06);
   
    GeometryCorner c07 = new GeometryCorner("c07", Mesh.BPV_TF, new IPoint3d(l, l)); 
    cornersGeometryI.add(c07);
    
    GeometryCorner c08 = new GeometryCorner("c08", Mesh.BPV_FF, new IPoint3d((l-w)/2 + w + (l-w)/4, l)); 
    cornersGeometryI.add(c08);
    
    GeometryCorner c09 = new GeometryCorner("c09", Mesh.BPV_FF, new IPoint3d((l-w)/2 + w, l)); 
    cornersGeometryI.add(c09);
    
    GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_FF, new IPoint3d((l-w)/2, l)); 
    cornersGeometryI.add(c10);
    
    GeometryCorner c11 = new GeometryCorner("c11", Mesh.BPV_FF, new IPoint3d((l-w)/4, l)); 
    cornersGeometryI.add(c11);
    
    GeometryCorner c12 = new GeometryCorner("c12", Mesh.BPV_TF, new IPoint3d(0.0, l)); 
    cornersGeometryI.add(c12);
    
    
    GeometryCorner c13 = new GeometryCorner("c13", new IPoint3d((l-w)/2 + w, w)); 
    cornersGeometryI.add(c13);
    
    GeometryCorner c14 = new GeometryCorner("c14", new IPoint3d((l-w)/2, w)); 
    cornersGeometryI.add(c14);
    
    
    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeC01C02 = new GeometryLine("edgeC01C02", Mesh.BPV_FT, c01, c02, 1, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC01C02);
    
    GeometryEdge edgeC02C03 = new GeometryLine("edgeC02C03", Mesh.BPV_FF, c02, c03, 1, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC02C03);
    
    GeometryEdge edgeC03C04 = new GeometryLine("edgeC03C04", Mesh.BPV_FF, c03, c04, 1, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC03C04);
    
    GeometryEdge edgeC04C05 = new GeometryLine("edgeC04C05", Mesh.BPV_FF, c04, c05, 1, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC04C05);
    
    GeometryEdge edgeC05C06 = new GeometryLine("edgeC05C06", Mesh.BPV_FT, c05, c06, 1, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC05C06);
    
    GeometryEdge edgeC06C07 = new GeometryLine("edgeC06C07", Mesh.BPV_TF, c06, c07, 2, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC06C07);
    
    GeometryEdge edgeC07C08 = new GeometryLine("edgeC07C08", Mesh.BPV_FF, c07, c08, 1, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC07C08);
    
    GeometryEdge edgeC08C09 = new GeometryLine("edgeC08C09", Mesh.BPV_FF, c08, c09, 1, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC08C09);
    
    GeometryEdge edgeC09C10 = new GeometryLine("edgeC09C10", Mesh.BPV_FF, c09, c10, 1, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC09C10);
    
    GeometryEdge edgeC10C11 = new GeometryLine("edgeC10C11", Mesh.BPV_FF, c10, c11, 1, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC10C11);
    
    GeometryEdge edgeC11C12 = new GeometryLine("edgeC11C12", Mesh.BPV_FF, c11, c12, 1, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC11C12);
    
    GeometryEdge edgeC12C01 = new GeometryLine("edgeC12C01", Mesh.BPV_TF, c12, c01, 2, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC12C01);
    
    
    GeometryEdge edgeC04C13 = new GeometryLine("edgeC04C13", c04, c13, 1, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC04C13);
    
    GeometryEdge edgeC13C09 = new GeometryLine("edgeC13C09", c13, c09, 1, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC13C09);
    
    
    
    GeometryEdge edgeC10C14 = new GeometryLine("edgeC10C14", c10, c14, 1, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC10C14);
    
    GeometryEdge edgeC14C03 = new GeometryLine("edgeC14C03", c14, c03, 1, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC14C03);
    
 
    
    GeometryEdge edgeC13C14 = new GeometryLine("edgeC13C14", c13, c14, 1, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC13C14);
    
    GeometryEdge edgeC14C13 = new GeometryLine("edgeC14C13", c14, c13, 1, 
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC14C13);
    

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface surfA = new GeometrySurface("sA", 
        edgeC03C04, edgeC04C13, edgeC13C14, edgeC14C03, +1, +1, +1, +1);
    surfacesGeometryI.add(surfA);
    
    GeometrySurface surfB = new GeometrySurface("sB", 
        edgeC14C13, edgeC13C09, edgeC09C10, edgeC10C14, +1, +1, +1, +1);
    surfacesGeometryI.add(surfB);
    
  
    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, 
        cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    
    bemMesh.add(toMeshI);

  }

  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {
    
    BemModel model = mesh.get(0).getModel();

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();

    double[] dDisp1 = new double[] { 0.1, 0.0 };
    double[] dDisp2 = new double[] { 0.08, 0.0 };
   
    BemLoadings.applyLinearVaryingDisplacementOnEdge(dDisp1, dDisp2, Geometry.getGeometryEdge("edgeC06C07", mesh.get(0).getEdgesGeometry()), model);
    
//    double[] dDisp1 = new double[] { 0.1, 0.0 };
//    
//    BemLoadings.applyConstantDisp(dDisp1, Geometry.getGeometryEdge("edgeC06C07", mesh.get(0).getEdgesGeometry()), model);

  }

  @Override
  public void activateParticularCells(BemModel model) {

    double tol = 0.0001;

    double x1 = (l - w)/2 - tol;
    double x2 = (l - w)/2 + w + tol;
    double y1 = 0.0 - tol;
    double y2 = 0.0 + tol;

    for (int i = 0; i < model.getElementsList().size(); i++) {

      BemElement elem = (BemElement) model.getElementsList().get(i);

      if (elem.isInternal()) {

        int count = 0;
        int lastInc = 0;

        for (int j = 0; j < elem.getIncidence().size(); j++) {
          IPoint3d pt = elem.getIncidence().get(j).getNode().getPoint();
          if (pt.getX() > x1 && pt.getX() < x2 && pt.getY() > y1 && pt.getY() < y2) {
            count++;
            lastInc = j;
          }
        }

        if (count > 1) {

          elem.setActive(true);
          for (int j = 0; j < elem.getIncidence().size(); j++) {
            ((BemNode) elem.getIncidence().get(j).getNode()).setActive(true);
          }

          if (elem instanceof BemElementWithEmbeddedDiscontLinearDisplacements) {
            ArrayList<ElementNode> initDiscontEdge = new ArrayList<ElementNode>();
            if (lastInc == 0) {
              initDiscontEdge.add(elem.getIncidence().get(elem.getIncidence().size() - 1));
            } else {
              initDiscontEdge.add(elem.getIncidence().get(lastInc - 1));
            }
            initDiscontEdge.add(elem.getIncidence().get(lastInc));
            ((BemElementWithEmbeddedDiscontLinearDisplacements) elem).setGeomIncOfDiscontInitialEdge(initDiscontEdge);
            ((BemElementWithEmbeddedDiscontLinearDisplacements) elem).setInitDiscontPos(0.5);
          }

        }

      }

    }
    
    x1 = (l - w)/2 - tol;
    x2 = (l - w)/2 + w + tol;
    y1 = w - tol;
    y2 = w + tol;
    
    for (int i = 0; i < model.getElementsList().size(); i++) {

      BemElement elem = (BemElement) model.getElementsList().get(i);

      if (elem.isInternal() && elem.getLabel().equals("E16")) {

        int count = 0;
        int lastInc = 0;

        for (int j = 0; j < elem.getIncidence().size(); j++) {
          IPoint3d pt = elem.getIncidence().get(j).getNode().getPoint();
          if (pt.getX() > x1 && pt.getX() < x2 && pt.getY() > y1 && pt.getY() < y2) {
            count++;
            lastInc = j;
          }
        }

        if (count > 1) {

          elem.setActive(true);
          for (int j = 0; j < elem.getIncidence().size(); j++) {
            ((BemNode) elem.getIncidence().get(j).getNode()).setActive(true);
          }

          if (elem instanceof BemElementWithEmbeddedDiscontLinearDisplacements) {
            ArrayList<ElementNode> initDiscontEdge = new ArrayList<ElementNode>();
            if (lastInc == 0) {
              initDiscontEdge.add(elem.getIncidence().get(elem.getIncidence().size() - 1));
            } else {
              initDiscontEdge.add(elem.getIncidence().get(lastInc - 1));
            }
            initDiscontEdge.add(elem.getIncidence().get(lastInc));
            ((BemElementWithEmbeddedDiscontLinearDisplacements) elem).setGeomIncOfDiscontInitialEdge(initDiscontEdge);
            ((BemElementWithEmbeddedDiscontLinearDisplacements) elem).setInitDiscontPos(0.5);
          }

        }

      }

    }
    
    
  }

  @Override
  public void setDifferentMaterialOnNodesDgn(BemModel model) {

  }

  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------
  // --------------------------------------------------------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    //model.setLabel(model.getLabel() + "_" + "l" + l.intValue() + "h" 
   //     + h + "w" + (int) w + "a" + a);
   // setFactorLessCode("");

  }

  @Override
  public void setUpModelParameters(BemModel model) {

    ((BemProblemDriver) model.getProblemDriver()).setFundamentalSolution(new Kelvin2DPlaneStress());
    model.setGlobalAnalysisModel(new BemPlaneStress());
    model.setLabel(this.getClass().getSimpleName());
    model.setCellGC(new CellWithEmbeddedDiscontinuityGenerationCriteria());
    model.setCellNewIncidencesGC(new CellNewIncidencesGenerationCriteria());

  }

  @Override
  public boolean setUpMaterialParameters(BemModel model) {

    if (Solver.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      MaterialSelector.setLinearElastic(model, 0, dE, dNu);
      return true;
    }
    if (Solver.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
      double[] param = new double[] { 1e10, -0.10 * dE };
      MaterialSelector.setLinearVonMises(model, 0, dE, dNu, param);
      return true;
    }
    if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU)) {
      double[] param = new double[] {(ft / Math.sqrt(dE)), 0.999, 15.0};  
      MaterialSelector.setExponentialSimoJu(model, 0, dE, dNu, param);
      return true;
    }
    if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT) 
        || Solver.getMaterial().equals(MaterialSelector.M_OLIVER_WITH_STRONG_DISCONT)) {
      // params[0] = Gf, params[1] = ro, params[2] = k, params[3] = beta.
      // If sd = true, strong discontinuity regime directly begins after 
      // the elastic regime and no bifurcation analysis is performed.
      boolean sd = true;
      double[] param = new double[] {gf, (ft / Math.sqrt(dE)), 0.01, 0.9};
      MaterialSelector.setExponentialForCsdaSimoJu(model, 0, dE, dNu, param, sd);
      return true;
    }
    if (Solver.getMaterial().equals(MaterialSelector.M_CARREIRA_CHU_BOONE_INGRAFFEA)) {
      double[] param = new double[] {gf, 40.0, 0.0, 10.0 * ft, ft, 0.0, 0.002};
      MaterialSelector.setCarreiaIngraffea(model, 0, dE, dNu, param);
      return true;
    }

    return false;

  }

  @Override
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

    if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
      IterativeStrategySelector
        .setUpDisplacementControlIterativeStrategy(solution, dispCtrlParameters);
      return true;
    }
    return false;

  }

}



