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
package br.ufmg.dees.insane.parser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Set;

import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.FrameElement;
import br.ufmg.dees.insane.model.femModel.load.FEMLoading;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.problemDriver.Frame;
import br.ufmg.dees.insane.model.femModel.shape.L3;
import br.ufmg.dees.insane.model.femModel.shape.L4;
import br.ufmg.dees.insane.model.femModel.shape.Q8QP1;
import br.ufmg.dees.insane.model.femModel.shape.Q8QP2;
import br.ufmg.dees.insane.model.femModel.shape.Q8QPC;
import br.ufmg.dees.insane.model.femModel.shape.Q9;
import br.ufmg.dees.insane.model.femModel.shape.Q9H;
import br.ufmg.dees.insane.model.femModel.shape.RMCIQ9;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.model.femModel.shape.T10;
import br.ufmg.dees.insane.model.femModel.shape.T6QP;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldBoundary;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldGeoPostpModel;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldPatch;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldPointModel;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.CrackTip;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.EnrichmentItem;
import br.ufmg.dees.insane.model.xfemModel.geometryEntity.PiecewiseLinear;
import br.ufmg.dees.insane.model.xfemModel.xfemElement.XFEMElement;
import br.ufmg.dees.insane.model.xfemModel.xfemElementNode.XFEMElementNode;
import br.ufmg.dees.insane.parser.parserValues.ParserElementAreaValue;
import br.ufmg.dees.insane.parser.parserValues.ParserElementLineValue;
import br.ufmg.dees.insane.parser.parserValues.ParserElementPontualValue;
import br.ufmg.dees.insane.parser.parserValues.ParserElementVolumeValue;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.plotModel.ISequence;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.PointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;
import br.ufmg.dees.insane.util.scalarFunction.IValue;
import br.ufmg.dees.insane.util.scalarFunction.Increment;
import br.ufmg.dees.insane.util.xfem.Segment;

/**
 * This class fill a PostpModel from a FemModel.
 * 
 * @author Samuel Silva Penna, Flavio Fonseca
 * @since 16/06/2006, last modified September 2007
 */
public class NodalFemToGeoPostpModel implements ParserPostpModel {

	// observer of the FemModel...
	// is observed by parserHalfEdge...

	private FemModel fem;
	private Solution solution;
	private OldGeoPostpModel geoPostpModel;
	private double loadFactor = 0.0;
	private ParserState parserState;

	/**
	 * The constructor Constructs a PostpModel from a FemModel.
	 * 
	 * @param fem The fem model to be passed as parameter
	 * @param solution solution.
	 * @param parserState The parser state to be passed as parameter
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
	 *         execution when runned by web Service - substitution of
	 *         system.exit)
	 */
	public NodalFemToGeoPostpModel(FemModel fem, Solution solution, ParserState parserState) throws Exception {
		this.fem = fem;
		this.parserState = parserState;
		this.solution = solution;
		this.fem.initKeys();
		this.fillPostpModel();
	}

	/**
	 * The constructor Constructs a PostpModel from a FemModel.
	 * 
	 * @param fem The fem model to be passed as parameter
	 * @param solution The solution
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
	 *         execution when runned by web Service - substitution of
	 *         system.exit)
	 */
	public NodalFemToGeoPostpModel(FemModel fem, Solution solution) throws Exception {
		this.fem = fem;
		this.fem.initKeys();
		this.solution = solution;
		this.fillPostpModel();
	}

