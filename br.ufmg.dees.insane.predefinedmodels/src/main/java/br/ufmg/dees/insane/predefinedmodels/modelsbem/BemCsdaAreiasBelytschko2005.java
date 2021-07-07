package br.ufmg.dees.insane.predefinedmodels.modelsbem;

import br.ufmg.dees.insane.analysismodel.BemPlaneStress;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin2DPlaneStress;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElementWithEmbeddedDiscont;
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
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel;
import br.ufmg.dees.insane.predefinedmodels.meshing.LineMeshing;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshing.StrayNodes;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.predefinedmodels.modelsbem.BemRectangularStrip1.RectangularStripLoads;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/** This class reproduces the wedge splitting model presented as an example
 *  of numerical results by Areias and Belytschko (2005), where they used X-FEM.
 *  Original reference of experimental tests, for dam concrete are from Trunk (1999).  
 * Reference1: P.M.A.Areias and T. Belytschko (2005), "Analysis of three-dimensional
 *  crack initiation and propagation using the extended finite element method". 
 * Reference2: Trunk, Bernhard Günter (1999): "Einfluss der Bauteilgrösse auf die 
 *  Bruchenergie von Beton", Eidgenössischen Technischen Hochschule Zürich,
 *  Doctoral Thesis (in Germany)
 * */
public class BemCsdaAreiasBelytschko2005 extends BemModelInstance {

  private static double dE = 28300.0;  //  N/mm^2
  private static double dNu = 0.2;
  private static double ft = 1.59;      //  N/mm^2
  private static double gf = 0.196;     //  N/mm

  private static Double lx = 3200.0;    // -- length X direction
  private static Double ly = 3200.0;    // -- length Y direction
  private static Double lz = 400.0;     // -- thickness
  private static Double span = 100.0;   // -- central top square span
  private static Double notchY = 1575.0 - 0.5 * span;  // -- notch depth
  private static Double notchW = 10.0;                  // -- notch width (unavailable mesaure)
  private static Double bottonGap = 60.0;               // -- distance from without cells
  private static Double loadW = 10.0;                   // -- load area: length y
  
  private static int nCellsY = 30;     //-- num. cells dir. y
  private static int ndivNotchY = 20;   //-- num. divisions along notch length
  private static int ndivXcenter = 8;  //-- num. vertical divisions far from notch
  private static int ndivXout = 6;     //-- num. vertical divisions close from notch
  
  private static Double[] dispCtrlParameters = new Double[] { 17., 1., +1.0 };

  private static Double f = 38931.03;  //-- 1000 = 1 kN (Areias and Belytschko results ares between 0-160kN) 38931.03 
  
