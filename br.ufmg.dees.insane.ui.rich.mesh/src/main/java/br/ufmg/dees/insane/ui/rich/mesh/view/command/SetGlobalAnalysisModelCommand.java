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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.GlobalAnalysisModelDialog;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * This command transform a Planar Subdivision from a Mesh Model to a FemModel.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 22/08/2007
 * @version 08/02/2008
 */
public class SetGlobalAnalysisModelCommand implements Command, Cloneable {

	private InternalInterfaceMesh	intFrame;
	private InsaneInterface			frame;
	private DrawingArea				da;
	private MeshPrepController		controller;
	private MeshPrepModel			meshModel;
	private ResourceBundle			bundle;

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
				meshModel.setGlobalAnalysisModel(dlg.getAnalysisModel());
				meshModel.getAnalysisModelsList().add(dlg.getAnalysisModel());

				String constitutiveModel = "";
				String problemDriver = "";
				String elementType = "";
				String elementShape = "";
				
				// ..................................................................
				// Initing DOFLabels
				StringPointValues dofLabels = new StringPointValues();
				String gAnlType = dlg.getAnalysisModel();

				if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg1"))) { // [00] Beam
					dofLabels.addPointValue("Dy");
					dofLabels.addPointValue("Rz");
					elementType = "FrameElement";
					elementShape = "LinearCubic1DCart";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "Frame";
					meshModel.setProblemDriver(problemDriver);
				
				} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg2"))) { // [01] Plane Frame
					dofLabels.addPointValue("Dx");
					dofLabels.addPointValue("Dy");
					dofLabels.addPointValue("Rz");
					elementType = "FrameElement";
					elementShape = "LinearCubic1DCart";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "Frame";
					meshModel.setProblemDriver(problemDriver);
				
				} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg3"))) { // [02] Plane Truss
					dofLabels.addPointValue("Dx");
					dofLabels.addPointValue("Dy");
					elementType = "FrameElement";
					elementShape = "LinearCubic1DCart";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "Frame";
					meshModel.setProblemDriver(problemDriver);
				
				} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg4"))) { // [03] Grid
					dofLabels.addPointValue("Dy");
					dofLabels.addPointValue("Rx");
					dofLabels.addPointValue("Rz");
					elementType = "FrameElement";
					elementShape = "LinearCubic1DCart";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "Frame";
					meshModel.setProblemDriver(problemDriver);
				
				} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg5"))) { // [04] Space Frame
					dofLabels.addPointValue("Dx");
					dofLabels.addPointValue("Dy");
					dofLabels.addPointValue("Dz");
					dofLabels.addPointValue("Rx");
					dofLabels.addPointValue("Ry");
					dofLabels.addPointValue("Rz");
					elementType = "FrameElement";
					elementShape = "LinearCubic1DCart";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "Frame";
					meshModel.setProblemDriver(problemDriver);
				
				} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg6"))) { // [05] Space Truss
					dofLabels.addPointValue("Dx");
					dofLabels.addPointValue("Dy");
					dofLabels.addPointValue("Dz");
					elementType = "FrameElement";
					elementShape = "LinearCubic1DCart";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "Frame";
					meshModel.setProblemDriver(problemDriver);
				
				} else if ((gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg7"))) ||  // [06] Plane Stress
					       (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg8"))) ||  // [07] Plane Strain
					       (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg9")))) {  // [08] Axisymmetric
					dofLabels.addPointValue("Dx");
					dofLabels.addPointValue("Dy");
					elementType = "ParametricElement";
					elementShape = "NULL";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "Parametric";
					meshModel.setProblemDriver(problemDriver);
					
				} else if ((gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg10"))) || // [09] Euler Space Frame
						   (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg11")))) { // [10] Timoshenko Space Frame
					dofLabels.addPointValue("Dx");
					dofLabels.addPointValue("Dy");
					dofLabels.addPointValue("Dz");
					dofLabels.addPointValue("Rx");
					dofLabels.addPointValue("Ry");
					dofLabels.addPointValue("Rz");
					elementType = "ParametricElement";
					elementShape = "NULL";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "Parametric";
					meshModel.setProblemDriver(problemDriver);	
			
				} else if (gAnlType.equalsIgnoreCase(bundle.getString("ReissnerThickPlate"))) { // [11] Reissner Mindlin Thick Plate
					dofLabels.addPointValue("Dz");
					dofLabels.addPointValue("Rx");
					dofLabels.addPointValue("Ry");
					elementType = "ParametricElement";
					elementShape = "NULL";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "Parametric";
					meshModel.setProblemDriver(problemDriver);
					
				} else if (gAnlType.equalsIgnoreCase(bundle.getString("ReissnerThinPlateRI"))) { // [12] Reissner Mindlin Thin Plate with Reduced Integration 
					dofLabels.addPointValue("Dz");
					dofLabels.addPointValue("Rx");
					dofLabels.addPointValue("Ry");
					elementType = "ParametricElementRI";
					elementShape = "NULL";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "Parametric";
					meshModel.setProblemDriver(problemDriver);
					
				} else if (gAnlType.equalsIgnoreCase(bundle.getString("ReissnerThinPlateSI"))) { // [13] Reissner Mindlin Thin Plate with Seletive Integration 
					dofLabels.addPointValue("Dz");
					dofLabels.addPointValue("Rx");
					dofLabels.addPointValue("Ry");
					elementType = "ParametricElementSI";
					elementShape = "NULL";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "ReissnerMindlinThinPlate";
					meshModel.setProblemDriver(problemDriver);	
					
				} else if (gAnlType.equalsIgnoreCase(bundle.getString("ReissnerThinPlateSSS"))) { // [14] Reissner Mindlin Thin Plate with Substitutive Shear Strain 
					dofLabels.addPointValue("Dz");
					dofLabels.addPointValue("Rx");
					dofLabels.addPointValue("Ry");
					elementType = "ParametricElementSSS";
					elementShape = "NULL";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "RMThinPlateSubstituteShearStrain";
					meshModel.setProblemDriver(problemDriver);	
					
				} else if (gAnlType.equalsIgnoreCase(bundle.getString("ReissnerThinPlateHRI"))) { // [15] Reissner Mindlin Heterosis Thin Plate with Reduced Integration
					dofLabels.addPointValue("Dz");
					dofLabels.addPointValue("Rx");
					dofLabels.addPointValue("Ry");
					elementType = "ParametricElementHRI";
					elementShape = "NULL";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "Parametric";
					meshModel.setProblemDriver(problemDriver);
					
				} else if (gAnlType.equalsIgnoreCase(bundle.getString("ReissnerThinPlateHSI"))) { // [16] Reissner Mindlin Heterosis Thin Plate with Substitutive Integration
					dofLabels.addPointValue("Dz");
					dofLabels.addPointValue("Rx");
					dofLabels.addPointValue("Ry");
					elementType = "ParametricElementHSI";
					elementShape = "NULL";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "ReissnerMindlinThinPlate";
					meshModel.setProblemDriver(problemDriver);
					
				} else if (gAnlType.equalsIgnoreCase(bundle.getString("KirchhoffThinPlateMZC"))) { //[17] Kirchhoff MZC Thin Plate
					dofLabels.addPointValue("Dz");
					dofLabels.addPointValue("Rx");
					dofLabels.addPointValue("Ry");
					elementType = "ParametricElementMZC";
					elementShape = "NULL";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "Parametric";
					meshModel.setProblemDriver(problemDriver);
					
				} else if (gAnlType.equalsIgnoreCase(bundle.getString("KirchhoffThinPlateMZC-AI"))) { // [18] Kirchhoff MZC Thin Plate with Analytic Integration 
					dofLabels.addPointValue("Dz");
					dofLabels.addPointValue("Rx");
					dofLabels.addPointValue("Ry");
					elementType = "ThinPlateElementMZC";
					elementShape = "NULL";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "MZCThinPlate";
					meshModel.setProblemDriver(problemDriver);
					
				} else if (gAnlType.equalsIgnoreCase(bundle.getString("KirchhoffThinPlateBFS"))) { // [19] Kirchhoff BFS Thin Plate
					dofLabels.addPointValue("Dz");
					dofLabels.addPointValue("Rx");
					dofLabels.addPointValue("Ry");
					dofLabels.addPointValue("Wxy");
					elementType = "ParametricElementBFS";
					elementShape = "NULL";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "Parametric";
					meshModel.setProblemDriver(problemDriver);
					
				} else if (gAnlType.equalsIgnoreCase(bundle.getString("KirchhoffThinPlateBFS-AI"))) { // [20] Kirchhoff BFS Thin Plate with Analytic Integration 
					dofLabels.addPointValue("Dz");
					dofLabels.addPointValue("Rx");
					dofLabels.addPointValue("Ry");
					dofLabels.addPointValue("Wxy");
					elementType = "ThinPlateElementBFS";
					elementShape = "NULL";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "BFSThinPlate";
					meshModel.setProblemDriver(problemDriver);	
					
				} else if (gAnlType.equalsIgnoreCase(bundle.getString("KirchhoffThinPlateCKZ"))) { // [21] Kirchhoff CKZ Thin Plate
					dofLabels.addPointValue("Dz");
					dofLabels.addPointValue("Rx");
					dofLabels.addPointValue("Ry");
					elementType = "ParametricElementCKZ";
					elementShape = "NULL";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "Parametric";
					meshModel.setProblemDriver(problemDriver);
					
				} else if (gAnlType.equalsIgnoreCase(bundle.getString("KirchhoffThinPlateCKZ-AI"))) { // [22] Kirchhoff CKZ Thin Plate with Analytic Integration 
					dofLabels.addPointValue("Dz");
					dofLabels.addPointValue("Rx");
					dofLabels.addPointValue("Ry");
					elementType = "TriangularThinPlateCKZ";
					elementShape = "NULL";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "CKZThinPlate";
					meshModel.setProblemDriver(problemDriver);
					
				} else if (gAnlType.equalsIgnoreCase(bundle.getString("KirchhoffThinPlateCowper"))) { // [23] Kirchhoff Cowper Thin Plate
					dofLabels.addPointValue("Dz");
					dofLabels.addPointValue("Rx");
					dofLabels.addPointValue("Ry");
					dofLabels.addPointValue("Wxx");
					dofLabels.addPointValue("Wxy");
					dofLabels.addPointValue("Wyy");
					elementType = "ParametricElementCowper";
					elementShape = "NULL";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "Parametric";
					meshModel.setProblemDriver(problemDriver);
					
				} else if (gAnlType.equalsIgnoreCase(bundle.getString("KirchhoffThinPlateCowper-AI"))) { // [24] Kirchhoff Cowper Thin Plate with Analytic Integration 
					dofLabels.addPointValue("Dz");
					dofLabels.addPointValue("Rx");
					dofLabels.addPointValue("Ry");
					dofLabels.addPointValue("Wxx");
					dofLabels.addPointValue("Wxy");
					dofLabels.addPointValue("Wyy");
					elementType = "TriangularThinPlateCowper";
					elementShape = "NULL";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "CowperThinPlate";
					meshModel.setProblemDriver(problemDriver);
					
				} else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg1001"))) { // [101] Framed + Plane
					dofLabels.addPointValue("Dx");
					dofLabels.addPointValue("Dy");
					elementType = "ParametricElement";
					elementShape = "NULL";
					constitutiveModel = "LinearElasticConstModel";
					problemDriver = "Parametric";
					meshModel.setProblemDriver(problemDriver);					
				}

				// Making PointValues to vertex's map.
				BooleanPointValues restrVar = new BooleanPointValues();
				for (int i = 0; i < 6; i++) {
					restrVar.addPointValue(false);
				}
				
				DoublePointValues dualVar = new DoublePointValues();
				for (int i = 0; i < 6; i++) {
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
				
				
				// ..................................................................
				// Setting the analysis model to each face
				for (int i = 0; i < meshPlnSub.getFaceList().size(); i++) {
					Face face = meshPlnSub.getFaceList().get(i);
					face.setValue("ELEMENT", elementType);
					face.setValue("ANALYSISMODEL", gAnlType);
					face.setValue("CONSTMODEL", constitutiveModel);
					
					if (!elementShape.equalsIgnoreCase("NULL")) {
						face.setValue("SHAPE", elementShape);
					} else {
						face.setValue("SHAPE", (String) face.getValue("SHAPE"));
					}
					
					face.setValue("PROBLEMDRIVER", problemDriver);
					face.setValue("CROSSSECTION", bundle.getString("dlgCrossSec_msg26")); // Nenhuma
				}

				meshModel.setHasAttributes(true);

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
			}
		}
	}

// ****************************************************************************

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
