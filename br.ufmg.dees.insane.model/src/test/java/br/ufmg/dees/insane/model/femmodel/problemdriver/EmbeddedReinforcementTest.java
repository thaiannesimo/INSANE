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

package br.ufmg.dees.insane.model.femmodel.problemdriver;

import br.ufmg.dees.insane.analysismodel.CompositeReinforcedConcrete;
import br.ufmg.dees.insane.analysismodel.EmbeddedBond;
import br.ufmg.dees.insane.analysismodel.Line_2D;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.model.femmodel.element.ReinforcedElement;
import br.ufmg.dees.insane.model.femmodel.element.ReinforcedLayer;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.L3;
import br.ufmg.dees.insane.model.femmodel.shape.Q8;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import junit.framework.TestCase;

/**
 * A test of class EmbeddedReinforcement.
 * 
 * @author Saulo Silvestre
 * @since 16/10/2006
 */
public class EmbeddedReinforcementTest extends TestCase {

  private ReinforcedElement element;
  private Shape concreteShape;
  private Shape stellShape;
  private Node n1;
  private Node n2;
  private Node n3;
  private Node n4;
  private Node n5;
  private Node n6;
  private Node n7;
  private Node n8;
  private Node n9;
  private Node n10;
  private Node n11;
  private EmbeddedBond bondAnalModel;
  private CompositeReinforcedConcrete globalAnalysisModel;
  private Line_2D stellAnalModel;
  private PlaneStress concreteAnalModel;
  private LinearElasticIsotropic bondMaterial;
  private LinearElasticIsotropic steelMaterial;
  private LinearElasticIsotropic concreteMaterial;
  private PrescribedDegeneration bondDege;
  private PrescribedDegeneration steelDege;
  private PrescribedDegeneration concreteDege;
  private EmbeddedReinforcement problemDrive;
  private LinearElasticConstModel concreteConstModel;
  private LinearElasticConstModel steelConstModel;
  private LinearElasticConstModel bondConstModel;
  private ReinforcedLayer layer;

  /** {@inheritDoc} */
  protected void setUp() {

    problemDrive = new EmbeddedReinforcement();
    element = new ReinforcedElement();
    layer = new ReinforcedLayer();

    bondConstModel = new LinearElasticConstModel();
    bondAnalModel = new EmbeddedBond();
    bondMaterial = new LinearElasticIsotropic();
    bondMaterial.setMaterialValues("ELASTICITY", 200);
    bondDege = new PrescribedDegeneration();
    bondDege.setMaterial(bondMaterial);
    bondDege.setArea(6);
    steelConstModel = new LinearElasticConstModel();
    stellShape = new L3();
    stellAnalModel = new Line_2D();
    steelMaterial = new LinearElasticIsotropic();
    steelMaterial.setMaterialValues("ELASTICITY", 20000);
    steelDege = new PrescribedDegeneration();
    steelDege.setMaterial(steelMaterial);
    steelDege.setArea(3);
    concreteConstModel = new LinearElasticConstModel();
    element.setConstitutiveModel(concreteConstModel);
    concreteShape = new Q8();
    element.setShape(concreteShape);
    globalAnalysisModel = new CompositeReinforcedConcrete();
    concreteAnalModel = new PlaneStress();
    globalAnalysisModel.setParentAnalysisModel(concreteAnalModel);
    element.setAnalysisModel(globalAnalysisModel);
    element.setParentAnalysisModel(concreteAnalModel);
    concreteMaterial = new LinearElasticIsotropic();
    concreteMaterial.setMaterialValues("ELASTICITY", 2000);
    concreteDege = new PrescribedDegeneration();
    concreteDege.setThickness(5);
    concreteDege.setMaterial(concreteMaterial);
    element.addDegeneration(concreteDege);

    n1 = new Node();
    n1.setPoint(new IPoint3d());
    n1.setX(2.0);
    n1.setY(3.0);

    n2 = new Node();
    n2.setPoint(new IPoint3d());
    n2.setX(3.0);
    n2.setY(3.0);

    n3 = new Node();
    n3.setPoint(new IPoint3d());
    n3.setX(4.0);
    n3.setY(3.0);

    n4 = new Node();
    n4.setPoint(new IPoint3d());
    n4.setX(4.0);
    n4.setY(4.0);

    n5 = new Node();
    n5.setPoint(new IPoint3d());
    n5.setX(4.0);
    n5.setY(5.0);

    n6 = new Node();
    n6.setPoint(new IPoint3d());
    n6.setX(3.0);
    n6.setY(5.0);

    n7 = new Node();
    n7.setPoint(new IPoint3d());
    n7.setX(2.0);
    n7.setY(5.0);

    n8 = new Node();
    n8.setPoint(new IPoint3d());
    n8.setX(2.0);
    n8.setY(4.0);

    n9 = new Node();
    n9.setPoint(new IPoint3d());
    n9.setX(2.0);
    n9.setY(3.1);

    n10 = new Node();
    n10.setPoint(new IPoint3d());
    n10.setX(3.0);
    n10.setY(4.0);

    n11 = new Node();
    n11.setPoint(new IPoint3d());
    n11.setX(4.0);
    n11.setY(4.9);

    layer.setAnalysisModel(stellAnalModel);
    layer.setConstitutiveModel(steelConstModel);
    layer.setShape(stellShape);
    layer.addDegeneration(steelDege);
    layer.setBondAnalysisModel(bondAnalModel);
    layer.setBondConstitutiveModel(bondConstModel);
    layer.addBondDegeneration(bondDege);
    layer.addNode(n9);
    layer.addNode(n10);
    layer.addNode(n11);
    element.addLayer(layer);
    element.addNode(n1);
    element.addNode(n2);
    element.addNode(n3);
    element.addNode(n4);
    element.addNode(n5);
    element.addNode(n6);
    element.addNode(n7);
    element.addNode(n8);
    element.setGlobalAnalysisModel(globalAnalysisModel);
    element.setProblemDriver(problemDrive);
    element.init();
  }

