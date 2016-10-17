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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.BemPlaneStress;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin2DPlaneStress;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.degeneration.BEMDegenerationForCSDA;
import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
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
import br.ufmg.dees.insane.predefinedmodels.loadings.BEMLoadings;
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

/**  */
public class BEM_TwoNotchedStrip2 extends BEMModelInstance {

  private static double dE = 31000.0;
  private static double dNu = 0.2;

  private static double ft = 3.0;
  private static double gf = 0.08;

  private static Double length = 60.0;
  private static Double height = 120.0;
  private static double notchWidth = 2.0;
  private static double notchLength = 10.0;
  private static double notchDist = 15.0;

  private static double q = 1000.0;

  private static Double[] dispCtrlParameters = new Double[] { 3., 2., 0.04 };

  private static double[] matVonParams0 = new double[] { 1e10, -0.10 * dE };

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

  @Override
  public void setUpGeometryAndDiscretizationParameters(BemModel model, ArrayList<BemMesh> bemMesh,
      Integer discretizationFactor) {

    // Instantiating geometry corners:

    ArrayList<GeometryCorner> cornersGeometryI = new ArrayList<GeometryCorner>();

    GeometryCorner c1 = new GeometryCorner("c1", Mesh.BPV_TT, new IPoint3d(0.0, 0.0));
    cornersGeometryI.add(c1);
    GeometryCorner c2 = new GeometryCorner("c2", Mesh.BPV_TT, new IPoint3d(length, 0.0));
    cornersGeometryI.add(c2);
    GeometryCorner c3 = new GeometryCorner("c3", Mesh.BPV_FF, new IPoint3d(length, height));
    cornersGeometryI.add(c3);
    GeometryCorner c4 = new GeometryCorner("c4", Mesh.BPV_FF, new IPoint3d(0.0, height));
    cornersGeometryI.add(c4);

    GeometryCorner c5 = new GeometryCorner("c5", Mesh.BPV_TT, new IPoint3d(notchLength, 0.0));
    cornersGeometryI.add(c5);
    GeometryCorner c6 = new GeometryCorner("c6", Mesh.BPV_TT, new IPoint3d(length - notchLength, 0.0));
    cornersGeometryI.add(c6);
    GeometryCorner c7 = new GeometryCorner("c7", Mesh.BPV_FF, new IPoint3d(length - notchLength, height));
    cornersGeometryI.add(c7);
    GeometryCorner c8 = new GeometryCorner("c8", Mesh.BPV_FF, new IPoint3d(notchLength, height));
    cornersGeometryI.add(c8);

    GeometryCorner c9 = new GeometryCorner("c9", Mesh.BPV_FF,
        new IPoint3d(0.0, 0.5 * (height - notchDist - notchWidth)));
    cornersGeometryI.add(c9);
    GeometryCorner c10 = new GeometryCorner("c10", Mesh.BPV_FF,
        new IPoint3d(0.0, 0.5 * (height - notchDist + notchWidth)));
    cornersGeometryI.add(c10);
    GeometryCorner c11 = new GeometryCorner("c11", Mesh.BPV_FF,
        new IPoint3d(0.0, 0.5 * (height + notchDist - notchWidth)));
    cornersGeometryI.add(c11);
    GeometryCorner c12 = new GeometryCorner("c12", Mesh.BPV_FF,
        new IPoint3d(0.0, 0.5 * (height + notchDist + notchWidth)));
    cornersGeometryI.add(c12);

    GeometryCorner c13 = new GeometryCorner("c13", Mesh.BPV_FF,
        new IPoint3d(notchLength, 0.5 * (height - notchDist - notchWidth)));
    cornersGeometryI.add(c13);
    GeometryCorner c14 = new GeometryCorner("c14", Mesh.BPV_FF,
        new IPoint3d(notchLength, 0.5 * (height - notchDist + notchWidth)));
    cornersGeometryI.add(c14);
    GeometryCorner c15 = new GeometryCorner("c15", new IPoint3d(notchLength, 0.5 * (height + notchDist - notchWidth)));
    cornersGeometryI.add(c15);
    GeometryCorner c16 = new GeometryCorner("c16", new IPoint3d(notchLength, 0.5 * (height + notchDist + notchWidth)));
    cornersGeometryI.add(c16);

    GeometryCorner c17 = new GeometryCorner("c17",
        new IPoint3d(length - notchLength, 0.5 * (height - notchDist - notchWidth)));
    cornersGeometryI.add(c17);
    GeometryCorner c18 = new GeometryCorner("c18",
        new IPoint3d(length - notchLength, 0.5 * (height - notchDist + notchWidth)));
    cornersGeometryI.add(c18);
    GeometryCorner c19 = new GeometryCorner("c19", Mesh.BPV_FF,
        new IPoint3d(length - notchLength, 0.5 * (height + notchDist - notchWidth)));
    cornersGeometryI.add(c19);
    GeometryCorner c20 = new GeometryCorner("c20", Mesh.BPV_FF,
        new IPoint3d(length - notchLength, 0.5 * (height + notchDist + notchWidth)));
    cornersGeometryI.add(c20);

    GeometryCorner c21 = new GeometryCorner("c21", Mesh.BPV_FF,
        new IPoint3d(length, 0.5 * (height - notchDist - notchWidth)));
    cornersGeometryI.add(c21);
    GeometryCorner c22 = new GeometryCorner("c22", Mesh.BPV_FF,
        new IPoint3d(length, 0.5 * (height - notchDist + notchWidth)));
    cornersGeometryI.add(c22);
    GeometryCorner c23 = new GeometryCorner("c23", Mesh.BPV_FF,
        new IPoint3d(length, 0.5 * (height + notchDist - notchWidth)));
    cornersGeometryI.add(c23);
    GeometryCorner c24 = new GeometryCorner("c24", Mesh.BPV_FF,
        new IPoint3d(length, 0.5 * (height + notchDist + notchWidth)));
    cornersGeometryI.add(c24);

    // Instantiating geometry edges:

    ArrayList<GeometryEdge> edgesGeometryI = new ArrayList<GeometryEdge>();

    GeometryEdge edgeC1C5 = new GeometryLine("edgeC1C5", Mesh.BPV_TT, c1, c5, (int) (notchLength / notchWidth),
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC1C5);
    GeometryEdge edgeC5C6 = new GeometryLine("edgeC5C6", Mesh.BPV_TT, c5, c6,
        (int) ((length - 2 * notchLength) / notchWidth), Shapes.LINEAR);
    edgesGeometryI.add(edgeC5C6);
    GeometryEdge edgeC6C2 = new GeometryLine("edgeC6C2", Mesh.BPV_TT, c6, c2, (int) (notchLength / notchWidth),
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC6C2);
    GeometryEdge edgeC2C21 = new GeometryLine("edgeC2C21", Mesh.BPV_FF, c2, c21,
        (int) (0.5 * (height - notchDist - notchWidth) / notchWidth), Shapes.LINEAR);
    edgesGeometryI.add(edgeC2C21);
    GeometryEdge edgeC21C22 = new GeometryLine("edgeC21C22", Mesh.BPV_FF, c21, c22, 1, Shapes.LINEAR);
    edgesGeometryI.add(edgeC21C22);
    GeometryEdge edgeC22C23 = new GeometryLine("edgeC22C22", Mesh.BPV_FF, c22, c23,
        (int) ((notchDist - notchWidth) / notchWidth), Shapes.LINEAR);
    edgesGeometryI.add(edgeC22C23);
    GeometryEdge edgeC23C24 = new GeometryLine("edgeC23C24", Mesh.BPV_FF, c23, c24, 1, Shapes.LINEAR);
    edgesGeometryI.add(edgeC23C24);
    GeometryEdge edgeC24C3 = new GeometryLine("edgeC24C3", Mesh.BPV_FF, c24, c3,
        (int) (0.5 * (height - notchDist - notchWidth) / notchWidth), Shapes.LINEAR);
    edgesGeometryI.add(edgeC24C3);
    GeometryEdge edgeC3C7 = new GeometryLine("edgeC3C7", Mesh.BPV_FF, c3, c7, (int) (notchLength / notchWidth),
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC3C7);
    GeometryEdge edgeC7C8 = new GeometryLine("edgeC7C8", Mesh.BPV_FF, c7, c8,
        (int) ((length - 2 * notchLength) / notchWidth), Shapes.LINEAR);
    edgesGeometryI.add(edgeC7C8);
    GeometryEdge edgeC8C4 = new GeometryLine("edgeC8C4", Mesh.BPV_FF, c8, c4, (int) (notchLength / notchWidth),
        Shapes.LINEAR);
    edgesGeometryI.add(edgeC8C4);
    GeometryEdge edgeC4C12 = new GeometryLine("edgeC4C12", Mesh.BPV_FF, c4, c12,
        (int) (0.5 * (height - notchDist - notchWidth) / notchWidth), Shapes.LINEAR);
    edgesGeometryI.add(edgeC4C12);
    GeometryEdge edgeC12C11 = new GeometryLine("edgeC12C11", Mesh.BPV_FF, c12, c11, 1, Shapes.LINEAR);
    edgesGeometryI.add(edgeC12C11);
    GeometryEdge edgeC11C10 = new GeometryLine("edgeC11C10", Mesh.BPV_FF, c11, c10,
        (int) ((notchDist - notchWidth) / notchWidth), Shapes.LINEAR);
    edgesGeometryI.add(edgeC11C10);
    GeometryEdge edgeC10C9 = new GeometryLine("edgeC10C9", Mesh.BPV_FF, c10, c9, 1, Shapes.LINEAR);
    edgesGeometryI.add(edgeC10C9);
    GeometryEdge edgeC9C1 = new GeometryLine("edgeC9C1", Mesh.BPV_FF, c9, c1,
        (int) (0.5 * (height - notchDist - notchWidth) / notchWidth), Shapes.LINEAR);
    edgesGeometryI.add(edgeC9C1);

    GeometryEdge iEdgeC9C13 = new GeometryLine("iEdgeC9C13", c9, c13, (int) (notchLength / notchWidth), Shapes.LINEAR);
    edgesGeometryI.add(iEdgeC9C13);
    GeometryEdge iEdgeC10C14 = new GeometryLine("iEdgeC10C14", c10, c14, (int) (notchLength / notchWidth),
        Shapes.LINEAR);
    edgesGeometryI.add(iEdgeC10C14);
    GeometryEdge iEdgeC11C15 = new GeometryLine("iEdgeC11C15", c11, c15, (int) (notchLength / notchWidth),
        Shapes.LINEAR);
    edgesGeometryI.add(iEdgeC11C15);
    GeometryEdge iEdgeC12C16 = new GeometryLine("iEdgeC12C16", c12, c16, (int) (notchLength / notchWidth),
        Shapes.LINEAR);
    edgesGeometryI.add(iEdgeC12C16);
    GeometryEdge iEdgeC5C13 = new GeometryLine("iEdgeC5C13", c5, c13,
        (int) (0.5 * (height - notchDist - notchWidth) / notchWidth), Shapes.LINEAR);
    edgesGeometryI.add(iEdgeC5C13);
    GeometryEdge iEdgeC13C14 = new GeometryLine("iEdgeC13C14", c13, c14, 1, Shapes.LINEAR);
    edgesGeometryI.add(iEdgeC13C14);
    GeometryEdge iEdgeC14C15 = new GeometryLine("iEdgeC14C15", c14, c15, (int) ((notchDist - notchWidth) / notchWidth),
        Shapes.LINEAR);
    edgesGeometryI.add(iEdgeC14C15);
    GeometryEdge iEdgeC15C16 = new GeometryLine("iEdgeC15C16", c15, c16, 1, Shapes.LINEAR);
    edgesGeometryI.add(iEdgeC15C16);
    GeometryEdge iEdgeC16C8 = new GeometryLine("iEdgeC16C8", c16, c8,
        (int) (0.5 * (height - notchDist - notchWidth) / notchWidth), Shapes.LINEAR);
    edgesGeometryI.add(iEdgeC16C8);
    GeometryEdge iEdgeC13C17 = new GeometryLine("iEdgeC13C17", c13, c17,
        (int) ((length - 2 * notchLength) / notchWidth), Shapes.LINEAR);
    edgesGeometryI.add(iEdgeC13C17);
    GeometryEdge iEdgeC14C18 = new GeometryLine("iEdgeC14C18", c14, c18,
        (int) ((length - 2 * notchLength) / notchWidth), Shapes.LINEAR);
    edgesGeometryI.add(iEdgeC14C18);
    GeometryEdge iEdgeC15C19 = new GeometryLine("iEdgeC15C19", c15, c19,
        (int) ((length - 2 * notchLength) / notchWidth), Shapes.LINEAR);
    edgesGeometryI.add(iEdgeC15C19);
    GeometryEdge iEdgeC16C20 = new GeometryLine("iEdgeC16C20", c16, c20,
        (int) ((length - 2 * notchLength) / notchWidth), Shapes.LINEAR);
    edgesGeometryI.add(iEdgeC16C20);
    GeometryEdge iEdgeC6C17 = new GeometryLine("iEdgeC6C17", c6, c17,
        (int) (0.5 * (height - notchDist - notchWidth) / notchWidth), Shapes.LINEAR);
    edgesGeometryI.add(iEdgeC6C17);
    GeometryEdge iEdgeC17C18 = new GeometryLine("iEdgeC17C18", c17, c18, 1, Shapes.LINEAR);
    edgesGeometryI.add(iEdgeC17C18);
    GeometryEdge iEdgeC18C19 = new GeometryLine("iEdgeC18C19", c18, c19, (int) ((notchDist - notchWidth) / notchWidth),
        Shapes.LINEAR);
    edgesGeometryI.add(iEdgeC18C19);
    GeometryEdge iEdgeC19C20 = new GeometryLine("iEdgeC19C20", c19, c20, 1, Shapes.LINEAR);
    edgesGeometryI.add(iEdgeC19C20);
    GeometryEdge iEdgeC20C7 = new GeometryLine("iEdgeC20C7", c20, c7,
        (int) (0.5 * (height - notchDist - notchWidth) / notchWidth), Shapes.LINEAR);
    edgesGeometryI.add(iEdgeC20C7);
    GeometryEdge iEdgeC17C21 = new GeometryLine("iEdgeC17C21", c17, c21, (int) (notchLength / notchWidth),
        Shapes.LINEAR);
    edgesGeometryI.add(iEdgeC17C21);
    GeometryEdge iEdgeC18C22 = new GeometryLine("iEdgeC18C22", c18, c22, (int) (notchLength / notchWidth),
        Shapes.LINEAR);
    edgesGeometryI.add(iEdgeC18C22);
    GeometryEdge iEdgeC19C23 = new GeometryLine("iEdgeC19C23", c19, c23, (int) (notchLength / notchWidth),
        Shapes.LINEAR);
    edgesGeometryI.add(iEdgeC19C23);
    GeometryEdge iEdgeC20C24 = new GeometryLine("iEdgeC20C24", c20, c24, (int) (notchLength / notchWidth),
        Shapes.LINEAR);
    edgesGeometryI.add(iEdgeC20C24);

    // Instantiating geometry surfaces:

    ArrayList<GeometrySurface> surfacesGeometryI = new ArrayList<GeometrySurface>();

    GeometrySurface iSurfaceA = new GeometrySurface("iSurfaceA", edgeC1C5, iEdgeC5C13, iEdgeC9C13, edgeC9C1, +1, +1, -1,
        +1);
    surfacesGeometryI.add(iSurfaceA);
    GeometrySurface iSurfaceB = new GeometrySurface("iSurfaceB", edgeC5C6, iEdgeC6C17, iEdgeC13C17, iEdgeC5C13, +1, +1,
        -1, -1);
    surfacesGeometryI.add(iSurfaceB);
    GeometrySurface iSurfaceC = new GeometrySurface("iSurfaceC", edgeC6C2, edgeC2C21, iEdgeC17C21, iEdgeC6C17, +1, +1,
        -1, -1);
    surfacesGeometryI.add(iSurfaceC);
    GeometrySurface iSurfaceD = new GeometrySurface("iSurfaceD", iEdgeC13C17, iEdgeC17C18, iEdgeC14C18, iEdgeC13C14, +1,
        +1, -1, -1);
    surfacesGeometryI.add(iSurfaceD);
    GeometrySurface iSurfaceE = new GeometrySurface("iSurfaceE", iEdgeC17C21, edgeC21C22, iEdgeC18C22, iEdgeC17C18, +1,
        +1, -1, -1);
    surfacesGeometryI.add(iSurfaceE);
    GeometrySurface iSurfaceF = new GeometrySurface("iSurfaceF", iEdgeC10C14, iEdgeC14C15, iEdgeC11C15, edgeC11C10, +1,
        +1, -1, +1);
    surfacesGeometryI.add(iSurfaceF);
    GeometrySurface iSurfaceG = new GeometrySurface("iSurfaceG", iEdgeC14C18, iEdgeC18C19, iEdgeC15C19, iEdgeC14C15, +1,
        +1, -1, -1);
    surfacesGeometryI.add(iSurfaceG);
    GeometrySurface iSurfaceH = new GeometrySurface("iSurfaceH", iEdgeC18C22, edgeC22C23, iEdgeC19C23, iEdgeC18C19, +1,
        +1, -1, -1);
    surfacesGeometryI.add(iSurfaceH);
    GeometrySurface iSurfaceI = new GeometrySurface("iSurfaceI", iEdgeC11C15, iEdgeC15C16, iEdgeC12C16, edgeC12C11, +1,
        +1, -1, +1);
    surfacesGeometryI.add(iSurfaceI);
    GeometrySurface iSurfaceJ = new GeometrySurface("iSurfaceJ", iEdgeC15C19, iEdgeC19C20, iEdgeC16C20, iEdgeC15C16, +1,
        +1, -1, -1);
    surfacesGeometryI.add(iSurfaceJ);
    GeometrySurface iSurfaceK = new GeometrySurface("iSurfaceK", iEdgeC12C16, iEdgeC16C8, edgeC8C4, edgeC4C12, +1, +1,
        +1, +1);
    surfacesGeometryI.add(iSurfaceK);
    GeometrySurface iSurfaceL = new GeometrySurface("iSurfaceL", iEdgeC16C20, iEdgeC20C7, edgeC7C8, iEdgeC16C8, +1, +1,
        +1, -1);
    surfacesGeometryI.add(iSurfaceL);
    GeometrySurface iSurfaceM = new GeometrySurface("iSurfaceM", iEdgeC20C24, edgeC24C3, edgeC3C7, iEdgeC20C7, +1, +1,
        +1, -1);
    surfacesGeometryI.add(iSurfaceM);
    GeometrySurface leftNotch = new GeometrySurface("leftNotch", iEdgeC9C13, iEdgeC13C14, iEdgeC10C14, edgeC10C9, +1,
        +1, -1, +1);
    surfacesGeometryI.add(leftNotch);
    GeometrySurface rightNotch = new GeometrySurface("rightNotch", iEdgeC19C23, edgeC23C24, iEdgeC20C24, iEdgeC19C20,
        +1, +1, -1, -1);
    surfacesGeometryI.add(rightNotch);

    // Instantiating geometry to mesh:

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometryI, edgesGeometryI, surfacesGeometryI);
    bemMesh.add(toMeshI);

  }

  @Override
  public void setUpLoadings(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();

    double[] dLoad = new double[] { 0.0, +q };

    BEMLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeC3C7", mesh.get(0).getEdgesGeometry()), model);
    BEMLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeC7C8", mesh.get(0).getEdgesGeometry()), model);
    BEMLoadings.applyConstantLoad(dLoad, Geometry.getGeometryEdge("edgeC8C4", mesh.get(0).getEdgesGeometry()), model);

  }

  @Override
  public void activateParticularCells(BemModel model) {

    double tol = notchWidth * 0.00001;

    double leftX = tol;
    double leftY1 = 0.5 * (height - notchDist - notchWidth) - tol;
    double leftY2 = 0.5 * (height - notchDist + notchWidth) + tol;

    double rightX = length - tol;
    double rightY1 = 0.5 * (height + notchDist - notchWidth) - tol;
    double rightY2 = 0.5 * (height + notchDist + notchWidth) + tol;

    for (int i = 0; i < model.getElementsList().size(); i++) {

      BemElement elem = (BemElement) model.getElementsList().get(i);

      if (elem.isInternal() && !elem.isActive()) {

        int countL = 0;
        int countR = 0;

        for (int j = 0; j < elem.getIncidence().size(); j++) {

          IPoint3d p = elem.getIncidence().get(j).getNode().getPoint();

          if (p.getX() < leftX && p.getY() > leftY1 && p.getY() < leftY2) {
            countL++;
          } else if (p.getX() > rightX && p.getY() > rightY1 && p.getY() < rightY2) {
            countR++;
          }
        }

        if (countL > 1 || countR > 1) {

          elem.setActive(true);
          for (int j = 0; j < elem.getIncidence().size(); j++) {
            ((BemNode) elem.getIncidence().get(j).getNode()).setActive(true);
          }

          if (elem instanceof BemElementWithEmbeddedDiscont) {

            if (countL > 1) {

              ArrayList<ElementNode> initDiscontEdge = new ArrayList<ElementNode>();
              initDiscontEdge.add(elem.getIncidence().get(elem.getIncidence().size() - 1));
              initDiscontEdge.add(elem.getIncidence().get(0));
              ((BemElementWithEmbeddedDiscont) elem).setGeomIncOfDiscontInitialEdge(initDiscontEdge);
              ((BemElementWithEmbeddedDiscont) elem).setInitDiscontPos(0.5);

            } else if (countR > 1) {

              ArrayList<ElementNode> initDiscontEdge = new ArrayList<ElementNode>();
              initDiscontEdge.add(elem.getIncidence().get(1));
              initDiscontEdge.add(elem.getIncidence().get(2));
              ((BemElementWithEmbeddedDiscont) elem).setGeomIncOfDiscontInitialEdge(initDiscontEdge);
              ((BemElementWithEmbeddedDiscont) elem).setInitDiscontPos(0.5);

            }

          }

        }

      }

    }

  }

  @Override
  public void setDifferentMaterialOnNodesDgn(BemModel model) {

    double tol = notchWidth * 0.00001;

    double leftX1 = 0.0 - tol;
    double leftX2 = notchLength + tol;
    double leftY1 = 0.5 * (height - notchDist - notchWidth) - tol;
    double leftY2 = 0.5 * (height - notchDist + notchWidth) + tol;

    double rightX1 = length - notchLength - tol;
    double rightX2 = length + tol;
    double rightY1 = 0.5 * (height + notchDist - notchWidth) - tol;
    double rightY2 = 0.5 * (height + notchDist + notchWidth) + tol;

    for (int i = 0; i < model.getNodesList().size(); i++) {

      BemNode bn = (BemNode) model.getNodesList().get(i);
      IPoint3d p = bn.getPoint();

      if ((p.getX() > leftX1 && p.getX() < leftX2 && p.getY() > leftY1 && p.getY() < leftY2)
          || (p.getX() > rightX1 && p.getX() < rightX2 && p.getY() > rightY1 && p.getY() < rightY2)) {

        if (model.getMaterialsList().get(1) != null) {

          AnalysisModel am = model.getGlobalAnalysisModel();
          Material mat = model.getMaterialsList().get(1);
          ConstitutiveModel cm = model.getConstitutiveModelsList().get(0);

          BEMDegenerationForCSDA dgn = new BEMDegenerationForCSDA();
          dgn.setOriginalLabel("BEMDegenerationForCSDA");
          Representation rep = new Representation(cm, am);
          dgn.setMaterial(mat);
          rep.setCartesianCoords(p);
          dgn.setRepresentation(rep);
          dgn.init(notchWidth * 0.0001);

          bn.setDgn(dgn);

        }

      }

    }

  }

  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "b" + length.intValue() + "h" + height.intValue());
    setFactorLessCode("");

  }

  @Override
  public void setUpModelParameters(BemModel model) {

    ((BemProblemDriver) model.getProblemDriver()).setFundamentalSolution(new Kelvin2DPlaneStress());
    model.setGlobalAnalysisModel(new BemPlaneStress());
    model.setLabel(this.getClass().getSimpleName());

  }

  @Override
  public boolean setUpMaterialParameters(BemModel model) {

    if (Solver.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      MaterialSelector.setLinearElastic(model, 0, dE, dNu);
      return true;
    }
    if (Solver.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
      MaterialSelector.setLinearVonMises(model, 0, dE, dNu, matVonParams0);
      MaterialSelector.setLinearVonMises(model, 1, dE, dNu, matVonParams0);
      return true;
    }
    if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU)) {
      double[] param = new double[] { (ft / Math.sqrt(dE)), 0.999, 15.0 };
      MaterialSelector.setExponentialSimoJu(model, 0, dE, dNu, param);
      return true;
    }
    if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT)) {
      double[] param = new double[] { (ft / Math.sqrt(dE)), 0.0, gf };
      MaterialSelector.setExponentialForCSDASimoJu(model, 0, dE, dNu, param);
      double[] notchParam = new double[] { 0.01 * (ft / Math.sqrt(dE)), 0.0, gf };
      MaterialSelector.setExponentialForCSDASimoJu(model, 1, dE, dNu, notchParam);
      return true;
    }

    return false;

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
