package br.ufmg.dees.insane.predefinedmodels.modelsbem;

import br.ufmg.dees.insane.analysismodel.BemSolidElasticity;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin3D;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.Bem3dCellWithEmbeddedDiscont;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.element.CellActivatorCriteria;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCircle;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryVolume;
import br.ufmg.dees.insane.predefinedmodels.loadings.BemLoadings;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh;
import br.ufmg.dees.insane.predefinedmodels.meshingbem.BemMesh3D;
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
public class BemCsda3DEChaves2003 extends BemModelInstance {

  private static double dE = 30000.0;  //  N/mm^2
  private static double dNu = 0.2;
  private static double ft = 3.0;      //  N/mm^2
  private static double gf = 0.10;     //  N/mm

  private static Double lx = 457.0;    // -- length X direction
  private static Double ly = 457.0;    // -- length Y direction
  private static Double lz = 50.8;     // -- thickness Z direction
  private static Double notchY = 184.0;  // -- total notch hight (76+108)
  private static Double notchW = 8.0;    // -- central notch width = strip width  (unavailable mesaure) 
  private static Double holeCenterY = 76.0;    // -- distance hole center - botton (assumed mesaure)
  private static Double holeDiam = 0.5 * holeCenterY;    // -- hole diameter (unavailable mesaure)
  
  private static int nCellsY = 21; //-- num. cells dir. y  ***
  private static int ndiv = 3;     //-- num. vertical divisions
  private static int neZ = 4;      //-- num. cells dir. z = num. b.elem. dir. z  ***
  
  private static Double[] dispCtrlParameters = new Double[] { 3., 1., +0.2 };  //max. taken from paper results curve

  private static Double f = 1.0;
  
  IPoint3d centereR16 = new IPoint3d(-0.5 * notchW, holeCenterY, +lz / 2.0);
  IPoint3d centereR17 = new IPoint3d(+0.5 * notchW, holeCenterY, +lz / 2.0);
  IPoint3d centereR20 = new IPoint3d(-0.5 * notchW, holeCenterY, +lz / 2.0);
  IPoint3d centereR21 = new IPoint3d(+0.5 * notchW, holeCenterY, +lz / 2.0);
  IPoint3d centereL16 = new IPoint3d(-0.5 * notchW, holeCenterY, -lz / 2.0);
  IPoint3d centereL17 = new IPoint3d(+0.5 * notchW, holeCenterY, -lz / 2.0);
  IPoint3d centereL20 = new IPoint3d(-0.5 * notchW, holeCenterY, -lz / 2.0);
  IPoint3d centereL21 = new IPoint3d(+0.5 * notchW, holeCenterY, -lz / 2.0);
  
  // ----------------------------------------------

  @Override
  public void setModelIdentification(BemModel model) {

    model.setLabel(model.getLabel() + "_" + "x" + lx.intValue() + "y" + ly.intValue() + "z" + lz.intValue());
    setFactorLessCode("" + nCellsY);
  }

  @Override
  public void setUpModelParameters(BemModel model) {

    BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
    pd.setFundamentalSolution(new Kelvin3D());
    model.setGlobalAnalysisModel(new BemSolidElasticity());
    model.setLabel(this.getClass().getSimpleName());
    model.setCellGenCrit(new CellActivatorCriteria());
  }

