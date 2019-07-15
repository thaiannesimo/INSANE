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

package br.ufmg.dees.insane.model.meshfreemodel.generalvalue;

import static org.junit.Assert.assertTrue;

import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.model.discretevalues.DiscreteDomainValue;
import br.ufmg.dees.insane.model.discretevalues.DiscreteLineValue;
import br.ufmg.dees.insane.model.discretevalues.meshfreeequivalentvalues.FieldLoadEquivalentNodalValue;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.values.PointValue;

import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;

/**
 * A JUnit test for the class LoadEquivalentNodalValues for mesh free loads.
 * 
 * @author Lapo Gori
 * @since may 2017
 *
 */
public class LoadEquivalentNodalValueTest {

  private FieldLoadEquivalentNodalValue equivalentNodalVal = new FieldLoadEquivalentNodalValue();

  /**
   * @throws java.lang.Exception
   */
  @Before
  public void setUp() throws Exception {

    //Setting the point values
    PointValue pt1 = new PointValue();
    pt1.setCoord(new IPoint3d(1.0, 0.5));
    DoublePointValues doublePointVal1 = new DoublePointValues();
    doublePointVal1.addPointValue(1.0);
    doublePointVal1.addPointValue(0.0);
    pt1.setValue(doublePointVal1);

    PointValue pt2 = new PointValue();
    pt2.setCoord(new IPoint3d(1.0, 1.5));
    DoublePointValues doublePointVal2 = new DoublePointValues();
    doublePointVal2.addPointValue(2.0);
    doublePointVal2.addPointValue(0.0);
    pt2.setValue(doublePointVal2);

    ArrayList<PointValue> pointValuesList = new ArrayList<>();
    pointValuesList.add(pt1);
    pointValuesList.add(pt2);

    int[] integrationOrder = {1, 0, 0};

    DiscreteLineValue domainValue = new DiscreteLineValue(pointValuesList, integrationOrder);

    //Setting the initial degeneration (should be the same of the base support domain)
    domainValue.getIntegrationPoints().add(new PrescribedDegeneration());


    //Setting the attributes
    domainValue.setNature(DiscreteDomainValue.FIELD_DUAL_VARIABLE);
    domainValue.setBaseAnalysisModel(new PlaneStress());

    //Setting the constitutive model and the material of the integration cell
    LinearElasticConstModel cm = new LinearElasticConstModel();
    LinearElasticIsotropic mat = new LinearElasticIsotropic();
    domainValue.getIntCell().setConstitutiveModel(cm);
    domainValue.getIntCell().setMaterial(mat);

    domainValue.init();

    /*
     * Setting the support domain
     */
    SupportDomain sd = new SupportDomain();
    sd.setDegeneration(domainValue.getIntegrationPoints().get(0));
    sd.setAnalysisModel(domainValue.getIntCell().getAnalysisModel());

    //Setting the nodes

    MeshfreeNode node1 = new MeshfreeNode(new IPoint3d(0.0, 0.0));
    MeshfreeNode node2 = new MeshfreeNode(new IPoint3d(2.0, 0.0));
    MeshfreeNode node3 = new MeshfreeNode(new IPoint3d(2.0, 2.0));
    MeshfreeNode node4 = new MeshfreeNode(new IPoint3d(0.0, 2.0));

    sd.addNode(node1);
    sd.addNode(node2);
    sd.addNode(node3);
    sd.addNode(node4);

    //Setting the shape functions
    IMatrix shape = new IMatrix(3, 4);
    double[] shapeVector = {0.25, 0.25, 0.25, 0.25};
    shape.setRow(0, shapeVector);

    sd.getDegeneration().addMeshFreeValue(Degeneration.MESHFREE_SHAPE_FUNCTIONS, shape);

    /*
     * Setting the load equivalent nodal values class
     */
    equivalentNodalVal.setDomainValue(domainValue);
    equivalentNodalVal.setSd(sd);
    equivalentNodalVal.setIpCounter(0);

  }

  @Test
  public void test() {

    IVector feq = this.equivalentNodalVal.getEquivalentNodalValues();
    System.out.println("----------------------------------------");
    System.out.println("Testing the class LoadEquivalentNodalValueTest");
    System.out.println("----------------------------------------");

    System.out.println(feq.toString());
    assertTrue(feq.getElement(0) == 0.375);
    assertTrue(feq.getElement(1) == 0.0);
    assertTrue(feq.getElement(2) == 0.375);
    assertTrue(feq.getElement(3) == 0.0);
    assertTrue(feq.getElement(4) == 0.375);
    assertTrue(feq.getElement(5) == 0.0);
    assertTrue(feq.getElement(6) == 0.375);
    assertTrue(feq.getElement(7) == 0.0);

    System.out.println("----------------------------------------");

  }

}
