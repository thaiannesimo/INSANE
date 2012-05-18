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

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.TreeSet;

import junit.framework.TestCase;
import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.analysisModel.PlaneStressMfree;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.ParametricElement;
import br.ufmg.dees.insane.model.femModel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femModel.element.QuadrilateralCell;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.Q4;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.model.mfreeModel.MfreeModel;
import br.ufmg.dees.insane.model.mfreeModel.basis.BasisFunction;
import br.ufmg.dees.insane.model.mfreeModel.basis.Poly2d;
import br.ufmg.dees.insane.model.mfreeModel.basis.Polynomial;
import br.ufmg.dees.insane.model.mfreeModel.influenceDomain.InfluenceDomain;
import br.ufmg.dees.insane.model.mfreeModel.influenceDomain.Rectangle;
import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreeModel.shape.MfreeShape;
import br.ufmg.dees.insane.model.mfreeModel.shape.MlsShape2DShifted;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.weightFunction.CubicSpline;
import br.ufmg.dees.insane.util.weightFunction.WeightFunction;

/**
 * A test for class Mesh free parametric coupled with FEM.
 * @author Ramon Silva
 * @since August 2011
 */
public class MfreeCoupledQ4Test extends TestCase {

	private MfreeParametric pd;
	private ParametricElement elm;
	private ArrayList<ElementNode> inc;
	private LinearElasticIsotropic mat;
	private Degeneration dg;
	private AnalysisModel am, femAm;
	private ConstitutiveModel cm;
	private Q4 shp;

	private InfluenceDomain id;
	private boolean tensorial = true;
	private boolean legendre = true;
	private int degree = 1;
	private MfreeShape mls = new MlsShape2DShifted(degree, tensorial, legendre);
//	private WeightFunction wf = new TruncatedGauss();
//	private WeightFunction wf = new Gauss();
//	private WeightFunction wf = new Bell();
	private WeightFunction wf = new CubicSpline();
//	private WeightFunction wf = new QuarticSpline();
//	wf = new CubicSplineUnity();
//	wf = new QuarticSpline();
//	wf = new TruncatedGauss();
//	wf = new Gauss();
//	wf = new Bell();
	// private TreeSet<MfreeNode> mfnodes;
	private ArrayList<MfreeNode> mfNodes;
//	private ArrayList<Element> mfElements;
//	private ArrayList<Element> connectedElements;
//	private ArrayList<Node> nodes;
	private Model mfModel;

	double lx = 1.0, ly = 1.0;
	int nx = 8, ny = 8;
	double dx = lx / nx, dy = ly /  ny;
	double alpha = 1.1;
	int nq = 5;
	
