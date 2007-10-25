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
package br.ufmg.dees.insane.model.femModel.element;

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.FrameElmAnalysis;
import br.ufmg.dees.insane.materialMedia.degeneration.CrossSection;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.INaturalCoords;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;

/**
 * A class representing a frame element.
 * @author Flavio Fonseca, Roque Pitangueira, Samir Silva, Samuel Penna
 * @since September 2003, last modified October 2007
 */

public class FrameElement extends Element {

    private static final long serialVersionUID = 1L;

    /**
     * Constructs a FrameElement.
     */	
    public FrameElement(){
    }

    @Override
    public void update(){
    }

    @Override
    public double getElmCoefficient(){
	return 1;
    }

    @Override
    public void init(){
	this.addDegeneration(this.getDegenerations().get(0));
	super.init();
    }

    @Override
    public void addDegeneration(Degeneration dg){
	if (dg instanceof PrescribedDegeneration) {
	    try {
		this.degenerations.add((PrescribedDegeneration)(((PrescribedDegeneration)dg).clone()));
	    }
	    catch (CloneNotSupportedException e) {
		e.printStackTrace();
	    }
	}
	else if (dg instanceof MicroplaneDegeneration)  {
	    MicroplaneDegeneration dgn = (MicroplaneDegeneration)dg;
	    try {
		dgn = (MicroplaneDegeneration)((MicroplaneDegeneration)dg).clone();
		for(int i = 0; i<dg.getMaterialPoints().size(); i++){
		    try {
			dgn.add((MaterialPoint)(dg.getMaterialPoint(i)).clone());
		    }
		    catch (CloneNotSupportedException e) {
			e.printStackTrace();
		    }
		}
	    } catch (CloneNotSupportedException e1) {
		e1.printStackTrace();
	    }
	    this.degenerations.add(dgn);
	}
	//It must be tested for CrossSection Degeneration
	else {
	    Degeneration dgn = new CrossSection();
	    dgn.setOriginalLabel(dg.getOriginalLabel());

	    for(int i = 0; i<dg.getMaterialPoints().size(); i++){
		try {
		    dgn.add((MaterialPoint)(dg.getMaterialPoint(i)).clone());
		}
		catch (CloneNotSupportedException e) {
		    e.printStackTrace();
		}
	    }
	    this.degenerations.add(dgn);
	}
    }

    @Override
    public void initDegenerations(){

	for(int i = 0; i < 2; i++) 
	{
	    Representation representation = new Representation();
	    INaturalCoords nc = new INaturalCoords();
	    if (i==0) {
		nc.setCsi1(-1.0);
	    } else if (i == 1) {
		nc.setCsi1(1.0);
	    }
	    representation.setNaturalcoords(nc);
	    representation.setWeight(0.5);
	    representation.setAnalysisModel(this.getAnalysisModel());
	    representation.setCm(this.getConstitutiveModel());
	    this.getDegenerations().get(i).setRepresentation(representation);
	    if (i==0) {
		this.getDegenerations().get(i).setLabel("INITIAL NODE");
	    } else if (i==1) {
		this.getDegenerations().get(i).setLabel("FINAL NODE");
	    }
	}
    }

    /**
     * Returns this FrameElement's length
     * @return This FrameElement's length
     */
    public double getLength(){
	IPoint3d point1 = ((Node)this.getIncidence().get(0)).getPoint();
	IPoint3d point2 = ((Node)this.getIncidence().get(1)).getPoint();
	double length = point1.distance(point2);
	return length;
    }

    /**
     * Returns this FrameElement's PrescribedDegeneration's Ix
     * @return This FrameElement's PrescribedDegeneration's Ix
     */
    public double getIx(){
	return (((PrescribedDegeneration)this.getDegenerations().get(0)).getIx());
    }

    /**
     * Returns this FrameElement's PrescribedDegeneration's Iy
     * @return This FrameElement's PrescribedDegeneration's Iy
     */
    public double getIy(){
	return (((PrescribedDegeneration)this.getDegenerations().get(0)).getIy());
    }

    /**
     * Returns this FrameElement's PrescribedDegeneration's Iz
     * @return This FrameElement's PrescribedDegeneration's Iz
     */
    public double getIz(){
	return (((PrescribedDegeneration)this.getDegenerations().get(0)).getIz());
    }

