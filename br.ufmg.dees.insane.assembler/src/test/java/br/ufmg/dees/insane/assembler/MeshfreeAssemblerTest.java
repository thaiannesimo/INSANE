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

package br.ufmg.dees.insane.assembler;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneStressMfree;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DomainLineValue;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DomainValue;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.Values;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.QuadrilateralIntCell;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.problemdriver.MeshfreeSolidMechProbDriver;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.values.PointValue;

/**
 * A class for testing the MeshfreeAssembler class.
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class MeshfreeAssemblerTest {
  
  private MeshfreeModel model;
  private MeshfreeAssembler assembler;

  /**
   * @throws java.lang.Exception
   */
  @Before
  public void setUp() throws Exception {
    
    /*
     * Initializing the model and the assembler
     */
    model = new MeshfreeModel();
    assembler = new MeshfreeAssembler();
    
    /*
     * Setting the nodes
     */
    MeshfreeNode n1 = new MeshfreeNode(new IPoint3d(0.0, 1.0));
    MeshfreeNode n2 = new MeshfreeNode(new IPoint3d(1.0, 0.0));
    MeshfreeNode n3 = new MeshfreeNode(new IPoint3d(2.0, 1.0));
    MeshfreeNode n4 = new MeshfreeNode(new IPoint3d(1.0, 2.0));
    MeshfreeNode n5 = new MeshfreeNode(new IPoint3d(3.0, 2.0));
    MeshfreeNode n6 = new MeshfreeNode(new IPoint3d(3.0, 0.0));
    MeshfreeNode n7 = new MeshfreeNode(new IPoint3d(4.0, 1.0));
    
    model.add(n1);
    model.add(n2);
    model.add(n3);
    model.add(n4);
    model.add(n5);
    model.add(n6);
    model.add(n7);
    
    /*
     * Setting the vertices
     */
    IPoint3d v1 = new IPoint3d(0.0, 0.0);
    IPoint3d v2 = new IPoint3d(2.0, 0.0);
    IPoint3d v3 = new IPoint3d(4.0, 0.0);
    IPoint3d v4 = new IPoint3d(4.0, 2.0);
    IPoint3d v5 = new IPoint3d(2.0, 2.0);
    IPoint3d v6 = new IPoint3d(0.0, 2.0);
    
    /*
     * Initialization of the degeneration to be assigned to the integration cells
     */
    PrescribedDegeneration dg = new PrescribedDegeneration();
    dg.setThickness(1.0);
    
    /*
     * Setting material, analysis model and constitutive model
     */
    Material mat = new LinearElasticIsotropic();
    mat.setMaterialValues(Material.ELASTICITY, 2100.0);
    mat.setMaterialValues(Material.POISSON, 0.25);
    ConstitutiveModel cm = new LinearElasticConstModel();
    AnalysisModel am = new PlaneStressMfree();
    MeshfreeSolidMechProbDriver pbd = new MeshfreeSolidMechProbDriver();
    
    dg.setMaterial(mat);
    
    
    /*
     * Setting the integration cells
     */
    QuadrilateralIntCell ic1 = new QuadrilateralIntCell();
    ic1.addVertex(v1);
    ic1.addVertex(v2);
    ic1.addVertex(v5);
    ic1.addVertex(v6);
    ic1.addDegeneration(dg);
    ic1.setAnalysisModel(am);
    ic1.setConstitutiveModel(cm);
    ic1.setMaterial(mat);
    ic1.setShape(new Q4());
    
    QuadrilateralIntCell ic2 = new QuadrilateralIntCell();
    ic2.addVertex(v2);
    ic2.addVertex(v3);
    ic2.addVertex(v4);
    ic2.addVertex(v5);
    ic2.addDegeneration(dg);
    ic2.setAnalysisModel(am);
    ic2.setConstitutiveModel(cm);
    ic2.setMaterial(mat);
    ic2.setShape(new Q4());
    
    /*
     * Setting the integration domain
     */
    IntegrationDomain intDom = new IntegrationDomain();
    int[] integrationOrder = {1, 1, 0}; 
    intDom.setIntegrationOrder(integrationOrder);
    intDom.addIntegrationCell(ic1);
    intDom.addIntegrationCell(ic2);
    
    /*
     * Initialization of the integration domain
     */
    intDom.init();
    
    /*
     * Setting the support domains
     */
    SupportDomain sd1 = new SupportDomain();
    sd1.addNode(n1);
    sd1.addNode(n3);
    sd1.addNode(n2);
    sd1.addNode(n4);
    sd1.setDegeneration(intDom.getIntegrationCells().get(0).getDegenerations().get(0));
    sd1.setAnalysisModel(am);
    sd1.setProblemDriver(pbd);
    
    
    sd1.init();
    
    SupportDomain sd2 = new SupportDomain();
    sd2.addNode(n5);
    sd2.addNode(n7);
    sd2.addNode(n3);
    sd2.addNode(n6);
    sd2.setDegeneration(intDom.getIntegrationCells().get(1).getDegenerations().get(0));
    sd2.setAnalysisModel(am);
    sd2.setProblemDriver(pbd);
    
    sd2.init();
    
    /*
     * Assign the support domains to the degenerations
     */
    intDom.getIntegrationCells().get(0).getDegenerations().get(0).setMeshFreeValues(Degeneration.SUPPORT_DOMAIN, sd1);
    intDom.getIntegrationCells().get(1).getDegenerations().get(0).setMeshFreeValues(Degeneration.SUPPORT_DOMAIN, sd2);
    
    /*
     * Assign the integration cell to the degeneration
     */
    intDom.getIntegrationCells().get(0).getDegenerations().get(0).setMeshFreeValues(Degeneration.INTEGRATION_CELL, ic1);
    intDom.getIntegrationCells().get(1).getDegenerations().get(0).setMeshFreeValues(Degeneration.INTEGRATION_CELL, ic2);
    
    /*
     * Setting the shape functions values 
     */
    double[] nVec1 = {0.25, 0.25, 0.25, 0.25};
    IVector shape1 = new IVector(nVec1);
    double[] nVec2 = {0.25, 0.25, 0.25, 0.25};
    IVector shape2 = new IVector(nVec2);
    intDom.getIntegrationCells().get(0).getDegenerations().get(0)
      .setMeshFreeValues(Degeneration.MESHFREE_SHAPE_FUNCTIONS, shape1);
    intDom.getIntegrationCells().get(1).getDegenerations().get(0)
      .setMeshFreeValues(Degeneration.MESHFREE_SHAPE_FUNCTIONS, shape2);
    
    /*
     * Setting the shape functions derivatives
     */
    IMatrix shapeDer1 = new IMatrix(2, 4);
    shapeDer1.setElement(0, 0, 0.1);
    shapeDer1.setElement(1, 0, 0.5);
    shapeDer1.setElement(0, 1, 1.0);
    shapeDer1.setElement(1, 1, 0.25);
    shapeDer1.setElement(0, 2, 0.1);
    shapeDer1.setElement(1, 2, 0.5);
    shapeDer1.setElement(0, 3, 0.1);
    shapeDer1.setElement(1, 3, 0.5);
    
    IMatrix shapeDer2 = new IMatrix(2, 4);
    shapeDer2.setElement(0, 0, 0.1);
    shapeDer2.setElement(1, 0, 0.5);
    shapeDer2.setElement(0, 1, 0.1);
    shapeDer2.setElement(1, 1, 0.5);
    shapeDer2.setElement(0, 2, 1.0);
    shapeDer2.setElement(1, 2, 0.25);
    shapeDer2.setElement(0, 3, 0.1);
    shapeDer2.setElement(1, 3, 0.5);
    
    intDom.getIntegrationCells().get(0).getDegenerations().get(0)
      .setMeshFreeValues(Degeneration.MESHFREE_SHAPE_FUNCTIONS_FIRST_DERIVATIVE, shapeDer1);
    intDom.getIntegrationCells().get(1).getDegenerations().get(0)
      .setMeshFreeValues(Degeneration.MESHFREE_SHAPE_FUNCTIONS_FIRST_DERIVATIVE, shapeDer2);
    
    intDom.getIntegrationCells().get(0).getDegenerations().get(0)
      .setMeshFreeValues(Degeneration.MESHFREE_SHAPE_FUNCTIONS_SECOND_DERIVATIVE, null);
    intDom.getIntegrationCells().get(1).getDegenerations().get(0)
      .setMeshFreeValues(Degeneration.MESHFREE_SHAPE_FUNCTIONS_SECOND_DERIVATIVE, null);
    
    /*
     * Adding the integration domain to the model
     */
    model.addIntegrationDomain(intDom);
    
    /*
     * Setting the loads
     * 
     */
    Values loadValues = new Values();
    
    /*
     * First line load
     */
    DomainLineValue loadLine1 = new DomainLineValue();
    loadLine1.getIntegrationPoints().add(new PrescribedDegeneration());
    
    //Point values 
    PointValue pt1L1 = new PointValue();
    pt1L1.setCoord(new IPoint3d(0.5, 1.5));
    DoublePointValues dpValpt1L1 = new DoublePointValues();
    dpValpt1L1.addPointValue(0.0);
    dpValpt1L1.addPointValue(1.0);
    pt1L1.setValue(dpValpt1L1);
    
    PointValue pt2L1 = new PointValue();
    pt2L1.setCoord(new IPoint3d(2.5, 1.5));
    DoublePointValues dpValpt2L1 = new DoublePointValues();
    dpValpt2L1.addPointValue(0.0);
    dpValpt2L1.addPointValue(1.0);
    pt2L1.setValue(dpValpt2L1);
    
    loadLine1.addValue(pt1L1);
    loadLine1.addValue(pt2L1);
    
    //Attributes
    loadLine1.setNature(DomainValue.DUAL_VARIABLE);
    int[] loadLineIntOrder = {1, 0, 0};
    loadLine1.setIntegrationOrder(loadLineIntOrder);
    loadLine1.setBaseAnalysisModel(am);
    
    //Setting the constitutive model and the material of the integration cell
    loadLine1.getIntCell().setConstitutiveModel(cm);
    loadLine1.getIntCell().setMaterial(mat);
    
    loadLine1.init();
    
    //Support domain
    SupportDomain load1Sd = new SupportDomain();
    load1Sd.setDegeneration(loadLine1.getIntegrationPoints().get(0));
    load1Sd.setAnalysisModel(loadLine1.getIntCell().getAnalysisModel());
    
    load1Sd.addNode(n1);
    load1Sd.addNode(n3);
    load1Sd.addNode(n4);
    load1Sd.addNode(n5);
    
    load1Sd.setProblemDriver(new MeshfreeSolidMechProbDriver());
    load1Sd.setAnalysisModel(loadLine1.getBaseAnalysisModel());
    
    loadLine1.getIntCell().getDegenerations().get(0).getMeshFreeValues().put(Degeneration.SUPPORT_DOMAIN, load1Sd);
    
    //Setting the shape functions
    double[] load1ShapeVector = {0.25, 0.25, 0.25, 0.25};
    IVector load1ShapeFunctions = new IVector(load1ShapeVector);
    load1Sd.getDegeneration().setMeshFreeValues(Degeneration.MESHFREE_SHAPE_FUNCTIONS, load1ShapeFunctions);
    load1Sd.getDegeneration().setMeshFreeValues(Degeneration.MESHFREE_SHAPE_FUNCTIONS_FIRST_DERIVATIVE, new IMatrix(2, 4));
    
    /*
     * Second line load
     */
    DomainLineValue loadLine2 = new DomainLineValue();
    loadLine2.getIntegrationPoints().add(new PrescribedDegeneration());
    
    //Point values 
    PointValue pt1L2 = new PointValue();
    pt1L2.setCoord(new IPoint3d(3.5, 1.0));
    DoublePointValues dpValpt1L2 = new DoublePointValues();
    dpValpt1L2.addPointValue(1.0);
    dpValpt1L2.addPointValue(0.0);
    pt1L2.setValue(dpValpt1L2);
    
    PointValue pt2L2 = new PointValue();
    pt2L2.setCoord(new IPoint3d(3.5, 0.5));
    DoublePointValues dpValpt2L2 = new DoublePointValues();
    dpValpt2L2.addPointValue(1.0);
    dpValpt2L2.addPointValue(0.0);
    pt2L2.setValue(dpValpt2L2);
    
    loadLine2.addValue(pt1L2);
    loadLine2.addValue(pt2L2);
    
    //Attributes
    loadLine2.setNature(DomainValue.DUAL_VARIABLE);
    loadLine2.setIntegrationOrder(loadLineIntOrder);
    loadLine2.setBaseAnalysisModel(am);
    
    //Setting the constitutive model and the material of the integration cell
    loadLine2.getIntCell().setConstitutiveModel(cm);
    loadLine2.getIntCell().setMaterial(mat);
    
    loadLine2.init();
    
    //Support domain
    SupportDomain load2Sd = new SupportDomain();
    load2Sd.setDegeneration(loadLine2.getIntegrationPoints().get(0));
    load2Sd.setAnalysisModel(loadLine2.getIntCell().getAnalysisModel());
    
    load2Sd.addNode(n5);
    load2Sd.addNode(n6);
    load2Sd.addNode(n7);
    
    load2Sd.setProblemDriver(new MeshfreeSolidMechProbDriver());
    load2Sd.setAnalysisModel(loadLine2.getBaseAnalysisModel());
    
    loadLine2.getIntCell().getDegenerations().get(0).getMeshFreeValues().put(Degeneration.SUPPORT_DOMAIN, load2Sd);
    
    //Setting the shape functions
    double[] load2ShapeVector = {0.25, 0.25, 0.25};
    IVector load2ShapeFunctions = new IVector(load2ShapeVector);
    load2Sd.getDegeneration().setMeshFreeValues(Degeneration.MESHFREE_SHAPE_FUNCTIONS, load2ShapeFunctions);
    load2Sd.getDegeneration().setMeshFreeValues(Degeneration.MESHFREE_SHAPE_FUNCTIONS_FIRST_DERIVATIVE, new IMatrix(2, 3));
    
    //Adding the load lines to the Values object
    loadValues.addLineValue(loadLine1);
    loadValues.addLineValue(loadLine2);
    
    model.addMeshfreeLoading(loadValues);
    
    /*
     * Setting the assembler
     */
    assembler.setModel(model);
    /*
     * I'm not calling assembler.init(). That method indeed calls the init() 
     * metod of the data manager!
     */
    assembler.numberEquations();
    assembler.initLoading();
//    assembler.init();
    assembler.setSizeOfXu(14);
    
    
    
  }

  /**
   * Test method for {@link br.ufmg.dees.insane.assembler.MeshfreeAssembler#getCuu()}.
   * @throws Exception 
   */
  @Test
  public void testGetCuu() throws Exception {
    
    IMatrix kuu = this.assembler.getCuu();
    
    
    System.out.println("----------------------------------------");
    System.out.println("Testing the method getCuu() of the class MeshfreeAssembler");
    System.out.println(kuu.toString());
    System.out.println("----------------------------------------");
    
    //First row
    assertEquals(929.60, kuu.getElement(0, 0), 0.0);
    assertEquals(280.0, kuu.getElement(0, 1), 0.0);
    assertEquals(929.60, kuu.getElement(0, 2), 0.0);
    assertEquals(280.0, kuu.getElement(0, 3), 0.0);
    assertEquals(1316.0, kuu.getElement(0, 4), 0.0);
    assertEquals(1736.0, kuu.getElement(0, 5), 0.0);
    assertEquals(929.60, kuu.getElement(0, 6), 0.0);
    assertEquals(280.0, kuu.getElement(0, 7), 0.0);
    assertEquals(0.0, kuu.getElement(0, 8), 0.0);
    assertEquals(0.0, kuu.getElement(0, 9), 0.0);
    assertEquals(0.0, kuu.getElement(0, 10), 0.0);
    assertEquals(0.0, kuu.getElement(0, 11), 0.0);
    assertEquals(0.0, kuu.getElement(0, 12), 0.0);
    assertEquals(0.0, kuu.getElement(0, 13), 0.0);
    
    //Second row
    assertEquals(280.00, kuu.getElement(1, 0), 0.0);
    assertEquals(2273.60, kuu.getElement(1, 1), 0.0);
    assertEquals(280.00, kuu.getElement(1, 2), 0.0);
    assertEquals(2273.60, kuu.getElement(1, 3), 0.0);
    assertEquals(1204.00, kuu.getElement(1, 4), 0.0);
    assertEquals(1456.00, kuu.getElement(1, 5), 0.0);
    assertEquals(280.00, kuu.getElement(1, 6), 0.0);
    assertEquals(2273.60, kuu.getElement(1, 7), 0.0);
    assertEquals(0.0, kuu.getElement(1, 8), 0.0);
    assertEquals(0.0, kuu.getElement(1, 9), 0.0);
    assertEquals(0.0, kuu.getElement(1, 10), 0.0);
    assertEquals(0.0, kuu.getElement(1, 11), 0.0);
    assertEquals(0.0, kuu.getElement(1, 12), 0.0);
    assertEquals(0.0, kuu.getElement(1, 13), 0.0);
    
    //Third row
    assertEquals(929.60, kuu.getElement(2, 0), 0.0);
    assertEquals(280.0, kuu.getElement(2, 1), 0.0);
    assertEquals(929.60, kuu.getElement(2, 2), 0.0);
    assertEquals(280.0, kuu.getElement(2, 3), 0.0);
    assertEquals(1316.0, kuu.getElement(2, 4), 0.0);
    assertEquals(1736.0, kuu.getElement(2, 5), 0.0);
    assertEquals(929.60, kuu.getElement(2, 6), 0.0);
    assertEquals(280.0, kuu.getElement(2, 7), 0.0);
    assertEquals(0.0, kuu.getElement(2, 8), 0.0);
    assertEquals(0.0, kuu.getElement(2, 9), 0.0);
    assertEquals(0.0, kuu.getElement(2, 10), 0.0);
    assertEquals(0.0, kuu.getElement(2, 11), 0.0);
    assertEquals(0.0, kuu.getElement(2, 12), 0.0);
    assertEquals(0.0, kuu.getElement(2, 13), 0.0);
    
    //Fourth row
    assertEquals(280.00, kuu.getElement(3, 0), 0.0);
    assertEquals(2273.60, kuu.getElement(3, 1), 0.0);
    assertEquals(280.00, kuu.getElement(3, 2), 0.0);
    assertEquals(2273.60, kuu.getElement(3, 3), 0.0);
    assertEquals(1204.00, kuu.getElement(3, 4), 0.0);
    assertEquals(1456.00, kuu.getElement(3, 5), 0.0);
    assertEquals(280.00, kuu.getElement(3, 6), 0.0);
    assertEquals(2273.60, kuu.getElement(3, 7), 0.0);
    assertEquals(0.0, kuu.getElement(3, 8), 0.0);
    assertEquals(0.0, kuu.getElement(3, 9), 0.0);
    assertEquals(0.0, kuu.getElement(3, 10), 0.0);
    assertEquals(0.0, kuu.getElement(3, 11), 0.0);
    assertEquals(0.0, kuu.getElement(3, 12), 0.0);
    assertEquals(0.0, kuu.getElement(3, 13), 0.0);
    
    //Fifth row
    assertEquals(1316.00, kuu.getElement(4, 0), 0.0);
    assertEquals(1204.00, kuu.getElement(4, 1), 0.0);
    assertEquals(1316.00, kuu.getElement(4, 2), 0.0);
    assertEquals(1204.00, kuu.getElement(4, 3), 0.0);
    assertEquals(18340.00, kuu.getElement(4, 4), 0.0);
    assertEquals(2800.00, kuu.getElement(4, 5), 0.0);
    assertEquals(1316.00, kuu.getElement(4, 6), 0.0);
    assertEquals(1204.00, kuu.getElement(4, 7), 0.0);
    assertEquals(1316.0, kuu.getElement(4, 8), 0.0);
    assertEquals(1204.0, kuu.getElement(4, 9), 0.0);
    assertEquals(1316.0, kuu.getElement(4, 10), 0.0);
    assertEquals(1204.0, kuu.getElement(4, 11), 0.0);
    assertEquals(1316.0, kuu.getElement(4, 12), 0.0);
    assertEquals(1204.0, kuu.getElement(4, 13), 0.0);
    
    //Sixth row
    assertEquals(1736.00, kuu.getElement(5, 0), 0.0);
    assertEquals(1456.00, kuu.getElement(5, 1), 0.0);
    assertEquals(1736.00, kuu.getElement(5, 2), 0.0);
    assertEquals(1456.00, kuu.getElement(5, 3), 0.0);
    assertEquals(2800.00, kuu.getElement(5, 4), 0.0);
    assertEquals(7840.00, kuu.getElement(5, 5), 0.0);
    assertEquals(1736.00, kuu.getElement(5, 6), 0.0);
    assertEquals(1456.00, kuu.getElement(5, 7), 0.0);
    assertEquals(1736.0, kuu.getElement(5, 8), 0.0);
    assertEquals(1456.0, kuu.getElement(5, 9), 0.0);
    assertEquals(1736.0, kuu.getElement(5, 10), 0.0);
    assertEquals(1456.0, kuu.getElement(5, 11), 0.0);
    assertEquals(1736.0, kuu.getElement(5, 12), 0.0);
    assertEquals(1456.0, kuu.getElement(5, 13), 0.0);
    
    //Seventh row
    assertEquals(929.60, kuu.getElement(6, 0), 0.0);
    assertEquals(280.0, kuu.getElement(6, 1), 0.0);
    assertEquals(929.60, kuu.getElement(6, 2), 0.0);
    assertEquals(280.0, kuu.getElement(6, 3), 0.0);
    assertEquals(1316.0, kuu.getElement(6, 4), 0.0);
    assertEquals(1736.0, kuu.getElement(6, 5), 0.0);
    assertEquals(929.60, kuu.getElement(6, 6), 0.0);
    assertEquals(280.0, kuu.getElement(6, 7), 0.0);
    assertEquals(0.0, kuu.getElement(6, 8), 0.0);
    assertEquals(0.0, kuu.getElement(6, 9), 0.0);
    assertEquals(0.0, kuu.getElement(6, 10), 0.0);
    assertEquals(0.0, kuu.getElement(6, 11), 0.0);
    assertEquals(0.0, kuu.getElement(6, 12), 0.0);
    assertEquals(0.0, kuu.getElement(6, 13), 0.0);
    
    //Eightieth row
    assertEquals(280.00, kuu.getElement(7, 0), 0.0);
    assertEquals(2273.60, kuu.getElement(7, 1), 0.0);
    assertEquals(280.00, kuu.getElement(7, 2), 0.0);
    assertEquals(2273.60, kuu.getElement(7, 3), 0.0);
    assertEquals(1204.00, kuu.getElement(7, 4), 0.0);
    assertEquals(1456.00, kuu.getElement(7, 5), 0.0);
    assertEquals(280.00, kuu.getElement(7, 6), 0.0);
    assertEquals(2273.60, kuu.getElement(7, 7), 0.0);
    assertEquals(0.0, kuu.getElement(7, 8), 0.0);
    assertEquals(0.0, kuu.getElement(7, 9), 0.0);
    assertEquals(0.0, kuu.getElement(7, 10), 0.0);
    assertEquals(0.0, kuu.getElement(7, 11), 0.0);
    assertEquals(0.0, kuu.getElement(7, 12), 0.0);
    assertEquals(0.0, kuu.getElement(7, 13), 0.0);
    
    //Ninth row
    assertEquals(0.00, kuu.getElement(8, 0), 0.0);
    assertEquals(0.00, kuu.getElement(8, 1), 0.0);
    assertEquals(0.00, kuu.getElement(8, 2), 0.0);
    assertEquals(0.00, kuu.getElement(8, 3), 0.0);
    assertEquals(1316.00, kuu.getElement(8, 4), 0.0);
    assertEquals(1736.00, kuu.getElement(8, 5), 0.0);
    assertEquals(0.00, kuu.getElement(8, 6), 0.0);
    assertEquals(0.00, kuu.getElement(8, 7), 0.0);
    assertEquals(929.60, kuu.getElement(8, 8), 0.0);
    assertEquals(280.00, kuu.getElement(8, 9), 0.0);
    assertEquals(929.60, kuu.getElement(8, 10), 0.0);
    assertEquals(280.00, kuu.getElement(8, 11), 0.0);
    assertEquals(929.60, kuu.getElement(8, 12), 0.0);
    assertEquals(280.0, kuu.getElement(8, 13), 0.0);
    
    //Tenth row
    assertEquals(0.00, kuu.getElement(9, 0), 0.0);
    assertEquals(0.00, kuu.getElement(9, 1), 0.0);
    assertEquals(0.00, kuu.getElement(9, 2), 0.0);
    assertEquals(0.00, kuu.getElement(9, 3), 0.0);
    assertEquals(1204.00, kuu.getElement(9, 4), 0.0);
    assertEquals(1456.00, kuu.getElement(9, 5), 0.0);
    assertEquals(0.00, kuu.getElement(9, 6), 0.0);
    assertEquals(0.00, kuu.getElement(9, 7), 0.0);
    assertEquals(280.00, kuu.getElement(9, 8), 0.0);
    assertEquals(2273.60, kuu.getElement(9, 9), 0.0);
    assertEquals(280.00, kuu.getElement(9, 10), 0.0);
    assertEquals(2273.60, kuu.getElement(9, 11), 0.0);
    assertEquals(280.00, kuu.getElement(9, 12), 0.0);
    assertEquals(2273.60, kuu.getElement(9, 13), 0.0);
    
    //Eleventh row
    assertEquals(0.00, kuu.getElement(10, 0), 0.0);
    assertEquals(0.00, kuu.getElement(10, 1), 0.0);
    assertEquals(0.00, kuu.getElement(10, 2), 0.0);
    assertEquals(0.00, kuu.getElement(10, 3), 0.0);
    assertEquals(1316.00, kuu.getElement(10, 4), 0.0);
    assertEquals(1736.00, kuu.getElement(10, 5), 0.0);
    assertEquals(0.00, kuu.getElement(10, 6), 0.0);
    assertEquals(0.00, kuu.getElement(10, 7), 0.0);
    assertEquals(929.60, kuu.getElement(10, 8), 0.0);
    assertEquals(280.00, kuu.getElement(10, 9), 0.0);
    assertEquals(929.60, kuu.getElement(10, 10), 0.0);
    assertEquals(280.00, kuu.getElement(10, 11), 0.0);
    assertEquals(929.60, kuu.getElement(10, 12), 0.0);
    assertEquals(280.0, kuu.getElement(10, 13), 0.0);
    
    //Twelfth row
    assertEquals(0.00, kuu.getElement(11, 0), 0.0);
    assertEquals(0.00, kuu.getElement(11, 1), 0.0);
    assertEquals(0.00, kuu.getElement(11, 2), 0.0);
    assertEquals(0.00, kuu.getElement(11, 3), 0.0);
    assertEquals(1204.00, kuu.getElement(11, 4), 0.0);
    assertEquals(1456.00, kuu.getElement(11, 5), 0.0);
    assertEquals(0.00, kuu.getElement(11, 6), 0.0);
    assertEquals(0.00, kuu.getElement(11, 7), 0.0);
    assertEquals(280.00, kuu.getElement(11, 8), 0.0);
    assertEquals(2273.60, kuu.getElement(11, 9), 0.0);
    assertEquals(280.00, kuu.getElement(11, 10), 0.0);
    assertEquals(2273.60, kuu.getElement(11, 11), 0.0);
    assertEquals(280.00, kuu.getElement(11, 12), 0.0);
    assertEquals(2273.60, kuu.getElement(11, 13), 0.0);
    
    //Thirteenth row
    assertEquals(0.00, kuu.getElement(12, 0), 0.0);
    assertEquals(0.00, kuu.getElement(12, 1), 0.0);
    assertEquals(0.00, kuu.getElement(12, 2), 0.0);
    assertEquals(0.00, kuu.getElement(12, 3), 0.0);
    assertEquals(1316.00, kuu.getElement(12, 4), 0.0);
    assertEquals(1736.00, kuu.getElement(12, 5), 0.0);
    assertEquals(0.00, kuu.getElement(12, 6), 0.0);
    assertEquals(0.00, kuu.getElement(12, 7), 0.0);
    assertEquals(929.60, kuu.getElement(12, 8), 0.0);
    assertEquals(280.00, kuu.getElement(12, 9), 0.0);
    assertEquals(929.60, kuu.getElement(12, 10), 0.0);
    assertEquals(280.00, kuu.getElement(12, 11), 0.0);
    assertEquals(929.60, kuu.getElement(12, 12), 0.0);
    assertEquals(280.0, kuu.getElement(12, 13), 0.0);
    
    //Fourteenth row
    assertEquals(0.00, kuu.getElement(13, 0), 0.0);
    assertEquals(0.00, kuu.getElement(13, 1), 0.0);
    assertEquals(0.00, kuu.getElement(13, 2), 0.0);
    assertEquals(0.00, kuu.getElement(13, 3), 0.0);
    assertEquals(1204.00, kuu.getElement(13, 4), 0.0);
    assertEquals(1456.00, kuu.getElement(13, 5), 0.0);
    assertEquals(0.00, kuu.getElement(13, 6), 0.0);
    assertEquals(0.00, kuu.getElement(13, 7), 0.0);
    assertEquals(280.00, kuu.getElement(13, 8), 0.0);
    assertEquals(2273.60, kuu.getElement(13, 9), 0.0);
    assertEquals(280.00, kuu.getElement(13, 10), 0.0);
    assertEquals(2273.60, kuu.getElement(13, 11), 0.0);
    assertEquals(280.00, kuu.getElement(13, 12), 0.0);
    assertEquals(2273.60, kuu.getElement(13, 13), 0.0);
    
  }

  /**
   * Test method for {@link br.ufmg.dees.insane.assembler.MeshfreeAssembler#getEp()}.
   */
  @Test
  public void testGetEp() {
    
    this.model.addCurrentMeshfreeLoading(this.model.getMeshfreeLoadings().get(0));

    IVector feq = this.assembler.getEp();
    
    System.out.println("----------------------------------------");
    System.out.println("Testing the method getEp() of the class MeshfreeAssembler");
    System.out.println(feq.toString());
    System.out.println("----------------------------------------");
    
    assertEquals(0.0, feq.getElement(0), 0.0);
    assertEquals(0.5, feq.getElement(1), 0.0);
    assertEquals(0.0, feq.getElement(2), 0.0);
    assertEquals(0.0, feq.getElement(3), 0.0);
    assertEquals(0.0, feq.getElement(4), 0.0);
    assertEquals(0.5, feq.getElement(5), 0.0);
    assertEquals(0.0, feq.getElement(6), 0.0);
    assertEquals(0.5, feq.getElement(7), 0.0);
    assertEquals(0.125, feq.getElement(8), 0.0);
    assertEquals(0.5, feq.getElement(9), 0.0);
    assertEquals(0.125, feq.getElement(10), 0.0);
    assertEquals(0.0, feq.getElement(11), 0.0);
    assertEquals(0.125, feq.getElement(12), 0.0);
    assertEquals(0.0, feq.getElement(13), 0.0);
    
  }

}
