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
package br.ufmg.dees.insane.materialMedia.degeneration;

import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.analysisModel.Line_1D;
import br.ufmg.dees.insane.analysisModel.Line_2D;
import br.ufmg.dees.insane.analysisModel.Line_3D;
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.analysisModel.Solid;
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.geometricProperties.PrescribedGeometricProperties;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * @author Jamile Fuina, Roque Pitangueira
 *
 */
public abstract class MicroplaneDegeneration extends Degeneration {

	private static final long serialVersionUID = 1L;

	/** The generalized strain of the MicroplaneDegeneration.*/
	public static final String GENERALIZED_STRAINS = "GENERALIZED_STRAINS";

	/** The maximum number of microplanes.*/
	private int numMaxMicroplanes;

	/** The radius of the sphere of microplanes.*/
	private double radius;

	/** The thickness of this degeneration.*/
	private double thickness;
	
	/** The material of this Degeneration.*/
	private Material material;

	/** The constitutive model of this Degeneration.*/
	private MicroplaneConstModel microplaneCM;

	/** The analysis model of this Degeneration.*/
	private MicroplanePointModel microplanePM;

	/**
	 * @return the constitutive model of this Degeneration.
	 */
	public MicroplaneConstModel getMicroplaneCM() {
		return microplaneCM;
	}

	/**
	 * @param microplaneCM the constitutive model to set
	 */
	public void setMicroplaneCM(MicroplaneConstModel microplaneCM) {
		this.microplaneCM = microplaneCM;
	}

	/**
	 * @return the analysis model of this Degeneration.
	 */
	public MicroplanePointModel getMicroplanePM() {
		return microplanePM;
	}

	/**
	 * @param microplanePM the analysis model to set
	 */
	public void setMicroplanePM(MicroplanePointModel microplanePM) {
		this.microplanePM = microplanePM;
	}

	/** 
	 * Returns the maximum number of microplanes of the Degeneration.
	 * @return The maximum number of microplanes of the Degeneration.
	 */
	public int getNumMaxMicroplanes() {
		return (numMaxMicroplanes);
	}

	/** 
	 * Sets the maximum number of microplanes of the Degeneration.
	 * @param a The maximum number of microplanes of the Degeneration.
	 */
	public void setNumMaxMicroplanes(int a) {
		numMaxMicroplanes = a;
	}
	
	/** 
	 * Returns the sphere radius of microplanes of the Degeneration.
	 * @return The sphere radius of microplanes of the Degeneration.
	 */
	public double getRadius() {
		return (radius);
	}

	/** 
	 * Sets the sphere radius of microplanes of the Degeneration.
	 * @param a The sphere radius of microplanes of the Degeneration.
	 */
	public void setRadius(double a) {
		radius = a;
	}
	
	/** 
	 * Returns the thickness of this Degeneration.
	 * @return The thickness of this Degeneration.
	 */
	public double getThickness() {
		return (thickness);
	}

	/** 
	 * Sets the thickness of this Degeneration.
	 * @param a The thickness of this Degeneration.
	 */
	public void setThickness(double a) {
		thickness = a;
	}

	/** {@inheritDoc} */ 
	@Override
	public Material getMaterial() {
		return material;
	}

	/**
	 * @param material the material to set
	 */
	public void setMaterial(Material material) {
		this.material = material;
	}

	/** {@inheritDoc} */ 
	@Override
	public int getNumberOfPoints() {
		return this.numMaxMicroplanes;
	}	

	/** {@inheritDoc} */ 
	@Override
	public IMatrix internalVariableOperatorModifier(IMatrix b) {
		return this.getRepresentation().getAnalysisModel().modifyInternalVariablesOperator(b, this.getMaterial().getPt());
	}
	
	/** 
	 * Returns the GeometricProperties of this Degeneration.
	 * @return Returns the GeometricProperties of this Degeneration.
	 */
	public GeometricProperties getGeometricProperties() {
		ArrayList<Double> properties = new ArrayList<Double>();
		properties.add(0, 0.0);
		properties.add(1, 0.0);
		properties.add(2, 0.0);
		properties.add(3, 0.0);
		properties.add(4, this.getThickness());
		GeometricProperties gp = new PrescribedGeometricProperties(properties);
		return gp;
	}
	
