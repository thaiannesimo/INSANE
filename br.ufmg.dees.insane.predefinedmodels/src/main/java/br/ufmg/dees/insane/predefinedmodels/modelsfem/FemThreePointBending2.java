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
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCircle;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.loadings.FemLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshingfem.FemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingfem.FemMesh2D;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**
 * FemThreePointBending2 class.
 **/
public class FemThreePointBending2 extends FemModelInstance {

  private static double a = 1.0;

  private static double dE = 70000.0;
  private static double dNu = 0.2;

  private static Double b1 = 30.0 * a;
  private static Double h1 = 5.0 * a;
  private static Double r = 2.0 * a;
  private static Double h2 = 3.0 * a;

  private static int numberElementsBase1 = 1;
  private static int numberElementsBase2 = 2;
  private static int numberElementsBase3 = 3;
  private static int numberElementsHeight1 = 2;
  private static int numberElementsEighthCircle = 3;

  @Override
  public void setModelIdentification(Model model) {

    model.setLabel(model.getLabel() + "_" + "b" + b1.intValue() + "h" + h1.intValue() + r.intValue() + h2.intValue() + "r" + r.intValue());

    setFactorLessCode("" + numberElementsBase1 + numberElementsBase2 + numberElementsBase3 + numberElementsHeight1 + numberElementsEighthCircle);

  }

  @Override
  public void setUpModelParameters(Model model) {

    model.setGlobalAnalysisModel(new PlaneStress());
    model.setLabel(this.getClass().getSimpleName());

  }

  @Override
  public boolean setUpMaterialParameters(Model model) {

    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
      model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
      return true;
    }

    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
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

    double halfb1 = 0.5 * (b1 - h2 - r);
    double halfb2 = 1.0 * (b1 - h2 - r);
    double halfb3 = b1 - r;
    double height = h1 + r + h2;

    IPoint3d center = new IPoint3d(b1, h1);