  @Override
  public boolean setUpMaterialParameters(BemModel model) {

    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
      model.getMaterialsList().get(0).setMaterialValues(Material.ELASTICITY, dE);
      model.getMaterialsList().get(0).setMaterialValues(Material.POISSON, dNu);
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_MAZARS)) {
      MaterialSelector.setMazars(model, 0, dE, dNu, new double[] { 0.0001, 0.95, 10000.0, 1.0, 3000.0 });
      return true;
    }
    if (SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT) || SolverPreDefinedModel.getMaterial().equals(MaterialSelector.M_OLIVER_WITH_STRONG_DISCONT)) {
      // params[0] = Gf, params[1] = ro, params[2] = k, params[3] = beta.
      // If sd = true, strong discontinuity regime directly begins after
      // the elastic regime and no bifurcation analysis is performed.
      boolean sd = true;
      double[] param = new double[] { gf, (ft / Math.sqrt(dE)), 0.01, 0.9 }; 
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

    GeometryCorner vR1 = new GeometryCorner("vR1", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, 0.0, 0.5 * lz));
    GeometryCorner vR2 = new GeometryCorner("vR2", Mesh.BPV_FFF, new IPoint3d(-0.5 * notchW, 0.0, 0.5 * lz));
    GeometryCorner vR3 = new GeometryCorner("vR3", Mesh.BPV_FFF, new IPoint3d(+0.5 * notchW, 0.0, 0.5 * lz));
    GeometryCorner vR4 = new GeometryCorner("vR4", Mesh.BPV_FFF, new IPoint3d(+0.5 * lx, 0.0, 0.5 * lz));
    GeometryCorner vR5 = new GeometryCorner("vR5", Mesh.BPV_FFF, new IPoint3d(+0.5 * lx, holeCenterY + 0.5 * holeDiam, 0.5 * lz));
    GeometryCorner vR6 = new GeometryCorner("vR6", Mesh.BPV_FFF, new IPoint3d(+0.5 * lx, notchY, 0.5 * lz));
    GeometryCorner vR7 = new GeometryCorner("vR7", Mesh.BPV_FFF, new IPoint3d(+0.5 * lx, ly, 0.5 * lz));
    GeometryCorner vR8 = new GeometryCorner("vR8", Mesh.BPV_FFF, new IPoint3d(+0.25 * lx, ly, 0.5 * lz));
    GeometryCorner vR9 = new GeometryCorner("vR9", Mesh.BPV_FFF, new IPoint3d(+0.5 * notchW, ly, 0.5 * lz));
    GeometryCorner vR10 = new GeometryCorner("vR10", Mesh.BPV_FFF, new IPoint3d(-0.5 * notchW, ly, 0.5 * lz));
    GeometryCorner vR11 = new GeometryCorner("vR11", Mesh.BPV_FFF, new IPoint3d(-0.25 * lx, ly, 0.5 * lz));
    GeometryCorner vR12 = new GeometryCorner("vR12", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, ly, 0.5 * lz));
    GeometryCorner vR13 = new GeometryCorner("vR13", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, notchY, 0.5 * lz));
    GeometryCorner vR14 = new GeometryCorner("vR14", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, holeCenterY + 0.5 * holeDiam, 0.5 * lz));
    GeometryCorner vR15 = new GeometryCorner("vR15", Mesh.BPV_FFF, new IPoint3d(-0.5 * notchW, 0.5 * holeCenterY, 0.5 * lz));
    GeometryCorner vR16 = new GeometryCorner("vR16", Mesh.BPV_FFF, new IPoint3d(+0.5 * notchW, 0.5 * holeCenterY, 0.5 * lz));
    GeometryCorner vR17 = new GeometryCorner("vR17", Mesh.BPV_FFF, new IPoint3d(-0.5 * notchW, 1.5 * holeCenterY, 0.5 * lz));
    GeometryCorner vR18 = new GeometryCorner("vR18", Mesh.BPV_FFF, new IPoint3d(+0.5 * notchW, 1.5 * holeCenterY, 0.5 * lz));
    GeometryCorner vR19 = new GeometryCorner("vR19", Mesh.BPV_FFF, new IPoint3d(-0.5 * notchW, notchY, 0.5 * lz));
    GeometryCorner vR20 = new GeometryCorner("vR20", Mesh.BPV_FFF, new IPoint3d(+0.5 * notchW, notchY, 0.5 * lz));
    GeometryCorner vR21 = new GeometryCorner("vR21", Mesh.BPV_FFF, new IPoint3d(-0.25 * lx, notchY, 0.5 * lz));
    GeometryCorner vR22 = new GeometryCorner("vR22", Mesh.BPV_FFF, new IPoint3d(+0.25 * lx, notchY, 0.5 * lz));
    GeometryCorner vR23 = new GeometryCorner("vR23", Mesh.BPV_FFF, new IPoint3d(-0.5 * holeCenterY - 0.5 * notchW, holeCenterY + 0.5 * notchW, 0.5 * lz));
    GeometryCorner vR24 = new GeometryCorner("vR24", Mesh.BPV_FFF, new IPoint3d(+0.5 * holeCenterY + 0.5 * notchW, holeCenterY + 0.5 * notchW, 0.5 * lz));
    GeometryCorner vR25 = new GeometryCorner("vR25", Mesh.BPV_FFF, new IPoint3d(-0.5 * holeCenterY - 0.5 * notchW, holeCenterY - 0.5 * notchW, 0.5 * lz));
    GeometryCorner vR26 = new GeometryCorner("vR26", Mesh.BPV_FFF, new IPoint3d(+0.5 * holeCenterY + 0.5 * notchW, holeCenterY - 0.5 * notchW, 0.5 * lz));
    cornersGeometry.add(vR1);
    cornersGeometry.add(vR2);
    cornersGeometry.add(vR3);
    cornersGeometry.add(vR4);
    cornersGeometry.add(vR5);
    cornersGeometry.add(vR6);
    cornersGeometry.add(vR7);
    cornersGeometry.add(vR8);
    cornersGeometry.add(vR9);
    cornersGeometry.add(vR10);
    cornersGeometry.add(vR11);
    cornersGeometry.add(vR12);
    cornersGeometry.add(vR13);
    cornersGeometry.add(vR14);
    cornersGeometry.add(vR15);
    cornersGeometry.add(vR16);
    cornersGeometry.add(vR17);
    cornersGeometry.add(vR18);
    cornersGeometry.add(vR19);
    cornersGeometry.add(vR20);
    cornersGeometry.add(vR21);
    cornersGeometry.add(vR22);
    cornersGeometry.add(vR23);
    cornersGeometry.add(vR24);
    cornersGeometry.add(vR25);
    cornersGeometry.add(vR26);
    GeometryCorner vL1 = new GeometryCorner("vL1", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, 0.0, -0.5 * lz));
    GeometryCorner vL2 = new GeometryCorner("vL2", Mesh.BPV_FFF, new IPoint3d(-0.5 * notchW, 0.0, -0.5 * lz));
    GeometryCorner vL3 = new GeometryCorner("vL3", Mesh.BPV_FFF, new IPoint3d(+0.5 * notchW, 0.0, -0.5 * lz));
    GeometryCorner vL4 = new GeometryCorner("vL4", Mesh.BPV_FFF, new IPoint3d(+0.5 * lx, 0.0, -0.5 * lz));
    GeometryCorner vL5 = new GeometryCorner("vL5", Mesh.BPV_FFF, new IPoint3d(+0.5 * lx, holeCenterY + 0.5 * holeDiam, -0.5 * lz));
    GeometryCorner vL6 = new GeometryCorner("vL6", Mesh.BPV_FFF, new IPoint3d(+0.5 * lx, notchY, -0.5 * lz));
    GeometryCorner vL7 = new GeometryCorner("vL7", Mesh.BPV_FFF, new IPoint3d(+0.5 * lx, ly, -0.5 * lz));
    GeometryCorner vL8 = new GeometryCorner("vL8", Mesh.BPV_FFF, new IPoint3d(+0.25 * lx, ly, -0.5 * lz));
    GeometryCorner vL9 = new GeometryCorner("vL9", Mesh.BPV_FFF, new IPoint3d(+0.5 * notchW, ly, -0.5 * lz));
    GeometryCorner vL10 = new GeometryCorner("vL10", Mesh.BPV_FFF, new IPoint3d(-0.5 * notchW, ly, -0.5 * lz));
    GeometryCorner vL11 = new GeometryCorner("vL11", Mesh.BPV_FFF, new IPoint3d(-0.25 * lx, ly, -0.5 * lz));
    GeometryCorner vL12 = new GeometryCorner("vL12", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, ly, -0.5 * lz));
    GeometryCorner vL13 = new GeometryCorner("vL13", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, notchY, -0.5 * lz));
    GeometryCorner vL14 = new GeometryCorner("vL14", Mesh.BPV_FFF, new IPoint3d(-0.5 * lx, holeCenterY + 0.5 * holeDiam, -0.5 * lz));
    GeometryCorner vL15 = new GeometryCorner("vL15", Mesh.BPV_FFF, new IPoint3d(-0.5 * notchW, 0.5 * holeCenterY, -0.5 * lz));
    GeometryCorner vL16 = new GeometryCorner("vL16", Mesh.BPV_FFF, new IPoint3d(+0.5 * notchW, 0.5 * holeCenterY, -0.5 * lz));
    GeometryCorner vL17 = new GeometryCorner("vL17", Mesh.BPV_FFF, new IPoint3d(-0.5 * notchW, 1.5 * holeCenterY, -0.5 * lz));
    GeometryCorner vL18 = new GeometryCorner("vL18", Mesh.BPV_FFF, new IPoint3d(+0.5 * notchW, 1.5 * holeCenterY, -0.5 * lz));
    GeometryCorner vL19 = new GeometryCorner("vL19", Mesh.BPV_FFF, new IPoint3d(-0.5 * notchW, notchY, -0.5 * lz));
    GeometryCorner vL20 = new GeometryCorner("vL20", Mesh.BPV_FFF, new IPoint3d(+0.5 * notchW, notchY, -0.5 * lz));
    GeometryCorner vL21 = new GeometryCorner("vL21", Mesh.BPV_FFF, new IPoint3d(-0.25 * lx, notchY, -0.5 * lz));
    GeometryCorner vL22 = new GeometryCorner("vL22", Mesh.BPV_FFF, new IPoint3d(+0.25 * lx, notchY, -0.5 * lz));
    GeometryCorner vL23 = new GeometryCorner("vL23", Mesh.BPV_FFF, new IPoint3d(-0.5 * holeCenterY - 0.5 * notchW, holeCenterY + 0.5 * notchW, -0.5 * lz));
    GeometryCorner vL24 = new GeometryCorner("vL24", Mesh.BPV_FFF, new IPoint3d(+0.5 * holeCenterY + 0.5 * notchW, holeCenterY + 0.5 * notchW, -0.5 * lz));
    GeometryCorner vL25 = new GeometryCorner("vL25", Mesh.BPV_FFF, new IPoint3d(-0.5 * holeCenterY - 0.5 * notchW, holeCenterY - 0.5 * notchW, -0.5 * lz));
    GeometryCorner vL26 = new GeometryCorner("vL26", Mesh.BPV_FFF, new IPoint3d(+0.5 * holeCenterY + 0.5 * notchW, holeCenterY - 0.5 * notchW, -0.5 * lz));
    cornersGeometry.add(vL1);
    cornersGeometry.add(vL2);
    cornersGeometry.add(vL3);
    cornersGeometry.add(vL4);
    cornersGeometry.add(vL5);
    cornersGeometry.add(vL6);
    cornersGeometry.add(vL7);
    cornersGeometry.add(vL8);
    cornersGeometry.add(vL9);
    cornersGeometry.add(vL10);
    cornersGeometry.add(vL11);
    cornersGeometry.add(vL12);
    cornersGeometry.add(vL13);
    cornersGeometry.add(vL14);
    cornersGeometry.add(vL15);
    cornersGeometry.add(vL16);
    cornersGeometry.add(vL17);
    cornersGeometry.add(vL18);
    cornersGeometry.add(vL19);
    cornersGeometry.add(vL20);
    cornersGeometry.add(vL21);
    cornersGeometry.add(vL22);
    cornersGeometry.add(vL23);
    cornersGeometry.add(vL24);
    cornersGeometry.add(vL25);
    cornersGeometry.add(vL26);

    // ------------------------- edges lines

    ArrayList<GeometryEdge> edgesGeometry = new ArrayList<GeometryEdge>();

    GeometryEdge eLR1 = new GeometryLine("eLR1", Mesh.BPV_FFF, vL1, vR1, neZ, Shapes.LINEAR);
    GeometryEdge eLR2 = new GeometryLine("eLR2", Mesh.BPV_FFF, vL2, vR2, neZ, Shapes.LINEAR);
    GeometryEdge eLR3 = new GeometryLine("eLR3", Mesh.BPV_FFF, vL3, vR3, neZ, Shapes.LINEAR);
    GeometryEdge eLR4 = new GeometryLine("eLR4", Mesh.BPV_FFF, vL4, vR4, neZ, Shapes.LINEAR);
    GeometryEdge eLR5 = new GeometryLine("eLR5", Mesh.BPV_FFF, vL5, vR5, neZ, Shapes.LINEAR);
    GeometryEdge eLR6 = new GeometryLine("eLR6", Mesh.BPV_FFF, vL6, vR6, neZ, Shapes.LINEAR);
    GeometryEdge eLR7 = new GeometryLine("eLR7", Mesh.BPV_FFF, vL7, vR7, neZ, Shapes.LINEAR);
    GeometryEdge eLR8 = new GeometryLine("eLR8", Mesh.BPV_FFF, vL8, vR8, neZ, Shapes.LINEAR);
    GeometryEdge eLR9 = new GeometryLine("eLR9", Mesh.BPV_FFF, vL9, vR9, neZ, Shapes.LINEAR);
    GeometryEdge eLR10 = new GeometryLine("eLR10", Mesh.BPV_FFF, vL10, vR10, neZ, Shapes.LINEAR);
    GeometryEdge eLR11 = new GeometryLine("eLR11", Mesh.BPV_FFF, vL11, vR11, neZ, Shapes.LINEAR);
    GeometryEdge eLR12 = new GeometryLine("eLR12", Mesh.BPV_FFF, vL12, vR12, neZ, Shapes.LINEAR);
    GeometryEdge eLR13 = new GeometryLine("eLR13", Mesh.BPV_FFF, vL13, vR13, neZ, Shapes.LINEAR);
    GeometryEdge eLR14 = new GeometryLine("eLR14", Mesh.BPV_FFF, vL14, vR14, neZ, Shapes.LINEAR);
    GeometryEdge eLR15 = new GeometryLine("eLR15", Mesh.BPV_FFF, vL15, vR15, neZ, Shapes.LINEAR);
    GeometryEdge eLR16 = new GeometryLine("eLR16", Mesh.BPV_FFF, vL16, vR16, neZ, Shapes.LINEAR);
    GeometryEdge eLR17 = new GeometryLine("eLR17", Mesh.BPV_FFF, vL17, vR17, neZ, Shapes.LINEAR);
    GeometryEdge eLR18 = new GeometryLine("eLR18", Mesh.BPV_FFF, vL18, vR18, neZ, Shapes.LINEAR);
    GeometryEdge eLR19 = new GeometryLine("eLR19", Mesh.BPV_FFF, vL19, vR19, neZ, Shapes.LINEAR);
    GeometryEdge eLR20 = new GeometryLine("eLR20", Mesh.BPV_FFF, vL20, vR20, neZ, Shapes.LINEAR);
    GeometryEdge eLR21 = new GeometryLine("eLR21", Mesh.BPV_FFF, vL21, vR21, neZ, Shapes.LINEAR);
    GeometryEdge eLR22 = new GeometryLine("eLR22", Mesh.BPV_FFF, vL22, vR22, neZ, Shapes.LINEAR);
    GeometryEdge eLR23 = new GeometryLine("eLR23", Mesh.BPV_FFF, vL23, vR23, neZ, Shapes.LINEAR);
    GeometryEdge eLR24 = new GeometryLine("eLR24", Mesh.BPV_FFF, vL24, vR24, neZ, Shapes.LINEAR);
    GeometryEdge eLR25 = new GeometryLine("eLR25", Mesh.BPV_FFF, vL25, vR25, neZ, Shapes.LINEAR);
    GeometryEdge eLR26 = new GeometryLine("eLR26", Mesh.BPV_FFF, vL26, vR26, neZ, Shapes.LINEAR);
    edgesGeometry.add(eLR1);
    edgesGeometry.add(eLR2);
    edgesGeometry.add(eLR3);
    edgesGeometry.add(eLR4);
    edgesGeometry.add(eLR5);
    edgesGeometry.add(eLR6);
    edgesGeometry.add(eLR7);
    edgesGeometry.add(eLR8);
    edgesGeometry.add(eLR9);
    edgesGeometry.add(eLR10);
    edgesGeometry.add(eLR11);
    edgesGeometry.add(eLR12);
    edgesGeometry.add(eLR13);
    edgesGeometry.add(eLR14);
    edgesGeometry.add(eLR15);
    edgesGeometry.add(eLR16);
    edgesGeometry.add(eLR17);
    edgesGeometry.add(eLR18);
    edgesGeometry.add(eLR19);
    edgesGeometry.add(eLR20);
    edgesGeometry.add(eLR21);
    edgesGeometry.add(eLR22);
    edgesGeometry.add(eLR23);
    edgesGeometry.add(eLR24);
    edgesGeometry.add(eLR25);
    edgesGeometry.add(eLR26);
    GeometryEdge eL1 = new GeometryLine("eL1", Mesh.BPV_FFF, vL1, vL2, ndiv, Shapes.LINEAR);
    GeometryEdge eL2 = new GeometryLine("eL2", Mesh.BPV_FFF, vL3, vL4, ndiv, Shapes.LINEAR);    
    GeometryEdge eL3 = new GeometryLine("eL3", Mesh.BPV_FFF, vL4, vL5, 2, Shapes.LINEAR);
    GeometryEdge eL4 = new GeometryLine("eL4", Mesh.BPV_FFF, vL5, vL6, ndiv, Shapes.LINEAR);
    GeometryEdge eL5 = new GeometryLine("eL5", Mesh.BPV_FFF, vL6, vL7, nCellsY, Shapes.LINEAR);
    GeometryEdge eL6 = new GeometryLine("eL6", Mesh.BPV_FFF, vL8, vL7, ndiv, Shapes.LINEAR);
    GeometryEdge eL7 = new GeometryLine("eL7", Mesh.BPV_FFF, vL9, vL8, ndiv, Shapes.LINEAR);
    GeometryEdge eL8 = new GeometryLine("eL8", Mesh.BPV_FFF, vL10, vL9, 1, Shapes.LINEAR);
    GeometryEdge eL9 = new GeometryLine("eL9", Mesh.BPV_FFF, vL11, vL10, ndiv, Shapes.LINEAR);
    GeometryEdge eL10 = new GeometryLine("eL10", Mesh.BPV_FFF, vL12, vL11, ndiv, Shapes.LINEAR);
    GeometryEdge eL11 = new GeometryLine("eL11", Mesh.BPV_FFF, vL13, vL12, nCellsY, Shapes.LINEAR);
    GeometryEdge eL12 = new GeometryLine("eL12", Mesh.BPV_FFF, vL14, vL13, ndiv, Shapes.LINEAR);
    GeometryEdge eL13 = new GeometryLine("eL13", Mesh.BPV_FFF, vL1, vL14, 2, Shapes.LINEAR);
    GeometryEdge eL14 = new GeometryLine("eL14", Mesh.BPV_FFF, vL2, vL15, ndiv, Shapes.LINEAR);
    GeometryEdge eL15 = new GeometryLine("eL15", Mesh.BPV_FFF, vL3, vL16, ndiv, Shapes.LINEAR);
    GeometryEdge eL16 = new GeometryCircle("eL16", Mesh.BPV_FFF, vL15, vL25, holeDiam, centereL16, -0.5 * Math.PI, -Math.PI, ndiv, Shapes.LINEAR);
    GeometryEdge eL17 = new GeometryCircle("eL17", Mesh.BPV_FFF, vL16, vL26, holeDiam, centereL17, -0.5 * Math.PI, 0, ndiv, Shapes.LINEAR);
    GeometryEdge eL18 = new GeometryLine("eL18", Mesh.BPV_FFF, vL25, vL23, 2, Shapes.LINEAR);
    GeometryEdge eL19 = new GeometryLine("eL19", Mesh.BPV_FFF, vL26, vL24, 2, Shapes.LINEAR);
    GeometryEdge eL20 = new GeometryCircle("eL20", Mesh.BPV_FFF, vL23, vL17, holeDiam, centereL20, Math.PI, 0.5 * Math.PI, ndiv, Shapes.LINEAR);
    GeometryEdge eL21 = new GeometryCircle("eL21", Mesh.BPV_FFF, vL24, vL18, holeDiam, centereL21, 0, 0.5 * Math.PI, ndiv, Shapes.LINEAR);
    GeometryEdge eL22 = new GeometryLine("eL22", Mesh.BPV_FFF, vL17, vL19, ndiv, Shapes.LINEAR);
    GeometryEdge eL23 = new GeometryLine("eL23", Mesh.BPV_FFF, vL18, vL20, ndiv, Shapes.LINEAR);
    GeometryEdge eL24 = new GeometryLine("eL24", Mesh.BPV_FFF, vL19, vL20, 1, Shapes.LINEAR);
    GeometryEdge eL25 = new GeometryLine("eL25", Mesh.BPV_FFF, vL1, vL25, ndiv, Shapes.LINEAR);
    GeometryEdge eL26 = new GeometryLine("eL26", Mesh.BPV_FFF, vL26, vL4, ndiv, Shapes.LINEAR);
    GeometryEdge eL27 = new GeometryLine("eL27", Mesh.BPV_FFF, vL14, vL23, ndiv, Shapes.LINEAR);
    GeometryEdge eL28 = new GeometryLine("eL28", Mesh.BPV_FFF, vL24, vL5, ndiv, Shapes.LINEAR);
    GeometryEdge eL29 = new GeometryLine("eL29", Mesh.BPV_FFF, vL23, vL21, ndiv, Shapes.LINEAR);
    GeometryEdge eL30 = new GeometryLine("eL30", Mesh.BPV_FFF, vL24, vL22, ndiv, Shapes.LINEAR);
    GeometryEdge eL31 = new GeometryLine("eL31", Mesh.BPV_FFF, vL13, vL21, ndiv, Shapes.LINEAR);
    GeometryEdge eL32 = new GeometryLine("eL32", Mesh.BPV_FFF, vL22, vL6, ndiv, Shapes.LINEAR);
    GeometryEdge eL33 = new GeometryLine("eL33", Mesh.BPV_FFF, vL21, vL19, ndiv, Shapes.LINEAR);
    GeometryEdge eL34 = new GeometryLine("eL34", Mesh.BPV_FFF, vL20, vL22, ndiv, Shapes.LINEAR);
    GeometryEdge eL35 = new GeometryLine("eL35", Mesh.BPV_FFF, vL21, vL11, nCellsY, Shapes.LINEAR);
    GeometryEdge eL36 = new GeometryLine("eL36", Mesh.BPV_FFF, vL19, vL10, nCellsY, Shapes.LINEAR);
    GeometryEdge eL37 = new GeometryLine("eL37", Mesh.BPV_FFF, vL20, vL9, nCellsY, Shapes.LINEAR);
    GeometryEdge eL38 = new GeometryLine("eL38", Mesh.BPV_FFF, vL22, vL8, nCellsY, Shapes.LINEAR);
    edgesGeometry.add(eL1);
    edgesGeometry.add(eL2);
    edgesGeometry.add(eL3);
    edgesGeometry.add(eL4);
    edgesGeometry.add(eL5);
    edgesGeometry.add(eL6);
    edgesGeometry.add(eL7);
    edgesGeometry.add(eL8);
    edgesGeometry.add(eL9);
    edgesGeometry.add(eL10);
    edgesGeometry.add(eL11);
    edgesGeometry.add(eL12);
    edgesGeometry.add(eL13);
    edgesGeometry.add(eL14);
    edgesGeometry.add(eL15);
    edgesGeometry.add(eL16);
    edgesGeometry.add(eL17);
    edgesGeometry.add(eL18);
    edgesGeometry.add(eL19);
    edgesGeometry.add(eL20);
    edgesGeometry.add(eL21);
    edgesGeometry.add(eL22);
    edgesGeometry.add(eL23);
    edgesGeometry.add(eL24);
    edgesGeometry.add(eL25);
    edgesGeometry.add(eL26);
    edgesGeometry.add(eL27);
    edgesGeometry.add(eL28);
    edgesGeometry.add(eL29);
    edgesGeometry.add(eL30);
    edgesGeometry.add(eL31);
    edgesGeometry.add(eL32);
    edgesGeometry.add(eL33);
    edgesGeometry.add(eL34);
    edgesGeometry.add(eL35);
    edgesGeometry.add(eL36);
    edgesGeometry.add(eL37);
    edgesGeometry.add(eL38);
    GeometryEdge eR1 = new GeometryLine("eR1", Mesh.BPV_FFF, vR1, vR2, ndiv, Shapes.LINEAR);
    GeometryEdge eR2 = new GeometryLine("eR2", Mesh.BPV_FFF, vR3, vR4, ndiv, Shapes.LINEAR);    
    GeometryEdge eR3 = new GeometryLine("eR3", Mesh.BPV_FFF, vR4, vR5, 2, Shapes.LINEAR);
    GeometryEdge eR4 = new GeometryLine("eR4", Mesh.BPV_FFF, vR5, vR6, ndiv, Shapes.LINEAR);
    GeometryEdge eR5 = new GeometryLine("eR5", Mesh.BPV_FFF, vR6, vR7, nCellsY, Shapes.LINEAR);
    GeometryEdge eR6 = new GeometryLine("eR6", Mesh.BPV_FFF, vR8, vR7, ndiv, Shapes.LINEAR);
    GeometryEdge eR7 = new GeometryLine("eR7", Mesh.BPV_FFF, vR9, vR8, ndiv, Shapes.LINEAR);
    GeometryEdge eR8 = new GeometryLine("eR8", Mesh.BPV_FFF, vR10, vR9, 1, Shapes.LINEAR);
    GeometryEdge eR9 = new GeometryLine("eR9", Mesh.BPV_FFF, vR11, vR10, ndiv, Shapes.LINEAR);
    GeometryEdge eR10 = new GeometryLine("eR10", Mesh.BPV_FFF, vR12, vR11, ndiv, Shapes.LINEAR);
    GeometryEdge eR11 = new GeometryLine("eR11", Mesh.BPV_FFF, vR13, vR12, nCellsY, Shapes.LINEAR);
    GeometryEdge eR12 = new GeometryLine("eR12", Mesh.BPV_FFF, vR14, vR13, ndiv, Shapes.LINEAR);
    GeometryEdge eR13 = new GeometryLine("eR13", Mesh.BPV_FFF, vR1, vR14, 2, Shapes.LINEAR);
    GeometryEdge eR14 = new GeometryLine("eR14", Mesh.BPV_FFF, vR2, vR15, ndiv, Shapes.LINEAR);
    GeometryEdge eR15 = new GeometryLine("eR15", Mesh.BPV_FFF, vR3, vR16, ndiv, Shapes.LINEAR);
    GeometryEdge eR16 = new GeometryCircle("eR16", Mesh.BPV_FFF, vR15, vR25, holeDiam, centereR16, -0.5 * Math.PI, -Math.PI, ndiv, Shapes.LINEAR);
    GeometryEdge eR17 = new GeometryCircle("eR17", Mesh.BPV_FFF, vR16, vR26, holeDiam, centereR17, -0.5 * Math.PI, 0, ndiv, Shapes.LINEAR);
    GeometryEdge eR18 = new GeometryLine("eR18", Mesh.BPV_FFF, vR25, vR23, 2, Shapes.LINEAR);
    GeometryEdge eR19 = new GeometryLine("eR19", Mesh.BPV_FFF, vR26, vR24, 2, Shapes.LINEAR);
    GeometryEdge eR20 = new GeometryCircle("eR20", Mesh.BPV_FFF, vR23, vR17, holeDiam, centereR20, Math.PI, 0.5 * Math.PI, ndiv, Shapes.LINEAR);
    GeometryEdge eR21 = new GeometryCircle("eR21", Mesh.BPV_FFF, vR24, vR18, holeDiam, centereR21, 0, 0.5 * Math.PI, ndiv, Shapes.LINEAR);
    GeometryEdge eR22 = new GeometryLine("eR22", Mesh.BPV_FFF, vR17, vR19, ndiv, Shapes.LINEAR);
    GeometryEdge eR23 = new GeometryLine("eR23", Mesh.BPV_FFF, vR18, vR20, ndiv, Shapes.LINEAR);
    GeometryEdge eR24 = new GeometryLine("eR24", Mesh.BPV_FFF, vR19, vR20, 1, Shapes.LINEAR);
    GeometryEdge eR25 = new GeometryLine("eR25", Mesh.BPV_FFF, vR1, vR25, ndiv, Shapes.LINEAR);
    GeometryEdge eR26 = new GeometryLine("eR26", Mesh.BPV_FFF, vR26, vR4, ndiv, Shapes.LINEAR);
    GeometryEdge eR27 = new GeometryLine("eR27", Mesh.BPV_FFF, vR14, vR23, ndiv, Shapes.LINEAR);
    GeometryEdge eR28 = new GeometryLine("eR28", Mesh.BPV_FFF, vR24, vR5, ndiv, Shapes.LINEAR);
    GeometryEdge eR29 = new GeometryLine("eR29", Mesh.BPV_FFF, vR23, vR21, ndiv, Shapes.LINEAR);
    GeometryEdge eR30 = new GeometryLine("eR30", Mesh.BPV_FFF, vR24, vR22, ndiv, Shapes.LINEAR);
    GeometryEdge eR31 = new GeometryLine("eR31", Mesh.BPV_FFF, vR13, vR21, ndiv, Shapes.LINEAR);
    GeometryEdge eR32 = new GeometryLine("eR32", Mesh.BPV_FFF, vR22, vR6, ndiv, Shapes.LINEAR);
    GeometryEdge eR33 = new GeometryLine("eR33", Mesh.BPV_FFF, vR21, vR19, ndiv, Shapes.LINEAR);
    GeometryEdge eR34 = new GeometryLine("eR34", Mesh.BPV_FFF, vR20, vR22, ndiv, Shapes.LINEAR);
    GeometryEdge eR35 = new GeometryLine("eR35", Mesh.BPV_FFF, vR21, vR11, nCellsY, Shapes.LINEAR);
    GeometryEdge eR36 = new GeometryLine("eR36", Mesh.BPV_FFF, vR19, vR10, nCellsY, Shapes.LINEAR);
    GeometryEdge eR37 = new GeometryLine("eR37", Mesh.BPV_FFF, vR20, vR9, nCellsY, Shapes.LINEAR);
    GeometryEdge eR38 = new GeometryLine("eR38", Mesh.BPV_FFF, vR22, vR8, nCellsY, Shapes.LINEAR);
    edgesGeometry.add(eR1);
    edgesGeometry.add(eR2);
    edgesGeometry.add(eR3);
    edgesGeometry.add(eR4);
    edgesGeometry.add(eR5);
    edgesGeometry.add(eR6);
    edgesGeometry.add(eR7);
    edgesGeometry.add(eR8);
    edgesGeometry.add(eR9);
    edgesGeometry.add(eR10);
    edgesGeometry.add(eR11);
    edgesGeometry.add(eR12);
    edgesGeometry.add(eR13);
    edgesGeometry.add(eR14);
    edgesGeometry.add(eR15);
    edgesGeometry.add(eR16);
    edgesGeometry.add(eR17);
    edgesGeometry.add(eR18);
    edgesGeometry.add(eR19);
    edgesGeometry.add(eR20);
    edgesGeometry.add(eR21);
    edgesGeometry.add(eR22);
    edgesGeometry.add(eR23);
    edgesGeometry.add(eR24);
    edgesGeometry.add(eR25);
    edgesGeometry.add(eR26);
    edgesGeometry.add(eR27);
    edgesGeometry.add(eR28);
    edgesGeometry.add(eR29);
    edgesGeometry.add(eR30);
    edgesGeometry.add(eR31);
    edgesGeometry.add(eR32);
    edgesGeometry.add(eR33);
    edgesGeometry.add(eR34);
    edgesGeometry.add(eR35);
    edgesGeometry.add(eR36);
    edgesGeometry.add(eR37);
    edgesGeometry.add(eR38);    

    // ------------------------- boundary surfaces

    ArrayList<GeometrySurface> surfaceGeometry = new ArrayList<GeometrySurface>();

    GeometrySurface s1L = new GeometrySurface("s1L", Mesh.BPV_FFF, eL1, eL25, eL16, eL14, -1, +1, -1, -1);
    GeometrySurface s2L = new GeometrySurface("s2L", Mesh.BPV_FFF, eL2, eL15, eL17, eL26, -1, +1, +1, +1);
    GeometrySurface s3L = new GeometrySurface("s3L", Mesh.BPV_FFF, eL13, eL27, eL18, eL25, +1, +1, -1, -1);
    GeometrySurface s4L = new GeometrySurface("s4L", Mesh.BPV_FFF, eL3, eL26, eL19, eL28, -1, -1, +1, +1);
    GeometrySurface s5L = new GeometrySurface("s5L", Mesh.BPV_FFF, eL12, eL31, eL29, eL27, +1, +1, -1, -1);
    GeometrySurface s6L = new GeometrySurface("s6L", Mesh.BPV_FFF, eL4, eL28, eL30, eL32, -1, -1, +1, +1);
    GeometrySurface s7L = new GeometrySurface("s7L", Mesh.BPV_FFF, eL20, eL29, eL33, eL22, -1, +1, +1, -1);
    GeometrySurface s8L = new GeometrySurface("s8L", Mesh.BPV_FFF, eL21, eL23, eL34, eL30, +1, +1, +1, -1);
    GeometrySurface s9L = new GeometrySurface("s9L", Mesh.BPV_FFF, eL11, eL10, eL35, eL31, +1, +1, -1, -1);
    GeometrySurface s10L = new GeometrySurface("s10L", Mesh.BPV_FFF, eL5, eL32, eL38, eL6, -1, -1, +1, +1);
    GeometrySurface s11L = new GeometrySurface("s11L", Mesh.BPV_FFF, eL9, eL36, eL33, eL35, +1, -1, -1, +1);
    GeometrySurface s12L = new GeometrySurface("s12L", Mesh.BPV_FFF, eL7, eL38, eL34, eL37, +1, -1, -1, +1);
    GeometrySurface s13L = new GeometrySurface("s13L", Mesh.BPV_FFF, eL8, eL37, eL24, eL36, +1, -1, -1, +1);
    surfaceGeometry.add(s1L);
    surfaceGeometry.add(s2L);
    surfaceGeometry.add(s3L);
    surfaceGeometry.add(s4L);
    surfaceGeometry.add(s5L);
    surfaceGeometry.add(s6L);
    surfaceGeometry.add(s7L);
    surfaceGeometry.add(s8L);
    surfaceGeometry.add(s9L);
    surfaceGeometry.add(s10L);
    surfaceGeometry.add(s11L);
    surfaceGeometry.add(s12L);
    surfaceGeometry.add(s13L);
    GeometrySurface s1R = new GeometrySurface("s1R", Mesh.BPV_FFF, eR1, eR14, eR16, eR25, +1, +1, +1, -1);
    GeometrySurface s2R = new GeometrySurface("s2R", Mesh.BPV_FFF, eR2, eR26, eR17, eR15, +1, -1, -1, -1);
    GeometrySurface s3R = new GeometrySurface("s3R", Mesh.BPV_FFF, eR13, eR25, eR18, eR27, -1, +1, +1, -1);
    GeometrySurface s4R = new GeometrySurface("s4R", Mesh.BPV_FFF, eR3, eR28, eR19, eR26, +1, -1, -1, +1);
    GeometrySurface s5R = new GeometrySurface("s5R", Mesh.BPV_FFF, eR12, eR27, eR29, eR31, -1, +1, +1, -1);
    GeometrySurface s6R = new GeometrySurface("s6R", Mesh.BPV_FFF, eR4, eR32, eR30, eR28, +1, -1, -1, +1);
    GeometrySurface s7R = new GeometrySurface("s7R", Mesh.BPV_FFF, eR20, eR22, eR33, eR29, +1, +1, -1, -1);
    GeometrySurface s8R = new GeometrySurface("s8R", Mesh.BPV_FFF, eR21, eR30, eR34, eR23, -1, +1, -1, -1);
    GeometrySurface s9R = new GeometrySurface("s9R", Mesh.BPV_FFF, eR11, eR31, eR35, eR10, -1, +1, +1, -1);
    GeometrySurface s10R = new GeometrySurface("s10R", Mesh.BPV_FFF, eR5, eR6, eR38, eR32, +1, -1, -1, +1);
    GeometrySurface s11R = new GeometrySurface("s11R", Mesh.BPV_FFF, eR9, eR35, eR33, eR36, -1, -1, +1, +1);
    GeometrySurface s12R = new GeometrySurface("s12R", Mesh.BPV_FFF, eR7, eR37, eR34, eR38, -1, -1, +1, +1);
    GeometrySurface s13R = new GeometrySurface("s13R", Mesh.BPV_FFF, eR8, eR36, eR24, eR37, -1, -1, +1, +1);
    surfaceGeometry.add(s1R);
    surfaceGeometry.add(s2R);
    surfaceGeometry.add(s3R);
    surfaceGeometry.add(s4R);
    surfaceGeometry.add(s5R);
    surfaceGeometry.add(s6R);
    surfaceGeometry.add(s7R);
    surfaceGeometry.add(s8R);
    surfaceGeometry.add(s9R);
    surfaceGeometry.add(s10R);
    surfaceGeometry.add(s11R);
    surfaceGeometry.add(s12R);
    surfaceGeometry.add(s13R);
    GeometrySurface s1LR = new GeometrySurface("s1LR", Mesh.BPV_FFF, eLR1, eL1, eLR2, eR1, -1, +1, +1, -1);
    GeometrySurface s2LR = new GeometrySurface("s2LR", Mesh.BPV_FFF, eLR3, eL2, eLR4, eR2, -1, +1, +1, -1);
    GeometrySurface s3LR = new GeometrySurface("s3LR", Mesh.BPV_FFF, eLR4, eL3, eLR5, eR3, -1, +1, +1, -1);
    GeometrySurface s4LR = new GeometrySurface("s4LR", Mesh.BPV_FFF, eLR5, eL4, eLR6, eR4, -1, +1, +1, -1);
    GeometrySurface s5LR = new GeometrySurface("s5LR", Mesh.BPV_FFF, eLR6, eL5, eLR7, eR5, -1, +1, +1, -1);
    GeometrySurface s6LR = new GeometrySurface("s6LR", Mesh.BPV_FFF, eLR7, eL6, eLR8, eR6, -1, -1, +1, +1);
    GeometrySurface s7LR = new GeometrySurface("s7LR", Mesh.BPV_FFF, eLR8, eL7, eLR9, eR7, -1, -1, +1, +1);
    GeometrySurface s8LR = new GeometrySurface("s8LR", Mesh.BPV_TTT, eLR9, eL8, eLR10, eR8, -1, -1, +1, +1);   //BPV_TTT
    GeometrySurface s9LR = new GeometrySurface("s9LR", Mesh.BPV_FFF, eLR10, eL9, eLR11, eR9, -1, -1, +1, +1);
    GeometrySurface s10LR = new GeometrySurface("s10LR", Mesh.BPV_FFF, eLR11, eL10, eLR12, eR10, -1, -1, +1, +1);
    GeometrySurface s11LR = new GeometrySurface("s11LR", Mesh.BPV_FFF, eLR12, eL11, eLR13, eR11, -1, -1, +1, +1);
    GeometrySurface s12LR = new GeometrySurface("s12LR", Mesh.BPV_FFF, eLR13, eL12, eLR14, eR12, -1, -1, +1, +1);
    GeometrySurface s13LR = new GeometrySurface("s13LR", Mesh.BPV_FFF, eLR14, eL13, eLR1, eR13, -1, -1, +1, +1);
    GeometrySurface s14LR = new GeometrySurface("s14LR", Mesh.BPV_FFF, eLR2, eL14, eLR15, eR14, -1, +1, +1, -1);
    GeometrySurface s15LR = new GeometrySurface("s15LR", Mesh.BPV_FFF, eLR3, eR15, eLR16, eL15, +1, +1, -1, -1);
    GeometrySurface s16LR = new GeometrySurface("s16LR", Mesh.BPV_FFF, eL16, eLR25, eR16, eLR15, +1, +1, -1, -1);
    GeometrySurface s17LR = new GeometrySurface("s17LR", Mesh.BPV_FFF, eR17, eLR26, eL17, eLR16, +1, -1, -1, +1);
    GeometrySurface s18LR = new GeometrySurface("s18LR", Mesh.BPV_FFF, eLR25, eL18, eLR23, eR18, -1, +1, +1, -1);
    GeometrySurface s19LR = new GeometrySurface("s19LR", Mesh.BPV_FFF, eLR26, eR19, eLR24, eL19, +1, +1, -1, -1);
    GeometrySurface s20LR = new GeometrySurface("s20LR", Mesh.BPV_FFF, eL20, eLR17, eR20, eLR23, +1, +1, -1, -1);
    GeometrySurface s21LR = new GeometrySurface("s21LR", Mesh.BPV_FFF, eR21, eLR18, eL21, eLR24, +1, -1, -1, +1);
    GeometrySurface s22LR = new GeometrySurface("s22LR", Mesh.BPV_FFF, eLR17, eL22, eLR19, eR22, -1, +1, +1, -1);
    GeometrySurface s23LR = new GeometrySurface("s23LR", Mesh.BPV_FFF, eLR18, eR23, eLR20, eL23, +1, +1, -1, -1);
    GeometrySurface s24LR = new GeometrySurface("s24LR", Mesh.BPV_FFF, eLR19, eL24, eLR20, eR24, -1, +1, +1, -1);
    surfaceGeometry.add(s1LR);
    surfaceGeometry.add(s2LR);
    surfaceGeometry.add(s3LR);
    surfaceGeometry.add(s4LR);
    surfaceGeometry.add(s5LR);
    surfaceGeometry.add(s6LR);
    surfaceGeometry.add(s7LR);
    surfaceGeometry.add(s8LR);
    surfaceGeometry.add(s9LR);
    surfaceGeometry.add(s10LR);
    surfaceGeometry.add(s11LR);
    surfaceGeometry.add(s12LR);
    surfaceGeometry.add(s13LR);
    surfaceGeometry.add(s14LR);
    surfaceGeometry.add(s15LR);
    surfaceGeometry.add(s16LR);
    surfaceGeometry.add(s17LR);
    surfaceGeometry.add(s18LR);
    surfaceGeometry.add(s19LR);
    surfaceGeometry.add(s20LR);
    surfaceGeometry.add(s21LR);
    surfaceGeometry.add(s22LR);
    surfaceGeometry.add(s23LR);
    surfaceGeometry.add(s24LR);
    
    // ------------------------- internal surfaces that delimit a volume
    String internal = new String();
    GeometrySurface si37 = new GeometrySurface("si37", eLR20, eL37, eLR9, eR37, -1, +1, +1, -1, internal);
    GeometrySurface si36 = new GeometrySurface("si36", eLR19, eR36, eLR10, eL36, +1, +1, -1, -1, internal);
    surfaceGeometry.add(si37);
    surfaceGeometry.add(si36);

    // ------------------------- volumes (to be discretized in cells) : a surface followed by its opposite

    ArrayList<GeometryVolume> volumeGeometry = new ArrayList<GeometryVolume>();
    GeometryVolume volumA = new GeometryVolume("volumA", si37, si36, s13L, s13R, s8LR, s24LR);
    
    volumeGeometry.add(volumA);
    // -------------------------

    BemMesh boundaryI = new BemMesh3D(model, discretizationFactor, cornersGeometry, edgesGeometry, surfaceGeometry, volumeGeometry);
    bemMesh.add(boundaryI);

  } // ------------------------- end of:  setUpGeometryAndDiscretizationParameters
    

  @Override
  public void setUpLoadings(ArrayList<BemMesh> bemMesh) {

    BemModel model = bemMesh.get(0).getModel();
    ArrayList<GeometrySurface> surfaceGeometry = bemMesh.get(0).getSurfaceGeometry();
    double force = f / (notchW * lz);
    double[] dload1 = new double[] { +1.0 * force, 0.0, 0.0 };
    double[] dload2 = new double[] { -1.0 * force, 0.0, 0.0 };
    BemLoadings.applyConstantLoad(dload1, Geometry.getGeometrySurface("s19LR", surfaceGeometry), model);
    BemLoadings.applyConstantLoad(dload2, Geometry.getGeometrySurface("s18LR", surfaceGeometry), model);

  }  // ------------------------ end setUpLoadings


  @Override
  public void setParticularBoundaryConditions(ArrayList<BemMesh> mesh) {

    BemModel model = mesh.get(0).getModel();
    BemMesh.setParticularNodeBoundaryConditionAlongArbitraryLine(model, new IPoint3d(-0.5 * notchW, ly, -0.5 * lz),
        new IPoint3d(-0.5 * notchW, ly, +0.5 * lz), Mesh.BPV_TTT);
    BemMesh.setParticularNodeBoundaryConditionAlongArbitraryLine(model, new IPoint3d(+0.5 * notchW, ly, -0.5 * lz),
        new IPoint3d(+0.5 * notchW, ly, +0.5 * lz), Mesh.BPV_TTT);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(-0.5 * notchW, ly, -0.5 * lz), Mesh.BPV_TTT);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(-0.5 * notchW, ly, +0.5 * lz), Mesh.BPV_TTT);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(+0.5 * notchW, ly, -0.5 * lz), Mesh.BPV_TTT);
    BemMesh.setParticularNodeBoundaryConditionAtArbitraryPoint(model, new IPoint3d(+0.5 * notchW, ly, +0.5 * lz), Mesh.BPV_TTT);

  }  // ------------------------- end setParticularBoundaryConditions

  @Override
  public void activateParticularCells(BemModel model) {

    if (SolverPreDefinedModel.getProgressiveCellActivation()) {      //-- for progressive activation of cells
      
      //-- start region
      double tol = 0.001;
      double x1 = -0.5 * notchW - tol;
      double x2 = +0.5 * notchW + tol;
      double y1 = notchY - tol;
      double y2 = notchY + tol;
      double z1 = -0.5 * lz - tol;
      double z2 = +0.5 * lz + tol;

      for (int i = 0; i < model.getElementsList().size(); i++) {
        BemElement elem = (BemElement) model.getElementsList().get(i);

        if (elem.isInternal() && elem instanceof Bem3dCellWithEmbeddedDiscont) {
          int count = 0;
          ArrayList<ElementNode> initDiscontElemFace = new ArrayList<ElementNode>();

          for (int j = 0; j < elem.getIncidence().size(); j++) {
            IPoint3d pt = elem.getIncidence().get(j).getNode().getPoint();
            if (pt.getX() > x1 && pt.getX() < x2 && pt.getY() > y1 && pt.getY() < y2 && pt.getZ() > z1 && pt.getZ() < z2) {
              count++;
              initDiscontElemFace.add(elem.getIncidence().get(j));
            }

            if (count > 3) {    // mín. 4 points to compose a face of hexahedral cell
              elem.setActive(true);
              for (int k = 0; k < elem.getIncidence().size(); k++) {
                ((BemNode) elem.getIncidence().get(k).getNode()).setActive(true);
              }
              ((Bem3dCellWithEmbeddedDiscont) elem).setGeomIncOfDiscontInitialFace(initDiscontElemFace);
              initDiscontElemFace.clear();
            }
          }
        }
      }
      
    } else {         //-- for activation of all cells non progressively
      
      for (int i = 0; i < model.getElementsList().size(); i++) {
        BemElement elem = (BemElement) model.getElementsList().get(i);

        if (elem.isInternal() && elem instanceof Bem3dCellWithEmbeddedDiscont) {
          int count = 0;
          ArrayList<ElementNode> initDiscontElemFace = new ArrayList<ElementNode>();

          double bottonZCoord = 1E+100;
          for (int j = 0; j < elem.getIncidence().size(); j++) {
            if (elem.getIncidence().get(j).getNode().getPoint().getY() < bottonZCoord) {
              bottonZCoord = elem.getIncidence().get(j).getNode().getPoint().getY();
            }
          }

          for (int j = 0; j < elem.getIncidence().size(); j++) {
            IPoint3d pt = elem.getIncidence().get(j).getNode().getPoint();

            if ((pt.getY() > bottonZCoord - 0.00001) && (pt.getY() < bottonZCoord + 0.00001) ) {
              count++;
              initDiscontElemFace.add(elem.getIncidence().get(j));
            }

            if (count > 3) {    // mín. 4 points to compose a face of hexahedral cell
              elem.setActive(true);
              for (int k = 0; k < elem.getIncidence().size(); k++) {
                ((BemNode) elem.getIncidence().get(k).getNode()).setActive(true);
              }
              ((Bem3dCellWithEmbeddedDiscont) elem).setGeomIncOfDiscontInitialFace(initDiscontElemFace);
              initDiscontElemFace.clear();
            }
          }
        }
      }
    }  // -- end if-else
    
  }  // ------------------------- end activateParticularCells


  @Override
  public boolean setIterativeStrategyParameters(StaticEquilibriumPath solution) {

    if (SolverPreDefinedModel.getIterativeStrategy().equals(IterativeStrategySelector.DISPLACEMENT_CONTROL)) {
      IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(solution, dispCtrlParameters);
      return true;
    }
    return false;
  }

  
}  // ======================================================================  end of class BemCsda3DEChaves
