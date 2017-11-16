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

package br.ufmg.dees.insane.predefinedmodels.modelsfem;

import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.MazarsLemaitreMaterial;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponential;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.loadings.FemLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshingfem.FemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingfem.FemMesh2D;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**
 * FemDamagedBeam class.
 **/
public class FemDamagedBeam extends FemModelInstance {

  private static double dE = 20000.0;
  private static double dNu = 0.2;

  private static Double length = 2000.0;
  private static Double height = 300.0;

  private static Double q = 1.0;

  private static int nunFactorlessElementsL = 4;
  private static int nunFactorlessElementsH = 1;

  // ----------------------------------------------

  @Override
  public void setModelIdentification(Model model) {

    model.setLabel(model.getLabel() + "_" + "b" + length.intValue() + "h" + height.intValue());

    setFactorLessCode("" + nunFactorlessElementsL + nunFactorlessElementsH);

  }

  @Override
  public void setUpModelParameters(Model model) {

    model.setGlobalAnalysisModel(new PlaneStress());
    model.setLabel(this.getClass().getSimpleName());

  }

  @Override
  public boolean setUpMaterialParameters(Model model) {

    if (Solver.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
      model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
      return true;
    }

    if (Solver.getMaterial().equals(MaterialSelector.M_MAZARS_LEMAITRE)) {
      model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
      model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);

      DamageLawExponential dLaw1 = new DamageLawExponential();
      dLaw1.setKappa(0.0001);
      dLaw1.setAlpha(1.0);
      dLaw1.setBetha(1790.0);
      ((MazarsLemaitreMaterial) model.getMaterialsList().get(0)).setDamageLaw(dLaw1);

      model.getMaterialsList().get(1).setMaterialValues(Material.ELASTICITY, dE);
      model.getMaterialsList().get(1).setMaterialValues(Material.POISSON, dNu);

      DamageLawExponential dLaw2 = new DamageLawExponential();
      dLaw2.setKappa(0.00008);
      dLaw2.setAlpha(1.0);
      dLaw2.setBetha(1790.0);
      ((MazarsLemaitreMaterial) model.getMaterialsList().get(1)).setDamageLaw(dLaw2);

      return true;
    }

    return false;

  }

  @Override
  public void setUpGeometryAndDiscretizationParameters(Model model, ArrayList<FemMesh> femMesh, Integer discretizationFactor) {

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner a = new GeometryCorner("a", Mesh.BPV_FT, new IPoint3d(0.0, 0.0));
    GeometryCorner b = new GeometryCorner("b", Mesh.BPV_TT, new IPoint3d(length, 0.0));
    GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(length, height));
    GeometryCorner d = new GeometryCorner("d", Mesh.BPV_FF, new IPoint3d(0.0, height));

    cornersGeometryI.add(a);
    cornersGeometryI.add(b);
    cornersGeometryI.add(c);
    cornersGeometryI.add(d);

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeA = new GeometryLine("A", Mesh.BPV_FF, d, a, nunFactorlessElementsH, Shapes.LINEAR);
    GeometryEdge edgeB = new GeometryLine("B", Mesh.BPV_FF, a, b, nunFactorlessElementsL, Shapes.LINEAR);
    GeometryEdge edgeC = new GeometryLine("C", Mesh.BPV_FF, b, c, nunFactorlessElementsH, Shapes.LINEAR);
    GeometryEdge edgeD = new GeometryLine("D", Mesh.BPV_FF, c, d, nunFactorlessElementsL, Shapes.LINEAR);

    edgesGeometryI.add(edgeA);
    edgesGeometryI.add(edgeB);
    edgesGeometryI.add(edgeC);
    edgesGeometryI.add(edgeD);

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface faceAbcd = new GeometrySurface("ifaceABCD", Mesh.BPV_FF, edgeA, edgeB, edgeC, edgeD, +1, +1, +1, +1);

    surfacesGeometryI.add(faceAbcd);

    FemMesh boundaryI = new FemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);

    femMesh.add(boundaryI);

  }

  @Override
  public void setUpLoadings(ArrayList<FemMesh> femMesh) {

    Model model = femMesh.get(0).getModel();

    // ------------------------------------

    double[] dLoad = new double[] { 0.0, -q };
    FemLoadings.applyConstantLoadOnEdge(dLoad, Geometry.getGeometryEdge("D", femMesh.get(0).getEdgesGeometry()), model);

    // ------------------------------------

  }
  
  @Override
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

    if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
      double dispTotalFactor = -1.5;
      String nodeControl = "15";
      int directionControl = 2;
      IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(dispTotalFactor, nodeControl, directionControl, solution);
      return true;
    }
    
    return false;
  }


}