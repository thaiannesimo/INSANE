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
package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.analysis.MeshAnalysisModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoadCase;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoadCombination;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshLinearElasticIsotropic;
import br.ufmg.dees.insane.model.prep.mesh.material.MeshMaterial;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshSection;
import br.ufmg.dees.insane.model.prep.mesh.section.MeshThicknessSection;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.GlobalAnalysisModelDialog;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;
import br.ufmg.dees.insane.util.scalarFunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarFunction.ScalarFunction;

/**
 * This command transform a Planar Subdivision from a Mesh Model to a FemModel.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 22/08/2007
 * @version 03/05/2008
 */
public class SetGlobalAnalysisModelCommand implements Command, Cloneable {

	private InternalInterfaceMesh		intFrame;
	private InsaneInterface				frame;
	private DrawingArea					da;
	private MeshPrepController			controller;
	private MeshPrepModel				meshModel;
	private ResourceBundle				bundle;
	private String 						problemDriver;
	private String 						elementType;
	private String 						elementShape;
	private StringPointValues 			dofLabels;

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceMesh
	 */
	public SetGlobalAnalysisModelCommand(InternalInterfaceMesh parent) {
		this.intFrame = parent;
	}

// *****************************************************************************

	/** {@inheritDoc} */
	public void execute() {
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.meshModel = intFrame.getController().getMeshModel();
		this.da = this.intFrame.getView().getDrawingArea();
		this.controller = (MeshPrepController) this.intFrame.getView().getController();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());

		PlanarSubdivision meshPlnSub = meshModel.getDataStructure().getPlanarSubdivision();
		
