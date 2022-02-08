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

package br.ufmg.dees.insane.model.meshfreemodel.problemdriver;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStressMeshfree;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.meshfreemodel.SmoothedPimMeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.BasisFunctions;
import br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.Polynomial2D;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCellVertex;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NodeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.UnidimensionalIntCell;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.shape.MeshfreeShape;
import br.ufmg.dees.insane.model.meshfreemodel.shape.PimShape;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import org.junit.Before;
import org.junit.Test;

/**
 * A unit test for the class {@link SmoothedPim}, the problem driver for linear elastic 
 * smoothed point interpolation methods.
 * @author Lapo Gori
 * @since december 2017
 *
 */
public class TestSmoothedPim {

  private SmoothedPimMeshfreeModel model;

  private AnalysisModel am;
  private ConstitutiveModel cm;
  private Degeneration dg;
  private Material mat;
  private ProblemDriver pd;

  private MeshfreeShape shape;
  private BasisFunctions bfs;

  private MeshfreeNode node1;
  private MeshfreeNode node2;
  private MeshfreeNode node3;
  private MeshfreeNode node4;
  private MeshfreeNode node5;

  private IntegrationCell ic1;
  private IntegrationCell ic2;
  private IntegrationCell ic3;
  private IntegrationCell ic4;
  private IntegrationCell ic5;
  private IntegrationCell ic6;
  private IntegrationCell ic7;
  private IntegrationCell ic8;

  private double[] normal1;
  private double[] normal2;
  private double[] normal3;
  private double[] normal4;
  private double[] normal5;
  private double[] normal6;
  private double[] normal7;
  private double[] normal8;

  private SupportDomain sd1;
  private SupportDomain sd2;
  private SupportDomain sd3;
  private SupportDomain sd4;
  private SupportDomain sd5;
  private SupportDomain sd6;
  private SupportDomain sd7;
  private SupportDomain sd8;

  private SupportDomain generalSd;

  private int[] intOrd;

  private NodeBasedSmoothingDomain smoothingDomain;

  private final double toll = 1.0E-11;

