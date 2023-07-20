package br.ufmg.dees.insane.model.femmodel.problemdriver;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PhaseFieldPrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaLoad;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

/**
 * This class is responsible for calculations related to the phase field problem with pressure load in the crack domain.
 * @author Eduarda Ferreira
 * @since July, 2022
 */

public class PhaseFieldPhysicallyNonLinearPressureLoad extends PhaseFieldPhysicallyNonLinear {
	
	public double pLoad;
	
	public void setPressureLoadValue(double pLoad){
		this.pLoad=pLoad;
	}
	
	public double getPressureLoadValue() {
		return pLoad;
	}

	@Override
	/**
	 * This method overrides the getPfF to account for the portion related to pressure load in the 
	 * phase-field residual formula
 	*/
	public IVector getPfF(Element e) throws Exception {
		int sizeOfResidualVector = e.getIncidence().size();
		IVector res = new IVector (sizeOfResidualVector);
		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		AnalysisModel analysisModel = e.getAnalysisModel();
		Shape shape = e.getShape();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
		while (gns.hasNext()) {
			Degeneration degeneration = gns.next();
			      
			//Update Values
			IVector def = this.calculatesPfGradients(e, degeneration, analysisModel);
			Representation repr = degeneration.getRepresentation();
			Material mat = degeneration.getMaterial();
			HashMap<Object, Object> cv = degeneration.getRepresentation().getConstitutiveVariables();
			HashMap<Object, Object> previous = degeneration.getRepresentation().getPreviousVariables();
			((PhaseFieldConstitutiveModel) repr.getCm()).updatePfDualInternalVariable(def, analysisModel, mat, cv, previous);
			      
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix matrixBred = ((PhaseFieldStaggeredAnalysisModel) analysisModel).getReduccedAdditionalInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
			EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
			GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
			double y = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.Y);
			double l0 = (Double) mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
			double gc = (Double) mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
			double phi = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI);
			IVector nablaPhi = getReducedPhaseFieldGradient(analysisModel, def);
			IVector aux = new IVector(res.getSize());
			aux.set(shapeFunction);
			aux.scale(g.getFirstDerivative(phi) * y + alpha.getFirstDerivative(phi) * gc / (alpha.getC0() * l0));
			IVector aux2 = new IVector(matrixBred.getNumCol());
			aux2.mul(matrixBred.transpose3(), nablaPhi);
			aux2.scale(2 * l0 * gc / alpha.getC0());
			aux.add(aux2);
			aux.scale(-1.0);
			
			// Here begins the calculation of the integral related to the pressure load in the crack domain
			IVector test = new IVector (e.getNumberOfDegreesOfFreedom());
			test = (IVector) e.getElementValues("PressureLoad");    
			
