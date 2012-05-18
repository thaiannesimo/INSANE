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

package br.ufmg.dees.insane.model.mfreeModel;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.ListIterator;

import junit.framework.TestCase;
import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.ParametricElement;
import br.ufmg.dees.insane.model.femModel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.problemDriver.Parametric;
import br.ufmg.dees.insane.model.femModel.shape.Q4;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;

/**
 * A test for class for output.
 * @author Ramon Silva
 * @since August 2011
 */

public class Painel_L_Test extends TestCase {

	private Parametric pd;
	private Element elm;
	private ArrayList<ElementNode> inc;
	private LinearElasticIsotropic mat;
	private Degeneration dg;
	private AnalysisModel am;
	private ConstitutiveModel cm;
	private Shape shp;
//	private ArrayList<Node> nodes;
	private FemModel model;
	private	double lx = 500.0, ly = 250.0;
	private int nx = 16, ny = 8;
	
	/** {@inheritDoc} */
//	@Override
	protected void setUp() throws Exception {
		pd = new Parametric();
		mat = new LinearElasticIsotropic();
		mat.setMaterialValues(Material.ELASTICITY, 3.0e7);
//		mat.setMaterialValues(Material.SHEAR_MODULUS, 1.5e7);
		mat.setMaterialValues(Material.POISSON, 0.3);
//		mat.setMaterialValues(Material.SHEAR_MODULUS, 11538462.0);
		mat.setLabel("mat1");
		am = new PlaneStress();

		dg = new PrescribedDegeneration();
		dg.setLabel("degeneration");
		dg.setOriginalLabel("my_degeneration");
		((PrescribedDegeneration) dg).setMaterial(mat);

		cm = new LinearElasticConstModel();

		model = new FemModel();
		model.setGlobalAnalysisModel(am);
		model.setProblemDriver(pd);
		model.add(mat);

		// Field nodes setup
		shp = new Q4();
		model.add(shp);
		double dx = lx / nx, dy = -ly /  ny;
		double xOff = 0, yOff = 500;
		
		// Setup the field nodes
//		nodes = new ArrayList<Node>();
		ArrayList<IPoint3d> fieldPoints = new ArrayList<IPoint3d>();
		int count = 0;
		for (int ii = 0; ii <= ny; ii++) {
			for (int jj = 0; jj <= nx; jj++) {
				fieldPoints.add(new IPoint3d(xOff + jj * dx, yOff + ii * dy));
				System.out.println("(" + (count+1) + ") = [" + fieldPoints.get(count).getX() + "," + fieldPoints.get(count).getY() + "] ");
				count++;
			}
			System.out.println();
		}
		
		xOff = 250; yOff = 250 ;
		int nx2 = nx / 2;
		int ny2 = ny;
		
		for (int ii = 1; ii <= ny2; ii++) {
			for (int jj = 0; jj <= nx2; jj++) {
				fieldPoints.add(new IPoint3d(xOff + jj * dx, yOff + ii * dy));
				System.out.println("(" + (count+1) + ") = [" + fieldPoints.get(count).getX() + "," + fieldPoints.get(count).getY() + "] ");
				count++;
			}
			System.out.println();
		}
		
		// Creating list of field nodes
		Integer i = 0;
		ListIterator<IPoint3d> pointNode = fieldPoints.listIterator();
		while (pointNode.hasNext()) {
			IPoint3d coord = pointNode.next();
			Node node = new Node();
			node.setPoint(coord);
			i++;
			node.setLabel(i.toString());
			node.init(am.getDOFLabels());
			BooleanPointValues bpv = new BooleanPointValues();
//			if (node.getX() == 0) {
//				bpv.addPointValue(true);
//			} else {
//				bpv.addPointValue(false);
//			}
//			if (i == ((nx + 1) * ny / 2 + 1)) {
//				bpv.addPointValue(true);
//			} else {
//				bpv.addPointValue(false);
//			}
			bpv.addPointValue(false);
			bpv.addPointValue(false);
			node.setNodeValues(Node.RESTRAINTS, bpv);
//			nodes.add(node);
			model.add(node);
		}
		
		// Setup mesh free elements 
		int ij[] = {2, 1, nx + 2, nx + 3};
		Integer sij;
		Integer nc = 0;
		for (int ii = 0; ii < ny; ii++) {
			for (int jj = 0; jj < nx; jj++) {
				elm = new Quadrilateral();
				inc = new ArrayList<ElementNode>();
				nc++;
				System.out.print("C" + nc + "[");
				for (int kk = 0; kk < 4; kk++) {
					sij = ij[kk];
					inc.add(new ElementNode(model.getNode(sij.toString())));
					System.out.print(" " + sij);
					ij[kk] = ij[kk] + 1;
				}
				System.out.println("]");

				elm.setIncidence(inc);
				elm.setAnalysisModel(am);
				elm.setShape(shp);
				((ParametricElement) elm).setIntegrationOrder(new int[] { 5, 5, 0 });
				elm.addDegeneration(dg);
				elm.setProblemDriver(pd);
				elm.setConstitutiveModel(cm);
				elm.setGlobalAnalysisModel(am);
				if (nc < 10) {
					elm.setLabel("C0" + nc.toString());
				} else {
					elm.setLabel("C" + nc.toString());
				}
				elm.setMyProblemDriver(pd);
				model.add(elm);
			}
			System.out.println();
			for (int kk = 0; kk < 4; kk++) {
//				sij = ij[kk];
//				inc.add(new ElementNode(model.getNode(sij.toString())));
				ij[kk] = ij[kk] + 1;
			}
			
		}

		// botton
		for (int kk = 0; kk < 4; kk++) {
			System.out.println("ik(" + kk + ") = " + ij[kk]);
		}
		
		
		ij[0] = ij[0] + nx2;
		ij[1] = ij[1] + nx2;
		
		for (int ii = 0; ii < ny2; ii++) {
			for (int jj = 0; jj < nx2; jj++) {
				elm = new Quadrilateral();
				inc = new ArrayList<ElementNode>();
				nc++;
				System.out.print("C" + nc + "[");
				for (int kk = 0; kk < 4; kk++) {
					sij = ij[kk];
					inc.add(new ElementNode(model.getNode(sij.toString())));
					System.out.print(" " + sij);
					ij[kk] = ij[kk] + 1;
				}
				System.out.println("]");

				elm.setIncidence(inc);
				elm.setAnalysisModel(am);
				elm.setShape(shp);
				((ParametricElement) elm).setIntegrationOrder(new int[] { 5, 5, 0 });
				elm.addDegeneration(dg);
				elm.setProblemDriver(pd);
				elm.setConstitutiveModel(cm);
				elm.setGlobalAnalysisModel(am);
				if (nc < 10) {
					elm.setLabel("C0" + nc.toString());
				} else {
					elm.setLabel("C" + nc.toString());
				}
				elm.setMyProblemDriver(pd);
				model.add(elm);
			}
			System.out.println();
			for (int kk = 0; kk < 4; kk++) {
//				sij = ij[kk];
//				inc.add(new ElementNode(model.getNode(sij.toString())));
				ij[kk] = ij[kk] + 1;
			}
			
		}

		// Initializes mesh free model
//		model.init();
	}

