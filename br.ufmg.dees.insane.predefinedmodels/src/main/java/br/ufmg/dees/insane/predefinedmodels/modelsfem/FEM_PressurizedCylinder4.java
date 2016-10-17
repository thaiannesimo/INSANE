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

import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.materialMedia.material.ElastoPlasticMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.inelasticlaw.HardeningLawLinear;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCircle;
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
public class FEM_PressurizedCylinder4 extends FEMModelInstance {

  private static double dE = 120000.0;
  private static double dNu = 0.3;

  // ----------------------------------------------

  private static Double innerRadius = 100.0;
  private static Double outerRadius = 200.0;

  // ----------------------------------------------

  private static int nunFactorlessElementsR = 1;
  private static int nunFactorlessElementsT = 2;

  // ----------------------------------------------

  @Override
  public void setModelIdentification(Model model) {

    model.setLabel(model.getLabel() + "_" + "r" + innerRadius.intValue() + "r" + outerRadius.intValue());

    setFactorLessCode("" + nunFactorlessElementsR + nunFactorlessElementsT);

  }

  @Override
  public void setUpModelParameters(Model model) {

    model.setGlobalAnalysisModel(new PlaneStrain());

    model.setLabel(this.getClass().getSimpleName());

  }

  @Override
  public boolean setUpMaterialParameters(Model model) {

    if (Solver.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
      model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
      return true;
    }

    if (Solver.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
      model.getMaterialsList().get(0).setMaterialValues(ElastoPlasticMaterial.ELASTICITY, dE);
      model.getMaterialsList().get(0).setMaterialValues(ElastoPlasticMaterial.POISSON, dNu);
      model.getMaterialsList().get(0).setMaterialValues(ElastoPlasticMaterial.YIELDING, 240);

      HardeningLawLinear vlinear = new HardeningLawLinear();
      vlinear.setInelaticModulus(1E-8 * dE);
      ((ElastoPlasticMaterial) model.getMaterialsList().get(0)).setInelasticLaw(vlinear);

      return true;
    }

    return false;

  }

  @Override
  public void setUpGeometryAndDiscretizationParameters(Model model, ArrayList<FemMesh> femMesh,
      Integer discretizationFactor) {

    // ------------------------------------

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    IPoint3d center = new IPoint3d(0.0, 0.0);

    GeometryCorner a = new GeometryCorner("a", Mesh.BPV_FT, new IPoint3d(innerRadius, 0.0));
    GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FT, new IPoint3d(outerRadius, 0.0));
    GeometryCorner c = new GeometryCorner("c", Mesh.BPV_TF, new IPoint3d(0.0, outerRadius));
    GeometryCorner d = new GeometryCorner("d", Mesh.BPV_TF, new IPoint3d(0.0, innerRadius));

    cornersGeometryI.add(a);
    cornersGeometryI.add(b);
    cornersGeometryI.add(c);
    cornersGeometryI.add(d);

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeAB = new GeometryLine("edgeAB", Mesh.BPV_FT, a, b, nunFactorlessElementsR, Shapes.LINEAR);
    GeometryEdge edgeBC = new GeometryCircle("edgeBC", Mesh.BPV_FF, b, c, outerRadius, center, 0.0, Math.PI / 2.0,
        nunFactorlessElementsT, Shapes.QUADRATIC);
    GeometryEdge edgeCD = new GeometryLine("edgeCD", Mesh.BPV_TF, c, d, nunFactorlessElementsR, Shapes.LINEAR);
    GeometryEdge edgeDA = new GeometryCircle("edgeDE", Mesh.BPV_FF, d, a, innerRadius, center, Math.PI / 2.0, 0.0,
        nunFactorlessElementsT, Shapes.QUADRATIC);

    edgesGeometryI.add(edgeAB);
    edgesGeometryI.add(edgeBC);
    edgesGeometryI.add(edgeCD);
    edgesGeometryI.add(edgeDA);

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface internalFaceABCD = new GeometrySurface("internalFaceABCD", Mesh.BPV_FF, edgeBC, edgeCD, edgeDA,
        edgeAB, +1, +1, +1, +1);

    surfacesGeometryI.add(internalFaceABCD);

    FemMesh boundaryI = new FemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);

    femMesh.add(boundaryI);

  }

  @Override
  public void setUpLoadings(ArrayList<FemMesh> femMesh) {

    Model model = femMesh.get(0).getModel();

    // ------------------------------------

    double[] dLoad1 = new double[] { 0.0, -181.5 };
    FEMLoadings.applyConstantLoadOnEdgeLocalSystem(dLoad1,
        Geometry.getGeometryEdge("edgeDE", femMesh.get(0).getEdgesGeometry()), model);

    // ------------------------------------

  }

}