		//......................................................................
		// Verifying if the regions have shape.
		int regionCont = 0;
		for (int i = 0; i < meshPlnSub.getFaceList().size(); i++) {
			Face face = meshPlnSub.getFaceList().get(i);
			String shapeId = (String) face.getValue("SHAPE");
			if (shapeId == null) {
				regionCont++;
			}
		}
		if (regionCont != 0) {
			// cmdSetAttributesTo_msg6 = "The regions wasn't discreted yet."
			String msg = bundle.getString("cmdSetAttributesTo_msg6");
			frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
			return;
		}
		
		
		//......................................................................
		// Verifying if exist edges in the MeshDataStructure that represents a circle.
		ArrayList<Curve> curveList = new ArrayList<Curve>();
		LinkedList<Edge> edgeList = intFrame.getModel().getDataStructure().getEdgesList();
		for (int i = 0; i < edgeList.size(); i++) {
			Edge edge = edgeList.get(i);
			Curve curve = edge.getShapeCurve();
			if (curve != null) {
				curveList.add(curve);
			}
		}
		if (!curveList.isEmpty()) {
			String msg = bundle.getString("cmdSetAttributesTo_msg5");
			frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
		
		} else {
			
			// Show a dialog to choose the analysis model.
			GlobalAnalysisModelDialog dlg = new GlobalAnalysisModelDialog(intFrame);

			if (dlg.getOptionButton() == 0) {
				String gAnlType = dlg.getGlobalAnModelType();
				
				if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg1001"))) {
					String anTimoId = bundle.getString("dlgAnalysis_msg11"); // Timoshenko Space Frame
					AnalysisModel an = this.getAnalisysModelInstance(anTimoId);
					meshModel.setGlobalAnTypeId(anTimoId);
					meshModel.setGlobalAnModelId(an.getLabel());
				} else {
					AnalysisModel an = this.getAnalisysModelInstance(gAnlType);
					meshModel.setGlobalAnTypeId(gAnlType);
					meshModel.setGlobalAnModelId(an.getLabel());
				}
				meshModel.getAnalysisModelsList().add(gAnlType);

				problemDriver = "";
				elementType = "";
				elementShape = "";
				dofLabels = new StringPointValues();
				
				this.initVariables(gAnlType);

				
				// .............................................................
				// Making PointValues to vertex's map.
				BooleanPointValues restrVar = new BooleanPointValues();
				for (int i = 0; i <= 8; i++) {
					restrVar.addPointValue(false);
				}
				
				DoublePointValues dualVar = new DoublePointValues();
				for (int i = 0; i <= 8; i++) {
					dualVar.addPointValue(0.0);
				}
				
				DoublePointValues angleValues = new DoublePointValues();
				for (int i = 0; i < 3; i++) {
					angleValues.addPointValue(0.0);
				}
				

				for (int i = 0; i < meshPlnSub.getVertexList().size(); i++) {
					Vertex vertex = meshPlnSub.getVertexList().get(i);
					vertex.setValue("DOF_LABELS", dofLabels);
					vertex.setValue("RESTRAINTS", restrVar);
					vertex.setValue("PRE_STATE_VARIABLE", dualVar);
					vertex.setValue("COEFFICIENTS_A", dualVar);
					vertex.setValue("COEFFICIENTS_B", dualVar);
					vertex.setValue("COEFFICIENTS_C", dualVar);
					vertex.setValue("ANGLE", angleValues);
				}
				
				
				// .............................................................
				// Setting the analysis model to each face
				for (int i = 0; i < meshPlnSub.getFaceList().size(); i++) {
					Face face = meshPlnSub.getFaceList().get(i);
					face.setValue("CONSTMODEL", bundle.getString("dlgMaterial_msg15"));
					
					if (!elementShape.equalsIgnoreCase("NULL")) {
						face.setValue("SHAPE", elementShape);
					} else {
						face.setValue("SHAPE", (String) face.getValue("SHAPE"));
					}
					
					face.setValue("PROBLEMDRIVER", problemDriver);
					face.setValue("CROSSSECTION", bundle.getString("dlgCrossSec_msg26")); // Nenhuma
					
					
					if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg1001"))) {
						
						String faceType = (String) face.getValue("FACETYPE"); 
						
						if (faceType.equalsIgnoreCase("AREA")) {
							
							String anTypeId = bundle.getString("dlgAnalysis_msg12"); // Reissner Mindlin Thick Plate
							AnalysisModel an = this.getAnalisysModelInstance(anTypeId);
							face.setValue("ANALYSISMODEL", an.getLabel());
							face.setValue("ELEMENT", "ParametricElement");
						} else {
							String anTypeId = bundle.getString("dlgAnalysis_msg11"); // Timoshenko Space Frame
							AnalysisModel an = this.getAnalisysModelInstance(anTypeId);
							face.setValue("ANALYSISMODEL", an.getLabel());
							face.setValue("ELEMENT", elementType);
						}
					} else {						
						face.setValue("ANALYSISMODEL", meshModel.getGlobalAnModelId());
						face.setValue("ELEMENT", elementType);
					}
				}

				meshModel.setHasAttributes(true);
				meshModel.setProblemDriver(problemDriver);
				this.initMeshModelList(meshModel);
				
			
				// ..................................................................
				// Finalizing this command.
				controller.init();
				controller.getMeshModel().update();

				InternalInterfaceMesh.getItemSelAllVertex().setText(bundle.getString("uiSelectAllNodes"));
				InternalInterfaceMesh.getItemSelAllEdges().setText(bundle.getString("uiSelectAllBarElem"));
				InternalInterfaceMesh.getItemSelAllFaces().setText(bundle.getString("uiSelectAllParElem"));
				
				
				intFrame.updateOwner();

				String msg = bundle.getString("cmdSetAttributesTo_msg1");
				frame.getStatusBar().setText(msg);
				JOptionPane.showMessageDialog(null, msg, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);

				frame.addToUndo((Command) this.clone());
				
				SetSelectCommand cmdSelect = new SetSelectCommand(intFrame);
				cmdSelect.execute();
				
			} // end of >>> if (dlg.getOptionButton() == 0)
		}
	}

