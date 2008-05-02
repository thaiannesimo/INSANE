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
package br.ufmg.dees.insane.model.femModel;

import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.load.LoadCombination;
import br.ufmg.dees.insane.model.femModel.load.Loading;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;
import br.ufmg.dees.insane.util.scalarFunction.ScalarFunction;

/**
 * A class representing a FEM model.
 *
 * @author Flavio Fonseca, Roque Pitangueira, Luciana Camara
 * @since September 2003, last modified September 2007
 * @see Node
 * @see Element
 * @see AnalysisModel
 * @see ContinuousPointModel
 * @see Shape
 * @see Degeneration
 * @see ProblemDriver 
 * @see MaterialMedia
 **/

public class FemModel extends Observable implements java.io.Serializable, Model {

	private static final long serialVersionUID = 1L;

	/** This FemModel's Nodes list. */
	private final ArrayList<Node> nodes = new ArrayList<Node>();

	/** This FemModel's Elements list. */
	private final ArrayList<Element> elements = new ArrayList<Element>();

	/** This FemModel's AnalysisModel list. */
	private final ArrayList<AnalysisModel> analysisModels = new ArrayList<AnalysisModel>();

	/** This FemModel's ContinuousPointModel list. */
	private final ArrayList<ContinuousPointModel> continuousPointModels = new ArrayList<ContinuousPointModel>();

	/** This FemModel's Shapes list. */
	private final ArrayList<Shape> shapes = new ArrayList<Shape>();

	/** This FemModel's current loadCombination. */
	private String currentLoadCombination;

	/** This FemModel's loadCombination list. */
	private final ArrayList<LoadCombination> loadCombinations = new ArrayList<LoadCombination>();

	/** This FemModel's loading list. */
	private final ArrayList<Loading> loadings = new ArrayList<Loading>();

	/** This FemModel's scalarFunction list. */
	private final ArrayList<ScalarFunction> scalarFunctions = new ArrayList<ScalarFunction>();

	/** This FemModel's ProblemDriver. */
	private ProblemDriver probDriver;

	/** This FemModel's global AnalysisModel. */
	private AnalysisModel globalAnalysisModel;

	/** This FemModel's Degeneration list.*/
	private final ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();

	/** This FemModel's Materials list.*/
	private final ArrayList<Material> materials = new ArrayList<Material>();

	/** This FemModel's ConstitutiveModel list.*/
	private final ArrayList<ConstitutiveModel> constitutiveModels = new ArrayList<ConstitutiveModel>();