	String outputFileName = new String("phi_q4_efg_r11_legendre_tensorial_cubic.dat");
//	String outputFileName = new String("phi_q4_efg_r11_legendre_serendipity_cubic.dat");
//	String outputFileName = new String("phi_q4_efg_r11_poly_serendipity_cubic.dat");
//	String outputFileName = new String("phi_q4_efg_r11_poly_tensorial_cubic.dat");

	
	/** {@inheritDoc} */
	@Override
	protected void setUp() throws Exception {

		// get the system environment variables    
		//	    Map<String, String> envMap = System.getenv();
		//	    System.out.println("*** INSANE_DEBUG = " + envMap.get("INSANE_DEBUG"));
		//	    System.out.println("*** INSANE_DEBUG_VERBOSITY = " + envMap.get("INSANE_DEBUG_VERBOSITY"));

		// print the system environment variables
		//	    Iterator<String> mapIter = envMap.keySet().iterator();
		//	    System.out.println("Environment Variables");
		//	    while (mapIter.hasNext()) {
		//	    	String key = mapIter.next();
		//	        System.out.println(key + " = " +  envMap.get(key));
		//	    }

		pd = new MfreeParametric();
		// mat = new LinearElasticIsotropic(3.0e7, 11538462.0, 0.3);
		mat = new LinearElasticIsotropic();
		mat.setMaterialValues(Material.ELASTICITY, 3.0e7);
//		mat.setMaterialValues(Material.SHEAR_MODULUS, 1.5e7);
		mat.setMaterialValues(Material.POISSON, 0.0);
//		mat.setMaterialValues(Material.SHEAR_MODULUS, 11538462.0);
//		mat.setMaterialValues(Material.POISSON, 0.3);
		mat.setLabel("mat1");
		am = new PlaneStressMfree();
		femAm = new PlaneStress();
		
		dg = new PrescribedDegeneration();
		dg.setLabel("degeneration");
		dg.setOriginalLabel("my_degeneration");
		((PrescribedDegeneration) dg).setMaterial(mat);

		cm = new LinearElasticConstModel();

		mfModel = new MfreeModel();
		mfModel.setGlobalAnalysisModel(am);
		mfModel.setProblemDriver(pd);
		mfModel.add(mat);

		// Field nodes setup
		shp = new Q4();
		mfModel.add(shp);

//		id = new Circle(alpha * dx * 1.4);
		id = new Rectangle(alpha * dx, alpha * dy);
		id.setWeightFunction(wf);
		id.setLabel("ret");
		((MfreeModel) mfModel).setMfreeShape(mls);
		
		// Setup the field nodes
		mfNodes = new ArrayList<MfreeNode>();
		ArrayList<IPoint3d> fiedlPoints = new ArrayList<IPoint3d>();
		
//		BasisFunction bf = new Poly2d(2);
//		int m = ((Polynomial) bf).getNumberOfBasisFunctions();
//		IMatrix dbf = new IMatrix(m,2);
//		IVector pbf = new IVector(m);
//		for (int ii = 0; ii <= nx; ii++){
//			IPoint3d point = new IPoint3d(ii * dx, 0);
//			dbf = bf.computeBasisFirstDerivative(point);
//			pbf = bf.computeBasis(point);
//			System.out.format("poly [%10.6f, %10.6f] ", point.getX(), point.getY());
//			for (int jj = 0; jj < m; jj++) {
//				System.out.format("%10.6f", pbf.getElement(jj));
//			}
//			System.out.println();
//			System.out.format("d/dx [%10.6f, %10.6f] ", point.getX(), point.getY());
//			for (int jj = 0; jj < m; jj++) {
//				System.out.format("%10.6f", dbf.getElement(jj, 0));
//			}
//			System.out.println();
//			System.out.format("d/dy [%10.6f, %10.6f] ", point.getX(), point.getY());
//			for (int jj = 0; jj < m; jj++) {
//				System.out.format("%10.6f", dbf.getElement(jj, 1));
//			}
//			System.out.println();
//		}
//		System.exit(0);
		
//		int np = 0;
		for (int ii = 0; ii <= ny; ii++) {
			for (int jj = 0; jj <= nx; jj++) {
				IPoint3d point = new IPoint3d(jj * dx, ii * dy); 
				fiedlPoints.add(point);
//				np++;
//				System.out.format("%2d [%8.3f, %8.3f]%n", np, point.getX(), point.getY());
			}
		}
		
		// Creating list of field nodes
		Integer i = 0;
		ListIterator<IPoint3d> pointNode = fiedlPoints.listIterator();
		while (pointNode.hasNext()) {
			IPoint3d coord = pointNode.next();
			Node node = new Node();
			node.setPoint(coord);
			i++;
			node.setLabel(i.toString());
			node.init(femAm.getDOFLabels());
			BooleanPointValues bpv = new BooleanPointValues();
			bpv.addPointValue(false);
			bpv.addPointValue(false);
			node.setNodeValues(Node.RESTRAINTS, bpv);

			mfModel.add(node);
			Node mfNode = new MfreeNode(node);
			((MfreeNode) mfNode).setInfluenceDomain(id);
			((MfreeNode) mfNode).setWeightFunction(wf);
			mfNode.init(am.getDOFLabels());
			bpv = new BooleanPointValues();
			if (mfNode.getX() == 0 || mfNode.getX() == lx || mfNode.getY() == 0 || mfNode.getY() == ly) {
				bpv.addPointValue(true);
			} else {
				bpv.addPointValue(false);
			}
			mfNode.setNodeValues(MfreeNode.ACTIVE, bpv);
			mfNodes.add((MfreeNode) mfNode);
		}

		((MfreeModel) mfModel).setMfreeNodesList(mfNodes);
	
		// Setup cell group #1 (in coupled region = restrained edge)
		Integer j1 = 1, j2 = 2, j3 = nx+3, j4 = nx+2, j5 = 1;
		for (Integer ii = 0; ii < ny; ii++) {
			for (Integer jj = 0; jj < nx; jj++) {
				elm = new QuadrilateralCell();
				inc = new ArrayList<ElementNode>();
				inc.add(new ElementNode(((MfreeModel) mfModel).getMfreeNode(j1.toString())));
				inc.add(new ElementNode(((MfreeModel) mfModel).getMfreeNode(j2.toString())));
				inc.add(new ElementNode(((MfreeModel) mfModel).getMfreeNode(j3.toString())));
				inc.add(new ElementNode(((MfreeModel) mfModel).getMfreeNode(j4.toString())));

				elm.setIncidence(inc);
				elm.setAnalysisModel(am);
				elm.setShape(shp);
				elm.setIntegrationOrder(new int[] { nq, nq, 0 });
				elm.addDegeneration(dg);
				elm.setProblemDriver(pd);
				elm.setConstitutiveModel(cm);
				elm.setGlobalAnalysisModel(am);
				if (j5 < 10) {
					elm.setLabel("C0" + j5.toString());
				} else {
					elm.setLabel("C" + j5.toString());
				}
				elm.setMyProblemDriver(pd);
				elm.setMfreeShape(mls);
				((MfreeModel) mfModel).addMfreeElement(elm);
				j1++; j2++; j3++; j4++; j5++;
			}
			j1++; j2++; j3++; j4++;
		}
		
		// Setup element group #1 (in coupled region = bottom edge)
		j1 = 1; j2 = 2; j3 = nx+3; j4 = nx+2; j5 = 1;
		for (Integer ii = 0; ii < ny; ii++) {
			elm = new Quadrilateral();
			inc = new ArrayList<ElementNode>();
			inc.add(new ElementNode(((MfreeModel) mfModel).getMfreeNode(j1.toString())));
			inc.add(new ElementNode(((MfreeModel) mfModel).getMfreeNode(j2.toString())));
			inc.add(new ElementNode(((MfreeModel) mfModel).getMfreeNode(j3.toString())));
			inc.add(new ElementNode(((MfreeModel) mfModel).getMfreeNode(j4.toString())));

			elm.setIncidence(inc);
			elm.setAnalysisModel(femAm);
			elm.setShape(shp);
			elm.setIntegrationOrder(new int[] { nq, nq, 0 });
			elm.addDegeneration(dg);
			elm.setProblemDriver(pd);
			elm.setConstitutiveModel(cm);
			elm.setGlobalAnalysisModel(am);
			if (j5 < 10) {
				elm.setLabel("E0" + j5.toString());
			} else {
				elm.setLabel("E" + j5.toString());
			}
			elm.setMyProblemDriver(pd);
			mfModel.add(elm);
			j1++; j2++; j3++; j4++; j5++;
//			j1 = j1 + nx + 1; j2 = j2 + nx + 1; j3 = j3 + nx + 1; j4 = j4 + nx + 1; j5++;
		}
		
		// Setup element group #2 (upper edge)
		j1 = (nx+1)*(ny-1)+1; j2 = j1+1; j3 = j2+(ny+1); j4 = j3-1; j5 = nx*(ny-1)+1;
		for (Integer ii = 0; ii < nx; ii++) {
			elm = new Quadrilateral();
			inc = new ArrayList<ElementNode>();
			inc.add(new ElementNode(((MfreeModel) mfModel).getMfreeNode(j1.toString())));
			inc.add(new ElementNode(((MfreeModel) mfModel).getMfreeNode(j2.toString())));
			inc.add(new ElementNode(((MfreeModel) mfModel).getMfreeNode(j3.toString())));
			inc.add(new ElementNode(((MfreeModel) mfModel).getMfreeNode(j4.toString())));

			elm.setIncidence(inc);
			elm.setAnalysisModel(femAm);
			elm.setShape(shp);
			elm.setIntegrationOrder(new int[] { nq, nq, 0 });
			elm.addDegeneration(dg);
			elm.setProblemDriver(pd);
			elm.setConstitutiveModel(cm);
			elm.setGlobalAnalysisModel(am);
			if (j5 < 10) {
				elm.setLabel("E0" + j5.toString());
			} else {
				elm.setLabel("E" + j5.toString());
			}
			elm.setMyProblemDriver(pd);
			mfModel.add(elm);
			j1++; j2++; j3++; j4++; j5++;
//			j1 = j1 + nx + 1; j2 = j2 + nx + 1; j3 = j3 + nx + 1; j4 = j4 + nx + 1; j5++;
		}

		// Setup element group #3 (left edge)
		j1=10; j2=j1+1; j3=j2+nx+1; j4=j3-1; j5=nx+1;
		for (Integer ii = 0; ii < (ny-2); ii++) {
			elm = new Quadrilateral();
			inc = new ArrayList<ElementNode>();
			inc.add(new ElementNode(((MfreeModel) mfModel).getMfreeNode(j1.toString())));
			inc.add(new ElementNode(((MfreeModel) mfModel).getMfreeNode(j2.toString())));
			inc.add(new ElementNode(((MfreeModel) mfModel).getMfreeNode(j3.toString())));
			inc.add(new ElementNode(((MfreeModel) mfModel).getMfreeNode(j4.toString())));

			elm.setIncidence(inc);
			elm.setAnalysisModel(femAm);
			elm.setShape(shp);
			elm.setIntegrationOrder(new int[] { nq, nq, 0 });
			elm.addDegeneration(dg);
			elm.setProblemDriver(pd);
			elm.setConstitutiveModel(cm);
			elm.setGlobalAnalysisModel(am);
			if (j5 < 10) {
				elm.setLabel("E0" + j5.toString());
			} else {
				elm.setLabel("E" + j5.toString());
			}
			elm.setMyProblemDriver(pd);
			mfModel.add(elm);
//			j1++; j2++; j3++; j4++; j5++;
			j1 = j1 + nx + 1; j2 = j2 + nx + 1; j3 = j3 + nx + 1; j4 = j4 + nx + 1; j5 = j5 + nx;
		}
		
		// Setup element group #4 (right edge)
		j1=17; j2=j1+1; j3=j2+nx+1; j4=j3-1; j5=nx*2;
		for (Integer ii = 0; ii < (ny-2); ii++) {
			elm = new Quadrilateral();
			inc = new ArrayList<ElementNode>();
			inc.add(new ElementNode(((MfreeModel) mfModel).getMfreeNode(j1.toString())));
			inc.add(new ElementNode(((MfreeModel) mfModel).getMfreeNode(j2.toString())));
			inc.add(new ElementNode(((MfreeModel) mfModel).getMfreeNode(j3.toString())));
			inc.add(new ElementNode(((MfreeModel) mfModel).getMfreeNode(j4.toString())));

			elm.setIncidence(inc);
			elm.setAnalysisModel(femAm);
			elm.setShape(shp);
			elm.setIntegrationOrder(new int[] { nq, nq, 0 });
			elm.addDegeneration(dg);
			elm.setProblemDriver(pd);
			elm.setConstitutiveModel(cm);
			elm.setGlobalAnalysisModel(am);
			if (j5 < 10) {
				elm.setLabel("E0" + j5.toString());
			} else {
				elm.setLabel("E" + j5.toString());
			}
			elm.setMyProblemDriver(pd);
			mfModel.add(elm);
//			j1++; j2++; j3++; j4++; j5++;
			j1 = j1 + nx + 1; j2 = j2 + nx + 1; j3 = j3 + nx + 1; j4 = j4 + nx + 1; j5 = j5 + nx;
		}

		if (tensorial) {
			System.out.print("Lagrange: ");
		} else {
			System.out.print("Serendipity: ");
		}
		if (legendre) {
			System.out.print("(ortho) ");
		} else {
			
		}
		System.out.println("Rectangle " + id.getRhoX() + " x " + id.getRhoY());
		// Initializes mesh free model
		mfModel.init();
	}