  /**
   * Class under test method responsible for mounting the sub matrix kbb.
   * 
   * @throws Exception
   * 
   */
  public void testgetIncrementalKbb() throws Exception {

    IMatrix kbb = problemDrive.getIncrementalKbb(element, 0);

    IMatrix exp = new IMatrix(3, 3);
    exp.setElement(0, 0, 52461.1062068079188594);
    exp.setElement(0, 1, -59248.27371502000866322);
    exp.setElement(0, 2, 7325.312470095037154463);
    exp.setElement(1, 0, -59248.27371502000866322);
    exp.setElement(1, 1, 120649.127277571809872);
    exp.setElement(1, 2, -59248.27371502000866322);
    exp.setElement(2, 0, 7325.312470095037154463);
    exp.setElement(2, 1, -59248.27371502000866322);
    exp.setElement(2, 2, 52461.1062068079188594);

    for (int i = 0; i < kbb.getNumRow(); i++) {
      for (int j = 0; j < kbb.getNumCol(); j++) {
        assertEquals(kbb.getElement(i, j), exp.getElement(i, j), 0.00000001);
      }
    }
  }

  /**
   * Class under test method responsible for mounting the sub matrix kss.
   * 
   * @throws Exception
   * 
   */
  public void testgetIncrementalKss() throws Exception {

    IMatrix kss = problemDrive.getIncrementalKss(element, 0);

    IMatrix exp = new IMatrix(16, 16);
    exp.setElement(0, 0, 46370.1999826642);
    exp.setElement(0, 1, 41733.1799843977);
    exp.setElement(0, 2, -29841.8226618949);
    exp.setElement(0, 3, -26857.6403957054);
    exp.setElement(0, 4, 10980.487305628);
    exp.setElement(0, 5, 9882.43857506522);
    exp.setElement(0, 6, -13204.4767772038);
    exp.setElement(0, 7, -11884.0290994834);
    exp.setElement(0, 8, 13948.3253141179);
    exp.setElement(0, 9, 12553.4927827061);
    exp.setElement(0, 10, -14673.6941623133);
    exp.setElement(0, 11, -13206.324746082);
    exp.setElement(0, 12, 9274.07284938102);
    exp.setElement(0, 13, 8346.66556444291);
    exp.setElement(0, 14, -22853.091850379);
    exp.setElement(0, 15, -20567.7826653411);

    exp.setElement(1, 0, 41733.1799843977);
    exp.setElement(1, 1, 37559.861985958);
    exp.setElement(1, 2, -26857.6403957054);
    exp.setElement(1, 3, -24171.8763561349);
    exp.setElement(1, 4, 9882.43857506522);
    exp.setElement(1, 5, 8894.1947175587);
    exp.setElement(1, 6, -11884.0290994834);
    exp.setElement(1, 7, -10695.6261895351);
    exp.setElement(1, 8, 12553.4927827061);
    exp.setElement(1, 9, 11298.1435044355);
    exp.setElement(1, 10, -13206.324746082);
    exp.setElement(1, 11, -11885.6922714738);
    exp.setElement(1, 12, 8346.66556444291);
    exp.setElement(1, 13, 7511.99900799862);
    exp.setElement(1, 14, -20567.7826653411);
    exp.setElement(1, 15, -18511.004398807);

    exp.setElement(2, 0, -29841.8226618949);
    exp.setElement(2, 1, -26857.6403957054);
    exp.setElement(2, 2, 24409.6154983073);
    exp.setElement(2, 3, 21968.6539484765);
    exp.setElement(2, 4, -7873.16871358179);
    exp.setElement(2, 5, -7085.85184222361);
    exp.setElement(2, 6, 6120.47290366615);
    exp.setElement(2, 7, 5508.42561329953);
    exp.setElement(2, 8, -14673.6941623133);
    exp.setElement(2, 9, -13206.324746082);
    exp.setElement(2, 10, 8443.16444576884);
    exp.setElement(2, 11, 7598.84800119195);
    exp.setElement(2, 12, -7074.84616096861);
    exp.setElement(2, 13, -6367.36154487175);
    exp.setElement(2, 14, 20490.2788510164);
    exp.setElement(2, 15, 18441.2509659147);

    exp.setElement(3, 0, -26857.6403957054);
    exp.setElement(3, 1, -24171.8763561349);
    exp.setElement(3, 2, 21968.6539484765);
    exp.setElement(3, 3, 19771.7885536289);
    exp.setElement(3, 4, -7085.85184222361);
    exp.setElement(3, 5, -6377.26665800125);
    exp.setElement(3, 6, 5508.42561329953);
    exp.setElement(3, 7, 4957.58305196958);
    exp.setElement(3, 8, -13206.324746082);
    exp.setElement(3, 9, -11885.6922714738);
    exp.setElement(3, 10, 7598.84800119195);
    exp.setElement(3, 11, 6838.96320107276);
    exp.setElement(3, 12, -6367.36154487175);
    exp.setElement(3, 13, -5730.62539038457);
    exp.setElement(3, 14, 18441.2509659147);
    exp.setElement(3, 15, 16597.1258693233);

    exp.setElement(4, 0, 10980.487305628);
    exp.setElement(4, 1, 9882.43857506522);
    exp.setElement(4, 2, -7873.16871358179);
    exp.setElement(4, 3, -7085.85184222361);
    exp.setElement(4, 4, 3445.5790275449);
    exp.setElement(4, 5, 3101.02112479041);
    exp.setElement(4, 6, -5800.03510120912);
    exp.setElement(4, 7, -5220.03159108821);
    exp.setElement(4, 8, 9274.07284938102);
    exp.setElement(4, 9, 8346.66556444291);
    exp.setElement(4, 10, -7074.84616096861);
    exp.setElement(4, 11, -6367.36154487175);
    exp.setElement(4, 12, 3355.7677403736);
    exp.setElement(4, 13, 3020.19096633624);
    exp.setElement(4, 14, -6307.85694716801);
    exp.setElement(4, 15, -5677.07125245121);

    exp.setElement(5, 0, 9882.43857506522);
    exp.setElement(5, 1, 8894.1947175587);
    exp.setElement(5, 2, -7085.85184222361);
    exp.setElement(5, 3, -6377.26665800125);
    exp.setElement(5, 4, 3101.02112479041);
    exp.setElement(5, 5, 2790.91901231137);
    exp.setElement(5, 6, -5220.03159108821);
    exp.setElement(5, 7, -4698.02843197939);
    exp.setElement(5, 8, 8346.66556444291);
    exp.setElement(5, 9, 7511.99900799862);
    exp.setElement(5, 10, -6367.36154487175);
    exp.setElement(5, 11, -5730.62539038457);
    exp.setElement(5, 12, 3020.19096633624);
    exp.setElement(5, 13, 2718.17186970261);
    exp.setElement(5, 14, -5677.07125245121);
    exp.setElement(5, 15, -5109.36412720609);

    exp.setElement(6, 0, -13204.4767772038);
    exp.setElement(6, 1, -11884.0290994834);
    exp.setElement(6, 2, 6120.47290366615);
    exp.setElement(6, 3, 5508.42561329953);
    exp.setElement(6, 4, -5800.03510120912);
    exp.setElement(6, 5, -5220.03159108821);
    exp.setElement(6, 6, 17688.511645478);
    exp.setElement(6, 7, 15919.6604809302);
    exp.setElement(6, 8, -22853.091850379);
    exp.setElement(6, 9, -20567.7826653411);
    exp.setElement(6, 10, 20490.2788510164);
    exp.setElement(6, 11, 18441.2509659147);
    exp.setElement(6, 12, -6307.85694716801);
    exp.setElement(6, 13, -5677.07125245121);
    exp.setElement(6, 14, 3866.19727579934);
    exp.setElement(6, 15, 3479.57754821941);

    exp.setElement(7, 0, -11884.0290994834);
    exp.setElement(7, 1, -10695.6261895351);
    exp.setElement(7, 2, 5508.42561329953);
    exp.setElement(7, 3, 4957.58305196958);
    exp.setElement(7, 4, -5220.03159108821);
    exp.setElement(7, 5, -4698.02843197939);
    exp.setElement(7, 6, 15919.6604809302);
    exp.setElement(7, 7, 14327.6944328372);
    exp.setElement(7, 8, -20567.7826653411);
    exp.setElement(7, 9, -18511.004398807);
    exp.setElement(7, 10, 18441.2509659147);
    exp.setElement(7, 11, 16597.1258693233);
    exp.setElement(7, 12, -5677.07125245121);
    exp.setElement(7, 13, -5109.36412720609);
    exp.setElement(7, 14, 3479.57754821941);
    exp.setElement(7, 15, 3131.61979339747);

    exp.setElement(8, 0, 13948.3253141179);
    exp.setElement(8, 1, 12553.4927827061);
    exp.setElement(8, 2, -14673.6941623133);
    exp.setElement(8, 3, -13206.324746082);
    exp.setElement(8, 4, 9274.07284938102);
    exp.setElement(8, 5, 8346.66556444291);
    exp.setElement(8, 6, -22853.091850379);
    exp.setElement(8, 7, -20567.7826653411);
    exp.setElement(8, 8, 46370.1999826642);
    exp.setElement(8, 9, 41733.1799843977);
    exp.setElement(8, 10, -29841.8226618949);
    exp.setElement(8, 11, -26857.6403957054);
    exp.setElement(8, 12, 10980.487305628);
    exp.setElement(8, 13, 9882.43857506522);
    exp.setElement(8, 14, -13204.4767772038);
    exp.setElement(8, 15, -11884.0290994834);

    exp.setElement(9, 0, 12553.4927827061);
    exp.setElement(9, 1, 11298.1435044355);
    exp.setElement(9, 2, -13206.324746082);
    exp.setElement(9, 3, -11885.6922714738);
    exp.setElement(9, 4, 8346.66556444291);
    exp.setElement(9, 5, 7511.99900799862);
    exp.setElement(9, 6, -20567.7826653411);
    exp.setElement(9, 7, -18511.004398807);
    exp.setElement(9, 8, 41733.1799843977);
    exp.setElement(9, 9, 37559.861985958);
    exp.setElement(9, 10, -26857.6403957054);
    exp.setElement(9, 11, -24171.8763561349);
    exp.setElement(9, 12, 9882.43857506522);
    exp.setElement(9, 13, 8894.1947175587);
    exp.setElement(9, 14, -11884.0290994834);
    exp.setElement(9, 15, -10695.6261895351);

    exp.setElement(10, 0, -14673.6941623133);
    exp.setElement(10, 1, -13206.324746082);
    exp.setElement(10, 2, 8443.16444576884);
    exp.setElement(10, 3, 7598.84800119195);
    exp.setElement(10, 4, -7074.84616096861);
    exp.setElement(10, 5, -6367.36154487175);
    exp.setElement(10, 6, 20490.2788510164);
    exp.setElement(10, 7, 18441.2509659147);
    exp.setElement(10, 8, -29841.8226618949);
    exp.setElement(10, 9, -26857.6403957054);
    exp.setElement(10, 10, 24409.6154983073);
    exp.setElement(10, 11, 21968.6539484765);
    exp.setElement(10, 12, -7873.16871358179);
    exp.setElement(10, 13, -7085.85184222361);
    exp.setElement(10, 14, 6120.47290366615);
    exp.setElement(10, 15, 5508.42561329953);

    exp.setElement(11, 0, -13206.324746082);
    exp.setElement(11, 1, -11885.6922714738);
    exp.setElement(11, 2, 7598.84800119195);
    exp.setElement(11, 3, 6838.96320107276);
    exp.setElement(11, 4, -6367.36154487175);
    exp.setElement(11, 5, -5730.62539038457);
    exp.setElement(11, 6, 18441.2509659147);
    exp.setElement(11, 7, 16597.1258693233);
    exp.setElement(11, 8, -26857.6403957054);
    exp.setElement(11, 9, -24171.8763561349);
    exp.setElement(11, 10, 21968.6539484765);
    exp.setElement(11, 11, 19771.7885536289);
    exp.setElement(11, 12, -7085.85184222361);
    exp.setElement(11, 13, -6377.26665800125);
    exp.setElement(11, 14, 5508.42561329953);
    exp.setElement(11, 15, 4957.58305196958);

    exp.setElement(12, 0, 9274.07284938102);
    exp.setElement(12, 1, 8346.66556444291);
    exp.setElement(12, 2, -7074.84616096861);
    exp.setElement(12, 3, -6367.36154487175);
    exp.setElement(12, 4, 3355.7677403736);
    exp.setElement(12, 5, 3020.19096633624);
    exp.setElement(12, 6, -6307.85694716801);
    exp.setElement(12, 7, -5677.07125245121);
    exp.setElement(12, 8, 10980.487305628);
    exp.setElement(12, 9, 9882.43857506522);
    exp.setElement(12, 10, -7873.16871358179);
    exp.setElement(12, 11, -7085.85184222361);
    exp.setElement(12, 12, 3445.5790275449);
    exp.setElement(12, 13, 3101.02112479041);
    exp.setElement(12, 14, -5800.03510120912);
    exp.setElement(12, 15, -5220.03159108821);

    exp.setElement(13, 0, 8346.66556444291);
    exp.setElement(13, 1, 7511.99900799862);
    exp.setElement(13, 2, -6367.36154487175);
    exp.setElement(13, 3, -5730.62539038457);
    exp.setElement(13, 4, 3020.19096633624);
    exp.setElement(13, 5, 2718.17186970261);
    exp.setElement(13, 6, -5677.07125245121);
    exp.setElement(13, 7, -5109.36412720609);
    exp.setElement(13, 8, 9882.43857506522);
    exp.setElement(13, 9, 8894.1947175587);
    exp.setElement(13, 10, -7085.85184222361);
    exp.setElement(13, 11, -6377.26665800125);
    exp.setElement(13, 12, 3101.02112479041);
    exp.setElement(13, 13, 2790.91901231137);
    exp.setElement(13, 14, -5220.03159108821);
    exp.setElement(13, 15, -4698.02843197939);

    exp.setElement(14, 0, -22853.091850379);
    exp.setElement(14, 1, -20567.7826653411);
    exp.setElement(14, 2, 20490.2788510164);
    exp.setElement(14, 3, 18441.2509659147);
    exp.setElement(14, 4, -6307.85694716801);
    exp.setElement(14, 5, -5677.07125245121);
    exp.setElement(14, 6, 3866.19727579934);
    exp.setElement(14, 7, 3479.57754821941);
    exp.setElement(14, 8, -13204.4767772038);
    exp.setElement(14, 9, -11884.0290994834);
    exp.setElement(14, 10, 6120.47290366615);
    exp.setElement(14, 11, 5508.42561329953);
    exp.setElement(14, 12, -5800.03510120912);
    exp.setElement(14, 13, -5220.03159108821);
    exp.setElement(14, 14, 17688.511645478);
    exp.setElement(14, 15, 15919.6604809302);

    exp.setElement(15, 0, -20567.7826653411);
    exp.setElement(15, 1, -18511.004398807);
    exp.setElement(15, 2, 18441.2509659147);
    exp.setElement(15, 3, 16597.1258693233);
    exp.setElement(15, 4, -5677.07125245121);
    exp.setElement(15, 5, -5109.36412720609);
    exp.setElement(15, 6, 3479.57754821941);
    exp.setElement(15, 7, 3131.61979339747);
    exp.setElement(15, 8, -11884.0290994834);
    exp.setElement(15, 9, -10695.6261895351);
    exp.setElement(15, 10, 5508.42561329953);
    exp.setElement(15, 11, 4957.58305196958);
    exp.setElement(15, 12, -5220.03159108821);
    exp.setElement(15, 13, -4698.02843197939);
    exp.setElement(15, 14, 15919.6604809302);
    exp.setElement(15, 15, 14327.6944328372);

    for (int i = 0; i < kss.getNumRow(); i++) {
      for (int j = 0; j < kss.getNumCol(); j++) {
        assertEquals(kss.getElement(i, j), exp.getElement(i, j), 0.00001);
      }
    }
  }

