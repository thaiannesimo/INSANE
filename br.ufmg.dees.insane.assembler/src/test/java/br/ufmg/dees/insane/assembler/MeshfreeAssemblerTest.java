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
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.QuadrilateralIntCell;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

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
    dg.setThickness(0.5);
    
    /*
     * Setting material, analysis model and constitutive model
     */
    Material mat = new LinearElasticIsotropic();
    ConstitutiveModel cm = new LinearElasticConstModel();
    AnalysisModel am = new PlaneStress();
    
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
    
    SupportDomain sd2 = new SupportDomain();
    sd2.addNode(n5);
    sd2.addNode(n7);
    sd2.addNode(n3);
    sd2.addNode(n6);
    sd2.setDegeneration(intDom.getIntegrationCells().get(1).getDegenerations().get(0));
    sd2.setAnalysisModel(am);
    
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
    
    IMatrix Kuu = this.assembler.getCuu();
    System.out.println(Kuu.toString());
    
  }

  /**
   * Test method for {@link br.ufmg.dees.insane.assembler.MeshfreeAssembler#getEp()}.
   */
  @Test
  public void testGetEp() {
    fail("Not yet implemented");
  }

}
