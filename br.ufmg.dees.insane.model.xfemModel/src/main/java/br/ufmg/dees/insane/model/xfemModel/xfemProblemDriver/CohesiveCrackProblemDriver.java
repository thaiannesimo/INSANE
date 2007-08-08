/**
 * 
 */
package br.ufmg.dees.insane.model.xfemModel.xfemProblemDriver;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.ParametricElement;
import br.ufmg.dees.insane.model.femModel.elementNode.ElementNode;
import br.ufmg.dees.insane.model.femModel.problemDriver.ParametricPhysicallyNonLinearSolidMech;
import br.ufmg.dees.insane.model.xfemModel.enrichmentFunction.EnrichmentFunction;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.CrackInterior;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.CrackTip;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.EnrichmentItem;
import br.ufmg.dees.insane.model.xfemModel.xfemElement.XFEMElement;
import br.ufmg.dees.insane.model.xfemModel.xfemElementNode.XFEMElementNode;
import br.ufmg.dees.insane.shape.Shape;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.MismatchedSizeException;
import br.ufmg.dees.insane.util.xfem.Segment;

/**
 * @author Kelson Wolff
 *
 */
public class CohesiveCrackProblemDriver extends
		ParametricPhysicallyNonLinearSolidMech {
	private static final long serialVersionUID = 1L;

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.femModel.problemDriver.ParametricPhysicallyNonLinearSolidMech#getC(br.ufmg.dees.insane.model.femModel.element.Element)
	 */
	@Override
	public IMatrix getC(Element e) throws Exception {
		// TODO Auto-generated method stub
		return this.getIncrementalC(e);
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.femModel.problemDriver.ParametricPhysicallyNonLinearSolidMech#getE(br.ufmg.dees.insane.model.femModel.element.Element)
	 */
	@Override
	public IVector getE(Element e) {
		// TODO Auto-generated method stub
		return super.getE(e);
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.femModel.problemDriver.ParametricPhysicallyNonLinearSolidMech#getF(br.ufmg.dees.insane.model.femModel.element.Element)
	 */
	@Override
	public IVector getF(Element e) throws Exception {
		// TODO Auto-generated method stub
		if(((XFEMElement)e).isEnriched()){
			IVector F = this.getStandardF((XFEMElement)e);
			F.followedByBottom(this.getEnrichedF((XFEMElement) e));
			return F;
		}
		else
			return super.getF(e);
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.femModel.problemDriver.ParametricPhysicallyNonLinearSolidMech#getIncrementalC(br.ufmg.dees.insane.model.femModel.element.Element)
	 */
	@Override
	public IMatrix getIncrementalC(Element e) throws Exception {
		// TODO Auto-generated method stub
		if(((XFEMElement)e).isEnriched())
		// Computes the enriched stiffness matrix
			return this.getEnrichedIncrementalC((XFEMElement)e);
		else
		// Computes the standard stiffness matrix
			return this.getStandardIncrementalC((XFEMElement)e);
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.femModel.problemDriver.ParametricPhysicallyNonLinearSolidMech#getTotalC(br.ufmg.dees.insane.model.femModel.element.Element)
	 */
	@Override
	public IMatrix getTotalC(Element e) throws Exception {
		// TODO Auto-generated method stub
		return super.getTotalC(e);
	}
	
	public IMatrix getStandardIncrementalC(XFEMElement e) throws Exception{
		return super.getIncrementalC(e);
	}
	
	public IMatrix getEnrichedIncrementalC(XFEMElement e) throws Exception{
		int numberOfDegreesOfFreedom = e.getNumberOfStandardDOFs() + e.getNumberOfEnrichedDOFs();
		IMatrix enrStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom,numberOfDegreesOfFreedom);
		enrStiffnessMatrix.setZero();
	    IMatrix enrFinalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom,numberOfDegreesOfFreedom);
	    enrFinalStiffnessMatrix.setZero();
	    List<Degeneration> dgs = ((ParametricElement)e).getDegenerations();
		int lastPosition = ((ParametricElement)e).getDegenerations().size() - 1;
		List<Degeneration> dgns2D = new ArrayList<Degeneration>();
		List<Degeneration> dgns1D = new ArrayList<Degeneration>();
		for(int i=0; i<lastPosition-1; i++)
			dgns2D.add(dgs.get(i));
		for(int j=lastPosition-1; j<=lastPosition; j++)
			dgns1D.add(dgs.get(j));
		ListIterator<Degeneration> gns;
		if(e.isCohesiveCrackSplited())
			gns = dgns2D.listIterator();
		else
			gns = dgs.listIterator();
		AnalysisModel analysisModel = e.getAnalysisModel();
	    Shape shape = e.getShape();
	    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
		while(gns.hasNext()) {
		    Degeneration degeneration = gns.next();
	        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
	        IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
	        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
	        IMatrix Bu = this.getStandardBmatrixAt(degeneration, e);
	        IMatrix Ba = this.getEnrichedBmatrixAt(degeneration, e);
	        Bu.followedByAtRight(Ba);
	        IMatrix matrixB = degeneration.internalVariableOperatorModifier(Bu);
	        IMatrix matrixC = degeneration.mountCt();
	        IMatrix k1= new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
	        k1.mulTransposeLeft(matrixB, matrixC);
	        enrStiffnessMatrix.mul(k1,matrixB);
	        double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix,degeneration.getGeometricProperties());
	        double weight = degeneration.getRepresentation().getWeight();
	        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction,cartesianNodalCoordsMatrix);
	        double coeff = e.getElmCoefficient();
	        enrStiffnessMatrix.setScale(weight*jac*intFactor*coeff);
	        enrFinalStiffnessMatrix.add(enrStiffnessMatrix); 
		}
		
		if(e.isCohesiveCrackSplited()){
			int nbOfEnrDOFs = e.getNumberOfEnrichedDOFs();
			IMatrix cohesiveCrackStiffnessMatrix = new IMatrix(nbOfEnrDOFs,nbOfEnrDOFs);
			cohesiveCrackStiffnessMatrix.setZero();
			IMatrix cohesiveCrackLocalStiffnessMatrix = new IMatrix(nbOfEnrDOFs,nbOfEnrDOFs);
			cohesiveCrackLocalStiffnessMatrix.setZero();
			ListIterator<Degeneration> gns1D = dgns1D.listIterator();
			while(gns1D.hasNext()){
				Degeneration degeneration = gns1D.next();
				IMatrix N = this.getEnrichedNmatrixAt1Ddomain(degeneration, e);
				IMatrix T = degeneration.mountC();
				
				IMatrix k2= new IMatrix(e.getNumberOfEnrichedDOFs(), T.getNumCol());
		        k2.mulTransposeLeft(N, T);
		        cohesiveCrackStiffnessMatrix.mul(k2, N);
		        double weight = degeneration.getRepresentation().getWeight();
		        cohesiveCrackStiffnessMatrix.setScale(weight);
		        cohesiveCrackLocalStiffnessMatrix.add(cohesiveCrackStiffnessMatrix);
			}
			
			CrackInterior crackInt = null;
			ListIterator<EnrichmentItem> enrItems = e.getEnrichmentItemList().listIterator();
			while(enrItems.hasNext()){
				EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();
				if(enrItem instanceof CrackInterior)
					crackInt = (CrackInterior) enrItem;
			}
			int lastIndex = crackInt.getMyTips().size() - 1;
			CrackTip cTip = crackInt.getMyTips().get(lastIndex);
			Segment crackSegment = cTip.getTipSegment();
			IPoint3d vectorCrack = new IPoint3d(crackSegment.getFirstPoint().getX()-crackSegment.getSecondPoint().getX(),crackSegment.getFirstPoint().getY()-crackSegment.getSecondPoint().getY());
			double normVectorCrack = Math.sqrt(Math.pow(vectorCrack.getX(), 2.0) + Math.pow(vectorCrack.getY(), 2.0));
			double c = vectorCrack.getX()/normVectorCrack;
			double s = vectorCrack.getY()/normVectorCrack;
			
			IMatrix Transform = new IMatrix(nbOfEnrDOFs,nbOfEnrDOFs);
			Transform.setZero();
			for(int m=0; m<nbOfEnrDOFs-1; m+=2){
				Transform.setElement(m, m, c);		Transform.setElement(m, m+1, s);
				Transform.setElement(m+1, m, -s);	Transform.setElement(m+1, m+1, c);
			}
			
			IMatrix TransfT = new IMatrix(nbOfEnrDOFs,nbOfEnrDOFs);
			TransfT.setZero();
			TransfT.transpose(Transform);
			TransfT.mul(cohesiveCrackLocalStiffnessMatrix);
			IMatrix cohesiveCrackGlobalStiffnessMatrix = new IMatrix(nbOfEnrDOFs,nbOfEnrDOFs);
			cohesiveCrackGlobalStiffnessMatrix.setZero();
			cohesiveCrackGlobalStiffnessMatrix.mul(TransfT, Transform);
			
			int initialPosition = e.getNumberOfStandardDOFs();
			int finalPosition = e.getNumberOfStandardDOFs() + e.getNumberOfEnrichedDOFs();
			for(int k=initialPosition; k<finalPosition; k++){
				for(int l=initialPosition; l<finalPosition; l++){
					double temp1 = enrFinalStiffnessMatrix.getElement(k, l);
					double temp2 = cohesiveCrackGlobalStiffnessMatrix.getElement(k-initialPosition, l-initialPosition);
					enrFinalStiffnessMatrix.setElement(k, l, temp1 + temp2);
				}
			}
		}
	return(enrFinalStiffnessMatrix);
	}
	
	public IMatrix getStandardBmatrixAt(Degeneration gaussPoint, XFEMElement e){
		// computes the standard part of B matrix --> Bu
		AnalysisModel analysisModel = e.getAnalysisModel();
	    Shape shape = e.getShape();
	    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
	    double[] naturalCoords = gaussPoint.getRepresentation().getNaturalcoords().toDouble();
	    IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
		IMatrix Bu = analysisModel.getInternalVariableOperator(derivedShapeFunction, secondDerivedShapeFunction,shapeFunction, cartesianNodalCoordsMatrix);
		return Bu;
	}
	
	public IMatrix getEnrichedBmatrixAt(Degeneration gaussPoint, XFEMElement e){
		// computes the enriched part of B matrix --> Ba
	    Shape shape = e.getShape();
	    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
	    double[] naturalCoords = gaussPoint.getRepresentation().getNaturalcoords().toDouble();
	    IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
		IMatrix Ba = new IMatrix(1,1);
		IMatrix gradPhiGP = null; // gradient of enrichment function at gauss point
		IMatrix temp = null;
		double N, dNdX, dNdY, phiGP, dPhidXGP, dPhidYGP;
		ArrayList<ElementNode> nodes = e.getIncidence();
		for(int i=0; i<nodes.size(); i++){
			XFEMElementNode node = (XFEMElementNode) nodes.get(i);
			if(node.getIsEnriched()){
				N = shapeFunction.getElement(i);
				dNdX = derivedShapeFunction.getElement(0, i);
				dNdY = derivedShapeFunction.getElement(1, i);
				
				ListIterator<EnrichmentItem> enrItems = node.getEnrichmentItemListOfNode().listIterator();
				while(enrItems.hasNext()){
					EnrichmentItem enrItem = enrItems.next();
					
					ListIterator<EnrichmentFunction> enrFns = enrItem.getMyEnrichFns().listIterator();
					while(enrFns.hasNext()){
						EnrichmentFunction enrFn = enrFns.next();
						enrFn.findActiveEnrichmentItem(enrItem);
						
						phiGP = enrFn.evaluateYourSelfAt(e, gaussPoint);
						gradPhiGP = enrFn.evaluateYourGradAt(gaussPoint);
						dPhidXGP = gradPhiGP.getElement(0, 0);
						dPhidYGP = gradPhiGP.getElement(1, 0);
						
						double a = dNdX * phiGP + N * dPhidXGP;
						double b = dNdY * phiGP + N * dPhidYGP;
						
						temp = new IMatrix(3,2);
						temp.setElement(0, 0, a);	temp.setElement(0, 1, 0.0);
						temp.setElement(1, 0, 0.0);	temp.setElement(1, 1, b);
						temp.setElement(2, 0, b);	temp.setElement(2, 1, a);
						
						Ba.followedByAtRight(temp);
					}
				}
			}
		}
		return Ba;
	}

	public IVector getStandardF(XFEMElement e) throws MismatchedSizeException, Exception{
		int numberOfDegreesOfFreedom = e.getNumberOfStandardDOFs();
		IVector internalForce = new IVector(numberOfDegreesOfFreedom);
		internalForce.zero();
		List<Degeneration> dgs = ((ParametricElement)e).getDegenerations();
		int lastPosition = ((ParametricElement)e).getDegenerations().size() - 1;
		List<Degeneration> dgns = new ArrayList<Degeneration>();
		for(int i=0; i<lastPosition-1; i++)
			dgns.add(dgs.get(i));
		ListIterator<Degeneration> gns;
		if(e.isCohesiveCrackSplited())
			gns = dgns.listIterator();
		else
			gns = dgs.listIterator();
	    AnalysisModel analysisModel = e.getAnalysisModel();
	    Shape shape = e.getShape();
	    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
		while(gns.hasNext()) {
	        Degeneration degeneration = gns.next();
	        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
	        IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
	        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IVector f = new IVector(numberOfDegreesOfFreedom);
			double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix,degeneration.getGeometricProperties());
			IMatrix matrixB = this.getStandardBmatrixAt(degeneration, e);
			matrixB = degeneration.internalVariableOperatorModifier(matrixB);
			matrixB.transpose();
	        f.mul(matrixB,((ParametricElement)e).getDegenerationDualInternalVariables(degeneration));
	        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction,cartesianNodalCoordsMatrix);
	        double weight = degeneration.getRepresentation().getWeight();
			double integrationCoef = (weight*jac*intFactor*(e.getElmCoefficient()));
			f.scale(integrationCoef);
			internalForce.add(f);
		}
		return internalForce;
	}
	
	public IVector getEnrichedF(XFEMElement e) throws MismatchedSizeException, Exception{
		int numberOfDegreesOfFreedom = e.getNumberOfEnrichedDOFs();
		IVector internalForce = new IVector(numberOfDegreesOfFreedom);
		internalForce.zero();
		List<Degeneration> dgs = ((ParametricElement)e).getDegenerations();
		int lastPosition = ((ParametricElement)e).getDegenerations().size() - 1;
		List<Degeneration> dgns2D = new ArrayList<Degeneration>();
		List<Degeneration> dgns1D = new ArrayList<Degeneration>();
		for(int i=0; i<lastPosition-1; i++)
			dgns2D.add(dgs.get(i));
		for(int j=lastPosition-1; j<=lastPosition; j++)
			dgns1D.add(dgs.get(j));
		ListIterator<Degeneration> gns;
		if(e.isCohesiveCrackSplited())
			gns = dgns2D.listIterator();
		else
			gns = dgs.listIterator();
	    AnalysisModel analysisModel = e.getAnalysisModel();
	    Shape shape = e.getShape();
	    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
		while(gns.hasNext()) {
	        Degeneration degeneration = (Degeneration) gns.next();
	        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
	        IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
	        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IVector f = new IVector(numberOfDegreesOfFreedom);
			double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix,degeneration.getGeometricProperties());
			IMatrix matrixB = this.getEnrichedBmatrixAt(degeneration, e);
			matrixB = degeneration.internalVariableOperatorModifier(matrixB);
			matrixB.transpose();
	        f.mul(matrixB,((ParametricElement)e).getDegenerationDualInternalVariables(degeneration));
	        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction,cartesianNodalCoordsMatrix);
	        double weight = degeneration.getRepresentation().getWeight();
			double integrationCoef = (weight*jac*intFactor*(e.getElmCoefficient()));
			f.scale(integrationCoef);
			internalForce.add(f);
		}
		
		if(e.isCohesiveCrackSplited()){
			int nbOfEnrDOFs = e.getNumberOfEnrichedDOFs();
			IVector cohesiveCrackInternalForce = new IVector(nbOfEnrDOFs);
			cohesiveCrackInternalForce.zero();
			ListIterator<Degeneration> gns1D = dgns1D.listIterator();
			while(gns1D.hasNext()){
				Degeneration degeneration = gns1D.next();
				double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
				IPoint3d gPoint = new IPoint3d(naturalCoords[0],naturalCoords[1]);
		        IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
		        IVector f2= new IVector(e.getNumberOfEnrichedDOFs());
				double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix,degeneration.getGeometricProperties());
				IMatrix N = this.getEnrichedNmatrixAt1Ddomain(degeneration, e);
				IVector u_t_n = e.getCohesiveCrackDisplacementsAt(gPoint);
				AnalysisModel aModel = degeneration.getRepresentation().getAnalysisModel();
				Material mater = degeneration.getMaterial();
				HashMap<Object, Object> cv = degeneration.getRepresentation().getConstitutiveVariables();
				HashMap<Object, Object> pv = degeneration.getRepresentation().getPreviousVariables();
		        IVector t_local = degeneration.getRepresentation().getCm().mountDualInternalVariableVector(u_t_n, aModel, mater, cv, pv);
		        N.transpose();
				f2.mul(N, t_local);
				double thickness = ((PrescribedDegeneration)degeneration).getThickness();
		        double weight = degeneration.getRepresentation().getWeight();
		        double integrationCoef = (weight*intFactor*thickness);
		        f2.scale(integrationCoef);
		        cohesiveCrackInternalForce.add(f2);
			}
			
			CrackInterior crackInt = null;
			ListIterator<EnrichmentItem> enrItems = e.getEnrichmentItemList().listIterator();
			while(enrItems.hasNext()){
				EnrichmentItem enrItem = enrItems.next();
				if(enrItem instanceof CrackInterior)
					crackInt = (CrackInterior) enrItem;
			}
			int lastIndex = crackInt.getMyTips().size() - 1;
			CrackTip cTip = crackInt.getMyTips().get(lastIndex);
			Segment crackSegment = cTip.getTipSegment();
			IPoint3d vectorCrack = new IPoint3d(crackSegment.getFirstPoint().getX()-crackSegment.getSecondPoint().getX(),crackSegment.getFirstPoint().getY()-crackSegment.getSecondPoint().getY());
			double normVectorCrack = Math.sqrt(Math.pow(vectorCrack.getX(), 2.0) + Math.pow(vectorCrack.getY(), 2.0));
			double c = vectorCrack.getX()/normVectorCrack;
			double s = vectorCrack.getY()/normVectorCrack;
			IMatrix Transf = new IMatrix(2,2);
			Transf.setElement(0, 0, c);		Transf.setElement(0, 1, s);
			Transf.setElement(1, 0, -s);	Transf.setElement(1, 1, c);
			Transf.transpose();
			
			IMatrix Transform = new IMatrix(nbOfEnrDOFs,nbOfEnrDOFs);
			Transform.setZero();
			for(int m=0; m<nbOfEnrDOFs-1; m+=2){
				Transform.setElement(m, m, c);		Transform.setElement(m, m+1, s);
				Transform.setElement(m+1, m, -s);	Transform.setElement(m+1, m+1, c);
			}
			IVector internalCrackForce = new IVector(nbOfEnrDOFs);
			Transform.transpose();
			internalCrackForce.mul(Transform, cohesiveCrackInternalForce);
			
			int initialPosition = 0;
			int finalPosition = e.getNumberOfEnrichedDOFs();
			for(int k=initialPosition; k<finalPosition; k++){
				double temp1 = internalForce.getElement(k);
				double temp2 = internalCrackForce.getElement(k);
				internalForce.setElement(k, temp1 + temp2);
			}
		}
		return internalForce;
	}
	
	public IMatrix getEnrichedNmatrixAt1Ddomain(Degeneration gaussPoint, XFEMElement e){
		IMatrix N = new IMatrix(1,1);
		Shape shape = e.getShape();
	    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
	    double[] naturalCoords = gaussPoint.getRepresentation().getNaturalcoords().toDouble();
	    IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
	    double n;
		ArrayList<ElementNode> nodes = e.getIncidence();
		for(int i=0; i<nodes.size(); i++){
			XFEMElementNode node = (XFEMElementNode) nodes.get(i);
			if(node.getIsEnriched()){
				n = shapeFunction.getElement(i);
				IMatrix temp = new IMatrix(2,2);
				temp.setElement(0, 0, n);		temp.setElement(0, 1, 0.0);
				temp.setElement(1, 0, 0.0);		temp.setElement(1, 1, n);
				N.followedByAtRight(temp);
			}
		}
		return N;
	}
	
	public IMatrix getEnrichedNmatrixAt2Ddomain(Degeneration gaussPoint, XFEMElement e){
		IMatrix N = new IMatrix(1,1);
		Shape shape = e.getShape();
	    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
	    double[] naturalCoords = gaussPoint.getRepresentation().getNaturalcoords().toDouble();
	    IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
	    double n;
		ArrayList<ElementNode> nodes = e.getIncidence();
		for(int i=0; i<nodes.size(); i++){
			XFEMElementNode node = (XFEMElementNode) nodes.get(i);
			if(node.getIsEnriched()){
				ListIterator<EnrichmentItem> enrItems = node.getEnrichmentItemListOfNode().listIterator();
				while(enrItems.hasNext()){
					EnrichmentItem enrItem = enrItems.next();
					ListIterator<EnrichmentFunction> enrFns = enrItem.getMyEnrichFns().listIterator();
					while(enrFns.hasNext()){
						EnrichmentFunction enrFn = (EnrichmentFunction) enrFns.next();
						enrFn.findActiveEnrichmentItem(enrItem);
						double phiGP = enrFn.evaluateYourSelfAt(e, gaussPoint);
						n = shapeFunction.getElement(i);
						IMatrix temp = new IMatrix(2,2);
						temp.setElement(0, 0, phiGP*n);		temp.setElement(0, 1, 0.0);
						temp.setElement(1, 0, 0.0);		temp.setElement(1, 1, phiGP*n);
						N.followedByAtRight(temp);
					}
				}
			}
		}
		return N;
	}
	
