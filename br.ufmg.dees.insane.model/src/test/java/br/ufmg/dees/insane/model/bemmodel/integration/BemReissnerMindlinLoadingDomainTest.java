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

package br.ufmg.dees.insane.model.bemmodel.integration;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.BemPlateReissnerMindlin;
import br.ufmg.dees.insane.fundamentalsolution.FundamentalSolution;
import br.ufmg.dees.insane.fundamentalsolution.ReissnerMindlinPlate;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.BL2;
import br.ufmg.dees.insane.model.femmodel.shape.BQ4;
import br.ufmg.dees.insane.model.femmodel.shape.BU1;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import junit.framework.TestCase;

import java.util.HashMap;

/**
 * A test of the integrations for ReissnerMindlin solutions.
 * 
 * @author Adimar Fernandes Maia.
 * @since September 2012.
 */
public class BemReissnerMindlinLoadingDomainTest extends TestCase {

  private BemModel model = new BemModel();
  private BemProblemDriver problemDriver = new BemProblemDriver();
  private FundamentalSolution fs = new ReissnerMindlinPlate();

  private AnalysisModel am = new BemPlateReissnerMindlin();
  private Material mat = new LinearElasticIsotropic();
  private ConstitutiveModel cm = new LinearElasticConstModel();

  private BemNode cp1 = new BemNode(new IPoint3d(1.0, 0.5));
  private BemNode cp2 = new BemNode(new IPoint3d(5.0, 3.5));

  /**  */
  @Override
  public void setUp() {

    BemNode n1 = new BemNode(new IPoint3d(5.0, 3.5));
    n1.setLabel("N1");
    model.add(n1);
    BemNode n2 = new BemNode(new IPoint3d(7.0, 3.5));
    n2.setLabel("N2");
    model.add(n2);
    BemNode n3 = new BemNode(new IPoint3d(7.0, 5.5));
    n3.setLabel("N3");
    model.add(n3);
    BemNode n4 = new BemNode(new IPoint3d(5.0, 5.5));
    n4.setLabel("N4");
    model.add(n4);

    cp1.init(am, mat, cm);
    cp2.init(am, mat, cm);

    mat.setMaterialValues(Material.ELASTICITY, 25000.0);
    mat.setMaterialValues(Material.POISSON, 0.25);
    mat.setMaterialValues("THICKNESS", 0.10);

    BemElement cell1 = new BemElement();
    cell1.setLabel("E1");
    cell1.addNode(n3);
    cell1.setInternal(true);
    model.add(cell1);
    BemElement cell2 = new BemElement();
    cell2.setLabel("E2");
    cell2.addNode(n2);
    cell2.addNode(n3);
    cell2.setInternal(true);
    model.add(cell2);
    BemElement cell3 = new BemElement();
    cell3.setLabel("E3");
    cell3.addNode(n1);
    cell3.addNode(n2);
    cell3.addNode(n3);
    cell3.addNode(n4);
    cell3.setInternal(true);
    model.add(cell3);

    cell1.setShape(new BU1());
    cell2.setShape(new BL2());
    cell3.setShape(new BQ4());

    BemElement e1 = new BemElement();
    e1.setLabel("E4");
    e1.addNode(n1);
    e1.addNode(n2);
    e1.setInternal(false);
    model.add(e1);
    BemElement e2 = new BemElement();
    e2.setLabel("E5");
    e2.addNode(n2);
    e2.addNode(n3);
    e2.setInternal(false);
    model.add(e2);
    BemElement e3 = new BemElement();
    e3.setLabel("E6");
    e3.addNode(n3);
    e3.addNode(n4);
    e3.setInternal(false);
    model.add(e3);
    BemElement e4 = new BemElement();
    e4.setLabel("E7");
    e4.addNode(n4);
    e4.addNode(n1);
    e4.setInternal(false);
    model.add(e4);

    e1.setShape(new BL2());
    e2.setShape(new BL2());
    e3.setShape(new BL2());
    e4.setShape(new BL2());

    problemDriver.setFundamentalSolution(fs);

    for (int i = 0; i < model.getElementsList().size(); i++) {
      BemElement e = ((BemElement) model.getElementsList().get(i));
      e.setAnalysisModel(am);
      e.setProblemDriver(problemDriver);
      e.setActive(true);
      e.setFieldLabel(BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD);
    }

    model.setProblemDriver(problemDriver);
    model.setGlobalAnalysisModel(am);
    model.add(cm);
    model.add(mat);
    model.init();

  }

