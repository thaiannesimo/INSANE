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

package br.ufmg.dees.insane.model.femModel.problemDriver;

//import br.ufmg.dees.insane.analysisModel.CompositeQuadrilateral;
//import br.ufmg.dees.insane.analysisModel.EmbeddedBond;
//import br.ufmg.dees.insane.analysisModel.Line_2D;
//import br.ufmg.dees.insane.analysisModel.PlaneStress;
//import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
//import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
//import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
//import br.ufmg.dees.insane.model.femModel.element.ReinforcedLayer;
//import br.ufmg.dees.insane.model.femModel.element.ReinforcedPlaneElement;
//import br.ufmg.dees.insane.model.femModel.node.Node;
//import br.ufmg.dees.insane.model.femModel.shape.L3;
//import br.ufmg.dees.insane.model.femModel.shape.Q8;
//import br.ufmg.dees.insane.model.femModel.shape.Shape;
//import br.ufmg.dees.insane.util.geometry.IPoint3d;
//import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import junit.framework.TestCase;

/**
 * A test of class EmbeddedReinforcement.
 * @author Saulo Silvestre de castro
 * @since January 2013.
 */
public class EmbeddedTest extends TestCase {

//	private ReinforcedPlaneElement element;
//	private Shape concreteShape;
//	private Shape stellShape;
//	private Node n1;
//	private Node n2;
//	private Node n3;
//	private Node n4;
//	private Node n5;
//	private Node n6;
//	private Node n7;
//	private Node n8;
//	private Node n9;
//	private Node n10;
//	private Node n11;
//	private EmbeddedBond bondAnalModel;
//	private CompositeQuadrilateral globalAnalysisModel;
//	private Line_2D stellAnalModel;
//	private PlaneStress concreteAnalModel;
//	private LinearElasticIsotropic bondMaterial;
//	private LinearElasticIsotropic steelMaterial;
//	private LinearElasticIsotropic concreteMaterial;
//	private PrescribedDegeneration bondDege;
//	private PrescribedDegeneration steelDege;
//	private PrescribedDegeneration concreteDege;
//	private EmbeddedReinforcement problemDrive;
//	private LinearElasticConstModel concreteConstModel;
//	private LinearElasticConstModel steelConstModel;
//	private LinearElasticConstModel bondConstModel;
//	private ReinforcedLayer layer;
//
//	/**
//	 * fadfa.
//	 * 
//	 */
//	protected void setUp()  {
//
//		problemDrive = new EmbeddedReinforcement();
//		element = new ReinforcedPlaneElement();
//		layer = new ReinforcedLayer();
//		
//		bondConstModel = new LinearElasticConstModel();
//		bondAnalModel = new EmbeddedBond();
//		bondMaterial = new LinearElasticIsotropic();
//		bondMaterial.setMaterialValues("ELASTICITY", 200);
//		bondDege = new PrescribedDegeneration();
//		bondDege.setMaterial(bondMaterial);
//		bondDege.setArea(6);
//		steelConstModel = new LinearElasticConstModel();
//		stellShape = new L3();
//		stellAnalModel = new Line_2D();
//		steelMaterial = new LinearElasticIsotropic();
//		steelMaterial.setMaterialValues("ELASTICITY", 20000);
//		steelDege = new PrescribedDegeneration();
//		steelDege.setMaterial(steelMaterial);
//		steelDege.setArea(3);
//		concreteConstModel = new LinearElasticConstModel();
//		element.setConstitutiveModel(concreteConstModel);
//		concreteShape = new Q8();
//		element.setShape(concreteShape);
//		globalAnalysisModel = new CompositeQuadrilateral();
//		concreteAnalModel = new PlaneStress();
//		globalAnalysisModel.setParentAnalysisModel(concreteAnalModel);
//		element.setAnalysisModel(globalAnalysisModel);
//		element.setParentAnalysisModel(concreteAnalModel);
//		concreteMaterial = new LinearElasticIsotropic();
//		concreteMaterial.setMaterialValues("ELASTICITY", 2000);
//		concreteDege = new PrescribedDegeneration();
//		concreteDege.setThickness(5);
//		concreteDege.setMaterial(concreteMaterial);
//		element.addDegeneration(concreteDege);
//		
//		n1 = new Node();
//		n1.setPoint(new IPoint3d());
//		n1.setX(2.0);
//		n1.setY(3.0);
//
//		n2 = new Node();
//		n2.setPoint(new IPoint3d());
//		n2.setX(3.0);
//		n2.setY(3.0);
//
//		n3 = new Node();
//		n3.setPoint(new IPoint3d());
//		n3.setX(4.0);
//		n3.setY(3.0);
//
//		n4 = new Node();
//		n4.setPoint(new IPoint3d());
//		n4.setX(4.0);
//		n4.setY(4.0);
//
//		n5 = new Node();
//		n5.setPoint(new IPoint3d());
//		n5.setX(4.0);
//		n5.setY(5.0);
//
//		n6 = new Node();
//		n6.setPoint(new IPoint3d());
//		n6.setX(3.0);
//		n6.setY(5.0);
//
//		n7 = new Node();
//		n7.setPoint(new IPoint3d());
//		n7.setX(2.0);
//		n7.setY(5.0);
//
//		n8 = new Node();
//		n8.setPoint(new IPoint3d());
//		n8.setX(2.0);
//		n8.setY(4.0);
//
//		n9 = new Node();
//		n9.setPoint(new IPoint3d());
//		n9.setX(2.0);
//		n9.setY(3.1);
//
//		n10 = new Node();
//		n10.setPoint(new IPoint3d());
//		n10.setX(3.0);
//		n10.setY(4.0);
//
//		n11 = new Node();
//		n11.setPoint(new IPoint3d());
//		n11.setX(4.0);
//		n11.setY(4.9);
//		
//		layer.setAnalysisModel(stellAnalModel);
//		layer.setConstitutiveModel(steelConstModel);
//		layer.setShape(stellShape);
//		layer.addDegeneration(steelDege);
//		layer.setBondAnalysisModel(bondAnalModel);
//		layer.setBondConstitutiveModel(bondConstModel);
//		layer.addBondDegeneration(bondDege);
//		layer.addNode(n9);
//		layer.addNode(n10);
//		layer.addNode(n11);
//		element.addLayer(layer);
//		element.addNode(n1);
//		element.addNode(n2);
//		element.addNode(n3);
//		element.addNode(n4);
//		element.addNode(n5);
//		element.addNode(n6);
//		element.addNode(n7);
//		element.addNode(n8);
//		element.setGlobalAnalysisModel(globalAnalysisModel);
//		element.setProblemDriver(problemDrive);
//		element.init();
//	}
//
//	/**
//	 * Class under test method responsible for mounting the sub matrix kbb.
//	 * @throws Exception 
//	 * 
//	 */
//	public void testgetIncrementalKbb() throws Exception {
//
//		IMatrix kbb = problemDrive.getIncrementalKbb(element, 0);
//
//		IMatrix exp = new IMatrix(3, 3);
//		exp.setElement(0, 0, 52461.1062068079188594);
//		exp.setElement(0, 1, -59248.27371502000866322);
//		exp.setElement(0, 2, 7325.312470095037154463);
//		exp.setElement(1, 0, -59248.27371502000866322);
//		exp.setElement(1, 1, 120649.127277571809872);
//		exp.setElement(1, 2, -59248.27371502000866322);
//		exp.setElement(2, 0, 7325.312470095037154463);
//		exp.setElement(2, 1, -59248.27371502000866322);
//		exp.setElement(2, 2, 52461.1062068079188594);
//
//		for (int i = 0; i < kbb.getNumRow(); i++) {
//			for (int j = 0; j < kbb.getNumCol(); j++) {
//				assertEquals(kbb.getElement(i, j), exp.getElement(i, j), 0.00000001);
//			}
//		}
//	}
//
//	/**
//	 * Class under test method responsible for mounting the sub matrix kbb.
//	 * @throws Exception 
//	 * 
//	 */
//	public void testgetIncrementalKbs() throws Exception  {
//
//		IMatrix ks = problemDrive.getIncrementalKbs(element, 0);
//		IMatrix exp = new IMatrix(3, 16);
//
//		exp.setElement(0, 0, 44116.02209944745);
//		exp.setElement(0, 1, -22099.44752187232265797);
//		exp.setElement(0, 2, 10801.10498368292995164);
//		exp.setElement(0, 3, -21049.72374814157234812);
//		exp.setElement(0, 4, 15773.48066455234433557);
//		exp.setElement(0, 5, -22099.44754903328011623);
//		exp.setElement(0, 6, 9309.392239342802438025);
//		exp.setElement(0, 7, -14751.3811052285399725);
//		exp.setElement(0, 8, 39704.4198330278745321);
//		exp.setElement(0, 9, -19889.50276968509039179);
//		exp.setElement(0, 10, 9720.994485314636956417);
//		exp.setElement(0, 11, -18944.75137332741511309);
//		exp.setElement(0, 12, 14196.13259809710990254);
//		exp.setElement(0, 13, -19889.50279412995210479);
//		exp.setElement(0, 14, 8378.453015408522193967);
//		exp.setElement(0, 15, -13276.24299470568597537);
//
//		exp.setElement(1, 0, -59889.5027012499827031);
//		exp.setElement(1, 1, 44198.8950709056027742);
//		exp.setElement(1, 2, -20110.4972230257323897);
//		exp.setElement(1, 3, 35801.1048533701123206);
//		exp.setElement(1, 4, -59889.5027012499827031);
//		exp.setElement(1, 5, 44198.8950709056027742);
//		exp.setElement(1, 6, -20110.4972230257323897);
//		exp.setElement(1, 7, 35801.1048533701123206);
//		exp.setElement(1, 8, -53900.5524311249844347);
//		exp.setElement(1, 9, 39779.0055638150424965);
//		exp.setElement(1, 10, -18099.4475007231591504);
//		exp.setElement(1, 11, 32220.9943680331010885);
//		exp.setElement(1, 12, -53900.5524311249844347);
//		exp.setElement(1, 13, 39779.0055638150424965);
//		exp.setElement(1, 14, -18099.4475007231591504);
//		exp.setElement(1, 15, 32220.9943680331010885);
//
//		exp.setElement(2, 0, 15773.48066455234433557);
//		exp.setElement(2, 1, -22099.44754903328011623);
//		exp.setElement(2, 2, 9309.392239342802438025);
//		exp.setElement(2, 3, -14751.3811052285399725);
//		exp.setElement(2, 4, 44116.02203669763836753);
//		exp.setElement(2, 5, -22099.44752187232265797);
//		exp.setElement(2, 6, 10801.10498368292995164);
//		exp.setElement(2, 7, -21049.72374814157234812);
//		exp.setElement(2, 8, 14196.13259809710990254);
//		exp.setElement(2, 9, -19889.50279412995210479);
//		exp.setElement(2, 10, 8378.453015408522193967);
//		exp.setElement(2, 11, -13276.24299470568597537);
//		exp.setElement(2, 12, 39704.419889045657167722);
//		exp.setElement(2, 13, -19889.50276968509039179);
//		exp.setElement(2, 14, 9720.994485314636956417);
//		exp.setElement(2, 15, -18944.75137332741511309);
//
//		for (int i = 0; i < ks.getNumRow(); i++) {
//			for (int j = 0; j < ks.getNumCol(); j++) {
//				assertEquals(ks.getElement(i, j), exp.getElement(i, j), 0.001);
//			}
//		}
//	}
//
//	/**
//	 * Class under test method responsible for mounting the sub matrix kss.
//	 * @throws Exception 
//	 * 
//	 */
//	public void testgetIncrementalKss() throws Exception {
//
//		
//		IMatrix kss = problemDrive.getIncrementalKss(element, 0);
//
//		IMatrix exp = new IMatrix(16, 16);
//
//		exp.setElement(0, 0, 46370.19998266420174051);
//		exp.setElement(0, 1, -29841.822661894988708041);
//		exp.setElement(0, 2, 10980.487305628024992189);
//		exp.setElement(0, 3, -13204.47677720382739651);
//		exp.setElement(0, 4, 13948.32531411797731911);
//		exp.setElement(0, 5, -14673.694162313345837444);
//		exp.setElement(0, 6, 9274.0728493810202976955);
//		exp.setElement(0, 7, -22853.09185037906240602);
//		exp.setElement(0, 8, 41733.179984397781566488);
//		exp.setElement(0, 9, -26857.64039570548983658);
//		exp.setElement(0, 10, 9882.43857506522249298091);
//	    exp.setElement(0, 11, -11884.029099483444656971);
//		exp.setElement(0, 12, 12553.492782706179587203);
//		exp.setElement(0, 13, -13206.32474608201125358);
//		exp.setElement(0, 14, 8346.66556444291826791753);
//		exp.setElement(0, 15, -20567.782665341156166269);
//
//		exp.setElement(1, 0, -29841.822661894988708041);
//		exp.setElement(1, 1, 24409.615498307303573356);
//		exp.setElement(1, 2, -7873.1687135817909737096);
//		exp.setElement(1, 3, 6120.4729036661517038317);
//		exp.setElement(1, 4, -14673.694162313345837444);
//		exp.setElement(1, 5, 8443.1644457688432975308);
//		exp.setElement(1, 6, -7074.8461609686145770373);
//		exp.setElement(1, 7, 20490.2788510164415204);
//		exp.setElement(1, 8, -26857.640395705489837243);
//		exp.setElement(1, 9, 21968.653948476573215659);
//		exp.setElement(1, 10, -7085.85184222361187634417);
//		exp.setElement(1, 11, 5508.4256132995365336247);
//		exp.setElement(1, 12, -13206.324746082011253702);
//		exp.setElement(1, 13, 7598.8480011919589675637);
//		exp.setElement(1, 14, -6367.36154487175311933004);
//		exp.setElement(1, 15, 18441.25096591479736889);
//
//		exp.setElement(2, 0, 10980.487305628024992189);
//		exp.setElement(2, 1, -7873.1687135817909737096);
//		exp.setElement(2, 2, 3445.5790275449032783918);
//		exp.setElement(2, 3, -5800.0351012091264167881);
//		exp.setElement(2, 4, 9274.0728493810202976955);
//		exp.setElement(2, 5, -7074.8461609686145770373);
//		exp.setElement(2, 6, 3355.7677403736014668424);
//		exp.setElement(2, 7, -6307.8569471680180670771);
//		exp.setElement(2, 8, 9882.4385750652224929719);
//		exp.setElement(2, 9, -7085.8518422236118761934);
//		exp.setElement(2, 10, 3101.02112479041295055355);
//		exp.setElement(2, 11, -5220.0315910882137752505);
//		exp.setElement(2, 12, 8346.6655644429182679275);
//		exp.setElement(2, 13, -6367.3615448717531192169);
//		exp.setElement(2, 14, 3020.19096633624132015816);
//		exp.setElement(2, 15, -5677.0712524512162605495);
//
//		exp.setElement(3, 0, -13204.47677720382739651);
//		exp.setElement(3, 1, 6120.4729036661517038317);
//		exp.setElement(3, 2, -5800.0351012091264167881);
//		exp.setElement(3, 3, 17688.51164547809396392);
//		exp.setElement(3, 4, -22853.09185037906240602);
//		exp.setElement(3, 5, 20490.2788510164415204);
//		exp.setElement(3, 6, -6307.8569471680180670771);
//		exp.setElement(3, 7, 3866.1972757993470973);
//		exp.setElement(3, 8, -11884.029099483444656868);
//		exp.setElement(3, 9, 5508.425613299536533222);
//		exp.setElement(3, 10, -5220.03159108821377510721);
//		exp.setElement(3, 11, 15919.660480930284567947);
//		exp.setElement(3, 12, -20567.78266534115616542);
//		exp.setElement(3, 13, 18441.25096591479736812);
//		exp.setElement(3, 14, -5677.07125245121626037311);
//		exp.setElement(3, 15, 3479.5775482194123877656);
//
//		exp.setElement(4, 0, 13948.32531411797731911);
//		exp.setElement(4, 1, -14673.694162313345837444);
//		exp.setElement(4, 2, 9274.0728493810202976955);
//		exp.setElement(4, 3, -22853.09185037906240602);
//		exp.setElement(4, 4, 46370.19998266420174051);
//		exp.setElement(4, 5, -29841.822661894988708041);
//		exp.setElement(4, 6, 10980.487305628024992189);
//		exp.setElement(4, 7, -13204.47677720382739651);
//		exp.setElement(4, 8, 12553.492782706179587203);
//		exp.setElement(4, 9, -13206.32474608201125358);
//		exp.setElement(4, 10, 8346.66556444291826791753);
//		exp.setElement(4, 11, -20567.782665341156166269);
//		exp.setElement(4, 12, 41733.179984397781566488);
//		exp.setElement(4, 13, -26857.64039570548983658);
//		exp.setElement(4, 14, 9882.43857506522249298091);
//		exp.setElement(4, 15, -11884.029099483444656971);
//
//		exp.setElement(5, 0, -14673.694162313345837444);
//		exp.setElement(5, 1, 8443.1644457688432975308);
//		exp.setElement(5, 2, -7074.8461609686145770373);
//		exp.setElement(5, 3, 20490.2788510164415204);
//		exp.setElement(5, 4, -29841.822661894988708041);
//		exp.setElement(5, 5, 24409.615498307303573356);
//		exp.setElement(5, 6, -7873.1687135817909737096);
//		exp.setElement(5, 7, 6120.4729036661517038317);
//		exp.setElement(5, 8, -13206.324746082011253702);
//		exp.setElement(5, 9, 7598.8480011919589675637);
//		exp.setElement(5, 10, -6367.36154487175311933004);
//		exp.setElement(5, 11, 18441.25096591479736889);
//		exp.setElement(5, 12, -26857.640395705489837243);
//		exp.setElement(5, 13, 21968.653948476573215659);
//		exp.setElement(5, 14, -7085.85184222361187634417);
//		exp.setElement(5, 15, 5508.4256132995365336247);
//
//		exp.setElement(6, 0, 9274.0728493810202976955);
//		exp.setElement(6, 1, -7074.8461609686145770373);
//		exp.setElement(6, 2, 3355.7677403736014668424);
//		exp.setElement(6, 3, -6307.8569471680180670771);
//		exp.setElement(6, 4, 10980.487305628024992189);
//		exp.setElement(6, 5, -7873.1687135817909737096);
//		exp.setElement(6, 6, 3445.5790275449032783918);
//		exp.setElement(6, 7, -5800.0351012091264167881);
//		exp.setElement(6, 8, 8346.6655644429182679275);
//		exp.setElement(6, 9, -6367.3615448717531192169);
//		exp.setElement(6, 10, 3020.19096633624132015816);
//		exp.setElement(6, 11, -5677.0712524512162605495);
//		exp.setElement(6, 12, 9882.4385750652224929719);
//		exp.setElement(6, 13, -7085.8518422236118761934);
//		exp.setElement(6, 14, 3101.02112479041295055355);
//		exp.setElement(6, 15, -5220.0315910882137752505);
//
//		exp.setElement(7, 0, -22853.09185037906240602);
//		exp.setElement(7, 1, 20490.2788510164415204);
//		exp.setElement(7, 2, -6307.8569471680180670771);
//		exp.setElement(7, 3, 3866.1972757993470973);
//		exp.setElement(7, 4, -13204.47677720382739651);
//		exp.setElement(7, 5, 6120.4729036661517038317);
//		exp.setElement(7, 6, -5800.0351012091264167881);
//		exp.setElement(7, 7, 17688.51164547809396392);
//		exp.setElement(7, 8, -20567.78266534115616542);
//		exp.setElement(7, 9, 18441.25096591479736812);
//		exp.setElement(7, 10, -5677.07125245121626037311);
//		exp.setElement(7, 11, 3479.5775482194123877656);
//		exp.setElement(7, 12, -11884.029099483444656868);
//		exp.setElement(7, 13, 5508.425613299536533222);
//		exp.setElement(7, 14, -5220.03159108821377510721);
//		exp.setElement(7, 15, 15919.660480930284567947);
//
//		exp.setElement(8, 0, 41733.179984397781566488);
//		exp.setElement(8, 1, -26857.640395705489837243);
//		exp.setElement(8, 2, 9882.4385750652224929719);
//		exp.setElement(8, 3, -11884.029099483444656868);
//		exp.setElement(8, 4, 12553.492782706179587203);
//		exp.setElement(8, 5, -13206.324746082011253702);
//		exp.setElement(8, 6, 8346.6655644429182679275);
//		exp.setElement(8, 7, -20567.78266534115616542);
//		exp.setElement(8, 8, 37559.861985958003409848);
//		exp.setElement(8, 9, -24171.876356134940852924);
//		exp.setElement(8, 10, 8894.19471755870024368461);
//		exp.setElement(8, 11, -10695.626189535100191276);
//		exp.setElement(8, 12, 11298.143504435561628484);
//		exp.setElement(8, 13, -11885.692271473810128224);
//		exp.setElement(8, 14, 7511.99900799862644112717);
//		exp.setElement(8, 15, -18511.004398807040549646);
//
//		exp.setElement(9, 0, -26857.64039570548983658);
//		exp.setElement(9, 1, 21968.653948476573215659);
//		exp.setElement(9, 2, -7085.8518422236118761934);
//		exp.setElement(9, 3, 5508.425613299536533222);
//		exp.setElement(9, 4, -13206.32474608201125358);
//		exp.setElement(9, 5, 7598.8480011919589675637);
//		exp.setElement(9, 6, -6367.3615448717531192169);
//		exp.setElement(9, 7, 18441.25096591479736812);
//		exp.setElement(9, 8, -24171.876356134940852924);
//		exp.setElement(9, 9, 19771.78855362891589373);
//		exp.setElement(9, 10, -6377.26665800125068857896);
//		exp.setElement(9, 11, 4957.583051969582880072);
//		exp.setElement(9, 12, -11885.692271473810128224);
//		exp.setElement(9, 13, 6838.963201072763070658);
//		exp.setElement(9, 14, -5730.62539038457780729194);
//		exp.setElement(9, 15, 16597.125869323317631772);
//
//		exp.setElement(10, 0, 9882.43857506522249298091);
//		exp.setElement(10, 1, -7085.85184222361187634417);
//		exp.setElement(10, 2, 3101.02112479041295055355);
//		exp.setElement(10, 3, -5220.03159108821377510721);
//		exp.setElement(10, 4, 8346.66556444291826791753);
//		exp.setElement(10, 5, -6367.36154487175311933004);
//		exp.setElement(10, 6, 3020.19096633624132015816);
//		exp.setElement(10, 7, -5677.07125245121626037311);
//		exp.setElement(10, 8, 8894.19471755870024368461);
//		exp.setElement(10, 9, -6377.26665800125068857896);
//		exp.setElement(10, 10, 2790.91901231137165549911);
//		exp.setElement(10, 11, -4698.02843197939239772348);
//		exp.setElement(10, 12, 7511.99900799862644112717);
//		exp.setElement(10, 13, -5730.62539038457780729194);
//		exp.setElement(10, 14, 2718.17186970261718814224);
//		exp.setElement(10, 15, -5109.3641272060946344979);
//
//		exp.setElement(11, 0, -11884.029099483444656971);
//		exp.setElement(11, 1, 5508.4256132995365336247);
//		exp.setElement(11, 2, -5220.0315910882137752505);
//		exp.setElement(11, 3, 15919.660480930284567947);
//		exp.setElement(11, 4, -20567.782665341156166269);
//		exp.setElement(11, 5, 18441.25096591479736889);
//		exp.setElement(11, 6, -5677.0712524512162605495);
//		exp.setElement(11, 7, 3479.5775482194123877656);
//		exp.setElement(11, 8, -10695.626189535100191276);
//		exp.setElement(11, 9, 4957.583051969582880072);
//		exp.setElement(11, 10, -4698.02843197939239772348);
//		exp.setElement(11, 11, 14327.694432837256111513);
//		exp.setElement(11, 12, -18511.004398807040549646);
//		exp.setElement(11, 13, 16597.125869323317631772);
//		exp.setElement(11, 14, -5109.3641272060946344979);
//		exp.setElement(11, 15, 3131.6197933974711491434);
//
//		exp.setElement(12, 0, 12553.492782706179587203);
//		exp.setElement(12, 1, -13206.324746082011253702);
//		exp.setElement(12, 2, 8346.6655644429182679275);
//		exp.setElement(12, 3, -20567.78266534115616542);
//		exp.setElement(12, 4, 41733.179984397781566488);
//		exp.setElement(12, 5, -26857.640395705489837243);
//		exp.setElement(12, 6, 9882.4385750652224929719);
//		exp.setElement(12, 7, -11884.029099483444656868);
//		exp.setElement(12, 8, 11298.143504435561628484);
//		exp.setElement(12, 9, -11885.692271473810128224);
//		exp.setElement(12, 10, 7511.99900799862644112717);
//		exp.setElement(12, 11, -18511.004398807040549646);
//		exp.setElement(12, 12, 37559.861985958003409848);
//		exp.setElement(12, 13, -24171.876356134940852924);
//		exp.setElement(12, 14, 8894.19471755870024368461);
//		exp.setElement(12, 15, -10695.626189535100191276);
//
//		exp.setElement(13, 0, -13206.32474608201125358);
//		exp.setElement(13, 1, 7598.8480011919589675637);
//		exp.setElement(13, 2, -6367.3615448717531192169);
//		exp.setElement(13, 3, 18441.25096591479736812);
//		exp.setElement(13, 4, -26857.64039570548983658);
//		exp.setElement(13, 5, 21968.653948476573215659);
//		exp.setElement(13, 6, -7085.8518422236118761934);
//		exp.setElement(13, 7, 5508.425613299536533222);
//		exp.setElement(13, 8, -11885.692271473810128224);
//		exp.setElement(13, 9, 6838.963201072763070658);
//		exp.setElement(13, 10, -5730.62539038457780729194);
//		exp.setElement(13, 11, 16597.125869323317631772);
//		exp.setElement(13, 12, -24171.876356134940852924);
//		exp.setElement(13, 13, 19771.78855362891589373);
//		exp.setElement(13, 14, -6377.26665800125068857896);
//		exp.setElement(13, 15, 4957.583051969582880072);
//
//		exp.setElement(14, 0, 8346.66556444291826791753);
//		exp.setElement(14, 1, -6367.36154487175311933004);
//		exp.setElement(14, 2, 3020.19096633624132015816);
//		exp.setElement(14, 3, -5677.07125245121626037311);
//		exp.setElement(14, 4, 9882.43857506522249298091);
//		exp.setElement(14, 5, -7085.85184222361187634417);
//		exp.setElement(14, 6, 3101.02112479041295055355);
//		exp.setElement(14, 7, -5220.03159108821377510721);
//		exp.setElement(14, 8, 7511.99900799862644112717);
//		exp.setElement(14, 9, -5730.62539038457780729194);
//		exp.setElement(14, 10, 2718.17186970261718814224);
//		exp.setElement(14, 11, -5109.3641272060946344979);
//		exp.setElement(14, 12, 8894.19471755870024368461);
//		exp.setElement(14, 13, -6377.26665800125068857896);
//		exp.setElement(14, 14, 2790.91901231137165549911);
//		exp.setElement(14, 15, -4698.02843197939239772348);
//
//		exp.setElement(15, 0, -20567.782665341156166269);
//		exp.setElement(15, 1, 18441.25096591479736889);
//		exp.setElement(15, 2, -5677.0712524512162605495);
//		exp.setElement(15, 3, 3479.5775482194123877656);
//		exp.setElement(15, 4, -11884.029099483444656971);
//		exp.setElement(15, 5, 5508.4256132995365336247);
//		exp.setElement(15, 6, -5220.0315910882137752505);
//		exp.setElement(15, 7, 15919.660480930284567947);
//		exp.setElement(15, 8, -18511.004398807040549646);
//		exp.setElement(15, 9, 16597.125869323317631772);
//		exp.setElement(15, 10, -5109.3641272060946344979);
//		exp.setElement(15, 11, 3131.6197933974711491434);
//		exp.setElement(15, 12, -10695.626189535100191276);
//		exp.setElement(15, 13, 4957.583051969582880072);
//		exp.setElement(15, 14, -4698.02843197939239772348);
//		exp.setElement(15, 15, 14327.694432837256111513);
//		
//		for (int i = 0; i < kss.getNumRow(); i++) {
//			for (int j = 0; j < kss.getNumCol(); j++) {
//				assertEquals(kss.getElement(i, j), exp.getElement(i, j), 0.00001);
//			}
//		}
//		
//	}
//
//	/**
//	 * Class under test method responsible for mounting the sub matrix kss.
//	 * @throws Exception 
//	 * 
//	 */
//	public void testgetIncrementalC() throws Exception {
//		
//		
//		IMatrix kc  = problemDrive.getIncrementalC(element);
//		IMatrix j = kc;
//	}
	
	
}
    