	/**
	 * A test for class Mesh free parametric coupled with FEM cell #1.
	 * @author Ramon Silva
	 * @since August 2011
	 */
	public void testGetC1() {
		// compute shape function at every field point
//		MlsShape2D shape = new MlsShape2D(1);
		
		Element elm = new QuadrilateralCell();
		
		System.out.println("\nList of Nodes");
		ArrayList<MfreeNode> nodes = ((MfreeModel) mfModel).getMfreeNodesList();
		int nNodes = nodes.size();
		TreeSet<MfreeNode> nodesTree = new TreeSet<MfreeNode>();
		MfreeNode mfNode;
		String elmLabel;
		for (int i = 0; i < nNodes; i++) {
			mfNode = nodes.get(i);
			nodesTree.add(mfNode);
			Element couplingElement = ((QuadrilateralCell) elm).getElementContainingPoint(mfNode, mfModel.getElementsList());
			if (couplingElement != null) {
				elmLabel = couplingElement.getLabel();
			} else {
				elmLabel = "   ";
			}
			System.out.format("%2d (%2d) %s [%8.3f, %8.3f] ", Integer.parseInt(mfNode.getLabel()), i + 1, elmLabel, mfNode.getX(), mfNode.getY());
			if (mfNode.getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0)) {
				System.out.print("    ACTIVE ");
			} else {
			System.out.print("NOT ACTIVE ");
			}
			
			// List this node's support domain 
			ArrayList<MfreeNode> sd = mfNode.getSupportDomain();
			System.out.format("(%2d) ", sd.size());
			for (int j = 0; j < sd.size(); j++) {
				System.out.print(" " + sd.get(j).getLabel());
			}
			System.out.println();
		}

