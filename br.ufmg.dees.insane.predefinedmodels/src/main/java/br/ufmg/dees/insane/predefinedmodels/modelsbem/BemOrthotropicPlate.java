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
import br.ufmg.dees.insane.fundamentalsolution.Orthotropic2D;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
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
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**
 * A class representing an orthotropic plate.
 */
public class BemOrthotropicPlate extends BemModelInstance {

  private static double dE1 = 2.0;
  private static double dE2 = 0.5 * dE1;
  private static double dNu12 = 0.2;
  private static double dG12 = dE1 / (2.0 * (1.0 + dNu12));

  private static Double l = 1.0;

  private static double q = 1.0;

  private static int numberElements = 1;

  @Override
  public void setModelIdentification(BemModel model) {
    model.setLabel(model.getLabel() + "_" + "l" + l.intValue());
  }

  @Override
  public void setUpModelParameters(BemModel model) {

    BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
    pd.setFundamentalSolution(new Orthotropic2D());
    model.setGlobalAnalysisModel(new BemPlaneStress());

    model.setLabel(this.getClass().getSimpleName());

  }

  @Override
  public boolean setUpMaterialParameters(BemModel model) {

    if (Solver.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      MaterialSelector.setLinearElastic(model, 0, dE1, dNu12);
      return true;
    }
    if (Solver.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ORTHOTROPIC)) {
      MaterialSelector.setLinearElasticOrthotropic(model, 0, dE1, dE2, dNu12, dG12);
      return true;
    }

    return false;

  }

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner ca = new GeometryCorner("a", Mesh.BPV_TT, new IPoint3d(0.0, 0.0));
    GeometryCorner cb = new GeometryCorner("b", Mesh.BPV_FT, new IPoint3d(l, 0.0));
    GeometryCorner cc = new GeometryCorner("c", Mesh.BPV_FF, new IPoint3d(l, l));
    GeometryCorner cd = new GeometryCorner("d", Mesh.BPV_TF, new IPoint3d(0.0, l));


    cornersGeometryI.add(ca);
    cornersGeometryI.add(cb);
    cornersGeometryI.add(cc);
    cornersGeometryI.add(cd);


    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge eab = new GeometryLine("eab", Mesh.BPV_FT, ca, cb, numberElements, Shapes.LINEAR);
    GeometryEdge ebc = new GeometryLine("ebc", Mesh.BPV_FF, cb, cc, numberElements, Shapes.LINEAR);
    GeometryEdge ecd = new GeometryLine("ecd", Mesh.BPV_FF, cc, cd, numberElements, Shapes.LINEAR);
    GeometryEdge eda = new GeometryLine("eda", Mesh.BPV_TF, cd, ca, numberElements, Shapes.LINEAR);


    edgesGeometryI.add(eab);
    edgesGeometryI.add(ebc);
    edgesGeometryI.add(ecd);
    edgesGeometryI.add(eda);


    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface surfA = new GeometrySurface("surfA", eab, ebc, ecd, eda, +1, +1, +1, +1);

    surfacesGeometryI.add(surfA);

    BemMesh boundaryI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI,
          surfacesGeometryI);

    // ------------------------------------

    bemMesh.add(boundaryI);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometryEdge> boundaryGeometry = bemMesh.get(0).getEdgesGeometry();

    // ------------------------------------

    double[] dload1 = new double[] { q, 0.0 };
    BemLoadings.applyConstantLoad(dload1, Geometry.getGeometryEdge("ebc", boundaryGeometry), model);

    // ------------------------------------

  }

}