  @Before
  public void setUp() throws Exception {
    
    model = new SmoothedPimMeshfreeModel();
    
    pd = new SmoothedPim();
    model.setProblemDriver(pd);
    
    shape = new PimShape();
    bfs = new Polynomial2D();
    shape.setBasisFunction(bfs);
    model.setShape(shape);
    
    am = new PlaneStressMeshfree();
    model.add(am);
    model.setGlobalAnalysisModel(am);
    
    cm = new LinearElasticConstModel();
    model.add(cm);
    
    mat = new LinearElasticIsotropic();
    mat.setMaterialValues(Material.ELASTICITY, 10000.0);
    mat.setMaterialValues(Material.POISSON, 0.3);
    model.add(mat);
    
    dg = new PrescribedDegeneration();
    ((PrescribedDegeneration) dg).setMaterial(mat);
    ((PrescribedDegeneration) dg).setThickness(1.0);
    
    node1 = new MeshfreeNode(new IPoint3d(2.10265315896523, 2.15864852369563));
    model.add(node1);
    
    node2 = new MeshfreeNode(new IPoint3d(0.14856325698563, 0.12563698847568));
    model.add(node2);
    
    node3 = new MeshfreeNode(new IPoint3d(3.98658541256325, 0.11412556356589));
    model.add(node3);
    
    node4 = new MeshfreeNode(new IPoint3d(4.35698565214588, 4.15485621548568));
    model.add(node4);
    
    node5 = new MeshfreeNode(new IPoint3d(0.05265965246595, 3.85451256125155));
    model.add(node5);
    
    this.smoothingDomain = new NodeBasedSmoothingDomain();
    intOrd = new int[3];
    intOrd[0] = 1;
    this.smoothingDomain.setIntegrationOrder(intOrd);
    this.smoothingDomain.setAnalysisModel(am);
    this.smoothingDomain.setConstitutiveModel(cm);
    this.smoothingDomain.setDg(dg);
    this.smoothingDomain.setNode(node1);
    this.smoothingDomain.setShapeFunction(shape);
    model.addIntegrationDomain(this.smoothingDomain);
    
    ic1 = new UnidimensionalIntCell();
    ic1.addDegeneration(dg);
    ic1.setAnalysisModel(am);
    ic1.setConstitutiveModel(cm);
    ic1.setMaterial(mat);
    ic1.setLabel("IC-1");
    ic1.setIntegrationDomain(this.smoothingDomain);
    ic1.setShape(new L2());
    ic1.addVertex(new IntegrationCellVertex("1", new IPoint3d(1.07765640571559, 3.00658054247359)));
    ic1.addVertex(new IntegrationCellVertex("2", new IPoint3d(2.17076615452569, 3.38933910014429)));
    normal1 = new double[2];
    normal1[0] = -0.33048129643840;
    normal1[1] = 0.94381254108239;
    ic1.addValue(IntegrationCell.OUTWARD_NORMAL, normal1);
    this.smoothingDomain.addIntegrationCell(ic1);
    
    ic2 = new UnidimensionalIntCell();
    ic2.addDegeneration(dg);
    ic2.setAnalysisModel(am);
    ic2.setConstitutiveModel(cm);
    ic2.setMaterial(mat);
    ic2.setLabel("IC-2");
    ic2.setIntegrationDomain(this.smoothingDomain);
    ic2.setShape(new L2());
    ic2.addVertex(new IntegrationCellVertex("1", new IPoint3d(2.17076615452569, 3.38933910014429)));
    ic2.addVertex(new IntegrationCellVertex("2", new IPoint3d(3.22981940555556, 3.15675236959065)));
    normal2 = new double[2];
    normal2[0] = 0.21450550999621;
    normal2[1] = 0.97672277857193;
    ic2.addValue(IntegrationCell.OUTWARD_NORMAL, normal2);
    this.smoothingDomain.addIntegrationCell(ic2);
    
    ic3 = new UnidimensionalIntCell();
    ic3.addDegeneration(dg);
    ic3.setAnalysisModel(am);
    ic3.setConstitutiveModel(cm);
    ic3.setMaterial(mat);
    ic3.setLabel("IC-3");
    ic3.setIntegrationDomain(this.smoothingDomain);
    ic3.setShape(new L2());
    ic3.addVertex(new IntegrationCellVertex("1", new IPoint3d(3.22981940555556, 3.15675236959065)));
    ic3.addVertex(new IntegrationCellVertex("2", new IPoint3d(3.48207474122479, 2.14254343424907)));
    normal3 = new double[2];
    normal3[0] = 0.97043377868494;
    normal3[1] = 0.24136752305824;
    ic3.addValue(IntegrationCell.OUTWARD_NORMAL, normal3);
    this.smoothingDomain.addIntegrationCell(ic3);
    
    ic4 = new UnidimensionalIntCell();
    ic4.addDegeneration(dg);
    ic4.setAnalysisModel(am);
    ic4.setConstitutiveModel(cm);
    ic4.setMaterial(mat);
    ic4.setLabel("IC-4");
    ic4.setIntegrationDomain(this.smoothingDomain);
    ic4.setShape(new L2());
    ic4.addVertex(new IntegrationCellVertex("1", new IPoint3d(3.48207474122479, 2.14254343424907)));
    ic4.addVertex(new IntegrationCellVertex("2", new IPoint3d(3.04461928576424, 1.13638704363076)));
    normal4 = new double[2];
    normal4[0] = 0.91707133766263;
    normal4[1] = -0.39872316415989;
    ic4.addValue(IntegrationCell.OUTWARD_NORMAL, normal4);
    this.smoothingDomain.addIntegrationCell(ic4);
    
    ic5 = new UnidimensionalIntCell();
    ic5.addDegeneration(dg);
    ic5.setAnalysisModel(am);
    ic5.setConstitutiveModel(cm);
    ic5.setMaterial(mat);
    ic5.setLabel("IC-5");
    ic5.setIntegrationDomain(this.smoothingDomain);
    ic5.setShape(new L2());
    ic5.addVertex(new IntegrationCellVertex("1", new IPoint3d(3.04461928576424, 1.13638704363076)));
    ic5.addVertex(new IntegrationCellVertex("2", new IPoint3d(2.07926727617137, 0.79947035857907)));
    normal5 = new double[2];
    normal5[0] = 0.32951687946693;
    normal5[1] = -0.94414968418487;
    ic5.addValue(IntegrationCell.OUTWARD_NORMAL, normal5);
    this.smoothingDomain.addIntegrationCell(ic5);
    
    ic6 = new UnidimensionalIntCell();
    ic6.addDegeneration(dg);
    ic6.setAnalysisModel(am);
    ic6.setConstitutiveModel(cm);
    ic6.setMaterial(mat);
    ic6.setLabel("IC-6");
    ic6.setIntegrationDomain(this.smoothingDomain);
    ic6.setShape(new L2());
    ic6.addVertex(new IntegrationCellVertex("1", new IPoint3d(2.07926727617137, 0.79947035857907)));
    ic6.addVertex(new IntegrationCellVertex("2", new IPoint3d(1.12560820797543, 1.14214275608566)));
    normal6 = new double[2];
    normal6[0] = -0.33815605075954;
    normal6[1] = -0.94109005166068;
    ic6.addValue(IntegrationCell.OUTWARD_NORMAL, normal6);
    this.smoothingDomain.addIntegrationCell(ic6);
    
    ic7 = new UnidimensionalIntCell();
    ic7.addDegeneration(dg);
    ic7.setAnalysisModel(am);
    ic7.setConstitutiveModel(cm);
    ic7.setMaterial(mat);
    ic7.setLabel("IC-7");
    ic7.setIntegrationDomain(this.smoothingDomain);
    ic7.setShape(new L2());
    ic7.addVertex(new IntegrationCellVertex("1", new IPoint3d(1.12560820797543, 1.14214275608566)));
    ic7.addVertex(new IntegrationCellVertex("2", new IPoint3d(0.76795868947227, 2.04626602447429)));
    normal7 = new double[2];
    normal7[0] = -0.92988846039761;
    normal7[1] = -0.36784161159305;
    ic7.addValue(IntegrationCell.OUTWARD_NORMAL, normal7);
    this.smoothingDomain.addIntegrationCell(ic7);
    
    ic8 = new UnidimensionalIntCell();
    ic8.addDegeneration(dg);
    ic8.setAnalysisModel(am);
    ic8.setConstitutiveModel(cm);
    ic8.setMaterial(mat);
    ic8.setLabel("IC-8");
    ic8.setIntegrationDomain(this.smoothingDomain);
    ic8.setShape(new L2());
    ic8.addVertex(new IntegrationCellVertex("1", new IPoint3d(0.76795868947227, 2.04626602447429)));
    ic8.addVertex(new IntegrationCellVertex("2", new IPoint3d(1.07765640571559, 3.00658054247359)));
    normal8 = new double[2];
    normal8[0] = -0.95173211630080;
    normal8[1] = 0.30692992490404;
    ic8.addValue(IntegrationCell.OUTWARD_NORMAL, normal8);
    this.smoothingDomain.addIntegrationCell(ic8);
    
    model.initKeys();
    model.initIntegrationDomains();
    
    //Setting manually the support domains
    sd1 = new SupportDomain();
    sd1.setAnalysisModel(am);
    sd1.setGlobalAnalysisModel(am);
    sd1.setConstitutiveModel(cm);
    sd1.setProblemDriver(pd);
    sd1.setDegeneration(ic1.getDegenerations().get(0));
    sd1.addNode(node1);
    sd1.addNode(node4);
    sd1.addNode(node5);
    ic1.getDegenerations().get(0).addMeshFreeValue(Degeneration.SUPPORT_DOMAIN, sd1);
    
    sd2 = new SupportDomain();
    sd2.setAnalysisModel(am);
    sd2.setGlobalAnalysisModel(am);
    sd2.setConstitutiveModel(cm);
    sd2.setProblemDriver(pd);
    sd2.setDegeneration(ic2.getDegenerations().get(0));
    sd2.addNode(node1);
    sd2.addNode(node4);
    sd2.addNode(node5);
    ic2.getDegenerations().get(0).addMeshFreeValue(Degeneration.SUPPORT_DOMAIN, sd2);
    
    sd3 = new SupportDomain();
    sd3.setAnalysisModel(am);
    sd3.setGlobalAnalysisModel(am);
    sd3.setConstitutiveModel(cm);
    sd3.setProblemDriver(pd);
    sd3.setDegeneration(ic3.getDegenerations().get(0));
    sd3.addNode(node1);
    sd3.addNode(node3);
    sd3.addNode(node4);
    ic3.getDegenerations().get(0).addMeshFreeValue(Degeneration.SUPPORT_DOMAIN, sd3);
    
    sd4 = new SupportDomain();
    sd4.setAnalysisModel(am);
    sd4.setGlobalAnalysisModel(am);
    sd4.setConstitutiveModel(cm);
    sd4.setProblemDriver(pd);
    sd4.setDegeneration(ic4.getDegenerations().get(0));
    sd4.addNode(node1);
    sd4.addNode(node3);
    sd4.addNode(node4);
    ic4.getDegenerations().get(0).addMeshFreeValue(Degeneration.SUPPORT_DOMAIN, sd4);
    
    sd5 = new SupportDomain();
    sd5.setAnalysisModel(am);
    sd5.setGlobalAnalysisModel(am);
    sd5.setConstitutiveModel(cm);
    sd5.setProblemDriver(pd);
    sd5.setDegeneration(ic5.getDegenerations().get(0));
    sd5.addNode(node1);
    sd5.addNode(node2);
    sd5.addNode(node3);
    ic5.getDegenerations().get(0).addMeshFreeValue(Degeneration.SUPPORT_DOMAIN, sd5);
    
    sd6 = new SupportDomain();
    sd6.setAnalysisModel(am);
    sd6.setGlobalAnalysisModel(am);
    sd6.setConstitutiveModel(cm);
    sd6.setProblemDriver(pd);
    sd6.setDegeneration(ic6.getDegenerations().get(0));
    sd6.addNode(node1);
    sd6.addNode(node2);
    sd6.addNode(node3);
    ic6.getDegenerations().get(0).addMeshFreeValue(Degeneration.SUPPORT_DOMAIN, sd6);
    
    sd7 = new SupportDomain();
    sd7.setAnalysisModel(am);
    sd7.setGlobalAnalysisModel(am);
    sd7.setConstitutiveModel(cm);
    sd7.setProblemDriver(pd);
    sd7.setDegeneration(ic7.getDegenerations().get(0));
    sd7.addNode(node1);
    sd7.addNode(node5);
    sd7.addNode(node2);
    ic7.getDegenerations().get(0).addMeshFreeValue(Degeneration.SUPPORT_DOMAIN, sd7);
    
    sd8 = new SupportDomain();
    sd8.setAnalysisModel(am);
    sd8.setGlobalAnalysisModel(am);
    sd8.setConstitutiveModel(cm);
    sd8.setProblemDriver(pd);
    sd8.setDegeneration(ic8.getDegenerations().get(0));
    sd8.addNode(node1);
    sd8.addNode(node5);
    sd8.addNode(node2);
    ic8.getDegenerations().get(0).addMeshFreeValue(Degeneration.SUPPORT_DOMAIN, sd8);
    
    generalSd = new SupportDomain();
    generalSd.setAnalysisModel(am);
    generalSd.setGlobalAnalysisModel(am);
    generalSd.setConstitutiveModel(cm);
    generalSd.setProblemDriver(pd);
    generalSd.setDegeneration(this.smoothingDomain.getDg());
    generalSd.addNode(node1);
    generalSd.addNode(node2);
    generalSd.addNode(node3);
    generalSd.addNode(node4);
    generalSd.addNode(node5);
    this.smoothingDomain.setValue(this.smoothingDomain.SMOOTHING_AREA, 15.79588885892030);
    this.smoothingDomain.getDg().addMeshFreeValue(Degeneration.SUPPORT_DOMAIN, generalSd);
    
    //Compute the shape functions
    model.computeShapeFunctions();
    
  }

