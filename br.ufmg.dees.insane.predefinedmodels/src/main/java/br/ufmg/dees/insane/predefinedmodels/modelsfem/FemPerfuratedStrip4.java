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
import br.ufmg.dees.insane.materialmedia.material.ElastoPlasticMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.HardeningLawLinear;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCircle;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.loadings.BemLoadings;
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
 * FemPerfuratedStrip4 class.
 **/
public class FemPerfuratedStrip4 extends FemModelInstance {

  private static double a = 1.0;

  private static double dE = 70000.0;
  private static double dNu = 0.2;

  private static Double halfbase = 10.0 * a;
  private static Double halfheight = 18.0 * a;
  private static Double radius = 5.0 * a;
  
  private static double[] matVonParams0 = new double[] { 243.0, +0.032 * dE };
  
  private static Double[] dispCtrlParameters = new Double[] { 5., 2., 0.051 };

  private static int numberElementsSemiCircle = 2;
  private static int numberElementsBase = 1;
  private static int numberElementsHalfHeightRight = 1;
  private static int numberElementsHalfHeightLeft = 1;

  @Override
  public void setModelIdentification(Model model) {

    model.setLabel(model.getLabel() + "_" + "b" + halfbase.intValue() + "h" + halfheight.intValue() + "r" + radius.intValue());

    setFactorLessCode("" + numberElementsSemiCircle + numberElementsBase + numberElementsHalfHeightRight + numberElementsHalfHeightLeft);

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

    if (Solver.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
      
//      MaterialSelector.setLinearVonMises(model, 0, dE, dNu, matVonParams0);
//      return true;
      
      model.getMaterialsList().get(0).setMaterialValues(ElastoPlasticMaterial.ELASTICITY, dE);
      model.getMaterialsList().get(0).setMaterialValues(ElastoPlasticMaterial.POISSON, dNu);
      model.getMaterialsList().get(0).setMaterialValues(ElastoPlasticMaterial.YIELDING, 243.0);
      model.getMaterialsList().get(0).setMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS, 0.032 * dE);

      HardeningLawLinear vlinear = new HardeningLawLinear();
      vlinear.setInelaticModulus(0.032 * dE);
      ((ElastoPlasticMaterial) model.getMaterialsList().get(0)).setInelasticLaw(vlinear);

      return true;
    }

