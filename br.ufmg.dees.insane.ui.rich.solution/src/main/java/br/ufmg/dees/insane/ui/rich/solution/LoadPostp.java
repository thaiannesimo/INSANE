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

package br.ufmg.dees.insane.ui.rich.solution;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.io.FileInputStream;
import java.io.ObjectInputStream;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.ModelList;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.parser.FemModelToPostpModel;
import br.ufmg.dees.insane.persistence.PersistenceAsInsane;
import br.ufmg.dees.insane.persistence.StepModel;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;

/**
 * This Class loads the insane postprocessor.
 * @author Samuel Penna, Roque Pitangueira
 * @since 14/12/2006
 */
public class LoadPostp implements Runnable {

	private String savePath;
	private String saveName;
	private String solutionType;
	private boolean isPathSet;

	/**
	 * Contructor.
	 */
	public LoadPostp() {
	}

	/** {@inheritDoc} */
	@Override
	public void run() {
		try {
			InsaneInterface frame = new InsaneInterface(null);
			frame.validate();
			// Centers the window
			Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
			Dimension frameSize = frame.getSize();
			if (frameSize.height > screenSize.height) {
				frameSize.height = screenSize.height;
			}
			if (frameSize.width > screenSize.width) {
				frameSize.width = screenSize.width;
			}
			frame.setLocation((screenSize.width - frameSize.width) / 2, (screenSize.height - frameSize.height) / 2);
			frame.setVisible(true);

			if (isPathSet) {
				if (solutionType.equals("SteadyState")) {
					String aux = saveName.replace(".isn", "");
					Object objAux = new Object();
					try {
						ObjectInputStream stream = new ObjectInputStream(new FileInputStream(PersistenceAsInsane.getFileName()));
						objAux = stream.readObject();
					} catch (Exception exc) {
						Toolkit.getDefaultToolkit().beep();
						JOptionPane.showMessageDialog(frame, "Couldn't open file!", "Error Message", JOptionPane.ERROR_MESSAGE);
					}
					if (objAux instanceof StepModel) {
						FemModel femModel = (FemModel) ((StepModel) objAux).getModel();
						FemModelToPostpModel parserPostpModel = new FemModelToPostpModel(femModel);
						PostpModel postpModelMesh = new PostpModel();
						postpModelMesh.addStep(parserPostpModel.getStepPostp());
						postpModelMesh.setLabel(aux);
						ModelList.getModelList().remove(postpModelMesh.getLabel());
						ModelList.getModelList().put(postpModelMesh.getLabel(), postpModelMesh);

						InternalInterfacePostp intFrame = new InternalInterfacePostp();
						intFrame.validate();
						intFrame.setPostpModel(postpModelMesh);
						intFrame.setModel(postpModelMesh.getStepList().get(0));
						intFrame.setTitle(postpModelMesh.getLabel());
						frame.addInternalFrame(intFrame);
						intFrame.toFront();
						intFrame.setInitialInterface();
					} else {
						JOptionPane.showMessageDialog(frame, "Couldn't open file!", "Error Message", JOptionPane.ERROR_MESSAGE);
					}
				}

				if (solutionType.equals("EquilibriumPath")) {

				}
			}

		} catch (Exception e) {
			System.out.println("Thread error Load Postp");
		}
	}

	/**
	 * @return the savePath
	 */
	public String getSavePath() {
		return savePath;
	}

	/**
	 * @param savePath the savePath to set
	 */
	public void setSavePath(String savePath) {
		this.savePath = savePath;
	}

	/**
	 * @return the saveName
	 */
	public String getSaveName() {
		return saveName;
	}

	/**
	 * @param saveName the saveName to set
	 */
	public void setSaveName(String saveName) {
		this.saveName = saveName;
	}

	/**
	 * @return the solutionType
	 */
	public String getSolutionType() {
		return solutionType;
	}

	/**
	 * @param solutionType the solutionType to set
	 */
	public void setSolutionType(String solutionType) {
		this.solutionType = solutionType;
	}

	/**
	 * @return the isPathSet
	 */
	public boolean isPathSet() {
		return isPathSet;
	}

	/**
	 * @param isPathSet the isPathSet to set
	 */
	public void setPathSet(boolean isPathSet) {
		this.isPathSet = isPathSet;
	}

}
