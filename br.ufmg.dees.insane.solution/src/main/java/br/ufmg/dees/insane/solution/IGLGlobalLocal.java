package br.ufmg.dees.insane.solution;

import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.util.iglacceleration.IglAcceleration;

/**
 * A class defining a IGL-GFEMgl strategy.
 * @author Ana Clara Pedras Bueno
 * @since 15/08/2023
 */

public class IGLGlobalLocal extends GlobalLocal{
	
	private static final long serialVersionUID = 1L;
	
	/*
	 * Type of IGL-GFEMgl strategy: monolithic or staggered
	 */
	private String type;	
	/*
	 * Name of the type of relaxation tecnique
	 */
	private String relaxType;
	/*
	 * Relaxation coefficient
	 */
	private double relaxCoefficient;
	/*
	 * Tolerance of IGL iterations
	 */
	private double iglTolerance;
	/*
	 * Interface elements of the Global Model with Meso Model
	 */
	private ArrayList<String> globalInterfaceElements;
	/*
	 * Interface nodes of the global Model with Meso Model
	 */
	private ArrayList<String> globalInterfaceNodes;
	/*
	 * Interface elements of the Meso Model with Global Model
	 */
	private ArrayList<String> mesoInterfaceElements;
	/*
	 * Interface elements of the Meso Model with Global Model
	 */
	private ArrayList<String> mesoInterfaceNodes;
	
	/*
	 * The relaxation or acceleration techniques
	 */
	private IglAcceleration iglAcc;
	
	public IGLGlobalLocal() {
		
	}
	
	@Override
	public void execute() {
		
		System.out.print("The execution of the IGLGlobalLocal solution must be done by the appropriate Global Local Simulation Manager.");	}
	
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public String getRelaxType() {
		return relaxType;
	}
	public void setRelaxType(String relaxType) {
		this.relaxType = relaxType;
	}
	public double getRelaxCoefficient() {
		return relaxCoefficient;
	}
	public void setRelaxCoefficient(double relaxCoefficient) {
		this.relaxCoefficient = relaxCoefficient;
	}
	public double getIglTolerance() {
		return iglTolerance;
	}
	public void setIglTolerance(double iglTolerance) {
		this.iglTolerance = iglTolerance;
	}
	public ArrayList<String> getGlobalInterfaceElements() {
		return globalInterfaceElements;
	}
	public void setGlobalInterfaceElements(ArrayList<String> globalInterfaceElements) {
		this.globalInterfaceElements = globalInterfaceElements;
	}
	public ArrayList<String> getGlobalInterfaceNodes() {
		return globalInterfaceNodes;
	}
	public void setGlobalInterfaceNodes(ArrayList<String> globalInterfaceNodes) {
		this.globalInterfaceNodes = globalInterfaceNodes;
	}
	public ArrayList<String> getMesoInterfaceElements() {
		return mesoInterfaceElements;
	}
	public void setMesoInterfaceElements(ArrayList<String> mesoInterfaceElements) {
		this.mesoInterfaceElements = mesoInterfaceElements;
	}
	public ArrayList<String> getMesoInterfaceNodes() {
		return mesoInterfaceNodes;
	}
	public void setMesoInterfaceNodes(ArrayList<String> mesoInterfaceNodes) {
		this.mesoInterfaceNodes = mesoInterfaceNodes;
	}	
	
	public void setIglAcceleration(HashMap<String,double []> u) {		
		this.iglAcc = IglAcceleration.factoryIglAcc(this.relaxType, this.relaxCoefficient, u, this.globalInterfaceNodes);
	}
	
	public IglAcceleration getIglAcceleration() {	
		return iglAcc;
	}
}
