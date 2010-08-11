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
package br.ufmg.dees.insane.persistence;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.text.DecimalFormat;
import java.util.Observable;
import java.util.Observer;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.solution.DynamicEquilibriumPath;
import br.ufmg.dees.insane.solution.ModalVibration;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;

/**
 * A class representing PersistenceAsObject.
 * @author Marcos Fonseca, Samuel Penna, Roque Pitangueira, Flavio Fonseca, Carlos Belem
 * @since 25/09/2006, last modified March 2010
 */
public class PersistenceAsInsane implements Persistence, Observer {

	private String path = "";
	private String subPath = null;
	private String fileName = "model";
	private String simpleName = "model";
	private StepModel stepModel;
	private int loadCombinationCounter;
    private int cont = 0;
	private int printSteps = 1;
	private Combinable combinable;

	/** The Model of this persistence. */
	private Model model;

	/** The Solution of this persistence. */
	private Solution solution;

	/**
	 * Constructor of this class.
	 */
	public PersistenceAsInsane() {
		loadCombinationCounter = 0;
		printSteps = PersistenceAsXML.getPrintSteps();
	}

	/**
	 * Returns the Model of this application.
	 * @return The Model of this application.
	 */
	public Model getModel() {
		return (model);
	}

	/**
	 * Sets the Model of this application.
	 * @param m The Model of this application.
	 */
	public void setModel(Model m) {
		model = m;
	}

	/**
	 * Returns the Solution of this application.
	 * @return The Solution of this application.
	 */
	public Solution getSolution() {
		return (solution);
	}

	/**
	 * Sets the Solution of this application.
	 * @param s The Solution of this application.
	 */
	public void setSolution(Solution s) {
		solution = s;
	}

	/** {@inheritDoc} */
	
	public void fillInsaneFromFile(String file) {
		try {
			FileInputStream fin = new FileInputStream(file);
			ObjectInputStream ois = new ObjectInputStream(fin);
			Solution s = (Solution) ois.readObject();
			ois.close();
			fin.close();
			this.setSolution(s);
			this.setModel(this.getSolution().getAssembler().getModel());
			double loadFactor = 0;
			int stepLabel = 0;
			if (s instanceof StaticEquilibriumPath) {
				loadFactor = ((StaticEquilibriumPath) s).getStep().getLoadFactorTotal();
				stepLabel = ((StaticEquilibriumPath) s).getStep().getLabel();
			} else {
				loadFactor = 0;
				stepLabel = 0;
			}
			/**************************************************************************************************/
			stepModel = new StepModel(this.getModel(), solution, loadFactor, combinable);
			/**************************************************************************************************/
			stepModel.setStepLabel(stepLabel);
		} catch (IOException e) {
			e.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		}
	}

	/** {@inheritDoc} */
	