		// Cells
		System.out.println("List of cells");
		ArrayList<Element> elements = ((MfreeModel) mfModel).getMfreeElementsList();
		Element elem;
		ListIterator<Element> elemIter = elements.listIterator();
		while (elemIter.hasNext()) {
//		for (int i = 0; i < elements.size(); i++) {
//			elem = elements.get(i);
			elem = elemIter.next();
			System.out.format("%s [", elem.getLabel());
			for (int j = 0; j < elem.getIncidence().size(); j++) {
				System.out.format("%s ", elem.getIncidence().get(j).getLabel());
			}
			System.out.print("] ");
			
			// List this element's support domain 
			ArrayList<MfreeNode> sd = elem.getSupportDomain();
			System.out.format("(%2d) ", sd.size());
			for (int j = 0; j < sd.size(); j++) {
				System.out.print(" " + sd.get(j).getLabel());
			}
			System.out.println();
		}

		// Coupling elements
		System.out.println("List of coupling elements");
		elements = ((MfreeModel) mfModel).getElementsList();
		elemIter = elements.listIterator();
		while (elemIter.hasNext()) {
//			for (int i = 0; i < elements.size(); i++) {
//				elem = elements.get(i);
			elem = elemIter.next();
			System.out.format("%s [", elem.getLabel());
			for (int j = 0; j < elem.getIncidence().size(); j++) {
				System.out.format("%s ", elem.getIncidence().get(j).getLabel());
			}
			System.out.print("] ");
			
//			// List this element's support domain 
//			ArrayList<MfreeNode> sd = elem.getSupportDomain();
//			System.out.format("(%2d) ", sd.size());
//			for (int j = 0; j < sd.size(); j++) {
//				System.out.print(" " + sd.get(j).getLabel());
//			}
			System.out.println();
		}

//		System.exit(0);
		
