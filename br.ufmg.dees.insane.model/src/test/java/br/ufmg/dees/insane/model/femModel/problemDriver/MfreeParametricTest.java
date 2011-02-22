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
import br.ufmg.dees.insane.materialMedia.material.ConcreteCohesiveCrack;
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


/** A test for class Mesh free parametric.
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
//	private TreeSet<MfreeNode> mfnodes;
	private ArrayList<MfreeNode> mfnodes;
	private ArrayList<Node> nodes;
	private MfreeModel mfmodel;


	/** {@inheritDoc} */
	@Override
	protected void setUp() throws Exception {
		pd = new MfreeParametric();
//        mat = new LinearElasticIsotropic(3.0e7, 11538462.0, 0.3);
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
        mfmodel = new MfreeModel();
        mfmodel.setGlobalAnalysisModel(am);
        mfmodel.setProblemDriver(pd);
        mfmodel.setMfreeShape(mls);
        mfmodel.add(mat);
//        mfmodel.init();

        // nodes defining the integrations cell's
    	nodes = new ArrayList<Node>();
    	ArrayList<IPoint3d> cellPoints = new ArrayList<IPoint3d>();
    	cellPoints.add(new IPoint3d(0,0));
    	cellPoints.add(new IPoint3d(2,0));
    	cellPoints.add(new IPoint3d(4,0));
    	cellPoints.add(new IPoint3d(0,2));
    	cellPoints.add(new IPoint3d(2,2));
    	cellPoints.add(new IPoint3d(4,2));
    	cellPoints.add(new IPoint3d(0,4));
    	cellPoints.add(new IPoint3d(2,4));
    	cellPoints.add(new IPoint3d(4,4));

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
			bpv.addPointValue(false); bpv.addPointValue(false);
			node.setNodeValues(MfreeNode.RESTRAINTS, bpv);
			nodes.add(node);
			mfmodel.add(node);
		}

        shp = new Q4();
        mfmodel.add(shp);
        id = new Rectangle(3,3);
        id.setWeightFunction(wf);
        
        // the field nodes
//    	mfnodes = new TreeSet<MfreeNode>();
    	mfnodes = new ArrayList<MfreeNode>();
    	ArrayList<IPoint3d> fiedlPoints = new ArrayList<IPoint3d>();
    	fiedlPoints.add(new IPoint3d(0,0));
    	fiedlPoints.add(new IPoint3d(2,0));
    	fiedlPoints.add(new IPoint3d(4,0));
    	fiedlPoints.add(new IPoint3d(0,2));
    	fiedlPoints.add(new IPoint3d(2,2));
    	fiedlPoints.add(new IPoint3d(4,2));
    	fiedlPoints.add(new IPoint3d(0,4));
    	fiedlPoints.add(new IPoint3d(2,4));
    	fiedlPoints.add(new IPoint3d(4,4));
    	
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
			bpv.addPointValue(false); bpv.addPointValue(false);
			node.setNodeValues(MfreeNode.RESTRAINTS, bpv);
			mfnodes.add(node);
		}

    	mfmodel.setMfreeNodesList(mfnodes);
    	
    	cell1 = new QuadrilateralCell();
    	ArrayList<ElementNode> inc1 = new ArrayList<ElementNode>();
    	inc1.add(new ElementNode(mfmodel.getNode("4")));
    	inc1.add(new ElementNode(mfmodel.getNode("5")));
    	inc1.add(new ElementNode(mfmodel.getNode("8")));
    	inc1.add(new ElementNode(mfmodel.getNode("7")));
    	cell1.setIncidence(inc1);
        cell1.setAnalysisModel(am);
        cell1.setShape(shp);
        cell1.setIntegrationOrder(new int[]{4, 4, 0});
        cell1.addDegeneration(dg);
        cell1.setProblemDriver(pd);
        cell1.setConstitutiveModel(cm);
