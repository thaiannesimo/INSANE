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
import br.ufmg.dees.insane.model.femmodel.shape.BL3;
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
public class BemReissnerMindlinIPForcesTest extends TestCase {

  private BemModel model = new BemModel();
  private BemProblemDriver problemDriver = new BemProblemDriver();
  private FundamentalSolution fs = new ReissnerMindlinPlate();

  private AnalysisModel am = new BemPlateReissnerMindlin();
  private ConstitutiveModel cm = new LinearElasticConstModel();
  private Material mat = new LinearElasticIsotropic();

  private BemNode cp1 = new BemNode(new IPoint3d(0.5, 1.0));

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
    BemNode n5 = new BemNode(new IPoint3d(0.5, 5.2));
    n5.setLabel("N5");
    model.add(n5);
    BemNode n6 = new BemNode(new IPoint3d(2.5, 5.2));
    n6.setLabel("N6");
    model.add(n6);
    BemNode n7 = new BemNode(new IPoint3d(4.5, 5.2));
    n7.setLabel("N7");
    model.add(n7);

    cp1.init(am, mat, cm);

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

    BemElement el1 = new BemElement();
    el1.setLabel("E4");
    el1.addNode(n5);
    el1.addNode(n7);
    el1.addNode(n6);
    model.add(el1);

    el1.setShape(new BL3());

    BemElement e1 = new BemElement();
    e1.setLabel("E5");
    e1.addNode(n1);
    e1.addNode(n2);
    e1.setInternal(true);
    model.add(e1);
    BemElement e2 = new BemElement();
    e2.setLabel("E6");
    e2.addNode(n2);
    e2.addNode(n3);
    e2.setInternal(true);
    model.add(e2);
    BemElement e3 = new BemElement();
    e3.setLabel("E7");
    e3.addNode(n3);
    e3.addNode(n4);
    e3.setInternal(true);
    model.add(e3);
    BemElement e4 = new BemElement();
    e4.setLabel("E8");
    e4.addNode(n4);
    e4.addNode(n1);
    e4.setInternal(true);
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
   * Regular Integration due to the fundamental solution of displacement.
   * 
   * @throws Exception
   */
  public void testGetUMatrix() throws Exception {

    HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
    BemElement e;

    HashMap<String, int[]> integrations = new HashMap<String, int[]>();
    integrations.put("D", new int[] { FundamentalSolution.D, BemRegularIntegrator.SHAPE_KERNEL });

    // --------------------------------------------------------

    e = (BemElement) model.getElement("E4");

    // --------------------------------------------------------

    coefficients.clear();
    BemRegularIntegrator.integrate(coefficients, integrations, e, cp1, 10, fs);

    IMatrix m = coefficients.get("D");

    assertEquals("error", 1.0, -0.0169217846 / m.getElement(0, 0), 1e-6);
    assertEquals("error", 1.0, 0.0010720115 / m.getElement(1, 0), 1e-6);
    assertEquals("error", 1.0, -0.0161512972 / m.getElement(2, 0), 1e-6);
    assertEquals("error", 1.0, -0.0009943578 / m.getElement(3, 0), 1e-6);
    assertEquals("error", 1.0, -0.0065481811 / m.getElement(4, 0), 1e-6);
    assertEquals("error", 1.0, 0.0023847594 / m.getElement(0, 1), 1e-6);
    assertEquals("error", 1.0, 0.0103071682 / m.getElement(1, 1), 1e-6);
    assertEquals("error", 1.0, -0.0007438246 / m.getElement(2, 1), 1e-6);
    assertEquals("error", 1.0, -0.0065481811 / m.getElement(3, 1), 1e-6);
    assertEquals("error", 1.0, 0.0009943578 / m.getElement(4, 1), 1e-6);
    assertEquals("error", 1.0, -0.3002586441 / m.getElement(0, 2), 1e-6);
    assertEquals("error", 1.0, -0.0020675778 / m.getElement(1, 2), 1e-6);
    assertEquals("error", 1.0, -0.3438140754 / m.getElement(2, 2), 1e-6);
    assertEquals("error", 1.0, 0.0013127478 / m.getElement(3, 2), 1e-6);
    assertEquals("error", 1.0, 0.0264584654 / m.getElement(4, 2), 1e-6);

    assertEquals("error", 1.0, -0.0029718078 / m.getElement(0, 3), 1e-6);
    assertEquals("error", 1.0, 0.0007523611 / m.getElement(1, 3), 1e-6);
    assertEquals("error", 1.0, -0.0135514222 / m.getElement(2, 3), 1e-6);
    assertEquals("error", 1.0, -0.0037890821 / m.getElement(3, 3), 1e-6);
    assertEquals("error", 1.0, 0.0002128213 / m.getElement(4, 3), 1e-6);
    assertEquals("error", 1.0, 0.0146542366 / m.getElement(0, 4), 1e-6);
    assertEquals("error", 1.0, -0.0003328382 / m.getElement(1, 4), 1e-6);
    assertEquals("error", 1.0, 0.0027231077 / m.getElement(2, 4), 1e-6);
    assertEquals("error", 1.0, 0.0002128213 / m.getElement(3, 4), 1e-6);
    assertEquals("error", 1.0, 0.0037890821 / m.getElement(4, 4), 1e-6);
    assertEquals("error", 1.0, -0.3437091799 / m.getElement(0, 5), 1e-6);
    assertEquals("error", 1.0, -0.0218954538 / m.getElement(1, 5), 1e-6);
    assertEquals("error", 1.0, -0.3455589848 / m.getElement(2, 5), 1e-6);
    assertEquals("error", 1.0, 0.0139018754 / m.getElement(3, 5), 1e-6);
    assertEquals("error", 1.0, 0.0132185840 / m.getElement(4, 5), 1e-6);

    assertEquals("error", 1.0, -0.0401827588 / m.getElement(0, 6), 1e-6);
    assertEquals("error", 1.0, 0.0072806576 / m.getElement(1, 6), 1e-6);
    assertEquals("error", 1.0, -0.0616196023 / m.getElement(2, 6), 1e-6);
    assertEquals("error", 1.0, -0.0132398814 / m.getElement(3, 6), 1e-6);
    assertEquals("error", 1.0, -0.0125891276 / m.getElement(4, 6), 1e-6);
    assertEquals("error", 1.0, 0.0434370138 / m.getElement(0, 7), 1e-6);
    assertEquals("error", 1.0, 0.0198222865 / m.getElement(1, 7), 1e-6);
    assertEquals("error", 1.0, 0.0017584314 / m.getElement(2, 7), 1e-6);
    assertEquals("error", 1.0, -0.0125891276 / m.getElement(3, 7), 1e-6);
    assertEquals("error", 1.0, 0.0132398814 / m.getElement(4, 7), 1e-6);
    assertEquals("error", 1.0, -1.2783695508 / m.getElement(0, 8), 1e-6);
    assertEquals("error", 1.0, -0.0569462610 / m.getElement(1, 8), 1e-6);
    assertEquals("error", 1.0, -1.3757565620 / m.getElement(2, 8), 1e-6);
    assertEquals("error", 1.0, 0.0361563562 / m.getElement(3, 8), 1e-6);
    assertEquals("error", 1.0, 0.0814418888 / m.getElement(4, 8), 1e-6);
  }

