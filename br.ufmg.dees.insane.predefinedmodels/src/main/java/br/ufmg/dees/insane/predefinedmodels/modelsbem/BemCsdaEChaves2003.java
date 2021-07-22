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
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCircle;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.loadings.BemLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh2D;
import br.ufmg.dees.insane.predefinedmodels.selectors.IterativeStrategySelector;
import br.ufmg.dees.insane.predefinedmodels.selectors.MaterialSelector;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import java.util.ArrayList;


/** This class reproduces the notched bar in tension model shown in the 
 * numerical simulations (5.4.1) presented in the thesis of E.W.V.Chaves. 
 *  Reference: CHAVES, E. W. V., A three dimensional setting for strong 
 *  discontinuities modelling in failure mechanics. Doctoral Thesis, Universitat 
 *  Politècnica de Catalunya, Barcelona, February 2003.
 * */
public class BemCsdaEChaves2003 extends BemModelInstance {

  private static double dE = 30000.0;  //  N/mm^2
  private static double dNu = 0.2;
  private static double ft = 3.0;      //  N/mm^2
  private static double gf = 0.10;     //  N/mm

  private static Double lx = 457.0;    // -- length X direction
  private static Double ly = 457.0;    // -- length Y direction
  private static Double lz = 50.8;     // -- thickness
  private static Double notchY = 184.0;  // -- total notch hight (76+108)
  private static Double notchW = 4.0;    // -- central notch width = strip width  (unavailable mesaure) 
  private static Double holeCenterY = 76.0;    // -- distance hole center - botton (assumed mesaure)
  private static Double holeDiam = 0.5 * holeCenterY;    // -- hole diameter (unavailable mesaure)
  
  private static int nCellsY = 100; //-- num. cells dir. y
  private static int ndiv = 10;     //-- num. vertical divisions
  
  private static Double[] dispCtrlParameters = new Double[] { 24., 1., +0.2 };  // 0.2 = max. taken from paper results curve

  private static Double f = 1.0;
  
  IPoint3d centere3 = new IPoint3d(-0.5 * notchW, holeCenterY);
  IPoint3d centere5 = new IPoint3d(-0.5 * notchW, holeCenterY);
  IPoint3d centere9 = new IPoint3d(+0.5 * notchW, holeCenterY);
  IPoint3d centere11 = new IPoint3d(+0.5 * notchW, holeCenterY);
  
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

    // -- Origin of cartesian system: center of longitudianl length x; bottom of the beam; center of transversal length z
    
    // ------------------------- corner points (vertices)  

    ArrayList<GeometryCorner> cornersGeometry = new ArrayList<GeometryCorner>();

