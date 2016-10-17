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
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import junit.framework.TestCase;

import java.util.HashMap;

/**
 * A test of the integrations for ReissnerMindlin solutions.
 * 
 * @author Adimar Fernandes Maia.
 * @since September 2012.
 */
public class BemReissnerMindlinTestII extends TestCase {

  private BemModel model = new BemModel();
  private BemProblemDriver problemDriver = new BemProblemDriver();
  private FundamentalSolution fs = new ReissnerMindlinPlate();

  private AnalysisModel am = new BemPlateReissnerMindlin();
  private ConstitutiveModel cm = new LinearElasticConstModel();
  private Material mat = new LinearElasticIsotropic();

  private BemNode cp1 = new BemNode(new IPoint3d(10.0, -6.4));
  private BemNode cp2 = new BemNode(new IPoint3d(10.0, +9.6));
  private BemNode cp3 = new BemNode(new IPoint3d(1.50, +5.9));

  /**  */
  @Override
  public void setUp() {

    BemNode n1 = new BemNode(new IPoint3d(7.0, 5.4));
    n1.setLabel("N1");
    model.add(n1);
    BemNode n2 = new BemNode(new IPoint3d(13.0, 5.4));
    n2.setLabel("N2");
    model.add(n2);
    BemNode n3 = new BemNode(new IPoint3d(10.0, 6.4));
    n3.setLabel("N3");
    model.add(n3);

    cp1.init(am, mat, cm);
    cp2.init(am, mat, cm);
    cp3.init(am, mat, cm);

    mat.setMaterialValues(Material.ELASTICITY, 25000.0);
    mat.setMaterialValues(Material.POISSON, 0.25);
    mat.setMaterialValues("THICKNESS", 0.10);

    Shape bl3 = new BL3();
    Shape bl2 = new BL2();

    BemElement eq1 = new BemElement();
    eq1.setLabel("EQ1");
    eq1.addNode(n1);
    eq1.addNode(n2);
    eq1.addNode(n3);
    model.add(eq1);
    BemElement el1 = new BemElement();
    el1.setLabel("EL1");
    el1.addNode(n3);
    el1.addNode(n1);
    model.add(el1);

    eq1.setShape(bl3);
    el1.setShape(bl2);

    problemDriver.setFundamentalSolution(fs);

    for (int i = 0; i < model.getElementsList().size(); i++) {
      BemElement e = ((BemElement) model.getElementsList().get(i));
      e.setAnalysisModel(am);
      e.setProblemDriver(problemDriver);
      if (!e.isInternal()) {
        e.setActive(true);
      }
    }

    model.setProblemDriver(problemDriver);
    model.setGlobalAnalysisModel(am);
    model.add(cm);
    model.add(mat);
    model.add(bl3);
    model.add(bl2);
    model.init();

  }

