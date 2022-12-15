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
 * This class overrides the getPfF to account for the portion related to pressure load in the phase-field residual formula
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
			
			IVector test = new IVector (e.getNumberOfDegreesOfFreedom());
			test = (IVector) e.getElementValues("PressureLoad");    
			
			//if (e.elementValuesContainsKey("PressureLoad")) {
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
				
				aux3.scale(-1.0);  //positive or negative PF residual sign   
				aux3.scale(this.pLoad); 
				      
				aux.add(aux3); //only Elements where we previously added PressureLoad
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
	
  public IVector getPressureLoad(Element e) throws Exception {
    AnalysisModel analysisModel = e.getAnalysisModel();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    Shape shape = e.getShape();
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    IVector ePressureLoad = new IVector(e.getNumberOfDegreesOfFreedom());
    
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IVector def = this.calculatesPfGradients(e, degeneration, analysisModel);
      IVector nablaPhi = this.getReducedPhaseFieldGradient(analysisModel, def);
      
      double norm = nablaPhi.norm();
      if (!(norm == 0)) {
        nablaPhi.scale(1 / norm);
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
      dirXY.scale(intFactor * weight * jac * coeff);
      ePressureLoad.add(dirXY);
    }
    
    ePressureLoad.scale(this.getPressureLoadValue());//Pressure
    ePressureLoad.scale(-1.0);
    return ePressureLoad;   
  }
	
}
