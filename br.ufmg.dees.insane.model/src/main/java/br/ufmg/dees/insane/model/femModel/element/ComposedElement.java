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
package br.ufmg.dees.insane.model.femModel.element;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.ContactLinePlane;
import br.ufmg.dees.insane.analysisModel.ContactLineSolid;
import br.ufmg.dees.insane.analysisModel.Line;
import br.ufmg.dees.insane.analysisModel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationLeukart;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationLeukartSimo;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationLeukartVree;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationMicropolar;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationMicrostretch;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationOzbolt;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
import br.ufmg.dees.insane.materialMedia.degeneration.Thickness;
import br.ufmg.dees.insane.materialMedia.degeneration.UnifiedMicroplaneDegeneration;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.extrapolation.LagrangeanExtrapolation1D;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;
import br.ufmg.dees.insane.util.xfem.Segment;

/**
 * A class representing a bar parametric element.
 * @author Saulo Silvestre, Roque Pitangueira
 * @since January 2013
 */

public class ComposedElement extends Element {

	private static final long serialVersionUID = 1L;
	
	/** The  Embedded Degeneration list of this Element. */
	private final ArrayList<Degeneration> embeddedDegenerations = new ArrayList<Degeneration>();

	/** The Bond Degeneration list of this Element. */
	private final ArrayList<Degeneration> bondDegenerations = new ArrayList<Degeneration>();
	
	/** The Embedded Degeneration list of this Element. */
	private ArrayList<ElementNode> embeddedIncidence = new ArrayList<ElementNode>();
	
	/** The  Embedded ConstitutiveModel of this Element. */
	private ConstitutiveModel embeddedConstitutiveModel;
	
	/** The  Bond ConstitutiveModel of this Element. */
	private ConstitutiveModel bondConstitutiveModel;
	
	/** The BondAnalysisModel of this Element. */
	private AnalysisModel bondAnalysisModel;
	
	/** The EmbeddedAnalysisModel of this Element. */
	private AnalysisModel embeddedAnalysisModel;
	
	/** The Shape of the Embedded Element. */
	private Shape embeddedShape;
	
	/** The Integration Order of this Element. */
	private int[] parentIntegrationOrder;
	
	/** The Integration Order of this Element. */
	private int[] embeddedIntegrationOrder;
		
	/** The Integration Order of this Element. */
	private int[] bondIntegrationOrder;
	
	/**
	 * Returns the Shape of this Element.
	 * @return The Shape of the  Embedded Element.
	 */
	public Shape getEmbeddedShape() {
		return embeddedShape;
	}
	
	/**
	 * Sets the Shape of the Embedded Element.
	 * @param a The Shape of the  Embedded Element.
	 */
	public void setEmbeddedShape(Shape a) {
		embeddedShape = a;
	}
	
	/**
	 * Returns the BondAnalysisModel of this Element.
	 * @return The BondAnalysisModel of this Element.
	 */
	public AnalysisModel getBondAnalysisModel() {
		return (this.bondAnalysisModel);
	}

	/**
	 * Sets the AnalysisModel of this Element.
	 * @param a The BondAnalysisModel of this Element.
	 */
	public void setBondAnalysisModel(AnalysisModel a) {
		this.bondAnalysisModel = a;
	}
	
	/**
	 * Sets the AnalysisModel of this Element.
	 * @param a The BondAnalysisModel of this Element.
	 */
	public void setEmbeddedAnalysisModel(AnalysisModel a) {
		this.embeddedAnalysisModel = a;
	}
	
	/**
	 * Returns the BondAnalysisModel of this Element.
	 * @return The BondAnalysisModel of this Element.
	 */
	public AnalysisModel getEmbeddedAnalysisModel() {
		return (this.embeddedAnalysisModel);
	}

	/**
	 * Returns the constitutiveModel of this Element.
	 * @return Returns the bondConstitutiveModel.
	 */
	public ConstitutiveModel getBondConstitutiveModel() {
		return bondConstitutiveModel;
	}

	/**
	 * Sets the constitutiveModel of this Element.
	 * @param bondConstitutiveModel The constitutiveModel to set.
	 */
	public void setBondConstitutiveModel(ConstitutiveModel bondConstitutiveModel) {
		this.bondConstitutiveModel = bondConstitutiveModel;
	}
	