    /**
     * Returns this FrameElement's PrescribedDegeneration's Area
     * @return This FrameElement's PrescribedDegeneration's Area
     */
    public double getArea(){
	return (((PrescribedDegeneration)this.getDegenerations().get(0)).getArea());
    }

    /**
     * Returns this FrameElement's PrescribedDegeneration's Height
     * @return This FrameElement's PrescribedDegeneration's Height
     */
    public double getHeight(){
	return (((PrescribedDegeneration)this.getDegenerations().get(0)).getHeight());
    }

    /**
     * Returns this FrameElement's PrescribedDegeneration's Form Factor for Y direction
     * @return This FrameElement's PrescribedDegeneration's Form Factor for Y direction
     */
    public double getFormFactorY(){
	return (((PrescribedDegeneration)this.getDegenerations().get(0)).getFormFactorY());
    }

    /**
     * Returns this FrameElement's PrescribedDegeneration's Form Factor for Z direction
     * @return This FrameElement's PrescribedDegeneration's Form Factor for Z direction
     */
    public double getFormFactorZ(){
	return (((PrescribedDegeneration)this.getDegenerations().get(0)).getFormFactorZ());
    }

    /**
     * Returns this FrameElement's PrescribedDegeneration's Material's Elasticity
     * @return This FrameElement's PrescribedDegeneration's Material's Elasticity
     */
    public double getElasticity(){
	if (((PrescribedDegeneration)this.getDegenerations().get(0)).getMaterial().getMaterialValues(Material.ELASTICITY) != null) {
	    return (((PrescribedDegeneration)this.getDegenerations().get(0)).getMaterial().getMaterialValues(Material.ELASTICITY));
	}else {
	    return 0;
	}
    }

    /**
     * Returns this FrameElement's PrescribedDegeneration's Material's Shear Modulus
     * @return This FrameElement's PrescribedDegeneration's Material's Shear Modulus
     */
    public double getShearModulus(){
	if (((PrescribedDegeneration)this.getDegenerations().get(0)).getMaterial().getMaterialValues(Material.SHEAR_MODULUS) != null) {
	    return (((PrescribedDegeneration)this.getDegenerations().get(0)).getMaterial().getMaterialValues(Material.SHEAR_MODULUS));
	}else {
	    return 0;
	}
    }

    /**
     * Returns this FrameElement's PrescribedDegeneration's Material's Thermal Coefficient
     * @return This FrameElement's PrescribedDegeneration's Material's Thermal Coefficient
     */
    public double getThermalCoefficient(){
	if (((PrescribedDegeneration)this.getDegenerations().get(0)).getMaterial().getMaterialValues(Material.THERMAL_COEFF) != null) {
	    return (((PrescribedDegeneration)this.getDegenerations().get(0)).getMaterial().getMaterialValues(Material.THERMAL_COEFF));
	}else {
	    return 0;
	}
    }

    /**
     * Returns this FrameElement's PrescribedDegeneration's Material's density
     * @return This FrameElement's PrescribedDegeneration's Material's density
     */
    public double getDensity(){
	if (((PrescribedDegeneration)this.getDegenerations().get(0)).getMaterial().getMaterialValues(Material.DENSITY) != null) {
	    return (((PrescribedDegeneration)this.getDegenerations().get(0)).getMaterial().getMaterialValues(Material.DENSITY));
	}else {
	    return 0;
	}
    }

    /**
     * Returns this FrameElement's PrescribedDegeneration's Material's damping factor
     * @return This FrameElement's PrescribedDegeneration's Material's damping factor
     */
    public double getDampingFactor(){
	if (((PrescribedDegeneration)this.getDegenerations().get(0)).getMaterial().getMaterialValues(Material.DAMPING_FACTOR) != null) {
	    return (((PrescribedDegeneration)this.getDegenerations().get(0)).getMaterial().getMaterialValues(Material.DAMPING_FACTOR));
	}else {
	    return 0;
	}
    }

    /**
     * Returns this FrameElement's liberations
     * @return This FrameElement's liberations
     */
    public boolean[] getLiberations(){
	int ndf = this.getNumberOfDegreesOfFreedom();
	boolean[] lib = new boolean[ndf];

	ElementNode en = incidence.get(0);
	if (en.elementNodeValuesContainsKey(ElementNode.LIBERATIONS)) {
	    for(int i=0; i<ndf/2; i++){
		lib[i]= en.getElementNodeValues(ElementNode.LIBERATIONS).getBooleanPointValue(i);
	    }
	}
	en = incidence.get(1);
	if (en.elementNodeValuesContainsKey(ElementNode.LIBERATIONS)) {
	    for(int i=0; i<ndf/2; i++){
		lib[i+ndf/2]= en.getElementNodeValues(ElementNode.LIBERATIONS).getBooleanPointValue(i);
	    }
	}
	return lib;
    }