	/**
	 * An input file for simple traction problem..  
	 * @author Ramon Silva
	 * @since September 2011
	 */
	public void testInputQ4() {
		// Creation of the output file
		File fileOutput = new File("painel_L.xml");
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
		
		double x, y;
		
		text.format("<?xml version='1.0' encoding='utf-8'?>%n");
		text.format("<Insane xmlns=\"http://www.dees.ufmg.br\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:schemaLocation=\"http://www.dees.ufmg.br insane.xsd\">%n");
		text.format("<Solution class=\"StaticEquilibriumPath\">%n");
		text.format("  <NumMaxSteps>100</NumMaxSteps>%n");
		text.format("  <Step class=\"StandardNewtonRaphson\">%n");
		text.format("    <NumMaxIterations>200</NumMaxIterations>%n");
		text.format("    <Tolerance>0.0001</Tolerance>%n");
		text.format("    <ConvergenceType>2</ConvergenceType>%n");
		text.format("	 <EquilibriumType>2</EquilibriumType>%n");
		text.format("  </Step>%n");
		text.format("  <IterativeStrategyList>%n");
		text.format("    <IterativeStrategy class=\"DisplacementControl\" LoadFactor=\"10.0e-6\">%n");
		text.format("      <NodeControl>%d</NodeControl>%n", (nx + 1) * (ny / 2 + 1));
		text.format("      <DirectionControl>1</DirectionControl>%n");
		text.format("    </IterativeStrategy>%n");
		text.format("  </IterativeStrategyList>%n");
		text.format("</Solution>%n");
		text.format("");
		text.format("<Model class=\"MfreeModel\">%n");
		text.format("  <ProblemDriver>MfreePhysicallyNonLinear</ProblemDriver>%n");
		text.format("  <GlobalAnalysisModel>PlaneStressMfree</GlobalAnalysisModel>%n");
		text.format("");
		text.format("  <MeshFree>%n");
		text.format("    <Method>EFG</Method>%n");
		text.format("    <Domain>2</Domain>%n");
		text.format("    <Degree>1</Degree>%n");
		text.format("    <AlphaS>4</AlphaS>%n");
		text.format("    <Shifted>true</Shifted>%n");
		text.format("    <Lagrange>true</Lagrange>%n");
		text.format("  </MeshFree>%n");
		text.format("");
		text.format("  <MaterialList>%n");   
		text.format("    <Material class=\"MazarsDamage\" label=\"mat1\">%n");
		text.format("      <E0>20000.0</E0>%n"); 
		text.format("      <Poisson>0.2</Poisson>%n");
		text.format("      <Betha_T>10000</Betha_T>%n");
		text.format("      <Betha_C>3000</Betha_C>%n");
		text.format("      <Aph_T>0.95</Aph_T>%n");
		text.format("      <Aph_C>1.0</Aph_C>%n");
		text.format("      <KAPPA_0>0.0001001</KAPPA_0>%n");
		text.format("      <Bth>0.0000001</Bth>%n");
		text.format("    </Material>%n");
		text.format("  </MaterialList>%n");
		text.format("");		
		text.format("  <DegenerationList>%n");
		text.format("    <Degeneration class=\"PrescribedDegeneration\" label=\"Secao1\">%n");
		text.format("      <Height>1.000</Height>%n");
		text.format("      <CSMaterial>mat1</CSMaterial>%n");
		text.format("      <Thickness>1.000</Thickness>%n");
		text.format("    </Degeneration>%n");
		text.format("  </DegenerationList>%n");
		text.format("");
	// Node list
		ArrayList<Node> nodes = model.getNodesList();
		Node node;
		text.format("  <NodeList>%n");
		for (int i = 0; i < nodes.size(); i++) {
			node = nodes.get(i);
			text.format("    <Node label=\"%s\">%n", node.getLabel());
			x = node.getX();
			y = node.getY();
			text.format("      <Coord>%10.6f %10.6f</Coord>%n", x, y);
			text.format("      <NodeValues>%n");
			text.format("        <DOFLabels>Dx Dy</DOFLabels>%n");
			text.format("        <Restraints>%b %b</Restraints>%n", node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(0), node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(1));
			text.format("      </NodeValues>%n");
			text.format("    </Node>%n");
		}
	    text.format("  </NodeList>%n");
	    text.format("  <InfluenceDomainList>%n");
	    text.format("    <Geometry class=\"Rectangle\" label=\"ret\">%n");
   		text.format("      <Sides>%8.4f %8.4f</Sides>%n", 4 * lx / nx, 4 * ly / ny);
		text.format("      <WeightFunction>CubicSpline</WeightFunction>%n");
		text.format("    </Geometry>%n");
		text.format("  </InfluenceDomainList>%n");

	    
		text.format("  <MfreeNodeList>%n");
		for (int i = 0; i < nodes.size(); i++) {
			node = nodes.get(i);
			x = node.getX();
			y = node.getY();
			text.format("    <MfreeNode label=\"%s\">%n", node.getLabel());			  
		    text.format("      <MfreeNodeValues>%n");
			text.format("        <InfluenceDomain>ret</InfluenceDomain>%n");
			if (x == 0 || x == 1) {
				text.format("          <ActiveNode>true</ActiveNode>%n");
			} else {
				text.format("          <ActiveNode>false</ActiveNode>%n");
			}
			text.format("      </MfreeNodeValues>%n");
			text.format("    </MfreeNode>%n");
		}
	    text.format("  </MfreeNodeList>%n");
	    
		// Cell list
		ArrayList<Element> elements = model.getElementsList();
		Element elem;
		text.format("  <ElementList>%n");
		for (int i = 0; i < elements.size(); i++) {
			elem = elements.get(i); 
		    text.format("    <Element class=\"ParametricElement.QuadrilateralCell.Q4\" label=\"%s\">%n", elem.getLabel());
		    text.format("      <Incidence>");
		    for (int j = 0; j < elem.getIncidence().size(); j++) {
		    	text.format(" %s", elem.getIncidence().get(j).getLabel());
		    }
		    text.format("</Incidence>%n");
		    text.format("      <AnalysisModel>PlaneStressMfree</AnalysisModel>%n");
		    text.format("      <ConstitutiveModel>SLFICM_Mazars</ConstitutiveModel>%n");
	    	text.format("      <IntegrationOrder>5 5 1</IntegrationOrder>%n");
		    text.format("      <ElmDegenerations>Secao1</ElmDegenerations>%n");
		    text.format("    </Element>%n");
		}
		
		// Element list
//		elements = model.getElementsList();
		Integer nc;
//		int count = 0;
//		for (int i = 0; i < nx; i++) {
//			System.out.println("i = " + (i + 1));
//			for (int k = 0; k < 2; k++) {
//			elem = elements.get(count);
//			System.out.print(" " + (count + 1));
//			nc = count + 1;
//			if (count < 9) {
//				text.format("    <Element class=\"ParametricElement.Quadrilateral.Q4\" label=\"E0%s\">%n", nc.toString());
//			} else {
//				text.format("    <Element class=\"ParametricElement.Quadrilateral.Q4\" label=\"E%s\">%n", nc.toString());
//			}
//		    text.format("      <Incidence>");
//		    for (int j = 0; j < elem.getIncidence().size(); j++) {
//		    	text.format(" %s", elem.getIncidence().get(j).getLabel());
//		    }
//		    text.format("</Incidence>%n");
//		    text.format("      <AnalysisModel>PlaneStress</AnalysisModel>%n");
//		    text.format("      <ConstitutiveModel>SLFICM_Mazars</ConstitutiveModel>%n");
//		    text.format("      <IntegrationOrder>5 5 1</IntegrationOrder>%n");
//		    text.format("      <ElmDegenerations>Secao1</ElmDegenerations>%n");
//		    text.format("    </Element>%n");
//		    count = count + (nx - 1);
//		}
//			System.out.println();
//			count = count - (nx - 2);
//		}
//		text.format("  </ElementList>%n");
		
		
		text.format("</Model>%n");
		
		// Loading
		y = 0;
		double dy = ly / ny; 
		text.format("  <LoadingList>%n");
		text.format("    <Loading label=\"P\">%n");
		for (int i = 0; i < nx; i++) {
			nc = (i + 1) * nx;
			text.format("      <LineLoad elm=\"E%s\">%n", nc.toString());
			text.format("        <PointLoad>%n");
			text.format("          <Point>1 %f 0</Point>%n", y);
			text.format("          <Load>1 0</Load>%n");
			text.format("        </PointLoad>%n");
			text.format("        <PointLoad>%n");
			y += dy;
			text.format("          <Point>1 %f 0</Point>%n", y);
			text.format("          <Load>1 0</Load>%n");
			text.format("        </PointLoad>%n");
			text.format("      </LineLoad>%n");
		}

		text.format("    </Loading>%n");
		text.format("  </LoadingList>%n");
		text.format("  <ScalarFunctions>%n");
		text.format("    <ScalarFunction type=\"ConstantFunction\" label=\"Constante\">%n");
		text.format("      <Amplitude>1.000E00</Amplitude>%n");
		text.format("    </ScalarFunction>%n");
		text.format(" </ScalarFunctions>%n");
		text.format(" <LoadCombinations>%n");
		text.format("    <LoadCombination label=\"L\">%n");
		text.format("      <LoadCase loading=\"P\" inc=\"true\" scalarFunction=\"Constante\"/>%n");
		text.format("    </LoadCombination>%n");
		text.format("  </LoadCombinations>%n");
		text.format("</Insane>%n");


	}	

}
