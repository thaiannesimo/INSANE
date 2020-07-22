package br.ufmg.dees.insane.model.meshfreemodel.integrationdomain;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.datamodel.DataModel;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.meshfreemodel.shape.MeshfreeShape;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportNodesStrategy;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The class {@link Smoothed2dStrategy} represents a superclass for 
 * smoothed methods strategies. It contains a method for the evaluation 
 * of the outward normal for two-dimensional smoothing domains. Such method 
 * is shared for both the NS-PIM and ES-PIM methods.  
 * 
 * @author Lapo Gori
 * @since january 2018
 *
 */
public abstract class Smoothed2dStrategy extends IntegrationDomainStrategy {

	/**
	 * Compute the outward normal of the line between the points A and B. The outward direction 
	 * is the one opposite to the position of the point O with respect to the line AB. A trial normal 
	 * is evaluated using the coordinates of the points A and B; its direction is then defined 
	 * considering its position with respect to the point O. The outward normal is the one that 
	 * doesn't belong to the triangle ABO. The condition is checked with the scalar product between the 
	 * trial normal and the vector from the mid-point of the segment AB and the point O. If the 
	 * product is positive, the opposite direction to the trial one must be considered.
	 * @param pointA the first point defining the line
	 * @param pointB the second point defining the line
	 * @param pointO the point defining the inward position
	 * @param area the area of the triangle ABO
	 * @param face the face where the integration cells are constructed
	 * @return the X and Y components of the outward normal
	 */
	protected double[] computeOutwardNormal(IPoint3d pointA, IPoint3d pointB, IPoint3d pointO) {

		//Initialization of the outward normal
		double[] normal = new double[2];

		//The length of the segment AB
		double lengthAB = Math.sqrt(Math.pow(pointA.getX() - pointB.getX(), 2) 
				+ Math.pow(pointA.getY() - pointB.getY(), 2));

		//The trial normal
		double nx = - (pointB.getY() - pointA.getY()) / lengthAB;
		double ny = (pointB.getX() - pointA.getX()) / lengthAB;

		//The vector from the mid-point of the cell (V) to the vertex (O)
		double midPointX = (pointA.getX() + pointB.getX()) / 2.0;
		double midPointY = (pointA.getY() + pointB.getY()) / 2.0;

		double vx = pointO.getX() - midPointX;
		double vy = pointO.getY() - midPointY;

		//The scalar product between the trial normal and the vector VO
		double scalar = nx * vx + ny * vy;

		//If the scalar product is positive, the trial normal is inward
		if (scalar < 0) {
			normal[0] = nx;
			normal[1] = ny;
		} else {
			normal[0] = -nx;
			normal[1] = -ny;
		}

		return normal;
	}

	/**
	 * 
	 * @param index
	 * @param vertex1
	 * @param vertex2
	 * @param face
	 * @param smoothingDomain
	 * @param normalVectorControlPoint
	 */
	protected void addIntegrationCell(String index, IntegrationCellVertex vertex1, IntegrationCellVertex vertex2, 
			Face face, SmoothingDomain smoothingDomain, IPoint3d normalVectorControlPoint) {
		UnidimensionalIntCell cell = new UnidimensionalIntCell();
		cell.setLabel("IC-" + index);
		cell.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
		cell.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
		cell.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
		cell.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE, face);
		cell.addVertex(vertex1);
		cell.addVertex(vertex2);
		cell.setShape(new L2());
		cell.setIntegrationDomain(smoothingDomain);
		//Setting the outward normal of the cells
		cell.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(vertex1.getPoint(), 
				vertex2.getPoint(), normalVectorControlPoint));

		//Adding the cells to the domain
		smoothingDomain.addIntegrationCell(cell);
	}
	
	/**
	 * 
	 * @param index
	 * @param vertex1
	 * @param vertex2
	 * @param face
	 * @param smoothingDomain
	 * @param normalVectorControlPoint
	 * @param edge
	 */
	protected void addIntegrationCell(String index, IntegrationCellVertex vertex1, IntegrationCellVertex vertex2, 
			Face face, SmoothingDomain smoothingDomain, IPoint3d normalVectorControlPoint, Edge edge) {
		UnidimensionalIntCell cell = new UnidimensionalIntCell();
		cell.setLabel("IC-" + index);
		cell.setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
		cell.setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
		cell.addDegeneration((Degeneration) face.getValue(DataModel.DEGENERATION));
		cell.getDegenerations().get(0).addMeshFreeValue(Degeneration.FACE, face);
		cell.getDegenerations().get(0).addMeshFreeValue(Degeneration.EDGE, edge);
		cell.addVertex(vertex1);
		cell.addVertex(vertex2);
		cell.setShape(new L2());
		cell.setIntegrationDomain(smoothingDomain);
		//Setting the outward normal of the cells
		cell.addValue(IntegrationCell.OUTWARD_NORMAL, this.computeOutwardNormal(vertex1.getPoint(), 
				vertex2.getPoint(), normalVectorControlPoint));

		//Adding the cells to the domain
		smoothingDomain.addIntegrationCell(cell);
	}
	
	/**
	 * 
	 */
	@Override
	protected void transferFaceProperties(IntegrationDomain integrationDomain, Face face) {
		super.transferFaceProperties(integrationDomain, face);
		((SmoothingDomain) integrationDomain).setDg((Degeneration) face.getValue(DataModel.DEGENERATION));
		((SmoothingDomain) integrationDomain).setAnalysisModel((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL));
		((SmoothingDomain) integrationDomain).setConstitutiveModel((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL));
	}

}