    /**
     * Returns true if this FrameElement has liberations at its extremities<br>
     * or false if it doesn't have.
     * @return true if this FrameElement has liberations at its extremities or false if it doesn't have
     */
    public boolean hasLiberations(){
	boolean answer = false;

	ElementNode en = incidence.get(0);
	if (en.elementNodeValuesContainsKey(ElementNode.LIBERATIONS)) {
	    answer = true;
	}
	en = incidence.get(1);
	if (en.elementNodeValuesContainsKey(ElementNode.LIBERATIONS)) {
	    answer = true;
	}
	return answer;
    }

    /**
     * Returns this FrameElement's initial equivalent nodal forces
     * @return This FrameElement's initial equivalent nodal forces
     */
    public double[] getInitialEquivalentNodalForces(){
	int ndf = this.getNumberOfDegreesOfFreedom();
	double[] eqForce = new double[ndf];

	ElementNode en = incidence.get(0);
	if (en.elementNodeValuesContainsKey(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE)) {
	    for(int i=0; i<ndf/2; i++){
		eqForce[i]= en.getElementNodeValues(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE).getDoublePointValue(i);
	    }
	}
	en = incidence.get(1);
	if (en.elementNodeValuesContainsKey(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE)) {
	    for(int i=0; i<ndf/2; i++){
		eqForce[i+ndf/2]= en.getElementNodeValues(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE).getDoublePointValue(i);
	    }
	}
	return eqForce;
    }

    /**
     * Returns true if this FrameElement has initial equivalent nodal forces at its extremities<br>
     * or false if it doesn't have.
     * @return true if this FrameElement has initial equivalent nodal forces  at its extremities or false if it doesn't have
     */
    public boolean hasInitialEquivalentNodalForces(){
	boolean answer = false;

	ElementNode en = incidence.get(0);
	if (en.elementNodeValuesContainsKey(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE)) {
	    answer = true;
	}
	en = incidence.get(1);
	if (en.elementNodeValuesContainsKey(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE)) {
	    answer = true;
	}
	return answer;
    }

    /**
     * Returns this FrameElement's pre-displacements
     * @return This FrameElement's pre-displacements
     */
    public IVector getElmPreDisplacements(){
	int ndf = this.getNumberOfDegreesOfFreedom();
	IVector preDisp = new IVector(ndf);

	ElementNode en = incidence.get(0);
	if (en.elementNodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
	    for(int i=0; i<ndf/2; i++){
		preDisp.setElement(i, en.getElementNodeValues(ElementNode.ELEMENT_PRE_STATE_VARIABLE).getDoublePointValue(i));
	    }
	}
	en = incidence.get(1);
	if (en.elementNodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
	    for(int i=0; i<ndf/2; i++){
		preDisp.setElement(i+ndf/2, en.getElementNodeValues(ElementNode.ELEMENT_PRE_STATE_VARIABLE).getDoublePointValue(i));
	    }
	}
	return preDisp;
    }

    /**
     * Returns true if this FrameElement has initial equivalent nodal forces at its extremities<br>
     * or false if it doesn't have.
     * @return true if this FrameElement has initial equivalent nodal forces  at its extremities or false if it doesn't have
     */
    public boolean hasElmPreDisplacements(){
	boolean answer = false;

	ElementNode en = incidence.get(0);
	if (en.elementNodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
	    answer = true;
	}
	en = incidence.get(1);
	if (en.elementNodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
	    answer = true;
	}
	return answer;
    }

    /**
     * Returns an array with this FrameElement's properties
     * @return An array with this FrameElement's properties
     */
    public double[] getPropertiesArray(){
	double[] prop = new double[15];
	prop[0] = this.getLength();
	prop[1] = this.getElasticity();
	prop[2] = this.getShearModulus();
	prop[3] = this.getThermalCoefficient();
	prop[4] = this.getIx();
	prop[5] = this.getIy();
	prop[6] = this.getIz();
	prop[7] = this.getArea();
	prop[8] = this.getHeight();
	prop[9] = this.getFormFactorY();
	prop[10] = this.getFormFactorZ();
	prop[11] = this.getDensity();
	prop[12] = this.getDampingFactor();
	return prop;
    }

