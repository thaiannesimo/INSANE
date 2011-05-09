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
package br.ufmg.dees.insane.model.postp.iDiagrams;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.PointValueArray;
import br.ufmg.dees.insane.util.pointValues.PointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;
import br.ufmg.dees.insane.util.scalarFunction.Increment;

/**
 * 
 * @author Samuel Silva Penna & Roque Pitangueira.
 * @since 18/06/2010
 */
public class IDiagrams implements Serializable {

	private static final long serialVersionUID = 1L;

	private String[] forceLabels;
	private StringPointValues displacementLabels;
	private IVector globalDisp;
	private IMatrix t;

	private String analysisModel = "";

	/**
	 * The default constructor.
	 */
	public IDiagrams() {

	}

//	/**
//	 * Returns this FrameElement's displacement Diagrams.
//	 * @param forceDiagrams The force diagrams
//	 * @return This FrameElement's displacement Diagrams.
//	 */
//	public HashMap<String, ArrayList<IPoint3d>> getDisplacementDiagrams(HashMap<String, ArrayList<IPoint3d>> forceDiagrams) {
//		// String[] forceLabels = this.getAnalysisModel().getDualInternalVariablesLabels();
//		int numberOfForces = forceLabels.length;
//		// StringPointValues displacementLabels = this.getAnalysisModel().getDOFLabels();
//		int numberOfDisplacements = displacementLabels.getSize();
//
//		// calculates the local displacements
//		// IVector globalDisp = this.getCartesianNodalDisplacementsVector();
//		// IMatrix t = this.getAnalysisModel().getTransformationMatrix(null, this.getCartesianNodalCoordsMatrix());
//		IVector localDisp = new IVector(t.getNumRow());
//		localDisp.mul(t, globalDisp);
//
//		HashMap<String, ArrayList<IPoint3d>> dispDiagrams = new HashMap<String, ArrayList<IPoint3d>>();
//		if (this.getAnalysisModel().equals("PlaneTruss")) {
//			double l = this.getPropertiesArray()[0];
//			dispDiagrams.put(displacementLabels.getStringPointValue(0), new ArrayList<IPoint3d>());
//			dispDiagrams.get(displacementLabels.getStringPointValue(0)).add(new IPoint3d(0.0, localDisp.getElement(0), 0.0));
//			dispDiagrams.get(displacementLabels.getStringPointValue(0)).add(new IPoint3d(l, localDisp.getElement(2), 0.0));
//
//			dispDiagrams.put(displacementLabels.getStringPointValue(1), new ArrayList<IPoint3d>());
//			dispDiagrams.get(displacementLabels.getStringPointValue(1)).add(new IPoint3d(0.0, localDisp.getElement(1), 0.0));
//			dispDiagrams.get(displacementLabels.getStringPointValue(1)).add(new IPoint3d(l, localDisp.getElement(3), 0.0));
//
//		} else if (this.getAnalysisModel().equals("SpaceTruss")) {
//			double l = this.getPropertiesArray()[0];
//			dispDiagrams.put(displacementLabels.getStringPointValue(0), new ArrayList<IPoint3d>());
//			dispDiagrams.get(displacementLabels.getStringPointValue(0)).add(new IPoint3d(0.0, localDisp.getElement(0), 0.0));
//			dispDiagrams.get(displacementLabels.getStringPointValue(0)).add(new IPoint3d(l, localDisp.getElement(3), 0.0));
//
//			dispDiagrams.put(displacementLabels.getStringPointValue(1), new ArrayList<IPoint3d>());
//			dispDiagrams.get(displacementLabels.getStringPointValue(1)).add(new IPoint3d(0.0, localDisp.getElement(1), 0.0));
//			dispDiagrams.get(displacementLabels.getStringPointValue(1)).add(new IPoint3d(l, localDisp.getElement(4), 0.0));
//
//			dispDiagrams.put(displacementLabels.getStringPointValue(2), new ArrayList<IPoint3d>());
//			dispDiagrams.get(displacementLabels.getStringPointValue(2)).add(new IPoint3d(0.0, localDisp.getElement(2), 0.0));
//			dispDiagrams.get(displacementLabels.getStringPointValue(2)).add(new IPoint3d(l, localDisp.getElement(5), 0.0));
//
//		} else {
//
//			// initializes displacements at section B as the initial node
//			// displacements
//			PointValues displacementsB = new DoublePointValues();
//			for (int i = 0; i < numberOfDisplacements; i++) {
//				displacementsB.addPointValue(localDisp.getElement(i));
//			}
//
//			// Initializing the output map
//
//			for (int i = 0; i < numberOfDisplacements; i++) {
//				dispDiagrams.put(displacementLabels.getStringPointValue(i), new ArrayList<IPoint3d>());
//				IPoint3d pt = new IPoint3d(0.0, displacementsB.getDoublePointValue(i), 0.0);
//				dispDiagrams.get(displacementLabels.getStringPointValue(i)).add(pt);
//			}
//
//			// calculates the displacements at section B, given the forces at A and
//			// B and the displacements at A
//			for (int i = 0; i < forceDiagrams.get(forceLabels[0]).size() - 1; i++) {
//				PointValues forcesA = new DoublePointValues();
//				PointValues forcesB = new DoublePointValues();
//				PointValues displacementsA = displacementsB;
//				for (int j = 0; j < numberOfForces; j++) {
//					ArrayList<IPoint3d> force = forceDiagrams.get(forceLabels[j]);
//					forcesA.addPointValue(force.get(i).getY());
//					forcesA.setPoint(force.get(i));
//					forcesB.addPointValue(force.get(i + 1).getY());
//					forcesB.setPoint(force.get(i + 1));
//				}
//				double dX = forcesB.getPoint().getX() - forcesA.getPoint().getX();
//				displacementsB = this.getLocalSectionDisplacements(dX, forcesA, forcesB, localDisp, displacementsA, this.getPropertiesArray());
//
//				// put the displacements into the map
//				for (int k = 0; k < displacementsB.getSize(); k++) {
//					IPoint3d pt = new IPoint3d(forcesB.getPoint().getX(), displacementsB.getDoublePointValue(k), 0.0);
//					dispDiagrams.get(displacementLabels.getStringPointValue(k)).add(pt);
//				}
//			}
//		}
//
//		return dispDiagrams;
//	}
//
//	/**
//	 * Returns this FrameElement's Force Diagrams.
//	 * @param inc The precision of the diagram related to the bar length (in percent)
//	 * @return This FrameElement's Force Diagrams.
//	 */
//	@SuppressWarnings("unchecked")
//	public HashMap<String, ArrayList<IPoint3d>> getForceDiagrams(double inc) {
//
//		// get the element nodal internal forces
//		IVector initialForces;
//		try {
//			initialForces = ((Frame) this.getProblemDriver()).getLocalF(this);
//		} catch (Exception e) {
//			e.printStackTrace();
//			return null;
//		}
//
//		// get all point forces of this element
//		ArrayList<PointValues> pointForces = new ArrayList<PointValues>();
//		if (this.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE)) {
//			PointLoad elmPF;
//			ListIterator<PointLoad> pfs = ((ArrayList<PointLoad>) this.getElementValues().get(Element.POINT_DUAL_VARIABLE)).listIterator();
//			while (pfs.hasNext()) {
//				elmPF = pfs.next();
//				PointValues force = elmPF.getLoads();
//				IPoint3d pt = new IPoint3d();
//				pt.setX(elmPF.getCoord().getX());
//				force.setPoint(pt);
//				pointForces.add(force);
//			}
//		}
//
//		// get all line forces in this element
//		ArrayList<PointValueArray> lineForces = new ArrayList<PointValueArray>();
//		if (this.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
//			ListIterator<ElementLoad> bfs = ((ArrayList) this.getElementValues().get(Element.LINE_DUAL_VARIABLE)).listIterator();
//			while (bfs.hasNext()) {
//				ElementLoad bf = bfs.next();
//				PointValueArray load = new PointValueArray();
//
//				PointValues pf1 = bf.getPointLoadsList().get(0).getLoads();
//				pf1.setPoint(bf.getPointLoadsList().get(0).getCoord());
//				load.getPointValuesArray().add(pf1);
//
//				PointValues pf2 = bf.getPointLoadsList().get(1).getLoads();
//				pf2.setPoint(bf.getPointLoadsList().get(1).getCoord());
//				load.getPointValuesArray().add(pf2);
//
//				lineForces.add(load);
//			}
//		}
//
//		// Initializing the map
//		HashMap<String, ArrayList<IPoint3d>> diagrams = new HashMap<String, ArrayList<IPoint3d>>();
//		String[] labels = this.getAnalysisModel().getDualInternalVariablesLabels();
//		for (int i = 0; i < labels.length; i++) {
//			diagrams.put(labels[i], new ArrayList<IPoint3d>());
//		}
//
//		// calculates the number of sections
//		double l = this.getLength();
//		double dX = inc * l;
//		int nPoints = (int) (l / dX) + 1;
//
//		// calculates the forces for all sections
//		double x = 0.0;
//		for (int i = 0; i < nPoints; i++) {
//			// calculates the forces at section x
//			IVector forces = this.getLocalSectionForces(x, initialForces, pointForces, lineForces);
//			// puts the forces at section x into the map according with the
//			// label
//			for (int j = 0; j < forces.getSize(); j++) {
//				IPoint3d pt = new IPoint3d(x, forces.getElement(j), 0.0);
//				diagrams.get(labels[j]).add(pt);
//			}
//			x += dX;
//		}
//
//		return diagrams;
//	}
//
//	/**
//	 * Returns an array with this FrameElement's properties.
//	 * @return An array with this FrameElement's properties
//	 */
//	public double[] getPropertiesArray() {
//		double[] prop = new double[13];
//		prop[0] = this.getLength();
//		prop[1] = this.getElasticity();
//		prop[2] = this.getShearModulus();
//		prop[3] = this.getThermalCoefficient();
//		prop[4] = this.getIx();
//		prop[5] = this.getIy();
//		prop[6] = this.getIz();
//		prop[7] = this.getArea();
//		prop[8] = this.getHeight();
//		prop[9] = this.getFormFactorY();
//		prop[10] = this.getFormFactorZ();
//		prop[11] = this.getDensity();
//		prop[12] = this.getDampingFactor();
//		return prop;
//	}

