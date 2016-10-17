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
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.loadings.FEMLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshingfem.FemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingfem.FemMesh2D;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**  */
public class FEM_FourPointBendingType1 extends FEMModelInstance {

  private static double a = 1.0;

  // ----------------------------------------------

  private static double dE = 202000.0;
  private static double dNu = 0.2;

  // ----------------------------------------------

  private static Double b1 = 50.0 * a;
  private static Double h1 = 5.0 * a;

  // ----------------------------------------------

  private static int numberElementsBase1 = 6;
  private static int numberElementsHeight1 = 1;

  // ----------------------------------------------

  @Override
  public void setModelIdentification(Model model) {

    model.setLabel(model.getLabel() + "_" + "b" + b1.intValue() + "h" + h1.intValue());

    setFactorLessCode("" + numberElementsBase1 + numberElementsHeight1);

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

    return false;

  }

  @Override
  public void setUpGeometryAndDiscretizationParameters(Model model, ArrayList<FemMesh> femMesh,
      Integer discretizationFactor) {

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner a = new GeometryCorner("a", Mesh.BPV_FF, new IPoint3d(0.0, 0.0));
    GeometryCorner ai = new GeometryCorner("ai", Mesh.BPV_FF, new IPoint3d(0.05 * b1, 0.0));

    GeometryCorner bi = new GeometryCorner("bi", Mesh.BPV_FF, new IPoint3d(0.95 * b1, 0.0));
    GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FF, new IPoint3d(b1, 0.0));

    GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(b1, h1));
    GeometryCorner ci = new GeometryCorner("ci", Mesh.BPV_FF, new IPoint3d(0.95 * b1, h1));

    GeometryCorner di = new GeometryCorner("di", Mesh.BPV_FF, new IPoint3d(0.05 * b1, h1));
    GeometryCorner d = new GeometryCorner("d", Mesh.BPV_FF, new IPoint3d(0.0, h1));

    cornersGeometryI.add(a);
    cornersGeometryI.add(b);
    cornersGeometryI.add(c);
    cornersGeometryI.add(d);

    cornersGeometryI.add(ai);
    cornersGeometryI.add(bi);
    cornersGeometryI.add(ci);
    cornersGeometryI.add(di);

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeAAi = new GeometryLine("edgeAAi", Mesh.BPV_FF, a, ai, numberElementsHeight1, Shapes.LINEAR);
    GeometryEdge edgeAiBi = new GeometryLine("edgeAiBi", Mesh.BPV_FF, ai, bi, numberElementsBase1, Shapes.LINEAR);
    GeometryEdge edgeBiB = new GeometryLine("edgeBiB", Mesh.BPV_FF, bi, b, numberElementsHeight1, Shapes.LINEAR);

    GeometryEdge edgeBC = new GeometryLine("edgeBC", Mesh.BPV_FF, b, c, numberElementsHeight1, Shapes.LINEAR);

    GeometryEdge edgeCCi = new GeometryLine("edgeCCi", Mesh.BPV_FF, c, ci, numberElementsHeight1, Shapes.LINEAR);
    GeometryEdge edgeCiDi = new GeometryLine("edgeCiDi", Mesh.BPV_FF, ci, di, numberElementsBase1, Shapes.LINEAR);
    GeometryEdge edgeDiD = new GeometryLine("edgeDiD", Mesh.BPV_FF, di, d, numberElementsHeight1, Shapes.LINEAR);

    GeometryEdge edgeDA = new GeometryLine("edgeDA", Mesh.BPV_FF, d, a, numberElementsHeight1, Shapes.LINEAR);

    GeometryEdge internalEdgeAiDi = new GeometryLine("internalEdgeAiDi", Mesh.BPV_FF, ai, di, numberElementsHeight1,
        Shapes.LINEAR);
    GeometryEdge internalEdgeBiCi = new GeometryLine("internalEdgeBiCi", Mesh.BPV_FF, bi, ci, numberElementsHeight1,
        Shapes.LINEAR);

    edgesGeometryI.add(edgeAAi);
    edgesGeometryI.add(edgeAiBi);
    edgesGeometryI.add(edgeBiB);
    edgesGeometryI.add(edgeBC);
    edgesGeometryI.add(edgeCCi);
    edgesGeometryI.add(edgeCiDi);
    edgesGeometryI.add(edgeDiD);
    edgesGeometryI.add(edgeDA);

    edgesGeometryI.add(internalEdgeAiDi);
    edgesGeometryI.add(internalEdgeBiCi);

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface internalFaceAAiDiD = new GeometrySurface("internalFaceAAiDiD", Mesh.BPV_FF, edgeAAi,
        internalEdgeAiDi, edgeDiD, edgeDA, +1, +1, +1, +1);
    GeometrySurface internalFaceAiBiCiDi = new GeometrySurface("internalFaceAiBiCiDi", Mesh.BPV_FF, edgeAiBi,
        internalEdgeBiCi, edgeCiDi, internalEdgeAiDi, +1, +1, +1, -1);
    GeometrySurface internalFaceBiBCCi = new GeometrySurface("internalFaceBiBCCi", Mesh.BPV_FF, edgeBiB, edgeBC,
        edgeCCi, internalEdgeBiCi, +1, +1, +1, -1);

    surfacesGeometryI.add(internalFaceAAiDiD);
    surfacesGeometryI.add(internalFaceAiBiCiDi);
    surfacesGeometryI.add(internalFaceBiBCCi);

    FemMesh boundaryI = new FemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);

    femMesh.add(boundaryI);

  }

  @Override
  public void setUpLoadings(ArrayList<FemMesh> femMesh) {

    Model model = femMesh.get(0).getModel();

    // ------------------------------------

    double[] dLoad = new double[] { 0.0, -200 };
    FEMLoadings.applyConstantLoadOnEdge(dLoad, Geometry.getGeometryEdge("edgeDiD", femMesh.get(0).getEdgesGeometry()),
        model);

    // ------------------------------------

  }

  @Override
  public void setParticularBoundaryConditions(ArrayList<FemMesh> femMesh) {

    FemMesh boundaryI = femMesh.get(0);
    Model model = boundaryI.getModel();

    FemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(0.0, h1 * 0.5), Mesh.BPV_TT);
    FemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(b1, h1 * 0.5), Mesh.BPV_FT);

  }

}
