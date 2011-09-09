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

import java.util.ArrayList;
import java.util.ListIterator;

import junit.framework.TestCase;
import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.PlaneStressMfree;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.femModel.element.ParametricElement;
import br.ufmg.dees.insane.model.femModel.element.QuadrilateralCell;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.Q4;
import br.ufmg.dees.insane.model.mfreeModel.MfreeModel;
import br.ufmg.dees.insane.model.mfreeModel.influenceDomain.InfluenceDomain;
import br.ufmg.dees.insane.model.mfreeModel.influenceDomain.Rectangle;
import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreeModel.shape.MfreeShape;
import br.ufmg.dees.insane.model.mfreeModel.shape.MlsShape2D;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.weightFunction.CubicSpline;
import br.ufmg.dees.insane.util.weightFunction.WeightFunction;

/**
 * A test for class Mesh free parametric.
 * @author Ramon Silva
 * @since October 2009
 */
public class MfreeParametricTest extends TestCase {

	private MfreeParametric pd;
	private ParametricElement cell1;

	private LinearElasticIsotropic mat;
	private Degeneration dg;
	private AnalysisModel am;
	private ConstitutiveModel cm;
	private Q4 shp;

	private MfreeShape mls;
	private InfluenceDomain id;
	private WeightFunction wf;
	// private TreeSet<MfreeNode> mfnodes;
	private ArrayList<MfreeNode> mfNodes;
	private ArrayList<Node> nodes;
	private MfreeModel mfModel;

