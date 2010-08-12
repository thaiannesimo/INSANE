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
package br.ufmg.dees.insane.ui.rich.postpJOGL.view.command;

import java.io.File;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.persistence.PersistenceHalfEdgeAsXML;
import br.ufmg.dees.insane.ui.rich.postpJOGL.InternalInterfacePostpJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.model.PostpModel;
import br.ufmg.dees.insane.ui.rich.postpJOGL.model.StepPostp;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpJOGLView;

/**
 * This class is an implementation of the interface Command. It's unabled to undo or redo. Its
 * "execute" method fills the current fem model with the data from a XML file in a given file.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since 19/10/2008
 */
public class ImportPostpXMLCommandJOGL implements Command {

	private InsaneInterface owner;
	private String path = null;
	private String modelName = null;
	private JFileChooser fileChooser = new JFileChooser();
	private ExtensionFileFilter filter = new ExtensionFileFilter(new String[] { "xml" }, "INSANE Files");
	//private PostpModel postpModelMesh;
	private boolean validFile;

	/**
	 * Creates new ImportXMLCommand and sets the FileFilter of FileChooser.
	 * 
	 * @param parent The JFrame parent.
	 */
	public ImportPostpXMLCommandJOGL(InsaneInterface parent) {
		this.owner = parent;
		fileChooser.setFileFilter(filter);
	}

	/**
	 * Creates new ImportXMLCommand and sets the FileFilter of FileChooser.
	 * 
	 * @param parent The JFrame parent.
	 */
	public ImportPostpXMLCommandJOGL(InsaneInterface parent, String path, String modelName) {
		this.owner = parent;
		this.fileChooser.setFileFilter(filter);
		this.path = path;
		this.modelName = modelName;
	}
	