    @Override
    public IVector extrapolatesToNodes(ArrayList<INaturalCoords> a, ArrayList<Double> d) {
	// TODO
	IVector values = new IVector(d.size());
	int i = 0;
	ListIterator<Double> val = d.listIterator();
	while (val.hasNext()) {
	    double d1 = val.next();
	    values.setElement(i, d1);
	    i++;
	}
	return values;
    }

    @Override
    public IVector getCartesianPointCoords(double[] point) {
	IVector pointCoords = new IVector(3);
	ElementNode node = this.getIncidence().get(0);
	if (point[0] == 1) {
	    node = this.getIncidence().get(1);
	}
	pointCoords.setElement(0, node.getX());
	pointCoords.setElement(1, node.getY());
	pointCoords.setElement(2, node.getZ());
	return pointCoords;
    }

    /** Returns the given point in natural coordinates.
     * @param cartCoord The cartesian coordinates of the point.
     * @return natCoord The natural coordinates of the point.
     */
    @Override
    public IPoint3d getNaturalCoords(IPoint3d cartCoord){
	IPoint3d p1 = this.getIncidence().get(0).getPoint();
	IPoint3d p2 = this.getIncidence().get(1).getPoint();

	double L = p1.distance(p2);
	double d = p1.distance(cartCoord)-L/2;

	double ksi = (2/L)*d;

	return (new IPoint3d(ksi,0.0,0.0));
    }

    public IPoint3d toLocal(IPoint3d p){
	//Cartesian coordinates matrix
	IPoint3d point1 = ((Node)this.getIncidence().get(0)).getPoint();
	IPoint3d point2 = ((Node)this.getIncidence().get(1)).getPoint();
	IMatrix cn = new IMatrix(3,3);
	cn.setElement(0, 0, point1.getX());
	cn.setElement(0, 1, point1.getY());
	cn.setElement(0, 2, point1.getZ());
	cn.setElement(1, 0, point2.getX());
	cn.setElement(1, 1, point2.getY());
	cn.setElement(1, 2, point2.getZ());

	IMatrix r = this.getAnalysisModel().getRotationMatrix(null, cn);
	IMatrix t = this.getAnalysisModel().getTranslationMatrix(null, cn);

	double[] aux = {p.x,p.y,p.z};
	IVector v = new IVector(aux);
	IVector temp = r.mul(v);
	IVector res = t.mul(temp);
	IPoint3d pRes = new IPoint3d(res.getElement(0),res.getElement(1),res.getElement(2));

	return pRes;
    }
    
    public IPoint3d toGlobal(IPoint3d p){
	//Cartesian coordinates matrix
	IPoint3d point1 = ((Node)this.getIncidence().get(0)).getPoint();
	IPoint3d point2 = ((Node)this.getIncidence().get(1)).getPoint();
	IMatrix cn = new IMatrix(3,3);
	cn.setElement(0, 0, point1.getX());
	cn.setElement(0, 1, point1.getY());
	cn.setElement(0, 2, point1.getZ());
	cn.setElement(1, 0, point2.getX());
	cn.setElement(1, 1, point2.getY());
	cn.setElement(1, 2, point2.getZ());

	IMatrix rt = ((FrameElmAnalysis)this.getAnalysisModel()).getRotationMatrix(null, cn);
	rt.transpose();
//	IMatrix t = this.getAnalysisModel().getTranslationMatrix(null, cn);
//	IMatrix ti = new IMatrix(3,3);
//	ti.setElement(0,0,1/t.getElement(0,0));
//	ti.setElement(1,1,1/t.getElement(1,1));
//	ti.setElement(2,2,1/t.getElement(2,2));
	
	
	double[] aux = {p.x,p.y,p.z};
	IVector v = new IVector(aux);
	IVector temp = rt.mul(v);
	//IVector res = ti.mul(temp);
	IPoint3d pRes = new IPoint3d(point1.x+temp.getElement(0),point1.y+temp.getElement(1),point1.z+temp.getElement(2));
	//IPoint3d pRes = new IPoint3d(temp.getElement(0),temp.getElement(1),temp.getElement(2));
	return pRes;
    }

}//End of this class