    GeometryCorner v1 = new GeometryCorner("v1", Mesh.BPV_FF, new IPoint3d(-0.5 * lx, 0.0));
    GeometryCorner v2 = new GeometryCorner("v2", Mesh.BPV_FF, new IPoint3d(-0.5 * notchW, 0.0));
    GeometryCorner v3 = new GeometryCorner("v3", Mesh.BPV_FF, new IPoint3d(+0.5 * notchW, 0.0));
    GeometryCorner v4 = new GeometryCorner("v4", Mesh.BPV_FF, new IPoint3d(+0.5 * lx, 0.0));
    GeometryCorner v5 = new GeometryCorner("v5", Mesh.BPV_FF, new IPoint3d(+0.5 * lx, holeCenterY + 0.5 * holeDiam));
    GeometryCorner v6 = new GeometryCorner("v6", Mesh.BPV_FF, new IPoint3d(+0.5 * lx, notchY));
    GeometryCorner v7 = new GeometryCorner("v7", Mesh.BPV_FF, new IPoint3d(+0.5 * lx, ly));
    GeometryCorner v8 = new GeometryCorner("v8", Mesh.BPV_FF, new IPoint3d(+0.25 * lx, ly));
    GeometryCorner v9 = new GeometryCorner("v9", Mesh.BPV_FF, new IPoint3d(+0.5 * notchW, ly));
    GeometryCorner v10 = new GeometryCorner("v10", Mesh.BPV_FF, new IPoint3d(-0.5 * notchW, ly));
    GeometryCorner v11 = new GeometryCorner("v11", Mesh.BPV_FF, new IPoint3d(-0.25 * lx, ly));
    GeometryCorner v12 = new GeometryCorner("v12", Mesh.BPV_FF, new IPoint3d(-0.5 * lx, ly));
    GeometryCorner v13 = new GeometryCorner("v13", Mesh.BPV_FF, new IPoint3d(-0.5 * lx, notchY));
    GeometryCorner v14 = new GeometryCorner("v14", Mesh.BPV_FF, new IPoint3d(-0.5 * lx, holeCenterY + 0.5 * holeDiam));
    GeometryCorner v15 = new GeometryCorner("v15", Mesh.BPV_FF, new IPoint3d(-0.5 * notchW, 0.5 * holeCenterY));
    GeometryCorner v16 = new GeometryCorner("v16", Mesh.BPV_FF, new IPoint3d(+0.5 * notchW, 0.5 * holeCenterY));
    GeometryCorner v17 = new GeometryCorner("v17", Mesh.BPV_FF, new IPoint3d(-0.5 * notchW, 1.5 * holeCenterY));
    GeometryCorner v18 = new GeometryCorner("v18", Mesh.BPV_FF, new IPoint3d(+0.5 * notchW, 1.5 * holeCenterY));
    GeometryCorner v19 = new GeometryCorner("v19", Mesh.BPV_FF, new IPoint3d(-0.5 * notchW, notchY));
    GeometryCorner v20 = new GeometryCorner("v20", Mesh.BPV_FF, new IPoint3d(+0.5 * notchW, notchY));
    GeometryCorner v21 = new GeometryCorner("v21", Mesh.BPV_FF, new IPoint3d(-0.25 * lx, notchY));
    GeometryCorner v22 = new GeometryCorner("v22", Mesh.BPV_FF, new IPoint3d(+0.25 * lx, notchY));
    GeometryCorner v23 = new GeometryCorner("v23", Mesh.BPV_FF, new IPoint3d(-0.5 * holeCenterY - 0.5 * notchW, holeCenterY + 0.5 * notchW));
    GeometryCorner v24 = new GeometryCorner("v24", Mesh.BPV_FF, new IPoint3d(+0.5 * holeCenterY + 0.5 * notchW, holeCenterY + 0.5 * notchW));
    GeometryCorner v25 = new GeometryCorner("v25", Mesh.BPV_FF, new IPoint3d(-0.5 * holeCenterY - 0.5 * notchW, holeCenterY - 0.5 * notchW));
    GeometryCorner v26 = new GeometryCorner("v26", Mesh.BPV_FF, new IPoint3d(+0.5 * holeCenterY + 0.5 * notchW, holeCenterY - 0.5 * notchW));
    cornersGeometry.add(v1);
    cornersGeometry.add(v2);
    cornersGeometry.add(v3);
    cornersGeometry.add(v4);
    cornersGeometry.add(v5);
    cornersGeometry.add(v6);
    cornersGeometry.add(v7);
    cornersGeometry.add(v8);
    cornersGeometry.add(v9);
    cornersGeometry.add(v10);
    cornersGeometry.add(v11);
    cornersGeometry.add(v12);
    cornersGeometry.add(v13);
    cornersGeometry.add(v14);
    cornersGeometry.add(v15);
    cornersGeometry.add(v16);
    cornersGeometry.add(v17);
    cornersGeometry.add(v18);
    cornersGeometry.add(v19);
    cornersGeometry.add(v20);
    cornersGeometry.add(v21);
    cornersGeometry.add(v22);
    cornersGeometry.add(v23);
    cornersGeometry.add(v24);
    cornersGeometry.add(v25);
    cornersGeometry.add(v26);

    // ------------------------- edges lines

    ArrayList<GeometryEdge> edgesGeometry = new ArrayList<GeometryEdge>();