	/** {@inheritDoc} */
	public void fillPostpModel() throws Exception {
		ArrayList<OldPointModel> points = fillPointsModel();
		ArrayList<OldPatch> patches = new ArrayList<OldPatch>();
		ArrayList<OldBoundary> boundaries = new ArrayList<OldBoundary>();
		ArrayList<Element> elements = this.fem.getElementsList();
		OldPatch patch;
		OldPointModel pointModel;
		String[] patchLabels;
		// Setting the nodal values into a PointModel
		// covering the element list
		for (int i = 0; i < elements.size(); i++) {
			Element element = elements.get(i);
			Shape shape = this.fem.getElementsList().get(i).getShape();
			// HashMap<String, Object> patchValues = new HashMap<String,
			// Object>();

			// This if test the shape of element. The shapes Q9, Q9h, T10 has
			// diferent treat
			if (shape instanceof Q9 || shape instanceof Q9H || shape instanceof RMCIQ9 || shape instanceof T10) {
				patchLabels = new String[element.getIncidence().size() - 1];
				for (int m = 0; m < element.getIncidence().size() - 1; m++) {
					patchLabels[m] = element.getNode(m).getNode().getLabel();
				}
			} else if (shape instanceof L3) {
				patchLabels = new String[2 * element.getIncidence().size() - 1];
				patchLabels[0] = element.getNode(0).getNode().getLabel();
				patchLabels[1] = element.getNode(1).getNode().getLabel();
				patchLabels[2] = element.getNode(2).getNode().getLabel();
				patchLabels[3] = element.getNode(1).getNode().getLabel();
				patchLabels[4] = element.getNode(0).getNode().getLabel();
			} else if (shape instanceof L4) {
				patchLabels = new String[2 * element.getIncidence().size() - 1];
				patchLabels[0] = element.getNode(0).getNode().getLabel();
				patchLabels[1] = element.getNode(1).getNode().getLabel();
				patchLabels[2] = element.getNode(2).getNode().getLabel();
				patchLabels[3] = element.getNode(3).getNode().getLabel();
				patchLabels[4] = element.getNode(2).getNode().getLabel();
				patchLabels[5] = element.getNode(1).getNode().getLabel();
				patchLabels[6] = element.getNode(0).getNode().getLabel();
			} else {
				patchLabels = new String[element.getIncidence().size()];
				for (int m = 0; m < element.getIncidence().size(); m++) {
					patchLabels[m] = element.getNode(m).getNode().getLabel();
				}
			}

			patch = new OldPatch(patchLabels);
			patch.setLabel((element).getLabel());

			for (int j = 0; j < element.getIncidence().size(); j++) {
				ElementNode node = element.getNode(j);
				Node n = node.getNode();
				pointModel = returnPointModel(n.getLabel(), points);
				StringPointValues doflabels = (StringPointValues) n.getNodeValues(Node.DOF_LABELS);
				if (doflabels != null) {
					// values respective to internal variable and dual variable
					IVector intvar = new IVector(0);
					IVector dualIntvar = new IVector(0);
					IVector intvarExtra = new IVector(0);
					IVector dualIntvarExtra = new IVector(0);

					if (parserState.isInternalVariableOn()) {
						intvar = new IVector(element.getAnalysisModel().getInternalVariablesLabels().length);
						element.getNodalPointInternalVariables().getColumn(j, intvar);
					}
					if (parserState.isInternalDualVariableOn()) {
						dualIntvar = new IVector(element.getAnalysisModel().getDualInternalVariablesLabels().length);
						element.getNodalPointDualInternalVariables().getColumn(j, dualIntvar);
					}
					if (parserState.isExtrapolatedInternalVariableOn()) {
						intvarExtra = new IVector(element.getAnalysisModel().getInternalVariablesLabels().length);
						element.getExtrapolatedNodalPointInternalVariables().getColumn(j, intvarExtra);
					}
					if (parserState.isExtrapolatedInternalDualVariableOn()) {
						dualIntvarExtra = new IVector(element.getAnalysisModel().getDualInternalVariablesLabels().length);
						element.getExtrapolatedNodalPointDualInternalVariables().getColumn(j, dualIntvarExtra);
					}

					for (int m = 0; m < element.getAnalysisModel().getInternalVariablesLabels().length; m++) {

						// The shapes Q8QP2, Q8QPC e T6QP presents singularity
						// in the internal variable compute method
						// and must not to be calculated.
						if (!(element instanceof FrameElement)) {
							if (!(shape instanceof Q8QP1)) {
								if (!(shape instanceof Q8QP2)) {
									if (!(shape instanceof Q8QPC)) {
										if (!(shape instanceof T6QP)) {
											if (parserState.isInternalVariableOn()) {
												String keyS = element.getAnalysisModel().getInternalVariablesLabels()[m];
												if (pointModel.getValues().containsKey(keyS)) {
													Integer cont = ((Integer) pointModel.getCont(keyS) + 1);
													pointModel.putCont(keyS, cont);
													double value = ((Double) pointModel.getValue(keyS) + intvar.getElement(m));
													pointModel.putValue(keyS, value);
												} else {
													Integer cont = 1;
													pointModel.putCont(keyS, cont);
													double value = intvar.getElement(m);
													pointModel.putValue(keyS, value);
												}
												patch.setValue(keyS, element.getNodalPointInternalVariables().getRow(m));
											}

											if (parserState.isInternalDualVariableOn()) {
												String keyT = element.getAnalysisModel().getDualInternalVariablesLabels()[m];
												if (pointModel.getValues().containsKey(keyT)) {
													Integer cont = ((Integer) pointModel.getCont(keyT) + 1);
													pointModel.putCont(keyT, cont);
													double value = ((Double) pointModel.getValue(keyT) + dualIntvar.getElement(m));
													pointModel.putValue(keyT, value);
												} else {
													Integer cont = 1;
													pointModel.putCont(keyT, cont);

													double value = dualIntvar.getElement(m);
													pointModel.putValue(keyT, value);
												}
												patch.setValue(keyT, element.getNodalPointDualInternalVariables().getRow(m));
											}
										}
									}
								}
							}
						}

						if (parserState.isExtrapolatedInternalVariableOn()) {
							String keySE = (element).getAnalysisModel().getInternalVariablesLabels()[m] + "-Extrapolated";
							if (pointModel.getValues().containsKey(keySE)) {
								Integer cont = ((Integer) pointModel.getCont(keySE) + 1);
								pointModel.putCont(keySE, cont);
								double value = ((Double) pointModel.getValue(keySE) + intvarExtra.getElement(m));
								pointModel.putValue(keySE, value);
							} else {
								Integer cont = 1;
								pointModel.putCont(keySE, cont);
								double value = intvarExtra.getElement(m);
								pointModel.putValue(keySE, value);
							}
							patch.setValue(keySE, (element).getExtrapolatedNodalPointInternalVariables().getRow(m));
						}

						if (parserState.isExtrapolatedInternalDualVariableOn()) {
							String keyTE = (element).getAnalysisModel().getDualInternalVariablesLabels()[m] + "-Extrapolated";
							if (pointModel.getValues().containsKey(keyTE)) {
								Integer cont = ((Integer) pointModel.getCont(keyTE) + 1);
								pointModel.putCont(keyTE, cont);
								double value = ((Double) pointModel.getValue(keyTE) + dualIntvarExtra.getElement(m));
								pointModel.putValue(keyTE, value);
							} else {
								Integer cont = 1;
								pointModel.putCont(keyTE, cont);
								double value = dualIntvarExtra.getElement(m);
								pointModel.putValue(keyTE, value);
							}

							patch.setValue(keyTE, (element).getExtrapolatedNodalPointDualInternalVariables().getRow(m));
						}

					} // end of internal variables values
				}

				// Percorre os elementNodes e toma os dados de predisplacements,
				// tempChange, liberations...
				// e preeche as listas de pointMode e patches
				Set<String> keys = node.getElementNodeValues().keySet();
				Iterator<String> kItr = keys.iterator();
				doflabels = (StringPointValues) n.getNodeValues(Node.DOF_LABELS);
				if (doflabels != null) {
					while (kItr.hasNext()) {
						String key = kItr.next();
						PointValues pv = node.getElementNodeValues(key);
						// fill the degrees of freedom of this model
						for (int k = 0; k < doflabels.getSize(); k++) {
							if (!key.equals(ElementNode.DOF_LABELS)) {
								if (ElementNode.getNodeLabels(key) != null) {
									pointModel.putValue(Node.getNodeLabels(key) + "-" + doflabels.getStringPointValue(k), pv.getPointValue(k));
									patch.setValue(Node.getNodeLabels(key) + "-" + doflabels.getStringPointValue(k), pv.getPointValue(k));
								} else {
									pointModel.putValue(key + "-" + doflabels.getStringPointValue(k), pv.getPointValue(k));
									patch.setValue(key + "-" + doflabels.getStringPointValue(k), pv.getPointValue(k));
								}
							}
						}
					}
				}
			}

			if (element instanceof FrameElement) {

				if (solution instanceof SteadyState) {
					// Computing the diagrams and deformed shape in local
					// coordinates.
					HashMap<String, ArrayList<IPoint3d>> forceDiagrams = ((FrameElement) element).getForceDiagrams(0.0005);
					HashMap<String, ArrayList<IPoint3d>> displacementsDiagram = ((FrameElement) element).getDisplacementDiagrams(forceDiagrams);
					Increment deformed = ((FrameElement) element).getDeformedShape(displacementsDiagram);
					double max;
					double min;
					// Sets the diagrams in the face map.
					for (int l = 0; l < forceDiagrams.size(); l++) {
						// Transforming the diagram to global coordinates
						// and finding min and max values
						// This first is the force diagrams
						String key = (String) (forceDiagrams.keySet().toArray()[l]);
						ArrayList<IPoint3d> globalForceDiagram = new ArrayList<IPoint3d>();
						max = (forceDiagrams.get(key).get(0)).getY();
						min = (forceDiagrams.get(key).get(0)).getY();
						Iterator<IPoint3d> it = forceDiagrams.get(key).iterator();
						while (it.hasNext()) {
							IPoint3d pt = ((IPoint3d) it.next());
							if (pt.getY() >= max) {
								max = pt.getY();
							}
							if (pt.getY() <= min) {
								min = pt.getY();
							}
							globalForceDiagram.add(pt);
						}
						ISequence diagram = new ISequence(key, globalForceDiagram, null, null);
						diagram.setMax(max);
						diagram.setMin(min);
						patch.setValue("DIAGRAM_" + key, diagram);

						// Transforming the diagram to global coordinates
						// and finding min and max values
						// This second is the displacemet diagrams
						key = (String) (displacementsDiagram.keySet().toArray()[l]);
						ArrayList<IPoint3d> globalDisplacementDiagram = new ArrayList<IPoint3d>();
						max = (displacementsDiagram.get(key).get(0)).getY();
						min = (displacementsDiagram.get(key).get(0)).getY();
						it = displacementsDiagram.get(key).iterator();
						while (it.hasNext()) {
							IPoint3d pt = ((IPoint3d) it.next());
							if (pt.getY() >= max) {
								max = Math.abs(pt.getY());
							}
							if (pt.getY() <= min) {
								min = pt.getY();
							}
							globalDisplacementDiagram.add(pt);
						}
						diagram = new ISequence(key, globalDisplacementDiagram, null, null);
						diagram.setMax(max);
						diagram.setMin(min);
						patch.setValue("DIAGRAM_" + key, diagram);

					}

					// Setting deformed shape
					patch.setValue("DeformedShape", deformed);
					patch.setValue("LOCAL_INC", 0.0005);
					patch.setValue("DEGENERATION", element.getDegenerations().get(0).getOriginalLabel());

					// get the element nodal internal forces
					IVector initialForces = ((Frame) element.getProblemDriver()).getLocalF(element);
					String[] keys = element.getAnalysisModel().getDualInternalVariablesLabels();
					for (int j = 0; j < keys.length; j++) {
						patch.setValue(keys[j] + "-i", initialForces.getElement(j));
						patch.setValue(keys[j] + "-f", initialForces.getElement(j + keys.length));
					}

				}

				// the rotation matrix in this case is the rotation matrix of
				// this element.
				IPoint3d point1 = ((Node) element.getIncidence().get(0)).getPoint();
				IPoint3d point2 = ((Node) element.getIncidence().get(1)).getPoint();
				IMatrix cn = new IMatrix(3, 3);
				cn.setElement(0, 0, point1.getX());
				cn.setElement(0, 1, point1.getY());
				cn.setElement(0, 2, point1.getZ());
				cn.setElement(1, 0, point2.getX());
				cn.setElement(1, 1, point2.getY());
				cn.setElement(1, 2, point2.getZ());
				patch.setValue("RotationMatrix", element.getAnalysisModel().getRotationMatrix(null, cn));
				patch.setValue("Angles", element.getAnalysisModel().getSpaceAngles(null, cn));
			} else {
				// the rotation matrix in this case is the identity matrix.
				IMatrix rotMatrix = new IMatrix(3, 3);
				rotMatrix.setIdentity();
				patch.setValue("RotationMatrix", rotMatrix);
				patch.setValue("Angles", element.getAnalysisModel().getSpaceAngles(null, null));
			}

			if (element instanceof XFEMElement) {
				List<EnrichmentItem> listOfEnrItems = ((XFEMElement) element).getEnrichmentItemList();
				CrackTip cTip = null;
				if (listOfEnrItems != null && !listOfEnrItems.isEmpty()) {
					ListIterator<EnrichmentItem> listOfEnrItemsIterator = listOfEnrItems.listIterator();
					while (listOfEnrItemsIterator.hasNext()) {
						EnrichmentItem enrItem = listOfEnrItemsIterator.next();
						if (enrItem instanceof CrackTip) {
							cTip = (CrackTip) enrItem;
						}
					}
				}

				IPoint3d crackFirstPoint = ((XFEMElement) element).getMyCrackFirstPoint();
				IPoint3d crackSecondPoint = ((XFEMElement) element).getMyCrackSecondPoint();
				if (crackFirstPoint != null && cTip != null) {
					if (crackSecondPoint == null) {
						int counter = 0;
						int index = -1;
						boolean found = false;
						ListIterator<XFEMElement> interactedElms = cTip.getInteractedElements().listIterator();
						while (interactedElms.hasNext() && !found) {
							XFEMElement interactedElm = interactedElms.next();
							if (element.getLabel().toString().equals(interactedElm.getLabel().toString())) {
								index = counter;
								found = true;
							}
							counter++;
						}
						if (((PiecewiseLinear) cTip.getMyCrackInterior().getMyGeometry()).getSegmentList().size() == 1 && index == 0) {
							Segment seg = ((PiecewiseLinear) cTip.getMyCrackInterior().getMyGeometry()).getSegmentList().get(index);
							crackSecondPoint = seg.getSecondPoint();
						} else if (((PiecewiseLinear) cTip.getMyCrackInterior().getMyGeometry()).getSegmentList().size() > 1 && index >= 0) {
							Segment seg = ((PiecewiseLinear) cTip.getMyCrackInterior().getMyGeometry()).getSegmentList().get(index + 1);
							crackSecondPoint = seg.getSecondPoint();
						}
					}
					IPoint3d[] globalCrackPoints = new IPoint3d[2];
					globalCrackPoints[0] = crackFirstPoint;
					globalCrackPoints[1] = crackSecondPoint;
					patch.setValue("GlobalCrackPoints", globalCrackPoints);
				}
			}

			ArrayList<String> incidence = new ArrayList<String>();
			for (int j = 0; j < (element).getIncidence().size(); j++) {
				incidence.add((element).getNode(j).getLabel());
			}
			patch.setValue("Incidence", incidence);

			if (element.getDegenerations().get(0) instanceof PrescribedDegeneration) {
				double t = 0.0;
				if (element.getDegenerations().get(0).getDegenerationValues().containsKey(Degeneration.THICKNESS)) {
					t = (Double) element.getDegenerations().get(0).getDegenerationValues().get(Degeneration.THICKNESS);
					patch.setValue("Thickness", t);
				}
			}

			patch.setValue("Material", element.getDegenerations().get(0).getMaterial().getLabel());
			patches.add(patch);
		} // end of filling patches elements

		fillLoadCases(this.fem, patches);

		ArrayList<OldPointModel> newPoints = setPointModel(points);
		this.geoPostpModel = new OldGeoPostpModel(newPoints, patches, boundaries);
		this.geoPostpModel.setLabel("NodalGeoPostp");
	} // end of this method