    double fx = b1 + r * Math.cos((3.0 * Math.PI) / 4.0);
    double fy = h1 + r * Math.sin((3.0 * Math.PI) / 4.0);

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner a = new GeometryCorner("a", Mesh.BPV_FT, new IPoint3d(0.0, 0.0));
    GeometryCorner b = new GeometryCorner("b", Mesh.BPV_FF, new IPoint3d(halfb1, 0.0));
    GeometryCorner c = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(halfb2, 0.0));
    GeometryCorner d = new GeometryCorner("d", Mesh.BPV_FF, new IPoint3d(halfb3, 0.0));
    GeometryCorner e = new GeometryCorner("e", Mesh.BPV_FF, new IPoint3d(halfb3, h1));
    GeometryCorner f = new GeometryCorner("f", Mesh.BPV_FF, new IPoint3d(fx, fy));
    GeometryCorner g = new GeometryCorner("g", Mesh.BPV_TF, new IPoint3d(b1, h1 + r));
    GeometryCorner h = new GeometryCorner("h", Mesh.BPV_TF, new IPoint3d(b1, height));
    GeometryCorner i = new GeometryCorner("i", Mesh.BPV_FF, new IPoint3d(halfb2, height));
    GeometryCorner j = new GeometryCorner("j", Mesh.BPV_FF, new IPoint3d(halfb1, height));
    GeometryCorner k = new GeometryCorner("k", Mesh.BPV_FF, new IPoint3d(0.0, height));
    GeometryCorner l = new GeometryCorner("l", Mesh.BPV_FF, new IPoint3d(0.0, h1));

    GeometryCorner m = new GeometryCorner("m", Mesh.BPV_FF, new IPoint3d(halfb1, h1));
    GeometryCorner n = new GeometryCorner("n", Mesh.BPV_FF, new IPoint3d(halfb2, h1));

    cornersGeometryI.add(a);
    cornersGeometryI.add(b);
    cornersGeometryI.add(c);
    cornersGeometryI.add(d);
    cornersGeometryI.add(e);
    cornersGeometryI.add(f);
    cornersGeometryI.add(g);
    cornersGeometryI.add(h);
    cornersGeometryI.add(i);
    cornersGeometryI.add(j);
    cornersGeometryI.add(k);
    cornersGeometryI.add(l);

    cornersGeometryI.add(m);
    cornersGeometryI.add(n);

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeAb = new GeometryLine("edgeAB", Mesh.BPV_FF, a, b, numberElementsBase1, Shapes.LINEAR);
    GeometryEdge edgeBc = new GeometryLine("edgeBC", Mesh.BPV_FF, b, c, numberElementsBase2, Shapes.LINEAR);
    GeometryEdge edgeCd = new GeometryLine("edgeCD", Mesh.BPV_FF, c, d, numberElementsBase3, Shapes.LINEAR);
    GeometryEdge edgeDe = new GeometryLine("edgeDE", Mesh.BPV_FF, d, e, numberElementsHeight1, Shapes.LINEAR);
    GeometryEdge edgeEf = new GeometryCircle("edgeEF", Mesh.BPV_FF, e, f, r, center, Math.PI, (3.0 * Math.PI) / 4.0, numberElementsEighthCircle, Shapes.LINEAR);
    GeometryEdge edgeFg = new GeometryCircle("edgeFG", Mesh.BPV_FF, f, g, r, center, (3.0 * Math.PI) / 4.0, Math.PI / 2.0, numberElementsEighthCircle, Shapes.LINEAR);
    GeometryEdge edgeGh = new GeometryLine("edgeGH", Mesh.BPV_TF, g, h, numberElementsBase3, Shapes.LINEAR);
    GeometryEdge edgeHi = new GeometryLine("edgeHI", Mesh.BPV_FF, h, i, numberElementsEighthCircle, Shapes.LINEAR);
    GeometryEdge edgeIj = new GeometryLine("edgeIJ", Mesh.BPV_FF, i, j, numberElementsBase2, Shapes.LINEAR);
    GeometryEdge edgeJk = new GeometryLine("edgeJK", Mesh.BPV_FF, j, k, numberElementsBase1, Shapes.LINEAR);
    GeometryEdge edgeKl = new GeometryLine("edgeKL", Mesh.BPV_FF, k, l, numberElementsEighthCircle, Shapes.LINEAR);
    GeometryEdge edgeLa = new GeometryLine("edgeLA", Mesh.BPV_FF, l, a, numberElementsHeight1, Shapes.LINEAR);

    GeometryEdge internalEdgeBm = new GeometryLine("internalEdgeBM", Mesh.BPV_FF, b, m, numberElementsHeight1, Shapes.LINEAR);
    GeometryEdge internalEdgeMj = new GeometryLine("internalEdgeMJ", Mesh.BPV_FF, m, j, numberElementsEighthCircle, Shapes.LINEAR);
    GeometryEdge internalEdgeCn = new GeometryLine("internalEdgeCN", Mesh.BPV_FF, c, n, numberElementsHeight1, Shapes.LINEAR);
    GeometryEdge internalEdgeNi = new GeometryLine("internalEdgeNI", Mesh.BPV_FF, n, i, numberElementsEighthCircle, Shapes.LINEAR);
    GeometryEdge internalEdgeLm = new GeometryLine("internalEdgeLM", Mesh.BPV_FF, l, m, numberElementsBase1, Shapes.LINEAR);
    GeometryEdge internalEdgeMn = new GeometryLine("internalEdgeMN", Mesh.BPV_FF, m, n, numberElementsBase2, Shapes.LINEAR);
    GeometryEdge internalEdgeNe = new GeometryLine("internalEdgeNE", Mesh.BPV_FF, n, e, numberElementsBase3, Shapes.LINEAR);
    GeometryEdge internalEdgeIf = new GeometryLine("internalEdgeIF", Mesh.BPV_FF, i, f, numberElementsBase3, Shapes.LINEAR);

    edgesGeometryI.add(edgeAb);
    edgesGeometryI.add(edgeBc);
    edgesGeometryI.add(edgeCd);
    edgesGeometryI.add(edgeDe);
    edgesGeometryI.add(edgeEf);
    edgesGeometryI.add(edgeFg);
    edgesGeometryI.add(edgeGh);
    edgesGeometryI.add(edgeHi);
    edgesGeometryI.add(edgeIj);
    edgesGeometryI.add(edgeJk);
    edgesGeometryI.add(edgeKl);
    edgesGeometryI.add(edgeLa);

    edgesGeometryI.add(internalEdgeBm);
    edgesGeometryI.add(internalEdgeMj);
    edgesGeometryI.add(internalEdgeCn);
    edgesGeometryI.add(internalEdgeNi);
    edgesGeometryI.add(internalEdgeLm);
    edgesGeometryI.add(internalEdgeMn);
    edgesGeometryI.add(internalEdgeNe);
    edgesGeometryI.add(internalEdgeIf);

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface internalFaceAbml = new GeometrySurface("internalFaceABML", Mesh.BPV_FF, edgeAb, internalEdgeBm, internalEdgeLm, edgeLa, +1, +1, -1, +1);
    GeometrySurface internalFaceBcnm = new GeometrySurface("internalFaceBCNM", Mesh.BPV_FF, edgeBc, internalEdgeCn, internalEdgeMn, internalEdgeBm, +1, +1, -1, -1);
    GeometrySurface internalFaceCden = new GeometrySurface("internalFaceCDEN", Mesh.BPV_FF, edgeCd, edgeDe, internalEdgeNe, internalEdgeCn, +1, +1, -1, -1);
    GeometrySurface internalFaceLmjk = new GeometrySurface("internalFaceLMJK", Mesh.BPV_FF, edgeJk, edgeKl, internalEdgeLm, internalEdgeMj, +1, +1, +1, +1);
    GeometrySurface internalFaceMnij = new GeometrySurface("internalFaceMNIJ", Mesh.BPV_FF, edgeIj, internalEdgeMj, internalEdgeMn, internalEdgeNi, +1, -1, +1, +1);
    GeometrySurface internalFaceNefi = new GeometrySurface("internalFaceNEFI", Mesh.BPV_FF, edgeEf, internalEdgeIf, internalEdgeNi, internalEdgeNe, +1, -1, -1, +1);
    GeometrySurface internalFaceFghi = new GeometrySurface("internalFaceFGHI", Mesh.BPV_FF, edgeFg, edgeGh, edgeHi, internalEdgeIf, +1, +1, +1, +1);

    surfacesGeometryI.add(internalFaceAbml);
    surfacesGeometryI.add(internalFaceBcnm);
    surfacesGeometryI.add(internalFaceCden);
    surfacesGeometryI.add(internalFaceLmjk);
    surfacesGeometryI.add(internalFaceMnij);
    surfacesGeometryI.add(internalFaceNefi);
    surfacesGeometryI.add(internalFaceFghi);

    FemMesh boundaryI = new FemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);

    femMesh.add(boundaryI);

  }

  @Override
  public void setUpLoadings(ArrayList<FemMesh> femMesh) {

    Model model = femMesh.get(0).getModel();

    // ------------------------------------

    double[] dLoad = new double[] { 0.0, -0.02 };
    FemLoadings.applyConstantLoadOnEdge(dLoad, Geometry.getGeometryEdge("edgeHI", femMesh.get(0).getEdgesGeometry()), model);
    FemLoadings.applyConstantLoadOnEdge(dLoad, Geometry.getGeometryEdge("edgeIJ", femMesh.get(0).getEdgesGeometry()), model);
    FemLoadings.applyConstantLoadOnEdge(dLoad, Geometry.getGeometryEdge("edgeJK", femMesh.get(0).getEdgesGeometry()), model);

    // ------------------------------------

  }

}