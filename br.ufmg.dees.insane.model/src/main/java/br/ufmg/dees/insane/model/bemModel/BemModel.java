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

package br.ufmg.dees.insane.model.bemModel;

import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.load.FEMLoading;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;
import br.ufmg.dees.insane.util.scalarFunction.ScalarFunction;

/** A class representing a BEM model.
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since May 2011
 */

public class BemModel extends Observable implements java.io.Serializable, Model {	

	private static final long serialVersionUID = 1L;

	/** This BemModel's label. */
	private String label;

	/** This BemModel's Nodes list. */
	private final ArrayList<Node> nodes = new ArrayList<Node>();

	/** This BemModel's Elements list. */
	private final ArrayList<Element> elements = new ArrayList<Element>();

	/** This BemModel's AnalysisModel list. */
	private final ArrayList<AnalysisModel> analysisModels = new ArrayList<AnalysisModel>();

	/** This BemModel's ContinuousPointModel list. */
	private final ArrayList<ContinuousPointModel> continuousPointModels = new ArrayList<ContinuousPointModel>();

	/** This BemModel's Shapes list. */
	private final ArrayList<Shape> shapes = new ArrayList<Shape>();

	/** This BemModel's current loadCombination. */
	private String currentLoadCombination;

	/** This BemModel's loadCombination list. */
	private final ArrayList<LoadCombination> loadCombinations = new ArrayList<LoadCombination>();

	/** This BemModel's loading list. */
	private final ArrayList<FEMLoading> loadings = new ArrayList<FEMLoading>();

	/** This BemModel's scalarFunction list. */
	private final ArrayList<ScalarFunction> scalarFunctions = new ArrayList<ScalarFunction>();

	/** This BemModel's ProblemDriver. */
	private ProblemDriver probDriver;

	/** This BemModel's global AnalysisModel. */
	private AnalysisModel globalAnalysisModel;

	/** This BemModel's ProblemDriver. */
	private FundamentalSolution fundSol;

	/** This BemModel's Degeneration list.*/
	private final ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();

	/** This BemModel's Materials list.*/
	private final ArrayList<Material> materials = new ArrayList<Material>();

	/** This BemModel's ConstitutiveModel list.*/
	private final ArrayList<ConstitutiveModel> constitutiveModels = new ArrayList<ConstitutiveModel>();



	/** {@inheritDoc} */

	public int getNumberOfLoadCombinations() {
		return (loadCombinations.size());
	}

	/** {@inheritDoc} */

	public ArrayList<LoadCombination> getLoadCombinationsList() {
		return (loadCombinations);
	}

	/** {@inheritDoc} */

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

	public void add(LoadCombination a) {
		loadCombinations.add(a);
	}

	/** {@inheritDoc} */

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

	public int getNumberOfScalarFunctions() {
		return (scalarFunctions.size());
	}

	/** {@inheritDoc} */

	public ArrayList<ScalarFunction> getScalarFunctionsList() {
		return (scalarFunctions);
	}

	/** {@inheritDoc} */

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

	public void add(ScalarFunction a) {
		scalarFunctions.add(a);
	}

	/** {@inheritDoc} */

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

	public int getNumberOfLoading() {
		return (loadings.size());
	}

	/** {@inheritDoc} */

	public ArrayList<FEMLoading> getLoadingList() {
		return (loadings);
	}

	/** {@inheritDoc} */

	public FEMLoading getLoading(String a) {
		FEMLoading loading;
		ListIterator<FEMLoading> lcs = loadings.listIterator();
		while (lcs.hasNext()) {
			loading = lcs.next();
			if (loading.getLabel().equals(a)) {
				return (loading);
			}
		}
		return (null);
	}

	/** {@inheritDoc} */

