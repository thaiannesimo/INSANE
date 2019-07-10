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

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.model.discretevalues.DiscreteDomainValue;
import br.ufmg.dees.insane.model.discretevalues.DiscretePointValue;
import br.ufmg.dees.insane.model.discretevalues.meshfreeequivalentvalues.PointLoadEquivalentNodalValue;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.values.PointValue;

/**
 * A JUnit test for the class LoadEquivalentNodalValues for meshfree loads, 
 * considering a point load.
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class LoadEquivalentNodalValuePointValueTest {

  private PointLoadEquivalentNodalValue equivalentNodalVal = new PointLoadEquivalentNodalValue();

  @Before
  public void setUp() throws Exception {

    /*
     * Setting the domain value.
     */
    DiscretePointValue domainValue = new  DiscretePointValue();
    
    //The point 
    IPoint3d point = new IPoint3d(1.0, 0.5);
    
    //Analysis model and constitutive model
    AnalysisModel am = new PlaneStress();
    LinearElasticConstModel cm = new LinearElasticConstModel();
    LinearElasticIsotropic mat = new LinearElasticIsotropic();

    //Setting the initial degeneration (should be the same of the base support domain)
    domainValue.getIntegrationPoints().add(new PrescribedDegeneration());
    Representation rep = new Representation();
    rep.setAnalysisModel(am);
    rep.setCm(cm);
    rep.setCartesianCoords(point);
    
    PrescribedDegeneration dg = new PrescribedDegeneration();
    dg.setRepresentation(rep);
    domainValue.getIntCell().addDegeneration(dg);
    //domainValue.addDegeneration(dg);

    //Setting the point value
    PointValue pt = new PointValue();
    pt.setCoord(point);
    DoublePointValues doublePointVal = new DoublePointValues();
    doublePointVal.addPointValue(1.0);
    doublePointVal.addPointValue(2.0);
    pt.setValue(doublePointVal);

    domainValue.setPointvalue(pt);

    //Setting the attributes
    domainValue.setNature(DiscreteDomainValue.POINT_DUAL_VARIABLE);
    domainValue.setBaseAnalysisModel(am);

    domainValue.init();
    
    /*
     * Setting the support domain
     */
    SupportDomain sd = new SupportDomain();
    sd.setDegeneration(domainValue.getIntegrationPoints().get(0));
    sd.setAnalysisModel(domainValue.getBaseAnalysisModel());
    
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
//    equivalentNodalVal.setIpCounter(0);


  }

  @Test
  public void testGetEquivalentNodalValues() {
    
    IVector feq = this.equivalentNodalVal.getEquivalentNodalValues();
    System.out.println("----------------------------------------");
    System.out.println("Testing the class LoadEquivalentNodalValueTest");
    System.out.println("----------------------------------------");
    
    System.out.println(feq.toString());
    assertTrue(feq.getElement(0) == 0.25);
    assertTrue(feq.getElement(1) == 0.50);
    assertTrue(feq.getElement(2) == 0.25);
    assertTrue(feq.getElement(3) == 0.50);
    assertTrue(feq.getElement(4) == 0.25);
    assertTrue(feq.getElement(5) == 0.50);
    assertTrue(feq.getElement(6) == 0.25);
    assertTrue(feq.getElement(7) == 0.50);
    
    System.out.println("----------------------------------------");
    
  }

}