  /**
   * Concentrated Load(n4) Regular Integral (cp1).
   * 
   * @throws Exception
   */
  public void testGetConcentratedLoad1() throws Exception {

    HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
    IMatrix m;
    BemElement e;

    IVector p1Load = new IVector(3);
    p1Load.setElement(2, -10.0);

    HashMap<String, int[]> integrations = new HashMap<String, int[]>();
    integrations.put("U3", new int[] { ReissnerMindlinPlate.U3, BemRegularIntegrator.SHAPE_KERNEL });

    // --------------------------------------------------------

    e = (BemElement) model.getElement("E1");

    // --------------------------------------------------------

    coefficients.clear();
    BemRegularIntegrator.integrate(coefficients, integrations, e, cp1, 10, fs);

    m = coefficients.get("U3");

    IVector displacement = m.mul(p1Load);

    assertEquals("error", 1.0, -10.76299505 / displacement.getElement(0), 1e-6);
    assertEquals("error", 1.0, -8.969162540 / displacement.getElement(1), 1e-6);
    assertEquals("error", 1.0, -49.24156155 / displacement.getElement(2), 1e-6);

  }

  /**
   * Linear Element Load(n3,n4) Regular Integral (cp1).
   * 
   * @throws Exception
   */
  public void testGetCLineLoad1() throws Exception {

    HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
    IMatrix m;
    BemElement e;

    IVector p2Load = new IVector(6);
    p2Load.setElement(2, -10.0);
    p2Load.setElement(5, -10.0);

    // ------------------------------------

    HashMap<String, int[]> integrations = new HashMap<String, int[]>();
    integrations.put("U3", new int[] { ReissnerMindlinPlate.U3, BemRegularIntegrator.SHAPE_KERNEL });

    // --------------------------------------------------------

    e = (BemElement) model.getElement("E2");

    // --------------------------------------------------------

    coefficients.clear();
    BemRegularIntegrator.integrate(coefficients, integrations, e, cp1, 10, fs);

    m = coefficients.get("U3");

    IVector displacement = m.mul(p2Load);

    assertEquals("error", 1.0, -21.1883507622406 / displacement.getElement(0), 1e-6);
    assertEquals("error", 1.0, -14.1438177884556 / displacement.getElement(1), 1e-6);
    assertEquals("error", 1.0, -83.0891719125211 / displacement.getElement(2), 1e-5);

  }

  /**
   * Cell Load(n1, n2, n3,n4) Regular Integral (cp1).
   * 
   * @throws Exception
   */
  public void testGetCCellLoad1() throws Exception {

    HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
    IMatrix m;
    BemElement e;

    IVector p3Load = new IVector(12);
    p3Load.setElement(2, -10.0);
    p3Load.setElement(5, -10.0);
    p3Load.setElement(8, -10.0);
    p3Load.setElement(11, -10.0);

    HashMap<String, int[]> integrations = new HashMap<String, int[]>();
    integrations.put("U3", new int[] { ReissnerMindlinPlate.U3, BemRegularIntegrator.SHAPE_KERNEL });

    // --------------------------------------------------------

    e = (BemElement) model.getElement("E3");

    // --------------------------------------------------------

    coefficients.clear();
    BemRegularIntegrator.integrate(coefficients, integrations, e, cp1, 10, fs);

    m = coefficients.get("U3");

    IVector displacement = m.mul(p3Load);

    assertEquals("error", 1.0, -34.51203800 / displacement.getElement(0), 1e-6);
    assertEquals("error", 1.0, -27.60976070 / displacement.getElement(1), 1e-6);
    assertEquals("error", 1.0, -129.0791992 / displacement.getElement(2), 1e-6);
  }