  /**  */
  public void testRegularIntegrationEL1() {

    double diff = 1e-8;

    HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
    IMatrix m;
    BemElement e;

    HashMap<String, int[]> integrations = new HashMap<String, int[]>();
    integrations.put("T", new int[] { FundamentalSolution.T, BemRegularIntegrator.SHAPE_KERNEL });
    integrations.put("U", new int[] { FundamentalSolution.U, BemRegularIntegrator.SHAPE_KERNEL });

    // --------------------------------------------------------

    e = (BemElement) model.getElement("EL1");

    // --------------------------------------------------------

    coefficients.clear();
    BemRegularIntegrator.integrate(coefficients, integrations, e, cp1, 5, fs);

    m = coefficients.get("U");

    assertEquals("error", 1.0, 0.102616189 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, 0.293550998 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, -0.3098466429 / m.getElement(0, 2), diff);
    assertEquals("error", 1.0, 0.1069803543 / m.getElement(0, 3), diff);
    assertEquals("error", 1.0, 0.2922979795 / m.getElement(0, 4), diff);
    assertEquals("error", 1.0, -0.6184371487 / m.getElement(0, 5), diff);

    assertEquals("error", 1.0, -0.3490645345 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, 0.1115889885 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, 3.869555443 / m.getElement(1, 2), diff);
    assertEquals("error", 1.0, -0.3485150331 / m.getElement(1, 3), diff);
    assertEquals("error", 1.0, 0.1066239833 / m.getElement(1, 4), diff);
    assertEquals("error", 1.0, 3.754531795 / m.getElement(1, 5), diff);

    assertEquals("error", 1.0, -3.768964731 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, 0.929714538 / m.getElement(2, 1), diff);
    assertEquals("error", 1.0, 22.13833793 / m.getElement(2, 2), diff);
    assertEquals("error", 1.0, -3.757428604 / m.getElement(2, 3), diff);
    assertEquals("error", 1.0, 0.600586208 / m.getElement(2, 4), diff);
    assertEquals("error", 1.0, 21.33226547 / m.getElement(2, 5), diff);

    m = coefficients.get("T");

    assertEquals("error", 1.0, 0.004466949458 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, 0.006599750513 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, 0.0002493480066 / m.getElement(0, 2), diff);
    assertEquals("error", 1.0, 0.004411249306 / m.getElement(0, 3), diff);
    assertEquals("error", 1.0, 0.007121945755 / m.getElement(0, 4), diff);
    assertEquals("error", 1.0, -0.00001449139705 / m.getElement(0, 5), diff);

    assertEquals("error", 1.0, -0.01225849478 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, 0.0005619453557 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, 0.001573661465 / m.getElement(1, 2), diff);
    assertEquals("error", 1.0, -0.01223957796 / m.getElement(1, 3), diff);
    assertEquals("error", 1.0, 0.001201517125 / m.getElement(1, 4), diff);
    assertEquals("error", 1.0, 0.00164722918 / m.getElement(1, 5), diff);

    assertEquals("error", 1.0, -0.9823259356 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, 0.02172419053 / m.getElement(2, 1), diff);
    assertEquals("error", 1.0, -0.01948077851 / m.getElement(2, 2), diff);
    assertEquals("error", 1.0, -0.9827019529 / m.getElement(2, 3), diff);
    assertEquals("error", 1.0, 0.01453377265 / m.getElement(2, 4), diff);
    assertEquals("error", 1.0, -0.02014286676 / m.getElement(2, 5), diff);

    // --------------------------------------------------------

    coefficients.clear();
    BemRegularIntegrator.integrate(coefficients, integrations, e, cp2, 8, fs);

    m = coefficients.get("U");

    assertEquals("error", 1.0, 0.0653267729 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, 0.2377371759 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, -0.2458020872 / m.getElement(0, 2), diff);
    assertEquals("error", 1.0, 0.06226253968 / m.getElement(0, 3), diff);
    assertEquals("error", 1.0, 0.2559323664 / m.getElement(0, 4), diff);
    assertEquals("error", 1.0, -0.5059397166 / m.getElement(0, 5), diff);

    assertEquals("error", 1.0, -0.2737756087 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, 0.1051774886 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, -0.8540323549 / m.getElement(1, 2), diff);
    assertEquals("error", 1.0, -0.2732256894 / m.getElement(1, 3), diff);
    assertEquals("error", 1.0, 0.1141234789 / m.getElement(1, 4), diff);
    assertEquals("error", 1.0, -0.9705044962 / m.getElement(1, 5), diff);

    assertEquals("error", 1.0, 0.7324767861 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, -0.5032570784 / m.getElement(2, 1), diff);
    assertEquals("error", 1.0, 1.504560495 / m.getElement(2, 2), diff);
    assertEquals("error", 1.0, 0.7607092199 / m.getElement(2, 3), diff);
    assertEquals("error", 1.0, -0.7868770277 / m.getElement(2, 4), diff);
    assertEquals("error", 1.0, 2.181078938 / m.getElement(2, 5), diff);

    m = coefficients.get("T");

    assertEquals("error", 1.0, -0.01096306836 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, -0.01046690706 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, 0.01251268888 / m.getElement(0, 2), diff);
    assertEquals("error", 1.0, -0.003166495466 / m.getElement(0, 3), diff);
    assertEquals("error", 1.0, -0.0009121390561 / m.getElement(0, 4), diff);
    assertEquals("error", 1.0, 0.01213123531 / m.getElement(0, 5), diff);

    assertEquals("error", 1.0, 0.0467073171 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, 0.001403524168 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, 0.01295392087 / m.getElement(1, 2), diff);
    assertEquals("error", 1.0, 0.04157868747 / m.getElement(1, 3), diff);
    assertEquals("error", 1.0, -0.0004454876435 / m.getElement(1, 4), diff);
    assertEquals("error", 1.0, 0.004968933077 / m.getElement(1, 5), diff);

    assertEquals("error", 1.0, -0.7668695967 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, 0.04103365187 / m.getElement(2, 1), diff);
    assertEquals("error", 1.0, 0.05726322485 / m.getElement(2, 2), diff);
    assertEquals("error", 1.0, -0.7747033898 / m.getElement(2, 3), diff);
    assertEquals("error", 1.0, 0.04558302317 / m.getElement(2, 4), diff);
    assertEquals("error", 1.0, 0.0414525468 / m.getElement(2, 5), diff);

    // --------------------------------------------------------

    coefficients.clear();
    BemRegularIntegrator.integrate(coefficients, integrations, e, cp3, 6, fs);

    m = coefficients.get("U");

    assertEquals("error", 1.0, 0.1057417537 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, 0.3206633355 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, 2.112235942 / m.getElement(0, 2), diff);
    assertEquals("error", 1.0, 0.1057716853 / m.getElement(0, 3), diff);
    assertEquals("error", 1.0, 0.3120178243 / m.getElement(0, 4), diff);
    assertEquals("error", 1.0, 1.778539486 / m.getElement(0, 5), diff);

    assertEquals("error", 1.0, -0.2664194546 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, 0.08995250968 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, 0.04815620818 / m.getElement(1, 2), diff);
    assertEquals("error", 1.0, -0.2596241249 / m.getElement(1, 3), diff);
    assertEquals("error", 1.0, 0.08477563111 / m.getElement(1, 4), diff);
    assertEquals("error", 1.0, -0.04408718935 / m.getElement(1, 5), diff);

    assertEquals("error", 1.0, 0.6222626629 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, 2.01907129 / m.getElement(2, 1), diff);
    assertEquals("error", 1.0, 7.21069428 / m.getElement(2, 2), diff);
    assertEquals("error", 1.0, 0.6042483486 / m.getElement(2, 3), diff);
    assertEquals("error", 1.0, 1.673329112 / m.getElement(2, 4), diff);
    assertEquals("error", 1.0, 5.266305108 / m.getElement(2, 5), diff);

    m = coefficients.get("T");

    assertEquals("error", 1.0, -0.02123504829 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, -0.0001839013917 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, -0.001341400957 / m.getElement(0, 2), diff);
    assertEquals("error", 1.0, -0.02405756158 / m.getElement(0, 3), diff);
    assertEquals("error", 1.0, 0.0003434967312 / m.getElement(0, 4), diff);
    assertEquals("error", 1.0, -0.002365316767 / m.getElement(0, 5), diff);

    assertEquals("error", 1.0, 0.006926468241 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, 0.01036259736 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, -0.004389361776 / m.getElement(1, 2), diff);
    assertEquals("error", 1.0, 0.01034579628 / m.getElement(1, 3), diff);
    assertEquals("error", 1.0, 0.0110682705 / m.getElement(1, 4), diff);
    assertEquals("error", 1.0, -0.005651164877 / m.getElement(1, 5), diff);

    assertEquals("error", 1.0, -0.8207692387 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, -0.02678233232 / m.getElement(2, 1), diff);
    assertEquals("error", 1.0, 0.01018365978 / m.getElement(2, 2), diff);
    assertEquals("error", 1.0, -0.8009966439 / m.getElement(2, 3), diff);
    assertEquals("error", 1.0, -0.03041385236 / m.getElement(2, 4), diff);
    assertEquals("error", 1.0, 0.01359658903 / m.getElement(2, 5), diff);

    // --------------------------------------------------------

  }