	/**
	 * The method checks if an ArrayList of Strings contains a key passed as
	 * paramenter.
	 * 
	 * @param key The key.
	 * @param keysList The ArrayList.
	 * @return true or false.
	 */
	private boolean containsKey(String key, ArrayList<String> keysList) {
		for (int i = 0; i < keysList.size(); i++) {
			if (key.equals(keysList.get(i))) {
				return true;
			}
		}
		return false;
	}

	/**
	 * The method fill patch all loading data from fem model.
	 * 
	 * @param fem The fem model used to get loading information.
	 * @param patches The patch to be set.
	 * @return The patch model List with loading data.
	 */
	private ArrayList<OldPatch> fillLoadCases(FemModel fem, ArrayList<OldPatch> patches) {
		LoadCombination loadComb = fem.getLoadCombination(fem.getCurrentLoadCombination());

		ArrayList<String> elmPointLodasKey = new ArrayList<String>();
		ArrayList<String> elmLineLodasKey = new ArrayList<String>();
		ArrayList<String> elmAreaLodasKey = new ArrayList<String>();
		ArrayList<String> elmVolumeLodasKey = new ArrayList<String>();

		for (int i = 0; i < loadComb.getNumberOfLoadCases(); i++) {
			LoadCase loadCase = loadComb.getLoadCasesList().get(i);

			String loadCaseLabel = loadCase.getLabel();
			FEMLoading loading = this.getFem().getLoading(loadCaseLabel);

			OldPatch patch = new OldPatch();
			// Fill the elements point dual variable
			for (int j = 0; j < loading.getElmPointLoads().keySet().size(); j++) {
				Element element = ((Element) loading.getElmPointLoads().keySet().toArray()[j]);
				patch = getPatch(element.getLabel(), patches);

				if (element.getElementValues().containsKey(Element.POINT_DUAL_VARIABLE)) {
					ParserElementPontualValue parserElementPontualValue = new ParserElementPontualValue(loading.getElmPointLoad(element));
					// parserElementPontualValue.setDoflabels((StringPointValues)
					// element.getIncidence().get(0).getNodeValues(Node.DOF_LABELS));
					parserElementPontualValue.setDoflabels(element.getIncidence().get(0).getDofLables());
					parserElementPontualValue.setRotation(getRotationMatrixToGlobal(element));
					parserElementPontualValue.setTranslation(getTranslationMatrix(element));
					ArrayList<IValue> values = parserElementPontualValue.computeValues();
					if (!containsKey(Element.POINT_DUAL_VARIABLE + "-" + loadCaseLabel, elmPointLodasKey)) {
						elmPointLodasKey.add((Element.POINT_DUAL_VARIABLE + "-" + loadCaseLabel));
					}
					patch.setValue((Element.POINT_DUAL_VARIABLE + "-" + loadCaseLabel), values);
				}
				patch.setValue((Element.POINT_DUAL_VARIABLE + "-Keys"), elmPointLodasKey);
			}

			// Fill the elements line dual variable
			for (int j = 0; j < loading.getElmLineLoads().keySet().size(); j++) {
				Element element = ((Element) loading.getElmLineLoads().keySet().toArray()[j]);
				patch = getPatch(element.getLabel(), patches);

				if (element.getElementValues().containsKey(Element.LINE_DUAL_VARIABLE)) {
					ParserElementLineValue parserElementLineValue = new ParserElementLineValue(loading.getElmLineLoad(element));
					// parserElementLineValue.setDoflabels((StringPointValues)
					// element.getIncidence().get(0).getNodeValues(Node.DOF_LABELS));
					parserElementLineValue.setDoflabels(element.getIncidence().get(0).getDofLables());
					parserElementLineValue.setRotation(getRotationMatrixToGlobal(element));
					parserElementLineValue.setTranslation(getTranslationMatrix(element));
					ArrayList<IValue> values = parserElementLineValue.computeValues();
					if (!containsKey(Element.LINE_DUAL_VARIABLE + "-" + loadCaseLabel, elmLineLodasKey)) {
						elmLineLodasKey.add((Element.LINE_DUAL_VARIABLE + "-" + loadCaseLabel));
					}
					patch.setValue((Element.LINE_DUAL_VARIABLE + "-" + loadCaseLabel), values);
				}
				patch.setValue((Element.LINE_DUAL_VARIABLE + "-Keys"), elmLineLodasKey);
			}

			// Fill the elements area dual variable
			for (int j = 0; j < loading.getElmAreaLoads().keySet().size(); j++) {
				Element element = ((Element) loading.getElmAreaLoads().keySet().toArray()[j]);
				patch = getPatch(element.getLabel(), patches);

				if (element.getElementValues().containsKey(Element.AREA_DUAL_VARIABLE)) {
					ParserElementAreaValue parserElementAreaValue = new ParserElementAreaValue(loading.getElmAreaLoad(element));
					// parserElementAreaValue.setDoflabels((StringPointValues)
					// element.getIncidence().get(0).getNodeValues(Node.DOF_LABELS));
					parserElementAreaValue.setDoflabels(element.getIncidence().get(0).getDofLables());
					parserElementAreaValue.setRotation(getRotationMatrixToGlobal(element));
					parserElementAreaValue.setTranslation(getTranslationMatrix(element));
					ArrayList<IValue> values = parserElementAreaValue.computeValues();
					if (!containsKey(Element.AREA_DUAL_VARIABLE + "-" + loadCaseLabel, elmAreaLodasKey)) {
						elmAreaLodasKey.add((Element.AREA_DUAL_VARIABLE + "-" + loadCaseLabel));
					}
					patch.setValue((Element.AREA_DUAL_VARIABLE + "-" + loadCaseLabel), values);
				}
				patch.setValue((Element.AREA_DUAL_VARIABLE + "-Keys"), elmAreaLodasKey);
			}

			// Fill the elements volume dual variable
			for (int j = 0; j < loading.getElmVolumeLoads().keySet().size(); j++) {
				Element element = ((Element) loading.getElmVolumeLoads().keySet().toArray()[j]);
				patch = getPatch(element.getLabel(), patches);

				if (element.getElementValues().containsKey(Element.VOLUME_DUAL_VARIABLE)) {
					ParserElementVolumeValue parserElementVolumeValue = new ParserElementVolumeValue(loading.getElmVolumeLoad(element));
					// parserElementVolumeValue.setDoflabels((StringPointValues)
					// element.getIncidence().get(0).getNodeValues(Node.DOF_LABELS));
					parserElementVolumeValue.setDoflabels(element.getIncidence().get(0).getDofLables());
					parserElementVolumeValue.setRotation(getRotationMatrixToGlobal(element));
					parserElementVolumeValue.setTranslation(getTranslationMatrix(element));
					ArrayList<IValue> values = parserElementVolumeValue.computeValues();
					if (!containsKey(Element.VOLUME_DUAL_VARIABLE + "-" + loadCaseLabel, elmVolumeLodasKey)) {
						elmVolumeLodasKey.add((Element.VOLUME_DUAL_VARIABLE + "-" + loadCaseLabel));
					}
					patch.setValue((Element.VOLUME_DUAL_VARIABLE + "-" + loadCaseLabel), values);
				}
				patch.setValue((Element.VOLUME_DUAL_VARIABLE + "-Keys"), elmVolumeLodasKey);
			}

		}

		return null;
	}