	/** {@inheritDoc} */
	@Override
	protected void setUp() throws Exception {
		pd = new MfreeParametric();
		// mat = new LinearElasticIsotropic(3.0e7, 11538462.0, 0.3);
		mat = new LinearElasticIsotropic();
		mat.setMaterialValues(Material.ELASTICITY, 3.0e7);
		mat.setMaterialValues(Material.SHEAR_MODULUS, 11538462.0);
		mat.setMaterialValues(Material.POISSON, 0.3);
		mat.setLabel("mat1");
		am = new PlaneStressMfree();

		dg = new PrescribedDegeneration();
		dg.setLabel("degeneration");
		dg.setOriginalLabel("my_degeneration");
		((PrescribedDegeneration) dg).setMaterial(mat);

		cm = new LinearElasticConstModel();

		mls = new MlsShape2D(1);
		wf = new CubicSpline();
		mfModel = new MfreeModel();
		mfModel.setGlobalAnalysisModel(am);
		mfModel.setProblemDriver(pd);
		mfModel.setMfreeShape(mls);
		mfModel.add(mat);
		// mfmodel.init();

		// nodes defining the integrations cell's
		nodes = new ArrayList<Node>();
		ArrayList<IPoint3d> cellPoints = new ArrayList<IPoint3d>();
		cellPoints.add(new IPoint3d(0, 0));
		cellPoints.add(new IPoint3d(2, 0));
		cellPoints.add(new IPoint3d(4, 0));
		cellPoints.add(new IPoint3d(0, 2));
		cellPoints.add(new IPoint3d(2, 2));
		cellPoints.add(new IPoint3d(4, 2));
		cellPoints.add(new IPoint3d(0, 4));
		cellPoints.add(new IPoint3d(2, 4));
		cellPoints.add(new IPoint3d(4, 4));

		Integer i = 0;
		ListIterator<IPoint3d> cellNode = cellPoints.listIterator();
		while (cellNode.hasNext()) {
			IPoint3d coord = cellNode.next();
			Node node = new Node();
			node.setPoint(coord);
			i++;
			node.setLabel(i.toString());
			node.init(am.getDOFLabels());
			BooleanPointValues bpv = new BooleanPointValues();
			bpv.addPointValue(false);
			bpv.addPointValue(false);
			node.setNodeValues(MfreeNode.RESTRAINTS, bpv);
			nodes.add(node);
			mfModel.add(node);
		}

		shp = new Q4();
		mfModel.add(shp);
		id = new Rectangle(3., 3.);
		id.setWeightFunction(wf);

		// the field nodes
		// mfnodes = new TreeSet<MfreeNode>();
		mfNodes = new ArrayList<MfreeNode>();
		ArrayList<IPoint3d> fiedlPoints = new ArrayList<IPoint3d>();
		fiedlPoints.add(new IPoint3d(0, 0));
		fiedlPoints.add(new IPoint3d(2, 0));
		fiedlPoints.add(new IPoint3d(4, 0));
		fiedlPoints.add(new IPoint3d(0, 2));
		fiedlPoints.add(new IPoint3d(2, 2));
		fiedlPoints.add(new IPoint3d(4, 2));
		fiedlPoints.add(new IPoint3d(0, 4));
		fiedlPoints.add(new IPoint3d(2, 4));
		fiedlPoints.add(new IPoint3d(4, 4));

		i = 0;
		ListIterator<IPoint3d> pointNode = fiedlPoints.listIterator();
		while (pointNode.hasNext()) {
			IPoint3d coord = pointNode.next();
			MfreeNode node = new MfreeNode();
			node.setPoint(coord);
			i++;
			node.setLabel(i.toString());
			node.setInfluenceDomain(id);
			node.setWeightFunction(wf);
			node.init(am.getDOFLabels());
			BooleanPointValues bpv = new BooleanPointValues();
			bpv.addPointValue(false);
			bpv.addPointValue(false);
			node.setNodeValues(MfreeNode.RESTRAINTS, bpv);
			mfNodes.add(node);
		}

		mfModel.setMfreeNodesList(mfNodes);

		cell1 = new QuadrilateralCell();
		ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
		inc1.add(new ElementNode(mfModel.getNode("4")));
		inc1.add(new ElementNode(mfModel.getNode("5")));
		inc1.add(new ElementNode(mfModel.getNode("8")));
		inc1.add(new ElementNode(mfModel.getNode("7")));
		cell1.setIncidence(inc1);
		cell1.setAnalysisModel(am);
		cell1.setShape(shp);
		cell1.setIntegrationOrder(new int[] { 4, 4, 0 });
		cell1.addDegeneration(dg);
		cell1.setProblemDriver(pd);
		cell1.setConstitutiveModel(cm);
		// cell1.setDOFLabels();
		cell1.setGlobalAnalysisModel(am);
		cell1.setLabel("c1");
		cell1.setMyProblemDriver(pd);
		cell1.setMfreeShape(mls);
		cell1.setSupportDomain(cell1.findCellSupportDomain(mfNodes));
		cell1.init();
		mfModel.add(cell1);
		mfModel.init();
	}

	/** {@inheritDoc} */
	public void testGetC() {
		int cellNumberOfDegreesOfFreedom = cell1.getNumberOfDegreesOfFreedom();
		IMatrix c = new IMatrix(cellNumberOfDegreesOfFreedom, cellNumberOfDegreesOfFreedom);
		c.setZero();

		try {
			IMatrix ke = pd.getC(cell1);
			System.out.println();
			System.out.println("Cell # " + cell1.getLabel() + " stiffness matrix (from problem driver)");
			for (int i = 0; i < cellNumberOfDegreesOfFreedom; i++) {
				System.out.format("%2d:", (i + 1));
				for (int j = 0; j < cellNumberOfDegreesOfFreedom; j++) {
					System.out.format("%10.0f  ", ke.getElement(i, j));
				}
				System.out.println();
			}

			// MfreeNode n1 = mfnodes.get(3);
			// System.out.println("mfnode # " + n1.getLabel() + " equation[0] = " +
			// n1.getNodeValues(MfreeNode.EQUATIONS).getIntPointValue(0));
			// System.out.println("mfnode # " + n1.getLabel() + " equation[1] = " +
			// n1.getNodeValues(MfreeNode.EQUATIONS).getIntPointValue(1));
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

}