			if(!(test.norm()==0)) {
				IVector aux3 = new IVector(res.getSize());
				IMatrix displacement = new IMatrix(e.getNumberOfDegreesOfFreedom()/e.getIncidence().size(),e.getIncidence().size());
				displacement.setZero();
				ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
				int cont=0;
				int k;
				while (nodes.hasNext()) {
					Node node = nodes.next();
				    for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
				    	k = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
				        if (k > 0) {
				        	displacement.setElement(i, cont, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
				        } else {
				        	if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
				        		displacement.setElement(i,cont, node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i));
				        	}
				        }
				    }
				    cont++;
				}
				IMatrix aux4 = new IMatrix(shapeFunction.getSize(),shapeFunction.getSize());
				aux4.mul(matrixBred.transpose3(), displacement);
				aux3.mul(aux4, shapeFunction);
				
				aux3.scale(-1.0);  //positive or negative PF residual sign (NEGATIVE due to the latest findings)   

				aux3.scale(this.pLoad); 
				
				//addition of residue due to pressure load only for the elements in which this load 
				//was added at the beginning of the load step:
				aux.add(aux3); 
			}
			    
			double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
			double weight = degeneration.getRepresentation().getWeight();
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			double coeff = e.getElmCoefficient();
			aux.scale(intFactor * weight * jac * coeff);
			res.add(aux);
		}
		return res;
	}
	
	/**
	 * This method calculates the nodal pressure load for each element 
	 * of the mesh in which a phase field gradient is identified 
	 */
	public IVector getElementPressureLoad(Element e) throws Exception {
		
		AnalysisModel analysisModel = e.getAnalysisModel();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
		Shape shape = e.getShape();
		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		IVector ePressureLoad = new IVector(e.getNumberOfDegreesOfFreedom());
		
		// pf maior 0.1
		//double[] PfTest = new double[e.getIncidence().size()];
		//PfTest = this.getAdditionalStateVariables(e);
		//IVector Copia = new IVector(PfTest);
		//if (Copia.getMax()>0.1) {	
		
		while (gns.hasNext()) {

			Degeneration degeneration = gns.next();
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IVector def = calculatesPfGradients(e, degeneration, analysisModel);
			IVector nablaPhi = getReducedPhaseFieldGradient(analysisModel, def);
			
			double norm = nablaPhi.norm();
			if (!(norm==0)) {
				nablaPhi.scale(1/norm);
			}
			
			IVector dirX = shapeFunction.scale2(nablaPhi.getElement(0));
			IVector dirY = shapeFunction.scale2(nablaPhi.getElement(1));
			IVector dirXY = new IVector(dirX.getSize() + dirY.getSize());
			
			for (int i = 0; i < shapeFunction.getSize(); i++) {
				 dirXY.setElement(2*i, dirX.getElement(i));
				 dirXY.setElement(2*i+1, dirY.getElement(i));
			}
			
			double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
		    double weight = degeneration.getRepresentation().getWeight();
		    double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
		    double coeff = e.getElmCoefficient();
		    dirXY.scale(intFactor * weight * jac * coeff); //taking into account the thickness (volume integral)
//		    dirXY.scale(weight * jac * coeff); //not taking into account the thickness (area integral)
			ePressureLoad.add(dirXY);
		}
		
		//}
		
		ePressureLoad.scale(getPressureLoadValue());//Pressure
		ePressureLoad.scale(-1.0);
		return ePressureLoad;
	}
	
	public double calculateElementCrackLength(Element e) throws Exception{
		
		//nodal phase-field variable
		IMatrix phi = new IMatrix(1,e.getIncidence().size());

		double[] phaseField = new double[e.getIncidence().size()];
		phaseField = this.getAdditionalStateVariables(e);
		phi.setRow(0, phaseField);
		
		double elementCrackLength=0.0;
		
		//calculation of crack length
		
		AnalysisModel analysisModel = e.getAnalysisModel();
		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		Shape shape = e.getShape();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
		
		while (gns.hasNext()) {
			Degeneration degeneration = gns.next();
			Material mat = degeneration.getMaterial();
			IVector def = this.calculatesPfGradients(e, degeneration, analysisModel);
			IVector nablaPhi = this.getReducedPhaseFieldGradient(analysisModel, def);
			GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
			
			double crackLengthPartial=0.0;
			
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			double l0 = (Double) mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
			double C0 = alpha.getC0();
			
			IVector aux = new IVector(1);
			aux.mul(phi,shapeFunction);
			crackLengthPartial = (aux.getElement(0)*aux.getElement(0))/(C0*l0)+(l0*(nablaPhi.normSquared())/C0);
			//crackLengthPartial = (2*aux.getElement(0)+(1-2)*aux.getElement(0)*aux.getElement(0))/(C0*l0)+(l0*(nablaPhi.normSquared())/C0);
			
			double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
			double weight = degeneration.getRepresentation().getWeight();
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			double coeff = e.getElmCoefficient();
			
			elementCrackLength = elementCrackLength + crackLengthPartial* intFactor * weight * jac * coeff;
			
		}
		
		return elementCrackLength;
	}

	
	public double calculateElementVfp(Element e) throws Exception{
		
		double elementVfp=0.0;
		
		AnalysisModel analysisModel = e.getAnalysisModel();
		ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
		Shape shape = e.getShape();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
		
		while (gns.hasNext()) {
			
			Degeneration degeneration = gns.next();
			
			//PhaseFieldGradient
			
			IVector def = this.calculatesPfGradients(e, degeneration, analysisModel);
			IVector nablaPhi = this.getReducedPhaseFieldGradient(analysisModel, def);
			
			//nodal displacements
			
			IMatrix displacement = new IMatrix(e.getNumberOfDegreesOfFreedom()/e.getIncidence().size(),e.getIncidence().size());
			displacement.setZero();
			ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
			int cont=0;
			int k;
			while (nodes.hasNext()) {
				Node node = nodes.next();
			    for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
			    	k = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
			        if (k > 0) {
			        	displacement.setElement(i, cont, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
			        } else {
			        	if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
			        		displacement.setElement(i,cont, node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i));
			        	}
			        }
			    }
			    cont++;
			}
			
			//shapeFunction
			
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			
			//Crack Volume due to P
		
			
			double volumePartial=0.0;
			
			IVector aux = new IVector(e.getNumberOfDegreesOfFreedom()/e.getIncidence().size());
			aux.mul(displacement, shapeFunction);
			aux.dot(nablaPhi);
			
			volumePartial = aux.getElement(0);

			double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
			double weight = degeneration.getRepresentation().getWeight();
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			double coeff = e.getElmCoefficient();
			
			elementVfp = elementVfp + volumePartial* intFactor * weight * jac * coeff;
			
		}
		
		return elementVfp;
	}
}