	/** {@inheritDoc} */
	@Override
	public int getNumberOfLoadCombinations() {
		return (loadCombinations.size());
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<LoadCombination> getLoadCombinationsList() {
		return (loadCombinations);
	}

	/** {@inheritDoc} */
	@Override
	public LoadCombination getLoadCombination(String a) {
		LoadCombination lc;
		ListIterator<LoadCombination> lcs = loadCombinations.listIterator();
		while (lcs.hasNext()) {
			lc = lcs.next();
			if (lc.getLabel().equals(a)) {
				return (lc);
			}
		}
		return (null);
	}

	/** {@inheritDoc} */
	@Override
	public void add(LoadCombination a) {
		loadCombinations.add(a);
	}

	/** {@inheritDoc} */
	@Override
	public void remove(LoadCombination a) {
		LoadCombination lc;
		ListIterator<LoadCombination> lcs = loadCombinations.listIterator();
		while (lcs.hasNext()) {
			lc = lcs.next();
			if (lc.getLabel().equals(a.getLabel())) {
				loadCombinations.remove(lc);
			}
		}
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfScalarFunctions() {
		return (scalarFunctions.size());
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<ScalarFunction> getScalarFunctionsList() {
		return (scalarFunctions);
	}

	/** {@inheritDoc} */
	@Override
	public ScalarFunction getScalarFunction(String a) {
		ScalarFunction sf;
		ListIterator<ScalarFunction> sfs = scalarFunctions.listIterator();
		while (sfs.hasNext()) {
			sf = sfs.next();
			if (sf.getLabel().equals(a)) {
				return (sf);
			}
		}
		return (null);
	}

	/** {@inheritDoc} */
	@Override
	public void add(ScalarFunction a) {
		scalarFunctions.add(a);
	}

	/** {@inheritDoc} */
	@Override
	public void remove(ScalarFunction a) {
		ScalarFunction sf;
		ListIterator<ScalarFunction> sfs = scalarFunctions.listIterator();
		while (sfs.hasNext()) {
			sf = sfs.next();
			if (sf.getLabel().equals(a.getLabel())) {
				loadCombinations.remove(sf);
			}
		}
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfLoading() {
		return (loadings.size());
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<Loading> getLoadingList() {
		return (loadings);
	}

	/** {@inheritDoc} */
	@Override
	public Loading getLoading(String a) {
		Loading loading;
		ListIterator<Loading> lcs = loadings.listIterator();
		while (lcs.hasNext()) {
			loading = lcs.next();
			if (loading.getLabel().equals(a)) {
				return (loading);
			}
		}
		return (null);
	}

	/** {@inheritDoc} */
	@Override
	public void add(Loading a) {
		if (loadings.isEmpty()) {
			loadings.add(a);
			return;
		} else {
			Loading lc;
			ListIterator<Loading> lcs = loadings.listIterator();
			while (lcs.hasNext()) {
				lc = lcs.next();
				if (!lc.getLabel().equals(a.getLabel())) {
					loadings.add(a);
					return;
				}
			}
		}
	}

	/** {@inheritDoc} */
	@Override
	public void remove(Loading a) {
		Loading lc;
		ListIterator<Loading> lcs = loadings.listIterator();
		while (lcs.hasNext()) {
			lc = lcs.next();
			if (lc.getLabel().equals(a.getLabel())) {
				loadings.remove(lc);
			}
		}
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfElements() {
		return (elements.size());
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<Element> getElementsList() {
		return (elements);
	}

	/** {@inheritDoc} */
	@Override
	public Element getElement(String a) {
		Element elm;
		ListIterator<Element> elms = elements.listIterator();
		while (elms.hasNext()) {
			elm = elms.next();
			if (elm.getLabel().equals(a)) {
				return (elm);
			}
		}
		return (null);
	}

	/** {@inheritDoc} */
	@Override
	public void add(Element a) {
		elements.add(a);
	}

	/** {@inheritDoc} */
	@Override
	public void remove(Element a) {
		Element elm;
		ListIterator<Element> elms = elements.listIterator();
		while (elms.hasNext()) {
			elm = elms.next();
			if (elm.getLabel().equals(a.getLabel())) {
				elements.remove(elm);
			}
		}
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfNodes() {
		return (nodes.size());
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<Node> getNodesList() {
		return (nodes);
	}

	/** {@inheritDoc} */
	@Override
	public Node getNode(String a) {
		Node node;
		ListIterator<Node> nds = nodes.listIterator();
		while (nds.hasNext()) {
			node = nds.next();
			if (node.getLabel().equals(a)) {
				return (node);
			}
		}
		return (null);
	}

	/** {@inheritDoc} */
	@Override
	public Node getNode(double x, double y) {
		Node node;
		ListIterator<Node> nds = nodes.listIterator();
		while (nds.hasNext()) {
			node = nds.next();
			if (node.getPoint().getX() == x && node.getPoint().getY() == y && node.getPoint().getZ() == 0) {
				return (node);
			}
		}
		return (null);
	}

	/** {@inheritDoc} */
	@Override
	public Node getNode(double x, double y, double z) {
		Node node;
		ListIterator<Node> nds = nodes.listIterator();
		while (nds.hasNext()) {
			node = nds.next();
			if (node.getPoint().getX() == x && node.getPoint().getY() == y && node.getPoint().getZ() == z) {
				return (node);
			}
		}
		return (null);
	}

	/** {@inheritDoc} */
	@Override
	public void add(Node a) {
		nodes.add(a);
	}

	/** {@inheritDoc} */
	@Override
	public void remove(Node a) {
		Node node;
		ListIterator<Node> nds = nodes.listIterator();
		while (nds.hasNext()) {
			node = nds.next();
			if (node.getLabel().equals(a.getLabel())) {
				nodes.remove(node);
			}
		}
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfAnalysisModels() {
		return (analysisModels.size());
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfContinuousPointModels() {
		return (continuousPointModels.size());
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<AnalysisModel> getAnalysisModelsList() {
		return (analysisModels);
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<ContinuousPointModel> getContinuousPointModelsList() {
		return (continuousPointModels);
	}

	/** {@inheritDoc} */
	@Override
	public AnalysisModel getAnalysisModel(String a) {
		AnalysisModel am;
		ListIterator<AnalysisModel> ams = analysisModels.listIterator();
		while (ams.hasNext()) {
			am = ams.next();
			if (am.getLabel().equals(a)) {
				return (am);
			}
		}
		return (null);
	}

	/** {@inheritDoc} */
	@Override
	public ContinuousPointModel getContinuousPointModel(String a) {
		ContinuousPointModel am;
		ListIterator<ContinuousPointModel> ams = continuousPointModels.listIterator();
		while (ams.hasNext()) {
			am = ams.next();
			if (am.getLabel().equals(a)) {
				return (am);
			}
		}
		return (null);
	}

	/** {@inheritDoc} */
	@Override
	public void add(AnalysisModel a) {
		AnalysisModel anl;
		ListIterator<AnalysisModel> anls = analysisModels.listIterator();

		if (!anls.hasNext()) {
			analysisModels.add(a);
		} else {
			while (anls.hasNext()) {
				anl = anls.next();
				if (anl.getLabel().equals(a.getLabel())) {
					return;
				}
			}
			analysisModels.add(a);
		}
	}

	/** {@inheritDoc} */
	@Override
	public void add(ContinuousPointModel a) {
		ContinuousPointModel anl;
		ListIterator<ContinuousPointModel> anls = continuousPointModels.listIterator();

		if (!anls.hasNext()) {
			continuousPointModels.add(a);
		} else {
			while (anls.hasNext()) {
				anl = anls.next();

				if (anl.getLabel().equals(a.getLabel())) {
					return;
				}
			}
			continuousPointModels.add(a);
		}
	}

	/** {@inheritDoc} */
	@Override
	public void remove(AnalysisModel a) {
		AnalysisModel anl;
		ListIterator<AnalysisModel> anls = analysisModels.listIterator();
		while (anls.hasNext()) {
			anl = anls.next();
			if (anl.getLabel().equals(a.getLabel())) {
				analysisModels.remove(anl);
			}
		}
	}

	/** {@inheritDoc} */
	@Override
	public void remove(ContinuousPointModel a) {
		ContinuousPointModel anl;
		ListIterator<ContinuousPointModel> anls = continuousPointModels.listIterator();
		while (anls.hasNext()) {
			anl = anls.next();
			if (anl.getLabel().equals(a.getLabel())) {
				continuousPointModels.remove(anl);
			}
		}
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfShapes() {
		return (shapes.size());
	}

	/** {@inheritDoc} */
	@Override
	public Shape getShape(String a) {
		Shape shape;
		ListIterator<Shape> shps = shapes.listIterator();
		while (shps.hasNext()) {
			shape = shps.next();
			if (shape.getType().equals(a)) {
				return (shape);
			}
		}
		return (null);
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<Shape> getShapesList() {
		return (shapes);
	}

	/** {@inheritDoc} */
	@Override
	public void add(Shape a) {
		Shape shp;
		ListIterator<Shape> shps = shapes.listIterator();

		if (!shps.hasNext()) {
			shapes.add(a);
		} else {
			while (shps.hasNext()) {
				shp = shps.next();

				if (shp.getType().equals(a.getType())) {
					return;
				}
			}
			shapes.add(a);
		}
	}

	/** {@inheritDoc} */
	@Override
	public AnalysisModel getGlobalAnalysisModel() {
		return (globalAnalysisModel);
	}

	/** {@inheritDoc} */
	@Override
	public void setGlobalAnalysisModel(AnalysisModel a) {
		globalAnalysisModel = a;
	}

	/** {@inheritDoc} */
	@Override
	public ProblemDriver getProblemDriver() {
		return (probDriver);
	}

	/** {@inheritDoc} */
	@Override
	public void setProblemDriver(ProblemDriver a) {
		probDriver = a;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<Degeneration> getDegenerationsList() {
		return (degenerations);
	}

	/** {@inheritDoc} */
	@Override
	public void add(Degeneration dg) {
		this.degenerations.add(dg);
	}

	/** {@inheritDoc} */
	@Override
	public Degeneration getDegeneration(String label) {
		ListIterator<Degeneration> degenerations = this.getDegenerationsList().listIterator();
		while (degenerations.hasNext()) {
			Degeneration dg = degenerations.next();
			if (dg.getOriginalLabel().equals(label)) {
				return dg;
			}
		}
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public void add(ConstitutiveModel cm) {
		this.constitutiveModels.add(cm);
	}

	/** {@inheritDoc} */
	@Override
	public void add(Material mat) {
		this.materials.add(mat);
	}

	/** {@inheritDoc} */
	@Override
	public ConstitutiveModel getConstitutiveModel(String label) {
		ListIterator<ConstitutiveModel> cms = this.getConstitutiveModelsList().listIterator();
		while (cms.hasNext()) {
			ConstitutiveModel cm = cms.next();
			if (cm.getLabel().equals(label)) {
				return cm;
			}
		}
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<ConstitutiveModel> getConstitutiveModelsList() {
		return this.constitutiveModels;
	}

	/** {@inheritDoc} */
	@Override
	public Material getMaterial(String label) {
		ListIterator<Material> mats = this.getMaterialsList().listIterator();
		while (mats.hasNext()) {
			Material mat = mats.next();
			if (mat.getLabel().equals(label)) {
				return mat;
			}
		}
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<Material> getMaterialsList() {
		return this.materials;
	}

	/** {@inheritDoc} */
	@Override
	public void clearAll() {
		nodes.clear();
		elements.clear();
		analysisModels.clear();
		shapes.clear();
	}

	/** {@inheritDoc} */
	@Override
	public void cleanResults() {
		ListIterator<Node> i = nodes.listIterator();
		while (i.hasNext()) {
			Node no = i.next();
			no.cleanResults();
		}
	}

	/** {@inheritDoc} */
	@Override
	public void update() throws Exception {
		this.setChanged();
		this.hasChanged();
		this.notifyObservers(this);
		ListIterator<Element> elements = this.getElementsList().listIterator();
		while (elements.hasNext()) {
			Element elm = elements.next();
			elm.update();
		}
	}

	/** {@inheritDoc} */
	@Override
	public synchronized void addObserver(Observer arg0) {
		super.addObserver(arg0);
	}

	/** {@inheritDoc} */
	@Override
	public synchronized void deleteObserver(Observer arg0) {
		super.deleteObserver(arg0);
	}

	/** {@inheritDoc} */
	@Override
	public synchronized void deleteObservers() {
		super.deleteObservers();
	}

	/** {@inheritDoc} */
	@Override
	public synchronized boolean hasChanged() {
		return super.hasChanged();
	}

	/** {@inheritDoc} */
	@Override
	public void notifyObservers() {
		super.notifyObservers();
	}

	/**
	 * Returns the keys for nodal values.
	 * @return the keys for nodal values
	 */
	public ArrayList<String> getNodeKeys() {
		ArrayList<String> keys = new ArrayList<String>();
		for (int i = 0; i < this.analysisModels.size(); i++) {
			AnalysisModel anl = this.analysisModels.get(i);
			StringPointValues dofLabels = anl.getDOFLabels();
			for (int j = 0; j < dofLabels.getSize(); j++) {
				keys.add(this.probDriver.getStateVariableLabel() + "-" + dofLabels.getPointValue(j));
				keys.add(this.probDriver.getDualVariableLabel() + "-" + dofLabels.getPointValue(j));
			}
		}
		return keys;
	}

	/**
	 * Returns the keys for element values.
	 * @return the keys for element values
	 */
	public ArrayList<String> getElementKeys() {
		ArrayList<String> keys = new ArrayList<String>();
		for (int i = 0; i < this.analysisModels.size(); i++) {
			AnalysisModel anl = this.analysisModels.get(i);
			for (int j = 0; j < anl.getInternalVariablesLabels().length; j++) {
				keys.add(anl.getInternalVariablesLabels()[j]);
			}
			for (int j = 0; j < anl.getDualInternalVariablesLabels().length; j++) {
				keys.add(anl.getDualInternalVariablesLabels()[j]);
			}
		}
		return keys;
	}

	/**
	 * Inits the static varibles of the node, according the Model Problem Driver. 
	 */
	public void initKeys() {
		Node.setNodeLabels(Node.STATE_VARIABLE, this.getProblemDriver().getStateVariableLabel());
		Node.setNodeLabels(Node.DERIVED_STATE_VARIABLE, this.getProblemDriver().getDerivedStateVariableLabel());
		Node.setNodeLabels(Node.SECOND_DERIVED_STATE_VARIABLE, this.getProblemDriver().getSecondDerivedStateVariableLabel());
		Node.setNodeLabels(Node.DUAL_VARIABLE, this.getProblemDriver().getDualVariableLabel());
		Node.setNodeLabels(Node.PRE_STATE_VARIABLE, "Prescribed " + this.getProblemDriver().getStateVariableLabel());
		Node.setNodeLabels(Node.PRE_DERIVED_STATE_VARIABLE, "Prescribed " + this.getProblemDriver().getDerivedStateVariableLabel());
		Node.setNodeLabels(Node.PRE_DUAL_VARIABLE, "Prescribed " + this.getProblemDriver().getDualVariableLabel());
		Node.setNodeLabels(Node.UNKNOWN_DUAL_VARIABLE, "Unknown " + this.getProblemDriver().getDualVariableLabel());
		Node.setNodeLabels(Node.COEFFICIENTS_A, this.getProblemDriver().getCoefficientALabel());
		Node.setNodeLabels(Node.COEFFICIENTS_B, this.getProblemDriver().getCoefficientBLabel());
		Node.setNodeLabels(Node.COEFFICIENTS_C, this.getProblemDriver().getCoefficientCLabel());
	}

	/** {@inheritDoc} */
	@Override
	public void init() {
		this.initKeys();

		ListIterator<Node> i = nodes.listIterator();
		while (i.hasNext()) {
			Node node = i.next();
			node.clearDOFLables();
		}

		ListIterator<Element> j = elements.listIterator();
		while (j.hasNext()) {
			Element elem = j.next();
			elem.setGlobalAnalysisModel(this.globalAnalysisModel);
			elem.init();
		}
	}

	/** {@inheritDoc} */
	@Override
	public void clean() {
	}

	/**
	 * @return the currentLoadCombination
	 */
	public String getCurrentLoadCombination() {
		return currentLoadCombination;
	}

	/**
	 * @param currentLoadCombination the currentLoadCombination to set
	 */
	public void setCurrentLoadCombination(String currentLoadCombination) {
		this.currentLoadCombination = currentLoadCombination;
	}

	/** 
	 * Checks if an given analysisModel is combinable with the global analysis model.
	 * @param a The analysis model to be checked.
	 * @return Returns true if the analysis model is combinable with the global analysis model.
	 */
	public boolean isCombinable(AnalysisModel a) {
		boolean b = false;
		StringPointValues dofLables = a.getDOFLabels();
		for (int i = 0; i < dofLables.getSize(); i++) {
			String dof = dofLables.getStringPointValue(i);
			b = false;
			if (this.getGlobalAnalysisModel().containsDOFlabel(dof)) {
				b = true;
			}
		}
		return b;
	}

}