//		cell1.setDOFLabels();
		cell1.setGlobalAnalysisModel(am);
		cell1.setLabel("c1");
		cell1.setMyProblemDriver(pd);
		cell1.setMfreeShape(mls);
		cell1.setSupportDomain(cell1.findCellSupportDomain(mfnodes));
		cell1.init();
		mfmodel.add(cell1);
    	mfmodel.init();
}

	/** {@inheritDoc} */
	public void testGetC() {
		int cellNumberOfDegreesOfFreedom =cell1.getNumberOfDegreesOfFreedom(); 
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
			
			// Checking random values
			assertEquals("*** Error: getC at ke(1,1) ***", 545661., ke.getElement(1, 1), 0.001);
			
//			MfreeNode n1 = mfnodes.get(3);
//			System.out.println("mfnode # " + n1.getLabel() + " equation[0] = " + n1.getNodeValues(MfreeNode.EQUATIONS).getIntPointValue(0));
//			System.out.println("mfnode # " + n1.getLabel() + " equation[1] = " + n1.getNodeValues(MfreeNode.EQUATIONS).getIntPointValue(1));
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
				
/*
    	c.setElement(0,0,42.24);  c.setElement(0,1,48.8);   c.setElement(0,2,48.8);   c.setElement(0,3,-18.24);
    	c.setElement(0,4,42.8);   c.setElement(0,5,11.2);   c.setElement(0,6,-5.76);  c.setElement(0,7,17.2);
    	c.setElement(0,8,17.2);   c.setElement(0,9,-18.24); c.setElement(0,10,11.2);  c.setElement(0,11,42.8);

    	c.setElement(1,0,48.8);   c.setElement(1,1,152);    c.setElement(1,2,30);     c.setElement(1,3,-42.8);
    	c.setElement(1,4,62);     c.setElement(1,5,0);      c.setElement(1,6,-17.2);  c.setElement(1,7,38);
    	c.setElement(1,8,0);      c.setElement(1,9,11.2);   c.setElement(1,10,48);	  c.setElement(1,11,0);

    	c.setElement(2,0,48.8);   c.setElement(2,1,30);     c.setElement(2,2,152);    c.setElement(2,3,11.2);
    	c.setElement(2,4,0);      c.setElement(2,5,48);     c.setElement(2,6,-17.2);  c.setElement(2,7,0);
    	c.setElement(2,8,38);     c.setElement(2,9,-42.8);  c.setElement(2,10,0);	  c.setElement(2,11,62);

    	c.setElement(3,0,-18.24); c.setElement(3,1,-42.8);  c.setElement(3,2,11.2);   c.setElement(3,3,42.24);
    	c.setElement(3,4,-48.8);  c.setElement(3,5,48.8);   c.setElement(3,6,-18.24); c.setElement(3,7,-11.2);
    	c.setElement(3,8,42.8);   c.setElement(3,9,-5.76);  c.setElement(3,10,-17.2); c.setElement(3,11,17.2);

    	c.setElement(4,0,42.8);   c.setElement(4,1,62);     c.setElement(4,2,0);      c.setElement(4,3,-48.8);
    	c.setElement(4,4,152);    c.setElement(4,5,-30);    c.setElement(4,6,-11.2);  c.setElement(4,7,48);
    	c.setElement(4,8,0);      c.setElement(4,9,17.2);   c.setElement(4,10,38);	  c.setElement(4,11,0);

    	c.setElement(5,0,11.2);   c.setElement(5,1,0);      c.setElement(5,2,48);     c.setElement(5,3,48.8);
    	c.setElement(5,4,-30);    c.setElement(5,5,152);    c.setElement(5,6,-42.8);  c.setElement(5,7,0);
    	c.setElement(5,8,62);     c.setElement(5,9,-17.2);  c.setElement(5,10,0);	  c.setElement(5,11,38);

    	c.setElement(6,0,-5.76);  c.setElement(6,1,-17.2);  c.setElement(6,2,-17.2);  c.setElement(6,3,-18.24);
    	c.setElement(6,4,-11.2);  c.setElement(6,5,-42.8);  c.setElement(6,6,42.24);  c.setElement(6,7,-48.8);
    	c.setElement(6,8,-48.8);  c.setElement(6,9,-18.24); c.setElement(6,10,-42.8); c.setElement(6,11,-11.2);

    	c.setElement(7,0,17.2);   c.setElement(7,1,38);     c.setElement(7,2,0);      c.setElement(7,3,-11.2);
    	c.setElement(7,4,48);     c.setElement(7,5,0);      c.setElement(7,6,-48.8);  c.setElement(7,7,152);
    	c.setElement(7,8,30);     c.setElement(7,9,42.8);   c.setElement(7,10,62);	  c.setElement(7,11,0);

    	c.setElement(8,0,17.2);   c.setElement(8,1,0);      c.setElement(8,2,38);     c.setElement(8,3,42.8);
    	c.setElement(8,4,0);      c.setElement(8,5,62);     c.setElement(8,6,-48.8);  c.setElement(8,7,30);
    	c.setElement(8,8,152);    c.setElement(8,9,-11.2);  c.setElement(8,10,0);	  c.setElement(8,11,48);

    	c.setElement(9,0,-18.24); c.setElement(9,1,11.2);   c.setElement(9,2,-42.8);  c.setElement(9,3,-5.76);
    	c.setElement(9,4,17.2);   c.setElement(9,5,-17.2);  c.setElement(9,6,-18.24); c.setElement(9,7,42.8);
    	c.setElement(9,8,-11.2);  c.setElement(9,9,42.24);  c.setElement(9,10,48.8);  c.setElement(9,11,-48.8);

    	c.setElement(10,0,11.2);  c.setElement(10,1,48);    c.setElement(10,2,0);     c.setElement(10,3,-17.2);
    	c.setElement(10,4,38);    c.setElement(10,5,0);     c.setElement(10,6,-42.8); c.setElement(10,7,62);
    	c.setElement(10,8,0);     c.setElement(10,9,48.8);  c.setElement(10,10,152);  c.setElement(10,11,-30);

    	c.setElement(11,0,42.8);  c.setElement(11,1,0);     c.setElement(11,2,62);    c.setElement(11,3,17.2);
    	c.setElement(11,4,0);     c.setElement(11,5,38);    c.setElement(11,6,-11.2); c.setElement(11,7,0);
    	c.setElement(11,8,48);    c.setElement(11,9,-48.8); c.setElement(11,10,-30);  c.setElement(11,11,152);

    	for (int i = 0; i < 12; i++) {
			for (int j = 0; j < 12; j++) {
		        assertEquals("error",c.getElement(i,j),pd.getC(tpe).getElement(i,j),0.00000001);
			}
		}
    	IMatrix C = pd.getC(tpe);
    	assertEquals(c,C);
		 */
		//assertEquals(0,0);
	}

}