		IMatrix dphi = new IMatrix(3, nNodes);
		IVector phiFem = new IVector(nNodes); 
		IPoint3d xI = new IPoint3d();
		
		// Shape function
		// Print header
//		double lx = 1.0;
//		double ly = 1.0;
		int nDivX = 10 * nx;
		int nDivY = 10 * ny;
		double dx = (lx / nDivX);
		double dy = (ly / nDivY);
		
//		// Print shape function for each node
//		// Print header
	
		// Creation of the output file
		File fileOutput = new File(outputFileName);
		
		// Creation of output data stream
		DataOutputStream fo = null;
		
		try {
			fo = new DataOutputStream(new FileOutputStream(fileOutput));
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		// Creation of the output print stream
		PrintStream text = new PrintStream(fo);
		
		// begin debug
		boolean debug = false;
		if (debug) {
		xI.setY(0);
		System.out.println("Y =  " + xI.getY());
		for (int i = 0; i <= nDivX; i++) {
			xI.setX(dx * i);
			Element couplingElement = ((QuadrilateralCell) elm).getElementContainingPoint(xI, mfModel.getElementsList());
			System.out.format("( %12.9f,  %12.9f)\n", xI.getX(), xI.getY());
			dphi = mls.getShapeFunction(xI, ((MfreeModel) mfModel).getMfreeNodesList(), couplingElement);
		} // end i

		xI.setY(ly);
		System.out.println("Y =  " + xI.getY());
		for (int i = 0; i <= nDivX; i++) {
			xI.setX(dx * i);
			Element couplingElement = ((QuadrilateralCell) elm).getElementContainingPoint(xI, mfModel.getElementsList());
			System.out.format("( %12.9f,  %12.9f)\n", xI.getX(), xI.getY());
			dphi = mls.getShapeFunction(xI, ((MfreeModel) mfModel).getMfreeNodesList(), couplingElement);
		} // end i

		xI.setX(0);
		System.out.println("X =  " + xI.getX());
		for (int i = 0; i <= nDivY; i++) {
			xI.setY(dy * i);
			Element couplingElement = ((QuadrilateralCell) elm).getElementContainingPoint(xI, mfModel.getElementsList());
			System.out.format("( %12.9f,  %12.9f)\n", xI.getX(), xI.getY());
			dphi = mls.getShapeFunction(xI, ((MfreeModel) mfModel).getMfreeNodesList(), couplingElement);
		} // end i
		
		xI.setX(lx);
		System.out.println("X =  " + xI.getX());
		for (int i = 0; i <= nDivY; i++) {
			xI.setY(dy * i);
			Element couplingElement = ((QuadrilateralCell) elm).getElementContainingPoint(xI, mfModel.getElementsList());
			System.out.format("( %12.9f,  %12.9f)\n", xI.getX(), xI.getY());
			dphi = mls.getShapeFunction(xI, ((MfreeModel) mfModel).getMfreeNodesList(), couplingElement);
		} // end i
		System.exit(0);
		} // end if debug
		
		// end debug
		
//		double sum = 0;
		for (int j = 0; j <= nDivY; j++) {
			xI.setY(dy * j);
			for (int i = 0; i <= nDivX; i++) {
				xI.setX(dx * i);
				Element couplingElement = ((QuadrilateralCell) elm).getElementContainingPoint(xI, mfModel.getElementsList());
				if (couplingElement != null) {
					Shape femShape = couplingElement.getShape();
					for (int ie = 0; ie < couplingElement.getIncidence().size(); ie++) {
						if (couplingElement.getIncidence().get(ie).getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0)) {
							double[] elemNaturalCoords = couplingElement.getNaturalCoords(xI).getCoords();
							IMatrix elemCartesianNodalCoordsMatrix = couplingElement.getLocalCartesianNodalCoordsMatrix();
							IVector femShapeFunction = femShape.getShapeFunction(elemNaturalCoords, elemCartesianNodalCoordsMatrix);
							int n = lookup(couplingElement.getIncidence().get(ie).getNode().getLabel(), ((MfreeModel) mfModel).getMfreeNodesList());
							phiFem.setElement(n, femShapeFunction.getElement(ie));
						}
					}
				}
//				ArrayList<MfreeNode> degsd = this.findPointSupportDomain(xI, this.getSupportDomain());
				dphi = mls.getShapeFunction(xI, ((MfreeModel) mfModel).getMfreeNodesList(), couplingElement);
//				sum = 0;
				text.format("  %12.9f  %12.9f", xI.getX(), xI.getY());		
//				for (int ik = 0; ik < 1; ik++) {
					for (int ik = 0; ik < nNodes; ik++) {
//					text.format("  %e", dphi.getElement(0, ik) + phiFem.getElement(ik));
					text.format("  %e", dphi.getElement(0, ik));
//					text.format("  %e", phiFem.getElement(ik));
//			  		sum += dphi.getElement(0, ik) + phiFem.getElement(ik);
				}
				text.println();
//				System.out.format("[  %12.9f,  %12.9f] = %12.9f%n", xI.getX(), xI.getY(), sum);
				phiFem.zero();
			} // end i
		} // end j
	}	
	
	/**
	 * Lookup the index of a node which label equals key inside the list of this cell supporting domain.
	 * Note: a binary search tree could be used. However, this will be postponed.
	 * @param key The label of a node.
	 * @param cellSupport The target list on which the index is to be returned. 
	 * @return The index of a node with label 'key'.
	 */
	private int lookup(String key, ArrayList<MfreeNode> cellSupport) {
		Iterator<MfreeNode> nodeIterator = cellSupport.iterator();
		int i = 0;
		while (nodeIterator.hasNext()) {
			MfreeNode node = nodeIterator.next();
			if (node.getLabel().equalsIgnoreCase(key)) {
				return i;
			} else {
				i++;
			}
		}
		return -1;
	}
}
