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

package br.ufmg.dees.insane.model.bemModel.integration;

import java.util.HashMap;

import junit.framework.TestCase;
import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.BemPlateReissnerMindlin;
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.fundamentalSolution.ReissnerMindlinPlate;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.shape.BL2;
import br.ufmg.dees.insane.model.femModel.shape.BL3;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** A test of the integrations for ReissnerMindlin solutions.
 * @author Adimar Fernandes Maia.
 * @since September 2012. */
public class BemReissnerMindlinTest extends TestCase {

	private BemModel model = new BemModel();

	private FundamentalSolution fs = new ReissnerMindlinPlate();

	/**  */
	public void setUp() {

		BemNode n1 = new BemNode(new IPoint3d(5.8, 6.4));   n1.setLabel("N1"); model.add(n1);
		BemNode n2 = new BemNode(new IPoint3d(11.6, 6.4));  n2.setLabel("N2"); model.add(n2);
		BemNode n3 = new BemNode(new IPoint3d(17.4, 6.4));  n3.setLabel("N3"); model.add(n3);
		BemNode n4 = new BemNode(new IPoint3d(13.3, 15.0)); n4.setLabel("N4"); model.add(n4);
		BemNode n5 = new BemNode(new IPoint3d(13.3, 8.2));  n5.setLabel("N5"); model.add(n5);
		BemNode n6 = new BemNode(new IPoint3d(13.3, 1.4));  n6.setLabel("N6"); model.add(n6);
		BemNode n7 = new BemNode(new IPoint3d(1.2, 3.1));   n7.setLabel("N4"); model.add(n7);
		BemNode n8 = new BemNode(new IPoint3d(6.2, 10.1));  n8.setLabel("N5"); model.add(n8);
		BemNode n9 = new BemNode(new IPoint3d(11.2, 17.1)); n9.setLabel("N6"); model.add(n9);

		BemNode cp1 = new BemNode(new IPoint3d(6.35, 2.13)); cp1.setLabel("CP1"); cp1.setInternal(true); model.add(cp1);
		BemNode cp2 = new BemNode(new IPoint3d(13.1, 10.9)); cp2.setLabel("CP2"); cp2.setInternal(true); model.add(cp2);
		BemNode cp3 = new BemNode(new IPoint3d(1.1, 4.7));   cp3.setLabel("CP3"); cp3.setInternal(true); model.add(cp3);
		BemNode cp4 = new BemNode(new IPoint3d(21.5, 9.9));  cp4.setLabel("CP4"); cp4.setInternal(true); model.add(cp4);
		BemNode cp5 = new BemNode(new IPoint3d(11.2, 3.1));  cp5.setLabel("CP5"); cp5.setInternal(true); model.add(cp5);

		AnalysisModel am = new BemPlateReissnerMindlin();

		ConstitutiveModel cm = new LinearElasticConstModel();

		Material m = new LinearElasticIsotropic();

		m.setMaterialValues(Material.ELASTICITY, 25000.0);
		m.setMaterialValues(Material.POISSON, 0.25);
		m.setMaterialValues("THICKNESS", 0.10);

		BemElement el1 = new BemElement(); el1.setLabel("E1"); el1.addNode(n1); el1.addNode(n3); model.add(el1);
		BemElement el2 = new BemElement(); el2.setLabel("E2"); el2.addNode(n1); el2.addNode(n3); el2.addNode(n2); model.add(el2);		
		BemElement el3 = new BemElement(); el3.setLabel("E3"); el3.addNode(n4); el3.addNode(n6); el3.addNode(n5); model.add(el3);
		BemElement el4 = new BemElement(); el4.setLabel("E4"); el4.addNode(n7); el4.addNode(n9); el4.addNode(n8); model.add(el4);

		el1.setShape(new BL2());
		el2.setShape(new BL3());
		el3.setShape(new BL3());
		el4.setShape(new BL3());

		BemProblemDriver problemDriver = new BemProblemDriver();
		problemDriver.setFundamentalSolution(fs);
		problemDriver.setSecondBIE(BemProblemDriver.NONE);

		for (int i = 0; i < model.getElementsList().size(); i++) {
			BemElement e =  ((BemElement) model.getElementsList().get(i));
			e.setAnalysisModel(am);
			e.setProblemDriver(problemDriver);
			if (!e.isInternal()) { e.setActive(true); }
		}

		model.setProblemDriver(problemDriver);
		model.setGlobalAnalysisModel(am);
		model.add(cm);
		model.add(m);
		model.init();

	}