	/**
	 * Returns the forces in a cross section of a bar, accordingly to this AnalysisModel type.
	 * @param x The position of the section, in local coordinate system.
	 * @param ifs The forces at the ends of the bar.
	 * @param pfs The point forces in the bar.
	 * @param lfs The line (only linear) forces in the bar.
	 * @return The forces in a cross section of a bar, accordingly to this AnalysisModel type.
	 */
	public IVector getLocalSectionForces(double x, IVector ifs, ArrayList<PointValues> pfs, ArrayList<PointValueArray> lfs) {
		throw new UnsupportedOperationException("Operation not supported");
	}

	/**
	 * Returns the displacements at a section B of a bar, given the data at section A.
	 * @param dX The distance between the two sections.
	 * @param fA The forces at section A.
	 * @param fB The forces at section B.
	 * @param dN The displacements of the nodes
	 * @param dA The displacements at section A.
	 * @param ps The geometric and material properties of the bar
	 * @return The displacements at a section B of a bar, given the data at section A.
	 */
	public PointValues getLocalSectionDisplacements(double dX, PointValues fA, PointValues fB, IVector dN, PointValues dA, double[] ps) {
		throw new UnsupportedOperationException("Operation not supported");
	}

	/**
	 * Returns a list of points in it's final position.
	 * @param displacementDiagrams The displacements of a set of points.
	 * @return A list of points in it's final position.
	 */
	public Increment getDeformedShape(HashMap<String, ArrayList<IPoint3d>> displacementDiagrams) {
		throw new UnsupportedOperationException("Operation not supported");
	}

	/**
	 * @return the analysisModel
	 */
	public String getAnalysisModel() {
		return analysisModel;
	}

	/**
	 * @param analysisModel the analysisModel to set
	 */
	public void setAnalysisModel(String analysisModel) {
		this.analysisModel = analysisModel;
	}

} // end of this class
