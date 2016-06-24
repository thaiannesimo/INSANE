package br.ufmg.dees.insane.model.gfemModel.crackGrowth.SIFcalculator;

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.GFemAnalysisModel;
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.gfemModel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class to compute Interaction integral, I, aiming to calculate mode i & ii SIF.
 * @author Mohammad Malekan, Felicio Barros
 * @since June 2016
 * @see An extended finite element library, Bordas et al., Int. J. Numer. Meth. Engng, 2006; n.2, pp. 1–33
 * @see Also, An Object-Oriented approach to the XFEM with Applications to Fracture Mechanics, Nguyen Vinh Phu, 2005  
 */
public class computeInteractionIntegral {
	private Model model;
	private String[] mode;
	private crackData crackData;

	/**
	 * compute the interaction integral for SIF calculation.
	 * Steps:
	 * 1- detection of the elements on which we integrate
	 * 2- loop over these elements
	 * 3- loop over Gauss points
	 * 4- computation of stress, strain in "LOCAL COORDINATES"!
	 * 5- computation of the auxilliary fields: AuxStress and AuxEps and AuxGradDisp
	 * 6- computation of I1 (for K_I) and I2 (For K_II)
	 * @throws Exception 
	 */
	public ArrayList<Double> getInteractionIntegral() throws Exception {
		ArrayList<Double> InteractionIntegral = new ArrayList<Double>();
		double[] I = {0, 0};
		double dqdx1, dqdx2;
		// inclination angle and rotation matrix
		IMatrix r = new IMatrix(2,2);
		double alpha = this.getCrackData().getCrackDirectionAngle();
		r.setElement(1, 1, Math.cos(alpha));
		r.setElement(1, 2, Math.sin(alpha));
		r.setElement(2, 1, -Math.sin(alpha)); 
		r.setElement(2, 2, Math.cos(alpha));
		
		IMatrix rTranspose = r.transpose3();
		
	    // LOOP ON ELEMENTS IN THE INTEGRATION DOMAIN
		ListIterator<Element> elements = this.getElementsIntIntegral().listIterator();
		//radius of interaction integral domain
		double radius = 2.0 * Math.sqrt(this.getMyArea(this.getCrackData().getCrackTipElement()));
		ArrayList<Double> crackTipPoint = this.getCrackData().getCrackTipPoint();
		while (elements.hasNext()) {
			Element element = elements.next();
			ArrayList<Double> q = new ArrayList<Double>();
			for (int i = 0; i < element.getIncidence().size(); i++) {
				double xp = element.getIncidence().get(i).getX();
				double yp = element.getIncidence().get(i).getY();
				double rad = Math.sqrt(Math.pow((crackTipPoint.get(0) - xp), 2) + Math.pow((crackTipPoint.get(1) - yp), 2));
				if (rad <= radius) {
					q.add(1.0);
				} else {
					q.add(0.0);
				}
			}
			IVector disp = new IVector(element.getStateVariables());
			//Loop over Element Gauss points
			ListIterator<Degeneration> gns = element.getDegenerations().listIterator();
			//Area around each Guass point
			double area = this.getMyArea(element);
			GFemAnalysisModel analysisModel = (GFemAnalysisModel) element.getAnalysisModel();
			EnrichedShape shape = (EnrichedShape) element.getShape();
			IMatrix cartesianNodalCoordsMatrix = element.getLocalCartesianNodalCoordsMatrix();
			while (gns.hasNext()) {
				Degeneration degeneration = gns.next();
				double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
				IMatrix shapeFunction = shape.getShapeFunction(naturalCoords, element);
				IMatrix origDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, element);
				IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
				IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
				matrixB = degeneration.internalVariableOperatorModifier(matrixB);
//				double jac = analysisModel.getJacobianTransformation(origDerivedShapeFunction, cartesianNodalCoordsMatrix);
				
				IMatrix dU1dx = new IMatrix(2, 2);
				for (int j = 0; j < matrixB.getNumCol(); j++) {
					dU1dx.setElement(1, 1, matrixB.getElement(1, 2*j) * disp.getElement(2*j-1));   // du1/dx
					dU1dx.setElement(1, 2, matrixB.getElement(2, 2*j+1) * disp.getElement(2*j-1));   // du1/dy
					dU1dx.setElement(2, 1, matrixB.getElement(1, 2*j) * disp.getElement(2*j));   // du2/dx
					dU1dx.setElement(2, 2, matrixB.getElement(2, 2*j+1) * disp.getElement(2*j));   // du2/dy
				}
				// COMPUTE DERIVATIVES OF WEIGHT FUNCTION Q 
		        double dqdx = 0.0; 
		        double dqdy = 0.0;
				for (int i = 0; i < element.getIncidence().size(); i++) {
					dqdx += derivedShapeFunction.getElement(1, i) * q.get(i);  // derivative of q w.r.t global x
		            dqdy += derivedShapeFunction.getElement(2, i) * q.get(i);  // derivative of q w.r.t global y
				}
				dqdx1 =  dqdx * Math.cos(alpha) + dqdy * Math.sin(alpha);
		        dqdx2 = -dqdx * Math.sin(alpha) + dqdy * Math.cos(alpha);

				// COMPUTE THE STRESS OF ELEM AT GAUSS POINT GP
//				IVector epsilon = element.getPointInternalVariables(degeneration);//matrixB.mul(disp);
				IVector sigma = element.getPointDualInternalVariables(naturalCoords);//.getC().mul(epsilon);

				// TRANSFORM THESE TERMS OF STATE (1) TO LOCAL CRACK TIP COORDINATE SYSTEM
				// using formula : (rot_matrix)*H*(rot_matrix)' 
				IMatrix rdu1dx = r.mul2(dU1dx);                        
				IMatrix LocalGradDisp = rdu1dx.mul2(rTranspose);          

				IVector LocalSigma = new IVector(3);
				double C2T = Math.cos(2.*alpha) ;
				double S2T = Math.sin(2.*alpha) ;

				LocalSigma.setElement(0, 0.5 * (sigma.getElement(0) + sigma.getElement(1)) + 
						0.5 * (sigma.getElement(0) - sigma.getElement(1)) * C2T + sigma.getElement(2) * S2T );
				LocalSigma.setElement(1, 0.5 * (sigma.getElement(0) + sigma.getElement(1)) - 
						0.5 * (sigma.getElement(0) - sigma.getElement(1)) * C2T - sigma.getElement(2) * S2T );
				LocalSigma.setElement(2, sigma.getElement(2) * C2T - 0.5 * (sigma.getElement(0) - sigma.getElement(1)) * S2T);

				// COMPUTATION OF COMPONENTS OF THE AUXILIARY FIELD
				IVector AuxEps = new IVector(3);
				IVector AuxStress = new IVector(3);
				IMatrix AuxGradDisp = new IMatrix(2,2);   

				double[] globalCoordGP = element.getCartesianPointCoords(naturalCoords).getVector();;

				// loop on modes
				for (int k = 0; k < this.getMode().length; k++) {
					AuxEps = this.getAuxEps(element, globalCoordGP, Integer.parseInt(this.getMode()[k]));
					AuxStress = this.getAuxStress(element, globalCoordGP, Integer.parseInt(this.getMode()[k]));
					AuxGradDisp = this.getAuxGradDisp(element, globalCoordGP, Integer.parseInt(this.getMode()[k]));

					// compute the interaction strain energy W(1,2)= sigma_{ij}*epsilon_{ij}		
					double W = LocalSigma.getElement(0)*AuxEps.getElement(1) + 
							2 * LocalSigma.getElement(2)*AuxEps.getElement(3) + LocalSigma.getElement(1)*AuxEps.getElement(2);
					// computing terms in the interaction integral ...
					double I1 = LocalSigma.getElement(0) * AuxGradDisp.getElement(1, 1) + LocalSigma.getElement(2) * AuxGradDisp.getElement(2, 1) * dqdx1 + 
							LocalSigma.getElement(2) * AuxGradDisp.getElement(1, 1) + LocalSigma.getElement(1) * AuxGradDisp.getElement(2, 1) * dqdx2;

					double I2 = AuxStress.getElement(1) * LocalGradDisp.getElement(1, 1) + AuxStress.getElement(3) * LocalGradDisp.getElement(2, 1) * dqdx1 +
							  AuxStress.getElement(3) * LocalGradDisp.getElement(1, 1) + AuxStress.getElement(2) * LocalGradDisp.getElement(2, 1) * dqdx2;
					
					// calculating jacobian
					IMatrix jacobian = new IMatrix(origDerivedShapeFunction.getNumRow(), cartesianNodalCoordsMatrix.getNumCol());
					jacobian.mul(origDerivedShapeFunction, cartesianNodalCoordsMatrix);
					
					I[k] += ((I1 + I2 - W*dqdx1) * area) * degeneration.getRepresentation().getWeight() * jacobian.determinantLU();
				}
			}
			
		} // end of loop over elements over integration circle
		for (int i = 0; i < I.length; i++) {
			InteractionIntegral.set(i, I[i]);
		}
		return InteractionIntegral;
	}

	public IVector getAuxEps(Element e, double[] g, int n) {
		IVector auxEpsilon = new IVector(3);
		double E = this.getModel().getMaterialsList().get(0).getMaterialValues("Elasticity".toUpperCase());
		double nu = this.getModel().getMaterialsList().get(0).getMaterialValues("POISSON");
		double[] crackTipCoords = {crackData.getCrackTipPoint().get(0),	crackData.getCrackTipPoint().get(1) };
		double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();
		double r = this.geometricProperties(crackTipCoords,	natCoordsInCartesian).get(0);
		double theta = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(1);
		double SQR = Math.sqrt(r);
		double CT = Math.cos(theta);
		double ST = Math.sin(theta);
		double CT2 = Math.cos(theta / 2);
		double ST2 = Math.sin(theta / 2);

		// derivatives of r, theta w.r.t local coordinate system
		double drdx = CT;
		double drdy = ST;
		double dtdx = -ST / r;
		double dtdy = CT / r;
		// the Kolosov coefficient
		double K = 0;
		if (e.getAnalysisModel() instanceof PlaneStress) {
			K = (3 - nu) / (1 + nu);
		} else if (e.getAnalysisModel() instanceof PlaneStrain) {
			K = 3 - 4 * nu;
		}
		double mu = E / (2 * (1 + nu));

		double FACDisp = Math.sqrt(1 / (2 * Math.PI)) / (2 * mu);

		double du1dr, du1dt, du2dr, du2dt;
		if (n == 1) {
			// mode I
			du1dr = FACDisp * 0.5 / SQR * CT2 * (K - CT);
			du1dt = FACDisp * SQR * (-0.5 * ST2 * (K - CT) + CT2 * ST);

			du2dr = FACDisp * 0.5 / SQR * ST2 * (K - CT);
			du2dt = FACDisp * SQR * (0.5 * CT2 * (K - CT) + ST2 * ST);

			// compute strain vector of auxiliary field
			auxEpsilon.setElement(1, du1dr * drdx + du1dt * dtdx); // epsilon_xx
			auxEpsilon.setElement(1, du2dr * drdy + du2dt * dtdy); // epsilon_yy
			auxEpsilon.setElement(3, (0.5) * ((du1dr * drdy + du1dt * dtdy) 
					+ (du2dr * drdx + du2dt * dtdx))); // epsilon_xy

		} else if (n == 2) {
			// mode II
			du1dr = FACDisp * 0.5 / SQR * ST2 * (K + 2 + CT);
			du1dt = FACDisp * SQR * (0.5 * CT2 * (K + 2 + CT) - ST2 * ST);

			du2dr = -FACDisp * 0.5 * (1 / SQR) * CT2 * (K - 2 + CT);
			du2dt = -FACDisp * SQR * (-0.5 * ST2 * (K - 2 + CT) - CT2 * ST);

			// compute strain vector of auxiliary field
			auxEpsilon.setElement(1, du1dr * drdx + du1dt * dtdx); // epsilon_xx
			auxEpsilon.setElement(1, du2dr * drdy + du2dt * dtdy); // epsilon_yy
			auxEpsilon.setElement(3, (0.5) * ((du1dr * drdy + du1dt * dtdy) 
					+ (du2dr * drdx + du2dt * dtdx))); // epsilon_xy
		}

		return auxEpsilon;
	}

	public IVector getAuxStress(Element e, double[] g, int n) {
		IVector auxStress = new IVector(3);
		double[] crackTipCoords = {crackData.getCrackTipPoint().get(0), crackData.getCrackTipPoint().get(1)};
		double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();
		double r = this.geometricProperties(crackTipCoords,	natCoordsInCartesian).get(0);
		double theta = this.geometricProperties(crackTipCoords,	natCoordsInCartesian).get(1);

		double CT2 = Math.cos(theta / 2);
		double ST2 = Math.sin(theta / 2);
		double C3T2 = Math.cos(3 * theta / 2);
		double S3T2 = Math.sin(3 * theta / 2);

		double FACStress = 1 / (Math.sqrt(2 * (Math.PI) * r));

		if (n == 1) {
			// mode I
			// compute stress vector
			auxStress.setElement(1, FACStress * CT2 * (1. - ST2 * S3T2)); // sigma_xx
			auxStress.setElement(2, FACStress * CT2 * (1. + ST2 * S3T2)); // sigma_yy
			auxStress.setElement(3, FACStress * ST2 * CT2 * C3T2); // sigma_xy

		} else if (n == 2) {
			// mode II
			auxStress.setElement(1, -FACStress * ST2 * (2. + CT2 * C3T2)); // sigma_xx
			auxStress.setElement(2, FACStress * ST2 * CT2 * C3T2); // sigma_yy
			auxStress.setElement(3, FACStress * CT2 * (1. - ST2 * S3T2)); // sigma_xy
		}

		return auxStress;
	}

	public IMatrix getAuxGradDisp(Element e, double[] g, int n) {
		IMatrix auxGradDips = new IMatrix(2, 2);
		double E = this.getModel().getMaterialsList().get(0).getMaterialValues("Elasticity".toUpperCase());
		double nu = this.getModel().getMaterialsList().get(0).getMaterialValues("POISSON");
		double[] crackTipCoords = {crackData.getCrackTipPoint().get(0), crackData.getCrackTipPoint().get(1)};
		double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();
		double r = this.geometricProperties(crackTipCoords,	natCoordsInCartesian).get(0);
		double theta = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(1);
		double SQR = Math.sqrt(r);
		double CT = Math.cos(theta);
		double ST = Math.sin(theta);
		double CT2 = Math.cos(theta / 2);
		double ST2 = Math.sin(theta / 2);

		// derivatives of r, theta w.r.t local coordinate system
		double drdx = CT;
		double drdy = ST;
		double dtdx = -ST / r;
		double dtdy = CT / r;
		// the Kolosov coefficient
		double K = 0;
		if (e.getAnalysisModel() instanceof PlaneStress) {
			K = (3 - nu) / (1 + nu);
		} else if (e.getAnalysisModel() instanceof PlaneStrain) {
			K = 3 - 4 * nu;
		}
		double mu = E / (2 * (1 + nu));

		double FACDisp = Math.sqrt(1 / (2 * Math.PI)) / (2 * mu);

		double du1dr, du1dt, du2dr, du2dt;
		if (n == 1) {
			// mode I
			du1dr = FACDisp * 0.5 / SQR * CT2 * (K - CT);
			du1dt = FACDisp * SQR * (-0.5 * ST2 * (K - CT) + CT2 * ST);

			du2dr = FACDisp * 0.5 / SQR * ST2 * (K - CT);
			du2dt = FACDisp * SQR * (0.5 * CT2 * (K - CT) + ST2 * ST);

			// compute derivative of displacement field of auxiliary field
			auxGradDips.setElement(1, 1, du1dr * drdx + du1dt * dtdx);
			auxGradDips.setElement(1, 2, du1dr * drdy + du1dt * dtdy);
			auxGradDips.setElement(2, 1, du2dr * drdx + du2dt * dtdx);
			auxGradDips.setElement(2, 2, du2dr * drdy + du2dt * dtdy);

		} else if (n == 2) {
			// mode II
			du1dr = FACDisp * 0.5 / SQR * ST2 * (K + 2 + CT);
			du1dt = FACDisp * SQR * (0.5 * CT2 * (K + 2 + CT) - ST2 * ST);

			du2dr = -FACDisp * 0.5 * (1 / SQR) * CT2 * (K - 2 + CT);
			du2dt = -FACDisp * SQR * (-0.5 * ST2 * (K - 2 + CT) - CT2 * ST);

			// compute derivative of displacement field of auxiliary field
			auxGradDips.setElement(1, 1, du1dr * drdx + du1dt * dtdx);
			auxGradDips.setElement(1, 2, du1dr * drdy + du1dt * dtdy);
			auxGradDips.setElement(2, 1, du2dr * drdx + du2dt * dtdx);
			auxGradDips.setElement(2, 2, du2dr * drdy + du2dt * dtdy);
		}
		return auxGradDips;
	}

	/**
	 * A method to obtain the elements in circle for Interaction integral.
	 * @return list of element(s)
	 */
	public ArrayList<Element> getElementsIntIntegral() {
		ArrayList<Element> listOfElement = new ArrayList<Element>();
		ArrayList<Double> crackTipPoint = this.getCrackData().getCrackTipPoint();
		double radius = 2.0 * Math.sqrt(this.getMyArea(this.getCrackData().getCrackTipElement()));
		ListIterator<Element> elements = this.model.getElementsList().listIterator();
		while (elements.hasNext()) {
			Element element = elements.next();
			for (int i = 0; i < element.getIncidence().size(); i++) {
				double xp = element.getIncidence().get(i).getX();
				double yp = element.getIncidence().get(i).getY();
				double rad = Math.sqrt(Math.pow((crackTipPoint.get(0) - xp), 2) + Math.pow((crackTipPoint.get(1) - yp), 2));
				if (rad <= radius) {
					listOfElement.add(element);
					break;
				}
			}
				
		}
		return listOfElement;
	}
	/**
	 * return r & theta of a point in relation to the crack tip.
	 * 
	 * @param coordinates
	 *            coordinates.
	 * @return list.
	 */
	public ArrayList<Double> geometricProperties(double[] crackTip,
			double[] coordinates) {

		double r;
		double theta;

		double a = coordinates[0];
		double b = coordinates[1];

		double lx, ly;

		double x0 = crackTip[0];
		double y0 = crackTip[1];

		lx = a - x0;
		ly = b - y0;

		double temp = Math.pow(lx, 2) + Math.pow(ly, 2);
		r = Math.sqrt(temp);

		if (r == 0) {
			theta = 0;
		} else {
			lx = lx / r;
			ly = ly / r;

			theta = Math.acos(lx);

			if (lx > 0) {
				if (ly * lx < 0) {
					theta = 2 * Math.PI - theta; // fourth quadrant
				}
			} else if (lx < 0) {
				if (ly * lx > 0) {
					theta = 2 * Math.PI - theta; // fourth quadrant
				}
			} else if (lx == 0) {
				if (ly < 0) {
					theta = 3 * Math.PI / 2; // third quadrant
				}
			}
		}

		// storing r and theta at ArrayList
		ArrayList<Double> geoProp = new ArrayList<Double>();
		geoProp.add(r);
		geoProp.add(theta);

		return geoProp;
	}

	/**
	 * Gets the area of this Element.
	 * @return Returns the area of this Element.
	 */
	public double getMyArea(Element e) {
		IMatrix area = new IMatrix(3, 3);
		ArrayList<double[]> coordsArray = new ArrayList<double[]>();
		for (int i = 0; i < e.getIncidence().size(); i++) {
			double[] coords = new double[3];
			coords[0] = e.getIncidence().get(i).getX();
			coords[1] = e.getIncidence().get(i).getY();
			coords[2] = e.getIncidence().get(i).getZ();
			coordsArray.add(coords);
		}
		ListIterator<double[]> coordsList = coordsArray.listIterator();
		int counter1 = 0;
		int counter2 = 0;
		int index = 0;
		while (coordsList.hasNext()) {
			double[] coords = new double[3];
			coords = (double[]) coordsList.next();
			if (counter1 == counter2) {
				area.setRow(index, coords);
				index++;
				counter2 = counter2 + 2;
			}
			counter1 = counter1 + 1;
		}
		area.setElement(0, 2, 1.0);
		area.setElement(1, 2, 1.0);
		area.setElement(2, 2, 1.0);
		return (0.5 * area.determinantLU());
	}
	
	public Model getModel() {
		return model;
	}

	public void setModel(Model model) {
		this.model = model;
	}

	public crackData getCrackData() {
		return this.crackData;
	}

	public void setCrackData(crackData crackData) {
		this.crackData = crackData;
	}

	public String[] getMode() {
		return mode;
	}

	public void setMode(String[] mode) {
		this.mode = mode;
	}

}