	public void fillFileFromModelOutputData() {
		try {
			FileOutputStream serialStream = new FileOutputStream(fileName);
			ObjectOutputStream stream = new ObjectOutputStream(serialStream);
			double loadFactor = 0;
			if (this.getSolution() instanceof StaticEquilibriumPath) {
				loadFactor = ((StaticEquilibriumPath) this.getSolution()).getStep().getLoadFactorTotal();
			} else {
				loadFactor = 0;
			}
			/**************************************************************************************************/
			stepModel = new StepModel(this.getModel(), solution, loadFactor, combinable);
			/**************************************************************************************************/
			stream.writeObject(this.getStepModel());
			serialStream.flush();
			DecimalFormat fmt = new DecimalFormat();
			fmt.applyPattern("000");
			System.out.println("File \"" + fileName + "\" successfully saved.\n");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/** {@inheritDoc} */
	
	public void update(Observable o, Object arg) {
		if (path.equals("")) {
			File newdir0 = new File("RESULTS");
			if (newdir0.mkdir()) {
			}
			File newdir1;
			if (subPath != null) {
				newdir1 = new File(newdir0.getAbsolutePath() + File.separator + subPath);
			} else {
				newdir1 = new File(newdir0.getAbsolutePath() + File.separator);
			}

			if (solution instanceof StaticEquilibriumPath) {
				DecimalFormat fmt = new DecimalFormat();
				fmt.applyPattern("000");
				fileName = newdir1.getAbsolutePath() + File.separator + model.getLabel() + "-STEP-" + fmt.format(((StaticEquilibriumPath) solution).getStep().getLabel()) + ".isn";
			}

			if (solution instanceof DynamicEquilibriumPath) {
				DecimalFormat fmt = new DecimalFormat();
				fmt.applyPattern("000");
				fileName = newdir1.getAbsolutePath() + File.separator + model.getLabel() + "-STEP-" + fmt.format(((DynamicEquilibriumPath) solution).getCurrentStep()) + ".isn";
			}

			if (solution instanceof SteadyState) {
				File newdir2 = new File(newdir1.getAbsolutePath() + File.separator + "Insane");
				newdir2.mkdir();
				fileName = newdir1.getAbsolutePath() + File.separator + model.getLabel() + "-LoadComb" + (model.getLoadCombinationsList().get(loadCombinationCounter)).getLabel() + ".isn";
				loadCombinationCounter++;
			}

			if (solution instanceof ModalVibration) {
				DecimalFormat fmt = new DecimalFormat();
				fmt.applyPattern("000");
				fileName = newdir1.getAbsolutePath() + File.separator + simpleName + "-MODE-" + fmt.format(((ModalVibration) solution).getCurrentMode()) + ".isn";
			}

			this.fillFileFromModelOutputData();
		} else {
			File newdirPath = new File(path);
			if (newdirPath.mkdir()) {
			}
			File newdir0 = new File(newdirPath.getAbsolutePath() + File.separator + "RESULTS");
			if (newdir0.mkdir()) {
			}
			
			File newdir1;
			if (subPath != null) {
				newdir1 = new File(newdir0.getAbsolutePath() + File.separator + subPath);
			} else {
				newdir1 = new File(newdir0.getAbsolutePath() + File.separator);
			}
			
			DecimalFormat fmt = new DecimalFormat();
			fmt.applyPattern("000");
			File newdir2;

			if (solution instanceof DynamicEquilibriumPath) {
				int loadCombNumber = Integer.parseInt(((DynamicEquilibriumPath) solution).getLoadCombination().getLabel());
				newdir2 = new File(newdir1.getAbsolutePath() + File.separator + "LoadCombination" + fmt.format(loadCombNumber));
			} else {
				newdir2 = newdir1;
			}
			if (newdir2.mkdir()) {
			}
			File newdir = new File(newdir2.getAbsolutePath() + File.separator + "InsaneBinObj");
			if (newdir.mkdir()) {
			}
			if (solution instanceof StaticEquilibriumPath) {

				if (((StaticEquilibriumPath) solution).getStep().getLabel() == cont) {
					fmt = new DecimalFormat();
					fmt.applyPattern("000");
					fileName = newdir.getAbsolutePath() + File.separator + simpleName + "-STEP-" + fmt.format(((StaticEquilibriumPath) solution).getStep().getLabel()) + ".isn";
					this.fillFileFromModelOutputData();
					cont += printSteps;
				}
			}

			if (solution instanceof DynamicEquilibriumPath) {
				fmt = new DecimalFormat();
				fmt.applyPattern("000");
				fileName = newdir.getAbsolutePath() + File.separator + simpleName + "-STEP-" + fmt.format(((DynamicEquilibriumPath) solution).getCurrentStep()) + ".isn";
				this.fillFileFromModelOutputData();
			}

			if (solution instanceof SteadyState) {
				fileName = newdir.getAbsolutePath() + File.separator + simpleName + "-LoadComb" + (model.getLoadCombinationsList().get(loadCombinationCounter)).getLabel() + ".isn";
				loadCombinationCounter++;
				this.fillFileFromModelOutputData();
			}

			if (solution instanceof ModalVibration) {
				fmt = new DecimalFormat();
				fmt.applyPattern("000");
				fileName = newdir.getAbsolutePath() + File.separator + simpleName + "-MODE-" + fmt.format(((ModalVibration) solution).getCurrentMode()) + ".isn";
				this.fillFileFromModelOutputData();
			}

			
		}
	}

	/**
	 * Returns step model.
	 * @return step model
	 */
	public StepModel getStepModel() {
		return stepModel;
	}

	/**
	 * Sets step model.
	 * @param stepModel step model
	 */
	public void setStepModel(StepModel stepModel) {
		this.stepModel = stepModel;
	}

	/**
	 * @return the path
	 */
	public String getPath() {
		return path;
	}

	/**
	 * @param path the path to set
	 */
	public void setPath(String path) {
		this.path = path;
	}

	/**
	 * @return the fileName
	 */
	public String getFileName() {
		return fileName;
	}

	/**
	 * @param fileName the fileName to set
	 */
	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	/**
	 * @return the simpleName
	 */
	public String getSimpleName() {
		return simpleName;
	}

	/**
	 * @param simpleName the simpleName to set
	 */
	public void setSimpleName(String simpleName) {
		this.simpleName = simpleName;
	}

	/**
	 * @return the loadCombinationCounter
	 */
	public int getLoadCombinationCounter() {
		return loadCombinationCounter;
	}

	/**
	 * @param loadCombinationCounter the loadCombinationConter to set
	 */
	public void setLoadCombinationCounter(int loadCombinationCounter) {
		this.loadCombinationCounter = loadCombinationCounter;
	}

	/**
	 * Return the combinable.
	 * @return the combinable
	 */
	public Combinable getCombinable() {
		return combinable;
	}

	/**
	 * @param combinable the combinable to set
	 */
	public void setCombinable(Combinable combinable) {
		this.combinable = combinable;
	}

	/**
	 * @return the subPath
	 */
	public String getSubPath() {
		return subPath;
	}

	/**
	 * @param subPath the subPath to set
	 */
	public void setSubPath(String subPath) {
		this.subPath = subPath;
	}

}
