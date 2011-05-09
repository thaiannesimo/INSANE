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
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ScalarDamageConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.degeneration.CrossSection;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.XFEMPrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldBoundary;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldGeoPostpModel;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldPatch;
import br.ufmg.dees.insane.model.postp.oldPostpModel.OldPointModel;
import br.ufmg.dees.insane.model.xfemModel.XFemModel;
import br.ufmg.dees.insane.model.xfemModel.xfemElement.XFEMElement;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.parser.combinations.FramedStaticPhisicallyNonLinearAnalysis;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * This class fill a PostpModel from the Gauss points of a FemModel.
 * 
 * @author Samuel Silva Penna
 * @since 16/06/2006
 */
public class GaussFemlToGeoPostpModel implements ParserPostpModel {
	// observer of the FemModel...
	// is observed by parserHalfEdge...
	private FemModel fem;
	private OldGeoPostpModel geoPostpModel;
	private ParserState parserState;
	private Combinable combinable;

	/**
	 * The constructor: constructs a PostpModel from a FemModel.
	 * 
	 * @param fem The fem model to be passed as parameter
	 * @param parserState The parser state.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when
	 *         runned by web Service - substitution of system.exit)
	 */
	public GaussFemlToGeoPostpModel(FemModel fem, ParserState parserState) throws Exception {
		this.fem = fem;
		this.parserState = parserState;
		this.fillPostpModel();
	}

	/**
	 * The constructor: constructs a PostpModel from a FemModel.
	 * 
	 * @param fem The fem model to be passed as parameter
	 * @param parserState The parser state.
	 * @param combinable combinable.
	 * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when
	 *         runned by web Service - substitution of system.exit)
	 */
	public GaussFemlToGeoPostpModel(FemModel fem, ParserState parserState, Combinable combinable) throws Exception {
		this.fem = fem;
		this.parserState = parserState;
		this.combinable = combinable;
		this.fillPostpModel();
	}