  /**
   * Regular Integration due to the fundamental solution of superficial force.
   * 
   * @throws Exception
   */
  public void testGetTMatrix() throws Exception {

    HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
    BemElement e;

    HashMap<String, int[]> integrations = new HashMap<String, int[]>();
    integrations.put("S", new int[] { FundamentalSolution.S, BemRegularIntegrator.SHAPE_KERNEL });

    // --------------------------------------------------------

    e = (BemElement) model.getElement("E4");

    // --------------------------------------------------------

    coefficients.clear();
    BemRegularIntegrator.integrate(coefficients, integrations, e, cp1, 10, fs);

    IMatrix m = coefficients.get("S");

    assertEquals("error", 1.0, -0.0040601379 / m.getElement(0, 0), 1e-6);
    assertEquals("error", 1.0, 0.0007302575 / m.getElement(1, 0), 1e-6);
    assertEquals("error", 1.0, -0.0095819059 / m.getElement(2, 0), 1e-6);
    assertEquals("error", 1.0, -0.0015179430 / m.getElement(3, 0), 1e-6);
    assertEquals("error", 1.0, -0.0051807802 / m.getElement(4, 0), 1e-6);
    assertEquals("error", 1.0, 0.0028018362 / m.getElement(0, 1), 1e-6);
    assertEquals("error", 1.0, 0.0040601379 / m.getElement(1, 1), 1e-6);
    assertEquals("error", 1.0, -0.0007302575 / m.getElement(2, 1), 1e-6);
    assertEquals("error", 1.0, -0.0051807802 / m.getElement(3, 1), 1e-6);
    assertEquals("error", 1.0, 0.0015179430 / m.getElement(4, 1), 1e-6);
    assertEquals("error", 1.0, 0.0051807802 / m.getElement(0, 2), 1e-6);
    assertEquals("error", 1.0, -0.0015179430 / m.getElement(1, 2), 1e-6);
    assertEquals("error", 1.0, -0.0051807802 / m.getElement(2, 2), 1e-6);
    assertEquals("error", 0.0, 0 / m.getElement(3, 2), 1e-12);
    assertEquals("error", 0.0, 0 / m.getElement(4, 2), 1e-12);

    assertEquals("error", 1.0, 0.0029548803 / m.getElement(0, 3), 1e-6);
    assertEquals("error", 1.0, -0.0033755602 / m.getElement(1, 3), 1e-6);
    assertEquals("error", 1.0, -0.0025115026 / m.getElement(2, 3), 1e-6);
    assertEquals("error", 1.0, -0.0018666191 / m.getElement(3, 3), 1e-6);
    assertEquals("error", 1.0, 0.0019628271 / m.getElement(4, 3), 1e-6);
    assertEquals("error", 1.0, 0.0045183610 / m.getElement(0, 4), 1e-6);
    assertEquals("error", 1.0, -0.0029548803 / m.getElement(1, 4), 1e-6);
    assertEquals("error", 1.0, 0.0033755602 / m.getElement(2, 4), 1e-6);
    assertEquals("error", 1.0, 0.0019628271 / m.getElement(3, 4), 1e-6);
    assertEquals("error", 1.0, 0.0018666191 / m.getElement(4, 4), 1e-6);
    assertEquals("error", 1.0, -0.0019628271 / m.getElement(0, 5), 1e-6);
    assertEquals("error", 1.0, -0.0018666191 / m.getElement(1, 5), 1e-6);
    assertEquals("error", 1.0, 0.0019628271 / m.getElement(2, 5), 1e-6);
    assertEquals("error", 0.0, 0 / m.getElement(3, 5), 1e-12);
    assertEquals("error", 0.0, 0 / m.getElement(4, 5), 1e-12);

    assertEquals("error", 1.0, 0.0005327506 / m.getElement(0, 6), 1e-6);
    assertEquals("error", 1.0, -0.0043331250 / m.getElement(1, 6), 1e-6);
    assertEquals("error", 1.0, -0.0267600998 / m.getElement(2, 6), 1e-6);
    assertEquals("error", 1.0, -0.0112683373 / m.getElement(3, 6), 1e-6);
    assertEquals("error", 1.0, -0.0046578740 / m.getElement(4, 6), 1e-6);
    assertEquals("error", 1.0, 0.0232499612 / m.getElement(0, 7), 1e-6);
    assertEquals("error", 1.0, -0.0005327506 / m.getElement(1, 7), 1e-6);
    assertEquals("error", 1.0, 0.0043331250 / m.getElement(2, 7), 1e-6);
    assertEquals("error", 1.0, -0.0046578740 / m.getElement(3, 7), 1e-6);
    assertEquals("error", 1.0, 0.0112683373 / m.getElement(4, 7), 1e-6);
    assertEquals("error", 1.0, 0.0046578740 / m.getElement(0, 8), 1e-6);
    assertEquals("error", 1.0, -0.0112683373 / m.getElement(1, 8), 1e-6);
    assertEquals("error", 1.0, -0.0046578740 / m.getElement(2, 8), 1e-6);
    assertEquals("error", 0.0, 0 / m.getElement(3, 8), 1e-12);
    assertEquals("error", 0.0, 0 / m.getElement(4, 8), 1e-12);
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
    integrations.put("D3", new int[] { ReissnerMindlinPlate.D3, BemRegularIntegrator.SHAPE_KERNEL });

    // --------------------------------------------------------

    e = (BemElement) model.getElement("E1");

    // --------------------------------------------------------

    coefficients.clear();
    BemRegularIntegrator.integrate(coefficients, integrations, e, cp1, 10, fs);

    m = coefficients.get("D3");

    IVector displacement = m.mul(p1Load);

    assertEquals("error", 1.0, 5.5973386432 / displacement.getElement(0), 1e-6);
    assertEquals("error", 1.0, 0.2793109589 / displacement.getElement(1), 1e-6);
    assertEquals("error", 1.0, 5.3872585671 / displacement.getElement(2), 1e-6);
    assertEquals("error", 1.0, -0.165521136 / displacement.getElement(3), 1e-6);
    assertEquals("error", 1.0, -0.114591556 / displacement.getElement(4), 1e-6);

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
    integrations.put("D3", new int[] { ReissnerMindlinPlate.D3, BemRegularIntegrator.SHAPE_KERNEL });

    // --------------------------------------------------------

    e = (BemElement) model.getElement("E2");

    // --------------------------------------------------------

    coefficients.clear();
    BemRegularIntegrator.integrate(coefficients, integrations, e, cp1, 10, fs);

    m = coefficients.get("D3");

    IVector displacement = m.mul(p2Load);

    assertEquals("error", 1.0, 11.179612094 / displacement.getElement(0), 1e-6);
    assertEquals("error", 1.0, 0.4919017371 / displacement.getElement(1), 1e-6);
    assertEquals("error", 1.0, 10.523818668 / displacement.getElement(2), 1e-6);
    assertEquals("error", 1.0, -0.379379111 / displacement.getElement(3), 1e-6);
    assertEquals("error", 1.0, -0.201810897 / displacement.getElement(4), 1e-5);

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
    integrations.put("D3", new int[] { ReissnerMindlinPlate.D3, BemRegularIntegrator.SHAPE_KERNEL });

    // --------------------------------------------------------

    e = (BemElement) model.getElement("E3");

    // --------------------------------------------------------

    coefficients.clear();
    BemRegularIntegrator.integrate(coefficients, integrations, e, cp1, 10, fs);

    m = coefficients.get("D3");

    IVector displacement = m.mul(p3Load);

    assertEquals("error", 1.0, 21.699618694 / displacement.getElement(0), 1e-6);
    assertEquals("error", 1.0, 1.0643651143 / displacement.getElement(1), 1e-6);
    assertEquals("error", 1.0, 20.704079458 / displacement.getElement(2), 1e-6);
    assertEquals("error", 1.0, -0.823998288 / displacement.getElement(3), 1e-6);
    assertEquals("error", 1.0, -0.524231295 / displacement.getElement(4), 1e-6);

  }