  /**
   * Contour Integration Load(n1, n2) Regular Integral (e1, e2, e3, e4).
   * 
   * @throws Exception
   */
  public void testGetCConstantDomainLoad1() throws Exception {

    HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
    BemElement e;

    IVector p2Load = new IVector(6);
    p2Load.setElement(2, -10.0);
    p2Load.setElement(5, -10.0);

    // ------------------------------------

    HashMap<String, int[]> integrations = new HashMap<String, int[]>();
    integrations.put("P", new int[] { ReissnerMindlinPlate.P, BemRegularIntegrator.SHAPE_KERNEL });

    // --------------------------------------------------------

    e = (BemElement) model.getElement("E4");

    BemRegularIntegrator.integrate(coefficients, integrations, e, cp1, 10, fs);
    IVector displacement1 = coefficients.get("P").mul(p2Load);

    // --------------------------------------------------------

    e = (BemElement) model.getElement("E5");

    BemRegularIntegrator.integrate(coefficients, integrations, e, cp1, 10, fs);
    IVector displacement2 = coefficients.get("P").mul(p2Load);

    // --------------------------------------------------------

    e = (BemElement) model.getElement("E6");

    BemRegularIntegrator.integrate(coefficients, integrations, e, cp1, 10, fs);
    IVector displacement3 = coefficients.get("P").mul(p2Load);

    // --------------------------------------------------------

    e = (BemElement) model.getElement("E7");

    BemRegularIntegrator.integrate(coefficients, integrations, e, cp1, 10, fs);
    IVector displacement4 = coefficients.get("P").mul(p2Load);

    // --------------------------------------------------------

    IVector displacement = displacement1.add2(displacement2).add2(displacement3).add2(displacement4);

    assertEquals("error", 1.0, -34.51203800 / displacement.getElement(0), 1e-6);
    assertEquals("error", 1.0, -27.60976070 / displacement.getElement(1), 1e-6);
    assertEquals("error", 1.0, -129.0791992 / displacement.getElement(2), 1e-6);
  }

  /**
   * Contour Integration Load(n1, n2) Regular Integral (e1, e2, e3, e4).
   * 
   * @throws Exception
   */
  public void testGetCConstantDomainLoad1Singular() throws Exception {

    HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
    BemElement e;

    IVector p2Load = new IVector(6);
    p2Load.setElement(2, -10.0);
    p2Load.setElement(5, -10.0);

    // ------------------------------------

    HashMap<String, int[]> integrations = new HashMap<String, int[]>();
    integrations.put("P", new int[] { ReissnerMindlinPlate.P, BemRegularIntegrator.SHAPE_KERNEL });
    // --------------------------------------------------------

    e = (BemElement) model.getElement("E4");

    IVector displacement1 = BemIntegrator.createInstance(FundamentalSolution.P, e)
        .integrate(FundamentalSolution.P, e, cp2, fs).mul(p2Load);

    // --------------------------------------------------------

    e = (BemElement) model.getElement("E5");

    BemRegularIntegrator.integrate(coefficients, integrations, e, cp2, 10, fs);
    IVector displacement2 = coefficients.get("P").mul(p2Load);
    coefficients.clear();

    // --------------------------------------------------------

    e = (BemElement) model.getElement("E6");

    BemRegularIntegrator.integrate(coefficients, integrations, e, cp2, 10, fs);
    IVector displacement3 = coefficients.get("P").mul(p2Load);
    coefficients.clear();

    // --------------------------------------------------------

    e = (BemElement) model.getElement("E7");

    IVector displacement4 = BemIntegrator.createInstance(FundamentalSolution.P, e)
        .integrate(FundamentalSolution.P, e, cp2, fs).mul(p2Load);

    // --------------------------------------------------------

    IVector displacement = displacement1.add2(displacement2).add2(displacement3).add2(displacement4);

    assertEquals("error", 1.0, -4.9652980073605 / displacement.getElement(0), 1e-1);
    assertEquals("error", 1.0, -4.9652980073605 / displacement.getElement(1), 1e-1);
    assertEquals("error", 1.0, -5.8054715575023 / displacement.getElement(2), 1e-1);
  }
}