	/**
	 * @param element the element.
	 * @return the global rotation matrix.
	 */
	public IMatrix getRotationMatrixToGlobal(Element element) {
		// Cartesian coordinates matrix
		IPoint3d point1 = ((Node) element.getIncidence().get(0)).getPoint();
		IPoint3d point2 = ((Node) element.getIncidence().get(1)).getPoint();
		IMatrix cn = new IMatrix(2, 3);
		cn.setElement(0, 0, point1.getX());
		cn.setElement(0, 1, point1.getY());
		cn.setElement(0, 2, point1.getZ());
		cn.setElement(1, 0, point2.getX());
		cn.setElement(1, 1, point2.getY());
		cn.setElement(1, 2, point2.getZ());

		IMatrix rt = element.getAnalysisModel().getRotationMatrix(null, cn);
		rt.transpose();

		return rt;
	}

	/**
	 * @param element the element.
	 * @return the local rotation matrix.
	 */
	public IMatrix getRotationMatrixToLocal(Element element) {
		// Cartesian coordinates matrix
		IPoint3d point1 = ((Node) element.getIncidence().get(0)).getPoint();
		IPoint3d point2 = ((Node) element.getIncidence().get(1)).getPoint();
		IMatrix cn = new IMatrix(2, 3);
		cn.setElement(0, 0, point1.getX());
		cn.setElement(0, 1, point1.getY());
		cn.setElement(0, 2, point1.getZ());
		cn.setElement(1, 0, point2.getX());
		cn.setElement(1, 1, point2.getY());
		cn.setElement(1, 2, point2.getZ());

		IMatrix rt = element.getAnalysisModel().getRotationMatrix(null, cn);

		return rt;
	}

