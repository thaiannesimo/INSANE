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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.values.PointValue;

/**
 * @author Lapo Gori
 * @since may 2017
 *
 */
public class LoadEquivalentNodalValueTest {
  
  private LoadEquivalentNodalValue eqNodalValue = new LoadEquivalentNodalValue();
  
  private AnalysisModel baseAm = new PlaneStress();

  @Before
  public void setUp() throws Exception {
    
    /*
     * Setting the support domain
     */
    SupportDomain sd = new SupportDomain();
    sd.setAnalysisModel(this.baseAm);
    
    //Nodes
    MeshfreeNode node1 = new MeshfreeNode(new IPoint3d(0.0, 0.0));
    MeshfreeNode node2 = new MeshfreeNode(new IPoint3d(2.0, 0.0));
    MeshfreeNode node3 = new MeshfreeNode(new IPoint3d(2.0, 2.0));
    MeshfreeNode node4 = new MeshfreeNode(new IPoint3d(0.0, 2.0));
    sd.addNode(node1);
    sd.addNode(node2);
    sd.addNode(node3);
    sd.addNode(node4);
    
    //Degeneration
    Degeneration dgSd = new PrescribedDegeneration();
    Representation rep = new Representation();
    rep.setCartesianCoords(new IPoint3d(1.0, 1.0));
    rep.setCm(new LinearElasticConstModel());
    rep.setAnalysisModel(baseAm);

    
    
    dgSd.setRepresentation(rep);
    dgSd.init();
    
    //Shape functions
    double[] aux = {0.25, 0.25, 0.25, 0.25};
    IVector shapeFunct = new IVector(aux);
    dgSd.getMeshFreeValues().put(Degeneration.MESHFREE_SHAPE_FUNCTIONS, shapeFunct);
//    dgSd.setMeshFreeValues(Degeneration.MESHFREE_SHAPE_FUNCTIONS, shapeFunct);
    
    /*
     * Setting the load
     */
    DomainLineValue load = new DomainLineValue();
    load.setNature(DomainValue.DUAL_VARIABLE);
    
    //Values
    PointValue ptValue1 = new PointValue();
    ptValue1.setCoord(1.0, 0.5, 0.0);
    DoublePointValues dbPointVal1 = new DoublePointValues();
    dbPointVal1.addDoublePointValue(0, 1.0);
    dbPointVal1.addDoublePointValue(1, 0.0);
    ptValue1.setValue(dbPointVal1);
    
    PointValue ptValue2 = new PointValue();
    ptValue2.setCoord(1.0, 1.5, 0.0);
    DoublePointValues dbPointVal2 = new DoublePointValues();
    dbPointVal2.addDoublePointValue(0, 2.0);
    dbPointVal2.addDoublePointValue(1, 0.0);
    ptValue2.setValue(dbPointVal2);
    
    load.addValue(ptValue1);
    load.addValue(ptValue2);
    
    int[] intOrd = {1, 0, 0};
    load.setIntegrationOrder(intOrd);
    
    //Init
    load.init(baseAm);
    
    /*
     * Setting the equivalent nodal value 
     */
    eqNodalValue.setSd(sd);
    eqNodalValue.setDomainValue(load);
    eqNodalValue.setIpCounter(0);
    
    
    
  }

  /**
   * Test method for {@link br.ufmg.dees.insane.model.meshfreemodel.generalvalue.LoadEquivalentNodalValue#getEquivalentNodalValues()}.
   */
  @Test
  public void testGetEquivalentNodalValues() {
    
    @SuppressWarnings("unused")
    IVector feq = this.eqNodalValue.getEquivalentNodalValues();
    
    fail("Not yet implemented");
  }

}