  /**
   * Countour Load Method Test.
   * 
   * @throws Exception
   */
  public void testGetCCountourLoad1() throws Exception {

    HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
    BemElement e;

    IVector p4Load = new IVector(6);
    p4Load.setElement(2, -10.0);
    p4Load.setElement(5, -10.0);

    // ------------------------------------

    HashMap<String, int[]> integrations = new HashMap<String, int[]>();
    integrations.put("Q", new int[] { ReissnerMindlinPlate.Q, BemRegularIntegrator.SHAPE_KERNEL });

    // --------------------------------------------------------

    e = (BemElement) model.getElement("E5");

    BemRegularIntegrator.integrate(coefficients, integrations, e, cp1, 10, fs);

    IVector displacement1 = coefficients.get("Q").mul(p4Load);

    // --------------------------------------------------------

    e = (BemElement) model.getElement("E6");

    BemRegularIntegrator.integrate(coefficients, integrations, e, cp1, 10, fs);

    IVector displacement2 = coefficients.get("Q").mul(p4Load);

    // --------------------------------------------------------

    e = (BemElement) model.getElement("E7");

    BemRegularIntegrator.integrate(coefficients, integrations, e, cp1, 10, fs);

    IVector displacement3 = coefficients.get("Q").mul(p4Load);

    // --------------------------------------------------------

    e = (BemElement) model.getElement("E8");

    BemRegularIntegrator.integrate(coefficients, integrations, e, cp1, 10, fs);

    IVector displacement4 = coefficients.get("Q").mul(p4Load);

    // --------------------------------------------------------

    IVector displacement = displacement1.add2(displacement2).add2(displacement3).add2(displacement4);

    assertEquals("error", 1.0, 21.699618694 / displacement.getElement(0), 1e-6);
    assertEquals("error", 1.0, 1.0643651143 / displacement.getElement(1), 1e-6);
    assertEquals("error", 1.0, 20.704079458 / displacement.getElement(2), 1e-6);
    assertEquals("error", 1.0, -0.823998288 / displacement.getElement(3), 1e-6);
    assertEquals("error", 1.0, -0.524231295 / displacement.getElement(4), 1e-5);

  }
}