	/**
	 * @param element the element.
	 * @return the translation matrix.
	 */
	public IMatrix getTranslationMatrix(Element element) {
		// Cartesian coordinates matrix
		IPoint3d point1 = ((Node) element.getIncidence().get(0)).getPoint();
		IPoint3d point2 = ((Node) element.getIncidence().get(1)).getPoint();
		IMatrix cn = new IMatrix(2, 3);
		cn.setZero();
		cn.setElement(0, 1, point1.getY());
		cn.setElement(0, 2, point1.getZ());
		cn.setElement(1, 0, point2.getX());
		cn.setElement(1, 1, point2.getY());
		cn.setElement(1, 2, point2.getZ());

		IMatrix t = element.getAnalysisModel().getTranslationMatrix(null, cn);

		return t;
	}

	/**
	 * The method return a patch with an specified label from a list.
	 * 
	 * @param label The label.
	 * @param patches The list of patch.
	 * @return The patch.
	 */
	private OldPatch getPatch(String label, ArrayList<OldPatch> patches) {
		OldPatch patch = new OldPatch();
		for (int i = 0; i < patches.size(); i++) {
			patch = patches.get(i);
			if (label.equals(patch.getLabel())) {
				return patch;
			}
		}
		return null;
	}

	/**
	 * The method creates all point models of a post processor geometric model
	 * from a list of nodes obtained from the fem model.
	 * 
	 * @return The point model List
	 */
	@SuppressWarnings("unchecked")
	private ArrayList<OldPointModel> fillPointsModel() {
		ArrayList<OldPointModel> points = new ArrayList<OldPointModel>();
		ArrayList<Node> nodesList = this.fem.getNodesList();
		Iterator<Node> itr = nodesList.iterator();
		while (itr.hasNext()) {
			Node n = itr.next();
			OldPointModel pointModel = new OldPointModel(new IPoint3d(n.getPoint().getCoords()));
			pointModel.setLabel(n.getLabel());
			Set<String> keys = n.getNodeValues().keySet();
			Iterator<String> kItr = keys.iterator();
			StringPointValues doflabels = (StringPointValues) n.getNodeValues(Node.DOF_LABELS);
			if (doflabels != null) {
				while (kItr.hasNext()) {
					String key = kItr.next();
					if (!key.equals(XFEMElementNode.XFEM_NODE_VALUES)) {
						PointValues pv = n.getNodeValues(key);
						// fill the degrees of freedom of this model
						for (int k = 0; k < doflabels.getSize(); k++) {
							if (!key.equals(Node.DOF_LABELS) && !key.equals(XFEMElementNode.STANDARD_DOF_LABELS) && !key.equals(XFEMElementNode.ENRICHED_DOF_LABELS)) {
								if (Node.getNodeLabels(key) != null) {
									pointModel.putValue(Node.getNodeLabels(key) + "-" + doflabels.getStringPointValue(k), pv.getPointValue(k));
								} else {
									pointModel.putValue(key + "-" + doflabels.getStringPointValue(k), pv.getPointValue(k));
								}
							}
						}
					}
					if (key.equals(XFEMElementNode.XFEM_NODE_VALUES)) {
						HashMap<String, Object> xfemNodeValues = (HashMap<String, Object>) n.getNodeValues().get(XFEMElementNode.XFEM_NODE_VALUES);
						int position = ((Integer) xfemNodeValues.get(XFEMElementNode.POSITION)).intValue();
						PointValues pv = n.getNodeValues(Node.STATE_VARIABLE);
						int numberOfStandardDOFs = this.fem.getGlobalAnalysisModel().getDominion();
						PointValues dpv = new DoublePointValues();
						for (int j = 0; j < numberOfStandardDOFs; j++) {
							dpv.addPointValue(0.0);
						}
						if (pv.getSize() == (2 * numberOfStandardDOFs)) {
							double h;
							if (position == 0 || position == 1) {
								h = 1.0;
							} else {
								h = 0.0;
							}
							for (int i = 0; i < numberOfStandardDOFs; i++) {
								dpv.setPointValueAsDouble(i, pv.getDoublePointValue(i) + (h * pv.getDoublePointValue(i + 2)));
							}
						} else if (pv.getSize() == numberOfStandardDOFs) {
							for (int i = 0; i < numberOfStandardDOFs; i++) {
								dpv.setPointValueAsDouble(i, pv.getDoublePointValue(i));
							}
						}
						for (int k = 0; k < numberOfStandardDOFs; k++) {
							pointModel.putValue(Node.getNodeLabels(Node.STATE_VARIABLE) + "-" + doflabels.getStringPointValue(k) + "-" + "XFEM", dpv.getPointValue(k));
						}
					}
				}
			}
			points.add(pointModel);
		}
		return points;
	}