	/** {@inheritDoc} */
	public void fillPostpModel() throws Exception {
		ArrayList<Element> elements = new ArrayList<Element>();
		ArrayList<OldPointModel> gaussPoints = new ArrayList<OldPointModel>();
		ArrayList<OldPatch> patches = new ArrayList<OldPatch>();
		ArrayList<OldBoundary> boundaries = new ArrayList<OldBoundary>();
		OldPatch patch;
		OldPointModel gaussPointModel;
		String[] patchLabels;

		elements = this.fem.getElementsList();

		// Creating the gauss points Model
		Element element;
		Degeneration dg;
		double[] ipCoords;

		if ((elements.get(0).getDegenerations().get(0)).getRepresentation() != null) {
			for (int i = 0; i < elements.size(); i++) {
				element = elements.get(i);
				// XFEM adjusting
				if (this.fem instanceof XFemModel && element instanceof XFEMElement) {
					if (((XFEMElement) element).wasUpdated()) {
						List<Degeneration> degenerations = element.getDegenerations();
						ListIterator<Degeneration> dgs = degenerations.listIterator();
						List<Degeneration> dgsToRemove = new ArrayList<Degeneration>();
						while (dgs.hasNext()) {
							dg = dgs.next();
							if (((XFEMPrescribedDegeneration) dg).getPosition() == 0) {
								dgsToRemove.add(dg);
							}
						}
						if (!dgsToRemove.isEmpty()) {
							ListIterator<Degeneration> dgsToRemoveIterator = dgsToRemove.listIterator();
							while (dgsToRemoveIterator.hasNext()) {
								Degeneration dgToRemove = dgsToRemoveIterator.next();
								degenerations.remove(dgToRemove);
							}
						}
					}
				}

				patchLabels = new String[element.getDegenerations().size()];
				for (int j = 0; j < element.getDegenerations().size(); j++) {
					dg = element.getDegenerations().get(j);

					ipCoords = (element).getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble()).toDoubleArray();

					if (ipCoords.length == 2) {
						gaussPointModel = new OldPointModel(new IPoint3d(ipCoords[0], ipCoords[1], ipCoords[2]));
					} else {
						gaussPointModel = new OldPointModel(new IPoint3d(ipCoords[0], ipCoords[1], ipCoords[2]));
					}
					gaussPointModel.setLabel("E" + element.getLabel() + "-IP-" + (j + 1));

					// Setting values of GeneralizedStrains
					IVector intVarGS = new IVector(0);
					IVector dualIntvarGT = new IVector(0);
					IVector r = new IVector(0);

					if (parserState.isInternalVariableOn() && parserState.isInternalDualVariableOn()) {
						intVarGS = (element).getPointInternalVariables(dg);
						dualIntvarGT = (element).getPointInternalVariables(dg);
						r = dg.mountDualInternalVariableVector(dualIntvarGT);

						for (int k = 0; k < element.getAnalysisModel().getNumberOfInternalVariables(); k++) {
							gaussPointModel.putValue(element.getAnalysisModel().getInternalVariablesLabels()[k], new Double(intVarGS.getElement(k)));
							gaussPointModel.putValue(element.getAnalysisModel().getDualInternalVariablesLabels()[k], new Double(r.getElement(k)));
						}
					} else if (parserState.isInternalVariableOn() && (!parserState.isInternalDualVariableOn())) {
						intVarGS = (element).getPointInternalVariables(dg);

						for (int k = 0; k < element.getAnalysisModel().getNumberOfInternalVariables(); k++) {
							gaussPointModel.putValue(element.getAnalysisModel().getInternalVariablesLabels()[k], new Double(intVarGS.getElement(k)));
						}
					} else if ((!parserState.isInternalVariableOn()) && (parserState.isInternalDualVariableOn())) {
						dualIntvarGT = (element).getPointInternalVariables(dg);
						r = dg.mountDualInternalVariableVector(dualIntvarGT);

						for (int k = 0; k < element.getAnalysisModel().getNumberOfInternalVariables(); k++) {
							gaussPointModel.putValue(element.getAnalysisModel().getDualInternalVariablesLabels()[k], new Double(r.getElement(k)));
						}
					}

					if (dg instanceof CrossSection && this.combinable != null) {

						HalfEdgeDataStructure data = ((FramedStaticPhisicallyNonLinearAnalysis) this.combinable).getDegenerationsDataStructureMap().get((element.getDegenerations().get(j).getOriginalLabel()));
						HalfEdgeDataStructure newData = data.clone();

						for (int k = 0; k < newData.getFacesList().size(); k++) {

							IVector mapValues = element.getMPDualInternalVariables(element.getDegenerations().get(j), element.getDegenerations().get(j).getMaterialPoint(k).getLabel());
							String[] mapKeys = element.getDegenerations().get(j).getMaterialPoint(k).getContinuousPointModel().getDualInternalVariablesLabels();

							for (int l = 0; l < mapKeys.length; l++) {
								newData.getFacesList().get(k).getValues().put(mapKeys[l], mapValues.getElement(l));
							}

							for (int l = 0; l < 4; l++) {
								Vertex vertex = newData.getFacesList().get(k).getLoopList().get(0).getHalfEdgeList().get(l).getVertex();
								MaterialPoint mp = (MaterialPoint) element.getDegenerations().get(j).getMaterialPoint(k).clone();
								mp.setPoint(vertex.getCoords());
								IVector map = element.getMPDualInternalVariables(element.getDegenerations().get(j), element.getDegenerations().get(j).getMaterialPoint(k).getLabel(), mp);

								for (int g = 0; g < mapKeys.length; g++) {
									vertex.getValues().put(mapKeys[g], map.getElement(g));

								}

							}

						}

						gaussPointModel.putValue("CrossSection", newData);
					}

					if (dg.getRepresentation().getConstitutiveVariables().containsKey(ScalarDamageConstitutiveModel.SDAMAGE)) {
						gaussPointModel.putValue("D", (Double) dg.getRepresentation().getConstitutiveVariables().get(ScalarDamageConstitutiveModel.SDAMAGE));
						gaussPointModel.putValue("W", (1.0 - (Double) dg.getRepresentation().getConstitutiveVariables().get(ScalarDamageConstitutiveModel.SDAMAGE)));
						gaussPointModel.putValue("dD", (Double) dg.getRepresentation().getConstitutiveVariables().get(ScalarDamageConstitutiveModel.TDAMAGE));
						gaussPointModel.putValue("dW", (1.0 - (Double) dg.getRepresentation().getConstitutiveVariables().get(ScalarDamageConstitutiveModel.TDAMAGE)));
					}

					if (dg instanceof XFEMPrescribedDegeneration) {
						gaussPointModel.putValue("Used for Crack Direction Computation", (Boolean) ((XFEMPrescribedDegeneration) dg).isPickedForCrackDirectionComputation());
					}
					if (!this.checkPointModel(gaussPointModel, gaussPoints)) {
						gaussPoints.add(gaussPointModel);
						patchLabels[j] = gaussPointModel.getLabel();
					} else {
						patchLabels[j] = gaussPointModel.getLabel();
					}
				}

				// XFEM adjusting
				if (this.fem instanceof XFemModel && element instanceof XFEMElement && !(((XFEMElement) element).getOldDegenerations().isEmpty())) {
					String[] oldPatchLabels = patchLabels;
					String[] newPatchLabels = new String[((XFEMElement) element).getOldDegenerations().size()];
					for (int p = 0; p < ((XFEMElement) element).getOldDegenerations().size(); p++) {
						dg = ((XFEMElement) element).getOldDegenerations().get(p);

						ipCoords = (element).getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble()).toDoubleArray();

						if (ipCoords.length == 2) {
							gaussPointModel = new OldPointModel(new IPoint3d(ipCoords[0], ipCoords[1], ipCoords[2]));
						} else {
							gaussPointModel = new OldPointModel(new IPoint3d(ipCoords[0], ipCoords[1], ipCoords[2]));
						}
						gaussPointModel.setLabel("E" + element.getLabel() + "-oldIP-" + (p + 1));

						// Setting values of GeneralizedStrains
						IVector intVarGS = new IVector(0);
						IVector dualIntvarGT = new IVector(0);
						IVector r = new IVector(0);

						if (parserState.isInternalVariableOn() && parserState.isInternalDualVariableOn()) {
							intVarGS = (element).getPointInternalVariables(dg);
							dualIntvarGT = (element).getPointInternalVariables(dg);
							r = dg.mountDualInternalVariableVector(dualIntvarGT);

							for (int k = 0; k < element.getAnalysisModel().getNumberOfInternalVariables(); k++) {
								gaussPointModel.putValue(element.getAnalysisModel().getInternalVariablesLabels()[k], new Double(intVarGS.getElement(k)));
								gaussPointModel.putValue(element.getAnalysisModel().getDualInternalVariablesLabels()[k], new Double(r.getElement(k)));
							}
						} else if (parserState.isInternalVariableOn() && (!parserState.isInternalDualVariableOn())) {
							intVarGS = (element).getPointInternalVariables(dg);

							for (int k = 0; k < element.getAnalysisModel().getNumberOfInternalVariables(); k++) {
								gaussPointModel.putValue(element.getAnalysisModel().getInternalVariablesLabels()[k], new Double(intVarGS.getElement(k)));
							}
						} else if ((!parserState.isInternalVariableOn()) && (parserState.isInternalDualVariableOn())) {
							dualIntvarGT = (element).getPointInternalVariables(dg);
							r = dg.mountDualInternalVariableVector(dualIntvarGT);

							for (int k = 0; k < element.getAnalysisModel().getNumberOfInternalVariables(); k++) {
								gaussPointModel.putValue(element.getAnalysisModel().getDualInternalVariablesLabels()[k], new Double(r.getElement(k)));
							}
						}

						if (dg.getRepresentation().getConstitutiveVariables().containsKey(ScalarDamageConstitutiveModel.SDAMAGE)) {
							gaussPointModel.putValue("D", (Double) dg.getRepresentation().getConstitutiveVariables().get(ScalarDamageConstitutiveModel.SDAMAGE));
							gaussPointModel.putValue("W", (1.0 - (Double) dg.getRepresentation().getConstitutiveVariables().get(ScalarDamageConstitutiveModel.SDAMAGE)));
							gaussPointModel.putValue("dD", (Double) dg.getRepresentation().getConstitutiveVariables().get(ScalarDamageConstitutiveModel.TDAMAGE));
							gaussPointModel.putValue("dW", (1.0 - (Double) dg.getRepresentation().getConstitutiveVariables().get(ScalarDamageConstitutiveModel.TDAMAGE)));
						}

						if (dg instanceof XFEMPrescribedDegeneration) {
							gaussPointModel.putValue("Used for Crack Direction Computation", (Boolean) ((XFEMPrescribedDegeneration) dg).isPickedForCrackDirectionComputation());
						}
						if (!this.checkPointModel(gaussPointModel, gaussPoints)) {
							gaussPoints.add(gaussPointModel);
							newPatchLabels[p] = gaussPointModel.getLabel();
						} else {
							newPatchLabels[p] = gaussPointModel.getLabel();
						}
					}
					patchLabels = new String[element.getDegenerations().size() + ((XFEMElement) element).getOldDegenerations().size()];
					for (int r = 0; r < element.getDegenerations().size(); r++) {
						patchLabels[r] = oldPatchLabels[r];
					}
					for (int s = 0; s < ((XFEMElement) element).getOldDegenerations().size(); s++) {
						patchLabels[oldPatchLabels.length + s] = newPatchLabels[s];
					}
				}

				patch = new OldPatch(patchLabels);
				patch.setLabel((elements.get(i)).getLabel());
				patches.add(patch);
				this.geoPostpModel = new OldGeoPostpModel(gaussPoints, patches, boundaries);
				this.geoPostpModel.setLabel("IPGeoPostp");

			}
		}
	} // end of this method

	/**
	 * The method check if an specified point is in a list passed as parameter.
	 * 
	 * @param point The point.
	 * @param pointList The list of points.
	 * @return True or False.
	 */
	public boolean checkPointModel(OldPointModel point, ArrayList<OldPointModel> pointList) {
		boolean compare = false;
		ListIterator<OldPointModel> itr = pointList.listIterator();
		while (itr.hasNext()) {
			OldPointModel p = itr.next();
			if (p.getLabel().equals(point.getLabel())) {
				return true;
			} else {
				continue;
			}
		}
		return compare;
	}

	/**
	 * The method search, in a list, a point equals to the point passed as parameter and return it.
	 * 
	 * @param point The point.
	 * @param pointList The list of points.
	 * @return The point found in the list.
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
	 * @return the combinalble
	 */
	public Combinable getCombinalble() {
		return combinable;
	}

	/**
	 * @param combinalble the combinalble to set
	 */
	public void setCombinalble(Combinable combinalble) {
		this.combinable = combinalble;
	}

} // end of this class