	/** Linear Element(n1,n3) Regular Integral (cp1).
	 * @throws Exception   */
	public void testGetCLinearElement1() throws Exception {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();		
		IMatrix m;
		BemNode cp;
		BemElement e;

		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put("T", new int[] {FundamentalSolution.T, BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put("U", new int[] {FundamentalSolution.U, BemRegularIntegrator.SHAPE_KERNEL});

		// --------------------------------------------------------

		e = (BemElement) model.getElement("E2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP1");

		coefficients.clear();		
		BemRegularIntegrator.integrate(coefficients, integrations, e, cp, 10, fs);

		m = coefficients.get("T");

		assertEquals("error", 1.0, +0.00242357575227190132 / m.getElement(0, 0), 1e-4);
		assertEquals("error", 1.0, +0.02519405613095714383 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -0.00582373516715519249 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.05049496485551478731 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.00518154651892406212 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -0.01574121576592794891 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.98679309451834129607 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, +0.01766480228697002094 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, +0.07568902098647192767 / m.getElement(2, 2), 1e-5);

		assertEquals("error", 1.0, -0.01598430463228256437 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.00676170797301002980 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.00081649613112955491 / m.getElement(0, 5), 1e-4);
		assertEquals("error", 1.0, -0.00942389518378249601 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, +0.00906672466414729268 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, +0.00422416413429341827 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, -1.09169198645437925954 / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, +0.04430709850842515229 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, +0.00266218721077246621 / m.getElement(2, 5), 1e-5);		

		assertEquals("error", 1.0, -0.03618579741818454126 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, +0.00919045242644198762 / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, -0.02518166925010010063 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, -0.12415780743335455560 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, +0.00558812742549775077 / m.getElement(1, 7), 1e-4);
		assertEquals("error", 1.0, -0.00573739228565133073 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, -4.10779303117569316584 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, +0.19597807105072079237 / m.getElement(2, 7), 1e-5);
		assertEquals("error", 1.0, +0.13334825985979653629 / m.getElement(2, 8), 1e-5);	

		m = coefficients.get("U");

		assertEquals("error", 1.0, +0.01059189288998142915 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.29430116219813456935 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -0.26103957753945394860 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, +0.37046743488953037815 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.01059189288998142742 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, +1.27146975029551057013 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, +1.27146975029551057013 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, +0.26103957753945394860 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, +0.17495017009235996897 / m.getElement(2, 2), 1e-5);

		assertEquals("error", 1.0, +0.02658327930969773059 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.44429765071062055082 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, +4.07552248013941476046 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, +0.38019078297453628990 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, -0.02658327930969774100 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, +1.61247159229191283636 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, +1.61247159229191283636 / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, -4.07552248013941476046 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, 21.23991262231834653562 / m.getElement(2, 5), 1e-5);	

		assertEquals("error", 1.0, +0.11755662462733235119 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, -1.49537311115019599939 / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, +7.26392702468836404250 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, +1.47465842258845558632 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, -0.11755662462733235119 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, +5.74977248879229208001 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, +5.74977248879229208001 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, -7.26392702468836404250 / m.getElement(2, 7), 1e-5);
		assertEquals("error", 1.0, 32.74280385891064071302 / m.getElement(2, 8), 1e-5);	

		// --------------------------------------------------------

		e = (BemElement) model.getElement("E2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP2");

		coefficients.clear();
		BemRegularIntegrator.integrate(coefficients, integrations, e, cp, 10, fs);

		m = coefficients.get("T");

		assertEquals("error", 1.0, +0.01293381922830486898 / m.getElement(0, 0), 1e-4);
		assertEquals("error", 1.0, +0.00554103371985643564 / m.getElement(0, 1), 1e-4);
		assertEquals("error", 1.0, -0.00888103622051453559 / m.getElement(0, 2), 1e-4);
		assertEquals("error", 1.0, +0.02608340830031722832 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.00176720782472425636 / m.getElement(1, 1), 1e-3);
		assertEquals("error", 1.0, +0.00328639708393792859 / m.getElement(1, 2), 1e-4);
		assertEquals("error", 1.0, -1.03772627575876619233 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, +0.07537462058458284375 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, -0.02054237458046078921 / m.getElement(2, 2), 1e-5);

		assertEquals("error", 1.0, -0.00548175661578196617 / m.getElement(0, 3), 1e-4);
		assertEquals("error", 1.0, -0.01244214019301973645 / m.getElement(0, 4), 1e-4);
		assertEquals("error", 1.0, +0.01176578623731706040 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, +0.04183629367353987327 / m.getElement(1, 3), 1e-4);
		assertEquals("error", 1.0, -0.00464922196351674841 / m.getElement(1, 4), 1e-4);
		assertEquals("error", 1.0, -0.00737465954237310779 / m.getElement(1, 5), 1e-4);
		assertEquals("error", 1.0, -1.00971632654545406815 / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, -0.06838409961327389375 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, -0.05427843386655960278 / m.getElement(2, 5), 1e-5);	

		assertEquals("error", 1.0, +0.00966585664326147231 / m.getElement(0, 6), 1e-3);
		assertEquals("error", 1.0, -0.04955770285424242888 / m.getElement(0, 7), 1e-4);
		assertEquals("error", 1.0, -0.01163319063893458391 / m.getElement(0, 8), 1e-4);
		assertEquals("error", 1.0, +0.15908474769608876853 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, +0.00204994787837083775 / m.getElement(1, 7), 1e-3);
		assertEquals("error", 1.0, -0.02937596803868835690 / m.getElement(1, 8), 1e-4);
		assertEquals("error", 1.0, -4.05594134103869663477 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, +0.07908167381718096689 / m.getElement(2, 7), 1e-5);
		assertEquals("error", 1.0, -0.20864245055033123211 / m.getElement(2, 8), 1e-5);

		m = coefficients.get("U");

		assertEquals("error", 1.0, +0.04521411510728507582 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.39568479025210040456 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -2.49419690085389156309 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, +0.36805858428579518726 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.04521411510728507582 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -1.56264956402639176858 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -1.56264956402639176858 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, +2.49419690085389156309 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, +9.34653717482323287413 / m.getElement(2, 2), 1e-5);

		assertEquals("error", 1.0, -0.04101634082447955937 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.33096159039272221580 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, +1.40248035810211013619 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, +0.37162531215368560522 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, +0.04101634082447955937 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -1.42504751371021565198 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, -1.42504751371021565198 / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, -1.40248035810211013619 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, +3.55093102890179901365 / m.getElement(2, 5), 1e-5);	

		assertEquals("error", 1.0, +0.04743504446154186982 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, -1.34371706731562445825 / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, -1.99854110638067616890 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, +1.48921789826727235528 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, -0.04743504446154186982 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, -5.75101160017651480416 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, -5.75101160017651480416 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, +1.99854110638067616890 / m.getElement(2, 7), 1e-5);
		assertEquals("error", 1.0, 16.87013567945960446082 / m.getElement(2, 8), 1e-5);

		// --------------------------------------------------------

		e = (BemElement) model.getElement("E3");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP3");

		coefficients.clear();
		BemRegularIntegrator.integrate(coefficients, integrations, e, cp, 10, fs);

		m = coefficients.get("T");

		assertEquals("error", 1.0, -0.01702687328146856513 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, +0.00225171156095728279 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -0.00023601719579398184 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.00194051781709170690 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.00108004498628983285 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -0.00186679573990615358 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -1.41132503465988690117 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, -0.07671779761829655708 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, +0.01810691826775839147 / m.getElement(2, 2), 1e-5);

		assertEquals("error", 1.0, -0.01870517340496868214 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.00183286637654946440 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.00256475914686942787 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -0.00014503424934924104 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, -0.01173293062480409987 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, +0.00095410002422040220 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, -1.40997164931512397601 / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, +0.03088732792776410080 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, +0.03043810402977277854 / m.getElement(2, 5), 1e-5);		

		assertEquals("error", 1.0, -0.07344411289230327877 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, +0.00639687683934307087 / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, -0.00691771941793174402 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, -0.00039942436136106168 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, -0.03164690698658827184 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, -0.00362681934177175747 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, -5.63810650619925013416 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, -0.12437231197288567408 / m.getElement(2, 7), 1e-5);
		assertEquals("error", 1.0, +0.10509101987889153673 / m.getElement(2, 8), 1e-5);	

		m = coefficients.get("U");

		assertEquals("error", 1.0, +0.51172432177129645314 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, +0.04602843841609004921 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, +5.63665759503260233032 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, +0.04602843841609004921 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, +0.49348692564070556488 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, +4.72939831667930121739 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, +5.63665759503260233032 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, +4.72939831667930121739 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, 49.72582465239940319179 / m.getElement(2, 2), 1e-5);

		assertEquals("error", 1.0, +0.52477395052353226212 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.01853125183662939976 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, +5.38293807860794171205 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -0.01853125183662939976 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, +0.43884393354016493216 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -1.48545978891430574542 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, +5.38293807860794171205 / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, -1.48545978891430574542 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, 28.20467648414632577669 / m.getElement(2, 5), 1e-5);	

		assertEquals("error", 1.0, +2.08016476582094478331 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, +0.07461903500052129157 / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, 21.85871825370360710394 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, +0.07461903500052129157 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, +1.82790774408496492498 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, +6.32978208349666005006 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, 21.85871825370360710394 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, +6.32978208349666005006 / m.getElement(2, 7), 1e-5);
		assertEquals("error", 1.0, 139.0061671605501203430 / m.getElement(2, 8), 1e-5);

		// --------------------------------------------------------

		e = (BemElement) model.getElement("E3");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP4");

		coefficients.clear();
		BemRegularIntegrator.integrate(coefficients, integrations, e, cp, 10, fs);

		m = coefficients.get("T");

		assertEquals("error", 1.0, +0.02770083017568269329 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, +0.00481788303939421816 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -0.00380649456659595950 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.00055962805825113151 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, +0.01170371917453137331 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, +0.00419071235586534682 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -1.31898248799761952377 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, +0.06614338650103782080 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, -0.03940454935021405619 / m.getElement(2, 2), 1e-5);

		assertEquals("error", 1.0, +0.02367529047347493101 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.00273734755096712197 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.00008762196150424347 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, +0.00421748860761930397 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, +0.00027033168162043128 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -0.00428334837429960105 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, -1.32613794600424261816 / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, -0.08554448475061304791 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, -0.02394562215509535297 / m.getElement(2, 5), 1e-5);		

		assertEquals("error", 1.0, +0.10845392638230702542 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, -0.00432757886653671597 / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, -0.01450864385941713110 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, +0.00210673397484901440 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, +0.04460909512598724980 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, -0.00454674331735392158 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, -5.28122193334468548187 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, -0.07914204794904450280 / m.getElement(2, 7), 1e-5);
		assertEquals("error", 1.0, -0.15306302150829426134 / m.getElement(2, 8), 1e-5);	

		m = coefficients.get("U");

		assertEquals("error", 1.0, +0.48767588156249452869 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.03968100304579565141 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -3.40282825759960116940 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.03968100304579565141 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, +0.42345124876529727231 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, +2.14541800768257973075 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -3.40282825759960116940 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, +2.14541800768257973075 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, 13.97998172812570061296 / m.getElement(2, 2), 1e-5);

		assertEquals("error", 1.0, +0.47884762082200732491 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, +0.05132155083231866588 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -3.56427803535612364172 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, +0.05132155083231866588 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, +0.47165750408054607501 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -3.66565362820583873216 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, -3.56427803535612364172 / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, -3.66565362820583873216 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, 23.81171895284454365083 / m.getElement(2, 5), 1e-5);	

		assertEquals("error", 1.0, +1.94924778053007030643 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, +0.04747977267744586671 / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, -13.6682841130031693666 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, +0.04747977267744585977 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, +1.70915612678225858900 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, -2.89171830372972804568 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, -13.6682841130031693666 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, -2.89171830372972804568 / m.getElement(2, 7), 1e-5);
		assertEquals("error", 1.0, 59.89128164784617780469 / m.getElement(2, 8), 1e-5);

		// --------------------------------------------------------

		e = (BemElement) model.getElement("E4");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP5");

		coefficients.clear();
		BemRegularIntegrator.integrate(coefficients, integrations, e, cp, 10, fs);

		m = coefficients.get("T");

		assertEquals("error", 1.0, +0.03031109191131247868 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, +0.00456696229240701086 / m.getElement(0, 1), 1e-4);
		assertEquals("error", 1.0, +0.00693734916258342653 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.01910695899613504972 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, +0.01500037588956873794 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, +0.00133276009090976940 / m.getElement(1, 2), 1e-4);
		assertEquals("error", 1.0, -1.66469819417726583310 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, -0.08632687092411106544 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, +0.05063164522708355625 / m.getElement(2, 2), 1e-5);

		assertEquals("error", 1.0, +0.01444742741471780056 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.00254658729657033980 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.00365198815542642271 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -0.02164900130745616574 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, -0.00325940069408046235 / m.getElement(1, 4), 1e-4);
		assertEquals("error", 1.0, -0.00278206934524644631 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, -1.69464447064335166360 / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, +0.11035892256306056858 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, +0.02020712443469955752 / m.getElement(2, 5), 1e-5);		

		assertEquals("error", 1.0, +0.10453378238313788817 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, +0.03020069298497414165 / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, +0.00808284804483390927 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, -0.08322662057153579207 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, +0.03461858155658383007 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, -0.01446618428051673830 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, -6.68297773383741322561 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, +0.13937951886055266471 / m.getElement(2, 7), 1e-5);
		assertEquals("error", 1.0, +0.17916122298528808221 / m.getElement(2, 8), 1e-5);	

		m = coefficients.get("U");

		assertEquals("error", 1.0, -0.53122344546765631890 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.35201350344722143193 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -5.28049584832812168855 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, +0.31580042183327078353 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.40371604992503296039 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -0.06881938216033774147 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, +4.25691576297305562804 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, +3.12522650355505859920 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, 16.48534657480464105106 / m.getElement(2, 2), 1e-5);

		assertEquals("error", 1.0, -0.45328458914630137544 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.31405859801238511508 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.04915670154309848688 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, +0.40514052474639472567 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, -0.55359418271599047934 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, +7.87390047900592460195 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, +4.61661214532106978226 / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, -6.37868461630376426541 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, 42.73555034528441609609 / m.getElement(2, 5), 1e-5);	

		assertEquals("error", 1.0, -1.94904657194933861319 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, -1.21627900580667347441 / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, -10.5362367365236568872 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, +1.49493608785263321082 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, -1.84665455917369136785 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, 15.02600895977447592600 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, 17.30737879965358771983 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, -6.10310321988698856188 / m.getElement(2, 7), 1e-5);
		assertEquals("error", 1.0, 86.01466827870348197393 / m.getElement(2, 8), 1e-5);
	}

	/**  */
//	public void testWeaklySingularIntegrationIn1D() {
//
//		IMatrix m;
//		BemNode cp;
//		BemElement e;
//
//		// --------------------------------------------------------
//
//		e = (BemElement) model.getElement("E2");
//
//		// --------------------------------------------------------
//
//		cp = (BemNode) model.getNode("N1");
//
//		m = e.getIntWeaklySingular().integrate(FundamentalSolution.U, e, cp, fs);
//
//		assertEquals("error", 0.0, m.getElement(0, 0), 1e-15);
//		assertEquals("error", 1.0, -0.248837423856895668 / m.getElement(0, 1), 1e-5);
//		assertEquals("error", 1.0, -0.201023178379244938 / m.getElement(0, 2), 1e-5);
//		assertEquals("error", 1.0, +0.183832796928453196 / m.getElement(1, 0), 1e-5);
//		assertEquals("error", 0.0, m.getElement(1, 1), 1e-15);
//		assertEquals("error", 0.0, m.getElement(1, 2), 1e-15);
//		assertEquals("error", 0.0, m.getElement(2, 0), 1e-15);
//		assertEquals("error", 1.0, +0.201023178379244938 / m.getElement(2, 1), 1e-5);
//		assertEquals("error", 1.0, -2.386459601315624734 / m.getElement(2, 2), 1e-3);
//
//		assertEquals("error", 0.0, m.getElement(0, 3), 1e-15);
//		assertEquals("error", 1.0, -0.455041678805980121 / m.getElement(0, 4), 1e-5);
//		assertEquals("error", 1.0, +4.273709419841088319 / m.getElement(0, 5), 1e-5);
//		assertEquals("error", 1.0, +0.385697012929951955 / m.getElement(1, 3), 1e-5);
//		assertEquals("error", 0.0, m.getElement(1, 4), 1e-15);
//		assertEquals("error", 0.0, m.getElement(1, 5), 1e-15);
//		assertEquals("error", 0.0, m.getElement(2, 3), 1e-15);
//		assertEquals("error", 1.0, -4.273709419841088319 / m.getElement(2, 4), 1e-5);
//		assertEquals("error", 1.0, +20.07263094872370246 / m.getElement(2, 5), 1e-5);
//
//		assertEquals("error", 0.0, m.getElement(0, 6), 1e-15);
//		assertEquals("error", 1.0, -1.542552471965103145 / m.getElement(0, 7), 1e-5);
//		assertEquals("error", 1.0, +7.744350999368935007 / m.getElement(0, 8), 1e-5);
//		assertEquals("error", 1.0, +1.266203576185618296 / m.getElement(1, 6), 1e-5);
//		assertEquals("error", 0.0, m.getElement(1, 7), 1e-15);
//		assertEquals("error", 0.0, m.getElement(1, 8), 1e-15);
//		assertEquals("error", 0.0, m.getElement(2, 6), 1e-15);
//		assertEquals("error", 1.0, -7.744350999368935007 / m.getElement(2, 7), 1e-5);
//		assertEquals("error", 1.0, 24.898675778212595588 / m.getElement(2, 8), 1e-4);
//
//		// --------------------------------------------------------
//
//		cp = (BemNode) model.getNode("N2");
//
//		m = e.getIntWeaklySingular().integrate(FundamentalSolution.U, e, cp, fs);
//
//		assertEquals("error", 0.0, m.getElement(0, 0), 1e-15);
//		assertEquals("error", 1.0, -0.372079343398897089 / m.getElement(0, 1), 1e-5);
//		assertEquals("error", 1.0, -1.756703256224460441 / m.getElement(0, 2), 1e-5);
//		assertEquals("error", 1.0, +0.302912800371753776 / m.getElement(1, 0), 1e-5);
//		assertEquals("error", 0.0, m.getElement(1, 1), 1e-15);
//		assertEquals("error", 0.0, m.getElement(1, 2), 1e-15);
//		assertEquals("error", 0.0, m.getElement(2, 0), 1e-15);
//		assertEquals("error", 1.0, +1.756703256224460441 / m.getElement(2, 1), 1e-5);
//		assertEquals("error", 1.0, +2.802282939716439270 / m.getElement(2, 2), 1e-4);
//
//		assertEquals("error", 0.0, m.getElement(0, 3), 1e-15);
//		assertEquals("error", 1.0, -0.372079343398896034 / m.getElement(0, 4), 1e-5);
//		assertEquals("error", 1.0, +1.756703256224457110 / m.getElement(0, 5), 1e-5);
//		assertEquals("error", 1.0, +0.302912800371752833 / m.getElement(1, 3), 1e-5);
//		assertEquals("error", 0.0, m.getElement(1, 4), 1e-15);
//		assertEquals("error", 0.0, m.getElement(1, 5), 1e-15);
//		assertEquals("error", 0.0, m.getElement(2, 3), 1e-15);
//		assertEquals("error", 1.0, -1.756703256224457110 / m.getElement(2, 4), 1e-5);
//		assertEquals("error", 1.0, +2.802836798918388883 / m.getElement(2, 5), 1e-3);
//
//		assertEquals("error", 0.0, m.getElement(0, 6), 1e-15);
//		assertEquals("error", 1.0, -1.265612893199770550 / m.getElement(0, 7), 1e-5);
//		assertEquals("error", 0.0, m.getElement(0, 8), 1e-15);
//		assertEquals("error", 1.0, +0.990181503604784741 / m.getElement(1, 6), 1e-5);
//		assertEquals("error", 0.0, m.getElement(1, 7), 1e-15);
//		assertEquals("error", 0.0, m.getElement(1, 8), 1e-15);
//		assertEquals("error", 0.0, m.getElement(2, 6), 1e-15);
//		assertEquals("error", 0.0, m.getElement(2, 7), 1e-15);
//		assertEquals("error", 1.0, +3.415940656200901149 / m.getElement(2, 8), 1e-3);
//
//		// --------------------------------------------------------
//
//		cp = (BemNode) model.getNode("N3");
//
//		m = e.getIntWeaklySingular().integrate(FundamentalSolution.U, e, cp, fs);
//
//		assertEquals("error", 0.0, m.getElement(0, 0), 1e-15);
//		assertEquals("error", 1.0, -0.455041678805981287 / m.getElement(0, 1), 1e-5);
//		assertEquals("error", 1.0, -4.273709419841097201 / m.getElement(0, 2), 1e-5);
//		assertEquals("error", 1.0, +0.385697012929953009 / m.getElement(1, 0), 1e-5);
//		assertEquals("error", 0.0, m.getElement(1, 1), 1e-15);
//		assertEquals("error", 0.0, m.getElement(1, 2), 1e-15);
//		assertEquals("error", 0.0, m.getElement(2, 0), 1e-15);
//		assertEquals("error", 1.0, +4.273709419841097201 / m.getElement(2, 1), 1e-5);
//		assertEquals("error", 1.0, 20.072077089521794591 / m.getElement(2, 2), 1e-4);
//
//		assertEquals("error", 0.0, m.getElement(0, 3), 1e-15);
//		assertEquals("error", 1.0, -0.248837423856895057 / m.getElement(0, 4), 1e-5);
//		assertEquals("error", 1.0, +0.201023178379246464 / m.getElement(0, 5), 1e-5);
//		assertEquals("error", 1.0, +0.183832796928452669 / m.getElement(1, 3), 1e-5);
//		assertEquals("error", 0.0, m.getElement(1, 4), 1e-15);
//		assertEquals("error", 0.0, m.getElement(1, 5), 1e-15);
//		assertEquals("error", 0.0, m.getElement(2, 3), 1e-15);
//		assertEquals("error", 1.0, -0.201023178379246464 / m.getElement(2, 4), 1e-5);
//		assertEquals("error", 1.0, -2.385905742113668460 / m.getElement(2, 5), 1e-3);
//
//		assertEquals("error", 0.0, m.getElement(0, 6), 1e-15);
//		assertEquals("error", 1.0, -1.542552471965103367 / m.getElement(0, 7), 1e-5);
//		assertEquals("error", 1.0, -7.744350999368937671 / m.getElement(0, 8), 1e-5);
//		assertEquals("error", 1.0, +1.266203576185618296 / m.getElement(1, 6), 1e-5);
//		assertEquals("error", 0.0, m.getElement(1, 7), 1e-15);
//		assertEquals("error", 0.0, m.getElement(1, 8), 1e-15);
//		assertEquals("error", 0.0, m.getElement(2, 6), 1e-15);
//		assertEquals("error", 1.0, +7.744350999368937671 / m.getElement(2, 7), 1e-5);
//		assertEquals("error", 1.0, 24.898675778212609799 / m.getElement(2, 8), 1e-4);
//	}
}