	/**
	 * The method checks if a point exists in a list.
	 * 
	 * @param label The label of the point
	 * @param pointsList The point list
	 * @return true or false
	 */
	private OldPointModel returnPointModel(String label, ArrayList<OldPointModel> pointsList) {
		ListIterator<OldPointModel> itr = pointsList.listIterator();
		while (itr.hasNext()) {
			OldPointModel p = itr.next();
			if (p.getLabel().equals(label)) {
				return p;
			} else {
				continue;
			}
		}
		return null;
	}

	/**
	 * The method set points to compute smooth results.
	 * 
	 * @param pointsList The point list that will be set.
	 * @return a point list
	 */
	private ArrayList<OldPointModel> setPointModel(ArrayList<OldPointModel> pointsList) {
		ArrayList<OldPointModel> points = new ArrayList<OldPointModel>();
		for (int i = 0; i < pointsList.size(); i++) {
			OldPointModel temp = pointsList.get(i);
			Iterator<String> itr = (temp.getContMap().keySet()).iterator();
			while (itr.hasNext()) {
				String key = itr.next();
				double value = (Double) temp.getValue(key);
				Integer aux = (Integer) temp.getCont(key);
				double auxValue = value / aux;
				temp.putValue(key, new Double(auxValue));
			}
			points.add(temp);
		}
		return points;
	}