  /**  */
  public void testRegularIntegrationEQ1() {

    double diff = 1e-8;
    double diff0 = 1e-12;

    HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
    IMatrix m;
    BemElement e;

    HashMap<String, int[]> integrations = new HashMap<String, int[]>();
    integrations.put("T", new int[] { FundamentalSolution.T, BemRegularIntegrator.SHAPE_KERNEL });
    integrations.put("U", new int[] { FundamentalSolution.U, BemRegularIntegrator.SHAPE_KERNEL });

    // --------------------------------------------------------

    e = (BemElement) model.getElement("EQ1");

    // --------------------------------------------------------

    coefficients.clear();
    BemRegularIntegrator.integrate(coefficients, integrations, e, cp1, 10, fs);

    m = coefficients.get("U");

    assertEquals("error", 1.0, -0.1400030189 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, -0.193858637 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, -0.6609650131 / m.getElement(0, 2), diff);
    assertEquals("error", 1.0, 0.1400030189 / m.getElement(0, 3), diff);
    assertEquals("error", 1.0, -0.193858637 / m.getElement(0, 4), diff);
    assertEquals("error", 1.0, 0.6609650131 / m.getElement(0, 5), diff);
    assertEquals("error", 0.0, 0 / m.getElement(0, 6), diff0);
    assertEquals("error", 1.0, -0.783980681 / m.getElement(0, 7), diff);
    assertEquals("error", 0.0, 0 / m.getElement(0, 8), diff0);

    assertEquals("error", 1.0, 0.2339390886 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, -0.1451954649 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, 2.685379576 / m.getElement(1, 2), diff);
    assertEquals("error", 1.0, 0.2339390886 / m.getElement(1, 3), diff);
    assertEquals("error", 1.0, 0.1451954649 / m.getElement(1, 4), diff);
    assertEquals("error", 1.0, 2.685379576 / m.getElement(1, 5), diff);
    assertEquals("error", 1.0, 0.9329559128 / m.getElement(1, 6), diff);
    assertEquals("error", 0.0, 0 / m.getElement(1, 7), diff0);
    assertEquals("error", 1.0, 10.32817909 / m.getElement(1, 8), diff);

    assertEquals("error", 1.0, 2.62619599 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, -1.00618398 / m.getElement(2, 1), diff);
    assertEquals("error", 1.0, 15.42657305 / m.getElement(2, 2), diff);
    assertEquals("error", 1.0, 2.62619599 / m.getElement(2, 3), diff);
    assertEquals("error", 1.0, 1.00618398 / m.getElement(2, 4), diff);
    assertEquals("error", 1.0, 15.42657305 / m.getElement(2, 5), diff);
    assertEquals("error", 1.0, 10.22870226 / m.getElement(2, 6), diff);
    assertEquals("error", 0.0, 0 / m.getElement(2, 7), diff0);
    assertEquals("error", 1.0, 59.81728989 / m.getElement(2, 8), diff);

    m = coefficients.get("T");

    assertEquals("error", 1.0, 0.005924767268 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, 0.00447495041 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, -0.0001490304769 / m.getElement(0, 2), diff);
    assertEquals("error", 1.0, -0.005924767268 / m.getElement(0, 3), diff);
    assertEquals("error", 1.0, 0.00447495041 / m.getElement(0, 4), diff);
    assertEquals("error", 1.0, 0.0001490304769 / m.getElement(0, 5), diff);
    assertEquals("error", 0.0, 0 / m.getElement(0, 6), diff0);
    assertEquals("error", 1.0, 0.01831513699 / m.getElement(0, 7), diff);
    assertEquals("error", 0.0, 0 / m.getElement(0, 8), diff0);

    assertEquals("error", 1.0, -0.008294514813 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, 0.00110093778 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, -0.001156663558 / m.getElement(1, 2), diff);
    assertEquals("error", 1.0, -0.008294514813 / m.getElement(1, 3), diff);
    assertEquals("error", 1.0, -0.00110093778 / m.getElement(1, 4), diff);
    assertEquals("error", 1.0, -0.001156663558 / m.getElement(1, 5), diff);
    assertEquals("error", 1.0, -0.03181285192 / m.getElement(1, 6), diff);
    assertEquals("error", 0.0, 0 / m.getElement(1, 7), diff0);
    assertEquals("error", 1.0, -0.004128454175 / m.getElement(1, 8), diff);

    assertEquals("error", 1.0, -0.6962210653 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, 0.02369532833 / m.getElement(2, 1), diff);
    assertEquals("error", 1.0, 0.01383736133 / m.getElement(2, 2), diff);
    assertEquals("error", 1.0, -0.6962210653 / m.getElement(2, 3), diff);
    assertEquals("error", 1.0, -0.02369532833 / m.getElement(2, 4), diff);
    assertEquals("error", 1.0, 0.01383736133 / m.getElement(2, 5), diff);
    assertEquals("error", 1.0, -2.602647169 / m.getElement(2, 6), diff);
    assertEquals("error", 0.0, 0 / m.getElement(2, 7), diff0);
    assertEquals("error", 1.0, 0.05157256788 / m.getElement(2, 8), diff);

    // --------------------------------------------------------

    coefficients.clear();
    BemRegularIntegrator.integrate(coefficients, integrations, e, cp2, 20, fs);

    m = coefficients.get("U");

    assertEquals("error", 1.0, -0.09074325237 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, -0.1759111727 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, -0.5364804697 / m.getElement(0, 2), diff);
    assertEquals("error", 1.0, 0.09074325237 / m.getElement(0, 3), diff);
    assertEquals("error", 1.0, -0.1759111727 / m.getElement(0, 4), diff);
    assertEquals("error", 1.0, 0.5364804697 / m.getElement(0, 5), diff);
    assertEquals("error", 0.0, 0 / m.getElement(0, 6), diff0);
    assertEquals("error", 1.0, -0.6355167393 / m.getElement(0, 7), diff);
    assertEquals("error", 0.0, 0 / m.getElement(0, 8), diff0);

    assertEquals("error", 1.0, 0.1776367944 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, -0.1449553923 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, -0.6829161698 / m.getElement(1, 2), diff);
    assertEquals("error", 1.0, 0.1776367944 / m.getElement(1, 3), diff);
    assertEquals("error", 1.0, 0.1449553923 / m.getElement(1, 4), diff);
    assertEquals("error", 1.0, -0.6829161698 / m.getElement(1, 5), diff);
    assertEquals("error", 1.0, 0.7216691553 / m.getElement(1, 6), diff);
    assertEquals("error", 0.0, 0 / m.getElement(1, 7), diff0);
    assertEquals("error", 1.0, -2.163619414 / m.getElement(1, 8), diff);

    assertEquals("error", 1.0, -0.4119674247 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, 0.8798034979 / m.getElement(2, 1), diff);
    assertEquals("error", 1.0, 1.604477139 / m.getElement(2, 2), diff);
    assertEquals("error", 1.0, -0.4119674247 / m.getElement(2, 3), diff);
    assertEquals("error", 1.0, -0.8798034979 / m.getElement(2, 4), diff);
    assertEquals("error", 1.0, 1.604477139 / m.getElement(2, 5), diff);
    assertEquals("error", 1.0, -1.817403295 / m.getElement(2, 6), diff);
    assertEquals("error", 0.0, 0 / m.getElement(2, 7), diff0);
    assertEquals("error", 1.0, 3.81388465 / m.getElement(2, 8), diff);

    m = coefficients.get("T");

    assertEquals("error", 1.0, -0.00005241771788 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, 0.004232754628 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, -0.01344236002 / m.getElement(0, 2), diff);
    assertEquals("error", 1.0, 0.00005241771788 / m.getElement(0, 3), diff);
    assertEquals("error", 1.0, 0.004232754628 / m.getElement(0, 4), diff);
    assertEquals("error", 1.0, 0.01344236002 / m.getElement(0, 5), diff);
    assertEquals("error", 0.0, 0 / m.getElement(0, 6), diff0);
    assertEquals("error", 1.0, -0.02924221535 / m.getElement(0, 7), diff);
    assertEquals("error", 0.0, 0 / m.getElement(0, 8), diff0);

    assertEquals("error", 1.0, 0.02832351331 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, -0.003107072497 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, -0.001035558933 / m.getElement(1, 2), diff);
    assertEquals("error", 1.0, 0.02832351331 / m.getElement(1, 3), diff);
    assertEquals("error", 1.0, 0.003107072497 / m.getElement(1, 4), diff);
    assertEquals("error", 1.0, -0.001035558933 / m.getElement(1, 5), diff);
    assertEquals("error", 1.0, 0.125297963 / m.getElement(1, 6), diff);
    assertEquals("error", 0.0, 0 / m.getElement(1, 7), diff0);
    assertEquals("error", 1.0, -0.03377459004 / m.getElement(1, 8), diff);

    assertEquals("error", 1.0, -0.5397989192 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, 0.0417810882 / m.getElement(2, 1), diff);
    assertEquals("error", 1.0, -0.02249715569 / m.getElement(2, 2), diff);
    assertEquals("error", 1.0, -0.5397989192 / m.getElement(2, 3), diff);
    assertEquals("error", 1.0, -0.0417810882 / m.getElement(2, 4), diff);
    assertEquals("error", 1.0, -0.02249715569 / m.getElement(2, 5), diff);
    assertEquals("error", 1.0, -2.012666131 / m.getElement(2, 6), diff);
    assertEquals("error", 0.0, 0 / m.getElement(2, 7), diff0);
    assertEquals("error", 1.0, -0.1524372319 / m.getElement(2, 8), diff);

    // --------------------------------------------------------

    coefficients.clear();
    BemRegularIntegrator.integrate(coefficients, integrations, e, cp3, 12, fs);

    m = coefficients.get("U");

    assertEquals("error", 1.0, -0.1399739521 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, -0.2033293079 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, 1.02226315 / m.getElement(0, 2), diff);
    assertEquals("error", 1.0, 0.1494306272 / m.getElement(0, 3), diff);
    assertEquals("error", 1.0, -0.2299704279 / m.getElement(0, 4), diff);
    assertEquals("error", 1.0, 2.490984935 / m.getElement(0, 5), diff);
    assertEquals("error", 1.0, 0.01194304109 / m.getElement(0, 6), diff);
    assertEquals("error", 1.0, -0.8709623673 / m.getElement(0, 7), diff);
    assertEquals("error", 1.0, 6.483826098 / m.getElement(0, 8), diff);

    assertEquals("error", 1.0, 0.1686442689 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, -0.1148682644 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, -0.02097253375 / m.getElement(1, 2), diff);
    assertEquals("error", 1.0, 0.1938239314 / m.getElement(1, 3), diff);
    assertEquals("error", 1.0, 0.1262391138 / m.getElement(1, 4), diff);
    assertEquals("error", 1.0, -0.02432331002 / m.getElement(1, 5), diff);
    assertEquals("error", 1.0, 0.7281941648 / m.getElement(1, 6), diff);
    assertEquals("error", 1.0, 0.001776622751 / m.getElement(1, 7), diff);
    assertEquals("error", 1.0, 0.2212183538 / m.getElement(1, 8), diff);

    assertEquals("error", 1.0, -0.7969262958 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, -0.8981789146 / m.getElement(2, 1), diff);
    assertEquals("error", 1.0, 2.120012631 / m.getElement(2, 2), diff);
    assertEquals("error", 1.0, 1.28340281 / m.getElement(2, 3), diff);
    assertEquals("error", 1.0, -2.228563177 / m.getElement(2, 4), diff);
    assertEquals("error", 1.0, 12.60635438 / m.getElement(2, 5), diff);
    assertEquals("error", 1.0, 0.567439466 / m.getElement(2, 6), diff);
    assertEquals("error", 1.0, -6.218043551 / m.getElement(2, 7), diff);
    assertEquals("error", 1.0, 25.68463506 / m.getElement(2, 8), diff);

    m = coefficients.get("T");

    assertEquals("error", 1.0, -0.01897333021 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, 0.0000251076268 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, 0.002796784285 / m.getElement(0, 2), diff);
    assertEquals("error", 1.0, -0.009254550806 / m.getElement(0, 3), diff);
    assertEquals("error", 1.0, 0.00003229591662 / m.getElement(0, 4), diff);
    assertEquals("error", 1.0, -0.001073611893 / m.getElement(0, 5), diff);
    assertEquals("error", 1.0, -0.04998481283 / m.getElement(0, 6), diff);
    assertEquals("error", 1.0, -0.0009852241838 / m.getElement(0, 7), diff);
    assertEquals("error", 1.0, 0.0002853403448 / m.getElement(0, 8), diff);

    assertEquals("error", 1.0, 0.01142834848 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, 0.006187555196 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, 0.004423364439 / m.getElement(1, 2), diff);
    assertEquals("error", 1.0, -0.006955744185 / m.getElement(1, 3), diff);
    assertEquals("error", 1.0, 0.003278327018 / m.getElement(1, 4), diff);
    assertEquals("error", 1.0, 0.0009675727934 / m.getElement(1, 5), diff);
    assertEquals("error", 1.0, -0.001092088147 / m.getElement(1, 6), diff);
    assertEquals("error", 1.0, 0.02516564652 / m.getElement(1, 7), diff);
    assertEquals("error", 1.0, 0.009495686581 / m.getElement(1, 8), diff);

    assertEquals("error", 1.0, -0.562409826 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, -0.03569362138 / m.getElement(2, 1), diff);
    assertEquals("error", 1.0, -0.01693685015 / m.getElement(2, 2), diff);
    assertEquals("error", 1.0, -0.6415616577 / m.getElement(2, 3), diff);
    assertEquals("error", 1.0, 0.03523908485 / m.getElement(2, 4), diff);
    assertEquals("error", 1.0, 0.01046072828 / m.getElement(2, 5), diff);
    assertEquals("error", 1.0, -2.210609209 / m.getElement(2, 6), diff);
    assertEquals("error", 1.0, 0.008216734723 / m.getElement(2, 7), diff);
    assertEquals("error", 1.0, -0.001037422529 / m.getElement(2, 8), diff);

  }