//  ****************************************************************************
	
	/**
	 * @param gAnlType The String with the AnalysisModel
	 */
	private void initVariables(String gAnlType) {
		
		if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg1"))) { // Beam
			dofLabels.addPointValue("Dy");
			dofLabels.addPointValue("Rz");
			elementType = "FrameElement";
			elementShape = "LinearCubic1DCart";
			problemDriver = "Frame";
			intFrame.enableLoadButtons(true);
			
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg2"))) { // Plane Frame
			dofLabels.addPointValue("Dx");
			dofLabels.addPointValue("Dy");
			dofLabels.addPointValue("Rz");
			elementType = "FrameElement";
			elementShape = "LinearCubic1DCart";
			problemDriver = "Frame";
			intFrame.enableLoadButtons(true);
		
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg3"))) { // Plane Truss
			dofLabels.addPointValue("Dx");
			dofLabels.addPointValue("Dy");
			elementType = "FrameElement";
			elementShape = "LinearCubic1DCart";
			problemDriver = "Frame";
			intFrame.enableLoadButtons(true);
		
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg4"))) { // Grid
			dofLabels.addPointValue("Dy");
			dofLabels.addPointValue("Rx");
			dofLabels.addPointValue("Rz");
			elementType = "FrameElement";
			elementShape = "LinearCubic1DCart";
			problemDriver = "Frame";
			intFrame.enableLoadButtons(true);
		
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg5"))) { // Space Frame
			dofLabels.addPointValue("Dx");
			dofLabels.addPointValue("Dy");
			dofLabels.addPointValue("Dz");
			dofLabels.addPointValue("Rx");
			dofLabels.addPointValue("Ry");
			dofLabels.addPointValue("Rz");
			elementType = "FrameElement";
			elementShape = "LinearCubic1DCart";
			problemDriver = "Frame";
			intFrame.enableLoadButtons(true);
		
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg6"))) { // Space Truss
			dofLabels.addPointValue("Dx");
			dofLabels.addPointValue("Dy");
			dofLabels.addPointValue("Dz");
			elementType = "FrameElement";
			elementShape = "LinearCubic1DCart";
			problemDriver = "Frame";
			intFrame.enableLoadButtons(true);
		
		} else if ((gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg7"))) ||  // Plane Stress
			       (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg8"))) ||  // Plane Strain
			       (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg9")))) {  // Axisymmetric
			dofLabels.addPointValue("Dx");
			dofLabels.addPointValue("Dy");
			elementType = "ParametricElement";
			elementShape = "NULL";
			problemDriver = "Parametric";
			intFrame.enableLoadButtons(true);
			
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg10"))) { // Euler Space Frame

			dofLabels.addPointValue("Dx");
			dofLabels.addPointValue("Dy");
			dofLabels.addPointValue("Dz");
			dofLabels.addPointValue("Rx");
			dofLabels.addPointValue("Ry");
			dofLabels.addPointValue("Rz");
			elementType = "BarElement";
			elementShape = "HermiteL2";
			problemDriver = "Parametric";
			intFrame.enableLoadButtons(true);
			
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg11"))) { // Timoshenko Space Frame
			dofLabels.addPointValue("Dx");
			dofLabels.addPointValue("Dy");
			dofLabels.addPointValue("Dz");
			dofLabels.addPointValue("Rx");
			dofLabels.addPointValue("Ry");
			dofLabels.addPointValue("Rz");
			elementType = "BarElement";
			elementShape = "NULL"; // L2, L3 or L4
			problemDriver = "Parametric";
			intFrame.enableLoadButtons(true);
	
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg12"))) { // Reissner Mindlin Thick Plate
			dofLabels.addPointValue("Dz");
			dofLabels.addPointValue("Rx");
			dofLabels.addPointValue("Ry");
			elementType = "ParametricElement";
			elementShape = "NULL";
			problemDriver = "Parametric";
			intFrame.enableLoadButtons(true);
			
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg13"))) { // Reissner Mindlin Thin Plate with Reduced Integration 
			dofLabels.addPointValue("Dz");
			dofLabels.addPointValue("Rx");
			dofLabels.addPointValue("Ry");
			elementType = "PlateRMRI";
			elementShape = "NULL";
			problemDriver = "Parametric";
			intFrame.enableLoadButtons(true);
			
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg14"))) { // Reissner Mindlin Thin Plate with Seletive Integration 
			dofLabels.addPointValue("Dz");
			dofLabels.addPointValue("Rx");
			dofLabels.addPointValue("Ry");
			elementType = "PlateRMSI";
			elementShape = "NULL";
			problemDriver = "ReissnerMindlinThinPlate";
			intFrame.enableLoadButtons(true);
			
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg15"))) { // Reissner Mindlin Thin Plate with Substitutive Shear Strain 
			dofLabels.addPointValue("Dz");
			dofLabels.addPointValue("Rx");
			dofLabels.addPointValue("Ry");
			elementType = "PlateRMSSS";
			elementShape = "NULL";
			problemDriver = "RMThinPlateSubstituteShearStrain";
			intFrame.enableLoadButtons(true);
			
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg16"))) { // Reissner Mindlin Heterosis Thin Plate
			dofLabels.addPointValue("Dz");
			dofLabels.addPointValue("Rx");
			dofLabels.addPointValue("Ry");
			elementType = "PlateRMH";
			elementShape = "NULL";
			problemDriver = "Parametric";
			intFrame.enableLoadButtons(true);
			
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg17"))) { // Reissner Mindlin Heterosis Thin Plate with Reduced Integration
			dofLabels.addPointValue("Dz");
			dofLabels.addPointValue("Rx");
			dofLabels.addPointValue("Ry");
			elementType = "PlateRMHRI";
			elementShape = "NULL";
			problemDriver = "ReissnerMindlinThinPlate";
			intFrame.enableLoadButtons(true);
			
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg18"))) { // Kirchhoff MZC Thin Plate
			dofLabels.addPointValue("Dz");
			dofLabels.addPointValue("Rx");
			dofLabels.addPointValue("Ry");
			elementType = "PlateKMZC_NI";
			elementShape = "NULL";
			problemDriver = "Parametric";
			intFrame.enableLoadButtons(false);
			
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg19"))) { // Kirchhoff MZC Thin Plate with Analytic Integration 
			dofLabels.addPointValue("Dz");
			dofLabels.addPointValue("Rx");
			dofLabels.addPointValue("Ry");
			elementType = "PlateKMZC_AI";
			elementShape = "NULL";
			problemDriver = "KirchhoffThinPlate";
			intFrame.enableLoadButtons(false);
			
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg20"))) { // Kirchhoff BFS Thin Plate
			dofLabels.addPointValue("Dz");
			dofLabels.addPointValue("Rx");
			dofLabels.addPointValue("Ry");
			dofLabels.addPointValue("Wxy");
			elementType = "PlateKBFS_NI";
			elementShape = "NULL";
			problemDriver = "Parametric";
			intFrame.enableLoadButtons(false);
			
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg21"))) { // Kirchhoff BFS Thin Plate with Analytic Integration 
			dofLabels.addPointValue("Dz");
			dofLabels.addPointValue("Rx");
			dofLabels.addPointValue("Ry");
			dofLabels.addPointValue("Wxy");
			elementType = "PlateKBFS_AI";
			elementShape = "NULL";
			problemDriver = "KirchhoffThinPlate";
			intFrame.enableLoadButtons(false);
			
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg22"))) { // Kirchhoff CKZ Thin Plate
			dofLabels.addPointValue("Dz");
			dofLabels.addPointValue("Rx");
			dofLabels.addPointValue("Ry");
			elementType = "PlateKCKZ_NI";
			elementShape = "NULL";
			problemDriver = "Parametric";
			intFrame.enableLoadButtons(false);
			
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg23"))) { // Kirchhoff CKZ Thin Plate with Analytic Integration 
			dofLabels.addPointValue("Dz");
			dofLabels.addPointValue("Rx");
			dofLabels.addPointValue("Ry");
			elementType = "PlateKCKZ_AI";
			elementShape = "NULL";
			problemDriver = "KirchhoffThinPlate";
			intFrame.enableLoadButtons(false);
			
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg24"))) { // Kirchhoff Cowper Thin Plate
			dofLabels.addPointValue("Dz");
			dofLabels.addPointValue("Rx");
			dofLabels.addPointValue("Ry");
			dofLabels.addPointValue("Wxx");
			dofLabels.addPointValue("Wxy");
			dofLabels.addPointValue("Wyy");
			elementType = "PlateKCowper_NI";
			elementShape = "NULL";
			problemDriver = "Parametric";
			intFrame.enableLoadButtons(false);
			
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg25"))) { // Kirchhoff Cowper Thin Plate with Analytic Integration 
			dofLabels.addPointValue("Dz");
			dofLabels.addPointValue("Rx");
			dofLabels.addPointValue("Ry");
			dofLabels.addPointValue("Wxx");
			dofLabels.addPointValue("Wxy");
			dofLabels.addPointValue("Wyy");
			elementType = "PlateKCowper_AI";
			elementShape = "NULL";
			problemDriver = "KirchhoffThinPlate";
			intFrame.enableLoadButtons(false);
			
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg26"))) { // 1D Straight Line
			dofLabels.addPointValue("Dx");
			elementType = "BarElement";
			elementShape = "NULL";
			problemDriver = "Parametric";
			intFrame.enableLoadButtons(true);
			
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg27"))) { // 2D Straight Line
			dofLabels.addPointValue("Dx");
			dofLabels.addPointValue("Dy");
			elementType = "BarElement";
			elementShape = "NULL";
			problemDriver = "Parametric";
			intFrame.enableLoadButtons(true);
			
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg28"))) { // 3D Straight Line
			dofLabels.addPointValue("Dx");
			dofLabels.addPointValue("Dy");
			dofLabels.addPointValue("Dz");
			elementType = "BarElement";
			elementShape = "NULL";
			problemDriver = "Parametric";
			intFrame.enableLoadButtons(true);
	
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg29"))) { // Solid
			dofLabels.addPointValue("Dx");
			dofLabels.addPointValue("Dy");
			dofLabels.addPointValue("Dz");
			elementType = "SolidElement";
			elementShape = "NULL";
			problemDriver = "Parametric";
			intFrame.enableLoadButtons(false);
						
		} else if ((gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg30")))    // Micropolar Continua Plane Stress
				|| (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg31")))) { // Micropolar Continua Plane Strain
			dofLabels.addPointValue("Dx");
			dofLabels.addPointValue("Dy");
			dofLabels.addPointValue("Mrz");
			elementType = "ParametricElement";
			elementShape = "NULL";
			problemDriver = "Parametric";
			intFrame.enableLoadButtons(true);
			
		} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg1001"))) { // [101] Framed + Plane
			dofLabels.addPointValue("Dx");
			dofLabels.addPointValue("Dy");
			dofLabels.addPointValue("Dz");
			dofLabels.addPointValue("Rx");
			dofLabels.addPointValue("Ry");
			dofLabels.addPointValue("Rz");
			elementType = "BarElement";
			elementShape = "NULL"; // L2, L3, L4, Q4, Q8, Q9, T3, T6, T10
			problemDriver = "Parametric";
			intFrame.enableLoadButtons(true);
		}
	}
	
//  ****************************************************************************
	
	/**
	 * Returns the AnalysisModel object.
	 * @param anModelType The String
	 * @return globalAnModel
	 */
	private AnalysisModel getAnalisysModelInstance(String anModelType) {
		
		AnalysisModel anModelInstance = null;
		MeshAnalysisModel mam = new MeshAnalysisModel(bundle);
		mam.makeAnalysis(anModelType);
		anModelInstance = mam.getAnalysisModel();
		
		return anModelInstance;
	}


//  ****************************************************************************
	
	/**
	 *  Initializes the model's list.
	 * @param meshModel The MeshPrepModel
	 */
	private void initMeshModelList(MeshPrepModel meshModel) {
		
		// Adding material
		double shearmod = 0.4167; // = 1.0 / [ 2 x (1 + 0.2) ]
		MeshMaterial mat = new MeshLinearElasticIsotropic(1.0, shearmod, 0.2, 1.0, 1.0);
		mat.setLabel("M1-LinearElasticIsotropic");
		mat.setMatContitutiveModel("LinearElasticConstModel");
		mat.setMaterialMedia("LinearElasticIsotropic");
		meshModel.getMaterialsList().add(mat);
		
		// Adding Sections
		String label = bundle.getString("dlgCrossSec_msg5") + "1 - esp= 0.10";
		MeshThicknessSection sec1 = new MeshThicknessSection();
		sec1.setLabel(label);
		sec1.setType(bundle.getString("dlgCrossSec_msg13")); // Thickness
		sec1.setThickness(0.10);
		sec1.setMaterial(meshModel.getMaterialsList().get(0));
		meshModel.getSectionsList().add(sec1);
		
		label = bundle.getString("dlgCrossSec_msg5") + "2 - A=1.0, Ix=Iy=Iz= 1.0";
		MeshSection sec2 = new MeshSection();
		sec2.setLabel(label);
		sec2.setType(bundle.getString("dlgCrossSec_msg10")); // Generic
		sec2.setArea(1.0);
		sec2.setIx(1.0);
		sec2.setIy(1.0);
		sec2.setIz(1.0);
		sec2.setHeight(1.0);
		sec2.setFormFactorY(1.0);
		sec2.setFormFactorZ(1.0);
		sec2.setMaterial(meshModel.getMaterialsList().get(0));
		meshModel.getSectionsList().add(sec2);
		
		
		// Adding Loading
		MeshLoading newLoading = new MeshLoading();
		String loadLabel = bundle.getString("dlgLoading_msg6"); // Self weight
		newLoading.setLabel(loadLabel);
		meshModel.getLoadingList().add(newLoading);

		MeshLoadCombination newLoadComb = new MeshLoadCombination();
		newLoadComb.setLabel("1_PP");
			
		MeshLoadCase loadCase = new MeshLoadCase();
		loadCase.setLabel(loadLabel);
		loadCase.setIsIncremental(false);
			
		ScalarFunction function = new ConstantFunction();
		function.setLabel(bundle.getString("dlgLoading_msg25")); // Constant
		function.setAmplitude(1.0);
			
		loadCase.setScalarFunction(function);
		newLoadComb.add(loadCase);
			
		meshModel.getLoadCombinationsList().add(newLoadComb);
	}		
	
//  ****************************************************************************

	/** The undo command. */
	public void undo() {
		meshModel.clearAll();
		meshModel.setHasAttributes(false);
		intFrame.updateOwner();
		controller.init();
		controller.getMeshModel().update();

		InternalInterfaceMesh.getItemSelAllVertex().setText(bundle.getString("uiSelectAllVertex"));
		InternalInterfaceMesh.getItemSelAllEdges().setText(bundle.getString("uiSelectAllEdges"));
		InternalInterfaceMesh.getItemSelAllFaces().setText(bundle.getString("uiSelectAllFaces"));

		PrepViewState state = (PrepViewState) intFrame.getView().getViewState();
		state.getVertexVisualizable().setLabelOn(false);
		da.repaint();

		String msg = bundle.getString("cmdSetAttributesTo_msg2") + "\n" + bundle.getString("cmdSetAttributesTo_msg3");
		frame.getStatusBar().setText(msg);
		JOptionPane.showMessageDialog(null, msg, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
	}

// ****************************************************************************

	/** The redo command. */
	public void redo() {
		meshModel.setHasAttributes(true);
		String msg = bundle.getString("cmdSetAttributesTo_msg4");
		frame.getStatusBar().setText(msg);
		JOptionPane.showMessageDialog(null, msg, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public Object clone() {
		try {
			SetGlobalAnalysisModelCommand cmd = (SetGlobalAnalysisModelCommand) super.clone();
			return cmd;
		} catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}

// ****************************************************************************
}