	/**
	 * The method searchs in model list a point equals to a given point and
	 * return it.
	 * 
	 * @param point The point.
	 * @param pointList The list of points
	 * @return the point
	 */
	public OldPointModel searchPointModel(OldPointModel point, ArrayList<OldPointModel> pointList) {
		OldPointModel p = new OldPointModel();
		ListIterator<OldPointModel> itr = pointList.listIterator();
		while (itr.hasNext()) {
			p = itr.next();
			if (p.getLabel().equals(point.getLabel())) {
				return p;
			} else {
				continue;
			}
		}
		return null;
	}

	/**
	 * The method return the getFem.
	 * 
	 * @return the fem
	 */
	public FemModel getFem() {
		return fem;
	}

	/**
	 * The method sets the FemModel.
	 * 
	 * @param fem the fem to set
	 */
	public void setFem(FemModel fem) {
		this.fem = fem;
	}

	/**
	 * The method return the getSolution.
	 * 
	 * @return the solution
	 */
	public Solution getSolution() {
		return solution;
	}

	/**
	 * The method sets the Solution.
	 * 
	 * @param solution the solution to set
	 */
	public void setSolution(Solution solution) {
		this.solution = solution;
	}

	/**
	 * The method return the getGeoPostpModel.
	 * 
	 * @return the geoPostpModel
	 */
	public OldGeoPostpModel getGeoPostpModel() {
		return geoPostpModel;
	}

	/**
	 * The method sets the GeoPostpModel.
	 * 
	 * @param geoPostpModel the geoPostpModel to set
	 */
	public void setGeoPostpModel(OldGeoPostpModel geoPostpModel) {
		this.geoPostpModel = geoPostpModel;
	}

	/**
	 * The method return the getLoadFactor.
	 * 
	 * @return the loadFactor
	 */
	public double getLoadFactor() {
		return loadFactor;
	}

	/**
	 * The method sets the double.
	 * 
	 * @param loadFactor the loadFactor to set
	 */
	public void setLoadFactor(double loadFactor) {
		this.loadFactor = loadFactor;
	}

	/**
	 * The method return the parserState.
	 * 
	 * @return the parserState.
	 */
	public ParserState getParserState() {
		return parserState;
	}

	/**
	 * Set the parserState to parserState.
	 * 
	 * @param parserState the parserState to set
	 */
	public void setParserState(ParserState parserState) {
		this.parserState = parserState;
	}

} // end of this class