  /**  */
  public void testSingularIntegrationEQ1() {

    double diff = 1e-3;
    double diff0 = 1e-12;

    IMatrix m;
    BemNode cp;
    BemElement e;

    // --------------------------------------------------------

    e = (BemElement) model.getElement("EQ1");

    // --------------------------------------------------------

    cp = (BemNode) model.getNode("N1");

    m = BemIntegrator.createInstance(FundamentalSolution.U, e).integrate(FundamentalSolution.U, e, cp, fs);

    assertEquals("error", 1.0, -0.06139592526 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, -0.1017364757 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, -0.05445134899 / m.getElement(0, 2), diff);
    assertEquals("error", 1.0, 0.1296650699 / m.getElement(0, 3), diff);
    assertEquals("error", 1.0, -0.2094575218 / m.getElement(0, 4), diff);
    assertEquals("error", 1.0, 1.126911019 / m.getElement(0, 5), diff);
    assertEquals("error", 1.0, 0.06589279851 / m.getElement(0, 6), diff);
    assertEquals("error", 1.0, -0.7005743783 / m.getElement(0, 7), diff);
    assertEquals("error", 1.0, 1.885396082 / m.getElement(0, 8), diff);

    assertEquals("error", 1.0, 0.075468413 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, -0.07880117219 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, 0.04073018195 / m.getElement(1, 2), diff);
    assertEquals("error", 1.0, 0.1768530464 / m.getElement(1, 3), diff);
    assertEquals("error", 1.0, 0.1058148039 / m.getElement(1, 4), diff);
    assertEquals("error", 1.0, 0.07703108126 / m.getElement(1, 5), diff);
    assertEquals("error", 1.0, 0.5807351573 / m.getElement(1, 6), diff);
    assertEquals("error", 1.0, -0.02177178848 / m.getElement(1, 7), diff);
    assertEquals("error", 1.0, 0.4744031979 / m.getElement(1, 8), diff);

    assertEquals("error", 1.0, -0.07069613641 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, 0.01863598508 / m.getElement(2, 1), diff);
    assertEquals("error", 1.0, -0.3019600548 / m.getElement(2, 2), diff);
    assertEquals("error", 1.0, 0.5972142172 / m.getElement(2, 3), diff);
    assertEquals("error", 1.0, -0.9605705531 / m.getElement(2, 4), diff);
    assertEquals("error", 1.0, 2.725248772 / m.getElement(2, 5), diff);
    assertEquals("error", 1.0, 0.7435186827 / m.getElement(2, 6), diff);
    assertEquals("error", 1.0, -1.794707669 / m.getElement(2, 7), diff);
    assertEquals("error", 1.0, 3.289617379 / m.getElement(2, 8), diff);

    cp = (BemNode) model.getNode("N2");

    m = BemIntegrator.createInstance(FundamentalSolution.U, e).integrate(FundamentalSolution.U, e, cp, fs);

    assertEquals("error", 1.0, -0.1296650699 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, -0.2094575218 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, -1.126911019 / m.getElement(0, 2), diff);
    assertEquals("error", 1.0, 0.06139592526 / m.getElement(0, 3), diff);
    assertEquals("error", 1.0, -0.1017364757 / m.getElement(0, 4), diff);
    assertEquals("error", 1.0, 0.05445134899 / m.getElement(0, 5), diff);
    assertEquals("error", 1.0, -0.06589279851 / m.getElement(0, 6), diff);
    assertEquals("error", 1.0, -0.7005743783 / m.getElement(0, 7), diff);
    assertEquals("error", 1.0, -1.885396082 / m.getElement(0, 8), diff);

    assertEquals("error", 1.0, 0.1768530464 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, -0.1058148039 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, 0.07703108126 / m.getElement(1, 2), diff);
    assertEquals("error", 1.0, 0.075468413 / m.getElement(1, 3), diff);
    assertEquals("error", 1.0, 0.07880117219 / m.getElement(1, 4), diff);
    assertEquals("error", 1.0, 0.04073018195 / m.getElement(1, 5), diff);
    assertEquals("error", 1.0, 0.5807351573 / m.getElement(1, 6), diff);
    assertEquals("error", 1.0, 0.02177178848 / m.getElement(1, 7), diff);
    assertEquals("error", 1.0, 0.4744031979 / m.getElement(1, 8), diff);

    assertEquals("error", 1.0, 0.5972142172 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, 0.9605705531 / m.getElement(2, 1), diff);
    assertEquals("error", 1.0, 2.725248772 / m.getElement(2, 2), diff);
    assertEquals("error", 1.0, -0.07069613641 / m.getElement(2, 3), diff);
    assertEquals("error", 1.0, -0.01863598508 / m.getElement(2, 4), diff);
    assertEquals("error", 1.0, -0.3019600548 / m.getElement(2, 5), diff);
    assertEquals("error", 1.0, 0.7435186827 / m.getElement(2, 6), diff);
    assertEquals("error", 1.0, 1.794707669 / m.getElement(2, 7), diff);
    assertEquals("error", 1.0, 3.289617379 / m.getElement(2, 8), diff);

    cp = (BemNode) model.getNode("N3");

    m = BemIntegrator.createInstance(FundamentalSolution.U, e).integrate(FundamentalSolution.U, e, cp, fs);

    assertEquals("error", 1.0, -0.1007542559 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, -0.1722895151 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, -0.4548713657 / m.getElement(0, 2), diff);
    assertEquals("error", 1.0, 0.1007542559 / m.getElement(0, 3), diff);
    assertEquals("error", 1.0, -0.1722895151 / m.getElement(0, 4), diff);
    assertEquals("error", 1.0, 0.4548713657 / m.getElement(0, 5), diff);
    assertEquals("error", 0.0, 0 / m.getElement(0, 6), diff0);
    assertEquals("error", 1.0, -0.5185957187 / m.getElement(0, 7), diff);
    assertEquals("error", 0.0, 0 / m.getElement(0, 8), diff0);

    assertEquals("error", 1.0, 0.1321819644 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, -0.1022267313 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, -0.09606706211 / m.getElement(1, 2), diff);
    assertEquals("error", 1.0, 0.1321819644 / m.getElement(1, 3), diff);
    assertEquals("error", 1.0, 0.1022267313 / m.getElement(1, 4), diff);
    assertEquals("error", 1.0, -0.09606706211 / m.getElement(1, 5), diff);
    assertEquals("error", 1.0, 0.3877637806 / m.getElement(1, 6), diff);
    assertEquals("error", 0.0, 0 / m.getElement(1, 7), diff0);
    assertEquals("error", 1.0, -0.1111134529 / m.getElement(1, 8), diff);

    assertEquals("error", 1.0, 0.08359214104 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, 0.4587221009 / m.getElement(2, 1), diff);
    assertEquals("error", 1.0, 0.4066790048 / m.getElement(2, 2), diff);
    assertEquals("error", 1.0, 0.08359214104 / m.getElement(2, 3), diff);
    assertEquals("error", 1.0, -0.4587221009 / m.getElement(2, 4), diff);
    assertEquals("error", 1.0, 0.4066790048 / m.getElement(2, 5), diff);
    assertEquals("error", 1.0, 0.1014783892 / m.getElement(2, 6), diff);
    assertEquals("error", 0.0, 0 / m.getElement(2, 7), diff0);
    assertEquals("error", 1.0, 0.4494032589 / m.getElement(2, 8), diff);

  }