//	public IVector getCohesiveCrackTractions(Degeneration gaussPoint, XFEMElement e){
//		IMatrix T = gaussPoint.mountC();
//		
//		IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();   
//	    double[] naturalCoords = gaussPoint.getRepresentation().getNaturalcoords().toDouble();
//	    IVector shapeFunctions = e.getShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
//	    int j = 0;
//		
//		double enrichedDx = 0.0;
//		double enrichedDy = 0.0;
//		ListIterator nodes = e.getIncidence().listIterator();
//		while(nodes.hasNext()){
//			XFEMElementNode node = (XFEMElementNode) nodes.next();
//			if(node.getIsEnriched() == true){
//				DoublePointValues displacements = (DoublePointValues) node.getNodeValues(Node.STATE_VARIABLE);
//				ArrayList<Double> displacems = displacements.getDoublePointValue();
//				int initCount = node.getNumberOfStandardDOFs();
//				enrichedDx += shapeFunctions.getElement(j) * displacems.get(initCount);
//				enrichedDy += shapeFunctions.getElement(j) * displacems.get(initCount+1);
//			}
//			j++;
//		}
//		IVector Nb = new IVector(2);
//		Nb.setElement(0, enrichedDx);
//		Nb.setElement(1, enrichedDy);
//		
//		CrackInterior crackInt = null;
//		ListIterator enrItems = e.getEnrichmentItemList().listIterator();
//		while(enrItems.hasNext()){
//			EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();
//			if(enrItem instanceof CrackInterior)
//				crackInt = (CrackInterior) enrItem;
//		}
//		int lastIndex = crackInt.getMyTips().size() - 1;
//		CrackTip cTip = crackInt.getMyTips().get(lastIndex);
//		Segment crackSegment = cTip.getTipSegment();
//		IPoint3d vectorCrack = new IPoint3d(crackSegment.getSecondPoint().getX()-crackSegment.getFirstPoint().getX(),crackSegment.getSecondPoint().getY()-crackSegment.getFirstPoint().getY());
//		double normVectorCrack = Math.sqrt(Math.pow(vectorCrack.getX(), 2.0) + Math.pow(vectorCrack.getY(), 2.0));
//		double c = vectorCrack.getX()/normVectorCrack;
//		double s = vectorCrack.getY()/normVectorCrack;
//		IMatrix Transf = new IMatrix(2,2);
//		Transf.setElement(0, 0, c);		Transf.setElement(0, 1, s);
//		Transf.setElement(1, 0, -s);		Transf.setElement(1, 1, c);
//		
//		IMatrix TransfT = new IMatrix(2,2);
//		TransfT.setZero();
//		TransfT.transpose(Transf);
//		
//		TransfT.mul(T);
//		IMatrix aux = new IMatrix(2,2);
//		aux.setZero();
//		aux.mul(TransfT, Transf);
//		
//		IVector t = new IVector(2);
//		t.zero();
//		t.mul(aux, Nb);
//		
//		return t;
//	}

}
