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
package br.ufmg.dees.insane.ui.rich.full;

import java.awt.Toolkit;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ResourceBundle;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.WindowConstants;
import javax.swing.event.InternalFrameEvent;
import javax.swing.event.InternalFrameListener;

import br.ufmg.dees.insane.commons.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.dialogs.DrawingAreaSettingsDialog;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.ModelList;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.geoJOGL.FramedStaticLinearInternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLFile;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLViewState;

/**
 * @author Jale
 * 
 */
public class OpenNewFrameGeoModelCommand implements Command {

	private InsaneInterface frame;
	private JFileChooser fileChooser;
	private ResourceBundle bundle;

	private NewStartMenuDialog dialog;
	private boolean hasDialog;

	/**
	 * @param parent
	 *            The InternalInterface
	 */
	public OpenNewFrameGeoModelCommand(InsaneInterface parent) {
		this.frame = parent;
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
	}

	/**
	 * @param parent
	 *            The InternalInterface
	 * @param dialog
	 *            The NewStartMenuDialog
	 */
	public OpenNewFrameGeoModelCommand(InsaneInterface parent, NewStartMenuDialog dialog) {
		this.frame = parent;
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		this.dialog = dialog;
		this.hasDialog = true;
	}


	/**
	 * Makes the model.
	 */
	public void execute() {

		if (ModelList.getModelList().size() == 0) {
			fileChooser = new JFileChooser();
			String s = bundle.getString("dlgModelName_msg1");
			fileChooser.setSelectedFile(new File(s));
			fileChooser.setFileFilter(new ExtensionFileFilter("igeo",
					"INSANE-PREP Files"));
			fileChooser.setDialogTitle(bundle.getString("dlgModelName_msg0"));
			fileChooser.setApproveButtonText(bundle.getString("btnOk"));

			int optionButton = fileChooser.showDialog(frame, null);

			if (optionButton == JFileChooser.APPROVE_OPTION) {
				String modelName = fileChooser.getSelectedFile().getName();
				String path = fileChooser.getSelectedFile().getPath();
				frame.setPath(path);

				FramedStaticLinearInternalInterfaceGeoJOGL intFrame = new FramedStaticLinearInternalInterfaceGeoJOGL();
				intFrame.setPath(path);
				intFrame.setModelName(modelName);

				((FramedStaticLinearInternalInterfaceGeoJOGL) intFrame)
				.getModel().setId(modelName);

				// Saving the model.
				save(intFrame, path, modelName);

			} else {
				this.frame.getStatusBar().addText(
						bundle.getString("cmdNew_msg3"));
			}
		}
	}

