/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2005
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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
	protected ArrayList<Node> nodes = new ArrayList<Node>();

	/** This FemModel's Elements list. */
	protected ArrayList<Element> elements = new ArrayList<Element>();

	/** This FemModel's AnalysisModel list. */
	protected ArrayList<AnalysisModel> analysisModels = new ArrayList<AnalysisModel>();

	/** This FemModel's ContinuousPointModel list. */
	protected ArrayList<ContinuousPointModel> continuousPointModels = new ArrayList<ContinuousPointModel>();

	/** This FemModel's Shapes list. */
	protected ArrayList<Shape> shapes = new ArrayList<Shape>();

	/** This FemModel's loadCombination list. */
	protected ArrayList<LoadCombination> loadCombinations = new ArrayList<LoadCombination>();

	/** This FemModel's loading list. */
	protected ArrayList<Loading> loadings = new ArrayList<Loading>();

	/** This FemModel's scalarFunction list. */
	protected ArrayList<ScalarFunction> scalarFunctions = new ArrayList<ScalarFunction>();
	
	/** This FemModel's ProblemDriver. */
	protected ProblemDriver probDriver;

	/** This FemModel's global AnalysisModel. */
	protected AnalysisModel globalAnalysisModel;

	/** This FemModel's Degeneration list.*/
	protected ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();

	/** This FemModel's Materials list.*/
	protected ArrayList<Material> materials = new ArrayList<Material>();

	/** This FemModel's ConstitutiveModel list.*/
	protected ArrayList<ConstitutiveModel> constitutiveModels = new ArrayList<ConstitutiveModel>();


	@Override
	public int getNumberOfLoadCombinations() {
		return (loadCombinations.size());
	}

	@Override
	public ArrayList<LoadCombination> getLoadCombinationsList() {
		return (loadCombinations);
	}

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

	@Override
	public void add(LoadCombination a) {
		loadCombinations.add(a);
	}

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

	@Override
	public int getNumberOfScalarFunctions(){
		return (scalarFunctions.size());
	}

	@Override
	public ArrayList<ScalarFunction> getScalarFunctionsList(){
		return (scalarFunctions);
	}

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

	@Override
	public void add(ScalarFunction a) {
		scalarFunctions.add(a);
	}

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

	@Override
	public int getNumberOfLoading(){
		return (loadings.size());
	}

	@Override
	public ArrayList<Loading> getLoadingList(){
		return (loadings);
	}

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

	@Override
	public void add(Loading a) {
		if (loadings.isEmpty()) {
			loadings.add(a);
			return;
		}
		else {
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

	@Override
	public int getNumberOfElements(){
		return (elements.size());
	}

	@Override
	public ArrayList<Element> getElementsList(){
		return (elements);
	}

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

	@Override
	public void add(Element a) {
		elements.add(a);
	}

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

	@Override
	public int getNumberOfNodes(){
		return (nodes.size());
	}

	@Override
	public ArrayList<Node> getNodesList(){
		return (nodes);
	}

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

	@Override
	public Node getNode(double x, double y) {
		Node node;
		ListIterator<Node> nds = nodes.listIterator();
		while (nds.hasNext()) {
			node = nds.next();
			if (node.getPoint().x == x && node.getPoint().y == y && node.getPoint().z == 0) {
				return (node);
			}
		}
		return (null);
	}

	@Override
	public Node getNode(double x, double y, double z) {
		Node node;
		ListIterator<Node> nds = nodes.listIterator();
		while (nds.hasNext()) {
			node = nds.next();
			if (node.getPoint().x == x && node.getPoint().y == y && node.getPoint().z == z) {
				return (node);
			}
		}
		return (null);
	}

	@Override
	public void add(Node a) {
		nodes.add(a);
	}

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

	@Override
	public int getNumberOfAnalysisModels(){
		return (analysisModels.size());
	}

	@Override
	public int getNumberOfContinuousPointModels(){
		return (continuousPointModels.size());
	}

	@Override
	public ArrayList<AnalysisModel> getAnalysisModelsList(){
		return (analysisModels);
	}

	@Override
	public ArrayList<ContinuousPointModel> getContinuousPointModelsList(){
		return (continuousPointModels);
	}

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

	@Override
	public void add(AnalysisModel a) {
		AnalysisModel anl;
		ListIterator<AnalysisModel> anls = analysisModels.listIterator();

		if(!anls.hasNext())
			analysisModels.add(a);
		else
		{
			while (anls.hasNext())
			{
				anl = anls.next();

				if (anl.getLabel().equals(a.getLabel()))return;
			}
			analysisModels.add(a);
		}
	}

	@Override
	public void add(ContinuousPointModel a)	{
		ContinuousPointModel anl;
		ListIterator<ContinuousPointModel> anls = continuousPointModels.listIterator();

		if(!anls.hasNext())
			continuousPointModels.add(a);
		else {
			while (anls.hasNext()) {
				anl = anls.next();

				if (anl.getLabel().equals(a.getLabel()))return;
			}
			continuousPointModels.add(a);
		}
	}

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

	@Override
	public int getNumberOfShapes(){
		return (shapes.size());
	}

	@Override
	public Shape getShape(String a)	{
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

	@Override
	public ArrayList<Shape> getShapesList(){
		return (shapes);
	}

	@Override
	public void add(Shape a) {
		Shape shp;
		ListIterator<Shape> shps = shapes.listIterator();

		if(!shps.hasNext())
			shapes.add(a);
		else {
			while (shps.hasNext()) {
				shp = shps.next();

				if (shp.getType().equals(a.getType()))return;
			}
			shapes.add(a);
		}
	}

	@Override
	public AnalysisModel getGlobalAnalysisModel(){
		return (globalAnalysisModel);
	}

	@Override
	public void setGlobalAnalysisModel(AnalysisModel a){
		globalAnalysisModel = a;
	}

	@Override
	public ProblemDriver getProblemDriver(){
		return (probDriver);
	}

	@Override
	public void setProblemDriver(ProblemDriver a){
		probDriver = a;
	}

	@Override
	public ArrayList<Degeneration> getDegenerationsList() {
		return (degenerations);
	}

	@Override
	public void add(Degeneration dg) {
		this.degenerations.add(dg);
	}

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

	@Override
	public void add(ConstitutiveModel cm) {
		this.constitutiveModels.add(cm);
	}

	@Override
	public void add(Material mat) {
		this.materials.add(mat);
	}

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

	@Override
	public ArrayList<ConstitutiveModel> getConstitutiveModelsList() {
		return this.constitutiveModels;
	}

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

	@Override
	public ArrayList<Material> getMaterialsList() {
		return this.materials;
	}

	@Override
	public void clearAll() {
		nodes.clear();
		elements.clear();
		analysisModels.clear();
		shapes.clear();
	}

	@Override
	public void cleanResults() {
		ListIterator<Node> i = nodes.listIterator();
		while (i.hasNext()) {
			Node no = i.next();
			no.cleanResults();
		}
	}

	@Override
	public void update() throws Exception{
		this.setChanged();
		this.hasChanged();
		this.notifyObservers(this);
		ListIterator<Element> elements = this.getElementsList().listIterator();
		while (elements.hasNext()) {
			Element elm = elements.next();
			elm.update();
		} 
	}

	@Override
	public synchronized void addObserver(Observer arg0) {
		super.addObserver(arg0);
	}

	@Override
	public synchronized void deleteObserver(Observer arg0) {
		super.deleteObserver(arg0);
	}

	@Override
	public synchronized void deleteObservers() {
		super.deleteObservers();
	}

	@Override
	public synchronized boolean hasChanged() {
		return super.hasChanged();
	}

	@Override
	public void notifyObservers() {
		super.notifyObservers();
	}

	public ArrayList<String> getNodeKeys() {
		ArrayList<String> keys = new ArrayList<String>();
		for (int i = 0; i < this.analysisModels.size(); i++) {
			AnalysisModel anl = this.analysisModels.get(i);
			StringPointValues dofLabels = anl.getDOFLabels(1).get(0);
			for (int j = 0; j <dofLabels.getSize(); j++) {
				keys.add(this.probDriver.getStateVariableLabel()+"-"+dofLabels.getPointValue(j));
				keys.add(this.probDriver.getDualVariableLabel()+"-"+dofLabels.getPointValue(j));
			}
		}
		return keys;
	}

	public ArrayList<String> getElementKeys() {
		ArrayList<String> keys = new ArrayList<String>();
		for (int i = 0; i < this.analysisModels.size(); i++) {
			AnalysisModel anl = this.analysisModels.get(i);
			for (int j = 0; j <anl.getInternalVariablesLabels().length; j++) {
				keys.add(anl.getInternalVariablesLabels()[j]);
			}
			for (int j = 0; j <anl.getDualInternalVariablesLabels().length; j++) {
				keys.add(anl.getDualInternalVariablesLabels()[j]);
			}
		}
		return keys;
	}

	/**
	 * Inits the static varibles of the node, according the Model Problem Driver 
	 */
	public void initKeys(){
		Node.setNodeLabels(Node.STATE_VARIABLE, this.getProblemDriver().getStateVariableLabel());
		Node.setNodeLabels(Node.DERIVED_STATE_VARIABLE, this.getProblemDriver().getDerivedStateVariableLabel());
		Node.setNodeLabels(Node.SECOND_DERIVED_STATE_VARIABLE, this.getProblemDriver().getSecondDerivedStateVariableLabel());
		Node.setNodeLabels(Node.DUAL_VARIABLE, this.getProblemDriver().getDualVariableLabel());
		Node.setNodeLabels(Node.PRE_STATE_VARIABLE, "Prescribed "+this.getProblemDriver().getStateVariableLabel());
		Node.setNodeLabels(Node.PRE_DERIVED_STATE_VARIABLE, "Prescribed "+this.getProblemDriver().getDerivedStateVariableLabel());
		Node.setNodeLabels(Node.PRE_SECOND_DERIVED_STATE_VARIABLE, "Prescribed "+this.getProblemDriver().getSecondDerivedStateVariableLabel());
		Node.setNodeLabels(Node.PRE_DUAL_VARIABLE, "Prescribed "+this.getProblemDriver().getDualVariableLabel());
		Node.setNodeLabels(Node.UNKNOWN_DUAL_VARIABLE, "Unknown "+this.getProblemDriver().getDualVariableLabel());
		Node.setNodeLabels(Node.COEFFICIENTS_A, this.getProblemDriver().getCoefficientALabel());
		Node.setNodeLabels(Node.COEFFICIENTS_B, this.getProblemDriver().getCoefficientBLabel());
		Node.setNodeLabels(Node.COEFFICIENTS_C, this.getProblemDriver().getCoefficientCLabel());
	}

	@Override
	public void init() {
		this.initKeys();
		ListIterator<Element> i = elements.listIterator();
		while (i.hasNext()) {
			Element elem = i.next();
			elem.init();
		}
	}

	@Override
	public void clean() {
	}

}