  /**
   * Class under test method responsible for mounting the sub matrix kss.
   * 
   * @throws Exception
   * 
   */
  public void testgetIncrementalKbs() throws Exception {

    IMatrix kss = problemDrive.getIncrementalKbs(element, 0);

    IMatrix exp = new IMatrix(3, 16);
    exp.setElement(0, 0, 44116.0220989396);
    exp.setElement(0, 1, 39704.4198890456);
    exp.setElement(0, 2, -22099.4475133703);
    exp.setElement(0, 3, -19889.5027620332);
    exp.setElement(0, 4, 10801.104972279);
    exp.setElement(0, 5, 9720.99447505112);
    exp.setElement(0, 6, -21049.7237569809);
    exp.setElement(0, 7, -18944.7513812828);
    exp.setElement(0, 8, 15773.4806629699);
    exp.setElement(0, 9, 14196.1325966729);
    exp.setElement(0, 10, -22099.4475138839);
    exp.setElement(0, 11, -19889.5027624955);
    exp.setElement(0, 12, 9309.39226511597);
    exp.setElement(0, 13, 8378.45303860437);
    exp.setElement(0, 14, -14751.3812150693);
    exp.setElement(0, 15, -13276.2430935624);

    exp.setElement(1, 0, -59889.5027619096);
    exp.setElement(1, 1, -53900.5524857186);
    exp.setElement(1, 2, 44198.8950272542);
    exp.setElement(1, 3, 39779.0055245288);
    exp.setElement(1, 4, -20110.4972373949);
    exp.setElement(1, 5, -18099.4475136554);
    exp.setElement(1, 6, 35801.1049720503);
    exp.setElement(1, 7, 32220.9944748452);
    exp.setElement(1, 8, -59889.5027619096);
    exp.setElement(1, 9, -53900.5524857186);
    exp.setElement(1, 10, 44198.8950272542);
    exp.setElement(1, 11, 39779.0055245288);
    exp.setElement(1, 12, -20110.4972373949);
    exp.setElement(1, 13, -18099.4475136554);
    exp.setElement(1, 14, 35801.1049720503);
    exp.setElement(1, 15, 32220.9944748452);

    exp.setElement(2, 0, 15773.4806629699);
    exp.setElement(2, 1, 14196.1325966729);
    exp.setElement(2, 2, -22099.4475138839);
    exp.setElement(2, 3, -19889.5027624955);
    exp.setElement(2, 4, 9309.39226511597);
    exp.setElement(2, 5, 8378.45303860437);
    exp.setElement(2, 6, -14751.3812150693);
    exp.setElement(2, 7, -13276.2430935624);
    exp.setElement(2, 8, 44116.0220989396);
    exp.setElement(2, 9, 39704.4198890456);
    exp.setElement(2, 10, -22099.4475133703);
    exp.setElement(2, 11, -19889.5027620332);
    exp.setElement(2, 12, 10801.104972279);
    exp.setElement(2, 13, 9720.99447505112);
    exp.setElement(2, 14, -21049.7237569809);
    exp.setElement(2, 15, -18944.7513812828);

    for (int i = 0; i < kss.getNumRow(); i++) {
      for (int j = 0; j < kss.getNumCol(); j++) {
        assertEquals(kss.getElement(i, j), exp.getElement(i, j), 0.00001);
      }
    }
  }