	/**
	 * Calls the file chooser an encode the fem model as a XML file.
	 * 
	 * @throws Exception
	 */
	public void execute() {
		validFile = false;
		while (!validFile) {
			int retVal = fileChooser.showOpenDialog(owner);
			if (retVal == JFileChooser.APPROVE_OPTION) {
				// Checks if the file exists and is readable
				File file = fileChooser.getSelectedFile();
				if (file.exists() && file.isFile() && file.canRead()) {
					validFile = true;
				} else {
					JOptionPane.showMessageDialog(owner, "File \"" + fileChooser.getSelectedFile().getPath() + "\" doesn't exist.", "Error Message", JOptionPane.ERROR_MESSAGE);
				}
			} else {
				return;
			}
		}

//		if (fileChooser.getSelectedFile() != null) {
//			path = fileChooser.getSelectedFile().getAbsolutePath();
//			parentPath = fileChooser.getSelectedFile().getParent();
//			name = fileChooser.getSelectedFile().getName();
//			saveToPathTextField.setText(parentPath);
//			loadPathTextField.setText(path);
//			try {
//				persistence.fillInsaneFromFile(path);
//			} catch (Exception e) {
//				e.printStackTrace();
//			}
//		}
//		
//		savePath = parentPath;
//		saveName = name;
		
		PersistenceHalfEdgeAsXML p = new PersistenceHalfEdgeAsXML();
		HalfEdgeDataStructure hemodel = new HalfEdgeDataStructure();
		try {
			String pathFile = "";
			//if(path==null &&modelName==null){
				pathFile = fileChooser.getSelectedFile().getAbsolutePath();
			//} else{
			//	pathFile = path+File.separator+modelName;
			//}
			
			
			String e = path+File.separator+modelName;
			
			p.fillInsaneFromFile(pathFile);
			hemodel = p.getHeModel();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		//hemodel.setId(fileChooser.getSelectedFile().getName());
		//System.out.println(hemodel.getId());
		
		InternalInterfacePostpJOGL intFrame = new InternalInterfacePostpJOGL();
		intFrame.setPath(fileChooser.getSelectedFile().getPath());
		intFrame.setModelName(fileChooser.getSelectedFile().getName());
		intFrame.validate();
		PostpModel postpModel = new PostpModel();
		StepPostp step = new StepPostp();
		step.setLabel(fileChooser.getSelectedFile().getName());
		step.setModel(hemodel);
		postpModel.getModelList().add(step);
		intFrame.setPostpModel(postpModel);
		intFrame.setModel(hemodel);
		intFrame.setTitle(hemodel.getId());
		this.owner.addInternalFrame(intFrame);
		intFrame.toFront();
		
//		Object objAux = new Object();
//		try {
//			ObjectInputStream stream = new ObjectInputStream(new FileInputStream(fileChooser.getSelectedFile()));
//			objAux = stream.readObject();
//		} catch (Exception exc) {
//			Toolkit.getDefaultToolkit().beep();
//			JOptionPane.showMessageDialog(owner, "Couldn't open file!", "Error Message", JOptionPane.ERROR_MESSAGE);
//		}
//		
//		if (objAux instanceof StepModel) {
//			// Creating the parser to set the model
//			FemModel femModel = (FemModel) ((StepModel) objAux).getModel();
//			Solution solution = ((StepModel) objAux).getSolution();
//
//			ParserState parserState = new ParserState();
//			parserState.setInternalVariableOn(owner.getImportSettings().isInternalVariableOn());
//			parserState.setInternalDualVariableOn(owner.getImportSettings().isInternalDualVariableOn());
//			parserState.setExtrapolatedInternalVariableOn(owner.getImportSettings().isExtrapolatedInternalVariableOn());
//			parserState.setExtrapolatedInternalDualVariableOn(owner.getImportSettings().isExtrapolatedInternalDualVariableOn());
//
//			FemModelToPostpModel parserPostpModel = new FemModelToPostpModel(femModel, solution);
//			parserPostpModel.setParserState(parserState);
//
//			postpModelMesh = new PostpModel();
//			try {
//				postpModelMesh.addStep(parserPostpModel.getStepPostp());
//			} catch (Exception e) {
//				e.printStackTrace();
//			}
//			postpModelMesh.setLabel(fileChooser.getSelectedFile().getName().replaceAll(".isn", ""));
//
//			// Creating the internal frame
//			InternalInterfacePostpJOGL intFrame = new InternalInterfacePostpJOGL();
//			((PostpJOGLView) intFrame.getView()).getViewStateJOGL().setPath(fileChooser.getSelectedFile().getPath());
//			((PostpJOGLView) intFrame.getView()).getViewStateJOGL().setName(fileChooser.getSelectedFile().getName());
//			intFrame.validate();
//			intFrame.setPostpModel(postpModelMesh);
//			intFrame.setModel(postpModelMesh.getStepList().get(0));
//			intFrame.setTitle(postpModelMesh.getLabel());
//			this.owner.addInternalFrame(intFrame);
//			intFrame.toFront();
//			((PostpJOGLView) intFrame.getView()).getControllerJOGL().fit();
//			
//			/***************************************************************/
//			intFrame.setCombinable(((StepModel) objAux).getCombinable());
//			/***************************************************************/
//			
//			if (ModelList.getModelList().containsKey(postpModelMesh.getLabel())) {
//				ModelList.getModelList().remove(postpModelMesh.getLabel());
//				ModelList.getModelList().put(postpModelMesh.getLabel(), postpModelMesh);
//				String message = "A model with same name was found and overrided!";
//				JOptionPane.showMessageDialog(owner, message, "Warning", JOptionPane.INFORMATION_MESSAGE);
//
//			} else {
//				ModelList.getModelList().put(postpModelMesh.getLabel(), postpModelMesh);
//			}
//
//		}
//		 else if (objAux instanceof PlotModel) {
//		 PlotModel xyPlot = (PlotModel) objAux;
//		 InternalInterfaceXYZPlotJOGL intFrame = new InternalInterfaceXYZPlotJOGL();
//		 intFrame.validate();
//		 intFrame.setModel(xyPlot);
//		 intFrame.setTitle(xyPlot.getTitle());
//		 this.owner.addInternalFrame(intFrame);
//		 intFrame.toFront();
//		 intFrame.getView().getController().fit();
//		 }

//		 this.owner.setInitialInterface();

	}

	/**
	 * Impossible to undo - not implemented.
	 */
	public void undo() {
	}

	/**
	 * Impossible to redo - not implemented.
	 */
	public void redo() {
	}

}