    return false;

  }

  @Override
  public void setUpGeometryAndDiscretizationParameters(Model model, ArrayList<FemMesh> femMesh, Integer discretizationFactor) {

    if (halfheight > halfbase && numberElementsSemiCircle >= 2 && numberElementsSemiCircle % 2 == 0) {

      IPoint3d center = new IPoint3d(0.0, 0.0);

      ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

      GeometryCorner a = new GeometryCorner("a", Mesh.BPV_FT, new IPoint3d(radius, 0.0));
      GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FT, new IPoint3d(halfbase, 0.0));
      GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(halfbase, halfbase));
      GeometryCorner d = new GeometryCorner("d", Mesh.BPV_FF, new IPoint3d(halfbase, halfheight));
      GeometryCorner e = new GeometryCorner("e", Mesh.BPV_TF, new IPoint3d(0.0, halfheight));
      GeometryCorner f = new GeometryCorner("f", Mesh.BPV_TF, new IPoint3d(0.0, halfbase));
      GeometryCorner g = new GeometryCorner("g", Mesh.BPV_TF, new IPoint3d(0.0, radius));
      GeometryCorner h = new GeometryCorner("h", Mesh.BPV_FF, new IPoint3d(radius * Math.cos(Math.PI / 4.0), radius * Math.sin(Math.PI / 4.0)));

      cornersGeometryI.add(a);
      cornersGeometryI.add(b);
      cornersGeometryI.add(c);
      cornersGeometryI.add(d);
      cornersGeometryI.add(e);
      cornersGeometryI.add(f);
      cornersGeometryI.add(g);
      cornersGeometryI.add(h);

      ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

      GeometryEdge edgeAb = new GeometryLine("edgeAB", Mesh.BPV_FT, a, b, numberElementsBase, Shapes.LINEAR);
      GeometryEdge edgeBc = new GeometryLine("edgeBC", Mesh.BPV_FF, b, c, numberElementsSemiCircle / 2, Shapes.LINEAR);
      GeometryEdge edgeCd = new GeometryLine("edgeCD", Mesh.BPV_FF, c, d, numberElementsHalfHeightRight, Shapes.LINEAR);
      GeometryEdge edgeDe = new GeometryLine("edgeDE", Mesh.BPV_FF, d, e, numberElementsSemiCircle / 2, Shapes.LINEAR);
      GeometryEdge edgeEf = new GeometryLine("edgeEF", Mesh.BPV_TF, e, f, numberElementsHalfHeightLeft, Shapes.LINEAR);
      GeometryEdge edgeFg = new GeometryLine("edgeFG", Mesh.BPV_TF, f, g, numberElementsBase, Shapes.LINEAR);
      GeometryEdge edgeGh = new GeometryCircle("edgeGH", Mesh.BPV_FF, g, h, radius, center, Math.PI / 2.0, Math.PI / 4.0, numberElementsSemiCircle / 2, Shapes.LINEAR);
      GeometryEdge edgeHa = new GeometryCircle("edgeHA", Mesh.BPV_FF, h, a, radius, center, Math.PI / 4.0, 0.0, numberElementsSemiCircle / 2, Shapes.LINEAR);

      GeometryEdge internalEdgeCf = new GeometryLine("edgeCF", Mesh.BPV_FF, c, f, numberElementsSemiCircle / 2, Shapes.LINEAR);
      GeometryEdge internalEdgeCh = new GeometryLine("edgeCH", Mesh.BPV_FF, c, h, numberElementsBase, Shapes.LINEAR);

      edgesGeometryI.add(edgeAb);
      edgesGeometryI.add(edgeBc);
      edgesGeometryI.add(edgeCd);
      edgesGeometryI.add(edgeDe);
      edgesGeometryI.add(edgeEf);
      edgesGeometryI.add(edgeFg);
      edgesGeometryI.add(edgeGh);
      edgesGeometryI.add(edgeHa);

      edgesGeometryI.add(internalEdgeCf);
      edgesGeometryI.add(internalEdgeCh);

      ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

      GeometrySurface internalFaceHabc = new GeometrySurface("faceHABC", Mesh.BPV_FF, edgeHa, edgeAb, edgeBc, internalEdgeCh, +1, +1, +1, +1);
      GeometrySurface internalFaceCdef = new GeometrySurface("faceCDEF", Mesh.BPV_FF, edgeCd, edgeDe, edgeEf, internalEdgeCf, +1, +1, +1, -1);
      GeometrySurface internalFaceCfgh = new GeometrySurface("faceCFGH", Mesh.BPV_FF, internalEdgeCf, edgeFg, edgeGh, internalEdgeCh, +1, +1, +1, -1);

      surfacesGeometryI.add(internalFaceHabc);
      surfacesGeometryI.add(internalFaceCdef);
      surfacesGeometryI.add(internalFaceCfgh);

      FemMesh boundaryI = new FemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);

      femMesh.add(boundaryI);

    }

  }

  @Override
  public void setUpLoadings(ArrayList<FemMesh> femMesh) {

    Model model = femMesh.get(0).getModel();

    // ------------------------------------

    double[] dLoad1 = new double[] { 0.0, 0.47 * 243.0 };
    FemLoadings.applyConstantLoadOnEdge(dLoad1, Geometry.getGeometryEdge("edgeDE", femMesh.get(0).getEdgesGeometry()), model);


    // ------------------------------------
  
  }
  
  @Override
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

    if (Solver.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
      IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(solution, dispCtrlParameters);
      return true;
    }

    return false;

  }

}