  /**
   * Class under test method responsible for mounting the sub matrix k.
   * 
   * @throws Exception
   * 
   */
  public void testgetIncrementalK() throws Exception {

    IMatrix k = problemDrive.getIncrementalK(element);
    IMatrix exp = new IMatrix(19, 19);

    exp.setElement(0, 0, 46370.1999826642);
    exp.setElement(0, 1, 41733.1799843977);
    exp.setElement(0, 2, -29841.8226618949);
    exp.setElement(0, 3, -26857.6403957054);
    exp.setElement(0, 4, 10980.487305628);
    exp.setElement(0, 5, 9882.43857506522);
    exp.setElement(0, 6, -13204.4767772038);
    exp.setElement(0, 7, -11884.0290994834);
    exp.setElement(0, 8, 13948.3253141179);
    exp.setElement(0, 9, 12553.4927827061);
    exp.setElement(0, 10, -14673.6941623133);
    exp.setElement(0, 11, -13206.324746082);
    exp.setElement(0, 12, 9274.07284938102);
    exp.setElement(0, 13, 8346.66556444291);
    exp.setElement(0, 14, -22853.091850379);
    exp.setElement(0, 15, -20567.7826653411);
    exp.setElement(0, 16, 44116.0220989396);
    exp.setElement(0, 17, -59889.5027619096);
    exp.setElement(0, 18, 15773.4806629699);
    exp.setElement(1, 0, 41733.1799843977);
    exp.setElement(1, 1, 37559.861985958);
    exp.setElement(1, 2, -26857.6403957054);
    exp.setElement(1, 3, -24171.8763561349);
    exp.setElement(1, 4, 9882.43857506522);
    exp.setElement(1, 5, 8894.1947175587);
    exp.setElement(1, 6, -11884.0290994834);
    exp.setElement(1, 7, -10695.6261895351);
    exp.setElement(1, 8, 12553.4927827061);
    exp.setElement(1, 9, 11298.1435044355);
    exp.setElement(1, 10, -13206.324746082);
    exp.setElement(1, 11, -11885.6922714738);
    exp.setElement(1, 12, 8346.66556444291);
    exp.setElement(1, 13, 7511.99900799862);
    exp.setElement(1, 14, -20567.7826653411);
    exp.setElement(1, 15, -18511.004398807);
    exp.setElement(1, 16, 39704.4198890456);
    exp.setElement(1, 17, -53900.5524857186);
    exp.setElement(1, 18, 14196.1325966729);
    exp.setElement(2, 0, -29841.8226618949);
    exp.setElement(2, 1, -26857.6403957054);
    exp.setElement(2, 2, 24409.6154983073);
    exp.setElement(2, 3, 21968.6539484765);
    exp.setElement(2, 4, -7873.16871358179);
    exp.setElement(2, 5, -7085.85184222361);
    exp.setElement(2, 6, 6120.47290366615);
    exp.setElement(2, 7, 5508.42561329953);
    exp.setElement(2, 8, -14673.6941623133);
    exp.setElement(2, 9, -13206.324746082);
    exp.setElement(2, 10, 8443.16444576884);
    exp.setElement(2, 11, 7598.84800119195);
    exp.setElement(2, 12, -7074.84616096861);
    exp.setElement(2, 13, -6367.36154487175);
    exp.setElement(2, 14, 20490.2788510164);
    exp.setElement(2, 15, 18441.2509659147);
    exp.setElement(2, 16, -22099.4475133703);
    exp.setElement(2, 17, 44198.8950272542);
    exp.setElement(2, 18, -22099.4475138839);
    exp.setElement(3, 0, -26857.6403957054);
    exp.setElement(3, 1, -24171.8763561349);
    exp.setElement(3, 2, 21968.6539484765);
    exp.setElement(3, 3, 19771.7885536289);
    exp.setElement(3, 4, -7085.85184222361);
    exp.setElement(3, 5, -6377.26665800125);
    exp.setElement(3, 6, 5508.42561329953);
    exp.setElement(3, 7, 4957.58305196958);
    exp.setElement(3, 8, -13206.324746082);
    exp.setElement(3, 9, -11885.6922714738);
    exp.setElement(3, 10, 7598.84800119195);
    exp.setElement(3, 11, 6838.96320107276);
    exp.setElement(3, 12, -6367.36154487175);
    exp.setElement(3, 13, -5730.62539038457);
    exp.setElement(3, 14, 18441.2509659147);
    exp.setElement(3, 15, 16597.1258693233);
    exp.setElement(3, 16, -19889.5027620332);
    exp.setElement(3, 17, 39779.0055245288);
    exp.setElement(3, 18, -19889.5027624955);
    exp.setElement(4, 0, 10980.487305628);
    exp.setElement(4, 1, 9882.43857506522);
    exp.setElement(4, 2, -7873.16871358179);
    exp.setElement(4, 3, -7085.85184222361);
    exp.setElement(4, 4, 3445.5790275449);
    exp.setElement(4, 5, 3101.02112479041);
    exp.setElement(4, 6, -5800.03510120912);
    exp.setElement(4, 7, -5220.03159108821);
    exp.setElement(4, 8, 9274.07284938102);
    exp.setElement(4, 9, 8346.66556444291);
    exp.setElement(4, 10, -7074.84616096861);
    exp.setElement(4, 11, -6367.36154487175);
    exp.setElement(4, 12, 3355.7677403736);
    exp.setElement(4, 13, 3020.19096633624);
    exp.setElement(4, 14, -6307.85694716801);
    exp.setElement(4, 15, -5677.07125245121);
    exp.setElement(4, 16, 10801.104972279);
    exp.setElement(4, 17, -20110.4972373949);
    exp.setElement(4, 18, 9309.39226511597);
    exp.setElement(5, 0, 9882.43857506522);
    exp.setElement(5, 1, 8894.1947175587);
    exp.setElement(5, 2, -7085.85184222361);
    exp.setElement(5, 3, -6377.26665800125);
    exp.setElement(5, 4, 3101.02112479041);
    exp.setElement(5, 5, 2790.91901231137);
    exp.setElement(5, 6, -5220.03159108821);
    exp.setElement(5, 7, -4698.02843197939);
    exp.setElement(5, 8, 8346.66556444291);
    exp.setElement(5, 9, 7511.99900799862);
    exp.setElement(5, 10, -6367.36154487175);
    exp.setElement(5, 11, -5730.62539038457);
    exp.setElement(5, 12, 3020.19096633624);
    exp.setElement(5, 13, 2718.17186970261);
    exp.setElement(5, 14, -5677.07125245121);
    exp.setElement(5, 15, -5109.36412720609);
    exp.setElement(5, 16, 9720.99447505112);
    exp.setElement(5, 17, -18099.4475136554);
    exp.setElement(5, 18, 8378.45303860437);
    exp.setElement(6, 0, -13204.4767772038);
    exp.setElement(6, 1, -11884.0290994834);
    exp.setElement(6, 2, 6120.47290366615);
    exp.setElement(6, 3, 5508.42561329953);
    exp.setElement(6, 4, -5800.03510120912);
    exp.setElement(6, 5, -5220.03159108821);
    exp.setElement(6, 6, 17688.511645478);
    exp.setElement(6, 7, 15919.6604809302);
    exp.setElement(6, 8, -22853.091850379);
    exp.setElement(6, 9, -20567.7826653411);
    exp.setElement(6, 10, 20490.2788510164);
    exp.setElement(6, 11, 18441.2509659147);
    exp.setElement(6, 12, -6307.85694716801);
    exp.setElement(6, 13, -5677.07125245121);
    exp.setElement(6, 14, 3866.19727579934);
    exp.setElement(6, 15, 3479.57754821941);
    exp.setElement(6, 16, -21049.7237569809);
    exp.setElement(6, 17, 35801.1049720503);
    exp.setElement(6, 18, -14751.3812150693);
    exp.setElement(7, 0, -11884.0290994834);
    exp.setElement(7, 1, -10695.6261895351);
    exp.setElement(7, 2, 5508.42561329953);
    exp.setElement(7, 3, 4957.58305196958);
    exp.setElement(7, 4, -5220.03159108821);
    exp.setElement(7, 5, -4698.02843197939);
    exp.setElement(7, 6, 15919.6604809302);
    exp.setElement(7, 7, 14327.6944328372);
    exp.setElement(7, 8, -20567.7826653411);
    exp.setElement(7, 9, -18511.004398807);
    exp.setElement(7, 10, 18441.2509659147);
    exp.setElement(7, 11, 16597.1258693233);
    exp.setElement(7, 12, -5677.07125245121);
    exp.setElement(7, 13, -5109.36412720609);
    exp.setElement(7, 14, 3479.57754821941);
    exp.setElement(7, 15, 3131.61979339747);
    exp.setElement(7, 16, -18944.7513812828);
    exp.setElement(7, 17, 32220.9944748452);
    exp.setElement(7, 18, -13276.2430935624);
    exp.setElement(8, 0, 13948.3253141179);
    exp.setElement(8, 1, 12553.4927827061);
    exp.setElement(8, 2, -14673.6941623133);
    exp.setElement(8, 3, -13206.324746082);
    exp.setElement(8, 4, 9274.07284938102);
    exp.setElement(8, 5, 8346.66556444291);
    exp.setElement(8, 6, -22853.091850379);
    exp.setElement(8, 7, -20567.7826653411);
    exp.setElement(8, 8, 46370.1999826642);
    exp.setElement(8, 9, 41733.1799843977);
    exp.setElement(8, 10, -29841.8226618949);
    exp.setElement(8, 11, -26857.6403957054);
    exp.setElement(8, 12, 10980.487305628);
    exp.setElement(8, 13, 9882.43857506522);
    exp.setElement(8, 14, -13204.4767772038);
    exp.setElement(8, 15, -11884.0290994834);
    exp.setElement(8, 16, 15773.4806629699);
    exp.setElement(8, 17, -59889.5027619096);
    exp.setElement(8, 18, 44116.0220989396);
    exp.setElement(9, 0, 12553.4927827061);
    exp.setElement(9, 1, 11298.1435044355);
    exp.setElement(9, 2, -13206.324746082);
    exp.setElement(9, 3, -11885.6922714738);
    exp.setElement(9, 4, 8346.66556444291);
    exp.setElement(9, 5, 7511.99900799862);
    exp.setElement(9, 6, -20567.7826653411);
    exp.setElement(9, 7, -18511.004398807);
    exp.setElement(9, 8, 41733.1799843977);
    exp.setElement(9, 9, 37559.861985958);
    exp.setElement(9, 10, -26857.6403957054);
    exp.setElement(9, 11, -24171.8763561349);
    exp.setElement(9, 12, 9882.43857506522);
    exp.setElement(9, 13, 8894.1947175587);
    exp.setElement(9, 14, -11884.0290994834);
    exp.setElement(9, 15, -10695.6261895351);
    exp.setElement(9, 16, 14196.1325966729);
    exp.setElement(9, 17, -53900.5524857186);
    exp.setElement(9, 18, 39704.4198890456);
    exp.setElement(10, 0, -14673.6941623133);
    exp.setElement(10, 1, -13206.324746082);
    exp.setElement(10, 2, 8443.16444576884);
    exp.setElement(10, 3, 7598.84800119195);
    exp.setElement(10, 4, -7074.84616096861);
    exp.setElement(10, 5, -6367.36154487175);
    exp.setElement(10, 6, 20490.2788510164);
    exp.setElement(10, 7, 18441.2509659147);
    exp.setElement(10, 8, -29841.8226618949);
    exp.setElement(10, 9, -26857.6403957054);
    exp.setElement(10, 10, 24409.6154983073);
    exp.setElement(10, 11, 21968.6539484765);
    exp.setElement(10, 12, -7873.16871358179);
    exp.setElement(10, 13, -7085.85184222361);
    exp.setElement(10, 14, 6120.47290366615);
    exp.setElement(10, 15, 5508.42561329953);
    exp.setElement(10, 16, -22099.4475138839);
    exp.setElement(10, 17, 44198.8950272542);
    exp.setElement(10, 18, -22099.4475133703);
    exp.setElement(11, 0, -13206.324746082);
    exp.setElement(11, 1, -11885.6922714738);
    exp.setElement(11, 2, 7598.84800119195);
    exp.setElement(11, 3, 6838.96320107276);
    exp.setElement(11, 4, -6367.36154487175);
    exp.setElement(11, 5, -5730.62539038457);
    exp.setElement(11, 6, 18441.2509659147);
    exp.setElement(11, 7, 16597.1258693233);
    exp.setElement(11, 8, -26857.6403957054);
    exp.setElement(11, 9, -24171.8763561349);
    exp.setElement(11, 10, 21968.6539484765);
    exp.setElement(11, 11, 19771.7885536289);
    exp.setElement(11, 12, -7085.85184222361);
    exp.setElement(11, 13, -6377.26665800125);
    exp.setElement(11, 14, 5508.42561329953);
    exp.setElement(11, 15, 4957.58305196958);
    exp.setElement(11, 16, -19889.5027624955);
    exp.setElement(11, 17, 39779.0055245288);
    exp.setElement(11, 18, -19889.5027620332);
    exp.setElement(12, 0, 9274.07284938102);
    exp.setElement(12, 1, 8346.66556444291);
    exp.setElement(12, 2, -7074.84616096861);
    exp.setElement(12, 3, -6367.36154487175);
    exp.setElement(12, 4, 3355.7677403736);
    exp.setElement(12, 5, 3020.19096633624);
    exp.setElement(12, 6, -6307.85694716801);
    exp.setElement(12, 7, -5677.07125245121);
    exp.setElement(12, 8, 10980.487305628);
    exp.setElement(12, 9, 9882.43857506522);
    exp.setElement(12, 10, -7873.16871358179);
    exp.setElement(12, 11, -7085.85184222361);
    exp.setElement(12, 12, 3445.5790275449);
    exp.setElement(12, 13, 3101.02112479041);
    exp.setElement(12, 14, -5800.03510120912);
    exp.setElement(12, 15, -5220.03159108821);
    exp.setElement(12, 16, 9309.39226511597);
    exp.setElement(12, 17, -20110.4972373949);
    exp.setElement(12, 18, 10801.104972279);
    exp.setElement(13, 0, 8346.66556444291);
    exp.setElement(13, 1, 7511.99900799862);
    exp.setElement(13, 2, -6367.36154487175);
    exp.setElement(13, 3, -5730.62539038457);
    exp.setElement(13, 4, 3020.19096633624);
    exp.setElement(13, 5, 2718.17186970261);
    exp.setElement(13, 6, -5677.07125245121);
    exp.setElement(13, 7, -5109.36412720609);
    exp.setElement(13, 8, 9882.43857506522);
    exp.setElement(13, 9, 8894.1947175587);
    exp.setElement(13, 10, -7085.85184222361);
    exp.setElement(13, 11, -6377.26665800125);
    exp.setElement(13, 12, 3101.02112479041);
    exp.setElement(13, 13, 2790.91901231137);
    exp.setElement(13, 14, -5220.03159108821);
    exp.setElement(13, 15, -4698.02843197939);
    exp.setElement(13, 16, 8378.45303860437);
    exp.setElement(13, 17, -18099.4475136554);
    exp.setElement(13, 18, 9720.99447505112);
    exp.setElement(14, 0, -22853.091850379);
    exp.setElement(14, 1, -20567.7826653411);
    exp.setElement(14, 2, 20490.2788510164);
    exp.setElement(14, 3, 18441.2509659147);
    exp.setElement(14, 4, -6307.85694716801);
    exp.setElement(14, 5, -5677.07125245121);
    exp.setElement(14, 6, 3866.19727579934);
    exp.setElement(14, 7, 3479.57754821941);
    exp.setElement(14, 8, -13204.4767772038);
    exp.setElement(14, 9, -11884.0290994834);
    exp.setElement(14, 10, 6120.47290366615);
    exp.setElement(14, 11, 5508.42561329953);
    exp.setElement(14, 12, -5800.03510120912);
    exp.setElement(14, 13, -5220.03159108821);
    exp.setElement(14, 14, 17688.511645478);
    exp.setElement(14, 15, 15919.6604809302);
    exp.setElement(14, 16, -14751.3812150693);
    exp.setElement(14, 17, 35801.1049720503);
    exp.setElement(14, 18, -21049.7237569809);
    exp.setElement(15, 0, -20567.7826653411);
    exp.setElement(15, 1, -18511.004398807);
    exp.setElement(15, 2, 18441.2509659147);
    exp.setElement(15, 3, 16597.1258693233);
    exp.setElement(15, 4, -5677.07125245121);
    exp.setElement(15, 5, -5109.36412720609);
    exp.setElement(15, 6, 3479.57754821941);
    exp.setElement(15, 7, 3131.61979339747);
    exp.setElement(15, 8, -11884.0290994834);
    exp.setElement(15, 9, -10695.6261895351);
    exp.setElement(15, 10, 5508.42561329953);
    exp.setElement(15, 11, 4957.58305196958);
    exp.setElement(15, 12, -5220.03159108821);
    exp.setElement(15, 13, -4698.02843197939);
    exp.setElement(15, 14, 15919.6604809302);
    exp.setElement(15, 15, 14327.6944328372);
    exp.setElement(15, 16, -13276.2430935624);
    exp.setElement(15, 17, 32220.9944748452);
    exp.setElement(15, 18, -18944.7513812828);
    exp.setElement(16, 0, 44116.0220989396);
    exp.setElement(16, 1, 39704.4198890456);
    exp.setElement(16, 2, -22099.4475133703);
    exp.setElement(16, 3, -19889.5027620332);
    exp.setElement(16, 4, 10801.104972279);
    exp.setElement(16, 5, 9720.99447505112);
    exp.setElement(16, 6, -21049.7237569809);
    exp.setElement(16, 7, -18944.7513812828);
    exp.setElement(16, 8, 15773.4806629699);
    exp.setElement(16, 9, 14196.1325966729);
    exp.setElement(16, 10, -22099.4475138839);
    exp.setElement(16, 11, -19889.5027624955);
    exp.setElement(16, 12, 9309.39226511597);
    exp.setElement(16, 13, 8378.45303860437);
    exp.setElement(16, 14, -14751.3812150693);
    exp.setElement(16, 15, -13276.2430935624);
    exp.setElement(16, 16, 52461.1062068079);
    exp.setElement(16, 17, -59248.27371502);
    exp.setElement(16, 18, 7325.31247009503);
    exp.setElement(17, 0, -59889.5027619096);
    exp.setElement(17, 1, -53900.5524857186);
    exp.setElement(17, 2, 44198.8950272542);
    exp.setElement(17, 3, 39779.0055245288);
    exp.setElement(17, 4, -20110.4972373949);
    exp.setElement(17, 5, -18099.4475136554);
    exp.setElement(17, 6, 35801.1049720503);
    exp.setElement(17, 7, 32220.9944748452);
    exp.setElement(17, 8, -59889.5027619096);
    exp.setElement(17, 9, -53900.5524857186);
    exp.setElement(17, 10, 44198.8950272542);
    exp.setElement(17, 11, 39779.0055245288);
    exp.setElement(17, 12, -20110.4972373949);
    exp.setElement(17, 13, -18099.4475136554);
    exp.setElement(17, 14, 35801.1049720503);
    exp.setElement(17, 15, 32220.9944748452);
    exp.setElement(17, 16, -59248.27371502);
    exp.setElement(17, 17, 120649.127277571);
    exp.setElement(17, 18, -59248.27371502);
    exp.setElement(18, 0, 15773.4806629699);
    exp.setElement(18, 1, 14196.1325966729);
    exp.setElement(18, 2, -22099.4475138839);
    exp.setElement(18, 3, -19889.5027624955);
    exp.setElement(18, 4, 9309.39226511597);
    exp.setElement(18, 5, 8378.45303860437);
    exp.setElement(18, 6, -14751.3812150693);
    exp.setElement(18, 7, -13276.2430935624);
    exp.setElement(18, 8, 44116.0220989396);
    exp.setElement(18, 9, 39704.4198890456);
    exp.setElement(18, 10, -22099.4475133703);
    exp.setElement(18, 11, -19889.5027620332);
    exp.setElement(18, 12, 10801.104972279);
    exp.setElement(18, 13, 9720.99447505112);
    exp.setElement(18, 14, -21049.7237569809);
    exp.setElement(18, 15, -18944.7513812828);
    exp.setElement(18, 16, 7325.31247009503);
    exp.setElement(18, 17, -59248.27371502);
    exp.setElement(18, 18, 52461.1062068079);

    for (int i = 0; i < k.getNumRow(); i++) {
      for (int j = 0; j < k.getNumCol(); j++) {
        assertEquals(k.getElement(i, j), exp.getElement(i, j), 0.00001);
      }
    }
  }
}
