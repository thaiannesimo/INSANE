/**
 * 
 */
package br.ufmg.dees.insane.model.xfemModel.integrationRule;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.model.femModel.shape.L2;
import br.ufmg.dees.insane.model.femModel.shape.ShapeC0;
import br.ufmg.dees.insane.model.femModel.shape.T3;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.CrackTip;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.EnrichmentItem;
import br.ufmg.dees.insane.model.xfemModel.xfemElement.XFEMElement;
import br.ufmg.dees.insane.model.xfemModel.xfemElement.XFEMTriangular;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.AreaGaussPoint;
import br.ufmg.dees.insane.util.numericalIntegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;
import br.ufmg.dees.insane.util.xfem.Segment;

/**
 * @author Kelson Wolff
 *
 */
public class SplitGaussLegendreQuadrature extends IntegrationRule {
	
	protected int numberOfIntegrationPointsOn2dDomain;
	protected int numberOfIntegrationPointsOn1dDomain;
	protected List<IPoint3d> integrationPointsListOn2dDomain;
	protected List<IPoint3d> integrationPointsListOn1dDomain;
	protected List<Double> weightListOn2dDomain;
	protected List<Double> weightListOn1dDomain;

	public SplitGaussLegendreQuadrature() {
		super();
		// TODO Auto-generated constructor stub
		this.numberOfIntegrationPointsOn2dDomain = 0;
		this.integrationPointsListOn2dDomain = new ArrayList<IPoint3d>();
		this.weightListOn2dDomain = new ArrayList<Double>();
		this.numberOfIntegrationPointsOn1dDomain = 0;
		this.integrationPointsListOn1dDomain = new ArrayList<IPoint3d>();
		this.weightListOn1dDomain = new ArrayList<Double>();
	}

	@Override
	public void setUpIntegrationPoints(XFEMElement e, int nPoints) {
		// TODO Auto-generated method stub
		this.SetUpPointsOn2dDomain(e, nPoints);
		this.SetUpPointsOn1dDomain(e, 2);
	}
	
	public void SetUpPointsOn1dDomain(XFEMElement e, int nPoints){
		// get the crack segment defined in the global coordinate system
		Segment tipSeg = null;
		IPoint3d firstGlobalPoint = null;
		IPoint3d secondGlobalPoint = null;
		ListIterator<EnrichmentItem> enrItems = e.getEnrichmentItemList().listIterator();
		while(enrItems.hasNext()){
			EnrichmentItem enrItem = enrItems.next();
			if(enrItem instanceof CrackTip){
				tipSeg = ((CrackTip)enrItem).getTipSegment();
			}
		}
		
		// Modifies the coordinate system of crack segment from global to local system of parent triangular element.
		List<IPoint3d> localCrackPoints = new ArrayList<IPoint3d>();
		if(e instanceof XFEMTriangular){
			firstGlobalPoint = tipSeg.getFirstPoint();
			secondGlobalPoint = tipSeg.getSecondPoint();
			IPoint3d firstLocalPoint = e.cartesianCoordsToNaturalCoords(firstGlobalPoint);
			IPoint3d secondLocalPoint = e.cartesianCoordsToNaturalCoords(secondGlobalPoint);
			localCrackPoints.add(firstLocalPoint);
			localCrackPoints.add(secondLocalPoint);
		}
		else{
			// needs further implementation for other elements
		}
		
		// get Gauss points for crack segment
		IntegrationPoint standardQuad = new GaussPoint();
		
		List<Double> coordArray = new ArrayList<Double>(); //array containing the coordinates of the Gauss points
		List<Double> weight = new ArrayList<Double>(); //array containing the weights of the Gauss points
		for(int i=0; i<nPoints; i++){
			double x = standardQuad.getCoord(nPoints-1,i);
			coordArray.add(x);
			double w = standardQuad.getWeight(nPoints-1,i);
			weight.add(w);
		}
		
		// initialization ...
		List<IPoint3d> integrationPointVector = new ArrayList<IPoint3d>();
		List<Double> weightArray = new ArrayList<Double>();
		ShapeC0 FEInterpol = new L2();
		
		
		// ********************************************************************************
		// ******                       GET THE CRACK COORDS                         ******
		// ********************************************************************************

		IMatrix coord = new IMatrix(2,2);
		coord.setElement(0, 0, localCrackPoints.get(0).getX()); // coord. of first crack's point
		coord.setElement(0, 1, localCrackPoints.get(0).getY());

		coord.setElement(1, 0, localCrackPoints.get(1).getX()); // coord. of second crack's point
		coord.setElement(1, 1, localCrackPoints.get(1).getY());


		// ********************************************************************************
		// ******               LOOP ON GAUSS POINTS OF CRACK SEGMENT                ******
		// ********************************************************************************
		for(int i=0; i<coordArray.size(); i++){
			// transform this Gauss point to the global coord : \sum{N_i*x_i}
			double[] coords = new double[1];
			coords[0] = coordArray.get(i);
			IVector temp = FEInterpol.getShapeFunction(coords, null);

			double xAux = 0.0;
			double yAux = 0.0;

			for(int k=0; k<2; k++){
				double x = coord.getElement(k,0);
				double y = coord.getElement(k,1);
				xAux += temp.getElement(k) * x;
				yAux += temp.getElement(k) * y;
			}
			IPoint3d newIntPoint = new IPoint3d(xAux,yAux);

			double jac = 0.5 * firstGlobalPoint.distance(secondGlobalPoint);
			double newWeight = jac * weight.get(i);

			integrationPointVector.add(newIntPoint);
			weightArray.add(newWeight);
		}
		
		this.integrationPointsListOn1dDomain.addAll(integrationPointVector);
		this.weightListOn1dDomain.addAll(weightArray);
		this.numberOfIntegrationPointsOn1dDomain = this.integrationPointsListOn1dDomain.size();
	}
	
