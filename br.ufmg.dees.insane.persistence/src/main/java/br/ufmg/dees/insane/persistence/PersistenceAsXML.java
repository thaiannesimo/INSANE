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
package br.ufmg.dees.insane.persistence;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;
import java.util.Set;
import java.util.StringTokenizer;

import javanet.staxutils.StaxUtilsXMLOutputFactory;

import javax.xml.namespace.QName;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamWriter;

import org.apache.axiom.om.OMAbstractFactory;
import org.apache.axiom.om.OMDocument;
import org.apache.axiom.om.OMElement;
import org.apache.axiom.om.OMFactory;
import org.apache.axiom.om.OMNamespace;
import org.apache.axiom.om.impl.builder.StAXOMBuilder;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.analysisModel.BFSKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.Beam;
import br.ufmg.dees.insane.analysisModel.BemPlaneStrain;
import br.ufmg.dees.insane.analysisModel.BemSolid;
import br.ufmg.dees.insane.analysisModel.Bond_1D;
import br.ufmg.dees.insane.analysisModel.Bond_2D;
import br.ufmg.dees.insane.analysisModel.Bond_3D;
import br.ufmg.dees.insane.analysisModel.CKZKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.CKZPlaneShell;
import br.ufmg.dees.insane.analysisModel.CowperKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.DiscreteKirchhoffQuadrilateralPlate;
import br.ufmg.dees.insane.analysisModel.DiscreteKirchhoffQuadrilateralShell;
import br.ufmg.dees.insane.analysisModel.DiscreteKirchhoffTriangularPlate;
import br.ufmg.dees.insane.analysisModel.DiscreteKirchhoffTriangularShell;
import br.ufmg.dees.insane.analysisModel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysisModel.FrameElmAnalysis;
import br.ufmg.dees.insane.analysisModel.GFemLine_1D;
import br.ufmg.dees.insane.analysisModel.GFemPlaneStress;
import br.ufmg.dees.insane.analysisModel.GFemSolid;
import br.ufmg.dees.insane.analysisModel.GFemTimoSpaceFrame;
import br.ufmg.dees.insane.analysisModel.Grid;
import br.ufmg.dees.insane.analysisModel.HeatTransfer_1D;
import br.ufmg.dees.insane.analysisModel.HeatTransfer_2D;
import br.ufmg.dees.insane.analysisModel.HeatTransfer_3D;
import br.ufmg.dees.insane.analysisModel.Heterosis;
import br.ufmg.dees.insane.analysisModel.LineStretch;
import br.ufmg.dees.insane.analysisModel.Line_1D;
import br.ufmg.dees.insane.analysisModel.Line_2D;
import br.ufmg.dees.insane.analysisModel.Line_3D;
import br.ufmg.dees.insane.analysisModel.MZCKirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.MZCPlaneShell;
import br.ufmg.dees.insane.analysisModel.PlaneFrame;
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStrainSmearedCracking;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.analysisModel.PlaneStressMfree;
import br.ufmg.dees.insane.analysisModel.PlaneStressMicroplane;
import br.ufmg.dees.insane.analysisModel.PlaneTruss;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStrainMicroplane;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStress;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStressMicroplane;
import br.ufmg.dees.insane.analysisModel.ReissnerMindlinPlaneShell;
import br.ufmg.dees.insane.analysisModel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysisModel.Solid;
import br.ufmg.dees.insane.analysisModel.SolidMfree;
import br.ufmg.dees.insane.analysisModel.SpaceFrame;
import br.ufmg.dees.insane.analysisModel.SpaceTruss;
import br.ufmg.dees.insane.analysisModel.StretchPolarPlaneStrain;
import br.ufmg.dees.insane.analysisModel.StretchPolarPlaneStrainMicroplane;
import br.ufmg.dees.insane.analysisModel.StretchPolarPlaneStress;
import br.ufmg.dees.insane.analysisModel.StretchPolarPlaneStressMicroplane;
import br.ufmg.dees.insane.analysisModel.TimoSpaceFrame;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.continuousPointModel.EulerPoint;
import br.ufmg.dees.insane.continuousPointModel.KirchhoffPlatePoint;
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointLeukart;
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointMicropolar;
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointMicrostretch;
import br.ufmg.dees.insane.continuousPointModel.MicroplanePointOzbolt;
import br.ufmg.dees.insane.continuousPointModel.ReissnerMindlinPlatePoint;
import br.ufmg.dees.insane.continuousPointModel.TimoPoint;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin2DPlaneStrain;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin3D;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.CohesiveCrackConstModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinkConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MazarsEquivalenteStrain;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModelLeukartSimo;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModelLeukartVree;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModelMicropolarSimo;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModelMicropolarVree;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModelMicrostretchSimo;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModelMicrostretchVree;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModelOzbolt;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.OnePointConstModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.PolarVonMisesConstModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.SCFDSecantEquilibrium;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.SCFDTangentEquilibrium;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.SCRDSecantEquilibrium;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.SCRDTangentEquilibrium;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.SIDamage;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.SOFixedDamage;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.SORotationalDamage;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.UCMMLFBiDissipativeModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.UCMMultipleLoadingFunction;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.UCMSingleLoadingFunction;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.VonMisesConstModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialMedia.degeneration.CrossSection;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationLeukart;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationLeukartSimo;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationLeukartVree;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationMicropolar;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationMicropolarSimo;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationMicropolarVree;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationMicrostretch;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationMicrostretchSimo;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationMicrostretchVree;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationOzbolt;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Thickness;
import br.ufmg.dees.insane.materialMedia.degeneration.XFEMPrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.BidissipativeMaterial;
import br.ufmg.dees.insane.materialMedia.material.BilinearPlasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.BondCEB90;
import br.ufmg.dees.insane.materialMedia.material.BondLaw;
import br.ufmg.dees.insane.materialMedia.material.BondMaterial;
import br.ufmg.dees.insane.materialMedia.material.Concrete;
import br.ufmg.dees.insane.materialMedia.material.ConcreteCarreira;
import br.ufmg.dees.insane.materialMedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialMedia.material.ConcreteEC2;
import br.ufmg.dees.insane.materialMedia.material.ConcreteIzzudin2002;
import br.ufmg.dees.insane.materialMedia.material.ConcreteNB1;
import br.ufmg.dees.insane.materialMedia.material.ConcreteSun1993;
import br.ufmg.dees.insane.materialMedia.material.DamageLaw;
import br.ufmg.dees.insane.materialMedia.material.DamageLawBiLinear;
import br.ufmg.dees.insane.materialMedia.material.DamageLawContinuumPolynomial;
import br.ufmg.dees.insane.materialMedia.material.DamageLawExponential;
import br.ufmg.dees.insane.materialMedia.material.DamageLawLinear;
import br.ufmg.dees.insane.materialMedia.material.DamageLawPolynomial;
import br.ufmg.dees.insane.materialMedia.material.DeVreeMaterial;
import br.ufmg.dees.insane.materialMedia.material.ElastoPlasticMaterial;
import br.ufmg.dees.insane.materialMedia.material.ExponentialDamage;
import br.ufmg.dees.insane.materialMedia.material.ExponentialSoftening;
import br.ufmg.dees.insane.materialMedia.material.FMBMBilinear;
import br.ufmg.dees.insane.materialMedia.material.FMBMBilinearCarreira;
import br.ufmg.dees.insane.materialMedia.material.FMBMBilinearIngraffea;
import br.ufmg.dees.insane.materialMedia.material.FMBMCarreira;
import br.ufmg.dees.insane.materialMedia.material.FMBMCarreiraBilinear;
import br.ufmg.dees.insane.materialMedia.material.FMBMCarreiraIngraffea;
import br.ufmg.dees.insane.materialMedia.material.FMBMStandardTrilinear;
import br.ufmg.dees.insane.materialMedia.material.FMBMTrilinear;
import br.ufmg.dees.insane.materialMedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialMedia.material.IFIMaterial;
import br.ufmg.dees.insane.materialMedia.material.JuMaterial;
import br.ufmg.dees.insane.materialMedia.material.LemaitreChabocheMaterial;
import br.ufmg.dees.insane.materialMedia.material.LemaitreMaterial;
import br.ufmg.dees.insane.materialMedia.material.Leukart;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticOrthotropic;
import br.ufmg.dees.insane.materialMedia.material.LinearPlasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MazarsDamage;
import br.ufmg.dees.insane.materialMedia.material.MazarsLemaitreMaterial;
import br.ufmg.dees.insane.materialMedia.material.MazarsMaterial;
import br.ufmg.dees.insane.materialMedia.material.MicromorphicMaterial;
import br.ufmg.dees.insane.materialMedia.material.MicroplaneMaterial;
import br.ufmg.dees.insane.materialMedia.material.Ozbolt;
import br.ufmg.dees.insane.materialMedia.material.PolarLinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.PolarMicroplaneDamage;
import br.ufmg.dees.insane.materialMedia.material.PolarVonMises;
import br.ufmg.dees.insane.materialMedia.material.PseudoRankineDamage;
import br.ufmg.dees.insane.materialMedia.material.SimoJuMaterial;
import br.ufmg.dees.insane.materialMedia.material.Steel;
import br.ufmg.dees.insane.materialMedia.material.StretchPolarLinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.StretchPolarMicroplaneDamage;
import br.ufmg.dees.insane.materialMedia.material.ThermalMaterial;
import br.ufmg.dees.insane.materialMedia.material.ThermoForceMaterial;
import br.ufmg.dees.insane.materialMedia.material.VolumetricDeviatoricMaterial;
import br.ufmg.dees.insane.materialMedia.material.VolumetricMaterial;
import br.ufmg.dees.insane.materialMedia.material.VonMises;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.materialMedia.materialPoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.NonLocalFemModel;
import br.ufmg.dees.insane.model.femModel.element.Bar;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.FrameElement;
import br.ufmg.dees.insane.model.femModel.element.Hexahedral;
import br.ufmg.dees.insane.model.femModel.element.HexahedralCell;
import br.ufmg.dees.insane.model.femModel.element.ParametricElement;
import br.ufmg.dees.insane.model.femModel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femModel.element.QuadrilateralCell;
import br.ufmg.dees.insane.model.femModel.element.Tetrahedral;
import br.ufmg.dees.insane.model.femModel.element.ThinPlateElement;
import br.ufmg.dees.insane.model.femModel.element.Triangular;
import br.ufmg.dees.insane.model.femModel.element.TriangularThinPlate;
import br.ufmg.dees.insane.model.femModel.generalValue.ElementAreaValue;
import br.ufmg.dees.insane.model.femModel.generalValue.ElementLineValue;
import br.ufmg.dees.insane.model.femModel.generalValue.ElementValue;
import br.ufmg.dees.insane.model.femModel.generalValue.ElementVolumeValue;
import br.ufmg.dees.insane.model.femModel.generalValue.FEMValues;
import br.ufmg.dees.insane.model.femModel.generalValue.InitialEquivalentNodalValue;
import br.ufmg.dees.insane.model.femModel.load.ElementAreaLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementVolumeLoad;
import br.ufmg.dees.insane.model.femModel.load.FEMLoading;
import br.ufmg.dees.insane.model.femModel.load.InitialEquivalentNodalLoad;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver;
import br.ufmg.dees.insane.model.femModel.shape.BFS;
import br.ufmg.dees.insane.model.femModel.shape.CKZ;
import br.ufmg.dees.insane.model.femModel.shape.Cowper;
import br.ufmg.dees.insane.model.femModel.shape.H20;
import br.ufmg.dees.insane.model.femModel.shape.H20type2;
import br.ufmg.dees.insane.model.femModel.shape.H8;
import br.ufmg.dees.insane.model.femModel.shape.HermiteL2;
import br.ufmg.dees.insane.model.femModel.shape.L2;
import br.ufmg.dees.insane.model.femModel.shape.L3;
import br.ufmg.dees.insane.model.femModel.shape.L3type2;
import br.ufmg.dees.insane.model.femModel.shape.L4;
import br.ufmg.dees.insane.model.femModel.shape.LinearCubic1DCart;
import br.ufmg.dees.insane.model.femModel.shape.MZC;
import br.ufmg.dees.insane.model.femModel.shape.Q4;
import br.ufmg.dees.insane.model.femModel.shape.Q8;
import br.ufmg.dees.insane.model.femModel.shape.Q8QP1;
import br.ufmg.dees.insane.model.femModel.shape.Q8QP2;
import br.ufmg.dees.insane.model.femModel.shape.Q8QPC;
import br.ufmg.dees.insane.model.femModel.shape.Q8type2;
import br.ufmg.dees.insane.model.femModel.shape.Q9;
import br.ufmg.dees.insane.model.femModel.shape.Q9H;
import br.ufmg.dees.insane.model.femModel.shape.RMCIQ4;
import br.ufmg.dees.insane.model.femModel.shape.RMCIQ8;
import br.ufmg.dees.insane.model.femModel.shape.RMCIQ9;
import br.ufmg.dees.insane.model.femModel.shape.RMCIT6;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.model.femModel.shape.T10;
import br.ufmg.dees.insane.model.femModel.shape.T3;
import br.ufmg.dees.insane.model.femModel.shape.T6;
import br.ufmg.dees.insane.model.femModel.shape.T6QP;
import br.ufmg.dees.insane.model.femModel.shape.Tetra10;
import br.ufmg.dees.insane.model.femModel.shape.Tetra4;
import br.ufmg.dees.insane.model.gfemModel.enrichmentType.CrackEnrichment;
import br.ufmg.dees.insane.model.gfemModel.enrichmentType.EnrichmentType;
import br.ufmg.dees.insane.model.gfemModel.enrichmentType.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemModel.gfemElement.GFemElement;
import br.ufmg.dees.insane.model.gfemModel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemModel.problemDriver.GFEMPhysicallyNonLinear;
import br.ufmg.dees.insane.model.gfemModel.problemDriver.GFemParametric;
import br.ufmg.dees.insane.model.mfreeModel.MfreeModel;
import br.ufmg.dees.insane.model.mfreeModel.influenceDomain.Brick;
import br.ufmg.dees.insane.model.mfreeModel.influenceDomain.Circle;
import br.ufmg.dees.insane.model.mfreeModel.influenceDomain.InfluenceDomain;
import br.ufmg.dees.insane.model.mfreeModel.influenceDomain.Radial;
import br.ufmg.dees.insane.model.mfreeModel.influenceDomain.Rectangle;
import br.ufmg.dees.insane.model.mfreeModel.influenceDomain.Sphere;
import br.ufmg.dees.insane.model.mfreeModel.influenceDomain.Tensorial;
import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreeModel.shape.MfreeShape;
import br.ufmg.dees.insane.model.mfreeModel.shape.MlsShape2D;
import br.ufmg.dees.insane.model.mfreeModel.shape.MlsShape2DShifted;
import br.ufmg.dees.insane.model.mfreeModel.shape.MlsShape3DShifted;
import br.ufmg.dees.insane.model.xfemModel.XFemModel;
import br.ufmg.dees.insane.model.xfemModel.crackGrowthDirectionLaw.BellShapedFunctionDirection;
import br.ufmg.dees.insane.model.xfemModel.crackGrowthDirectionLaw.CrackGrowthDirectionLaw;
import br.ufmg.dees.insane.model.xfemModel.crackGrowthDirectionLaw.GaussFunctionDirection;
import br.ufmg.dees.insane.model.xfemModel.crackGrowthDirectionLaw.NonLocalPrincipalStressDirection;
import br.ufmg.dees.insane.model.xfemModel.crackGrowthIncrementLaw.BoundaryElementIncrement;
import br.ufmg.dees.insane.model.xfemModel.crackGrowthIncrementLaw.CrackGrowthIncrementLaw;
import br.ufmg.dees.insane.model.xfemModel.crackGrowthIncrementLaw.FixedIncrement;
import br.ufmg.dees.insane.model.xfemModel.enrichmentFunction.DiscontinuousFunction;
import br.ufmg.dees.insane.model.xfemModel.enrichmentFunction.EnrichmentFunction;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.CrackInterior;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.CrackTip;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.EnrichmentItem;
import br.ufmg.dees.insane.model.xfemModel.geometryDescription.GeometryDescription;
import br.ufmg.dees.insane.model.xfemModel.geometryDescription.LevelSetDescription;
import br.ufmg.dees.insane.model.xfemModel.geometryDescription.StandardDescription;
import br.ufmg.dees.insane.model.xfemModel.geometryEntity.PiecewiseLinear;
import br.ufmg.dees.insane.model.xfemModel.geometryEntity.Vertex;
import br.ufmg.dees.insane.model.xfemModel.phenomenaDetector.CohesiveCrackPropagation;
import br.ufmg.dees.insane.model.xfemModel.phenomenaDetector.PhenomenaDetector;
import br.ufmg.dees.insane.model.xfemModel.xfemElement.XFEMElement;
import br.ufmg.dees.insane.model.xfemModel.xfemElement.XFEMElementT6;
import br.ufmg.dees.insane.model.xfemModel.xfemElementNode.XFEMElementNode;
import br.ufmg.dees.insane.solution.AccelerationSuperposition;
import br.ufmg.dees.insane.solution.CentralDifference;
import br.ufmg.dees.insane.solution.DisplacementSuperposition;
import br.ufmg.dees.insane.solution.DynamicEquilibriumPath;
import br.ufmg.dees.insane.solution.DynamicNonLinearSolution;
import br.ufmg.dees.insane.solution.EquilibriumPath;
import br.ufmg.dees.insane.solution.GlobalLocal;
import br.ufmg.dees.insane.solution.InfluenceLine;
import br.ufmg.dees.insane.solution.ModalSolution;
import br.ufmg.dees.insane.solution.ModalVibration;
import br.ufmg.dees.insane.solution.ModeSuperposition;
import br.ufmg.dees.insane.solution.NewmarkBeta;
import br.ufmg.dees.insane.solution.NonLinearNewmarkBeta;
import br.ufmg.dees.insane.solution.NonLinearWilsonTheta;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.solution.WilsonTheta;
import br.ufmg.dees.insane.solution.iterativeStrategy.CilindricalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativeStrategy.DisplacementControl;
import br.ufmg.dees.insane.solution.iterativeStrategy.GeneralizedDisplacementControl;
import br.ufmg.dees.insane.solution.iterativeStrategy.InitialOrthogonalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativeStrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.iterativeStrategy.LoadControl;
import br.ufmg.dees.insane.solution.iterativeStrategy.MfreeDisplacementControl;
import br.ufmg.dees.insane.solution.iterativeStrategy.MfreeGeneralizedDisplacementControl;
import br.ufmg.dees.insane.solution.iterativeStrategy.OrthogonalResidueControl;
import br.ufmg.dees.insane.solution.iterativeStrategy.UpdateOrthogonalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativeStrategy.WorkControl;
import br.ufmg.dees.insane.solution.solverAdapter.BEMSolverAdapter;
import br.ufmg.dees.insane.solution.solverAdapter.FEMSolverAdapter;
import br.ufmg.dees.insane.solution.solverAdapter.GFEMSolverAdapter;
import br.ufmg.dees.insane.solution.step.MfreeStandardNewtonRaphson;
import br.ufmg.dees.insane.solution.step.ModifiedNewtonRaphson;
import br.ufmg.dees.insane.solution.step.OrthogonalResidueStandardNewtonRaphson;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphson;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphsonMls;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.solution.step.ToleranceControl;
import br.ufmg.dees.insane.util.eigenvalueSolver.InverseIteration;
import br.ufmg.dees.insane.util.eigenvalueSolver.SubspaceIteration;
import br.ufmg.dees.insane.util.geometricProperties.GeometricProperties;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IVolume;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.PointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;
import br.ufmg.dees.insane.util.scalarFunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarFunction.HarmonicFunction;
import br.ufmg.dees.insane.util.scalarFunction.RampFunction;
import br.ufmg.dees.insane.util.scalarFunction.ScalarFunction;
import br.ufmg.dees.insane.util.statistics.distributionFunction.BellDistribution;
import br.ufmg.dees.insane.util.statistics.distributionFunction.ConstantDistribution;
import br.ufmg.dees.insane.util.statistics.distributionFunction.DistributionFunction;
import br.ufmg.dees.insane.util.statistics.distributionFunction.GaussianDistribution;
import br.ufmg.dees.insane.util.statistics.distributionFunction.LinearDistribution;
import br.ufmg.dees.insane.util.statistics.distributionFunction.StepDistribution;
import br.ufmg.dees.insane.util.values.PointValue;
import br.ufmg.dees.insane.util.values.ValueCase;
import br.ufmg.dees.insane.util.values.ValueCombination;
import br.ufmg.dees.insane.util.weightFunction.Bell;
import br.ufmg.dees.insane.util.weightFunction.CubicSpline;
import br.ufmg.dees.insane.util.weightFunction.Gauss;
import br.ufmg.dees.insane.util.weightFunction.ModifiedCubicSpline;
import br.ufmg.dees.insane.util.weightFunction.ModifiedQuarticSpline;
import br.ufmg.dees.insane.util.weightFunction.QuarticSpline;
import br.ufmg.dees.insane.util.weightFunction.TruncatedGauss;
import br.ufmg.dees.insane.util.weightFunction.WeightFunction;
import br.ufmg.dees.insane.util.weightFunction.Wendland;

/**
 * A class representing PersistenceAsXML using XML Schema for validation and
 * Axiom (Axis2) to handle xml files.
 * 
 * The Class ValidateSAXStream, validates the xml file against the Insane XML
 * Schema
 * 
 * @author Roque Pitangueira, Flavio Fonseca, Samir Silva, Marcos Fonseca,
 *         Jamile Fuina, Samuel Penna, Luciana Camara
 * @since September 2003.
 */
public class PersistenceAsXML implements Persistence, Observer, Serializable {

	private static final long serialVersionUID = 1L;

	public String id;
	
	/** The Model of this persistence. */
	private Model model;

	private int q = 0;

	private int cont = 0;

	private static int printSteps = 1;

	/** The Solution of this persistence. */
	private Solution solution;

	private String path = "";

	private String fileName = "model";

	private String subPath = null;

	// creating the axiom factory
	private static OMFactory fac;

	// creating a namespace
	private static OMNamespace omNs;

	// Creating root element "Insane"
	private static OMElement root;

	// Creating root element "Model"
	private static OMElement elmModel;

	/** The OMElement (root xml element=insane) which will be serialized. */
	private static OMElement docOutput;

	private static HashMap<String, HalfEdgeDataStructure> crossSectionData;

	/**
	 * Initialize this persistence.
	 */
	public void init() {
		// creating the axiom factory
		fac = OMAbstractFactory.getOMFactory();
		// creating a namespace
		omNs = fac.createOMNamespace("http://www.dees.ufmg.br", "");
		// omNs.
		// Creating root element "Insane"
		root = fac.createOMElement("Insane", "http://www.dees.ufmg.br", null);
		root.declareNamespace(omNs);
		root.declareNamespace("http://www.w3.org/2001/XMLSchema-instance", "xsi");
		root.addAttribute("xsi:schemaLocation", "http://www.dees.ufmg.br insane.xsd", null);
	}

	/**
	 * Returns the Model of this application.
	 * 
	 * @return The Model of this application.
	 */
	public Model getModel() {
		return (model);
	}

	/**
	 * Sets the Model of this application.
	 * 
	 * @param m The new model value
	 */
	public void setModel(Model m) {
		model = m;
	}

	/**
	 * Returns the Solution of this application.
	 * 
	 * @return The Solution of this application.
	 */
	public Solution getSolution() {
		return (solution);
	}

	/**
	 * Sets the Solution of this application.
	 * 
	 * @param s The new solution value
	 */
	public void setSolution(Solution s) {
		solution = s;
	}

	/**
	 * Generates an Insane Model Object from a XML file. The AXIOM (Axis2 api)
	 * is used to handle the reading of the xml
	 * 
	 * @param fileName The output file name
	 * @throws Exception An Exception can be thrown
	 */
	// @SuppressWarnings({ "unchecked" })
	public void fillInsaneFromFile(String fileName) throws Exception {
		fillModelFromFile(fileName);
		fillSolutionFromFile(fileName);
		if (model instanceof NonLocalFemModel) {
			fillNonLocalParametersFromFile(fileName);
		}
		if (model instanceof GFemModel) {
			fillEnrichmentListFromFile(fileName);
			fillPenaltyParameterFromFile(fileName);
			fillKappaCauchyFromFile(fileName);
		}
		fillProblemDriverFromFile(fileName);
		fillGlobalAnalysisModelFromFile(fileName);

		if (model instanceof BemModel) {
			fillBemNodesListFromFile(fileName);
		} else {
			fillNodesListFromFile(fileName);
		}

		if (model instanceof MfreeModel) {
			fillInfluenceDomainListFromFile(fileName);
			fillMfreeNodesListFromFile(fileName);
			// TODO fillMfreeElementListFromFile(fileName);
		}
		fillMaterialsListFromFile(fileName);
		fillCrossSetionsListFromFile(fileName);
		fillElementsListFromFile(fileName);
		if (model instanceof XFemModel) {
			fillGeometryDescriptionFromFile(fileName);
			fillGeometryEntityListFromFile(fileName);
			fillEnrichmentFunctionListFromFile(fileName);
			fillEnrichmentItemListFromFile(fileName);
			fillCrackGrowthDirectionLawFromFile(fileName);
			fillCrackGrowthIncrementLawFromFile(fileName);
			fillCrackPropagationFromFile(fileName);
			fillNonLinearConstitutiveModelFromFile(fileName);
		}

		if (!(solution instanceof InfluenceLine)) {
			fillLoadingsFromFile(fileName);
		} else {
			fillInfluenceLineLoadingsFromFile(fileName);
		}

		if (model instanceof GFemModel) {
			fillRestraintsFromFile(fileName);
		}
	}

	/**
	 * This method fill the solution.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	@SuppressWarnings("unchecked")
	public void fillSolutionFromFile(String fileName) throws Exception {
		Step step;
		IterativeStrategy is;
		IterativeStrategy[] isVector;
		ArrayList<IterativeStrategy> isList;
		ToleranceControl toleranceControl;

		// ***********************************************************************************************************
		// do a xml schema validation with sax.
		// see: http://www.herongyang.com/xml/xsd_validation.html
		// or see:
		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
		// ***********************************************************************************************************
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();

			// ***TAGS FOR SOLUTION DATA INPUT***
			// Read "<Solution ...>"
			OMElement solElement = root.getFirstChildWithName(new QName(ns, "Solution"));
			if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("SteadyState")) {
				solution = new SteadyState();
			} else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("InfluenceLine")) {
				solution = new InfluenceLine();
			} else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("StaticEquilibriumPath")) {
				solution = new StaticEquilibriumPath();
			} else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("ModalVibration")) {
				solution = new ModalVibration();
			} else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("NewmarkBeta")) {
				solution = new NewmarkBeta();
			} else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("AccelerationSuperposition")) {
				solution = new AccelerationSuperposition();
			} else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("DisplacementSuperposition")) {
				solution = new DisplacementSuperposition();
			} else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("CentralDifference")) {
				solution = new CentralDifference();
			} else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("WilsonTheta")) {
				solution = new WilsonTheta();
			} else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("NonLinearNewmarkBeta")) {
				solution = new NonLinearNewmarkBeta();
			} else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("NonLinearWilsonTheta")) {
				solution = new NonLinearWilsonTheta();
			} else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("GlobalLocal")) {
				solution = new GlobalLocal();
				((GlobalLocal) solution).setGlobalPath(fileName);
			} else {
				throw new Exception("Invalid Solution Class");
			}

			String text;

			// Read "<NumMaxSteps ...>"
			OMElement xmlElement = solElement.getFirstChildWithName(new QName(ns, "NumMaxSteps"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				((EquilibriumPath) solution).setNumMaxSteps(Integer.parseInt(text));
			}

			// Read "<SolverType ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "SolverType"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				((SteadyState) solution).setSolverType(Integer.parseInt(text));
			}

			// Read "<LocalElements ...>"
			// xmlElement = solElement.getFirstChildWithName(new QName(ns,
			// "LocalElements"));
			// if (!(xmlElement == null)) {
			// text = xmlElement.getText().trim();
			// StringTokenizer stk = new StringTokenizer(text, " ");
			// ArrayList<Integer> localElements = new ArrayList<Integer>();
			// int cont = stk.countTokens();
			// for (int i = 0; i < cont; i++) {
			// localElements.add(Integer.parseInt(stk.nextToken()));
			// }
			// ((GlobalLocal) solution).setLocalElements(localElements);
			// }

			// Read "<GlobalEnrichedNodes ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "GlobalEnrichedNodes"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				StringTokenizer stk = new StringTokenizer(text, " ");
				// ArrayList<Integer> gen = new ArrayList<Integer>();
				ArrayList<String> gen = new ArrayList<String>();
				int cont = stk.countTokens();
				for (int i = 0; i < cont; i++) {
					// gen.add(Integer.parseInt(stk.nextToken()));
					gen.add(stk.nextToken());
				}
				((GlobalLocal) solution).setGlobalEnrichedNodes(gen);
			}

			// Read "<LocalEnricher ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "LocalEnricherList"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				StringTokenizer stk = new StringTokenizer(text, " ");
				// ArrayList<Integer> gen = new ArrayList<Integer>();
				ArrayList<String> gen = new ArrayList<String>();
				int cont = stk.countTokens();
				for (int i = 0; i < cont; i++) {
					// gen.add(Integer.parseInt(stk.nextToken()));
					gen.add(stk.nextToken());
				}
				((GlobalLocal) solution).setLocalEnricher(gen);
			}

			// Read "<LocalPath ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "LocalPath"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				StringTokenizer stk = new StringTokenizer(text, " ");
				// ArrayList<Integer> gen = new ArrayList<Integer>();
				ArrayList<String> gen = new ArrayList<String>();
				int cont = stk.countTokens();
				for (int i = 0; i < cont; i++) {
					// gen.add(Integer.parseInt(stk.nextToken()));
					gen.add(stk.nextToken());
				}
				((GlobalLocal) solution).setLocalPath(gen);
			}

			// Read "<PrintSteps ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "PrintSteps"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				printSteps = Integer.parseInt(text);
			} else {
				printSteps = 1;
			}

			// ================================ doubt note:
			// ====================================
			// missing following handlers for insane.xsd elements:
			// "StepNumber"and "FinalLoadFactor"
			// Should this happen at the results only?

			// Read "<Step ...>"
			OMElement stepElement = solElement.getFirstChildWithName(new QName(ns, "Step"));
			if (!(stepElement == null)) {
				step = null;
				if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("StandardNewtonRaphson")) {
					step = new StandardNewtonRaphson();
				} else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("ModifiedNewtonRaphson")) {
					step = new ModifiedNewtonRaphson();
				} else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("OrthogonalResidueStandardNewtonRaphson")) {
					step = new OrthogonalResidueStandardNewtonRaphson();
				} else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("MfreeStandardNewtonRaphson")) {
					step = new MfreeStandardNewtonRaphson();
				} else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("StandardNewtonRaphsonMls")) {
					step = new StandardNewtonRaphsonMls();
				} else {
					throw new Exception("Invalid Step Class");
				}
				
				//setting the solver adapter
				if(this.model instanceof FemModel){
					step.setSolverAdapter(new FEMSolverAdapter());
				} else if(this.model instanceof GFemModel){
					step.setSolverAdapter(new GFEMSolverAdapter());
				} else if(this.model instanceof BemModel){
					step.setSolverAdapter(new BEMSolverAdapter());
				}
				
				xmlElement = stepElement.getFirstChildWithName(new QName(ns, "NumMaxIterations"));
				if (!(xmlElement == null)) {
					text = xmlElement.getText().trim();
					step.setNumMaxIterations(Integer.parseInt(text));
				}

				// Read "<Tolerance ...>"
				xmlElement = stepElement.getFirstChildWithName(new QName(ns, "Tolerance"));
				if (!(xmlElement == null)) {
					text = xmlElement.getText().trim();
					step.setTolerance(Double.parseDouble(text));
				}

				// Read "<ConvergenceType ...>"
				xmlElement = stepElement.getFirstChildWithName(new QName(ns, "ConvergenceType"));
				if (!(xmlElement == null)) {
					text = xmlElement.getText().trim();
					step.setConvType(Byte.parseByte(text));
				}
				// Read "<EquilibriumType ...>"
				xmlElement = stepElement.getFirstChildWithName(new QName(ns, "EquilibriumType"));
				if (!(xmlElement == null)) {
					text = xmlElement.getText().trim();
					try {
						step.setEquilibriumType(Byte.parseByte(text));
					} catch (NumberFormatException e) {
						text = text.toLowerCase();
						if (text.equals("tangent")) {
							step.setEquilibriumType((byte) 1);
						} else if (text.equals("secant")) {
							step.setEquilibriumType((byte) 2);
						} else {
							throw new Exception("Invalid Direction Control");
						}
					}
				}

				// ================================ doubt note:
				// ====================================
				// Read "<DisplacementMax ...>"
				// DisplacementMax DOES NOT EXIST AT insane.xsd is it a step
				// element or solution element?
				// ================================ doubt note:
				// ====================================

				xmlElement = stepElement.getFirstChildWithName(new QName(ns, "DisplacementMax"));
				if (!(xmlElement == null)) {
					text = xmlElement.getText().trim();
					((OrthogonalResidueStandardNewtonRaphson) step).setDXmax(Double.parseDouble(text));
				}
				((StaticEquilibriumPath) solution).setStep(step);
			} // end of reading step

			// Read "<ToleranceControl ...>"
			OMElement toleranceControlElement = solElement.getFirstChildWithName(new QName(ns, "ToleranceControl"));
			if (!(toleranceControlElement == null)) {
				toleranceControl = new ToleranceControl();
				toleranceControl.setCurrentTolerance(((StaticEquilibriumPath) solution).getStep().getTolerance());
				toleranceControl.setControled(true);

				// Read "<IncrementalFactor ...>"
				xmlElement = toleranceControlElement.getFirstChildWithName(new QName(ns, "IncrementalFactor"));
				if (!(xmlElement == null)) {
					text = xmlElement.getText().trim();
					toleranceControl.setIncFactor(Double.parseDouble(text));
				}

				// Read "<IterationControl ...>"
				xmlElement = toleranceControlElement.getFirstChildWithName(new QName(ns, "IterationControl"));
				if (!(xmlElement == null)) {
					text = xmlElement.getText().trim();
					toleranceControl.setIterationControl(Integer.parseInt(text));
				}

				// Read "<ToleranceLimit ...>"
				xmlElement = toleranceControlElement.getFirstChildWithName(new QName(ns, "ToleranceLimit"));
				if (!(xmlElement == null)) {
					text = xmlElement.getText().trim();
					toleranceControl.setToleranceLimit(Double.parseDouble(text));
				}

				((StaticEquilibriumPath) solution).getStep().setToleranceControl(toleranceControl);
			} // end of reading step

			// Read "<IterativeStrategyList ...>"
			OMElement iterStragListElement = solElement.getFirstChildWithName(new QName(ns, "IterativeStrategyList"));
			if (!(iterStragListElement == null)) {
				isList = new ArrayList<IterativeStrategy>();
				// read each IterativeStrategy
				Iterator<OMElement> iterStragListIter = iterStragListElement.getChildElements();
				while (iterStragListIter.hasNext()) {
					OMElement isNode = iterStragListIter.next();

					if (!(isNode == null) && (isNode.getLocalName().trim().equals("IterativeStrategy"))) {
						is = null;
						String isClass = (isNode.getAttributeValue(new QName(null, "class"))).trim();
						String isLoadFactor = (isNode.getAttributeValue(new QName(null, "LoadFactor"))).trim();
						if (isClass.equals("CilindricalArcLengthControl")) {
							is = new CilindricalArcLengthControl();
						} else if (isClass.equals("InitialOrthogonalArcLengthControl")) {
							is = new InitialOrthogonalArcLengthControl();
						} else if (isClass.equals("UpdateOrthogonalArcLengthControl")) {
							is = new UpdateOrthogonalArcLengthControl();
						} else if (isClass.equals("DisplacementControl")) {
							is = new DisplacementControl();
						} else if (isClass.equals("MfreeDisplacementControl")) {
							is = new MfreeDisplacementControl();
						} else if (isClass.equals("GeneralizedDisplacementControl")) {
							is = new GeneralizedDisplacementControl();
						} else if (isClass.equals("MfreeGeneralizedDisplacementControl")) {
							is = new MfreeGeneralizedDisplacementControl();
						} else if (isClass.equals("LoadControl")) {
							is = new LoadControl();
						} else if (isClass.equals("OrthogonalResidueControl")) {
							is = new OrthogonalResidueControl();
						} else if (isClass.equals("WorkControl")) {
							is = new WorkControl();
						} else {
							throw new Exception("Invalid IterativeStrategy Class");
						}

						// ================================ doubt note:
						// ====================================
						// Read "<LoadFactor ...>"
						// The element LoadFactor does not exist at insane.xsd
						// ================================ doubt note:
						// ====================================
						xmlElement = isNode.getFirstChildWithName(new QName(ns, "LoadFactor"));
						if (!(xmlElement == null)) {
						}

						// Read "<NodeControl ...>"
						xmlElement = isNode.getFirstChildWithName(new QName(ns, "NodeControl"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							((DisplacementControl) is).setNodeControl(text);
						}

						// Read "<DirectionControl ...>"
						xmlElement = isNode.getFirstChildWithName(new QName(ns, "DirectionControl"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							try {
								((DisplacementControl) is).setDirectionControl(Integer.parseInt(text));
							} catch (NumberFormatException e) {
								text = text.toLowerCase();
								if (text.equals("x")) {
									((DisplacementControl) is).setDirectionControl(DisplacementControl.DIRECTION_X);
								} else if (text.equals("y")) {
									((DisplacementControl) is).setDirectionControl(DisplacementControl.DIRECTION_Y);
								} else if (text.equals("z")) {
									((DisplacementControl) is).setDirectionControl(DisplacementControl.DIRECTION_Z);
								} else {
									throw new Exception("Invalid Direction Control");
								}
							}
						}
						is.setLoadFactor(Double.parseDouble(isLoadFactor));
						isList.add(is);
					} // end of if
				} // enf of while (iterStragListIter.hasNext())

				isVector = new IterativeStrategy[isList.size()];
				for (int i = 0; i < isList.size(); i++) {
					isVector[i] = isList.get(i);
				}
				((StaticEquilibriumPath) solution).setIterativeStrategy(isVector);
			} // end of if (!(iterStragListElement==null)){

			// Read "<ModalProblem ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "ModalProblem"));
			if (!(xmlElement == null)) {
				if ((xmlElement.getAttributeValue(new QName(null, "type"))).trim().equals("InverseIteration")) {
					((ModalSolution) solution).setModalSolver(new InverseIteration());
				} else if ((xmlElement.getAttributeValue(new QName(null, "type"))).trim().equals("SubspaceIteration")) {
					((ModalSolution) solution).setModalSolver(new SubspaceIteration());
				} else {
					throw new Exception("Invalid IterationType Class");
				}
				// Read "<NumberOfModes ...>"
				OMElement xmlNumberOfModes = xmlElement.getFirstChildWithName(new QName(ns, "NumberOfModes"));
				if (!(xmlNumberOfModes == null)) {
					text = xmlNumberOfModes.getText().trim();
					((ModalSolution) solution).setNumberOfModes(Integer.parseInt(text));
				}
				// Read "<Precision ...>"
				xmlNumberOfModes = xmlElement.getFirstChildWithName(new QName(ns, "Precision"));
				if (!(xmlNumberOfModes == null)) {
					text = xmlNumberOfModes.getText().trim();
					((ModalSolution) solution).setPrecision(Double.parseDouble(text));
				}
			}

			// Read "<EndTime ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "EndTime"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				((DynamicEquilibriumPath) solution).setEndTime(Double.parseDouble(text));
			}

			// Read "<TimeStepLength ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "TimeStepLength"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				((DynamicEquilibriumPath) solution).setTimeStepLength(Double.parseDouble(text));
			}

			// Read "<HilberFactor ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "HilberFactor"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				((NewmarkBeta) solution).setHilberFactor(Double.parseDouble(text));
			}

			// Read "<NewmarkFactor ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "NewmarkFactor"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				((NewmarkBeta) solution).setNewmarkFactor(Double.parseDouble(text));
			}

			// Read "<NumericalDampingFactor ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "NumericalDampingFactor"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				((NewmarkBeta) solution).setNumericalDampingFactor(Double.parseDouble(text));
			}

			// Read "<ThetaFactor ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "ThetaFactor"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				((WilsonTheta) solution).setThetaFactor(Double.parseDouble(text));
			}

			// Read "<IterationMethod ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "IterationMethod"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText();
				if (text.equals(DynamicNonLinearSolution.STANDARD_NEWTON_RAPHSON)) {
					((DynamicNonLinearSolution) solution).setIterationMethod(DynamicNonLinearSolution.STANDARD_NEWTON_RAPHSON);
				} else if (text.equals(DynamicNonLinearSolution.MODIFIED_NEWTON_RAPHSON)) {
					((DynamicNonLinearSolution) solution).setIterationMethod(DynamicNonLinearSolution.MODIFIED_NEWTON_RAPHSON);
				}
			}

			// Read "<NumMaxIterations ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "NumMaxIterations"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				((DynamicNonLinearSolution) solution).setNumMaxIterations(Integer.parseInt(text));
			}

			// Read "<Tolerance ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "Tolerance"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				((DynamicNonLinearSolution) solution).setTolerance(Double.parseDouble(text));
			}

			// Read "<ConvergenceType ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "ConvergenceType"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				((DynamicNonLinearSolution) solution).setConvType(Byte.parseByte(text));
			}

			// Read "<DampingType ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "DampingType"));
			if (!(xmlElement == null)) {
				text = xmlElement.getAttributeValue(new QName(null, "type")).trim();
				if (text.equals(DynamicEquilibriumPath.MATERIAL_DAMPING)) {
					((DynamicEquilibriumPath) solution).setDampingType(DynamicEquilibriumPath.MATERIAL_DAMPING);
				} else if (text.equals(DynamicEquilibriumPath.PRESCRIBED_DAMPING)) {
					((DynamicEquilibriumPath) solution).setDampingType(DynamicEquilibriumPath.PRESCRIBED_DAMPING);
					// Read "<ModalDampingVector ...>"
					OMElement xmlModalDamping = xmlElement.getFirstChildWithName(new QName(ns, "ModalDampingVector"));
					if (!(xmlModalDamping == null)) {
						text = xmlModalDamping.getText().trim();
						StringTokenizer stk = new StringTokenizer(text, " ");
						int cont = stk.countTokens();
						IVector modalDamping = new IVector(cont);
						for (int i = 0; i < cont; i++) {
							modalDamping.setElement(i, Double.parseDouble(stk.nextToken()));
						}
						((ModeSuperposition) solution).setXi(modalDamping);
					}
				} else if (text.equals(DynamicEquilibriumPath.RAYLEIGH_DAMPING)) {
					((DynamicEquilibriumPath) solution).setDampingType(DynamicEquilibriumPath.RAYLEIGH_DAMPING);
					// Read "<RayleighCoefficients ...>"
					OMElement xmlRayleighCoeff = xmlElement.getFirstChildWithName(new QName(ns, "RayleighCoefficients"));
					if (!(xmlRayleighCoeff == null)) {
						text = xmlRayleighCoeff.getText().trim();
						StringTokenizer stk = new StringTokenizer(text, " ");
						((DynamicEquilibriumPath) solution).setRayleighCoefficientA(Double.parseDouble(stk.nextToken()));
						((DynamicEquilibriumPath) solution).setRayleighCoefficientB(Double.parseDouble(stk.nextToken()));
					}
				} else {
					throw new Exception("Invalid Damping Type");
				}
			}

			// Read "<Increment ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "Increment"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				((InfluenceLine) solution).setIncrement(Double.parseDouble(text));
			}

			// Read "<LoadingPath ...>"
			xmlElement = solElement.getFirstChildWithName(new QName(ns, "LoadingPath"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				StringTokenizer stk = new StringTokenizer(text, " ");
				int cont = stk.countTokens();
				String[] loadingPath = new String[cont];
				for (int i = 0; i < cont; i++) {
					loadingPath[i] = stk.nextToken();
				}
				((InfluenceLine) solution).setLoadingPath(loadingPath);
			}

			// Read "<ElementSectionsList ...>"
			OMElement elmSectionsListElement = solElement.getFirstChildWithName(new QName(ns, "ElementSectionsList"));
			if (!(elmSectionsListElement == null)) {
				HashMap<String, double[]> sectionsMap = new HashMap<String, double[]>();
				Iterator<OMElement> sectionsListIter = elmSectionsListElement.getChildElements();
				while (sectionsListIter.hasNext()) {
					// Read "<ElementSections ...>"
					OMElement elmSectionsElement = sectionsListIter.next();
					if (!(elmSectionsElement == null)) {
						String label = elmSectionsElement.getAttributeValue(new QName(null, "elmLabel")).trim();

						OMElement positionSectionsElement = elmSectionsElement.getFirstChildWithName(new QName(ns, "PositionSections"));
						if (!(positionSectionsElement == null)) {
							text = positionSectionsElement.getText().trim();
							StringTokenizer stk = new StringTokenizer(text, " ");
							int cont = stk.countTokens();
							double[] positionSections = new double[cont];
							for (int i = 0; i < cont; i++) {
								positionSections[i] = Double.parseDouble(stk.nextToken());
							}
							sectionsMap.put(label, positionSections);
						}
					}
				}
				((InfluenceLine) solution).setSectionsMap(sectionsMap);
			}

		} catch (Exception e) {
			System.out.println("Error loading Solution from file!");
		}
	}

	/**
	 * This method fill the model.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	@SuppressWarnings("unchecked")
	public void fillModelFromFile(String fileName) throws Exception {
		// All the classes which will be instantiated are declared here
		MfreeShape mfs;

		// ***********************************************************************************************************
		// do a xml schema validation with sax.
		// see: http://www.herongyang.com/xml/xsd_validation.html
		// or see:
		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
		// ***********************************************************************************************************
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();
			String text;

			// ***TAGS FOR MODEL DATA INPUT***

			// Read "<Model ...>"
			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
			if (!(modelElement == null)) {
				mfs = null;
				if ((modelElement.getAttributeValue(new QName(null, "class"))).trim().equals("FemModel")) {
					model = new FemModel();
				} else if ((modelElement.getAttributeValue(new QName(null, "class"))).trim().equals("NonLocalFemModel")) {
					model = new NonLocalFemModel();
				} else if ((modelElement.getAttributeValue(new QName(null, "class"))).trim().equals("MfreeModel")) {
					model = new MfreeModel();
					// Read "<Meshless ...>"
					OMElement xmlElement = modelElement.getFirstChildWithName(new QName(ns, "MeshFree"));
					// Read all the Mesh Free children
					Iterator meshFreeIter = modelElement.getChildElements();
					while (meshFreeIter.hasNext()) {
						OMElement meshFreeElement = (OMElement) meshFreeIter.next();
						// read Method
						xmlElement = meshFreeElement.getFirstChildWithName(new QName(ns, "Method"));
						// read Method EFG, RPIM, ...
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							if (text.equals("EFG")) {
								int domain = 2;
								int degree = 1;
								boolean lagrange = false; // default type is Pascal
								boolean shifted = false; // default no shift
								double alphaS = 2;
								// Read Domain dimension
								xmlElement = meshFreeElement.getFirstChildWithName(new QName(ns, "Domain"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									domain = Integer.parseInt(text);
								}
								// Read Polynomial Degree
								xmlElement = meshFreeElement.getFirstChildWithName(new QName(ns, "Degree"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									degree = Integer.parseInt(text);
								}
								// Read Polynomial type (Lagrange = false means
								// Pascal; Lagrange = true means Lagrange)
								xmlElement = meshFreeElement.getFirstChildWithName(new QName(ns, "Lagrange"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									if (text.toLowerCase().equals("true")) {
										lagrange = true;
									} else {
										lagrange = false;
									}
								}
								// Read shifted evaluation of MLS basis
								// functions
								xmlElement = meshFreeElement.getFirstChildWithName(new QName(ns, "Shifted"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									if (text.toLowerCase().equals("true")) {
										shifted = true;
									} else {
										shifted = false;
									}
								}
								// Read Alpha_S
								xmlElement = meshFreeElement.getFirstChildWithName(new QName(ns, "AlphaS"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									alphaS = Double.parseDouble(text);
								}
								// Sets mesh free shape function
								if (domain == 2) {
									if (shifted) {
										mfs = new MlsShape2DShifted(degree, lagrange);
									} else {
										mfs = new MlsShape2D(degree, lagrange);
									}
								} else if (domain == 3) {
									mfs = new MlsShape3DShifted(degree, lagrange);
								}
								((MfreeModel) model).setMfreeShape(mfs);
							}
						}
					}
				} else if ((modelElement.getAttributeValue(new QName(null, "class"))).trim().equals("XFemModel")) {
					model = new XFemModel();
				} else if ((modelElement.getAttributeValue(new QName(null, "class"))).trim().equals("GFemModel")) {
					model = new GFemModel();
				} else if ((modelElement.getAttributeValue(new QName(null, "class"))).trim().equals("BemModel")) {
					model = new BemModel();
				} else {
					throw new Exception("Invalid Model Class");
				}
			}
		} catch (Exception e) {
			System.out.println("Error fill model");
		}
	}

	/**
	 * This method fill the nonlocal model parameters.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	// @SuppressWarnings("unchecked")
	public void fillNonLocalParametersFromFile(String fileName) throws Exception {
		DistributionFunction alpha;
		NonLocalFemModel nonlocalModel = (NonLocalFemModel) this.getModel();

		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();
			OMElement xmlElement;
			String text;

			// Read "<Model ...>"
			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

			// Read "<NonLocalParameters ...>"
			OMElement nlpElement = modelElement.getFirstChildWithName(new QName(ns, "NonLocalParameters"));
			if (!(nlpElement == null)) {
				// Read "<DistributionFunction ...>"
				OMElement dfElement = nlpElement.getFirstChildWithName(new QName(ns, "DistributionFunction"));

				if (!(dfElement == null)) {
					if ((dfElement.getAttributeValue(new QName(null, "class"))).trim().equals("GaussianDistribution")) {
						alpha = new GaussianDistribution();
						xmlElement = dfElement.getFirstChildWithName(new QName(ns, "DimL"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							alpha.setDiml(Double.parseDouble(text));
						}
						xmlElement = dfElement.getFirstChildWithName(new QName(ns, "Constant"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							alpha.setConstant(Double.parseDouble(text));
						}
						nonlocalModel.setDistributionFunction(alpha);
					} else if ((dfElement.getAttributeValue(new QName(null, "class"))).trim().equals("BellDistribution")) {
						alpha = new BellDistribution();
						xmlElement = dfElement.getFirstChildWithName(new QName(ns, "DimL"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							alpha.setDiml(Double.parseDouble(text));
						}
						xmlElement = dfElement.getFirstChildWithName(new QName(ns, "Constant"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							alpha.setConstant(Double.parseDouble(text));
						}
						nonlocalModel.setDistributionFunction(alpha);
					} else if ((dfElement.getAttributeValue(new QName(null, "class"))).trim().equals("StepDistribution")) {
						alpha = new StepDistribution();
						xmlElement = dfElement.getFirstChildWithName(new QName(ns, "DimL"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							alpha.setDiml(Double.parseDouble(text));
						}
						xmlElement = dfElement.getFirstChildWithName(new QName(ns, "Constant"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							alpha.setConstant(Integer.parseInt(text));
						}
						nonlocalModel.setDistributionFunction(alpha);
					} else if ((dfElement.getAttributeValue(new QName(null, "class"))).trim().equals("LinearDistribution")) {
						alpha = new LinearDistribution();
						xmlElement = dfElement.getFirstChildWithName(new QName(ns, "DimL"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							alpha.setDiml(Double.parseDouble(text));
						}
						nonlocalModel.setDistributionFunction(alpha);
					} else if ((dfElement.getAttributeValue(new QName(null, "class"))).trim().equals("ConstantDistribution")) {
						alpha = new ConstantDistribution();
						xmlElement = dfElement.getFirstChildWithName(new QName(ns, "DimL"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							alpha.setDiml(Double.parseDouble(text));
						}
						nonlocalModel.setDistributionFunction(alpha);
					}
				} else {
					throw new Exception("Invalid Nonlocal Parameters Class");
				}
			} else {
				throw new Exception("Invalid Model Class");
			}

		} catch (Exception e) {
			System.out.println("Error fill nonlocal Parameters");
		}
	}

	/**
	 * This method fill the problem driver.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	public void fillProblemDriverFromFile(String fileName) throws Exception {
		ProblemDriver probDriver;
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();
			String text;

			// Read "<Model ...>"
			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

			// Read "<ProblemDriver ...>"
			OMElement xmlElement = modelElement.getFirstChildWithName(new QName(ns, "ProblemDriver"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				probDriver = ProblemDriver.createInstance(text);
				if (probDriver == null) {
					throw new Exception("Invalid ProblemDriver");
				}
				model.setProblemDriver(probDriver);
			} // end of if (!(xmlElement==null))
		} catch (Exception e) {
			System.out.println("Error fill Problem Driver!");
			System.out.println(e.getLocalizedMessage());
			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
		}
	}

	/**
	 * This method fill the global analysis model.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	public void fillGlobalAnalysisModelFromFile(String fileName) throws Exception {
		// All the classes which will be instantiated are declared here
		AnalysisModel globAnl;

		// ***********************************************************************************************************
		// do a xml schema validation with sax.
		// see: http://www.herongyang.com/xml/xsd_validation.html
		// or see:
		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
		// ***********************************************************************************************************
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();
			String text;

			// ***TAGS FOR MODEL DATA INPUT***
			// Read "<Model ...>"
			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

			// Read "<GlobalAnalysisModel>"
			OMElement xmlElement = modelElement.getFirstChildWithName(new QName(ns, "GlobalAnalysisModel"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				if (text.equals("ReissnerMindlinPlate")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new ReissnerMindlinPlate();
						model.add(globAnl);
					}
				} else if (text.equals("Axisymmetric")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new Axisymmetric();
						model.add(globAnl);
					}
				} else if (text.equals("GFemPlaneStress")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new GFemPlaneStress();
						model.add(globAnl);
					}
				} else if (text.equals("GFemLine_1D")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new GFemLine_1D();
						model.add(globAnl);
					}
				} else if (text.equals("GFemSolid")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new GFemSolid();
						model.add(globAnl);
					}
				} else if (text.equals("GFemTimoshenkoSpaceFrame")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new GFemTimoSpaceFrame();
						model.add(globAnl);
					}
				} else if (text.equals("Line_1D")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new Line_1D();
						model.add(globAnl);
					}
				} else if (text.equals("Line_2D")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new Line_2D();
						model.add(globAnl);
					}
				} else if (text.equals("Line_3D")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new Line_3D();
						model.add(globAnl);
					}

				} else if (text.equals("HeatTransfer_1D")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new HeatTransfer_1D();
						model.add(globAnl);
					}

				} else if (text.equals("HeatTransfer_2D")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new HeatTransfer_2D();
						model.add(globAnl);
					}

				} else if (text.equals("HeatTransfer_3D")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new HeatTransfer_3D();
						model.add(globAnl);
					}

				} else if (text.equals("Heterosis")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new Heterosis();
						model.add(globAnl);
					}
				} else if (text.equals("MZCKirchhoffPlate")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new MZCKirchhoffPlate();
						model.add(globAnl);
					}
				} else if (text.equals("BFSKirchhoffPlate")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new BFSKirchhoffPlate();
						model.add(globAnl);
					}
				} else if (text.equals("CKZKirchhoffPlate")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new CKZKirchhoffPlate();
						model.add(globAnl);
					}
				} else if (text.equals("CowperKirchhoffPlate")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new CowperKirchhoffPlate();
						model.add(globAnl);
					}
				} else if (text.equals("TimoshenkoSpaceFrame")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new TimoSpaceFrame();
						model.add(globAnl);
					}
				} else if (text.equals("EulerSpaceFrame")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new EulerSpaceFrame();
						model.add(globAnl);
					}
				} else if (text.equals("PolarPlaneStrain")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new PolarPlaneStrain();
						model.add(globAnl);
					}
				} else if (text.equals("PolarPlaneStress")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new PolarPlaneStress();
						model.add(globAnl);
					}
				} else if (text.equals("PolarPlaneStressMicroplane")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new PolarPlaneStressMicroplane();
						model.add(globAnl);
					}
				} else if (text.equals("PolarPlaneStrainMicroplane")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new PolarPlaneStrainMicroplane();
						model.add(globAnl);
					}
				} else if (text.equals("StretchPolarPlaneStressMicroplane")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new StretchPolarPlaneStressMicroplane();
						model.add(globAnl);
					}
				} else if (text.equals("StretchPolarPlaneStrainMicroplane")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new StretchPolarPlaneStrainMicroplane();
						model.add(globAnl);
					}
				} else if (text.equals("StretchPolarPlaneStress")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new StretchPolarPlaneStress();
						model.add(globAnl);
					}
				} else if (text.equals("StretchPolarPlaneStrain")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new StretchPolarPlaneStrain();
						model.add(globAnl);
					}
				} else if (text.equals("LineStretch")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new LineStretch();
						model.add(globAnl);
					}
				} else if (text.equals("PlaneStrain")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new PlaneStrain();
						model.add(globAnl);
					}
				} else if (text.equals("PlaneStrainSmearedCracking")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new PlaneStrainSmearedCracking();
						model.add(globAnl);
					}
				}
				// else if (text.equals("PlaneStrainCosserat")) {
				// if (model.getAnalysisModel(text) == null) {
				// globAnl = new PlaneStrainCosserat();
				// model.add(globAnl);
				// }
				// }
				else if (text.equals("PlaneStress")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new PlaneStress();
						model.add(globAnl);
					}
				} else if (text.equals("PlaneStressMicroplane")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new PlaneStressMicroplane();
						model.add(globAnl);
					}
				} else if (text.equals("PlaneStressMfree")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new PlaneStressMfree();
						model.add(globAnl);
					}
				} else if (text.equals("PlaneTruss")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new PlaneTruss();
						model.add(globAnl);
					}
				} else if (text.equals("Beam")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new Beam();
						model.add(globAnl);
					}
				} else if (text.equals("Grid")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new Grid();
						model.add(globAnl);
					}
				} else if (text.equals("PlaneFrame")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new PlaneFrame();
						model.add(globAnl);
					}
				} else if (text.equals("SpaceTruss")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new SpaceTruss();
						model.add(globAnl);
					}
				} else if (text.equals("SpaceFrame")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new SpaceFrame();
						model.add(globAnl);
					}
				} else if (text.equals("Solid")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new Solid();
						model.add(globAnl);
					}
				} else if (text.equals("SolidMfree")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new SolidMfree();
						model.add(globAnl);
					}
				} else if (text.equals("ReissnerMindlinPlaneShell")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new ReissnerMindlinPlaneShell();
						model.add(globAnl);
					}
				} else if (text.equals("DiscreteKirchhoffQuadrilateralShell")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new DiscreteKirchhoffQuadrilateralShell();
						model.add(globAnl);
					}
				} else if (text.equals("DiscreteKirchhoffTriangularShell")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new DiscreteKirchhoffTriangularShell();
						model.add(globAnl);
					}
				} else if (text.equals("MZCPlaneShell")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new MZCPlaneShell();
						model.add(globAnl);
					}
				} else if (text.equals("CKZPlaneShell")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new CKZPlaneShell();
						model.add(globAnl);
					}
				} else if (text.equals("DiscreteKirchhoffQuadrilateralPlate")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new DiscreteKirchhoffQuadrilateralPlate();
						model.add(globAnl);
					}
				} else if (text.equals("DiscreteKirchhoffTriangularPlate")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new DiscreteKirchhoffTriangularPlate();
						model.add(globAnl);
					}
				} else if (text.equals("BemPlaneStrain")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new BemPlaneStrain();
						model.add(globAnl);
						((BemProblemDriver) model.getProblemDriver()).setFundamentalSolution(new Kelvin2DPlaneStrain());
					}
				} else if (text.equals("BemSolid")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new BemSolid();
						model.add(globAnl);
						((BemProblemDriver) model.getProblemDriver()).setFundamentalSolution(new Kelvin3D());
					}
				} else if (text.equals("Bond_1D")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new Bond_1D();
						model.add(globAnl);
					}
				} else if (text.equals("Bond_2D")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new Bond_2D();
						model.add(globAnl);
					}
				} else if (text.equals("Bond_3D")) {
					if (model.getAnalysisModel(text) == null) {
						globAnl = new Bond_3D();
						model.add(globAnl);
					}
				} else if (text.equals("Contact_1D")) {
					if (model.getAnalysisModel(text) == null) {
//						globAnl = new Contact_1D();
//						model.add(globAnl);
					}
				}  else {
					throw new Exception("Invalid GlobalAnalysisModel");
				}
				globAnl = model.getAnalysisModel(text);
				model.setGlobalAnalysisModel(globAnl);
			} // end of if (!(xmlElement==null))

		} catch (Exception e) {
			System.out.println("Error filling Global Analysis Model!");
			System.out.println(e.getLocalizedMessage());
			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
		}

	}

	/**
	 * This method fill the nodes list.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	@SuppressWarnings("unchecked")
	public void fillNodesListFromFile(String fileName) throws Exception {
		// All the classes which will be instantiated are declared here
		Node node;
		IPoint3d coord;

		// ***********************************************************************************************************
		// do a xml schema validation with sax.
		// see: http://www.herongyang.com/xml/xsd_validation.html
		// or see:
		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
		// ***********************************************************************************************************
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();
			String text;

			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
			OMElement xmlElement;

			// ***TAGS FOR NODES DATA INPUT***
			// Read "<NodeList ...>"
			OMElement nodeListElement = modelElement.getFirstChildWithName(new QName(ns, "NodeList"));
			if (!(nodeListElement == null)) {
				Iterator<Node> nodeListIter = nodeListElement.getChildElements();
				while (nodeListIter.hasNext()) {
					OMElement isNode = (OMElement) nodeListIter.next();
					// read each node
					if (!(isNode == null) && (isNode.getLocalName().trim().equals("Node"))) {
						node = new Node();
						node.setLabel((isNode.getAttributeValue(new QName(null, "label"))).trim());
						// Each node has "Coord" and "NodeValues" elements
						// Read "<Coord ...>"
						xmlElement = isNode.getFirstChildWithName(new QName(ns, "Coord"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							coord = new IPoint3d();
							StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
							coord.setX(Double.parseDouble(stk.nextToken()));
							coord.setY(Double.parseDouble(stk.nextToken()));
							if (stk.hasMoreTokens()) {
								coord.setZ(Double.parseDouble(stk.nextToken()));
							}
							node.setPoint(coord);
						} // end of Read "<Coord ...>"
							// Read all the Node children
						Iterator nodeValuesIter = isNode.getChildElements();
						while (nodeValuesIter.hasNext()) {
							OMElement nodeValuesElement = (OMElement) nodeValuesIter.next();
							// read each NodeValues
							if (!(nodeValuesElement == null) && (nodeValuesElement.getLocalName().trim().equals("NodeValues"))) {
								// read the nodevalues: DOFLabels Restraints
								// PreDisplacements Coefficients

								// Read "<Angle ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Angle"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									node.setAngle(Double.parseDouble(text));
								} // end of Read "<Angle ...>"

								// Read "<DOFLabels ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "DOFLabels"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringPointValues spv = new StringPointValues();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										String s = stk.nextToken();
										spv.addPointValue(s);
									}
									node.setNodeValues(Node.DOF_LABELS, spv);
								} // end of Read "<DOFLabels ...>"

								// Read "<Restraints ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Restraints"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									BooleanPointValues bpv = new BooleanPointValues();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										if (stk.nextToken().toLowerCase().equals("true")) {
											bpv.addPointValue(true);
										} else {
											bpv.addPointValue(false);
										}
									}
									node.setNodeValues(Node.RESTRAINTS, bpv);
								} // end of Read "<Restraints ...>"

								// Read "<Stiffness ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, this.getModel().getProblemDriver().getCoefficientCLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									DoublePointValues dpv = new DoublePointValues();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										dpv.addPointValue(Double.parseDouble(stk.nextToken()));
									}
									node.setNodeValues(Node.COEFFICIENTS_C, dpv);
								} // end of Read "<Stiffness ...>"

								// Read "<Mass ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, this.getModel().getProblemDriver().getCoefficientALabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									DoublePointValues dpv = new DoublePointValues();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										dpv.addPointValue(Double.parseDouble(stk.nextToken()));
									}
									node.setNodeValues(Node.COEFFICIENTS_A, dpv);
								} // end of Read "<Mass ...>"

								// Read "<Damping ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, this.getModel().getProblemDriver().getCoefficientBLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									DoublePointValues dpv = new DoublePointValues();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										dpv.addPointValue(Double.parseDouble(stk.nextToken()));
									}
									node.setNodeValues(Node.COEFFICIENTS_B, dpv);
								} // end of Read "<Damping ...>"

								// Read "<PreDisplacements ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Pre" + this.getModel().getProblemDriver().getStateVariableLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									DoublePointValues dpv = new DoublePointValues();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										dpv.addPointValue(Double.parseDouble(stk.nextToken()));
									}
									node.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);
								} // end of Read "<PreDisplacements ...>"

								// Read "<PreVelocities ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Pre" + this.getModel().getProblemDriver().getDerivedStateVariableLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									DoublePointValues dpv = new DoublePointValues();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										dpv.addPointValue(Double.parseDouble(stk.nextToken()));
									}
									node.setNodeValues(Node.PRE_DERIVED_STATE_VARIABLE, dpv);
								} // end of Read "<PreVelocities ...>"

								if (model instanceof GFemModel) {
									// Read "<EnrichmentType ...>"
									xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "EnrichmentType"));
									if (!(xmlElement == null)) {
										text = xmlElement.getText().trim();
										ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
										StringTokenizer stk = new StringTokenizer(text, " ");
										int cont = stk.countTokens();
										for (int i = 0; i < cont; i++) {
											enrich.add(((GFemModel) model).getEnrichmentType(stk.nextToken()));
										}
										node.setNodeValues(Node.ENRICHMENT_TYPE, enrich);
									} // end of Read "<EnrichmentType ...>"

									// Read "<Scaling factor "h" ...>"
									xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "ScalingFactor"));
									if (!(xmlElement == null)) {
										text = xmlElement.getText().trim();
										DoublePointValues dpv = new DoublePointValues();
										StringTokenizer stk = new StringTokenizer(text, " ");
										int cont = stk.countTokens();
										for (int i = 0; i < cont; i++) {
											dpv.addPointValue(Double.parseDouble(stk.nextToken()));
										}
										node.setNodeValues(Node.SCALING_FACTOR, dpv);
									} // end of Read "<Scaling factor "h" ...>"

									// Initializing LOCAL_ENRICHER
									StringPointValues spv = new StringPointValues();
									node.setNodeValues(Node.LOCAL_ENRICHER, spv);
									// end of ini LOCENRI

								}

							} // end of Read "<NodeValues ...>
						} // end of while (nodeValuesIter.hasNext())
						if (model instanceof XFemModel) {
							HashMap<String, Object> xfemNodeValues = new HashMap<String, Object>();
							List<XFEMElement> elementsThatIBelongTo = new ArrayList<XFEMElement>();
							List<EnrichmentItem> enrichmentItemListOfNode = new ArrayList<EnrichmentItem>();
							xfemNodeValues.put(XFEMElementNode.ELEMENTS_THAT_I_BELONG_TO, elementsThatIBelongTo);
							xfemNodeValues.put(XFEMElementNode.ENRICHMENT_ITEM_LIST_OF_NODE, enrichmentItemListOfNode);
							xfemNodeValues.put(XFEMElementNode.IS_ENRICHED, new Boolean(false));
							xfemNodeValues.put(XFEMElementNode.IS_UPDATED, new Boolean(false));
							xfemNodeValues.put(XFEMElementNode.POSITION, new Integer(2));
							xfemNodeValues.put(XFEMElementNode.IS_ENRICHABLE, new Boolean(false));
							node.setNodeValues(XFEMElementNode.XFEM_NODE_VALUES, xfemNodeValues);
						}
						model.add(node);
					} // end of each node
				} // end of node list
			}
		} catch (Exception e) {

			System.out.println("Error fill node list");

		}

	}

	/**
	 * This method fill the nodes list.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	@SuppressWarnings("unchecked")
	public void fillBemNodesListFromFile(String fileName) throws Exception {
		// All the classes which will be instantiated are declared here
		BemNode bemNode;
		IPoint3d coord;

		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();
			String text;

			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
			OMElement xmlElement;

			// ***TAGS FOR NODES DATA INPUT***
			// Read "<NodeList ...>"
			OMElement bemNodeListElement = modelElement.getFirstChildWithName(new QName(ns, "BemNodeList"));
			if (!(bemNodeListElement == null)) {
				Iterator<BemNode> nodeListIter = bemNodeListElement.getChildElements();
				while (nodeListIter.hasNext()) {
					OMElement isNode = (OMElement) nodeListIter.next();
					// read each node
					if (!(isNode == null) && (isNode.getLocalName().trim().equals("BemNode"))) {
						bemNode = new BemNode();
						bemNode.setLabel((isNode.getAttributeValue(new QName(null, "label"))).trim());
						// Each node has "Coord" and "NodeValues" elements
						// Read "<Coord ...>"
						xmlElement = isNode.getFirstChildWithName(new QName(ns, "Coord"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							coord = new IPoint3d();
							StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
							coord.setX(Double.parseDouble(stk.nextToken()));
							coord.setY(Double.parseDouble(stk.nextToken()));
							if (stk.hasMoreTokens()) {
								coord.setZ(Double.parseDouble(stk.nextToken()));
							}
							bemNode.setPoint(coord);
						} // end of Read "<Coord ...>"
							// Read all the Node children
						Iterator nodeValuesIter = isNode.getChildElements();
						while (nodeValuesIter.hasNext()) {
							OMElement bemNodeValuesElement = (OMElement) nodeValuesIter.next();
							// read each NodeValues
							if (!(bemNodeValuesElement == null) && (bemNodeValuesElement.getLocalName().trim().equals("BemNodeValues"))) {
								// read the nodevalues: DOFLabels Restraints
								// PreDisplacements Coefficients

								// Read "<Internal ...>"
								xmlElement = bemNodeValuesElement.getFirstChildWithName(new QName(ns, "Internal"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									bemNode.setInternal(Boolean.parseBoolean(text));
								} // end of Read "<Internal ...>"

								// Read "<Angle ...>"
								xmlElement = bemNodeValuesElement.getFirstChildWithName(new QName(ns, "Angle"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									bemNode.setAngle(Double.parseDouble(text));
								} // end of Read "<Angle ...>"

								// Read "<DOFLabels ...>"
								xmlElement = bemNodeValuesElement.getFirstChildWithName(new QName(ns, "DOFLabels"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringPointValues spv = new StringPointValues();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										String s = stk.nextToken();
										spv.addPointValue(s);
									}
									bemNode.setNodeValues(Node.DOF_LABELS, spv);
								} // end of Read "<DOFLabels ...>"

								// Read "<Restraints ...>"
								xmlElement = bemNodeValuesElement.getFirstChildWithName(new QName(ns, "Restraints"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									BooleanPointValues bpv = new BooleanPointValues();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										if (stk.nextToken().toLowerCase().equals("true")) {
											bpv.addPointValue(true);
										} else {
											bpv.addPointValue(false);
										}
									}
									bemNode.setNodeValues(Node.RESTRAINTS, bpv);
								} // end of Read "<Restraints ...>"

								// Read "<Stiffness ...>"
								xmlElement = bemNodeValuesElement.getFirstChildWithName(new QName(ns, this.getModel().getProblemDriver().getCoefficientCLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									DoublePointValues dpv = new DoublePointValues();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										dpv.addPointValue(Double.parseDouble(stk.nextToken()));
									}
									bemNode.setNodeValues(Node.COEFFICIENTS_C, dpv);
								} // end of Read "<Stiffness ...>"

								// Read "<Mass ...>"
								xmlElement = bemNodeValuesElement.getFirstChildWithName(new QName(ns, this.getModel().getProblemDriver().getCoefficientALabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									DoublePointValues dpv = new DoublePointValues();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										dpv.addPointValue(Double.parseDouble(stk.nextToken()));
									}
									bemNode.setNodeValues(Node.COEFFICIENTS_A, dpv);
								} // end of Read "<Mass ...>"

								// Read "<Damping ...>"
								xmlElement = bemNodeValuesElement.getFirstChildWithName(new QName(ns, this.getModel().getProblemDriver().getCoefficientBLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									DoublePointValues dpv = new DoublePointValues();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										dpv.addPointValue(Double.parseDouble(stk.nextToken()));
									}
									bemNode.setNodeValues(Node.COEFFICIENTS_B, dpv);
								} // end of Read "<Damping ...>"

								// Read "<PreDisplacements ...>"
								xmlElement = bemNodeValuesElement.getFirstChildWithName(new QName(ns, "Pre" + this.getModel().getProblemDriver().getStateVariableLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									DoublePointValues dpv = new DoublePointValues();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										dpv.addPointValue(Double.parseDouble(stk.nextToken()));
									}
									bemNode.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);
								} // end of Read "<PreDisplacements ...>"

								// Read "<PreVelocities ...>"
								xmlElement = bemNodeValuesElement.getFirstChildWithName(new QName(ns, "Pre" + this.getModel().getProblemDriver().getDerivedStateVariableLabel()));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									DoublePointValues dpv = new DoublePointValues();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										dpv.addPointValue(Double.parseDouble(stk.nextToken()));
									}
									bemNode.setNodeValues(Node.PRE_DERIVED_STATE_VARIABLE, dpv);
								} // end of Read "<PreVelocities ...>"

							} // end of Read "<NodeValues ...>
						} // end of while (nodeValuesIter.hasNext())

						model.add(bemNode);
					} // end of each node
				} // end of node list
			}
		} catch (Exception e) {
			System.out.println("Error fill BEM node list");
		}

	}

	/**
	 * This method fill the nodes list.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	@SuppressWarnings("unchecked")
	public void fillMfreeNodesListFromFile(String fileName) throws Exception {
		// All the classes which will be instantiated are declared here
		MfreeNode mfnode;

		// ***********************************************************************************************************
		// do a xml schema validation with sax.
		// see: http://www.herongyang.com/xml/xsd_validation.html
		// or see:
		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
		// ***********************************************************************************************************
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();
			String text;

			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
			OMElement xmlElement;

			// ***TAGS FOR NODES DATA INPUT***
			// Read "<MfreeNodeList ...>"
			OMElement nodeListElement = modelElement.getFirstChildWithName(new QName(ns, "MfreeNodeList"));
			if (!(nodeListElement == null)) {
				Iterator nodeListIter = nodeListElement.getChildElements();
				while (nodeListIter.hasNext()) {
					OMElement isNode = (OMElement) nodeListIter.next();
					// read each node
					if (!(isNode == null) && (isNode.getLocalName().trim().equals("MfreeNode"))) {
						mfnode = new MfreeNode(model.getNode((isNode.getAttributeValue(new QName(null, "label"))).trim()));
						// Read all the Node children
						Iterator nodeValuesIter = isNode.getChildElements();
						while (nodeValuesIter.hasNext()) {
							OMElement nodeValuesElement = (OMElement) nodeValuesIter.next();
							// read each NodeValues
							if (!(nodeValuesElement == null) && (nodeValuesElement.getLocalName().trim().equals("MfreeNodeValues"))) {
								// read the nodevalues:
								// Read "<InfluenceDomain ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "InfluenceDomain"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									mfnode.setInfluenceDomain(((MfreeModel) model).getInfluenceDomain(text));
									mfnode.setWeightFunction(((MfreeModel) model).getInfluenceDomain(text).getWeightFunction());
								} // end of Read "<InfluenceDomain ...>"

								// Read "<ActiveNode ...>"
								xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "ActiveNode"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									BooleanPointValues bpv = new BooleanPointValues();
									StringTokenizer stk = new StringTokenizer(text, " ");
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										if (stk.nextToken().toLowerCase().equals("true")) {
											bpv.addPointValue(true);
										} else {
											bpv.addPointValue(false);
										}
									}
									mfnode.setNodeValues(MfreeNode.ACTIVE, bpv);
								} // end of Read "<ActiveNode ...>"

							} // end of Read "<NodeValues ...>
						} // end of while (nodeValuesIter.hasNext())
						((MfreeModel) model).add(mfnode);
					} // end of each node
				} // end of node list
			}
		} catch (Exception e) {

			System.out.println("Error fill mesh free node list");

		}

	}

	/**
	 * This method fill the influence domain list.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	@SuppressWarnings("unchecked")
	public void fillInfluenceDomainListFromFile(String fileName) throws Exception {
		// All the classes which will be instantiated are declared here
		InfluenceDomain id;
		WeightFunction wf;

		// ***********************************************************************************************************
		// do a xml schema validation with sax.
		// see: http://www.herongyang.com/xml/xsd_validation.html
		// or see:
		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
		// ***********************************************************************************************************
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();
			String text;

			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
			OMElement xmlElement;

			// ***TAGS FOR NODES DATA INPUT***
			// Read "<InfluenceDomainList ...>"
			OMElement influenceDomainListElement = modelElement.getFirstChildWithName(new QName(ns, "InfluenceDomainList"));
			if (!(influenceDomainListElement == null)) {
				// id = null;
				// wf = null;
				Iterator influenceDomainListIter = influenceDomainListElement.getChildElements();
				while (influenceDomainListIter.hasNext()) {
					OMElement influenceDomainNode = (OMElement) influenceDomainListIter.next();
					// read each Geometry
					if (!(influenceDomainNode == null) && (influenceDomainNode.getLocalName().trim().equals("Geometry"))) {
						// id = null;
						// wf = null;
						if (influenceDomainNode.getAttributeValue(new QName(null, "class")).trim().equals("Rectangle")) {
							id = new Rectangle();
						} else if (influenceDomainNode.getAttributeValue(new QName(null, "class")).trim().equals("Brick")) {
							id = new Brick();
						} else if (influenceDomainNode.getAttributeValue(new QName(null, "class")).trim().equals("Circle")) {
							id = new Circle();
						} else if (influenceDomainNode.getAttributeValue(new QName(null, "class")).trim().equals("Sphere")) {
							id = new Sphere();
						} else {
							throw new Exception("Invalid Influence Domain Geometry Class");
						}
						id.setLabel(influenceDomainNode.getAttributeValue(new QName(null, "label")).trim());
						// Read InfluenceDomain elements
						// Read "<Side ...>"
						xmlElement = influenceDomainNode.getFirstChildWithName(new QName(ns, "Sides"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							StringTokenizer stk = new StringTokenizer(text, " ");
							((Tensorial) id).setSideX(Double.parseDouble(stk.nextToken()));
							((Tensorial) id).setSideY(Double.parseDouble(stk.nextToken()));
							if (stk.hasMoreTokens()) {
								((Tensorial) id).setSideZ(Double.parseDouble(stk.nextToken()));
							}
						}
						// Read "<Radius ...>"
						xmlElement = influenceDomainNode.getFirstChildWithName(new QName(ns, "Raio"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							StringTokenizer stk = new StringTokenizer(text, " ");
							((Radial) id).setRadius(Double.parseDouble(stk.nextToken()));
						}
						// Read Alpha_R
						double alphaR = 1.0; // default value
						xmlElement = influenceDomainNode.getFirstChildWithName(new QName(ns, "AlphaR"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							alphaR = Double.parseDouble(text);
						}

						// Read Beta_R
						double betaR = 0; // default value
						xmlElement = influenceDomainNode.getFirstChildWithName(new QName(ns, "BetaR"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							betaR = Double.parseDouble(text);
						}

						// Read "<Weight Function ...>"
						// if (!(influenceDomainNode == null) &&
						// (influenceDomainNode.getLocalName().trim().equals("WeightFunction")))
						// {
						xmlElement = influenceDomainNode.getFirstChildWithName(new QName(ns, "WeightFunction"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							if (text.equalsIgnoreCase("CubicSpline")) {
								wf = new CubicSpline();
							} else if (text.equalsIgnoreCase("QuarticSpline")) {
								wf = new QuarticSpline();
							} else if (text.equalsIgnoreCase("ModifiedCubicSpline") || text.equalsIgnoreCase("CubicSplineUnity")) {
								wf = new ModifiedCubicSpline();
							} else if (text.equalsIgnoreCase("ModifiedQuarticSpline")) {
								wf = new ModifiedQuarticSpline();
							} else if (text.equalsIgnoreCase("Gauss")) {
								wf = new Gauss(betaR);
							} else if (text.equalsIgnoreCase("Bell")) {
								wf = new Bell(betaR);
							} else if (text.equalsIgnoreCase("Wendland")) {
								wf = new Wendland();
							} else if (text.equalsIgnoreCase("TruncatedGauss")) {
								wf = new TruncatedGauss(betaR);
							} else {
								throw new Exception("Invalid Weight Function");
							}
							wf.setAlpha(alphaR);
							id.setWeightFunction(wf);
						}
						((MfreeModel) model).add(id);
					}
				}
			}
		} catch (Exception e) {
			System.out.println("Error fill influence domain list");
		}

	}

	/**
	 * This method fill the material list.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	@SuppressWarnings("unchecked")
	public void fillMaterialsListFromFile(String fileName) throws Exception {
		// All the classes which will be instantiated are declared here
		Material mat;

		// ***********************************************************************************************************
		// do a xml schema validation with sax.
		// see: http://www.herongyang.com/xml/xsd_validation.html
		// or see:
		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
		// ***********************************************************************************************************
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();
			String text;

			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
			OMElement xmlElement;

			// ***TAGS FOR MATERIALS DATA INPUT***

			// Read "<MaterialList ...>"
			OMElement materialListElement = modelElement.getFirstChildWithName(new QName(ns, "MaterialList"));
			if (!(materialListElement == null)) {
				Iterator materialListIter = materialListElement.getChildElements();
				while (materialListIter.hasNext()) {
					OMElement materialNode = (OMElement) materialListIter.next();
					// read each Material
					if (!(materialNode == null) && (materialNode.getLocalName().trim().equals("Material"))) {
						mat = null;
						if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("LinearElasticIsotropic")) {
							mat = new LinearElasticIsotropic();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("PolarLinearElasticIsotropic")) {
							mat = new PolarLinearElasticIsotropic();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("StretchPolarLinearElasticIsotropic")) {
							mat = new StretchPolarLinearElasticIsotropic();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("LinearElasticOrthotropic")) {
							mat = new LinearElasticOrthotropic();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("LinearPlasticIsotropic")) {
							mat = new LinearPlasticIsotropic();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("BilinearPlasticIsotropic")) {
							mat = new BilinearPlasticIsotropic();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("ConcreteNB1")) {
							mat = new ConcreteNB1();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("ConcreteEC2")) {
							mat = new ConcreteEC2();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("ConcreteCarreira")) {
							mat = new ConcreteCarreira();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("ConcreteIzzudin2002")) {
							mat = new ConcreteIzzudin2002();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("ConcreteSun1993")) {
							mat = new ConcreteSun1993();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("VonMises")) {
							mat = new VonMises();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("PolarVonMises")) {
							mat = new PolarVonMises();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("Ozbolt")) {
							mat = new Ozbolt();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("Leukart")) {
							mat = new Leukart();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("StretchPolarMicroplaneDamage")) {
							mat = new StretchPolarMicroplaneDamage();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("PolarMicroplaneDamage")) {
							mat = new PolarMicroplaneDamage();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("FMBMBilinear")) {
							mat = new FMBMBilinear();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("FMBMCarreiraIngraffea")) {
							mat = new FMBMCarreiraIngraffea();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("FMBMCarreira")) {
							mat = new FMBMCarreira();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("FMBMCarreiraBilinear")) {
							mat = new FMBMCarreiraBilinear();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("FMBMBilinearIngraffea")) {
							mat = new FMBMBilinearIngraffea();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("FMBMBilinearCarreira")) {
							mat = new FMBMBilinearCarreira();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("FMBMTrilinear")) {
							mat = new FMBMTrilinear();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("FMBMStandardTrilinear")) {
							mat = new FMBMStandardTrilinear();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("ExponentialDamage")) {
							mat = new ExponentialDamage();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("ExponentialSoftening")) {
							mat = new ExponentialSoftening();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("ThermoForceMaterial")) {
							mat = new ThermoForceMaterial();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("PseudoRankineDamage")) {
							mat = new PseudoRankineDamage();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("ThermoForceMaterial")) {
							mat = new ThermoForceMaterial();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("MazarsDamage")) {
							mat = new MazarsDamage();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("SimoJuMaterial")) {
							mat = new SimoJuMaterial();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("LemaitreMaterial")) {
							mat = new LemaitreMaterial();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("IFIMaterial")) {
							mat = new IFIMaterial();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("JuMaterial")) {
							mat = new JuMaterial();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("MazarsMaterial")) {
							mat = new MazarsMaterial();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("MazarsLemaitreMaterial")) {
							mat = new MazarsLemaitreMaterial();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("DeVreeMaterial")) {
							mat = new DeVreeMaterial();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("LemaitreChabocheMaterial")) {
							mat = new LemaitreChabocheMaterial();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("BidissipativeMaterial")) {
							mat = new BidissipativeMaterial();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("VolumetricMaterial")) {
							mat = new VolumetricMaterial();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("VolumetricDeviatoricMaterial")) {
							mat = new VolumetricDeviatoricMaterial();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("ConcreteCohesiveCrack")) {
							mat = new ConcreteCohesiveCrack();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("ThermalMaterial")) {
							mat = new ThermalMaterial();
						} else if (materialNode.getAttributeValue(new QName(null, "class")).trim().equals("BondMaterial")) {
							mat = new BondMaterial();
						} else {
							throw new Exception("Invalid Material Class");
						}
						mat.setLabel(materialNode.getAttributeValue(new QName(null, "label")).trim());
						// read Material elements
						// Read "<Elasticity ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Elasticity"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Material.ELASTICITY, Double.parseDouble(text));
						}
						// Read "<Elasticity22 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Elasticity22"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Material.ELASTICITY22, Double.parseDouble(text));
						}
						// Read "<Elasticity33 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Elasticity33"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Material.ELASTICITY33, Double.parseDouble(text));
						}
						// Read "<Poisson ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Material.POISSON, Double.parseDouble(text));
						}
						// Read "<Poisson12 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson12"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Material.POISSON12, Double.parseDouble(text));
						}
						// Read "<Poisson13 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson13"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Material.POISSON13, Double.parseDouble(text));
						}
						// Read "<Poisson21 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson21"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Material.POISSON21, Double.parseDouble(text));
						}
						// Read "<Poisson23 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson23"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Material.POISSON23, Double.parseDouble(text));
						}
						// Read "<Poisson31 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson31"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Material.POISSON31, Double.parseDouble(text));
						}
						// Read "<Poisson32 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson32"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Material.POISSON32, Double.parseDouble(text));
						}
						// Read "<ThermalCoeff ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ThermalCoeff"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Material.THERMAL_COEFF, Double.parseDouble(text));
						}
						// Read "<Density ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Density"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Material.DENSITY, Double.parseDouble(text));
						}
						// Read "<DampingFactor ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "DampingFactor"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Material.DAMPING_FACTOR, Double.parseDouble(text));
						}
						// Read "<Ec0 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ec0"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Concrete.E_C0, Double.parseDouble(text));
						}
						// Read "<Ecm ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ecm"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Concrete.E_CM, Double.parseDouble(text));
						}
						// Read "<Fcm ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Fcm"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Concrete.F_CM, Double.parseDouble(text));
						}
						// Read "<Dc1 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Dc1"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Concrete.D_C1, Double.parseDouble(text));
						}
						// Read "<Dcu ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Dcu"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Concrete.D_CU, Double.parseDouble(text));
						}
						// Read "<ShearModulus ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ShearModulus"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Material.SHEAR_MODULUS, Double.parseDouble(text));
						}
						// Read "<ShearModulus ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ShearModulus13"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Material.SHEAR_MODULUS13, Double.parseDouble(text));
						}
						// Read "<ShearModulus ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ShearModulus23"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Material.SHEAR_MODULUS23, Double.parseDouble(text));
						}
						// Read "<ShearFactor ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ShearFactor"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Material.SHEAR_FACTOR, Double.parseDouble(text));
						}
						// Read "<Yielding ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Yielding"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Steel.YIELDING, Double.parseDouble(text));
						}

						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Yielding"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ElastoPlasticMaterial.YIELDING, Double.parseDouble(text));
						}

						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Yielding"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicromorphicMaterial.YIELDING, Double.parseDouble(text));
						}

						// Read "<HardeningModulus ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "HardeningModulus"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS, Double.parseDouble(text));
						}

						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "HardeningModulus"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicromorphicMaterial.HARDENING_MODULUS, Double.parseDouble(text));
						}
						// Read "<Fck ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Fck"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Concrete.F_CK, Double.parseDouble(text));
						}
						// Read "<Fc ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Fc"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Concrete.F_C, Double.parseDouble(text));
						}
						// Read "<Ft ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ft"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Concrete.F_T, Double.parseDouble(text));
						}

						// Read "<Ftr1 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ftr1"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Concrete.F_T_R1, Double.parseDouble(text));
						}
						// Read "<Ftr3 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ftr3"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Concrete.F_T_R3, Double.parseDouble(text));
						}
						// Read "<lcs ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "lcs"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Concrete.L_C_S, Double.parseDouble(text));
						}

						// Read "<alpha ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "alpha"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(FractureMechanicsBasedMaterials.ALPHA, Double.parseDouble(text));
						}
						// Read "<sp1 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "sp1"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(FractureMechanicsBasedMaterials.SP1, Double.parseDouble(text));
						}
						// Read "<sp2 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "sp2"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(FractureMechanicsBasedMaterials.SP2, Double.parseDouble(text));
						}

						// Read "<ec ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ec"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Concrete.E_C, Double.parseDouble(text));
						}
						// Read "<et ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "et"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Concrete.E_T, Double.parseDouble(text));
						}

						// Read "<E0 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "E0"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Concrete.E0, Double.parseDouble(text));
						}
						// Read "<Es ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Es"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Concrete.E_S, Double.parseDouble(text));
						}
						// Read "<SurfaceShape ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "SurfaceShape"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(PseudoRankineDamage.SURFACE_SHAPE, Double.parseDouble(text));
						}
						// Read "<gf ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "gf"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Concrete.GF, Double.parseDouble(text));
						}
						// Read "<beta ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BETA"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(Concrete.BETA, Double.parseDouble(text));
						}
						// Read "<Alpha ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Alpha"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicromorphicMaterial.ALPHA, Double.parseDouble(text));
						}
						// Read "<Eta ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Eta"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicromorphicMaterial.ETA, Double.parseDouble(text));
						}
						// Read "<LengthBending ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LengthBending"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicromorphicMaterial.LENGTH_BENDING, Double.parseDouble(text));
						}
						// Read "<LengthTorsion ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LengthTorsion"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicromorphicMaterial.LENGTH_TORSION, Double.parseDouble(text));
						}
						// Read "<a1 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "a1"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicroplaneMaterial.A1, Double.parseDouble(text));
						}
						// Read "<p1 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "p1"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicroplaneMaterial.P1, Double.parseDouble(text));
						}
						// Read "<a ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "a"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicroplaneMaterial.A, Double.parseDouble(text));
						}
						// Read "<b ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "b"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicroplaneMaterial.B, Double.parseDouble(text));
						}
						// Read "<p ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "p"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicroplaneMaterial.P, Double.parseDouble(text));
						}
						// Read "<q ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "q"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicroplaneMaterial.Q, Double.parseDouble(text));
						}
						// Read "<a2 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "a2"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicroplaneMaterial.A2, Double.parseDouble(text));
						}
						// Read "<p2 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "p2"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicroplaneMaterial.P2, Double.parseDouble(text));
						}
						// Read "<a3 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "a3"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicroplaneMaterial.A3, Double.parseDouble(text));
						}
						// Read "<p3 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "p3"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicroplaneMaterial.P3, Double.parseDouble(text));
						}
						// Read "<etaO ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "etaO"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicroplaneMaterial.ETAO, Double.parseDouble(text));
						}
						// Read "<ka ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ka"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicroplaneMaterial.KA, Double.parseDouble(text));
						}
						// Read "<a3O ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "a30"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicroplaneMaterial.A30, Double.parseDouble(text));
						}
						// Read "<alfa ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Alfa"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicroplaneMaterial.ALFA, Double.parseDouble(text));
						}
						// Read "<beta ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Beta"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicroplaneMaterial.BETA, Double.parseDouble(text));
						}
						// Read "<k0 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "K0"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicroplaneMaterial.KO, Double.parseDouble(text));
						}
						// Read "<ratio ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ratio"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicroplaneMaterial.RATIO, Double.parseDouble(text));
						}
						// Read "<C ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "C"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicromorphicMaterial.C, Double.parseDouble(text));
						}
						// Read "<H ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "H"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicromorphicMaterial.H, Double.parseDouble(text));
						}
						// Read "<LengthTension ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LengthTension"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(MicromorphicMaterial.LENGTH_TENSION, Double.parseDouble(text));
						}
						// Read "<AlfaStrainMic ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "AlfaStrainMic"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN, Double.parseDouble(text));
						}
						// Read "<AlfaCurvature ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "AlfaCurvature"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(StretchPolarMicroplaneDamage.ALFA_CURVATURE, Double.parseDouble(text));
						}
						// Read "<AlfaMicroexpansionGrad ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "AlfaMicroexpansionGrad"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_GRAD, Double.parseDouble(text));
						}
						// Read "<BetaStrainMic ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BetaStrainMic"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN, Double.parseDouble(text));
						}
						// Read "<BetaCurvature ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BetaCurvature"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(StretchPolarMicroplaneDamage.BETA_CURVATURE, Double.parseDouble(text));
						}
						// Read "<BetaMicroexpansionGrad ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BetaMicroexpansionGrad"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_GRAD, Double.parseDouble(text));
						}
						// Read "<k0StrainMic ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "k0StrainMic"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN, Double.parseDouble(text));
						}
						// Read "<k0Curvature ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "k0Curvature"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE, Double.parseDouble(text));
						}
						// Read "<k0MicroexpansionGrad ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "k0MicroexpansionGrad"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD, Double.parseDouble(text));
						}
						// Read "<AlfaStrain ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "AlfaStrain"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(PolarMicroplaneDamage.ALFA_STRAIN, Double.parseDouble(text));
						}
						// Read "<AlfaCurvature ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "AlfaCurvature"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(PolarMicroplaneDamage.ALFA_CURVATURE, Double.parseDouble(text));
						}
						// Read "<BetaStrain ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BetaStrain"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(PolarMicroplaneDamage.BETA_STRAIN, Double.parseDouble(text));
						}
						// Read "<BetaCurvature ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BetaCurvature"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(PolarMicroplaneDamage.BETA_CURVATURE, Double.parseDouble(text));
						}
						// Read "<k0Strain ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "k0Strain"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(PolarMicroplaneDamage.KO_STRAIN, Double.parseDouble(text));
						}
						// Read "<k0Curvature ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "k0Curvature"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(PolarMicroplaneDamage.KO_CURVATURE, Double.parseDouble(text));
						}
						// Read "<LC ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LC"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(FractureMechanicsBasedMaterials.H, Double.parseDouble(text));
						}

						// Read "<Bth ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Bth"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(FractureMechanicsBasedMaterials.BTH, Double.parseDouble(text));
						}

						// Read "<KAPPA_0 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KAPPA_0"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ExponentialDamage.KAPPA_0, Double.parseDouble(text));
						}

						// Read "<KAPPA_F ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KAPPA_F"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ExponentialSoftening.KAPPA_F, Double.parseDouble(text));
						}

						// Read "<KAPPA_0_T ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KAPPA_0_T"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ExponentialDamage.KAPPA_0_T, Double.parseDouble(text));
						}

						// Read "<KAPPA_0_C ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KAPPA_0_C"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ExponentialDamage.KAPPA_0_C, Double.parseDouble(text));
						}

						// Read "<KAPPA_0_D ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KAPPA_0_D"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ExponentialDamage.KAPPA_0_D, Double.parseDouble(text));
						}

						// Read "<Kr ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Kr"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(DeVreeMaterial.K_R, Double.parseDouble(text));
						}

						// Read "<E2 ...>"
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "E2"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(FractureMechanicsBasedMaterials.E2, Double.parseDouble(text));
						}

						// Read "<Kc ...>" used in materials FMBMCarreira
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KC"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(FractureMechanicsBasedMaterials.KC, Double.parseDouble(text));
						}

						// Read "<Kt ...>" used in materials FMBMCarreira
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KT"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(FractureMechanicsBasedMaterials.KT, Double.parseDouble(text));
						}

						// Read "<Betha ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Betha"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ExponentialDamage.BETHA, Double.parseDouble(text));
						}

						// Read "<Betha_T ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Betha_T"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ExponentialDamage.BETHA_T, Double.parseDouble(text));
						}

						// Read "<Betha_C ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Betha_C"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ExponentialDamage.BETHA_C, Double.parseDouble(text));
						}

						// Read "<Betha_D ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Betha_D"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ExponentialDamage.BETHA_D, Double.parseDouble(text));
						}

						// Read "<Aph ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Aph"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ExponentialDamage.ALPHA, Double.parseDouble(text));
						}

						// Read "<Aph_T ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Aph_T"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ExponentialDamage.ALPHA_T, Double.parseDouble(text));
						}

						// Read "<Aph_C ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Aph_C"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ExponentialDamage.ALPHA_C, Double.parseDouble(text));
						}

						// Read "<Aph_D ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Aph_D"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ExponentialDamage.ALPHA_D, Double.parseDouble(text));
						}

						// Read "<KAPPA_0 ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KAPPA_0"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ExponentialDamage.KAPPA_0, Double.parseDouble(text));
						}

						// Read "<KAPPA_F ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KAPPA_F"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ExponentialSoftening.KAPPA_F, Double.parseDouble(text));
						}

						// Read "<at ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "at"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(BidissipativeMaterial.A_T, Double.parseDouble(text));
						}
						// Read "<bt ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "bt"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(BidissipativeMaterial.B_T, Double.parseDouble(text));
						}
						// Read "<kat ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "kat"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(BidissipativeMaterial.KA_T, Double.parseDouble(text));
						}

						// Read "<ac ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ac"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(BidissipativeMaterial.A_C, Double.parseDouble(text));
						}
						// Read "<bc ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "bc"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(BidissipativeMaterial.B_C, Double.parseDouble(text));
						}
						// Read "<kac ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "kac"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(BidissipativeMaterial.KA_C, Double.parseDouble(text));
						}
						// Read "<ft0 ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ft0"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(BidissipativeMaterial.F_T_0, Double.parseDouble(text));
						}
						// Read "<fc0 ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "fc0"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(BidissipativeMaterial.F_C_0, Double.parseDouble(text));
						}
						// Read "<fte ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "fte"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(BidissipativeMaterial.F_T_E, Double.parseDouble(text));
						}
						// Read "<fce ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "fce"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(BidissipativeMaterial.F_C_E, Double.parseDouble(text));
						}
						// Read "<Dt0 ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Dt0"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(BidissipativeMaterial.D_T_0, Double.parseDouble(text));
						}
						// Read "<Dc0 ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Dc0"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(BidissipativeMaterial.D_C_0, Double.parseDouble(text));
						}
						// Read "<ct ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ct"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(BidissipativeMaterial.C_T, Double.parseDouble(text));
						}
						// Read "<cc ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "cc"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(BidissipativeMaterial.C_C, Double.parseDouble(text));
						}
						// Read "<btht ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "btht"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(BidissipativeMaterial.BTH_T, Double.parseDouble(text));
						}
						// Read "<bthc ...>" used in materials DamageMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "bthc"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(BidissipativeMaterial.BTH_C, Double.parseDouble(text));
						}
						// Read "<R>" used in LemaitreMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "CONSTANT_R"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(LemaitreMaterial.CONSTANT_R, Double.parseDouble(text));
						}
						// Read "<S>" used in LemaitreMaterial
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "CONSTANT_S"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(LemaitreMaterial.CONSTANT_S, Double.parseDouble(text));
						}

						// Read "<ThermoForceDamageLaw ...>" used in materials
						// DamageLaw
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ThermoForceDamageLaw"));
						if (!(xmlElement == null)) {
							DamageLaw dl = this.getDamageLaw(ns, xmlElement);
							fillDamageLaw(ns, xmlElement, mat, dl);
							((ThermoForceMaterial) mat).setDamageLaw(dl);
						}

						// Read "<IFIDamageLaw ...>" used in materials
						// DamageLaw
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "IFIDamageLaw"));
						if (!(xmlElement == null)) {
							DamageLaw dl = this.getDamageLaw(ns, xmlElement);
							fillDamageLaw(ns, xmlElement, mat, dl);
							((IFIMaterial) mat).setDamageLaw(dl);
						}
						
						// Read "<SimoJuDamageLaw ...>" used in materials
						// DamageLaw
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "SimoJuDamageLaw"));
						if (!(xmlElement == null)) {
							DamageLaw dl = this.getDamageLaw(ns, xmlElement);
							fillDamageLaw(ns, xmlElement, mat, dl);
							((SimoJuMaterial) mat).setDamageLaw(dl);
						}

						// Read "<JuDamageLaw ...>" used in materials DamageLaw
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "JuDamageLaw"));
						if (!(xmlElement == null)) {
							DamageLaw dl = this.getDamageLaw(ns, xmlElement);
							fillDamageLaw(ns, xmlElement, mat, dl);
							((JuMaterial) mat).setDamageLaw(dl);
						}

						// Read "<MazarsDamageLaw ...>" used in materials
						// DamageLaw
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "MazarsDamageLaw"));
						if (!(xmlElement == null)) {
							DamageLaw dl = this.getDamageLaw(ns, xmlElement);
							fillDamageLaw(ns, xmlElement, mat, dl);
							((MazarsMaterial) mat).setDamageLaw(dl);
						}

						// Read "<MazarsLemaitreDamageLaw ...>" used in
						// materials DamageLaw
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "MazarsLemaitreDamageLaw"));
						if (!(xmlElement == null)) {
							DamageLaw dl = this.getDamageLaw(ns, xmlElement);
							fillDamageLaw(ns, xmlElement, mat, dl);
							((MazarsLemaitreMaterial) mat).setDamageLaw(dl);
						}

						// Read "<DeVreeDamageLaw ...>" used in materials
						// DamageLaw
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "DeVreeDamageLaw"));
						if (!(xmlElement == null)) {
							DamageLaw dl = this.getDamageLaw(ns, xmlElement);
							fillDamageLaw(ns, xmlElement, mat, dl);
							((DeVreeMaterial) mat).setDamageLaw(dl);
						}

						// Read "<LemaitreDamageLaw ...>" used in materials
						// DamageLaw
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LemaitreChabocheDamageLaw"));
						if (!(xmlElement == null)) {
							DamageLaw dl = this.getDamageLaw(ns, xmlElement);
							fillDamageLaw(ns, xmlElement, mat, dl);
							((LemaitreChabocheMaterial) mat).setDamageLaw(dl);
						}

						// Read "<VolumetricTensionEvolution ...>" used in
						// materials DamageLaw
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "VolumetricTensionEvolution"));
						if (!(xmlElement == null)) {
							DamageLaw dl = this.getDamageLaw(ns, xmlElement);
							fillDamageLaw(ns, xmlElement, mat, dl);
							((VolumetricMaterial) mat).setVolumetricTensionLaw(dl);
						}

						// Read "<VolumetricCompressionEvolution ...>" used in
						// materials DamageLaw
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "VolumetricCompressionEvolution"));
						if (!(xmlElement == null)) {
							DamageLaw dl = this.getDamageLaw(ns, xmlElement);
							fillDamageLaw(ns, xmlElement, mat, dl);
							((VolumetricMaterial) mat).setVolumetricCompressionLaw(dl);
						}

						// Read "<DeviatoricEvolution ...>" used in materials
						// DamageLaw
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "DeviatoricEvolution"));
						if (!(xmlElement == null)) {
							DamageLaw dl = this.getDamageLaw(ns, xmlElement);
							fillDamageLaw(ns, xmlElement, mat, dl);
							((VolumetricDeviatoricMaterial) mat).setDeviatoricLaw(dl);
						}

						// Read "<BondLaw ...>" used in materials
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BondLawX"));
						if (!(xmlElement == null)) {
							BondLaw bl =  this.getBondLaw(ns, xmlElement);
							fillBondLaw(ns, xmlElement, mat, bl);
							((BondMaterial) mat).setLawX(bl);
						}
						
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BondLawY"));
						if (!(xmlElement == null)) {
							BondLaw bl =  this.getBondLaw(ns, xmlElement);
							fillBondLaw(ns, xmlElement, mat, bl);
							((BondMaterial) mat).setLawY(bl);
						}
						
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BondLawZ"));
						if (!(xmlElement == null)) {
							BondLaw bl =  this.getBondLaw(ns, xmlElement);
							fillBondLaw(ns, xmlElement, mat, bl);
							((BondMaterial) mat).setLawZ(bl);
						}
						
						// Read "<FractureEnergy ...>" used in materials
						// ConcreteCohesiveCrack
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "FractureEnergy"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY, Double.parseDouble(text));
						}

						// Read "<TensileStrength ...>" used in materials
						// ConcreteCohesiveCrack
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "TensileStrength"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH, Double.parseDouble(text));
						}

						// Read "<InitialCrackShearStiffness ...>" used in
						// materials
						// ConcreteCohesiveCrack
						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "InitialCrackShearStiffness"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ConcreteCohesiveCrack.INITIAL_CRACK_SHEAR_STIFFNESS, Double.parseDouble(text));
						}

						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Conductivity"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ThermalMaterial.CONDUCTIVITY, Double.parseDouble(text));
						}

						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "SpecificHeat"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ThermalMaterial.SPECIFC_HEAT, Double.parseDouble(text));
						}

						xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Emissivity"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							mat.setMaterialValues(ThermalMaterial.EMISSIVITY, Double.parseDouble(text));
						}

						model.add(mat);
					} // end of read each Material
				} // end of while (materialListIter.hasNext())
			} // end of MaterialListElement
		} catch (Exception e) {
			System.out.println("Erro fill material");
		}

	}

	/**
	 * @param xmlElement oemelement.
	 * @return damage law.
	 */
	private DamageLaw getDamageLaw(String ns, OMElement xmlElement) {
		DamageLaw dl = null;
		if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawExponential")) {
			dl = new DamageLawExponential();
		} else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawContinuumPolynomial")) {
			dl = new DamageLawContinuumPolynomial();
		} else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawPolynomial")) {
			dl = new DamageLawPolynomial();
		} else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawLinear")) {
			dl = new DamageLawLinear();
		} else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawBiLinear")) {
			dl = new DamageLawBiLinear();
		}
		return dl;
	}

	/**
	 * @param xmlElement oemelement.
	 * @return damage law.
	 */
	private BondLaw getBondLaw(String ns, OMElement xmlElement) {
		BondLaw bl = null;
		if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("BondCEB90")) {
			bl = new BondCEB90();
		} 
		return bl;
	}
	
	/**
	 * @param ns nama space.
	 * @param xmlElement oemelemet
	 * @param mat material.
	 * @param dl damage law.
	 */
	private void fillDamageLaw(String ns, OMElement xmlElement, Material mat, DamageLaw dl) {
		// Exponential variables to fill
		OMElement dmlXMLElement = xmlElement.getFirstChildWithName(new QName(ns, "DamageLawVariables"));
		;
		OMElement internalXMLElement;
		String text;
		if (dl instanceof DamageLawExponential) {
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "ALPHA"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				((DamageLawExponential) dl).setAlpha(Double.parseDouble(text));
			}
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "BETHA"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				((DamageLawExponential) dl).setBetha(Double.parseDouble(text));
			}
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "KAPPA"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				double kappa0 = Double.parseDouble(text);
				((DamageLawExponential) dl).setKappa(kappa0);
				dl.setKappa0(kappa0);
			}
		} else if (dl instanceof DamageLawContinuumPolynomial) {
			// Polynomial variables to fill
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "TLim"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				((DamageLawContinuumPolynomial) dl).setTLim(Double.parseDouble(text));
			}
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "DLim"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				double dlim = Double.parseDouble(text);
				((DamageLawContinuumPolynomial) dl).setDLim(dlim);
				dl.setKappa0(dlim);
			}
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "Eeq"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				((DamageLawContinuumPolynomial) dl).setEeq(Double.parseDouble(text));
			}
		} else if (dl instanceof DamageLawPolynomial) {
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "ALPHA"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				((DamageLawPolynomial) dl).setAlpha(Double.parseDouble(text));
			}
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "BETHA"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				((DamageLawPolynomial) dl).setBetha(Double.parseDouble(text));
			}
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "KAPPA"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				double kappa0 = Double.parseDouble(text);
				((DamageLawPolynomial) dl).setKappa(kappa0);
				dl.setKappa0(kappa0);
			}
		} else if (dl instanceof DamageLawLinear) {
			// Linear variables to fill
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "KdlF"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				((DamageLawLinear) dl).setKf(Double.parseDouble(text));
			}
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "Kdl0"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				double dlim = Double.parseDouble(text);
				((DamageLawLinear) dl).setK0(dlim);
				dl.setKappa0(dlim);
			}
		} else if (dl instanceof DamageLawBiLinear) {
			// Linear variables to fill
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "Kdbl0"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				double dlim = Double.parseDouble(text);
				((DamageLawBiLinear) dl).setK0(dlim);
				dl.setKappa0(dlim);
			}
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "KdblCR"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				((DamageLawBiLinear) dl).setKcr(Double.parseDouble(text));
			}
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "KdblU"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				((DamageLawBiLinear) dl).setKu(Double.parseDouble(text));
			}
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "Fdbl0"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				double f0 = Double.parseDouble(text);
				((DamageLawBiLinear) dl).setF0(f0);
			}
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "FdblCR"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				double fcr = Double.parseDouble(text);
				((DamageLawBiLinear) dl).setFcr(fcr);
			}
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "FdblU"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				double fu = Double.parseDouble(text);
				((DamageLawBiLinear) dl).setFu(fu);
			}
		} else {

		}

		internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "DamageThreshold"));
		if (!(internalXMLElement == null)) {
			text = internalXMLElement.getText().trim();
			dl.setDamageThreshold(Double.parseDouble(text));
		}

	}

	/**
	 * @param ns nama space.
	 * @param xmlElement oemelemet
	 * @param mat material.
	 * @param bl damage law.
	 */
	private void fillBondLaw(String ns, OMElement xmlElement, Material mat, BondLaw bl) {
		// Exponential variables to fill
		OMElement dmlXMLElement = xmlElement.getFirstChildWithName(new QName(ns, "BondLawVariables"));

		OMElement internalXMLElement;
		String text;
		if (bl instanceof BondCEB90) {
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "s1"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				((BondCEB90) bl).setS1(Double.parseDouble(text));
			}
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "s2"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				((BondCEB90) bl).setS2(Double.parseDouble(text));
			}
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "s3"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				((BondCEB90) bl).setS3(Double.parseDouble(text));
			}
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "TauMax"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				((BondCEB90) bl).setTmax(Double.parseDouble(text));
			}
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "TauF"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				((BondCEB90) bl).setTf(Double.parseDouble(text));
			}
			internalXMLElement = dmlXMLElement.getFirstChildWithName(new QName(ns, "BOND_ALPHA"));
			if (!(internalXMLElement == null)) {
				text = internalXMLElement.getText().trim();
				((BondCEB90) bl).setAlfa(Double.parseDouble(text));
			}
		} 

	}
	
	/**
	 * This method fill the cross sections list.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	@SuppressWarnings("unchecked")
	public void fillCrossSetionsListFromFile(String fileName) throws Exception {
		// All the classes which will be instantiated are declared here
		ContinuousPointModel cpm;

		MaterialPoint degenerationPoint;

		Degeneration dg;

		ConstitutiveModel cm;

		IVolume area;

		// ***********************************************************************************************************
		// do a xml schema validation with sax.
		// see: http://www.herongyang.com/xml/xsd_validation.html
		// or see:
		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
		// ***********************************************************************************************************
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();
			String text;

			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
			OMElement xmlElement;

			// ***TAGS FOR CROSSSECTIONS DATA INPUT***

			// Read "<DegenerationList ...>"
			OMElement degenerationListElement = modelElement.getFirstChildWithName(new QName(ns, "DegenerationList"));
			if (!(degenerationListElement == null)) {
				Iterator degenerationListIter = degenerationListElement.getChildElements();
				while (degenerationListIter.hasNext()) {
					OMElement degenerationNode = (OMElement) degenerationListIter.next();
					// read each Degeneration
					if (!(degenerationNode == null) && (degenerationNode.getLocalName().trim().equals("Degeneration"))) {
						if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("PrescribedDegeneration")) {
							PrescribedDegeneration pdg = new PrescribedDegeneration();
							dg = pdg;
						} else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationOzbolt")) {
							MicroplaneDegenerationOzbolt mdg = new MicroplaneDegenerationOzbolt();
							dg = mdg;
						} else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationLeukartVree")) {
							MicroplaneDegenerationLeukart mdg = new MicroplaneDegenerationLeukartVree();
							dg = mdg;
						} else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationLeukartSimo")) {
							MicroplaneDegenerationLeukart mdg = new MicroplaneDegenerationLeukartSimo();
							dg = mdg;
						} else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationMicrostretchVree")) {
							MicroplaneDegenerationMicrostretch mdg = new MicroplaneDegenerationMicrostretchVree();
							dg = mdg;
						} else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationMicrostretchSimo")) {
							MicroplaneDegenerationMicrostretch mdg = new MicroplaneDegenerationMicrostretchSimo();
							dg = mdg;
						} else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationMicropolarVree")) {
							MicroplaneDegenerationMicropolar mdg = new MicroplaneDegenerationMicropolarVree();
							dg = mdg;
						} else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationMicropolarSimo")) {
							MicroplaneDegenerationMicropolar mdg = new MicroplaneDegenerationMicropolarSimo();
							dg = mdg;
						} else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("CrossSection")) {
							CrossSection csdg = new CrossSection();
							dg = csdg;
						} else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("Thickness")) {
							Thickness csdg = new Thickness();
							dg = csdg;
						} else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("XFEMPrescribedDegeneration")) {
							PrescribedDegeneration XFEMpdg = new XFEMPrescribedDegeneration();
							dg = XFEMpdg;
						} else {
							throw new Exception("Invalid Degeneration Class");
						}

						dg.setOriginalLabel(degenerationNode.getAttributeValue(new QName(null, "label")).trim());

						dg.setLabel(degenerationNode.getAttributeValue(new QName(null, "label")).trim());

						// Read all the "<DegenerationPoint ...>"
						Iterator degenerationPointListIter = degenerationNode.getChildElements();
						while (degenerationPointListIter.hasNext()) {
							OMElement dpElement = (OMElement) degenerationPointListIter.next();
							// read each Degeneration Point
							if (!(dpElement == null) && (dpElement.getLocalName().trim().equals("DegenerationPoint"))) {
								text = dpElement.getText().trim();
								degenerationPoint = new MaterialPoint();
								degenerationPoint.setLabel("MP-" + dpElement.getAttributeValue(new QName(null, "label")).trim());
								StringTokenizer stk = new StringTokenizer(dpElement.getAttributeValue(new QName(null, "SectionCoord")).trim(), " ");
								degenerationPoint.setPoint(Double.parseDouble(stk.nextToken()), Double.parseDouble(stk.nextToken()));
								// Read "<PointConstitutiveModel ...>"
								xmlElement = dpElement.getFirstChildWithName(new QName(ns, "PointConstitutiveModel"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									if (text.equals("LinearElasticConstModel")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new LinearElasticConstModel();
											model.add(cm);
										}
									} else if (text.equals("OnePointConstModel")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new OnePointConstModel();
											model.add(cm);
										}
									} else if (text.equals("SLFOCM_SpaceFrame")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new UCMSingleLoadingFunction();
											((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_SpaceFrame");
											UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("SLFOCM_SpaceFrame");
											((UnifiedConstitutiveModel) cm).setFilter(filter);
											model.add(cm);
										}
									} else if (text.equals("SLFOCM_Kirchhoff_Plate_SIDamage_Mazars")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new UCMSingleLoadingFunction();
											((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_Kirchhoff_Plate_SIDamage_Mazars");
											UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("SLFOCM_Kirchhoff_Plate_SIDamage_Mazars");
											((UnifiedConstitutiveModel) cm).setFilter(filter);
											model.add(cm);
										}
									} else if (text.equals("SLFICM_ReissnerMindlin_Plate_SIDamage_Mazars")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new UCMSingleLoadingFunction();
											((UnifiedConstitutiveModel) cm).setLabel("SLFICM_ReissnerMindlin_Plate_SIDamage_Mazars");
											UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("SLFICM_ReissnerMindlin_Plate_SIDamage_Mazars");
											((UnifiedConstitutiveModel) cm).setFilter(filter);
											model.add(cm);
										}
									} else if (text.equals("MLFOCM_SCM_FD_KirchhoffPlate")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new UCMMultipleLoadingFunction();
											((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_FD_KirchhoffPlate");
											UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("MLFOCM_SCM_FD_KirchhoffPlate");
											((UnifiedConstitutiveModel) cm).setFilter(filter);
											model.add(cm);
										}
									} else if (text.equals("MLFOCM_SCM_FD_ReissnerMindlinPlate")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new UCMMultipleLoadingFunction();
											((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_FD_ReissnerMindlinPlate");
											UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("MLFOCM_SCM_FD_ReissnerMindlinPlate");
											((UnifiedConstitutiveModel) cm).setFilter(filter);
											model.add(cm);
										}
									} else if (text.equals("MLFICM_Volumetric_Damage_KirchhoffPlate")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new UCMMultipleLoadingFunction();
											((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_Volumetric_Damage_KirchhoffPlate");
											UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("MLFOCM_Volumetric_Damage_KirchhoffPlate");
											((UnifiedConstitutiveModel) cm).setFilter(filter);
											model.add(cm);
										}
									} else if (text.equals("VonMisesConstModel")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new VonMisesConstModel();
											model.add(cm);
										}
									} else if (text.equals("MicroplaneConstModelOzbolt")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new MicroplaneConstModelOzbolt();
											model.add(cm);
										}
									} else if (text.equals("MicroplaneConstModelLeukartVree")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new MicroplaneConstModelLeukartVree();
											model.add(cm);
										}
									} else if (text.equals("MicroplaneConstModelLeukartSimo")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new MicroplaneConstModelLeukartSimo();
											model.add(cm);
										}
									} else if (text.equals("MicroplaneConstModelMicrostretchVree")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new MicroplaneConstModelMicrostretchVree();
											model.add(cm);
										}
									} else if (text.equals("MicroplaneConstModelMicrostretchSimo")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new MicroplaneConstModelMicrostretchSimo();
											model.add(cm);
										}
									} else if (text.equals("MicroplaneConstModelMicropolarVree")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new MicroplaneConstModelMicropolarVree();
											model.add(cm);
										}
									} else if (text.equals("MicroplaneConstModelMicropolarSimo")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new MicroplaneConstModelMicropolarSimo();
											model.add(cm);
										}
									} else if (text.equals("SCFDTangentEquilibrium")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new SCFDTangentEquilibrium();
											model.add(cm);
										}
									} else if (text.equals("SCFDSecantEquilibrium")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new SCFDSecantEquilibrium();
											model.add(cm);
										}
									} else if (text.equals("SCRDTangentEquilibrium")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new SCRDTangentEquilibrium();
											model.add(cm);
										}
									} else if (text.equals("SCRDSecantEquilibrium")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new SCRDSecantEquilibrium();
											model.add(cm);
										}
									} else if (text.equals("SORotationalDamage")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new SORotationalDamage();
											MazarsEquivalenteStrain eqv = new MazarsEquivalenteStrain();
											((SORotationalDamage) cm).setEquivalentStrain(eqv);
											model.add(cm);
										}
									} else if (text.equals("SOFixedDamage")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new SOFixedDamage();
											MazarsEquivalenteStrain eqv = new MazarsEquivalenteStrain();
											((SOFixedDamage) cm).setEquivalentStrain(eqv);
											model.add(cm);
										}
									} else if (text.equals("SIDamage")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new SIDamage();
											MazarsEquivalenteStrain eqv = new MazarsEquivalenteStrain();
											((SIDamage) cm).setEquivalentStrain(eqv);
											model.add(cm);
										}
									} else if (text.equals("SLFICM_Mazars")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new UCMSingleLoadingFunction();
											((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Mazars");
											UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("SLFICM_Mazars");
											((UnifiedConstitutiveModel) cm).setFilter(filter);
											model.add(cm);
										}
									}
									// else if
									// (text.equals("SLFICM_SIDamage_DeVree")) {
									// if (model.getConstitutiveModel(text) ==
									// null) {
									// cm = new UCMSingleLoadingFunction();
									// ((UnifiedConstitutiveModel)
									// cm).setLabel("SLFICM_SIDamage_DeVree");
									// UnifiedConstitutiveModelFilter filter =
									// ((UnifiedConstitutiveModel)
									// cm).createFilter("SLFICM_SIDamage_DeVree");
									// ((UnifiedConstitutiveModel)
									// cm).setFilter(filter);
									// model.add(cm);
									// }
									// }
									else if (text.equals("SLFICM_SIDamage_LemaitreChaboche")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new UCMSingleLoadingFunction();
											((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_LemaitreChaboche");
											UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("SLFICM_SIDamage_LemaitreChaboche");
											((UnifiedConstitutiveModel) cm).setFilter(filter);
											model.add(cm);
										}
									} else if (text.equals("SLFICM_MazarsLemaitre")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new UCMSingleLoadingFunction();
											((UnifiedConstitutiveModel) cm).setLabel("SLFICM_MazarsLemaitre");
											UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("SLFICM_MazarsLemaitre");
											((UnifiedConstitutiveModel) cm).setFilter(filter);
											model.add(cm);
										}
									} else if (text.equals("SLFICM_SimoJu")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new UCMSingleLoadingFunction();
											((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SimoJu");
											UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("SLFICM_SimoJu");
											((UnifiedConstitutiveModel) cm).setFilter(filter);
											model.add(cm);
										}
									} else if (text.equals("SLFICM_Ju")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new UCMSingleLoadingFunction();
											((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Ju");
											UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("SLFICM_Ju");
											((UnifiedConstitutiveModel) cm).setFilter(filter);
											model.add(cm);
										}
									} else if (text.equals("SLFICM_SIDamage_Mazars")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new UCMSingleLoadingFunction();
											((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_Mazars");
											UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("SLFICM_SIDamage_Mazars");
											((UnifiedConstitutiveModel) cm).setFilter(filter);
											model.add(cm);
										}
									} else if (text.equals("SLFOCM_SODamage_DeBorst")) {
										if (model.getConstitutiveModel(text) == null) {
											String cmLabel = "SLFOCM_SODamage_DeBorst" + "_" + model.getGlobalAnalysisModel().getLabel();
											cm = new UCMSingleLoadingFunction();
											((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_SODamage_DeBorst");
											UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter(cmLabel);
											((UnifiedConstitutiveModel) cm).setFilter(filter);
											model.add(cm);
										}
									} else if (text.equals("SLFOCM_Plasticity_VonMises")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new UCMSingleLoadingFunction();
											((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_Plasticity_VonMises");
											UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("SLFOCM_Plasticity_VonMises");
											((UnifiedConstitutiveModel) cm).setFilter(filter);
											model.add(cm);
										}
									}

									else if (text.equals("MLFOCM_Themodynamical_Force_Damage")) {
										if (model.getConstitutiveModel(text) == null) {
											String cmLabel = "MLFOCM_Themodynamical_Force_Damage" + "_" + model.getGlobalAnalysisModel().getLabel();
											cm = new UCMMultipleLoadingFunction();
											((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_Themodynamical_Force_Damage");
											UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter(cmLabel);
											((UnifiedConstitutiveModel) cm).setFilter(filter);
											model.add(cm);
										}
										// if (model.getConstitutiveModel(text)
										// == null) {
										// String cmLabel =
										// "MLFOCM_Themodynamical_Force_Damage";
										// cm = new
										// UCMMultipleLoadingFunction();
										// ((UnifiedConstitutiveModel)
										// cm).setLabel("MLFOCM_Themodynamical_Force_Damage");
										// UnifiedConstitutiveModelFilter filter
										// = ((UnifiedConstitutiveModel)
										// cm).createFilter(cmLabel);
										// ((UnifiedConstitutiveModel)
										// cm).setFilter(filter);
										// model.add(cm);
										// }
									}

									else if (text.equals("SLFOCM_PseudoRankine")) {
										if (model.getConstitutiveModel(text) == null) {
											String cmLabel = "SLFOCM_PseudoRankine" + "_" + model.getGlobalAnalysisModel().getLabel();
											cm = new UCMSingleLoadingFunction();
											((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_PseudoRankine");
											UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter(cmLabel);
											((UnifiedConstitutiveModel) cm).setFilter(filter);
											model.add(cm);
										}
									} else if (text.equals("MLFICM_BD_DamageModel")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new UCMMLFBiDissipativeModel();
											((UnifiedConstitutiveModel) cm).setLabel("MLFICM_BD_DamageModel");
											UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("MLFICM_BD_DamageModel");
											((UnifiedConstitutiveModel) cm).setFilter(filter);
											model.add(cm);
										}
									} else if (text.equals("MLFICM_Volumetric_DamageModel")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new UCMMultipleLoadingFunction();
											((UnifiedConstitutiveModel) cm).setLabel("MLFICM_Volumetric_DamageModel");
											UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("MLFICM_Volumetric_DamageModel");
											((UnifiedConstitutiveModel) cm).setFilter(filter);
											model.add(cm);
										}
									} else if (text.equals("MLFICM_Volumetric_Deviatoric_DamageModel")) {
										if (model.getConstitutiveModel(text) == null) {
											cm = new UCMMultipleLoadingFunction();
											((UnifiedConstitutiveModel) cm).setLabel("MLFICM_Volumetric_Deviatoric_DamageModel");
											UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("MLFICM_Volumetric_Deviatoric_DamageModel");
											((UnifiedConstitutiveModel) cm).setFilter(filter);
											model.add(cm);
										}
									} else if (text.equals("MLFOCM_SCM_RD")) {
										if (model.getConstitutiveModel(text) == null) {
											String cmLabel = "MLFOCM_SCM_RD" + "_" + model.getGlobalAnalysisModel().getLabel();
											cm = new UCMMultipleLoadingFunction();
											((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_RD");
											UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter(cmLabel);
											((UnifiedConstitutiveModel) cm).setFilter(filter);
											model.add(cm);
										}
									} else if (text.equals("MLFOCM_SCM_FD")) {
										if (model.getConstitutiveModel(text) == null) {
											String cmLabel = "MLFOCM_SCM_FD" + "_" + model.getGlobalAnalysisModel().getLabel();
											cm = new UCMMultipleLoadingFunction();
											((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_FD");
											UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter(cmLabel);
											((UnifiedConstitutiveModel) cm).setFilter(filter);
											model.add(cm);
										}
									} else {
										throw new Exception("Invalid PointConstitutiveModel");
									}
									degenerationPoint.setCm(model.getConstitutiveModel(text));
								} // end of Read "<PointConstitutiveModel...>"
									// Read "<PointAnalysisModel ...>"
								xmlElement = dpElement.getFirstChildWithName(new QName(ns, "PointAnalysisModel"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									if (text.equals("TimoshenkoPoint")) {
										if (model.getAnalysisModel(text) == null) {
											cpm = new TimoPoint();
											model.add(cpm);
										}
									} else if (text.equals("EulerPoint")) {
										if (model.getAnalysisModel(text) == null) {
											cpm = new EulerPoint();
											model.add(cpm);
										}
									} else if (text.equals("ReissnerMindlinPlatePoint")) {
										if (model.getAnalysisModel(text) == null) {
											cpm = new ReissnerMindlinPlatePoint();
											model.add(cpm);
										}
									} else if (text.equals("KirchhoffPlatePoint")) {
										if (model.getAnalysisModel(text) == null) {
											cpm = new KirchhoffPlatePoint();
											model.add(cpm);
										}
									} else if (text.equals("MicroplanePointModelOzbolt")) {
										if (model.getAnalysisModel(text) == null) {
											cpm = new MicroplanePointOzbolt();
											model.add(cpm);
										}
									} else if (text.equals("MicroplanePointModelLeukart")) {
										if (model.getAnalysisModel(text) == null) {
											cpm = new MicroplanePointLeukart();
											model.add(cpm);
										}
									} else if (text.equals("MicroplanePointMicrostretch")) {
										if (model.getAnalysisModel(text) == null) {
											cpm = new MicroplanePointMicrostretch();
											model.add(cpm);
										}
									} else if (text.equals("MicroplanePointMicropolar")) {
										if (model.getAnalysisModel(text) == null) {
											cpm = new MicroplanePointMicropolar();
											model.add(cpm);
										}
									} else {
										throw new Exception("Invalid PointAnalysisModel");
									}
									degenerationPoint.setContinuousPointModel(model.getContinuousPointModel(text));
								} // end of Read "<PointAnalysisModel ...>"
									// Read "<PointMaterial ...>"
								xmlElement = dpElement.getFirstChildWithName(new QName(ns, "PointMaterial"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									degenerationPoint.setMaterial(model.getMaterial(text));
								} // end of Read "<PointMaterial ...>"
									// Read "<Area ...>"
									// ================================ doubt
									// note:
									// ====================================
									// doubt: its referenced at
									// degenerationPoint
									// but has no definition after that.
									// confirm the attributions at degeneration
									// Point ADN degeneration!!! Both have Area
									// element!
								xmlElement = dpElement.getFirstChildWithName(new QName(ns, "Area"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk1 = new StringTokenizer(text, " ");
									double dy = Double.parseDouble(stk1.nextToken());
									double dz = Double.parseDouble(stk1.nextToken());
									area = new IVolume(dy, dz);
									degenerationPoint.setVolume(area);
								} // end of Read "<Area ...>"
								dg.add(degenerationPoint);
							} // end of Read each "<DegenerationPoint ...>"
						} // end of while (DegenerationPointListIter.hasNext())
							// Read "<Area ...>"
							// ================================ doubt note:
							// ====================================
							// doubt: its referenced at degenerationPoint but
							// has no
							// definition after that.
							// confirm the attributions at degeneration Point
							// ADN
							// degeneration!!! Both have Area element!
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Area"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							if (dg instanceof PrescribedDegeneration) {
								((PrescribedDegeneration) dg).setArea(Double.parseDouble(text));
							} else if (dg instanceof XFEMPrescribedDegeneration) {
								((XFEMPrescribedDegeneration) dg).setArea(Double.parseDouble(text));
							}
						} // end of Read "<Area ...>"
							// Read "<Ix ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Ix"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							if (dg instanceof PrescribedDegeneration) {
								((PrescribedDegeneration) dg).setIx(Double.parseDouble(text));
							} else if (dg instanceof XFEMPrescribedDegeneration) {
								((XFEMPrescribedDegeneration) dg).setIx(Double.parseDouble(text));
							}
						} // end of Read "<Ix ...>"

						// Read "<Iy ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Iy"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							if (dg instanceof PrescribedDegeneration) {
								((PrescribedDegeneration) dg).setIy(Double.parseDouble(text));
							} else if (dg instanceof XFEMPrescribedDegeneration) {
								((XFEMPrescribedDegeneration) dg).setIy(Double.parseDouble(text));
							}
						} // end of Read "<Iy ...>"

						// Read "<Iz ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Iz"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							if (dg instanceof PrescribedDegeneration) {
								((PrescribedDegeneration) dg).setIz(Double.parseDouble(text));
							} else if (dg instanceof XFEMPrescribedDegeneration) {
								((XFEMPrescribedDegeneration) dg).setIz(Double.parseDouble(text));
							}
						} // end of Read "<Iz ...>"

						// Read "<Height ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Height"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							if (dg instanceof PrescribedDegeneration) {
								((PrescribedDegeneration) dg).setHeight(Double.parseDouble(text));
							} else if (dg instanceof XFEMPrescribedDegeneration) {
								((XFEMPrescribedDegeneration) dg).setHeight(Double.parseDouble(text));
							}
						} // end of Read "<Height ...>"

						// Read "<Thickness ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Thickness"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							if (dg instanceof PrescribedDegeneration) {
								((PrescribedDegeneration) dg).setThickness(Double.parseDouble(text));
							} else if (dg instanceof XFEMPrescribedDegeneration) {
								((XFEMPrescribedDegeneration) dg).setThickness(Double.parseDouble(text));
							}
						} // end of Read "<Thickness ...>"

						// Read "<CSMaterial ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "CSMaterial"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							if (dg instanceof PrescribedDegeneration) {
								((PrescribedDegeneration) dg).setMaterial(model.getMaterial(text));
							} else if (dg instanceof XFEMPrescribedDegeneration) {
								((XFEMPrescribedDegeneration) dg).setMaterial(model.getMaterial(text));
							}
						} // end of Read "<CSMaterial ...>"

						// Read "<FormFactorY ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "FormFactorY"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							if (dg instanceof PrescribedDegeneration) {
								((PrescribedDegeneration) dg).setFormFactorY(Double.parseDouble(text));
							} else if (dg instanceof XFEMPrescribedDegeneration) {
								((XFEMPrescribedDegeneration) dg).setFormFactorY(Double.parseDouble(text));
							}
						} // end of Read "<FormFactorY ...>"

						// Read "<FormFactorZ ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "FormFactorZ"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							if (dg instanceof PrescribedDegeneration) {
								((PrescribedDegeneration) dg).setFormFactorZ(Double.parseDouble(text));
							} else if (dg instanceof XFEMPrescribedDegeneration) {
								((XFEMPrescribedDegeneration) dg).setFormFactorZ(Double.parseDouble(text));
							}
						} // end of Read "<FormFactorZ ...>"

						// Read "<Position ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Position"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							if (dg instanceof XFEMPrescribedDegeneration) {
								((XFEMPrescribedDegeneration) dg).setPosition(Integer.parseInt(text));
							}
						} // end of Read "<Position ...>"

						// Read "<numMaxMicroplanes ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "numMaxMicroplanes"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							if (dg instanceof MicroplaneDegenerationOzbolt) {
								((MicroplaneDegenerationOzbolt) dg).setNumMaxMicroplanes(Integer.parseInt(text));

							}
							if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {
								((MicroplaneDegenerationLeukart) dg).setNumMaxMicroplanes(Integer.parseInt(text));

							}
							if (dg instanceof MicroplaneDegenerationMicrostretchVree || dg instanceof MicroplaneDegenerationMicrostretchSimo) {
								((MicroplaneDegenerationMicrostretch) dg).setNumMaxMicroplanes(Integer.parseInt(text));

							}
							if (dg instanceof MicroplaneDegenerationMicropolarVree || dg instanceof MicroplaneDegenerationMicropolarSimo) {
								((MicroplaneDegenerationMicropolar) dg).setNumMaxMicroplanes(Integer.parseInt(text));

							}
						} // end of Read "<numMaxMicroplanes ...>"

						// Read "<symmetric ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "symmetric"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							if (Boolean.parseBoolean(text)) {
								if (dg instanceof MicroplaneDegenerationOzbolt) {
									((MicroplaneDegenerationOzbolt) dg).setSymmetric(true);

								}
								if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {
									((MicroplaneDegenerationLeukart) dg).setSymmetric(true);

								}
								if (dg instanceof MicroplaneDegenerationMicrostretchVree || dg instanceof MicroplaneDegenerationMicrostretchSimo) {
									((MicroplaneDegenerationMicrostretch) dg).setSymmetric(true);

								}
								if (dg instanceof MicroplaneDegenerationMicropolarVree || dg instanceof MicroplaneDegenerationMicropolarSimo) {
									((MicroplaneDegenerationMicropolar) dg).setSymmetric(true);

								}
							}
						} // end of Read "<symmetric ...>"

						// Read "<radius ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "radius"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							if (dg instanceof MicroplaneDegenerationOzbolt) {
								((MicroplaneDegenerationOzbolt) dg).setRadius(Double.parseDouble(text));
							}
							if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {
								((MicroplaneDegenerationLeukart) dg).setRadius(Double.parseDouble(text));
							}
							if (dg instanceof MicroplaneDegenerationMicrostretchVree || dg instanceof MicroplaneDegenerationMicrostretchSimo) {
								((MicroplaneDegenerationMicrostretch) dg).setRadius(Double.parseDouble(text));
							}
							if (dg instanceof MicroplaneDegenerationMicropolarVree || dg instanceof MicroplaneDegenerationMicropolarSimo) {
								((MicroplaneDegenerationMicropolar) dg).setRadius(Double.parseDouble(text));
							}
						} // end of Read "<radius ...>"

						// Read "<thickness ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Thickness"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							if (dg instanceof MicroplaneDegenerationOzbolt) {
								((MicroplaneDegenerationOzbolt) dg).setThickness(Double.parseDouble(text));
							}
							if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {
								((MicroplaneDegenerationLeukart) dg).setThickness(Double.parseDouble(text));
							}
							if (dg instanceof MicroplaneDegenerationMicrostretchVree || dg instanceof MicroplaneDegenerationMicrostretchSimo) {
								((MicroplaneDegenerationMicrostretch) dg).setThickness(Double.parseDouble(text));
							}
							if (dg instanceof MicroplaneDegenerationMicropolarVree || dg instanceof MicroplaneDegenerationMicropolarSimo) {
								((MicroplaneDegenerationMicropolar) dg).setThickness(Double.parseDouble(text));
							}
						} // end of Read "<thickness ...>"

						// Read "<pmaterial ...>"
						xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "MPmaterial"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							if (dg instanceof MicroplaneDegenerationOzbolt) {
								((MicroplaneDegenerationOzbolt) dg).setMaterial(model.getMaterial(text));
								int nmp = dg.getNumberOfPoints();
								boolean sym = dg.isSymmetricMicroplanes();
								for (int i = 0; i < nmp; i++) {
									dg.add(new MicroplaneMaterialPoint(nmp, sym, i, dg.getMaterial(), new MicroplaneConstModelOzbolt(), new MicroplanePointOzbolt()));
								}
							}
							if (dg instanceof MicroplaneDegenerationLeukartVree) {
								((MicroplaneDegenerationLeukartVree) dg).setMaterial(model.getMaterial(text));
								int nmp = dg.getNumberOfPoints();
								boolean sym = dg.isSymmetricMicroplanes();
								for (int i = 0; i < nmp; i++) {
									dg.add(new MicroplaneMaterialPoint(nmp, sym, i, dg.getMaterial(), new MicroplaneConstModelLeukartVree(), new MicroplanePointLeukart()));
								}
							}
							if (dg instanceof MicroplaneDegenerationLeukartSimo) {
								((MicroplaneDegenerationLeukartSimo) dg).setMaterial(model.getMaterial(text));
								int nmp = dg.getNumberOfPoints();
								boolean sym = dg.isSymmetricMicroplanes();
								for (int i = 0; i < nmp; i++) {
									dg.add(new MicroplaneMaterialPoint(nmp, sym, i, dg.getMaterial(), new MicroplaneConstModelLeukartSimo(), new MicroplanePointLeukart()));
								}
							}
							if (dg instanceof MicroplaneDegenerationMicrostretchVree) {
								((MicroplaneDegenerationMicrostretchVree) dg).setMaterial(model.getMaterial(text));
								int nmp = dg.getNumberOfPoints();
								boolean sym = dg.isSymmetricMicroplanes();
								for (int i = 0; i < nmp; i++) {
									dg.add(new MicroplaneMaterialPoint(nmp, sym, i, dg.getMaterial(), new MicroplaneConstModelMicrostretchVree(), new MicroplanePointMicrostretch()));
								}
							}
							if (dg instanceof MicroplaneDegenerationMicrostretchSimo) {
								((MicroplaneDegenerationMicrostretchSimo) dg).setMaterial(model.getMaterial(text));
								int nmp = dg.getNumberOfPoints();
								boolean sym = dg.isSymmetricMicroplanes();
								for (int i = 0; i < nmp; i++) {
									dg.add(new MicroplaneMaterialPoint(nmp, sym, i, dg.getMaterial(), new MicroplaneConstModelMicrostretchSimo(), new MicroplanePointMicrostretch()));
								}
							}
							if (dg instanceof MicroplaneDegenerationMicropolarVree) {
								((MicroplaneDegenerationMicropolarVree) dg).setMaterial(model.getMaterial(text));
								int nmp = dg.getNumberOfPoints();
								boolean sym = dg.isSymmetricMicroplanes();
								for (int i = 0; i < nmp; i++) {
									dg.add(new MicroplaneMaterialPoint(nmp, sym, i, dg.getMaterial(), new MicroplaneConstModelMicropolarVree(), new MicroplanePointMicropolar()));
								}
							}
							if (dg instanceof MicroplaneDegenerationMicropolarSimo) {
								((MicroplaneDegenerationMicropolarSimo) dg).setMaterial(model.getMaterial(text));
								int nmp = dg.getNumberOfPoints();
								boolean sym = dg.isSymmetricMicroplanes();
								for (int i = 0; i < nmp; i++) {
									dg.add(new MicroplaneMaterialPoint(nmp, sym, i, dg.getMaterial(), new MicroplaneConstModelMicropolarSimo(), new MicroplanePointMicropolar()));
								}
							}
						} // end of Read "<pmaterial ...>"

						model.add(dg);
					} // end of each Degeneration
				} // end of while (DegenerationListIter.hasNext())
			}
		} catch (Exception e) {
			System.out.println("Error fill Cross sections");
		}
	}

	/**
	 * This method fill the elements list.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	@SuppressWarnings("unchecked")
	public void fillElementsListFromFile(String fileName) throws Exception {
		// All the classes which will be instantiated are declared here
		Element elm;

		Shape shp;

		AnalysisModel anl;

		ConstitutiveModel cm;

		// ***********************************************************************************************************
		// do a xml schema validation with sax.
		// see: http://www.herongyang.com/xml/xsd_validation.html
		// or see:
		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
		// ***********************************************************************************************************
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();
			String text;

			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
			OMElement xmlElement;
			boolean shiftStdIncidElement = false;

			// ***TAGS FOR ELEMENTS DATA INPUT***
			// Read "<ElementList ...>"
			OMElement elementListElement = modelElement.getFirstChildWithName(new QName(ns, "ElementList"));
			if (!(elementListElement == null)) {
				elm = null;
				Iterator elementListIter = elementListElement.getChildElements();
				while (elementListIter.hasNext()) {
					OMElement elementNode = (OMElement) elementListIter.next();

					// Read "<ShiftStandardIncidence ...>"
					if (!(elementNode == null) && (elementNode.getLocalName().trim().equals("ShiftStandardIncidence"))) {
						shiftStdIncidElement = Boolean.parseBoolean(elementNode.getText());
					} // end of Read "<ShiftStandardIncidence ...>"

					// read each Element
					if (!(elementNode == null) && (elementNode.getLocalName().trim().equals("Element"))) {
						if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q4") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.AxiQ4") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q4")) {
							if (model.getShape("Q4") == null) {
								shp = new Q4();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("Q4"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.RMCIQ4") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMCIQ4")) {
							if (model.getShape("RMCIQ4") == null) {
								shp = new RMCIQ4();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("RMCIQ4"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.QuadrilateralCell.Q4") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CELLQ4")) {
							if (model.getShape("Q4") == null) {
								shp = new Q4();
								model.add(shp);
							}
							elm = new QuadrilateralCell();
							elm.setShape(model.getShape("Q4"));
							elm.setMyProblemDriver(model.getProblemDriver());
							elm.setMfreeShape(((MfreeModel) model).getMfreeShape());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.QuadrilateralCell.Q8") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CELLQ8")) {
							if (model.getShape("Q8") == null) {
								shp = new Q8();
								model.add(shp);
							}
							elm = new QuadrilateralCell();
							elm.setShape(model.getShape("Q8"));
							elm.setMyProblemDriver(model.getProblemDriver());
							elm.setMfreeShape(((MfreeModel) model).getMfreeShape());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.QuadrilateralCell.Q9") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CELLQ9")) {
							if (model.getShape("Q9") == null) {
								shp = new Q9();
								model.add(shp);
							}
							elm = new QuadrilateralCell();
							elm.setShape(model.getShape("Q9"));
							elm.setMyProblemDriver(model.getProblemDriver());
							elm.setMfreeShape(((MfreeModel) model).getMfreeShape());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q8") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.AxiQ8") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q8")) {
							if (model.getShape("Q8") == null) {
								shp = new Q8();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("Q8"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q8QP1") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.AxiQ8QP1") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q8QP1")) {
							if (model.getShape("Q8QP1") == null) {
								shp = new Q8QP1();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("Q8QP1"));
							elm.setMyProblemDriver(model.getProblemDriver());

						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q8QPC") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.AxiQ8QPC") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q8QPC")) {
							if (model.getShape("Q8QPC") == null) {
								shp = new Q8QPC();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("Q8QPC"));
							elm.setMyProblemDriver(model.getProblemDriver());

						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q8QP2") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.AxiQ8QP2") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q8QP2")) {
							if (model.getShape("Q8QP2") == null) {
								shp = new Q8QP2();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("Q8QP2"));
							elm.setMyProblemDriver(model.getProblemDriver());

						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.RMCIQ8") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMCIQ8")) {
							if (model.getShape("RMCIQ8") == null) {
								shp = new RMCIQ8();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("RMCIQ8"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q9") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.AxiQ9") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q9")) {
							if (model.getShape("Q9") == null) {
								shp = new Q9();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("Q9"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.RMCIQ9") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMCIQ9")) {
							if (model.getShape("RMCIQ9") == null) {
								shp = new RMCIQ9();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("RMCIQ9"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.Q9H") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q9H")) {
							if (model.getShape("Q9H") == null) {
								shp = new Q9H();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("Q9H"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.MZC") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("MZC")) {
							if (model.getShape("MZC") == null) {
								shp = new MZC();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("MZC"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.BFS") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("BFS")) {
							if (model.getShape("BFS") == null) {
								shp = new BFS();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("BFS"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.DKQ") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("DKQ")) {
							if (model.getShape("Q8") == null) {
								shp = new Q8();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("Q8"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.DKT") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("DKT")) {
							if (model.getShape("T6") == null) {
								shp = new T6();
								model.add(shp);
							}
							elm = new Triangular();
							elm.setShape(model.getShape("T6"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.Q4") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q4")) {
							if (model.getShape("Q4") == null) {
								shp = new Q4();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("Q4"));
							elm.setMembraneShapeFunction(model.getShape("Q4"));
							elm.setBendingShapeFunction(new Q4());
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.RMCIQ4") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMCIQ4")) {
							if (model.getShape("Q4") == null) {
								shp = new Q4();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("Q4"));
							elm.setMembraneShapeFunction(elm.getShape());
							elm.setBendingShapeFunction(new RMCIQ4());
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.RMCIQ8") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMCIQ8")) {
							if (model.getShape("Q8") == null) {
								shp = new Q8();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("Q8"));
							elm.setMembraneShapeFunction(elm.getShape());
							elm.setBendingShapeFunction(new RMCIQ8());
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.RMCIQ9") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMCIQ9")) {
							if (model.getShape("Q9") == null) {
								shp = new Q9();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("Q9"));
							elm.setMembraneShapeFunction(elm.getShape());
							elm.setBendingShapeFunction(new RMCIQ9());
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.FlatShell.RMCIT6") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q4")) {
							if (model.getShape("T6") == null) {
								shp = new T6();
								model.add(shp);
							}
							elm = new Triangular();
							elm.setShape(model.getShape("T6"));
							elm.setMembraneShapeFunction(model.getShape("T6"));
							elm.setBendingShapeFunction(new RMCIT6());
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.RMSIQ4") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMSIQ4")) {
							if (model.getShape("Q4") == null) {
								shp = new Q4();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("Q4"));
							elm.setMembraneShapeFunction(elm.getShape());
							elm.setBendingShapeFunction(elm.getShape());
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.RMSIQ8") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMSIQ8")) {
							if (model.getShape("Q8") == null) {
								shp = new Q8();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("Q8"));
							elm.setMembraneShapeFunction(elm.getShape());
							elm.setBendingShapeFunction(elm.getShape());
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.RMSIQ9") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMSIQ9")) {
							if (model.getShape("Q9") == null) {
								shp = new Q9();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("Q9"));
							elm.setMembraneShapeFunction(elm.getShape());
							elm.setBendingShapeFunction(elm.getShape());
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.Q8") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q8")) {
							if (model.getShape("Q8") == null) {
								shp = new Q8();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("Q8"));
							elm.setMembraneShapeFunction(model.getShape("Q8"));
							elm.setBendingShapeFunction(new Q8());
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.Q9") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Q9")) {
							if (model.getShape("Q9") == null) {
								shp = new Q9();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("Q9"));
							elm.setMembraneShapeFunction(model.getShape("Q9"));
							elm.setBendingShapeFunction(new Q9());
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.FlatShell.T3") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("T3")) {
							if (model.getShape("T3") == null) {
								shp = new T3();
								model.add(shp);
							}
							elm = new Triangular();
							elm.setShape(model.getShape("T3"));
							elm.setMembraneShapeFunction(model.getShape("T3"));
							elm.setBendingShapeFunction(new T3());
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.FlatShell.T6") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("T6")) {
							if (model.getShape("T6") == null) {
								shp = new T6();
								model.add(shp);
							}
							elm = new Triangular();
							elm.setShape(model.getShape("T6"));
							elm.setMembraneShapeFunction(model.getShape("T6"));
							elm.setBendingShapeFunction(new T6());
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.FlatShell.T10") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("T10")) {
							if (model.getShape("T10") == null) {
								shp = new T10();
								model.add(shp);
							}
							elm = new Triangular();
							elm.setShape(model.getShape("T10"));
							elm.setMembraneShapeFunction(model.getShape("T10"));
							elm.setBendingShapeFunction(new T10());
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.DKQ") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("DKQ")) {
							if (model.getShape("Q4") == null) {
								shp = new Q4();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("Q4"));
							elm.setMembraneShapeFunction(model.getShape("Q4"));
							elm.setBendingShapeFunction(new Q8());
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Quadrilateral.FlatShell.MZC") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("MZC")) {
							if (model.getShape("Q4") == null) {
								shp = new Q4();
								model.add(shp);
							}
							elm = new Quadrilateral();
							elm.setShape(model.getShape("Q4"));
							elm.setMembraneShapeFunction(model.getShape("Q4"));
							elm.setBendingShapeFunction(new MZC());
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.FlatShell.DKT") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("DKT")) {
							if (model.getShape("T3") == null) {
								shp = new T3();
								model.add(shp);
							}
							elm = new Triangular();
							elm.setShape(model.getShape("T3"));
							elm.setMembraneShapeFunction(model.getShape("T3"));
							elm.setBendingShapeFunction(new T6());
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.FlatShell.CKZ") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CKZ")) {
							if (model.getShape("T3") == null) {
								shp = new T3();
								model.add(shp);
							}
							elm = new Triangular();
							elm.setShape(model.getShape("T3"));
							elm.setMembraneShapeFunction(model.getShape("T3"));
							elm.setBendingShapeFunction(new CKZ());
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.T3") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("T3")) {
							if (model.getShape("T3") == null) {
								shp = new T3();
								model.add(shp);
							}
							elm = new Triangular();
							elm.setShape(model.getShape("T3"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.T6") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("T6")) {
							if (model.getShape("T6") == null) {
								shp = new T6();
								model.add(shp);
							}
							elm = new Triangular();
							elm.setShape(model.getShape("T6"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.T6QP") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("T6QP")) {
							if (model.getShape("T6QP") == null) {
								shp = new T6QP();
								model.add(shp);
							}
							elm = new Triangular();
							elm.setShape(model.getShape("T6QP"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.RMCIT6") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("RMCIT6")) {
							if (model.getShape("RMCIT6") == null) {
								shp = new RMCIT6();
								model.add(shp);
							}
							elm = new Triangular();
							elm.setShape(model.getShape("RMCIT6"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.T10") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("T10")) {
							if (model.getShape("T10") == null) {
								shp = new T10();
								model.add(shp);
							}
							elm = new Triangular();
							elm.setShape(model.getShape("T10"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Triangular.CKZ") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CKZ")) {
							if (model.getShape("CKZ") == null) {
								shp = new CKZ();
								model.add(shp);
							}
							elm = new Triangular();
							elm.setShape(model.getShape("CKZ"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Hexahedral.H8") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("H8")) {
							if (model.getShape("H8") == null) {
								shp = new H8();
								model.add(shp);
							}
							elm = new Hexahedral();
							elm.setShape(model.getShape("H8"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.HexahedralCell.H8") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("H8")) {
							if (model.getShape("H8") == null) {
								shp = new H8();
								model.add(shp);
							}
							elm = new HexahedralCell();
							elm.setShape(model.getShape("H8"));
							elm.setMyProblemDriver(model.getProblemDriver());
							elm.setMfreeShape(((MfreeModel) model).getMfreeShape());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Hexahedral.H20") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("H20")) {
							if (model.getShape("H20") == null) {
								shp = new H20();
								model.add(shp);
							}
							elm = new Hexahedral();
							elm.setShape(model.getShape("H20"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Tetrahedral.Tetra4") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Tetra4")) {
							if (model.getShape("Tetra4") == null) {
								shp = new Tetra4();
								model.add(shp);
							}
							elm = new Tetrahedral();
							elm.setShape(model.getShape("Tetra4"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Tetrahedral.Tetra10") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Tetra10")) {
							if (model.getShape("Tetra10") == null) {
								shp = new Tetra10();
								model.add(shp);
							}
							elm = new Tetrahedral();
							elm.setShape(model.getShape("Tetra10"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Bar.L2") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("L2")) {
							if (model.getShape("L2") == null) {
								shp = new L2();
								model.add(shp);
							}
							elm = new Bar();
							elm.setShape(model.getShape("L2"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Bar.L3") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("L3")) {
							if (model.getShape("L3") == null) {
								shp = new L3();
								model.add(shp);
							}
							elm = new Bar();
							elm.setShape(model.getShape("L3"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Bar.L4") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("L4")) {
							if (model.getShape("L4") == null) {
								shp = new L4();
								model.add(shp);
							}
							elm = new Bar();
							elm.setShape(model.getShape("L4"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.Bar.HermiteL2") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("HermiteL2")) {
							if (model.getShape("HermiteL2") == null) {
								shp = new HermiteL2();
								model.add(shp);
							}
							elm = new Bar();
							elm.setShape(model.getShape("HermiteL2"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ThinPlateElement.MZC") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("MZC")) {
							if (model.getShape("MZC") == null) {
								shp = new MZC();
								model.add(shp);
							}
							elm = new ThinPlateElement();
							elm.setShape(model.getShape("MZC"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ThinPlateElement.BFS") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("BFS")) {
							if (model.getShape("BFS") == null) {
								shp = new BFS();
								model.add(shp);
							}
							elm = new ThinPlateElement();
							elm.setShape(model.getShape("BFS"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ThinPlateElement.CKZ") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("CKZ")) {
							if (model.getShape("CKZ") == null) {
								shp = new CKZ();
								model.add(shp);
							}
							elm = new TriangularThinPlate();
							elm.setShape(model.getShape("CKZ"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ThinPlateElement.Cowper") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("Cowper")) {
							if (model.getShape("Cowper") == null) {
								shp = new Cowper();
								model.add(shp);
							}
							elm = new TriangularThinPlate();
							elm.setShape(model.getShape("Cowper"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("FrameElement")) {
							if (model.getShape("LinearCubic1DCart") == null) {
								shp = new LinearCubic1DCart();
								model.add(shp);
							}
							elm = new FrameElement();
							elm.setShape(model.getShape("LinearCubic1DCart"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("ParametricElement.XFEMElement.XFEMTriangular.XFEMElementT6") || elementNode.getAttributeValue(new QName(null, "class")).trim().equals("XFEMElementT6")) {
							if (model.getShape("T6") == null) {
								shp = new T6();
								model.add(shp);
							}
							elm = new XFEMElementT6();
							elm.setShape(model.getShape("T6"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("BemBoundaryElement.L2")) {
							if (model.getShape("L2") == null) {
								shp = new L2();
								model.add(shp);
							}
							elm = new BemElement();
							elm.setShape(model.getShape("L2"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("BemBoundaryElement.L3type2")) {
							if (model.getShape("L3type2") == null) {
								shp = new L3type2();
								model.add(shp);
							}
							elm = new BemElement();
							elm.setShape(model.getShape("L3type2"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("BemBoundaryElement.Q4")) {
							if (model.getShape("Q4") == null) {
								shp = new Q4();
								model.add(shp);
							}
							elm = new BemElement();
							elm.setShape(model.getShape("Q4"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("BemBoundaryElement.Q8type2")) {
							if (model.getShape("Q8type2") == null) {
								shp = new Q8type2();
								model.add(shp);
							}
							elm = new BemElement();
							elm.setShape(model.getShape("Q8type2"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("BemDomainCell.Q4")) {
							if (model.getShape("Q4") == null) {
								shp = new Q4();
								model.add(shp);
							}
							elm = new BemElement();
							((BemElement) elm).setInternal(true);
							elm.setShape(model.getShape("Q4"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("BemDomainCell.Q8type2")) {
							if (model.getShape("Q8type2") == null) {
								shp = new Q8type2();
								model.add(shp);
							}
							elm = new BemElement();
							((BemElement) elm).setInternal(true);
							elm.setShape(model.getShape("Q8type2"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("BemDomainCell.H8")) {
							if (model.getShape("H8") == null) {
								shp = new H8();
								model.add(shp);
							}
							elm = new BemElement();
							((BemElement) elm).setInternal(true);
							elm.setShape(model.getShape("H8"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else if (elementNode.getAttributeValue(new QName(null, "class")).trim().equals("BemDomainCell.H20type2")) {
							if (model.getShape("H20type2") == null) {
								shp = new H20type2();
								model.add(shp);
							}
							elm = new BemElement();
							((BemElement) elm).setInternal(true);
							elm.setShape(model.getShape("H20type2"));
							elm.setMyProblemDriver(model.getProblemDriver());
						} else {
							throw new Exception("Invalid Element Class");
						}

						if (this.getModel().getProblemDriver() instanceof GFemParametric || this.getModel().getProblemDriver() instanceof GFEMPhysicallyNonLinear) {
							Element oldElm = elm;
							elm = new GFemElement();
							elm.setParametricElm(oldElm);
						}

						elm.setLabel(elementNode.getAttributeValue(new QName(null, "label")).trim());
						// Read "<Incidence ...>"
						xmlElement = elementNode.getFirstChildWithName(new QName(ns, "Incidence"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
							if (shiftStdIncidElement) {
								List<String> tempIncidenceList = new ArrayList<String>();
								tempIncidenceList.clear();
								while (stk.hasMoreTokens()) {
									tempIncidenceList.add(stk.nextToken());
								}
								List<String> incidenceList = new ArrayList<String>();
								incidenceList.clear();
								incidenceList.add(0, tempIncidenceList.get(0));
								incidenceList.add(1, tempIncidenceList.get(3));
								incidenceList.add(2, tempIncidenceList.get(1));
								incidenceList.add(3, tempIncidenceList.get(4));
								incidenceList.add(4, tempIncidenceList.get(2));
								incidenceList.add(5, tempIncidenceList.get(5));
								ListIterator<String> incidenceListIterator = incidenceList.listIterator();
								while (incidenceListIterator.hasNext()) {
									if (this.getModel() instanceof MfreeModel) {
										elm.addNode(((MfreeModel) this.getModel()).getMfreeNode(incidenceListIterator.next()));
									} else {
										elm.addNode(model.getNode(incidenceListIterator.next()));
									}
								}
							} else {
								while (stk.hasMoreTokens()) {
									if (this.getModel() instanceof MfreeModel) {
										elm.addNode(((MfreeModel) this.getModel()).getMfreeNode(stk.nextToken()));
									} else {
										elm.addNode(model.getNode(stk.nextToken()));
									}
								}
							}
						} // end of Read "<Incidence ...>"
							// Read "<IntegrationOrder>"
						xmlElement = elementNode.getFirstChildWithName(new QName(ns, "IntegrationOrder"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							StringTokenizer stk = new StringTokenizer(text, " ");
							int[] io = new int[stk.countTokens()];
							int i = 0;
							while (stk.hasMoreTokens()) {
								io[i] = Integer.parseInt(stk.nextToken());
								i++;
							}
							((ParametricElement) elm).setIntegrationOrder(io);
						} // end of Read "<IntegrationOrder>"
							// Read "<ConstitutiveModel>"
						xmlElement = elementNode.getFirstChildWithName(new QName(ns, "ConstitutiveModel"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							if (text.equals("LinearElasticConstModel")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new LinearElasticConstModel();
									model.add(cm);
								}
							} else if (text.equals("VonMisesConstModel")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new VonMisesConstModel();
									model.add(cm);
								}
							} else if (text.equals("PolarVonMisesConstModel")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new PolarVonMisesConstModel();
									model.add(cm);
								}
							} else if (text.equals("SCFDTangentEquilibrium")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new SCFDTangentEquilibrium();
									model.add(cm);
								}
							} else if (text.equals("SCFDSecantEquilibrium")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new SCFDSecantEquilibrium();
									model.add(cm);
								}
							} else if (text.equals("SCRDTangentEquilibrium")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new SCRDTangentEquilibrium();
									model.add(cm);
								}
							} else if (text.equals("SCRDSecantEquilibrium")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new SCRDSecantEquilibrium();
									model.add(cm);
								}
							} else if (text.equals("SORotationalDamage")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new SORotationalDamage();
									MazarsEquivalenteStrain eqv = new MazarsEquivalenteStrain();
									((SORotationalDamage) cm).setEquivalentStrain(eqv);
									model.add(cm);
								}
							} else if (text.equals("SOFixedDamage")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new SOFixedDamage();
									MazarsEquivalenteStrain eqv = new MazarsEquivalenteStrain();
									((SOFixedDamage) cm).setEquivalentStrain(eqv);
									model.add(cm);
								}
							} else if (text.equals("SIDamage")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new SIDamage();
									MazarsEquivalenteStrain eqv = new MazarsEquivalenteStrain();
									((SIDamage) cm).setEquivalentStrain(eqv);
									model.add(cm);
								}
							} else if (text.equals("SLFICM_Mazars")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new UCMSingleLoadingFunction();
									((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Mazars");
									UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("SLFICM_Mazars");
									((UnifiedConstitutiveModel) cm).setFilter(filter);
									model.add(cm);
								}
							} else if (text.equals("SLFICM_SIDamage_DeVree")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new UCMSingleLoadingFunction();
									((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_DeVree");
									UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("SLFICM_SIDamage_DeVree");
									((UnifiedConstitutiveModel) cm).setFilter(filter);
									model.add(cm);
								}
							} else if (text.equals("SLFICM_SIDamage_LemaitreChaboche")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new UCMSingleLoadingFunction();
									((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_LemaitreChaboche");
									UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("SLFICM_SIDamage_LemaitreChaboche");
									((UnifiedConstitutiveModel) cm).setFilter(filter);
									model.add(cm);
								}
							} else if (text.equals("SLFICM_MazarsLemaitre")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new UCMSingleLoadingFunction();
									((UnifiedConstitutiveModel) cm).setLabel("SLFICM_MazarsLemaitre");
									UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("SLFICM_MazarsLemaitre");
									((UnifiedConstitutiveModel) cm).setFilter(filter);
									model.add(cm);
								}
							} else if (text.equals("SLFICM_SimoJu")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new UCMSingleLoadingFunction();
									((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SimoJu");
									UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("SLFICM_SimoJu");
									((UnifiedConstitutiveModel) cm).setFilter(filter);
									model.add(cm);
								}
							} else if (text.equals("SLFEPCM_Lemaitre")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new UCMSingleLoadingFunction();
									((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_Lemaitre");
									UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("SLFEPCM_Lemaitre");
									((UnifiedConstitutiveModel) cm).setFilter(filter);
									model.add(cm);
								}
							} else if (text.equals("SLFICM_IFIDamage")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new UCMSingleLoadingFunction();
									((UnifiedConstitutiveModel) cm).setLabel("SLFICM_IFIDamage");
									UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("SLFICM_IFIDamage");
									((UnifiedConstitutiveModel) cm).setFilter(filter);
									model.add(cm);
								}
							} else if (text.equals("SLFICM_Ju")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new UCMSingleLoadingFunction();
									((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Ju");
									UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("SLFICM_Ju");
									((UnifiedConstitutiveModel) cm).setFilter(filter);
									model.add(cm);
								}
							} else if (text.equals("SLFICM_SIDamage_Mazars")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new UCMSingleLoadingFunction();
									((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_Mazars");
									UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("SLFICM_SIDamage_Mazars");
									((UnifiedConstitutiveModel) cm).setFilter(filter);
									model.add(cm);
								}
							} else if (text.equals("SLFOCM_SODamage_DeBorst")) {
								if (model.getConstitutiveModel(text) == null) {
									String cmLabel = "SLFOCM_SODamage_DeBorst" + "_" + model.getGlobalAnalysisModel().getLabel();
									cm = new UCMSingleLoadingFunction();
									((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_SODamage_DeBorst");
									UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter(cmLabel);
									((UnifiedConstitutiveModel) cm).setFilter(filter);
									model.add(cm);
								}
							} else if (text.equals("SLFOCM_Plasticity_VonMises")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new UCMSingleLoadingFunction();
									((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_Plasticity_VonMises");
									UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("SLFOCM_Plasticity_VonMises");
									((UnifiedConstitutiveModel) cm).setFilter(filter);
									model.add(cm);
								}
							}

							else if (text.equals("MLFOCM_Themodynamical_Force_Damage")) {
								if (model.getConstitutiveModel(text) == null) {
									String cmLabel = "MLFOCM_Themodynamical_Force_Damage" + "_" + model.getGlobalAnalysisModel().getLabel();
									cm = new UCMMultipleLoadingFunction();
									((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_Themodynamical_Force_Damage");
									UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter(cmLabel);
									((UnifiedConstitutiveModel) cm).setFilter(filter);
									model.add(cm);
								}
								// if (model.getConstitutiveModel(text) == null)
								// {
								// String cmLabel =
								// "MLFOCM_Themodynamical_Force_Damage";
								// cm = new UCMMultipleLoadingFunction();
								// ((UnifiedConstitutiveModel)
								// cm).setLabel("MLFOCM_Themodynamical_Force_Damage");
								// UnifiedConstitutiveModelFilter filter =
								// ((UnifiedConstitutiveModel)
								// cm).createFilter(cmLabel);
								// ((UnifiedConstitutiveModel)
								// cm).setFilter(filter);
								// model.add(cm);
								// }
							}

							else if (text.equals("SLFOCM_PseudoRankine")) {
								if (model.getConstitutiveModel(text) == null) {
									String cmLabel = "MLFOCM_Themodynamical_Force_Damage" + "_" + model.getGlobalAnalysisModel().getLabel();
									cm = new UCMMultipleLoadingFunction();
									((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_Themodynamical_Force_Damage");
									UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter(cmLabel);
									((UnifiedConstitutiveModel) cm).setFilter(filter);
									model.add(cm);
								}
								// if (model.getConstitutiveModel(text) == null)
								// {
								// String cmLabel =
								// "MLFOCM_Themodynamical_Force_Damage";
								// cm = new UCMMultipleLoadingFunction();
								// ((UnifiedConstitutiveModel)
								// cm).setLabel("MLFOCM_Themodynamical_Force_Damage");
								// UnifiedConstitutiveModelFilter filter =
								// ((UnifiedConstitutiveModel)
								// cm).createFilter(cmLabel);
								// ((UnifiedConstitutiveModel)
								// cm).setFilter(filter);
								// model.add(cm);
								// }
							}

							else if (text.equals("SLFOCM_PseudoRankine")) {
								if (model.getConstitutiveModel(text) == null) {
									String cmLabel = "SLFOCM_PseudoRankine" + "_" + model.getGlobalAnalysisModel().getLabel();
									cm = new UCMSingleLoadingFunction();
									((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_PseudoRankine");
									UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter(cmLabel);
									((UnifiedConstitutiveModel) cm).setFilter(filter);
									model.add(cm);
								}
							} else if (text.equals("MLFICM_BD_DamageModel")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new UCMMLFBiDissipativeModel();
									((UnifiedConstitutiveModel) cm).setLabel("MLFICM_BD_DamageModel");
									UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("MLFICM_BD_DamageModel");
									((UnifiedConstitutiveModel) cm).setFilter(filter);
									model.add(cm);
								}
							} else if (text.equals("MLFICM_Volumetric_DamageModel")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new UCMMultipleLoadingFunction();
									((UnifiedConstitutiveModel) cm).setLabel("MLFICM_Volumetric_DamageModel");
									UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("MLFICM_Volumetric_DamageModel");
									((UnifiedConstitutiveModel) cm).setFilter(filter);
									model.add(cm);
								}
							} else if (text.equals("MLFICM_Volumetric_Deviatoric_DamageModel")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new UCMMultipleLoadingFunction();
									((UnifiedConstitutiveModel) cm).setLabel("MLFICM_Volumetric_Deviatoric_DamageModel");
									UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter("MLFICM_Volumetric_Deviatoric_DamageModel");
									((UnifiedConstitutiveModel) cm).setFilter(filter);
									model.add(cm);
								}
							} else if (text.equals("MLFOCM_SCM_RD")) {
								if (model.getConstitutiveModel(text) == null) {
									String cmLabel = "MLFOCM_SCM_RD" + "_" + model.getGlobalAnalysisModel().getLabel();
									cm = new UCMMultipleLoadingFunction();
									((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_RD");
									UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter(cmLabel);
									((UnifiedConstitutiveModel) cm).setFilter(filter);
									model.add(cm);
								}
							} else if (text.equals("MLFOCM_SCM_FD")) {
								if (model.getConstitutiveModel(text) == null) {
									String cmLabel = "MLFOCM_SCM_FD" + "_" + model.getGlobalAnalysisModel().getLabel();
									cm = new UCMMultipleLoadingFunction();
									((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_FD");
									UnifiedConstitutiveModelFilter filter = ((UnifiedConstitutiveModel) cm).createFilter(cmLabel);
									((UnifiedConstitutiveModel) cm).setFilter(filter);
									model.add(cm);
								}
							} else if (text.equals("LinkConstitutiveModel")) {
								if (model.getConstitutiveModel(text) == null) {
									cm = new LinkConstitutiveModel();
									model.add(cm);
								}
							} else {
								throw new Exception("Invalid ConstitutiveModel");
							}
							cm = model.getConstitutiveModel(text);
							elm.setConstitutiveModel(cm);
						} // end of Read "<ConstitutiveModel>"

						// Read "<ElmDegenerations>"
						xmlElement = elementNode.getFirstChildWithName(new QName(ns, "ElmDegenerations"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							elm.addDegeneration(model.getDegeneration(text));
						} // end of Read "<ElmDegenerations>"

						// Read "<AnalysisModel ...>"
						xmlElement = elementNode.getFirstChildWithName(new QName(ns, "AnalysisModel"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							if (text.equals("TimoshenkoSpaceFrame")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new TimoSpaceFrame();
									model.add(anl);
								}
							} else if (text.equals("EulerSpaceFrame")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new EulerSpaceFrame();
									model.add(anl);
								}
							} else if (text.equals("Axisymmetric")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new Axisymmetric();
									model.add(anl);
								}
							} else if (text.equals("PlaneStress")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new PlaneStress();
									model.add(anl);
								}
							} else if (text.equals("GFemPlaneStress")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new GFemPlaneStress();
									model.add(anl);
								}
							} else if (text.equals("GFemSolid")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new GFemSolid();
									model.add(anl);
								}
							} else if (text.equals("GFemTimoshenkoSpaceFrame")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new GFemTimoSpaceFrame();
									model.add(anl);
								}
							} else if (text.equals("GFemLine_1D")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new GFemLine_1D();
									model.add(anl);
								}
							} else if (text.equals("PlaneStressMicroplane")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new PlaneStressMicroplane();
									model.add(anl);
								}
							} else if (text.equals("PlaneStressMfree")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new PlaneStressMfree();
									model.add(anl);
								}
							} else if (text.equals("PlaneStrain")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new PlaneStrain();
									model.add(anl);
								}
							} else if (text.equals("PlaneStrainSmearedCracking")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new PlaneStrainSmearedCracking();
									model.add(anl);
								}
							}
							// else if (text.equals("PlaneStrainCosserat")) {
							// if (model.getAnalysisModel(text) == null) {
							// anl = new PlaneStrainCosserat();
							// model.add(anl);
							// }
							// }
							else if (text.equals("ReissnerMindlinPlate")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new ReissnerMindlinPlate();
									model.add(anl);
								}
							} else if (text.equals("Heterosis")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new Heterosis();
									model.add(anl);
								}
							} else if (text.equals("MZCKirchhoffPlate")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new MZCKirchhoffPlate();
									model.add(anl);
								}
							} else if (text.equals("BFSKirchhoffPlate")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new BFSKirchhoffPlate();
									model.add(anl);
								}
							} else if (text.equals("CKZKirchhoffPlate")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new CKZKirchhoffPlate();
									model.add(anl);
								}
							} else if (text.equals("CowperKirchhoffPlate")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new CowperKirchhoffPlate();
									model.add(anl);
								}
							} else if (text.equals("PolarPlaneStrain")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new PolarPlaneStrain();
									model.add(anl);
								}
							} else if (text.equals("PolarPlaneStress")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new PolarPlaneStress();
									model.add(anl);
								}
							} else if (text.equals("PolarPlaneStressMicroplane")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new PolarPlaneStressMicroplane();
									model.add(anl);
								}
							} else if (text.equals("PolarPlaneStrainMicroplane")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new PolarPlaneStrainMicroplane();
									model.add(anl);
								}
							} else if (text.equals("StretchPolarPlaneStressMicroplane")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new StretchPolarPlaneStressMicroplane();
									model.add(anl);
								}
							} else if (text.equals("StretchPolarPlaneStrainMicroplane")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new StretchPolarPlaneStrainMicroplane();
									model.add(anl);
								}
							} else if (text.equals("StretchPolarPlaneStress")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new StretchPolarPlaneStress();
									model.add(anl);
								}
							} else if (text.equals("StretchPolarPlaneStrain")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new StretchPolarPlaneStrain();
									model.add(anl);
								}
							} else if (text.equals("LineStretch")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new LineStretch();
									model.add(anl);
								}
							} else if (text.equals("PlaneTruss")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new PlaneTruss();
									model.add(anl);
								}
							} else if (text.equals("Beam")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new Beam();
									model.add(anl);
								}
							} else if (text.equals("Grid")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new Grid();
									model.add(anl);
								}
							} else if (text.equals("PlaneFrame")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new PlaneFrame();
									model.add(anl);
								}
							} else if (text.equals("SpaceTruss")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new SpaceTruss();
									model.add(anl);
								}
							} else if (text.equals("SpaceFrame")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new SpaceFrame();
									model.add(anl);
								}
							} else if (text.equals("Solid")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new Solid();
									model.add(anl);
								}
							} else if (text.equals("SolidMfree")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new SolidMfree();
									model.add(anl);
								}
							} else if (text.equals("Line_1D")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new Line_1D();
									model.add(anl);
								}
							} else if (text.equals("Line_2D")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new Line_2D();
									model.add(anl);
								}
							} else if (text.equals("Line_3D")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new Line_3D();
									model.add(anl);
								}
							} else if (text.equals("ReissnerMindlinPlaneShell")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new ReissnerMindlinPlaneShell();
									model.add(anl);
								}
							} else if (text.equals("DiscreteKirchhoffQuadrilateralShell")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new DiscreteKirchhoffQuadrilateralShell();
									model.add(anl);
								}
							} else if (text.equals("DiscreteKirchhoffTriangularShell")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new DiscreteKirchhoffTriangularShell();
									model.add(anl);
								}
							} else if (text.equals("MZCPlaneShell")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new MZCPlaneShell();
									model.add(anl);
								}
							} else if (text.equals("CKZPlaneShell")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new CKZPlaneShell();
									model.add(anl);
								}
							} else if (text.equals("DiscreteKirchhoffQuadrilateralPlate")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new DiscreteKirchhoffQuadrilateralPlate();
									model.add(anl);
								}
							} else if (text.equals("DiscreteKirchhoffTriangularPlate")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new DiscreteKirchhoffTriangularPlate();
									model.add(anl);
								}
							} else if (text.equals("HeatTransfer_1D")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new HeatTransfer_1D();
									model.add(anl);
								}
							} else if (text.equals("HeatTransfer_2D")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new HeatTransfer_2D();
									model.add(anl);
								}
							} else if (text.equals("HeatTransfer_3D")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new HeatTransfer_3D();
									model.add(anl);
								}

							} else if (text.equals("BemPlaneStrain")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new BemPlaneStrain();
									model.add(anl);
								}

							} else if (text.equals("BemSolid")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new BemSolid();
									model.add(anl);
								}

							} else if (text.equals("Bond_1D")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new Bond_1D();
									model.add(anl);
								}

							} else if (text.equals("Bond_2D")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new Bond_2D();
									model.add(anl);
								}

							} else if (text.equals("Bond_3D")) {
								if (model.getAnalysisModel(text) == null) {
									anl = new Bond_3D();
									model.add(anl);
								}
							} else if (text.equals("Contact_1D")) {
								if (model.getAnalysisModel(text) == null) {
									// anl = new Contact_1D();
									// model.add(anl);
								}
							} else {
								throw new Exception("Invalid AnalysisModel Element");
							}
							elm.setAnalysisModel(model.getAnalysisModel(text));
						} // end of Read "<AnalysisModel>"

						// Read "<ValuesInterpolationFrom ...>"
						xmlElement = elementNode.getFirstChildWithName(new QName(ns, "ValuesInterpolationFrom"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							if (text.equals("Element")) {
								((GFemElement) elm).setElementValues("VALUES_INTERPOLATION_FROM_ELEMENT", true);
							} else if (text.equals("ElementValue")) {
								((GFemElement) elm).setElementValues("VALUES_INTERPOLATION_FROM_ELEMENT", false);
							} else {
								throw new Exception("Invalid ValueInterpolationFrom Element");
							}
						} // end of Read "<ValuesInterpolationFrom>"

						// Read "<BoundaryInformation ...>"
						xmlElement = elementNode.getFirstChildWithName(new QName(ns, "BoundaryInformation"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
							ArrayList<Integer> boundaryInformation = new ArrayList<Integer>();
							while (stk.hasMoreTokens()) {
								boundaryInformation.add(Integer.parseInt(stk.nextToken()));
							}
							elm.setElementValues("BOUNDARY_INFORMATION", boundaryInformation);
						}
						// end of Read "<BoundaryInformation ...>"

						// Read "<GlobalElement ...>"
						xmlElement = elementNode.getFirstChildWithName(new QName(ns, "GlobalElement"));
						if (!(xmlElement == null)) {
							text = xmlElement.getText().trim();
							// elm.setElementValues("GLOBAL_ELEMENT",
							// Integer.parseInt(text));
							elm.setElementValues("GLOBAL_ELEMENT", text);
						}
						// end of Read "<GlobalElement ...>"

						// Read <ElementNodeValues>
						xmlElement = elementNode.getFirstChildWithName(new QName(ns, "ElementNodeValues"));
						if (!(xmlElement == null)) {
							Iterator elmNodeValIter = xmlElement.getChildElements();
							while (elmNodeValIter.hasNext()) {
								OMElement elmNodeVal = (OMElement) elmNodeValIter.next();

								// Read <Liberations>
								if (!(elmNodeVal == null) && (elmNodeVal.getLocalName().trim().equals("Liberations"))) {
									ElementNode elmNode = elm.getNode(elmNodeVal.getAttributeValue(new QName(null, "node")).trim());
									text = elmNodeVal.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									BooleanPointValues bpv = new BooleanPointValues();
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										bpv.addPointValue(Boolean.parseBoolean(stk.nextToken()));
									}
									elmNode.getElementNodeValues().put(ElementNode.LIBERATIONS, bpv);
								} // End of <Liberations>

								// Read <ElmPreDisplacements>
								if (!(elmNodeVal == null) && (elmNodeVal.getLocalName().trim().equals("ElmPreDisplacements"))) {
									ElementNode elmNode = elm.getNode(elmNodeVal.getAttributeValue(new QName(null, "node")).trim());
									text = elmNodeVal.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									DoublePointValues dpv = new DoublePointValues();
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										dpv.addPointValue(Double.parseDouble(stk.nextToken()));
									}
									elmNode.getElementNodeValues().put(ElementNode.ELEMENT_PRE_STATE_VARIABLE, dpv);
								} // End of <ElmPreDisplacements>

							}
						} // end of Read "<ElementNodeValues>"

						// Read <TractionPrescribed>
						xmlElement = elementNode.getFirstChildWithName(new QName(ns, "TractionPrescribed"));
						if (!(xmlElement == null)) {
							Iterator elmNodeValIter = xmlElement.getChildElements();
							while (elmNodeValIter.hasNext()) {
								OMElement elmNodeVal = (OMElement) elmNodeValIter.next();

								// Read <ElmBemNode>
								if (!(elmNodeVal == null) && (elmNodeVal.getLocalName().trim().equals("ElmBemNode"))) {
									ElementNode elmNode = elm.getNode(elmNodeVal.getAttributeValue(new QName(null, "BemNode")).trim());
									text = elmNodeVal.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									BooleanPointValues bpv = new BooleanPointValues();
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										bpv.addPointValue(Boolean.parseBoolean(stk.nextToken()));
									}
									elmNode.getElementNodeValues().put(ElementNode.TRACTION_PRESCRIBED, bpv);
								} // End of <ElmBemNode>

							}
						} // end of Read "<TractionPrescribed>"

						if ((model instanceof MfreeModel) && (elm instanceof QuadrilateralCell || elm instanceof HexahedralCell)) {
							((MfreeModel) model).addMfreeElement(elm);
						} else {
							model.add(elm);
						}
					} // end of each Element
				} // end of while (ElementListIter.hasNext())
			} // end of ElementListElement
		} catch (Exception e) {
			System.out.println("Error fill Elements list.");
		}

	}

	/**
	 * This method fill the loadings.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	@SuppressWarnings("unchecked")
	public void fillLoadingsFromFile(String fileName) throws Exception {
		// All the classes which will be instantiated are declared here
		Node node;

		Element elm;

		FEMLoading load;

		LoadCombination loadComb;

		ScalarFunction scalarFunction;

		LoadCase loadCas;

		PointLoad ptLoad;

		ElementLoad elmLoad;

		// ***********************************************************************************************************
		// do a xml schema validation with sax.
		// see: http://www.herongyang.com/xml/xsd_validation.html
		// or see:
		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
		// ***********************************************************************************************************
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();
			String text;

			OMElement xmlElement;

			// ***TAGS FOR LOADING DATA INPUT***
			// Read "<LoadingList ...>"
			OMElement loadingListElement = root.getFirstChildWithName(new QName(ns, "LoadingList"));
			if (!(loadingListElement == null)) {
				Iterator loadingListIter = loadingListElement.getChildElements();
				while (loadingListIter.hasNext()) {
					OMElement loadingNode = (OMElement) loadingListIter.next();
					// read each Loading
					if (!(loadingNode == null) && (loadingNode.getLocalName().trim().equals("Loading"))) {
						load = new FEMLoading();
						load.setLabel(loadingNode.getAttributeValue(new QName(null, "label")).trim());
						// read all Loads
						Iterator loadIter = loadingNode.getChildElements();
						while (loadIter.hasNext()) {
							// Read each "<NodeLoad ...>"
							xmlElement = (OMElement) loadIter.next();
							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("NodeLoad"))) {
								text = xmlElement.getText().trim();
								node = model.getNode(xmlElement.getAttributeValue(new QName(null, "node")).trim());
								StringTokenizer stk = new StringTokenizer(text, " ");
								DoublePointValues dpv = new DoublePointValues();
								int cont = stk.countTokens();
								for (int i = 0; i < cont; i++) {
									dpv.addPointValue(Double.parseDouble(stk.nextToken()));
								}
								load.setNodalValues(node, dpv);
							} // end of Read each "<NodeLoad ...>"

							// Read <InitialEquivalentNodalLoad>
							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("InitialEquivalentNodalLoad"))) {
								Element elmElm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
								InitialEquivalentNodalLoad iniEqLoad = new InitialEquivalentNodalLoad();
								iniEqLoad.setElement(elmElm);
								iniEqLoad.setNodeLabel(xmlElement.getAttributeValue(new QName(null, "node")).trim());
								text = xmlElement.getText().trim();
								StringTokenizer stk = new StringTokenizer(text, " ");
								DoublePointValues dpv = new DoublePointValues();
								int cont = stk.countTokens();
								for (int i = 0; i < cont; i++) {
									dpv.addPointValue(Double.parseDouble(stk.nextToken()));
								}
								iniEqLoad.setLoad(dpv);
								load.addInitialEquivalentNodalLoad(iniEqLoad);
							} // End of <InitialEquivalentNodalLoad>

							// Read each "<PointLoad ...>"
							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("PointLoad"))) {
								text = xmlElement.getText().trim();
								elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
								ptLoad = new PointLoad();
								OMElement coords = xmlElement.getFirstChildWithName(new QName(ns, "Point"));
								if (!(coords == null)) {
									text = coords.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									double x = Double.parseDouble(stk.nextToken());
									double y = Double.parseDouble(stk.nextToken());
									double z = Double.parseDouble(stk.nextToken());
									ptLoad.setCoord(new IPoint3d(x, y, z));
								}
								OMElement loadValue = xmlElement.getFirstChildWithName(new QName(ns, "Load"));
								if (!(loadValue == null)) {
									text = loadValue.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									DoublePointValues dpv = new DoublePointValues();
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										dpv.addPointValue(Double.parseDouble(stk.nextToken()));
									}
									ptLoad.setLoad(dpv);
								}
								load.addPointLoad(elm, ptLoad);
							} // end of Read each "<PointLoad ...>"

							// Read each "<LineLoad ...>"
							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("LineLoad"))) {
								text = xmlElement.getText().trim();
								elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
								elmLoad = new ElementLineLoad();
								Iterator elmLoadIter = xmlElement.getChildElements();
								while (elmLoadIter.hasNext()) {
									OMElement xmlElement2 = (OMElement) elmLoadIter.next();
									if (!(xmlElement2 == null) && (xmlElement2.getLocalName().trim().equals("PointLoad"))) {
										text = xmlElement2.getText().trim();
										ptLoad = new PointLoad();
										OMElement coords = xmlElement2.getFirstChildWithName(new QName(ns, "Point"));
										if (!(coords == null)) {
											text = coords.getText().trim();
											StringTokenizer stk = new StringTokenizer(text, " ");
											double x = Double.parseDouble(stk.nextToken());
											double y = Double.parseDouble(stk.nextToken());
											double z = Double.parseDouble(stk.nextToken());
											ptLoad.setCoord(new IPoint3d(x, y, z));
										}
										OMElement loadValue = xmlElement2.getFirstChildWithName(new QName(ns, "Load"));
										if (!(loadValue == null)) {
											text = loadValue.getText().trim();
											StringTokenizer stk = new StringTokenizer(text, " ");
											DoublePointValues dpv = new DoublePointValues();
											int cont = stk.countTokens();
											for (int i = 0; i < cont; i++) {
												dpv.addPointValue(Double.parseDouble(stk.nextToken()));
											}
											ptLoad.setLoad(dpv);
										}
										elmLoad.add(ptLoad);
									}
								}
								elmLoad.initShape();
								load.addLineLoad(elm, elmLoad);
							} // end of Read each "<LineLoad ...>"

							// Read each "<AreaLoad ...>"
							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("AreaLoad"))) {
								text = xmlElement.getText().trim();
								elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
								elmLoad = new ElementAreaLoad();
								Iterator elmLoadIter = xmlElement.getChildElements();
								while (elmLoadIter.hasNext()) {
									OMElement xmlElement2 = (OMElement) elmLoadIter.next();
									if (!(xmlElement2 == null) && (xmlElement2.getLocalName().trim().equals("PointLoad"))) {
										text = xmlElement2.getText().trim();
										ptLoad = new PointLoad();
										OMElement coords = xmlElement2.getFirstChildWithName(new QName(ns, "Point"));
										if (!(coords == null)) {
											text = coords.getText().trim();
											StringTokenizer stk = new StringTokenizer(text, " ");
											double x = Double.parseDouble(stk.nextToken());
											double y = Double.parseDouble(stk.nextToken());
											double z = Double.parseDouble(stk.nextToken());
											ptLoad.setCoord(new IPoint3d(x, y, z));
										}
										OMElement loadValue = xmlElement2.getFirstChildWithName(new QName(ns, "Load"));
										if (!(loadValue == null)) {
											text = loadValue.getText().trim();
											StringTokenizer stk = new StringTokenizer(text, " ");
											DoublePointValues dpv = new DoublePointValues();
											int cont = stk.countTokens();
											for (int i = 0; i < cont; i++) {
												dpv.addPointValue(Double.parseDouble(stk.nextToken()));
											}
											ptLoad.setLoad(dpv);
										}
										elmLoad.add(ptLoad);
									}
								}
								elmLoad.initShape();
								load.addAreaLoad(elm, elmLoad);
							} // end of Read each "<AreaLoad ...>"

							// Read each "<VolumeLoad ...>"
							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("VolumeLoad"))) {
								text = xmlElement.getText().trim();
								elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
								elmLoad = new ElementVolumeLoad();
								Iterator elmLoadIter = xmlElement.getChildElements();
								while (elmLoadIter.hasNext()) {
									OMElement xmlElement2 = (OMElement) elmLoadIter.next();
									if (!(xmlElement2 == null) && (xmlElement2.getLocalName().trim().equals("PointLoad"))) {
										text = xmlElement2.getText().trim();
										ptLoad = new PointLoad();
										OMElement coords = xmlElement2.getFirstChildWithName(new QName(ns, "Point"));
										if (!(coords == null)) {
											text = coords.getText().trim();
											StringTokenizer stk = new StringTokenizer(text, " ");
											double x = Double.parseDouble(stk.nextToken());
											double y = Double.parseDouble(stk.nextToken());
											double z = Double.parseDouble(stk.nextToken());
											ptLoad.setCoord(new IPoint3d(x, y, z));
										}
										OMElement loadValue = xmlElement2.getFirstChildWithName(new QName(ns, "Load"));
										if (!(loadValue == null)) {
											text = loadValue.getText().trim();
											StringTokenizer stk = new StringTokenizer(text, " ");
											DoublePointValues dpv = new DoublePointValues();
											int cont = stk.countTokens();
											for (int i = 0; i < cont; i++) {
												dpv.addPointValue(Double.parseDouble(stk.nextToken()));
											}
											ptLoad.setLoad(dpv);
										}
										elmLoad.add(ptLoad);
									}
								}
								elmLoad.initShape();
								load.addVolumeLoad(elm, elmLoad);
							} // end of Read each "<AreaLoad ...>"

							// Read each "<ThermalLoad ...>"
							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("ThermalLoad"))) {
								text = xmlElement.getText().trim();
								elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
								StringTokenizer stk = new StringTokenizer(text, " ");
								DoublePointValues dpv = new DoublePointValues();
								int cont = stk.countTokens();
								for (int i = 0; i < cont; i++) {
									dpv.addPointValue(Double.parseDouble(stk.nextToken()));
								}
								load.setElmThermalLoad(elm, dpv);
							} // end of Read each "<ThermalLoad ...>"

						} // end of while (loadIter.hasNext())
						model.add(load);
					} // end of each Loading
				} // end of while (LoadingListIter.hasNext())
			} // end of LoadingListElement

			// ***TAGS FOR LOADCOMBINATIONS DATA INPUT***

			// Read "<ScalarFunctions ...>"
			OMElement scalarFunctionsElement = root.getFirstChildWithName(new QName(ns, "ScalarFunctions"));
			if (!(scalarFunctionsElement == null)) {
				Iterator scalarFunctionsIter = scalarFunctionsElement.getChildElements();
				while (scalarFunctionsIter.hasNext()) {
					OMElement scalarFunctionNode = (OMElement) scalarFunctionsIter.next();
					// read each ScalarFunction
					if (!(scalarFunctionNode == null) && (scalarFunctionNode.getLocalName().trim().equals("ScalarFunction"))) {
						text = scalarFunctionNode.getAttributeValue(new QName(null, "type")).trim();
						String label = scalarFunctionNode.getAttributeValue(new QName(null, "label")).trim();
						scalarFunction = null;
						if (text.equals("ConstantFunction")) {
							if (model.getScalarFunction(label) == null) {
								scalarFunction = new ConstantFunction();
							}
						} else if (text.equals("RampFunction")) {
							if (model.getScalarFunction(label) == null) {
								scalarFunction = new RampFunction();
							}
						} else if (text.equals("HarmonicFunction")) {
							if (model.getScalarFunction(label) == null) {
								scalarFunction = new HarmonicFunction();
							}
						} else {
							throw new Exception("Invalid ScalarFunction Element");
						}
						scalarFunction.setLabel(label);

						// Read "<Amplitude>"
						xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "Amplitude"));
						if (!(xmlElement == null)) {
							scalarFunction.setAmplitude(Double.parseDouble(xmlElement.getText().trim()));
						} // end of Read "<Amplitude>"

						// Read "<PhaseAngle>"
						xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "PhaseAngle"));
						if (!(xmlElement == null)) {
							scalarFunction.setPhaseAngle(Double.parseDouble(xmlElement.getText().trim()));
						} // end of Read "<PhaseAngle>"

						// Read "<Period>"
						xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "Period"));
						if (!(xmlElement == null)) {
							scalarFunction.setPeriod(Double.parseDouble(xmlElement.getText().trim()));
						} // end of Read "<Period>"

						// Read "<Frequency>"
						xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "Frequency"));
						if (!(xmlElement == null)) {
							((HarmonicFunction) scalarFunction).setFrequency(Double.parseDouble(xmlElement.getText().trim()));
						} // end of Read "<Frequency>"

						// Read "<EndAmplitude>"
						xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "EndAmplitude"));
						if (!(xmlElement == null)) {
							((RampFunction) scalarFunction).setEndAmplitude(Double.parseDouble(xmlElement.getText().trim()));
						} // end of Read "<EndAmplitude>"

						// Read "<Duration>"
						xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "Duration"));
						if (!(xmlElement == null)) {
							((RampFunction) scalarFunction).setDuration(Double.parseDouble(xmlElement.getText().trim()));
						} // end of Read "<Duration>"

						// Read "<FunctionStart>"
						xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "FunctionStart"));
						if (!(xmlElement == null)) {
							scalarFunction.setStart(Double.parseDouble(xmlElement.getText().trim()));
						} // end of Read "<FunctionStart>"

						// Read "<FunctionEnd>"
						xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "FunctionEnd"));
						if (!(xmlElement == null)) {
							scalarFunction.setEnd(Double.parseDouble(xmlElement.getText().trim()));
						} // end of Read "<FunctionEnd>"

						model.add(scalarFunction);
					} // end of read each ScalarFunction
				} // end of while (scalarFunctionsIter.hasNext())
			} // end of scalarFunctionsElement

			// Read "<LoadCombinations ...>"
			OMElement loadCombinationsElement = root.getFirstChildWithName(new QName(ns, "LoadCombinations"));
			if (!(loadCombinationsElement == null)) {
				Iterator loadCombinationIter = loadCombinationsElement.getChildElements();
				while (loadCombinationIter.hasNext()) {
					OMElement loadCombinationNode = (OMElement) loadCombinationIter.next();
					// read each LoadCombination
					if (!(loadCombinationNode == null) && (loadCombinationNode.getLocalName().trim().equals("LoadCombination"))) {
						loadCas = null;
						loadComb = new LoadCombination();
						loadComb.setLabel(loadCombinationNode.getAttributeValue(new QName(null, "label")).trim());
						// read all LoadCases
						Iterator loadCaseIter = loadCombinationNode.getChildElements();
						while (loadCaseIter.hasNext()) {
							// Read each "<LoadCase ...>"
							xmlElement = (OMElement) loadCaseIter.next();
							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("LoadCase"))) {
								text = xmlElement.getText().trim();
								loadCas = new LoadCase();
								loadCas.setLabel(xmlElement.getAttributeValue(new QName(null, "loading")).trim());
								loadCas.setIsIncremental(Boolean.parseBoolean(xmlElement.getAttributeValue(new QName(null, "inc")).trim()));
								loadCas.setScalarFunction(model.getScalarFunction(xmlElement.getAttributeValue(new QName(null, "scalarFunction")).trim()));
								loadComb.add(loadCas);
							} // end of Read each "<LoadCase ...>"
						} // end of while (LoadCaseIter.hasNext()) {
						model.add(loadComb);
					} // end of each LoadCombination
				} // end of while (LoadCombinationIter.hasNext()) {
			} // end of LoadCombinationsElement
		} catch (Exception e) {
			System.out.println("Error fill loadings.");
		}
	}

	/**
	 * This method fill the loadings.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	@SuppressWarnings("unchecked")
	public void fillInfluenceLineLoadingsFromFile(String fileName) throws Exception {
		// All the classes which will be instantiated are declared here
		Node node;

		Element elm;

		FEMLoading load = new FEMLoading();

		LoadCombination loadComb;

		ScalarFunction scalarFunction;

		LoadCase loadCas;

		PointLoad ptLoad;

		ElementLoad elmLoad;

		int cont = 1;
		double nx = ((InfluenceLine) solution).getIncrement();
		if(nx>1.0){
			nx=1.0;
		}
		for (int i = 0; i < ((InfluenceLine) solution).getLoadingPath().length; i++) {
			String barLabel = ((InfluenceLine) solution).getLoadingPath()[i];
			FrameElement e = (FrameElement) model.getElement(barLabel);

			double length = e.getLength();
			double dx = length*nx;
			int nInc = (int) (length / dx);

			double[] sections = null;
			if (((InfluenceLine) solution).getSectionsMap().containsKey(barLabel)) {
				sections = ((InfluenceLine) solution).getSectionsMap().get(barLabel);
			}

			int secCont = 0;
			for (int j = 0; j <= nInc; j++) {
				PointLoad pL;
				double x = (double) ((j) * dx);
				double y = 0.0;
				double z = 0.0;

				if (sections != null) {
					while (secCont < sections.length && x >= sections[secCont]) {
						pL = new PointLoad();
						pL.setCoord(new IPoint3d(sections[secCont] - 0.001, y, z));
						model.add(this.addMovingLoading(e, pL, cont));
						((InfluenceLine) solution).getElmKeys().add(e.getLabel());
						((InfluenceLine) solution).getSection().add(pL.getCoord().getX());
						cont++;

						pL = new PointLoad();
						pL.setCoord(new IPoint3d(sections[secCont], y, z));
						model.add(this.addMovingLoading(e, pL, cont));
						((InfluenceLine) solution).getElmKeys().add(e.getLabel());
						((InfluenceLine) solution).getSection().add(pL.getCoord().getX());
						cont++;

						pL = new PointLoad();
						pL.setCoord(new IPoint3d(sections[secCont] + 0.001, y, z));
						model.add(this.addMovingLoading(e, pL, cont));
						((InfluenceLine) solution).getElmKeys().add(e.getLabel());
						((InfluenceLine) solution).getSection().add(pL.getCoord().getX());
						cont++;

						secCont++;

					}
				}

				pL = new PointLoad();
				pL.setCoord(new IPoint3d(x, y, z));

				model.add(this.addMovingLoading(e, pL, cont));

				((InfluenceLine) solution).getElmKeys().add(e.getLabel());
				((InfluenceLine) solution).getSection().add(pL.getCoord().getX());

				cont++;
			}

		}

		scalarFunction = new ConstantFunction();
		scalarFunction.setAmplitude(1.0);
		model.add(scalarFunction);

		for (int i = 0; i < (cont - 1); i++) {
			LoadCombination lC = new LoadCombination();
			lC.setLabel("LoadingCombination-" + (i + 1));
			LoadCase loadCase = new LoadCase();
			loadCase.setLabel("loading-" + (i + 1));
			loadCase.setIsIncremental(true);
			loadCase.setScalarFunction(scalarFunction);
			lC.add(loadCase);
			model.add(lC);
		}

	}

	private FEMLoading addMovingLoading(Element e, PointLoad pL, int cont){
		FEMLoading load = new FEMLoading();
		load.setLabel("loading-" + cont);
		
		AnalysisModel anlModel = this.model.getGlobalAnalysisModel();
		DoublePointValues dpv = new DoublePointValues();
		if(anlModel instanceof PlaneFrame){
			dpv.addPointValue(0.0);
			dpv.addPointValue(-1.0);
			dpv.addPointValue(0.0);
		} else if(anlModel instanceof Beam){
			dpv.addPointValue(-1.0);
			dpv.addPointValue(0.0);
		} else if(anlModel instanceof PlaneTruss){
			dpv.addPointValue(0.0);
			dpv.addPointValue(-1.0);
		} else if(anlModel instanceof Grid){
			dpv.addPointValue(-1.0);
			dpv.addPointValue(0.0);
			dpv.addPointValue(0.0);
		} else if(anlModel instanceof SpaceTruss){
			dpv.addPointValue(0.0);
			dpv.addPointValue(-1.0);
			dpv.addPointValue(0.0);
		} else if(anlModel instanceof SpaceFrame){
			dpv.addPointValue(0.0);
			dpv.addPointValue(-1.0);
			dpv.addPointValue(0.0);
			dpv.addPointValue(0.0);
			dpv.addPointValue(0.0);
			dpv.addPointValue(0.0);
		}
		pL.setLoad(dpv);
		load.addPointLoad(e, pL);
		
		return load;
	}
	
	
	/**
	 * This method fill the restraints.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	@SuppressWarnings("unchecked")
	public void fillRestraintsFromFile(String fileName) throws Exception {
		// All the classes which will be instantiated are declared here
		Node node;

		Element elm;

		FEMValues restraint;

		ValueCombination restraintComb;

		// ScalarFunction scalarFunction;

		ValueCase restraintCas;

		PointValue ptRestraint;

		ElementValue elmRestraint;

		// ***********************************************************************************************************
		// do a xml schema validation with sax.
		// see: http://www.herongyang.com/xml/xsd_validation.html
		// or see:
		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
		// ***********************************************************************************************************
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();
			String text;

			OMElement xmlElement;

			// ***TAGS FOR RESTRAINTs DATA INPUT***
			// Read "<RestraintsList ...>"
			OMElement restraintsListElement = root.getFirstChildWithName(new QName(ns, "RestraintsList"));
			if (!(restraintsListElement == null)) {
				Iterator restraintsListIter = restraintsListElement.getChildElements();
				while (restraintsListIter.hasNext()) {
					OMElement restraintsNode = (OMElement) restraintsListIter.next();
					// read each Restraints
					if (!(restraintsNode == null) && (restraintsNode.getLocalName().trim().equals("GeneralRestraints"))) {
						restraint = new FEMValues();
						restraint.setLabel(restraintsNode.getAttributeValue(new QName(null, "label")).trim());
						// read all Restraints
						Iterator restraintIter = restraintsNode.getChildElements();
						while (restraintIter.hasNext()) {
							// Read each "<NodeRestraint ...>"
							xmlElement = (OMElement) restraintIter.next();
							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("NodeRestraint"))) {
								text = xmlElement.getText().trim();
								node = model.getNode(xmlElement.getAttributeValue(new QName(null, "node")).trim());
								StringTokenizer stk = new StringTokenizer(text, " ");
								DoublePointValues dpv = new DoublePointValues();
								int cont = stk.countTokens();
								for (int i = 0; i < cont; i++) {
									dpv.addPointValue(Double.parseDouble(stk.nextToken()));
								}
								restraint.setNodalValues(node, dpv);
							} // end of Read each "<NodeRestraint ...>"

							// Read <InitialEquivalentNodalRestraint>
							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("InitialEquivalentNodalRestraint"))) {
								Element elmElm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
								InitialEquivalentNodalValue iniEqRestraint = new InitialEquivalentNodalValue();
								iniEqRestraint.setElement(elmElm);
								iniEqRestraint.setNodeLabel(xmlElement.getAttributeValue(new QName(null, "node")).trim());
								text = xmlElement.getText().trim();
								StringTokenizer stk = new StringTokenizer(text, " ");
								DoublePointValues dpv = new DoublePointValues();
								int cont = stk.countTokens();
								for (int i = 0; i < cont; i++) {
									dpv.addPointValue(Double.parseDouble(stk.nextToken()));
								}
								iniEqRestraint.setValue(dpv);
								restraint.addInitialEquivalentNodalValue(iniEqRestraint);
							} // End of <InitialEquivalentNodalRestraint>

							// Read each "<PointRestraint ...>"
							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("PointRestraint"))) {
								text = xmlElement.getText().trim();
								elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
								ptRestraint = new PointValue();
								OMElement coords = xmlElement.getFirstChildWithName(new QName(ns, "Point"));
								if (!(coords == null)) {
									text = coords.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									double x = Double.parseDouble(stk.nextToken());
									double y = Double.parseDouble(stk.nextToken());
									double z = Double.parseDouble(stk.nextToken());
									ptRestraint.setCoord(new IPoint3d(x, y, z));
								}
								OMElement restraintValue = xmlElement.getFirstChildWithName(new QName(ns, "Restraint"));
								if (!(restraintValue == null)) {
									text = restraintValue.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " ");
									DoublePointValues dpv = new DoublePointValues();
									int cont = stk.countTokens();
									for (int i = 0; i < cont; i++) {
										dpv.addPointValue(Double.parseDouble(stk.nextToken()));
									}
									ptRestraint.setValue(dpv);
								}
								restraint.addPointValue(elm, ptRestraint);
							} // end of Read each "<PointRestraint ...>"

							// Read each "<LineRestraint ...>"
							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("LineRestraint"))) {
								text = xmlElement.getText().trim();
								elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
								elmRestraint = new ElementLineValue();
								Iterator elmLoadIter = xmlElement.getChildElements();
								while (elmLoadIter.hasNext()) {
									OMElement xmlElement2 = (OMElement) elmLoadIter.next();
									if (!(xmlElement2 == null) && (xmlElement2.getLocalName().trim().equals("PointRestraint"))) {
										text = xmlElement2.getText().trim();
										ptRestraint = new PointValue();
										OMElement coords = xmlElement2.getFirstChildWithName(new QName(ns, "PointRest"));
										if (!(coords == null)) {
											text = coords.getText().trim();
											StringTokenizer stk = new StringTokenizer(text, " ");
											double x = Double.parseDouble(stk.nextToken());
											double y = Double.parseDouble(stk.nextToken());
											double z = Double.parseDouble(stk.nextToken());
											ptRestraint.setCoord(new IPoint3d(x, y, z));
										}
										OMElement restraintValue = xmlElement2.getFirstChildWithName(new QName(ns, "Restraint"));
										if (!(restraintValue == null)) {
											text = restraintValue.getText().trim();
											StringTokenizer stk = new StringTokenizer(text, " ");
											DoublePointValues dpv = new DoublePointValues();
											int cont = stk.countTokens();
											for (int i = 0; i < cont; i++) {
												dpv.addPointValue(Double.parseDouble(stk.nextToken()));
											}
											ptRestraint.setValue(dpv);
										}
										elmRestraint.add(ptRestraint);
									}
								}
								elmRestraint.initShape();
								restraint.addLineValue(elm, elmRestraint);
							} // end of Read each "<LineRestraint ...>"

							// Read each "<AreaRestraint ...>"
							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("AreaRestraint"))) {
								text = xmlElement.getText().trim();
								elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
								elmRestraint = new ElementAreaValue();
								Iterator elmLoadIter = xmlElement.getChildElements();
								while (elmLoadIter.hasNext()) {
									OMElement xmlElement2 = (OMElement) elmLoadIter.next();
									if (!(xmlElement2 == null) && (xmlElement2.getLocalName().trim().equals("PointRestraint"))) {
										text = xmlElement2.getText().trim();
										ptRestraint = new PointValue();
										OMElement coords = xmlElement2.getFirstChildWithName(new QName(ns, "Point"));
										if (!(coords == null)) {
											text = coords.getText().trim();
											StringTokenizer stk = new StringTokenizer(text, " ");
											double x = Double.parseDouble(stk.nextToken());
											double y = Double.parseDouble(stk.nextToken());
											double z = Double.parseDouble(stk.nextToken());
											ptRestraint.setCoord(new IPoint3d(x, y, z));
										}
										OMElement loadValue = xmlElement2.getFirstChildWithName(new QName(ns, "Restraint"));
										if (!(loadValue == null)) {
											text = loadValue.getText().trim();
											StringTokenizer stk = new StringTokenizer(text, " ");
											DoublePointValues dpv = new DoublePointValues();
											int cont = stk.countTokens();
											for (int i = 0; i < cont; i++) {
												dpv.addPointValue(Double.parseDouble(stk.nextToken()));
											}
											ptRestraint.setValue(dpv);
										}
										elmRestraint.add(ptRestraint);
									}
								}
								elmRestraint.initShape();
								restraint.addAreaValue(elm, elmRestraint);
							} // end of Read each "<AreaRestraint ...>"

							// Read each "<VolumeRestraint ...>"
							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("VolumeRestraint"))) {
								text = xmlElement.getText().trim();
								elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
								elmRestraint = new ElementVolumeValue();
								Iterator elmLoadIter = xmlElement.getChildElements();
								while (elmLoadIter.hasNext()) {
									OMElement xmlElement2 = (OMElement) elmLoadIter.next();
									if (!(xmlElement2 == null) && (xmlElement2.getLocalName().trim().equals("PointRestraint"))) {
										text = xmlElement2.getText().trim();
										ptRestraint = new PointValue();
										OMElement coords = xmlElement2.getFirstChildWithName(new QName(ns, "Point"));
										if (!(coords == null)) {
											text = coords.getText().trim();
											StringTokenizer stk = new StringTokenizer(text, " ");
											double x = Double.parseDouble(stk.nextToken());
											double y = Double.parseDouble(stk.nextToken());
											double z = Double.parseDouble(stk.nextToken());
											ptRestraint.setCoord(new IPoint3d(x, y, z));
										}
										OMElement loadValue = xmlElement2.getFirstChildWithName(new QName(ns, "Restraint"));
										if (!(loadValue == null)) {
											text = loadValue.getText().trim();
											StringTokenizer stk = new StringTokenizer(text, " ");
											DoublePointValues dpv = new DoublePointValues();
											int cont = stk.countTokens();
											for (int i = 0; i < cont; i++) {
												dpv.addPointValue(Double.parseDouble(stk.nextToken()));
											}
											ptRestraint.setValue(dpv);
										}
										elmRestraint.add(ptRestraint);
									}
								}
								elmRestraint.initShape();
								restraint.addVolumeValue(elm, elmRestraint);
							} // end of Read each "<VolumeRestraint ...>"

						} // end of while (loadIter.hasNext())
						((GFemModel) model).add(restraint);
					} // end of each Restraint
				} // end of while (LoadingListIter.hasNext())
			} // end of RestraintsListElement

			// ***TAGS FOR RESTRAINTCOMBINATIONS DATA INPUT***

			// Read "<ScalarFunctions ...>"
			// OMElement scalarFunctionsElement = root.getFirstChildWithName(new
			// QName(ns, "ScalarFunctions"));
			// if (!(scalarFunctionsElement == null)) {
			// Iterator scalarFunctionsIter =
			// scalarFunctionsElement.getChildElements();
			// while (scalarFunctionsIter.hasNext()) {
			// OMElement scalarFunctionNode = (OMElement)
			// scalarFunctionsIter.next();
			// // read each ScalarFunction
			// if (!(scalarFunctionNode == null) &&
			// (scalarFunctionNode.getLocalName().trim().equals("ScalarFunction")))
			// {
			// text = scalarFunctionNode.getAttributeValue(new QName(null,
			// "type")).trim();
			// String label = scalarFunctionNode.getAttributeValue(new
			// QName(null, "label")).trim();
			// scalarFunction = null;
			// if (text.equals("ConstantFunction")) {
			// if (model.getScalarFunction(label) == null) {
			// scalarFunction = new ConstantFunction();
			// }
			// } else if (text.equals("RampFunction")) {
			// if (model.getScalarFunction(label) == null) {
			// scalarFunction = new RampFunction();
			// }
			// } else if (text.equals("HarmonicFunction")) {
			// if (model.getScalarFunction(label) == null) {
			// scalarFunction = new HarmonicFunction();
			// }
			// } else {
			// throw new Exception("Invalid ScalarFunction Element");
			// }
			// scalarFunction.setLabel(label);
			//
			// // Read "<Amplitude>"
			// xmlElement = scalarFunctionNode.getFirstChildWithName(new
			// QName(ns, "Amplitude"));
			// if (!(xmlElement == null)) {
			// scalarFunction.setAmplitude(Double.parseDouble(xmlElement.getText().trim()));
			// } // end of Read "<Amplitude>"
			//
			// // Read "<PhaseAngle>"
			// xmlElement = scalarFunctionNode.getFirstChildWithName(new
			// QName(ns, "PhaseAngle"));
			// if (!(xmlElement == null)) {
			// scalarFunction.setPhaseAngle(Double.parseDouble(xmlElement.getText().trim()));
			// } // end of Read "<PhaseAngle>"
			//
			// // Read "<Period>"
			// xmlElement = scalarFunctionNode.getFirstChildWithName(new
			// QName(ns, "Period"));
			// if (!(xmlElement == null)) {
			// scalarFunction.setPeriod(Double.parseDouble(xmlElement.getText().trim()));
			// } // end of Read "<Period>"
			//
			// // Read "<Frequency>"
			// xmlElement = scalarFunctionNode.getFirstChildWithName(new
			// QName(ns, "Frequency"));
			// if (!(xmlElement == null)) {
			// ((HarmonicFunction)
			// scalarFunction).setFrequency(Double.parseDouble(xmlElement.getText().trim()));
			// } // end of Read "<Frequency>"
			//
			// // Read "<EndAmplitude>"
			// xmlElement = scalarFunctionNode.getFirstChildWithName(new
			// QName(ns, "EndAmplitude"));
			// if (!(xmlElement == null)) {
			// ((RampFunction)
			// scalarFunction).setEndAmplitude(Double.parseDouble(xmlElement.getText().trim()));
			// } // end of Read "<EndAmplitude>"
			//
			// // Read "<Duration>"
			// xmlElement = scalarFunctionNode.getFirstChildWithName(new
			// QName(ns, "Duration"));
			// if (!(xmlElement == null)) {
			// ((RampFunction)
			// scalarFunction).setDuration(Double.parseDouble(xmlElement.getText().trim()));
			// } // end of Read "<Duration>"
			//
			// // Read "<FunctionStart>"
			// xmlElement = scalarFunctionNode.getFirstChildWithName(new
			// QName(ns, "FunctionStart"));
			// if (!(xmlElement == null)) {
			// scalarFunction.setStart(Double.parseDouble(xmlElement.getText().trim()));
			// } // end of Read "<FunctionStart>"
			//
			// // Read "<FunctionEnd>"
			// xmlElement = scalarFunctionNode.getFirstChildWithName(new
			// QName(ns, "FunctionEnd"));
			// if (!(xmlElement == null)) {
			// scalarFunction.setEnd(Double.parseDouble(xmlElement.getText().trim()));
			// } // end of Read "<FunctionEnd>"
			//
			// model.add(scalarFunction);
			// } // end of read each ScalarFunction
			// } // end of while (scalarFunctionsIter.hasNext())
			// } // end of scalarFunctionsElement

			// Read "<RestraintCombinations ...>"
			OMElement restraintCombinationsElement = root.getFirstChildWithName(new QName(ns, "RestraintCombinations"));
			if (!(restraintCombinationsElement == null)) {
				Iterator restraintCombinationIter = restraintCombinationsElement.getChildElements();
				while (restraintCombinationIter.hasNext()) {
					OMElement restraintCombinationNode = (OMElement) restraintCombinationIter.next();
					// read each RestraintCombination
					if (!(restraintCombinationNode == null) && (restraintCombinationNode.getLocalName().trim().equals("RestraintCombination"))) {
						restraintCas = null;
						restraintComb = new ValueCombination();
						restraintComb.setLabel(restraintCombinationNode.getAttributeValue(new QName(null, "label")).trim());
						// read all RestraintCases
						Iterator restraintCaseIter = restraintCombinationNode.getChildElements();
						while (restraintCaseIter.hasNext()) {
							// Read each "<RestraintCase ...>"
							xmlElement = (OMElement) restraintCaseIter.next();
							if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("RestraintCase"))) {
								text = xmlElement.getText().trim();
								restraintCas = new ValueCase();
								restraintCas.setLabel(xmlElement.getAttributeValue(new QName(null, "restraints")).trim());
								restraintCas.setIsIncremental(Boolean.parseBoolean(xmlElement.getAttributeValue(new QName(null, "inc")).trim()));
								restraintCas.setScalarFunction(model.getScalarFunction(xmlElement.getAttributeValue(new QName(null, "scalarFunction")).trim()));
								restraintComb.add(restraintCas);
							} // end of Read each "<RestraintCase ...>"
						} // end of while (RestraintCaseIter.hasNext()) {
						((GFemModel) model).add(restraintComb);
					} // end of each RestraintCombination
				} // end of while (RestraintCombinationIter.hasNext()) {
			} // end of RestraintCombinationsElement
		} catch (Exception e) {
			System.out.println("Error fill restraints.");
		}
	}

	/**
	 * This method fill the Geometry Description to XFEM Model.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	public void fillGeometryDescriptionFromFile(String fileName) throws Exception {
		// All the classes which will be instantiated are declared here
		GeometryDescription geoDescription;

		// ***********************************************************************************************************
		// do a xml schema validation with sax.
		// see: http://www.herongyang.com/xml/xsd_validation.html
		// or see:
		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
		// ***********************************************************************************************************
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();
			String text;

			// ***TAGS FOR MODEL DATA INPUT***

			// Read "<Model ...>"
			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

			// Read "<GeometryDescription ...>"
			OMElement xmlElement = modelElement.getFirstChildWithName(new QName(ns, "GeometryDescription"));
			if (!(xmlElement == null)) {
				geoDescription = null;
				text = xmlElement.getText().trim();
				if (text.equals("StandardDescription")) {
					geoDescription = new StandardDescription();
				} else if (text.equals("LevelSetDescription")) {
					geoDescription = new LevelSetDescription();
				} else {
					throw new Exception("Invalid GeometryDescription");
				}
				((XFemModel) model).setGeoDescription(geoDescription);
			} // end of if (!(xmlElement==null))

		} catch (Exception e) {
			System.out.println("Error fill GeometryDescription!");
			System.out.println(e.getLocalizedMessage());
			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
		}
	}

	/**
	 * This method fill the Geometry Entity List to XFEM Model.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	@SuppressWarnings("unchecked")
	public void fillGeometryEntityListFromFile(String fileName) throws Exception {
		// All the classes which will be instantiated are declared here
		PiecewiseLinear geoEntityLinear;
		Vertex geoEntityVertex;

		// ***********************************************************************************************************
		// do a xml schema validation with sax.
		// see: http://www.herongyang.com/xml/xsd_validation.html
		// or see:
		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
		// ***********************************************************************************************************
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();
			String text;

			// ***TAGS FOR MODEL DATA INPUT***

			// Read "<Model ...>"
			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
			OMElement xmlElement;

			// Read "<GeometryEntityList ...>"
			OMElement geoEntityList = modelElement.getFirstChildWithName(new QName(ns, "GeometryEntityList"));
			if (!(geoEntityList == null)) {
				Iterator geoEntityListIter = geoEntityList.getChildElements();
				while (geoEntityListIter.hasNext()) {
					OMElement geoEntity = (OMElement) geoEntityListIter.next();
					if (!(geoEntity == null) && (geoEntity.getLocalName().trim().equals("GeometryEntity"))) {
						Iterator geometryEntityListIter = geoEntity.getChildElements();
						while (geometryEntityListIter.hasNext()) {
							OMElement geometryEntity = (OMElement) geometryEntityListIter.next();
							if (!(geometryEntity == null) && (geometryEntity.getLocalName().trim().equals("Vertex"))) {
								if (geometryEntity.getAttributeValue(new QName(null, "class")).trim().equals("GeometryEntity.Vertex") || geometryEntity.getAttributeValue(new QName(null, "class")).trim().equals("Vertex")) {
									geoEntityVertex = new Vertex();
									geoEntityVertex.setLabel(geometryEntity.getAttributeValue(new QName(null, "label")).trim());
									xmlElement = geometryEntity.getFirstChildWithName(new QName(ns, "Coords"));
									if (!(xmlElement == null)) {
										text = xmlElement.getText().trim();
										StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
										double x = Double.parseDouble(stk.nextToken());
										double y = Double.parseDouble(stk.nextToken());
										geoEntityVertex.setCoordinates(x, y);
									}
									((XFemModel) model).setGeoEntity(geoEntityVertex);
								}
							}
						}

						geometryEntityListIter = geoEntity.getChildElements();
						while (geometryEntityListIter.hasNext()) {
							OMElement geometryEntity = (OMElement) geometryEntityListIter.next();
							if (!(geometryEntity == null) && (geometryEntity.getLocalName().trim().equals("PiecewiseLinear"))) {
								if (geometryEntity.getAttributeValue(new QName(null, "class")).trim().equals("GeometryEntity.PiecewiseLinear") || geometryEntity.getAttributeValue(new QName(null, "class")).trim().equals("PiecewiseLinear")) {
									geoEntityLinear = new PiecewiseLinear();
									geoEntityLinear.setLabel(geometryEntity.getAttributeValue(new QName(null, "label")).trim());
									xmlElement = geometryEntity.getFirstChildWithName(new QName(ns, "Vertices"));
									if (!(xmlElement == null)) {
										text = xmlElement.getText().trim();
										StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
										while (stk.hasMoreTokens()) {
											geoEntityLinear.setVertex((Vertex) ((XFemModel) model).getGeoEntity(stk.nextToken()));
										}
									}
									xmlElement = geometryEntity.getFirstChildWithName(new QName(ns, "GeoDescription"));
									if (!(xmlElement == null)) {
										text = xmlElement.getText().trim();
										if (text.equals(((XFemModel) model).getGeoDescriptionName())) {
											geoEntityLinear.setMyGeoDescription(((XFemModel) model).getGeoDescription());
										}
									}
									((XFemModel) model).setGeoEntity(geoEntityLinear);
								}
							}
						}
					}
				}
			} // end of if (!(geoEntityList == null))

		} catch (Exception e) {
			System.out.println("Error fill GeometryEntityList!");
			System.out.println(e.getLocalizedMessage());
			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
		}
	}

	/**
	 * This method fill the Enrichment Function List to XFEM Model.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	@SuppressWarnings("unchecked")
	public void fillEnrichmentFunctionListFromFile(String fileName) throws Exception {
		// All the classes which will be instantiated are declared here
		EnrichmentFunction enrFunction;

		// ***********************************************************************************************************
		// do a xml schema validation with sax.
		// see: http://www.herongyang.com/xml/xsd_validation.html
		// or see:
		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
		// ***********************************************************************************************************
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();
			String text;

			// ***TAGS FOR MODEL DATA INPUT***

			// Read "<Model ...>"
			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
			OMElement xmlElement;

			// Read "<EnrichmentFunction ...>"
			OMElement enrichFunctionList = modelElement.getFirstChildWithName(new QName(ns, "EnrichmentFunctionList"));
			if (!(enrichFunctionList == null)) {
				Iterator enrichFunctionListIter = enrichFunctionList.getChildElements();
				while (enrichFunctionListIter.hasNext()) {
					OMElement enrichFunction = (OMElement) enrichFunctionListIter.next();
					if (!(enrichFunction == null) && (enrichFunction.getLocalName().trim().equals("EnrichmentFunction"))) {
						enrFunction = null;
						if (enrichFunction.getAttributeValue(new QName(null, "class")).trim().equals("EnrichmentFunction.DiscontinuousFunction") || enrichFunction.getAttributeValue(new QName(null, "class")).trim().equals("DiscontinuousFunction")) {
							enrFunction = new DiscontinuousFunction();
							((EnrichmentFunction) enrFunction).setLabel(enrichFunction.getAttributeValue(new QName(null, "label")).trim());
							xmlElement = enrichFunction.getFirstChildWithName(new QName(ns, "EnrichedDofLabels"));
							if (!(xmlElement == null)) {
								PointValues spv = new StringPointValues();
								text = xmlElement.getText().trim();
								StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
								while (stk.hasMoreTokens()) {
									String s = stk.nextToken();
									spv.addPointValue(s);
								}
								enrFunction.setEnrichedDofLabels(spv);
							}
						}
						((XFemModel) model).setEnrichmentFunction(enrFunction);
					}
				}
			} // end of if (!(enrichFunctionList == null))

		} catch (Exception e) {
			System.out.println("Error fill EnrichmentFunctionList!");
			System.out.println(e.getLocalizedMessage());
			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
		}
	}

	/**
	 * This method fill the Enrichment Item List to XFEM Model.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	@SuppressWarnings("unchecked")
	public void fillEnrichmentItemListFromFile(String fileName) throws Exception {
		// All the classes which will be instantiated are declared here
		EnrichmentItem enrItem;
		ConstitutiveModel nonLinearConstModel;

		// ***********************************************************************************************************
		// do a xml schema validation with sax.
		// see: http://www.herongyang.com/xml/xsd_validation.html
		// or see:
		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
		// ***********************************************************************************************************
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();
			String text;

			// ***TAGS FOR MODEL DATA INPUT***

			// Read "<Model ...>"
			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
			OMElement xmlElement;

			// Read "<EnrichmentFunction ...>"
			OMElement enrichItemList = modelElement.getFirstChildWithName(new QName(ns, "EnrichmentItemList"));
			if (!(enrichItemList == null)) {
				Iterator enrichItemListIter = enrichItemList.getChildElements();
				while (enrichItemListIter.hasNext()) {
					OMElement enrichItem = (OMElement) enrichItemListIter.next();
					if (!(enrichItem == null) && (enrichItem.getLocalName().trim().equals("EnrichmentItem"))) {
						enrItem = null;
						Iterator enrichmentItemIter = enrichItem.getChildElements();
						while (enrichmentItemIter.hasNext()) {
							OMElement enrichmentItem = (OMElement) enrichmentItemIter.next();
							if (enrichmentItem.getAttributeValue(new QName(null, "class")).trim().equals("EnrichmentItem.CrackTip") || enrichmentItem.getAttributeValue(new QName(null, "class")).trim().equals("CrackTip")) {
								enrItem = new CrackTip();
								((EnrichmentItem) enrItem).setLabel(enrichmentItem.getAttributeValue(new QName(null, "label")).trim());
								xmlElement = enrichmentItem.getFirstChildWithName(new QName(ns, "GEVertex"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									((EnrichmentItem) enrItem).setMyGeometry(((XFemModel) model).getGeoEntity(text));
								}
								xmlElement = enrichmentItem.getFirstChildWithName(new QName(ns, "CTEnrichFns"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
									while (stk.hasMoreTokens()) {
										((EnrichmentItem) enrItem).setMyEnrichFn(((XFemModel) model).getEnrichmentFunctionLabel(stk.nextToken()));
									}
								}
							} else if (enrichmentItem.getAttributeValue(new QName(null, "class")).trim().equals("EnrichmentItem.CrackInterior") || enrichmentItem.getAttributeValue(new QName(null, "class")).trim().equals("CrackInterior")) {
								enrItem = new CrackInterior();
								((EnrichmentItem) enrItem).setLabel(enrichmentItem.getAttributeValue(new QName(null, "label")).trim());
								xmlElement = enrichmentItem.getFirstChildWithName(new QName(ns, "GELinear"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									((EnrichmentItem) enrItem).setMyGeometry(((XFemModel) model).getGeoEntity(text));
								}
								xmlElement = enrichmentItem.getFirstChildWithName(new QName(ns, "Tips"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
									while (stk.hasMoreTokens()) {
										((CrackInterior) enrItem).setMyTips((CrackTip) ((XFemModel) model).getEnrichmentItem(stk.nextToken()));
									}
								}
								xmlElement = enrichmentItem.getFirstChildWithName(new QName(ns, "InteractedElm"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									((CrackInterior) enrItem).setInteractedElements((XFEMElement) ((XFemModel) model).getElement(text));
								}
								xmlElement = enrichmentItem.getFirstChildWithName(new QName(ns, "CIEnrichFns"));
								if (!(xmlElement == null)) {
									text = xmlElement.getText().trim();
									StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
									while (stk.hasMoreTokens()) {
										((EnrichmentItem) enrItem).setMyEnrichFn(((XFemModel) model).getEnrichmentFunctionLabel(stk.nextToken()));
									}
								}
								xmlElement = enrichmentItem.getFirstChildWithName(new QName(ns, "ConstModel"));
								if (!(xmlElement == null)) {
									if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("CrackingConstModel.CohesiveCrackConstModel") || xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("CohesiveCrackConstModel")) {
										nonLinearConstModel = new CohesiveCrackConstModel();
										((CrackInterior) enrItem).setMyConstitutiveModel(nonLinearConstModel);
									}
								}
							}
							((XFemModel) model).setEnrichmentItem(enrItem);
						}
					}
				}
			} // end of if (!(enrichItemList == null))

		} catch (Exception e) {
			System.out.println("Error fill EnrichmentItemList!");
			System.out.println(e.getLocalizedMessage());
			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
		}
	}

	/**
	 * This method fill the penalty parameter.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	public void fillPenaltyParameterFromFile(String fileName) throws Exception {
		double penaltyParameter;
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();
			String text;

			// Read "<Model ...>"
			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

			// Read "<PenaltyParameter ...>"
			OMElement xmlElement = modelElement.getFirstChildWithName(new QName(ns, "PenaltyParameter"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				penaltyParameter = Double.parseDouble(text);
				((GFemModel) model).setPenaltyParameter(penaltyParameter);
			} // end of if (!(xmlElement==null))
		} catch (Exception e) {
			System.out.println("Error fill Penalty Parameter!");
			System.out.println(e.getLocalizedMessage());
			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
		}
	}

	/**
	 * This method fill the kappa parameter for cauchy
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	public void fillKappaCauchyFromFile(String fileName) throws Exception {
		double kappa;
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();
			String text;

			// Read "<Model ...>"
			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

			// Read "<PenaltyParameter ...>"
			OMElement xmlElement = modelElement.getFirstChildWithName(new QName(ns, "KappaParameter"));
			if (!(xmlElement == null)) {
				text = xmlElement.getText().trim();
				kappa = Double.parseDouble(text);
				((GFemModel) model).setKappaParameter(kappa);
			} // end of if (!(xmlElement==null))
		} catch (Exception e) {
			System.out.println("Error fill Kappa Parameter!");
			System.out.println(e.getLocalizedMessage());
			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
		}
	}

	/**
	 * This method fill the enrichment type.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	@SuppressWarnings({ "unchecked" })
	public void fillEnrichmentListFromFile(String fileName) throws Exception {
		EnrichmentType enrich;
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();
			String text;

			// Read "<Model ...>"
			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
			OMElement xmlElement;

			// Read "<EnrichmentType ...>"
			OMElement enrichListElement = modelElement.getFirstChildWithName(new QName(ns, "EnrichmentList"));
			if (!(enrichListElement == null)) {
				Iterator enrichListIter = enrichListElement.getChildElements();
				while (enrichListIter.hasNext()) {
					OMElement enrichNode = (OMElement) enrichListIter.next();
					if (!(enrichNode == null) && (enrichNode.getLocalName().trim().equals("Enrichment"))) {
						enrich = null;
						if (enrichNode.getAttributeValue(new QName(null, "class")).trim().equals("PolynomialEnrichment")) {
							enrich = new PolynomialEnrichment();
							enrich.setLabel(enrichNode.getAttributeValue(new QName(null, "label")).trim());
							xmlElement = enrichNode.getFirstChildWithName(new QName(ns, "X"));
							if (!(xmlElement == null)) {
								text = xmlElement.getText().trim();
								ArrayList<Integer> enrichX = new ArrayList<Integer>();
								StringTokenizer stk = new StringTokenizer(text, " ");
								int cont = stk.countTokens();
								for (int i = 0; i < cont; i++) {
									enrichX.add(Integer.parseInt(stk.nextToken()));
								}
								enrich.setEnrichmentParameterX(enrichX);
							}
							xmlElement = enrichNode.getFirstChildWithName(new QName(ns, "Y"));
							if (!(xmlElement == null)) {
								text = xmlElement.getText().trim();
								ArrayList<Integer> enrichY = new ArrayList<Integer>();
								StringTokenizer stk = new StringTokenizer(text, " ");
								int cont = stk.countTokens();
								for (int i = 0; i < cont; i++) {
									enrichY.add(Integer.parseInt(stk.nextToken()));
								}
								enrich.setEnrichmentParameterY(enrichY);
							}
							xmlElement = enrichNode.getFirstChildWithName(new QName(ns, "Z"));
							if (!(xmlElement == null)) {
								text = xmlElement.getText().trim();
								ArrayList<Integer> enrichZ = new ArrayList<Integer>();
								StringTokenizer stk = new StringTokenizer(text, " ");
								int cont = stk.countTokens();
								for (int i = 0; i < cont; i++) {
									enrichZ.add(Integer.parseInt(stk.nextToken()));
								}
								enrich.setEnrichmentParameterZ(enrichZ);
							}
						}
						if (enrichNode.getAttributeValue(new QName(null, "class")).trim().equals("CrackEnrichment")) {
							enrich = new CrackEnrichment();
							enrich.setLabel(enrichNode.getAttributeValue(new QName(null, "label")).trim());
							xmlElement = enrichNode.getFirstChildWithName(new QName(ns, "InitialPoint"));
							if (!(xmlElement == null)) {
								text = xmlElement.getText().trim();
								ArrayList<Double> initialPointCoordinates = new ArrayList<Double>();
								StringTokenizer stk = new StringTokenizer(text, " ");
								int cont = stk.countTokens();
								for (int i = 0; i < cont; i++) {
									initialPointCoordinates.add(Double.parseDouble(stk.nextToken()));
								}
								((CrackEnrichment) enrich).setInitialPoint(initialPointCoordinates);
							}
							xmlElement = enrichNode.getFirstChildWithName(new QName(ns, "Lambda"));
							if (!(xmlElement == null)) {
								text = xmlElement.getText().trim();
								ArrayList<Double> q = new ArrayList<Double>();
								StringTokenizer stk = new StringTokenizer(text, " ");
								int cont = stk.countTokens();
								for (int i = 0; i < cont; i++) {
									q.add(Double.parseDouble(stk.nextToken()));
								}
								((CrackEnrichment) enrich).setLambda(q.get(0));
							}
							xmlElement = enrichNode.getFirstChildWithName(new QName(ns, "Q"));
							if (!(xmlElement == null)) {
								text = xmlElement.getText().trim();
								ArrayList<Double> q = new ArrayList<Double>();
								StringTokenizer stk = new StringTokenizer(text, " ");
								int cont = stk.countTokens();
								for (int i = 0; i < cont; i++) {
									q.add(Double.parseDouble(stk.nextToken()));
								}
								((CrackEnrichment) enrich).setQ(q.get(0));
							}
							xmlElement = enrichNode.getFirstChildWithName(new QName(ns, "Theta"));
							if (!(xmlElement == null)) {
								text = xmlElement.getText().trim();
								ArrayList<Double> theta = new ArrayList<Double>();
								StringTokenizer stk = new StringTokenizer(text, " ");
								int cont = stk.countTokens();
								for (int i = 0; i < cont; i++) {
									theta.add(Double.parseDouble(stk.nextToken()));
								}
								((CrackEnrichment) enrich).setTheta_0(theta.get(0));
							}
						}
						((GFemModel) model).add(enrich);
					}
				}
			}
		} catch (Exception e) {
			System.out.println("Error fill Enrichment Type!");
			System.out.println(e.getLocalizedMessage());
			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
		}
	}

	/**
	 * This method fill the Crack Growth Direction Law to XFEM Model.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	public void fillCrackGrowthDirectionLawFromFile(String fileName) throws Exception {
		// All the classes which will be instantiated are declared here
		CrackGrowthDirectionLaw dirLaw;

		// ***********************************************************************************************************
		// do a xml schema validation with sax.
		// see: http://www.herongyang.com/xml/xsd_validation.html
		// or see:
		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
		// ***********************************************************************************************************
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();
			String text;

			// ***TAGS FOR MODEL DATA INPUT***

			// Read "<Model ...>"
			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

			// Read "<CrackGrowthDirectionLaw ...>"
			OMElement crackGrowthDirLaw = modelElement.getFirstChildWithName(new QName(ns, "CrackGrowthDirectionLaw"));
			if (!(crackGrowthDirLaw == null)) {
				dirLaw = null;
				if (crackGrowthDirLaw.getAttributeValue(new QName(null, "class")).trim().equals("CrackGrowthDirectionLaw.NonLocalPrincipalStressDirection.GaussFunctionDirection") || crackGrowthDirLaw.getAttributeValue(new QName(null, "class")).trim().equals("GaussFunctionDirection")) {
					dirLaw = new GaussFunctionDirection();
				} else if (crackGrowthDirLaw.getAttributeValue(new QName(null, "class")).trim().equals("CrackGrowthDirectionLaw.NonLocalPrincipalStressDirection.BellShapedFunctionDirection") || crackGrowthDirLaw.getAttributeValue(new QName(null, "class")).trim().equals("BellShapedFunctionDirection")) {
					dirLaw = new BellShapedFunctionDirection();
				} else {
					throw new Exception("Invalid CrackGrowthDirectionLaw");
				}
				OMElement xmlElement = crackGrowthDirLaw.getFirstChildWithName(new QName(ns, "DeclineWeightedFunc"));
				if (!(xmlElement == null)) {
					text = xmlElement.getText().trim();
					if ((dirLaw instanceof GaussFunctionDirection) || (dirLaw instanceof BellShapedFunctionDirection)) {
						((NonLocalPrincipalStressDirection) dirLaw).setDeclineL(Double.parseDouble(text));
					}
				}
				((XFemModel) model).setDirectionLaw(dirLaw);
			} // end of if (!(crackGrowthDirLaw == null))

		} catch (Exception e) {
			System.out.println("Error fill CrackGrowthDirectionLaw!");
			System.out.println(e.getLocalizedMessage());
			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
		}
	}

	/**
	 * This method fill the Crack Growth Increment Law to XFEM Model.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	public void fillCrackGrowthIncrementLawFromFile(String fileName) throws Exception {
		// All the classes which will be instantiated are declared here
		CrackGrowthIncrementLaw incLaw;

		// ***********************************************************************************************************
		// do a xml schema validation with sax.
		// see: http://www.herongyang.com/xml/xsd_validation.html
		// or see:
		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
		// ***********************************************************************************************************
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();
			String text;

			// ***TAGS FOR MODEL DATA INPUT***

			// Read "<Model ...>"
			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

			// Read "<CrackGrowthIncrementLaw ...>"
			OMElement crackGrowthIncLaw = modelElement.getFirstChildWithName(new QName(ns, "CrackGrowthIncrementLaw"));
			if (!(crackGrowthIncLaw == null)) {
				incLaw = null;
				if (crackGrowthIncLaw.getAttributeValue(new QName(null, "class")).trim().equals("CrackGrowthIncrementLaw.BoundaryElementIncrement") || crackGrowthIncLaw.getAttributeValue(new QName(null, "class")).trim().equals("BoundaryElementIncrement")) {
					incLaw = new BoundaryElementIncrement();
				} else if (crackGrowthIncLaw.getAttributeValue(new QName(null, "class")).trim().equals("CrackGrowthIncrementLaw.FixedIncrement") || crackGrowthIncLaw.getAttributeValue(new QName(null, "class")).trim().equals("FixedIncrement")) {
					incLaw = new FixedIncrement();
				} else {
					throw new Exception("Invalid CrackGrowthIncrementLaw");
				}
				OMElement xmlElement = crackGrowthIncLaw.getFirstChildWithName(new QName(ns, "Delta"));
				if (!(xmlElement == null)) {
					text = xmlElement.getText().trim();
					if (incLaw instanceof FixedIncrement) {
						((FixedIncrement) incLaw).setDelta(Double.parseDouble(text));
					}
				}
				((XFemModel) model).setIncrementLaw(incLaw);
			} // end of if (!(crackGrowthIncLaw == null))

		} catch (Exception e) {
			System.out.println("Error fill CrackGrowthIncrementLaw!");
			System.out.println(e.getLocalizedMessage());
			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
		}
	}

	/**
	 * This method fill the Crack Propagation to XFEM Model.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	public void fillCrackPropagationFromFile(String fileName) throws Exception {
		// All the classes which will be instantiated are declared here
		PhenomenaDetector crackPropagation;

		// ***********************************************************************************************************
		// do a xml schema validation with sax.
		// see: http://www.herongyang.com/xml/xsd_validation.html
		// or see:
		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
		// ***********************************************************************************************************
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();

			// ***TAGS FOR MODEL DATA INPUT***

			// Read "<Model ...>"
			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

			// Read "<CrackPropagation ...>"
			OMElement crackPropag = modelElement.getFirstChildWithName(new QName(ns, "CrackPropagation"));
			if (!(crackPropag == null)) {
				crackPropagation = null;
				if (crackPropag.getAttributeValue(new QName(null, "class")).trim().equals("PhenomenaDetector.CohesiveCrackPropagation") || crackPropag.getAttributeValue(new QName(null, "class")).trim().equals("CohesiveCrackPropagation")) {
					crackPropagation = new CohesiveCrackPropagation();
					ListIterator<Material> matListIter = ((XFemModel) model).getMaterialsList().listIterator();
					while (matListIter.hasNext()) {
						Material mat = matListIter.next();
						if (mat.getMaterialValues().containsKey("TENSILE_STRENGTH")) {
							((CohesiveCrackPropagation) crackPropagation).setTensileStrength(((ConcreteCohesiveCrack) mat).getMaterialValues("TENSILE_STRENGTH"));
						}
					}
				} else {
					throw new Exception("Invalid CrackPropagation");
				}
				((XFemModel) model).setCrackPropagation(crackPropagation);
			} // end of if (!(crackPropag == null))

		} catch (Exception e) {
			System.out.println("Error fill CrackPropagation!");
			System.out.println(e.getLocalizedMessage());
			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
		}
	}

	/**
	 * This method fill the NonLinear Constitutive Model to XFEM Model.
	 * 
	 * @param fileName the with data.
	 * @throws Exception The exception.
	 */
	public void fillNonLinearConstitutiveModelFromFile(String fileName) throws Exception {
		// All the classes which will be instantiated are declared here
		ConstitutiveModel nonLinearConstModel;

		// ***********************************************************************************************************
		// do a xml schema validation with sax.
		// see: http://www.herongyang.com/xml/xsd_validation.html
		// or see:
		// http://www.oracle.com/technology/pub/articles/vohra_xmlschema.html
		// ***********************************************************************************************************
		try {
			// getting the root element: "Insane"
			OMElement root = readXmlFile(fileName);
//			this.fileName = fileName;

			// ns= main namespace: needed when finding getFirstChildWithName;
			String ns = root.getNamespace().getNamespaceURI();

			// ***TAGS FOR MODEL DATA INPUT***

			// Read "<Model ...>"
			OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

			// Read "<NonLinearConstitutiveModel ...>"
			OMElement nonLinearCModel = modelElement.getFirstChildWithName(new QName(ns, "NonLinearConstitutiveModel"));
			if (!(nonLinearCModel == null)) {
				nonLinearConstModel = null;
				if (nonLinearCModel.getAttributeValue(new QName(null, "class")).trim().equals("CrackingConstModel.CohesiveCrackConstModel") || nonLinearCModel.getAttributeValue(new QName(null, "class")).trim().equals("CohesiveCrackConstModel")) {
					nonLinearConstModel = new CohesiveCrackConstModel();
				} else {
					throw new Exception("Invalid NonLinearConstitutiveModel");
				}
				((XFemModel) model).setNonLinearConstitutiveModel(nonLinearConstModel);
			} // end of if (!(nonLinearCModel == null))

		} catch (Exception e) {
			System.out.println("Error fill NonLinearConstitutiveModel!");
			System.out.println(e.getLocalizedMessage());
			throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
		}
	}

	// ***********************************************************************************************************

	// END
	// OF **********************************************************
	// FILLMODELFROMFILE

	// ***********************************************************************************************************

	/**
	 * Generates a XML file from the Insane Model Object. The AXIOM (Axis2 api)
	 * is used to handle the creation of the xml.
	 */
	public void fillFileFromModelInputData() {
		fillFileFromSolution();
		fillFileFromModelTree();
		if (model instanceof NonLocalFemModel) {
			fillFileFromNonLocalParameters();
		}
		fillFileFromProblemDriver();
		fillFileFromGlobalAnalysisModel();
		fillFileFromMaterial();
		fillFileFromCrossSections();
		if (model instanceof BemModel) {
			fillFileFromBemNodesInputData();
		} else {
			fillFileFromNodesInputData();
		}
		fillFileFromElementsInputData();
		fillFileFromLoadings();
	}

	/**
	 * Generates a XML file from the Insane Model Object. The AXIOM (Axis2 api)
	 * is used to handle the creation of the xml.
	 */
	public void fillFileFromModelOutputData() {
		fillFileFromSolution();
		fillFileFromModelTree();
		if (model instanceof NonLocalFemModel) {
			fillFileFromNonLocalParameters();
		}
		fillFileFromProblemDriver();
		fillFileFromGlobalAnalysisModel();
		fillFileFromMaterial();
		fillFileFromCrossSections();
		if (model instanceof BemModel) {
			fillFileFromBemNodesOutputData();
		} else {
			fillFileFromNodesOutputData();
		}

		fillFileFromElementsOutputData();
		fillFileFromLoadings();
	}

	int icont = 0;
	/**
	 * This Method fill a xml file with solution data.
	 */
	public void fillFileFromSolution() {
		try {
			
			// Creating formator
			DecimalFormat fmt = new DecimalFormat();
			DecimalFormatSymbols fsym = new DecimalFormatSymbols();
			fsym.setDecimalSeparator('.');
			fmt.setDecimalFormatSymbols(fsym);

			// ***SOLUTION TREE***

			// Creating element "Solution"
			OMElement elmSolution = fac.createOMElement("Solution", "http://www.dees.ufmg.br", null);

			elmSolution.addAttribute("class", "" + solution.getClass().getSimpleName(), null);
			root.addChild(elmSolution);

			if (solution instanceof InfluenceLine) {

				// Creating element "Increment"
				OMElement elmIncrement = fac.createOMElement("Increment", "http://www.dees.ufmg.br", null);
				elmIncrement.addChild(fac.createOMText(String.valueOf(((InfluenceLine) solution).getIncrement())));
				elmSolution.addChild(elmIncrement);

				// Creating elements "LoadingPath"
				OMElement elmLoadingPath = fac.createOMElement("LoadingPath", "http://www.dees.ufmg.br", null);
				String[] loadingPath = ((InfluenceLine) solution).getLoadingPath();
				for (int i = 0; i < loadingPath.length; i++) {
					elmLoadingPath.addChild(fac.createOMText(loadingPath[i]));
					if (i != loadingPath.length - 1) {
						elmLoadingPath.addChild(fac.createOMText(" "));
					}
				}
				elmSolution.addChild(elmLoadingPath);

				// Creating elements "ElementSectionsList"
				OMElement elmSectionsList = fac.createOMElement("ElementSectionsList", "http://www.dees.ufmg.br", null);

				// Creating elements "ElementSections"
				HashMap<String, double[]> sectionsMap = ((InfluenceLine) solution).getSectionsMap();

				Set<String> keysSet = sectionsMap.keySet();

				// String[] keys = (String[])keysSet.toArray();
				Iterator it = keysSet.iterator();
				while (it.hasNext()) {
					String key = (String) it.next();
					double[] sections = sectionsMap.get(key);

					OMElement elmSections = fac.createOMElement("ElementSections", "http://www.dees.ufmg.br", null);
					elmSections.addAttribute("elmLabel", "" + key, null);

					OMElement elmPositionSections = fac.createOMElement("PositionSections", "http://www.dees.ufmg.br", null);
					for (int j = 0; j < sections.length; j++) {
						elmPositionSections.addChild(fac.createOMText(sections[j] + ""));
						if (j != sections.length - 1) {
							elmPositionSections.addChild(fac.createOMText(" "));
						}
					}
					elmSections.addChild(elmPositionSections);

					elmSectionsList.addChild(elmSections);
				}

				elmSolution.addChild(elmSectionsList);

				// Creating element "Solution"
				OMElement elmCurrentPath = fac.createOMElement("CurrentPath", "http://www.dees.ufmg.br", null);
				elmCurrentPath.addAttribute("elmLabel", "" + ((InfluenceLine) solution).getElmKeys().get(icont), null);
				elmCurrentPath.addAttribute("loadingCoord", "" + ((InfluenceLine) solution).getSection().get(icont), null);

				elmSolution.addChild(elmCurrentPath);

				icont++;

			}

			// Creating element "StepNumber"

			if (solution instanceof StaticEquilibriumPath) {

				// Creating element "NumMaxSteps"
				OMElement elmNumberMaxOfSteps = fac.createOMElement("NumMaxSteps", "http://www.dees.ufmg.br", null);
				elmNumberMaxOfSteps.addChild(fac.createOMText(String.valueOf(((EquilibriumPath) solution).getNumMaxSteps())));
				elmSolution.addChild(elmNumberMaxOfSteps);

				// Creating element "Step"
				OMElement elmStep = fac.createOMElement("Step", "http://www.dees.ufmg.br", null);
				elmStep.addAttribute("class", "" + ((StaticEquilibriumPath) solution).getStep().getClass().getSimpleName(), null);
				elmSolution.addChild(elmStep);

				// Creating element "NumMaxIterations"
				OMElement elmNumberMaxIterations = fac.createOMElement("NumMaxIterations", "http://www.dees.ufmg.br", null);
				elmNumberMaxIterations.addChild(fac.createOMText(String.valueOf(((StaticEquilibriumPath) solution).getStep().getNumMaxIterations())));
				elmStep.addChild(elmNumberMaxIterations);

				// Creating element "Tolerance"
				OMElement elmTolerance = fac.createOMElement("Tolerance", "http://www.dees.ufmg.br", null);
				elmTolerance.addChild(fac.createOMText(String.valueOf(((StaticEquilibriumPath) solution).getStep().getTolerance())));
				elmStep.addChild(elmTolerance);

				// Creating element "ConvergenceType"
				OMElement elmConvergenceType = fac.createOMElement("ConvergenceType", "http://www.dees.ufmg.br", null);
				elmConvergenceType.addChild(fac.createOMText(String.valueOf(((StaticEquilibriumPath) solution).getStep().getConvType())));
				elmStep.addChild(elmConvergenceType);

				// Creating element "ConvergenceType"
				OMElement elmEquilibriumType = fac.createOMElement("EquilibriumType", "http://www.dees.ufmg.br", null);
				elmEquilibriumType.addChild(fac.createOMText(String.valueOf(((StaticEquilibriumPath) solution).getStep().getEquilibriumType())));
				elmStep.addChild(elmEquilibriumType);

				// Creating element "IterativeStrategyList"
				OMElement elmIterativeStrategyList = fac.createOMElement("IterativeStrategyList", "http://www.dees.ufmg.br", null);
				elmSolution.addChild(elmIterativeStrategyList);

				// Creating elements "IterativeStrategy"
				for (int i = 0; i < ((StaticEquilibriumPath) solution).getIterativeStrategy().length; i++) {
					OMElement elmIterativeStrategy = fac.createOMElement("IterativeStrategy", "http://www.dees.ufmg.br", null);
					elmIterativeStrategy.addAttribute("class", "" + ((StaticEquilibriumPath) solution).getIterativeStrategy()[i].getClass().getSimpleName(), null);
					elmIterativeStrategy.addAttribute("LoadFactor", "" + ((StaticEquilibriumPath) solution).getIterativeStrategy()[i].getLoadFactor(), null);
					elmIterativeStrategyList.addChild(elmIterativeStrategy);

					if (((StaticEquilibriumPath) solution).getIterativeStrategy()[i].getClass().getSimpleName().equals("DisplacementControl")) {

						// Creating element "NodeControl"
						OMElement elmNodeControl = fac.createOMElement("NodeControl", "http://www.dees.ufmg.br", null);
						elmNodeControl.addChild(fac.createOMText(String.valueOf(((DisplacementControl) ((StaticEquilibriumPath) solution).getIterativeStrategy()[i]).getNodeControl())));
						elmIterativeStrategy.addChild(elmNodeControl);

						// Creating element "DirectionControl"
						OMElement elmDirectionControl = fac.createOMElement("DirectionControl", "http://www.dees.ufmg.br", null);
						int direction = ((DisplacementControl) ((StaticEquilibriumPath) solution).getIterativeStrategy()[i]).getDirectionControl();
						if (direction == DisplacementControl.DIRECTION_X) {
							elmDirectionControl.addChild(fac.createOMText("x"));
						} else if (direction == DisplacementControl.DIRECTION_Y) {
							elmDirectionControl.addChild(fac.createOMText("y"));
						} else if (direction == DisplacementControl.DIRECTION_Z) {
							elmDirectionControl.addChild(fac.createOMText("z"));
						}
						elmIterativeStrategy.addChild(elmDirectionControl);
					}
				}

				// Creating element "StepNumber"
				OMElement elmStepNumber = fac.createOMElement("StepNumber", "http://www.dees.ufmg.br", null);
				elmStepNumber.addChild(fac.createOMText(String.valueOf(((StaticEquilibriumPath) solution).getStep().getLabel())));
				elmSolution.addChild(elmStepNumber);

				// Creating element "FinalLoadFactor"
				OMElement elmFinalLoadFactor = fac.createOMElement("FinalLoadFactor", "http://www.dees.ufmg.br", null);
				elmFinalLoadFactor.addChild(fac.createOMText(String.valueOf((((StaticEquilibriumPath) solution).getStep().getLoadFactorTotal()))));
				elmSolution.addChild(elmFinalLoadFactor);

			} else if (solution instanceof DynamicEquilibriumPath) {

				// Creating element "StepStartTime"
				OMElement elmStepStartTime = fac.createOMElement("StepStartTime", "http://www.dees.ufmg.br", null);
				fmt.applyPattern("0.0000");
				elmStepStartTime.addChild(fac.createOMText(fmt.format(((DynamicEquilibriumPath) solution).getTimeVector()[0])));
				elmSolution.addChild(elmStepStartTime);

				// Creating element "StepEndTime"
				OMElement elmStepEndTime = fac.createOMElement("StepEndTime", "http://www.dees.ufmg.br", null);
				fmt.applyPattern("0.0000");
				elmStepEndTime.addChild(fac.createOMText(fmt.format(((DynamicEquilibriumPath) solution).getTimeVector()[1])));
				elmSolution.addChild(elmStepEndTime);

				// Creating element "EndTime"
				OMElement elmEndTime = fac.createOMElement("EndTime", "http://www.dees.ufmg.br", null);
				elmEndTime.addChild(fac.createOMText(String.valueOf(((DynamicEquilibriumPath) solution).getEndTime())));
				elmSolution.addChild(elmEndTime);

				// Creating element "TimeStepLength"
				OMElement elmTimeStepLength = fac.createOMElement("TimeStepLength", "http://www.dees.ufmg.br", null);
				elmTimeStepLength.addChild(fac.createOMText(String.valueOf(((DynamicEquilibriumPath) solution).getTimeStepLength())));
				elmSolution.addChild(elmTimeStepLength);

				// Creating element "DampingType"
				OMElement elmDampingType = fac.createOMElement("DampingType", "http://www.dees.ufmg.br", null);
				elmDampingType.addAttribute("type", "" + ((DynamicEquilibriumPath) solution).getDampingType(), null);
				elmSolution.addChild(elmDampingType);

				if (((DynamicEquilibriumPath) solution).getDampingType().equals(DynamicEquilibriumPath.PRESCRIBED_DAMPING)) {
					// Creating element "ModalDampingVector"
					OMElement elmModalDamping = fac.createOMElement("ModalDampingVector", "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					for (int i = 0; i < ((ModeSuperposition) solution).getXi().getSize(); i++) {
						elmModalDamping.addChild(fac.createOMText(String.valueOf(fmt.format(((ModeSuperposition) solution).getXi().getElement(i)))));
						if (i != ((ModeSuperposition) solution).getXi().getSize() - 1) {
							elmModalDamping.addChild(fac.createOMText(" "));
						}
					}
					elmDampingType.addChild(elmModalDamping);
				}

				if (((DynamicEquilibriumPath) solution).getDampingType().equals(DynamicEquilibriumPath.RAYLEIGH_DAMPING)) {
					// Creating element "RayleighCoefficients"
					OMElement elmRayleighCoefficients = fac.createOMElement("RayleighCoefficients", "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					elmRayleighCoefficients.addChild(fac.createOMText(String.valueOf(fmt.format(((DynamicEquilibriumPath) solution).getRayleighCoefficientA()))));
					elmRayleighCoefficients.addChild(fac.createOMText(" "));
					elmRayleighCoefficients.addChild(fac.createOMText(String.valueOf(fmt.format(((DynamicEquilibriumPath) solution).getRayleighCoefficientB()))));
					elmDampingType.addChild(elmRayleighCoefficients);
				}

				if (solution instanceof NewmarkBeta) {

					// Creating element "HilberFactor"
					OMElement elmHilberFactor = fac.createOMElement("HilberFactor", "http://www.dees.ufmg.br", null);
					elmHilberFactor.addChild(fac.createOMText(String.valueOf(((NewmarkBeta) solution).getHilberFactor())));
					elmSolution.addChild(elmHilberFactor);

					// Creating element "NewmarkFactor"
					OMElement elmNewmarkFactor = fac.createOMElement("NewmarkFactor", "http://www.dees.ufmg.br", null);
					elmNewmarkFactor.addChild(fac.createOMText(String.valueOf(((NewmarkBeta) solution).getNewmarkFactor())));
					elmSolution.addChild(elmNewmarkFactor);

					// Creating element "NumericalDampingFactor"
					OMElement elmNumericalDampingFactor = fac.createOMElement("NumericalDampingFactor", "http://www.dees.ufmg.br", null);
					elmNumericalDampingFactor.addChild(fac.createOMText(String.valueOf(((NewmarkBeta) solution).getNumericalDampingFactor())));
					elmSolution.addChild(elmNumericalDampingFactor);

				}

				if (solution instanceof WilsonTheta) {

					// Creating element "ThetaFactor"
					OMElement elmThetaFactor = fac.createOMElement("ThetaFactor", "http://www.dees.ufmg.br", null);
					elmThetaFactor.addChild(fac.createOMText(String.valueOf(((WilsonTheta) solution).getThetaFactor())));
					elmSolution.addChild(elmThetaFactor);
				}

				if (solution instanceof DynamicNonLinearSolution) {

					// Creating element "IterationMethod"
					OMElement elmIterationMethod = fac.createOMElement("IterationMethod", "http://www.dees.ufmg.br", null);
					elmIterationMethod.addChild(fac.createOMText(((DynamicNonLinearSolution) solution).getIterationMethod()));
					elmSolution.addChild(elmIterationMethod);

					// Creating element "NumMaxIterations"
					OMElement elmNumMaxIterations = fac.createOMElement("NumMaxIterations", "http://www.dees.ufmg.br", null);
					elmNumMaxIterations.addChild(fac.createOMText(String.valueOf(((DynamicNonLinearSolution) solution).getNumMaxIterations())));
					elmSolution.addChild(elmNumMaxIterations);

					// Creating element "ConvergenceType"
					OMElement elmConvergenceType = fac.createOMElement("ConvergenceType", "http://www.dees.ufmg.br", null);
					elmConvergenceType.addChild(fac.createOMText(String.valueOf(((DynamicNonLinearSolution) solution).getConvType())));
					elmSolution.addChild(elmConvergenceType);

					// Creating element "Tolerance"
					OMElement elmTolerance = fac.createOMElement("Tolerance", "http://www.dees.ufmg.br", null);
					elmTolerance.addChild(fac.createOMText(String.valueOf(((DynamicNonLinearSolution) solution).getTolerance())));
					elmSolution.addChild(elmTolerance);

				}

				// Creating element "StepNumber"
				OMElement elmStepNumber = fac.createOMElement("StepNumber", "http://www.dees.ufmg.br", null);
				elmStepNumber.addChild(fac.createOMText(String.valueOf(((DynamicEquilibriumPath) solution).getCurrentStep())));
				elmSolution.addChild(elmStepNumber);

			}

			if (solution instanceof ModalSolution) {

				// Creating element "ModalProblem"
				OMElement elmModalProblem = fac.createOMElement("ModalProblem", "http://www.dees.ufmg.br", null);
				elmModalProblem.addAttribute("type", "" + ((ModalSolution) solution).getModalSolver().getClass().getSimpleName(), null);
				elmSolution.addChild(elmModalProblem);

				// Creating element "Precision"
				OMElement elmPrecision = fac.createOMElement("Precision", "http://www.dees.ufmg.br", null);
				elmPrecision.addChild(fac.createOMText(String.valueOf(((ModalSolution) solution).getPrecision())));
				elmModalProblem.addChild(elmPrecision);

				// Creating element "NumberOfModes"
				OMElement elmNumberOfModes = fac.createOMElement("NumberOfModes", "http://www.dees.ufmg.br", null);
				elmNumberOfModes.addChild(fac.createOMText(String.valueOf(((ModalSolution) solution).getNumberOfModes())));
				elmModalProblem.addChild(elmNumberOfModes);

				// Creating elements "NaturalFrequencies"
				OMElement elmNaturalFrequencies = fac.createOMElement("NaturalFrequencies", "http://www.dees.ufmg.br", null);
				fmt.applyPattern("0.000E00");
				for (int i = 0; i < ((ModalSolution) solution).getNumberOfModes(); i++) {
					elmNaturalFrequencies.addChild(fac.createOMText(String.valueOf(fmt.format(((ModalSolution) solution).getNaturalFrequencies().getElement(i)))));
					if (i != ((ModalSolution) solution).getNumberOfModes() - 1) {
						elmNaturalFrequencies.addChild(fac.createOMText(" "));
					}
				}
				elmModalProblem.addChild(elmNaturalFrequencies);

			}

			docOutput = root;

		} catch (Exception e) {
			System.out.println("Error fill file from solution!");
		}

	}

	/**
	 * This Method fill a xml file with model atributes data.
	 */
	public void fillFileFromModelTree() {
		try {
			// ***MODEL TREE***

			// Creating element "Model"
			elmModel = fac.createOMElement("Model", "http://www.dees.ufmg.br", null);
			elmModel.addAttribute("class", "" + model.getClass().getSimpleName(), null);
			root.addChild(elmModel);

			docOutput = root;

		} catch (Exception e) {
			System.out.println("Error fill file from model atributes");
		}

	}

	/**
	 * This Method fill a xml file with model atributes data.
	 */
	public void fillFileFromNonLocalParameters() {
		try {

			// Creating element "NonLocalParameters"
			OMElement elmNonLocalParameters = fac.createOMElement("NonLocalParameters", "http://www.dees.ufmg.br", null);

			OMElement elmDistFunc = fac.createOMElement("DistributionFunction", "http://www.dees.ufmg.br", null);
			elmDistFunc.addAttribute("class", "" + ((NonLocalFemModel) model).getDistributionFunction().getClass().getSimpleName(), null);
			elmDistFunc.addAttribute("label", "" + "alpha", null);

			DistributionFunction distFunc = ((NonLocalFemModel) model).getDistributionFunction();

			// Creating element "DimL"
			OMElement elmDimL = fac.createOMElement("DimL", "http://www.dees.ufmg.br", null);
			elmDimL.addChild(fac.createOMText(String.valueOf(distFunc.getDimL())));
			elmDistFunc.addChild(elmDimL);

			// Creating element "Constant"
			OMElement elmCons = fac.createOMElement("DimL", "http://www.dees.ufmg.br", null);

			if (distFunc instanceof GaussianDistribution) {
				elmCons.addChild(fac.createOMText(String.valueOf(distFunc.getConstant())));
				elmDistFunc.addChild(elmCons);
			} else if (distFunc instanceof BellDistribution) {
				elmCons.addChild(fac.createOMText(String.valueOf(distFunc.getConstant())));
				elmDistFunc.addChild(elmCons);
			} else if (distFunc instanceof StepDistribution) {
				elmCons.addChild(fac.createOMText(String.valueOf(distFunc.getConstant())));
				elmDistFunc.addChild(elmCons);
			} else if (distFunc instanceof LinearDistribution) {

			} else if (distFunc instanceof ConstantDistribution) {

			}

			elmNonLocalParameters.addChild(elmDistFunc);

			elmModel.addChild(elmNonLocalParameters);

			docOutput = root;

		} catch (Exception e) {
			System.out.println("Error fill file from model atributes");
		}
	}

	/**
	 * This Method fill a xml file with model atributes data.
	 */
	public void fillFileFromProblemDriver() {
		try {

			// Creating element "ProblemDriver"
			OMElement elmProblemDriver = fac.createOMElement("ProblemDriver", "http://www.dees.ufmg.br", null);
			elmProblemDriver.addChild(fac.createOMText(String.valueOf(model.getProblemDriver().getClass().getSimpleName())));
			elmModel.addChild(elmProblemDriver);

			docOutput = root;

		} catch (Exception e) {
			System.out.println("Error fill file from model atributes");
		}

	}

	/**
	 * This Method fill a xml file with model atributes data.
	 */
	public void fillFileFromGlobalAnalysisModel() {
		try {

			// Creating element "GlobalAnalysisModel"
			OMElement elmGlobalAnalysisModel = fac.createOMElement("GlobalAnalysisModel", "http://www.dees.ufmg.br", null);
			elmGlobalAnalysisModel.addChild(fac.createOMText(String.valueOf(model.getGlobalAnalysisModel().getLabel())));
			elmModel.addChild(elmGlobalAnalysisModel);

			docOutput = root;

		} catch (Exception e) {
			System.out.println("Error fill file from model atributes");
		}

	}

	/**
	 * This Method fill a xml file with material data.
	 */
	public void fillFileFromMaterial() {

		try {
			// Creating formator
			DecimalFormat fmt = new DecimalFormat();
			DecimalFormatSymbols fsym = new DecimalFormatSymbols();
			fsym.setDecimalSeparator('.');
			fmt.setDecimalFormatSymbols(fsym);

			// All the objects which will be serializes are referenced here

			Material material;

			// OMElement elmModel = fac.createOMElement("Model", null);

			// ***MATERIALS TREE***

			// Creating element "MaterialList"
			OMElement elmMaterialList = fac.createOMElement("MaterialList", "http://www.dees.ufmg.br", null);
			elmModel.addChild(elmMaterialList);

			// Creating elements "Material"
			ListIterator<Material> materials = model.getMaterialsList().listIterator();
			while (materials.hasNext()) {
				material = materials.next();
				// Creating element "Material"
				OMElement elmMaterial = fac.createOMElement("Material", "http://www.dees.ufmg.br", null);
				elmMaterial.addAttribute("class", "" + material.getClass().getSimpleName(), null);
				elmMaterial.addAttribute("label", "" + material.getLabel(), null);
				elmMaterialList.addChild(elmMaterial);

				if (material.getMaterialValues().containsKey(Material.ELASTICITY)) {
					// Creating element "Elasticity"
					OMElement elmElasticity = fac.createOMElement("Elasticity", "http://www.dees.ufmg.br", null);
					elmElasticity.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.ELASTICITY))));
					elmMaterial.addChild(elmElasticity);
				}

				if (material.getMaterialValues().containsKey(Material.ELASTICITY22)) {
					// Creating element "Elasticity22"
					OMElement elmElasticity22 = fac.createOMElement("Elasticity22", "http://www.dees.ufmg.br", null);
					elmElasticity22.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.ELASTICITY22))));
					elmMaterial.addChild(elmElasticity22);
				}

				if (material.getMaterialValues().containsKey(Material.ELASTICITY33)) {
					// Creating element "Elasticity33"
					OMElement elmElasticity33 = fac.createOMElement("Elasticity33", "http://www.dees.ufmg.br", null);
					elmElasticity33.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.ELASTICITY33))));
					elmMaterial.addChild(elmElasticity33);
				}

				if (material.getMaterialValues().containsKey(Material.POISSON)) {
					// Creating element "Poisson"
					OMElement elmPoisson = fac.createOMElement("Poisson", "http://www.dees.ufmg.br", null);
					elmPoisson.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON))));
					elmMaterial.addChild(elmPoisson);
				}

				if (material.getMaterialValues().containsKey(Material.POISSON12)) {
					// Creating element "Poisson12"
					OMElement elmPoisson12 = fac.createOMElement("Poisson12", "http://www.dees.ufmg.br", null);
					elmPoisson12.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON12))));
					elmMaterial.addChild(elmPoisson12);
				}

				if (material.getMaterialValues().containsKey(Material.POISSON13)) {
					// Creating element "Poisson13"
					OMElement elmPoisson13 = fac.createOMElement("Poisson13", "http://www.dees.ufmg.br", null);
					elmPoisson13.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON13))));
					elmMaterial.addChild(elmPoisson13);
				}

				if (material.getMaterialValues().containsKey(Material.POISSON21)) {
					// Creating element "Poisson21"
					OMElement elmPoisson21 = fac.createOMElement("Poisson21", "http://www.dees.ufmg.br", null);
					elmPoisson21.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON21))));
					elmMaterial.addChild(elmPoisson21);
				}

				if (material.getMaterialValues().containsKey(Material.POISSON23)) {
					// Creating element "Poisson23"
					OMElement elmPoisson23 = fac.createOMElement("Poisson23", "http://www.dees.ufmg.br", null);
					elmPoisson23.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON23))));
					elmMaterial.addChild(elmPoisson23);
				}

				if (material.getMaterialValues().containsKey(Material.POISSON31)) {
					// Creating element "Poisson31"
					OMElement elmPoisson31 = fac.createOMElement("Poisson31", "http://www.dees.ufmg.br", null);
					elmPoisson31.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON31))));
					elmMaterial.addChild(elmPoisson31);
				}

				if (material.getMaterialValues().containsKey(Material.POISSON32)) {
					// Creating element "Poisson32"
					OMElement elmPoisson32 = fac.createOMElement("Poisson32", "http://www.dees.ufmg.br", null);
					elmPoisson32.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON32))));
					elmMaterial.addChild(elmPoisson32);
				}

				if (material.getMaterialValues().containsKey(Material.SHEAR_MODULUS)) {
					// Creating element "ShearModulus"
					OMElement elmShearModulus = fac.createOMElement("ShearModulus", "http://www.dees.ufmg.br", null);
					elmShearModulus.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.SHEAR_MODULUS))));
					elmMaterial.addChild(elmShearModulus);
				}

				if (material.getMaterialValues().containsKey(Material.SHEAR_MODULUS13)) {
					// Creating element "ShearModulus13"
					OMElement elmShearModulus13 = fac.createOMElement("ShearModulus13", "http://www.dees.ufmg.br", null);
					elmShearModulus13.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.SHEAR_MODULUS13))));
					elmMaterial.addChild(elmShearModulus13);
				}

				if (material.getMaterialValues().containsKey(Material.SHEAR_MODULUS23)) {
					// Creating element "ShearModulus23"
					OMElement elmShearModulus23 = fac.createOMElement("ShearModulus23", "http://www.dees.ufmg.br", null);
					elmShearModulus23.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.SHEAR_MODULUS23))));
					elmMaterial.addChild(elmShearModulus23);
				}

				if (material.getMaterialValues().containsKey(Material.SHEAR_FACTOR)) {
					// Creating element "ShearFactor"
					OMElement elmShearFactor = fac.createOMElement("ShearFactor", "http://www.dees.ufmg.br", null);
					elmShearFactor.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.SHEAR_FACTOR))));
					elmMaterial.addChild(elmShearFactor);
				}

				if (material.getMaterialValues().containsKey(Material.THERMAL_COEFF)) {
					// Creating element "ThermalCoeff"
					OMElement elmThermalCoeff = fac.createOMElement("ThermalCoeff", "http://www.dees.ufmg.br", null);
					elmThermalCoeff.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.THERMAL_COEFF))));
					elmMaterial.addChild(elmThermalCoeff);
				}

				if (material.getMaterialValues().containsKey(Material.DENSITY)) {
					// Creating element "Density"
					OMElement elmDensity = fac.createOMElement("Density", "http://www.dees.ufmg.br", null);
					elmDensity.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.DENSITY))));
					elmMaterial.addChild(elmDensity);
				}

				if (material.getMaterialValues().containsKey(Material.DAMPING_FACTOR)) {
					// Creating element "DampingFactor"
					OMElement elmDamping = fac.createOMElement("DampingFactor", "http://www.dees.ufmg.br", null);
					elmDamping.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.DAMPING_FACTOR))));
					elmMaterial.addChild(elmDamping);
				}

				if (material.getMaterialValues().containsKey(Steel.YIELDING)) {
					// Creating element "Yielding"
					OMElement elmYielding = fac.createOMElement("Yielding", "http://www.dees.ufmg.br", null);
					elmYielding.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Steel.YIELDING))));
					elmMaterial.addChild(elmYielding);
				}

				// if
				// (material.getMaterialValues().containsKey(ElastoPlasticMaterial.YIELDING))
				// {
				// // Creating element "Yielding"
				// OMElement elmYielding = fac.createOMElement("Yielding",
				// "http://www.dees.ufmg.br", null);
				// elmYielding.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ElastoPlasticMaterial.YIELDING))));
				// elmMaterial.addChild(elmYielding);
				// }
				//
				// if
				// (material.getMaterialValues().containsKey(MicromorphicMaterial.YIELDING))
				// {
				// // Creating element "Yielding"
				// OMElement elmYielding = fac.createOMElement("Yielding",
				// "http://www.dees.ufmg.br", null);
				// elmYielding.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.YIELDING))));
				// elmMaterial.addChild(elmYielding);
				// }

				if (material.getMaterialValues().containsKey(ElastoPlasticMaterial.HARDENING_MODULUS)) {
					// Creating element "HardeningModulus"
					OMElement elmHardeningModulus = fac.createOMElement("HardeningModulus", "http://www.dees.ufmg.br", null);
					elmHardeningModulus.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS))));
					elmMaterial.addChild(elmHardeningModulus);
				}

				// if
				// (material.getMaterialValues().containsKey(MicromorphicMaterial.HARDENING_MODULUS))
				// {
				// // Creating element "HardeningModulus"
				// OMElement elmHardeningModulus =
				// fac.createOMElement("HardeningModulus",
				// "http://www.dees.ufmg.br", null);
				// elmHardeningModulus.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.HARDENING_MODULUS))));
				// elmMaterial.addChild(elmHardeningModulus);
				// }

				if (material.getMaterialValues().containsKey(Concrete.F_CK)) {
					// Creating element "Fck"
					OMElement elmFck = fac.createOMElement("Fck", "http://www.dees.ufmg.br", null);
					elmFck.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.F_CK))));
					elmMaterial.addChild(elmFck);
				}

				if (material.getMaterialValues().containsKey(Concrete.F_C)) {
					// Creating element "Fc"
					OMElement elmFc = fac.createOMElement("Fc", "http://www.dees.ufmg.br", null);
					elmFc.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.F_C))));
					elmMaterial.addChild(elmFc);
				}

				if (material.getMaterialValues().containsKey(Concrete.F_T)) {
					// Creating element "Ft"
					OMElement elmFt = fac.createOMElement("Ft", "http://www.dees.ufmg.br", null);
					elmFt.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.F_T))));
					elmMaterial.addChild(elmFt);
				}

				if (material.getMaterialValues().containsKey(Concrete.E_C)) {
					// Creating element "ec"
					OMElement elmec = fac.createOMElement("ec", "http://www.dees.ufmg.br", null);
					elmec.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E_C))));
					elmMaterial.addChild(elmec);
				}

				if (material.getMaterialValues().containsKey(Concrete.E_T)) {
					// Creating element "et"
					OMElement elmet = fac.createOMElement("et", "http://www.dees.ufmg.br", null);
					elmet.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E_T))));
					elmMaterial.addChild(elmet);
				}

				if (material.getMaterialValues().containsKey(Concrete.E0)) {
					// Creating element "E0"
					OMElement elmE0 = fac.createOMElement("E0", "http://www.dees.ufmg.br", null);
					elmE0.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E0))));
					elmMaterial.addChild(elmE0);
				}
				if (material.getMaterialValues().containsKey(Concrete.E_S)) {
					// Creating element "Es"
					OMElement elmEs = fac.createOMElement("Es", "http://www.dees.ufmg.br", null);
					elmEs.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E_S))));
					elmMaterial.addChild(elmEs);
				}

				if (material.getMaterialValues().containsKey(PseudoRankineDamage.SURFACE_SHAPE)) {
					// Creating element "SurfaceShape"
					OMElement elmgf = fac.createOMElement("SurfaceShape", "http://www.dees.ufmg.br", null);
					elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PseudoRankineDamage.SURFACE_SHAPE))));
					elmMaterial.addChild(elmgf);
				}

				if (material.getMaterialValues().containsKey(Concrete.GF)) {
					// Creating element "gf"
					OMElement elmgf = fac.createOMElement("gf", "http://www.dees.ufmg.br", null);
					elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.GF))));
					elmMaterial.addChild(elmgf);
				}

				if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.H)) {
					// Creating element "LC" comprimento caracteristico
					OMElement elmgf = fac.createOMElement("LC", "http://www.dees.ufmg.br", null);
					elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.H))));
					elmMaterial.addChild(elmgf);
				}

				if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.BTH)) {
					// Creating element "Bth" fator de retencao ao cisalhamento
					OMElement elmgf = fac.createOMElement("Bth", "http://www.dees.ufmg.br", null);
					elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.BTH))));
					elmMaterial.addChild(elmgf);
				}

				if (material.getMaterialValues().containsKey(MazarsMaterial.ALPHA_T)) {
					OMElement elmgf = fac.createOMElement("Aph_T", "http://www.dees.ufmg.br", null);
					elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MazarsMaterial.ALPHA_T))));
					elmMaterial.addChild(elmgf);
				}

				if (material.getMaterialValues().containsKey(MazarsMaterial.ALPHA_C)) {
					OMElement elmgf = fac.createOMElement("Aph_C", "http://www.dees.ufmg.br", null);
					elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MazarsMaterial.ALPHA_C))));
					elmMaterial.addChild(elmgf);
				}

				if (material.getMaterialValues().containsKey(MazarsMaterial.BETHA_T)) {
					OMElement elmgf = fac.createOMElement("Betha_T", "http://www.dees.ufmg.br", null);
					elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MazarsMaterial.BETHA_T))));
					elmMaterial.addChild(elmgf);
				}

				if (material.getMaterialValues().containsKey(MazarsMaterial.BETHA_C)) {
					OMElement elmgf = fac.createOMElement("Betha_C", "http://www.dees.ufmg.br", null);
					elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MazarsMaterial.BETHA_C))));
					elmMaterial.addChild(elmgf);
				}

				if (material.getMaterialValues().containsKey(ExponentialDamage.KAPPA_0)) {
					OMElement elmgf = fac.createOMElement("KAPPA_0", "http://www.dees.ufmg.br", null);
					elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ExponentialDamage.KAPPA_0))));
					elmMaterial.addChild(elmgf);
				}

				if (material.getMaterialValues().containsKey(ExponentialSoftening.KAPPA_F)) {
					OMElement elmgf = fac.createOMElement("KAPPA_F", "http://www.dees.ufmg.br", null);
					elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ExponentialSoftening.KAPPA_F))));
					elmMaterial.addChild(elmgf);
				}

				if (material.getMaterialValues().containsKey(Concrete.BETA)) {
					// Creating element "Beta"
					OMElement elmBETA = fac.createOMElement("BETA", "http://www.dees.ufmg.br", null);
					elmBETA.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.BETA))));
					elmMaterial.addChild(elmBETA);
				}

				if (material.getMaterialValues().containsKey(Concrete.E_C0)) {
					// Creating element "Ec0"
					OMElement elmEc0 = fac.createOMElement("Ec0", "http://www.dees.ufmg.br", null);
					elmEc0.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E_C0))));
					elmMaterial.addChild(elmEc0);
				}
				if (material.getMaterialValues().containsKey(Concrete.E_CM)) {
					// Creating element "Ecm"
					OMElement elmEcm = fac.createOMElement("Ecm", "http://www.dees.ufmg.br", null);
					elmEcm.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E_CM))));
					elmMaterial.addChild(elmEcm);
				}

				if (material.getMaterialValues().containsKey(Concrete.F_CM)) {
					// Creating element "Fcm"
					OMElement elmFcm = fac.createOMElement("Fcm", "http://www.dees.ufmg.br", null);
					elmFcm.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.F_CM))));
					elmMaterial.addChild(elmFcm);
				}

				if (material.getMaterialValues().containsKey(Concrete.D_C1)) {
					// Creating element "Dc1"
					OMElement elmDc1 = fac.createOMElement("Dc1", "http://www.dees.ufmg.br", null);
					elmDc1.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.D_C1))));
					elmMaterial.addChild(elmDc1);
				}

				if (material.getMaterialValues().containsKey(Concrete.D_CU)) {
					// Creating element "Dcu"
					OMElement elmDcu = fac.createOMElement("Dcu", "http://www.dees.ufmg.br", null);
					elmDcu.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.D_CU))));
					elmMaterial.addChild(elmDcu);
				}

				if (material.getMaterialValues().containsKey(MicromorphicMaterial.LENGTH_BENDING)) {
					// Creating element "LengthBending"
					OMElement elmLengthBending = fac.createOMElement("LengthBending", "http://www.dees.ufmg.br", null);
					elmLengthBending.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING))));
					elmMaterial.addChild(elmLengthBending);
				}

				if (material.getMaterialValues().containsKey(MicromorphicMaterial.LENGTH_TORSION)) {
					// Creating element "LengthTorsion"
					OMElement elmLengthTorsion = fac.createOMElement("LengthTorsion", "http://www.dees.ufmg.br", null);
					elmLengthTorsion.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION))));
					elmMaterial.addChild(elmLengthTorsion);
				}

				if (material.getMaterialValues().containsKey(MicromorphicMaterial.ALPHA)) {
					// Creating element "Alpha"
					OMElement elmAlpha = fac.createOMElement("Alpha", "http://www.dees.ufmg.br", null);
					elmAlpha.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.ALPHA))));
					elmMaterial.addChild(elmAlpha);
				}

				if (material.getMaterialValues().containsKey(MicromorphicMaterial.ETA)) {
					// Creating element "Eta"
					OMElement elmEta = fac.createOMElement("Eta", "http://www.dees.ufmg.br", null);
					elmEta.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.ETA))));
					elmMaterial.addChild(elmEta);
				}

				if (material.getMaterialValues().containsKey(MicroplaneMaterial.A1)) {
					// Creating element "a1"
					OMElement elmA1 = fac.createOMElement("a1", "http://www.dees.ufmg.br", null);
					elmA1.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.A1))));
					elmMaterial.addChild(elmA1);
				}

				if (material.getMaterialValues().containsKey(MicroplaneMaterial.P1)) {
					// Creating element "p1"
					OMElement elmP1 = fac.createOMElement("p1", "http://www.dees.ufmg.br", null);
					elmP1.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.P1))));
					elmMaterial.addChild(elmP1);
				}

				if (material.getMaterialValues().containsKey(MicroplaneMaterial.A)) {
					// Creating element "a"
					OMElement elmA = fac.createOMElement("a", "http://www.dees.ufmg.br", null);
					elmA.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.A))));
					elmMaterial.addChild(elmA);
				}

				if (material.getMaterialValues().containsKey(MicroplaneMaterial.B)) {
					// Creating element "b"
					OMElement elmB = fac.createOMElement("b", "http://www.dees.ufmg.br", null);
					elmB.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.B))));
					elmMaterial.addChild(elmB);
				}

				if (material.getMaterialValues().containsKey(MicroplaneMaterial.P)) {
					// Creating element "p"
					OMElement elmP = fac.createOMElement("p", "http://www.dees.ufmg.br", null);
					elmP.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.P))));
					elmMaterial.addChild(elmP);
				}

				if (material.getMaterialValues().containsKey(MicroplaneMaterial.Q)) {
					// Creating element "q"
					OMElement elmQ = fac.createOMElement("q", "http://www.dees.ufmg.br", null);
					elmQ.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.Q))));
					elmMaterial.addChild(elmQ);
				}

				if (material.getMaterialValues().containsKey(MicroplaneMaterial.A2)) {
					// Creating element "a2"
					OMElement elmA2 = fac.createOMElement("a2", "http://www.dees.ufmg.br", null);
					elmA2.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.A2))));
					elmMaterial.addChild(elmA2);
				}

				if (material.getMaterialValues().containsKey(MicroplaneMaterial.P2)) {
					// Creating element "p2"
					OMElement elmP2 = fac.createOMElement("p2", "http://www.dees.ufmg.br", null);
					elmP2.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.P2))));
					elmMaterial.addChild(elmP2);
				}

				if (material.getMaterialValues().containsKey(MicroplaneMaterial.A3)) {
					// Creating element "a3"
					OMElement elmA3 = fac.createOMElement("a3", "http://www.dees.ufmg.br", null);
					elmA3.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.A3))));
					elmMaterial.addChild(elmA3);
				}

				if (material.getMaterialValues().containsKey(MicroplaneMaterial.P3)) {
					// Creating element "p3"
					OMElement elmP3 = fac.createOMElement("p3", "http://www.dees.ufmg.br", null);
					elmP3.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.P3))));
					elmMaterial.addChild(elmP3);
				}

				if (material.getMaterialValues().containsKey(MicroplaneMaterial.ETAO)) {
					// Creating element "etaO"
					OMElement elmEtaO = fac.createOMElement("etaO", "http://www.dees.ufmg.br", null);
					elmEtaO.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.ETAO))));
					elmMaterial.addChild(elmEtaO);
				}

				if (material.getMaterialValues().containsKey(MicroplaneMaterial.KA)) {
					// Creating element "ka"
					OMElement elmka = fac.createOMElement("ka", "http://www.dees.ufmg.br", null);
					elmka.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.KA))));
					elmMaterial.addChild(elmka);
				}

				if (material.getMaterialValues().containsKey(MicroplaneMaterial.A30)) {
					// Creating element "a3O"
					OMElement elma3O = fac.createOMElement("a30", "http://www.dees.ufmg.br", null);
					elma3O.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.A30))));
					elmMaterial.addChild(elma3O);
				}

				if (material.getMaterialValues().containsKey(MicroplaneMaterial.ALFA)) {
					// Creating element "alfa"
					OMElement elmalfa = fac.createOMElement("Alfa", "http://www.dees.ufmg.br", null);
					elmalfa.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.ALFA))));
					elmMaterial.addChild(elmalfa);
				}

				if (material.getMaterialValues().containsKey(MicroplaneMaterial.BETA)) {
					// Creating element "beta"
					OMElement elmbeta = fac.createOMElement("Beta", "http://www.dees.ufmg.br", null);
					elmbeta.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.BETA))));
					elmMaterial.addChild(elmbeta);
				}

				if (material.getMaterialValues().containsKey(MicroplaneMaterial.KO)) {
					// Creating element "k0"
					OMElement elmk0 = fac.createOMElement("K0", "http://www.dees.ufmg.br", null);
					elmk0.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.KO))));
					elmMaterial.addChild(elmk0);
				}

				if (material.getMaterialValues().containsKey(MicroplaneMaterial.RATIO)) {
					// Creating element "ratio"
					OMElement elmratio = fac.createOMElement("Ratio", "http://www.dees.ufmg.br", null);
					elmratio.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.RATIO))));
					elmMaterial.addChild(elmratio);
				}

				if (material.getMaterialValues().containsKey(MicromorphicMaterial.C)) {
					// Creating element "C"
					OMElement elmC = fac.createOMElement("C", "http://www.dees.ufmg.br", null);
					elmC.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.C))));
					elmMaterial.addChild(elmC);
				}

				if (material.getMaterialValues().containsKey(MicromorphicMaterial.H)) {
					// Creating element "H"
					OMElement elmH = fac.createOMElement("H", "http://www.dees.ufmg.br", null);
					elmH.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.H))));
					elmMaterial.addChild(elmH);
				}

				if (material.getMaterialValues().containsKey(MicromorphicMaterial.LENGTH_TENSION)) {
					// Creating element "LengthTension"
					OMElement elmLengthTension = fac.createOMElement("LengthTension", "http://www.dees.ufmg.br", null);
					elmLengthTension.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.LENGTH_TENSION))));
					elmMaterial.addChild(elmLengthTension);
				}
				if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.ALFA_STRAIN)) {
					// Creating element "AlfaStrainMic"
					OMElement elmAlfaStrainMic = fac.createOMElement("AlfaStrainMic", "http://www.dees.ufmg.br", null);
					elmAlfaStrainMic.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN))));
					elmMaterial.addChild(elmAlfaStrainMic);
				}
				if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.ALFA_CURVATURE)) {
					// Creating element "AlfaCurvature"
					OMElement elmAlfaCurvature = fac.createOMElement("AlfaCurvature", "http://www.dees.ufmg.br", null);
					elmAlfaCurvature.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_CURVATURE))));
					elmMaterial.addChild(elmAlfaCurvature);
				}
				if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_GRAD)) {
					// Creating element "AlfaMicroexpansionGrad"
					OMElement elmAlfaMicroexpansionGrad = fac.createOMElement("AlfaMicroexpansionGrad", "http://www.dees.ufmg.br", null);
					elmAlfaMicroexpansionGrad.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_GRAD))));
					elmMaterial.addChild(elmAlfaMicroexpansionGrad);
				}
				if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.BETA_STRAIN)) {
					// Creating element "BetaStrainMic"
					OMElement elmBetaStrainMic = fac.createOMElement("BetaStrainMic", "http://www.dees.ufmg.br", null);
					elmBetaStrainMic.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN))));
					elmMaterial.addChild(elmBetaStrainMic);
				}
				if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.BETA_CURVATURE)) {
					// Creating element "BetaCurvature"
					OMElement elmBetaCurvature = fac.createOMElement("BetaCurvature", "http://www.dees.ufmg.br", null);
					elmBetaCurvature.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.BETA_CURVATURE))));
					elmMaterial.addChild(elmBetaCurvature);
				}
				if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_GRAD)) {
					// Creating element "BetaMicroexpansionGrad"
					OMElement elmBetaMicroexpansionGrad = fac.createOMElement("BetaMicroexpansionGrad", "http://www.dees.ufmg.br", null);
					elmBetaMicroexpansionGrad.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_GRAD))));
					elmMaterial.addChild(elmBetaMicroexpansionGrad);
				}
				if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.KO_STRAIN)) {
					// Creating element "k0StrainMic"
					OMElement elmk0StrainMic = fac.createOMElement("k0StrainMic", "http://www.dees.ufmg.br", null);
					elmk0StrainMic.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN))));
					elmMaterial.addChild(elmk0StrainMic);
				}
				if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.KO_CURVATURE)) {
					// Creating element "k0Curvature"
					OMElement elmk0Curvature = fac.createOMElement("k0Curvature", "http://www.dees.ufmg.br", null);
					elmk0Curvature.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE))));
					elmMaterial.addChild(elmk0Curvature);
				}
				if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD)) {
					// Creating element "k0MicroexpansionGrad"
					OMElement elmk0MicroexpansionGrad = fac.createOMElement("k0MicroexpansionGrad", "http://www.dees.ufmg.br", null);
					elmk0MicroexpansionGrad.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD))));
					elmMaterial.addChild(elmk0MicroexpansionGrad);
				}
				if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.ALFA_STRAIN)) {
					// Creating element "AlfaStrain"
					OMElement elmAlfaStrain = fac.createOMElement("AlfaStrain", "http://www.dees.ufmg.br", null);
					elmAlfaStrain.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.ALFA_STRAIN))));
					elmMaterial.addChild(elmAlfaStrain);
				}
				if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.ALFA_CURVATURE)) {
					// Creating element "AlfaCurvature"
					OMElement elmAlfaCurvature = fac.createOMElement("AlfaCurvature", "http://www.dees.ufmg.br", null);
					elmAlfaCurvature.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.ALFA_CURVATURE))));
					elmMaterial.addChild(elmAlfaCurvature);
				}
				if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.BETA_STRAIN)) {
					// Creating element "BetaStrain"
					OMElement elmBetaStrain = fac.createOMElement("BetaStrain", "http://www.dees.ufmg.br", null);
					elmBetaStrain.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.BETA_STRAIN))));
					elmMaterial.addChild(elmBetaStrain);
				}
				if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.BETA_CURVATURE)) {
					// Creating element "BetaCurvature"
					OMElement elmBetaCurvature = fac.createOMElement("BetaCurvature", "http://www.dees.ufmg.br", null);
					elmBetaCurvature.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.BETA_CURVATURE))));
					elmMaterial.addChild(elmBetaCurvature);
				}
				if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.KO_STRAIN)) {
					// Creating element "k0Strain"
					OMElement elmk0Strain = fac.createOMElement("k0Strain", "http://www.dees.ufmg.br", null);
					elmk0Strain.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.KO_STRAIN))));
					elmMaterial.addChild(elmk0Strain);
				}
				if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.KO_CURVATURE)) {
					// Creating element "k0Curvature"
					OMElement elmk0Curvature = fac.createOMElement("k0Curvature", "http://www.dees.ufmg.br", null);
					elmk0Curvature.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.KO_CURVATURE))));
					elmMaterial.addChild(elmk0Curvature);
				}

				if (material.getMaterialValues().containsKey(BidissipativeMaterial.A_T)) {
					OMElement elmMatPar = fac.createOMElement("at", "http://www.dees.ufmg.br", null);
					elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.A_T))));
					elmMaterial.addChild(elmMatPar);
				}
				if (material.getMaterialValues().containsKey(BidissipativeMaterial.B_T)) {
					OMElement elmMatPar = fac.createOMElement("bt", "http://www.dees.ufmg.br", null);
					elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.B_T))));
					elmMaterial.addChild(elmMatPar);
				}
				if (material.getMaterialValues().containsKey(BidissipativeMaterial.KA_T)) {
					OMElement elmMatPar = fac.createOMElement("kat", "http://www.dees.ufmg.br", null);
					elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.KA_T))));
					elmMaterial.addChild(elmMatPar);
				}
				if (material.getMaterialValues().containsKey(BidissipativeMaterial.A_C)) {
					OMElement elmMatPar = fac.createOMElement("ac", "http://www.dees.ufmg.br", null);
					elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.A_C))));
					elmMaterial.addChild(elmMatPar);
				}
				if (material.getMaterialValues().containsKey(BidissipativeMaterial.B_C)) {
					OMElement elmMatPar = fac.createOMElement("bc", "http://www.dees.ufmg.br", null);
					elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.B_C))));
					elmMaterial.addChild(elmMatPar);
				}
				if (material.getMaterialValues().containsKey(BidissipativeMaterial.KA_C)) {
					OMElement elmMatPar = fac.createOMElement("kac", "http://www.dees.ufmg.br", null);
					elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.KA_C))));
					elmMaterial.addChild(elmMatPar);
				}
				if (material.getMaterialValues().containsKey(BidissipativeMaterial.F_T_0)) {
					OMElement elmMatPar = fac.createOMElement("ft0", "http://www.dees.ufmg.br", null);
					elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.F_T_0))));
					elmMaterial.addChild(elmMatPar);
				}
				if (material.getMaterialValues().containsKey(BidissipativeMaterial.F_C_0)) {
					OMElement elmMatPar = fac.createOMElement("fc0", "http://www.dees.ufmg.br", null);
					elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.F_C_0))));
					elmMaterial.addChild(elmMatPar);
				}
				if (material.getMaterialValues().containsKey(BidissipativeMaterial.F_T_E)) {
					OMElement elmMatPar = fac.createOMElement("fte", "http://www.dees.ufmg.br", null);
					elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.F_T_E))));
					elmMaterial.addChild(elmMatPar);
				}
				if (material.getMaterialValues().containsKey(BidissipativeMaterial.F_C_E)) {
					OMElement elmMatPar = fac.createOMElement("fce", "http://www.dees.ufmg.br", null);
					elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.F_C_E))));
					elmMaterial.addChild(elmMatPar);
				}
				if (material.getMaterialValues().containsKey(BidissipativeMaterial.D_T_0)) {
					OMElement elmMatPar = fac.createOMElement("Dt0", "http://www.dees.ufmg.br", null);
					elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.D_T_0))));
					elmMaterial.addChild(elmMatPar);
				}
				if (material.getMaterialValues().containsKey(BidissipativeMaterial.D_C_0)) {
					OMElement elmMatPar = fac.createOMElement("Dc0", "http://www.dees.ufmg.br", null);
					elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.D_C_0))));
					elmMaterial.addChild(elmMatPar);
				}
				if (material.getMaterialValues().containsKey(BidissipativeMaterial.C_T)) {
					OMElement elmMatPar = fac.createOMElement("ct", "http://www.dees.ufmg.br", null);
					elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.C_T))));
					elmMaterial.addChild(elmMatPar);
				}
				if (material.getMaterialValues().containsKey(BidissipativeMaterial.C_C)) {
					OMElement elmMatPar = fac.createOMElement("cc", "http://www.dees.ufmg.br", null);
					elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.C_C))));
					elmMaterial.addChild(elmMatPar);
				}
				if (material.getMaterialValues().containsKey(BidissipativeMaterial.BTH_T)) {
					OMElement elmMatPar = fac.createOMElement("btht", "http://www.dees.ufmg.br", null);
					elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.BTH_T))));
					elmMaterial.addChild(elmMatPar);
				}
				if (material.getMaterialValues().containsKey(BidissipativeMaterial.BTH_C)) {
					OMElement elmMatPar = fac.createOMElement("bthc", "http://www.dees.ufmg.br", null);
					elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.BTH_C))));
					elmMaterial.addChild(elmMatPar);
				}
				if (material.getMaterialValues().containsKey(LemaitreMaterial.CONSTANT_R)) {
					OMElement elmMatPar = fac.createOMElement("CONSTANT_R", "http://www.dees.ufmg.br", null);
					elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(LemaitreMaterial.CONSTANT_R))));
					elmMaterial.addChild(elmMatPar);
				}
				if (material.getMaterialValues().containsKey(LemaitreMaterial.CONSTANT_S)) {
					OMElement elmMatPar = fac.createOMElement("CONSTANT_S", "http://www.dees.ufmg.br", null);
					elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(LemaitreMaterial.CONSTANT_S))));
					elmMaterial.addChild(elmMatPar);
				}

				if (material.getMaterialValues().containsKey(DeVreeMaterial.K_R)) {
					OMElement elmMatPar = fac.createOMElement("Kr", "http://www.dees.ufmg.br", null);
					elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(DeVreeMaterial.K_R))));
					elmMaterial.addChild(elmMatPar);
				}

				if (material instanceof ThermoForceMaterial) {
					OMElement elmTagDamLaw = fac.createOMElement("ThermoForceDamageLaw", "http://www.dees.ufmg.br", null);
					elmTagDamLaw.addAttribute("class", "" + ((ThermoForceMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
					elmMaterial.addChild(elmTagDamLaw);

					DamageLaw damLaw = ((ThermoForceMaterial) material).getDamageLaw();
					fillFileFromDamageLaw(elmTagDamLaw, damLaw);
				}

				if (material instanceof IFIMaterial) {
					OMElement elmTagDamLaw = fac.createOMElement("IFIDamageLaw", "http://www.dees.ufmg.br", null);
					elmTagDamLaw.addAttribute("class", "" + ((IFIMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
					elmMaterial.addChild(elmTagDamLaw);

					DamageLaw damLaw = ((IFIMaterial) material).getDamageLaw();
					fillFileFromDamageLaw(elmTagDamLaw, damLaw);
				}
				
				if (material instanceof SimoJuMaterial) {
					OMElement elmTagDamLaw = fac.createOMElement("SimoJuDamageLaw", "http://www.dees.ufmg.br", null);
					elmTagDamLaw.addAttribute("class", "" + ((SimoJuMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
					elmMaterial.addChild(elmTagDamLaw);

					DamageLaw damLaw = ((SimoJuMaterial) material).getDamageLaw();
					fillFileFromDamageLaw(elmTagDamLaw, damLaw);
				}

				if (material instanceof JuMaterial) {
					OMElement elmTagDamLaw = fac.createOMElement("JuDamageLaw", "http://www.dees.ufmg.br", null);
					elmTagDamLaw.addAttribute("class", "" + ((JuMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
					elmMaterial.addChild(elmTagDamLaw);

					DamageLaw damLaw = ((JuMaterial) material).getDamageLaw();
					fillFileFromDamageLaw(elmTagDamLaw, damLaw);
				}

				if (material instanceof MazarsMaterial) {
					OMElement elmTagDamLaw = fac.createOMElement("MazarsDamageLaw", "http://www.dees.ufmg.br", null);
					elmTagDamLaw.addAttribute("class", "" + ((MazarsMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
					elmMaterial.addChild(elmTagDamLaw);

					DamageLaw damLaw = ((MazarsMaterial) material).getDamageLaw();
					fillFileFromDamageLaw(elmTagDamLaw, damLaw);
				}

				if (material instanceof MazarsLemaitreMaterial) {
					OMElement elmTagDamLaw = fac.createOMElement("MazarsLemaitreDamageLaw", "http://www.dees.ufmg.br", null);
					elmTagDamLaw.addAttribute("class", "" + ((MazarsLemaitreMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
					elmMaterial.addChild(elmTagDamLaw);

					DamageLaw damLaw = ((MazarsLemaitreMaterial) material).getDamageLaw();
					fillFileFromDamageLaw(elmTagDamLaw, damLaw);
				}

				if (material instanceof DeVreeMaterial) {
					OMElement elmTagDamLaw = fac.createOMElement("DeVreeDamageLaw", "http://www.dees.ufmg.br", null);
					elmTagDamLaw.addAttribute("class", "" + ((DeVreeMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
					elmMaterial.addChild(elmTagDamLaw);

					DamageLaw damLaw = ((DeVreeMaterial) material).getDamageLaw();
					fillFileFromDamageLaw(elmTagDamLaw, damLaw);
				}

				if (material instanceof LemaitreChabocheMaterial) {
					OMElement elmTagDamLaw = fac.createOMElement("LemaitreChabocheDamageLaw", "http://www.dees.ufmg.br", null);
					elmTagDamLaw.addAttribute("class", "" + ((LemaitreChabocheMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
					elmMaterial.addChild(elmTagDamLaw);

					DamageLaw damLaw = ((LemaitreChabocheMaterial) material).getDamageLaw();
					fillFileFromDamageLaw(elmTagDamLaw, damLaw);
				}

				if (material instanceof VolumetricMaterial || material instanceof VolumetricDeviatoricMaterial) {
					// Tension
					OMElement elmTensionDamLaw = fac.createOMElement("VolumetricTensionEvolution", "http://www.dees.ufmg.br", null);
					elmTensionDamLaw.addAttribute("class", "" + ((VolumetricMaterial) material).getVolumetricTensionLaw().getClass().getSimpleName(), null);
					elmMaterial.addChild(elmTensionDamLaw);
					DamageLaw tensionDamLaw = ((VolumetricMaterial) material).getVolumetricTensionLaw();
					fillFileFromDamageLaw(elmTensionDamLaw, tensionDamLaw);

					// Compression
					OMElement elmCompressionDamLaw = fac.createOMElement("VolumetricCompressionEvolution", "http://www.dees.ufmg.br", null);
					elmCompressionDamLaw.addAttribute("class", "" + ((VolumetricMaterial) material).getVolumetricCompressionLaw().getClass().getSimpleName(), null);
					elmMaterial.addChild(elmCompressionDamLaw);
					DamageLaw compressionDamLaw = ((VolumetricMaterial) material).getVolumetricCompressionLaw();
					fillFileFromDamageLaw(elmCompressionDamLaw, compressionDamLaw);

					// Deviatoric
					if (material instanceof VolumetricDeviatoricMaterial) {
						OMElement elmDeviatoricDamLaw = fac.createOMElement("DeviatoricEvolution", "http://www.dees.ufmg.br", null);
						elmDeviatoricDamLaw.addAttribute("class", "" + ((VolumetricDeviatoricMaterial) material).getDeviatoricLaw().getClass().getSimpleName(), null);
						elmMaterial.addChild(elmDeviatoricDamLaw);
						DamageLaw deviatoricDamLaw = ((VolumetricMaterial) material).getVolumetricTensionLaw();
						fillFileFromDamageLaw(elmDeviatoricDamLaw, deviatoricDamLaw);
					}
				}
				
				if (material instanceof BondMaterial) {
					OMElement elmTagBondLawX = fac.createOMElement("BondLawX", "http://www.dees.ufmg.br", null);
					elmTagBondLawX.addAttribute("class", "" + ((BondMaterial) material).getLawX().getClass().getSimpleName(), null);
					elmMaterial.addChild(elmTagBondLawX);
					BondLaw bondLawX = ((BondMaterial) material).getLawX();
					fillFileFromBondLaw(elmTagBondLawX, bondLawX);
					
					
					OMElement elmTagBondLawY = fac.createOMElement("BondLawY", "http://www.dees.ufmg.br", null);
					elmTagBondLawY.addAttribute("class", "" + ((BondMaterial) material).getLawY().getClass().getSimpleName(), null);
					elmMaterial.addChild(elmTagBondLawY);
					BondLaw bondLawY = ((BondMaterial) material).getLawY();
					fillFileFromBondLaw(elmTagBondLawY, bondLawY);
					
					
					OMElement elmTagBondLawZ = fac.createOMElement("BondLawZ", "http://www.dees.ufmg.br", null);
					elmTagBondLawZ.addAttribute("class", "" + ((BondMaterial) material).getLawZ().getClass().getSimpleName(), null);
					elmMaterial.addChild(elmTagBondLawZ);

					BondLaw bondLawZ = ((BondMaterial) material).getLawZ();
					fillFileFromBondLaw(elmTagBondLawZ, bondLawZ);
					
				}
				
			}

			docOutput = root;

		} catch (Exception e) {
			System.out.println("Error fill file from Material!");
		}

	}

	/**
	 * @param elmTagDamLaw omelement.
	 * @param damLaw damage law
	 */
	public void fillFileFromDamageLaw(OMElement elmTagDamLaw, DamageLaw damLaw) {
		OMElement elmDLV = fac.createOMElement("DamageLawVariables", "http://www.dees.ufmg.br", null);
		if (damLaw instanceof DamageLawExponential) {
			OMElement elmMatPar = fac.createOMElement("ALPHA", "http://www.dees.ufmg.br", null);
			elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawExponential) damLaw).getAlpha())));
			elmDLV.addChild(elmMatPar);

			elmMatPar = fac.createOMElement("BETHA", "http://www.dees.ufmg.br", null);
			elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawExponential) damLaw).getBetha())));
			elmDLV.addChild(elmMatPar);

			elmMatPar = fac.createOMElement("KAPPA", "http://www.dees.ufmg.br", null);
			elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawExponential) damLaw).getKappa())));
			elmDLV.addChild(elmMatPar);
		}
		if (damLaw instanceof DamageLawContinuumPolynomial) {
			OMElement elmMatPar = fac.createOMElement("TLim", "http://www.dees.ufmg.br", null);
			elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawContinuumPolynomial) damLaw).getTLim())));
			elmDLV.addChild(elmMatPar);

			elmMatPar = fac.createOMElement("DLim", "http://www.dees.ufmg.br", null);
			elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawContinuumPolynomial) damLaw).getDLim())));
			elmDLV.addChild(elmMatPar);

			elmMatPar = fac.createOMElement("Eeq", "http://www.dees.ufmg.br", null);
			elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawContinuumPolynomial) damLaw).getEeq())));
			elmDLV.addChild(elmMatPar);
		}
		if (damLaw instanceof DamageLawPolynomial) {
			OMElement elmMatPar = fac.createOMElement("ALPHA", "http://www.dees.ufmg.br", null);
			elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPolynomial) damLaw).getAlpha())));
			elmDLV.addChild(elmMatPar);

			elmMatPar = fac.createOMElement("BETHA", "http://www.dees.ufmg.br", null);
			elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPolynomial) damLaw).getBetha())));
			elmDLV.addChild(elmMatPar);

			elmMatPar = fac.createOMElement("KAPPA", "http://www.dees.ufmg.br", null);
			elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPolynomial) damLaw).getKappa())));
			elmDLV.addChild(elmMatPar);
		}
		if (damLaw instanceof DamageLawLinear) {
			OMElement elmMatPar = fac.createOMElement("Kdl0", "http://www.dees.ufmg.br", null);
			elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawLinear) damLaw).getK0())));
			elmDLV.addChild(elmMatPar);

			elmMatPar = fac.createOMElement("KdlF", "http://www.dees.ufmg.br", null);
			elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawLinear) damLaw).getKf())));
			elmDLV.addChild(elmMatPar);
		}
		if (damLaw instanceof DamageLawBiLinear) {
			OMElement elmMatPar = fac.createOMElement("Kdbl0", "http://www.dees.ufmg.br", null);
			elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawBiLinear) damLaw).getK0())));
			elmDLV.addChild(elmMatPar);

			elmMatPar = fac.createOMElement("KdblCR", "http://www.dees.ufmg.br", null);
			elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawBiLinear) damLaw).getKcr())));
			elmDLV.addChild(elmMatPar);

			elmMatPar = fac.createOMElement("KdblU", "http://www.dees.ufmg.br", null);
			elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawBiLinear) damLaw).getKu())));
			elmDLV.addChild(elmMatPar);

			elmMatPar = fac.createOMElement("Fdbl0", "http://www.dees.ufmg.br", null);
			elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawBiLinear) damLaw).getF0())));
			elmDLV.addChild(elmMatPar);

			elmMatPar = fac.createOMElement("FdblCR", "http://www.dees.ufmg.br", null);
			elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawBiLinear) damLaw).getFcr())));
			elmDLV.addChild(elmMatPar);

			elmMatPar = fac.createOMElement("FdblU", "http://www.dees.ufmg.br", null);
			elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawBiLinear) damLaw).getFu())));
			elmDLV.addChild(elmMatPar);
		}

		OMElement elmMatPar = fac.createOMElement("DamageThreshold", "http://www.dees.ufmg.br", null);
		elmMatPar.addChild(fac.createOMText(String.valueOf(damLaw.getDamageThreshold())));
		elmDLV.addChild(elmMatPar);

		elmTagDamLaw.addChild(elmDLV);
	}

	/**
	 * @param elmTagDamLaw omelement.
	 * @param damLaw damage law
	 */
	public void fillFileFromBondLaw(OMElement elmTagBondLaw, BondLaw bondLaw) {
		OMElement elmDLV = fac.createOMElement("BondLawVariables", "http://www.dees.ufmg.br", null);
		if (bondLaw instanceof BondCEB90) {
			OMElement elmBondPar = fac.createOMElement("s1", "http://www.dees.ufmg.br", null);
			elmBondPar.addChild(fac.createOMText(String.valueOf(((BondCEB90) bondLaw).getS1())));
			elmDLV.addChild(elmBondPar);

			elmBondPar = fac.createOMElement("s2", "http://www.dees.ufmg.br", null);
			elmBondPar.addChild(fac.createOMText(String.valueOf(((BondCEB90) bondLaw).getS2())));
			elmDLV.addChild(elmBondPar);
			
			elmBondPar = fac.createOMElement("s3", "http://www.dees.ufmg.br", null);
			elmBondPar.addChild(fac.createOMText(String.valueOf(((BondCEB90) bondLaw).getS3())));
			elmDLV.addChild(elmBondPar);
			
			elmBondPar = fac.createOMElement("TauMax", "http://www.dees.ufmg.br", null);
			elmBondPar.addChild(fac.createOMText(String.valueOf(((BondCEB90) bondLaw).getTmax())));
			elmDLV.addChild(elmBondPar);
			
			elmBondPar = fac.createOMElement("TauF", "http://www.dees.ufmg.br", null);
			elmBondPar.addChild(fac.createOMText(String.valueOf(((BondCEB90) bondLaw).getTf())));
			elmDLV.addChild(elmBondPar);
			
			elmBondPar = fac.createOMElement("BOND_ALPHA", "http://www.dees.ufmg.br", null);
			elmBondPar.addChild(fac.createOMText(String.valueOf(((BondCEB90) bondLaw).getAlfa())));
			elmDLV.addChild(elmBondPar);
			
		}
		elmTagBondLaw.addChild(elmDLV);
	}	
		
	/**
	 * This Method fill a xml file with cross sections data.
	 */
	public void fillFileFromCrossSections() {

		try {
			// Creating formator
			DecimalFormat fmt = new DecimalFormat();
			DecimalFormatSymbols fsym = new DecimalFormatSymbols();
			fsym.setDecimalSeparator('.');
			fmt.setDecimalFormatSymbols(fsym);

			// All the objects which will be serializes are referenced here

			MaterialPoint degenerationPoint;
			Degeneration dg;

			// ***DEGENERATIONS TREE***

			// Creating element "DegenerationList"
			OMElement elmDegenerationList = fac.createOMElement("DegenerationList", "http://www.dees.ufmg.br", null);
			elmModel.addChild(elmDegenerationList);

			// Creating DOM elements "Degeneration"
			ListIterator<Degeneration> dgns = model.getDegenerationsList().listIterator();
			while (dgns.hasNext()) {

				dg = dgns.next();
				// Creating element "Degeneration"
				OMElement elmDegeneration = fac.createOMElement("Degeneration", "http://www.dees.ufmg.br", null);
				elmDegeneration.addAttribute("class", "" + dg.getClass().getSimpleName(), null);
				elmDegeneration.addAttribute("label", "" + dg.getOriginalLabel(), null);
				elmDegenerationList.addChild(elmDegeneration);

				// Creating elements "DegenerationPoint"
				ListIterator<MaterialPoint> pnts = dg.getMaterialPoints().listIterator();
				int k = 1;
				while (pnts.hasNext()) {
					degenerationPoint = pnts.next();

					if (degenerationPoint instanceof MicroplaneMaterialPoint) {
						break;
					} else {
						OMElement elmDegenerationPoint = fac.createOMElement("DegenerationPoint", "http://www.dees.ufmg.br", null);
						elmDegenerationPoint.addAttribute("SectionCoord", "" + (String.valueOf(fmt.format(degenerationPoint.getPoint().getY()))) + " " + (String.valueOf(fmt.format(degenerationPoint.getPoint().getZ()))), null);
						elmDegenerationPoint.addAttribute("label", "" + k, null);
						elmDegeneration.addChild(elmDegenerationPoint);

						// Creating element "PointMaterial"
						OMElement elmPointMaterial = fac.createOMElement("PointMaterial", "http://www.dees.ufmg.br", null);
						elmPointMaterial.addChild(fac.createOMText(degenerationPoint.getMaterial().getLabel()));
						elmDegenerationPoint.addChild(elmPointMaterial);

						// Creating element "PointAnalysisModel"
						OMElement elmPointAnalysisModel = fac.createOMElement("PointAnalysisModel", "http://www.dees.ufmg.br", null);
						elmPointAnalysisModel.addChild(fac.createOMText(degenerationPoint.getContinuousPointModel().getLabel()));
						elmDegenerationPoint.addChild(elmPointAnalysisModel);

						// Creating element "PointConstitutiveModel"
						OMElement elmPointConstitutiveModel = fac.createOMElement("PointConstitutiveModel", "http://www.dees.ufmg.br", null);
						elmPointConstitutiveModel.addChild(fac.createOMText(degenerationPoint.getCm().getLabel()));
						elmDegenerationPoint.addChild(elmPointConstitutiveModel);

						// Creating elements "Area"
						OMElement elmPointArea = fac.createOMElement("Area", "http://www.dees.ufmg.br", null);
						elmPointArea.addChild(fac.createOMText(String.valueOf(fmt.format(degenerationPoint.getVolume().getDy())) + " " + String.valueOf(fmt.format(degenerationPoint.getVolume().getDz()))));
						elmDegenerationPoint.addChild(elmPointArea);

						k++;
					}

				}

				if (dg instanceof CrossSection) {

					HalfEdgeDataStructure dataStructure;
					if (crossSectionData != null) {
						dataStructure = crossSectionData.get(dg.getLabel());
					} else {
						dataStructure = null;
					}

					// checks if the crosssection was created with the editor
					if (dataStructure != null) {

						OMElement elmDegenerationGeometry = fac.createOMElement("DegenerationGeometry", "http://www.dees.ufmg.br", null);
						elmDegeneration.addChild(elmDegenerationGeometry);
						elmDegenerationGeometry.addAttribute("label", "" + dg.getLabel(), null);
						// elmdegenerationsGeometryList.addChild(elmDegenerationGeometry);

						// The point and its label
						IPoint3d p;
						String l;

						OMElement elmVerticesList = fac.createOMElement("DGVerticesList", "http://www.dees.ufmg.br", null);

						elmDegenerationGeometry.addChild(elmVerticesList);

						// Creating DOM elements "IPoint3d"
						ArrayList<IPoint3d> pointList = new ArrayList<IPoint3d>();
						ArrayList<String> labelList = new ArrayList<String>();

						for (int j = 0; j < dataStructure.getVerticesList().size(); j++) {
							pointList.add(dataStructure.getVerticesList().get(j).getCoords());
							labelList.add(dataStructure.getVerticesList().get(j).getId());
						}

						// The vertices list
						ListIterator<IPoint3d> points = pointList.listIterator();
						ListIterator<String> labels = labelList.listIterator();

						while (points.hasNext()) {
							p = points.next();
							l = labels.next();
							// Creating element "Degeneration"
							OMElement elmVertex = fac.createOMElement("DGVertex", "http://www.dees.ufmg.br", null);
							elmVertex.addAttribute("label", "" + l, null);

							OMElement elmCoord = fac.createOMElement("Coord", "http://www.dees.ufmg.br", null);
							fmt.applyPattern("###0.000000000000");
							elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(p.getX()))));
							elmCoord.addChild(fac.createOMText(" "));
							elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(p.getY()))));
							elmCoord.addChild(fac.createOMText(" "));
							elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(p.getZ()))));
							elmVertex.addChild(elmCoord);

							elmVerticesList.addChild(elmVertex);
						}

						// the face
						Face f;
						// The material points list
						ListIterator<Face> faces = dataStructure.getFacesList().listIterator();
						while (faces.hasNext()) {
							f = faces.next();
							// IPoint3d mp = (IPoint3d)f.getValue("point");
							OMElement elmMaterialPointGeometry = fac.createOMElement("MaterialPointGeometry", "http://www.dees.ufmg.br", null);
							elmMaterialPointGeometry.addAttribute("label", "" + f.getId(), null);

							ArrayList<String> vLabel = new ArrayList<String>();
							// Composing the incidence list
							for (int j = 0; j < f.getLoopList().get(0).getHalfEdgeList().size(); j++) {
								String idS = f.getLoopList().get(0).getHalfEdgeList().get(j).getEdge().getVStart().getId();
								String idE = f.getLoopList().get(0).getHalfEdgeList().get(j).getEdge().getVEnd().getId();
								if (!vLabel.contains(idS)) {
									vLabel.add(idS);
								}
								if (!vLabel.contains(idE)) {
									vLabel.add(idE);
								}
							}

							OMElement elmIncidence = fac.createOMElement("Incidence", "http://www.dees.ufmg.br", null);
							elmIncidence.addChild(fac.createOMText(vLabel.get(0)));
							elmIncidence.addChild(fac.createOMText(" "));
							elmIncidence.addChild(fac.createOMText(vLabel.get(1)));
							elmIncidence.addChild(fac.createOMText(" "));
							elmIncidence.addChild(fac.createOMText(vLabel.get(2)));
							elmIncidence.addChild(fac.createOMText(" "));
							elmIncidence.addChild(fac.createOMText(vLabel.get(3)));

							elmMaterialPointGeometry.addChild(elmIncidence);
							elmDegenerationGeometry.addChild(elmMaterialPointGeometry);
						}
					}
				}

				if (dg instanceof PrescribedDegeneration) {

					// Creating elements "Area"
					if (((PrescribedDegeneration) dg).getArea() != 0) {
						OMElement elmArea = fac.createOMElement("Area", "http://www.dees.ufmg.br", null);
						fmt.applyPattern("##0.0000000000");
						elmArea.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getArea()))));
						elmDegeneration.addChild(elmArea);
					}

					// Creating elements "Ix"
					if (((PrescribedDegeneration) dg).getIx() != 0) {
						OMElement elmIx = fac.createOMElement("Ix", "http://www.dees.ufmg.br", null);
						fmt.applyPattern("0.00000E00");
						elmIx.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getIx()))));
						elmDegeneration.addChild(elmIx);
					}

					// Creating elements "Iy"
					if (((PrescribedDegeneration) dg).getIy() != 0) {
						OMElement elmIy = fac.createOMElement("Iy", "http://www.dees.ufmg.br", null);
						fmt.applyPattern("0.00000E00");
						elmIy.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getIy()))));
						elmDegeneration.addChild(elmIy);
					}

					// Creating elements "Iz"
					if (((PrescribedDegeneration) dg).getIz() != 0) {
						OMElement elmIz = fac.createOMElement("Iz", "http://www.dees.ufmg.br", null);
						fmt.applyPattern("0.00000E00");
						elmIz.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getIz()))));
						elmDegeneration.addChild(elmIz);
					}

					// Creating elements "Height"
					if (((PrescribedDegeneration) dg).getHeight() != 0) {
						OMElement elmHeight = fac.createOMElement("Height", "http://www.dees.ufmg.br", null);
						fmt.applyPattern("##0.0000000");
						elmHeight.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getHeight()))));
						elmDegeneration.addChild(elmHeight);
					}

					// Creating elements "CSMaterial"
					OMElement elmCSMaterial = fac.createOMElement("CSMaterial", "http://www.dees.ufmg.br", null);
					elmCSMaterial.addChild(fac.createOMText(((PrescribedDegeneration) dg).getMaterial().getLabel()));
					elmDegeneration.addChild(elmCSMaterial);

					// Creating elements "Thickness"
					if (((PrescribedDegeneration) dg).getHeight() != 0) {
						OMElement elmThickness = fac.createOMElement("Thickness", "http://www.dees.ufmg.br", null);
						fmt.applyPattern("##0.0000000");
						elmThickness.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getThickness()))));
						elmDegeneration.addChild(elmThickness);
					}

					// Creating elements "FormFactorY"
					if (((PrescribedDegeneration) dg).getFormFactorY() != 0) {
						OMElement elmFy = fac.createOMElement("FormFactorY", "http://www.dees.ufmg.br", null);
						fmt.applyPattern("##0.000");
						elmFy.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getFormFactorY()))));
						elmDegeneration.addChild(elmFy);
					}

					// Creating elements "FormFactorZ"
					if (((PrescribedDegeneration) dg).getFormFactorZ() != 0) {
						OMElement elmFz = fac.createOMElement("FormFactorZ", "http://www.dees.ufmg.br", null);
						fmt.applyPattern("##0.000");
						elmFz.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getFormFactorZ()))));
						elmDegeneration.addChild(elmFz);
					}

				} else if (dg instanceof MicroplaneDegenerationOzbolt) {

					// Creating elements "numMaxMicroplanes"
					if (((MicroplaneDegenerationOzbolt) dg).getNumMaxMicroplanes() != 0) {
						OMElement elmNumMaxMicroplanes = fac.createOMElement("numMaxMicroplanes", "http://www.dees.ufmg.br", null);
						elmNumMaxMicroplanes.addChild(fac.createOMText(String.valueOf(((MicroplaneDegenerationOzbolt) dg).getNumMaxMicroplanes())));
						elmDegeneration.addChild(elmNumMaxMicroplanes);
					}

					// Creating elements "symmetric"
					if (((MicroplaneDegenerationOzbolt) dg).getSymmetric()) {
						OMElement elmSymmetric = fac.createOMElement("symmetric", "http://www.dees.ufmg.br", null);
						elmSymmetric.addChild(fac.createOMText(String.valueOf(((MicroplaneDegenerationOzbolt) dg).getSymmetric())));
						elmDegeneration.addChild(elmSymmetric);
					}

					// Creating elements "radius"
					if (((MicroplaneDegenerationOzbolt) dg).getRadius() != 0) {
						OMElement elmRadius = fac.createOMElement("radius", "http://www.dees.ufmg.br", null);
						fmt.applyPattern("##0.000");
						elmRadius.addChild(fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationOzbolt) dg).getRadius()))));
						elmDegeneration.addChild(elmRadius);
					}

					// Creating elements "thickness"
					if (((MicroplaneDegenerationOzbolt) dg).getThickness() != 0) {
						OMElement elmThickness = fac.createOMElement("Thickness", "http://www.dees.ufmg.br", null);
						fmt.applyPattern("##0.000");
						elmThickness.addChild(fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationOzbolt) dg).getThickness()))));
						elmDegeneration.addChild(elmThickness);
					}

					// Creating elements "MPmaterial"
					OMElement elmMPmaterial = fac.createOMElement("MPmaterial", "http://www.dees.ufmg.br", null);
					elmMPmaterial.addChild(fac.createOMText(((MicroplaneDegenerationOzbolt) dg).getMaterial().getLabel()));
					elmDegeneration.addChild(elmMPmaterial);

				} else if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {

					// Creating elements "numMaxMicroplanes"
					if (((MicroplaneDegenerationLeukart) dg).getNumMaxMicroplanes() != 0) {
						OMElement elmNumMaxMicroplanes = fac.createOMElement("numMaxMicroplanes", "http://www.dees.ufmg.br", null);
						elmNumMaxMicroplanes.addChild(fac.createOMText(String.valueOf(((MicroplaneDegenerationLeukart) dg).getNumMaxMicroplanes())));
						elmDegeneration.addChild(elmNumMaxMicroplanes);
					}

					// Creating elements "radius"
					if (((MicroplaneDegenerationLeukart) dg).getRadius() != 0) {
						OMElement elmRadius = fac.createOMElement("radius", "http://www.dees.ufmg.br", null);
						fmt.applyPattern("##0.000");
						elmRadius.addChild(fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationLeukart) dg).getRadius()))));
						elmDegeneration.addChild(elmRadius);
					}

					// Creating elements "thickness"
					if (((MicroplaneDegenerationLeukart) dg).getThickness() != 0) {
						OMElement elmThickness = fac.createOMElement("Thickness", "http://www.dees.ufmg.br", null);
						fmt.applyPattern("##0.000");
						elmThickness.addChild(fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationLeukart) dg).getThickness()))));
						elmDegeneration.addChild(elmThickness);
					}

					// Creating elements "MPmaterial"
					OMElement elmMPmaterial = fac.createOMElement("MPmaterial", "http://www.dees.ufmg.br", null);
					elmMPmaterial.addChild(fac.createOMText(((MicroplaneDegenerationLeukart) dg).getMaterial().getLabel()));
					elmDegeneration.addChild(elmMPmaterial);

				} else if (dg instanceof MicroplaneDegenerationMicrostretchVree || dg instanceof MicroplaneDegenerationMicrostretchSimo) {

					// Creating elements "numMaxMicroplanes"
					if (((MicroplaneDegenerationMicrostretch) dg).getNumMaxMicroplanes() != 0) {
						OMElement elmNumMaxMicroplanes = fac.createOMElement("numMaxMicroplanes", "http://www.dees.ufmg.br", null);
						elmNumMaxMicroplanes.addChild(fac.createOMText(String.valueOf(((MicroplaneDegenerationMicrostretch) dg).getNumMaxMicroplanes())));
						elmDegeneration.addChild(elmNumMaxMicroplanes);
					}

					// Creating elements "radius"
					if (((MicroplaneDegenerationMicrostretch) dg).getRadius() != 0) {
						OMElement elmRadius = fac.createOMElement("radius", "http://www.dees.ufmg.br", null);
						fmt.applyPattern("##0.000");
						elmRadius.addChild(fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationMicrostretch) dg).getRadius()))));
						elmDegeneration.addChild(elmRadius);
					}

					// Creating elements "thickness"
					if (((MicroplaneDegenerationMicrostretch) dg).getThickness() != 0) {
						OMElement elmThickness = fac.createOMElement("Thickness", "http://www.dees.ufmg.br", null);
						fmt.applyPattern("##0.000");
						elmThickness.addChild(fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationMicrostretch) dg).getThickness()))));
						elmDegeneration.addChild(elmThickness);
					}

					// Creating elements "MPmaterial"
					OMElement elmMPmaterial = fac.createOMElement("MPmaterial", "http://www.dees.ufmg.br", null);
					elmMPmaterial.addChild(fac.createOMText(((MicroplaneDegenerationMicrostretch) dg).getMaterial().getLabel()));
					elmDegeneration.addChild(elmMPmaterial);

				} else if (dg instanceof MicroplaneDegenerationMicropolarVree || dg instanceof MicroplaneDegenerationMicropolarSimo) {

					// Creating elements "numMaxMicroplanes"
					if (((MicroplaneDegenerationMicropolar) dg).getNumMaxMicroplanes() != 0) {
						OMElement elmNumMaxMicroplanes = fac.createOMElement("numMaxMicroplanes", "http://www.dees.ufmg.br", null);
						elmNumMaxMicroplanes.addChild(fac.createOMText(String.valueOf(((MicroplaneDegenerationMicropolar) dg).getNumMaxMicroplanes())));
						elmDegeneration.addChild(elmNumMaxMicroplanes);
					}

					// Creating elements "radius"
					if (((MicroplaneDegenerationMicropolar) dg).getRadius() != 0) {
						OMElement elmRadius = fac.createOMElement("radius", "http://www.dees.ufmg.br", null);
						fmt.applyPattern("##0.000");
						elmRadius.addChild(fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationMicropolar) dg).getRadius()))));
						elmDegeneration.addChild(elmRadius);
					}

					// Creating elements "thickness"
					if (((MicroplaneDegenerationMicropolar) dg).getThickness() != 0) {
						OMElement elmThickness = fac.createOMElement("Thickness", "http://www.dees.ufmg.br", null);
						fmt.applyPattern("##0.000");
						elmThickness.addChild(fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationMicropolar) dg).getThickness()))));
						elmDegeneration.addChild(elmThickness);
					}

					// Creating elements "MPmaterial"
					OMElement elmMPmaterial = fac.createOMElement("MPmaterial", "http://www.dees.ufmg.br", null);
					elmMPmaterial.addChild(fac.createOMText(((MicroplaneDegenerationMicropolar) dg).getMaterial().getLabel()));
					elmDegeneration.addChild(elmMPmaterial);

				} else {

					// Creating elements "GeometricProperties"
					OMElement elmSectionProps = fac.createOMElement("GeometricProperties", "http://www.dees.ufmg.br", null);
					elmDegeneration.addChild(elmSectionProps);

					GeometricProperties props = dg.getGeometricProperties();

					// Creating elements "SectionArea"
					if (props.getArea() != 0) {
						OMElement elmSectionArea = fac.createOMElement("SectionArea", "http://www.dees.ufmg.br", null);
						fmt.applyPattern("0.000E00");
						elmSectionArea.addChild(fac.createOMText(String.valueOf(fmt.format(props.getArea()))));
						elmSectionProps.addChild(elmSectionArea);
					}

					// Creating elements "InertiaX"
					if (props.getInertiaX() != 0) {
						OMElement elmSectionInertiaX = fac.createOMElement("InertiaX", "http://www.dees.ufmg.br", null);
						fmt.applyPattern("0.000E00");
						elmSectionInertiaX.addChild(fac.createOMText(String.valueOf(fmt.format(props.getInertiaX()))));
						elmSectionProps.addChild(elmSectionInertiaX);
					}

					// Creating elements "InertiaY"
					if (props.getInertiaY() != 0) {
						OMElement elmSectionInertiaY = fac.createOMElement("InertiaY", "http://www.dees.ufmg.br", null);
						fmt.applyPattern("0.000E00");
						elmSectionInertiaY.addChild(fac.createOMText(String.valueOf(fmt.format(props.getInertiaY()))));
						elmSectionProps.addChild(elmSectionInertiaY);
					}

					// Creating elements "InertiaZ"
					if (props.getInertiaZ() != 0) {
						OMElement elmSectionInertiaZ = fac.createOMElement("InertiaZ", "http://www.dees.ufmg.br", null);
						fmt.applyPattern("0.000E00");
						elmSectionInertiaZ.addChild(fac.createOMText(String.valueOf(fmt.format(props.getInertiaZ()))));
						elmSectionProps.addChild(elmSectionInertiaZ);
					}

					// Creating elements "SectionThickness"
					if (props.getThickness() != 0) {
						OMElement elmThickness = fac.createOMElement("SectionThickness", "http://www.dees.ufmg.br", null);
						fmt.applyPattern("0.000E00");
						elmThickness.addChild(fac.createOMText(String.valueOf(fmt.format(props.getThickness()))));
						elmSectionProps.addChild(elmThickness);
					}

				}

			}
			// End of creating elements "CrossSection"

			docOutput = root;

		} catch (Exception e) {
			System.out.println("Error fill file from cross sections");
		}

	}

	/**
	 * This Method fill a xml file with nodes output data.
	 */
	public void fillFileFromNodesInputData() {

		try {
			// Creating formator
			DecimalFormat fmt = new DecimalFormat();
			DecimalFormatSymbols fsym = new DecimalFormatSymbols();
			fsym.setDecimalSeparator('.');
			fmt.setDecimalFormatSymbols(fsym);

			// All the objects which will be serializes are referenced here
			Node node;

			// ***NODES TREE***

			// Creating element "NodeList"
			OMElement elmNodeList = fac.createOMElement("NodeList", "http://www.dees.ufmg.br", null);
			elmModel.addChild(elmNodeList);

			// Creating elements "Node"
			ListIterator<Node> nodes = model.getNodesList().listIterator();
			while (nodes.hasNext()) {
				node = nodes.next();
				OMElement elmNode = fac.createOMElement("Node", "http://www.dees.ufmg.br", null);
				elmNode.addAttribute("label", "" + node.getLabel(), null);
				elmNodeList.addChild(elmNode);

				// Creating elements "Coord"
				OMElement elmCoord = fac.createOMElement("Coord", "http://www.dees.ufmg.br", null);
				elmCoord.addChild(fac.createOMText(String.valueOf(node.getPoint().getX())));
				elmCoord.addChild(fac.createOMText(" "));
				elmCoord.addChild(fac.createOMText(String.valueOf(node.getPoint().getY())));
				elmCoord.addChild(fac.createOMText(" "));
				elmCoord.addChild(fac.createOMText(String.valueOf(node.getPoint().getZ())));
				elmNode.addChild(elmCoord);

				// Creating element "NodeValues"
				OMElement elmNodeValues = fac.createOMElement("NodeValues", "http://www.dees.ufmg.br", null);
				elmNode.addChild(elmNodeValues);

				// Creating elements "Restraints"
				if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
					OMElement elmRestraints = fac.createOMElement("Restraints", "http://www.dees.ufmg.br", null);
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						elmRestraints.addChild(fac.createOMText(String.valueOf(node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i))));
						if (i != node.getNumberOfDegreesOfFreedom() - 1) {
							elmRestraints.addChild(fac.createOMText(" "));
						}
					}
					elmNodeValues.addChild(elmRestraints);
				}

				// Creating element "Stiffness"
				if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
					OMElement elmMySpring = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientCLabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.00000E00");
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						elmMySpring.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i)))));
						if (i != node.getNumberOfDegreesOfFreedom() - 1) {
							elmMySpring.addChild(fac.createOMText(" "));
						}
					}
					elmNodeValues.addChild(elmMySpring);
				}

				// Creating element "Mass"
				if (node.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
					OMElement elmMyMass = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientALabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.00000E00");
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						elmMyMass.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue(i)))));
						if (i != node.getNumberOfDegreesOfFreedom() - 1) {
							elmMyMass.addChild(fac.createOMText(" "));
						}
					}
					elmNodeValues.addChild(elmMyMass);
				}

				// Creating element "Damping"
				if (node.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
					OMElement elmMyDamping = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientBLabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.00000E00");
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						elmMyDamping.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue(i)))));
						if (i != node.getNumberOfDegreesOfFreedom() - 1) {
							elmMyDamping.addChild(fac.createOMText(" "));
						}
					}
					elmNodeValues.addChild(elmMyDamping);
				}

				// Creating elements "PreDisplacement"
				if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
					OMElement elmPreDisplacements = fac.createOMElement("Pre" + this.getModel().getProblemDriver().getStateVariableLabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.00000E00");
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						elmPreDisplacements.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i)))));
						if (i != node.getNumberOfDegreesOfFreedom() - 1) {
							elmPreDisplacements.addChild(fac.createOMText(" "));
						}
					}
					elmNodeValues.addChild(elmPreDisplacements);
				}

				// Creating elements "PreVelocities"
				if (node.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
					OMElement elmPreVelocities = fac.createOMElement("Pre" + this.getModel().getProblemDriver().getDerivedStateVariableLabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.00000E00");
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						elmPreVelocities.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.PRE_DERIVED_STATE_VARIABLE).getDoublePointValue(i)))));
						if (i != node.getNumberOfDegreesOfFreedom() - 1) {
							elmPreVelocities.addChild(fac.createOMText(" "));
						}
					}
					elmNodeValues.addChild(elmPreVelocities);
				}

			} // End of creating element "Node"

			docOutput = root;

		} catch (Exception e) {
			System.out.println("Error fill file from nodes input data!");
		}
	}

	/**
	 * This Method fill a xml file with nodes output data.
	 */
	public void fillFileFromBemNodesInputData() {

		try {
			// Creating formator
			DecimalFormat fmt = new DecimalFormat();
			DecimalFormatSymbols fsym = new DecimalFormatSymbols();
			fsym.setDecimalSeparator('.');
			fmt.setDecimalFormatSymbols(fsym);

			// All the objects which will be serializes are referenced here
			BemNode bemNode;

			// ***NODES TREE***

			// Creating element "NodeList"
			OMElement elmBemNodeList = fac.createOMElement("BemNodeList", "http://www.dees.ufmg.br", null);
			elmModel.addChild(elmBemNodeList);

			// Creating elements "Node"
			ListIterator<Node> nodes = model.getNodesList().listIterator();
			while (nodes.hasNext()) {
				bemNode = (BemNode) nodes.next();
				OMElement elmBemNode = fac.createOMElement("BemNode", "http://www.dees.ufmg.br", null);
				elmBemNode.addAttribute("label", "" + bemNode.getLabel(), null);
				elmBemNodeList.addChild(elmBemNode);

				// Creating elements "Coord"
				OMElement elmCoord = fac.createOMElement("Coord", "http://www.dees.ufmg.br", null);
				fmt.applyPattern("###0.000");
				elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getPoint().getX()))));
				elmCoord.addChild(fac.createOMText(" "));
				elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getPoint().getY()))));
				elmCoord.addChild(fac.createOMText(" "));
				elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getPoint().getZ()))));
				elmBemNode.addChild(elmCoord);

				// Creating element "NodeValues"
				OMElement elmBemNodeValues = fac.createOMElement("BemNodeValues", "http://www.dees.ufmg.br", null);
				elmBemNode.addChild(elmBemNodeValues);

				// Creating elements "Internal"
				OMElement elmInternal = fac.createOMElement("Internal", "http://www.dees.ufmg.br", null);
				elmInternal.addChild(fac.createOMText(String.valueOf(bemNode.isInternal())));
				elmBemNodeValues.addChild(elmInternal);

				// Creating elements "Restraints"
				if (bemNode.nodeValuesContainsKey(Node.RESTRAINTS)) {
					OMElement elmRestraints = fac.createOMElement("Restraints", "http://www.dees.ufmg.br", null);
					for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
						elmRestraints.addChild(fac.createOMText(String.valueOf(bemNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i))));
						if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
							elmRestraints.addChild(fac.createOMText(" "));
						}
					}
					elmBemNodeValues.addChild(elmRestraints);
				}

				// Creating element "Stiffness"
				if (bemNode.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
					OMElement elmMySpring = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientCLabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
						elmMySpring.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i)))));
						if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
							elmMySpring.addChild(fac.createOMText(" "));
						}
					}
					elmBemNodeValues.addChild(elmMySpring);
				}

				// Creating element "Mass"
				if (bemNode.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
					OMElement elmMyMass = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientALabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
						elmMyMass.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue(i)))));
						if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
							elmMyMass.addChild(fac.createOMText(" "));
						}
					}
					elmBemNodeValues.addChild(elmMyMass);
				}

				// Creating element "Damping"
				if (bemNode.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
					OMElement elmMyDamping = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientBLabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
						elmMyDamping.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue(i)))));
						if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
							elmMyDamping.addChild(fac.createOMText(" "));
						}
					}
					elmBemNodeValues.addChild(elmMyDamping);
				}

				// Creating elements "PreDisplacement"
				if (bemNode.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
					OMElement elmPreDisplacements = fac.createOMElement("Pre" + this.getModel().getProblemDriver().getStateVariableLabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
						elmPreDisplacements.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i)))));
						if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
							elmPreDisplacements.addChild(fac.createOMText(" "));
						}
					}
					elmBemNodeValues.addChild(elmPreDisplacements);
				}

				// Creating elements "PreVelocities"
				if (bemNode.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
					OMElement elmPreVelocities = fac.createOMElement("Pre" + this.getModel().getProblemDriver().getDerivedStateVariableLabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
						elmPreVelocities.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getNodeValues(Node.PRE_DERIVED_STATE_VARIABLE).getDoublePointValue(i)))));
						if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
							elmPreVelocities.addChild(fac.createOMText(" "));
						}
					}
					elmBemNodeValues.addChild(elmPreVelocities);
				}

			} // End of creating element "Node"

			docOutput = root;

		} catch (Exception e) {
			System.out.println("Error fill file from nodes input data!");
		}
	}

	/**
	 * This Method fill a xml file with nodes output data.
	 */
	public void fillFileFromNodesOutputData() {

		try {
			// Creating formator
			DecimalFormat fmt = new DecimalFormat();
			DecimalFormatSymbols fsym = new DecimalFormatSymbols();
			fsym.setDecimalSeparator('.');
			fmt.setDecimalFormatSymbols(fsym);

			// All the objects which will be serializes are referenced here
			Node node;

			// ***NODES TREE***

			// Creating element "NodeList"
			OMElement elmNodeList = fac.createOMElement("NodeList", "http://www.dees.ufmg.br", null);
			elmModel.addChild(elmNodeList);

			// Creating elements "Node"
			ListIterator<Node> nodes = model.getNodesList().listIterator();
			while (nodes.hasNext()) {
				node = nodes.next();
				OMElement elmNode = fac.createOMElement("Node", "http://www.dees.ufmg.br", null);
				elmNode.addAttribute("label", "" + node.getLabel(), null);
				elmNodeList.addChild(elmNode);

				// Creating elements "Coord"
				OMElement elmCoord = fac.createOMElement("Coord", "http://www.dees.ufmg.br", null);
				fmt.applyPattern("###0.000");
				elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getX()))));
				elmCoord.addChild(fac.createOMText(" "));
				elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getY()))));
				elmCoord.addChild(fac.createOMText(" "));
				elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getZ()))));
				elmNode.addChild(elmCoord);

				// Creating element "NodeValues"
				OMElement elmNodeValues = fac.createOMElement("NodeValues", "http://www.dees.ufmg.br", null);
				elmNode.addChild(elmNodeValues);

				// Creating elements "Angle"
				if (node.getAngle() != 0) {
					OMElement elmAngle = fac.createOMElement("Angle", "http://www.dees.ufmg.br", null);
					elmAngle.addChild(fac.createOMText(String.valueOf(node.getAngle())));
					elmNodeValues.addChild(elmAngle);
				}

				// Creating elements "Labels"
				if (node.nodeValuesContainsKey(Node.DOF_LABELS)) {
					OMElement elmLabels = fac.createOMElement("DOFLabels", "http://www.dees.ufmg.br", null);
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						elmLabels.addChild(fac.createOMText(String.valueOf(node.getNodeValues(Node.DOF_LABELS).getStringPointValue(i))));
						if (i != node.getNumberOfDegreesOfFreedom() - 1) {
							elmLabels.addChild(fac.createOMText(" "));
						}
					}
					elmNodeValues.addChild(elmLabels);
				}

				// Creating elements "Restraints"
				if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
					OMElement elmRestraints = fac.createOMElement("Restraints", "http://www.dees.ufmg.br", null);
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						elmRestraints.addChild(fac.createOMText(String.valueOf(node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i))));
						if (i != node.getNumberOfDegreesOfFreedom() - 1) {
							elmRestraints.addChild(fac.createOMText(" "));
						}
					}
					elmNodeValues.addChild(elmRestraints);
				}

				// Creating element "Stiffness"
				if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
					OMElement elmMySpring = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientCLabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						elmMySpring.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i)))));
						if (i != node.getNumberOfDegreesOfFreedom() - 1) {
							elmMySpring.addChild(fac.createOMText(" "));
						}
					}
					elmNodeValues.addChild(elmMySpring);
				}

				// Creating element "Mass"
				if (node.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
					OMElement elmMyMass = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientALabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						elmMyMass.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue(i)))));
						if (i != node.getNumberOfDegreesOfFreedom() - 1) {
							elmMyMass.addChild(fac.createOMText(" "));
						}
					}
					elmNodeValues.addChild(elmMyMass);
				}

				// Creating element "Damping"
				if (node.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
					OMElement elmMyDamping = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientBLabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						elmMyDamping.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue(i)))));
						if (i != node.getNumberOfDegreesOfFreedom() - 1) {
							elmMyDamping.addChild(fac.createOMText(" "));
						}
					}
					elmNodeValues.addChild(elmMyDamping);
				}

				// Creating elements "PreDisplacement"
				if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
					OMElement elmPreDisplacements = fac.createOMElement("Pre" + this.getModel().getProblemDriver().getStateVariableLabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						elmPreDisplacements.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i)))));
						if (i != node.getNumberOfDegreesOfFreedom() - 1) {
							elmPreDisplacements.addChild(fac.createOMText(" "));
						}
					}
					elmNodeValues.addChild(elmPreDisplacements);
				}

				// Creating elements "PreVelocities"
				if (node.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
					OMElement elmPreVelocities = fac.createOMElement("Pre" + this.getModel().getProblemDriver().getDerivedStateVariableLabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						elmPreVelocities.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.PRE_DERIVED_STATE_VARIABLE).getDoublePointValue(i)))));
						if (i != node.getNumberOfDegreesOfFreedom() - 1) {
							elmPreVelocities.addChild(fac.createOMText(" "));
						}
					}
					elmNodeValues.addChild(elmPreVelocities);
				}

				// Creating elements "Displacements"
				if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
					OMElement elmDisplacements = fac.createOMElement(this.getModel().getProblemDriver().getStateVariableLabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						elmDisplacements.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i)))));
						if (i != node.getNumberOfDegreesOfFreedom() - 1) {
							elmDisplacements.addChild(fac.createOMText(" "));
						}
					}
					elmNodeValues.addChild(elmDisplacements);
				}

				// Creating elements "Velocities"
				if (node.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
					OMElement elmVelocities = fac.createOMElement(this.getModel().getProblemDriver().getDerivedStateVariableLabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						elmVelocities.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.DERIVED_STATE_VARIABLE).getDoublePointValue(i)))));
						if (i != node.getNumberOfDegreesOfFreedom() - 1) {
							elmVelocities.addChild(fac.createOMText(" "));
						}
					}
					elmNodeValues.addChild(elmVelocities);
				}

				// Creating elements "Accelerations"
				if (node.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
					OMElement elmAccelerations = fac.createOMElement(this.getModel().getProblemDriver().getSecondDerivedStateVariableLabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						DoublePointValues dpv = (DoublePointValues) node.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE);
						elmAccelerations.addChild(fac.createOMText(String.valueOf(fmt.format(dpv.getDoublePointValue(i)))));
						if (i != node.getNumberOfDegreesOfFreedom() - 1) {
							elmAccelerations.addChild(fac.createOMText(" "));
						}
					}
					elmNodeValues.addChild(elmAccelerations);
				}

				if (!(solution instanceof ModalVibration)) {
					// Creating elements "Reactions"
					if (node.nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
						OMElement elmReactions = fac.createOMElement(this.getModel().getProblemDriver().getUnknownDualVariableLabel(), "http://www.dees.ufmg.br", null);
						fmt.applyPattern("0.000E00");
						for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
							elmReactions.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).getDoublePointValue(i)))));
							if (i != node.getNumberOfDegreesOfFreedom() - 1) {
								elmReactions.addChild(fac.createOMText(" "));
							}
						}
						elmNodeValues.addChild(elmReactions);
					}
				}
			} // End of creating element "Node"

			docOutput = root;

		} catch (Exception e) {
			System.out.println("Error fill file from nodes output data!");
		}

	}

	/**
	 * This Method fill a xml file with nodes output data.
	 */
	public void fillFileFromBemNodesOutputData() {

		try {
			// Creating formator
			DecimalFormat fmt = new DecimalFormat();
			DecimalFormatSymbols fsym = new DecimalFormatSymbols();
			fsym.setDecimalSeparator('.');
			fmt.setDecimalFormatSymbols(fsym);

			// All the objects which will be serializes are referenced here
			BemNode bemNode;

			// ***NODES TREE***

			// Creating element "NodeList"
			OMElement elmNodeList = fac.createOMElement("BemNodeList", "http://www.dees.ufmg.br", null);
			elmModel.addChild(elmNodeList);

			// Creating elements "Node"
			ListIterator<Node> nodes = model.getNodesList().listIterator();
			while (nodes.hasNext()) {
				bemNode = (BemNode) nodes.next();
				OMElement elmBemNode = fac.createOMElement("BemNode", "http://www.dees.ufmg.br", null);
				elmBemNode.addAttribute("label", "" + bemNode.getLabel(), null);
				elmNodeList.addChild(elmBemNode);

				// Creating elements "Coord"
				OMElement elmCoord = fac.createOMElement("Coord", "http://www.dees.ufmg.br", null);
				fmt.applyPattern("###0.000");
				elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getPoint().getX()))));
				elmCoord.addChild(fac.createOMText(" "));
				elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getPoint().getY()))));
				elmCoord.addChild(fac.createOMText(" "));
				elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getPoint().getZ()))));
				elmBemNode.addChild(elmCoord);

				// Creating element "NodeValues"
				OMElement elmBemNodeValues = fac.createOMElement("BemNodeValues", "http://www.dees.ufmg.br", null);
				elmBemNode.addChild(elmBemNodeValues);

				// Creating elements "Internal"
				OMElement elmInternal = fac.createOMElement("Internal", "http://www.dees.ufmg.br", null);
				elmInternal.addChild(fac.createOMText(String.valueOf(bemNode.isInternal())));
				elmBemNodeValues.addChild(elmInternal);

				// Creating elements "Angle"
				if (bemNode.getAngle() != 0) {
					OMElement elmAngle = fac.createOMElement("Angle", "http://www.dees.ufmg.br", null);
					elmAngle.addChild(fac.createOMText(String.valueOf(bemNode.getAngle())));
					elmBemNodeValues.addChild(elmAngle);
				}

				// Creating elements "Labels"
				if (bemNode.nodeValuesContainsKey(Node.DOF_LABELS)) {
					OMElement elmLabels = fac.createOMElement("DOFLabels", "http://www.dees.ufmg.br", null);
					for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
						elmLabels.addChild(fac.createOMText(String.valueOf(bemNode.getNodeValues(Node.DOF_LABELS).getStringPointValue(i))));
						if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
							elmLabels.addChild(fac.createOMText(" "));
						}
					}
					elmBemNodeValues.addChild(elmLabels);
				}

				// Creating elements "Restraints"
				if (bemNode.nodeValuesContainsKey(Node.RESTRAINTS)) {
					OMElement elmRestraints = fac.createOMElement("Restraints", "http://www.dees.ufmg.br", null);
					for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
						elmRestraints.addChild(fac.createOMText(String.valueOf(bemNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i))));
						if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
							elmRestraints.addChild(fac.createOMText(" "));
						}
					}
					elmBemNodeValues.addChild(elmRestraints);
				}

				// Creating element "Stiffness"
				if (bemNode.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
					OMElement elmMySpring = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientCLabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
						elmMySpring.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i)))));
						if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
							elmMySpring.addChild(fac.createOMText(" "));
						}
					}
					elmBemNodeValues.addChild(elmMySpring);
				}

				// Creating element "Mass"
				if (bemNode.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
					OMElement elmMyMass = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientALabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
						elmMyMass.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue(i)))));
						if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
							elmMyMass.addChild(fac.createOMText(" "));
						}
					}
					elmBemNodeValues.addChild(elmMyMass);
				}

				// Creating element "Damping"
				if (bemNode.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
					OMElement elmMyDamping = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientBLabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
						elmMyDamping.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue(i)))));
						if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
							elmMyDamping.addChild(fac.createOMText(" "));
						}
					}
					elmBemNodeValues.addChild(elmMyDamping);
				}

				// Creating elements "PreDisplacement"
				if (bemNode.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
					OMElement elmPreDisplacements = fac.createOMElement("Pre" + this.getModel().getProblemDriver().getStateVariableLabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
						elmPreDisplacements.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i)))));
						if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
							elmPreDisplacements.addChild(fac.createOMText(" "));
						}
					}
					elmBemNodeValues.addChild(elmPreDisplacements);
				}

				// Creating elements "PreVelocities"
				if (bemNode.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
					OMElement elmPreVelocities = fac.createOMElement("Pre" + this.getModel().getProblemDriver().getDerivedStateVariableLabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
						elmPreVelocities.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getNodeValues(Node.PRE_DERIVED_STATE_VARIABLE).getDoublePointValue(i)))));
						if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
							elmPreVelocities.addChild(fac.createOMText(" "));
						}
					}
					elmBemNodeValues.addChild(elmPreVelocities);
				}

				// Creating elements "Displacements"
				if (bemNode.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
					OMElement elmDisplacements = fac.createOMElement(this.getModel().getProblemDriver().getStateVariableLabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
						elmDisplacements.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i)))));
						if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
							elmDisplacements.addChild(fac.createOMText(" "));
						}
					}
					elmBemNodeValues.addChild(elmDisplacements);
				}

				// Creating elements "Velocities"
				if (bemNode.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
					OMElement elmVelocities = fac.createOMElement(this.getModel().getProblemDriver().getDerivedStateVariableLabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
						elmVelocities.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getNodeValues(Node.DERIVED_STATE_VARIABLE).getDoublePointValue(i)))));
						if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
							elmVelocities.addChild(fac.createOMText(" "));
						}
					}
					elmBemNodeValues.addChild(elmVelocities);
				}

				// Creating elements "Accelerations"
				if (bemNode.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
					OMElement elmAccelerations = fac.createOMElement(this.getModel().getProblemDriver().getSecondDerivedStateVariableLabel(), "http://www.dees.ufmg.br", null);
					fmt.applyPattern("0.000E00");
					for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
						DoublePointValues dpv = (DoublePointValues) bemNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE);
						elmAccelerations.addChild(fac.createOMText(String.valueOf(fmt.format(dpv.getDoublePointValue(i)))));
						if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
							elmAccelerations.addChild(fac.createOMText(" "));
						}
					}
					elmBemNodeValues.addChild(elmAccelerations);
				}

				if (!(solution instanceof ModalVibration)) {
					// Creating elements "Reactions"
					if (bemNode.nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
						OMElement elmReactions = fac.createOMElement(this.getModel().getProblemDriver().getUnknownDualVariableLabel(), "http://www.dees.ufmg.br", null);
						fmt.applyPattern("0.000E00");
						for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
							elmReactions.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).getDoublePointValue(i)))));
							if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
								elmReactions.addChild(fac.createOMText(" "));
							}
						}
						elmBemNodeValues.addChild(elmReactions);
					}
				}
			} // End of creating element "Node"

			docOutput = root;

		} catch (Exception e) {
			System.out.println("Error fill file from nodes output data!");
		}

	}

	/**
	 * This Method fill a xml file with nodes output data.
	 */
	public void fillFileFromElementsInputData() {
		try {
			// Creating formator
			DecimalFormat fmt = new DecimalFormat();
			DecimalFormatSymbols fsym = new DecimalFormatSymbols();
			fsym.setDecimalSeparator('.');
			fmt.setDecimalFormatSymbols(fsym);

			// All the objects which will be serializes are referenced here

			Element elm;

			// ***ELEMENTS TREE***

			// Creating element "ElementList"
			OMElement elmElementList = fac.createOMElement("ElementList", "http://www.dees.ufmg.br", null);
			elmModel.addChild(elmElementList);

			// Creating elements "Element"
			ListIterator<Element> elms = model.getElementsList().listIterator();
			while (elms.hasNext()) {
				elm = elms.next();
				OMElement elmElement = fac.createOMElement("Element", "http://www.dees.ufmg.br", null);
				if (elm instanceof FrameElement) {
					elmElement.addAttribute("class", "" + elm.getClass().getSimpleName(), null);
				} else {
					elmElement.addAttribute("class", "" + elm.getClass().getSuperclass().getSimpleName() + "." + elm.getClass().getSimpleName() + "." + elm.getShape().getClass().getSimpleName(), null);
				}
				elmElement.addAttribute("label", "" + elm.getLabel(), null);
				elmElementList.addChild(elmElement);

				// Creating element "Incidence"
				OMElement elmIncidence = fac.createOMElement("Incidence", "http://www.dees.ufmg.br", null);
				ListIterator<ElementNode> elementNodes = elm.getIncidence().listIterator();
				while (elementNodes.hasNext()) {
					ElementNode en = elementNodes.next();
					elmIncidence.addChild(fac.createOMText(String.valueOf(en.getNode().getLabel())));
					if (elementNodes.hasNext()) {
						elmIncidence.addChild(fac.createOMText(" "));
					}
					elmElement.addChild(elmIncidence);
				}

				// Creating element "AnalysisModel"
				OMElement elmElementAnalysisModel = fac.createOMElement("AnalysisModel", "http://www.dees.ufmg.br", null);
				elmElementAnalysisModel.addChild(fac.createOMText(elm.getAnalysisModel().getLabel()));
				elmElement.addChild(elmElementAnalysisModel);

				// Creating DOM element "IntegrationOrder"
				if (elm instanceof ParametricElement) {
					int[] io = ((ParametricElement) elm).getIntegrationOrder();
					if (io[0] != 0) {
						OMElement elmIntegOrder = fac.createOMElement("IntegrationOrder", "http://www.dees.ufmg.br", null);
						for (int i = 0; i < io.length; i++) {
							elmIntegOrder.addChild(fac.createOMText(String.valueOf(io[i])));
							if (i != io.length - 1) {
								elmIntegOrder.addChild(fac.createOMText(" "));
							}
						}
						elmElement.addChild(elmIntegOrder);
					}
				}

				if (!(elm.getConstitutiveModel() == null)) {
					// Creating element "ConstitutiveModel"
					OMElement elmElementConstitutiveModel = fac.createOMElement("ConstitutiveModel", "http://www.dees.ufmg.br", null);
					elmElementConstitutiveModel.addChild(fac.createOMText(elm.getConstitutiveModel().getLabel()));
					elmElement.addChild(elmElementConstitutiveModel);
				}

				// Creating element "ElementNodeValues"
				OMElement elmNodeValues = fac.createOMElement("ElementNodeValues", "http://www.dees.ufmg.br", null);
				boolean existsElementNodeValues = false;
				Iterator<ElementNode> enIter = elm.getIncidence().iterator();
				while (enIter.hasNext()) {
					ElementNode en = enIter.next();

					// Creating element "Liberations"
					if (en.elementNodeValuesContainsKey(ElementNode.LIBERATIONS)) {
						existsElementNodeValues = true;
						OMElement elmLiberations = fac.createOMElement("Liberations", null);
						elmLiberations.addAttribute("node", "" + en.getLabel(), null);
						PointValues pv = en.getElementNodeValues(ElementNode.LIBERATIONS);
						for (int i = 0; i < pv.getSize(); i++) {
							elmLiberations.addChild(fac.createOMText(String.valueOf(pv.getBooleanPointValue(i))));
							if (i != pv.getSize() - 1) {
								elmLiberations.addChild(fac.createOMText(" "));
							}
						}
						elmNodeValues.addChild(elmLiberations);
					}

					// Creating element "ElmPreDisplacements"
					if (en.elementNodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
						existsElementNodeValues = true;
						OMElement elmElmPreDispl = fac.createOMElement("ElmPreDisplacements", "http://www.dees.ufmg.br", null);
						elmElmPreDispl.addAttribute("node", "" + en.getLabel(), null);
						PointValues pv = en.getElementNodeValues(ElementNode.ELEMENT_PRE_STATE_VARIABLE);
						for (int i = 0; i < pv.getSize(); i++) {
							elmElmPreDispl.addChild(fac.createOMText(String.valueOf(pv.getDoublePointValue(i))));
							if (i != pv.getSize() - 1) {
								elmElmPreDispl.addChild(fac.createOMText(" "));
							}
						}
						elmNodeValues.addChild(elmElmPreDispl);
					}

				}
				if (existsElementNodeValues) {
					elmElement.addChild(elmNodeValues);
				}

				// Creating element "TractionPrescribed"
				OMElement elmTractionPrescribed = fac.createOMElement("TractionPrescribed", "http://www.dees.ufmg.br", null);
				boolean existsTractionPrescribed = false;
				Iterator<ElementNode> enTPIter = elm.getIncidence().iterator();
				while (enTPIter.hasNext()) {
					ElementNode en = enTPIter.next();

					// Creating element "ElmBemNode"
					if (en.elementNodeValuesContainsKey(ElementNode.TRACTION_PRESCRIBED)) {
						existsTractionPrescribed = true;
						OMElement elmBemNodeTractionPrescribed = fac.createOMElement("ElmBemNode", null);
						elmBemNodeTractionPrescribed.addAttribute("BemNode", "" + en.getLabel(), null);
						PointValues pv = en.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED);
						for (int i = 0; i < pv.getSize(); i++) {
							elmBemNodeTractionPrescribed.addChild(fac.createOMText(String.valueOf(pv.getBooleanPointValue(i))));
							if (i != pv.getSize() - 1) {
								elmBemNodeTractionPrescribed.addChild(fac.createOMText(" "));
							}
						}
						elmTractionPrescribed.addChild(elmBemNodeTractionPrescribed);
					}
				}
				if (existsTractionPrescribed) {
					elmElement.addChild(elmTractionPrescribed);
				}

				// Creating element "ElmDegenerations"
				OMElement elmElmDegenerations = fac.createOMElement("ElmDegenerations", "http://www.dees.ufmg.br", null);
				elmElmDegenerations.addChild(fac.createOMText(elm.getDegenerations().get(0).getOriginalLabel()));
				elmElement.addChild(elmElmDegenerations);
			}
			// End of creating elements "Element"

			docOutput = root;

		} catch (Exception e) {
			System.out.println("Error fill file from elements input data!");
		}
	}

	/**
	 * This Method fill a xml file with nodes output data.
	 */
	public void fillFileFromElementsOutputData() {
		try {
			// Creating formator
			DecimalFormat fmt = new DecimalFormat();
			DecimalFormatSymbols fsym = new DecimalFormatSymbols();
			fsym.setDecimalSeparator('.');
			fmt.setDecimalFormatSymbols(fsym);

			// All the objects which will be serializes are referenced here

			Element elm;
			MaterialPoint elemDegenerationPoint;
			Degeneration dg;

			// ***ELEMENTS TREE***

			// Creating element "ElementList"
			OMElement elmElementList = fac.createOMElement("ElementList", "http://www.dees.ufmg.br", null);
			elmModel.addChild(elmElementList);

			// Creating elements "Element"
			ListIterator<Element> elms;
			ArrayList<Element> elemList = model.getElementsList();
			// Mesh free elements list is the list of integration cells.
			if (model instanceof MfreeModel) {
				ArrayList<Element> cellList = ((MfreeModel) model).getMfreeElementsList();
				elms = cellList.listIterator();
			} else {
				elms = elemList.listIterator();
			}

			while (elms.hasNext()) {
				elm = elms.next();
				OMElement elmElement = fac.createOMElement("Element", "http://www.dees.ufmg.br", null);
				if (elm instanceof FrameElement) {
					elmElement.addAttribute("class", "" + elm.getClass().getSimpleName(), null);
				} else {
					String auxShape = elm.getShape().getClass().getSimpleName();
					String auxElm = elm.getClass().getSimpleName();
					if (model instanceof GFemModel) {
						auxShape = elm.getShape().getOriginalShape().getClass().getSimpleName();
						auxElm = ((GFemElement) elm).getElm().getClass().getSimpleName();

					}
					String s = elm.getClass().getSuperclass().getSimpleName() + "." + auxElm + "." + auxShape;
					elmElement.addAttribute("class", "" + s, null);
				}
				elmElement.addAttribute("label", "" + elm.getLabel(), null);
				elmElementList.addChild(elmElement);

				// Creating element "Incidence"
				OMElement elmIncidence = fac.createOMElement("Incidence", "http://www.dees.ufmg.br", null);
				ListIterator<ElementNode> elementNodes = elm.getIncidence().listIterator();
				while (elementNodes.hasNext()) {
					ElementNode en = elementNodes.next();
					elmIncidence.addChild(fac.createOMText(String.valueOf(en.getNode().getLabel())));
					if (elementNodes.hasNext()) {
						elmIncidence.addChild(fac.createOMText(" "));
					}
					elmElement.addChild(elmIncidence);
				}

				// Creating element "AnalysisModel"
				OMElement elmElementAnalysisModel = fac.createOMElement("AnalysisModel", "http://www.dees.ufmg.br", null);
				elmElementAnalysisModel.addChild(fac.createOMText(elm.getAnalysisModel().getLabel()));
				elmElement.addChild(elmElementAnalysisModel);

				// Creating DOM element "IntegrationOrder"
				if (elm instanceof ParametricElement) {
					int[] io = ((ParametricElement) elm).getIntegrationOrder();
					if (io[0] != 0) {
						OMElement elmIntegOrder = fac.createOMElement("IntegrationOrder", "http://www.dees.ufmg.br", null);
						for (int i = 0; i < io.length; i++) {
							elmIntegOrder.addChild(fac.createOMText(String.valueOf(io[i])));
							if (i != io.length - 1) {
								elmIntegOrder.addChild(fac.createOMText(" "));
							}
						}
						elmElement.addChild(elmIntegOrder);
					}
				}

				if (!(elm.getConstitutiveModel() == null)) {
					// Creating element "ConstitutiveModel"
					OMElement elmElementConstitutiveModel = fac.createOMElement("ConstitutiveModel", "http://www.dees.ufmg.br", null);
					elmElementConstitutiveModel.addChild(fac.createOMText(elm.getConstitutiveModel().getLabel()));
					elmElement.addChild(elmElementConstitutiveModel);
				}

				OMElement elmInternalValues = fac.createOMElement("ElementInternalValues", "http://www.dees.ufmg.br", null);

				// Creating elements "IntVarLabels"
				OMElement elmIntVarLabels = fac.createOMElement("IntVarLabels", "http://www.dees.ufmg.br", null);
				String[] labels = elm.getAnalysisModel().getInternalVariablesLabels();
				for (int i = 0; i < elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
					elmIntVarLabels.addChild(fac.createOMText(labels[i]));
					if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
						elmIntVarLabels.addChild(fac.createOMText(" "));
					}
				}
				elmInternalValues.addChild(elmIntVarLabels);

				// Creating elements "DualIntVarLabels"
				OMElement dualIntVarLabels = fac.createOMElement("DualIntVarLabels", "http://www.dees.ufmg.br", null);
				String[] labels2 = elm.getAnalysisModel().getDualInternalVariablesLabels();
				for (int i = 0; i < elm.getAnalysisModel().getNumberOfDualInternalVariables(); i++) {
					dualIntVarLabels.addChild(fac.createOMText(labels2[i]));
					if (i != elm.getAnalysisModel().getNumberOfDualInternalVariables() - 1) {
						dualIntVarLabels.addChild(fac.createOMText(" "));
					}
				}
				elmInternalValues.addChild(dualIntVarLabels);

				// Creating elements "DamageVarLabels"
				if (elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey(Degeneration.DAMAGE_VALUES)) {
					OMElement damageVarLabels = fac.createOMElement("DamageVarLabels", "http://www.dees.ufmg.br", null);
					int size = ((IVector) elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().get(Degeneration.DAMAGE_VALUES)).getSize();
					String[] labelsD = new String[size];
					for (int i = 0; i < size; i++) {
						labelsD[i] = "D_" + (i + 1);
					}
					for (int i = 0; i < labelsD.length; i++) {
						damageVarLabels.addChild(fac.createOMText(labelsD[i]));
						if (i != labelsD.length - 1) {
							damageVarLabels.addChild(fac.createOMText(" "));
						}
					}
					elmInternalValues.addChild(damageVarLabels);
				}

				elmElement.addChild(elmInternalValues);

				// Creating element "ElementNodeValues"
				OMElement elmNodeValues = fac.createOMElement("ElementNodeValues", "http://www.dees.ufmg.br", null);

				// computing elements internal variables, dual internal
				// variables and the nodes
				// naturals coords.

				IMatrix intVar = null;
				IMatrix intDualVar = null;
				IMatrix intDamageVar = null;
				
				if (this.getSolution() instanceof StaticEquilibriumPath && !(elm.getAnalysisModel() instanceof FrameElmAnalysis) && !(elm.getAnalysisModel() instanceof EulerSpaceFrame) && !(elm.getAnalysisModel() instanceof TimoSpaceFrame)) {
					if (model instanceof GFemModel) {
						intVar = elm.getNodalPointInternalVariables();
						intDualVar = elm.getNodalPointDualInternalVariables();
					} else {
						intVar = elm.getExtrapolatedNodalPointInternalVariables();
						intDualVar = elm.getExtrapolatedNodalPointDualInternalVariables();
					}
					if (elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey(Degeneration.DAMAGE_VALUES)) {
						intDamageVar = elm.getExtrapolatedNodalPointDamageVariables();
					}
				} 
				else if (this.getSolution() instanceof GlobalLocal ){
//					intVar = elm.getNodalPointInternalVariables();
//					intDualVar = elm.getNodalPointDualInternalVariables();
				} 
				else {
					intVar = elm.getNodalPointInternalVariables();
					intDualVar = elm.getNodalPointDualInternalVariables();
				}
				Shape shape = elm.getShape();

				boolean existsElementNodeValues = false;
				int cont = 0;
				Iterator<ElementNode> enIter = elm.getIncidence().iterator();
				int j = 0;
				while (enIter.hasNext()) {

					ElementNode en = enIter.next();

					if (!(elm instanceof FrameElement) || !(shape instanceof Q8QP1) || !(shape instanceof Q8QP2) || !(shape instanceof T6QP)) {
						existsElementNodeValues = true;
						OMElement elmNode = fac.createOMElement("ElmNode", "http://www.dees.ufmg.br", null);
						elmNode.addAttribute("label", "" + en.getLabel(), null);

							// Creating elements "NodalGeneralizedStrains"
							OMElement elmNodalStrain = fac.createOMElement("Nodal" + this.getModel().getProblemDriver().getInternalVariableLabel(), "http://www.dees.ufmg.br", null);
							fmt.applyPattern("0.000000E00"); // rps

							IVector var = intVar.getColumn(cont);
							for (int i = 0; i < elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
								elmNodalStrain.addChild(fac.createOMText(String.valueOf(fmt.format(var.getElement(i)))));
								if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
									elmNodalStrain.addChild(fac.createOMText(" "));
								}
							}
							elmNode.addChild(elmNodalStrain);

							// Creating elements "NodalGeneralizedStress"
							OMElement elmNodalStress = fac.createOMElement("Nodal" + this.getModel().getProblemDriver().getInternalDualVariableLabel(), "http://www.dees.ufmg.br", null);
							fmt.applyPattern("0.000000E00"); // rps
							IVector dvar = intDualVar.getColumn(cont);
							for (int i = 0; i < elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
								elmNodalStress.addChild(fac.createOMText(String.valueOf(fmt.format(dvar.getElement(i)))));
								if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
									elmNodalStress.addChild(fac.createOMText(" "));
								}
							}
							elmNode.addChild(elmNodalStress);

							// Creating elements "NodalGeneralizedDam"
							if (elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey(Degeneration.DAMAGE_VALUES)) {
								if (intDamageVar != null) {
									OMElement elmNodalDam = fac.createOMElement("Nodal" + "Damage", "http://www.dees.ufmg.br", null);
									fmt.applyPattern("0.000000E00"); // rps
									IVector damVar = intDamageVar.getColumn(cont);
									int size = ((IVector) elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().get(Degeneration.DAMAGE_VALUES)).getSize();
									for (int i = 0; i < size; i++) {
										elmNodalDam.addChild(fac.createOMText(String.valueOf(fmt.format(damVar.getElement(i)))));
										if (i != size - 1) {
											elmNodalDam.addChild(fac.createOMText(" "));
										}
									}
									elmNode.addChild(elmNodalDam);
								}
							}
						elmNodeValues.addChild(elmNode);
						cont++;
					}

					// Creating element "Liberations"
					if (en.elementNodeValuesContainsKey(ElementNode.LIBERATIONS)) {
						existsElementNodeValues = true;
						OMElement elmLiberations = fac.createOMElement("Liberations", "http://www.dees.ufmg.br", null);
						elmLiberations.addAttribute("node", "" + en.getLabel(), null);
						PointValues pv = en.getElementNodeValues(ElementNode.LIBERATIONS);
						for (int i = 0; i < pv.getSize(); i++) {
							elmLiberations.addChild(fac.createOMText(String.valueOf(pv.getBooleanPointValue(i))));
							if (i != pv.getSize() - 1) {
								elmLiberations.addChild(fac.createOMText(" "));
							}
						}
						elmNodeValues.addChild(elmLiberations);
					}

					// Creating element "ElmPreDisplacements"
					if (en.elementNodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
						existsElementNodeValues = true;
						OMElement elmElmPreDispl = fac.createOMElement("ElmPreDisplacements", "http://www.dees.ufmg.br", null);
						elmElmPreDispl.addAttribute("node", "" + en.getLabel(), null);
						PointValues pv = en.getElementNodeValues(ElementNode.ELEMENT_PRE_STATE_VARIABLE);
						for (int i = 0; i < pv.getSize(); i++) {
							elmElmPreDispl.addChild(fac.createOMText(String.valueOf(pv.getDoublePointValue(i))));
							if (i != pv.getSize() - 1) {
								elmElmPreDispl.addChild(fac.createOMText(" "));
							}
						}
						elmNodeValues.addChild(elmElmPreDispl);
					}
					j++;
				}
				if (existsElementNodeValues) {
					elmElement.addChild(elmNodeValues);
				}

				// ***ELEMENTS' DEGENERATIONS TREE***

				// Creating element "ElmDegenerations"
				OMElement elmElmDegenerations = fac.createOMElement("ElmDegenerations", "http://www.dees.ufmg.br", null);
				elmElmDegenerations.addChild(fac.createOMText(elm.getDegenerations().get(0).getOriginalLabel()));
				elmElement.addChild(elmElmDegenerations);

				if (!(solution instanceof ModalVibration)) {
					if (!(model instanceof BemModel)) {
						if (elm.getDegenerations().size() != 0) {

							// Creating element "ElmDegenerationList"
							OMElement elmElmDegenerationList = fac.createOMElement("ElmDegenerationList", "http://www.dees.ufmg.br", null);
							elmElement.addChild(elmElmDegenerationList);

							// Creating DOM elements "ElmDegeneration"
							ListIterator<Degeneration> elemDgns2;
							if (elm instanceof XFEMElement) {
								List<Degeneration> dgns2D;
								if (((XFEMElement) elm).wasUpdated()) {
									dgns2D = new ArrayList<Degeneration>();
									List<Degeneration> dgs = ((XFEMElement) elm).getDegenerations();
									int lastPosition = ((XFEMElement) elm).getDegenerations().size() - 1;
									for (int i = 0; i < lastPosition - 1; i++) {
										dgns2D.add(dgs.get(i));
									}
								} else {
									dgns2D = ((XFEMElement) elm).getDegenerations();
								}
								elemDgns2 = dgns2D.listIterator();
							} else {
								elemDgns2 = elm.getDegenerations().listIterator();
							}
							while (elemDgns2.hasNext()) {

								dg = elemDgns2.next();

								if (!(dg instanceof PrescribedDegeneration)) {

									OMElement elmElmDegeneration = fac.createOMElement("ElmDegeneration", "http://www.dees.ufmg.br", null);
									elmElmDegeneration.addAttribute("label", "" + dg.getLabel(), null);

									elmElmDegenerationList.addChild(elmElmDegeneration);

									// Creating elements "IPCoord"
									OMElement elmIPCoord = fac.createOMElement("IPCoord", "http://www.dees.ufmg.br", null);
									fmt.applyPattern("0.000E00");
									IVector ipCoords = elm.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
									for (int i = 0; i < ipCoords.getSize(); i++) {
										elmIPCoord.addChild(fac.createOMText(String.valueOf(fmt.format(ipCoords.getElement(i)))));
										if (i != ipCoords.getSize() - 1) {
											elmIPCoord.addChild(fac.createOMText(" "));
										}
									}
									elmElmDegeneration.addChild(elmIPCoord);

									// Creating elements "GeneralizedStrains"
									OMElement elmSectionStrain = fac.createOMElement(this.getModel().getProblemDriver().getInternalVariableLabel(), "http://www.dees.ufmg.br", null);
									fmt.applyPattern("0.000E00");
									IVector intvar = elm.getPointInternalVariables(dg);
									for (int i = 0; i < elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
										elmSectionStrain.addChild(fac.createOMText(String.valueOf(fmt.format(intvar.getElement(i)))));
										if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
											elmSectionStrain.addChild(fac.createOMText(" "));
										}
									}
									elmElmDegeneration.addChild(elmSectionStrain);

									// Creating elements "GeneralizedStresses"
									OMElement elmSectionStress = fac.createOMElement(this.getModel().getProblemDriver().getInternalDualVariableLabel(), "http://www.dees.ufmg.br", null);
									fmt.applyPattern("0.000E00");
									IVector dualintvar = dg.mountDualInternalVariableVector(intvar);
									for (int i = 0; i < elm.getAnalysisModel().getNumberOfDualInternalVariables(); i++) {
										elmSectionStress.addChild(fac.createOMText(String.valueOf(fmt.format(dualintvar.getElement(i)))));
										if (i != elm.getAnalysisModel().getNumberOfDualInternalVariables() - 1) {
											elmSectionStress.addChild(fac.createOMText(" "));
										}
									}
									elmElmDegeneration.addChild(elmSectionStress);

									// Creating elements "MPIntVarLabels"
									OMElement elmMPIntVarLabels = fac.createOMElement("MPIntVarLabels", "http://www.dees.ufmg.br", null);
									String[] labels3 = dg.getMaterialPoint(0).getContinuousPointModel().getInternalVariablesLabels();
									for (int i = 0; i < dg.getMaterialPoint(0).getContinuousPointModel().getNumberOfInternalVariables(); i++) {
										elmMPIntVarLabels.addChild(fac.createOMText((labels3[i] + " ")));
										if (i != dg.getMaterialPoint(0).getContinuousPointModel().getNumberOfInternalVariables() - 1) {
											elmMPIntVarLabels.addChild(fac.createOMText(" "));
										}
									}
									elmElmDegeneration.addChild(elmMPIntVarLabels);

									// Creating elements "MPDualIntVarLabels"
									OMElement mpDualIntVarLabels = fac.createOMElement("MPDualIntVarLabels", "http://www.dees.ufmg.br", null);
									String[] labels4 = dg.getMaterialPoint(0).getContinuousPointModel().getDualInternalVariablesLabels();
									for (int i = 0; i < dg.getMaterialPoint(0).getContinuousPointModel().getNumberOfDualInternalVariables(); i++) {
										mpDualIntVarLabels.addChild(fac.createOMText((labels4[i] + " ")));
									}
									elmElmDegeneration.addChild(mpDualIntVarLabels);

									// Creating elements "SectionPoint"
									ListIterator<MaterialPoint> pnts = dg.getMaterialPoints().listIterator();
									while (pnts.hasNext()) {
										elemDegenerationPoint = pnts.next();
										OMElement elmSectionPoint = fac.createOMElement("SectionPoint", "http://www.dees.ufmg.br", null);
										elmSectionPoint.addAttribute("label", "" + elemDegenerationPoint.getLabel(), null);
										elmElmDegeneration.addChild(elmSectionPoint);

										// Creating elements "Strains"
										OMElement elmPointStrain = fac.createOMElement("Strains", "http://www.dees.ufmg.br", null);
										fmt.applyPattern("0.000E00");
										IVector strain = elm.getMPInternalVariables(dg, elemDegenerationPoint.getLabel());
										for (int i = 0; i < elemDegenerationPoint.getContinuousPointModel().getNumberOfInternalVariables(); i++) {
											elmPointStrain.addChild(fac.createOMText(String.valueOf(fmt.format(strain.getElement(i)))));
											if (i != elemDegenerationPoint.getContinuousPointModel().getNumberOfInternalVariables() - 1) {
												elmPointStrain.addChild(fac.createOMText(" "));
											}
										}
										elmSectionPoint.addChild(elmPointStrain);

										// Creating elements "Stresses"
										OMElement elmPointStress = fac.createOMElement("Stresses", "http://www.dees.ufmg.br", null);
										fmt.applyPattern("0.000E00");
										IVector stress = dg.getMPDualInternalVariables(elemDegenerationPoint.getLabel(), strain);
										for (int i = 0; i < elemDegenerationPoint.getContinuousPointModel().getNumberOfDualInternalVariables(); i++) {
											elmPointStress.addChild(fac.createOMText(String.valueOf(fmt.format(stress.getElement(i)))));
											if (i != elemDegenerationPoint.getContinuousPointModel().getNumberOfDualInternalVariables() - 1) {
												elmPointStress.addChild(fac.createOMText(" "));
											}
										}
										elmSectionPoint.addChild(elmPointStress);
									}

								} else {
									if (!(model instanceof MfreeModel)) {
										OMElement elmElmDegeneration = fac.createOMElement("ElmDegeneration", "http://www.dees.ufmg.br", null);
										elmElmDegeneration.addAttribute("label", "" + dg.getLabel(), null);

										// Creating elements "IPCoord"
										OMElement elmIPCoord = fac.createOMElement("IPCoord", "http://www.dees.ufmg.br", null);
										fmt.applyPattern("0.000E00");
										IVector ipCoords = elm.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
										for (int i = 0; i < ipCoords.getSize(); i++) {
											elmIPCoord.addChild(fac.createOMText(String.valueOf(fmt.format(ipCoords.getElement(i)))));
											if (i != ipCoords.getSize() - 1) {
												elmIPCoord.addChild(fac.createOMText(" "));
											}
										}
										elmElmDegeneration.addChild(elmIPCoord);

										elmElmDegenerationList.addChild(elmElmDegeneration);
										// Creating elements
										// "GeneralizedStrains"
										OMElement elmSectionStrain = fac.createOMElement(this.getModel().getProblemDriver().getInternalVariableLabel(), "http://www.dees.ufmg.br", null);
										fmt.applyPattern("0.000E00");
										IVector intvar = elm.getPointInternalVariables(dg);
										for (int i = 0; i < elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
											elmSectionStrain.addChild(fac.createOMText(String.valueOf(fmt.format(intvar.getElement(i)))));
											if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
												elmSectionStrain.addChild(fac.createOMText(" "));
											}
										}
										elmElmDegeneration.addChild(elmSectionStrain);

										// Creating elements
										// "GeneralizedStresses"
										OMElement elmSectionStress = fac.createOMElement(this.getModel().getProblemDriver().getInternalDualVariableLabel(), "http://www.dees.ufmg.br", null);
										fmt.applyPattern("0.000E00");
										IVector dualintvar = dg.mountDualInternalVariableVector(intvar);
										for (int i = 0; i < elm.getAnalysisModel().getNumberOfDualInternalVariables(); i++) {
											elmSectionStress.addChild(fac.createOMText(String.valueOf(fmt.format(dualintvar.getElement(i)))));
											if (i != elm.getAnalysisModel().getNumberOfDualInternalVariables() - 1) {
												elmSectionStress.addChild(fac.createOMText(" "));
											}
										}
										elmElmDegeneration.addChild(elmSectionStress);
									} else { // end if not mesh free model ?
										if ((Boolean) dg.getMeshFreeValues().get(Degeneration.SHOULD_PERSIST)) {
											OMElement elmElmDegeneration = fac.createOMElement("ElmDegeneration", "http://www.dees.ufmg.br", null);
											elmElmDegeneration.addAttribute("label", "" + dg.getLabel(), null);

											// Creating elements "IPCoord"
											OMElement elmIPCoord = fac.createOMElement("IPCoord", "http://www.dees.ufmg.br", null);
											fmt.applyPattern("0.000000E00"); // rps
											IVector ipCoords = elm.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
											for (int i = 0; i < ipCoords.getSize(); i++) {
												elmIPCoord.addChild(fac.createOMText(String.valueOf(fmt.format(ipCoords.getElement(i)))));
												if (i != ipCoords.getSize() - 1) {
													elmIPCoord.addChild(fac.createOMText(" "));
												}
											}
											elmElmDegeneration.addChild(elmIPCoord);

											elmElmDegenerationList.addChild(elmElmDegeneration);
											// Creating elements
											// "GeneralizedStrains"
											OMElement elmSectionStrain = fac.createOMElement(this.getModel().getProblemDriver().getInternalVariableLabel(), "http://www.dees.ufmg.br", null);
											fmt.applyPattern("0.000000E00"); // rps
											IVector intvar = elm.getPointInternalVariables(dg);
											for (int i = 0; i < elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
												elmSectionStrain.addChild(fac.createOMText(String.valueOf(fmt.format(intvar.getElement(i)))));
												if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
													elmSectionStrain.addChild(fac.createOMText(" "));
												}
											}
											elmElmDegeneration.addChild(elmSectionStrain);

											// Creating elements
											// "GeneralizedStresses"
											OMElement elmSectionStress = fac.createOMElement(this.getModel().getProblemDriver().getInternalDualVariableLabel(), "http://www.dees.ufmg.br", null);
											fmt.applyPattern("0.000000E00"); // rps
											IVector dualintvar = dg.mountDualInternalVariableVector(intvar);
											for (int i = 0; i < elm.getAnalysisModel().getNumberOfDualInternalVariables(); i++) {
												elmSectionStress.addChild(fac.createOMText(String.valueOf(fmt.format(dualintvar.getElement(i)))));
												if (i != elm.getAnalysisModel().getNumberOfDualInternalVariables() - 1) {
													elmSectionStress.addChild(fac.createOMText(" "));
												}
											}
											elmElmDegeneration.addChild(elmSectionStress);
										}
									} // end if should persist
								} // end if model not instance meshfree
							} // End of creating elements "Degeneration"
						}
						// End of creating elements "DegenerationList"
					}
				}
			}
			// End of creating elements "Element"

			docOutput = root;

		} catch (Exception e) {
			System.out.println("Error fill file from elements output data!");
		}
	}

	// private IVector getEffectiveStrains(IVector var){
	// Tensor strainTensor = new Tensor(2);
	// strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
	//
	// Tensor strainEigenvalues = new Tensor(2);
	// IMatrix aux = strainTensor.getTensor();
	// aux.trim(2, 2);
	// IEigenvalueDecomposition ev = new IEigenvalueDecomposition(aux);
	// IMatrix values = ev.getD();
	// for (int i = 0; i < values.getNumRow(); i++) {
	// for (int j = 0; j < values.getNumCol(); j++) {
	// strainEigenvalues.setElement(i, j, values.getElement(i, j));
	// }
	// }
	// cv.put(SLFOCMPseudoRankinePlaneStress.STRAIN_EIGENVALUES,
	// strainEigenvalues);
	//
	// Tensor integrity = this.getIntegrityTensor(am, mat, cv);
	// return null;
	// }
	//
	// private IVector getEffectiveStress(IVector dvar){
	// Tensor strainTensor = new Tensor(2);
	// strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
	//
	// Tensor strainEigenvalues = new Tensor(2);
	// IMatrix aux = strainTensor.getTensor();
	// aux.trim(2, 2);
	// IEigenvalueDecomposition ev = new IEigenvalueDecomposition(aux);
	// IMatrix values = ev.getD();
	// for (int i = 0; i < values.getNumRow(); i++) {
	// for (int j = 0; j < values.getNumCol(); j++) {
	// strainEigenvalues.setElement(i, j, values.getElement(i, j));
	// }
	// }
	// cv.put(SLFOCMPseudoRankinePlaneStress.STRAIN_EIGENVALUES,
	// strainEigenvalues);
	//
	// Tensor integrity = this.getIntegrityTensor(am, mat, cv);
	//
	// return null;
	// }
	//
	// private Tensor getIntegrityTensor(IVector var, AnalysisModel am, Material
	// mat) {
	// Tensor i = new Tensor(2);
	// Tensor strains = new Tensor(2);
	// strains.setTensor(am.getActiveInternalVariablesTensor(var));
	// double fi1 = 1.0 - ((Damagable) mat).getDamageS(strains.getElement(0,
	// 0));
	// double fi2 = 1.0 - ((Damagable) mat).getDamageS(strains.getElement(1,
	// 1));
	// double fi3 = 1.0 - ((Damagable) mat).getDamageS(strains.getElement(2,
	// 2));
	// i.setElement(0, 0, fi1);
	// i.setElement(1, 1, fi2);
	// i.setElement(2, 2, fi3);
	// return i;
	// }

	/**
	 * This Method fill a xml file with loadings data.
	 */
	public void fillFileFromLoadings() {
		try {
			// Creating formator
			DecimalFormat fmt = new DecimalFormat();
			DecimalFormatSymbols fsym = new DecimalFormatSymbols();
			fsym.setDecimalSeparator('.');
			fmt.setDecimalFormatSymbols(fsym);

			// All the objects which will be serializes are referenced here

			Node node;
			Element elm;
			LoadCase loadcase;
			ScalarFunction scalarFunction;
			LoadCombination lcomb;
			FEMLoading loading;
			PointLoad ptLoad;
			ElementLoad elLoad;

			ListIterator<Element> elms = model.getElementsList().listIterator();
			ListIterator<Node> nodes = model.getNodesList().listIterator();

			// ***LOADINGLIST TREE***

			// Creating element "LoadingList"
			OMElement elmLoadingList = fac.createOMElement("LoadingList", "http://www.dees.ufmg.br", null);
			root.addChild(elmLoadingList);

			ListIterator<FEMLoading> loadings = model.getLoadingList().listIterator();
			while (loadings.hasNext()) {

				loading = loadings.next();

				// Creating element "Loading"
				OMElement elmLoading = fac.createOMElement("Loading", "http://www.dees.ufmg.br", null);
				elmLoading.addAttribute("label", "" + loading.getLabel(), null);
				elmLoadingList.addChild(elmLoading);

				// Creating DOM element "NodeLoad"
				nodes = model.getNodesList().listIterator();
				int ndf = model.getGlobalAnalysisModel().getDOFLabels(1).get(0).getSize();
				while (nodes.hasNext()) {

					node = nodes.next();
					fmt.applyPattern("###0.000");

					if (loading.nodalValuesContainsKey(node)) {
						OMElement elmNodeLoad = fac.createOMElement("NodeLoad", "http://www.dees.ufmg.br", null);
						elmNodeLoad.addAttribute("node", "" + node.getLabel(), null);
						for (int i = 0; i < ndf; i++) {
							elmNodeLoad.addChild(fac.createOMText(String.valueOf(fmt.format(loading.getNodalValues(node).getDoublePointValue(i)))));
							if (i != ndf - 1) {
								elmNodeLoad.addChild(fac.createOMText(" "));
							}
						}
						elmLoading.addChild(elmNodeLoad);
					}
				}

				// Creating DOM element "InitialEquivalentNodalLoad"
				ListIterator<InitialEquivalentNodalLoad> ienls = loading.getIniEqNodalLoad().listIterator();
				while (ienls.hasNext()) {
					InitialEquivalentNodalLoad ienl = ienls.next();
					OMElement elmIniEqLoad = fac.createOMElement("InitialEquivalentNodalLoad", "http://www.dees.ufmg.br", null);
					elmIniEqLoad.addAttribute("elm", "" + ienl.getElement().getLabel(), null);
					elmIniEqLoad.addAttribute("node", "" + ienl.getNodeLabel(), null);
					int elmNdf = ienl.getElement().getAnalysisModel().getDOFLabels(1).get(0).getSize();
					for (int i = 0; i < elmNdf; i++) {
						elmIniEqLoad.addChild(fac.createOMText(String.valueOf(fmt.format(ienl.getLoad(i)))));
						if (i != elmNdf - 1) {
							elmIniEqLoad.addChild(fac.createOMText(" "));
						}

						elmLoading.addChild(elmIniEqLoad);
					}
				}

				// Creating DOM element "ElmPointLoad"
				elms = model.getElementsList().listIterator();
				while (elms.hasNext()) {
					elm = elms.next();
					if (loading.elmPointLoadContainsKey(elm)) {
						ListIterator<PointLoad> ptLoads = loading.getElmPointLoad(elm).listIterator();
						while (ptLoads.hasNext()) {
							OMElement elmElmPointLoad = fac.createOMElement("PointLoad", "http://www.dees.ufmg.br", null);
							elmElmPointLoad.addAttribute("elm", "" + elm.getLabel(), null);
							ptLoad = ptLoads.next();

							// Creating DOM element LoadPoint
							OMElement elmLoadPoint = fac.createOMElement("Point", "http://www.dees.ufmg.br", null);
							fmt.applyPattern("###0.000");
							elmLoadPoint.addChild(fac.createOMText(String.valueOf(fmt.format(ptLoad.getCoord().getX()))));
							elmLoadPoint.addChild(fac.createOMText(" "));
							elmLoadPoint.addChild(fac.createOMText(String.valueOf(fmt.format(ptLoad.getCoord().getY()))));
							elmLoadPoint.addChild(fac.createOMText(" "));
							elmLoadPoint.addChild(fac.createOMText(String.valueOf(fmt.format(ptLoad.getCoord().getZ()))));
							elmElmPointLoad.addChild(elmLoadPoint);

							// Creating DOM element Load
							OMElement elmLoad = fac.createOMElement("Load", "http://www.dees.ufmg.br", null);
							fmt.applyPattern("0.000E00");
							int elmNdf = elm.getAnalysisModel().getDOFLabels(1).get(0).getSize();
							for (int i = 0; i < elmNdf; i++) {
								elmLoad.addChild(fac.createOMText(String.valueOf(fmt.format(ptLoad.getLoad(i)))));
								if (i != elmNdf - 1) {
									elmLoad.addChild(fac.createOMText(" "));
								}
							}
							elmElmPointLoad.addChild(elmLoad);
							elmLoading.addChild(elmElmPointLoad);
						}
					}
				} // End of <ElmPointLoad>

				// Creating DOM element "ElmLineLoad"
				elms = model.getElementsList().listIterator();
				while (elms.hasNext()) {
					elm = elms.next();
					if (loading.elmLineLoadContainsKey(elm)) {
						ListIterator<ElementLoad> elmLoads = loading.getElmLineLoad(elm).listIterator();
						while (elmLoads.hasNext()) {
							OMElement elmElmLineLoad = fac.createOMElement("LineLoad", "http://www.dees.ufmg.br", null);
							elmElmLineLoad.addAttribute("elm", "" + elm.getLabel(), null);
							elLoad = elmLoads.next();

							ListIterator<PointLoad> linePtLoads = elLoad.getPointLoadsList().listIterator();
							while (linePtLoads.hasNext()) {
								OMElement elmLinePtLoad = fac.createOMElement("PointLoad", "http://www.dees.ufmg.br", null);
								ptLoad = linePtLoads.next();

								// Creating DOM element LineLoadPoint
								OMElement elmLoadPoint = fac.createOMElement("Point", "http://www.dees.ufmg.br", null);
								fmt.applyPattern("###0.000");
								elmLoadPoint.addChild(fac.createOMText(String.valueOf(fmt.format(ptLoad.getCoord().getX()))));
								elmLoadPoint.addChild(fac.createOMText(" "));
								elmLoadPoint.addChild(fac.createOMText(String.valueOf(fmt.format(ptLoad.getCoord().getY()))));
								elmLoadPoint.addChild(fac.createOMText(" "));
								elmLoadPoint.addChild(fac.createOMText(String.valueOf(fmt.format(ptLoad.getCoord().getZ()))));
								elmLinePtLoad.addChild(elmLoadPoint);

								// Creating DOM element LineLoad
								OMElement elmLoad = fac.createOMElement("Load", "http://www.dees.ufmg.br", null);
								fmt.applyPattern("0.000E00");
								int elmNdf = elm.getAnalysisModel().getDOFLabels(1).get(0).getSize();
								for (int i = 0; i < elmNdf; i++) {
									elmLoad.addChild(fac.createOMText(String.valueOf(fmt.format(ptLoad.getLoad(i)))));
									if (i != elmNdf - 1) {
										elmLoad.addChild(fac.createOMText(" "));
									}
								}
								elmLinePtLoad.addChild(elmLoad);
								elmElmLineLoad.addChild(elmLinePtLoad);
							}
							elmLoading.addChild(elmElmLineLoad);
						}
					}
				} // End of <ElmLineLoad>

				// Creating DOM element "ThermalLoad"
				elms = model.getElementsList().listIterator();
				while (elms.hasNext()) {

					elm = elms.next();
					fmt.applyPattern("###0.000");

					if (loading.elmThermalLoadContainsKey(elm)) {
						OMElement elmThermalLoad = fac.createOMElement("ThermalLoad", "http://www.dees.ufmg.br", null);
						elmThermalLoad.addAttribute("elm", "" + elm.getLabel(), null);
						PointValues pv = loading.getElmThermalLoad(elm);
						elmThermalLoad.addChild(fac.createOMText(String.valueOf(fmt.format(pv.getDoublePointValue(0)))));
						elmThermalLoad.addChild(fac.createOMText(" "));
						elmThermalLoad.addChild(fac.createOMText(String.valueOf(fmt.format(pv.getDoublePointValue(1)))));
						elmThermalLoad.addChild(fac.createOMText(" "));
						elmThermalLoad.addChild(fac.createOMText(String.valueOf(fmt.format(pv.getDoublePointValue(2)))));

						elmLoading.addChild(elmThermalLoad);
					}
				}

			}
			// End of creating elements "LoadingList"

			// ***SCALARFUNCTIONS TREE***

			// Creating element "ScalarFunctions"
			OMElement elmScalarFunctions = fac.createOMElement("ScalarFunctions", "http://www.dees.ufmg.br", null);
			root.addChild(elmScalarFunctions);

			ListIterator<ScalarFunction> scalarFunctions = model.getScalarFunctionsList().listIterator();
			while (scalarFunctions.hasNext()) {

				scalarFunction = scalarFunctions.next();

				fmt.applyPattern("0.000E00");
				// Creating element "ScalarFunction"
				OMElement elmScalarFunction = fac.createOMElement("ScalarFunction", "http://www.dees.ufmg.br", null);
				elmScalarFunction.addAttribute("type", scalarFunction.getClass().getSimpleName(), null);
				elmScalarFunction.addAttribute("label", "" + scalarFunction.getLabel(), null);

				// Creating element "Amplitude"
				if (scalarFunction.getAmplitude() != 0) {
					OMElement elmAmplitude = fac.createOMElement("Amplitude", "http://www.dees.ufmg.br", null);
					elmAmplitude.addChild(fac.createOMText(String.valueOf(fmt.format(scalarFunction.getAmplitude()))));
					elmScalarFunction.addChild(elmAmplitude);
				}

				// Creating element "PhaseAngle"
				if (scalarFunction.getPhaseAngle() != 0) {
					OMElement elmPhaseAngle = fac.createOMElement("PhaseAngle", "http://www.dees.ufmg.br", null);
					elmPhaseAngle.addChild(fac.createOMText(String.valueOf(fmt.format(scalarFunction.getPhaseAngle()))));
					elmScalarFunction.addChild(elmPhaseAngle);
				}

				// Creating element "Period"
				if (scalarFunction.getPeriod() != 0) {
					OMElement elmPeriod = fac.createOMElement("Period", "http://www.dees.ufmg.br", null);
					elmPeriod.addChild(fac.createOMText(String.valueOf(fmt.format(scalarFunction.getPeriod()))));
					elmScalarFunction.addChild(elmPeriod);
				}

				// Creating element "Frequency"
				if (scalarFunction instanceof HarmonicFunction && ((HarmonicFunction) scalarFunction).getFrequency() != 0) {
					OMElement elmFrequency = fac.createOMElement("Frequency", "http://www.dees.ufmg.br", null);
					elmFrequency.addChild(fac.createOMText(String.valueOf(fmt.format(((HarmonicFunction) scalarFunction).getFrequency()))));
					elmScalarFunction.addChild(elmFrequency);
				}

				// Creating element "EndAmplitude"
				if (scalarFunction instanceof RampFunction && ((RampFunction) scalarFunction).getEndAmplitude() != 0) {
					OMElement elmEndAmplitude = fac.createOMElement("EndAmplitude", "http://www.dees.ufmg.br", null);
					elmEndAmplitude.addChild(fac.createOMText(String.valueOf(fmt.format(((RampFunction) scalarFunction).getEndAmplitude()))));
					elmScalarFunction.addChild(elmEndAmplitude);
				}

				// Creating element "Duration"
				if (scalarFunction instanceof RampFunction && ((RampFunction) scalarFunction).getDuration() != 0) {
					OMElement elmDuration = fac.createOMElement("Duration", "http://www.dees.ufmg.br", null);
					elmDuration.addChild(fac.createOMText(String.valueOf(fmt.format(((RampFunction) scalarFunction).getDuration()))));
					elmScalarFunction.addChild(elmDuration);
				}

				// Creating element "FunctionStart"
				if (scalarFunction.getStart() != 0) {
					OMElement elmFunctionStart = fac.createOMElement("FunctionStart", "http://www.dees.ufmg.br", null);
					elmFunctionStart.addChild(fac.createOMText(String.valueOf(fmt.format(scalarFunction.getStart()))));
					elmScalarFunction.addChild(elmFunctionStart);
				}

				// Creating element "FunctionEnd"
				if (scalarFunction.getEnd() != 0) {
					OMElement elmFunctionEnd = fac.createOMElement("FunctionEnd", "http://www.dees.ufmg.br", null);
					elmFunctionEnd.addChild(fac.createOMText(String.valueOf(fmt.format(scalarFunction.getEnd()))));
					elmScalarFunction.addChild(elmFunctionEnd);
				}

				elmScalarFunctions.addChild(elmScalarFunction);
			}

			// End of creating elements "LoadCombination"

			// ***LOADCOMBINATIONS TREE***

			// Creating element "LoadCombinations"
			OMElement elmLoadCombinations = fac.createOMElement("LoadCombinations", "http://www.dees.ufmg.br", null);
			root.addChild(elmLoadCombinations);

			lcomb = model.getLoadCombinationsList().get(q);

			// Creating DOM element "LoadCombination"
			OMElement elmLoadCombination = fac.createOMElement("LoadCombination", "http://www.dees.ufmg.br", null);
			elmLoadCombination.addAttribute("label", "" + lcomb.getLabel(), null);
			elmLoadCombinations.addChild(elmLoadCombination);

			ListIterator<LoadCase> loadCases = lcomb.getLoadCasesList().listIterator();
			while (loadCases.hasNext()) {

				loadcase = loadCases.next();

				fmt.applyPattern("0.000E00");
				// Creating element "LoadCase"
				OMElement elmLoadCase = fac.createOMElement("LoadCase", "http://www.dees.ufmg.br", null);
				elmLoadCase.addAttribute("loading", "" + loadcase.getLabel(), null);
				elmLoadCase.addAttribute("inc", "" + loadcase.isIncremental(), null);
				elmLoadCase.addAttribute("scalarFunction", "" + loadcase.getScalarFunction().getLabel(), null);
				elmLoadCombination.addChild(elmLoadCase);
			}
			// End of creating elements "LoadCombination"

			docOutput = root;

		} catch (Exception e) {
			System.out.println("Fill file from Loadings");
		}
	}

	// END OF FILLFILEFROMMODEL

	/**
	 * Serializes the root OMElement into a XML file.
	 * 
	 * @param resultFile The name of the output file.
	 */
	public void serializeTreeIntoXMLDocument(String resultFile) {
		try {
			// preparing to write the file
			OutputStream os = new FileOutputStream(resultFile);

			// setting output properties (indentation and so on...)
			XMLOutputFactory factory = new StaxUtilsXMLOutputFactory(XMLOutputFactory.newInstance());
			factory.setProperty(StaxUtilsXMLOutputFactory.INDENTING, Boolean.TRUE);
			XMLStreamWriter writer = factory.createXMLStreamWriter(os);

			// creating a factory
			OMFactory fac = OMAbstractFactory.getOMFactory();

			// creating a new documentelement
			OMDocument doc = fac.createOMDocument();

			// filling the document (xml header)
			doc.setXMLVersion("1.0");
			doc.setCharsetEncoding("UTF-8");
			doc.setOMDocumentElement(docOutput);

			// write the xml headers
			doc.serialize(os);
			os.write("\n".getBytes());
			// write the root element
			doc.getOMDocumentElement().serializeAndConsume(writer);

			// close the file
			os.flush();
			os.close();
		} catch (Exception e) {
			System.out.println("Problem serializing The Insane OMElement ");
			System.out.println(e.getLocalizedMessage());
			System.exit(1);
		}
	} // end of serializeTreeIntoXMLDocument

	/**
	 * This method is actioned by Observable class when any insane parameters
	 * changes. The "newdir" indicates the full path to the result file.
	 * 
	 * @param o observable
	 * @param arg object
	 */
	public void update(Observable o, Object arg) {
		this.init();
		Solver_XSD_WS.setEndTime(System.currentTimeMillis());
		if (path.equals("")) {
			File newdir0 = new File("RESULTS");
			if (newdir0.mkdir()) {
			}
			File newdir1 = new File(newdir0.getAbsolutePath() + File.separator + model.getLabel());
			if (newdir1.mkdir()) {
			}
			File newdir = new File(newdir1.getAbsolutePath() + File.separator + "XMLs");
			if (newdir.mkdir()) {
			}
			DecimalFormat fmt = new DecimalFormat();
			fmt.applyPattern("000");

			this.fillFileFromModelOutputData();

			if (solution instanceof StaticEquilibriumPath) {
				this.serializeTreeIntoXMLDocument(newdir.getAbsolutePath() + File.separator + model.getLabel() + "-STEP-" + fmt.format(((StaticEquilibriumPath) solution).getStep().getLabel()) + ".xml");
			} else if (solution instanceof DynamicEquilibriumPath) {
				this.serializeTreeIntoXMLDocument(newdir.getAbsolutePath() + File.separator + model.getLabel() + "-STEP-" + fmt.format(((DynamicEquilibriumPath) solution).getCurrentStep()) + ".xml");
			} else if (solution instanceof SteadyState) {
				this.serializeTreeIntoXMLDocument(newdir.getAbsolutePath() + File.separator + model.getLabel() + "-LOAD_COMBINATION-" + fmt.format((q + 1)) + ".xml");
				q++;
			} else if (solution instanceof ModalVibration) {
				this.serializeTreeIntoXMLDocument(newdir.getAbsolutePath() + File.separator + model.getLabel() + "-MODE-" + fmt.format(((ModalVibration) solution).getCurrentMode()) + ".xml");
			} else if (solution instanceof GlobalLocal) {
				this.serializeTreeIntoXMLDocument(newdir.getAbsolutePath() + File.separator + model.getLabel() + "-LOAD_COMBINATION-" + fmt.format((q + 1)) + ".xml");
			}
		} else {

			File newdirPath = new File(path);
			if (newdirPath.mkdir()) {
			}
			File newdir0 = new File(newdirPath.getAbsolutePath() + File.separator + "RESULTS");
			if (newdir0.mkdir()) {
			}
			File newdir1;
			if (subPath != null) {
				newdir1 = new File(newdir0.getAbsolutePath() + File.separator + subPath);
			} else {
				newdir1 = new File(newdir0.getAbsolutePath() + File.separator);
			}
			if (newdir1.mkdir()) {
			}
			DecimalFormat fmt = new DecimalFormat();
			fmt.applyPattern("000");
			File newdir2;

			if (solution instanceof DynamicEquilibriumPath) {
				int loadCombNumber = Integer.parseInt(((DynamicEquilibriumPath) solution).getLoadCombination().getLabel());
				newdir2 = new File(newdir1.getAbsolutePath() + File.separator + "LoadCombination" + fmt.format(loadCombNumber));
			} else {
				newdir2 = newdir1;
			}
			if (newdir2.mkdir()) {
			}
			File newdir = new File(newdir2.getAbsolutePath() + File.separator + "XMLs");
			if (newdir.mkdir()) {
			}
			this.fillFileFromModelOutputData();
			if (solution instanceof StaticEquilibriumPath) {
				if (((StaticEquilibriumPath) solution).getStep().getLabel() == cont) {
					fmt = new DecimalFormat();
					fmt.applyPattern("000");
					this.serializeTreeIntoXMLDocument(newdir.getAbsolutePath() + File.separator + fileName + "-STEP-" + fmt.format(((StaticEquilibriumPath) solution).getStep().getLabel()) + ".xml");
					cont += printSteps;
				}
			} else if (solution instanceof DynamicEquilibriumPath) {
				fmt = new DecimalFormat();
				fmt.applyPattern("000");
				this.serializeTreeIntoXMLDocument(newdir.getAbsolutePath() + File.separator + fileName + "-STEP-" + fmt.format(((DynamicEquilibriumPath) solution).getCurrentStep()) + ".xml");
			} else if (solution instanceof SteadyState) {
				this.serializeTreeIntoXMLDocument(newdir.getAbsolutePath() + File.separator + fileName + "-LOAD_COMBINATION-" + fmt.format((q + 1)) + ".xml");
				q++;
			} else if (solution instanceof ModalVibration) {
				fmt = new DecimalFormat();
				fmt.applyPattern("000");
				this.serializeTreeIntoXMLDocument(newdir.getAbsolutePath() + File.separator + fileName + "-MODE-" + fmt.format(((ModalVibration) solution).getCurrentMode()) + ".xml");
			} else if (solution instanceof GlobalLocal) {
				this.serializeTreeIntoXMLDocument(newdir.getAbsolutePath() + File.separator + fileName + "-LOAD_COMBINATION-" + fmt.format((q + 1)) + ".xml");
				fileName+="-GlobalEnriched";
			}

		} // end of else
	} // end of update

	/**
	 * Reads the root element from a xml file.
	 * 
	 * @param filename The File Name that will be read
	 * @return The xml file root element - an Axiom OMElement object
	 * @throws Exception An Exception can be thrown
	 */
	public OMElement readXmlFile(String filename) throws Exception {
		// create the parser
		XMLStreamReader parser;
		try {
			// Validates The XML file
			String validationMsg = ValidateSAXStream.validateXml("file:///" + filename);
			if (validationMsg.startsWith("Not validated!")) {
				throw new Exception(validationMsg);
			}
			parser = XMLInputFactory.newInstance().createXMLStreamReader(new FileInputStream(filename));

			// create the builder
			StAXOMBuilder builder = new StAXOMBuilder(parser);
			// todo: discover how to use schema with this parser
			// load a W3C XML Schema Schema schema = schemaFac.newSchema(new
			// File("myschema.xsd"));

			// create the document element to send to the webservice (read from
			// the file)!
			OMElement elem = builder.getDocumentElement();
			// docElement=builder.getDocument();
			return elem;
		} catch (Exception e) {
			throw new Exception(e.getLocalizedMessage());
		}
	} // end of readXmlFile

	/**
	 * @return the path
	 */
	public String getPath() {
		return path;
	}

	/**
	 * @param path the path to set
	 */
	public void setPath(String path) {
		this.path = path;
	}

	/**
	 * @return the fileName
	 */
	public String getFileName() {
		return fileName;
	}

	/**
	 * @param fileName the fileName to set
	 */
	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	/**
	 * The method return the getPrintSteps.
	 * 
	 * @return the printSteps
	 */
	public static int getPrintSteps() {
		return printSteps;
	}

	/**
	 * The method sets the int.
	 * 
	 * @param printSteps the printSteps to set
	 */
	public static void setPrintSteps(int printSteps) {
		PersistenceAsXML.printSteps = printSteps;
	}

	/**
	 * @return the data
	 */
	public static HashMap<String, HalfEdgeDataStructure> getData() {
		return crossSectionData;
	}

	/**
	 * @param data the data to set
	 */
	public static void setData(HashMap<String, HalfEdgeDataStructure> data) {
		PersistenceAsXML.crossSectionData = data;
	}

	/**
	 * @return the subPath
	 */
	public String getSubPath() {
		return subPath;
	}

	/**
	 * @param subPath the subPath to set
	 */
	public void setSubPath(String subPath) {
		this.subPath = subPath;
	}
}