	/**
	 * Returns the constitutiveModel of this Element.
	 * @return Returns the embeddedConstitutiveModel.
	 */
	public ConstitutiveModel getEmbeddedConstitutiveModel() {
		return embeddedConstitutiveModel;
	}

	/**
	 * Sets the constitutiveModel of this Element.
	 * @param embeddedConstitutiveModel The embeddedConstitutiveModel to set.
	 */
	public void setEmbeddedConstitutiveModel(ConstitutiveModel embeddedConstitutiveModel) {
		this.embeddedConstitutiveModel = embeddedConstitutiveModel;
	}
	
	/**
	 * Adds the specified Node to the incidence.
	 * @param a The Node to be added to the incidence.
	 */
	public void addEmbeddedNode(Node a) {
		embeddedIncidence.add(new ElementNode(a));
	}
	
	/**
	 * @return the embeddedIncidence
	 */
	public ArrayList<ElementNode> getEmbeddedincidence() {
		return embeddedIncidence;
	}
	

	/**
	 * @return the embeddedDegenerations
	 */
	public ArrayList<Degeneration> getEmbeddedDegenerations() {
		return embeddedDegenerations;
	}

	/**
	 * @return the bondDegenerations
	 */
	public ArrayList<Degeneration> getBondDegenerations() {
		return bondDegenerations;
	}
	
	/**
	 * Gets the integration order of this element.
	 * @return Returns the integration order of this element.
	 */
	public int[] getEmbeddedIntegrationOrder() {
		return this.embeddedIntegrationOrder;
	}

	/**
	 * Sets the integration order of this element.
	 * @param io The IntegrationOrder to set.
	 */
	public void setEmbeddedIntegrationOrder(int[] io) {
		this.embeddedIntegrationOrder = io;
	}	
	
	
	/**
	 * Gets the integration order of this element.
	 * @return Returns the integration order of this element.
	 */
	public int[] getIntegrationOrder() {
		return this.parentIntegrationOrder;
	}
	
	/**
	 * Sets the integration order of this element.
	 * @param io The IntegrationOrder to set.
	 */
	public void setIntegrationOrder(int[] io) {
		this.parentIntegrationOrder = io;
	}	
	
	/**
	 * Gets the integration order of this element.
	 * @return Returns the integration order of this element.
	 */
	public int[] getBondIntegrationOrder() {
		return this.bondIntegrationOrder;
	}

	/**
	 * Sets the integration order of this element.
	 * @param io The IntegrationOrder to set.
	 */
	public void setBondIntegrationOrder(int[] io) {
		this.bondIntegrationOrder = io;
	}	
		