	/**
	 * Computes the Gauss points for provided XFEMElement e (splited by a crack on 2D
	 * domain) using the triangular sub-elements got from class Partitioning2D.
	 * @param e The provided XFEMElement.
	 * @param nPoints The number of integration points for provided XFEMElement e.
	 */
	public void SetUpPointsOn2dDomain(XFEMElement e, int nPoints){
		// get the subtriangles defined in the global coordinate system
		List<List<IPoint3d>> globalSubTri = e.partitionMySelfInGlobalCoords();
		// Modifies the coordinate system of subtriangles from global to local system of parent triangular element.
		List<List<IPoint3d>> localSubTri = new ArrayList<List<IPoint3d>>();
		if(e instanceof XFEMTriangular){
			ListIterator<List<IPoint3d>> gSubTri = globalSubTri.listIterator();
			while(gSubTri.hasNext()){
				List<IPoint3d> ndsGSubTri = gSubTri.next();
				List<IPoint3d> ndsLSubTri = new ArrayList<IPoint3d>();
				ListIterator<IPoint3d> ndGSubTri = ndsGSubTri.listIterator();
				while(ndGSubTri.hasNext()){
					IPoint3d ndG = ndGSubTri.next();
					IPoint3d ndL = e.cartesianCoordsToNaturalCoords(ndG);
					ndsLSubTri.add(ndL);
				}
				localSubTri.add(ndsLSubTri);
			}
		}
		else{
			// needs further implementation for other elements
		}
		
		// get Gauss points for each sub-triangles
		IntegrationPoint standardQuad = new AreaGaussPoint();
		
		List<IPoint3d> coordArray = new ArrayList<IPoint3d>(); //array containing the coordinates of the Gauss points
		List<Double> weight = new ArrayList<Double>(); //array containing the weights of the Gauss points
		for(int i=0; i<nPoints; i++){
			double x = standardQuad.getCoord(nPoints-1,3*i);
			double y = standardQuad.getCoord(nPoints-1,(3*i)+1);
			double z = standardQuad.getCoord(nPoints-1,(3*i)+2);
			IPoint3d stdGP = new IPoint3d(x,y,z);
			coordArray.add(stdGP);
			
			double w = standardQuad.getWeight(nPoints-1,i);
			weight.add(w);
		}
		
		// initialization ...
		List<IPoint3d> integrationPointVector = new ArrayList<IPoint3d>();
		List<Double> weightArray = new ArrayList<Double>();
		ShapeC0 FEInterpol = new T3();
		
		
		// ********************************************************************************
		// ******                     LOOP ON SUB-TRIANGLES                          ******
		// ********************************************************************************
		for(int j=0; j<localSubTri.size(); j++){
			IMatrix coord = new IMatrix(3,2);
			coord.setElement(0, 0, localSubTri.get(j).get(0).getX()); // coord. of first vertex
			coord.setElement(0, 1, localSubTri.get(j).get(0).getY());
			
			coord.setElement(1, 0, localSubTri.get(j).get(1).getX()); // coord. of second vertex
			coord.setElement(1, 1, localSubTri.get(j).get(1).getY());
			
			coord.setElement(2, 0, localSubTri.get(j).get(2).getX()); // coord. of third vertex
			coord.setElement(2, 1, localSubTri.get(j).get(2).getY());
			
			//compute area of sub-triangle
			IMatrix areaSub = new IMatrix(3,3);
			for(int a=0; a<3; a++){
				for(int b=0; b<2; b++){
					areaSub.setElement(a, b,coord.getElement(a,b));
				}
			}
			areaSub.setElement(0, 2, 1.0);
			areaSub.setElement(1, 2, 1.0);
			areaSub.setElement(2, 2, 1.0);
			double area = 0.5 * areaSub.determinantLU(); // area of subtriangle
			
			// ********************************************************************************
			// ******            LOOP ON GAUSS POINTS OF EACH SUB-TRIANGLE               ******
			// ********************************************************************************
			for(int i=0; i<coordArray.size(); i++){
				// transform this Gauss point to the global coord : \sum{N_i*x_i}
				double[] coords = new double[3];
				coords[0] = coordArray.get(i).getX();
				coords[1] = coordArray.get(i).getY();
				coords[2] = coordArray.get(i).getZ();
				IVector temp = FEInterpol.getShapeFunction(coords, null);
				
				double xAux = 0.0;
				double yAux = 0.0;
				
				for(int k=0; k<3; k++){
					double x = coord.getElement(k,0);
					double y = coord.getElement(k,1);
					xAux += temp.getElement(k) * x;
					yAux += temp.getElement(k) * y;
				}
				IPoint3d newIntPoint = new IPoint3d(xAux,yAux);
				
				double newWeight = 2.0 * weight.get(i) * area; // !!!  2.0 *
				
				integrationPointVector.add(newIntPoint);
				weightArray.add(newWeight);
			}
		}
		this.integrationPointsListOn2dDomain.addAll(integrationPointVector);
		this.weightListOn2dDomain.addAll(weightArray);
		this.numberOfIntegrationPointsOn2dDomain = this.integrationPointsListOn2dDomain.size();
	}
	
	public void SetUpPointsOn3dDomain(XFEMElement e, int nPoints){
		
	}
	
	public List<IPoint3d> getIntegrationPointsListOn2dDomain(){
		return this.integrationPointsListOn2dDomain;
	}
	
	public List<Double> getWeightListOn2dDomain(){
		return this.weightListOn2dDomain;
	}
	
	public int getNumberOfIntegrationPointsOn2dDomain(){
		return this.numberOfIntegrationPointsOn2dDomain;
	}
	
	public List<IPoint3d> getIntegrationPointsListOn1dDomain(){
		return this.integrationPointsListOn1dDomain;
	}
	
	public List<Double> getWeightListOn1dDomain(){
		return this.weightListOn1dDomain;
	}
	
	public int getNumberOfIntegrationPointsOn1dDomain(){
		return this.numberOfIntegrationPointsOn1dDomain;
	}

}