  // ----------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "x" + lx.intValue() + "y" + ly.intValue() + "z" + lz.intValue());
    setFactorLessCode("" + nCellsY);
  }

  @Override
  public void setUpModelParameters(BemModel model) {

    ((BemProblemDriver) model.getProblemDriver()).setFundamentalSolution(new Kelvin2DPlaneStress());
    model.setGlobalAnalysisModel(new BemPlaneStress());
    model.setLabel(this.getClass().getSimpleName());
    model.setCellGenCrit(new CellWithEmbeddedDiscontinuityGenerationCriteria());
  }  
  
  
  @Override
  public boolean setUpMaterialParameters(BemModel model) {

    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      MaterialSelector.setLinearElastic(model, 0, dE, dNu);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_MAZARS)) {
      MaterialSelector.setMazars(model, 0, dE, dNu, new double[] { 0.0001, 0.95, 10000.0, 1.0, 3000.0 });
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

    // -- Origin of cartesian system: center of length x; top of notch y; center of transversal length z
    // ------------------------- corner points (vertices)

    ArrayList<GeometryCorner> cornersGeometry = new ArrayList<GeometryCorner>();

    GeometryCorner v1a = new GeometryCorner("v1a", Mesh.BPV_FF, new IPoint3d(-0.5 * lx, -ly + span));
    GeometryCorner v2a = new GeometryCorner("v2a", Mesh.BPV_FF, new IPoint3d(-0.25 * lx, -ly + span));
    GeometryCorner v3a = new GeometryCorner("v3a", Mesh.BPV_FF, new IPoint3d(-0.5 * span, -ly + span));
    GeometryCorner v4a = new GeometryCorner("v4a", Mesh.BPV_FF, new IPoint3d(-0.5 * notchW, -ly + span));
    GeometryCorner v5a = new GeometryCorner("v5a", Mesh.BPV_FF, new IPoint3d(+0.5 * notchW, -ly + span));
    GeometryCorner v6a = new GeometryCorner("v6a", Mesh.BPV_FF, new IPoint3d(+0.5 * span, -ly + span));
    GeometryCorner v7a = new GeometryCorner("v7a", Mesh.BPV_FF, new IPoint3d(+0.25 * lx, -ly + span));
    GeometryCorner v8a = new GeometryCorner("v8a", Mesh.BPV_FF, new IPoint3d(+0.5 * lx, -ly + span));
    cornersGeometry.add(v1a);
    cornersGeometry.add(v2a);
    cornersGeometry.add(v3a);
    cornersGeometry.add(v4a);
    cornersGeometry.add(v5a);
    cornersGeometry.add(v6a);
    cornersGeometry.add(v7a);
    cornersGeometry.add(v8a);
    GeometryCorner v8b = new GeometryCorner("v8b", Mesh.BPV_FF, new IPoint3d(+0.5 * lx, -ly + span + bottonGap));
    GeometryCorner v8c = new GeometryCorner("v8c", Mesh.BPV_FF, new IPoint3d(+0.5 * lx, -notchY));
    GeometryCorner v8d = new GeometryCorner("v8d", Mesh.BPV_FF, new IPoint3d(+0.5 * lx, -span));
    GeometryCorner v8e = new GeometryCorner("v8e", Mesh.BPV_FF, new IPoint3d(+0.5 * lx, 0.0));
    GeometryCorner v8f = new GeometryCorner("v8f", Mesh.BPV_FF, new IPoint3d(+0.5 * lx, +span));
    cornersGeometry.add(v8b);
    cornersGeometry.add(v8c);
    cornersGeometry.add(v8d);
    cornersGeometry.add(v8e);
    cornersGeometry.add(v8f);
    GeometryCorner v7f = new GeometryCorner("v7f", Mesh.BPV_FF, new IPoint3d(+0.25 * lx, +span));
    GeometryCorner v6f = new GeometryCorner("v6f", Mesh.BPV_FF, new IPoint3d(+0.5 * span, +span));
    cornersGeometry.add(v7f);
    cornersGeometry.add(v6f);
    GeometryCorner v6h = new GeometryCorner("v6h", Mesh.BPV_FF, new IPoint3d(+0.5 * span, +0.5 * (span + loadW)));
    GeometryCorner v6g = new GeometryCorner("v6g", Mesh.BPV_FF, new IPoint3d(+0.5 * span, +0.5 * (span - loadW)));
    GeometryCorner v6e = new GeometryCorner("v6e", Mesh.BPV_FF, new IPoint3d(+0.5 * span, 0.0));
    GeometryCorner v5e = new GeometryCorner("v5e", Mesh.BPV_FF, new IPoint3d(+0.5 * notchW, 0.0));
    GeometryCorner v5d = new GeometryCorner("v5d", Mesh.BPV_FF, new IPoint3d(+0.5 * notchW, -span));
    GeometryCorner v5c = new GeometryCorner("v5c", Mesh.BPV_FF, new IPoint3d(+0.5 * notchW, -notchY));
    GeometryCorner v4c = new GeometryCorner("v4c", Mesh.BPV_FF, new IPoint3d(-0.5 * notchW, -notchY));
    GeometryCorner v4d = new GeometryCorner("v4d", Mesh.BPV_FF, new IPoint3d(-0.5 * notchW, -span));
    GeometryCorner v4e = new GeometryCorner("ve", Mesh.BPV_FF, new IPoint3d(-0.5 * notchW, 0.0));
    GeometryCorner v3e = new GeometryCorner("v3e", Mesh.BPV_FF, new IPoint3d(-0.5 * span, 0.0));
    GeometryCorner v3f = new GeometryCorner("v3f", Mesh.BPV_FF, new IPoint3d(-0.5 * span, +span));
    GeometryCorner v3g = new GeometryCorner("v3g", Mesh.BPV_FF, new IPoint3d(-0.5 * span, +0.5 * (span - loadW)));
    GeometryCorner v3h = new GeometryCorner("v3h", Mesh.BPV_FF, new IPoint3d(-0.5 * span, +0.5 * (span + loadW)));
    GeometryCorner v2f = new GeometryCorner("v2f", Mesh.BPV_FF, new IPoint3d(-0.25 * lx, +span));
    GeometryCorner v1f = new GeometryCorner("vf", Mesh.BPV_FF, new IPoint3d(-0.5 * lx, +span));
    GeometryCorner v1e = new GeometryCorner("ve", Mesh.BPV_FF, new IPoint3d(-0.5 * lx, 0.0));
    GeometryCorner v1d = new GeometryCorner("v1d", Mesh.BPV_FF, new IPoint3d(-0.5 * lx, -span));
    GeometryCorner v1c = new GeometryCorner("v1c", Mesh.BPV_FF, new IPoint3d(-0.5 * lx, -notchY));
    GeometryCorner v1b = new GeometryCorner("v1b", Mesh.BPV_FF, new IPoint3d(-0.5 * lx, -ly + span + bottonGap));
    cornersGeometry.add(v6h);
    cornersGeometry.add(v6g);
    cornersGeometry.add(v6e);
    cornersGeometry.add(v5e);
    cornersGeometry.add(v5d);
    cornersGeometry.add(v5c);
    cornersGeometry.add(v4c);
    cornersGeometry.add(v4d);
    cornersGeometry.add(v4e);
    cornersGeometry.add(v3e);
    cornersGeometry.add(v3f);
    cornersGeometry.add(v3g);
    cornersGeometry.add(v3h);
    cornersGeometry.add(v2f);
    cornersGeometry.add(v1f);
    cornersGeometry.add(v1e);
    cornersGeometry.add(v1d);
    cornersGeometry.add(v1c);
    cornersGeometry.add(v1b);
//    GeometryCorner v4b = new GeometryCorner("v4b", Mesh.BPV_FF, new IPoint3d(-0.5 * notchW, -ly + span + bottonGap));
//    GeometryCorner v5b = new GeometryCorner("v5b", Mesh.BPV_FF, new IPoint3d(+0.5 * notchW, -ly + span + bottonGap));
//    cornersGeometry.add(v4b);
//    cornersGeometry.add(v5b);

    // ------------------------- edges lines

    ArrayList<GeometryEdge> edgesGeometry = new ArrayList<GeometryEdge>();

    GeometryEdge ea12 = new GeometryLine("ea12", Mesh.BPV_FF, v1a, v2a, ndivXout, Shapes.LINEAR);
    GeometryEdge ea23 = new GeometryLine("ea23", Mesh.BPV_FF, v2a, v3a, ndivXcenter, Shapes.LINEAR);
    GeometryEdge ea34 = new GeometryLine("ea34", Mesh.BPV_FF, v3a, v4a, 1, Shapes.LINEAR);
    GeometryEdge ea45 = new GeometryLine("ea45", Mesh.BPV_FF, v4a, v5a, 1, Shapes.LINEAR);
    GeometryEdge ea56 = new GeometryLine("ea56", Mesh.BPV_FF, v5a, v6a, 1, Shapes.LINEAR);
    GeometryEdge ea67 = new GeometryLine("ea67", Mesh.BPV_FF, v6a, v7a, ndivXcenter, Shapes.LINEAR);
    GeometryEdge ea78 = new GeometryLine("ea78", Mesh.BPV_FF, v7a, v8a, ndivXout, Shapes.LINEAR);
    edgesGeometry.add(ea12);
    edgesGeometry.add(ea23);
    edgesGeometry.add(ea34);
    edgesGeometry.add(ea45);
    edgesGeometry.add(ea56);
    edgesGeometry.add(ea67);
    edgesGeometry.add(ea78);
    GeometryEdge e8ab = new GeometryLine("e8ab", Mesh.BPV_FF, v8a, v8b, 1, Shapes.LINEAR);
    GeometryEdge e8bc = new GeometryLine("e8bc", Mesh.BPV_FF, v8b, v8c, nCellsY, Shapes.LINEAR);
    GeometryEdge e8cd = new GeometryLine("e8cd", Mesh.BPV_FF, v8c, v8d, ndivNotchY, Shapes.LINEAR);
    GeometryEdge e8de = new GeometryLine("e8de", Mesh.BPV_FF, v8d, v8e, 1, Shapes.LINEAR);
    GeometryEdge e8ef = new GeometryLine("e8ef", Mesh.BPV_FF, v8e, v8f, 1, Shapes.LINEAR);
    edgesGeometry.add(e8ab);
    edgesGeometry.add(e8bc);
    edgesGeometry.add(e8cd);
    edgesGeometry.add(e8de);
    edgesGeometry.add(e8ef);
    GeometryEdge ef87 = new GeometryLine("ef87", Mesh.BPV_FF, v8f, v7f, ndivXout, Shapes.LINEAR);
    GeometryEdge ef76 = new GeometryLine("ef76", Mesh.BPV_FF, v7f, v6f, ndivXcenter, Shapes.LINEAR);
    GeometryEdge e6fh = new GeometryLine("e6fh", Mesh.BPV_FF, v6f, v6h, 1, Shapes.LINEAR);
    GeometryEdge e6hg = new GeometryLine("e6hg", Mesh.BPV_FF, v6h, v6g, 1, Shapes.LINEAR);
    GeometryEdge e6ge = new GeometryLine("e6ge", Mesh.BPV_FF, v6g, v6e, 1, Shapes.LINEAR);
    GeometryEdge ee65 = new GeometryLine("ee65", Mesh.BPV_FF, v6e, v5e, 1, Shapes.LINEAR);
    GeometryEdge e5ed = new GeometryLine("e5ed", Mesh.BPV_FF, v5e, v5d, 1, Shapes.LINEAR);
    GeometryEdge e5dc = new GeometryLine("e5dc", Mesh.BPV_FF, v5d, v5c, ndivNotchY, Shapes.LINEAR);
    GeometryEdge ec54 = new GeometryLine("ec54", Mesh.BPV_FF, v5c, v4c, 1, Shapes.LINEAR);
    GeometryEdge e4cd = new GeometryLine("e4cd", Mesh.BPV_FF, v4c, v4d, ndivNotchY, Shapes.LINEAR);
    GeometryEdge e4de = new GeometryLine("e4de", Mesh.BPV_FF, v4d, v4e, 1, Shapes.LINEAR);
    GeometryEdge ee43 = new GeometryLine("ee43", Mesh.BPV_FF, v4e, v3e, 1, Shapes.LINEAR);
    GeometryEdge e3eg = new GeometryLine("e3eg", Mesh.BPV_FF, v3e, v3g, 1, Shapes.LINEAR);
    GeometryEdge e3gh = new GeometryLine("e3gh", Mesh.BPV_FF, v3g, v3h, 1, Shapes.LINEAR);
    GeometryEdge e3hf = new GeometryLine("e3hf", Mesh.BPV_FF, v3h, v3f, 1, Shapes.LINEAR);
    GeometryEdge ef32 = new GeometryLine("ef32", Mesh.BPV_FF, v3f, v2f, ndivXcenter, Shapes.LINEAR);
    GeometryEdge ef21 = new GeometryLine("ef21", Mesh.BPV_FF, v2f, v1f, ndivXout, Shapes.LINEAR);
    edgesGeometry.add(ef87);
    edgesGeometry.add(ef76);
    edgesGeometry.add(e6fh);
    edgesGeometry.add(e6hg);
    edgesGeometry.add(e6ge);
    edgesGeometry.add(ee65);
    edgesGeometry.add(e5ed);
    edgesGeometry.add(e5dc);
    edgesGeometry.add(ec54);
    edgesGeometry.add(e4cd);
    edgesGeometry.add(e4de);
    edgesGeometry.add(ee43);
    edgesGeometry.add(e3eg);
    edgesGeometry.add(e3gh);
    edgesGeometry.add(e3hf);
    edgesGeometry.add(ef32);
    edgesGeometry.add(ef21);
    GeometryEdge e1fe = new GeometryLine("e1fe", Mesh.BPV_FF, v1f, v1e, 1, Shapes.LINEAR);
    GeometryEdge e1ed = new GeometryLine("e1ed", Mesh.BPV_FF, v1e, v1d, 1, Shapes.LINEAR);
    GeometryEdge e1dc = new GeometryLine("e1dc", Mesh.BPV_FF, v1d, v1c, ndivNotchY, Shapes.LINEAR);
    GeometryEdge e1cb = new GeometryLine("e1cb", Mesh.BPV_FF, v1c, v1b, nCellsY, Shapes.LINEAR);
    GeometryEdge e1ba = new GeometryLine("e1ba", Mesh.BPV_FF, v1b, v1a, 1, Shapes.LINEAR);
    edgesGeometry.add(e1fe);
    edgesGeometry.add(e1ed);
    edgesGeometry.add(e1dc);
    edgesGeometry.add(e1cb);
    edgesGeometry.add(e1ba);
    GeometryEdge e4ca = new GeometryLine("e4ca", v4c, v4a, nCellsY, Shapes.LINEAR);
    GeometryEdge e5ac = new GeometryLine("e5ac", v5a, v5c, nCellsY, Shapes.LINEAR);
    edgesGeometry.add(e4ca);
    edgesGeometry.add(e5ac);

    // ------------------------- boundary surfaces

    ArrayList<GeometrySurface> surfaceGeometry = new ArrayList<GeometrySurface>();

    GeometrySurface sac45 = new GeometrySurface("sac45", ea45, e5ac, ec54, e4ca, +1, +1, +1, +1);
    surfaceGeometry.add(sac45);

    // -------------------------

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometry, edgesGeometry, surfaceGeometry);
    bemMesh.add(toMeshI);
    

  } // ------------------------- end of:  setUpGeometryAndDiscretizationParameters
                                                  

  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    double force = f / (loadW * lz);
    double[] dload1 = new double[] { +1.0 * force, 0.0 };
    double[] dload2 = new double[] { -1.0 * force, 0.0 };
    BemLoadings.applyConstantLoad(dload1, Geometry.getGeometryEdge("e6hg", bemMesh.get(0).getEdgesGeometry()), model);
    BemLoadings.applyConstantLoad(dload2, Geometry.getGeometryEdge("e3gh", bemMesh.get(0).getEdgesGeometry()), model);
    
  }  // ------------------------ end setUpLoadings


  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();

    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(-0.25 * lx, -ly + span), Mesh.BPV_FT);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(+0.25 * lx, -ly + span), Mesh.BPV_FT);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(-0.5 * notchW, -ly + span), Mesh.BPV_TF);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(+0.5 * notchW, -ly + span), Mesh.BPV_TF);
    
  }  // ------------------------- end setParticularBoundaryConditions

  @Override
  public void activateParticularCells(BemModel model) {

    //-- start region
    double tol = 0.001;
    double x1 = -0.5 * notchW - tol;
    double x2 = +0.5 * notchW + tol;
    double y1 = -notchY - tol;
    double y2 = -notchY + tol;

    for (int i = 0; i < model.getElementsList().size(); i++) {

      BemElement elem = (BemElement) model.getElementsList().get(i);

      if (elem.isInternal()) {
        int count = 0;
        int lastInc = 0;
        for (int j = 0; j < elem.getIncidence().size(); j++) {
          IPoint3d p = elem.getIncidence().get(j).getNode().getPoint();
          if (p.getX() > x1 && p.getX() < x2 && p.getY() > y1 && p.getY() < y2) {
            count++;
            lastInc = j;
          }
        }
        
        count = 2;   // incluído para considerar todas as células

        if (count > 1) {
          elem.setActive(true);
          for (int j = 0; j < elem.getIncidence().size(); j++) {
            ((BemNode) elem.getIncidence().get(j).getNode()).setActive(true);
          }
          
          // trecho temporário, que arbitra ponto de início de descontinuidade no topo de cada célula. Esse procedimento
          //  é útil para uso de várias céluas simultaneamente, sem o mecanismo de propagação.
          if (elem instanceof BemElementWithEmbeddedDiscont) {
            ArrayList<ElementNode> initDiscontEdge = new ArrayList<ElementNode>();
            initDiscontEdge.add(elem.getIncidence().get(2));
            initDiscontEdge.add(elem.getIncidence().get(3));
            ((BemElementWithEmbeddedDiscont) elem).setGeomIncOfDiscontInitialEdge(initDiscontEdge);
            ((BemElementWithEmbeddedDiscont) elem).setInitDiscontPos(0.5);
          }
          
          
        }
      }
    }

  }  // ------------------------- end activateParticularCells


  @Override
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

    if (SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
      IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(solution, dispCtrlParameters);
      return true;
    }
    return false;
  }

  
}  // ======================================================================  end of class BemCsdaAreiasBelytschko2005