  @Test
  public void testGetCSmoothingDomain() {
    
    try {
      IMatrix k = this.pd.getC(this.smoothingDomain);
      
      assertEquals(9.0103E-27, k.getElement(0, 0), toll);
      assertEquals(0.0000E+00, k.getElement(0, 1), toll);
      assertEquals(9.7115E-13, k.getElement(0, 2), toll);
      assertEquals(9.2337E-13, k.getElement(0, 3), toll);
      assertEquals(1.0389E-12, k.getElement(0, 4), toll);
      assertEquals(-9.9467E-13, k.getElement(0, 5), toll);
      assertEquals(-9.7115E-13, k.getElement(0, 6), toll);
      assertEquals(-9.2337E-13, k.getElement(0, 7), toll);
      assertEquals(-1.0389E-12, k.getElement(0, 8), toll);
      assertEquals(9.9467E-13, k.getElement(0, 9), toll);
      
      assertEquals(0.0000E+00, k.getElement(1, 0), toll);
      assertEquals(2.5744E-26, k.getElement(1, 1), toll);
      assertEquals(7.9146E-13, k.getElement(1, 2), toll);
      assertEquals(2.7747E-12, k.getElement(1, 3), toll);
      assertEquals(-8.5258E-13, k.getElement(1, 4), toll);
      assertEquals(2.9683E-12, k.getElement(1, 5), toll);
      assertEquals(-7.9146E-13, k.getElement(1, 6), toll);
      assertEquals(-2.7747E-12, k.getElement(1, 7), toll);
      assertEquals(8.5258E-13, k.getElement(1, 8), toll);
      assertEquals(-2.9683E-12, k.getElement(1, 9), toll);
      
      assertEquals(9.7115E-13, k.getElement(2, 0), toll);
      assertEquals(7.9146E-13, k.getElement(2, 1), toll);
      assertEquals(375.03411942785300, k.getElement(2, 2), toll);
      assertEquals(184.82813981693800, k.getElement(2, 3), toll);
      assertEquals(-179.26280297389700, k.getElement(2, 4), toll);
      assertEquals(-15.95036315790910, k.getElement(2, 5), toll);
      assertEquals(-375.03411942785300, k.getElement(2, 6), toll);
      assertEquals(-184.82813981693800, k.getElement(2, 7), toll);
      assertEquals(179.26280297389700, k.getElement(2, 8), toll);
      assertEquals(15.95036315790910, k.getElement(2, 9), toll);
      
      assertEquals(9.2337E-13, k.getElement(3, 0), toll);
      assertEquals(2.7747E-12, k.getElement(3, 1), toll);
      assertEquals(184.82813981693800, k.getElement(3, 2), toll);
      assertEquals(393.69073437386400, k.getElement(3, 3), toll);
      assertEquals(14.57466736712140, k.getElement(3, 4), toll);
      assertEquals(217.99824517440100, k.getElement(3, 5), toll);
      assertEquals(-184.82813981693800, k.getElement(3, 6), toll);
      assertEquals(-393.69073437386500, k.getElement(3, 7), toll);
      assertEquals(-14.57466736712140, k.getElement(3, 8), toll);
      assertEquals(-217.99824517440100, k.getElement(3, 9), toll);
      
      assertEquals(1.0389E-12, k.getElement(4, 0), toll);
      assertEquals(-8.5258E-13, k.getElement(4, 1), toll);
      assertEquals(-179.26280297389700, k.getElement(4, 2), toll);
      assertEquals(14.57466736712140, k.getElement(4, 3), toll);
      assertEquals(433.51789212048400, k.getElement(4, 4), toll);
      assertEquals(-212.99313944117000, k.getElement(4, 5), toll);
      assertEquals(179.26280297389700, k.getElement(4, 6), toll);
      assertEquals(-14.57466736712140, k.getElement(4, 7), toll);
      assertEquals(-433.51789212048400, k.getElement(4, 8), toll);
      assertEquals(212.99313944117000, k.getElement(4, 9), toll);
      
      assertEquals(-9.9467E-13, k.getElement(5, 0), toll);
      assertEquals(2.9683E-12, k.getElement(5, 1), toll);
      assertEquals(-15.95036315790910, k.getElement(5, 2), toll);
      assertEquals(217.99824517440100, k.getElement(5, 3), toll);
      assertEquals(-212.99313944117000, k.getElement(5, 4), toll);
      assertEquals(452.06063480192300, k.getElement(5, 5), toll);
      assertEquals(15.95036315790910, k.getElement(5, 6), toll);
      assertEquals(-217.99824517440100, k.getElement(5, 7), toll);
      assertEquals(212.99313944117000, k.getElement(5, 8), toll);
      assertEquals(-452.06063480192300, k.getElement(5, 9), toll);
      
      assertEquals(-9.7115E-13, k.getElement(6, 0), toll);
      assertEquals(-7.9146E-13, k.getElement(6, 1), toll);
      assertEquals(-375.03411942785300, k.getElement(6, 2), toll);
      assertEquals(-184.82813981693800, k.getElement(6, 3), toll);
      assertEquals(179.26280297389700, k.getElement(6, 4), toll);
      assertEquals(15.95036315790910, k.getElement(6, 5), toll);
      assertEquals(375.03411942785300, k.getElement(6, 6), toll);
      assertEquals(184.82813981693800, k.getElement(6, 7), toll);
      assertEquals(-179.26280297389700, k.getElement(6, 8), toll);
      assertEquals(-15.95036315790910, k.getElement(6, 9), toll);
      
      assertEquals(-9.2337E-13, k.getElement(7, 0), toll);
      assertEquals(-2.7747E-12, k.getElement(7, 1), toll);
      assertEquals(-184.82813981693800, k.getElement(7, 2), toll);
      assertEquals(-393.69073437386500, k.getElement(7, 3), toll);
      assertEquals(-14.57466736712140, k.getElement(7, 4), toll);
      assertEquals(-217.99824517440100, k.getElement(7, 5), toll);
      assertEquals(184.82813981693800, k.getElement(7, 6), toll);
      assertEquals(393.69073437386500, k.getElement(7, 7), toll);
      assertEquals(14.57466736712140, k.getElement(7, 8), toll);
      assertEquals(217.99824517440100, k.getElement(7, 9), toll);
      
      assertEquals(-1.0389E-12, k.getElement(8, 0), toll);
      assertEquals(8.5258E-13, k.getElement(8, 1), toll);
      assertEquals(179.26280297389700, k.getElement(8, 2), toll);
      assertEquals(-14.57466736712140, k.getElement(8, 3), toll);
      assertEquals(-433.51789212048400, k.getElement(8, 4), toll);
      assertEquals(212.99313944117000, k.getElement(8, 5), toll);
      assertEquals(-179.26280297389700, k.getElement(8, 6), toll);
      assertEquals(14.57466736712140, k.getElement(8, 7), toll);
      assertEquals(433.51789212048400, k.getElement(8, 8), toll);
      assertEquals(-212.99313944117000, k.getElement(8, 9), toll);
      
      assertEquals(9.9467E-13, k.getElement(9, 0), toll);
      assertEquals(-2.9683E-12, k.getElement(9, 1), toll);
      assertEquals(15.95036315790910, k.getElement(9, 2), toll);
      assertEquals(-217.99824517440100, k.getElement(9, 3), toll);
      assertEquals(212.99313944117000, k.getElement(9, 4), toll);
      assertEquals(-452.06063480192300, k.getElement(9, 5), toll);
      assertEquals(-15.95036315790910, k.getElement(9, 6), toll);
      assertEquals(217.99824517440100, k.getElement(9, 7), toll);
      assertEquals(-212.99313944117000, k.getElement(9, 8), toll);
      assertEquals(452.06063480192400, k.getElement(9, 9), toll);
            
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
    
  }

}