	/** 
	 * It returns the symmetric fourth order tensor in a matrix 6 x 6.
	 * @param t The symmetric fourth order tensor.
	 * @return the symmetric fourth order tensor in a matrix 6 x 6.
	 */
	public IMatrix symmetrizationTensor(Tensor t) {
		IMatrix m = new IMatrix(6, 6);
		m.setZero();
		int[] omj = new int[6];
		omj[0] = 0;
		omj[1] = 3;
		omj[2] = 4;
		omj[3] = 1;
		omj[4] = 5;
		omj[5] = 2;
		int auxL = -1;
		for (int a = 0; a < 3; a++) {
			for (int b = a; b < 3; b++) {
				auxL = auxL + 1;
				int auxC = -1;
				for (int c = 0; c < 3; c++) {
					for (int d = c; d < 3; d++) {
						auxC = auxC + 1;
							m.setElement(omj[auxL], omj[auxC], t.getElement(3 * a + c, 3 * b + d));
					}
				}
			}
		}
//		IMatrix mt = new IMatrix(6, 6);
//		mt.transpose(m);
//		m.add(mt);
//		m.scale(0.5);
		return m;
	}
	
	/** 
	 * It returns the symmetric fourth order tensor in a matrix 6 x 6.
	 * @param t The symmetric fourth order tensor.
	 * @return the symmetric fourth order tensor in a matrix 6 x 6.
	 */
	public IMatrix toIMatrix6x6(Tensor t) {
		IMatrix m = new IMatrix(6, 6);
		m.setZero();
		double d1111 = t.getElement(0, 0);
		double d1122 = t.getElement(1, 1);
		double d1133 = t.getElement(2, 2);
		double d2211 = t.getElement(3, 3);
		double d2222 = t.getElement(4, 4);
		double d2233 = t.getElement(5, 5);
		double d3311 = t.getElement(6, 6);
		double d3322 = t.getElement(7, 7);
		double d3333 = t.getElement(8, 8);
		double d1112 = t.getElement(0, 1);
		double d1121 = t.getElement(1, 0);
		double d1113 = t.getElement(0, 2);
		double d1131 = t.getElement(2, 0);
		double d1123 = t.getElement(1, 2);
		double d1132 = t.getElement(2, 1);
		double d2212 = t.getElement(3, 4);
		double d2221 = t.getElement(4, 3);
		double d2213 = t.getElement(3, 5);
		double d2231 = t.getElement(5, 3);
		double d2223 = t.getElement(4, 5);
		double d2232 = t.getElement(5, 4);
		double d3312 = t.getElement(6, 7);
		double d3321 = t.getElement(7, 6);
		double d3313 = t.getElement(6, 8);
		double d3331 = t.getElement(8, 6);
		double d3323 = t.getElement(7, 8);
		double d3332 = t.getElement(8, 7);
		double d1211 = t.getElement(0, 3);
		double d2111 = t.getElement(3, 0);
		double d1222 = t.getElement(1, 4);
		double d2122 = t.getElement(4, 1);
		double d1233 = t.getElement(2, 5);
		double d2133 = t.getElement(5, 2);
		double d1311 = t.getElement(0, 6);
		double d3111 = t.getElement(6, 0);
		double d1322 = t.getElement(1, 7);
		double d3122 = t.getElement(7, 1);
		double d1333 = t.getElement(2, 8);
		double d3133 = t.getElement(8, 2);
		double d2311 = t.getElement(3, 6);
		double d3211 = t.getElement(6, 3);
		double d2322 = t.getElement(4, 7);
		double d3222 = t.getElement(7, 4);
		double d2333 = t.getElement(5, 8);
		double d3233 = t.getElement(8, 5);
		double d1212 = t.getElement(0, 4);
		double d2121 = t.getElement(4, 0);
		double d1221 = t.getElement(1, 3);
		double d2112 = t.getElement(3, 1);
		double d1213 = t.getElement(0, 5);
		double d2131 = t.getElement(5, 0);
		double d1231 = t.getElement(2, 3);
		double d2113 = t.getElement(3, 2);
		double d1223 = t.getElement(1, 5);
		double d2132 = t.getElement(5, 1);
		double d1232 = t.getElement(2, 4);
		double d2123 = t.getElement(4, 2);
		double d1312 = t.getElement(0, 7);
		double d3121 = t.getElement(7, 0);
		double d1321 = t.getElement(1, 6);
		double d3112 = t.getElement(6, 1);
		double d1313 = t.getElement(0, 8);
		double d3131 = t.getElement(8, 0);
		double d1331 = t.getElement(2, 6);
		double d3113 = t.getElement(6, 2);
		double d1323 = t.getElement(1, 8);
		double d3132 = t.getElement(8, 1);
		double d1332 = t.getElement(2, 7);
		double d3123 = t.getElement(7, 2);
		double d2312 = t.getElement(3, 7);
		double d3221 = t.getElement(7, 3);
		double d2321 = t.getElement(4, 6);
		double d3212 = t.getElement(6, 4);
		double d2313 = t.getElement(3, 8);
		double d3231 = t.getElement(8, 3);
		double d2331 = t.getElement(5, 6);
		double d3213 = t.getElement(6, 5);
		double d2323 = t.getElement(4, 8);
		double d3232 = t.getElement(8, 4);
		double d2332 = t.getElement(5, 7);
		double d3223 = t.getElement(7, 5);
		m.setElement(0, 0, d1111);
		m.setElement(0, 1, d1122);
		m.setElement(0, 2, d1133);
		m.setElement(1, 0, d2211);
		m.setElement(1, 1, d2222);
		m.setElement(1, 2, d2233);
		m.setElement(2, 0, d3311);
		m.setElement(2, 1, d3322);
		m.setElement(2, 2, d3333);
		m.setElement(0, 3, d1112 + d1121);
		m.setElement(0, 4, d1113 + d1131);
		m.setElement(0, 5, d1123 + d1132);
		m.setElement(1, 3, d2212 + d2221);
		m.setElement(1, 4, d2213 + d2231);
		m.setElement(1, 5, d2223 + d2232);
		m.setElement(2, 3, d3312 + d3321);
		m.setElement(2, 4, d3313 + d3331);
		m.setElement(2, 5, d3323 + d3332);
		m.setElement(3, 0, (d1211 + d2111) / 2.0);
		m.setElement(3, 1, (d1222 + d2122) / 2.0);
		m.setElement(3, 2, (d1233 + d2133) / 2.0);
		m.setElement(4, 0, (d1311 + d3111) / 2.0);
		m.setElement(4, 1, (d1322 + d3122) / 2.0);
		m.setElement(4, 2, (d1333 + d3133) / 2.0);
		m.setElement(5, 0, (d2311 + d3211) / 2.0);
		m.setElement(5, 1, (d2322 + d3222) / 2.0);
		m.setElement(5, 2, (d2333 + d3233) / 2.0);
		m.setElement(3, 3, (d1212 + d1221 + d2112 + d2121) / 2.0);
		m.setElement(3, 4, (d1213 + d1231 + d2113 + d2131) / 2.0);
		m.setElement(3, 5, (d1223 + d1232 + d2123 + d2132) / 2.0);
		m.setElement(4, 3, (d1312 + d1321 + d3112 + d3121) / 2.0);
		m.setElement(4, 4, (d1313 + d1331 + d3113 + d3131) / 2.0);
		m.setElement(4, 5, (d1323 + d1332 + d3123 + d3132) / 2.0);
		m.setElement(5, 3, (d2312 + d2321 + d3212 + d3221) / 2.0);
		m.setElement(5, 4, (d2313 + d2331 + d3213 + d3231) / 2.0);
		m.setElement(5, 5, (d2323 + d2332 + d3223 + d3232) / 2.0);
		
		IMatrix mt = new IMatrix(6, 6);
		mt.transpose(m);
		m.add(mt);
		m.scale(0.5);
		
		return m;
		
	}
	
	
	/** {@inheritDoc} */
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof PlaneStrain 
			|| am instanceof PlaneStress
			|| am instanceof Line_1D
			|| am instanceof Line_2D
			|| am instanceof Line_3D
			|| am instanceof Solid 
			|| am instanceof Axisymmetric) {
			return true;
		}
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public HashMap<String, Double> getDegenerationValues() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public void setDegenerationValues(String key, double d) {
		// TODO Auto-generated method stub
		
	}
	
}