	public void add(FEMLoading a) {
		if (loadings.isEmpty()) {
			loadings.add(a);
			return;
		} else {
			FEMLoading lc;
			ListIterator<FEMLoading> lcs = loadings.listIterator();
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

	public void remove(FEMLoading a) {
		FEMLoading lc;
		ListIterator<FEMLoading> lcs = loadings.listIterator();
		while (lcs.hasNext()) {
			lc = lcs.next();
			if (lc.getLabel().equals(a.getLabel())) {
				loadings.remove(lc);
			}
		}
	}

	/** {@inheritDoc} */

	public int getNumberOfElements() {
		return (elements.size());
	}

	/** {@inheritDoc} */

	public ArrayList<Element> getElementsList() {
		return (elements);
	}

	/** {@inheritDoc} */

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

	public void add(Element a) {
		elements.add(a);
	}

	/** {@inheritDoc} */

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

	public int getNumberOfNodes() {
		return (nodes.size());
	}

	/** {@inheritDoc} */

	public ArrayList<Node> getNodesList() {
		return (nodes);
	}

	/** {@inheritDoc} */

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

	public void add(Node a) {
		nodes.add(a);
	}

	/** {@inheritDoc} */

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

	public int getNumberOfAnalysisModels() {
		return (analysisModels.size());
	}

	/** {@inheritDoc} */

	public int getNumberOfContinuousPointModels() {
		return (continuousPointModels.size());
	}

	/** {@inheritDoc} */

	public ArrayList<AnalysisModel> getAnalysisModelsList() {
		return (analysisModels);
	}

	/** {@inheritDoc} */

	public ArrayList<ContinuousPointModel> getContinuousPointModelsList() {
		return (continuousPointModels);
	}

	/** {@inheritDoc} */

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

	public int getNumberOfShapes() {
		return (shapes.size());
	}

	/** {@inheritDoc} */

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

	public ArrayList<Shape> getShapesList() {
		return (shapes);
	}

	/** {@inheritDoc} */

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

	public AnalysisModel getGlobalAnalysisModel() {
		return (globalAnalysisModel);
	}

	/** {@inheritDoc} */

	public void setGlobalAnalysisModel(AnalysisModel a) {
		globalAnalysisModel = a;
	}

	/** {@inheritDoc} */

	public ProblemDriver getProblemDriver() {
		return (probDriver);
	}

	/** {@inheritDoc} */

	public void setProblemDriver(ProblemDriver a) {
		probDriver = a;
	}

	/** {@inheritDoc} */

	public FundamentalSolution getFundamentalSolution() {
		return fundSol;
	}

	/** {@inheritDoc} */

	public void setFundamentalSolution(FundamentalSolution a) {
		this.fundSol = a;
	}

	/** {@inheritDoc} */

	public ArrayList<Degeneration> getDegenerationsList() {
		return (degenerations);
	}

	/** {@inheritDoc} */

	public void add(Degeneration dg) {
		this.degenerations.add(dg);
	}

	/** {@inheritDoc} */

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

	public void add(ConstitutiveModel cm) {
		this.constitutiveModels.add(cm);
	}

	/** {@inheritDoc} */

	public void add(Material mat) {
		this.materials.add(mat);
	}

	/** {@inheritDoc} */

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

	public ArrayList<ConstitutiveModel> getConstitutiveModelsList() {
		return this.constitutiveModels;
	}

	/** {@inheritDoc} */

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

	public ArrayList<Material> getMaterialsList() {
		return this.materials;
	}

	/** {@inheritDoc} */

	public void clearAll() {
		nodes.clear();
		elements.clear();
		analysisModels.clear();
		shapes.clear();
	}

	/** {@inheritDoc} */

	public void cleanResults() {
		ListIterator<Node> i = nodes.listIterator();
		while (i.hasNext()) {
			Node no = i.next();
			no.cleanResults();
		}
	}

	/** {@inheritDoc} */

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
	public void init() {
		this.initKeys();

		ListIterator<Node> i = nodes.listIterator();
		while (i.hasNext()) {
			Node node = i.next();
			node.clearDOFLables();		

			if (node.getNodeValues().containsKey(Node.INTERNAL)) {
				ArrayList<StringPointValues> nodalDOFlabels = this.getGlobalAnalysisModel().getDOFLabels(1);
				StringPointValues newDOFs = new StringPointValues();
				newDOFs = nodalDOFlabels.get(0);
				node.init(newDOFs);
			}

		}

		ListIterator<Element> j = elements.listIterator();
		while (j.hasNext()) {
			Element elem = j.next();
			elem.setGlobalAnalysisModel(this.globalAnalysisModel);
			elem.setMyProblemDriver(this.probDriver);
			elem.init();
		}
	}

	/** {@inheritDoc} */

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
	 * @return the label
	 */
	public String getLabel() {
		return label;
	}

	/**
	 * @param label the label to set
	 */
	public void setLabel(String label) {
		this.label = label;
	}

}