  /**  */
  public void testSingularIntegrationEL1() {

    double diff = 1e-5;
    double diff0 = 1e-12;

    IMatrix m;
    BemNode cp;
    BemElement e;

    // --------------------------------------------------------

    e = (BemElement) model.getElement("EL1");

    // --------------------------------------------------------

    cp = (BemNode) model.getNode("N3");

    m = BemIntegrator.createInstance(FundamentalSolution.U, e).integrate(FundamentalSolution.U, e, cp, fs);

    assertEquals("error", 1.0, 0.04655965454 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, 0.1849654816 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, -0.1852525906 / m.getElement(0, 2), diff);
    assertEquals("error", 1.0, 0.06461696266 / m.getElement(0, 3), diff);
    assertEquals("error", 1.0, 0.2471085482 / m.getElement(0, 4), diff);
    assertEquals("error", 1.0, -0.4271255482 / m.getElement(0, 5), diff);

    assertEquals("error", 1.0, -0.1396789636 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, 0.06165516054 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, -0.06175086352 / m.getElement(1, 2), diff);
    assertEquals("error", 1.0, -0.193850888 / m.getElement(1, 3), diff);
    assertEquals("error", 1.0, 0.08236951606 / m.getElement(1, 4), diff);
    assertEquals("error", 1.0, -0.1423751827 / m.getElement(1, 5), diff);

    assertEquals("error", 0.0, 0 / m.getElement(2, 0), diff0);
    assertEquals("error", 1.0, -0.1952733762 / m.getElement(2, 1), diff);
    assertEquals("error", 1.0, 0.1416435665 / m.getElement(2, 2), diff);
    assertEquals("error", 0.0, 0 / m.getElement(2, 3), diff0);
    assertEquals("error", 1.0, -0.4502298598 / m.getElement(2, 4), diff);
    assertEquals("error", 1.0, 0.4736877308 / m.getElement(2, 5), diff);

    cp = (BemNode) model.getNode("N1");

    m = BemIntegrator.createInstance(FundamentalSolution.U, e).integrate(FundamentalSolution.U, e, cp, fs);

    assertEquals("error", 1.0, 0.06461696266 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, 0.2471085482 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, 0.4271255482 / m.getElement(0, 2), diff);
    assertEquals("error", 1.0, 0.04655965454 / m.getElement(0, 3), diff);
    assertEquals("error", 1.0, 0.1849654816 / m.getElement(0, 4), diff);
    assertEquals("error", 1.0, 0.1852525906 / m.getElement(0, 5), diff);

    assertEquals("error", 1.0, -0.193850888 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, 0.08236951606 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, 0.1423751827 / m.getElement(1, 2), diff);
    assertEquals("error", 1.0, -0.1396789636 / m.getElement(1, 3), diff);
    assertEquals("error", 1.0, 0.06165516054 / m.getElement(1, 4), diff);
    assertEquals("error", 1.0, 0.06175086352 / m.getElement(1, 5), diff);

    assertEquals("error", 0.0, 0 / m.getElement(2, 0), diff0);
    assertEquals("error", 1.0, 0.4502298598 / m.getElement(2, 1), diff);
    assertEquals("error", 1.0, 0.4736877308 / m.getElement(2, 2), diff);
    assertEquals("error", 0.0, 0 / m.getElement(2, 3), diff0);
    assertEquals("error", 1.0, 0.1952733762 / m.getElement(2, 4), diff);
    assertEquals("error", 1.0, 0.1416435665 / m.getElement(2, 5), diff);

  }

}