    GeometryEdge e1 = new GeometryLine("e1", Mesh.BPV_FF, v1, v2, ndiv, Shapes.LINEAR);
    GeometryEdge e2 = new GeometryLine("e2", Mesh.BPV_FF, v2, v15, ndiv, Shapes.LINEAR);    
    GeometryEdge e3 = new GeometryCircle("e3", Mesh.BPV_FF, v15, v25, holeDiam, centere3, -0.5 * Math.PI, -Math.PI, ndiv, Shapes.LINEAR);
    GeometryEdge e4 = new GeometryLine("e4", Mesh.BPV_FF, v25, v23, 2, Shapes.LINEAR);    
    GeometryEdge e5 = new GeometryCircle("e5", Mesh.BPV_FF, v23, v17, holeDiam, centere5, Math.PI, 0.5 * Math.PI, ndiv, Shapes.LINEAR);
    GeometryEdge e6 = new GeometryLine("e6", Mesh.BPV_FF, v17, v19, ndiv, Shapes.LINEAR);
    GeometryEdge e7 = new GeometryLine("e7", Mesh.BPV_FF, v19, v20, 1, Shapes.LINEAR);
    GeometryEdge e8 = new GeometryLine("e8", Mesh.BPV_FF, v20, v18, ndiv, Shapes.LINEAR);
    GeometryEdge e9 = new GeometryCircle("e9", Mesh.BPV_FF, v18, v24, holeDiam, centere9, 0.5 * Math.PI, 0, ndiv, Shapes.LINEAR);
    GeometryEdge e10 = new GeometryLine("e10", Mesh.BPV_FF, v24, v26, 2, Shapes.LINEAR);
    GeometryEdge e11 = new GeometryCircle("e11", Mesh.BPV_FF, v26, v16, holeDiam, centere11, 0, -0.5 * Math.PI, ndiv, Shapes.LINEAR);
    GeometryEdge e12 = new GeometryLine("e12", Mesh.BPV_FF, v16, v3, ndiv, Shapes.LINEAR);
    GeometryEdge e13 = new GeometryLine("e13", Mesh.BPV_FF, v3, v4, ndiv, Shapes.LINEAR);
    GeometryEdge e14 = new GeometryLine("e14", Mesh.BPV_FF, v4, v5, 2, Shapes.LINEAR);
    GeometryEdge e15 = new GeometryLine("e15", Mesh.BPV_FF, v5, v6, ndiv, Shapes.LINEAR);
    GeometryEdge e16 = new GeometryLine("e16", Mesh.BPV_FF, v6, v7, nCellsY, Shapes.LINEAR);
    GeometryEdge e17 = new GeometryLine("e17", Mesh.BPV_FF, v7, v8, ndiv, Shapes.LINEAR);
    GeometryEdge e18 = new GeometryLine("e18", Mesh.BPV_FF, v8, v9, ndiv, Shapes.LINEAR);
    GeometryEdge e19 = new GeometryLine("e19", Mesh.BPV_FF, v9, v10, ndiv, Shapes.LINEAR);
    GeometryEdge e20 = new GeometryLine("e20", Mesh.BPV_FF, v10, v11, ndiv, Shapes.LINEAR);
    GeometryEdge e21 = new GeometryLine("e21", Mesh.BPV_FF, v11, v12, ndiv, Shapes.LINEAR);
    GeometryEdge e22 = new GeometryLine("e22", Mesh.BPV_FF, v12, v13, nCellsY, Shapes.LINEAR);
    GeometryEdge e23 = new GeometryLine("e23", Mesh.BPV_FF, v13, v14, ndiv, Shapes.LINEAR);
    GeometryEdge e24 = new GeometryLine("e24", Mesh.BPV_FF, v14, v1, 2, Shapes.LINEAR);
    edgesGeometry.add(e1);
    edgesGeometry.add(e2);
    edgesGeometry.add(e3);
    edgesGeometry.add(e4);
    edgesGeometry.add(e5);
    edgesGeometry.add(e6);
    edgesGeometry.add(e7);
    edgesGeometry.add(e8);
    edgesGeometry.add(e9);
    edgesGeometry.add(e10);
    edgesGeometry.add(e11);
    edgesGeometry.add(e12);
    edgesGeometry.add(e13);
    edgesGeometry.add(e14);
    edgesGeometry.add(e15);
    edgesGeometry.add(e16);
    edgesGeometry.add(e17);
    edgesGeometry.add(e18);
    edgesGeometry.add(e19);
    edgesGeometry.add(e20);
    edgesGeometry.add(e21);
    edgesGeometry.add(e22);
    edgesGeometry.add(e23);
    edgesGeometry.add(e24);
    GeometryEdge e25 = new GeometryLine("e25", v10, v19, nCellsY, Shapes.LINEAR);
    GeometryEdge e26 = new GeometryLine("e26", v20, v9, nCellsY, Shapes.LINEAR);
    edgesGeometry.add(e25);
    edgesGeometry.add(e26);    
    
    // ------------------------- boundary surfaces

    ArrayList<GeometrySurface> surfaceGeometry = new ArrayList<GeometrySurface>();

    GeometrySurface s1 = new GeometrySurface("s1", e7, e26, e19, e25, +1, +1, +1, +1);
    surfaceGeometry.add(s1);
  
    // -------------------------

    BemMesh toMeshI = new BemMesh2D(model, discretizationFactor, cornersGeometry, edgesGeometry, surfaceGeometry);
    bemMesh.add(toMeshI);

  } // ------------------------- end of:  setUpGeometryAndDiscretizationParameters
    

  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometryEdge> geometryEdge = bemMesh.get(0).getEdgesGeometry();
    double force = f / (notchW * lz);
    double[] dload1 = new double[] { +1.0 * force, 0.0 };
    double[] dload2 = new double[] { -1.0 * force, 0.0 };

    BemLoadings.applyConstantLoad(dload1, Geometry.getGeometryEdge("e10", geometryEdge), model);
    BemLoadings.applyConstantLoad(dload2, Geometry.getGeometryEdge("e4", geometryEdge), model);
    
  }  // ------------------------ end setUpLoadings


  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {
    BemModel model = mesh.get(0).getModel();
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(+0.5 * notchW, ly), Mesh.BPV_TT);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(-0.5 * notchW, ly), Mesh.BPV_TT);

  }  // ------------------------- end setParticularBoundaryConditions

  @Override
  public void activateParticularCells(BemModel model) {

    //-- start region
    double tol = 0.001;
    double x1 = -0.5 * notchW - tol;
    double x2 = +0.5 * notchW + tol;
    double y1 = notchY - tol;
    double y2 = notchY + tol;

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
            initDiscontEdge.add(elem.getIncidence().get(0));
            initDiscontEdge.add(elem.getIncidence().get(1));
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

  
}  // ======================================================================  end of class BemCsdaEChaves