	/**
	 * Add a degeneration to the Parent Element(cloned from model).
	 * @param dg The Degeneration to clone.
	 */
	public void addDegeneration(Degeneration dg) {
		if (dg instanceof PrescribedDegeneration) {
			try {
				this.getDegenerations().add((PrescribedDegeneration) (((PrescribedDegeneration) dg).clone()));
			} catch (CloneNotSupportedException e) {
				e.printStackTrace();
			}
		} else if (dg instanceof UnifiedMicroplaneDegeneration)  {
			UnifiedMicroplaneDegeneration dgn = (UnifiedMicroplaneDegeneration) dg;
			try {
				dgn = (UnifiedMicroplaneDegeneration) ((UnifiedMicroplaneDegeneration) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationOzbolt)  {
			MicroplaneDegenerationOzbolt dgn = (MicroplaneDegenerationOzbolt) dg;
			try {
				dgn = (MicroplaneDegenerationOzbolt) ((MicroplaneDegenerationOzbolt) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {
			MicroplaneDegenerationLeukart dgn = (MicroplaneDegenerationLeukart) dg;
			try {
				dgn = (MicroplaneDegenerationLeukart) ((MicroplaneDegenerationLeukart) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationMicrostretch)  {
			MicroplaneDegenerationMicrostretch dgn = (MicroplaneDegenerationMicrostretch) dg;
			try {
				dgn = (MicroplaneDegenerationMicrostretch) ((MicroplaneDegenerationMicrostretch) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationMicropolar)  {
			MicroplaneDegenerationMicropolar dgn = (MicroplaneDegenerationMicropolar) dg;
			try {
				dgn = (MicroplaneDegenerationMicropolar) ((MicroplaneDegenerationMicropolar) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getDegenerations().add(dgn);
		} else {
			Degeneration dgn = new Thickness();
			dgn.setOriginalLabel(dg.getOriginalLabel());

			for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
				try {
					(dgn).add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
				} catch (CloneNotSupportedException e) {
					e.printStackTrace();
				}
			}
			this.getDegenerations().add(dgn);
		}
	}
	/**
	 * Add a degeneration to the Embedded Element(cloned from model).
	 * 
	 * @param dg The Degeneration to clone.
	 */
	public void addEmbeddedDegeneration(Degeneration dg) {

		if (dg instanceof PrescribedDegeneration) {
			try {
				this.getEmbeddedDegenerations().add((PrescribedDegeneration) (((PrescribedDegeneration) dg).clone()));
			} catch (CloneNotSupportedException e) {
				e.printStackTrace();
			}
		} else if (dg instanceof UnifiedMicroplaneDegeneration)  {
			UnifiedMicroplaneDegeneration dgn = (UnifiedMicroplaneDegeneration) dg;
			try {
				dgn = (UnifiedMicroplaneDegeneration) ((UnifiedMicroplaneDegeneration) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getEmbeddedDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationOzbolt)  {
			MicroplaneDegenerationOzbolt dgn = (MicroplaneDegenerationOzbolt) dg;
			try {
				dgn = (MicroplaneDegenerationOzbolt) ((MicroplaneDegenerationOzbolt) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getEmbeddedDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {
			MicroplaneDegenerationLeukart dgn = (MicroplaneDegenerationLeukart) dg;
			try {
				dgn = (MicroplaneDegenerationLeukart) ((MicroplaneDegenerationLeukart) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getEmbeddedDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationMicrostretch)  {
			MicroplaneDegenerationMicrostretch dgn = (MicroplaneDegenerationMicrostretch) dg;
			try {
				dgn = (MicroplaneDegenerationMicrostretch) ((MicroplaneDegenerationMicrostretch) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getEmbeddedDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationMicropolar)  {
			MicroplaneDegenerationMicropolar dgn = (MicroplaneDegenerationMicropolar) dg;
			try {
				dgn = (MicroplaneDegenerationMicropolar) ((MicroplaneDegenerationMicropolar) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getEmbeddedDegenerations().add(dgn);
		} else {
			Degeneration dgn = new Thickness();
			dgn.setOriginalLabel(dg.getOriginalLabel());

			for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
				try {
					(dgn).add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
				} catch (CloneNotSupportedException e) {
					e.printStackTrace();
				}
			}
			this.getEmbeddedDegenerations().add(dgn);
		}
	}
	
	/**
	 * Add a degeneration to the bond Interface (cloned from model).
	 * 
	 * @param dg The Degeneration to clone.
	 */
	public void addBondDegeneration(Degeneration dg) {

		if (dg instanceof PrescribedDegeneration) {
			try {
				this.getBondDegenerations().add((PrescribedDegeneration) (((PrescribedDegeneration) dg).clone()));
			} catch (CloneNotSupportedException e) {
				e.printStackTrace();
			}
		} else if (dg instanceof UnifiedMicroplaneDegeneration)  {
			UnifiedMicroplaneDegeneration dgn = (UnifiedMicroplaneDegeneration) dg;
			try {
				dgn = (UnifiedMicroplaneDegeneration) ((UnifiedMicroplaneDegeneration) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getBondDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationOzbolt)  {
			MicroplaneDegenerationOzbolt dgn = (MicroplaneDegenerationOzbolt) dg;
			try {
				dgn = (MicroplaneDegenerationOzbolt) ((MicroplaneDegenerationOzbolt) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getBondDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {
			MicroplaneDegenerationLeukart dgn = (MicroplaneDegenerationLeukart) dg;
			try {
				dgn = (MicroplaneDegenerationLeukart) ((MicroplaneDegenerationLeukart) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getBondDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationMicrostretch)  {
			MicroplaneDegenerationMicrostretch dgn = (MicroplaneDegenerationMicrostretch) dg;
			try {
				dgn = (MicroplaneDegenerationMicrostretch) ((MicroplaneDegenerationMicrostretch) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getBondDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationMicropolar)  {
			MicroplaneDegenerationMicropolar dgn = (MicroplaneDegenerationMicropolar) dg;
			try {
				dgn = (MicroplaneDegenerationMicropolar) ((MicroplaneDegenerationMicropolar) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getBondDegenerations().add(dgn);
		} else {
			Degeneration dgn = new Thickness();
			dgn.setOriginalLabel(dg.getOriginalLabel());

			for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
				try {
					(dgn).add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
				} catch (CloneNotSupportedException e) {
					e.printStackTrace();
				}
			}
			this.getBondDegenerations().add(dgn);
		
		}
	}
	
	/** {@inheritDoc} */
	@Override
	public void initDegenerations()	{
		int k = 1;
		IntegrationPoint ip = new GaussPoint();
		for (int i = 0; i < (this.getIntegrationOrder()[0]); i++) {
			for (int j = 0; j < (this.getIntegrationOrder()[1]); j++)	{
				Representation representation = new Representation();
				INaturalCoords nc = new INaturalCoords();
				nc.setCsi1(ip.getCoord(this.getIntegrationOrder()[0] - 1, i));
				nc.setCsi2(ip.getCoord(this.getIntegrationOrder()[0] - 1, j));
				representation.setNaturalcoords(nc);
				representation.setWeight(ip.getWeight(this.getIntegrationOrder()[0] - 1, i) * ip.getWeight(this.getIntegrationOrder()[0] - 1, j));
				representation.setAnalysisModel(this.getAnalysisModel());
				representation.setCm(this.getConstitutiveModel());
				(this.getDegenerations().get(k - 1)).setRepresentation(representation);
				(this.getDegenerations().get(k - 1)).setLabel("IP-" + k);
				k++;
			}
		}
		
		// Init Degenerations of the Embedded Element.
		k = 1;
		for (int i = 0; i < (this.getEmbeddedIntegrationOrder()[0]); i++) {
			Representation representation = new Representation();
			INaturalCoords nc = new INaturalCoords();
			nc.setCsi1(ip.getCoord(this.getEmbeddedIntegrationOrder()[0] - 1, i));
			representation.setNaturalcoords(nc);
			representation.setWeight(ip.getWeight(this.getEmbeddedIntegrationOrder()[0] - 1, i));
			representation.setAnalysisModel(this.getEmbeddedAnalysisModel()); 
			representation.setCm(this.getEmbeddedConstitutiveModel());
			(this.getEmbeddedDegenerations().get(k - 1)).setRepresentation(representation);
			(this.getEmbeddedDegenerations().get(k - 1)).setLabel("IP-" + k);
			k++;
		}
		
		// Init Degenerations of the bond Interface. 
		k = 1;
		for (int i = 0; i < (this.getBondIntegrationOrder()[0]); i++) {
			Representation representation = new Representation();
			INaturalCoords nc = new INaturalCoords();
			nc.setCsi1(ip.getCoord(this.getBondIntegrationOrder()[0] - 1, i));
			representation.setNaturalcoords(nc);
			representation.setWeight(ip.getWeight(this.getBondIntegrationOrder()[0] - 1, i));
			representation.setAnalysisModel(this.getBondAnalysisModel()); 
			representation.setCm(this.getBondConstitutiveModel());
			(this.getBondDegenerations().get(k - 1)).setRepresentation(representation);
			(this.getBondDegenerations().get(k - 1)).setLabel("IP-" + k);
			k++;
		}
	}

	/**
	 * Return the vector with cos and sen of a angle B.
	 * 
	 * @param g g
	 * @return orientation
	 */

	public IVector getOrientationLayer(double[] g) {

		int numOfLayerNodes = this.getEmbeddedShape().getNumberOfNodes();
		int numOfParentNodes = this.getShape().getNumberOfNodes();
		IVector orientation = new IVector(2);
		IVector layerCoor = new IVector(numOfLayerNodes * 2);
		IMatrix aux = this.getEmbeddedShape().getDerivedShapeFunction(g, null);
		IMatrix derivedShape = new IMatrix(2, 2 * numOfLayerNodes);
		derivedShape.add(aux, 0, 0);
		derivedShape.add(aux, 2, numOfLayerNodes);
		int k = numOfLayerNodes;

		for (int i = numOfParentNodes; i < numOfLayerNodes; i++) {
			double x = this.getIncidence().get(i).getCoords()[0];
			double y = this.getIncidence().get(i).getCoords()[1];
			layerCoor.setElement(i, x);
			layerCoor.setElement(k, y);
			k++;
		}
		orientation = derivedShape.mul(layerCoor);

		return orientation;
		}
	/** {@inheritDoc} */
	@Override
	public double getElmCoefficient() {
		return 1.0;
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector extrapolatesToNodes(ArrayList<INaturalCoords> natCoords, ArrayList<Double> value) {
		LagrangeanExtrapolation1D extra = new LagrangeanExtrapolation1D(natCoords, value);
		IMatrix nodeNatCoords = this.getShape().getNaturalNodalCoords();
		IVector values = new IVector(nodeNatCoords.getNumCol());
		for (int i = 0; i < value.size(); i++) {
			IPoint3d p = new IPoint3d(nodeNatCoords.getElement(0, i), 0.0);
			values.setElement(i, extra.extrapolateTo(p));
		}
		return values;
	}

	/** Returns the given point in natural coordinates.
	 * @param aPoint The XYZ coordinates of the point.
	 * @return natCoord The natural coordinates of the point.
	 */
	public IPoint3d getNaturalCoords(IPoint3d aPoint) {

		IMatrix cn = this.getCartesianNodalCoordsMatrix(); //Nodes Coordinates
		double stepXYZ = aPoint.toVector().norm(); //Cartesian coordinates
		double stepRST = 0.0; //Natural coordinates
		double rstInc = 0.0; // Natural coordinates increment
		double[] stepRSTarray = new double[1];
		
		double tol = 1.0e-8; //Tolerance for convergence
		int numberOfIterations = 100;
		for (int j = 0; j < numberOfIterations; j++) {
			stepRSTarray[0] = stepRST;
			IMatrix dSdR = this.getShape().getDerivedShapeFunction(stepRSTarray, cn);
			dSdR.mul(cn);
			IMatrix dSdRtranspose = new IMatrix(dSdR);
			dSdRtranspose.transpose();
			dSdR.mul(dSdRtranspose);
			double det = Math.sqrt(dSdR.getElement(0, 0));
			if (det == 0.0) {
				rstInc = 0.0;
			} else {
				double dRdS = 1.0 / det;
				stepRSTarray[0] = stepRST;
				IVector iterationXYZarray = this.getCartesianPointCoords(stepRSTarray);
				double iterationXYZ = iterationXYZarray.norm();
				double xyzInc = stepXYZ - iterationXYZ;
				rstInc = dRdS * xyzInc;
				stepRST += rstInc;
				if (convergence(rstInc, stepRST, tol) && convergence(xyzInc, stepXYZ, tol)) {
					break;
				}
			}
		}
		return (new IPoint3d(stepRST, 0.0, 0.0));
	}

	/**
	 * Updates all variables of this element based on the nodal variables state.
	 */
	public void update() {
		
		ListIterator<Degeneration> parentMps = this.getDegenerations().listIterator();
		ListIterator<Degeneration> embeddedMps = this.getEmbeddedDegenerations().listIterator();
		ListIterator<Degeneration> bondMps = this.getBondDegenerations().listIterator();
		while (parentMps.hasNext()) {
			Degeneration degeneration = parentMps.next();
			Degeneration embeddedDegeneration = embeddedMps.next();
			Degeneration bondDegeneration = bondMps.next();
			
			degeneration.update();
			embeddedDegeneration.update();
			bondDegeneration.update();
			
		}
		
	}
	/**
	 * 
	 * @param dV dv
	 * @param v v
	 * @param tol tol
	 * @return convergence
	 */
	private boolean convergence(double dV, double v, double tol) {
		return dV / v < tol;
	}
	
	/** {@inheritDoc} */
	@Override
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof Line
				|| am instanceof TimoshenkoSpaceFrame
				|| am instanceof ContactLinePlane
				|| am instanceof ContactLineSolid) {
						
			return true;
		}
		return false;
	}

	@Override
	public void setListOfSegments(List<Segment> listOfSegments) {
		// TODO Auto-generated method stub
		
	}

}