	/**
	 * Writes model on disc using a FileOutputStream and an ObjectOutputStream.
	 */
	private void save(FramedStaticLinearInternalInterfaceGeoJOGL parent,
			String path, String label) {
		if (parent instanceof FramedStaticLinearInternalInterfaceGeoJOGL) {
			Object objAux = new Object();
			try {
				ObjectInputStream stream = new ObjectInputStream(
						new FileInputStream(fileChooser.getSelectedFile()));
				objAux = stream.readObject();
			} catch (Exception exc) {
			} 

			if (objAux instanceof GeoJOGLFile) {
				GeoJOGLFile file = (GeoJOGLFile) objAux;

				HalfEdgeDataStructure dataStructure = file.getDataStructure();
				if ((dataStructure.getFacesList().size() == 0) || ((dataStructure.getFacesList().size() == 1) & dataStructure.getFacesList().get(0) == null)) {

					dataStructure.setId(fileChooser.getSelectedFile().getName()
							.replaceAll(".igeo", ""));

					if (ModelList.getModelList().containsKey(dataStructure.getId())) {
						if (hasDialog) {
							this.dialog.dispose();
						}
						ModelList.getModelList().remove(dataStructure.getId());
						ModelList.getModelList().put(dataStructure.getId(),
								dataStructure);
						FramedStaticLinearInternalInterfaceGeoJOGL intFrame = new FramedStaticLinearInternalInterfaceGeoJOGL();
						intFrame.validate();
						((IViewJOGL) intFrame.getView()).getControllerJOGL()
						.setDataStructure(dataStructure);
						//((IViewJOGL) intFrame.getView()).setViewStateJOGL(file
						//		.getViewState());
						intFrame.toFront();
						intFrame.getView().getControllerJOGL().fit();
						frame.getItemSave().setVisible(true);
						frame.getItemSaveAs().setVisible(true);
						intFrame.setPath(path);
						//frame.getItemNew().setCommand(new NewJOGLFrameModelCommand(frame));

						String message = "A model with same name was found and overrided!";
						JOptionPane.showMessageDialog(intFrame.getOwner(), message,
								"Warning", JOptionPane.INFORMATION_MESSAGE);
					} else {
						if (hasDialog) {
							this.dialog.dispose();
						}
						dataStructure.setId(fileChooser.getSelectedFile().getName()
								.replaceAll(".igeo", ""));
						ModelList.getModelList().put(dataStructure.getId(),
								dataStructure);
						FramedStaticLinearInternalInterfaceGeoJOGL intFrame = new FramedStaticLinearInternalInterfaceGeoJOGL();
						intFrame.validate();
						((IViewJOGL) intFrame.getView()).getControllerJOGL()
						.setDataStructure(dataStructure);
						//((IViewJOGL) intFrame.getView()).setViewStateJOGL(file
						//		.getViewState());
						intFrame.setTitle("INSANE " + InsaneProperties.getVersion() + " - " + dataStructure.getId());
						frame.addInternalFrame(intFrame);
						frame.getItemSave().setVisible(true);
						frame.getItemSaveAs().setVisible(true);
						frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
						frame.addWindowListener(new WindowListener() {
							
							public void windowOpened(WindowEvent e) {
								// TODO Auto-generated method stub
								
							}
							
							public void windowIconified(WindowEvent e) {
								// TODO Auto-generated method stub
								
							}
							
							public void windowDeiconified(WindowEvent e) {
								// TODO Auto-generated method stub
								
							}
							
							public void windowDeactivated(WindowEvent e) {
								// TODO Auto-generated method stub
								
							}
							
							public void windowClosing(WindowEvent e) {
								// TODO Auto-generated method stub
								
							}
							
							public void windowClosed(WindowEvent e) {
								// TODO Auto-generated method stub
								
							}
							
							public void windowActivated(WindowEvent e) {
								// TODO Auto-generated method stub
								
							}
						});
						intFrame.setPath(path);
						//frame.getItemNew().setCommand(new NewJOGLFrameModelCommand(frame));
						intFrame.toFront();
						((IViewJOGL) intFrame.getView()).getControllerJOGL().fit();
					}
				} else {
					JOptionPane.showMessageDialog(parent,
							bundle.getString("dlgModelName_msg6"), 
							bundle.getString("dlgErrorMsg"),
							JOptionPane.ERROR_MESSAGE);
				}

			} else {
				if (hasDialog) {
					this.dialog.dispose();
				}
				frame.addInternalFrame(parent);
				frame.getItemSave().setVisible(true);
				frame.getItemSaveAs().setVisible(true);
				//frame.getItemNew().setCommand(new NewJOGLFrameModelCommand(frame));

				// Opening a dialog to set the limits.
				DrawingAreaSettingsDialog dlg = new DrawingAreaSettingsDialog(
						parent);
				dlg.setVisible(true);
				try {
					if (hasDialog) {
						this.dialog.dispose();
					}
					File modelFile = new File(path);
					modelFile.mkdir();

					FileOutputStream serialStream = new FileOutputStream(path
							+ File.separator + label + ".igeo");
					parent.setPath(path
							+ File.separator + label + ".igeo");
					ObjectOutputStream stream = new ObjectOutputStream(
							serialStream);

					HalfEdgeDataStructure dataStructure = ((IViewJOGL) parent
							.getView()).getControllerJOGL().getDataStructure();
					GeoJOGLViewState viewState = (GeoJOGLViewState) ((IViewJOGL) parent
							.getView()).getViewStateJOGL();
					GeoJOGLFile geofile = new GeoJOGLFile(dataStructure,
							viewState);

					stream.writeObject(geofile);
					serialStream.flush();
					parent.setTitle("INSANE " + InsaneProperties.getVersion()
							+ " - " + parent.getModelName());
				} catch (Exception exc) {
					Toolkit.getDefaultToolkit().beep();
					JOptionPane.showMessageDialog(parent,
							"Couldn't save file!", "Error Message",
							JOptionPane.ERROR_MESSAGE);
				}
			}
		}
	}

	/**
	 * Impossible to undo - Not implemented.
	 */
	public void undo() {
	}

	/**
	 * Impossible to redo - Not implemented.
	 */
	public void redo() {
	}

	/**
	 * @param frame
	 *            the frame to set
	 */
	public void setFrame(InsaneInterface frame) {
		this.frame = frame;
	}

}
