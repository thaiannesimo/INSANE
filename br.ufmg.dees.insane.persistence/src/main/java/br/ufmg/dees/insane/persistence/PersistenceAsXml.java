/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007 Universidade Federal de Minas Gerais Escola de Engenharia Departamento de
 * Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's website : http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation; either version 2 of the
 * License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
 * even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License along with this program; if
 * not, write to the Free Software Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA
 * 02111-1307, USA.
 */

package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.CompositeAnalysisModel;
import br.ufmg.dees.insane.analysismodel.CompositeReinforcedConcrete;
import br.ufmg.dees.insane.analysismodel.ContactPointPlane;
import br.ufmg.dees.insane.analysismodel.FrameElmAnalysis;
import br.ufmg.dees.insane.analysismodel.Grid;
import br.ufmg.dees.insane.analysismodel.PlaneFrame;
import br.ufmg.dees.insane.analysismodel.PlaneTruss;
import br.ufmg.dees.insane.analysismodel.SpaceFrame;
import br.ufmg.dees.insane.analysismodel.SpaceTruss;
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.continuouspointmodel.EulerPoint;
import br.ufmg.dees.insane.continuouspointmodel.KirchhoffPlaneShellPoint;
import br.ufmg.dees.insane.continuouspointmodel.KirchhoffPlatePoint;
import br.ufmg.dees.insane.continuouspointmodel.MembranePoint;
import br.ufmg.dees.insane.continuouspointmodel.MicroplanePointLeukart;
import br.ufmg.dees.insane.continuouspointmodel.MicroplanePointMicropolar;
import br.ufmg.dees.insane.continuouspointmodel.MicroplanePointMicrostretch;
import br.ufmg.dees.insane.continuouspointmodel.MicroplanePointOzbolt;
import br.ufmg.dees.insane.continuouspointmodel.ReissnerMindlinPlaneShellPoint;
import br.ufmg.dees.insane.continuouspointmodel.ReissnerMindlinPlatePoint;
import br.ufmg.dees.insane.continuouspointmodel.TimoPoint;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.Voronoi;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CohesiveCrackConstModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.MicroplaneConstModelLeukartSimo;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.MicroplaneConstModelLeukartVree;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.MicroplaneConstModelMicropolarSimo;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.MicroplaneConstModelMicropolarVree;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.MicroplaneConstModelMicrostretchSimo;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.MicroplaneConstModelMicrostretchVree;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.MicroplaneConstModelOzbolt;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.returnmapping.ClosestPointProjection;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.returnmapping.ReturnMappingAlgorithm;
import br.ufmg.dees.insane.materialmedia.degeneration.CrossSection;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.GlobalLocalDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukart;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukartSimo;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukartVree;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicropolar;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicropolarSimo;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicropolarVree;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicrostretch;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicrostretchSimo;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicrostretchVree;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationOzbolt;
import br.ufmg.dees.insane.materialmedia.degeneration.NonLinearPrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PlaneShellThickness;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.RandomDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Thickness;
import br.ufmg.dees.insane.materialmedia.degeneration.UnifiedMicroplaneDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.XfemPrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.BidissipativeMaterial;
import br.ufmg.dees.insane.materialmedia.material.BondLaw;
import br.ufmg.dees.insane.materialmedia.material.BondMaterial;
import br.ufmg.dees.insane.materialmedia.material.CohesiveLawHillerborgEs;
import br.ufmg.dees.insane.materialmedia.material.CohesiveLawHillerborgLs;
import br.ufmg.dees.insane.materialmedia.material.CohesiveLawXu;
import br.ufmg.dees.insane.materialmedia.material.Concrete;
import br.ufmg.dees.insane.materialmedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialmedia.material.DamageableMaterial;
import br.ufmg.dees.insane.materialmedia.material.DeBorstMaterial;
import br.ufmg.dees.insane.materialmedia.material.DeVreeMaterial;
import br.ufmg.dees.insane.materialmedia.material.DeVreeMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.DoerrBondLaw;
import br.ufmg.dees.insane.materialmedia.material.DruckerPrager;
import br.ufmg.dees.insane.materialmedia.material.ElastoPlasticMaterial;
import br.ufmg.dees.insane.materialmedia.material.EligehausenBondLaw;
import br.ufmg.dees.insane.materialmedia.material.ExponentialDamage;
import br.ufmg.dees.insane.materialmedia.material.ExponentialSoftening;
import br.ufmg.dees.insane.materialmedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.GeneralIsotropicDeviatoricVolumetricDamageableMaterial;
import br.ufmg.dees.insane.materialmedia.material.GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial;
import br.ufmg.dees.insane.materialmedia.material.HawkinsBondLaw;
import br.ufmg.dees.insane.materialmedia.material.IfiMaterial;
import br.ufmg.dees.insane.materialmedia.material.JuMaterial;
import br.ufmg.dees.insane.materialmedia.material.JuMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.LemaitreChabocheMaterial;
import br.ufmg.dees.insane.materialmedia.material.LemaitreChabocheMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.LemaitreMaterial;
import br.ufmg.dees.insane.materialmedia.material.LeukartRammMaterial;
import br.ufmg.dees.insane.materialmedia.material.LinearBondLaw;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.MazarsLemaitreMaterial;
import br.ufmg.dees.insane.materialmedia.material.MazarsLemaitreMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.MazarsMaterial;
import br.ufmg.dees.insane.materialmedia.material.MazarsMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.MazarsModifiedDamage;
import br.ufmg.dees.insane.materialmedia.material.MicromorphicMaterial;
import br.ufmg.dees.insane.materialmedia.material.MicroplaneMaterial;
import br.ufmg.dees.insane.materialmedia.material.MomentCurvatureMaterial;
import br.ufmg.dees.insane.materialmedia.material.Ottosen;
import br.ufmg.dees.insane.materialmedia.material.PolarMicroplaneDamage;
import br.ufmg.dees.insane.materialmedia.material.PolarVonMises;
import br.ufmg.dees.insane.materialmedia.material.PseudoRankineDamage;
import br.ufmg.dees.insane.materialmedia.material.SimoJuMaterial;
import br.ufmg.dees.insane.materialmedia.material.SimoJuMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.Steel;
import br.ufmg.dees.insane.materialmedia.material.StretchPolarMicroplaneDamage;
import br.ufmg.dees.insane.materialmedia.material.ThermalIsotropicMaterial;
import br.ufmg.dees.insane.materialmedia.material.ThermoForceMaterial;
import br.ufmg.dees.insane.materialmedia.material.VolumetricDeviatoricMaterial;
import br.ufmg.dees.insane.materialmedia.material.VolumetricMaterial;
import br.ufmg.dees.insane.materialmedia.material.VonMises;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawBiLinear;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawContinuumPolynomial;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponential;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponentialGeers;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponentialJirasek;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawLinear;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawLinearGeneral;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawLinearJirasek;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawPolynomial;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawPotential;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawPotentialSimplified;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Hardenable;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.HardeningLawExponential;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.HardeningLawLinear;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.HardeningLawPotential;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.HardeningLawSouza;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.MomentCurvatureAxialLaw;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.MomentCurvatureBransonLaw;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.MomentCurvatureGhaliFavreLaw;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.MomentCurvatureLaw;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.MomentCurvatureTable;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.MomentCurvatureTorcionalLaw;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.materialmedia.materialpoint.MicroplaneMaterialPoint;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.automaticnodaldistribution.AutomaticNodalDistribution;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemConstantElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.NonLocalFemModel;
import br.ufmg.dees.insane.model.femmodel.element.Bar;
import br.ufmg.dees.insane.model.femmodel.element.CompositeElement;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.FrameElement;
import br.ufmg.dees.insane.model.femmodel.element.HexahedralCell;
import br.ufmg.dees.insane.model.femmodel.element.Layer;
import br.ufmg.dees.insane.model.femmodel.element.NodalIntegrationCell;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.QuadrilateralCell;
import br.ufmg.dees.insane.model.femmodel.element.QuadrilateralIga;
import br.ufmg.dees.insane.model.femmodel.element.ReinforcedElement;
import br.ufmg.dees.insane.model.femmodel.element.ReinforcedLayer;
import br.ufmg.dees.insane.model.femmodel.element.TriangularCell;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementAreaValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementLineValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementVolumeValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.FemValues;
import br.ufmg.dees.insane.model.femmodel.generalvalue.InitialEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.load.InitialEquivalentNodalLoad;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Q8QP1;
import br.ufmg.dees.insane.model.femmodel.shape.Q8QP2;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.femmodel.shape.T6Qp;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.PlaneSurfaceDiscontinuityOnCentroid;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode1;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode2;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.DiscontinuousEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.GlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.NearTipEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.SignEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableCrackEnrichmentMode1;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableCrackEnrichmentMode2;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StablePolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.TrigonometricEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemParametric;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemPhysicallyNonLinear;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.globallocal.GfemParametricNotNestedIntegration;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.globallocal.GfemPhysicallyNonLinearNotNestedIntegration;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.gfemmodel.shape.NewEnrichedShape;
import br.ufmg.dees.insane.model.hpcloudmodel.cell.HpCloudHexahedralCell;
import br.ufmg.dees.insane.model.hpcloudmodel.cell.HpCloudMfreeCell;
import br.ufmg.dees.insane.model.hpcloudmodel.cell.HpCloudNodalIntegrationCell;
import br.ufmg.dees.insane.model.hpcloudmodel.hpquadrilateralcell.HpQuadrilateralCell;
import br.ufmg.dees.insane.model.hpcloudmodel.model.HpCloudModel;
import br.ufmg.dees.insane.model.hpcloudmodel.problemdriver.HpCloudParametric;
import br.ufmg.dees.insane.model.igamodel.generalvalue.ElementLineValueIga;
import br.ufmg.dees.insane.model.igamodel.load.ElementLineLoadIga;
import br.ufmg.dees.insane.model.igamodel.model.IgaModel;
import br.ufmg.dees.insane.model.igamodel.node.IgaControlPoint;
import br.ufmg.dees.insane.model.igamodel.refinament.HRefinament1D;
import br.ufmg.dees.insane.model.igamodel.refinament.HRefinament2D;
import br.ufmg.dees.insane.model.igamodel.refinament.Mesh1D;
import br.ufmg.dees.insane.model.igamodel.refinament.Mesh2D;
import br.ufmg.dees.insane.model.igamodel.refinament.PRefinamentB;
import br.ufmg.dees.insane.model.igamodel.shape.IgaShape;
import br.ufmg.dees.insane.model.mesostructuremodel.MesoModelTags;
import br.ufmg.dees.insane.model.mesostructuremodel.RandomDegenerationModel;
import br.ufmg.dees.insane.model.mesostructuremodel.RandomParticleDistributionModel;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.Sieves;
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.ConformMeshTreatTypeSetuper;
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.HeterogeneitySetuper;
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.LatticeModelTreatTypeSetuper;
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.NonConformMeshMultiphaseElementTreatTypeSetuper;
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.NonConformMeshSinglephaseElementTreatTypeSetuper;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.model.mfreemodel.influencedomain.Brick;
import br.ufmg.dees.insane.model.mfreemodel.influencedomain.Circle;
import br.ufmg.dees.insane.model.mfreemodel.influencedomain.InfluenceDomain;
import br.ufmg.dees.insane.model.mfreemodel.influencedomain.Polygonal;
import br.ufmg.dees.insane.model.mfreemodel.influencedomain.Radial;
import br.ufmg.dees.insane.model.mfreemodel.influencedomain.Rectangle;
import br.ufmg.dees.insane.model.mfreemodel.influencedomain.Sphere;
import br.ufmg.dees.insane.model.mfreemodel.influencedomain.Tensorial;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreemodel.shape.MfreeShape;
import br.ufmg.dees.insane.model.mfreemodel.shape.MlsShape2D;
import br.ufmg.dees.insane.model.mfreemodel.shape.MlsShape2DShifted;
import br.ufmg.dees.insane.model.mfreemodel.shape.MlsShape3DShifted;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.ModelDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.model.xfemmodel.XFemModel;
import br.ufmg.dees.insane.model.xfemmodel.crackgrowthdirectionlaw.BellShapedFunctionDirection;
import br.ufmg.dees.insane.model.xfemmodel.crackgrowthdirectionlaw.CrackGrowthDirectionLaw;
import br.ufmg.dees.insane.model.xfemmodel.crackgrowthdirectionlaw.GaussFunctionDirection;
import br.ufmg.dees.insane.model.xfemmodel.crackgrowthdirectionlaw.NonLocalPrincipalStressDirection;
import br.ufmg.dees.insane.model.xfemmodel.crackgrowthincrementlaw.BoundaryElementIncrement;
import br.ufmg.dees.insane.model.xfemmodel.crackgrowthincrementlaw.CrackGrowthIncrementLaw;
import br.ufmg.dees.insane.model.xfemmodel.crackgrowthincrementlaw.FixedIncrement;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentfunction.DiscontinuousFunction;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentfunction.EnrichmentFunction;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.CrackInterior;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.CrackTip;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.EnrichmentItem;
import br.ufmg.dees.insane.model.xfemmodel.geometrydescription.GeometryDescription;
import br.ufmg.dees.insane.model.xfemmodel.geometrydescription.LevelSetDescription;
import br.ufmg.dees.insane.model.xfemmodel.geometrydescription.StandardDescription;
import br.ufmg.dees.insane.model.xfemmodel.geometryentity.PiecewiseLinear;
import br.ufmg.dees.insane.model.xfemmodel.geometryentity.Vertice;
import br.ufmg.dees.insane.model.xfemmodel.phenomenadetector.CohesiveCrackPropagation;
import br.ufmg.dees.insane.model.xfemmodel.phenomenadetector.PhenomenaDetector;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XfemElement;
import br.ufmg.dees.insane.model.xfemmodel.xfemelementnode.XfemElementNode;
import br.ufmg.dees.insane.model.xiga.xigaelement.XigaElement;
import br.ufmg.dees.insane.model.xigamodel.discontinuity.NewLefmCrackGrowthByXiga;
import br.ufmg.dees.insane.model.xigamodel.model.XigaModel;
import br.ufmg.dees.insane.model.xigamodel.problemdriver.XigaParametric;
import br.ufmg.dees.insane.solution.AccelerationSuperposition;
import br.ufmg.dees.insane.solution.BemSteadyState;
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
import br.ufmg.dees.insane.solution.globallocal.SimulationManagerTags;
import br.ufmg.dees.insane.solution.globallocal.setuper.Setuper;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper.GlobalSetuperGfem2;
import br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper.LocalSetuperGfem;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalSimulationManager;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.SimulationManager;
import br.ufmg.dees.insane.solution.iterativestrategy.CilindricalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativestrategy.DisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.GeneralizedDisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.InitialOrthogonalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.solution.iterativestrategy.MfreeDisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.MfreeGeneralizedDisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.OrthogonalResidueControl;
import br.ufmg.dees.insane.solution.iterativestrategy.UpdateOrthogonalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativestrategy.WorkControl;
import br.ufmg.dees.insane.solution.solveradapter.BemSolverAdapter;
import br.ufmg.dees.insane.solution.solveradapter.FemSolverAdapter;
import br.ufmg.dees.insane.solution.solveradapter.GfemSolverAdapter;
import br.ufmg.dees.insane.solution.step.MfreeStandardNewtonRaphson;
import br.ufmg.dees.insane.solution.step.ModifiedNewtonRaphson;
import br.ufmg.dees.insane.solution.step.OrthogonalResidueStandardNewtonRaphson;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphson;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphsonBem;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphsonMls;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.solution.step.ToleranceControl;
import br.ufmg.dees.insane.util.eigenvaluesolver.InverseIteration;
import br.ufmg.dees.insane.util.eigenvaluesolver.SubspaceIteration;
import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IVolume;
import br.ufmg.dees.insane.util.io.IConsole;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.notifications.OutputEvent;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.HarmonicFunction;
import br.ufmg.dees.insane.util.scalarfunction.RampFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;
import br.ufmg.dees.insane.util.statistics.distributionfunction.BellDistribution;
import br.ufmg.dees.insane.util.statistics.distributionfunction.ConstantDistribution;
import br.ufmg.dees.insane.util.statistics.distributionfunction.DistributionFunction;
import br.ufmg.dees.insane.util.statistics.distributionfunction.GaussianDistribution;
import br.ufmg.dees.insane.util.statistics.distributionfunction.LinearDistribution;
import br.ufmg.dees.insane.util.statistics.distributionfunction.StepDistribution;
import br.ufmg.dees.insane.util.values.PointValue;
import br.ufmg.dees.insane.util.values.ValueCase;
import br.ufmg.dees.insane.util.values.ValueCombination;
import br.ufmg.dees.insane.util.weightfunction.Bell;
import br.ufmg.dees.insane.util.weightfunction.Constant;
import br.ufmg.dees.insane.util.weightfunction.CubicSpline;
import br.ufmg.dees.insane.util.weightfunction.Gauss;
import br.ufmg.dees.insane.util.weightfunction.Linear;
import br.ufmg.dees.insane.util.weightfunction.ModifiedCubicSpline;
import br.ufmg.dees.insane.util.weightfunction.ModifiedQuarticSpline;
import br.ufmg.dees.insane.util.weightfunction.QuarticSpline;
import br.ufmg.dees.insane.util.weightfunction.RFunction;
import br.ufmg.dees.insane.util.weightfunction.TruncatedGauss;
import br.ufmg.dees.insane.util.weightfunction.WeightFunction;
import br.ufmg.dees.insane.util.weightfunction.Wendland;
import br.ufmg.dees.insane.util.xfem.Segment;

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
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;
import java.util.Set;
import java.util.StringTokenizer;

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
import org.apache.axiom.om.OMXMLBuilderFactory;
import org.apache.axiom.om.OMXMLParserWrapper;
import org.apache.axis2.util.TargetResolver;

import javanet.staxutils.StaxUtilsXMLOutputFactory;

/**
 * A class representing PersistenceAiosXML using XML Schema for validation and
 * Axiom (Axis2) to handle xml files. The Class ValidateSAXStream, validates the
 * xml file against the Insane XML Schema
 * 
 * @author Roque Pitangueira, Flavio Fonseca, Samir Silva, Marcos Fonseca,
 *         Jamile Fuina, Samuel Penna, Luciana Camara, Anderson Wolenski
 * @since September 2003.
 * @version 14/11/2012, last modified May 2014
 */
public class PersistenceAsXml extends Observable implements Persistence, Observer, Serializable {

  private static final long serialVersionUID = 1L;

  private String id;

  /** The Model of this persistence. */
  private Model model;

  private int q = 0;

  private int cont = 0;

  /** This counter is used in influence line data. */
  private int icont = 0;

  private static int printSteps = 1;

  /** The Solution of this persistence. */
  private Solution solution;

  private ReturnMappingAlgorithm returnMappingAlgorithm;

  private String path = "";

  private String fileName = "model";

  private String subPath = null;

  // private OMContainer dmlXMLElement;

  /** creating the axiom factory. */
  private static OMFactory fac;

  /** creating a namespace. */
  private static OMNamespace omNs;

  /** Creating root element "Insane". */
  private static OMElement root;

  /** Creating root element "Model". */
  private static OMElement elmModel;

  /** The OMElement (root xml element=insane) which will be serialized. */
  private static OMElement docOutput;

  private static HashMap<String, HalfEdgeDataStructure> crossSectionData;

  /**
   * Variable used to determine whether the data to be written in the XML document
   * relate to the input data.
   */
  private boolean inputData = false;

  /** Define the DiscontinuityType. */
  String DiscontinuityType = "NewLefmCrackGrowthByGfem";
  GFemElement element;
  /** Required parameters for crackEnrichment classes. */
  private double qCrack;
  private double theta0;
  private double lambda;

  /** Indicator of MesostructureModel. */
  public static boolean isRandomParticleModel = false;

  /**
   * A data manager which helps some models in the pre/post-processing stage/s.
   */
  private ModelDataManager dataManager;

  /**
   * The Simulation Manager class. It runs some special analysis (such as
   * Global-Local)
   */
  private SimulationManager simulationManager;

  /**
   * Initialize this persistence.
   */
  public void init() {
    // creating the axiom factory
    fac = OMAbstractFactory.getOMFactory();
    // creating a namespace
    omNs = fac.createOMNamespace("http://www.dees.ufmg.br", "");
    // Creating root element "Insane"
    root = fac.createOMElement("Insane", omNs);
    root.declareNamespace(omNs);
    root.declareNamespace("http://www.w3.org/2001/XMLSchema-instance", "xsi");
    root.addAttribute("xsi:schemaLocation", "http://www.dees.ufmg.br insane.xsd", null);
  }

  /**
   * Generates an Insane Model Object from a XML file. The AXIOM (Axis2 api) is
   * used to handle the reading of the xml
   * 
   * @param fileName The output file name
   * @throws Exception An Exception can be thrown
   */
  public void fillInsaneFromFile(String fileName) throws Exception {
    fillModelFromFile(fileName);

    if (model instanceof RandomParticleDistributionModel) {
      isRandomParticleModel = true;
      fillRandomParticleParametersFromFile(fileName);
    }

    if (model instanceof RandomDegenerationModel) {
      fillRandomDegenerationModelParametersFromFile(fileName);
    }

    fillSolutionFromFile(fileName);

    if (model instanceof NonLocalFemModel) {
      fillNonLocalParametersFromFile(fileName);
    }
    if (model instanceof GFemModel) {
      fillEnrichmentListFromFile(fileName);
      fillPenaltyParameterFromFile(fileName);
      fillKappaCauchyFromFile(fileName);
    }
    if (model instanceof HpCloudModel) {
      fillEnrichmentListFromFile(fileName);
    }
    fillProblemDriverFromFile(fileName);
    fillGlobalAnalysisModelFromFile(fileName);
    fillConstraintImpositionMethodFromFile(fileName);
    fillNodalDistributionType(fileName);

    // Karla doutorado inicio

    if (model instanceof BemModel) {
      fillBemNodesListFromFile(fileName);
    } else if (model instanceof IgaModel || model instanceof XigaModel) {
      fillIgaControlPointsListFromFile(fileName);

    } else {
      fillNodesListFromFile(fileName);
    }

    // Karla doutorado fim

    if (model instanceof MfreeModel) {
      fillInfluenceDomainListFromFile(fileName);
      fillMfreeNodesListFromFile(fileName);
      fillPenaltyParameterFromFile(fileName);
    }

    // Karla doutorado inicio
    if (model instanceof IgaModel || model instanceof XigaModel) {
      fillPenaltyParameterFromFile(fileName);
      // fillEnrichmentListFromFile(fileName);
    }

    fillMaterialsListFromFile(fileName);
    fillDegenerationListFromFile(fileName);

    fillElementsListFromFile(fileName);

    // Karla doutorado fim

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

    if ((solution instanceof InfluenceLine)) {
      fillInfluenceLineLoadingsFromFile(fileName);
    } else if (model instanceof IgaModel || model instanceof XigaModel) {

    } else {
      fillLoadingsFromFile(fileName);
    }

    if (model instanceof MfreeModel) {
      fillDomainLimitsVertices(fileName);
      fillAutomaticNodalDistribution(fileName);
      fillRestraintsFromFile(fileName);
      fillIntegrationSchemeFromFile(fileName);
      fillVoronoiFromFile(fileName);
      fillVoronoiCellPostProcessorFromFile(fileName);
    }

    // Karla doutorado
    if (model instanceof IgaModel) {

      // fillRestraintsFromFile(fileName);
    }
    // Karla doutorado fim

    // karla doutorado

    if (model instanceof IgaModel || model instanceof XigaModel) {

      if (((IgaModel) model).getpRefinament() == 0 && ((IgaModel) model).getKnotsToBeInsertedX() == null
          && ((IgaModel) model).getKnotsToBeInsertedY() == null) {
        System.out.println("Não tem refinamento");
      } else {
        fillRefinedModel();
        fillIgaElementsListFromFile(fileName);
        // fillIgaLoadings();
        // fillIgaRestraints();

      }
      fillLoadingsFromFile(fileName);
      fillRestraintsFromFile(fileName);
      fillDiscontinuityByXigaListFromFile(fileName);
    }

    if (model instanceof XigaModel) {

      fillEnrichmentListFromFile(fileName);
      fillNodesEnriched();
    }

    // karla doutorado

    if (model instanceof GFemModel) {
      fillDiscontinuityByGfemListFromFile(fileName);
      fillIsWithCrackPropagationFromFile(fileName);
    }

  }

  /**
   * Fills the nodal distribution mode: True: Automatic Nodal Distribution; False:
   * Manual Nodal Distribution.
   * 
   * @param fileName the with data.
   */
  public void fillNodalDistributionType(String fileName) {
    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      OMElement autoNodeDistElement = modelElement.getFirstChildWithName(new QName(ns, "AutomaticNodalDistribution"));

      if (!(autoNodeDistElement == null)) {
        String s = autoNodeDistElement.getAttributeValue(new QName(null, "class")).trim();
        ((MfreeModel) model).setAutomaticNodalDistribution(Boolean.parseBoolean(s));
      }
    } catch (Exception e) {
      System.out.println("Error fill Nodal Distribution Type");
    }
  }

  /**
   * Fills the external domain limits vertices. If nodal distribution type is
   * manual, also identifies and fills the external nodes, which is necessary when
   * creating the Voronoi cells.
   * 
   * @param fileName the with data.
   */
  @SuppressWarnings("unchecked")
  public void fillDomainLimitsVertices(String fileName) {
    IPoint3d coord = new IPoint3d();
    List<Node> outerNodes = new ArrayList<Node>();
    List<IPoint3d> domainVertices = new ArrayList<IPoint3d>();
    List<Node> domainNodes = new ArrayList<Node>();

    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      String text;
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      OMElement domainLimitsListElement = modelElement.getFirstChildWithName(new QName(ns, "DomainLimitsCoords"));

      if (!(domainLimitsListElement == null)) {
        Iterator<OMElement> coordsListIter = domainLimitsListElement.getChildElements();
        while (coordsListIter.hasNext()) {
          OMElement actualCoord = coordsListIter.next();
          text = actualCoord.getText().trim();
          coord = new IPoint3d();
          StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
          coord.setX(Double.parseDouble(stk.nextToken()));
          coord.setY(Double.parseDouble(stk.nextToken()));
          if (stk.hasMoreTokens()) {
            coord.setZ(Double.parseDouble(stk.nextToken()));
          }
          domainVertices.add(coord);
        }
        ((MfreeModel) model).setOuterVertices(domainVertices);

        if (!((MfreeModel) model).getAutomaticNodalDistribution()) {
          domainNodes = model.getNodesList();
          IPoint3d point1 = new IPoint3d();
          IPoint3d point2 = new IPoint3d();
          Segment s;

          for (int i = 0; i < domainVertices.size(); ++i) {
            List<Node> borderNodes = new ArrayList<Node>();
            point1 = domainVertices.get(i);
            if (i == domainVertices.size() - 1) {
              point2 = domainVertices.get(0);
            } else {
              point2 = domainVertices.get(i + 1);
            }
            s = new Segment(point1, point2);

            for (int j = 0; j < domainNodes.size(); ++j) {
              Node node = domainNodes.get(j);
              if (s.between(node)) {
                borderNodes.add(node);
              }
            }

            double dist = 0.0;
            List<Double> distances = new ArrayList<Double>();
            List<Node> ordenatedNodes = new ArrayList<Node>();

            for (int k = 0; k < borderNodes.size(); ++k) {
              Node node = borderNodes.get(k);
              dist = borderNodes.get(k).getPoint().distance(point1);
              if (!(distances.size() == 0)) {
                for (int l = 0; l < distances.size(); ++l) {
                  if (dist < distances.get(l)) {
                    distances.add(l, dist);
                    ordenatedNodes.add(l, node);
                    break;
                  } else if (l == distances.size() - 1) {
                    distances.add(dist);
                    ordenatedNodes.add(node);
                    break;
                  }
                }
              } else {
                distances.add(dist);
                ordenatedNodes.add(node);
              }
            }

            for (int n = 0; n < ordenatedNodes.size() - 1; ++n) {
              outerNodes.add(ordenatedNodes.get(n));
            }
          }
          ((MfreeModel) model).setOuterNodes(outerNodes);
        }
      }
    } catch (Exception e) {
      System.out.println("Error fill domain limits vertices");
    }
  }

  /**
   * Fills the necessary information to create the automatic node distribution.
   * Finally creates instances of the first Node, first mFreeNode and first
   * Element at its respectively lists. So the original lists are cleaned and
   * filled with the new created objects.
   * 
   * @param fileName the with data.
   */
  @SuppressWarnings("unchecked")
  public void fillAutomaticNodalDistribution(String fileName) {
    AutomaticNodalDistribution aut;
    List<Integer> borderNodes = new ArrayList<Integer>();
    List<Node> domainNodes = new ArrayList<Node>();
    List<Node> outNodes = new ArrayList<Node>();
    List<Node> innNodes = new ArrayList<Node>();

    if (((MfreeModel) model).getAutomaticNodalDistribution()) {
      try {
        OMElement root = readXmlFile(fileName);
        String ns = root.getNamespace().getNamespaceURI();
        OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
        OMElement automaticNodalDist = modelElement.getFirstChildWithName(new QName(ns, "AutomaticNodalDistribution"));

        if (!(automaticNodalDist == null)) {
          Iterator<OMElement> autoNodeDistIter = automaticNodalDist.getChildElements();
          while (autoNodeDistIter.hasNext()) {
            OMElement autoNodeDist = autoNodeDistIter.next();
            if (!(autoNodeDist == null) && (autoNodeDist.getLocalName().trim().equals("NodalDistributionType"))) {
              String s = autoNodeDist.getAttributeValue(new QName(null, "class")).trim();
              aut = AutomaticNodalDistribution.createInstance(s);
              aut.setLabel(autoNodeDist.getAttributeValue(new QName(null, "label")).trim());
              Iterator<OMElement> autoNodeDistIter2 = autoNodeDist.getChildElements();
              while (autoNodeDistIter2.hasNext()) {
                OMElement autoNodeDist2 = (OMElement) autoNodeDistIter2.next();

                if (!(autoNodeDist2 == null) && (autoNodeDist2.getLocalName().trim().equals("NumberOfNodesAtBorder"))) {
                  String c = autoNodeDist2.getText().trim();
                  StringTokenizer stk = new StringTokenizer(c, " \t\n\r");
                  while (stk.hasMoreTokens()) {
                    Integer a = Integer.parseInt(stk.nextToken());
                    borderNodes.add(a);
                  }
                  aut.setBorderNodesNumber(borderNodes);
                }

                if (!(autoNodeDist2 == null) && (autoNodeDist2.getLocalName().trim().equals("dx"))) {
                  String c = autoNodeDist2.getText().trim();
                  double a = Double.parseDouble(c);
                  aut.setDx(a);
                }

                if (!(autoNodeDist2 == null) && (autoNodeDist2.getLocalName().trim().equals("dy"))) {
                  String c = autoNodeDist2.getText().trim();
                  double a = Double.parseDouble(c);
                  aut.setDy(a);
                }

              }
              aut.setDomainVertices(((MfreeModel) model).getOuterVertices());
              aut.compute();
              outNodes = aut.getOuterNodes();
              innNodes = aut.getInnerNodes();
            }
          }

          Node n = model.getNodesList().get(0);
          model.getNodesList().clear();
          for (int i = 0; i < outNodes.size(); ++i) {
            Node node = new Node();
            node.setPoint(outNodes.get(i).getPoint());
            node.setLabel(i + "");
            if (n.getNodeValues().containsKey("RESTRAINTS")) {
              node.setNodeValues("RESTRAINTS",
                  new BooleanPointValues((BooleanPointValues) n.getNodeValues("RESTRAINTS")));
            }
            if (n.getNodeValues().containsKey("ACTIVE")) {
              node.setNodeValues("ACTIVE", new BooleanPointValues((BooleanPointValues) n.getNodeValues("ACTIVE")));
            }
            if (n.getNodeValues().containsKey("DOF_LABELS")) {
              node.setNodeValues("DOF_LABELS",
                  new StringPointValues((StringPointValues) n.getNodeValues("DOF_LABELS")));
            }
            if (n.getNodeValues().containsKey("SCALING_FACTOR")) {
              node.setNodeValues("SCALING_FACTOR",
                  new DoublePointValues((DoublePointValues) n.getNodeValues("SCALING_FACTOR")));
            }
            if (n.getNodeValues().containsKey("LOCAL_ENRICHER")) {
              node.setNodeValues("LOCAL_ENRICHER",
                  new StringPointValues((StringPointValues) n.getNodeValues("LOCAL_ENRICHER")));
            }
            if (n.getNodeValues().containsKey("ENRICHMENT_TYPE")) {

              node.setNodeValues("ENRICHMENT_TYPE", n.getArrayNodeValues("ENRICHMENT_TYPE"));
            }
            model.add(node);
          }

          List<Node> outerNodes = new ArrayList<Node>();

          for (int i = 0; i < model.getNodesList().size(); ++i) {
            outerNodes.add(model.getNodesList().get(i));
          }
          ((MfreeModel) model).setOuterNodes(outerNodes);

          for (int i = 0; i < innNodes.size(); ++i) {
            Node node = new Node();
            node.setPoint(innNodes.get(i).getPoint());
            node.setLabel(outerNodes.size() + i + "");
            if (n.getNodeValues().containsKey("RESTRAINTS")) {
              node.setNodeValues("RESTRAINTS",
                  new BooleanPointValues((BooleanPointValues) n.getNodeValues("RESTRAINTS")));
            }
            if (n.getNodeValues().containsKey("ACTIVE")) {
              node.setNodeValues("ACTIVE", new BooleanPointValues((BooleanPointValues) n.getNodeValues("ACTIVE")));
            }
            if (n.getNodeValues().containsKey("DOF_LABELS")) {
              node.setNodeValues("DOF_LABELS",
                  new StringPointValues((StringPointValues) n.getNodeValues("DOF_LABELS")));
            }
            if (n.getNodeValues().containsKey("SCALING_FACTOR")) {
              node.setNodeValues("SCALING_FACTOR",
                  new DoublePointValues((DoublePointValues) n.getNodeValues("SCALING_FACTOR")));
            }
            if (n.getNodeValues().containsKey("LOCAL_ENRICHER")) {
              node.setNodeValues("LOCAL_ENRICHER",
                  new StringPointValues((StringPointValues) n.getNodeValues("LOCAL_ENRICHER")));
            }
            if (n.getNodeValues().containsKey("ENRICHMENT_TYPE")) {
              node.setNodeValues("ENRICHMENT_TYPE", n.getArrayNodeValues("ENRICHMENT_TYPE"));
            }
            model.add(node);
          }

          ((MfreeModel) model).reorganizeNodesList();
          domainNodes = model.getNodesList();

          MfreeNode mfNode = ((MfreeModel) model).getMfreeNodesList().get(0);
          ((MfreeModel) model).getMfreeNodesList().clear();
          for (int i = 0; i < domainNodes.size(); ++i) {
            MfreeNode mfreeNode = new MfreeNode(domainNodes.get(i));
            mfreeNode.setCrackTreatment(mfNode.getCrackTreatment());
            mfreeNode.setInfluenceDomain(mfNode.getInfluenceDomain());
            mfNode.setWeightFunction(mfNode.getWeightFunction());
            ((MfreeModel) model).add(mfreeNode);
          }

          Element mfElement = ((MfreeModel) model).getMfreeElementsList().get(0);
          ((MfreeModel) model).getMfreeElementsList().clear();
          List<MfreeNode> domainMfNodes = ((MfreeModel) model).getMfreeNodesList();
          for (int i = 0; i < domainNodes.size(); ++i) {
            Node node = model.getNodesList().get(i);

            NodalIntegrationCell mfreeElement;
            if (model instanceof HpCloudModel) {
              mfreeElement = new HpCloudNodalIntegrationCell();
            } else {
              mfreeElement = new NodalIntegrationCell();
            }
            mfreeElement.setLabel(node.getLabel());
            mfreeElement.addNode(domainMfNodes.get(i));
            mfreeElement.setShape(mfElement.getShape());
            mfreeElement.setAnalysisModel(mfElement.getAnalysisModel());
            mfreeElement.setProblemDriver(mfElement.getMyProblemDriver());
            mfreeElement.setConstitutiveModel(mfElement.getConstitutiveModel());
            mfreeElement.setIntegrationOrder(((ParametricElement) mfElement).getIntegrationOrder());
            mfreeElement.addDegeneration(mfElement.getDegenerations().get(0));
            ((MfreeModel) model).addMfreeElement(mfreeElement);
          }
        }

      } catch (Exception e) {
        System.out.println("Error fill Automatic Nodal Distribution");
      }
    }
  }

  /**
   * This method calculates the Voronoi vertices for each node. This method is
   * originated wrote for MeshFree Methods with SCNI (Stabilized Conforming Nodal
   * Integration) by Breno Faria, 2013.
   * 
   * @param fileName the with data.
   * @throws Exception The exception.
   */
  public void fillVoronoiFromFile(String fileName) throws Exception {
    try {
      if (model.getIntegrationScheme().equals(Model.SCNI)) {
        List<Vertex> outerVertices = new ArrayList<Vertex>();
        Vertex vertex;
        List<MfreeNode> mfNodes;
        mfNodes = ((MfreeModel) this.getModel()).getMfreeNodesList();
        LinkedList<Vertex> vertices = new LinkedList<Vertex>();

        for (int i = 0; i < mfNodes.size(); i++) {
          vertex = new Vertex(mfNodes.get(i).getLabel(), mfNodes.get(i));
          vertices.add(i, vertex);
        }

        List<Node> nodes = ((MfreeModel) model).getOuterNodes();
        for (int i = 0; i < nodes.size(); ++i) {
          outerVertices.add(new Vertex(nodes.get(i).getLabel(), nodes.get(i).getPoint()));
        }

        Voronoi voronoi = new Voronoi(vertices, outerVertices);
        voronoi.compute();

        fillElementsToTriangulation(voronoi.getT3List());

        List<IPoint3d> voronoiNodalVertices = new ArrayList<IPoint3d>();

        for (int i = 0; i < mfNodes.size(); ++i) {
          String id = mfNodes.get(i).getLabel();
          voronoiNodalVertices = voronoi.getVoronoiVertices(id);
          mfNodes.get(i).setNodeValues(MfreeNode.VORONOIVERTICES, voronoiNodalVertices);
        }

        ((MfreeModel) model).improveScniNaturalBorder();

      }
    } catch (Exception e) {
      System.out.println("Error fill Voronoi!");
      System.out.println(e.getLocalizedMessage());
      throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
    }
  }

  /**
   * This method computes and fills a list of T3 triangle elements based on a set
   * of nodes. This method is only necessary when using MFree with SCNI scheme. So
   * it is possible to the INSANE Post Processor drawing the smoothed results.
   * 
   * @param elements the list to create the list of triangles elements
   */
  public void fillElementsToTriangulation(HashMap<Integer, List<IPoint3d>> elements) {
    Element elm;
    MfreeModel mfModel = (MfreeModel) model;

    for (int i = 0; i < elements.size(); ++i) {
      elm = Element.createInstance("ParametricElement.Triangular");
      elm.setLabel("T" + i);
      elm.setShape(Shape.createInstance("T3"));
      elm.setAnalysisModel(model.getGlobalAnalysisModel());
      List<MfreeNode> nodes = new ArrayList<MfreeNode>();

      for (int j = 0; j < 3; ++j) {
        IPoint3d ip = elements.get(i).get(j);

        for (int k = 0; k < mfModel.getMfreeNodesList().size(); ++k) {
          MfreeNode mfNode = mfModel.getMfreeNodesList().get(k);
          double cX = mfNode.getX();
          double cY = mfNode.getY();
          if (ip.getX() == cX && ip.getY() == cY) {
            nodes.add(mfNode);
            break;
          }
        }
      }

      IPoint3d a = nodes.get(0).getPoint();
      IPoint3d b = nodes.get(1).getPoint();
      IPoint3d c = nodes.get(2).getPoint();

      double det = a.getX() * b.getY() - a.getY() * b.getX();
      det += a.getY() * c.getX() - a.getX() * c.getY();
      det += b.getX() * c.getY() - c.getX() * b.getY();

      if (det > 0) {
        elm.addNode(nodes.get(0));
        elm.addNode(nodes.get(1));
        elm.addNode(nodes.get(2));
      } else if (det < 0) {
        elm.addNode(nodes.get(0));
        elm.addNode(nodes.get(2));
        elm.addNode(nodes.get(1));
      }

      model.setElementsToTriangulation(elm);
    }
  }

  /**
   * This method fills a String that identifies the constraint imposition method
   * of the model, like Lagrange Multipliers or Penalty Method, if any is used.
   * 
   * @param fileName the with data.
   * @throws Exception The exception.
   */
  public void fillConstraintImpositionMethodFromFile(String fileName) throws Exception {
    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      String c;

      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

      OMElement xmlElement = modelElement.getFirstChildWithName(new QName(ns, "ConstraintImpositionMethod"));
      if (!(xmlElement == null)) {
        c = xmlElement.getText().trim();
        model.setConstraintImpositionMethod(c);
      }
    } catch (Exception e) {
      System.out.println("Error fill Constraint Imposition Method!");
      System.out.println(e.getLocalizedMessage());
      throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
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

    try {
      OMElement root = readXmlFile(fileName);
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
      } else if ((solElement.getAttributeValue(new QName(null, "class"))).trim()
          .equals(BemSteadyState.class.getSimpleName())) {
        solution = new BemSteadyState();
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
        solution.setSolverType(Integer.parseInt(text));
      }

      // Information for Global-Local analysis
      // Read "<GlobalSolverType ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "GlobalSolverType"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        solution.setGlobalSolverType(Integer.parseInt(text));
      }

      // Read "<LocalSolverType ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "LocalSolverType"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        solution.setLocalSolverType(Integer.parseInt(text));
      }

      // Read "<GlobalLocalSolverType ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "GlobalLocalSolverType"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        solution.setGlobalLocalSolverType(Integer.parseInt(text));
      }

      // Read "<GlobalLocalIterations ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "GlobalLocalIterations"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        solution.setGlobalLocalIterations(Integer.parseInt(text));
      }

      // Read "<GlobalEnrichedNodes ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "GlobalEnrichedNodes"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        StringTokenizer stk = new StringTokenizer(text, " ");
        ArrayList<String> gen = new ArrayList<String>();
        int cont = stk.countTokens();
        for (int i = 0; i < cont; i++) {
          gen.add(stk.nextToken());
        }
        ((GlobalLocal) solution).setGlobalEnrichedNodes(gen);
      }

      // Read "<LocalEnricher ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "LocalEnricherList"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        StringTokenizer stk = new StringTokenizer(text, " ");
        ArrayList<String> gen = new ArrayList<String>();
        int cont = stk.countTokens();
        for (int i = 0; i < cont; i++) {
          gen.add(stk.nextToken());
        }
        ((GlobalLocal) solution).setLocalEnricher(gen);
      }

      // Read "<LocalPath ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "LocalPath"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        StringTokenizer stk = new StringTokenizer(text, " ");
        ArrayList<String> gen = new ArrayList<String>();
        int cont = stk.countTokens();
        for (int i = 0; i < cont; i++) {
          gen.add(stk.nextToken());
        }
        ((GlobalLocal) solution).setLocalPath(gen);
      }
      //

      // Read "<PrintSteps ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "PrintSteps"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        printSteps = Integer.parseInt(text);
      } else {
        printSteps = 1;
      }

      // Read "<Step ...>"
      OMElement stepElement = solElement.getFirstChildWithName(new QName(ns, "Step"));
      if (!(stepElement == null)) {
        step = null;
        if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("StandardNewtonRaphson")) {
          step = new StandardNewtonRaphson();
        } else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim()
            .equals("StandardNewtonRaphson_BEM")) {
          step = new StandardNewtonRaphsonBem();
        } else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("ModifiedNewtonRaphson")) {
          step = new ModifiedNewtonRaphson();
        } else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim()
            .equals("OrthogonalResidueStandardNewtonRaphson")) {
          step = new OrthogonalResidueStandardNewtonRaphson();
        } else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim()
            .equals("MfreeStandardNewtonRaphson")) {
          step = new MfreeStandardNewtonRaphson();
        } else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim()
            .equals("StandardNewtonRaphsonMls")) {
          step = new StandardNewtonRaphsonMls();
        } else {
          throw new Exception("Invalid Step Class");
        }

        // setting the solver adapter
        if (this.model instanceof GFemModel) {
          step.setSolverAdapter(new GfemSolverAdapter());
        } else if (this.model instanceof BemModel) {
          step.setSolverAdapter(new BemSolverAdapter());
        } else if (this.model instanceof FemModel
            || ((RandomParticleDistributionModel) model).getNumericalModel() instanceof FemModel) {
          step.setSolverAdapter(new FemSolverAdapter());
        }

        // Read "<NumMaxIterations ...>"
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
            } else if (text.equals("initial")) {
              step.setEquilibriumType((byte) 3);
            } else {
              throw new Exception("Invalid Direction Control");
            }
          }
        }

        // Read "<DisplacementMax ...>"
        xmlElement = stepElement.getFirstChildWithName(new QName(ns, "DisplacementMax"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          ((OrthogonalResidueStandardNewtonRaphson) step).setDXmax(Double.parseDouble(text));
        }

        // Read "<LoadFactorMultiplier ...>"
        xmlElement = stepElement.getFirstChildWithName(new QName(ns, "LoadFactorMultiplier"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          step.setLoadFactorMultiplier(Double.parseDouble(text));
        } else {
          step.setLoadFactorMultiplier(1.0);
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

            // Read "<LoadFactor ...>"
            xmlElement = isNode.getFirstChildWithName(new QName(ns, "LoadFactor"));
            if (!(xmlElement == null)) {
              // TODO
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
            String isLoadFactor = (isNode.getAttributeValue(new QName(null, "LoadFactor"))).trim();
            is.setLoadFactor(Double.parseDouble(isLoadFactor));
            isList.add(is);
          } // end of if
        } // end of while (iterStragListIter.hasNext())

        isVector = new IterativeStrategy[isList.size()];
        for (int i = 0; i < isList.size(); i++) {
          isVector[i] = isList.get(i);
        }
        ((StaticEquilibriumPath) solution).setIterativeStrategy(isVector);
      } // end of if (!(iterStragListElement==null)){

      // Read "<ReturnMappingAlgorithm ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "ReturnMappingAlgorithm"));
      returnMappingAlgorithm = new ClosestPointProjection();
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        returnMappingAlgorithm = ReturnMappingAlgorithm.createInstance(text);
        if (returnMappingAlgorithm == null) {
          throw new Exception("Invalid ReturnMappingAlgorithm");
        }
      } // end of if (!(xmlElement==null))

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

            OMElement positionSectionsElement = elmSectionsElement
                .getFirstChildWithName(new QName(ns, "PositionSections"));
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
    MfreeShape mfs;
    // Inicio karla doutorado

    IgaShape igas;

    // Fim karla doutorado
    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      String text;

      // ***TAGS FOR MODEL DATA INPUT***

      // Read "<Model ...>"
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      if (!(modelElement == null)) {
        mfs = null;
        // Karla doutorado inicio
        igas = null;
        // Karla doutorado final
        if ((modelElement.getAttributeValue(new QName(null, "class"))).trim().equals("FemModel")) {
          model = new FemModel();
        } else if ((modelElement.getAttributeValue(new QName(null, "class"))).trim().equals("NonLocalFemModel")) {
          model = new NonLocalFemModel();
        } else if ((modelElement.getAttributeValue(new QName(null, "class"))).trim().equals("MfreeModel")
            || (modelElement.getAttributeValue(new QName(null, "class"))).trim().equals("HpCloudModel")) {
          if ((modelElement.getAttributeValue(new QName(null, "class"))).trim().equals("HpCloudModel")) {
            model = new HpCloudModel();
          } else {
            model = new MfreeModel();
          }
          // Read "<Meshless ...>"
          OMElement xmlElement = modelElement.getFirstChildWithName(new QName(ns, "MeshFree"));
          // Read all the Mesh Free children
          Iterator<OMElement> meshFreeIter = modelElement.getChildElements();
          while (meshFreeIter.hasNext()) {
            OMElement meshFreeElement = meshFreeIter.next();
            // read Method
            xmlElement = meshFreeElement.getFirstChildWithName(new QName(ns, "Method"));
            // read Method EFG, RPIM, ...
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              if (text.equals("EFG") || text.equals("HpCloud")) {
                int domain = 2;
                int degree = 1;
                int crack = 1; // meshfree crack treatment code
                // 1 - visibility (default)
                // 2 - visibility plus diffraction
                boolean lagrange = false; // default type is
                // Pascal
                boolean shifted = false; // default no shift
                // double alphaS = 2;
                // Read Domain dimension
                xmlElement = meshFreeElement.getFirstChildWithName(new QName(ns, "Domain"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  domain = Integer.parseInt(text);
                }
                xmlElement = meshFreeElement.getFirstChildWithName(new QName(ns, "Crack"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  crack = Integer.parseInt(text);
                }
                // Read Polynomial Degree
                xmlElement = meshFreeElement.getFirstChildWithName(new QName(ns, "Degree"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  degree = Integer.parseInt(text);
                }
                // Read Polynomial type (Lagrange = false means Pascal; Lagrange
                // = true means Lagrange)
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
                  // alphaS = Double.parseDouble(text);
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

                if (model instanceof HpCloudModel) {
                  ((HpCloudModel) model).setMfreeShape(mfs);
                  ((HpCloudModel) model).setMfCrack(crack);
                } else {
                  ((MfreeModel) model).setMfreeShape(mfs);
                  ((MfreeModel) model).setMfCrack(crack);
                }
              }
            }
          }
        } else if ((modelElement.getAttributeValue(new QName(null, "class"))).trim().equals("XFemModel")) {
          model = new XFemModel();
        } else if ((modelElement.getAttributeValue(new QName(null, "class"))).trim().equals("GFemModel")) {
          model = new GFemModel();
        } else if ((modelElement.getAttributeValue(new QName(null, "class"))).trim().equals("BemModel")) {
          model = new BemModel();
        } else if ((modelElement.getAttributeValue(new QName(null, "class"))).trim()
            .equals(MesoModelTags.RANDOM_PARTICLE_DIST_MODEL)) {
          model = new RandomParticleDistributionModel();
        } else if ((modelElement.getAttributeValue(new QName(null, "class"))).trim()
            .equals(MesoModelTags.RANDOM_DEGENERATION_MODEL)) {
          model = new RandomDegenerationModel();
        }
        // Karla doutorado inicio

        else if ((modelElement.getAttributeValue(new QName(null, "class"))).trim().equals("IgaModel")) {
          model = new IgaModel();
          int degree = 1;
          int pRefinament = 0;

          // Read "<Iga...>"
          OMElement igaList = modelElement.getFirstChildWithName(new QName(ns, "Iga"));
          if (!(igaList == null)) {
            Iterator<OMElement> igaIter = igaList.getChildElements();
            while (igaIter.hasNext()) {
              OMElement igaElement = igaIter.next();

              if (!(igaElement == null) && (igaElement.getLocalName().trim().equals("KnotVectorX"))) {
                String knotVectorIter = igaElement.getText().trim();

                StringTokenizer strings = new StringTokenizer(knotVectorIter, " ");
                int i = 0;
                ArrayList<Double> io = new ArrayList<Double>();
                while (strings.hasMoreTokens()) {
                  String stk = strings.nextToken();

                  io.add(Double.parseDouble(stk));
                  i++;

                }
                ((IgaModel) model).createKnotVectorX(io);
              }

              if (!(igaElement == null) && (igaElement.getLocalName().trim().equals("KnotVectorY"))) {
                String knotVectorIter = igaElement.getText().trim();

                StringTokenizer strings = new StringTokenizer(knotVectorIter, " ");
                int i = 0;
                ArrayList<Double> io = new ArrayList<Double>();
                while (strings.hasMoreTokens()) {
                  String stk = strings.nextToken();

                  io.add(Double.parseDouble(stk));
                  i++;

                }

                ((IgaModel) model).createKnotVectorY(io);

              }

              if (!(igaElement == null) && (igaElement.getLocalName().trim().equals("Degree"))) {
                text = igaElement.getText().trim();
                degree = Integer.parseInt(text);
              }

              if (!(igaElement == null) && (igaElement.getLocalName().trim().equals("PRefinament"))) {
                text = igaElement.getText().trim();
                pRefinament = Integer.parseInt(text);
              }

              if (!(igaElement == null) && (igaElement.getLocalName().trim().equals("HRefinamentX"))) {
                String knotVectorIter = igaElement.getText().trim();

                StringTokenizer strings = new StringTokenizer(knotVectorIter, " ");
                int i = 0;
                ArrayList<Double> io = new ArrayList<Double>();
                while (strings.hasMoreTokens()) {
                  String stk = strings.nextToken();

                  io.add(Double.parseDouble(stk));
                  i++;

                }
                ((IgaModel) model).createKnotsToBeInsertedX(io);
              }

              if (!(igaElement == null) && (igaElement.getLocalName().trim().equals("HRefinamentY"))) {
                String knotVectorIter = igaElement.getText().trim();

                StringTokenizer strings = new StringTokenizer(knotVectorIter, " ");
                int i = 0;
                ArrayList<Double> io = new ArrayList<Double>();
                while (strings.hasMoreTokens()) {
                  String stk = strings.nextToken();

                  io.add(Double.parseDouble(stk));
                  i++;

                }
                ((IgaModel) model).createKnotsToBeInsertedY(io);
              }

            }

          }

          ((IgaModel) model).setPoly(degree);
          ((IgaModel) model).setpRefinament(pRefinament);

          if (((IgaModel) model).getpRefinament() == 0 && ((IgaModel) model).getKnotsToBeInsertedX() == null
              && ((IgaModel) model).getKnotsToBeInsertedY() == null) {
            ((IgaModel) model).getExtractionOperatorBivariate();
          }

          // Mudar de lugar
          // ((IgaModel) model).getExtractionOperatorBivariate();

          // Mudar de lugar
          // ((IgaModel) model).setpRefinament(pRefinament);

          // Karla doutorado final

        } // Karla doutorado inicio

        else if ((modelElement.getAttributeValue(new QName(null, "class"))).trim().equals("XigaModel")) {
          model = new XigaModel();
          int degree = 1;
          int pRefinament = 0;
          int numberOfElementsX = 0;
          int numberOfElementsY = 0;

          // Read "<Iga...>"
          OMElement igaList = modelElement.getFirstChildWithName(new QName(ns, "Iga"));
          if (!(igaList == null)) {
            Iterator<OMElement> igaIter = igaList.getChildElements();
            while (igaIter.hasNext()) {
              OMElement igaElement = igaIter.next();

              if (!(igaElement == null) && (igaElement.getLocalName().trim().equals("KnotVectorX"))) {
                String knotVectorIter = igaElement.getText().trim();

                StringTokenizer strings = new StringTokenizer(knotVectorIter, " ");
                int i = 0;
                ArrayList<Double> io = new ArrayList<Double>();
                while (strings.hasMoreTokens()) {
                  String stk = strings.nextToken();

                  io.add(Double.parseDouble(stk));
                  i++;

                }
                ((IgaModel) model).createKnotVectorX(io);
              }

              if (!(igaElement == null) && (igaElement.getLocalName().trim().equals("KnotVectorY"))) {
                String knotVectorIter = igaElement.getText().trim();

                StringTokenizer strings = new StringTokenizer(knotVectorIter, " ");
                int i = 0;
                ArrayList<Double> io = new ArrayList<Double>();
                while (strings.hasMoreTokens()) {
                  String stk = strings.nextToken();

                  io.add(Double.parseDouble(stk));
                  i++;

                }

                ((IgaModel) model).createKnotVectorY(io);

              }

              if (!(igaElement == null) && (igaElement.getLocalName().trim().equals("Degree"))) {
                text = igaElement.getText().trim();
                degree = Integer.parseInt(text);
              }

              if (!(igaElement == null) && (igaElement.getLocalName().trim().equals("PRefinament"))) {
                text = igaElement.getText().trim();
                pRefinament = Integer.parseInt(text);
              }

              if (!(igaElement == null) && (igaElement.getLocalName().trim().equals("HRefinamentX"))) {
                String knotVectorIter = igaElement.getText().trim();

                StringTokenizer strings = new StringTokenizer(knotVectorIter, " ");
                int i = 0;
                ArrayList<Double> io = new ArrayList<Double>();

                if (strings.countTokens() == 1) {
                  text = igaElement.getText().trim();
                  numberOfElementsX = Integer.parseInt(text);

                  double xKnot = 0.0;

                  for (int i1 = 0; i1 < numberOfElementsX - 1; i1++) {

                    xKnot = xKnot + (1.0 / (numberOfElementsX));
                    io.add(xKnot);

                  }
                } else {
                  while (strings.hasMoreTokens()) {
                    String stk = strings.nextToken();

                    io.add(Double.parseDouble(stk));
                    i++;

                  }

                }
                ((IgaModel) model).createKnotsToBeInsertedX(io);
              }

              if (!(igaElement == null) && (igaElement.getLocalName().trim().equals("HRefinamentY"))) {
                String knotVectorIter = igaElement.getText().trim();

                StringTokenizer strings = new StringTokenizer(knotVectorIter, " ");
                int i = 0;
                ArrayList<Double> io = new ArrayList<Double>();

                if (strings.countTokens() == 1) {
                  text = igaElement.getText().trim();
                  numberOfElementsY = Integer.parseInt(text);

                  double yKnot = 0.0;

                  for (int i1 = 0; i1 < numberOfElementsY - 1; i1++) {

                    yKnot = yKnot + (1.0 / (numberOfElementsY));
                    io.add(yKnot);

                  }
                } else {
                  while (strings.hasMoreTokens()) {
                    String stk = strings.nextToken();

                    io.add(Double.parseDouble(stk));
                    i++;

                  }
                }
                ((IgaModel) model).createKnotsToBeInsertedY(io);
              }

            }

          }

          ((IgaModel) model).setPoly(degree);
          ((IgaModel) model).setpRefinament(pRefinament);

          if (((IgaModel) model).getpRefinament() == 0 && ((IgaModel) model).getKnotsToBeInsertedX() == null
              && ((IgaModel) model).getKnotsToBeInsertedY() == null) {
            ((IgaModel) model).getExtractionOperatorBivariate();
          }

          // Mudar de lugar
          // ((IgaModel) model).getExtractionOperatorBivariate();

          // Mudar de lugar
          // ((IgaModel) model).setpRefinament(pRefinament);

          // Karla doutorado final

        }

        else {
          Exception e = new Exception("Invalid Model Class");
          IConsole.println(e.getMessage());
        }
      }

    } catch (

    Exception e) {
      IConsole.println("Error fill model: method fillModelFromFile(String fileName)");
      IConsole.println("Exception:\n" + e.getMessage());
    }
  }

  /**
   * This method fill the nonlocal model parameters.
   * 
   * @param fileName the with data.
   * @throws Exception The exception.
   */
  public void fillNonLocalParametersFromFile(String fileName) throws Exception {
    DistributionFunction alpha;
    NonLocalFemModel nonlocalModel = (NonLocalFemModel) this.getModel();

    try {
      OMElement root = readXmlFile(fileName);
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
              alpha.setConstant(Double.parseDouble(text));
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
      OMElement root = readXmlFile(fileName);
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
    AnalysisModel globalAnalysisModel;
    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      String text;

      // Read "<Model ...>"
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

      // Read "<AnalysisModel ...>"
      OMElement xmlElement = modelElement.getFirstChildWithName(new QName(ns, "GlobalAnalysisModel"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        globalAnalysisModel = AnalysisModel.createInstance(text);
        if (globalAnalysisModel == null) {
          throw new Exception("Invalid ProblemDriver");
        }
        model.setGlobalAnalysisModel(globalAnalysisModel);
      } // end of if (!(xmlElement==null))
    } catch (Exception e) {
      System.out.println("Error fill Global Analysis Model!");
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
    Node node;
    IPoint3d coord;

    try {
      OMElement root = readXmlFile(fileName);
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

            if (node.getLabel().equals("256")) {
              System.out.println("Para aqui");
            }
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
            Iterator<OMElement> nodeValuesIter = isNode.getChildElements();
            while (nodeValuesIter.hasNext()) {
              OMElement nodeValuesElement = nodeValuesIter.next();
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

                // Read "<MasterDOFs ...>"
                /*
                 * String for the assignment of master-slave relation between degrees of
                 * freedom. The number of input values is the same of the restraints. A false
                 * value means that no master-slave relation exists for the considered DOF.
                 * Otherwise, the name of the master node related to this one must be informed.
                 * Ex: <MasterDOFs>false 3</MasterDOFs> indicates that the first dof has no
                 * master-slave relation, while the second dof is related to the same of the
                 * node "3". Works only for linear and omogeneous relations, with no multiple
                 * slave relations.
                 */
                // TODO eventually generalize the approach
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "MasterDOFs"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringPointValues spv = new StringPointValues();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  int cont = stk.countTokens();
                  String tokenValue;
                  for (int i = 0; i < cont; i++) {
                    tokenValue = stk.nextToken();
                    spv.addPointValue(tokenValue);
                  }
                  node.setNodeValues(Node.MASTER_SLAVE_DOF, spv);
                } // end of Read "<MasterDOFs ...>"

                // Read "<Stiffness ...>"
                xmlElement = nodeValuesElement
                    .getFirstChildWithName(new QName(ns, this.getModel().getProblemDriver().getCoefficientCLabel()));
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
                xmlElement = nodeValuesElement
                    .getFirstChildWithName(new QName(ns, this.getModel().getProblemDriver().getCoefficientALabel()));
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
                xmlElement = nodeValuesElement
                    .getFirstChildWithName(new QName(ns, this.getModel().getProblemDriver().getCoefficientBLabel()));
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
                xmlElement = nodeValuesElement.getFirstChildWithName(
                    new QName(ns, "Pre" + this.getModel().getProblemDriver().getStateVariableLabel()));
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
                xmlElement = nodeValuesElement.getFirstChildWithName(
                    new QName(ns, "Pre" + this.getModel().getProblemDriver().getDerivedStateVariableLabel()));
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
                // enrichment for H-p cloud method
                if (model instanceof HpCloudModel) {
                  // Read "<EnrichmentType ...>"
                  xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "EnrichmentType"));
                  if (!(xmlElement == null)) {
                    text = xmlElement.getText().trim();
                    ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
                    StringTokenizer stk = new StringTokenizer(text, " ");
                    int cont = stk.countTokens();
                    for (int i = 0; i < cont; i++) {
                      enrich.add(((HpCloudModel) model).getEnrichmentType(stk.nextToken()));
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
              List<XfemElement> elementsThatIBelongTo = new ArrayList<XfemElement>();
              List<EnrichmentItem> enrichmentItemListOfNode = new ArrayList<EnrichmentItem>();
              xfemNodeValues.put(XfemElementNode.ELEMENTS_THAT_I_BELONG_TO, elementsThatIBelongTo);
              xfemNodeValues.put(XfemElementNode.ENRICHMENT_ITEM_LIST_OF_NODE, enrichmentItemListOfNode);
              xfemNodeValues.put(XfemElementNode.IS_ENRICHED, new Boolean(false));
              xfemNodeValues.put(XfemElementNode.IS_UPDATED, new Boolean(false));
              xfemNodeValues.put(XfemElementNode.POSITION, new Integer(2));
              xfemNodeValues.put(XfemElementNode.IS_ENRICHABLE, new Boolean(false));
              node.setNodeValues(XfemElementNode.XFEM_NODE_VALUES, xfemNodeValues);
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
    BemNode bemNode;
    IPoint3d coord;
    try {
      OMElement root = readXmlFile(fileName);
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
            Iterator<OMElement> nodeValuesIter = isNode.getChildElements();
            while (nodeValuesIter.hasNext()) {
              OMElement bemNodeValuesElement = nodeValuesIter.next();
              // read each NodeValues
              if (!(bemNodeValuesElement == null)
                  && (bemNodeValuesElement.getLocalName().trim().equals("BemNodeValues"))) {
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
                xmlElement = bemNodeValuesElement
                    .getFirstChildWithName(new QName(ns, this.getModel().getProblemDriver().getCoefficientCLabel()));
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
                xmlElement = bemNodeValuesElement
                    .getFirstChildWithName(new QName(ns, this.getModel().getProblemDriver().getCoefficientALabel()));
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
                xmlElement = bemNodeValuesElement
                    .getFirstChildWithName(new QName(ns, this.getModel().getProblemDriver().getCoefficientBLabel()));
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
                xmlElement = bemNodeValuesElement.getFirstChildWithName(
                    new QName(ns, "Pre" + this.getModel().getProblemDriver().getStateVariableLabel()));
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
                xmlElement = bemNodeValuesElement.getFirstChildWithName(
                    new QName(ns, "Pre" + this.getModel().getProblemDriver().getDerivedStateVariableLabel()));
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
    MfreeNode mfnode;
    boolean cloud = false;

    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      String text;

      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      OMElement xmlElement;

      // ***TAGS FOR NODES DATA INPUT***
      // Read "<MfreeNodeList ...>"
      OMElement nodeListElement = modelElement.getFirstChildWithName(new QName(ns, "MfreeNodeList"));

      if (!(nodeListElement == null)) {
        Iterator<OMElement> nodeListIter = nodeListElement.getChildElements();
        while (nodeListIter.hasNext()) {
          OMElement isNode = nodeListIter.next();
          // read each node
          if (!(isNode == null) && (isNode.getLocalName().trim().equals("MfreeNode"))) {
            mfnode = new MfreeNode(model.getNode((isNode.getAttributeValue(new QName(null, "label"))).trim()));
            if (model instanceof HpCloudModel) {
              mfnode.setCrackTreatment(((HpCloudModel) this.model).getMfCrack());
            } else if (model instanceof MfreeModel) {
              mfnode.setCrackTreatment(((MfreeModel) this.model).getMfCrack());
            }
            // Read all the Node children
            Iterator<OMElement> nodeValuesIter = isNode.getChildElements();
            while (nodeValuesIter.hasNext()) {
              OMElement nodeValuesElement = nodeValuesIter.next();
              // read each NodeValues
              if (!(nodeValuesElement == null) && (nodeValuesElement.getLocalName().trim().equals("MfreeNodeValues"))) {
                // read the nodevalues:
                // Read "<InfluenceDomain ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "InfluenceDomain"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  if (model instanceof HpCloudModel) {
                    mfnode.setInfluenceDomain(((HpCloudModel) model).getInfluenceDomain(text));
                    mfnode.setWeightFunction(((HpCloudModel) model).getInfluenceDomain(text).getWeightFunction());
                  } else if (model instanceof MfreeModel) {
                    mfnode.setInfluenceDomain(((MfreeModel) model).getInfluenceDomain(text));
                    mfnode.setWeightFunction(((MfreeModel) model).getInfluenceDomain(text).getWeightFunction());
                  }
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

                // Read "<Cloud ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Cloud"));
                if (!(xmlElement == null)) {
                  cloud = true;
                  text = xmlElement.getText().trim();
                  ArrayList<Object> mfreeNodeCloud = new ArrayList<Object>();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    mfreeNodeCloud.add(stk.nextToken());
                  }
                  mfnode.setNodeValues(Node.CLOUD, mfreeNodeCloud);
                } // end of Read "<ActiveNode ...>"

              } // end of Read "<NodeValues ...>
            } // end of while (nodeValuesIter.hasNext())

            ((MfreeModel) model).add(mfnode);

          } // end of each node
        } // end of node list

        if (cloud) {
          ArrayList<MfreeNode> mFnList = ((MfreeModel) model).getMfreeNodesList();

          for (int i = 0; i < mFnList.size(); i++) {

            ArrayList<Object> listS = (ArrayList<Object>) mFnList.get(i).getNodeValues().get(Node.CLOUD);

            ArrayList<MfreeNode> listN = new ArrayList<MfreeNode>();

            for (int j = 0; j < listS.size(); j++) {
              String a = ((String) listS.get(j));
              listN.add(((MfreeModel) model).getMfreeNode(a));
            }

            mFnList.get(i).getNodeValues().put(Node.CLOUD, listN);
          }
          int size = (((MfreeModel) model).getInfluenceDomainList().size());

          for (int j = 0; j < size; j++) {
            // if((MfreeModel)
            // model).getInfluenceDomainList().get(j).isInstanceOf(Polygonal)){
            ((Polygonal) ((MfreeModel) model).getInfluenceDomainList().get(j)).setNodesList(mFnList);
            // }
          }

        }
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
    InfluenceDomain id;
    WeightFunction wf;
    try {
      OMElement root = readXmlFile(fileName);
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
        Iterator<OMElement> influenceDomainListIter = influenceDomainListElement.getChildElements();
        while (influenceDomainListIter.hasNext()) {
          OMElement influenceDomainNode = influenceDomainListIter.next();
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
            } else if (influenceDomainNode.getAttributeValue(new QName(null, "class")).trim().equals("Polygonal")) {
              id = new Polygonal();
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
              } else if (text.equalsIgnoreCase("Linear")) {
                wf = new Linear();
              } else if (text.equalsIgnoreCase("Constant")) {
                wf = new Constant();
              } else if (text.equalsIgnoreCase("RFunction")) {
                wf = new RFunction();
              } else {
                throw new Exception("Invalid Weight Function");
              }
              wf.setAlpha(alphaR);
              id.setWeightFunction(wf);
            }

            if (model instanceof MfreeModel) {
              ((MfreeModel) model).add(id);
            }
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
    Material mat;

    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      String text;

      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      OMElement xmlElement;

      // ***TAGS FOR MATERIALS DATA INPUT***
      // Read "<MaterialList ...>"
      OMElement materialListElement = modelElement.getFirstChildWithName(new QName(ns, "MaterialList"));
      if (!(materialListElement == null)) {
        Iterator<OMElement> materialListIter = materialListElement.getChildElements();
        while (materialListIter.hasNext()) {
          OMElement materialNode = materialListIter.next();
          // read each Material
          if (!(materialNode == null) && (materialNode.getLocalName().trim().equals("Material"))) {
            // Read Attribute "<Material class=...>"
            String material = materialNode.getAttributeValue(new QName(null, "class")).trim();
            mat = Material.createInstance(material);

            // Read Attribute "<Material label=...>"
            mat.setLabel(materialNode.getAttributeValue(new QName(null, "label")).trim());

            // Read Material elements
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
            // Read "<Yielding ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Yielding"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(ElastoPlasticMaterial.YIELDING, Double.parseDouble(text));
            }
            // Read "<Yielding ...>"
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
            // Read "<KinematicHardeningModulus ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KinematicModulus"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(ElastoPlasticMaterial.KINEMATIC_HARDENING_MODULUS, Double.parseDouble(text));
            }
            // Read "<Frictional ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Frictional"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(DruckerPrager.FRICTIONAL_ANGLE, Double.parseDouble(text));
            }
            // Read "<Dilatancy ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Dilatancy"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(DruckerPrager.DILATANCY_ANGLE, Double.parseDouble(text));
            }
            // Read "<Aproach ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "MC_Aproach"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(DruckerPrager.MOHR_COULOMB_APROX, Double.parseDouble(text));
            }
            // Read "<F_cm ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Fcm"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(Ottosen.F_CM, Double.parseDouble(text));
            }
            // Read "<F_ctm ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Fctm"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(Ottosen.F_CTM, Double.parseDouble(text));
            }
            // Read "<Calibration ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Calibration"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(Ottosen.CALIBRATION, Double.parseDouble(text));
            }
            // Read "<HardeningModulus ...>"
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
            // Read "<Alfa ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Alfa"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(MicroplaneMaterial.ALFA, Double.parseDouble(text));
            }
            // Read "<Beta ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Beta"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(MicroplaneMaterial.BETA, Double.parseDouble(text));
            }
            // Read "<K0 ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "K0"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(MicroplaneMaterial.KO, Double.parseDouble(text));
            }
            // Read "<Ratio ...>"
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
            // Read "<D_0_II ...>" used in materials FMBMShearMaterial
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "D_0_II"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(FractureMechanicsBasedMaterials.D_0_II, Double.parseDouble(text));
            }
            // Read "<tu ...>" used in materials FMBMShearMaterial
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "tu"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(FractureMechanicsBasedMaterials.T_U, Double.parseDouble(text));
            }
            // Read "<Gf_s ...>" used in materials FMBMShearMaterial
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Gf_s"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(FractureMechanicsBasedMaterials.GF_S, Double.parseDouble(text));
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
            // Read "<BETA_VOLUMETRIC_DAMAGE_FACTOR>" used in
            // GeneralIsotropicDeviatoricVolumetricDamageableMaterial
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BETA_VOLUMETRIC_DAMAGE_FACTOR"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(
                  GeneralIsotropicDeviatoricVolumetricDamageableMaterial.BETA_VOLUMETRIC_DAMAGE_FACTOR,
                  Double.parseDouble(text));
            }
            // Read "<BETA_DEVIATORIC_DAMAGE_FACTOR>" used in
            // GeneralIsotropicDeviatoricVolumetricDamageableMaterial
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BETA_DEVIATORIC_DAMAGE_FACTOR"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(
                  GeneralIsotropicDeviatoricVolumetricDamageableMaterial.BETA_DEVIATORIC_DAMAGE_FACTOR,
                  Double.parseDouble(text));
            }
            // Read "<BETA_SHEAR_COSSERAT_DAMAGE_FACTOR>" used in
            // GeneralIsotropicDeviatoricVolumetricDamageableMaterial
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BETA_SHEAR_COSSERAT_DAMAGE_FACTOR"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(
                  GeneralIsotropicDeviatoricVolumetricDamageableMaterial.BETA_SHEAR_COSSERAT_DAMAGE_FACTOR,
                  Double.parseDouble(text));
            }

            // Read "<HardeningLaw ...>" used in elastoplastic materials
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "HardeningLaw"));
            if (!(xmlElement == null)) {
              InelasticLaw inelasticLaw = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, inelasticLaw);
              ((Hardenable) mat).setInelasticLaw(inelasticLaw);
            }

            // Read "<DamageLaw ...>" used in materials DamageLaw
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "DamageLaw"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((DamageableMaterial) mat).setDamageLaw(dl);
            }

            // Read "<TensionDamageLaw ...>" used in materials DamageLaw
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "TensionDamageLaw"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((MazarsModifiedDamage) mat).setTensionDamageLaw(dl);
            }

            // Read "<CompessionDamageLaw ...>" used in materials DamageLaw
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "CompressionDamageLaw"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((MazarsModifiedDamage) mat).setCompressionDamageLaw(dl);
            }

            // Read "<LeukartDamageLaw ...>" used in materials DamageLaw
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LeukartDamageLaw"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((LeukartRammMaterial) mat).setDamageLaw(dl);
            }
            // Read "<ThermoForceDamageLaw ...>" used in materials DamageLaw
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ThermoForceDamageLaw"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((ThermoForceMaterial) mat).setDamageLaw(dl);
            }
            // Read "<IFIDamageLaw ...>" used in materials DamageLaw
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "IFIDamageLaw"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((IfiMaterial) mat).setDamageLaw(dl);
            }
            // Read "<SimoJuDamageLaw ...>" used in materials DamageLaw
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "SimoJuDamageLaw"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((SimoJuMaterial) mat).setDamageLaw(dl);
            }
            // Read "<SimoJuMicropolarDamageLaw ...>" used in materials
            // DamageLaw
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "SimoJuMicropolarDamageLaw"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((SimoJuMicropolarMaterial) mat).setDamageLaw(dl);
            }
            // Read "<JuDamageLaw ...>" used in materials DamageLaw
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "JuDamageLaw"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((JuMaterial) mat).setDamageLaw(dl);
            }
            // Read "<JuMicropolarDamageLaw ...>" used in materials DamageLaw
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "JuMicropolarDamageLaw"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((JuMicropolarMaterial) mat).setDamageLaw(dl);
            }
            // Read "<MazarsDamageLaw ...>" used in materials DamageLaw
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "MazarsDamageLaw"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((MazarsMaterial) mat).setDamageLaw(dl);
            }
            // Read "<MazarsMicropolarDamageLaw ...>" used in materials
            // DamageLaw
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "MazarsMicropolarDamageLaw"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((MazarsMicropolarMaterial) mat).setDamageLaw(dl);
            }
            // Read "<MazarsLemaitreDamageLaw ...>" used in materials DamageLaw
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "MazarsLemaitreDamageLaw"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((MazarsLemaitreMaterial) mat).setDamageLaw(dl);
            }
            // Read "<MazarsLemaitreMicropolarDamageLaw ...>" used in
            // micro-polar materials DamageLaw
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "MazarsLemaitreMicropolarDamageLaw"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((MazarsLemaitreMicropolarMaterial) mat).setDamageLaw(dl);
            }
            // Read "<DeVreeDamageLaw ...>" used in materials DamageLaw
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "DeVreeDamageLaw"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((DeVreeMaterial) mat).setDamageLaw(dl);
            }
            // Read "<DeVreeMicropolarDamageLaw ...>" used in materials
            // DamageLaw
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "DeVreeMicropolarDamageLaw"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((DeVreeMicropolarMaterial) mat).setDamageLaw(dl);
            }
            // Read "<LemaitreChabocheDamageLaw ...>" used in materials
            // DamageLaw
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LemaitreChabocheDamageLaw"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((LemaitreChabocheMaterial) mat).setDamageLaw(dl);
            }
            // Read "<LemaitreChabocheMicropolarDamageLaw ...>" used in
            // materials DamageLaw
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LemaitreChabocheMicropolarDamageLaw"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((LemaitreChabocheMicropolarMaterial) mat).setDamageLaw(dl);
            }
            // Read
            // "<GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsDamageLaw
            // ...>" used in materials
            // GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial
            xmlElement = materialNode
                .getFirstChildWithName(new QName(ns, "GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsDamageLaw"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial) mat).setDamageLaw(dl);
            }
            // Read "<VolumetricTensionEvolution ...>" used in materials
            // DamageLaw
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "VolumetricTensionEvolution"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((VolumetricMaterial) mat).setVolumetricTensionLaw(dl);
            }
            // Read "<VolumetricCompressionEvolution ...>" used in materials
            // DamageLaw
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "VolumetricCompressionEvolution"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((VolumetricMaterial) mat).setVolumetricCompressionLaw(dl);
            }
            // Read "<DeviatoricEvolution ...>" used in materials DamageLaw
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "DeviatoricEvolution"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((VolumetricDeviatoricMaterial) mat).setDeviatoricLaw(dl);
            }
            // Read "<BondLaw ...>" used in materials
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BondLawX"));
            if (!(xmlElement == null)) {
              BondLaw bl = this.getBondLaw(ns, xmlElement);
              fillBondLaw(ns, xmlElement, mat, bl);
              ((BondMaterial) mat).setLawX(bl);
            }
            // Read "<BondLaw ...>" used in materials
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BondLawY"));
            if (!(xmlElement == null)) {
              BondLaw bl = this.getBondLaw(ns, xmlElement);
              fillBondLaw(ns, xmlElement, mat, bl);
              ((BondMaterial) mat).setLawY(bl);
            }
            // Read "<BondLaw ...>" used in materials
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BondLawZ"));
            if (!(xmlElement == null)) {
              BondLaw bl = this.getBondLaw(ns, xmlElement);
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
            // Read "<InitialCrackShearStiffness ...>" used in materials
            // ConcreteCohesiveCrack
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "InitialCrackShearStiffness"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(ConcreteCohesiveCrack.INITIAL_CRACK_SHEAR_STIFFNESS, Double.parseDouble(text));
            }
            // Read "<Conductivity ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Conductivity"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(ThermalIsotropicMaterial.CONDUCTIVITY, Double.parseDouble(text));
            }
            // Read "<SpecificHeat ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "SpecificHeat"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(ThermalIsotropicMaterial.SPECIFC_HEAT, Double.parseDouble(text));
            }
            // Read "<Emissivity ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Emissivity"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(ThermalIsotropicMaterial.EMISSIVITY, Double.parseDouble(text));
            }

            // Read "<FractureToughness ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "FractureToughness"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(Material.FRACTURE_TOUGHNESS, Double.parseDouble(text));
            }

            // Read "<MomentCurvatureList ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "MomentCurvatureList"));
            if (!(xmlElement == null)) {
              Iterator<Node> mcListIter = xmlElement.getChildElements();
              while (mcListIter.hasNext()) {
                OMElement isNode = (OMElement) mcListIter.next();
                if (!(isNode == null) && (isNode.getLocalName().trim().equals("MomentCurvatureLaw"))) {
                  MomentCurvatureLaw mc = this.getMomentCurvatureLaw(ns, isNode);

                  fillMomentCurvatureLaw(ns, isNode, mat, mc);

                  if (isNode.getAttributeValue(new QName(null, "direction")).trim().equals("EA")) {
                    ((MomentCurvatureMaterial) mat).setLawEa(mc);
                  }
                  if (isNode.getAttributeValue(new QName(null, "direction")).trim().equals("EIz")) {
                    ((MomentCurvatureMaterial) mat).setLawEIz(mc);
                  }
                  if (isNode.getAttributeValue(new QName(null, "direction")).trim().equals("EIy")) {
                    ((MomentCurvatureMaterial) mat).setLawEIy(mc);
                  }
                  if (isNode.getAttributeValue(new QName(null, "direction")).trim().equals("GJ")) {
                    ((MomentCurvatureMaterial) mat).setLawGj(mc);
                  }
                  if (isNode.getAttributeValue(new QName(null, "direction")).trim().equals("GAy")) {
                    ((MomentCurvatureMaterial) mat).setLawGAy(mc);
                  }
                  if (isNode.getAttributeValue(new QName(null, "direction")).trim().equals("GAz")) {
                    ((MomentCurvatureMaterial) mat).setLawGAz(mc);
                  }
                }
              }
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
   * This method fill the damage law of the material.
   * 
   * @param xmlElement omeElement.
   * @param ns         The name of the Damage Law for one material.
   * @return The damage law.
   */
  private MomentCurvatureLaw getMomentCurvatureLaw(String ns, OMElement xmlElement) {
    MomentCurvatureLaw momentCurvatureLaw = null;

    if (xmlElement.getAttributeValue(new QName(null, "direction")).trim().equals("EA")) {
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureAxialLaw")) {
        momentCurvatureLaw = new MomentCurvatureBransonLaw();
      }
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureTable")) {
        momentCurvatureLaw = new MomentCurvatureTable();
      }
    }
    if (xmlElement.getAttributeValue(new QName(null, "direction")).trim().equals("EIz")) {
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureBransonLaw")) {
        momentCurvatureLaw = new MomentCurvatureBransonLaw();
      }
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureGhaliFavreLaw")) {
        momentCurvatureLaw = new MomentCurvatureGhaliFavreLaw();
      }
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureTable")) {
        momentCurvatureLaw = new MomentCurvatureTable();
      }
    }
    if (xmlElement.getAttributeValue(new QName(null, "direction")).trim().equals("EIy")) {
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureBransonLaw")) {
        momentCurvatureLaw = new MomentCurvatureBransonLaw();
      }
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureGhaliFavreLaw")) {
        momentCurvatureLaw = new MomentCurvatureGhaliFavreLaw();
      }
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureTable")) {
        momentCurvatureLaw = new MomentCurvatureTable();
      }
    }

    if (xmlElement.getAttributeValue(new QName(null, "direction")).trim().equals("GJ")) {
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureTorcionalLaw")) {
        momentCurvatureLaw = new MomentCurvatureTorcionalLaw();
      }
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureTable")) {
        momentCurvatureLaw = new MomentCurvatureTable();
      }
    }

    if (xmlElement.getAttributeValue(new QName(null, "direction")).trim().equals("GAy")) {
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureShearLaw")) {
        momentCurvatureLaw = new MomentCurvatureBransonLaw();
      }
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureTable")) {
        momentCurvatureLaw = new MomentCurvatureTable();
      }
    }
    if (xmlElement.getAttributeValue(new QName(null, "direction")).trim().equals("GAz")) {
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureShearLaw")) {
        // TODO
      }
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureTable")) {
        momentCurvatureLaw = new MomentCurvatureTable();
      }
    }

    return momentCurvatureLaw;
  }

  /**
   * fillMomentCurvatureLaw.
   * 
   * @param ns         name space.
   * @param xmlElement omeElemet
   * @param mat        material.
   * @param mc         MomentCurvature law.
   */
  private void fillMomentCurvatureLaw(String ns, OMElement xmlElement, Material mat, MomentCurvatureLaw mc) {
    // Exponential variables to fill
    OMElement dmlXmlElement = xmlElement.getFirstChildWithName(new QName(ns, "MomentCurvatureVariables"));

    OMElement internalXmlElement;
    String text;
    if (mc instanceof MomentCurvatureBransonLaw) {
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "mr"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setMr(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "my"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setMy(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "mu"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setMu(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "cr"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setCr(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "cy"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setCy(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "cu"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setCu(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "mrn"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setMrn(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "myn"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setMyn(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "mun"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setMun(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "crn"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setCrn(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "cyn"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setCyn(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "cun"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setCun(Double.parseDouble(text));
      }

    }

    if (mc instanceof MomentCurvatureTorcionalLaw) {
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "mtr"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureTorcionalLaw) mc).setMtr(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "mtcr"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureTorcionalLaw) mc).setMtcr(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "rtr"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureTorcionalLaw) mc).setRtr(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "rtcr"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureTorcionalLaw) mc).setRtcr(Double.parseDouble(text));
      }
    }

    if (mc instanceof MomentCurvatureGhaliFavreLaw) {

      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "mr"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureGhaliFavreLaw) mc).setMr(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "my"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureGhaliFavreLaw) mc).setMy(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "mu"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureGhaliFavreLaw) mc).setMu(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "cr"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureGhaliFavreLaw) mc).setCr(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "cy"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureGhaliFavreLaw) mc).setCy(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "cu"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureGhaliFavreLaw) mc).setCu(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "i2r"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureGhaliFavreLaw) mc).setI2r(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "bb"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureGhaliFavreLaw) mc).setBb(Double.parseDouble(text));
      }

    }

    if (mc instanceof MomentCurvatureAxialLaw) {
      // TODO
    }

    if (mc instanceof MomentCurvatureTable) {
      OMElement pMcPointsListXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "PositiveMCPointsList"));
      if (!(pMcPointsListXmlElement == null)) {
        @SuppressWarnings("unchecked")
        Iterator<Node> pointsListIter = pMcPointsListXmlElement.getChildElements();
        while (pointsListIter.hasNext()) {
          OMElement mcPointXmlElement = (OMElement) pointsListIter.next();
          if (!(mcPointXmlElement == null) && (mcPointXmlElement.getLocalName().trim().equals("MCPoint"))) {
            text = mcPointXmlElement.getText().trim();
            IPoint3d mcPoint = new IPoint3d();
            StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
            mcPoint.setX(Double.parseDouble(stk.nextToken()));
            mcPoint.setY(Double.parseDouble(stk.nextToken()));
            if (stk.hasMoreTokens()) {
              mcPoint.setZ(Double.parseDouble(stk.nextToken()));
            }
            ((MomentCurvatureTable) mc).getMcPositivePointsList().add(mcPoint);
          }
        }
      }

      OMElement nMcPointsListXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "NegativeMCPointsList"));
      if (!(nMcPointsListXmlElement == null)) {
        @SuppressWarnings("unchecked")
        Iterator<Node> pointsListIter = nMcPointsListXmlElement.getChildElements();
        while (pointsListIter.hasNext()) {
          OMElement mcPointXmlElement = (OMElement) pointsListIter.next();
          if (!(mcPointXmlElement == null) && (mcPointXmlElement.getLocalName().trim().equals("MCPoint"))) {
            text = mcPointXmlElement.getText().trim();
            IPoint3d mcPoint = new IPoint3d();
            StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
            mcPoint.setX(Double.parseDouble(stk.nextToken()));
            mcPoint.setY(Double.parseDouble(stk.nextToken()));
            if (stk.hasMoreTokens()) {
              mcPoint.setZ(Double.parseDouble(stk.nextToken()));
            }
            ((MomentCurvatureTable) mc).getMcNegativePointsList().add(mcPoint);
          }
        }
      }
    }
  }

  /**
   * This method fill the damage law of the material.
   * 
   * @param xmlElement omeElement.
   * @param ns         The name of the Damage Law for one material.
   * @return The damage law.
   */
  private InelasticLaw getInelasticLaw(String ns, OMElement xmlElement) {
    InelasticLaw inelasticLaw = null;
    if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawExponential")) {
      inelasticLaw = new DamageLawExponential();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawExponentialGeers")) {
      inelasticLaw = new DamageLawExponentialGeers();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawContinuumPolynomial")) {
      inelasticLaw = new DamageLawContinuumPolynomial();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawPolynomial")) {
      inelasticLaw = new DamageLawPolynomial();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawLinearGeneral")) {
      inelasticLaw = new DamageLawLinearGeneral();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawLinear")) {
      inelasticLaw = new DamageLawLinear();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawBiLinear")) {
      inelasticLaw = new DamageLawBiLinear();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawPotential")) {
      inelasticLaw = new DamageLawPotential();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("HardeningLawLinear")) {
      inelasticLaw = new HardeningLawLinear();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("HardeningLawExponential")) {
      inelasticLaw = new HardeningLawExponential();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("HardeningLawSouza")) {
      inelasticLaw = new HardeningLawSouza();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("HardeningLawExponentialGeneral")) {
      inelasticLaw = new HardeningLawPotential();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawPotentialSimplified")) {
      inelasticLaw = new DamageLawPotentialSimplified();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawExponentialJirasek")) {
      inelasticLaw = new DamageLawExponentialJirasek();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawLinearJirasek")) {
      inelasticLaw = new DamageLawLinearJirasek();
    }

    return inelasticLaw;
  }

  /**
   * This method fill the variables of damage law.
   * 
   * @param ns         The name of the Damage Law for one material.
   * @param xmlElement omeElemet
   * @param mat        The material.
   * @param inl        The damage law.
   */
  private void fillInelasticLaw(String ns, OMElement xmlElement, Material mat, InelasticLaw inl) {
    // Exponential variables to fill
    OMElement inlXmlElement;
    if (xmlElement.getFirstChildWithName(new QName(ns, "DamageLawVariables")) != null) {
      inlXmlElement = xmlElement.getFirstChildWithName(new QName(ns, "DamageLawVariables"));
    } else if (xmlElement.getFirstChildWithName(new QName(ns, "HardeningVariables")) != null) {
      inlXmlElement = xmlElement.getFirstChildWithName(new QName(ns, "HardeningVariables"));
      OMElement internalXmlElement;
      String text;
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "HardeningModulus"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        mat.setMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS, Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "KinematicModulus"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        mat.setMaterialValues(ElastoPlasticMaterial.KINEMATIC_HARDENING_MODULUS, Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "Yielding"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        mat.setMaterialValues(ElastoPlasticMaterial.YIELDING, Double.parseDouble(text));
        double k0 = mat.getMaterialValues(ElastoPlasticMaterial.YIELDING) / mat.getMaterialValues(Material.ELASTICITY);
        inl.setKappa0(k0);
      }
    } else {
      inlXmlElement = null;
    }

    OMElement internalXmlElement;
    String text;
    if (inl instanceof DamageLawExponential) {
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "ALPHA"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawExponential) inl).setAlpha(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "BETHA"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawExponential) inl).setBetha(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "KAPPA"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double kappa0 = Double.parseDouble(text);
        ((DamageLawExponential) inl).setKappa(kappa0);
        inl.setKappa0(kappa0);
      }
    }
    if (inl instanceof DamageLawExponentialGeers) {
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "n"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawExponentialGeers) inl).setN(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "n1"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawExponentialGeers) inl).setN1(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "n2"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawExponentialGeers) inl).setN2(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "cg"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawExponentialGeers) inl).setCg(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "k0"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double kappa0 = Double.parseDouble(text);
        ((DamageLawExponentialGeers) inl).setK0(kappa0);
        inl.setKappa0(kappa0);
      }
    } else if (inl instanceof DamageLawContinuumPolynomial) {
      // Polynomial variables to fill
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "TLim"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawContinuumPolynomial) inl).setTLim(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "DLim"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double dlim = Double.parseDouble(text);
        ((DamageLawContinuumPolynomial) inl).setDLim(dlim);
        inl.setKappa0(dlim);
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "Eeq"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawContinuumPolynomial) inl).setEeq(Double.parseDouble(text));
      }
    } else if (inl instanceof DamageLawPolynomial) {
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "ALPHA"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawPolynomial) inl).setAlpha(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "BETHA"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawPolynomial) inl).setBetha(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "KAPPA"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double kappa0 = Double.parseDouble(text);
        ((DamageLawPolynomial) inl).setKappa(kappa0);
        inl.setKappa0(kappa0);
      }
    } else if (inl instanceof DamageLawLinearGeneral) {
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "Kdl0"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double dlim = Double.parseDouble(text);
        ((DamageLawLinearGeneral) inl).setK0(dlim);
        inl.setKappa0(dlim);
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "H"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double dlim = Double.parseDouble(text);
        ((DamageLawLinearGeneral) inl).setInelasticModulus(dlim);
      }
      ((DamageLawLinearGeneral) inl).setElasticModulus(mat.getMaterialValues(Material.ELASTICITY));
    } else if (inl instanceof DamageLawLinear) {
      // Linear variables to fill
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "KdlF"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawLinear) inl).setKf(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "Kdl0"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double dlim = Double.parseDouble(text);
        ((DamageLawLinear) inl).setK0(dlim);
        inl.setKappa0(dlim);
      }
    } else if (inl instanceof DamageLawBiLinear) {
      // Linear variables to fill
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "Kdbl0"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double dlim = Double.parseDouble(text);
        ((DamageLawBiLinear) inl).setK0(dlim);
        inl.setKappa0(dlim);
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "KdblCR"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawBiLinear) inl).setKcr(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "KdblU"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawBiLinear) inl).setKu(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "Fdbl0"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double f0 = Double.parseDouble(text);
        ((DamageLawBiLinear) inl).setF0(f0);
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "FdblCR"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double fcr = Double.parseDouble(text);
        ((DamageLawBiLinear) inl).setFcr(fcr);
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "FdblU"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double fu = Double.parseDouble(text);
        ((DamageLawBiLinear) inl).setFu(fu);
      }
    } else if (inl instanceof DamageLawPotential) {
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "k0"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double dlim = Double.parseDouble(text);
        ((DamageLawPotential) inl).setK0(dlim);
        inl.setKappa0(dlim);
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "kf"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawPotential) inl).setKf(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "a"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawPotential) inl).setA(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "b"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawPotential) inl).setB(Double.parseDouble(text));
      }
    } else if (inl instanceof DamageLawPotentialSimplified) {
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "k0"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double dlim = Double.parseDouble(text);
        ((DamageLawPotentialSimplified) inl).setK0(dlim);
        inl.setKappa0(dlim);
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "kf"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawPotentialSimplified) inl).setKf(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "a"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawPotentialSimplified) inl).setA(Double.parseDouble(text));
      }
    } else if (inl instanceof DamageLawExponentialJirasek || inl instanceof DamageLawLinearJirasek) {
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "KAPPA_0"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double kappa0 = Double.parseDouble(text);
        ((DamageLawExponentialJirasek) inl).setKappa(kappa0);
        inl.setKappa0(kappa0);
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "KAPPA_F"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double kappaF = Double.parseDouble(text);
        ((DamageLawExponentialJirasek) inl).setKappaF(kappaF);
      }
    } else if (inl instanceof HardeningLawLinear) {
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "HardeningModulus"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HardeningLawLinear) inl).setInelaticModulus(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "Yielding"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double yielding = (Double.parseDouble(text));
        double elasticity = mat.getMaterialValues(Material.ELASTICITY);
        mat.setMaterialValues(ElastoPlasticMaterial.YIELDING, yielding);
        double k0 = yielding / elasticity;
        ((HardeningLawLinear) inl).setKappa0(k0);
      }
    }
    if (inl instanceof HardeningLawExponential) {
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "ALPHA"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HardeningLawExponential) inl).setAlpha(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "BETHA"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HardeningLawExponential) inl).setBetha(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "KAPPA"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double kappa0 = Double.parseDouble(text);
        ((HardeningLawExponential) inl).setKappa(kappa0);
      }
    }
    if (inl instanceof HardeningLawPotential) {
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "a"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HardeningLawPotential) inl).setA(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "b"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HardeningLawPotential) inl).setB(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "n"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HardeningLawPotential) inl).setN(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "k0"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HardeningLawPotential) inl).setK0(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "Yielding"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double fy = Double.parseDouble(text);
        ((HardeningLawPotential) inl).setFy(fy);
      }
    }
    if (inl instanceof HardeningLawSouza) {
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "a"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HardeningLawSouza) inl).setA(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "b"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HardeningLawSouza) inl).setB(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "Yielding"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double fy = Double.parseDouble(text);
        ((HardeningLawSouza) inl).setFy(fy);
      }
    }

    internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "DamageThreshold"));
    if (!(internalXmlElement == null)) {
      text = internalXmlElement.getText().trim();
      inl.setDamageThreshold(Double.parseDouble(text));
    }
  }

  /**
   * getBondLaw.
   * 
   * @param ns         name space.
   * @param xmlElement omeElement.
   * @return damage law.
   */
  private BondLaw getBondLaw(String ns, OMElement xmlElement) {
    BondLaw bl = null;
    if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("EligehausenBondLaw")) {
      bl = new EligehausenBondLaw();
    }
    if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("HawkinsBondLaw")) {
      bl = new HawkinsBondLaw();
    }
    if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("LinearBondLaw")) {
      bl = new LinearBondLaw();
    }
    if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DoerrBondLaw")) {
      bl = new DoerrBondLaw();
    }
    if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("CohesiveLawHillerborgES")) {
      bl = new CohesiveLawHillerborgEs();
    }
    if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("CohesiveLawHillerborgLS")) {
      bl = new CohesiveLawHillerborgLs();
    }
    if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("CohesiveLawXu")) {
      bl = new CohesiveLawXu();
    }
    return bl;
  }

  /**
   * fillBondLaw.
   * 
   * @param ns         name space.
   * @param xmlElement omeElemet
   * @param mat        material.
   * @param bl         damage law.
   */
  private void fillBondLaw(String ns, OMElement xmlElement, Material mat, BondLaw bl) {
    // Exponential variables to fill
    OMElement dmlXmlElement = xmlElement.getFirstChildWithName(new QName(ns, "BondLawVariables"));

    OMElement internalXmlElement;
    String text;
    if (bl instanceof EligehausenBondLaw) {
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "s1"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((EligehausenBondLaw) bl).setS1(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "s2"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((EligehausenBondLaw) bl).setS2(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "s3"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((EligehausenBondLaw) bl).setS3(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "TauMax"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((EligehausenBondLaw) bl).setTmax(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "TauF"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((EligehausenBondLaw) bl).setTf(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "BOND_ALPHA"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((EligehausenBondLaw) bl).setAlpha(Double.parseDouble(text));
      }
    }
    if (bl instanceof HawkinsBondLaw) {
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "s1"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HawkinsBondLaw) bl).setS1(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "s2"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HawkinsBondLaw) bl).setS2(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "s3"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HawkinsBondLaw) bl).setS3(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "TauMax"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HawkinsBondLaw) bl).setTmax(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "TauF"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HawkinsBondLaw) bl).setTf(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "Tau1"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HawkinsBondLaw) bl).setT1(Double.parseDouble(text));
      }
    }
    if (bl instanceof LinearBondLaw) {
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "E"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((LinearBondLaw) bl).setE(Double.parseDouble(text));
      }
    }
    if (bl instanceof DoerrBondLaw) {
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "BOND_ALPHA1"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DoerrBondLaw) bl).setAlpha1(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "BOND_ALPHA2"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DoerrBondLaw) bl).setAlpha2(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "BOND_ALPHA3"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DoerrBondLaw) bl).setAlpha3(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "BOND_ALPHA4"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DoerrBondLaw) bl).setAlpha4(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "fct"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DoerrBondLaw) bl).setFct(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "sf"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DoerrBondLaw) bl).setSf(Double.parseDouble(text));
      }
    }

    if (bl instanceof CohesiveLawXu) {
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "d"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawXu) bl).setD(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "ft"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawXu) bl).setFt(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "gf"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawXu) bl).setGf(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "fck"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawXu) bl).setFck(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "we"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawXu) bl).setWe(Double.parseDouble(text));
      }
    }

    if (bl instanceof CohesiveLawHillerborgLs) {

      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "ft"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawHillerborgLs) bl).setFt(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "we"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawHillerborgLs) bl).setWe(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "wc"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawHillerborgLs) bl).setWc(Double.parseDouble(text));
      }
    }

    if (bl instanceof CohesiveLawHillerborgEs) {

      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "ft"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawHillerborgEs) bl).setFt(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "we"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawHillerborgEs) bl).setWe(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "wc"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawHillerborgEs) bl).setWc(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "gf"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawHillerborgEs) bl).setGf(Double.parseDouble(text));
      }

    }
  }

  /**
   * This method fill the Degeneration list.
   * 
   * @param fileName the with data.
   * @throws Exception The exception.
   */
  @SuppressWarnings("unchecked")
  public void fillDegenerationListFromFile(String fileName) throws Exception {
    // All the classes which will be instantiated are declared here
    ContinuousPointModel cpm;

    MaterialPoint degenerationPoint;

    Degeneration dg;

    ConstitutiveModel cm;

    IVolume area;

    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      String text;

      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      OMElement xmlElement;

      // ***TAGS FOR DEGENERATION DATA INPUT***
      // Read "<DegenerationList ...>"
      OMElement degenerationListElement = modelElement.getFirstChildWithName(new QName(ns, "DegenerationList"));
      if (!(degenerationListElement == null)) {
        Iterator<OMElement> degenerationListIter = degenerationListElement.getChildElements();
        while (degenerationListIter.hasNext()) {
          OMElement degenerationNode = degenerationListIter.next();
          // read each Degeneration
          if (!(degenerationNode == null) && (degenerationNode.getLocalName().trim().equals("Degeneration"))) {
            if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("PrescribedDegeneration")) {
              PrescribedDegeneration pdg = new PrescribedDegeneration();
              dg = pdg;
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim()
                .equals(GlobalLocalDegeneration.class.getSimpleName())) {
              PrescribedDegeneration pdg = new GlobalLocalDegeneration();
              dg = pdg;
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim()
                .equals("NonLinearPrescribedDegeneration")) {
              NonLinearPrescribedDegeneration pdg = new NonLinearPrescribedDegeneration();
              dg = pdg;
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim()
                .equals("UnifiedMicroplaneDegeneration")) {
              UnifiedMicroplaneDegeneration unifMicDg = new UnifiedMicroplaneDegeneration();
              dg = unifMicDg;
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim()
                .equals("MicroplaneDegenerationOzbolt")) {
              MicroplaneDegenerationOzbolt mdg = new MicroplaneDegenerationOzbolt();
              dg = mdg;
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim()
                .equals("MicroplaneDegenerationLeukartVree")) {
              MicroplaneDegenerationLeukart mdg = new MicroplaneDegenerationLeukartVree();
              dg = mdg;
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim()
                .equals("MicroplaneDegenerationLeukartSimo")) {
              MicroplaneDegenerationLeukart mdg = new MicroplaneDegenerationLeukartSimo();
              dg = mdg;
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim()
                .equals("MicroplaneDegenerationMicrostretchVree")) {
              MicroplaneDegenerationMicrostretch mdg = new MicroplaneDegenerationMicrostretchVree();
              dg = mdg;
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim()
                .equals("MicroplaneDegenerationMicrostretchSimo")) {
              MicroplaneDegenerationMicrostretch mdg = new MicroplaneDegenerationMicrostretchSimo();
              dg = mdg;
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim()
                .equals("MicroplaneDegenerationMicropolarVree")) {
              MicroplaneDegenerationMicropolar mdg = new MicroplaneDegenerationMicropolarVree();
              dg = mdg;
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim()
                .equals("MicroplaneDegenerationMicropolarSimo")) {
              MicroplaneDegenerationMicropolar mdg = new MicroplaneDegenerationMicropolarSimo();
              dg = mdg;
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("CrossSection")) {
              CrossSection csdg = new CrossSection();
              dg = csdg;
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("Thickness")) {
              Thickness csdg = new Thickness();
              dg = csdg;
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim()
                .equals("PlaneShellThickness")) {
              PlaneShellThickness csdg = new PlaneShellThickness();
              dg = csdg;
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim()
                .equals("XFEMPrescribedDegeneration")) {
              PrescribedDegeneration xFemPdg = new XfemPrescribedDegeneration();
              dg = xFemPdg;
            } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim()
                .equals(RandomDegeneration.class.getSimpleName())) {
              RandomDegeneration randPdg = new RandomDegeneration();
              dg = randPdg;
            } else {
              throw new Exception("Invalid Degeneration Class");
            }
            dg.setOriginalLabel(degenerationNode.getAttributeValue(new QName(null, "label")).trim());
            dg.setLabel(degenerationNode.getAttributeValue(new QName(null, "label")).trim());

            // Read all the "<UnifiedMicroplaneDegeneration ...>"
            if (dg instanceof UnifiedMicroplaneDegeneration) {
              // Read all the "<DegenerationMicroplanePoint ...>"
              Iterator<OMElement> degenerationMicroplanePointListIter = degenerationNode.getChildElements();
              while (degenerationMicroplanePointListIter.hasNext()) {
                OMElement dgMpElement = degenerationMicroplanePointListIter.next();
                // Read each DegenerationMicroplanePoint
                if (!(dgMpElement == null)
                    && (dgMpElement.getLocalName().trim().equals("MicroplaneDegenerationPoint"))) {

                  int numMicroplane = Integer
                      .parseInt(dgMpElement.getAttributeValue(new QName(null, "numMicroplanes")));
                  ((UnifiedMicroplaneDegeneration) dg).setNumMaxMicroplanes(numMicroplane);

                  boolean symmetric = Boolean.parseBoolean(dgMpElement.getAttributeValue(new QName(null, "symmetric")));
                  ((UnifiedMicroplaneDegeneration) dg).setSymmetric(symmetric);

                  String label = dgMpElement.getAttributeValue(new QName(null, "label")).trim();
                  ((UnifiedMicroplaneDegeneration) dg).setLabel(label);

                  xmlElement = dgMpElement.getFirstChildWithName(new QName(ns, "radius"));
                  if (!(xmlElement == null)) {
                    text = xmlElement.getText().trim();
                    ((UnifiedMicroplaneDegeneration) dg).setRadius(Double.parseDouble(text));
                  }
                  xmlElement = dgMpElement.getFirstChildWithName(new QName(ns, "Thickness"));
                  if (!(xmlElement == null)) {
                    text = xmlElement.getText().trim();
                    ((UnifiedMicroplaneDegeneration) dg).setThickness(Double.parseDouble(text));
                  }
                  xmlElement = dgMpElement.getFirstChildWithName(new QName(ns, "MicroplaneMaterial"));
                  if (!(xmlElement == null)) {
                    ((UnifiedMicroplaneDegeneration) dg)
                        .setMaterial(this.model.getMaterial(xmlElement.getText().trim()));
                  }
                  xmlElement = dgMpElement.getFirstChildWithName(new QName(ns, "MicroplaneContinuousPointModel"));
                  String microplaneContinuousPointModel = "";
                  if (!(xmlElement == null)) {
                    microplaneContinuousPointModel = xmlElement.getText().trim();
                  }
                  xmlElement = dgMpElement.getFirstChildWithName(new QName(ns, "MicroplaneConstitutiveModel"));
                  String microplaneConstitutiveModel = "";
                  if (!(xmlElement == null)) {
                    microplaneConstitutiveModel = xmlElement.getText().trim();
                  }
                  boolean sym = dg.isSymmetricMicroplanes();
                  int nMaxMatPoint = dg.getNumberOfPoints();
                  for (int i = 0; i < nMaxMatPoint; i++) {
                    ContinuousPointModel continuousPm = ContinuousPointModel
                        .createInstance(microplaneContinuousPointModel);
                    ConstitutiveModel constModel = ConstitutiveModel.createInstance(microplaneConstitutiveModel,
                        this.model.getGlobalAnalysisModel().getClass().getSimpleName());
                    dg.add(
                        new MicroplaneMaterialPoint(nMaxMatPoint, sym, i, dg.getMaterial(), constModel, continuousPm));
                  } // end of Read "<nMaxMatPoint...>"
                } // end of Read "<DegenerationMicroplanePoint...>"
              } // end of while (degenerationMicroplanePointListIter.hasNext())
            } // end of Read "<UnifiedMicroplaneDegeneration ...>"

            // Read all the "<DegenerationPoint ...>"
            Iterator<OMElement> degenerationPointListIter = degenerationNode.getChildElements();
            while (degenerationPointListIter.hasNext()) {
              OMElement dpElement = degenerationPointListIter.next();
              // read each Degeneration Point
              if (!(dpElement == null) && (dpElement.getLocalName().trim().equals("DegenerationPoint"))) {
                text = dpElement.getText().trim();
                degenerationPoint = new MaterialPoint();
                degenerationPoint.setLabel("MP-" + dpElement.getAttributeValue(new QName(null, "label")).trim());
                StringTokenizer stk = new StringTokenizer(
                    dpElement.getAttributeValue(new QName(null, "SectionCoord")).trim(), " ");
                degenerationPoint.setPoint(Double.parseDouble(stk.nextToken()), Double.parseDouble(stk.nextToken()));

                // Read "<PointConstitutiveModel>"
                xmlElement = dpElement.getFirstChildWithName(new QName(ns, "PointConstitutiveModel"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  String anlModel = model.getGlobalAnalysisModel().getLabel();
                  cm = ConstitutiveModel.createInstance(text, anlModel);
                  if (cm != null) {
                    model.add(cm);
                  } else {
                    throw new Exception("Invalid ConstitutiveModel");
                  }
                  degenerationPoint.setCm(model.getConstitutiveModel(text));
                } // end of Read "<PointConstitutiveModel...>"

                // Read "<PointAnalysisModel ...>"
                xmlElement = dpElement.getFirstChildWithName(new QName(ns, "PointAnalysisModel"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  if (text.equals("TimoshenkoPoint")) {
                    if (model.getContinuousPointModel(text) == null) {
                      cpm = new TimoPoint();
                      model.add(cpm);
                    }
                  } else if (text.equals("EulerPoint")) {
                    if (model.getContinuousPointModel(text) == null) {
                      cpm = new EulerPoint();
                      model.add(cpm);
                    }
                  } else if (text.equals("ReissnerMindlinPlatePoint")) {
                    if (model.getContinuousPointModel(text) == null) {
                      cpm = new ReissnerMindlinPlatePoint();
                      model.add(cpm);
                    }
                  } else if (text.equals("KirchhoffPlatePoint")) {
                    if (model.getContinuousPointModel(text) == null) {
                      cpm = new KirchhoffPlatePoint();
                      model.add(cpm);
                    }
                  } else if (text.equals("MembranePoint")) {
                    if (model.getContinuousPointModel(text) == null) {
                      cpm = new MembranePoint();
                      model.add(cpm);
                    }
                  } else if (text.equals("ReissnerMindlinPlaneShellPoint")) {
                    if (model.getContinuousPointModel(text) == null) {
                      cpm = new ReissnerMindlinPlaneShellPoint();
                      model.add(cpm);
                    }
                  } else if (text.equals("KirchhoffPlaneShellPoint")) {
                    if (model.getContinuousPointModel(text) == null) {
                      cpm = new KirchhoffPlaneShellPoint();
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

                // Read "<Angle ...>"
                xmlElement = dpElement.getFirstChildWithName(new QName(ns, "Angle"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  degenerationPoint.setAngle(Double.parseDouble(text));
                } // end of Read "<Angle ...>"

                // Read "<Area ...>"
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
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Area"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              if (dg instanceof PrescribedDegeneration) {
                ((PrescribedDegeneration) dg).setArea(Double.parseDouble(text));
              } else if (dg instanceof XfemPrescribedDegeneration) {
                ((XfemPrescribedDegeneration) dg).setArea(Double.parseDouble(text));
              }
            } // end of Read "<Area ...>"

            // Read "<Ix ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Ix"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              if (dg instanceof PrescribedDegeneration) {
                ((PrescribedDegeneration) dg).setIx(Double.parseDouble(text));
              } else if (dg instanceof XfemPrescribedDegeneration) {
                ((XfemPrescribedDegeneration) dg).setIx(Double.parseDouble(text));
              }
            } // end of Read "<Ix ...>"

            // Read "<Iy ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Iy"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              if (dg instanceof PrescribedDegeneration) {
                ((PrescribedDegeneration) dg).setIy(Double.parseDouble(text));
              } else if (dg instanceof XfemPrescribedDegeneration) {
                ((XfemPrescribedDegeneration) dg).setIy(Double.parseDouble(text));
              }
            } // end of Read "<Iy ...>"

            // Read "<Iz ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Iz"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              if (dg instanceof PrescribedDegeneration) {
                ((PrescribedDegeneration) dg).setIz(Double.parseDouble(text));
              } else if (dg instanceof XfemPrescribedDegeneration) {
                ((XfemPrescribedDegeneration) dg).setIz(Double.parseDouble(text));
              }
            } // end of Read "<Iz ...>"

            // Read "<Height ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Height"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              if (dg instanceof PrescribedDegeneration) {
                ((PrescribedDegeneration) dg).setHeight(Double.parseDouble(text));
              } else if (dg instanceof XfemPrescribedDegeneration) {
                ((XfemPrescribedDegeneration) dg).setHeight(Double.parseDouble(text));
              }
            } // end of Read "<Height ...>"

            // Read "<Thickness ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Thickness"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              if (dg instanceof PrescribedDegeneration) {
                ((PrescribedDegeneration) dg).setThickness(Double.parseDouble(text));
              } else if (dg instanceof XfemPrescribedDegeneration) {
                ((XfemPrescribedDegeneration) dg).setThickness(Double.parseDouble(text));
              }
            } // end of Read "<Thickness ...>"

            // Read "<CSMaterial ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "CSMaterial"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              if (dg instanceof PrescribedDegeneration) {
                ((PrescribedDegeneration) dg).setMaterial(model.getMaterial(text));
              } else if (dg instanceof NonLinearPrescribedDegeneration) {
                ((NonLinearPrescribedDegeneration) dg).setMaterial(model.getMaterial(text));
              } else if (dg instanceof XfemPrescribedDegeneration) {
                ((XfemPrescribedDegeneration) dg).setMaterial(model.getMaterial(text));
              }
            } // end of Read "<CSMaterial ...>"

            // Read "<FormFactorY ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "FormFactorY"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              if (dg instanceof PrescribedDegeneration) {
                ((PrescribedDegeneration) dg).setFormFactorY(Double.parseDouble(text));
              } else if (dg instanceof XfemPrescribedDegeneration) {
                ((XfemPrescribedDegeneration) dg).setFormFactorY(Double.parseDouble(text));
              }
            } // end of Read "<FormFactorY ...>"

            // Read "<FormFactorZ ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "FormFactorZ"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              if (dg instanceof PrescribedDegeneration) {
                ((PrescribedDegeneration) dg).setFormFactorZ(Double.parseDouble(text));
              } else if (dg instanceof XfemPrescribedDegeneration) {
                ((XfemPrescribedDegeneration) dg).setFormFactorZ(Double.parseDouble(text));
              }
            } // end of Read "<FormFactorZ ...>"

            // Read "<Position ...>"
            xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Position"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              if (dg instanceof XfemPrescribedDegeneration) {
                ((XfemPrescribedDegeneration) dg).setPosition(Integer.parseInt(text));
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
              if (dg instanceof MicroplaneDegenerationMicrostretchVree
                  || dg instanceof MicroplaneDegenerationMicrostretchSimo) {
                ((MicroplaneDegenerationMicrostretch) dg).setNumMaxMicroplanes(Integer.parseInt(text));
              }
              if (dg instanceof MicroplaneDegenerationMicropolarVree
                  || dg instanceof MicroplaneDegenerationMicropolarSimo) {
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
                if (dg instanceof MicroplaneDegenerationLeukartVree
                    || dg instanceof MicroplaneDegenerationLeukartSimo) {
                  ((MicroplaneDegenerationLeukart) dg).setSymmetric(true);
                }
                if (dg instanceof MicroplaneDegenerationMicrostretchVree
                    || dg instanceof MicroplaneDegenerationMicrostretchSimo) {
                  ((MicroplaneDegenerationMicrostretch) dg).setSymmetric(true);
                }
                if (dg instanceof MicroplaneDegenerationMicropolarVree
                    || dg instanceof MicroplaneDegenerationMicropolarSimo) {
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
              if (dg instanceof MicroplaneDegenerationMicrostretchVree
                  || dg instanceof MicroplaneDegenerationMicrostretchSimo) {
                ((MicroplaneDegenerationMicrostretch) dg).setRadius(Double.parseDouble(text));
              }
              if (dg instanceof MicroplaneDegenerationMicropolarVree
                  || dg instanceof MicroplaneDegenerationMicropolarSimo) {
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
              if (dg instanceof MicroplaneDegenerationMicrostretchVree
                  || dg instanceof MicroplaneDegenerationMicrostretchSimo) {
                ((MicroplaneDegenerationMicrostretch) dg).setThickness(Double.parseDouble(text));
              }
              if (dg instanceof MicroplaneDegenerationMicropolarVree
                  || dg instanceof MicroplaneDegenerationMicropolarSimo) {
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
                  dg.add(new MicroplaneMaterialPoint(nmp, sym, i, dg.getMaterial(), new MicroplaneConstModelOzbolt(),
                      new MicroplanePointOzbolt()));
                }
              }
              if (dg instanceof MicroplaneDegenerationLeukartVree) {
                ((MicroplaneDegenerationLeukartVree) dg).setMaterial(model.getMaterial(text));
                int nmp = dg.getNumberOfPoints();
                boolean sym = dg.isSymmetricMicroplanes();
                for (int i = 0; i < nmp; i++) {
                  dg.add(new MicroplaneMaterialPoint(nmp, sym, i, dg.getMaterial(),
                      new MicroplaneConstModelLeukartVree(), new MicroplanePointLeukart()));
                }
              }
              if (dg instanceof MicroplaneDegenerationLeukartSimo) {
                ((MicroplaneDegenerationLeukartSimo) dg).setMaterial(model.getMaterial(text));
                int nmp = dg.getNumberOfPoints();
                boolean sym = dg.isSymmetricMicroplanes();
                for (int i = 0; i < nmp; i++) {
                  dg.add(new MicroplaneMaterialPoint(nmp, sym, i, dg.getMaterial(),
                      new MicroplaneConstModelLeukartSimo(), new MicroplanePointLeukart()));
                }
              }
              if (dg instanceof MicroplaneDegenerationMicrostretchVree) {
                ((MicroplaneDegenerationMicrostretchVree) dg).setMaterial(model.getMaterial(text));
                int nmp = dg.getNumberOfPoints();
                boolean sym = dg.isSymmetricMicroplanes();
                for (int i = 0; i < nmp; i++) {
                  dg.add(new MicroplaneMaterialPoint(nmp, sym, i, dg.getMaterial(),
                      new MicroplaneConstModelMicrostretchVree(), new MicroplanePointMicrostretch()));
                }
              }
              if (dg instanceof MicroplaneDegenerationMicrostretchSimo) {
                ((MicroplaneDegenerationMicrostretchSimo) dg).setMaterial(model.getMaterial(text));
                int nmp = dg.getNumberOfPoints();
                boolean sym = dg.isSymmetricMicroplanes();
                for (int i = 0; i < nmp; i++) {
                  dg.add(new MicroplaneMaterialPoint(nmp, sym, i, dg.getMaterial(),
                      new MicroplaneConstModelMicrostretchSimo(), new MicroplanePointMicrostretch()));
                }
              }
              if (dg instanceof MicroplaneDegenerationMicropolarVree) {
                ((MicroplaneDegenerationMicropolarVree) dg).setMaterial(model.getMaterial(text));
                int nmp = dg.getNumberOfPoints();
                boolean sym = dg.isSymmetricMicroplanes();
                for (int i = 0; i < nmp; i++) {
                  dg.add(new MicroplaneMaterialPoint(nmp, sym, i, dg.getMaterial(),
                      new MicroplaneConstModelMicropolarVree(), new MicroplanePointMicropolar()));
                }
              }
              if (dg instanceof MicroplaneDegenerationMicropolarSimo) {
                ((MicroplaneDegenerationMicropolarSimo) dg).setMaterial(model.getMaterial(text));
                int nmp = dg.getNumberOfPoints();
                boolean sym = dg.isSymmetricMicroplanes();
                for (int i = 0; i < nmp; i++) {
                  dg.add(new MicroplaneMaterialPoint(nmp, sym, i, dg.getMaterial(),
                      new MicroplaneConstModelMicropolarSimo(), new MicroplanePointMicropolar()));
                }
              }
            } // end of Read "<pmaterial ...>"
            model.add(dg);
          } // end of each Degeneration
        } // end of while (DegenerationListIter.hasNext())
      }
    } catch (Exception e) {
      System.out.println("Error fill Degenerations List");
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
    Element elm;
    Shape shp;
    ConstitutiveModel cm;

    SubParametricElement subPar;
    SubParametricElement.setInitialNodes(model.getNodesList());

    try {
      OMElement root = readXmlFile(fileName);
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
        Iterator<OMElement> elementListIter = elementListElement.getChildElements();
        while (elementListIter.hasNext()) {
          OMElement elementNode = elementListIter.next();

          // Read "<ShiftStandardIncidence ...>"
          if (!(elementNode == null) && (elementNode.getLocalName().trim().equals("ShiftStandardIncidence"))) {
            shiftStdIncidElement = Boolean.parseBoolean(elementNode.getText());
          } // end of Read "<ShiftStandardIncidence ...>"

          // read each Element
          if (!(elementNode == null) && (elementNode.getLocalName().trim().equals("Element"))) {

            // Creating Element
            String att = elementNode.getAttributeValue(new QName(null, "class")).trim();
            int endIndex = att.length();
            int beginIndex = att.lastIndexOf(".");
            String shapeId = att.substring(beginIndex + 1, endIndex);
            String elmId = att.substring(0, beginIndex);

            if (model.getShape(shapeId) == null) {
              shp = Shape.createInstance(shapeId);

              // Inicio Karla doutorado

              if (this.getModel() instanceof IgaModel) {
                ((IgaShape) shp).setPoly(((IgaModel) this.getModel()).getPoly());
              }

              // Fim Karla Doutorado

              model.add(shp);
            }

            elm = Element.createInstance(elmId);
            elm.setShape(model.getShape(shapeId));
            elm.setMyProblemDriver(model.getProblemDriver());
            if (elmId.equals("ParametricElement.Bar")) {
              // Read "<IntegrationPointType>" para Elements do tipo
              // "ParametricElement.Bar"
              xmlElement = elementNode.getFirstChildWithName(new QName(ns, "IntegrationPointType"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                ((Bar) elm).setIntegrationPointType(Integer.parseInt(text));
              } else {
                ((Bar) elm).setIntegrationPointType(0);
              }
              // end a Read "<IntegrationPointType>"
            }

            // karla doutorado
            if (this.getModel().getProblemDriver() instanceof XigaParametric) {
              Element oldElm = elm;
              elm = new XigaElement();
              elm.setParametricElm(oldElm);
            }

            // karla doutorado

            if (this.getModel().getProblemDriver() instanceof GFemParametric
                || this.getModel().getProblemDriver() instanceof GFemPhysicallyNonLinear) {
              Element oldElm = elm;
              elm = new GFemElement();
              elm.setParametricElm(oldElm);
            }
            // Larissa
            if (this.getModel().getProblemDriver() instanceof GfemParametricNotNestedIntegration
                || this.getModel().getProblemDriver() instanceof GfemPhysicallyNonLinearNotNestedIntegration) {
              Element oldElm = elm;
              elm = new GFemElement();
              elm.setParametricElm(oldElm);
            }
            if (this.getModel().getProblemDriver() instanceof HpCloudParametric) {
              Element oldElm = elm;
              if (oldElm instanceof HpCloudNodalIntegrationCell) {
                oldElm.setParametricElm(elm);
              } else {
                elm = new HpCloudMfreeCell();
                elm.setParametricElm(oldElm);
              }
            }
            elm.setLabel(elementNode.getAttributeValue(new QName(null, "label")).trim());

            if (elementNode.getAttribute(new QName(null, "info")) != null) {
              elm.setInfo(elementNode.getAttributeValue(new QName(null, "info")).trim());
            }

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
                  if (this.getModel() instanceof HpCloudModel) {
                    elm.addNode(((HpCloudModel) this.getModel()).getMfreeNode(incidenceListIterator.next()));
                  } else if (this.getModel() instanceof MfreeModel) {
                    elm.addNode(((MfreeModel) this.getModel()).getMfreeNode(incidenceListIterator.next()));
                  } else {
                    elm.addNode(model.getNode(incidenceListIterator.next()));
                  }
                }
              } else if (elmId.equals("SubParametricElement.Quadrilateral")) {
                subPar = SubParametricQuadrilateral.createInstance(shapeId);
                subPar.setModel(model);
                subPar.setElement(elm);
                while (stk.hasMoreTokens()) {
                  subPar.addNode(model.getNode(stk.nextToken()));
                }
                subPar.init();
                subPar.generatesNodes();
              } else if (elmId.equals("SubParametricElement.Triangular")) {
                subPar = SubParametricTriangular.createInstance(shapeId);
                subPar.setModel(model);
                subPar.setElement(elm);
                while (stk.hasMoreTokens()) {
                  subPar.addNode(model.getNode(stk.nextToken()));
                }
                subPar.init();
                subPar.generatesNodes();
              } else {
                while (stk.hasMoreTokens()) {
                  if (this.getModel() instanceof HpCloudModel) {
                    elm.addNode(((HpCloudModel) this.getModel()).getMfreeNode(stk.nextToken()));
                  } else if (this.getModel() instanceof MfreeModel) {
                    elm.addNode(((MfreeModel) this.getModel()).getMfreeNode(stk.nextToken()));
                  } else {
                    elm.addNode(model.getNode(stk.nextToken()));
                  }
                }
              }
            } // end a Read "<Incidence ...>"

            // Karla doutorado inicio

            if (this.getModel() instanceof IgaModel && elm instanceof QuadrilateralIga) {
              ((QuadrilateralIga) elm).createWeightElementVector();
            }

            // Karla doutorado fim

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
            } // end a Read "<IntegrationOrder>"

            // Read "<ProblemDriver>"
            xmlElement = elementNode.getFirstChildWithName(new QName(ns, "ProblemDriver"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              ProblemDriver pr = ProblemDriver.createInstance(text);
              elm.setMyProblemDriver(pr);
            } // end of Read "<ProblemDriver>"

            // Read "<ConstitutiveModel>"
            xmlElement = elementNode.getFirstChildWithName(new QName(ns, "ConstitutiveModel"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              String anlModel;
              if (model.getGlobalAnalysisModel() instanceof CompositeReinforcedConcrete) {
                anlModel = ((CompositeReinforcedConcrete) model.getGlobalAnalysisModel()).getParentAnalysisModel()
                    .getLabel();
              } else {
                anlModel = model.getGlobalAnalysisModel().getLabel();
              }

              cm = ConstitutiveModel.createInstance(text, anlModel);
              if (cm instanceof UnifiedConstitutiveModel) {
                if (((UnifiedConstitutiveModel) cm).getFilter() instanceof ElastoPlasticConstitutiveModelFilter) {
                  ((ElastoPlasticConstitutiveModelFilter) ((UnifiedConstitutiveModel) cm).getFilter())
                      .setReturnMappingAlgorithm(returnMappingAlgorithm);
                }
              }
              if (cm != null) {
                model.add(cm);
              } else {
                throw new Exception("Invalid ConstitutiveModel");
              }
              cm = model.getConstitutiveModel(text);
              elm.setConstitutiveModel(cm);
            } // end of Read "<ConstitutiveModel...>"

            // Read "<ElmDegenerations>"
            xmlElement = elementNode.getFirstChildWithName(new QName(ns, "ElmDegenerations"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              elm.addDegeneration(model.getDegeneration(text));
            } // end a Read "<ElmDegenerations>"

            // Read "<AnalysisModel...>"
            xmlElement = elementNode.getFirstChildWithName(new QName(ns, "AnalysisModel"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              if (model.getAnalysisModel(text) == null) {
                model.add(AnalysisModel.createInstance(text));
              }
              elm.setAnalysisModel(model.getAnalysisModel(text));
            } // end of Read "<AnalysisModel...>"

            // Leitura da orientacao dos elementos de mola end a Read "<angle>"
            xmlElement = elementNode.getFirstChildWithName(new QName(ns, "Angle"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              StringTokenizer stk = new StringTokenizer(text, " ");
              double io = Double.parseDouble(stk.nextToken());

              if (((ContactPointPlane) elm.getAnalysisModel()) instanceof ContactPointPlane) {

                ((Bar) elm).setOrientation(io);
                elm.getIncidence().get(1).setAngle(io);
              }

            } // end a Read "<angle>" end of Read "<LayerList...>"
            xmlElement = elementNode.getFirstChildWithName(new QName(ns, "LayerList"));
            if (!(xmlElement == null)) {

              Iterator<OMElement> layerListIter = xmlElement.getChildElements();

              while (layerListIter.hasNext()) {
                OMElement omElement = layerListIter.next();
                // Creating Element
                String attlayer = omElement.getAttributeValue(new QName(null, "class")).trim();
                Layer layer = Layer.createInstance(attlayer);

                layer.setLabel(omElement.getAttributeValue(new QName(null, "label")).trim());

                if (omElement.getAttribute(new QName(null, "info")) != null) {
                  layer.setInfo(omElement.getAttributeValue(new QName(null, "info")).trim());
                }

                // Read "<LayerShape...>"
                OMElement layerElement = omElement.getFirstChildWithName(new QName(ns, "Shape"));
                if (!(layerElement == null)) {

                  text = layerElement.getText().trim();
                  if (model.getShape(text) == null) {
                    shp = Shape.createInstance(text);
                    model.add(shp);
                  }
                  layer.setShape(model.getShape(text));
                } // end of read "<LayerShape...>"

                // Read "<IntegrationOrder>"
                layerElement = omElement.getFirstChildWithName(new QName(ns, "IntegrationOrder"));
                if (!(layerElement == null)) {
                  text = layerElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  int[] io = new int[stk.countTokens()];
                  int i = 0;
                  while (stk.hasMoreTokens()) {
                    io[i] = Integer.parseInt(stk.nextToken());
                    i++;
                  }
                  ((ReinforcedLayer) layer).setIntegrationOrder(io);
                } // end a Read "<IntegrationOrder>"

                // Read "<LayerIncidence...>"
                layerElement = omElement.getFirstChildWithName(new QName(ns, "Incidence"));
                if (!(layerElement == null)) {
                  text = layerElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  while (stk.hasMoreTokens()) {
                    layer.addNode(model.getNode(stk.nextToken()));
                  }
                } // end of read "<LayerIncidence...>"

                // Read "<LayerAnalysisModel...>"
                layerElement = omElement.getFirstChildWithName(new QName(ns, "AnalysisModel"));
                if (!(layerElement == null)) {
                  text = layerElement.getText().trim();
                  if (model.getAnalysisModel(text) == null) {
                    model.add(AnalysisModel.createInstance(text));
                  }
                  layer.setAnalysisModel(model.getAnalysisModel(text));
                } // end of read "<LayerAnalysisModel...>"

                // Read "<LayerConstitutiveModel...>"
                layerElement = omElement.getFirstChildWithName(new QName(ns, "ConstitutiveModel"));
                if (!(layerElement == null)) {
                  text = layerElement.getText().trim();
                  String anlModel = model.getGlobalAnalysisModel().getLabel();
                  cm = ConstitutiveModel.createInstance(text, anlModel);
                  if (cm != null) {
                    if (((UnifiedConstitutiveModel) cm).getFilter() instanceof ElastoPlasticConstitutiveModelFilter) {
                      ((ElastoPlasticConstitutiveModelFilter) ((UnifiedConstitutiveModel) cm).getFilter())
                          .setReturnMappingAlgorithm(returnMappingAlgorithm);
                    }
                    model.add(cm);
                  } else {
                    throw new Exception("Invalid ConstitutiveModel");
                  }
                  cm = model.getConstitutiveModel(text);
                  layer.setConstitutiveModel(cm);
                } // end of read "<LayerConstitutiveModel...>"

                // Read "<BondConstitutiveModel...>"
                layerElement = omElement.getFirstChildWithName(new QName(ns, "BondConstitutiveModel"));
                if (!(layerElement == null)) {
                  text = layerElement.getText().trim();
                  String anlModel = model.getGlobalAnalysisModel().getLabel();
                  cm = ConstitutiveModel.createInstance(text, anlModel);
                  if (cm != null) {
                    model.add(cm);
                  } else {
                    throw new Exception("Invalid ConstitutiveModel");
                  }
                  cm = model.getConstitutiveModel(text);
                  ((ReinforcedLayer) layer).setBondConstitutiveModel(cm);
                } // end of read "<LayerConstitutiveModel...>"

                // Read "<LayerDegenerations>"
                layerElement = omElement.getFirstChildWithName(new QName(ns, "LayerDegenerations"));
                if (!(layerElement == null)) {
                  text = layerElement.getText().trim();
                  layer.addDegeneration(model.getDegeneration(text));
                } // end a Read "<LayerDegenerations>"

                // Read "<BondDegenerations>"
                layerElement = omElement.getFirstChildWithName(new QName(ns, "BondDegenerations"));
                if (!(layerElement == null)) {
                  text = layerElement.getText().trim();
                  ((ReinforcedLayer) layer).addBondDegeneration(model.getDegeneration(text));
                } // end a Read "<BondDegenerations>"

                // Read "<LayerAnalysisModel...>"
                layerElement = omElement.getFirstChildWithName(new QName(ns, "BondAnalysisModel"));
                if (!(layerElement == null)) {
                  text = layerElement.getText().trim();
                  if (model.getAnalysisModel(text) == null) {
                    model.add(AnalysisModel.createInstance(text));
                  }
                  ((ReinforcedLayer) layer).setBondAnalysisModel(model.getAnalysisModel(text));
                } // end of read "<LayerAnalysisModel...>"

                ((ReinforcedElement) elm).addLayer(layer);

              }
            }
            // end of read "<LayerList...>"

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
            } // end of Read "<ValuesInterpolationFrom ...>"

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
            } // end of Read "<BoundaryInformation ...>"

            // Read "<GlobalElement ...>"
            xmlElement = elementNode.getFirstChildWithName(new QName(ns, "GlobalElement"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              elm.setElementValues("GLOBAL_ELEMENT", text);
              String elmLabel = (String) xmlElement.getText().trim();
              elm.setElementValues("GLOBAL_ELEMENT_LABEL", elmLabel);
            } // end of Read "<GlobalElement ...>"

            // Read <ElementNodeValues>
            xmlElement = elementNode.getFirstChildWithName(new QName(ns, "ElementNodeValues"));
            if (!(xmlElement == null)) {
              Iterator<OMElement> elmNodeValIter = xmlElement.getChildElements();
              while (elmNodeValIter.hasNext()) {
                OMElement elmNodeVal = elmNodeValIter.next();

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
              Iterator<OMElement> elmNodeValIter = xmlElement.getChildElements();
              while (elmNodeValIter.hasNext()) {
                OMElement elmNodeVal = elmNodeValIter.next();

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

            if ((model instanceof MfreeModel || model instanceof HpCloudModel)
                && (elm instanceof QuadrilateralCell || elm instanceof HexahedralCell || elm instanceof TriangularCell
                    || elm instanceof NodalIntegrationCell || elm instanceof HpCloudMfreeCell
                    || elm instanceof HpCloudNodalIntegrationCell || elm instanceof HpCloudHexahedralCell)) {

              if (model instanceof HpCloudModel) {
                Element paramElement = elm.getParametricElm();
                ((HpCloudModel) model).addMfreeElement(elm);
                // ((HpCloudModel) model).addGeneralCell(elm);
                if (paramElement instanceof HpQuadrilateralCell) {
                  ((HpQuadrilateralCell) paramElement).setCrackTreatment(((HpCloudModel) this.model).getMfCrack());
                  ((HpQuadrilateralCell) paramElement).setParametricElm(elm);
                }

              } else if (model instanceof MfreeModel) {

                ((MfreeModel) model).addMfreeElement(elm);
                if (elm instanceof QuadrilateralCell) {
                  ((QuadrilateralCell) elm).setCrackTreatment(((MfreeModel) this.model).getMfCrack());
                }
              }
            } else {
              model.add(elm);
            }
          } // end of each Element
        } // end of while (ElementListIter.hasNext())
      } // end of ElementListElement

      // Karla doutorado inicio

      if (model instanceof IgaModel) {

        for (int i = 0; i < model.getElementsList().size(); i++)

        {
          if (model.getElementsList().get(i) instanceof QuadrilateralIga) {
            IMatrix cE = new IMatrix();
            cE = ((IgaModel) model).getcEs().get(i);

            ((QuadrilateralIga) ((IgaModel) model).getElementsList().get(i)).setcE(cE);

          }

        }
      }

      // Karla doutorado final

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
    Node node;

    Element elm;

    FemLoading load;

    LoadCombination loadComb;

    ScalarFunction scalarFunction;

    LoadCase loadCas;

    PointLoad ptLoad;

    ElementLoad elmLoad;

    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      String text;

      OMElement xmlElement;

      // ***TAGS FOR LOADING DATA INPUT***
      // Read "<LoadingList ...>"
      OMElement loadingListElement = root.getFirstChildWithName(new QName(ns, "LoadingList"));
      if (!(loadingListElement == null)) {
        Iterator<OMElement> loadingListIter = loadingListElement.getChildElements();
        while (loadingListIter.hasNext()) {
          OMElement loadingNode = loadingListIter.next();
          // read each Loading
          if (!(loadingNode == null) && (loadingNode.getLocalName().trim().equals("Loading"))) {
            load = new FemLoading();
            load.setLabel(loadingNode.getAttributeValue(new QName(null, "label")).trim());
            // read all Loads
            Iterator<OMElement> loadIter = loadingNode.getChildElements();
            while (loadIter.hasNext()) {
              // Read each "<NodeLoad ...>"
              xmlElement = loadIter.next();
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

              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("LineLoad"))) {
                String boundaryElem = "";
                text = xmlElement.getText().trim();
                int io = 0;
                elm = null;
                if (model instanceof HpCloudModel && !(model.getConstraintImpositionMethod().equals(""))) {
                  boundaryElem = xmlElement.getAttributeValue(new QName(null, "elm")).trim();
                  if (!(xmlElement.getAttributeValue(new QName(null, "intOrder")) == null)) {
                    io = Integer.parseInt(xmlElement.getAttributeValue(new QName(null, "intOrder")).trim());
                  }
                } else if (model instanceof MfreeModel && !(model.getConstraintImpositionMethod().equals(""))) {
                  boundaryElem = xmlElement.getAttributeValue(new QName(null, "elm")).trim();
                  if (!(xmlElement.getAttributeValue(new QName(null, "intOrder")) == null)) {
                    io = Integer.parseInt(xmlElement.getAttributeValue(new QName(null, "intOrder")).trim());
                  }
                } else {
                  elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
                }

                // Karla doutorado

                if (model instanceof IgaModel) {
                  elmLoad = new ElementLineLoadIga();

                } else {

                  elmLoad = new ElementLineLoad();
                }

                // Kala doutorado final

                Iterator<OMElement> elmLoadIter = xmlElement.getChildElements();
                while (elmLoadIter.hasNext()) {
                  OMElement xmlElement2 = elmLoadIter.next();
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

                // Karla doutorado

                if (model instanceof IgaModel) {

                  if (!(xmlElement.getAttributeValue(new QName(null, "poly")) == null)) {
                    io = Integer.parseInt(xmlElement.getAttributeValue(new QName(null, "poly")).trim());
                    ((IgaShape) elmLoad.getShape()).setPoly(io);

                  }
                  if (!(xmlElement.getAttributeValue(new QName(null, "dir")) == null)) {
                    io = Integer.parseInt(xmlElement.getAttributeValue(new QName(null, "dir")).trim());
                    ((ElementLineLoadIga) elmLoad).setDir(io);

                  }
                }
                // Karla doutorado final

                if (model instanceof HpCloudModel && !(model.getConstraintImpositionMethod().equals(""))) {
                  elm = ((HpCloudModel) this.model).addMfreeBoundaryElement(elmLoad.toElementValue(), boundaryElem,
                      false, io);
                  Element oldElm = elm;
                  elm.setParametricElm(oldElm);
                  // Element oldElm = elm;
                  // elm = new HpCloudMfreeCell();
                  // elm.setParametricElm(oldElm);
                } else if (model instanceof MfreeModel && !(model.getConstraintImpositionMethod().equals(""))) {
                  elm = ((MfreeModel) this.model).addMfreeBoundaryElement(elmLoad.toElementValue(), boundaryElem, false,
                      io, null);
                }
                load.addLineLoad(elm, elmLoad);
              } // end of Read each "<LineLoad ...>"

              // Read each "<AreaLoad ...>"
              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("AreaLoad"))) {
                text = xmlElement.getText().trim();
                elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
                elmLoad = new ElementAreaLoad();
                Iterator<OMElement> elmLoadIter = xmlElement.getChildElements();
                while (elmLoadIter.hasNext()) {
                  OMElement xmlElement2 = elmLoadIter.next();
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
                Iterator<OMElement> elmLoadIter = xmlElement.getChildElements();
                while (elmLoadIter.hasNext()) {
                  OMElement xmlElement2 = elmLoadIter.next();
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
              } // end of Read each "<VolumeLoad ...>"

              // Read each "<LineInitialInternalVariableLoad ...>"
              if (!(xmlElement == null)
                  && (xmlElement.getLocalName().trim().equals("LineInitialInternalVariableLoad"))) {
                text = xmlElement.getText().trim();
                elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
                elmLoad = new ElementLineInitialStrainLoad();
                Iterator<OMElement> elmLoadIter = xmlElement.getChildElements();
                while (elmLoadIter.hasNext()) {
                  OMElement xmlElement2 = elmLoadIter.next();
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
                load.addLineIniIntVarLoad(elm, elmLoad);
              } // end of Read each "<LineInitialInternalVariableLoad ...>"

              // Read each "<AreaInitialInternalVariableLoad ...>"
              if (!(xmlElement == null)
                  && (xmlElement.getLocalName().trim().equals("AreaInitialInternalVariableLoad"))) {
                text = xmlElement.getText().trim();
                elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
                elmLoad = new ElementAreaInitialStrainLoad();
                Iterator<OMElement> elmLoadIter = xmlElement.getChildElements();
                while (elmLoadIter.hasNext()) {
                  OMElement xmlElement2 = elmLoadIter.next();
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
                load.addAreaIniIntVarLoad(elm, elmLoad);
              } // end of Read each "<AreaInitialInternalVariableLoad ...>"

              // Read each "<VolumeInitialInternalVariableLoad ...>"
              if (!(xmlElement == null)
                  && (xmlElement.getLocalName().trim().equals("VolumeInitialInternalVariableLoad"))) {
                text = xmlElement.getText().trim();
                elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
                elmLoad = new ElementVolumeInitialStrainLoad();
                Iterator<OMElement> elmLoadIter = xmlElement.getChildElements();
                while (elmLoadIter.hasNext()) {
                  OMElement xmlElement2 = elmLoadIter.next();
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
                load.addVolumeIniIntVarLoad(elm, elmLoad);
              } // end of Read each "<AreaInitialInternalVariableLoad ...>"

              // Read each "<LineTemperatureVariationLoad ...>"
              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("LineTemperatureVariationLoad"))) {
                text = xmlElement.getText().trim();
                elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
                elmLoad = new ElementLineTemperatureVariationLoad();
                Iterator<OMElement> elmLoadIter = xmlElement.getChildElements();
                while (elmLoadIter.hasNext()) {
                  OMElement xmlElement2 = elmLoadIter.next();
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
                load.addLineTempVarLoad(elm, elmLoad);
              } // end of Read each "<LineTemperatureVariationLoad ...>"

              // Read each "<AreaTemperatureVariationLoad ...>"
              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("AreaTemperatureVariationLoad"))) {
                text = xmlElement.getText().trim();
                elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
                elmLoad = new ElementAreaTemperatureVariationLoad();
                Iterator<OMElement> elmLoadIter = xmlElement.getChildElements();
                while (elmLoadIter.hasNext()) {
                  OMElement xmlElement2 = elmLoadIter.next();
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
                load.addAreaTempVarLoad(elm, elmLoad);
              } // end of Read each "<AreaTemperatureVariationLoad ...>"

              // Read each "<VolumeTemperatureVariationLoad ...>"
              if (!(xmlElement == null)
                  && (xmlElement.getLocalName().trim().equals("VolumeTemperatureVariationLoad"))) {
                text = xmlElement.getText().trim();
                elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
                elmLoad = new ElementVolumeTemperatureVariationLoad();
                Iterator<OMElement> elmLoadIter = xmlElement.getChildElements();
                while (elmLoadIter.hasNext()) {
                  OMElement xmlElement2 = elmLoadIter.next();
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
                load.addVolumeTempVarLoad(elm, elmLoad);
              } // end of Read each "<VolumeTemperatureVariationLoad ...>"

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
        Iterator<OMElement> scalarFunctionsIter = scalarFunctionsElement.getChildElements();
        while (scalarFunctionsIter.hasNext()) {
          OMElement scalarFunctionNode = scalarFunctionsIter.next();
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
        Iterator<OMElement> loadCombinationIter = loadCombinationsElement.getChildElements();
        while (loadCombinationIter.hasNext()) {
          OMElement loadCombinationNode = loadCombinationIter.next();
          // read each LoadCombination
          if (!(loadCombinationNode == null) && (loadCombinationNode.getLocalName().trim().equals("LoadCombination"))) {
            loadCas = null;
            loadComb = new LoadCombination();
            loadComb.setLabel(loadCombinationNode.getAttributeValue(new QName(null, "label")).trim());
            // read all LoadCases
            Iterator<OMElement> loadCaseIter = loadCombinationNode.getChildElements();
            while (loadCaseIter.hasNext()) {
              // Read each "<LoadCase ...>"
              xmlElement = loadCaseIter.next();
              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("LoadCase"))) {
                text = xmlElement.getText().trim();
                loadCas = new LoadCase();
                loadCas.setLabel(xmlElement.getAttributeValue(new QName(null, "loading")).trim());
                loadCas.setIsIncremental(
                    Boolean.parseBoolean(xmlElement.getAttributeValue(new QName(null, "inc")).trim()));
                loadCas.setScalarFunction(
                    model.getScalarFunction(xmlElement.getAttributeValue(new QName(null, "scalarFunction")).trim()));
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
  public void fillInfluenceLineLoadingsFromFile(String fileName) throws Exception {
    int cont = 1;
    double nx = ((InfluenceLine) solution).getIncrement();
    if (nx > 1.0) {
      nx = 1.0;
    }
    for (int i = 0; i < ((InfluenceLine) solution).getLoadingPath().length; i++) {
      String barLabel = ((InfluenceLine) solution).getLoadingPath()[i];
      FrameElement e = (FrameElement) model.getElement(barLabel);

      double length = e.getLength();
      double dx = length * nx;
      int nInc = (int) (length / dx);

      double[] sections = null;
      if (((InfluenceLine) solution).getSectionsMap().containsKey(barLabel)) {
        sections = ((InfluenceLine) solution).getSectionsMap().get(barLabel);
      }

      int secCont = 0;
      for (int j = 0; j <= nInc; j++) {
        PointLoad pL;
        double x = (j) * dx;
        double y = 0.0;
        double z = 0.0;

        if (sections != null) {
          while (secCont < sections.length && x >= sections[secCont]) {
            pL = new PointLoad();
            pL.setCoord(new IPoint3d(sections[secCont] - length / 1000.0, y, z));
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
            pL.setCoord(new IPoint3d(sections[secCont] + length / 1000.0, y, z));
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

    ScalarFunction scalarFunction = new ConstantFunction();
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

  /**
   * addMovingLoading.
   * 
   * @param e    Element which belongs to loading path.
   * @param pL   loading coordinates.
   * @param cont inner cont.
   * @return a fem loading case.
   */
  private FemLoading addMovingLoading(Element e, PointLoad pL, int cont) {
    FemLoading load = new FemLoading();
    load.setLabel("loading-" + cont);

    AnalysisModel anlModel = this.model.getGlobalAnalysisModel();
    DoublePointValues dpv = new DoublePointValues();
    if (anlModel instanceof PlaneFrame) {
      dpv.addPointValue(0.0);
      dpv.addPointValue(-1.0);
      dpv.addPointValue(0.0);
    } else if (anlModel instanceof Beam) {
      dpv.addPointValue(-1.0);
      dpv.addPointValue(0.0);
    } else if (anlModel instanceof PlaneTruss) {
      dpv.addPointValue(0.0);
      dpv.addPointValue(-1.0);
    } else if (anlModel instanceof Grid) {
      dpv.addPointValue(-1.0);
      dpv.addPointValue(0.0);
      dpv.addPointValue(0.0);
    } else if (anlModel instanceof SpaceTruss) {
      dpv.addPointValue(0.0);
      dpv.addPointValue(-1.0);
      dpv.addPointValue(0.0);
    } else if (anlModel instanceof SpaceFrame) {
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
    Node node;

    Element elm;

    FemValues restraint;

    ValueCombination restraintComb;

    // ScalarFunction scalarFunction;

    ValueCase restraintCas;

    PointValue ptRestraint;

    ElementValue elmRestraint;

    Element cell;

    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      String text;

      OMElement xmlElement;

      // ***TAGS FOR RESTRAINTs DATA INPUT***
      // Read "<RestraintsList ...>"
      OMElement restraintsListElement = root.getFirstChildWithName(new QName(ns, "RestraintsList"));
      if (!(restraintsListElement == null)) {
        Iterator<OMElement> restraintsListIter = restraintsListElement.getChildElements();
        while (restraintsListIter.hasNext()) {
          OMElement restraintsNode = restraintsListIter.next();
          // read each Restraints
          if (!(restraintsNode == null) && (restraintsNode.getLocalName().trim().equals("GeneralRestraints"))) {
            restraint = new FemValues();
            restraint.setLabel(restraintsNode.getAttributeValue(new QName(null, "label")).trim());
            // read all Restraints
            Iterator<OMElement> restraintIter = restraintsNode.getChildElements();
            while (restraintIter.hasNext()) {
              // Read each "<NodeRestraint ...>"
              xmlElement = restraintIter.next();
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
              if (!(xmlElement == null)
                  && (xmlElement.getLocalName().trim().equals("InitialEquivalentNodalRestraint"))) {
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
                String restElem = "";
                text = xmlElement.getText().trim();
                int io = 0;
                elm = null;
                cell = null;
                if (model instanceof MfreeModel) {
                  restElem = xmlElement.getAttributeValue(new QName(null, "elm")).trim();
                  if (!(xmlElement.getAttributeValue(new QName(null, "intOrder")) == null)) {
                    io = Integer.parseInt(xmlElement.getAttributeValue(new QName(null, "intOrder")).trim());
                    // read the cell's label attached to this retrainst line
                    if (!(xmlElement.getAttributeValue(new QName(null, "cell")) == null)) {
                      String t = xmlElement.getAttributeValue(new QName(null, "cell")).trim().toString();
                      cell = ((MfreeModel) model).getMfreeElement(t);
                    }
                  }
                } else {
                  elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
                }

                // Karla doutorado

                if (model instanceof IgaModel) {
                  elmRestraint = new ElementLineValueIga();

                } else {

                  elmRestraint = new ElementLineValue();
                }

                // Kala doutorado final

                // elmRestraint = new ElementLineValue();
                Iterator<OMElement> elmLoadIter = xmlElement.getChildElements();
                while (elmLoadIter.hasNext()) {
                  OMElement xmlElement2 = elmLoadIter.next();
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
                    OMElement restraintNature = xmlElement2.getFirstChildWithName(new QName(ns, "Nature"));
                    if (!(restraintNature == null)) {
                      text = restraintNature.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      BooleanPointValues bpv = new BooleanPointValues();
                      int cont = stk.countTokens();
                      for (int i = 0; i < cont; i++) {
                        bpv.addPointValue(Boolean.parseBoolean(stk.nextToken()));
                      }
                      ptRestraint.setNature(bpv);
                    }
                    elmRestraint.add(ptRestraint);
                  }
                }
                elmRestraint.initShape();

                if (this.model instanceof HpCloudModel) {
                  elm = ((HpCloudModel) this.model).addMfreeBoundaryElement(elmRestraint, restElem, true, io);
                  Element odlElm = elm;
                  elm.setParametricElm(odlElm);
                } else if (this.model instanceof MfreeModel) {
                  elm = ((MfreeModel) this.model).addMfreeBoundaryElement(elmRestraint, restElem, true, io, cell);
                }
                restraint.addLineValue(elm, elmRestraint);
              } // end of Read each "<LineRestraint ...>"

              // Read each "<AreaRestraint ...>"
              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("AreaRestraint"))) {
                text = xmlElement.getText().trim();
                elm = model.getElement(xmlElement.getAttributeValue(new QName(null, "elm")).trim());
                elmRestraint = new ElementAreaValue();
                Iterator<OMElement> elmLoadIter = xmlElement.getChildElements();
                while (elmLoadIter.hasNext()) {
                  OMElement xmlElement2 = elmLoadIter.next();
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
                Iterator<OMElement> elmLoadIter = xmlElement.getChildElements();
                while (elmLoadIter.hasNext()) {
                  OMElement xmlElement2 = elmLoadIter.next();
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
            if (model instanceof GFemModel) {
              ((GFemModel) model).add(restraint);
            }
            if (model instanceof MfreeModel) {
              ((MfreeModel) model).add(restraint);
            }

            // Karla doutorado inicio
            if (model instanceof IgaModel) {
              ((IgaModel) model).add(restraint);
            }

            // Karla doutorado fim
          } // end of each Restraint
        } // end of while (LoadingListIter.hasNext())
      } // end of RestraintsListElement

      // Read "<RestraintCombinations ...>"
      OMElement restraintCombinationsElement = root.getFirstChildWithName(new QName(ns, "RestraintCombinations"));
      if (!(restraintCombinationsElement == null)) {
        Iterator<OMElement> restraintCombinationIter = restraintCombinationsElement.getChildElements();
        while (restraintCombinationIter.hasNext()) {
          OMElement restraintCombinationNode = restraintCombinationIter.next();
          // read each RestraintCombination
          if (!(restraintCombinationNode == null)
              && (restraintCombinationNode.getLocalName().trim().equals("RestraintCombination"))) {
            restraintCas = null;
            restraintComb = new ValueCombination();
            restraintComb.setLabel(restraintCombinationNode.getAttributeValue(new QName(null, "label")).trim());
            // read all RestraintCases
            Iterator<OMElement> restraintCaseIter = restraintCombinationNode.getChildElements();
            while (restraintCaseIter.hasNext()) {
              // Read each "<RestraintCase ...>"
              xmlElement = restraintCaseIter.next();
              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("RestraintCase"))) {
                text = xmlElement.getText().trim();
                restraintCas = new ValueCase();
                restraintCas.setLabel(xmlElement.getAttributeValue(new QName(null, "restraints")).trim());
                restraintCas.setIsIncremental(
                    Boolean.parseBoolean(xmlElement.getAttributeValue(new QName(null, "inc")).trim()));
                restraintCas.setScalarFunction(
                    model.getScalarFunction(xmlElement.getAttributeValue(new QName(null, "scalarFunction")).trim()));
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
    GeometryDescription geoDescription;

    try {
      OMElement root = readXmlFile(fileName);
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
    PiecewiseLinear geoEntityLinear;
    Vertice geoEntityVertex;

    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      String text;

      // ***TAGS FOR MODEL DATA INPUT***

      // Read "<Model ...>"
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      OMElement xmlElement;

      // Read "<GeometryEntityList ...>"
      OMElement geoEntityList = modelElement.getFirstChildWithName(new QName(ns, "GeometryEntityList"));
      if (!(geoEntityList == null)) {
        Iterator<OMElement> geoEntityListIter = geoEntityList.getChildElements();
        while (geoEntityListIter.hasNext()) {
          OMElement geoEntity = geoEntityListIter.next();
          if (!(geoEntity == null) && (geoEntity.getLocalName().trim().equals("GeometryEntity"))) {
            Iterator<OMElement> geometryEntityListIter = geoEntity.getChildElements();
            while (geometryEntityListIter.hasNext()) {
              OMElement geometryEntity = geometryEntityListIter.next();
              if (!(geometryEntity == null) && (geometryEntity.getLocalName().trim().equals("Vertex"))) {
                if (geometryEntity.getAttributeValue(new QName(null, "class")).trim().equals("GeometryEntity.Vertex")
                    || geometryEntity.getAttributeValue(new QName(null, "class")).trim().equals("Vertex")) {
                  geoEntityVertex = new Vertice();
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
              OMElement geometryEntity = geometryEntityListIter.next();
              if (!(geometryEntity == null) && (geometryEntity.getLocalName().trim().equals("PiecewiseLinear"))) {
                if (geometryEntity.getAttributeValue(new QName(null, "class")).trim()
                    .equals("GeometryEntity.PiecewiseLinear")
                    || geometryEntity.getAttributeValue(new QName(null, "class")).trim().equals("PiecewiseLinear")) {
                  geoEntityLinear = new PiecewiseLinear();
                  geoEntityLinear.setLabel(geometryEntity.getAttributeValue(new QName(null, "label")).trim());
                  xmlElement = geometryEntity.getFirstChildWithName(new QName(ns, "Vertices"));
                  if (!(xmlElement == null)) {
                    text = xmlElement.getText().trim();
                    StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                    while (stk.hasMoreTokens()) {
                      geoEntityLinear.setVertex((Vertice) ((XFemModel) model).getGeoEntity(stk.nextToken()));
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
    EnrichmentFunction enrFunction;

    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      String text;

      // ***TAGS FOR MODEL DATA INPUT***

      // Read "<Model ...>"
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      OMElement xmlElement;

      // Read "<EnrichmentFunction ...>"
      OMElement enrichFunctionList = modelElement.getFirstChildWithName(new QName(ns, "EnrichmentFunctionList"));
      if (!(enrichFunctionList == null)) {
        Iterator<OMElement> enrichFunctionListIter = enrichFunctionList.getChildElements();
        while (enrichFunctionListIter.hasNext()) {
          OMElement enrichFunction = enrichFunctionListIter.next();
          if (!(enrichFunction == null) && (enrichFunction.getLocalName().trim().equals("EnrichmentFunction"))) {
            enrFunction = null;
            if (enrichFunction.getAttributeValue(new QName(null, "class")).trim()
                .equals("EnrichmentFunction.DiscontinuousFunction")
                || enrichFunction.getAttributeValue(new QName(null, "class")).trim().equals("DiscontinuousFunction")) {
              enrFunction = new DiscontinuousFunction();
              enrFunction.setLabel(enrichFunction.getAttributeValue(new QName(null, "label")).trim());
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
    EnrichmentItem enrItem;
    ConstitutiveModel nonLinearConstModel;

    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      String text;

      // ***TAGS FOR MODEL DATA INPUT***

      // Read "<Model ...>"
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      OMElement xmlElement;

      // Read "<EnrichmentFunction ...>"
      OMElement enrichItemList = modelElement.getFirstChildWithName(new QName(ns, "EnrichmentItemList"));
      if (!(enrichItemList == null)) {
        Iterator<OMElement> enrichItemListIter = enrichItemList.getChildElements();
        while (enrichItemListIter.hasNext()) {
          OMElement enrichItem = enrichItemListIter.next();
          if (!(enrichItem == null) && (enrichItem.getLocalName().trim().equals("EnrichmentItem"))) {
            enrItem = null;
            Iterator<OMElement> enrichmentItemIter = enrichItem.getChildElements();
            while (enrichmentItemIter.hasNext()) {
              OMElement enrichmentItem = enrichmentItemIter.next();
              if (enrichmentItem.getAttributeValue(new QName(null, "class")).trim().equals("EnrichmentItem.CrackTip")
                  || enrichmentItem.getAttributeValue(new QName(null, "class")).trim().equals("CrackTip")) {
                enrItem = new CrackTip();
                enrItem.setLabel(enrichmentItem.getAttributeValue(new QName(null, "label")).trim());
                xmlElement = enrichmentItem.getFirstChildWithName(new QName(ns, "GEVertex"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  enrItem.setMyGeometry(((XFemModel) model).getGeoEntity(text));
                }
                xmlElement = enrichmentItem.getFirstChildWithName(new QName(ns, "CTEnrichFns"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  while (stk.hasMoreTokens()) {
                    enrItem.setMyEnrichFn(((XFemModel) model).getEnrichmentFunctionLabel(stk.nextToken()));
                  }
                }
              } else if (enrichmentItem.getAttributeValue(new QName(null, "class")).trim()
                  .equals("EnrichmentItem.CrackInterior")
                  || enrichmentItem.getAttributeValue(new QName(null, "class")).trim().equals("CrackInterior")) {
                enrItem = new CrackInterior();
                enrItem.setLabel(enrichmentItem.getAttributeValue(new QName(null, "label")).trim());
                xmlElement = enrichmentItem.getFirstChildWithName(new QName(ns, "GELinear"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  enrItem.setMyGeometry(((XFemModel) model).getGeoEntity(text));
                }
                xmlElement = enrichmentItem.getFirstChildWithName(new QName(ns, "Tips"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  while (stk.hasMoreTokens()) {
                    ((CrackInterior) enrItem)
                        .setMyTips((CrackTip) ((XFemModel) model).getEnrichmentItem(stk.nextToken()));
                  }
                }
                xmlElement = enrichmentItem.getFirstChildWithName(new QName(ns, "InteractedElm"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  ((CrackInterior) enrItem).setInteractedElements((XfemElement) ((XFemModel) model).getElement(text));
                }
                xmlElement = enrichmentItem.getFirstChildWithName(new QName(ns, "CIEnrichFns"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  while (stk.hasMoreTokens()) {
                    enrItem.setMyEnrichFn(((XFemModel) model).getEnrichmentFunctionLabel(stk.nextToken()));
                  }
                }
                xmlElement = enrichmentItem.getFirstChildWithName(new QName(ns, "ConstModel"));
                if (!(xmlElement == null)) {
                  if (xmlElement.getAttributeValue(new QName(null, "class")).trim()
                      .equals("CrackingConstModel.CohesiveCrackConstModel")
                      || xmlElement.getAttributeValue(new QName(null, "class")).trim()
                          .equals("CohesiveCrackConstModel")) {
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
   * This method fills the Voronoi Cell Post Processor Type.
   * 
   * @param fileName the with data.
   * @throws Exception The exception.
   */
  public void fillVoronoiCellPostProcessorFromFile(String fileName) throws Exception {
    String str = "";
    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();

      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

      OMElement xmlElement = modelElement.getFirstChildWithName(new QName(ns, "VoronoiCellPostProcessor"));
      if (!(xmlElement == null)) {
        str = xmlElement.getText().trim();
        ((MfreeModel) model).setVoronoiPostProcessor(Boolean.parseBoolean(str));
      }
    } catch (Exception e) {
      System.out.println("Error fill Voronoi Cell Post Processor From File!");
      System.out.println(e.getLocalizedMessage());
      throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
    }
  }

  /**
   * This method fills the Integration Scheme.
   * 
   * @param fileName the with data.
   * @throws Exception The exception.
   */
  public void fillIntegrationSchemeFromFile(String fileName) throws Exception {
    String integrationScheme = "";
    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();

      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

      OMElement xmlElement = modelElement.getFirstChildWithName(new QName(ns, "IntegrationScheme"));
      if (!(xmlElement == null)) {
        integrationScheme = xmlElement.getText().trim();
        ((MfreeModel) model).setIntegrationScheme(integrationScheme);
      }
    } catch (Exception e) {
      System.out.println("Error fill Integration Schemy!");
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
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      String text;

      // Read "<Model ...>"
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

      // Read "<PenaltyParameter ...>"
      OMElement xmlElement = modelElement.getFirstChildWithName(new QName(ns, "PenaltyParameter"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        penaltyParameter = Double.parseDouble(text);
        if (model instanceof GFemModel) {
          ((GFemModel) model).setPenaltyParameter(penaltyParameter);
        }
        if (model instanceof MfreeModel) {
          ((MfreeModel) model).setPenaltyParameter(penaltyParameter);
        }

        // Karla doutorado
        if (model instanceof IgaModel) {
          ((IgaModel) model).setPenaltyParameter(penaltyParameter);
        }
        // Karla doutorado fim

      }
    } catch (Exception e) {
      System.out.println("Error fill Penalty Parameter!");
      System.out.println(e.getLocalizedMessage());
      throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
    }
  }

  /**
   * This method fill the kappa parameter for cauchy.
   * 
   * @param fileName the with data.
   * @throws Exception The exception.
   */
  public void fillKappaCauchyFromFile(String fileName) throws Exception {
    double kappa;
    try {
      OMElement root = readXmlFile(fileName);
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
  @SuppressWarnings("unchecked")
  public void fillEnrichmentListFromFile(String fileName) throws Exception {
    EnrichmentType enrich;
    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      String text;

      // Read "<Model ...>"
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      OMElement xmlElement;

      // Read "<EnrichmentType ...>"
      OMElement enrichListElement = modelElement.getFirstChildWithName(new QName(ns, "EnrichmentList"));
      if (!(enrichListElement == null)) {
        Iterator<OMElement> enrichListIter = enrichListElement.getChildElements();
        while (enrichListIter.hasNext()) {
          OMElement enrichNode = enrichListIter.next();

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

              // karla doutorado

              if (model instanceof XigaModel) {

                xmlElement = enrichNode.getFirstChildWithName(new QName(ns, "NodesEnriched"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  ArrayList<Node> enrichNodes = new ArrayList<Node>();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    Node nodeAux = new Node();

                    enrichNodes.add(model.getNode(stk.nextToken()));
                  }
                  enrich.setNodesEnriched(enrichNodes);

                }

              }

              // karla doutorado

            }
            // ---------------------------------------------------------
            if (enrichNode.getAttributeValue(new QName(null, "class")).trim().equals("StablePolynomialEnrichment")) {
              enrich = new StablePolynomialEnrichment();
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
            if (enrichNode.getAttributeValue(new QName(null, "class")).trim().equals("StableCrackEnrichmentModeI")) {
              enrich = new StableCrackEnrichmentMode1();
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
                ((StableCrackEnrichmentMode1) enrich).setInitialPoint(initialPointCoordinates);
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
                ((StableCrackEnrichmentMode1) enrich).setLambda(q.get(0));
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
                ((StableCrackEnrichmentMode1) enrich).setQ(q.get(0));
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
                ((StableCrackEnrichmentMode1) enrich).setTheta0(theta.get(0));
              }
            }
            // ---------------------------------------------------------
            if (enrichNode.getAttributeValue(new QName(null, "class")).trim().equals("CrackEnrichmentModeI")) {
              enrich = new CrackEnrichmentMode1();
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
                ((CrackEnrichmentMode1) enrich).setInitialPoint(initialPointCoordinates);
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
                ((CrackEnrichmentMode1) enrich).setLambda(q.get(0));
                this.lambda = q.get(0);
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
                ((CrackEnrichmentMode1) enrich).setQ(q.get(0));
                this.qCrack = q.get(0);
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
                ((CrackEnrichmentMode1) enrich).setTheta0(theta.get(0));
                this.theta0 = theta.get(0);
              }

              // karla doutorado

              if (model instanceof XigaModel) {

                xmlElement = enrichNode.getFirstChildWithName(new QName(ns, "NodesEnriched"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  ArrayList<Node> enrichNodes = new ArrayList<Node>();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    Node nodeAux = new Node();

                    enrichNodes.add(model.getNode(stk.nextToken()));
                  }
                  enrich.setNodesEnriched(enrichNodes);

                }

              }

              // karla doutorado

            }
            if (enrichNode.getAttributeValue(new QName(null, "class")).trim().equals("CrackEnrichmentModeII")) {
              enrich = new CrackEnrichmentMode2();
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
                ((CrackEnrichmentMode2) enrich).setInitialPoint(initialPointCoordinates);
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
                ((CrackEnrichmentMode2) enrich).setLambda(q.get(0));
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
                ((CrackEnrichmentMode2) enrich).setQ(q.get(0));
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
                ((CrackEnrichmentMode2) enrich).setTheta0(theta.get(0));
              }

              // karla doutorado

              if (model instanceof XigaModel) {

                xmlElement = enrichNode.getFirstChildWithName(new QName(ns, "NodesEnriched"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  ArrayList<Node> enrichNodes = new ArrayList<Node>();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    Node nodeAux = new Node();

                    enrichNodes.add(model.getNode(stk.nextToken()));
                  }
                  enrich.setNodesEnriched(enrichNodes);

                }

              }

              // karla doutorado

            }
            if (enrichNode.getAttributeValue(new QName(null, "class")).trim().equals("StableCrackEnrichmentModeII")) {
              enrich = new StableCrackEnrichmentMode2();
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
                ((StableCrackEnrichmentMode2) enrich).setInitialPoint(initialPointCoordinates);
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
                ((StableCrackEnrichmentMode2) enrich).setLambda(q.get(0));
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
                ((StableCrackEnrichmentMode2) enrich).setQ(q.get(0));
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
                ((StableCrackEnrichmentMode2) enrich).setTheta0(theta.get(0));
              }
            }

            // Karla doutorado

            if (enrichNode.getAttributeValue(new QName(null, "class")).trim().equals("SignEnrichment")) {
              enrich = new SignEnrichment();
              enrich.setLabel(enrichNode.getAttributeValue(new QName(null, "label")).trim());
              xmlElement = enrichNode.getFirstChildWithName(new QName(ns, "Normal"));
              IVector normal = new IVector(3);
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();

                // ArrayList<Double> normal = new ArrayList<Double>();
                StringTokenizer stk = new StringTokenizer(text, " ");
                int cont = stk.countTokens();
                for (int i = 0; i < cont; i++) {
                  normal.setElement(i, Double.parseDouble(stk.nextToken()));
                  // normal.add(Double.parseDouble(stk.nextToken()));
                }
                // ((SignEnrichment3D)
                // enrich).setInitialPoint(initialPointCoordinates);
              }

              // xmlElement = enrichNode.getFirstChildWithName(new QName(ns,
              // "VerticesList"));

              // String raiz = "Enrichment";
              IPoint3d coord;
              ArrayList<Node> vertices = new ArrayList<Node>();

              OMElement listaVertices = enrichNode.getFirstChildWithName(new QName(ns, "VerticesList"));

              /*
               * OMElement enrichListElement = modelElement.getFirstChildWithName(new
               * QName(ns, "EnrichmentList")); if (!(enrichListElement == null)) {
               * Iterator<OMElement> enrichListIter = enrichListElement.getChildElements();
               * while (enrichListIter.hasNext()) { OMElement enrichNode =
               * enrichListIter.next(); if (!(enrichNode == null) &&
               * (enrichNode.getLocalName().trim().equals("Enrichment"))) { enrich = null; if
               * (enrichNode.getAttributeValue(new QName(null,
               * "class")).trim().equals("PolynomialEnrichment")) {
               */

              if (!(listaVertices == null)) {
                Iterator<OMElement> iteradorVertice = listaVertices.getChildElements();
                while (iteradorVertice.hasNext()) {
                  OMElement noEnriquecido = iteradorVertice.next();
                  if (!(noEnriquecido == null) && (noEnriquecido.getLocalName().trim().equals("Vertice"))) {
                    text = noEnriquecido.getText().trim();
                    Node node = new Node();
                    StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                    // int cont = stk.countTokens();
                    coord = new IPoint3d();
                    coord.setX(Double.parseDouble(stk.nextToken()));
                    coord.setY(Double.parseDouble(stk.nextToken()));
                    if (stk.hasMoreTokens()) {
                      coord.setZ(Double.parseDouble(stk.nextToken()));
                    }
                    node.setPoint(coord);
                    vertices.add(node);
                  }
                }
              }

              PlaneSurfaceDiscontinuityOnCentroid discontinuity = new PlaneSurfaceDiscontinuityOnCentroid(vertices,
                  normal);

              ((SignEnrichment) enrich).setDiscontinuityPlane(discontinuity);

              if (model instanceof XigaModel) {

                xmlElement = enrichNode.getFirstChildWithName(new QName(ns, "NodesEnriched"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  ArrayList<Node> enrichNodes = new ArrayList<Node>();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  int cont = stk.countTokens();
                  for (int i = 0; i < cont; i++) {
                    Node nodeAux = new Node();

                    enrichNodes.add(model.getNode(stk.nextToken()));
                  }
                  enrich.setNodesEnriched(enrichNodes);

                }

              }

            }

            if (enrichNode.getAttributeValue(new QName(null, "class")).trim().equals("TrigonometricEnrichment")) {
              enrich = new TrigonometricEnrichment();
              enrich.setLabel(enrichNode.getAttributeValue(new QName(null, "label")).trim());
              xmlElement = enrichNode.getFirstChildWithName(new QName(ns, "AssociateFrequency"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                ArrayList<Double> freq = new ArrayList<Double>();
                StringTokenizer stk = new StringTokenizer(text, " ");
                int cont = stk.countTokens();
                for (int i = 0; i < cont; i++) {
                  freq.add(Double.parseDouble(stk.nextToken()));
                }
                ((TrigonometricEnrichment) enrich).setAssossiateFrequency(freq);
              }
            }
            if (enrichNode.getAttributeValue(new QName(null, "class")).trim().equals("NearTipEnrichment")) {
              enrich = new NearTipEnrichment();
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
                ((NearTipEnrichment) enrich).setInitialPoint(initialPointCoordinates);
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
                ((NearTipEnrichment) enrich).setTheta0(theta.get(0));
              }
            }
            if (model instanceof HpCloudModel) {
              ((HpCloudModel) model).add(enrich);
            } else if (model instanceof XigaModel) {

              ((XigaModel) model).add(enrich);
            } else {
              ((GFemModel) model).add(enrich);
            }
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
   * This method fill the discontinuity by GFEM list.
   * 
   * @param fileName the with data.
   * @throws Exception The exception.
   */
  @SuppressWarnings("unchecked")
  public void fillDiscontinuityByGfemListFromFile(String fileName) throws Exception {
    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      String text;

      // Read "<Model ...>"
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      OMElement xmlElement;

      // Read "<DiscontinuityList ...>"
      OMElement discontinuityListElement = modelElement.getFirstChildWithName(new QName(ns, "DiscontinuityList"));
      if (!(discontinuityListElement == null)) {
        Iterator<OMElement> discontinuityListIter = discontinuityListElement.getChildElements();
        while (discontinuityListIter.hasNext()) {
          OMElement discontinuityNode = discontinuityListIter.next();
          if (!(discontinuityNode == null) && (discontinuityNode.getLocalName().trim().equals("Discontinuity"))) {
            if (discontinuityNode.getAttributeValue(new QName(null, "class")).trim().equals("DiscontinuityByGfem")) {
              DiscontinuityType = discontinuityNode.getAttributeValue(new QName(null, "class")).trim();
              String label = "";
              IPoint3d firstPoint = null;
              IPoint3d secondPoint = null;

              // Read "<label ...>"
              label = discontinuityNode.getAttributeValue(new QName(null, "label")).trim();

              // Read "<FirstPoint ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "FirstPoint"));
              if (!(xmlElement == null)) {
                OMElement xmlChild = xmlElement.getFirstChildWithName(new QName(ns, "coordinateFirst"));
                if (!(xmlChild == null)) {
                  text = xmlChild.getText().trim();
                  firstPoint = new IPoint3d();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  firstPoint.setX(Double.parseDouble(stk.nextToken()));
                  firstPoint.setY(Double.parseDouble(stk.nextToken()));
                  if (stk.hasMoreTokens()) {
                    firstPoint.setZ(Double.parseDouble(stk.nextToken()));
                  }
                }
              } // end of Read "<FirstPoint ...>"

              // Read "<SecondPoint ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "SecondPoint"));
              if (!(xmlElement == null)) {
                OMElement xmlChild = xmlElement.getFirstChildWithName(new QName(ns, "coordinateSecond"));
                if (!(xmlChild == null)) {
                  text = xmlChild.getText().trim();
                  secondPoint = new IPoint3d();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  secondPoint.setX(Double.parseDouble(stk.nextToken()));
                  secondPoint.setY(Double.parseDouble(stk.nextToken()));
                  if (stk.hasMoreTokens()) {
                    secondPoint.setZ(Double.parseDouble(stk.nextToken()));
                  }
                }
              } // end of Read "<SecondPoint ...>"

              ((GFemModel) model).getDiscontinuities()
                  .add(new DiscontinuityByGfem(firstPoint, secondPoint, label, model));
              ((GFemModel) model).setDiscontinuityType(DiscontinuityType);
            }

            // GMF

            if (discontinuityNode.getAttributeValue(new QName(null, "class")).trim()
                .equals("NewLefmCrackGrowthByGfem")) {
              DiscontinuityType = discontinuityNode.getAttributeValue(new QName(null, "class")).trim();
              String label = "";
              IPoint3d firstPoint = null;
              IPoint3d secondPoint = null;

              double firstTheta0 = 0, lastTheta0 = 0, integRadiusMult = 0, crackIncrement = 0;
              int fracModes = 0, singleOrDoubleCrackTip = 0;

              // Read "<label ...>"
              label = discontinuityNode.getAttributeValue(new QName(null, "label")).trim();

              // Read "<FirstPoint ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "FirstPoint"));
              if (!(xmlElement == null)) {
                OMElement xmlChild = xmlElement.getFirstChildWithName(new QName(ns, "coordinateFirst"));
                if (!(xmlChild == null)) {
                  text = xmlChild.getText().trim();
                  firstPoint = new IPoint3d();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  firstPoint.setX(Double.parseDouble(stk.nextToken()));
                  firstPoint.setY(Double.parseDouble(stk.nextToken()));
                  if (stk.hasMoreTokens()) {
                    firstPoint.setZ(Double.parseDouble(stk.nextToken()));
                  }
                }
                xmlChild = xmlElement.getFirstChildWithName(new QName(ns, "firstTheta0"));
                if (!(xmlChild == null)) {
                  text = xmlChild.getText().trim();
                  firstTheta0 = Double.parseDouble(text);
                }
              } // end of Read "<FirstPoint ...>"

              // Read "<SecondPoint ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "SecondPoint"));
              if (!(xmlElement == null)) {
                OMElement xmlChild = xmlElement.getFirstChildWithName(new QName(ns, "coordinateSecond"));
                if (!(xmlChild == null)) {
                  text = xmlChild.getText().trim();
                  secondPoint = new IPoint3d();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  secondPoint.setX(Double.parseDouble(stk.nextToken()));
                  secondPoint.setY(Double.parseDouble(stk.nextToken()));
                  if (stk.hasMoreTokens()) {
                    secondPoint.setZ(Double.parseDouble(stk.nextToken()));
                  }
                }
                xmlChild = xmlElement.getFirstChildWithName(new QName(ns, "secondTheta0"));
                if (!(xmlChild == null)) {
                  text = xmlChild.getText().trim();
                  lastTheta0 = Double.parseDouble(text);
                }
              } // end of Read "<SecondPoint ...>"

              // Read "<fractureModes ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "fractureModes"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                fracModes = Integer.parseInt(text);
              }

              // Read "<integralRadiusMultiplier ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "InteractIntegRadiusMultiplier"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                integRadiusMult = Double.parseDouble(text);
              }
              // Read "<SingleOrDoubleCrackTip ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "SingleOrDoubleCrackTip"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                singleOrDoubleCrackTip = Integer.parseInt(text);
              }
              // Read "<crackIncrement ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "crackIncrement"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                crackIncrement = Double.parseDouble(text);
              }

              ((GFemModel) model).getDiscontinuitiesNewLefmCrack()
                  .add(new NewLefmCrackGrowthByGfem(firstPoint, secondPoint, label, model, firstTheta0, lastTheta0,
                      fracModes, integRadiusMult, singleOrDoubleCrackTip, crackIncrement));
              ((GFemModel) model).setDiscontinuityType(DiscontinuityType);
            }
          }
        }
      }
    } catch (Exception e) {
      System.out.println("Error fill discontinuity by GFEM List!");
      System.out.println(e.getLocalizedMessage());
      throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
    }
  }

  /**
   * This method fill if the analysis by GFEM is with crack propagation.
   * 
   * @param fileName the with data.
   * @throws Exception The exception.
   */
  public void fillIsWithCrackPropagationFromFile(String fileName) throws Exception {
    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      String isWithCrackPropagation;
      String onlyOneCrack;

      // Read "<Model ...>"
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

      // Read "<IsWithCrackPropagation ...>"
      OMElement isWithCrackPropagationElement = modelElement
          .getFirstChildWithName(new QName(ns, "IsWithCrackPropagation"));
      if (!(isWithCrackPropagationElement == null)) {
        isWithCrackPropagation = (isWithCrackPropagationElement.getAttributeValue(new QName(null, "boolean"))).trim();
        ((GFemModel) model).setWithCrackPropagation(Boolean.parseBoolean(isWithCrackPropagation));

        // Read "<OnlyOneCrack ...>"
        OMElement xmlElement = isWithCrackPropagationElement.getFirstChildWithName(new QName(ns, "OnlyOneCrack"));
        if (!(xmlElement == null)) {
          onlyOneCrack = xmlElement.getText().trim();
          ((GFemModel) model).setOnlyOneCrack(Boolean.parseBoolean(onlyOneCrack));
        } // end of if (!(element==null))
      } // end of if (!(xmlElement==null))
    } catch (Exception e) {
      System.out.println("Error fill Is With Crack Propagation!");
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
    CrackGrowthDirectionLaw dirLaw;

    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      String text;

      // ***TAGS FOR MODEL DATA INPUT***

      // Read "<Model ...>"
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

      // Read "<CrackGrowthDirectionLaw ...>"
      OMElement crackGrowthDirLaw = modelElement.getFirstChildWithName(new QName(ns, "CrackGrowthDirectionLaw"));
      if (!(crackGrowthDirLaw == null)) {
        dirLaw = null;
        if (crackGrowthDirLaw.getAttributeValue(new QName(null, "class")).trim()
            .equals("CrackGrowthDirectionLaw.NonLocalPrincipalStressDirection.GaussFunctionDirection")
            || crackGrowthDirLaw.getAttributeValue(new QName(null, "class")).trim().equals("GaussFunctionDirection")) {
          dirLaw = new GaussFunctionDirection();
        } else if (crackGrowthDirLaw.getAttributeValue(new QName(null, "class")).trim()
            .equals("CrackGrowthDirectionLaw.NonLocalPrincipalStressDirection.BellShapedFunctionDirection")
            || crackGrowthDirLaw.getAttributeValue(new QName(null, "class")).trim()
                .equals("BellShapedFunctionDirection")) {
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
    CrackGrowthIncrementLaw incLaw;

    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      String text;

      // ***TAGS FOR MODEL DATA INPUT***

      // Read "<Model ...>"
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

      // Read "<CrackGrowthIncrementLaw ...>"
      OMElement crackGrowthIncLaw = modelElement.getFirstChildWithName(new QName(ns, "CrackGrowthIncrementLaw"));
      if (!(crackGrowthIncLaw == null)) {
        incLaw = null;
        if (crackGrowthIncLaw.getAttributeValue(new QName(null, "class")).trim()
            .equals("CrackGrowthIncrementLaw.BoundaryElementIncrement")
            || crackGrowthIncLaw.getAttributeValue(new QName(null, "class")).trim()
                .equals("BoundaryElementIncrement")) {
          incLaw = new BoundaryElementIncrement();
        } else if (crackGrowthIncLaw.getAttributeValue(new QName(null, "class")).trim()
            .equals("CrackGrowthIncrementLaw.FixedIncrement")
            || crackGrowthIncLaw.getAttributeValue(new QName(null, "class")).trim().equals("FixedIncrement")) {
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
    PhenomenaDetector crackPropagation;

    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();

      // ***TAGS FOR MODEL DATA INPUT***

      // Read "<Model ...>"
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

      // Read "<CrackPropagation ...>"
      OMElement crackPropag = modelElement.getFirstChildWithName(new QName(ns, "CrackPropagation"));
      if (!(crackPropag == null)) {
        crackPropagation = null;
        if (crackPropag.getAttributeValue(new QName(null, "class")).trim()
            .equals("PhenomenaDetector.CohesiveCrackPropagation")
            || crackPropag.getAttributeValue(new QName(null, "class")).trim().equals("CohesiveCrackPropagation")) {
          crackPropagation = new CohesiveCrackPropagation();
          ListIterator<Material> matListIter = ((XFemModel) model).getMaterialsList().listIterator();
          while (matListIter.hasNext()) {
            Material mat = matListIter.next();
            if (mat.getMaterialValues().containsKey(ConcreteCohesiveCrack.TENSILE_STRENGTH)) {
              ((CohesiveCrackPropagation) crackPropagation).setTensileStrength(
                  ((ConcreteCohesiveCrack) mat).getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH));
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
    ConstitutiveModel nonLinearConstModel;

    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();

      // ***TAGS FOR MODEL DATA INPUT***

      // Read "<Model ...>"
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

      // Read "<NonLinearConstitutiveModel ...>"
      OMElement nonLinearCModel = modelElement.getFirstChildWithName(new QName(ns, "NonLinearConstitutiveModel"));
      if (!(nonLinearCModel == null)) {
        nonLinearConstModel = null;
        if (nonLinearCModel.getAttributeValue(new QName(null, "class")).trim()
            .equals("CrackingConstModel.CohesiveCrackConstModel")
            || nonLinearCModel.getAttributeValue(new QName(null, "class")).trim().equals("CohesiveCrackConstModel")) {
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

  /**
   * This method reads the parameters to handle the material mesostructure, i.e.,
   * the data to generate a random particle distribution (stored in the Particle
   * Data Manager).
   * 
   * @param fileName The data file.
   * @throws Exception An exception corresponding to a problem in reading the
   *                   data.
   */
  public void fillRandomParticleParametersFromFile(String fileName) {

    // Instantiating the data manager and setting it in the model
    ParticleDataManager dataManager = new ParticleDataManager();
    ((RandomParticleDistributionModel) this.getModel()).setDataManager(dataManager);

    // TODO CREATE IF-ELSE [if generate particles in processing -> all the code
    // beneath
    // else -> read a particle list]

    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      OMElement xmlElement;
      String text;

      // Read "<Model ...>"
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

      // Read "<ParticleParameters...>"
      OMElement ppElement = modelElement.getFirstChildWithName(new QName(ns, MesoModelTags.PARTICLE_PARAMETERS));

      /*
       * Read "<NumericalModel...>" (if you want to use the random particle generator
       * with your numerical method, insert here another conditional and instantiate
       * the numericalModel and the setuper attributes of MesostructureModel using the
       * (numerical) model you want.)
       */
      xmlElement = ppElement.getFirstChildWithName(new QName(ns, MesoModelTags.NUMERICAL_MODEL));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        dataManager.setNumericalModelId(text);
        if (text.equals(FemModel.class.getSimpleName())) {
          ((RandomParticleDistributionModel) this.getModel()).setNumericalModel(new FemModel());
        }
        if (text.equals(GFemModel.class.getSimpleName())) {
          ((RandomParticleDistributionModel) this.getModel()).setNumericalModel(new GFemModel());
          fillEnrichmentListFromFile(fileName);
          fillPenaltyParameterFromFile(fileName);
          fillKappaCauchyFromFile(fileName);
          // TODO GfemSetup
        }
        // etc.

      }

      /*
       * Read "<NumericalTreatType...>" (how to treat the particle information -
       * conform mesh, non conform mesh etc.)
       */
      xmlElement = ppElement.getFirstChildWithName(new QName(ns, MesoModelTags.NUMERICAL_TREAT_TYPE));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();

        HeterogeneitySetuper setuper = null;
        if (text.equals(MesoModelTags.CONFORM_MESH)) {
          setuper = new ConformMeshTreatTypeSetuper();
        }
        if (text.equals(MesoModelTags.NON_CONFORM_MESH_SINGLEPHASE)) {
          setuper = new NonConformMeshSinglephaseElementTreatTypeSetuper();
        }
        if (text.equals(MesoModelTags.NON_CONFOM_MESH_MULTIPHASE)) {
          setuper = new NonConformMeshMultiphaseElementTreatTypeSetuper();
        }
        if (text.equals(MesoModelTags.LATTICE)) {
          setuper = new LatticeModelTreatTypeSetuper();
        }
        // if etc. (other numerical treatment types setupers...)

        ((RandomParticleDistributionModel) this.getModel()).setSetuper(setuper);
        dataManager.setNumericalTreatTypeId(text);
      }

      // Read "<DistributionType...>" (continuous or prescribed)
      xmlElement = ppElement.getFirstChildWithName(new QName(ns, MesoModelTags.DISTRIBUTION_TYPE));
      if (!(xmlElement == null)) {
        String distText = xmlElement.getText().trim();
        dataManager.setDistributionType(distText);
        if (distText.equals(MesoModelTags.CONTINUOUS)) {
          // Read sieve bounds "<MaxSieveSize...>"
          xmlElement = ppElement.getFirstChildWithName(new QName(ns, MesoModelTags.MAX_SIEVE_SIZE));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            if (Sieves.getCompleteSieveSerie().contains(Double.parseDouble(text))) {
              dataManager.setMaxSieveSize(Double.parseDouble(text));
            } else {
              Exception e = new Exception("Invalid Sieve Size - Check ABNT NBR 7211:2005");
              IConsole.println(e.getMessage());
            }
          }
          // "<MinSieveSize...>"
          xmlElement = ppElement.getFirstChildWithName(new QName(ns, MesoModelTags.MIN_SIEVE_SIZE));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            if (Sieves.getCompleteSieveSerie().contains(Double.parseDouble(text))) {
              dataManager.setMinSieveSize(Double.parseDouble(text));
            } else {
              Exception e = new Exception("Invalid Sieve Size - Check ABNT NBR 7211:2005");
              IConsole.println(e.getMessage());
            }
          }

          // Read "<FullerCurveExp...>"...
          xmlElement = ppElement.getFirstChildWithName(new QName(ns, MesoModelTags.FULLER_CURVE_EXP));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            dataManager.setFullerExp(Double.parseDouble(text));
          }

        } // end 'Continuous'

        if (distText.equals(MesoModelTags.PRESCRIBED)) {
          // Read "<Sizes...>" (sieves sizes of some prescribed granulometric
          // test (#))
          xmlElement = ppElement.getFirstChildWithName(new QName(ns, MesoModelTags.PRESCRIBED_SIEZES));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
            ArrayList<Double> aux = new ArrayList<Double>();
            while (stk.hasMoreElements()) {
              aux.add(Double.parseDouble(stk.nextToken()));
            }
            dataManager.setSizes(aux);
          }

          /*
           * Read "<Percentage...>" (the passing percentage (%) of each sieve size. In the
           * same order as the <Sizes> array. The 1st % is equivalent to the quantity
           * passing to the 1st #, the 2nd % corresponds to the 2nd #, and so on.)
           */
          xmlElement = ppElement.getFirstChildWithName(new QName(ns, MesoModelTags.PRESCRIBED_PERCENTAGES));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
            ArrayList<Double> aux = new ArrayList<Double>();
            while (stk.hasMoreElements()) {
              aux.add(Double.parseDouble(stk.nextToken()));
            }
            dataManager.setPrescribedPercentage(aux);
          }
        } // end 'Prescribed'

      } // end DistributionType

      // Read "<ParticleFraction...>"(volume or area fraction of particles)
      xmlElement = ppElement.getFirstChildWithName(new QName(ns, MesoModelTags.PARTICLE_FRACTION));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        dataManager.setParticleFraction(Double.parseDouble(text));
      }

      // Read "<DistributionFactor...>" (minimum distance limiter)
      xmlElement = ppElement.getFirstChildWithName(new QName(ns, MesoModelTags.DISTRIBUTION_FACTOR));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        dataManager.setDistributionFactor(Double.parseDouble(text));
      }

      // Read "<ParticleType...>"
      xmlElement = ppElement.getFirstChildWithName(new QName(ns, MesoModelTags.PARTICLE_TYPE));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        dataManager.setParticleType(text);
      }

      /*
       * Read "<MaterialLabelsList...>" (the order indicates which material is matrix
       * and which one is aggregate)
       */
      xmlElement = ppElement.getFirstChildWithName(new QName(ns, MesoModelTags.MATERIAL_LABELS));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
        ArrayList<String> aux = new ArrayList<String>();
        while (stk.hasMoreElements()) {
          aux.add(stk.nextToken());
        }
        dataManager.setMaterialLabels(aux);
      }

      /*
       * Read "<DegenerationLabelsList...>" (the order indicates which dgn is matrix
       * and which one is aggregate)
       */
      xmlElement = ppElement.getFirstChildWithName(new QName(ns, MesoModelTags.DEGENERATION_LABELS));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
        ArrayList<String> aux = new ArrayList<String>();
        while (stk.hasMoreElements()) {
          aux.add(stk.nextToken());
        }
        dataManager.setDegenerationLabels(aux);
      }

      /*
       * Read "<IrregularityParameters...>" (angular and radial deviation for
       * irregular particles)
       */
      xmlElement = ppElement.getFirstChildWithName(new QName(ns, MesoModelTags.IRREGULAR_PARAMETERS));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
        ArrayList<Double> aux = new ArrayList<Double>();
        while (stk.hasMoreElements()) {
          aux.add(Double.parseDouble(stk.nextToken()));
        }
        dataManager.setIrregularityParameters(aux);
      }

      /*
       * Read "<PrescribedMesoRegion...>" (list with node labels that represent the
       * corners of the region in which the particles will be generated)
       */
      xmlElement = ppElement.getFirstChildWithName(new QName(ns, MesoModelTags.PRESCRIBED_MESO_REGION));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
        ArrayList<String> aux = new ArrayList<String>();
        while (stk.hasMoreElements()) {
          aux.add(stk.nextToken());
        }
        ((RandomParticleDistributionModel) this.getModel()).setPrescribedMesoRegion(aux);
      }

      // Setting the persistence dataManager (to fill output file)
      this.dataManager = dataManager;

    } catch (Exception e) {
      System.out.println("Error fill Particle Parameters");
    }

  }

  /**
   * Fill the RandomDegenerationModel (Pitangueira 1998) with the necessary input
   * information
   * 
   * @param fileName The data file.
   * @throws Exception An exception corresponding to a problem in reading the
   *                   data.
   */
  public void fillRandomDegenerationModelParametersFromFile(String fileName) {
    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      OMElement xmlElement;
      String text;

      // Read "<Model ...>"
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));

      // Read "<RandomDegenerationParameters>"
      OMElement rdElement = modelElement
          .getFirstChildWithName(new QName(ns, MesoModelTags.RANDOM_DEGENERATION_PARAMETERS));

      // Read "<MixtureProportions...>"
      xmlElement = rdElement.getFirstChildWithName(new QName(ns, MesoModelTags.MIXTURE_PROPORTIONS));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
        ArrayList<String> aux = new ArrayList<String>();
        while (stk.hasMoreElements()) {
          aux.add(stk.nextToken());
        }
        ((RandomDegenerationModel) model).setMixtureProportion(aux);
      }

      // Read "<BasicCellSize...>"
      xmlElement = rdElement.getFirstChildWithName(new QName(ns, MesoModelTags.BASIC_CELL_SIZE));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        ((RandomDegenerationModel) model).setBasicCellSize(Double.parseDouble(text));
      }

      /*
       * Read "<MaterialLabelsList...>" (the order indicates which material is matrix,
       * which one is aggregate and which one is interface)
       */
      xmlElement = rdElement.getFirstChildWithName(new QName(ns, MesoModelTags.MATERIAL_LABELS));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
        ArrayList<String> aux = new ArrayList<String>();
        while (stk.hasMoreElements()) {
          aux.add(stk.nextToken());
        }
        ((RandomDegenerationModel) model).setMaterialLabels(aux);
      }

      /*
       * Read "<DegenerationLabelsList...>" (the order indicates which dgn is matrix
       * and which one is aggregate)
       */
      xmlElement = rdElement.getFirstChildWithName(new QName(ns, MesoModelTags.DEGENERATION_LABELS));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
        ArrayList<String> aux = new ArrayList<String>();
        while (stk.hasMoreElements()) {
          aux.add(stk.nextToken());
        }
        ((RandomDegenerationModel) model).setDegenerationLabels(aux);
      }

      // Read "<IsWithMaterialCombination...>"
      xmlElement = rdElement.getFirstChildWithName(new QName(ns, MesoModelTags.IS_WITH_MATERIAL_COMBINATION));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        ((RandomDegenerationModel) model).setWithMaterialCombination(Boolean.parseBoolean(text));
      }
    } catch (Exception e) {
      System.out.println("Error fill Random Degeneration Model Parameters");
    }
  }

  public void fillSetuperFromFile(String fileName) {
    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      OMElement xmlElement;
      String text;

      Setuper setuper;

      // Read "<SimulationManager ...>"
      OMElement smElement = root.getFirstChildWithName(new QName(ns, SimulationManagerTags.SIMULATION_MANAGER));

      // Read "<Setuper ...>"
      OMElement setupElement = smElement.getFirstChildWithName(new QName(ns, SimulationManagerTags.SETUPER_INFO));

      // Read "<Setuper attributes ...>"
      // if (!(setupElement == null)) {
      // if (setupElement.getAttributeValue(new QName(null, "class")).trim()
      // .equals(LocalSetuperGfem.class.getSimpleName())) {
      // setuper = new LocalSetuperGfem();
      // ((GlobalLocalSimulationManager)
      // simulationManager).setLocalProblemSetuper(setuper);
      // }
      // if (setupElement.getAttributeValue(new QName(null, "class")).trim()
      // .equals(GlobalSetuperGfem.class.getSimpleName())) {
      // setuper = new GlobalSetuperGfem();
      // ((GlobalLocalSimulationManager)
      // simulationManager).setGlobalProblemSetuper(setuper);
      // }
      // if (setupElement.getAttributeValue(new QName(null, "class")).trim()
      // .equals(GlobalSetuperGfem2.class.getSimpleName())) {
      // setuper = new GlobalSetuperGfem2();
      // }
      // }

    } catch (Exception e) {
      System.out.println("Error fill Setuper Info");
    }
  }

  // ***********************************************************************************************************

  // END OF FILLMODELFROMFILE

  // ***********************************************************************************************************

  /**
   * Generates a XML file from the Insane Model Object. The AXIOM (Axis2 api) is
   * used to handle the creation of the xml.
   */
  public void fillFileFromModelInputData() {
    inputData = true;
    fillFileFromSolution();
    fillFileFromModelTree();
    if (model instanceof NonLocalFemModel) {
      fillFileFromNonLocalParameters();
    }
    fillFileFromProblemDriver();
    fillFileFromGlobalAnalysisModel();
    fillFileFromIntegrationScheme();
    fillFileFromMaterial();
    fillFileFromDegenerations();
    if (model instanceof GFemModel) {
      fillFileFromEnrichments();
    }
    if (model instanceof BemModel) {
      fillFileFromBemNodesInputData();
    } else if (isRandomParticleModel) {
      fillFileFromRandomParticleDistModelNodesInputData();
    } else {
      fillFileFromNodesInputData();
    }
    if (isRandomParticleModel) {
      fillFileFromRandomParticleDistModelElementsInputData();
    } else {
      fillFileFromElementsInputData();
    }

    if (model instanceof GFemModel) {
      if (((GFemModel) model).getDiscontinuities().size() != 0) {
        fillFileFromDiscontinuitiesByGfemInputData();
      }
      if (((GFemModel) model).isWithCrackPropagation()) {
        fillFileFromIsWithCrackPropagation();
      }
    }

    // TODO if isRandomParticle -> loading list changes too
    fillFileFromLoadings();
  }

  /**
   * Generates a XML file from the Insane Model Object. The AXIOM (Axis2 api) is
   * used to handle the creation of the xml.
   */
  public void fillFileFromModelOutputData() {
    fillFileFromSolution();
    fillFileFromModelTree();
    if (isRandomParticleModel) {
      fillFileFromRandomParticleParametersInputData();
    }
    if (model instanceof RandomDegenerationModel) {
      fillFileFromRandomDegenerationModelParametersInputData();
    }
    if (model instanceof NonLocalFemModel) {
      fillFileFromNonLocalParameters();
    }
    fillFileFromProblemDriver();
    fillFileFromGlobalAnalysisModel();
    fillFileFromIntegrationScheme();
    fillFileFromMaterial();
    fillFileFromDegenerations();
    if (model instanceof BemModel) {
      fillFileFromBemNodesOutputData();
    } else if (isRandomParticleModel) {
      fillFileFromRandomParticleDistModelNodesOutputData();
    } else {
      fillFileFromNodesOutputData();
    }
    if (isRandomParticleModel) {
      fillFileFromRandomParticleDistModelElementsOutputData();
    } else {
      fillFileFromElementsOutputData();
    }

    if (model instanceof GFemModel) {
      if (((GFemModel) model).getDiscontinuities().size() != 0) {
        fillFileFromDiscontinuitiesByGfemOutputData();
      }
      if (((GFemModel) model).getDiscontinuitiesNewLefmCrack().size() != 0) {
        fillFileFromDiscontinuitiesByGfemOutputData();
      }

      if (((GFemModel) model).isWithCrackPropagation()) {
        fillFileFromIsWithCrackPropagation();
      }
    }

    // Karla doutorado
    if (model instanceof XigaModel) {
      /*
       * if (((XigaModel) model).getDiscontinuities().size() != 0) {
       * fillFileFromDiscontinuitiesByXigaOutputData(); }
       */
      if (((XigaModel) model).getDiscontinuitiesNewLefmCrack().size() != 0) {
        fillFileFromDiscontinuitiesByXigaOutputData();
      }

      /*
       * if (((XigaModel) model).isWithCrackPropagation()) {
       * fillFileFromIsWithCrackPropagation(); }
       */
    }
    // karla doutorado

    // TODO if isRandomParticle -> loading list changes too
    fillFileFromLoadings();
  }

  /**
   * This Method fills a xml file with the integration scheme data.
   */
  public void fillFileFromIntegrationScheme() {
    try {
      if (!model.getIntegrationScheme().equals("")) {
        // Creating element "IntegrationScheme"
        OMElement elmIntegrationScheme = fac.createOMElement("IntegrationScheme", omNs);

        elmIntegrationScheme.addChild(fac.createOMText(String.valueOf(model.getIntegrationScheme())));

        elmModel.addChild(elmIntegrationScheme);
        docOutput = root;
      }
    } catch (Exception e) {
      System.out.println("Error fill file from integration Scheme");
    }
  }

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
      OMElement elmSolution = fac.createOMElement("Solution", omNs);

      elmSolution.addAttribute("class", "" + solution.getClass().getSimpleName(), null);
      root.addChild(elmSolution);

      if (solution.getSolverType() != 0) {
        // Creating element "SolverType"
        OMElement elmSolverType = fac.createOMElement("SolverType", omNs);
        elmSolverType.addChild(fac.createOMText(String.valueOf(solution.getSolverType())));
        elmSolution.addChild(elmSolverType);
      }

      // Information for Global-Local Analysis
      if (solution.getGlobalSolverType() != 0) {
        // Creating element "GlobalSolverType"
        OMElement elmSolverType = fac.createOMElement("GlobalSolverType", omNs);
        elmSolverType.addChild(fac.createOMText(String.valueOf(solution.getGlobalSolverType())));
        elmSolution.addChild(elmSolverType);
      }

      if (solution.getLocalSolverType() != 0) {
        // Creating element "LocalSolverType"
        OMElement elmSolverType = fac.createOMElement("LocalSolverType", omNs);
        elmSolverType.addChild(fac.createOMText(String.valueOf(solution.getLocalSolverType())));
        elmSolution.addChild(elmSolverType);
      }

      if (solution.getGlobalLocalSolverType() != 0) {
        // Creating element "GlobalLocalSolverType"
        OMElement elmSolverType = fac.createOMElement("GlobalLocalSolverType", omNs);
        elmSolverType.addChild(fac.createOMText(String.valueOf(solution.getGlobalLocalSolverType())));
        elmSolution.addChild(elmSolverType);
      }
      //

      if (solution instanceof InfluenceLine) {
        // Creating element "Increment"
        OMElement elmIncrement = fac.createOMElement("Increment", omNs);
        elmIncrement.addChild(fac.createOMText(String.valueOf(((InfluenceLine) solution).getIncrement())));
        elmSolution.addChild(elmIncrement);

        // Creating elements "LoadingPath"
        OMElement elmLoadingPath = fac.createOMElement("LoadingPath", omNs);
        String[] loadingPath = ((InfluenceLine) solution).getLoadingPath();
        for (int i = 0; i < loadingPath.length; i++) {
          elmLoadingPath.addChild(fac.createOMText(loadingPath[i]));
          if (i != loadingPath.length - 1) {
            elmLoadingPath.addChild(fac.createOMText(" "));
          }
        }
        elmSolution.addChild(elmLoadingPath);

        // Creating elements "ElementSectionsList"
        OMElement elmSectionsList = fac.createOMElement("ElementSectionsList", omNs);

        // Creating elements "ElementSections"
        HashMap<String, double[]> sectionsMap = ((InfluenceLine) solution).getSectionsMap();

        Set<String> keysSet = sectionsMap.keySet();

        // String[] keys = (String[])keysSet.toArray();
        Iterator<String> it = keysSet.iterator();
        while (it.hasNext()) {
          String key = it.next();
          double[] sections = sectionsMap.get(key);

          OMElement elmSections = fac.createOMElement("ElementSections", omNs);
          elmSections.addAttribute("elmLabel", "" + key, null);

          OMElement elmPositionSections = fac.createOMElement("PositionSections", omNs);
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
        OMElement elmCurrentPath = fac.createOMElement("CurrentPath", omNs);
        elmCurrentPath.addAttribute("elmLabel", "" + ((InfluenceLine) solution).getElmKeys().get(icont), null);
        elmCurrentPath.addAttribute("loadingCoord", "" + ((InfluenceLine) solution).getSection().get(icont), null);

        elmSolution.addChild(elmCurrentPath);

        icont++;

      }

      // Creating element "StepNumber"

      if (solution instanceof StaticEquilibriumPath) {
        // Creating element "NumMaxSteps"
        OMElement elmNumberMaxOfSteps = fac.createOMElement("NumMaxSteps", omNs);
        elmNumberMaxOfSteps.addChild(fac.createOMText(String.valueOf(((EquilibriumPath) solution).getNumMaxSteps())));
        elmSolution.addChild(elmNumberMaxOfSteps);

        // Creating element "Step"
        OMElement elmStep = fac.createOMElement("Step", omNs);
        elmStep.addAttribute("class", "" + ((StaticEquilibriumPath) solution).getStep().getClass().getSimpleName(),
            null);
        elmSolution.addChild(elmStep);

        // Creating element "NumMaxIterations"
        OMElement elmNumberMaxIterations = fac.createOMElement("NumMaxIterations", omNs);
        elmNumberMaxIterations.addChild(
            fac.createOMText(String.valueOf(((StaticEquilibriumPath) solution).getStep().getNumMaxIterations())));
        elmStep.addChild(elmNumberMaxIterations);

        // Creating element "Tolerance"
        OMElement elmTolerance = fac.createOMElement("Tolerance", omNs);
        elmTolerance
            .addChild(fac.createOMText(String.valueOf(((StaticEquilibriumPath) solution).getStep().getTolerance())));
        elmStep.addChild(elmTolerance);

        // Creating element "ConvergenceType"
        OMElement elmConvergenceType = fac.createOMElement("ConvergenceType", omNs);
        elmConvergenceType
            .addChild(fac.createOMText(String.valueOf(((StaticEquilibriumPath) solution).getStep().getConvType())));
        elmStep.addChild(elmConvergenceType);

        // Creating element "ConvergenceType"
        OMElement elmEquilibriumType = fac.createOMElement("EquilibriumType", omNs);
        elmEquilibriumType.addChild(
            fac.createOMText(String.valueOf(((StaticEquilibriumPath) solution).getStep().getEquilibriumType())));
        elmStep.addChild(elmEquilibriumType);

        // Creating element "IterativeStrategyList"
        OMElement elmIterativeStrategyList = fac.createOMElement("IterativeStrategyList", omNs);
        elmSolution.addChild(elmIterativeStrategyList);

        // Creating elements "IterativeStrategy"
        for (int i = 0; i < ((StaticEquilibriumPath) solution).getIterativeStrategy().length; i++) {
          OMElement elmIterativeStrategy = fac.createOMElement("IterativeStrategy", omNs);
          elmIterativeStrategy.addAttribute("class",
              "" + ((StaticEquilibriumPath) solution).getIterativeStrategy()[i].getClass().getSimpleName(), null);
          elmIterativeStrategy.addAttribute("LoadFactor",
              "" + ((StaticEquilibriumPath) solution).getIterativeStrategy()[i].getLoadFactor(), null);
          elmIterativeStrategyList.addChild(elmIterativeStrategy);

          if (((StaticEquilibriumPath) solution).getIterativeStrategy()[i].getClass().getSimpleName()
              .equals("DisplacementControl")) {

            // Creating element "NodeControl"
            OMElement elmNodeControl = fac.createOMElement("NodeControl", omNs);
            elmNodeControl.addChild(fac.createOMText(
                String.valueOf(((DisplacementControl) ((StaticEquilibriumPath) solution).getIterativeStrategy()[i])
                    .getNodeControl())));
            elmIterativeStrategy.addChild(elmNodeControl);

            // Creating element "DirectionControl"
            OMElement elmDirectionControl = fac.createOMElement("DirectionControl", omNs);
            int direction = ((DisplacementControl) ((StaticEquilibriumPath) solution).getIterativeStrategy()[i])
                .getDirectionControl();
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
        OMElement elmStepNumber = fac.createOMElement("StepNumber", omNs);
        elmStepNumber
            .addChild(fac.createOMText(String.valueOf(((StaticEquilibriumPath) solution).getStep().getLabel())));
        elmSolution.addChild(elmStepNumber);

        // Creating element "FinalLoadFactor"
        OMElement elmFinalLoadFactor = fac.createOMElement("FinalLoadFactor", omNs);
        elmFinalLoadFactor.addChild(
            fac.createOMText(String.valueOf((((StaticEquilibriumPath) solution).getStep().getLoadFactorTotal()))));
        elmSolution.addChild(elmFinalLoadFactor);

      } else if (solution instanceof DynamicEquilibriumPath) {
        // Creating element "StepStartTime"
        OMElement elmStepStartTime = fac.createOMElement("StepStartTime", omNs);
        elmStepStartTime.addChild(fac.createOMText((((DynamicEquilibriumPath) solution).getTimeVector()[0]) + ""));
        elmSolution.addChild(elmStepStartTime);

        // Creating element "StepEndTime"
        OMElement elmStepEndTime = fac.createOMElement("StepEndTime", omNs);
        // elmStepEndTime.addChild(fac.createOMText(fmt.format(((DynamicEquilibriumPath)
        // solution).getTimeVector()[1])));
        elmStepEndTime.addChild(fac.createOMText((((DynamicEquilibriumPath) solution).getTimeVector()[1]) + ""));
        elmSolution.addChild(elmStepEndTime);

        // Creating element "EndTime"
        OMElement elmEndTime = fac.createOMElement("EndTime", omNs);
        elmEndTime.addChild(fac.createOMText(String.valueOf(((DynamicEquilibriumPath) solution).getEndTime())));
        elmSolution.addChild(elmEndTime);

        // Creating element "TimeStepLength"
        OMElement elmTimeStepLength = fac.createOMElement("TimeStepLength", omNs);
        elmTimeStepLength
            .addChild(fac.createOMText(String.valueOf(((DynamicEquilibriumPath) solution).getTimeStepLength())));
        elmSolution.addChild(elmTimeStepLength);

        // Creating element "DampingType"
        OMElement elmDampingType = fac.createOMElement("DampingType", omNs);
        elmDampingType.addAttribute("type", "" + ((DynamicEquilibriumPath) solution).getDampingType(), null);
        elmSolution.addChild(elmDampingType);

        if (((DynamicEquilibriumPath) solution).getDampingType().equals(DynamicEquilibriumPath.PRESCRIBED_DAMPING)) {
          // Creating element "ModalDampingVector"
          OMElement elmModalDamping = fac.createOMElement("ModalDampingVector", omNs);
          fmt.applyPattern("0.000E00");
          for (int i = 0; i < ((ModeSuperposition) solution).getXi().getSize(); i++) {
            elmModalDamping.addChild(
                fac.createOMText(String.valueOf(fmt.format(((ModeSuperposition) solution).getXi().getElement(i)))));
            if (i != ((ModeSuperposition) solution).getXi().getSize() - 1) {
              elmModalDamping.addChild(fac.createOMText(" "));
            }
          }
          elmDampingType.addChild(elmModalDamping);
        }

        if (((DynamicEquilibriumPath) solution).getDampingType().equals(DynamicEquilibriumPath.RAYLEIGH_DAMPING)) {
          // Creating element "RayleighCoefficients"
          OMElement elmRayleighCoefficients = fac.createOMElement("RayleighCoefficients", omNs);
          fmt.applyPattern("0.000E00");
          elmRayleighCoefficients.addChild(fac
              .createOMText(String.valueOf(fmt.format(((DynamicEquilibriumPath) solution).getRayleighCoefficientA()))));
          elmRayleighCoefficients.addChild(fac.createOMText(" "));
          elmRayleighCoefficients.addChild(fac
              .createOMText(String.valueOf(fmt.format(((DynamicEquilibriumPath) solution).getRayleighCoefficientB()))));
          elmDampingType.addChild(elmRayleighCoefficients);
        }

        if (solution instanceof NewmarkBeta) {
          // Creating element "HilberFactor"
          OMElement elmHilberFactor = fac.createOMElement("HilberFactor", omNs);
          elmHilberFactor.addChild(fac.createOMText(String.valueOf(((NewmarkBeta) solution).getHilberFactor())));
          elmSolution.addChild(elmHilberFactor);

          // Creating element "NewmarkFactor"
          OMElement elmNewmarkFactor = fac.createOMElement("NewmarkFactor", omNs);
          elmNewmarkFactor.addChild(fac.createOMText(String.valueOf(((NewmarkBeta) solution).getNewmarkFactor())));
          elmSolution.addChild(elmNewmarkFactor);

          // Creating element "NumericalDampingFactor"
          OMElement elmNumericalDampingFactor = fac.createOMElement("NumericalDampingFactor", omNs);
          elmNumericalDampingFactor
              .addChild(fac.createOMText(String.valueOf(((NewmarkBeta) solution).getNumericalDampingFactor())));
          elmSolution.addChild(elmNumericalDampingFactor);
        }

        if (solution instanceof WilsonTheta) {
          // Creating element "ThetaFactor"
          OMElement elmThetaFactor = fac.createOMElement("ThetaFactor", omNs);
          elmThetaFactor.addChild(fac.createOMText(String.valueOf(((WilsonTheta) solution).getThetaFactor())));
          elmSolution.addChild(elmThetaFactor);
        }

        if (solution instanceof DynamicNonLinearSolution) {
          // Creating element "IterationMethod"
          OMElement elmIterationMethod = fac.createOMElement("IterationMethod", omNs);
          elmIterationMethod.addChild(fac.createOMText(((DynamicNonLinearSolution) solution).getIterationMethod()));
          elmSolution.addChild(elmIterationMethod);

          // Creating element "NumMaxIterations"
          OMElement elmNumMaxIterations = fac.createOMElement("NumMaxIterations", omNs);
          elmNumMaxIterations
              .addChild(fac.createOMText(String.valueOf(((DynamicNonLinearSolution) solution).getNumMaxIterations())));
          elmSolution.addChild(elmNumMaxIterations);

          // Creating element "ConvergenceType"
          OMElement elmConvergenceType = fac.createOMElement("ConvergenceType", omNs);
          elmConvergenceType
              .addChild(fac.createOMText(String.valueOf(((DynamicNonLinearSolution) solution).getConvType())));
          elmSolution.addChild(elmConvergenceType);

          // Creating element "Tolerance"
          OMElement elmTolerance = fac.createOMElement("Tolerance", omNs);
          elmTolerance.addChild(fac.createOMText(String.valueOf(((DynamicNonLinearSolution) solution).getTolerance())));
          elmSolution.addChild(elmTolerance);
        }

        // Creating element "StepNumber"
        OMElement elmStepNumber = fac.createOMElement("StepNumber", omNs);
        elmStepNumber.addChild(fac.createOMText(String.valueOf(((DynamicEquilibriumPath) solution).getCurrentStep())));
        elmSolution.addChild(elmStepNumber);
      }

      if (solution instanceof ModalSolution) {
        // Creating element "ModalProblem"
        OMElement elmModalProblem = fac.createOMElement("ModalProblem", omNs);
        elmModalProblem.addAttribute("type",
            "" + ((ModalSolution) solution).getModalSolver().getClass().getSimpleName(), null);
        elmSolution.addChild(elmModalProblem);

        // Creating element "Precision"
        OMElement elmPrecision = fac.createOMElement("Precision", omNs);
        elmPrecision.addChild(fac.createOMText(String.valueOf(((ModalSolution) solution).getPrecision())));
        elmModalProblem.addChild(elmPrecision);

        // Creating element "NumberOfModes"
        OMElement elmNumberOfModes = fac.createOMElement("NumberOfModes", omNs);
        elmNumberOfModes.addChild(fac.createOMText(String.valueOf(((ModalSolution) solution).getNumberOfModes())));
        elmModalProblem.addChild(elmNumberOfModes);

        // Creating elements "NaturalFrequencies"
        OMElement elmNaturalFrequencies = fac.createOMElement("NaturalFrequencies", omNs);
        fmt.applyPattern("0.000E00");
        for (int i = 0; i < ((ModalSolution) solution).getNumberOfModes(); i++) {
          elmNaturalFrequencies.addChild(fac.createOMText(
              String.valueOf(fmt.format(((ModalSolution) solution).getNaturalFrequencies().getElement(i)))));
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
   * This Method fill a xml file with model attributes data.
   */
  public void fillFileFromModelTree() {
    try {
      // ***MODEL TREE***
      // Creating element "Model"
      elmModel = fac.createOMElement("Model", omNs);
      elmModel.addAttribute("class", "" + model.getClass().getSimpleName(), null);
      root.addChild(elmModel);
      docOutput = root;
    } catch (Exception e) {
      System.out.println("Error fill file from model atributes");
    }
  }

  /**
   * This Method fill a xml file with model attributes data.
   */
  public void fillFileFromNonLocalParameters() {
    try {
      OMElement elmDistFunc = fac.createOMElement("DistributionFunction", omNs);
      elmDistFunc.addAttribute("class",
          "" + ((NonLocalFemModel) model).getDistributionFunction().getClass().getSimpleName(), null);
      elmDistFunc.addAttribute("label", "" + "alpha", null);

      DistributionFunction distFunc = ((NonLocalFemModel) model).getDistributionFunction();

      // Creating element "DimL"
      OMElement elmDimL = fac.createOMElement("DimL", omNs);
      elmDimL.addChild(fac.createOMText(String.valueOf(distFunc.getDimL())));
      elmDistFunc.addChild(elmDimL);

      // Creating element "Constant"
      OMElement elmCons = fac.createOMElement("Constant", omNs);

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
        // TODO
      } else if (distFunc instanceof ConstantDistribution) {
        // TODO
      }

      // Creating element "NonLocalParameters"
      OMElement elmNonLocalParameters = fac.createOMElement("NonLocalParameters", omNs);
      elmNonLocalParameters.addChild(elmDistFunc);

      elmModel.addChild(elmNonLocalParameters);

      docOutput = root;

    } catch (Exception e) {
      System.out.println("Error fill file from model atributes");
    }
  }

  /**
   * This Method fill a xml file with model attributes data.
   */
  public void fillFileFromProblemDriver() {
    try {
      // Creating element "ProblemDriver"
      OMElement elmProblemDriver = fac.createOMElement("ProblemDriver", omNs);
      if (model instanceof BemModel) {
        elmProblemDriver.addChild(fac.createOMText(String.valueOf(model.getProblemDriver().getLabel())));
      } else {
        elmProblemDriver
            .addChild(fac.createOMText(String.valueOf(model.getProblemDriver().getClass().getSimpleName())));
      }

      elmModel.addChild(elmProblemDriver);
      docOutput = root;
    } catch (Exception e) {
      System.out.println("Error fill file from model atributes");
    }
  }

  /**
   * This Method fill a xml file with model attributes data.
   */
  public void fillFileFromGlobalAnalysisModel() {
    try {
      // Creating element "GlobalAnalysisModel"
      OMElement elmGlobalAnalysisModel = fac.createOMElement("GlobalAnalysisModel", omNs);
      elmGlobalAnalysisModel
          .addChild(fac.createOMText(String.valueOf(model.getGlobalAnalysisModel().getClass().getSimpleName())));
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
      OMElement elmMaterialList = fac.createOMElement("MaterialList", omNs);
      elmModel.addChild(elmMaterialList);

      // Creating elements "Material"
      ListIterator<Material> materials = model.getMaterialsList().listIterator();
      while (materials.hasNext()) {
        material = materials.next();
        // Creating element "Material"
        OMElement elmMaterial = fac.createOMElement("Material", omNs);
        elmMaterial.addAttribute("class", "" + material.getClass().getSimpleName(), null);
        elmMaterial.addAttribute("label", "" + material.getLabel(), null);
        elmMaterialList.addChild(elmMaterial);

        if (material.getMaterialValues().containsKey(Material.ELASTICITY)) {
          // Creating element "Elasticity"
          OMElement elmElasticity = fac.createOMElement("Elasticity", omNs);
          elmElasticity.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.ELASTICITY))));
          elmMaterial.addChild(elmElasticity);
        }

        if (material.getMaterialValues().containsKey(Material.ELASTICITY22)) {
          // Creating element "Elasticity22"
          OMElement elmElasticity22 = fac.createOMElement("Elasticity22", omNs);
          elmElasticity22.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.ELASTICITY22))));
          elmMaterial.addChild(elmElasticity22);
        }

        if (material.getMaterialValues().containsKey(Material.ELASTICITY33)) {
          // Creating element "Elasticity33"
          OMElement elmElasticity33 = fac.createOMElement("Elasticity33", omNs);
          elmElasticity33.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.ELASTICITY33))));
          elmMaterial.addChild(elmElasticity33);
        }

        if (material.getMaterialValues().containsKey(Material.POISSON)) {
          // Creating element "Poisson"
          OMElement elmPoisson = fac.createOMElement("Poisson", omNs);
          elmPoisson.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON))));
          elmMaterial.addChild(elmPoisson);
        }

        if (material.getMaterialValues().containsKey(Material.POISSON12)) {
          // Creating element "Poisson12"
          OMElement elmPoisson12 = fac.createOMElement("Poisson12", omNs);
          elmPoisson12.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON12))));
          elmMaterial.addChild(elmPoisson12);
        }

        if (material.getMaterialValues().containsKey(Material.POISSON13)) {
          // Creating element "Poisson13"
          OMElement elmPoisson13 = fac.createOMElement("Poisson13", omNs);
          elmPoisson13.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON13))));
          elmMaterial.addChild(elmPoisson13);
        }

        if (material.getMaterialValues().containsKey(Material.POISSON21)) {
          // Creating element "Poisson21"
          OMElement elmPoisson21 = fac.createOMElement("Poisson21", omNs);
          elmPoisson21.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON21))));
          elmMaterial.addChild(elmPoisson21);
        }

        if (material.getMaterialValues().containsKey(Material.POISSON23)) {
          // Creating element "Poisson23"
          OMElement elmPoisson23 = fac.createOMElement("Poisson23", omNs);
          elmPoisson23.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON23))));
          elmMaterial.addChild(elmPoisson23);
        }

        if (material.getMaterialValues().containsKey(Material.POISSON31)) {
          // Creating element "Poisson31"
          OMElement elmPoisson31 = fac.createOMElement("Poisson31", omNs);
          elmPoisson31.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON31))));
          elmMaterial.addChild(elmPoisson31);
        }

        if (material.getMaterialValues().containsKey(Material.POISSON32)) {
          // Creating element "Poisson32"
          OMElement elmPoisson32 = fac.createOMElement("Poisson32", omNs);
          elmPoisson32.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON32))));
          elmMaterial.addChild(elmPoisson32);
        }

        if (material.getMaterialValues().containsKey(Material.SHEAR_MODULUS)) {
          // Creating element "ShearModulus"
          OMElement elmShearModulus = fac.createOMElement("ShearModulus", omNs);
          elmShearModulus
              .addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.SHEAR_MODULUS))));
          elmMaterial.addChild(elmShearModulus);
        }

        if (material.getMaterialValues().containsKey(Material.SHEAR_MODULUS13)) {
          // Creating element "ShearModulus13"
          OMElement elmShearModulus13 = fac.createOMElement("ShearModulus13", omNs);
          elmShearModulus13
              .addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.SHEAR_MODULUS13))));
          elmMaterial.addChild(elmShearModulus13);
        }

        if (material.getMaterialValues().containsKey(Material.SHEAR_MODULUS23)) {
          // Creating element "ShearModulus23"
          OMElement elmShearModulus23 = fac.createOMElement("ShearModulus23", omNs);
          elmShearModulus23
              .addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.SHEAR_MODULUS23))));
          elmMaterial.addChild(elmShearModulus23);
        }

        if (material.getMaterialValues().containsKey(Material.SHEAR_FACTOR)) {
          // Creating element "ShearFactor"
          OMElement elmShearFactor = fac.createOMElement("ShearFactor", omNs);
          elmShearFactor.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.SHEAR_FACTOR))));
          elmMaterial.addChild(elmShearFactor);
        }

        if (material.getMaterialValues().containsKey(Material.THERMAL_COEFF)) {
          // Creating element "ThermalCoeff"
          OMElement elmThermalCoeff = fac.createOMElement("ThermalCoeff", omNs);
          elmThermalCoeff
              .addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.THERMAL_COEFF))));
          elmMaterial.addChild(elmThermalCoeff);
        }

        if (material.getMaterialValues().containsKey(Material.DENSITY)) {
          // Creating element "Density"
          OMElement elmDensity = fac.createOMElement("Density", omNs);
          elmDensity.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.DENSITY))));
          elmMaterial.addChild(elmDensity);
        }

        if (material.getMaterialValues().containsKey(Material.DAMPING_FACTOR)) {
          // Creating element "DampingFactor"
          OMElement elmDamping = fac.createOMElement("DampingFactor", omNs);
          elmDamping.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.DAMPING_FACTOR))));
          elmMaterial.addChild(elmDamping);
        }

        if (material.getMaterialValues().containsKey(ElastoPlasticMaterial.YIELDING)) {
          // Creating element "Yielding"
          OMElement elmYielding = fac.createOMElement("Yielding", omNs);
          elmYielding.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Steel.YIELDING))));
          elmMaterial.addChild(elmYielding);
        }

        if (material.getMaterialValues().containsKey(ElastoPlasticMaterial.HARDENING_MODULUS)) {
          // Creating element "HardeningModulus"
          OMElement elmHardeningModulus = fac.createOMElement("HardeningModulus", omNs);
          elmHardeningModulus.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS))));
          elmMaterial.addChild(elmHardeningModulus);
        }

        if (material.getMaterialValues().containsKey(ElastoPlasticMaterial.KINEMATIC_HARDENING_MODULUS)) {
          // Creating element "HardeningModulus"
          OMElement elmKinematicHardeningModulus = fac.createOMElement("KinematicModulus", omNs);
          elmKinematicHardeningModulus.addChild(fac.createOMText(
              String.valueOf(material.getMaterialValues(ElastoPlasticMaterial.KINEMATIC_HARDENING_MODULUS))));
          elmMaterial.addChild(elmKinematicHardeningModulus);
        }

        if (material.getMaterialValues().containsKey(DruckerPrager.FRICTIONAL_ANGLE)) {
          // Creating element "HardeningModulus"
          OMElement elmFrictional = fac.createOMElement("Frictional", omNs);
          elmFrictional
              .addChild(fac.createOMText(String.valueOf(material.getMaterialValues(DruckerPrager.FRICTIONAL_ANGLE))));
          elmMaterial.addChild(elmFrictional);
        }

        if (material.getMaterialValues().containsKey(DruckerPrager.DILATANCY_ANGLE)) {
          // Creating element "HardeningModulus"
          OMElement elmDilatancy = fac.createOMElement("Dilatancy", omNs);
          elmDilatancy
              .addChild(fac.createOMText(String.valueOf(material.getMaterialValues(DruckerPrager.DILATANCY_ANGLE))));
          elmMaterial.addChild(elmDilatancy);
        }

        if (material.getMaterialValues().containsKey(DruckerPrager.MOHR_COULOMB_APROX)) {
          // Creating element "HardeningModulus"
          OMElement elmAproach = fac.createOMElement("MC_Aproach", omNs);
          elmAproach
              .addChild(fac.createOMText(String.valueOf(material.getMaterialValues(DruckerPrager.MOHR_COULOMB_APROX))));
          elmMaterial.addChild(elmAproach);
        }

        if (material.getMaterialValues().containsKey(Ottosen.F_CM)) {
          // Creating element "HardeningModulus"
          OMElement elmfcm = fac.createOMElement("Fcm", omNs);
          elmfcm.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Ottosen.F_CM))));
          elmMaterial.addChild(elmfcm);
        }

        if (material.getMaterialValues().containsKey(Ottosen.F_CTM)) {
          // Creating element "HardeningModulus"
          OMElement elmfctm = fac.createOMElement("Fctm", omNs);
          elmfctm.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Ottosen.F_CTM))));
          elmMaterial.addChild(elmfctm);
        }

        if (material.getMaterialValues().containsKey(Ottosen.CALIBRATION)) {
          // Creating element "HardeningModulus"
          OMElement elmcalibra = fac.createOMElement("Calibration", omNs);
          elmcalibra.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Ottosen.CALIBRATION))));
          elmMaterial.addChild(elmcalibra);
        }

        if (material.getMaterialValues().containsKey(Concrete.F_CK)) {
          // Creating element "Fck"
          OMElement elmFck = fac.createOMElement("Fck", omNs);
          elmFck.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.F_CK))));
          elmMaterial.addChild(elmFck);
        }

        if (material.getMaterialValues().containsKey(Concrete.F_C)) {
          // Creating element "Fc"
          OMElement elmFc = fac.createOMElement("Fc", omNs);
          elmFc.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.F_C))));
          elmMaterial.addChild(elmFc);
        }

        if (material.getMaterialValues().containsKey(Concrete.F_T)) {
          // Creating element "Ft"
          OMElement elmFt = fac.createOMElement("Ft", omNs);
          elmFt.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.F_T))));
          elmMaterial.addChild(elmFt);
        }

        if (material.getMaterialValues().containsKey(Concrete.E_C)) {
          // Creating element "ec"
          OMElement elmec = fac.createOMElement("ec", omNs);
          elmec.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E_C))));
          elmMaterial.addChild(elmec);
        }

        if (material.getMaterialValues().containsKey(Concrete.E_T)) {
          // Creating element "et"
          OMElement elmet = fac.createOMElement("et", omNs);
          elmet.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E_T))));
          elmMaterial.addChild(elmet);
        }

        if (material.getMaterialValues().containsKey(Concrete.E0)) {
          // Creating element "E0"
          OMElement elmE0 = fac.createOMElement("E0", omNs);
          elmE0.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E0))));
          elmMaterial.addChild(elmE0);
        }

        if (material.getMaterialValues().containsKey(Concrete.E_S)) {
          // Creating element "Es"
          OMElement elmEs = fac.createOMElement("Es", omNs);
          elmEs.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E_S))));
          elmMaterial.addChild(elmEs);
        }

        if (material.getMaterialValues().containsKey(PseudoRankineDamage.SURFACE_SHAPE)) {
          // Creating element "SurfaceShape"
          OMElement elmgf = fac.createOMElement("SurfaceShape", omNs);
          elmgf.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(PseudoRankineDamage.SURFACE_SHAPE))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(Concrete.GF)) {
          // Creating element "gf"
          OMElement elmgf = fac.createOMElement("gf", omNs);
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.GF))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.H)) {
          // Creating element "LC" comprimento caracteristico
          OMElement elmgf = fac.createOMElement("LC", omNs);
          elmgf.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.H))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.BTH)) {
          // Creating element "Bth" fator de retencao ao cisalhamento
          OMElement elmgf = fac.createOMElement("Bth", omNs);
          elmgf.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.BTH))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(MazarsMaterial.ALPHA_T)) {
          OMElement elmgf = fac.createOMElement("Aph_T", omNs);
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MazarsMaterial.ALPHA_T))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(MazarsMaterial.ALPHA_C)) {
          OMElement elmgf = fac.createOMElement("Aph_C", omNs);
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MazarsMaterial.ALPHA_C))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(MazarsMaterial.BETHA_T)) {
          OMElement elmgf = fac.createOMElement("Betha_T", omNs);
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MazarsMaterial.BETHA_T))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(MazarsMaterial.BETHA_C)) {
          OMElement elmgf = fac.createOMElement("Betha_C", omNs);
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MazarsMaterial.BETHA_C))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(ExponentialDamage.KAPPA_0)) {
          OMElement elmgf = fac.createOMElement("KAPPA_0", omNs);
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ExponentialDamage.KAPPA_0))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(ExponentialDamage.ALPHA)) {
          OMElement elmgf = fac.createOMElement("Aph", omNs);
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ExponentialDamage.ALPHA))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(ExponentialDamage.BETHA)) {
          OMElement elmgf = fac.createOMElement("Betha", omNs);
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ExponentialDamage.BETHA))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(ExponentialSoftening.KAPPA_F)) {
          OMElement elmgf = fac.createOMElement("KAPPA_F", omNs);
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ExponentialSoftening.KAPPA_F))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(Concrete.BETA)) {
          // Creating element "Beta"
          OMElement elmBeta = fac.createOMElement("BETA", omNs);
          elmBeta.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.BETA))));
          elmMaterial.addChild(elmBeta);
        }

        if (material.getMaterialValues().containsKey(Concrete.E_C0)) {
          // Creating element "Ec0"
          OMElement elmEc0 = fac.createOMElement("Ec0", omNs);
          elmEc0.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E_C0))));
          elmMaterial.addChild(elmEc0);
        }
        if (material.getMaterialValues().containsKey(Concrete.E_CM)) {
          // Creating element "Ecm"
          OMElement elmEcm = fac.createOMElement("Ecm", omNs);
          elmEcm.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E_CM))));
          elmMaterial.addChild(elmEcm);
        }

        if (material.getMaterialValues().containsKey(Concrete.F_CM)) {
          // Creating element "Fcm"
          OMElement elmFcm = fac.createOMElement("Fcm", omNs);
          elmFcm.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.F_CM))));
          elmMaterial.addChild(elmFcm);
        }

        if (material.getMaterialValues().containsKey(Concrete.D_C1)) {
          // Creating element "Dc1"
          OMElement elmDc1 = fac.createOMElement("Dc1", omNs);
          elmDc1.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.D_C1))));
          elmMaterial.addChild(elmDc1);
        }

        if (material.getMaterialValues().containsKey(Concrete.D_CU)) {
          // Creating element "Dcu"
          OMElement elmDcu = fac.createOMElement("Dcu", omNs);
          elmDcu.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.D_CU))));
          elmMaterial.addChild(elmDcu);
        }

        if (material.getMaterialValues().containsKey(MicromorphicMaterial.LENGTH_BENDING)) {
          // Creating element "LengthBending"
          OMElement elmLengthBending = fac.createOMElement("LengthBending", omNs);
          elmLengthBending.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING))));
          elmMaterial.addChild(elmLengthBending);
        }

        if (material.getMaterialValues().containsKey(MicromorphicMaterial.LENGTH_TORSION)) {
          // Creating element "LengthTorsion"
          OMElement elmLengthTorsion = fac.createOMElement("LengthTorsion", omNs);
          elmLengthTorsion.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION))));
          elmMaterial.addChild(elmLengthTorsion);
        }

        if (material.getMaterialValues().containsKey(MicromorphicMaterial.ALPHA)) {
          // Creating element "Alpha"
          OMElement elmAlpha = fac.createOMElement("Alpha", omNs);
          elmAlpha.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.ALPHA))));
          elmMaterial.addChild(elmAlpha);
        }

        if (material.getMaterialValues().containsKey(MicromorphicMaterial.ETA)) {
          // Creating element "Eta"
          OMElement elmEta = fac.createOMElement("Eta", omNs);
          elmEta.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.ETA))));
          elmMaterial.addChild(elmEta);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.A1)) {
          // Creating element "a1"
          OMElement elmA1 = fac.createOMElement("a1", omNs);
          elmA1.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.A1))));
          elmMaterial.addChild(elmA1);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.P1)) {
          // Creating element "p1"
          OMElement elmP1 = fac.createOMElement("p1", omNs);
          elmP1.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.P1))));
          elmMaterial.addChild(elmP1);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.A)) {
          // Creating element "a"
          OMElement elmA = fac.createOMElement("a", omNs);
          elmA.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.A))));
          elmMaterial.addChild(elmA);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.B)) {
          // Creating element "b"
          OMElement elmB = fac.createOMElement("b", omNs);
          elmB.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.B))));
          elmMaterial.addChild(elmB);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.P)) {
          // Creating element "p"
          OMElement elmP = fac.createOMElement("p", omNs);
          elmP.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.P))));
          elmMaterial.addChild(elmP);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.Q)) {
          // Creating element "q"
          OMElement elmQ = fac.createOMElement("q", omNs);
          elmQ.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.Q))));
          elmMaterial.addChild(elmQ);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.A2)) {
          // Creating element "a2"
          OMElement elmA2 = fac.createOMElement("a2", omNs);
          elmA2.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.A2))));
          elmMaterial.addChild(elmA2);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.P2)) {
          // Creating element "p2"
          OMElement elmP2 = fac.createOMElement("p2", omNs);
          elmP2.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.P2))));
          elmMaterial.addChild(elmP2);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.A3)) {
          // Creating element "a3"
          OMElement elmA3 = fac.createOMElement("a3", omNs);
          elmA3.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.A3))));
          elmMaterial.addChild(elmA3);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.P3)) {
          // Creating element "p3"
          OMElement elmP3 = fac.createOMElement("p3", omNs);
          elmP3.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.P3))));
          elmMaterial.addChild(elmP3);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.ETAO)) {
          // Creating element "etaO"
          OMElement elmEtaO = fac.createOMElement("etaO", omNs);
          elmEtaO.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.ETAO))));
          elmMaterial.addChild(elmEtaO);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.KA)) {
          // Creating element "ka"
          OMElement elmka = fac.createOMElement("ka", omNs);
          elmka.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.KA))));
          elmMaterial.addChild(elmka);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.A30)) {
          // Creating element "a3O"
          OMElement elma3O = fac.createOMElement("a30", omNs);
          elma3O.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.A30))));
          elmMaterial.addChild(elma3O);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.ALFA)) {
          // Creating element "alfa"
          OMElement elmalfa = fac.createOMElement("Alfa", omNs);
          elmalfa.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.ALFA))));
          elmMaterial.addChild(elmalfa);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.BETA)) {
          // Creating element "beta"
          OMElement elmbeta = fac.createOMElement("Beta", omNs);
          elmbeta.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.BETA))));
          elmMaterial.addChild(elmbeta);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.KO)) {
          // Creating element "k0"
          OMElement elmk0 = fac.createOMElement("K0", omNs);
          elmk0.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.KO))));
          elmMaterial.addChild(elmk0);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.RATIO)) {
          // Creating element "ratio"
          OMElement elmratio = fac.createOMElement("Ratio", omNs);
          elmratio.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.RATIO))));
          elmMaterial.addChild(elmratio);
        }

        if (material.getMaterialValues().containsKey(MicromorphicMaterial.C)) {
          // Creating element "C"
          OMElement elmC = fac.createOMElement("C", omNs);
          elmC.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.C))));
          elmMaterial.addChild(elmC);
        }

        if (material.getMaterialValues().containsKey(MicromorphicMaterial.H)) {
          // Creating element "H"
          OMElement elmH = fac.createOMElement("H", omNs);
          elmH.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.H))));
          elmMaterial.addChild(elmH);
        }

        if (material.getMaterialValues().containsKey(MicromorphicMaterial.LENGTH_TENSION)) {
          // Creating element "LengthTension"
          OMElement elmLengthTension = fac.createOMElement("LengthTension", omNs);
          elmLengthTension.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.LENGTH_TENSION))));
          elmMaterial.addChild(elmLengthTension);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.ALFA_STRAIN)) {
          // Creating element "AlfaStrainMic"
          OMElement elmAlfaStrainMic = fac.createOMElement("AlfaStrainMic", omNs);
          elmAlfaStrainMic.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN))));
          elmMaterial.addChild(elmAlfaStrainMic);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.ALFA_CURVATURE)) {
          // Creating element "AlfaCurvature"
          OMElement elmAlfaCurvature = fac.createOMElement("AlfaCurvature", omNs);
          elmAlfaCurvature.addChild(fac
              .createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_CURVATURE))));
          elmMaterial.addChild(elmAlfaCurvature);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_GRAD)) {
          // Creating element "AlfaMicroexpansionGrad"
          OMElement elmAlfaMicroexpansionGrad = fac.createOMElement("AlfaMicroexpansionGrad", omNs);
          elmAlfaMicroexpansionGrad.addChild(fac.createOMText(
              String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_GRAD))));
          elmMaterial.addChild(elmAlfaMicroexpansionGrad);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.BETA_STRAIN)) {
          // Creating element "BetaStrainMic"
          OMElement elmBetaStrainMic = fac.createOMElement("BetaStrainMic", omNs);
          elmBetaStrainMic.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN))));
          elmMaterial.addChild(elmBetaStrainMic);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.BETA_CURVATURE)) {
          // Creating element "BetaCurvature"
          OMElement elmBetaCurvature = fac.createOMElement("BetaCurvature", omNs);
          elmBetaCurvature.addChild(fac
              .createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.BETA_CURVATURE))));
          elmMaterial.addChild(elmBetaCurvature);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_GRAD)) {
          // Creating element "BetaMicroexpansionGrad"
          OMElement elmBetaMicroexpansionGrad = fac.createOMElement("BetaMicroexpansionGrad", omNs);
          elmBetaMicroexpansionGrad.addChild(fac.createOMText(
              String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_GRAD))));
          elmMaterial.addChild(elmBetaMicroexpansionGrad);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.KO_STRAIN)) {
          // Creating element "k0StrainMic"
          OMElement elmk0StrainMic = fac.createOMElement("k0StrainMic", omNs);
          elmk0StrainMic.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN))));
          elmMaterial.addChild(elmk0StrainMic);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.KO_CURVATURE)) {
          // Creating element "k0Curvature"
          OMElement elmk0Curvature = fac.createOMElement("k0Curvature", omNs);
          elmk0Curvature.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE))));
          elmMaterial.addChild(elmk0Curvature);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD)) {
          // Creating element "k0MicroexpansionGrad"
          OMElement elmk0MicroexpansionGrad = fac.createOMElement("k0MicroexpansionGrad", omNs);
          elmk0MicroexpansionGrad.addChild(fac.createOMText(
              String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD))));
          elmMaterial.addChild(elmk0MicroexpansionGrad);
        }
        if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.ALFA_STRAIN)) {
          // Creating element "AlfaStrain"
          OMElement elmAlfaStrain = fac.createOMElement("AlfaStrain", omNs);
          elmAlfaStrain.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.ALFA_STRAIN))));
          elmMaterial.addChild(elmAlfaStrain);
        }
        if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.ALFA_CURVATURE)) {
          // Creating element "AlfaCurvature"
          OMElement elmAlfaCurvature = fac.createOMElement("AlfaCurvature", omNs);
          elmAlfaCurvature.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.ALFA_CURVATURE))));
          elmMaterial.addChild(elmAlfaCurvature);
        }
        if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.BETA_STRAIN)) {
          // Creating element "BetaStrain"
          OMElement elmBetaStrain = fac.createOMElement("BetaStrain", omNs);
          elmBetaStrain.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.BETA_STRAIN))));
          elmMaterial.addChild(elmBetaStrain);
        }
        if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.BETA_CURVATURE)) {
          // Creating element "BetaCurvature"
          OMElement elmBetaCurvature = fac.createOMElement("BetaCurvature", omNs);
          elmBetaCurvature.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.BETA_CURVATURE))));
          elmMaterial.addChild(elmBetaCurvature);
        }
        if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.KO_STRAIN)) {
          // Creating element "k0Strain"
          OMElement elmk0Strain = fac.createOMElement("k0Strain", omNs);
          elmk0Strain
              .addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.KO_STRAIN))));
          elmMaterial.addChild(elmk0Strain);
        }
        if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.KO_CURVATURE)) {
          // Creating element "k0Curvature"
          OMElement elmk0Curvature = fac.createOMElement("k0Curvature", omNs);
          elmk0Curvature.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.KO_CURVATURE))));
          elmMaterial.addChild(elmk0Curvature);
        }

        if (material.getMaterialValues().containsKey(BidissipativeMaterial.A_T)) {
          OMElement elmMatPar = fac.createOMElement("at", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.A_T))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.B_T)) {
          OMElement elmMatPar = fac.createOMElement("bt", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.B_T))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.KA_T)) {
          OMElement elmMatPar = fac.createOMElement("kat", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.KA_T))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.A_C)) {
          OMElement elmMatPar = fac.createOMElement("ac", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.A_C))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.B_C)) {
          OMElement elmMatPar = fac.createOMElement("bc", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.B_C))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.KA_C)) {
          OMElement elmMatPar = fac.createOMElement("kac", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.KA_C))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.F_T_0)) {
          OMElement elmMatPar = fac.createOMElement("ft0", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.F_T_0))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.F_C_0)) {
          OMElement elmMatPar = fac.createOMElement("fc0", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.F_C_0))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.F_T_E)) {
          OMElement elmMatPar = fac.createOMElement("fte", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.F_T_E))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.F_C_E)) {
          OMElement elmMatPar = fac.createOMElement("fce", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.F_C_E))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.D_T_0)) {
          OMElement elmMatPar = fac.createOMElement("Dt0", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.D_T_0))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.D_C_0)) {
          OMElement elmMatPar = fac.createOMElement("Dc0", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.D_C_0))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.C_T)) {
          OMElement elmMatPar = fac.createOMElement("ct", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.C_T))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.C_C)) {
          OMElement elmMatPar = fac.createOMElement("cc", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.C_C))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.BTH_T)) {
          OMElement elmMatPar = fac.createOMElement("btht", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.BTH_T))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.BTH_C)) {
          OMElement elmMatPar = fac.createOMElement("bthc", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.BTH_C))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(LemaitreMaterial.CONSTANT_R)) {
          OMElement elmMatPar = fac.createOMElement("CONSTANT_R", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(LemaitreMaterial.CONSTANT_R))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(LemaitreMaterial.CONSTANT_S)) {
          OMElement elmMatPar = fac.createOMElement("CONSTANT_S", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(LemaitreMaterial.CONSTANT_S))));
          elmMaterial.addChild(elmMatPar);
        }

        if (material.getMaterialValues().containsKey(DeVreeMaterial.K_R)) {
          OMElement elmMatPar = fac.createOMElement("Kr", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(DeVreeMaterial.K_R))));
          elmMaterial.addChild(elmMatPar);
        }

        if (material instanceof LeukartRammMaterial) {
          OMElement elmTagDamLaw = fac.createOMElement("LeukartDamageLaw", omNs);
          elmTagDamLaw.addAttribute("class",
              "" + ((LeukartRammMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmTagDamLaw);

          InelasticLaw damLaw = ((LeukartRammMaterial) material).getDamageLaw();
          fillFileFromInelasticDamageLaw(elmTagDamLaw, material, damLaw);
        }

        if (material instanceof LemaitreMaterial) {
          OMElement elmHardLaw = fac.createOMElement("HardeningLaw", omNs);
          elmHardLaw.addAttribute("class",
              "" + ((LemaitreMaterial) material).getInelasticLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmHardLaw);

          InelasticLaw inelasticLaw = ((LemaitreMaterial) material).getInelasticLaw();
          fillFileFromInelasticDamageLaw(elmHardLaw, material, inelasticLaw);
        }

        if (material instanceof VonMises) {
          OMElement elmHardLaw = fac.createOMElement("HardeningLaw", omNs);
          elmHardLaw.addAttribute("class", "" + ((VonMises) material).getInelasticLaw().getClass().getSimpleName(),
              null);
          elmMaterial.addChild(elmHardLaw);

          InelasticLaw inelasticLaw = ((VonMises) material).getInelasticLaw();
          fillFileFromInelasticDamageLaw(elmHardLaw, material, inelasticLaw);
        }

        if (material instanceof DruckerPrager) {
          OMElement elmHardLaw = fac.createOMElement("HardeningLaw", omNs);
          elmHardLaw.addAttribute("class", "" + ((DruckerPrager) material).getInelasticLaw().getClass().getSimpleName(),
              null);
          elmMaterial.addChild(elmHardLaw);

          InelasticLaw inelasticLaw = ((DruckerPrager) material).getInelasticLaw();
          fillFileFromInelasticDamageLaw(elmHardLaw, material, inelasticLaw);
        }

        if (material instanceof Ottosen) {
          OMElement elmHardLaw = fac.createOMElement("HardeningLaw", omNs);
          elmHardLaw.addAttribute("class", "" + ((Ottosen) material).getInelasticLaw().getClass().getSimpleName(),
              null);
          elmMaterial.addChild(elmHardLaw);

          InelasticLaw inelasticLaw = ((Ottosen) material).getInelasticLaw();
          fillFileFromInelasticDamageLaw(elmHardLaw, material, inelasticLaw);
        }

        if (material instanceof PolarVonMises) {
          OMElement elmHardLaw = fac.createOMElement("HardeningLaw", omNs);
          elmHardLaw.addAttribute("class", "" + ((PolarVonMises) material).getInelasticLaw().getClass().getSimpleName(),
              null);
          elmMaterial.addChild(elmHardLaw);

          InelasticLaw inelasticLaw = ((PolarVonMises) material).getInelasticLaw();
          fillFileFromInelasticDamageLaw(elmHardLaw, material, inelasticLaw);
        }

        if (material instanceof DeBorstMaterial) {
          OMElement elmTagDamLaw = fac.createOMElement("DamageLaw", omNs);
          elmTagDamLaw.addAttribute("class",
              "" + ((DeBorstMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmTagDamLaw);

          InelasticLaw damLaw = ((DeBorstMaterial) material).getDamageLaw();
          fillFileFromInelasticDamageLaw(elmTagDamLaw, material, damLaw);
        }

        if (material instanceof ThermoForceMaterial) {
          OMElement elmTagDamLaw = fac.createOMElement("ThermoForceDamageLaw", omNs);
          elmTagDamLaw.addAttribute("class",
              "" + ((ThermoForceMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmTagDamLaw);

          InelasticLaw damLaw = ((ThermoForceMaterial) material).getDamageLaw();
          fillFileFromInelasticDamageLaw(elmTagDamLaw, material, damLaw);
        }

        if (material instanceof IfiMaterial) {
          OMElement elmTagDamLaw = fac.createOMElement("IFIDamageLaw", omNs);
          elmTagDamLaw.addAttribute("class", "" + ((IfiMaterial) material).getDamageLaw().getClass().getSimpleName(),
              null);
          elmMaterial.addChild(elmTagDamLaw);

          InelasticLaw damLaw = ((IfiMaterial) material).getDamageLaw();
          fillFileFromInelasticDamageLaw(elmTagDamLaw, material, damLaw);
        }

        if (material instanceof SimoJuMaterial) {
          OMElement elmTagDamLaw = fac.createOMElement("SimoJuDamageLaw", omNs);
          elmTagDamLaw.addAttribute("class", "" + ((SimoJuMaterial) material).getDamageLaw().getClass().getSimpleName(),
              null);
          elmMaterial.addChild(elmTagDamLaw);

          InelasticLaw damLaw = ((SimoJuMaterial) material).getDamageLaw();
          fillFileFromInelasticDamageLaw(elmTagDamLaw, material, damLaw);
        }

        if (material instanceof JuMaterial) {
          OMElement elmTagDamLaw = fac.createOMElement("JuDamageLaw", omNs);
          elmTagDamLaw.addAttribute("class", "" + ((JuMaterial) material).getDamageLaw().getClass().getSimpleName(),
              null);
          elmMaterial.addChild(elmTagDamLaw);

          InelasticLaw damLaw = ((JuMaterial) material).getDamageLaw();
          fillFileFromInelasticDamageLaw(elmTagDamLaw, material, damLaw);
        }

        if (material instanceof MazarsMaterial) {
          OMElement elmTagDamLaw = fac.createOMElement("MazarsDamageLaw", omNs);
          elmTagDamLaw.addAttribute("class", "" + ((MazarsMaterial) material).getDamageLaw().getClass().getSimpleName(),
              null);
          elmMaterial.addChild(elmTagDamLaw);

          InelasticLaw damLaw = ((MazarsMaterial) material).getDamageLaw();
          fillFileFromInelasticDamageLaw(elmTagDamLaw, material, damLaw);
        }

        if (material instanceof MazarsLemaitreMaterial) {
          OMElement elmTagDamLaw = fac.createOMElement("MazarsLemaitreDamageLaw", omNs);
          elmTagDamLaw.addAttribute("class",
              "" + ((MazarsLemaitreMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmTagDamLaw);

          InelasticLaw damLaw = ((MazarsLemaitreMaterial) material).getDamageLaw();
          fillFileFromInelasticDamageLaw(elmTagDamLaw, material, damLaw);
        }

        if (material instanceof DeVreeMaterial) {
          OMElement elmTagDamLaw = fac.createOMElement("DeVreeDamageLaw", omNs);
          elmTagDamLaw.addAttribute("class", "" + ((DeVreeMaterial) material).getDamageLaw().getClass().getSimpleName(),
              null);
          elmMaterial.addChild(elmTagDamLaw);

          InelasticLaw damLaw = ((DeVreeMaterial) material).getDamageLaw();
          fillFileFromInelasticDamageLaw(elmTagDamLaw, material, damLaw);
        }

        if (material instanceof LemaitreChabocheMaterial) {
          OMElement elmTagDamLaw = fac.createOMElement("LemaitreChabocheDamageLaw", omNs);
          elmTagDamLaw.addAttribute("class",
              "" + ((LemaitreChabocheMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmTagDamLaw);

          InelasticLaw damLaw = ((LemaitreChabocheMaterial) material).getDamageLaw();
          fillFileFromInelasticDamageLaw(elmTagDamLaw, material, damLaw);
        }

        if (material instanceof VolumetricMaterial || material instanceof VolumetricDeviatoricMaterial) {
          // Tension
          OMElement elmTensionDamLaw = fac.createOMElement("VolumetricTensionEvolution", omNs);
          elmTensionDamLaw.addAttribute("class",
              "" + ((VolumetricMaterial) material).getVolumetricTensionLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmTensionDamLaw);
          InelasticLaw tensionDamLaw = ((VolumetricMaterial) material).getVolumetricTensionLaw();
          fillFileFromInelasticDamageLaw(elmTensionDamLaw, material, tensionDamLaw);

          // Compression
          OMElement elmCompressionDamLaw = fac.createOMElement("VolumetricCompressionEvolution", omNs);
          elmCompressionDamLaw.addAttribute("class",
              "" + ((VolumetricMaterial) material).getVolumetricCompressionLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmCompressionDamLaw);
          InelasticLaw compressionDamLaw = ((VolumetricMaterial) material).getVolumetricCompressionLaw();
          fillFileFromInelasticDamageLaw(elmCompressionDamLaw, material, compressionDamLaw);

          // Deviatoric
          if (material instanceof VolumetricDeviatoricMaterial) {
            OMElement elmDeviatoricDamLaw = fac.createOMElement("DeviatoricEvolution", omNs);
            elmDeviatoricDamLaw.addAttribute("class",
                "" + ((VolumetricDeviatoricMaterial) material).getDeviatoricLaw().getClass().getSimpleName(), null);
            elmMaterial.addChild(elmDeviatoricDamLaw);
            InelasticLaw deviatoricDamLaw = ((VolumetricDeviatoricMaterial) material).getDeviatoricLaw();
            fillFileFromInelasticDamageLaw(elmDeviatoricDamLaw, material, deviatoricDamLaw);
          }
        }

        if (material instanceof BondMaterial) {
          OMElement elmTagBondLawX = fac.createOMElement("BondLawX", omNs);
          elmTagBondLawX.addAttribute("class", "" + ((BondMaterial) material).getLawX().getClass().getSimpleName(),
              null);
          elmMaterial.addChild(elmTagBondLawX);
          BondLaw bondLawX = ((BondMaterial) material).getLawX();
          fillFileFromBondLaw(elmTagBondLawX, bondLawX);

          OMElement elmTagBondLawY = fac.createOMElement("BondLawY", omNs);
          elmTagBondLawY.addAttribute("class", "" + ((BondMaterial) material).getLawY().getClass().getSimpleName(),
              null);
          elmMaterial.addChild(elmTagBondLawY);
          BondLaw bondLawY = ((BondMaterial) material).getLawY();
          fillFileFromBondLaw(elmTagBondLawY, bondLawY);

          OMElement elmTagBondLawZ = fac.createOMElement("BondLawZ", omNs);
          elmTagBondLawZ.addAttribute("class", "" + ((BondMaterial) material).getLawZ().getClass().getSimpleName(),
              null);
          elmMaterial.addChild(elmTagBondLawZ);

          BondLaw bondLawZ = ((BondMaterial) material).getLawZ();
          fillFileFromBondLaw(elmTagBondLawZ, bondLawZ);

        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.E2)) {
          // Creating element "E2"
          OMElement elmE2 = fac.createOMElement("E2", omNs);
          elmE2.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.E2))));
          elmMaterial.addChild(elmE2);
        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.D_0_II)) {
          // Creating element "D_0_II"
          OMElement elmD0Ii = fac.createOMElement("D_0_II", omNs);
          elmD0Ii.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.D_0_II))));
          elmMaterial.addChild(elmD0Ii);
        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.T_U)) {
          // Creating element "tu"
          OMElement elmTu = fac.createOMElement("tu", omNs);
          elmTu.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.T_U))));
          elmMaterial.addChild(elmTu);
        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.GF_S)) {
          // Creating element "Gf_s"
          OMElement elmGfs = fac.createOMElement("Gf_s", omNs);
          elmGfs.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.GF_S))));
          elmMaterial.addChild(elmGfs);
        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.ALPHA)) {
          // Creating element "alpha"
          OMElement elmAlpha = fac.createOMElement("alpha", omNs);
          elmAlpha.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.ALPHA))));
          elmMaterial.addChild(elmAlpha);
        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.SP1)) {
          // Creating element "sp1"
          OMElement elmSP1 = fac.createOMElement("sp1", omNs);
          elmSP1.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.SP1))));
          elmMaterial.addChild(elmSP1);
        }

        if (material.getMaterialValues().containsKey(Concrete.F_T_R1)) {
          // Creating element "Ftr1"
          OMElement elmFtr1 = fac.createOMElement("Ftr1", omNs);
          elmFtr1.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.F_T_R1))));
          elmMaterial.addChild(elmFtr1);
        }

        if (material.getMaterialValues().containsKey(Concrete.F_T_R3)) {
          // Creating element "Ftr3"
          OMElement elmFtr3 = fac.createOMElement("Ftr3", omNs);
          elmFtr3.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.F_T_R3))));
          elmMaterial.addChild(elmFtr3);
        }

        if (material.getMaterialValues().containsKey(Concrete.L_C_S)) {
          // Creating element "lcs"
          OMElement elmLCs = fac.createOMElement("lcs", omNs);
          elmLCs.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.L_C_S))));
          elmMaterial.addChild(elmLCs);
        }

        if (material.getMaterialValues().containsKey(ConcreteCohesiveCrack.FRACTURE_ENERGY)) {
          // Creating element "FractureEnergy"
          OMElement elmFractureEnergy = fac.createOMElement("FractureEnergy", omNs);
          elmFractureEnergy.addChild(
              fac.createOMText(String.valueOf(material.getMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY))));
          elmMaterial.addChild(elmFractureEnergy);
        }

        if (material.getMaterialValues().containsKey(ConcreteCohesiveCrack.INITIAL_CRACK_SHEAR_STIFFNESS)) {
          // Creating element "InitialCrackShearStiffness"
          OMElement elmInitialCrackShearStiffness = fac.createOMElement("InitialCrackShearStiffness", omNs);
          elmInitialCrackShearStiffness.addChild(fac.createOMText(
              String.valueOf(material.getMaterialValues(ConcreteCohesiveCrack.INITIAL_CRACK_SHEAR_STIFFNESS))));
          elmMaterial.addChild(elmInitialCrackShearStiffness);
        }

        // if (material instanceof MomentCurvatureMaterial) {
        // OMElement elmTagBondLawX = fac.createOMElement("BondLawX",
        // omNs);
        // elmTagBondLawX.addAttribute("class", "" + ((BondMaterial)
        // material).getLawX().getClass().getSimpleName(), null);
        // elmMaterial.addChild(elmTagBondLawX);
        // BondLaw bondLawX = ((BondMaterial) material).getLawX();
        // fillFileFromBondLaw(elmTagBondLawX, bondLawX);
        //
        // OMElement elmMCLaw = fac.createOMElement("MomentCurvatureLaw",
        // omNs);
        // elmMCLaw.addAttribute("class", "" + ((MomentCurvatureMaterial)
        // material).getLawEA().getClass().getSimpleName(), null);
        // elmMaterial.addChild(elmMCLaw);
        //
        // BondLaw bondLawX = ((BondMaterial) material).getLawX();
        // fillFileFromBondLaw(elmTagBondLawX, bondLawX);
        //
        // InelasticLaw inelasticLaw = ((LemaitreMaterial)
        // material).getInelasticLaw();
        // fillFileFromInelasticDamageLaw(elmHardLaw, material, inelasticLaw);
        // }

      }

      docOutput = root;

    } catch (Exception e) {
      System.out.println("Error fill file from Material!");
    }

  }

  /**
   * fillFileFromInelasticDamageLaw.
   * 
   * @param elmTagILaw   Tags for inelastic law.
   * @param material     material
   * @param inelasticLaw inelastic law.
   */
  public void fillFileFromInelasticDamageLaw(OMElement elmTagILaw, Material material, InelasticLaw inelasticLaw) {
    OMElement elmIlv = fac.createOMElement("DamageLawVariables", omNs);
    if (inelasticLaw instanceof DamageLawExponential) {
      OMElement elmMatPar = fac.createOMElement("ALPHA", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawExponential) inelasticLaw).getAlpha())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("BETHA", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawExponential) inelasticLaw).getBetha())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("KAPPA", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawExponential) inelasticLaw).getKappa())));
      elmIlv.addChild(elmMatPar);
    }
    if (inelasticLaw instanceof DamageLawExponentialGeers) {
      OMElement elmMatPar = fac.createOMElement("n", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawExponentialGeers) inelasticLaw).getN())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("n1", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawExponentialGeers) inelasticLaw).getN1())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("n2", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawExponentialGeers) inelasticLaw).getN2())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("k0", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawExponentialGeers) inelasticLaw).getK0())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("cg", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawExponentialGeers) inelasticLaw).getCg())));
      elmIlv.addChild(elmMatPar);
    }
    if (inelasticLaw instanceof DamageLawContinuumPolynomial) {
      OMElement elmMatPar = fac.createOMElement("TLim", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawContinuumPolynomial) inelasticLaw).getTLim())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("DLim", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawContinuumPolynomial) inelasticLaw).getDLim())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("Eeq", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawContinuumPolynomial) inelasticLaw).getEeq())));
      elmIlv.addChild(elmMatPar);
    }
    if (inelasticLaw instanceof DamageLawPolynomial) {
      OMElement elmMatPar = fac.createOMElement("ALPHA", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPolynomial) inelasticLaw).getAlpha())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("BETHA", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPolynomial) inelasticLaw).getBetha())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("KAPPA", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPolynomial) inelasticLaw).getKappa())));
      elmIlv.addChild(elmMatPar);
    }
    if (inelasticLaw instanceof DamageLawLinearGeneral) {
      OMElement elmMatPar = fac.createOMElement("Kdl0", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawLinearGeneral) inelasticLaw).getK0())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("KdlF", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawLinearGeneral) inelasticLaw).getKf())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("FL", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawLinearGeneral) inelasticLaw).getFl())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("H", omNs);
      elmMatPar
          .addChild(fac.createOMText(String.valueOf(((DamageLawLinearGeneral) inelasticLaw).getInelasticModulus())));
      elmIlv.addChild(elmMatPar);
    }
    if (inelasticLaw instanceof DamageLawLinear) {
      OMElement elmMatPar = fac.createOMElement("Kdl0", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawLinear) inelasticLaw).getK0())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("KdlF", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawLinear) inelasticLaw).getKf())));
      elmIlv.addChild(elmMatPar);
    }
    if (inelasticLaw instanceof DamageLawBiLinear) {
      OMElement elmMatPar = fac.createOMElement("Kdbl0", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawBiLinear) inelasticLaw).getK0())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("KdblCR", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawBiLinear) inelasticLaw).getKcr())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("KdblU", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawBiLinear) inelasticLaw).getKu())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("Fdbl0", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawBiLinear) inelasticLaw).getF0())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("FdblCR", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawBiLinear) inelasticLaw).getFcr())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("FdblU", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawBiLinear) inelasticLaw).getFu())));
      elmIlv.addChild(elmMatPar);
    }
    if (inelasticLaw instanceof DamageLawPotential) {
      OMElement elmMatPar = fac.createOMElement("a", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPotential) inelasticLaw).getA())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("b", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPotential) inelasticLaw).getB())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("k0", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPotential) inelasticLaw).getK0())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("kf", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPotential) inelasticLaw).getKf())));
      elmIlv.addChild(elmMatPar);
    }
    if (inelasticLaw instanceof DamageLawPotentialSimplified) {
      OMElement elmMatPar = fac.createOMElement("a", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPotentialSimplified) inelasticLaw).getA())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("k0", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPotentialSimplified) inelasticLaw).getK0())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("kf", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPotentialSimplified) inelasticLaw).getKf())));
      elmIlv.addChild(elmMatPar);
    }
    if (inelasticLaw instanceof HardeningLawLinear) {
      elmIlv = fac.createOMElement("HardeningVariables", omNs);
      OMElement elmMatPar = fac.createOMElement("Yielding", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ElastoPlasticMaterial.YIELDING))));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("HardeningModulus", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawLinear) inelasticLaw).getInelaticModulus())));
      elmIlv.addChild(elmMatPar);
    }

    if (inelasticLaw instanceof HardeningLawExponential) {
      elmIlv = fac.createOMElement("HardeningVariables", omNs);
      OMElement elmMatPar = fac.createOMElement("Yielding", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ElastoPlasticMaterial.YIELDING))));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("ALPHA", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawExponential) inelasticLaw).getAlpha())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("BETHA", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawExponential) inelasticLaw).getBetha())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("KAPPA", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawExponential) inelasticLaw).getKappa())));
      elmIlv.addChild(elmMatPar);
    }
    if (inelasticLaw instanceof HardeningLawSouza) {
      elmIlv = fac.createOMElement("HardeningVariables", omNs);
      OMElement elmMatPar = fac.createOMElement("Yielding", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawSouza) inelasticLaw).getFy())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("a", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawSouza) inelasticLaw).getA())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("b", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawSouza) inelasticLaw).getB())));
      elmIlv.addChild(elmMatPar);
    }
    if (inelasticLaw instanceof HardeningLawPotential) {
      elmIlv = fac.createOMElement("HardeningVariables", omNs);
      OMElement elmMatPar = fac.createOMElement("Yielding", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawPotential) inelasticLaw).getFy())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("a", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawPotential) inelasticLaw).getA())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("b", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawPotential) inelasticLaw).getB())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("k0", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawPotential) inelasticLaw).getK0())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("n", omNs);
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawPotential) inelasticLaw).getN())));
      elmIlv.addChild(elmMatPar);
    }

    OMElement elmMatPar = fac.createOMElement("DamageThreshold", omNs);
    elmMatPar.addChild(fac.createOMText(String.valueOf(inelasticLaw.getDamageThreshold())));
    elmIlv.addChild(elmMatPar);

    elmTagILaw.addChild(elmIlv);
  }

  /**
   * fillFileFromBondLaw.
   * 
   * @param elmTagBondLaw omelement.
   * @param bondLaw       damage law
   */
  public void fillFileFromBondLaw(OMElement elmTagBondLaw, BondLaw bondLaw) {
    OMElement elmBlv = fac.createOMElement("BondLawVariables", omNs);
    if (bondLaw instanceof EligehausenBondLaw) {
      OMElement elmBondPar = fac.createOMElement("s1", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((EligehausenBondLaw) bondLaw).getS1())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("s2", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((EligehausenBondLaw) bondLaw).getS2())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("s3", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((EligehausenBondLaw) bondLaw).getS3())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("TauMax", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((EligehausenBondLaw) bondLaw).getTmax())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("TauF", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((EligehausenBondLaw) bondLaw).getTf())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("BOND_ALPHA", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((EligehausenBondLaw) bondLaw).getAlpha())));
      elmBlv.addChild(elmBondPar);

    }
    if (bondLaw instanceof HawkinsBondLaw) {
      OMElement elmBondPar = fac.createOMElement("s1", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((HawkinsBondLaw) bondLaw).getS1())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("s2", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((HawkinsBondLaw) bondLaw).getS2())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("s3", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((HawkinsBondLaw) bondLaw).getS3())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("TauMax", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((HawkinsBondLaw) bondLaw).getTmax())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("TauF", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((HawkinsBondLaw) bondLaw).getTf())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("BOND_ALPHA", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((HawkinsBondLaw) bondLaw).getT1())));
      elmBlv.addChild(elmBondPar);

    }
    if (bondLaw instanceof LinearBondLaw) {
      OMElement elmBondPar = fac.createOMElement("E", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((LinearBondLaw) bondLaw).getE())));
      elmBlv.addChild(elmBondPar);
    }
    if (bondLaw instanceof DoerrBondLaw) {
      OMElement elmBondPar = fac.createOMElement("BOND_ALPHA1", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((DoerrBondLaw) bondLaw).getAlpha1())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("BOND_ALPHA2", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((DoerrBondLaw) bondLaw).getAlpha2())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("BOND_ALPHA3", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((DoerrBondLaw) bondLaw).getAlpha3())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("BOND_ALPHA4", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((DoerrBondLaw) bondLaw).getAlpha4())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("fct", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((DoerrBondLaw) bondLaw).getFct())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("sf", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((DoerrBondLaw) bondLaw).getSf())));
      elmBlv.addChild(elmBondPar);

    }

    if (bondLaw instanceof CohesiveLawXu) {

      OMElement elmBondPar = fac.createOMElement("d", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawXu) bondLaw).getD())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("ft", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawXu) bondLaw).getFt())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("fck", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawXu) bondLaw).getFck())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("we", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawXu) bondLaw).getWe())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("wc", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawXu) bondLaw).getWc())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("gf", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawXu) bondLaw).getGf())));
      elmBlv.addChild(elmBondPar);

    }

    if (bondLaw instanceof CohesiveLawHillerborgLs) {

      OMElement elmBondPar = fac.createOMElement("ft", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawHillerborgLs) bondLaw).getFt())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("we", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawHillerborgLs) bondLaw).getWe())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("wc", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawHillerborgLs) bondLaw).getWc())));
      elmBlv.addChild(elmBondPar);
    }

    if (bondLaw instanceof CohesiveLawHillerborgEs) {

      OMElement elmBondPar = fac.createOMElement("ft", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawHillerborgEs) bondLaw).getFt())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("gf", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawHillerborgEs) bondLaw).getGf())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("we", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawHillerborgEs) bondLaw).getWe())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("wc", omNs);
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawHillerborgEs) bondLaw).getWc())));
      elmBlv.addChild(elmBondPar);
    }

    elmTagBondLaw.addChild(elmBlv);
  }

  /**
   * This Method fill a xml file with cross sections data.
   */
  public void fillFileFromDegenerations() {

    try {
      // Creating format
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);

      // All the objects which will be serializes are referenced here

      MaterialPoint degenerationPoint;
      Degeneration dg;

      // ***DEGENERATIONS TREE***

      // Creating element "DegenerationList"
      OMElement elmDegenerationList = fac.createOMElement("DegenerationList", omNs);
      elmModel.addChild(elmDegenerationList);

      // Creating DOM elements "Degeneration"
      ListIterator<Degeneration> dgns = model.getDegenerationsList().listIterator();
      while (dgns.hasNext()) {
        dg = dgns.next();
        // Creating element "Degeneration"
        OMElement elmDegeneration = fac.createOMElement("Degeneration", omNs);
        elmDegeneration.addAttribute("class", "" + dg.getClass().getSimpleName(), null);
        elmDegeneration.addAttribute("label", "" + dg.getOriginalLabel(), null);
        elmDegenerationList.addChild(elmDegeneration);

        // Creating elements "DegenerationPoint"
        ListIterator<MaterialPoint> pnts = dg.getMaterialPoints().listIterator();
        int k = 1;
        while (pnts.hasNext()) {
          degenerationPoint = pnts.next();

          if (dg instanceof UnifiedMicroplaneDegeneration) {
            OMElement elmMpDegenerationPoint = fac.createOMElement("MicroplaneDegenerationPoint", omNs);
            // elmMPDegenerationPoint.addAttribute("numMicroplanes", "" + k,
            // null);
            // elmMPDegenerationPoint.addAttribute("symmetric", "" + k, null);
            elmMpDegenerationPoint.addAttribute("label", "" + k, null);
            elmDegeneration.addChild(elmMpDegenerationPoint);
            // Creating element "MicroplaneMaterial"
            OMElement elmMicroplaneMaterial = fac.createOMElement("MicroplaneMaterial", omNs);
            elmMicroplaneMaterial.addChild(fac.createOMText(degenerationPoint.getMaterial().getLabel()));
            elmMpDegenerationPoint.addChild(elmMicroplaneMaterial);
            // Creating element "MicroplaneContinuousPointModel"
            OMElement elmMicroplaneContinuousPm = fac.createOMElement("MicroplaneContinuousPointModel", omNs);
            elmMicroplaneContinuousPm
                .addChild(fac.createOMText(degenerationPoint.getContinuousPointModel().getLabel()));
            elmMpDegenerationPoint.addChild(elmMicroplaneContinuousPm);
            // Creating element "MicroplaneConstitutiveModel"
            OMElement elmMicroplaneContitutiveModel = fac.createOMElement("MicroplaneConstitutiveModel", omNs);
            elmMicroplaneContitutiveModel.addChild(fac.createOMText(degenerationPoint.getCm().getLabel()));
            elmMpDegenerationPoint.addChild(elmMicroplaneContitutiveModel);
            k++;
          } else if (dg instanceof MicroplaneDegeneration) {
            OMElement elmDegenerationPoint = fac.createOMElement("DegenerationPoint", omNs);
            elmDegenerationPoint.addAttribute("label", "" + k, null);
            elmDegeneration.addChild(elmDegenerationPoint);
            // Creating element "PointMaterial"
            OMElement elmPointMaterial = fac.createOMElement("PointMaterial", omNs);
            elmPointMaterial.addChild(fac.createOMText(degenerationPoint.getMaterial().getLabel()));
            elmDegenerationPoint.addChild(elmPointMaterial);
            // Creating element "PointAnalysisModel"
            OMElement elmPointAnalysisModel = fac.createOMElement("PointAnalysisModel", omNs);
            elmPointAnalysisModel.addChild(fac.createOMText(degenerationPoint.getContinuousPointModel().getLabel()));
            elmDegenerationPoint.addChild(elmPointAnalysisModel);
            // Creating element "PointConstitutiveModel"
            OMElement elmPointConstitutiveModel = fac.createOMElement("PointConstitutiveModel", omNs);
            elmPointConstitutiveModel.addChild(fac.createOMText(degenerationPoint.getCm().getLabel()));
            elmDegenerationPoint.addChild(elmPointConstitutiveModel);
            k++;
          } else if (dg instanceof CrossSection) {
            OMElement elmDegenerationPoint = fac.createOMElement("DegenerationPoint", omNs);
            elmDegenerationPoint.addAttribute("SectionCoord",
                "" + (String.valueOf(fmt.format(degenerationPoint.getPoint().getY()))) + " "
                    + (String.valueOf(fmt.format(degenerationPoint.getPoint().getZ()))),
                null);
            elmDegenerationPoint.addAttribute("label", "" + k, null);
            elmDegeneration.addChild(elmDegenerationPoint);
            // Creating element "PointMaterial"
            OMElement elmPointMaterial = fac.createOMElement("PointMaterial", omNs);
            elmPointMaterial.addChild(fac.createOMText(degenerationPoint.getMaterial().getLabel()));
            elmDegenerationPoint.addChild(elmPointMaterial);
            // Creating element "PointAnalysisModel"
            OMElement elmPointAnalysisModel = fac.createOMElement("PointAnalysisModel", omNs);
            elmPointAnalysisModel.addChild(fac.createOMText(degenerationPoint.getContinuousPointModel().getLabel()));
            elmDegenerationPoint.addChild(elmPointAnalysisModel);
            // Creating element "PointConstitutiveModel"
            OMElement elmPointConstitutiveModel = fac.createOMElement("PointConstitutiveModel", omNs);
            elmPointConstitutiveModel.addChild(fac.createOMText(degenerationPoint.getCm().getLabel()));
            elmDegenerationPoint.addChild(elmPointConstitutiveModel);
            // Creating elements "Area"
            OMElement elmPointArea = fac.createOMElement("Area", omNs);
            elmPointArea.addChild(fac.createOMText(String.valueOf(fmt.format(degenerationPoint.getVolume().getDy()))
                + " " + String.valueOf(fmt.format(degenerationPoint.getVolume().getDz()))));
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

          // checks if the cross section was created with the editor
          if (dataStructure != null) {

            OMElement elmDegenerationGeometry = fac.createOMElement("DegenerationGeometry", omNs);
            elmDegeneration.addChild(elmDegenerationGeometry);
            elmDegenerationGeometry.addAttribute("label", "" + dg.getLabel(), null);
            // elmdegenerationsGeometryList.addChild(elmDegenerationGeometry);

            // The point and its label
            IPoint3d p;
            String l;

            OMElement elmVerticesList = fac.createOMElement("DGVerticesList", omNs);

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
              OMElement elmVertex = fac.createOMElement("DGVertex", omNs);
              elmVertex.addAttribute("label", "" + l, null);

              OMElement elmCoord = fac.createOMElement("Coord", omNs);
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
              OMElement elmMaterialPointGeometry = fac.createOMElement("MaterialPointGeometry", omNs);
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

              OMElement elmIncidence = fac.createOMElement("Incidence", omNs);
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
            OMElement elmArea = fac.createOMElement("Area", omNs);
            fmt.applyPattern("##0.0000000000");
            elmArea.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getArea()))));
            elmDegeneration.addChild(elmArea);
          }
          // Creating elements "Ix"
          if (((PrescribedDegeneration) dg).getIx() != 0) {
            OMElement elmIx = fac.createOMElement("Ix", omNs);
            fmt.applyPattern("0.00000E00");
            elmIx.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getIx()))));
            elmDegeneration.addChild(elmIx);
          }
          // Creating elements "Iy"
          if (((PrescribedDegeneration) dg).getIy() != 0) {
            OMElement elmIy = fac.createOMElement("Iy", omNs);
            fmt.applyPattern("0.00000E00");
            elmIy.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getIy()))));
            elmDegeneration.addChild(elmIy);
          }
          // Creating elements "Iz"
          if (((PrescribedDegeneration) dg).getIz() != 0) {
            OMElement elmIz = fac.createOMElement("Iz", omNs);
            fmt.applyPattern("0.00000E00");
            elmIz.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getIz()))));
            elmDegeneration.addChild(elmIz);
          }
          // Creating elements "Height"
          if (((PrescribedDegeneration) dg).getHeight() != 0) {
            OMElement elmHeight = fac.createOMElement("Height", omNs);
            fmt.applyPattern("##0.0000000");
            elmHeight.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getHeight()))));
            elmDegeneration.addChild(elmHeight);
          }
          // Creating elements "CSMaterial"
          OMElement elmCsMaterial = fac.createOMElement("CSMaterial", omNs);
          elmCsMaterial.addChild(fac.createOMText(((PrescribedDegeneration) dg).getMaterial().getLabel()));
          elmDegeneration.addChild(elmCsMaterial);
          // Creating elements "Thickness"
          if (((PrescribedDegeneration) dg).getHeight() != 0) {
            OMElement elmThickness = fac.createOMElement("Thickness", omNs);
            fmt.applyPattern("##0.0000000");
            elmThickness
                .addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getThickness()))));
            elmDegeneration.addChild(elmThickness);
          }
          // Creating elements "FormFactorY"
          if (((PrescribedDegeneration) dg).getFormFactorY() != 0) {
            OMElement elmFy = fac.createOMElement("FormFactorY", omNs);
            fmt.applyPattern("##0.000");
            elmFy
                .addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getFormFactorY()))));
            elmDegeneration.addChild(elmFy);
          }
          // Creating elements "FormFactorZ"
          if (((PrescribedDegeneration) dg).getFormFactorZ() != 0) {
            OMElement elmFz = fac.createOMElement("FormFactorZ", omNs);
            fmt.applyPattern("##0.000");
            elmFz
                .addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getFormFactorZ()))));
            elmDegeneration.addChild(elmFz);
          }

        } else if (dg instanceof MicroplaneDegenerationOzbolt) {

          // Creating elements "numMaxMicroplanes"
          if (((MicroplaneDegenerationOzbolt) dg).getNumMaxMicroplanes() != 0) {
            OMElement elmNumMaxMicroplanes = fac.createOMElement("numMaxMicroplanes", omNs);
            elmNumMaxMicroplanes
                .addChild(fac.createOMText(String.valueOf(((MicroplaneDegenerationOzbolt) dg).getNumMaxMicroplanes())));
            elmDegeneration.addChild(elmNumMaxMicroplanes);
          }
          // Creating elements "symmetric"
          if (((MicroplaneDegenerationOzbolt) dg).getSymmetric()) {
            OMElement elmSymmetric = fac.createOMElement("symmetric", omNs);
            elmSymmetric.addChild(fac.createOMText(String.valueOf(((MicroplaneDegenerationOzbolt) dg).getSymmetric())));
            elmDegeneration.addChild(elmSymmetric);
          }
          // Creating elements "radius"
          if (((MicroplaneDegenerationOzbolt) dg).getRadius() != 0) {
            OMElement elmRadius = fac.createOMElement("radius", omNs);
            fmt.applyPattern("##0.000");
            elmRadius.addChild(
                fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationOzbolt) dg).getRadius()))));
            elmDegeneration.addChild(elmRadius);
          }
          // Creating elements "thickness"
          if (((MicroplaneDegenerationOzbolt) dg).getThickness() != 0) {
            OMElement elmThickness = fac.createOMElement("Thickness", omNs);
            fmt.applyPattern("##0.000");
            elmThickness.addChild(
                fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationOzbolt) dg).getThickness()))));
            elmDegeneration.addChild(elmThickness);
          }
          // Creating elements "MPmaterial"
          OMElement elmMPmaterial = fac.createOMElement("MPmaterial", omNs);
          elmMPmaterial.addChild(fac.createOMText(((MicroplaneDegenerationOzbolt) dg).getMaterial().getLabel()));
          elmDegeneration.addChild(elmMPmaterial);

        } else if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {

          // Creating elements "numMaxMicroplanes"
          if (((MicroplaneDegenerationLeukart) dg).getNumMaxMicroplanes() != 0) {
            OMElement elmNumMaxMicroplanes = fac.createOMElement("numMaxMicroplanes", omNs);
            elmNumMaxMicroplanes.addChild(
                fac.createOMText(String.valueOf(((MicroplaneDegenerationLeukart) dg).getNumMaxMicroplanes())));
            elmDegeneration.addChild(elmNumMaxMicroplanes);
          }
          // Creating elements "radius"
          if (((MicroplaneDegenerationLeukart) dg).getRadius() != 0) {
            OMElement elmRadius = fac.createOMElement("radius", omNs);
            fmt.applyPattern("##0.000");
            elmRadius.addChild(
                fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationLeukart) dg).getRadius()))));
            elmDegeneration.addChild(elmRadius);
          }
          // Creating elements "thickness"
          if (((MicroplaneDegenerationLeukart) dg).getThickness() != 0) {
            OMElement elmThickness = fac.createOMElement("Thickness", omNs);
            fmt.applyPattern("##0.000");
            elmThickness.addChild(
                fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationLeukart) dg).getThickness()))));
            elmDegeneration.addChild(elmThickness);
          }
          // Creating elements "MPmaterial"
          OMElement elmMPmaterial = fac.createOMElement("MPmaterial", omNs);
          elmMPmaterial.addChild(fac.createOMText(((MicroplaneDegenerationLeukart) dg).getMaterial().getLabel()));
          elmDegeneration.addChild(elmMPmaterial);

        } else if (dg instanceof MicroplaneDegenerationMicrostretchVree
            || dg instanceof MicroplaneDegenerationMicrostretchSimo) {

          // Creating elements "numMaxMicroplanes"
          if (((MicroplaneDegenerationMicrostretch) dg).getNumMaxMicroplanes() != 0) {
            OMElement elmNumMaxMicroplanes = fac.createOMElement("numMaxMicroplanes", omNs);
            elmNumMaxMicroplanes.addChild(
                fac.createOMText(String.valueOf(((MicroplaneDegenerationMicrostretch) dg).getNumMaxMicroplanes())));
            elmDegeneration.addChild(elmNumMaxMicroplanes);
          }
          // Creating elements "radius"
          if (((MicroplaneDegenerationMicrostretch) dg).getRadius() != 0) {
            OMElement elmRadius = fac.createOMElement("radius", omNs);
            fmt.applyPattern("##0.000");
            elmRadius.addChild(
                fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationMicrostretch) dg).getRadius()))));
            elmDegeneration.addChild(elmRadius);
          }
          // Creating elements "thickness"
          if (((MicroplaneDegenerationMicrostretch) dg).getThickness() != 0) {
            OMElement elmThickness = fac.createOMElement("Thickness", omNs);
            fmt.applyPattern("##0.000");
            elmThickness.addChild(
                fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationMicrostretch) dg).getThickness()))));
            elmDegeneration.addChild(elmThickness);
          }
          // Creating elements "MPmaterial"
          OMElement elmMPmaterial = fac.createOMElement("MPmaterial", omNs);
          elmMPmaterial.addChild(fac.createOMText(((MicroplaneDegenerationMicrostretch) dg).getMaterial().getLabel()));
          elmDegeneration.addChild(elmMPmaterial);

        } else if (dg instanceof MicroplaneDegenerationMicropolarVree
            || dg instanceof MicroplaneDegenerationMicropolarSimo) {

          // Creating elements "numMaxMicroplanes"
          if (((MicroplaneDegenerationMicropolar) dg).getNumMaxMicroplanes() != 0) {
            OMElement elmNumMaxMicroplanes = fac.createOMElement("numMaxMicroplanes", omNs);
            elmNumMaxMicroplanes.addChild(
                fac.createOMText(String.valueOf(((MicroplaneDegenerationMicropolar) dg).getNumMaxMicroplanes())));
            elmDegeneration.addChild(elmNumMaxMicroplanes);
          }
          // Creating elements "radius"
          if (((MicroplaneDegenerationMicropolar) dg).getRadius() != 0) {
            OMElement elmRadius = fac.createOMElement("radius", omNs);
            fmt.applyPattern("##0.000");
            elmRadius.addChild(
                fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationMicropolar) dg).getRadius()))));
            elmDegeneration.addChild(elmRadius);
          }
          // Creating elements "thickness"
          if (((MicroplaneDegenerationMicropolar) dg).getThickness() != 0) {
            OMElement elmThickness = fac.createOMElement("Thickness", omNs);
            fmt.applyPattern("##0.000");
            elmThickness.addChild(
                fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationMicropolar) dg).getThickness()))));
            elmDegeneration.addChild(elmThickness);
          }
          // Creating elements "MPmaterial"
          OMElement elmMPmaterial = fac.createOMElement("MPmaterial", omNs);
          elmMPmaterial.addChild(fac.createOMText(((MicroplaneDegenerationMicropolar) dg).getMaterial().getLabel()));
          elmDegeneration.addChild(elmMPmaterial);

        } else {

          // Creating elements "GeometricProperties"
          OMElement elmSectionProps = fac.createOMElement("GeometricProperties", omNs);
          elmDegeneration.addChild(elmSectionProps);

          GeometricProperties props = dg.getGeometricProperties();

          // Creating elements "SectionArea"
          if (props.getArea() != 0) {
            OMElement elmSectionArea = fac.createOMElement("SectionArea", omNs);
            fmt.applyPattern("0.000E00");
            elmSectionArea.addChild(fac.createOMText(String.valueOf(fmt.format(props.getArea()))));
            elmSectionProps.addChild(elmSectionArea);
          }
          // Creating elements "InertiaX"
          if (props.getInertiaX() != 0) {
            OMElement elmSectionInertiaX = fac.createOMElement("InertiaX", omNs);
            fmt.applyPattern("0.000E00");
            elmSectionInertiaX.addChild(fac.createOMText(String.valueOf(fmt.format(props.getInertiaX()))));
            elmSectionProps.addChild(elmSectionInertiaX);
          }
          // Creating elements "InertiaY"
          if (props.getInertiaY() != 0) {
            OMElement elmSectionInertiaY = fac.createOMElement("InertiaY", omNs);
            fmt.applyPattern("0.000E00");
            elmSectionInertiaY.addChild(fac.createOMText(String.valueOf(fmt.format(props.getInertiaY()))));
            elmSectionProps.addChild(elmSectionInertiaY);
          }
          // Creating elements "InertiaZ"
          if (props.getInertiaZ() != 0) {
            OMElement elmSectionInertiaZ = fac.createOMElement("InertiaZ", omNs);
            fmt.applyPattern("0.000E00");
            elmSectionInertiaZ.addChild(fac.createOMText(String.valueOf(fmt.format(props.getInertiaZ()))));
            elmSectionProps.addChild(elmSectionInertiaZ);
          }
          // Creating elements "SectionThickness"
          if (props.getThickness() != 0) {
            OMElement elmThickness = fac.createOMElement("SectionThickness", omNs);
            fmt.applyPattern("0.000E00");
            elmThickness.addChild(fac.createOMText(String.valueOf(fmt.format(props.getThickness()))));
            elmSectionProps.addChild(elmThickness);
          }
        }
      } // End of creating elements "Degeneration"

      docOutput = root;

    } catch (Exception e) {
      System.out.println("Error fill file from Degeneration");
    }
  }

  /**
   * This Method fill a xml file with enrichments data.
   */
  public void fillFileFromEnrichments() {

    try {
      // Creating format
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);

      // All the objects which will be serializes are referenced here

      EnrichmentType enr;

      // ***ENRICHMENTS TREE***

      // Creating element "EnrichmentList"
      OMElement elmEnrichmentList = fac.createOMElement("EnrichmentList", omNs);
      elmModel.addChild(elmEnrichmentList);

      // Creating DOM elements "Enrichment"
      ListIterator<EnrichmentType> enrs = ((GFemModel) model).getEnrichList().listIterator();
      while (enrs.hasNext()) {
        enr = enrs.next();
        // Creating element "Enrichment"
        OMElement elmEnrichment = fac.createOMElement("Enrichment", omNs);
        elmEnrichment.addAttribute("class", "" + enr.getClass().getSimpleName(), null);
        elmEnrichment.addAttribute("label", "" + enr.getLabel(), null);
        elmEnrichmentList.addChild(elmEnrichment);

        if (enr instanceof CrackEnrichmentMode1) {

          // Creating element "initialPoint"
          if (((CrackEnrichmentMode1) enr).getInitialPoint() != null) {
            OMElement elmInitialPoint = fac.createOMElement("InitialPoint", omNs);
            fmt.applyPattern("###0.000000");
            for (int i = 0; i < ((CrackEnrichmentMode1) enr).getInitialPoint().size(); i++) {
              elmInitialPoint.addChild(
                  fac.createOMText(String.valueOf(fmt.format(((CrackEnrichmentMode1) enr).getInitialPoint().get(i)))));
              if (i != ((CrackEnrichmentMode1) enr).getInitialPoint().size() - 1) {
                elmInitialPoint.addChild(fac.createOMText(" "));
              }
            }
            elmEnrichment.addChild(elmInitialPoint);
          }
          // Creating elements "Lambda"
          if (((CrackEnrichmentMode1) enr).getLambda() != 0) {
            OMElement elmLambda = fac.createOMElement("Lambda", omNs);
            fmt.applyPattern("###0.000000");
            elmLambda.addChild(fac.createOMText(String.valueOf(fmt.format(((CrackEnrichmentMode1) enr).getLambda()))));
            elmEnrichment.addChild(elmLambda);
          }
          // Creating elements "Q"
          if (((CrackEnrichmentMode1) enr).getQ() != 0) {
            OMElement elmQ = fac.createOMElement("Q", omNs);
            fmt.applyPattern("###0.000000000");
            elmQ.addChild(fac.createOMText(String.valueOf(fmt.format(((CrackEnrichmentMode1) enr).getQ()))));
            elmEnrichment.addChild(elmQ);
          }
          // Creating elements "Theta"
          if (((CrackEnrichmentMode1) enr).getTheta0() != 0) {
            OMElement elmTheta = fac.createOMElement("Theta", omNs);
            fmt.applyPattern("###0.00000000000");
            elmTheta.addChild(fac.createOMText(String.valueOf(fmt.format(((CrackEnrichmentMode1) enr).getTheta0()))));
            elmEnrichment.addChild(elmTheta);
          }

        } else if (enr instanceof CrackEnrichmentMode2) {

          // Creating element "initialPoint"
          if (((CrackEnrichmentMode2) enr).getInitialPoint() != null) {
            OMElement elmInitialPoint = fac.createOMElement("InitialPoint", omNs);
            fmt.applyPattern("###0.000000");
            for (int i = 0; i < ((CrackEnrichmentMode2) enr).getInitialPoint().size(); i++) {
              elmInitialPoint.addChild(
                  fac.createOMText(String.valueOf(fmt.format(((CrackEnrichmentMode2) enr).getInitialPoint().get(i)))));
              if (i != ((CrackEnrichmentMode2) enr).getInitialPoint().size() - 1) {
                elmInitialPoint.addChild(fac.createOMText(" "));
              }
            }
            elmEnrichment.addChild(elmInitialPoint);
          }
          // Creating elements "Lambda"
          if (((CrackEnrichmentMode2) enr).getLambda() != 0) {
            OMElement elmLambda = fac.createOMElement("Lambda", omNs);
            fmt.applyPattern("###0.000000");
            elmLambda.addChild(fac.createOMText(String.valueOf(fmt.format(((CrackEnrichmentMode2) enr).getLambda()))));
            elmEnrichment.addChild(elmLambda);
          }
          // Creating elements "Q"
          if (((CrackEnrichmentMode2) enr).getQ() != 0) {
            OMElement elmQ = fac.createOMElement("Q", omNs);
            fmt.applyPattern("###0.000000000");
            elmQ.addChild(fac.createOMText(String.valueOf(fmt.format(((CrackEnrichmentMode2) enr).getQ()))));
            elmEnrichment.addChild(elmQ);
          }
          // Creating elements "Theta"
          if (((CrackEnrichmentMode2) enr).getTheta0() != 0) {
            OMElement elmTheta = fac.createOMElement("Theta", omNs);
            fmt.applyPattern("###0.00000000000");
            elmTheta.addChild(fac.createOMText(String.valueOf(fmt.format(((CrackEnrichmentMode2) enr).getTheta0()))));
            elmEnrichment.addChild(elmTheta);
          }

        } else if (enr instanceof StableCrackEnrichmentMode1) {

          // Creating element "initialPoint"
          if (((StableCrackEnrichmentMode1) enr).getInitialPoint() != null) {
            OMElement elmInitialPoint = fac.createOMElement("InitialPoint", omNs);
            fmt.applyPattern("###0.000000");
            for (int i = 0; i < ((StableCrackEnrichmentMode1) enr).getInitialPoint().size(); i++) {
              elmInitialPoint.addChild(fac.createOMText(
                  String.valueOf(fmt.format(((StableCrackEnrichmentMode1) enr).getInitialPoint().get(i)))));
              if (i != ((StableCrackEnrichmentMode1) enr).getInitialPoint().size() - 1) {
                elmInitialPoint.addChild(fac.createOMText(" "));
              }
            }
            elmEnrichment.addChild(elmInitialPoint);
          }
          // Creating elements "Lambda"
          if (((StableCrackEnrichmentMode1) enr).getLambda() != 0) {
            OMElement elmLambda = fac.createOMElement("Lambda", omNs);
            fmt.applyPattern("###0.000000");
            elmLambda
                .addChild(fac.createOMText(String.valueOf(fmt.format(((StableCrackEnrichmentMode1) enr).getLambda()))));
            elmEnrichment.addChild(elmLambda);
          }
          // Creating elements "Q"
          if (((StableCrackEnrichmentMode1) enr).getQ() != 0) {
            OMElement elmQ = fac.createOMElement("Q", omNs);
            fmt.applyPattern("###0.000000000");
            elmQ.addChild(fac.createOMText(String.valueOf(fmt.format(((StableCrackEnrichmentMode1) enr).getQ()))));
            elmEnrichment.addChild(elmQ);
          }
          // Creating elements "Theta"
          if (((StableCrackEnrichmentMode1) enr).getTheta0() != 0) {
            OMElement elmTheta = fac.createOMElement("Theta", omNs);
            fmt.applyPattern("###0.00000000000");
            elmTheta
                .addChild(fac.createOMText(String.valueOf(fmt.format(((StableCrackEnrichmentMode1) enr).getTheta0()))));
            elmEnrichment.addChild(elmTheta);
          }

        } else if (enr instanceof StableCrackEnrichmentMode2) {

          // Creating element "initialPoint"
          if (((StableCrackEnrichmentMode2) enr).getInitialPoint() != null) {
            OMElement elmInitialPoint = fac.createOMElement("InitialPoint", omNs);
            fmt.applyPattern("###0.000000");
            for (int i = 0; i < ((StableCrackEnrichmentMode2) enr).getInitialPoint().size(); i++) {
              elmInitialPoint.addChild(fac.createOMText(
                  String.valueOf(fmt.format(((StableCrackEnrichmentMode2) enr).getInitialPoint().get(i)))));
              if (i != ((StableCrackEnrichmentMode2) enr).getInitialPoint().size() - 1) {
                elmInitialPoint.addChild(fac.createOMText(" "));
              }
            }
            elmEnrichment.addChild(elmInitialPoint);
          }
          // Creating elements "Lambda"
          if (((StableCrackEnrichmentMode2) enr).getLambda() != 0) {
            OMElement elmLambda = fac.createOMElement("Lambda", omNs);
            fmt.applyPattern("###0.000000");
            elmLambda
                .addChild(fac.createOMText(String.valueOf(fmt.format(((StableCrackEnrichmentMode2) enr).getLambda()))));
            elmEnrichment.addChild(elmLambda);
          }
          // Creating elements "Q"
          if (((StableCrackEnrichmentMode2) enr).getQ() != 0) {
            OMElement elmQ = fac.createOMElement("Q", omNs);
            fmt.applyPattern("###0.000000000");
            elmQ.addChild(fac.createOMText(String.valueOf(fmt.format(((StableCrackEnrichmentMode2) enr).getQ()))));
            elmEnrichment.addChild(elmQ);
          }
          // Creating elements "Theta"
          if (((StableCrackEnrichmentMode2) enr).getTheta0() != 0) {
            OMElement elmTheta = fac.createOMElement("Theta", omNs);
            fmt.applyPattern("###0.00000000000");
            elmTheta
                .addChild(fac.createOMText(String.valueOf(fmt.format(((StableCrackEnrichmentMode2) enr).getTheta0()))));
            elmEnrichment.addChild(elmTheta);
          }

        } else if (enr instanceof NearTipEnrichment) {

          // Creating element "initialPoint"
          if (((NearTipEnrichment) enr).getInitialPoint() != null) {
            OMElement elmInitialPoint = fac.createOMElement("InitialPoint", omNs);
            fmt.applyPattern("###0.000000");
            for (int i = 0; i < ((NearTipEnrichment) enr).getInitialPoint().size(); i++) {
              elmInitialPoint.addChild(
                  fac.createOMText(String.valueOf(fmt.format(((NearTipEnrichment) enr).getInitialPoint().get(i)))));
              if (i != ((NearTipEnrichment) enr).getInitialPoint().size() - 1) {
                elmInitialPoint.addChild(fac.createOMText(" "));
              }
            }
            elmEnrichment.addChild(elmInitialPoint);
          }
          // Creating elements "Theta"
          if (((NearTipEnrichment) enr).getTheta0() != 0) {
            OMElement elmTheta = fac.createOMElement("Theta", omNs);
            fmt.applyPattern("###0.00000000000");
            elmTheta.addChild(fac.createOMText(String.valueOf(fmt.format(((NearTipEnrichment) enr).getTheta0()))));
            elmEnrichment.addChild(elmTheta);
          }
        } else if (enr instanceof GlobalLocalEnrichment) {
          // TODO
        } else if (enr instanceof PolynomialEnrichment) {

          // Creating element "enrichmentParametersX"
          if (((PolynomialEnrichment) enr).getEnrichmentParametersX() != null) {
            OMElement elmParametersX = fac.createOMElement("X", omNs);
            fmt.applyPattern("0");
            for (int i = 0; i < ((PolynomialEnrichment) enr).getEnrichmentParametersX().size(); i++) {
              elmParametersX.addChild(fac.createOMText(
                  String.valueOf(fmt.format(((PolynomialEnrichment) enr).getEnrichmentParametersX().get(i)))));
              if (i != ((PolynomialEnrichment) enr).getEnrichmentParametersX().size() - 1) {
                elmParametersX.addChild(fac.createOMText(" "));
              }
            }
            elmEnrichment.addChild(elmParametersX);
          }
          // Creating element "enrichmentParametersY"
          if (((PolynomialEnrichment) enr).getEnrichmentParametersY() != null) {
            OMElement elmParametersY = fac.createOMElement("Y", omNs);
            fmt.applyPattern("0");
            for (int i = 0; i < ((PolynomialEnrichment) enr).getEnrichmentParametersY().size(); i++) {
              elmParametersY.addChild(fac.createOMText(
                  String.valueOf(fmt.format(((PolynomialEnrichment) enr).getEnrichmentParametersY().get(i)))));
              if (i != ((PolynomialEnrichment) enr).getEnrichmentParametersY().size() - 1) {
                elmParametersY.addChild(fac.createOMText(" "));
              }
            }
            elmEnrichment.addChild(elmParametersY);
          }
          // Creating element "enrichmentParametersZ"
          if (((PolynomialEnrichment) enr).getEnrichmentParametersZ() != null) {
            OMElement elmParametersZ = fac.createOMElement("Z", omNs);
            fmt.applyPattern("0");
            for (int i = 0; i < ((PolynomialEnrichment) enr).getEnrichmentParametersZ().size(); i++) {
              elmParametersZ.addChild(fac.createOMText(
                  String.valueOf(fmt.format(((PolynomialEnrichment) enr).getEnrichmentParametersZ().get(i)))));
              if (i != ((PolynomialEnrichment) enr).getEnrichmentParametersZ().size() - 1) {
                elmParametersZ.addChild(fac.createOMText(" "));
              }
            }
            elmEnrichment.addChild(elmParametersZ);
          }

        } else if (enr instanceof TrigonometricEnrichment) {
          // Creating element "associateFrequency"
          if (((TrigonometricEnrichment) enr).getAssociateFrequency() != null) {
            OMElement elmAssociateFrequency = fac.createOMElement("AssociateFrequency", omNs);
            fmt.applyPattern("###0.000000");
            for (int i = 0; i < ((TrigonometricEnrichment) enr).getAssociateFrequency().size(); i++) {
              elmAssociateFrequency.addChild(fac.createOMText(
                  String.valueOf(fmt.format(((TrigonometricEnrichment) enr).getAssociateFrequency().get(i)))));
              if (i != ((TrigonometricEnrichment) enr).getAssociateFrequency().size() - 1) {
                elmAssociateFrequency.addChild(fac.createOMText(" "));
              }
            }
            elmEnrichment.addChild(elmAssociateFrequency);
          }
        }
      } // End of creating elements "Enrichment"

      docOutput = root;

    } catch (Exception e) {
      System.out.println("Error fill file from Enrichment");
    }
  }

  /**
   * This Method fill a xml file with discontinuities by GFEM input data.
   */
  public void fillFileFromDiscontinuitiesByGfemInputData() {

    try {
      // Creating format
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);

      if (DiscontinuityType.equals("DiscontinuityByGfem")) {
        // All the objects which will be serializes are referenced here
        DiscontinuityByGfem discontinuity;

        // ***DISCONTINUITIES TREE***

        // Creating element "DiscontinuityList"
        OMElement elmDiscontinuityList = fac.createOMElement("DiscontinuityList", omNs);
        elmModel.addChild(elmDiscontinuityList);

        // Creating DOM elements "Discontinuity"
        ListIterator<DiscontinuityByGfem> discontinuities = ((GFemModel) model).getDiscontinuities().listIterator();
        while (discontinuities.hasNext()) {
          discontinuity = discontinuities.next();
          // Creating element "Discontinuity"
          OMElement elmDiscontinuity = fac.createOMElement("Discontinuity", omNs);
          elmDiscontinuity.addAttribute("class", "" + discontinuity.getClass().getSimpleName(), null);
          elmDiscontinuity.addAttribute("label", "" + discontinuity.getLabel(), null);
          elmDiscontinuityList.addChild(elmDiscontinuity);

          // Creating element "firstPoint"
          if (discontinuity.getFirstPoint() != null) {
            OMElement elmFirstPoint = fac.createOMElement("FirstPoint", omNs);
            elmDiscontinuity.addChild(elmFirstPoint);

            // creating coordinate
            OMElement coordinate = fac.createOMElement("coordinateFirst", omNs);
            fmt.applyPattern("###0.000000");
            coordinate.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getFirstPoint().getX()))));
            coordinate.addChild(fac.createOMText(" "));
            coordinate.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getFirstPoint().getY()))));
            coordinate.addChild(fac.createOMText(" "));
            coordinate.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getFirstPoint().getZ()))));
            elmFirstPoint.addChild(coordinate);
          }

          // Creating element "secondPoint"
          if (discontinuity.getLastPoint() != null) {
            OMElement elmSecondPoint = fac.createOMElement("SecondPoint", omNs);
            elmDiscontinuity.addChild(elmSecondPoint);

            // creating coordinate
            OMElement coordinate = fac.createOMElement("coordinateSecond", omNs);
            fmt.applyPattern("###0.000000");
            coordinate.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getLastPoint().getX()))));
            coordinate.addChild(fac.createOMText(" "));
            coordinate.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getLastPoint().getY()))));
            coordinate.addChild(fac.createOMText(" "));
            coordinate.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getLastPoint().getZ()))));
            elmSecondPoint.addChild(coordinate);
          }

        } // End of creating elements "Discontinuity"
      } else if (DiscontinuityType.equals("NewLefmCrackGrowthByGfem")) {
        // All the objects which will be serializes are referenced here
        NewLefmCrackGrowthByGfem discontinuity;

        // ***DISCONTINUITIES TREE***

        // Creating element "DiscontinuityList"
        OMElement elmDiscontinuityList = fac.createOMElement("DiscontinuityList", omNs);
        elmModel.addChild(elmDiscontinuityList);

        // Creating DOM elements "Discontinuity"
        ListIterator<NewLefmCrackGrowthByGfem> discontinuities = ((GFemModel) model).getDiscontinuitiesNewLefmCrack()
            .listIterator();
        while (discontinuities.hasNext()) {
          discontinuity = discontinuities.next();
          // Creating element "Discontinuity"
          OMElement elmDiscontinuity = fac.createOMElement("Discontinuity", omNs);
          elmDiscontinuity.addAttribute("class", "" + discontinuity.getClass().getSimpleName(), null);
          elmDiscontinuity.addAttribute("label", "" + discontinuity.getLabel(), null);
          elmDiscontinuityList.addChild(elmDiscontinuity);

          // Creating element "firstPoint"
          if (discontinuity.getFirstPoint() != null) {
            OMElement elmFirstPoint = fac.createOMElement("FirstPoint", omNs);
            elmDiscontinuity.addChild(elmFirstPoint);

            // creating coordinate
            OMElement coordinate = fac.createOMElement("coordinateFirst", omNs);
            fmt.applyPattern("###0.000000");
            coordinate.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getFirstPoint().getX()))));
            coordinate.addChild(fac.createOMText(" "));
            coordinate.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getFirstPoint().getY()))));
            coordinate.addChild(fac.createOMText(" "));
            coordinate.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getFirstPoint().getZ()))));
            elmFirstPoint.addChild(coordinate);

            // creating theta0
            OMElement firstTheta0 = fac.createOMElement("firstTheta0", omNs);
            firstTheta0.addChild(fac.createOMText(String.valueOf(discontinuity.getFirstTheta0())));
            elmFirstPoint.addChild(firstTheta0);

          }
          // Creating element "secondPoint"
          if (discontinuity.getLastPoint() != null) {
            OMElement elmSecondPoint = fac.createOMElement("SecondPoint", omNs);
            elmDiscontinuity.addChild(elmSecondPoint);

            // creating coordinate
            OMElement coordinate = fac.createOMElement("coordinateSecond", omNs);
            fmt.applyPattern("###0.000000");
            coordinate.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getLastPoint().getX()))));
            coordinate.addChild(fac.createOMText(" "));
            coordinate.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getLastPoint().getY()))));
            coordinate.addChild(fac.createOMText(" "));
            coordinate.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getLastPoint().getZ()))));
            elmSecondPoint.addChild(coordinate);

            // creating theta0
            OMElement Theta0 = fac.createOMElement("secondTheta0", omNs);
            Theta0.addChild(fac.createOMText(String.valueOf(discontinuity.getLastTheta0())));
            elmSecondPoint.addChild(Theta0);
          }

          // creating fracModes
          OMElement fracModes = fac.createOMElement("fractureModes", omNs);
          fracModes.addChild(fac.createOMText(String.valueOf(discontinuity.getFractureMode())));
          elmDiscontinuity.addChild(fracModes);

          // creating integRaiusMult
          OMElement integRaiusMult = fac.createOMElement("InteractIntegRadiusMultiplier", omNs);
          integRaiusMult.addChild(fac.createOMText(String.valueOf(discontinuity.getFractureMode())));
          elmDiscontinuity.addChild(integRaiusMult);

          // creating numOfCrackTips
          OMElement numOfCrackTips = fac.createOMElement("SingleOrDoubleCrackTip", omNs);
          numOfCrackTips.addChild(fac.createOMText(String.valueOf(discontinuity.getFractureMode())));
          elmDiscontinuity.addChild(numOfCrackTips);

          // creating crack increment
          OMElement crackInc = fac.createOMElement("crackIncrement", omNs);
          crackInc.addChild(fac.createOMText(String.valueOf(discontinuity.getFractureMode())));
          elmDiscontinuity.addChild(crackInc);

        } // End of creating elements "Discontinuity"
      }

      docOutput = root;

    } catch (Exception e) {
      System.out.println("Error fill file from Discontinuity by GFEM input data");
    }
  }

  /**
   * This Method fill a xml file with discontinuities by GFEM output data.
   */
  public void fillFileFromDiscontinuitiesByGfemOutputData() {

    try {
      // Creating format
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);

      if (DiscontinuityType.equals("DiscontinuityByGFEM")) {
        // All the objects which will be serializes are referenced here
        DiscontinuityByGfem discontinuity;

        // ***DISCONTINUITIES TREE***

        // Creating element "DiscontinuityList"
        OMElement elmDiscontinuityList = fac.createOMElement("DiscontinuityList", omNs);
        elmModel.addChild(elmDiscontinuityList);

        // Creating DOM elements "Discontinuity"
        ListIterator<DiscontinuityByGfem> discontinuities = ((GFemModel) model).getDiscontinuities().listIterator();
        ArrayList<IPoint3d> allPoints;
        while (discontinuities.hasNext()) {
          discontinuity = discontinuities.next();
          // Creating element "Discontinuity"
          OMElement elmDiscontinuity = fac.createOMElement("Discontinuity", omNs);
          elmDiscontinuity.addAttribute("class", "" + discontinuity.getClass().getSimpleName(), null);
          elmDiscontinuity.addAttribute("label", "" + discontinuity.getLabel(), null);
          elmDiscontinuityList.addChild(elmDiscontinuity);

          // Creating element "firstPoint"
          if (discontinuity.getFirstPoint() != null) {
            OMElement elmFirstPoint = fac.createOMElement("FirstPoint", omNs);
            fmt.applyPattern("###0.000000");
            elmFirstPoint.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getFirstPoint().getX()))));
            elmFirstPoint.addChild(fac.createOMText(" "));
            elmFirstPoint.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getFirstPoint().getY()))));
            elmFirstPoint.addChild(fac.createOMText(" "));
            elmFirstPoint.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getFirstPoint().getZ()))));
            elmDiscontinuity.addChild(elmFirstPoint);
          }

          // Creating element "secondPoint"
          if (discontinuity.getLastPoint() != null) {
            OMElement elmSecondPoint = fac.createOMElement("SecondPoint", omNs);
            fmt.applyPattern("###0.000000");
            elmSecondPoint.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getLastPoint().getX()))));
            elmSecondPoint.addChild(fac.createOMText(" "));
            elmSecondPoint.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getLastPoint().getY()))));
            elmSecondPoint.addChild(fac.createOMText(" "));
            elmSecondPoint.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getLastPoint().getZ()))));
            elmDiscontinuity.addChild(elmSecondPoint);
          }

          // Creating elements "pathPoint"
          allPoints = discontinuity.getAllPoints();
          if (allPoints != null) {
            OMElement elmPathPoint;
            for (int i = 0; i < allPoints.size(); i++) {
              elmPathPoint = fac.createOMElement("PathPoint", omNs);
              fmt.applyPattern("###0.000000");
              elmPathPoint.addChild(fac.createOMText(String.valueOf(fmt.format(allPoints.get(i).getX()))));
              elmPathPoint.addChild(fac.createOMText(" "));
              elmPathPoint.addChild(fac.createOMText(String.valueOf(fmt.format(allPoints.get(i).getY()))));
              elmPathPoint.addChild(fac.createOMText(" "));
              elmPathPoint.addChild(fac.createOMText(String.valueOf(fmt.format(allPoints.get(i).getZ()))));
              elmDiscontinuity.addChild(elmPathPoint);
            }
          }

        } // End of creating elements "Discontinuity"
      } else if (DiscontinuityType.equals("NewLefmCrackGrowthByGfem")) {
        // All the objects which will be serializes are referenced here
        NewLefmCrackGrowthByGfem discontinuity;

        // ***DISCONTINUITIES TREE***

        // Creating element "DiscontinuityList"
        OMElement elmDiscontinuityList = fac.createOMElement("DiscontinuityList", omNs);
        elmModel.addChild(elmDiscontinuityList);

        // Creating DOM elements "Discontinuity"
        ListIterator<NewLefmCrackGrowthByGfem> discontinuities = ((GFemModel) model).getDiscontinuitiesNewLefmCrack()
            .listIterator();
        ArrayList<IPoint3d> allPoints;
        while (discontinuities.hasNext()) {
          discontinuity = discontinuities.next();
          // Creating element "Discontinuity"
          OMElement elmDiscontinuity = fac.createOMElement("Discontinuity", omNs);
          elmDiscontinuity.addAttribute("class", "" + discontinuity.getClass().getSimpleName(), null);
          elmDiscontinuity.addAttribute("label", "" + discontinuity.getLabel(), null);
          elmDiscontinuityList.addChild(elmDiscontinuity);

          // Creating element "firstPoint"
          if (discontinuity.getFirstPoint() != null) {
            OMElement elmFirstPoint = fac.createOMElement("FirstPoint", omNs);
            fmt.applyPattern("###0.000000");
            elmFirstPoint.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getFirstPoint().getX()))));
            elmFirstPoint.addChild(fac.createOMText(" "));
            elmFirstPoint.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getFirstPoint().getY()))));
            elmFirstPoint.addChild(fac.createOMText(" "));
            elmFirstPoint.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getFirstPoint().getZ()))));
            elmDiscontinuity.addChild(elmFirstPoint);
          }

          // Creating element "secondPoint"
          if (discontinuity.getLastPoint() != null) {
            OMElement elmSecondPoint = fac.createOMElement("SecondPoint", omNs);
            fmt.applyPattern("###0.000000");
            elmSecondPoint.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getLastPoint().getX()))));
            elmSecondPoint.addChild(fac.createOMText(" "));
            elmSecondPoint.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getLastPoint().getY()))));
            elmSecondPoint.addChild(fac.createOMText(" "));
            elmSecondPoint.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getLastPoint().getZ()))));
            elmDiscontinuity.addChild(elmSecondPoint);
          }

          // Creating elements "pathPoint"
          allPoints = discontinuity.getAllPoints();
          if (allPoints != null) {
            OMElement elmPathPoint;
            for (int i = 0; i < allPoints.size(); i++) {
              elmPathPoint = fac.createOMElement("PathPoint", omNs);
              fmt.applyPattern("###0.000000");
              elmPathPoint.addChild(fac.createOMText(String.valueOf(fmt.format(allPoints.get(i).getX()))));
              elmPathPoint.addChild(fac.createOMText(" "));
              elmPathPoint.addChild(fac.createOMText(String.valueOf(fmt.format(allPoints.get(i).getY()))));
              elmPathPoint.addChild(fac.createOMText(" "));
              elmPathPoint.addChild(fac.createOMText(String.valueOf(fmt.format(allPoints.get(i).getZ()))));
              elmDiscontinuity.addChild(elmPathPoint);
            }
          }

        } // End of creating elements "Discontinuity"
      }

      docOutput = root;

    } catch (Exception e) {
      System.out.println("Error fill file from Discontinuity by GFEM output data");
    }
  }

  /**
   * This Method fill a xml file from Is with crack propagation.
   */
  public void fillFileFromIsWithCrackPropagation() {
    try {
      // Creating element "IsWithCrackPropagation"
      OMElement elmIsWithCrackPropagation = fac.createOMElement("IsWithCrackPropagation", omNs);
      elmIsWithCrackPropagation.addAttribute("boolean",
          "" + String.valueOf(((GFemModel) model).isWithCrackPropagation()), null);

      // Creating element "OnlyOneCrack"
      OMElement elmOnlyOneCrack = fac.createOMElement("OnlyOneCrack", omNs);
      elmOnlyOneCrack.addChild(fac.createOMText(String.valueOf(((GFemModel) model).isOnlyOneCrack())));
      elmIsWithCrackPropagation.addChild(elmOnlyOneCrack);

      elmModel.addChild(elmIsWithCrackPropagation);
      docOutput = root;
    } catch (Exception e) {
      System.out.println("Error fill file from Is with crack propagation");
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
      OMElement elmNodeList = fac.createOMElement("NodeList", omNs);
      elmModel.addChild(elmNodeList);

      // Creating elements "Node"
      ListIterator<Node> nodes = model.getNodesList().listIterator();
      while (nodes.hasNext()) {
        node = nodes.next();

        int numberOfDegreesOfFreedom = node.getNumberOfDegreesOfFreedom();

        ArrayList<Integer> positionsOfInterest = new ArrayList<Integer>();
        for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
          positionsOfInterest.add(i);
        }

        OMElement elmNode = fac.createOMElement("Node", omNs);
        elmNode.addAttribute("label", "" + node.getLabel(), null);
        elmNodeList.addChild(elmNode);

        // Creating elements "Coord"
        OMElement elmCoord = fac.createOMElement("Coord", omNs);
        fmt.applyPattern("###0.000000"); // rps
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getX()))));
        elmCoord.addChild(fac.createOMText(" "));
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getY()))));
        elmCoord.addChild(fac.createOMText(" "));
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getZ()))));
        elmNode.addChild(elmCoord);

        // Creating element "NodeValues"
        OMElement elmNodeValues = fac.createOMElement("NodeValues", omNs);
        elmNode.addChild(elmNodeValues);

        // Creating elements "Labels"
        if (node.nodeValuesContainsKey(Node.DOF_LABELS)) {
          OMElement elmLabels = fac.createOMElement("DOFLabels", omNs);
          StringPointValues spvDofLabels = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
          positionsOfInterest.clear();
          for (int i = 0; i < spvDofLabels.getSize(); i++) {
            if (!spvDofLabels.getPointValue(i).contains("DiscontinuityByGFEM")
                || !spvDofLabels.getPointValue(i).contains("NewLefmCrackGrowthByGFEM")) {
              positionsOfInterest.add(i);
            }
          }
          numberOfDegreesOfFreedom = positionsOfInterest.size();
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmLabels.addChild(fac.createOMText(
                String.valueOf(node.getNodeValues(Node.DOF_LABELS).getStringPointValue(positionsOfInterest.get(i)))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmLabels.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmLabels);
        }

        // Creating elements "Restraints"
        if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
          OMElement elmRestraints = fac.createOMElement("Restraints", omNs);
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmRestraints.addChild(fac.createOMText(
                String.valueOf(node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(positionsOfInterest.get(i)))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmRestraints.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmRestraints);
        }

        // Creating element "Stiffness"
        if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
          OMElement elmMySpring = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientCLabel(), omNs);
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmMySpring.addChild(fac.createOMText(String.valueOf(
                fmt.format(node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmMySpring.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmMySpring);
        }

        // Creating element "Mass"
        if (node.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
          OMElement elmMyMass = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientALabel(), omNs);
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmMyMass.addChild(fac.createOMText(String.valueOf(
                fmt.format(node.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmMyMass.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmMyMass);
        }

        // Creating element "Damping"
        if (node.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
          OMElement elmMyDamping = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientBLabel(), omNs);
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmMyDamping.addChild(fac.createOMText(String.valueOf(
                fmt.format(node.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmMyDamping.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmMyDamping);
        }

        // Creating elements "PreDisplacement"
        if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
          OMElement elmPreDisplacements = fac
              .createOMElement("Pre" + this.getModel().getProblemDriver().getStateVariableLabel(), omNs);
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmPreDisplacements.addChild(fac.createOMText(String.valueOf(fmt
                .format(node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmPreDisplacements.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmPreDisplacements);
        }

        // Creating elements "PreVelocities"
        if (node.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
          OMElement elmPreVelocities = fac
              .createOMElement("Pre" + this.getModel().getProblemDriver().getDerivedStateVariableLabel(), omNs);
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmPreVelocities.addChild(fac.createOMText(String.valueOf(fmt.format(
                node.getNodeValues(Node.PRE_DERIVED_STATE_VARIABLE).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmPreVelocities.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmPreVelocities);
        }

        // Creating elements "EnrichmentType"
        if (node.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
          OMElement elmEnrichmentType = fac.createOMElement("EnrichmentType", omNs);
          ArrayList<EnrichmentType> enrich = node.getArrayNodeValues(Node.ENRICHMENT_TYPE);
          ArrayList<EnrichmentType> auxEnrich = new ArrayList<EnrichmentType>();
          for (int i = 0; i < enrich.size(); i++) {
            if (!(enrich.get(i) instanceof DiscontinuousEnrichment)) {
              auxEnrich.add(enrich.get(i));
            }
          }
          for (int i = 0; i < auxEnrich.size(); i++) {
            elmEnrichmentType.addChild(fac.createOMText(String.valueOf(auxEnrich.get(i).getLabel())));
            if (i != auxEnrich.size() - 1) {
              elmEnrichmentType.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmEnrichmentType);
        }

        // Creating elements "ScalingFactor"
        if (node.nodeValuesContainsKey(Node.SCALING_FACTOR)) {
          OMElement elmScalingFactor = fac.createOMElement("ScalingFactor", omNs);
          fmt.applyPattern("0.0000000000000000E00");
          DoublePointValues scalingFactor = (DoublePointValues) node.getNodeValues(Node.SCALING_FACTOR);
          for (int i = 0; i < scalingFactor.getSize(); i++) {
            elmScalingFactor
                .addChild(fac.createOMText(String.valueOf(fmt.format(scalingFactor.getDoublePointValue(i)))));
            if (i != scalingFactor.getSize() - 1) {
              elmScalingFactor.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmScalingFactor);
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
      OMElement elmBemNodeList = fac.createOMElement("BemNodeList", omNs);
      elmModel.addChild(elmBemNodeList);

      // Creating elements "Node"
      ListIterator<Node> nodes = model.getNodesList().listIterator();
      while (nodes.hasNext()) {
        bemNode = (BemNode) nodes.next();
        OMElement elmBemNode = fac.createOMElement("BemNode", omNs);
        elmBemNode.addAttribute("label", "" + bemNode.getLabel(), null);
        elmBemNodeList.addChild(elmBemNode);

        // Creating elements "Coord"
        OMElement elmCoord = fac.createOMElement("Coord", omNs);
        fmt.applyPattern("###0.000");
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getPoint().getX()))));
        elmCoord.addChild(fac.createOMText(" "));
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getPoint().getY()))));
        elmCoord.addChild(fac.createOMText(" "));
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getPoint().getZ()))));
        elmBemNode.addChild(elmCoord);

        // Creating element "NodeValues"
        OMElement elmBemNodeValues = fac.createOMElement("BemNodeValues", omNs);
        elmBemNode.addChild(elmBemNodeValues);

        // Creating elements "Internal"
        OMElement elmInternal = fac.createOMElement("Internal", omNs);
        elmInternal.addChild(fac.createOMText(String.valueOf(bemNode.isInternal())));
        elmBemNodeValues.addChild(elmInternal);

        // Creating elements "Restraints"
        if (bemNode.nodeValuesContainsKey(Node.RESTRAINTS)) {
          OMElement elmRestraints = fac.createOMElement("Restraints", omNs);
          for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
            elmRestraints.addChild(
                fac.createOMText(String.valueOf(bemNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i))));
            if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
              elmRestraints.addChild(fac.createOMText(" "));
            }
          }
          elmBemNodeValues.addChild(elmRestraints);
        }

        // Creating element "Stiffness"
        if (bemNode.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
          OMElement elmMySpring = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientCLabel(), omNs);
          fmt.applyPattern("0.000E00");
          for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
            elmMySpring.addChild(fac.createOMText(
                String.valueOf(fmt.format(bemNode.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i)))));
            if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
              elmMySpring.addChild(fac.createOMText(" "));
            }
          }
          elmBemNodeValues.addChild(elmMySpring);
        }

        // Creating element "Mass"
        if (bemNode.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
          OMElement elmMyMass = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientALabel(), omNs);
          fmt.applyPattern("0.000E00");
          for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
            elmMyMass.addChild(fac.createOMText(
                String.valueOf(fmt.format(bemNode.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue(i)))));
            if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
              elmMyMass.addChild(fac.createOMText(" "));
            }
          }
          elmBemNodeValues.addChild(elmMyMass);
        }

        // Creating element "Damping"
        if (bemNode.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
          OMElement elmMyDamping = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientBLabel(), omNs);
          fmt.applyPattern("0.000E00");
          for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
            elmMyDamping.addChild(fac.createOMText(
                String.valueOf(fmt.format(bemNode.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue(i)))));
            if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
              elmMyDamping.addChild(fac.createOMText(" "));
            }
          }
          elmBemNodeValues.addChild(elmMyDamping);
        }

        // Creating elements "PreDisplacement"
        if (bemNode.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
          OMElement elmPreDisplacements = fac
              .createOMElement("Pre" + this.getModel().getProblemDriver().getStateVariableLabel(), omNs);
          fmt.applyPattern("0.000E00");
          for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
            elmPreDisplacements.addChild(fac.createOMText(
                String.valueOf(fmt.format(bemNode.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i)))));
            if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
              elmPreDisplacements.addChild(fac.createOMText(" "));
            }
          }
          elmBemNodeValues.addChild(elmPreDisplacements);
        }

        // Creating elements "PreVelocities"
        if (bemNode.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
          OMElement elmPreVelocities = fac
              .createOMElement("Pre" + this.getModel().getProblemDriver().getDerivedStateVariableLabel(), omNs);
          fmt.applyPattern("0.000E00");
          for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
            elmPreVelocities.addChild(fac.createOMText(String
                .valueOf(fmt.format(bemNode.getNodeValues(Node.PRE_DERIVED_STATE_VARIABLE).getDoublePointValue(i)))));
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
      OMElement elmNodeList = fac.createOMElement("NodeList", omNs);
      elmModel.addChild(elmNodeList);

      // Creating elements "Node"
      ListIterator<Node> nodes = model.getNodesList().listIterator();
      while (nodes.hasNext()) {
        node = nodes.next();
        OMElement elmNode = fac.createOMElement("Node", omNs);
        elmNode.addAttribute("label", "" + node.getLabel(), null);
        elmNodeList.addChild(elmNode);

        // Creating elements "Coord"
        OMElement elmCoord = fac.createOMElement("Coord", omNs);
        fmt.applyPattern("###0.000000"); // rps
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getX()))));
        elmCoord.addChild(fac.createOMText(" "));
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getY()))));
        elmCoord.addChild(fac.createOMText(" "));
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getZ()))));
        elmNode.addChild(elmCoord);

        // Creating element "NodeValues"
        OMElement elmNodeValues = fac.createOMElement("NodeValues", omNs);
        elmNode.addChild(elmNodeValues);

        // Creating elements "Angle"
        if (node.getAngle() != 0) {
          OMElement elmAngle = fac.createOMElement("Angle", omNs);
          elmAngle.addChild(fac.createOMText(String.valueOf(node.getAngle())));
          elmNodeValues.addChild(elmAngle);
        }

        // Creating elements "Labels"
        if (node.nodeValuesContainsKey(Node.DOF_LABELS)) {
          OMElement elmLabels = fac.createOMElement("DOFLabels", omNs);
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            elmLabels
                .addChild(fac.createOMText(String.valueOf(node.getNodeValues(Node.DOF_LABELS).getStringPointValue(i))));
            if (i != node.getNumberOfDegreesOfFreedom() - 1) {
              elmLabels.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmLabels);
        }

        // Creating elements "Restraints"
        if (node.nodeValuesContainsKey(Node.RESTRAINTS) && !(this.model.getIntegrationScheme().equals(Model.SCNI))) {
          OMElement elmRestraints = fac.createOMElement("Restraints", omNs);
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            elmRestraints.addChild(
                fac.createOMText(String.valueOf(node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i))));
            if (i != node.getNumberOfDegreesOfFreedom() - 1) {
              elmRestraints.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmRestraints);
        }

        // Creating element "Stiffness"
        if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
          OMElement elmMySpring = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientCLabel(), omNs);
          fmt.applyPattern("0.000E00");
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            elmMySpring.addChild(fac.createOMText(
                String.valueOf(fmt.format(node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i)))));
            if (i != node.getNumberOfDegreesOfFreedom() - 1) {
              elmMySpring.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmMySpring);
        }

        // Creating element "Mass"
        if (node.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
          OMElement elmMyMass = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientALabel(), omNs);
          fmt.applyPattern("0.000E00");
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            elmMyMass.addChild(fac.createOMText(
                String.valueOf(fmt.format(node.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue(i)))));
            if (i != node.getNumberOfDegreesOfFreedom() - 1) {
              elmMyMass.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmMyMass);
        }

        // Creating element "Damping"
        if (node.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
          OMElement elmMyDamping = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientBLabel(), omNs);
          fmt.applyPattern("0.000E00");
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            elmMyDamping.addChild(fac.createOMText(
                String.valueOf(fmt.format(node.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue(i)))));
            if (i != node.getNumberOfDegreesOfFreedom() - 1) {
              elmMyDamping.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmMyDamping);
        }

        // Creating elements "PreDisplacement"
        if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
          OMElement elmPreDisplacements = fac
              .createOMElement("Pre" + this.getModel().getProblemDriver().getStateVariableLabel(), omNs);
          fmt.applyPattern("0.000E00");
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            elmPreDisplacements.addChild(fac.createOMText(
                String.valueOf(fmt.format(node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i)))));
            if (i != node.getNumberOfDegreesOfFreedom() - 1) {
              elmPreDisplacements.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmPreDisplacements);
        }

        // Creating elements "PreVelocities"
        if (node.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
          OMElement elmPreVelocities = fac
              .createOMElement("Pre" + this.getModel().getProblemDriver().getDerivedStateVariableLabel(), omNs);
          fmt.applyPattern("0.000E00");
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            elmPreVelocities.addChild(fac.createOMText(String
                .valueOf(fmt.format(node.getNodeValues(Node.PRE_DERIVED_STATE_VARIABLE).getDoublePointValue(i)))));
            if (i != node.getNumberOfDegreesOfFreedom() - 1) {
              elmPreVelocities.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmPreVelocities);
        }

        // Creating elements "Displacements"
        if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
          OMElement elmDisplacements = fac.createOMElement(this.getModel().getProblemDriver().getStateVariableLabel(),
              omNs);
          fmt.applyPattern("0.000000000E00"); // rps

          if (!(model instanceof GFemModel)) {
            for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
              elmDisplacements.addChild(fac.createOMText(
                  String.valueOf(fmt.format(node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i)))));
              if (i != node.getNumberOfDegreesOfFreedom() - 1) {
                elmDisplacements.addChild(fac.createOMText(" "));
              }
            }

          } else if (node.getArrayNodeValues(Node.ENRICHMENT_TYPE).size() == 0) {
            for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
              elmDisplacements.addChild(fac.createOMText(
                  String.valueOf(fmt.format(node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i)))));
              if (i != node.getNumberOfDegreesOfFreedom() - 1) {
                elmDisplacements.addChild(fac.createOMText(" "));
              }
            }

          } else {
            GFemElement auxElement = null;
            boolean stop = false;
            int currentNode = 0;
            for (int i = 0; i < model.getElementsList().size(); i++) {
              for (int j = 0; j < model.getElementsList().get(i).getIncidence().size(); j++) {
                if (model.getElementsList().get(i).getIncidence().get(j).getNode().equals(node)) {
                  auxElement = (GFemElement) model.getElementsList().get(i);
                  currentNode = j;
                  stop = true;
                  break;
                }
              }
              if (stop) {
                break;
              }
            }

            IMatrix naturalNodalCoords = auxElement.getElm().getShape().getNaturalNodalCoords();
            double[] naturalCoords = new double[naturalNodalCoords.getNumRow()];

            for (int i = 0; i < naturalNodalCoords.getNumRow(); i++) {
              naturalCoords[i] = naturalNodalCoords.getElement(i, currentNode);
            }

            int numberOfNodes = auxElement.getIncidence().size();
            int problemDimension = auxElement.getNode(0).getDofLables().getSize();
            // Attention: Taking problem dimension from number of dof labels in
            // the first node from
            // element.
            IMatrix cN = new IMatrix(numberOfNodes, problemDimension);
            for (int i = 0; i < numberOfNodes; i++) {
              if (problemDimension == 1) {
                cN.setElement(i, 0, auxElement.getIncidence().get(i).getNode().getPoint().getX());
              } else if (problemDimension == 2) {
                cN.setElement(i, 0, auxElement.getIncidence().get(i).getNode().getPoint().getX());
                cN.setElement(i, 1, auxElement.getIncidence().get(i).getNode().getPoint().getY());
              } else if (problemDimension == 3) {
                cN.setElement(i, 0, auxElement.getIncidence().get(i).getNode().getPoint().getX());
                cN.setElement(i, 1, auxElement.getIncidence().get(i).getNode().getPoint().getY());
                cN.setElement(i, 2, auxElement.getIncidence().get(i).getNode().getPoint().getZ());
              }
            }

            IVector naturalCoordsInGlobalCoords = auxElement.getCartesianPointCoords(naturalCoords);
            IMatrix localDerivates = auxElement.getShape().getDerivedShapeFunction(naturalCoords,
                naturalCoordsInGlobalCoords, cN, auxElement.getIncidence());

            IMatrix shape = null;
            // Larissa
            if (auxElement.getMyProblemDriver() instanceof GfemParametricNotNestedIntegration) {
              ArrayList<Element> localElements = ((GlobalLocalDataManager) dataManager)
                  .getLocalElementsOfGlobalNode(node);
              Element localElement = null;
              if (localElements.isEmpty()) {
                localElement = auxElement;
              } else {
                localElement = localElements.get(0);
              }
              shape = ((NewEnrichedShape) auxElement.getShape()).getShapeFunction(naturalCoords, auxElement,
                  localElement);
            } else {
              if (model instanceof GFemModel && ((GFemElement) auxElement).simplifiedIsStep3()
                  && ((GFemElement) auxElement).isEnrichedAsGlobalLocal()) {
                // HM
                ArrayList<Element> localElements = ((GlobalLocalDataManager) dataManager)
                    .getLocalElementsOfGlobalNode(node);
                Element localElement = localElements.get(0);

                // Transformando para o sistema natural do local:
                double[] natCoordInLocalElement = localElement
                    .getNaturalCoords(new IPoint3d(naturalCoordsInGlobalCoords.getElement(0),
                        naturalCoordsInGlobalCoords.getElement(1), naturalCoordsInGlobalCoords.getElement(2)))
                    .getCoords();

                shape = ((EnrichedShape) auxElement.getShape()).getShapeFunction(natCoordInLocalElement, localElement);
                // shape = ((EnrichedShape)
                // auxElement.getShape()).getShapeFunction(naturalCoords,
                // auxElement);
              } else {
                shape = ((EnrichedShape) auxElement.getShape()).getShapeFunction(naturalCoords, auxElement);
              }
            }

            IMatrix n = auxElement.getAnalysisModel().getStateVariablesOperator(localDerivates, shape, cN);

            IVector variables = new IVector(n.getNumCol());
            int cont = 0;
            for (int i = 0; i < auxElement.getIncidence().size(); i++) {
              for (int j = 0; j < auxElement.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE)
                  .getSize(); j++) {
                variables.addElement(cont, auxElement.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(j));
                cont++;
              }
            }

            IVector stateVariable = n.mul(variables);

            for (int i = 0; i < stateVariable.getSize(); i++) {
              elmDisplacements.addChild(fac.createOMText(String.valueOf(fmt.format(stateVariable.getElement(i)))));
              if (i != stateVariable.getSize() - 1) {
                elmDisplacements.addChild(fac.createOMText(" "));
              }
            }
            for (int i = stateVariable.getSize(); i < node.getNumberOfDegreesOfFreedom(); i++) {
              elmDisplacements.addChild(fac.createOMText(" "));
              elmDisplacements.addChild(fac.createOMText(
                  String.valueOf(fmt.format(node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i)))));
            }
          }

          elmNodeValues.addChild(elmDisplacements);
        }

        // Creating elements "Velocities"
        if (node.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)
            && !(this.model.getIntegrationScheme().equals(Model.SCNI))) {
          OMElement elmVelocities = fac
              .createOMElement(this.getModel().getProblemDriver().getDerivedStateVariableLabel(), omNs);
          fmt.applyPattern("0.000000000E00"); // rps
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            elmVelocities.addChild(fac.createOMText(
                String.valueOf(fmt.format(node.getNodeValues(Node.DERIVED_STATE_VARIABLE).getDoublePointValue(i)))));
            if (i != node.getNumberOfDegreesOfFreedom() - 1) {
              elmVelocities.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmVelocities);
        }

        // Creating elements "Accelerations"
        if (node.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)
            && !(this.model.getIntegrationScheme().equals(Model.SCNI))) {
          OMElement elmAccelerations = fac
              .createOMElement(this.getModel().getProblemDriver().getSecondDerivedStateVariableLabel(), omNs);
          fmt.applyPattern("0.000000000E00"); // rps
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            DoublePointValues dpv = (DoublePointValues) node.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE);
            elmAccelerations.addChild(fac.createOMText(String.valueOf(fmt.format(dpv.getDoublePointValue(i)))));
            if (i != node.getNumberOfDegreesOfFreedom() - 1) {
              elmAccelerations.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmAccelerations);
        }

        if (!(solution instanceof ModalVibration) && !(this.model.getIntegrationScheme().equals(Model.SCNI))) {
          // Creating elements "Reactions"
          if (node.nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
            OMElement elmReactions = fac
                .createOMElement(this.getModel().getProblemDriver().getUnknownDualVariableLabel(), omNs);
            fmt.applyPattern("0.000E00");
            for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
              elmReactions.addChild(fac.createOMText(
                  String.valueOf(fmt.format(node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).getDoublePointValue(i)))));
              if (i != node.getNumberOfDegreesOfFreedom() - 1) {
                elmReactions.addChild(fac.createOMText(" "));
              }
            }
            elmNodeValues.addChild(elmReactions);
          }
        }

        // Creating elements "Mfree Nodal Strains"
        if (model.getIntegrationScheme().equals(Model.SCNI)) {
          int intVar = ((MfreeModel) this.model).getMfreeNode(node.getLabel()).getNodalIntegrationCell()
              .getAnalysisModel().getNumberOfInternalVariables();
          OMElement nodeStrains = fac.createOMElement(this.getModel().getProblemDriver().getMpInternalVariableLabel(),
              omNs);
          fmt.applyPattern("0.000000000E00");
          for (int i = 0; i < intVar; i++) {
            nodeStrains.addChild(fac.createOMText(
                String.valueOf(fmt.format(node.getNodeValues(Node.MFREE_NODAL_STRAINS).getDoublePointValue(i)))));
            if (i != intVar - 1) {
              nodeStrains.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(nodeStrains);

          // Creating elements "Mfree Nodal Stresses"
          OMElement nodeStresses = fac
              .createOMElement(this.getModel().getProblemDriver().getMpInternalDualVariableLabel(), omNs);
          fmt.applyPattern("0.000000000E00");
          for (int i = 0; i < intVar; i++) {
            nodeStresses.addChild(fac.createOMText(
                String.valueOf(fmt.format(node.getNodeValues(Node.MFREE_NODAL_STRESSES).getDoublePointValue(i)))));
            if (i != intVar - 1) {
              nodeStresses.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(nodeStresses);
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
      OMElement elmNodeList = fac.createOMElement("BemNodeList", omNs);
      elmModel.addChild(elmNodeList);

      // Creating elements "Node"
      ListIterator<Node> nodes = model.getNodesList().listIterator();
      while (nodes.hasNext()) {
        bemNode = (BemNode) nodes.next();

        if (bemNode.isActive()) {

          OMElement elmBemNode = fac.createOMElement("BemNode", omNs);
          elmBemNode.addAttribute("label", "" + bemNode.getLabel(), null);
          elmNodeList.addChild(elmBemNode);

          // Creating elements "Coord"
          OMElement elmCoord = fac.createOMElement("Coord", omNs);
          fmt.applyPattern("###0.000");
          elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getPoint().getX()))));
          elmCoord.addChild(fac.createOMText(" "));
          elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getPoint().getY()))));
          elmCoord.addChild(fac.createOMText(" "));
          elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getPoint().getZ()))));
          elmBemNode.addChild(elmCoord);

          // Creating element "NodeValues"
          OMElement elmBemNodeValues = fac.createOMElement("BemNodeValues", omNs);
          elmBemNode.addChild(elmBemNodeValues);

          // Creating elements "Internal"
          OMElement elmInternal = fac.createOMElement("Internal", omNs);
          elmInternal.addChild(fac.createOMText(String.valueOf(bemNode.isInternal())));
          elmBemNodeValues.addChild(elmInternal);

          // Creating elements "Angle"
          if (bemNode.getAngle() != 0) {
            OMElement elmAngle = fac.createOMElement("Angle", omNs);
            elmAngle.addChild(fac.createOMText(String.valueOf(bemNode.getAngle())));
            elmBemNodeValues.addChild(elmAngle);
          }

          // Creating elements "Labels"
          if (bemNode.nodeValuesContainsKey(Node.DOF_LABELS)) {
            OMElement elmLabels = fac.createOMElement("DOFLabels", omNs);
            for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
              elmLabels.addChild(
                  fac.createOMText(String.valueOf(bemNode.getNodeValues(Node.DOF_LABELS).getStringPointValue(i))));
              if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
                elmLabels.addChild(fac.createOMText(" "));
              }
            }
            elmBemNodeValues.addChild(elmLabels);
          }

          // Creating elements "Restraints"
          if (bemNode.nodeValuesContainsKey(Node.RESTRAINTS)) {
            OMElement elmRestraints = fac.createOMElement("Restraints", omNs);
            for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
              elmRestraints.addChild(
                  fac.createOMText(String.valueOf(bemNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i))));
              if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
                elmRestraints.addChild(fac.createOMText(" "));
              }
            }
            elmBemNodeValues.addChild(elmRestraints);
          }

          // Creating element "Stiffness"
          if (bemNode.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
            OMElement elmMySpring = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientCLabel(),
                omNs);
            fmt.applyPattern("0.000E00");
            for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
              elmMySpring.addChild(fac.createOMText(
                  String.valueOf(fmt.format(bemNode.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i)))));
              if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
                elmMySpring.addChild(fac.createOMText(" "));
              }
            }
            elmBemNodeValues.addChild(elmMySpring);
          }

          // Creating element "Mass"
          if (bemNode.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
            OMElement elmMyMass = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientALabel(), omNs);
            fmt.applyPattern("0.000E00");
            for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
              elmMyMass.addChild(fac.createOMText(
                  String.valueOf(fmt.format(bemNode.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue(i)))));
              if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
                elmMyMass.addChild(fac.createOMText(" "));
              }
            }
            elmBemNodeValues.addChild(elmMyMass);
          }

          // Creating element "Damping"
          if (bemNode.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
            OMElement elmMyDamping = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientBLabel(),
                omNs);
            fmt.applyPattern("0.000E00");
            for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
              elmMyDamping.addChild(fac.createOMText(
                  String.valueOf(fmt.format(bemNode.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue(i)))));
              if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
                elmMyDamping.addChild(fac.createOMText(" "));
              }
            }
            elmBemNodeValues.addChild(elmMyDamping);
          }

          // Creating elements "PreDisplacement"
          if (bemNode.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
            OMElement elmPreDisplacements = fac
                .createOMElement("Pre" + this.getModel().getProblemDriver().getStateVariableLabel(), omNs);
            fmt.applyPattern("0.000E00");
            for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
              elmPreDisplacements.addChild(fac.createOMText(
                  String.valueOf(fmt.format(bemNode.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i)))));
              if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
                elmPreDisplacements.addChild(fac.createOMText(" "));
              }
            }
            elmBemNodeValues.addChild(elmPreDisplacements);
          }

          // Creating elements "PreVelocities"
          if (bemNode.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
            OMElement elmPreVelocities = fac
                .createOMElement("Pre" + this.getModel().getProblemDriver().getDerivedStateVariableLabel(), omNs);
            fmt.applyPattern("0.000E00");
            for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
              elmPreVelocities.addChild(fac.createOMText(String
                  .valueOf(fmt.format(bemNode.getNodeValues(Node.PRE_DERIVED_STATE_VARIABLE).getDoublePointValue(i)))));
              if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
                elmPreVelocities.addChild(fac.createOMText(" "));
              }
            }
            elmBemNodeValues.addChild(elmPreVelocities);
          }

          // Creating elements "Displacements"
          if (bemNode.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
            OMElement elmDisplacements = fac.createOMElement(this.getModel().getProblemDriver().getStateVariableLabel(),
                omNs);
            fmt.applyPattern("0.000E00");
            for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
              elmDisplacements.addChild(fac.createOMText(
                  String.valueOf(fmt.format(bemNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i)))));
              if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
                elmDisplacements.addChild(fac.createOMText(" "));
              }
            }
            elmBemNodeValues.addChild(elmDisplacements);
          }

          // Creating elements "Velocities"
          if (bemNode.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
            OMElement elmVelocities = fac
                .createOMElement(this.getModel().getProblemDriver().getDerivedStateVariableLabel(), omNs);
            fmt.applyPattern("0.000E00");
            for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
              elmVelocities.addChild(fac.createOMText(String
                  .valueOf(fmt.format(bemNode.getNodeValues(Node.DERIVED_STATE_VARIABLE).getDoublePointValue(i)))));
              if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
                elmVelocities.addChild(fac.createOMText(" "));
              }
            }
            elmBemNodeValues.addChild(elmVelocities);
          }

          // Creating elements "Accelerations"
          if (bemNode.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
            OMElement elmAccelerations = fac
                .createOMElement(this.getModel().getProblemDriver().getSecondDerivedStateVariableLabel(), omNs);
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
              OMElement elmReactions = fac
                  .createOMElement(this.getModel().getProblemDriver().getUnknownDualVariableLabel(), omNs);
              fmt.applyPattern("0.000E00");
              for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
                elmReactions.addChild(fac.createOMText(String
                    .valueOf(fmt.format(bemNode.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).getDoublePointValue(i)))));
                if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
                  elmReactions.addChild(fac.createOMText(" "));
                }
              }
              elmBemNodeValues.addChild(elmReactions);
            }
          }

        }

      } // End of creating element "Node"

      // Creating elements "geometricNode"
      ListIterator<Node> geometricNodes = ((BemModel) model).getGeometricNodesList().listIterator();
      while (geometricNodes.hasNext()) {
        bemNode = (BemNode) geometricNodes.next();
        ArrayList<BemElement> activeBemElements = ((BemModel) model).getActiveElementsList();
        int geomNodeNumOfActiveElements = 0;
        for (BemElement be : activeBemElements) {
          if (be.coincidesWithAnElementBoundaryPoint(bemNode)) {
            geomNodeNumOfActiveElements++;
          }
        }
        if (geomNodeNumOfActiveElements != 0) {
          OMElement elmBemNode = fac.createOMElement("BemNode", omNs);
          elmBemNode.addAttribute("label", "" + bemNode.getLabel(), null);
          elmNodeList.addChild(elmBemNode);

          // Creating elements "Coord"
          OMElement elmCoord = fac.createOMElement("Coord", omNs);
          fmt.applyPattern("###0.000");
          elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getPoint().getX()))));
          elmCoord.addChild(fac.createOMText(" "));
          elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getPoint().getY()))));
          elmCoord.addChild(fac.createOMText(" "));
          elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(bemNode.getPoint().getZ()))));
          elmBemNode.addChild(elmCoord);

          // Creating element "NodeValues"
          OMElement elmBemNodeValues = fac.createOMElement("BemNodeValues", omNs);
          elmBemNode.addChild(elmBemNodeValues);

          // Creating elements "Internal"
          OMElement elmInternal = fac.createOMElement("Internal", omNs);
          elmInternal.addChild(fac.createOMText(String.valueOf(bemNode.isInternal())));
          elmBemNodeValues.addChild(elmInternal);

          // Creating elements "Angle"
          if (bemNode.getAngle() != 0) {
            OMElement elmAngle = fac.createOMElement("Angle", omNs);
            elmAngle.addChild(fac.createOMText(String.valueOf(bemNode.getAngle())));
            elmBemNodeValues.addChild(elmAngle);
          }

          // Creating elements "Labels"
          if (bemNode.nodeValuesContainsKey(Node.DOF_LABELS)) {
            OMElement elmLabels = fac.createOMElement("DOFLabels", omNs);
            for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
              elmLabels.addChild(
                  fac.createOMText(String.valueOf(bemNode.getNodeValues(Node.DOF_LABELS).getStringPointValue(i))));
              if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
                elmLabels.addChild(fac.createOMText(" "));
              }
            }
            elmBemNodeValues.addChild(elmLabels);
          }

          // Creating elements "Restraints"
          if (bemNode.nodeValuesContainsKey(Node.RESTRAINTS)) {
            OMElement elmRestraints = fac.createOMElement("Restraints", omNs);
            for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
              elmRestraints.addChild(
                  fac.createOMText(String.valueOf(bemNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i))));
              if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
                elmRestraints.addChild(fac.createOMText(" "));
              }
            }
            elmBemNodeValues.addChild(elmRestraints);
          }

          // Creating element "Stiffness"
          if (bemNode.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
            OMElement elmMySpring = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientCLabel(),
                omNs);
            fmt.applyPattern("0.000E00");
            for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
              elmMySpring.addChild(fac.createOMText(
                  String.valueOf(fmt.format(bemNode.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i)))));
              if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
                elmMySpring.addChild(fac.createOMText(" "));
              }
            }
            elmBemNodeValues.addChild(elmMySpring);
          }

          // Creating element "Mass"
          if (bemNode.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
            OMElement elmMyMass = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientALabel(), omNs);
            fmt.applyPattern("0.000E00");
            for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
              elmMyMass.addChild(fac.createOMText(
                  String.valueOf(fmt.format(bemNode.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue(i)))));
              if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
                elmMyMass.addChild(fac.createOMText(" "));
              }
            }
            elmBemNodeValues.addChild(elmMyMass);
          }

          // Creating element "Damping"
          if (bemNode.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
            OMElement elmMyDamping = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientBLabel(),
                omNs);
            fmt.applyPattern("0.000E00");
            for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
              elmMyDamping.addChild(fac.createOMText(
                  String.valueOf(fmt.format(bemNode.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue(i)))));
              if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
                elmMyDamping.addChild(fac.createOMText(" "));
              }
            }
            elmBemNodeValues.addChild(elmMyDamping);
          }

          // Creating elements "PreDisplacement"
          if (bemNode.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
            OMElement elmPreDisplacements = fac
                .createOMElement("Pre" + this.getModel().getProblemDriver().getStateVariableLabel(), omNs);
            fmt.applyPattern("0.000E00");
            for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
              elmPreDisplacements.addChild(fac.createOMText(
                  String.valueOf(fmt.format(bemNode.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i)))));
              if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
                elmPreDisplacements.addChild(fac.createOMText(" "));
              }
            }
            elmBemNodeValues.addChild(elmPreDisplacements);
          }

          // Creating elements "PreVelocities"
          if (bemNode.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
            OMElement elmPreVelocities = fac
                .createOMElement("Pre" + this.getModel().getProblemDriver().getDerivedStateVariableLabel(), omNs);
            fmt.applyPattern("0.000E00");
            for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
              elmPreVelocities.addChild(fac.createOMText(String
                  .valueOf(fmt.format(bemNode.getNodeValues(Node.PRE_DERIVED_STATE_VARIABLE).getDoublePointValue(i)))));
              if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
                elmPreVelocities.addChild(fac.createOMText(" "));
              }
            }
            elmBemNodeValues.addChild(elmPreVelocities);
          }

          // Creating elements "Displacements"
          if (bemNode.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
            OMElement elmDisplacements = fac.createOMElement(this.getModel().getProblemDriver().getStateVariableLabel(),
                omNs);
            fmt.applyPattern("0.000E00");
            for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
              elmDisplacements.addChild(fac.createOMText(
                  String.valueOf(fmt.format(bemNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i)))));
              if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
                elmDisplacements.addChild(fac.createOMText(" "));
              }
            }
            elmBemNodeValues.addChild(elmDisplacements);
          }

          // Creating elements "Velocities"
          if (bemNode.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
            OMElement elmVelocities = fac
                .createOMElement(this.getModel().getProblemDriver().getDerivedStateVariableLabel(), omNs);
            fmt.applyPattern("0.000E00");
            for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
              elmVelocities.addChild(fac.createOMText(String
                  .valueOf(fmt.format(bemNode.getNodeValues(Node.DERIVED_STATE_VARIABLE).getDoublePointValue(i)))));
              if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
                elmVelocities.addChild(fac.createOMText(" "));
              }
            }
            elmBemNodeValues.addChild(elmVelocities);
          }

          // Creating elements "Accelerations"
          if (bemNode.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
            OMElement elmAccelerations = fac
                .createOMElement(this.getModel().getProblemDriver().getSecondDerivedStateVariableLabel(), omNs);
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
              OMElement elmReactions = fac
                  .createOMElement(this.getModel().getProblemDriver().getUnknownDualVariableLabel(), omNs);
              fmt.applyPattern("0.000E00");
              for (int i = 0; i < bemNode.getNumberOfDegreesOfFreedom(); i++) {
                elmReactions.addChild(fac.createOMText(String
                    .valueOf(fmt.format(bemNode.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).getDoublePointValue(i)))));
                if (i != bemNode.getNumberOfDegreesOfFreedom() - 1) {
                  elmReactions.addChild(fac.createOMText(" "));
                }
              }
              elmBemNodeValues.addChild(elmReactions);
            }
          }
        }
      } // End of creating element "geometricNode"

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
      OMElement elmElementList = fac.createOMElement("ElementList", omNs);
      elmModel.addChild(elmElementList);

      // Creating elements "Element"
      ListIterator<Element> elms = model.getElementsList().listIterator();
      while (elms.hasNext()) {
        // elm = elms.next();
        // OMElement elmElement = fac.createOMElement("Element",
        // omNs);
        // if (elm instanceof FrameElement) {
        // String auxShape = elm.getShape().getClass().getSimpleName();
        // //INCLUSAO!
        // elmElement.addAttribute("class", "" + elm.getClass().getSimpleName()
        // + "." + auxShape, null); //INCLUSAO!
        // //elmElement.addAttribute("class", "" +
        // elm.getClass().getSimpleName(), null); //EXCLUSAO!
        // } else {
        // if (model instanceof BemModel && ((BemElement) elm).isInternal()) {
        // elmElement.addAttribute("class", "" +
        // elm.getClass().getSuperclass().getSimpleName() + "." + "BemCell" +
        // "." + elm.getShape().getClass().getSimpleName(), null);
        // } else {
        // elmElement.addAttribute("class", "" +
        // elm.getClass().getSuperclass().getSimpleName() + "." +
        // elm.getClass().getSimpleName() + "." +
        // elm.getShape().getClass().getSimpleName(), null);
        // }
        // }

        elm = elms.next();
        OMElement elmElement = fac.createOMElement("Element", omNs);
        if (elm instanceof FrameElement) {
          String auxShape = elm.getShape().getClass().getSimpleName();
          elmElement.addAttribute("class", "" + elm.getClass().getSimpleName() + "." + auxShape, null);
        } else {
          String auxShape = elm.getShape().getClass().getSimpleName();
          String auxElm = elm.getClass().getSimpleName();
          if (model instanceof GFemModel) {
            auxShape = elm.getShape().getOriginalShape().getClass().getSimpleName();
            auxElm = ((GFemElement) elm).getElm().getClass().getSimpleName();

          }
          String s = elm.getClass().getSuperclass().getSimpleName() + "." + auxElm + "." + auxShape;
          if (model instanceof BemModel && ((BemElement) elm).isInternal()) {
            s = elm.getClass().getSuperclass().getSimpleName() + "." + "BemCell" + "." + auxShape;
          }
          elmElement.addAttribute("class", "" + s, null);
        }

        elmElement.addAttribute("label", "" + elm.getLabel(), null);
        if (elm.getInfo() != null) {
          elmElement.addAttribute("info", "" + elm.getInfo(), null);
        }
        elmElementList.addChild(elmElement);

        // Creating element "Incidence"
        OMElement elmIncidence = fac.createOMElement("Incidence", omNs);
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
        OMElement elmElementAnalysisModel = fac.createOMElement("AnalysisModel", omNs);
        elmElementAnalysisModel.addChild(fac.createOMText(elm.getAnalysisModel().getLabel()));
        elmElement.addChild(elmElementAnalysisModel);

        // Creating DOM element "IntegrationOrder"
        if (elm instanceof ParametricElement) {
          int[] io = ((ParametricElement) elm).getIntegrationOrder();
          if (io[0] != 0) {
            OMElement elmIntegOrder = fac.createOMElement("IntegrationOrder", omNs);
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
          OMElement elmElementConstitutiveModel = fac.createOMElement("ConstitutiveModel", omNs);
          elmElementConstitutiveModel.addChild(fac.createOMText(elm.getConstitutiveModel().getLabel()));
          elmElement.addChild(elmElementConstitutiveModel);
        }

        // Creating element "ElementNodeValues"
        OMElement elmNodeValues = fac.createOMElement("ElementNodeValues", omNs);
        boolean existsElementNodeValues = false;
        Iterator<ElementNode> enIter = elm.getIncidence().iterator();
        while (enIter.hasNext()) {
          ElementNode en = enIter.next();

          // Creating element "Liberations"
          if (en.elementNodeValuesContainsKey(ElementNode.LIBERATIONS)) {
            existsElementNodeValues = true;
            OMElement elmLiberations = fac.createOMElement("Liberations", omNs);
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
            OMElement elmElmPreDispl = fac.createOMElement("ElmPreDisplacements", omNs);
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
        OMElement elmTractionPrescribed = fac.createOMElement("TractionPrescribed", omNs);
        boolean existsTractionPrescribed = false;
        Iterator<ElementNode> enTpIter = elm.getIncidence().iterator();
        while (enTpIter.hasNext()) {
          ElementNode en = enTpIter.next();

          // Creating element "ElmBemNode"
          if (en.elementNodeValuesContainsKey(ElementNode.TRACTION_PRESCRIBED)) {
            existsTractionPrescribed = true;
            OMElement elmBemNodeTractionPrescribed = fac.createOMElement("ElmBemNode", omNs);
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
        OMElement elmElmDegenerations = fac.createOMElement("ElmDegenerations", omNs);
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
      OMElement elmElementList = fac.createOMElement("ElementList", omNs);
      elmModel.addChild(elmElementList);

      // Creating elements "Element"
      ListIterator<Element> elms;
      ArrayList<Element> elemList = model.getElementsList();
      // Mesh free elements list is the list of integration cells.
      if (model instanceof MfreeModel) {
        if (model.getIntegrationScheme().equals(Model.SCNI)) {
          ArrayList<Element> mfreeList = new ArrayList<Element>();
          if (((MfreeModel) model).getVoronoiPostProcessor()) {
            mfreeList = ((MfreeModel) model).getMfreeElementsList();
          } else {
            mfreeList = model.getElementsToTriangulation();
          }
          elms = mfreeList.listIterator();
        } else if (model instanceof HpCloudModel) {
          ArrayList<Element> cellList = ((HpCloudModel) model).getMfreeElementsList();
          elms = cellList.listIterator();
        } else {
          ArrayList<Element> cellList = ((MfreeModel) model).getMfreeElementsList();
          elms = cellList.listIterator();
        }
      } else {
        elms = elemList.listIterator();
      }

      while (elms.hasNext()) {
        elm = elms.next();
        if (!(elm instanceof BemElement) || (elm instanceof BemElement && ((BemElement) elm).isActive())) {
          OMElement elmElement = fac.createOMElement("Element", omNs);
          if (elm instanceof FrameElement) {
            String auxShape = elm.getShape().getClass().getSimpleName();
            elmElement.addAttribute("class", "" + elm.getClass().getSimpleName() + "." + auxShape, null);
          } else {
            String auxShape = elm.getShape().getClass().getSimpleName();
            String auxElm = elm.getClass().getSimpleName();

            // Karla doutorado
            if (model instanceof XigaModel) {
              auxShape = elm.getShape().getOriginalShape().getClass().getSimpleName();
              auxElm = ((XigaElement) elm).getElm().getClass().getSimpleName();
            }
            // Karla doutorado

            if (model instanceof GFemModel) {
              auxShape = elm.getShape().getOriginalShape().getClass().getSimpleName();
              auxElm = ((GFemElement) elm).getElm().getClass().getSimpleName();
            }
            if (model instanceof XFemModel) {
              auxShape = auxElm;
              auxElm = elm.getClass().getSuperclass().getSimpleName();
            }
            String s = elm.getClass().getSuperclass().getSimpleName() + "." + auxElm + "." + auxShape;
            if (model instanceof BemModel && ((BemElement) elm).isInternal()) {
              s = elm.getClass().getSuperclass().getSimpleName() + "." + "BemCell" + "." + auxShape;
            }
            if (model instanceof XFemModel) {
              s = elm.getClass().getSuperclass().getSuperclass().getSuperclass().getSimpleName() + "."
                  + elm.getClass().getSuperclass().getSuperclass().getSimpleName() + "." + auxElm + "." + auxShape;
            }
            elmElement.addAttribute("class", "" + s, null);
          }
          elmElement.addAttribute("label", "" + elm.getLabel(), null);
          if (elm.getInfo() != null) {
            elmElement.addAttribute("info", "" + elm.getInfo(), null);
          }
          elmElementList.addChild(elmElement);

          // Creating element "Incidence"
          OMElement elmIncidence = fac.createOMElement("Incidence", omNs);
          ListIterator<ElementNode> elementNodes;
          if (elm instanceof CompositeElement) {
            elementNodes = ((CompositeElement) elm).getParentIncidence().listIterator();
          } else if (elm instanceof BemConstantElement) {
            elementNodes = ((BemConstantElement) elm).getGeometricIncidences().listIterator();
          } else if (elm instanceof HpCloudMfreeCell) {
            elementNodes = ((HpCloudMfreeCell) elm).getParametricElm().getIncidence().listIterator();
          } else {
            elementNodes = elm.getIncidence().listIterator();
          }

          while (elementNodes.hasNext()) {
            ElementNode en = elementNodes.next();
            elmIncidence.addChild(fac.createOMText(String.valueOf(en.getNode().getLabel())));
            if (elementNodes.hasNext()) {
              elmIncidence.addChild(fac.createOMText(" "));
            }
            elmElement.addChild(elmIncidence);
          }

          // Karla doutorado

          // Creating Iga Incidence

          /*
           * if (model instanceof XigaModel) { OMElement elmIncidenceIga =
           * fac.createOMElement("IncidenceIga", omNs); ListIterator<ElementNode>
           * elementNodesIga;
           * 
           * elementNodesIga = ((XigaElement) elm).getVerticesIga().listIterator();
           * 
           * while (elementNodesIga.hasNext()) { ElementNode en = elementNodesIga.next();
           * 
           * // Creating elements "Coord" OMElement elmCoord =
           * fac.createOMElement("Coord", omNs); fmt.applyPattern("###0.000000"); // rps
           * elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(en.getPoint().
           * getX())))); elmCoord.addChild(fac.createOMText(" "));
           * elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(en.getPoint().
           * getY())))); elmCoord.addChild(fac.createOMText(" "));
           * elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(en.getPoint().
           * getZ())))); elmIncidenceIga.addChild(elmCoord);
           * elmElement.addChild(elmIncidenceIga); }
           * 
           * }
           */

          // Karla doutorado

          // Creating element "Geometric incidence"
          // if (elm instanceof BemConstantElement) {
          //
          // OMElement elmGeometricIncidence =
          // fac.createOMElement("GeometricIncidence",
          // omNs);
          // ListIterator<ElementNode> elementGeometricNodes =
          // ((BemConstantElement) elm).getGeometricIncidences().listIterator();
          //
          // while (elementGeometricNodes.hasNext()) {
          // ElementNode en = elementGeometricNodes.next();
          // elmGeometricIncidence.addChild(fac.createOMText(String.valueOf(en.getNode().getLabel())));
          // if (elementGeometricNodes.hasNext()) {
          // elmGeometricIncidence.addChild(fac.createOMText(" "));
          // }
          // elmElement.addChild(elmGeometricIncidence);
          // }
          //
          // }

          // Creating element "Voronoi Vertices"
          if (model instanceof MfreeModel && ((MfreeModel) model).getVoronoiPostProcessor()) {
            OMElement elmVoronoiVertices = fac.createOMElement("VoronoiVertices", omNs);
            ListIterator<IPoint3d> cellVertices;
            cellVertices = ((NodalIntegrationCell) elm).getListOfBoundariesVertices().listIterator();
            int j = 0;
            while (cellVertices.hasNext()) {
              OMElement elmVoronoiVertice = fac.createOMElement("VoronoiVertice", omNs);
              ++j;
              elmVoronoiVertice.addAttribute("label", elm.getLabel() + "_" + String.valueOf(j), null);
              IPoint3d vertice = cellVertices.next();
              OMElement verticesCoords = fac.createOMElement("VCoord", omNs);
              fmt.applyPattern("###0.000000");
              verticesCoords.addChild(fac.createOMText(String.valueOf(fmt.format(vertice.getX()))));
              verticesCoords.addChild(fac.createOMText(" "));
              verticesCoords.addChild(fac.createOMText(String.valueOf(fmt.format(vertice.getY()))));
              verticesCoords.addChild(fac.createOMText(" "));
              verticesCoords.addChild(fac.createOMText(String.valueOf(fmt.format(vertice.getZ()))));
              elmVoronoiVertice.addChild(verticesCoords);

              if (cellVertices.hasNext()) {
                elmVoronoiVertices.addChild(fac.createOMText(" "));
              }
              elmVoronoiVertices.addChild(elmVoronoiVertice);
            }
            elmElement.addChild(elmVoronoiVertices);
          }

          if (!(model.getIntegrationScheme().equals(Model.SCNI))) {
            // Creatin element "MyProblemDrive"
            if (elm instanceof CompositeElement) {
              OMElement elmElementAnalysisModel = fac.createOMElement("ProblemDriver", omNs);
              elmElementAnalysisModel
                  .addChild(fac.createOMText(((CompositeElement) elm).getMyProblemDriver().getClass().getSimpleName()));
              elmElement.addChild(elmElementAnalysisModel);
            }
          }

          // Creating element "AnalysisModel"
          OMElement elmElementAnalysisModel = fac.createOMElement("AnalysisModel", omNs);
          if (elm instanceof CompositeElement) {
            elmElementAnalysisModel.addChild(fac.createOMText(elm.getAnalysisModel().getLabel()));
          } else {
            elmElementAnalysisModel.addChild(fac.createOMText(elm.getAnalysisModel().getClass().getSimpleName()));
          }
          elmElement.addChild(elmElementAnalysisModel);

          if (!(model.getIntegrationScheme().equals(Model.SCNI))) {
            // Creating DOM element "Angle"
            if (elm.getAnalysisModel() instanceof ContactPointPlane) {
              double io = ((Bar) elm).getOrientation();
              OMElement angle = fac.createOMElement("Angle", omNs);
              angle.addChild(fac.createOMText(String.valueOf(io)));
              elmElement.addChild(angle);
            }

            // Creating DOM element "IntegrationOrder"
            if (elm instanceof ParametricElement) {
              int[] io = ((ParametricElement) elm).getIntegrationOrder();
              if (io[0] != 0) {
                OMElement elmIntegOrder = fac.createOMElement("IntegrationOrder", omNs);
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
              OMElement elmElementConstitutiveModel = fac.createOMElement("ConstitutiveModel", omNs);
              elmElementConstitutiveModel.addChild(fac.createOMText(elm.getConstitutiveModel().getLabel()));
              elmElement.addChild(elmElementConstitutiveModel);
            }
          }

          OMElement elmInternalValues = fac.createOMElement("ElementInternalValues", omNs);

          // Creating elements "IntVarLabels" associated with AnalysisModel
          OMElement elmIntVarLabels = fac.createOMElement("IntVarLabels", omNs);
          String[] labels;

          if (elm instanceof CompositeElement) {
            labels = ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                .getInternalVariablesLabels();
            for (int i = 0; i < ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                .getNumberOfInternalVariables(); i++) {
              elmIntVarLabels.addChild(fac.createOMText(labels[i]));
              if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
                elmIntVarLabels.addChild(fac.createOMText(" "));
              }
            }
          } else {
            labels = elm.getAnalysisModel().getInternalVariablesLabels();
            for (int i = 0; i < elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
              elmIntVarLabels.addChild(fac.createOMText(labels[i]));
              if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
                elmIntVarLabels.addChild(fac.createOMText(" "));
              }
            }
          }

          elmInternalValues.addChild(elmIntVarLabels);

          // Creating elements "DualIntVarLabels" associated with AnalysisModel
          OMElement dualIntVarLabels = fac.createOMElement("DualIntVarLabels", omNs);
          if (elm instanceof CompositeElement) {

            String[] labels2 = ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                .getDualInternalVariablesLabels();
            for (int i = 0; i < ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                .getNumberOfDualInternalVariables(); i++) {
              dualIntVarLabels.addChild(fac.createOMText(labels2[i]));
              if (i != ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                  .getNumberOfDualInternalVariables() - 1) {
                dualIntVarLabels.addChild(fac.createOMText(" "));
              }
            }

          } else {
            String[] labels2 = elm.getAnalysisModel().getDualInternalVariablesLabels();
            for (int i = 0; i < elm.getAnalysisModel().getNumberOfDualInternalVariables(); i++) {
              dualIntVarLabels.addChild(fac.createOMText(labels2[i]));
              if (i != elm.getAnalysisModel().getNumberOfDualInternalVariables() - 1) {
                dualIntVarLabels.addChild(fac.createOMText(" "));
              }
            }
          }
          elmInternalValues.addChild(dualIntVarLabels);

          // - Pegar, em cada T3, a degenera��o de cada um de seus 3 n�s
          // - Persistir esssa degenera��o com seus valores inernos
          // - retirar a persist�ncia dos valores internos para os n�s,
          // retirar do arquivo XSD tamb�m
          //

          if (!(this.model.getIntegrationScheme().equals(Model.SCNI))) {
            // Creating elements "ConstitutiveVariablesLabels"
            if (!(elm.getDegenerations().get(0).getRepresentation() == null) && elm.getDegenerations().get(0)
                .getRepresentation().getConstitutiveVariables().containsKey(Degeneration.CONSTITUTIVE_VARIABLES)) {
              OMElement constVarLabels = fac.createOMElement("ConstitutiveVariablesLabels", omNs);
              String[] cvLabels = elm.getConstitutiveModel().getConstitutiveVariablesLabels();
              for (int i = 0; i < cvLabels.length; i++) {
                constVarLabels.addChild(fac.createOMText(cvLabels[i]));
                if (i != cvLabels.length - 1) {
                  constVarLabels.addChild(fac.createOMText(" "));
                }
              }
              elmInternalValues.addChild(constVarLabels);
            }
          }

          elmElement.addChild(elmInternalValues);

          if (!(this.model.getIntegrationScheme().equals(Model.SCNI))) {
            // Creating elements "DamageVarLabels"
            if (!(elm.getDegenerations().get(0).getRepresentation() == null) && elm.getDegenerations().get(0)
                .getRepresentation().getConstitutiveVariables().containsKey(Degeneration.DAMAGE_VALUES)) {
              OMElement damageVarLabels = fac.createOMElement("DamageVarLabels", omNs);
              int size = ((IVector) elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables()
                  .get(Degeneration.DAMAGE_VALUES)).getSize();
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

            // ***ELEMENTS' DEGENERATIONS TREE***
            // Creating element "ElmDegenerations"
            OMElement elmElmDegenerations = fac.createOMElement("ElmDegenerations", omNs);
            if (isRandomParticleModel || model instanceof RandomDegenerationModel) {
              // If MesostructureModel it's possible to have different dgn
              // inside an element - HM
              ListIterator<Degeneration> elmDgnIter = elm.getDegenerations().listIterator();
              while (elmDgnIter.hasNext()) {
                String dgnOrigLabel = elmDgnIter.next().getOriginalLabel().concat(" ");
                elmElmDegenerations.addChild(fac.createOMText(dgnOrigLabel));
                elmElement.addChild(elmElmDegenerations);
              }
            } else {
              elmElmDegenerations.addChild(fac.createOMText(elm.getDegenerations().get(0).getOriginalLabel()));
              elmElement.addChild(elmElmDegenerations);
            }

            if (!(solution instanceof ModalVibration)) {
              if (!(model instanceof BemModel)) {
                if (elm.getDegenerations().size() != 0) {

                  // Creating element "ElmDegenerationList"
                  OMElement elmElmDegenerationList = fac.createOMElement("ElmDegenerationList", omNs);
                  elmElement.addChild(elmElmDegenerationList);

                  // Creating DOM elements "ElmDegeneration"
                  ListIterator<Degeneration> elemDgns2;
                  if (elm instanceof XfemElement) {
                    List<Degeneration> dgns2D;
                    if (((XfemElement) elm).wasUpdated()) {
                      dgns2D = new ArrayList<Degeneration>();
                      List<Degeneration> dgs = ((XfemElement) elm).getDegenerations();
                      int lastPosition = ((XfemElement) elm).getDegenerations().size() - 1;
                      for (int i = 0; i < lastPosition - 1; i++) {
                        dgns2D.add(dgs.get(i));
                      }
                    } else {
                      dgns2D = ((XfemElement) elm).getDegenerations();
                    }
                    elemDgns2 = dgns2D.listIterator();
                  } else {
                    elemDgns2 = elm.getDegenerations().listIterator();
                  }
                  while (elemDgns2.hasNext()) {

                    dg = elemDgns2.next();

                    if (!(dg instanceof PrescribedDegeneration)) {
                      OMElement elmElmDegeneration = fac.createOMElement("ElmDegeneration", omNs);
                      elmElmDegeneration.addAttribute("label", "" + dg.getLabel(), null);

                      elmElmDegenerationList.addChild(elmElmDegeneration);

                      // Creating elements "IPCoord"
                      OMElement elmIpCoord = fac.createOMElement("IPCoord", omNs);
                      fmt.applyPattern("0.000E00");
                      IVector ipCoords = elm
                          .getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
                      for (int i = 0; i < ipCoords.getSize(); i++) {
                        elmIpCoord.addChild(fac.createOMText(String.valueOf(fmt.format(ipCoords.getElement(i)))));
                        if (i != ipCoords.getSize() - 1) {
                          elmIpCoord.addChild(fac.createOMText(" "));
                        }
                      }
                      elmElmDegeneration.addChild(elmIpCoord);

                      // Creating elements "GeneralizedStrains"
                      OMElement elmSectionStrain = fac
                          .createOMElement(this.getModel().getProblemDriver().getInternalVariableLabel(), omNs);
                      fmt.applyPattern("0.000000000E00");
                      IVector intvar = (IVector) dg.getRepresentation().getConstitutiveVariables()
                          .get(Degeneration.IVAR);
                      if (elm instanceof CompositeElement) {
                        for (int i = 0; i < ((CompositeReinforcedConcrete) (elm.getAnalysisModel()))
                            .getParentAnalysisModel().getNumberOfInternalVariables(); i++) {
                          elmSectionStrain.addChild(fac.createOMText(String.valueOf(fmt.format(intvar.getElement(i)))));
                          if (i != ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                              .getNumberOfInternalVariables() - 1) {
                            elmSectionStrain.addChild(fac.createOMText(" "));
                          }
                        }
                      } else {
                        for (int i = 0; i < elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
                          elmSectionStrain.addChild(fac.createOMText(String.valueOf(fmt.format(intvar.getElement(i)))));
                          if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
                            elmSectionStrain.addChild(fac.createOMText(" "));
                          }
                        }
                      }
                      elmElmDegeneration.addChild(elmSectionStrain);

                      // Creating elements "GeneralizedStresses"
                      OMElement elmSectionStress = fac
                          .createOMElement(this.getModel().getProblemDriver().getInternalDualVariableLabel(), omNs);
                      fmt.applyPattern("0.000000000E00");
                      IVector dualintvar = (IVector) dg.getRepresentation().getConstitutiveVariables()
                          .get(Degeneration.DIVAR);
                      if (elm instanceof CompositeElement) {
                        for (int i = 0; i < ((CompositeReinforcedConcrete) (elm.getAnalysisModel()))
                            .getParentAnalysisModel().getNumberOfDualInternalVariables(); i++) {
                          elmSectionStress
                              .addChild(fac.createOMText(String.valueOf(fmt.format(dualintvar.getElement(i)))));
                          if (i != ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                              .getNumberOfDualInternalVariables() - 1) {
                            elmSectionStress.addChild(fac.createOMText(" "));
                          }
                        }
                      } else {
                        for (int i = 0; i < elm.getAnalysisModel().getNumberOfDualInternalVariables(); i++) {
                          elmSectionStress
                              .addChild(fac.createOMText(String.valueOf(fmt.format(dualintvar.getElement(i)))));
                          if (i != elm.getAnalysisModel().getNumberOfDualInternalVariables() - 1) {
                            elmSectionStress.addChild(fac.createOMText(" "));
                          }
                        }
                      }
                      elmElmDegeneration.addChild(elmSectionStress);

                      // Creating elements "MPIntVarLabels"
                      OMElement elmMpIntVarLabels = fac.createOMElement("MPIntVarLabels", omNs);
                      String[] labels3 = dg.getMaterialPoint(0).getContinuousPointModel().getInternalVariablesLabels();
                      for (int i = 0; i < dg.getMaterialPoint(0).getContinuousPointModel()
                          .getNumberOfInternalVariables(); i++) {
                        elmMpIntVarLabels.addChild(fac.createOMText((labels3[i] + " ")));
                        if (i != dg.getMaterialPoint(0).getContinuousPointModel().getNumberOfInternalVariables() - 1) {
                          elmMpIntVarLabels.addChild(fac.createOMText(" "));
                        }
                      }
                      elmElmDegeneration.addChild(elmMpIntVarLabels);

                      // Creating elements "MPDualIntVarLabels"
                      OMElement mpDualIntVarLabels = fac.createOMElement("MPDualIntVarLabels", omNs);
                      String[] labels4 = dg.getMaterialPoint(0).getContinuousPointModel()
                          .getDualInternalVariablesLabels();
                      for (int i = 0; i < dg.getMaterialPoint(0).getContinuousPointModel()
                          .getNumberOfDualInternalVariables(); i++) {
                        mpDualIntVarLabels.addChild(fac.createOMText((labels4[i] + " ")));
                      }
                      elmElmDegeneration.addChild(mpDualIntVarLabels);

                      // Creating elements "SectionPoint"
                      ListIterator<MaterialPoint> pnts = dg.getMaterialPoints().listIterator();
                      while (pnts.hasNext()) {
                        elemDegenerationPoint = pnts.next();
                        OMElement elmSectionPoint = fac.createOMElement("SectionPoint", omNs);
                        elmSectionPoint.addAttribute("label", "" + elemDegenerationPoint.getLabel(), null);
                        elmElmDegeneration.addChild(elmSectionPoint);

                        // Creating elements "Strains"
                        OMElement elmPointStrain = fac.createOMElement("Strains", omNs);
                        fmt.applyPattern("0.000E00");
                        // IVector strain = (IVector)
                        // elemDegenerationPoint.getConstitutiveVariables(MicroplaneConstitutiveModelFilter.STRESS);
                        IVector strain = elm.getMpInternalVariables(dg, elemDegenerationPoint.getLabel());
                        for (int i = 0; i < elemDegenerationPoint.getContinuousPointModel()
                            .getNumberOfInternalVariables(); i++) {
                          elmPointStrain.addChild(fac.createOMText(String.valueOf(fmt.format(strain.getElement(i)))));
                          if (i != elemDegenerationPoint.getContinuousPointModel().getNumberOfInternalVariables() - 1) {
                            elmPointStrain.addChild(fac.createOMText(" "));
                          }
                        }
                        elmSectionPoint.addChild(elmPointStrain);

                        // Creating elements "Stresses"
                        OMElement elmPointStress = fac.createOMElement("Stresses", omNs);
                        fmt.applyPattern("0.000E00");
                        // IVector stress = (IVector)
                        // elemDegenerationPoint.getConstitutiveVariables(MicroplaneConstitutiveModelFilter.STRESS);
                        IVector stress = dg.getMpDualInternalVariables(elemDegenerationPoint.getLabel(), strain);
                        for (int i = 0; i < elemDegenerationPoint.getContinuousPointModel()
                            .getNumberOfDualInternalVariables(); i++) {
                          elmPointStress.addChild(fac.createOMText(String.valueOf(fmt.format(stress.getElement(i)))));
                          if (i != elemDegenerationPoint.getContinuousPointModel().getNumberOfDualInternalVariables()
                              - 1) {
                            elmPointStress.addChild(fac.createOMText(" "));
                          }
                        }
                        elmSectionPoint.addChild(elmPointStress);
                      }

                    } else {
                      if (!(model instanceof MfreeModel)) {
                        OMElement elmElmDegeneration = fac.createOMElement("ElmDegeneration", omNs);
                        elmElmDegeneration.addAttribute("label", "" + dg.getLabel(), null);

                        // Creating elements "IPCoord"
                        OMElement elmIpCoord = fac.createOMElement("IPCoord", omNs);
                        fmt.applyPattern("0.000E00");
                        IVector ipCoords = elm
                            .getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
                        for (int i = 0; i < ipCoords.getSize(); i++) {
                          elmIpCoord.addChild(fac.createOMText(String.valueOf(fmt.format(ipCoords.getElement(i)))));
                          if (i != ipCoords.getSize() - 1) {
                            elmIpCoord.addChild(fac.createOMText(" "));
                          }
                        }
                        elmElmDegeneration.addChild(elmIpCoord);

                        elmElmDegenerationList.addChild(elmElmDegeneration);

                        // Creating elements
                        // "GeneralizedStrains"
                        OMElement elmSectionStrain = fac
                            .createOMElement(this.getModel().getProblemDriver().getInternalVariableLabel(), omNs);
                        fmt.applyPattern("0.000E00");
                        IVector intvar = null;
                        // Larissa
                        if (elm.getMyProblemDriver() instanceof GfemParametricNotNestedIntegration) {
                          Element eSon = (Element) ((GlobalLocalDegeneration) dg)
                              .getDegenerationElements(GlobalLocalDegeneration.LOCAL_ELEMENT);
                          intvar = ((GFemElement) elm).getPointInternalVariables2(dg, eSon);
                        } else {
                          // HM
                          if (model instanceof GFemModel && ((GFemElement) elm).simplifiedIsStep3()
                              && ((GFemElement) elm).isEnrichedAsGlobalLocal()) {
                            // Getting natural and physical coords of the dg.
                            // (global)
                            double[] dgNaturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();
                            IVector dgCartesianCoordsVec = elm.getCartesianPointCoords(dgNaturalCoords);
                            IPoint3d dgCartesianCoords = new IPoint3d(dgCartesianCoordsVec.toDoubleArray());

                            // Getting the local element in which the dg can be
                            // found
                            ArrayList<Element> localElements = ((GlobalLocalDataManager) dataManager)
                                .getLocalElementsOfPoint3D(dgCartesianCoords);
                            Element localElement = localElements.get(0);

                            // Evaluating the internal variables in the dg
                            // (using the
                            // global dgNatCoords and the local element)
                            // Original -> intvar =
                            // elm.getPointInternalVariables(dg);
                            intvar = ((GFemElement) elm).getPointInternalVariables(dgNaturalCoords, localElement);

                            // Karla doutorado
                          } else if (model instanceof XigaModel && ((XigaElement) elm).simplifiedIsStep3()
                              && ((XigaElement) elm).isEnrichedAsGlobalLocal()) {
                            // Getting natural and physical coords of the dg.
                            // (global)
                            double[] dgNaturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();
                            IVector dgCartesianCoordsVec = elm.getCartesianPointCoords(dgNaturalCoords);
                            IPoint3d dgCartesianCoords = new IPoint3d(dgCartesianCoordsVec.toDoubleArray());

                            // Getting the local element in which the dg can be
                            // found
                            ArrayList<Element> localElements = ((GlobalLocalDataManager) dataManager)
                                .getLocalElementsOfPoint3D(dgCartesianCoords);
                            Element localElement = localElements.get(0);

                            // Evaluating the internal variables in the dg
                            // (using the
                            // global dgNatCoords and the local element)
                            // Original -> intvar =
                            // elm.getPointInternalVariables(dg);
                            intvar = ((XigaElement) elm).getPointInternalVariables(dgNaturalCoords, localElement);
                            // Karla doutorado
                          } else {

                            intvar = elm.getPointInternalVariables(dg);
                          }

                        }

                        if (elm instanceof CompositeElement) {
                          for (int i = 0; i < ((CompositeReinforcedConcrete) (elm.getAnalysisModel()))
                              .getParentAnalysisModel().getNumberOfInternalVariables(); i++) {
                            elmSectionStrain
                                .addChild(fac.createOMText(String.valueOf(fmt.format(intvar.getElement(i)))));
                            if (i != ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                                .getNumberOfInternalVariables() - 1) {
                              elmSectionStrain.addChild(fac.createOMText(" "));
                            }
                          }
                        } else {
                          for (int i = 0; i < elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
                            elmSectionStrain
                                .addChild(fac.createOMText(String.valueOf(fmt.format(intvar.getElement(i)))));
                            if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
                              elmSectionStrain.addChild(fac.createOMText(" "));
                            }
                          }
                        }

                        elmElmDegeneration.addChild(elmSectionStrain);

                        // Creating elements
                        // "GeneralizedStresses"
                        OMElement elmSectionStress = fac
                            .createOMElement(this.getModel().getProblemDriver().getInternalDualVariableLabel(), omNs);
                        fmt.applyPattern("0.000E00");
                        // HM
                        IVector dualIntVar = null;
                        if (model instanceof GFemModel && ((GFemElement) elm).simplifiedIsStep3()
                            && ((GFemElement) elm).isEnrichedAsGlobalLocal()) {
                          // Getting natural and physical coords of the dg.
                          // (global)
                          double[] dgNaturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();
                          IVector dgCartesianCoordsVec = elm.getCartesianPointCoords(dgNaturalCoords);
                          IPoint3d dgCartesianCoords = new IPoint3d(dgCartesianCoordsVec.toDoubleArray());

                          // Getting the local element in which the dg can be
                          // found
                          ArrayList<Element> localElements = ((GlobalLocalDataManager) dataManager)
                              .getLocalElementsOfPoint3D(dgCartesianCoords);
                          Element localElement = localElements.get(0);

                          // Evaluating the internal variables in the dg (using
                          // the global
                          // dgNatCoords and the local element)
                          // Original -> intvar =
                          // elm.getPointInternalVariables(dg);
                          dualIntVar = ((GFemElement) elm).getPointDualInternalVariables(dgNaturalCoords, localElement);

                          // Karla doutorado
                        } else if (model instanceof XigaModel && ((XigaElement) elm).simplifiedIsStep3()
                            && ((XigaElement) elm).isEnrichedAsGlobalLocal()) {
                          // Getting natural and physical coords of the dg.
                          // (global)
                          double[] dgNaturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();
                          IVector dgCartesianCoordsVec = elm.getCartesianPointCoords(dgNaturalCoords);
                          IPoint3d dgCartesianCoords = new IPoint3d(dgCartesianCoordsVec.toDoubleArray());

                          // Getting the local element in which the dg can be
                          // found
                          ArrayList<Element> localElements = ((GlobalLocalDataManager) dataManager)
                              .getLocalElementsOfPoint3D(dgCartesianCoords);
                          Element localElement = localElements.get(0);

                          // Evaluating the internal variables in the dg (using
                          // the global
                          // dgNatCoords and the local element)
                          // Original -> intvar =
                          // elm.getPointInternalVariables(dg);
                          dualIntVar = ((XigaElement) elm).getPointDualInternalVariables(dgNaturalCoords, localElement);

                          // karla doutorado
                        } else {
                          dualIntVar = dg.mountDualInternalVariableVector(intvar);
                        }

                        if (elm instanceof CompositeElement) {

                          for (int i = 0; i < ((CompositeReinforcedConcrete) (elm.getAnalysisModel()))
                              .getParentAnalysisModel().getNumberOfDualInternalVariables(); i++) {
                            elmSectionStress
                                .addChild(fac.createOMText(String.valueOf(fmt.format(dualIntVar.getElement(i)))));
                            if (i != ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                                .getNumberOfDualInternalVariables() - 1) {
                              elmSectionStress.addChild(fac.createOMText(" "));
                            }
                          }

                        } else {
                          for (int i = 0; i < elm.getAnalysisModel().getNumberOfDualInternalVariables(); i++) {
                            elmSectionStress
                                .addChild(fac.createOMText(String.valueOf(fmt.format(dualIntVar.getElement(i)))));
                            if (i != elm.getAnalysisModel().getNumberOfDualInternalVariables() - 1) {
                              elmSectionStress.addChild(fac.createOMText(" "));
                            }
                          }
                        }
                        elmElmDegeneration.addChild(elmSectionStress);

                      } else { // end if not mesh free model ?
                        // if ((Boolean)
                        // dg.getMeshFreeValues().get(Degeneration.SHOULD_PERSIST))
                        // {
                        OMElement elmElmDegeneration = fac.createOMElement("ElmDegeneration", omNs);
                        elmElmDegeneration.addAttribute("label", "" + dg.getLabel(), null);

                        // Creating elements "IPCoord"
                        OMElement elmIpCoord = fac.createOMElement("IPCoord", omNs);
                        fmt.applyPattern("0.000000000E00"); // rps
                        IVector ipCoords;
                        if (this.getModel().getIntegrationScheme().equals(Model.SCNI)) {
                          ipCoords = elm.getIncidence().get(0).toVector();
                        } else {
                          ipCoords = elm.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
                        }
                        for (int i = 0; i < ipCoords.getSize(); i++) {
                          elmIpCoord.addChild(fac.createOMText(String.valueOf(fmt.format(ipCoords.getElement(i)))));
                          if (i != ipCoords.getSize() - 1) {
                            elmIpCoord.addChild(fac.createOMText(" "));
                          }
                        }
                        elmElmDegeneration.addChild(elmIpCoord);

                        elmElmDegenerationList.addChild(elmElmDegeneration);
                        // Creating elements
                        // "GeneralizedStrains"
                        OMElement elmSectionStrain = fac
                            .createOMElement(this.getModel().getProblemDriver().getInternalVariableLabel(), omNs);
                        fmt.applyPattern("0.000000000E00"); // rps
                        IVector intvar = elm.getPointInternalVariables(dg);
                        if (elm instanceof CompositeElement) {
                          for (int i = 0; i < ((CompositeReinforcedConcrete) (elm.getAnalysisModel()))
                              .getParentAnalysisModel().getNumberOfInternalVariables(); i++) {
                            elmSectionStrain
                                .addChild(fac.createOMText(String.valueOf(fmt.format(intvar.getElement(i)))));
                            if (i != ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                                .getNumberOfInternalVariables() - 1) {
                              elmSectionStrain.addChild(fac.createOMText(" "));
                            }
                          }

                        } else {
                          for (int i = 0; i < elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
                            elmSectionStrain
                                .addChild(fac.createOMText(String.valueOf(fmt.format(intvar.getElement(i)))));
                            if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
                              elmSectionStrain.addChild(fac.createOMText(" "));
                            }
                          }

                        }
                        elmElmDegeneration.addChild(elmSectionStrain);

                        // Creating elements
                        // "GeneralizedStresses"
                        OMElement elmSectionStress = fac
                            .createOMElement(this.getModel().getProblemDriver().getInternalDualVariableLabel(), omNs);
                        fmt.applyPattern("0.000000000E00"); // rps
                        IVector dualintvar = dg.mountDualInternalVariableVector(intvar);
                        if (elm instanceof CompositeElement) {
                          for (int i = 0; i < ((CompositeReinforcedConcrete) (elm.getAnalysisModel()))
                              .getParentAnalysisModel().getNumberOfDualInternalVariables(); i++) {
                            elmSectionStress
                                .addChild(fac.createOMText(String.valueOf(fmt.format(dualintvar.getElement(i)))));
                            if (i != ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                                .getNumberOfDualInternalVariables() - 1) {
                              elmSectionStress.addChild(fac.createOMText(" "));
                            }
                          }
                        } else {
                          for (int i = 0; i < elm.getAnalysisModel().getNumberOfDualInternalVariables(); i++) {
                            elmSectionStress
                                .addChild(fac.createOMText(String.valueOf(fmt.format(dualintvar.getElement(i)))));
                            if (i != elm.getAnalysisModel().getNumberOfDualInternalVariables() - 1) {
                              elmSectionStress.addChild(fac.createOMText(" "));
                            }
                          }
                        }
                        elmElmDegeneration.addChild(elmSectionStress);
                        // } // end if should persist
                      } // end if model not instance meshfree
                    }
                  } // End of creating elements "Degeneration"
                  // Larissa
                  if (elm instanceof GFemElement) {
                    ListIterator<Degeneration> gnsAdditional = ((GFemElement) elm).getAdditionalDegenerations()
                        .listIterator();
                    while (gnsAdditional.hasNext()) {
                      Degeneration degeneration = gnsAdditional.next();
                      Element eSon = (Element) ((GlobalLocalDegeneration) degeneration)
                          .getDegenerationElements(GlobalLocalDegeneration.LOCAL_ELEMENT);
                      IVector stress = ((GlobalLocalDegeneration) degeneration)
                          .mountDualInternalVariableVectorAdditionalRepresentation(((GFemElement) elm)
                              .getPointInternalVariablesAdditionalRepresentation(degeneration, eSon));
                    }
                  }
                } // End of creating elements "DegenerationList"
              }
            }

            // Creating element "ElementNodeValues"
            OMElement elmNodeValues = fac.createOMElement("ElementNodeValues", omNs);

            // Computing elements internal variables, dual internal variables
            // and the nodes naturals coords.
            IMatrix intVar = null;
            IMatrix intDualVar = null;
            IMatrix intDamageVar = null;
            IMatrix constVar = null;

            // if (model instanceof BemModel && (elm instanceof
            // BemConstantElement)) {
            //
            // int contV = 0;
            //
            // IMatrix intVarCEVertices = null;
            // IMatrix intDualVarCEVertices = null;
            // IMatrix intDamageVarCEVertices = null;
            // IMatrix constVarCEVertices = null;
            //
            // intVarCEVertices = ((BemConstantElement)
            // elm).getVerticesPointInternalVariables();
            // intDualVarCEVertices = ((BemConstantElement)
            // elm).getVerticesPointDualInternalVariables();
            //
            // if
            // (elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey(Degeneration.DAMAGE_VALUES))
            // {
            // int nRows = ((IVector)
            // elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().get(Degeneration.DAMAGE_VALUES)).getSize();
            // int nCols = ((BemConstantElement)
            // elm).getGeometricIncidences().size();
            // intDamageVarCEVertices = ((BemConstantElement)
            // elm).getExtrapolatedVerticesValues(Degeneration.DAMAGE_VALUES,
            // nRows, nCols, true, 1.0, 0.0);
            // }
            //
            // if
            // (elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey(Degeneration.CONSTITUTIVE_VARIABLES))
            // {
            // int nRows =
            // elm.getConstitutiveModel().getConstitutiveVariablesLabels().length;
            // int nCols = ((BemConstantElement)
            // elm).getGeometricIncidences().size();
            // constVarCEVertices = ((BemConstantElement)
            // elm).getExtrapolatedVerticesValues(Degeneration.CONSTITUTIVE_VARIABLES,
            // nRows, nCols, false, 0.0, 0.0);
            // }
            //
            // Iterator<ElementNode> verticesIter = ((BemConstantElement)
            // elm).getGeometricIncidences().iterator();
            //
            // while (verticesIter.hasNext()) {
            // ElementNode en = verticesIter.next();
            // if (!(elm instanceof FrameElement) || !(shape instanceof Q8QP1)
            // || !(shape instanceof Q8QP2) || !(shape instanceof T6QP)) {
            // existsElementNodeValues = true;
            // OMElement elmNode = fac.createOMElement("ElmNode",
            // omNs);
            // elmNode.addAttribute("label", "" + en.getLabel(), null);
            //
            // // Creating elements "NodalGeneralizedStrains" for Constant BEM
            // elements vertices
            // OMElement elmNodalStrain = fac.createOMElement("Nodal" +
            // this.getModel().getProblemDriver().getInternalVariableLabel(),
            // omNs);
            // fmt.applyPattern("0.000000000E00"); // rps
            //
            // if (intVarCEVertices != null) {
            // IVector var = intVarCEVertices.getColumn(contV);
            // for (int i = 0; i <
            // elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
            // elmNodalStrain.addChild(fac.createOMText(String.valueOf(fmt.format(var.getElement(i)))));
            // if (i != elm.getAnalysisModel().getNumberOfInternalVariables() -
            // 1) {
            // elmNodalStrain.addChild(fac.createOMText(" "));
            // }
            // }
            // elmNode.addChild(elmNodalStrain);
            // }
            //
            // if (intDualVarCEVertices != null) {
            // // Creating elements "NodalGeneralizedStress" for Constant BEM
            // elements vertices
            // OMElement elmNodalStress = fac.createOMElement("Nodal" +
            // this.getModel().getProblemDriver().getInternalDualVariableLabel(),
            // omNs);
            // fmt.applyPattern("0.000000000E00"); // rps
            // IVector dvar = intDualVarCEVertices.getColumn(contV);
            // for (int i = 0; i <
            // elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
            // elmNodalStress.addChild(fac.createOMText(String.valueOf(fmt.format(dvar.getElement(i)))));
            // if (i != elm.getAnalysisModel().getNumberOfInternalVariables() -
            // 1) {
            // elmNodalStress.addChild(fac.createOMText(" "));
            // }
            // }
            // elmNode.addChild(elmNodalStress);
            //
            // }
            //
            // // Creating elements "NodalGeneralizedDam" for Constant BEM
            // elements vertices
            // if (!(elm.getDegenerations().get(0).getRepresentation() == null)
            // &&
            // elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey(Degeneration.DAMAGE_VALUES))
            // {
            // if (intDamageVarCEVertices != null) {
            // OMElement elmNodalDam = fac.createOMElement("Nodal" + "Damage",
            // omNs);
            // fmt.applyPattern("0.000000000E00"); // rps
            // IVector damVar = intDamageVarCEVertices.getColumn(contV);
            // int size = ((IVector)
            // elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().get(Degeneration.DAMAGE_VALUES)).getSize();
            // for (int i = 0; i < size; i++) {
            // elmNodalDam.addChild(fac.createOMText(String.valueOf(fmt.format(damVar.getElement(i)))));
            // if (i != size - 1) {
            // elmNodalDam.addChild(fac.createOMText(" "));
            // }
            // }
            // elmNode.addChild(elmNodalDam);
            // }
            // }
            //
            // // Creating elements "Constitutive variables" for Constant BEM
            // elements vertices
            // if (!(elm.getDegenerations().get(0).getRepresentation() == null)
            // &&
            // elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey(Degeneration.CONSTITUTIVE_VARIABLES))
            // {
            // OMElement elmNodalConstVar =
            // fac.createOMElement("NodalConstitutiveVariables",
            // omNs);
            // fmt.applyPattern("0.000000000E00");
            // IVector cVar = constVarCEVertices.getColumn(contV);
            // for (int i = 0; i < cVar.getSize(); i++) {
            // elmNodalConstVar.addChild(fac.createOMText(String.valueOf(fmt.format(cVar.getElement(i)))));
            // if (i !=
            // elm.getConstitutiveModel().getConstitutiveVariablesLabels().length
            // - 1) {
            // elmNodalConstVar.addChild(fac.createOMText(" "));
            // }
            // }
            // elmNode.addChild(elmNodalConstVar);
            // }
            // elmNodeValues.addChild(elmNode);
            // contV++;
            // }
            // }
            // }

            if (this.getSolution() instanceof StaticEquilibriumPath
                && !(elm.getAnalysisModel() instanceof FrameElmAnalysis)) {
              // if (model instanceof GFemModel || model instanceof MfreeModel
              // || model instanceof BemModel) {
              if (model instanceof MfreeModel) {
                intVar = elm.getNodalPointInternalVariables();
                intDualVar = elm.getNodalPointDualInternalVariables();
              } else if (model instanceof BemModel && !(elm instanceof BemConstantElement)) {
                intVar = elm.getNodalPointInternalVariables();
                intDualVar = elm.getNodalPointDualInternalVariables();
              } else if (model instanceof BemModel && (elm instanceof BemConstantElement)) {
                intVar = ((BemConstantElement) elm).getVerticesPointInternalVariables();
                intDualVar = ((BemConstantElement) elm).getVerticesPointDualInternalVariables();
              } else {
                int nRows;
                if (elm instanceof CompositeElement) {
                  nRows = ((CompositeAnalysisModel) elm.getAnalysisModel()).getParentAnalysisModel()
                      .getNumberOfInternalVariables();
                } else {
                  nRows = elm.getAnalysisModel().getNumberOfInternalVariables();
                }
                int nCols = elm.getDegenerations().size();
                intVar = elm.getExtrapolatedValues(Degeneration.IVAR, nRows, nCols, false, 0.0, 0.0);
                intDualVar = elm.getExtrapolatedValues(Degeneration.DIVAR, nRows, nCols, false, 0.0, 0.0);
              }
              if (elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables()
                  .containsKey(Degeneration.DAMAGE_VALUES)) {
                int nRows = ((IVector) elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables()
                    .get(Degeneration.DAMAGE_VALUES)).getSize();
                if (model instanceof BemModel && (elm instanceof BemConstantElement)) {
                  int nCols = ((BemConstantElement) elm).getGeometricIncidences().size();
                  intDamageVar = ((BemConstantElement) elm).getExtrapolatedVerticesValues(Degeneration.DAMAGE_VALUES,
                      nRows, nCols, true, 1.0, 0.0);
                } else {
                  int nCols = elm.getDegenerations().size();
                  intDamageVar = elm.getExtrapolatedValues(Degeneration.DAMAGE_VALUES, nRows, nCols, true, 1.0, 0.0);
                }
              }

              if (elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables()
                  .containsKey(Degeneration.CONSTITUTIVE_VARIABLES)) {
                int nRows = elm.getConstitutiveModel().getConstitutiveVariablesLabels().length;
                if (model instanceof BemModel && (elm instanceof BemConstantElement)) {
                  int nCols = ((BemConstantElement) elm).getGeometricIncidences().size();
                  constVar = ((BemConstantElement) elm).getExtrapolatedVerticesValues(
                      Degeneration.CONSTITUTIVE_VARIABLES, nRows, nCols, false, 0.0, 0.0);
                } else {
                  int nCols = elm.getDegenerations().size();
                  constVar = elm.getExtrapolatedValues(Degeneration.CONSTITUTIVE_VARIABLES, nRows, nCols, false, 0.0,
                      0.0);
                }
              }
            } else if (this.getSolution() instanceof GlobalLocal) {
              intVar = elm.getNodalPointInternalVariables();
              intDualVar = elm.getNodalPointDualInternalVariables();
            } else {
              if (this.getModel() instanceof GFemModel) {
                // HM
                if (((GFemElement) elm).simplifiedIsStep3() && ((GFemElement) elm).isEnrichedAsGlobalLocal()) {
                  // Initializing auxiliary intVar and dualVar matrices
                  int numNodes = elm.getIncidence().size();
                  int numIntVar = elm.getAnalysisModel().getNumberOfInternalVariables();
                  int numDualVar = elm.getAnalysisModel().getNumberOfDualInternalVariables();
                  IMatrix auxIntVar = new IMatrix(numIntVar, numNodes);
                  IMatrix auxDualVar = new IMatrix(numDualVar, numNodes);
                  @SuppressWarnings("unchecked")
                  ArrayList<Element> localElements = (ArrayList<Element>) elm
                      .getElementValues(GFemElement.LOCAL_ELEMENTS);
                  for (int currNode = 0; currNode < elm.getIncidence().size(); currNode++) {
                    // Getting current element node
                    Node node = elm.getIncidence().get(currNode).getNode();
                    // Getting first local element in which the current node can
                    // be found
                    Element localElement = null;
                    for (Element element : localElements) {
                      if (ComputationalGeometry.isPointInOrOnPolygonByRayCast2(element.getVertices2(),
                          node.getPoint())) {
                        localElement = element;
                        break;
                      }
                    }
                    // Getting global natural coords. of this node
                    IMatrix naturalNodalCoords = ((GFemElement) elm).getElm().getShape().getNaturalNodalCoords();
                    double[] naturalCoords = new double[naturalNodalCoords.getNumRow()];
                    for (int i = 0; i < naturalNodalCoords.getNumRow(); i++) {
                      naturalCoords[i] = naturalNodalCoords.getElement(i, currNode);
                    }
                    // Evaluating the internal variables in the node (using the
                    // global dgNatCoords
                    // and the local element)
                    double[] currIntVar = ((GFemElement) elm).getPointInternalVariables(naturalCoords, localElement)
                        .toDoubleArray();
                    double[] currDualVar = ((GFemElement) elm)
                        .getPointDualInternalVariables(naturalCoords, localElement).toDoubleArray();
                    // Mounting the aux. intVar and dualVar matrices
                    auxIntVar.setColumn(currNode, currIntVar);
                    auxDualVar.setColumn(currNode, currDualVar);
                  }
                  // Setting the post-proc variables intVar e intDualVar which
                  // will be used to fill
                  // the file
                  intVar = auxIntVar;
                  intDualVar = auxDualVar;
                } else {
                  // intVar = elm.getNodalPointInternalVariables();
                  // intDualVar = elm.getNodalPointDualInternalVariables();
                  int nRows = elm.getAnalysisModel().getNumberOfInternalVariables();
                  int nCols = elm.getDegenerations().size();
                  intVar = elm.getExtrapolatedValues(Degeneration.IVAR, nRows, nCols, false, 0.0, 0.0);
                  intDualVar = elm.getExtrapolatedValues(Degeneration.DIVAR, nRows, nCols, false, 0.0, 0.0);
                }

                // Karla doutorado
              } else if (this.getModel() instanceof XigaModel) {

                if (((XigaElement) elm).simplifiedIsStep3() && ((XigaElement) elm).isEnrichedAsGlobalLocal()) {
                  // Initializing auxiliary intVar and dualVar matrices
                  int numNodes = elm.getIncidence().size();
                  int numIntVar = elm.getAnalysisModel().getNumberOfInternalVariables();
                  int numDualVar = elm.getAnalysisModel().getNumberOfDualInternalVariables();
                  IMatrix auxIntVar = new IMatrix(numIntVar, numNodes);
                  IMatrix auxDualVar = new IMatrix(numDualVar, numNodes);
                  @SuppressWarnings("unchecked")
                  ArrayList<Element> localElements = (ArrayList<Element>) elm
                      .getElementValues(XigaElement.LOCAL_ELEMENTS);
                  for (int currNode = 0; currNode < 4; currNode++) {
                    // Getting current element node
                    // Node node = elm.getIncidence().get(currNode).getNode();
                    Node node = ((XigaElement) elm).getVerticesIga().get(currNode).getNode();
                    // Getting first local element in which the current node can
                    // be found
                    Element localElement = null;
                    for (Element element : localElements) {
                      if (ComputationalGeometry.isPointInOrOnPolygon(node.getPoint(),
                          ((XigaElement) element).getVerticesIga())) {
                        localElement = element;
                        break;
                      }
                    }
                    // Getting global natural coords. of this node
                    IMatrix naturalNodalCoords = ((XigaElement) elm).getElm().getShape().getNaturalNodalCoords();
                    double[] naturalCoords = new double[naturalNodalCoords.getNumRow()];
                    for (int i = 0; i < naturalNodalCoords.getNumRow(); i++) {
                      naturalCoords[i] = naturalNodalCoords.getElement(i, currNode);
                    }
                    // Evaluating the internal variables in the node (using the
                    // global dgNatCoords
                    // and the local element)
                    double[] currIntVar = ((XigaElement) elm).getPointInternalVariables(naturalCoords, localElement)
                        .toDoubleArray();
                    double[] currDualVar = ((XigaElement) elm)
                        .getPointDualInternalVariables(naturalCoords, localElement).toDoubleArray();
                    // Mounting the aux. intVar and dualVar matrices
                    auxIntVar.setColumn(currNode, currIntVar);
                    auxDualVar.setColumn(currNode, currDualVar);
                  }
                  // Setting the post-proc variables intVar e intDualVar which
                  // will be used to fill
                  // the file
                  intVar = auxIntVar;
                  intDualVar = auxDualVar;
                } else {
                  // intVar = elm.getNodalPointInternalVariables();
                  // intDualVar = elm.getNodalPointDualInternalVariables();
                  int nRows = elm.getAnalysisModel().getNumberOfInternalVariables();
                  int nCols = elm.getDegenerations().size();
                  intVar = elm.getExtrapolatedValues(Degeneration.IVAR, nRows, nCols, false, 0.0, 0.0);
                  intDualVar = elm.getExtrapolatedValues(Degeneration.DIVAR, nRows, nCols, false, 0.0, 0.0);
                }

                // Karla doutorado
              } else {
                intVar = elm.getNodalPointInternalVariables();
                intDualVar = elm.getNodalPointDualInternalVariables();
              }
            }
            boolean existsElementNodeValues = false;
            Shape shape = elm.getShape();

            int cont = 0;

            Iterator<ElementNode> enIter;

            if (elm instanceof CompositeElement) {
              enIter = ((CompositeElement) elm).getParentIncidence().iterator();
            } else if (model instanceof BemModel && (elm instanceof BemConstantElement)) {
              enIter = ((BemConstantElement) elm).getGeometricIncidences().iterator();
            } else if (elm instanceof HpCloudMfreeCell) {
              enIter = ((HpCloudMfreeCell) elm).getParametricElm().getIncidence().iterator();
            } else {
              enIter = elm.getIncidence().iterator();
            }

            while (enIter.hasNext()) {
              ElementNode en = enIter.next();
              if (!(elm instanceof FrameElement) || !(shape instanceof Q8QP1) || !(shape instanceof Q8QP2)
                  || !(shape instanceof T6Qp)) {
                existsElementNodeValues = true;
                OMElement elmNode = fac.createOMElement("ElmNode", omNs);
                elmNode.addAttribute("label", "" + en.getLabel(), null);

                // Creating elements "NodalGeneralizedStrains"
                OMElement elmNodalStrain = fac
                    .createOMElement("Nodal" + this.getModel().getProblemDriver().getInternalVariableLabel(), omNs);
                fmt.applyPattern("0.000000000E00"); // rps

                if (intVar != null) {
                  IVector var = intVar.getColumn(cont);
                  if (elm instanceof CompositeElement) {
                    for (int i = 0; i < ((CompositeReinforcedConcrete) (elm.getAnalysisModel()))
                        .getParentAnalysisModel().getNumberOfInternalVariables(); i++) {
                      elmNodalStrain.addChild(fac.createOMText(String.valueOf(fmt.format(var.getElement(i)))));
                      if (i != ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                          .getNumberOfInternalVariables() - 1) {
                        elmNodalStrain.addChild(fac.createOMText(" "));
                      }
                    }
                  } else {
                    for (int i = 0; i < elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
                      elmNodalStrain.addChild(fac.createOMText(String.valueOf(fmt.format(var.getElement(i)))));
                      if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
                        elmNodalStrain.addChild(fac.createOMText(" "));
                      }
                    }
                  }
                  elmNode.addChild(elmNodalStrain);

                }

                if (intDualVar != null) {
                  // Creating elements "NodalGeneralizedStress"
                  OMElement elmNodalStress = fac.createOMElement(
                      "Nodal" + this.getModel().getProblemDriver().getInternalDualVariableLabel(), omNs);
                  fmt.applyPattern("0.000000000E00"); // rps
                  IVector dvar = intDualVar.getColumn(cont);
                  if (elm instanceof CompositeElement) {
                    for (int i = 0; i < ((CompositeReinforcedConcrete) (elm.getAnalysisModel()))
                        .getParentAnalysisModel().getNumberOfInternalVariables(); i++) {
                      elmNodalStress.addChild(fac.createOMText(String.valueOf(fmt.format(dvar.getElement(i)))));
                      if (i != ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                          .getNumberOfInternalVariables() - 1) {
                        elmNodalStress.addChild(fac.createOMText(" "));
                      }
                    }
                  } else {
                    for (int i = 0; i < elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
                      elmNodalStress.addChild(fac.createOMText(String.valueOf(fmt.format(dvar.getElement(i)))));
                      if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
                        elmNodalStress.addChild(fac.createOMText(" "));
                      }
                    }
                  }
                  elmNode.addChild(elmNodalStress);

                }

                // Creating elements "NodalGeneralizedDam"
                if (!(elm.getDegenerations().get(0).getRepresentation() == null) && elm.getDegenerations().get(0)
                    .getRepresentation().getConstitutiveVariables().containsKey(Degeneration.DAMAGE_VALUES)) {
                  if (intDamageVar != null) {
                    OMElement elmNodalDam = fac.createOMElement("Nodal" + "Damage", omNs);
                    fmt.applyPattern("0.000000000E00"); // rps
                    IVector damVar = intDamageVar.getColumn(cont);
                    int size = ((IVector) elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables()
                        .get(Degeneration.DAMAGE_VALUES)).getSize();
                    for (int i = 0; i < size; i++) {
                      elmNodalDam.addChild(fac.createOMText(String.valueOf(fmt.format(damVar.getElement(i)))));
                      if (i != size - 1) {
                        elmNodalDam.addChild(fac.createOMText(" "));
                      }
                    }
                    elmNode.addChild(elmNodalDam);
                  }
                }

                // Creating elements "Constitutive variables"
                if (!(elm.getDegenerations().get(0).getRepresentation() == null) && elm.getDegenerations().get(0)
                    .getRepresentation().getConstitutiveVariables().containsKey(Degeneration.CONSTITUTIVE_VARIABLES)) {
                  OMElement elmNodalConstVar = fac.createOMElement("NodalConstitutiveVariables", omNs);
                  fmt.applyPattern("0.000000000E00");
                  IVector cVar = constVar.getColumn(cont);
                  for (int i = 0; i < cVar.getSize(); i++) {
                    elmNodalConstVar.addChild(fac.createOMText(String.valueOf(fmt.format(cVar.getElement(i)))));
                    if (elm instanceof CompositeElement) {
                      if (i != elm.getConstitutiveModel().getConstitutiveVariablesLabels().length - 1) {
                        elmNodalConstVar.addChild(fac.createOMText(" "));
                      }
                    } else {

                      if (i != elm.getConstitutiveModel().getConstitutiveVariablesLabels().length - 1) {
                        elmNodalConstVar.addChild(fac.createOMText(" "));
                      }
                    }
                  }
                  elmNode.addChild(elmNodalConstVar);
                }
                elmNodeValues.addChild(elmNode);
                cont++;
              }
            }

            Iterator<ElementNode> enIter2;
            if (elm instanceof CompositeElement) {
              enIter2 = ((CompositeElement) elm).getParentIncidence().iterator();
            } else {
              enIter2 = elm.getIncidence().iterator();
            }
            while (enIter2.hasNext()) {
              ElementNode en = enIter2.next();
              if (!(elm instanceof FrameElement) || !(shape instanceof Q8QP1) || !(shape instanceof Q8QP2)
                  || !(shape instanceof T6Qp)) {
                existsElementNodeValues = true;
                // Creating element "Liberations"
                if (en.elementNodeValuesContainsKey(ElementNode.LIBERATIONS)) {
                  existsElementNodeValues = true;
                  OMElement elmLiberations = fac.createOMElement("Liberations", omNs);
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
                  OMElement elmElmPreDispl = fac.createOMElement("ElmPreDisplacements", omNs);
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
            }

            if (existsElementNodeValues) {
              elmElement.addChild(elmNodeValues);
            }

            // Creating element "LayerList"
            if (elm instanceof CompositeElement) {

              int id = 0;
              OMElement elmElementLayerList = fac.createOMElement("LayerList", omNs);
              ListIterator<Layer> layers = ((CompositeElement) elm).getLayers().listIterator();
              while (layers.hasNext()) {
                ReinforcedLayer layer = (ReinforcedLayer) layers.next();
                OMElement elmElementLayer = fac.createOMElement("Layer", omNs);
                elmElementLayer.addAttribute("class", "" + layer.getClass().getSimpleName(), null);
                elmElementLayer.addAttribute("label", "" + layer.getLabel(), null);
                if (layer.getInfo() != null) {
                  elmElementLayer.addAttribute("info", "" + layer.getInfo(), null);
                }

                // Creatin elemet "layer Shape"
                OMElement elmElementLayerShape = fac.createOMElement("Shape", omNs);
                elmElementLayerShape.addChild(fac.createOMText(layer.getShape().getClass().getSimpleName()));
                elmElementLayer.addChild(elmElementLayerShape);

                // Creatin elemet "layer Incidence"
                OMElement layerIncidence = fac.createOMElement("Incidence", omNs);
                ListIterator<ElementNode> layerNodes = layer.getIncidence().listIterator();

                while (layerNodes.hasNext()) {
                  ElementNode en = layerNodes.next();
                  layerIncidence.addChild(fac.createOMText(String.valueOf(en.getNode().getLabel())));
                  if (layerNodes.hasNext()) {
                    layerIncidence.addChild(fac.createOMText(" "));
                  }
                  elmElementLayer.addChild(layerIncidence);
                }

                // Creatin elemet "layer AnalisisModel"
                OMElement layerAnalisisModel = fac.createOMElement("AnalysisModel", omNs);
                layerAnalisisModel.addChild(fac.createOMText(layer.getAnalysisModel().getClass().getSimpleName()));
                elmElementLayer.addChild(layerAnalisisModel);

                // Creatin elemet "layer Constitutivel Model"
                OMElement layerConstitutiveModel = fac.createOMElement("ConstitutiveModel", omNs);
                layerConstitutiveModel.addChild(fac.createOMText(layer.getConstitutiveModel().getLabel()));
                elmElementLayer.addChild(layerConstitutiveModel);

                // Creatin elemet "Layer Deggenerations"

                OMElement layerDegenerations = fac.createOMElement("LayerDegenerations", omNs);
                layerDegenerations.addChild(fac.createOMText(layer.getDegenerations().get(0).getOriginalLabel()));
                elmElementLayer.addChild(layerDegenerations);

                // Creatin elemet Bond Constitutivel Model
                if (layer instanceof ReinforcedLayer) {
                  OMElement layerBondConstitutiveModel = fac.createOMElement("BondConstitutiveModel", omNs);
                  layerBondConstitutiveModel.addChild(fac.createOMText(layer.getBondConstitutiveModel().getLabel()));
                  elmElementLayer.addChild(layerBondConstitutiveModel);
                }

                // Creatin elemet Bond Analysis Model
                if (layer instanceof ReinforcedLayer) {
                  OMElement layerBondAnalysisModel = fac.createOMElement("BondAnalysisModel", omNs);
                  layerBondAnalysisModel.addChild(fac.createOMText(layer.getBondAnalysisModel().getLabel()));
                  elmElementLayer.addChild(layerBondAnalysisModel);
                }

                // Creatin elemet Bond Analysis Model
                if (layer instanceof ReinforcedLayer) {
                  OMElement layerBondDegenerations = fac.createOMElement("BondDegenerations", omNs);
                  layerBondDegenerations
                      .addChild(fac.createOMText(layer.getBondDegenerations().get(0).getOriginalLabel()));
                  elmElementLayer.addChild(layerBondDegenerations);
                }

                OMElement layerInternalValues = fac.createOMElement("LayerInternalValues", omNs);

                // Creating elements "IntVarLabels" associated with
                // AnalysisModel
                OMElement elmLayerIntVarLabels = fac.createOMElement("IntVarLabels", omNs);
                elmLayerIntVarLabels.addChild(fac.createOMText("Reinforced_Strain "));
                elmLayerIntVarLabels.addChild(fac.createOMText("Reinforced_Slip"));
                layerInternalValues.addChild(elmLayerIntVarLabels);

                // Creating elements "IntVarLabels" associated with
                // AnalysisModel
                OMElement elmLayerDualIntVarLabels = fac.createOMElement("DualIntVarLabels", omNs);

                elmLayerDualIntVarLabels.addChild(fac.createOMText("Reinforced_Stress "));
                elmLayerDualIntVarLabels.addChild(fac.createOMText("Bond_Stress"));
                layerInternalValues.addChild(elmLayerDualIntVarLabels);

                elmNodeValues = fac.createOMElement("ElementLayerNodeValues", omNs);
                // Computing elements internal variables, dual internal
                // variables and the nodes
                // naturals coords.

                enIter = layer.getIncidence().iterator();
                cont = 0;
                IMatrix intDualVarL = ((ReinforcedElement) elm).getNodalPointDualInternalVariablesOfLayer(id);
                IMatrix intDualVarB = ((ReinforcedElement) elm).getNodalPointDualInternalVariablesOfBond(id);
                IMatrix intVarL = ((ReinforcedElement) elm).getNodalPointInternalVariablesOfLayer(id);
                IMatrix intVarB = ((ReinforcedElement) elm).getNodalPointInternalVariablesOfBond(id);

                while (enIter.hasNext()) {

                  ElementNode en = enIter.next();

                  OMElement elmNode = fac.createOMElement("ElmLayerNode", omNs);
                  elmNode.addAttribute("label", "" + en.getLabel(), null);

                  // Creating elements "NodalDeformation"
                  OMElement elmNodalStrains = fac.createOMElement("Nodal" + "Strains", omNs);
                  fmt.applyPattern("0.000000000E00"); // rps
                  elmNodalStrains.addChild(fac.createOMText(String.valueOf(fmt.format(intVarL.getElement(0, cont)))));
                  elmNodalStrains.addChild(fac.createOMText(" "));
                  elmNodalStrains.addChild(fac.createOMText(String.valueOf(fmt.format(intVarB.getElement(0, cont)))));
                  elmNode.addChild(elmNodalStrains);

                  // Creating elements "NodalGeneralizedStress"
                  OMElement elmNodalStress = fac.createOMElement("Nodal" + "Stress", omNs);
                  fmt.applyPattern("0.000000000E00"); // rps
                  elmNodalStress
                      .addChild(fac.createOMText(String.valueOf(fmt.format(intDualVarL.getElement(0, cont)))));
                  elmNodalStress.addChild(fac.createOMText(" "));
                  elmNodalStress
                      .addChild(fac.createOMText(String.valueOf(fmt.format(intDualVarB.getElement(0, cont)))));

                  elmNode.addChild(elmNodalStress);

                  elmNodeValues.addChild(elmNode);
                  cont++;

                }

                // Creating element "ElmLayersDegenerationList"
                OMElement elmElmDegenerationList = fac.createOMElement("ElmLayerDegenerationList", omNs);
                Iterator<Degeneration> layerDeg = layer.getDegenerations().listIterator();

                Iterator<Degeneration> bondDeg = layer.getBondDegenerations().listIterator();
                while (layerDeg.hasNext()) {
                  Degeneration lDg = layerDeg.next();
                  final Degeneration bDg = bondDeg.next();

                  OMElement elmElmDegeneration = fac.createOMElement("layerDegeneration", omNs);
                  elmElmDegeneration.addAttribute("label", "" + lDg.getLabel(), null);
                  elmElmDegenerationList.addChild(elmElmDegeneration);

                  // Creating elements "IPCoord"
                  OMElement elmIpCoord = fac.createOMElement("IPCoord", omNs);
                  fmt.applyPattern("0.000E00");
                  IVector ipCoords = layer
                      .getCartesianPointCoords(lDg.getRepresentation().getNaturalcoords().toDouble());
                  for (int i = 0; i < ipCoords.getSize(); i++) {
                    elmIpCoord.addChild(fac.createOMText(String.valueOf(fmt.format(ipCoords.getElement(i)))));
                    if (i != ipCoords.getSize() - 1) {
                      elmIpCoord.addChild(fac.createOMText(" "));
                    }
                  }
                  elmElmDegeneration.addChild(elmIpCoord);

                  // Creating elements "GeneralizedStrains"
                  OMElement elmSectionStrain = fac.createOMElement("LayerStrains", omNs);
                  fmt.applyPattern("0.000000000E00");
                  IVector layerIntvar = ((ReinforcedElement) elm).getPointInternalVariablesOfLayer(lDg, id);
                  IVector bondIntvar = ((ReinforcedElement) elm).getPointInternalVariablesOfBond(bDg, id);
                  elmSectionStrain.addChild(fac.createOMText(String.valueOf(fmt.format(layerIntvar.getElement(0)))));
                  elmSectionStrain.addChild(fac.createOMText(" "));
                  elmSectionStrain.addChild(fac.createOMText(String.valueOf(bondIntvar.getElement(0))));
                  elmElmDegeneration.addChild(elmSectionStrain);

                  OMElement elmSectionStress = fac.createOMElement("LayerStresses", omNs);
                  IVector layerDualIntvar = ((ReinforcedElement) elm).getPointDualInternalVariablesOfLayer(lDg, id);
                  IVector bondDualIntvar = ((ReinforcedElement) elm).getPointDualInternalVariablesOfBond(bDg, id);
                  elmSectionStress
                      .addChild(fac.createOMText(String.valueOf(fmt.format(layerDualIntvar.getElement(0)))));
                  elmSectionStress.addChild(fac.createOMText(" "));
                  elmSectionStress.addChild(fac.createOMText(String.valueOf(fmt.format(bondDualIntvar.getElement(0)))));

                  elmElmDegeneration.addChild(elmSectionStress);

                }
                id++;

                elmElementLayer.addChild(layerInternalValues);
                elmElementLayer.addChild(elmNodeValues);
                elmElementLayer.addChild(elmElmDegenerationList);
                elmElementLayerList.addChild(elmElementLayer);
              }
              elmElement.addChild(elmElementLayerList);
            }

          } else {

            // Creating element "ElementNodeValues"
            OMElement elmNodeValues = fac.createOMElement("ElementNodeValues", omNs);

            // Computing elements internal variables, dual internal variables
            // and the nodes naturals coords.
            IMatrix intVar = new IMatrix(elm.getAnalysisModel().getNumberOfInternalVariables(), 3);
            IMatrix intDualVar = new IMatrix(elm.getAnalysisModel().getNumberOfDualInternalVariables(), 3);

            for (int i = 0; i < elm.getIncidence().size(); ++i) {
              IMatrix intVarAux = ((MfreeNode) elm.getIncidence().get(i).getNode()).getNodalIntegrationCell()
                  .getNodalPointInternalVariables();
              IMatrix intDualVarAux = ((MfreeNode) elm.getIncidence().get(i).getNode()).getNodalIntegrationCell()
                  .getNodalPointDualInternalVariables();
              intVar.add(intVarAux, 0, i);
              intDualVar.add(intDualVarAux, 0, i);
            }

            Shape shape = elm.getShape();
            boolean existsElementNodeValues = false;
            int cont = 0;

            Iterator<ElementNode> enIter;

            enIter = elm.getIncidence().iterator();

            while (enIter.hasNext()) {
              ElementNode en = enIter.next();
              if (!(elm instanceof FrameElement) || !(shape instanceof Q8QP1) || !(shape instanceof Q8QP2)
                  || !(shape instanceof T6Qp)) {
                existsElementNodeValues = true;
                OMElement elmNode = fac.createOMElement("ElmNode", omNs);
                elmNode.addAttribute("label", "" + en.getLabel(), null);

                // Creating elements "NodalGeneralizedStrains"
                OMElement elmNodalStrain = fac
                    .createOMElement("Nodal" + this.getModel().getProblemDriver().getInternalVariableLabel(), omNs);
                fmt.applyPattern("0.000000000E00"); // rps

                if (intVar != null) {
                  IVector var = intVar.getColumn(cont);
                  for (int i = 0; i < elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
                    elmNodalStrain.addChild(fac.createOMText(String.valueOf(fmt.format(var.getElement(i)))));
                    if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
                      elmNodalStrain.addChild(fac.createOMText(" "));
                    }
                  }

                  elmNode.addChild(elmNodalStrain);
                }

                if (intDualVar != null) {
                  // Creating elements "NodalGeneralizedStress"
                  OMElement elmNodalStress = fac.createOMElement(
                      "Nodal" + this.getModel().getProblemDriver().getInternalDualVariableLabel(), omNs);
                  fmt.applyPattern("0.000000000E00"); // rps
                  IVector dvar = intDualVar.getColumn(cont);
                  for (int i = 0; i < elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
                    elmNodalStress.addChild(fac.createOMText(String.valueOf(fmt.format(dvar.getElement(i)))));
                    if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
                      elmNodalStress.addChild(fac.createOMText(" "));
                    }
                  }

                  elmNode.addChild(elmNodalStress);

                }

                // Creating elements "Constitutive variables"

                elmNodeValues.addChild(elmNode);
                cont++;
              }
            }

            if (existsElementNodeValues) {
              elmElement.addChild(elmNodeValues);
            }

          }
          if (elm instanceof XfemElement) {
            if (((XfemElement) elm).wasUpdated()) {
              // Creating element "ElementCrackPropagation"
              fmt.applyPattern("0.000000000E00");

              // Computing CrackFirstPoint
              OMElement elmCrackFirstPoint = fac.createOMElement("CrackFirstPoint", omNs);
              IPoint3d crackFirstPoint = ((XfemElement) elm).getMyCrackFirstPoint();
              elmCrackFirstPoint.addChild(fac.createOMText(String.valueOf(fmt.format(crackFirstPoint.getX()))));
              elmCrackFirstPoint.addChild(fac.createOMText(" "));
              elmCrackFirstPoint.addChild(fac.createOMText(String.valueOf(fmt.format(crackFirstPoint.getY()))));
              elmCrackFirstPoint.addChild(fac.createOMText(" "));
              elmCrackFirstPoint.addChild(fac.createOMText(String.valueOf(fmt.format(crackFirstPoint.getZ()))));
              OMElement elmCrackPropagationValues = fac.createOMElement("ElementCrackPropagation", omNs);
              elmCrackPropagationValues.addChild(elmCrackFirstPoint);

              // Computing CrackSecondPoint
              OMElement elmCrackSecondPoint = fac.createOMElement("CrackSecondPoint", omNs);
              IPoint3d crackSecondPoint = ((XfemElement) elm).getMyCrackSecondPoint();
              elmCrackSecondPoint.addChild(fac.createOMText(String.valueOf(fmt.format(crackSecondPoint.getX()))));
              elmCrackSecondPoint.addChild(fac.createOMText(" "));
              elmCrackSecondPoint.addChild(fac.createOMText(String.valueOf(fmt.format(crackSecondPoint.getY()))));
              elmCrackSecondPoint.addChild(fac.createOMText(" "));
              elmCrackSecondPoint.addChild(fac.createOMText(String.valueOf(fmt.format(crackSecondPoint.getZ()))));
              elmCrackPropagationValues.addChild(elmCrackSecondPoint);

              elmElement.addChild(elmCrackPropagationValues);
            }
          }
        }
      } // End of creating elements "Element"

      docOutput = root;

    } catch (

    Exception e) {
      System.out.println("Error fill file from elements output data!");
    }
  }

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
      FemLoading loading;
      PointLoad ptLoad;
      ElementLoad elLoad;

      ListIterator<Element> elms = model.getElementsList().listIterator();
      ListIterator<Node> nodes = model.getNodesList().listIterator();

      // ***LOADINGLIST TREE***

      // Creating element "LoadingList"
      OMElement elmLoadingList = fac.createOMElement("LoadingList", omNs);
      root.addChild(elmLoadingList);

      ListIterator<FemLoading> loadings = model.getLoadingList().listIterator();
      while (loadings.hasNext()) {

        loading = loadings.next();

        // Creating element "Loading"
        OMElement elmLoading = fac.createOMElement("Loading", omNs);
        elmLoading.addAttribute("label", "" + loading.getLabel(), null);
        elmLoadingList.addChild(elmLoading);

        // Creating DOM element "NodeLoad"
        nodes = model.getNodesList().listIterator();
        int ndf;
        if (model.getGlobalAnalysisModel() instanceof CompositeAnalysisModel) {
          ndf = ((CompositeAnalysisModel) model.getGlobalAnalysisModel()).getParentAnalysisModel().getDofLabels(1)
              .get(0).getSize();
        } else {
          ndf = model.getGlobalAnalysisModel().getDofLabels(1).get(0).getSize();
        }

        while (nodes.hasNext()) {

          node = nodes.next();
          fmt.applyPattern("0.000000E00");

          if (loading.nodalValuesContainsKey(node)) {
            OMElement elmNodeLoad = fac.createOMElement("NodeLoad", omNs);
            elmNodeLoad.addAttribute("node", "" + node.getLabel(), null);
            for (int i = 0; i < ndf; i++) {
              elmNodeLoad.addChild(
                  fac.createOMText(String.valueOf(fmt.format(loading.getNodalValues(node).getDoublePointValue(i)))));
              if (i != ndf - 1) {
                elmNodeLoad.addChild(fac.createOMText(" "));
              }
            }
            if (model instanceof GFemModel) {
              if (inputData) {
                int numberOfDegreesOfFreedom = node.getNumberOfDegreesOfFreedom();

                ArrayList<Integer> positionsOfInterest = new ArrayList<Integer>();
                for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
                  positionsOfInterest.add(i);
                }

                if (node.nodeValuesContainsKey(Node.DOF_LABELS)) {
                  StringPointValues spvDofLabels = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
                  positionsOfInterest.clear();
                  for (int i = 0; i < spvDofLabels.getSize(); i++) {
                    if (!spvDofLabels.getPointValue(i).contains("DiscontinuityByGFEM")
                        || !spvDofLabels.getPointValue(i).contains("NewCrackGrowthByGFEM")) {
                      positionsOfInterest.add(i);
                    }
                  }
                  numberOfDegreesOfFreedom = positionsOfInterest.size();
                }

                for (int i = ndf; i < numberOfDegreesOfFreedom; i++) {
                  elmNodeLoad.addChild(fac.createOMText(" "));
                  elmNodeLoad.addChild(fac.createOMText(String.valueOf(
                      fmt.format(loading.getNodalValues(node).getDoublePointValue(positionsOfInterest.get(i))))));
                }

              } else {
                for (int i = ndf; i < node.getNumberOfDegreesOfFreedom(); i++) {
                  elmNodeLoad.addChild(fac.createOMText(" "));
                  elmNodeLoad.addChild(fac
                      .createOMText(String.valueOf(fmt.format(loading.getNodalValues(node).getDoublePointValue(i)))));
                }
              }
            }
            elmLoading.addChild(elmNodeLoad);
          }
        }

        // Creating DOM element "InitialEquivalentNodalLoad"
        ListIterator<InitialEquivalentNodalLoad> ienls = loading.getIniEqNodalLoad().listIterator();
        while (ienls.hasNext()) {
          InitialEquivalentNodalLoad ienl = ienls.next();
          OMElement elmIniEqLoad = fac.createOMElement("InitialEquivalentNodalLoad", omNs);
          elmIniEqLoad.addAttribute("elm", "" + ienl.getElement().getLabel(), null);
          elmIniEqLoad.addAttribute("node", "" + ienl.getNodeLabel(), null);
          int elmNdf = ienl.getElement().getAnalysisModel().getDofLabels(1).get(0).getSize();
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
              OMElement elmElmPointLoad = fac.createOMElement("PointLoad", omNs);
              elmElmPointLoad.addAttribute("elm", "" + elm.getLabel(), null);
              ptLoad = ptLoads.next();

              // Creating DOM element LoadPoint
              OMElement elmLoadPoint = fac.createOMElement("Point", omNs);
              fmt.applyPattern("0.000000E00");
              elmLoadPoint.addChild(fac.createOMText(String.valueOf(fmt.format(ptLoad.getCoord().getX()))));
              elmLoadPoint.addChild(fac.createOMText(" "));
              elmLoadPoint.addChild(fac.createOMText(String.valueOf(fmt.format(ptLoad.getCoord().getY()))));
              elmLoadPoint.addChild(fac.createOMText(" "));
              elmLoadPoint.addChild(fac.createOMText(String.valueOf(fmt.format(ptLoad.getCoord().getZ()))));
              elmElmPointLoad.addChild(elmLoadPoint);

              // Creating DOM element Load
              OMElement elmLoad = fac.createOMElement("Load", omNs);
              fmt.applyPattern("0.000000E00");
              int elmNdf = elm.getAnalysisModel().getDofLabels(1).get(0).getSize();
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
              OMElement elmElmLineLoad = fac.createOMElement("LineLoad", omNs);
              elmElmLineLoad.addAttribute("elm", "" + elm.getLabel(), null);
              elLoad = elmLoads.next();

              ListIterator<PointLoad> linePtLoads = elLoad.getPointLoadsList().listIterator();
              while (linePtLoads.hasNext()) {
                ptLoad = linePtLoads.next();

                // Creating DOM element LineLoadPoint
                OMElement elmLoadPoint = fac.createOMElement("Point", omNs);
                fmt.applyPattern("0.000000E00");
                elmLoadPoint.addChild(fac.createOMText(String.valueOf(fmt.format(ptLoad.getCoord().getX()))));
                elmLoadPoint.addChild(fac.createOMText(" "));
                elmLoadPoint.addChild(fac.createOMText(String.valueOf(fmt.format(ptLoad.getCoord().getY()))));
                elmLoadPoint.addChild(fac.createOMText(" "));
                elmLoadPoint.addChild(fac.createOMText(String.valueOf(fmt.format(ptLoad.getCoord().getZ()))));

                OMElement elmLinePtLoad = fac.createOMElement("PointLoad", omNs);
                elmLinePtLoad.addChild(elmLoadPoint);

                // Creating DOM element LineLoad
                OMElement elmLoad = fac.createOMElement("Load", omNs);
                fmt.applyPattern("0.000000E00");
                int elmNdf = elm.getAnalysisModel().getDofLabels(1).get(0).getSize();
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

        // Creating DOM element "ElmAreaLoad"
        elms = model.getElementsList().listIterator();
        while (elms.hasNext()) {
          elm = elms.next();
          if (loading.elmAreaLoadContainsKey(elm)) {
            ListIterator<ElementLoad> elmLoads = loading.getElmAreaLoad(elm).listIterator();
            while (elmLoads.hasNext()) {
              OMElement elmElmAreaLoad = fac.createOMElement("AreaLoad", omNs);
              elmElmAreaLoad.addAttribute("elm", "" + elm.getLabel(), null);
              elLoad = elmLoads.next();

              ListIterator<PointLoad> areaPtLoads = elLoad.getPointLoadsList().listIterator();
              while (areaPtLoads.hasNext()) {
                ptLoad = areaPtLoads.next();

                // Creating DOM element AreaLoadPoint
                OMElement elmLoadPoint = fac.createOMElement("Point", omNs);
                fmt.applyPattern("0.000000E00");
                elmLoadPoint.addChild(fac.createOMText(String.valueOf(fmt.format(ptLoad.getCoord().getX()))));
                elmLoadPoint.addChild(fac.createOMText(" "));
                elmLoadPoint.addChild(fac.createOMText(String.valueOf(fmt.format(ptLoad.getCoord().getY()))));
                elmLoadPoint.addChild(fac.createOMText(" "));
                elmLoadPoint.addChild(fac.createOMText(String.valueOf(fmt.format(ptLoad.getCoord().getZ()))));

                OMElement elmAreaPtLoad = fac.createOMElement("PointLoad", omNs);
                elmAreaPtLoad.addChild(elmLoadPoint);

                // Creating DOM element AreaLoad
                OMElement elmLoad = fac.createOMElement("Load", omNs);
                fmt.applyPattern("0.000000E00");
                int elmNdf = elm.getAnalysisModel().getDofLabels(1).get(0).getSize();
                for (int i = 0; i < elmNdf; i++) {
                  elmLoad.addChild(fac.createOMText(String.valueOf(fmt.format(ptLoad.getLoad(i)))));
                  if (i != elmNdf - 1) {
                    elmLoad.addChild(fac.createOMText(" "));
                  }
                }
                elmAreaPtLoad.addChild(elmLoad);
                elmElmAreaLoad.addChild(elmAreaPtLoad);
              }
              elmLoading.addChild(elmElmAreaLoad);
            }
          }
        } // End of <ElmAreaLoad>

        // Creating DOM element "ThermalLoad"
        elms = model.getElementsList().listIterator();
        while (elms.hasNext()) {

          elm = elms.next();
          fmt.applyPattern("0.000000E00");

          if (loading.elmThermalLoadContainsKey(elm)) {
            OMElement elmThermalLoad = fac.createOMElement("ThermalLoad", omNs);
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
      OMElement elmScalarFunctions = fac.createOMElement("ScalarFunctions", omNs);
      root.addChild(elmScalarFunctions);

      ListIterator<ScalarFunction> scalarFunctions = model.getScalarFunctionsList().listIterator();

      boolean aux = false;
      ArrayList<String> auxiliar = new ArrayList<String>();

      while (scalarFunctions.hasNext()) {
        scalarFunction = scalarFunctions.next();

        for (int i = 0; i < auxiliar.size(); i++) {
          if (auxiliar.get(i).equals(scalarFunction.getLabel())) {
            aux = true;
            break;
          }
        }

        if (!aux) {
          auxiliar.add(scalarFunction.getLabel());

          fmt.applyPattern("0.000E00");
          // Creating element "ScalarFunction"
          OMElement elmScalarFunction = fac.createOMElement("ScalarFunction", omNs);
          elmScalarFunction.addAttribute("type", scalarFunction.getClass().getSimpleName(), null);
          elmScalarFunction.addAttribute("label", "" + scalarFunction.getLabel(), null);

          // Creating element "Amplitude"
          if (scalarFunction.getAmplitude() != 0) {
            OMElement elmAmplitude = fac.createOMElement("Amplitude", omNs);
            elmAmplitude.addChild(fac.createOMText(String.valueOf(fmt.format(scalarFunction.getAmplitude()))));
            elmScalarFunction.addChild(elmAmplitude);
          }

          // Creating element "PhaseAngle"
          if (scalarFunction.getPhaseAngle() != 0) {
            OMElement elmPhaseAngle = fac.createOMElement("PhaseAngle", omNs);
            elmPhaseAngle.addChild(fac.createOMText(String.valueOf(fmt.format(scalarFunction.getPhaseAngle()))));
            elmScalarFunction.addChild(elmPhaseAngle);
          }

          // Creating element "Period"
          if (scalarFunction.getPeriod() != 0) {
            OMElement elmPeriod = fac.createOMElement("Period", omNs);
            elmPeriod.addChild(fac.createOMText(String.valueOf(fmt.format(scalarFunction.getPeriod()))));
            elmScalarFunction.addChild(elmPeriod);
          }

          // Creating element "Frequency"
          if (scalarFunction instanceof HarmonicFunction && ((HarmonicFunction) scalarFunction).getFrequency() != 0) {
            OMElement elmFrequency = fac.createOMElement("Frequency", omNs);
            elmFrequency.addChild(
                fac.createOMText(String.valueOf(fmt.format(((HarmonicFunction) scalarFunction).getFrequency()))));
            elmScalarFunction.addChild(elmFrequency);
          }

          // Creating element "EndAmplitude"
          if (scalarFunction instanceof RampFunction && ((RampFunction) scalarFunction).getEndAmplitude() != 0) {
            OMElement elmEndAmplitude = fac.createOMElement("EndAmplitude", omNs);
            elmEndAmplitude.addChild(
                fac.createOMText(String.valueOf(fmt.format(((RampFunction) scalarFunction).getEndAmplitude()))));
            elmScalarFunction.addChild(elmEndAmplitude);
          }

          // Creating element "Duration"
          if (scalarFunction instanceof RampFunction && ((RampFunction) scalarFunction).getDuration() != 0) {
            OMElement elmDuration = fac.createOMElement("Duration", omNs);
            elmDuration
                .addChild(fac.createOMText(String.valueOf(fmt.format(((RampFunction) scalarFunction).getDuration()))));
            elmScalarFunction.addChild(elmDuration);
          }

          // Creating element "FunctionStart"
          if (scalarFunction.getStart() != 0) {
            OMElement elmFunctionStart = fac.createOMElement("FunctionStart", omNs);
            elmFunctionStart.addChild(fac.createOMText(String.valueOf(fmt.format(scalarFunction.getStart()))));
            elmScalarFunction.addChild(elmFunctionStart);
          }

          // Creating element "FunctionEnd"
          if (scalarFunction.getEnd() != 0) {
            OMElement elmFunctionEnd = fac.createOMElement("FunctionEnd", omNs);
            elmFunctionEnd.addChild(fac.createOMText(String.valueOf(fmt.format(scalarFunction.getEnd()))));
            elmScalarFunction.addChild(elmFunctionEnd);
          }

          elmScalarFunctions.addChild(elmScalarFunction);
        }

      }

      // End of creating elements "ScalarFunctions" //REVIS�O: LoadCombination
      // --> ScalarFunctions

      // ***LOADCOMBINATIONS TREE***

      // Creating element "LoadCombinations"
      OMElement elmLoadCombinations = fac.createOMElement("LoadCombinations", omNs);
      root.addChild(elmLoadCombinations);

      if (inputData) {
        ListIterator<LoadCombination> loadCombination = model.getLoadCombinationsList().listIterator();
        while (loadCombination.hasNext()) {

          lcomb = loadCombination.next();

          // Creating DOM element "LoadCombination"
          OMElement elmLoadCombination = fac.createOMElement("LoadCombination", omNs);
          elmLoadCombination.addAttribute("label", "" + lcomb.getLabel(), null);
          elmLoadCombinations.addChild(elmLoadCombination);

          ListIterator<LoadCase> loadCases = lcomb.getLoadCasesList().listIterator();
          while (loadCases.hasNext()) {

            loadcase = loadCases.next();

            fmt.applyPattern("0.000E00");
            // Creating element "LoadCase"
            OMElement elmLoadCase = fac.createOMElement("LoadCase", omNs);
            elmLoadCase.addAttribute("loading", "" + loadcase.getLabel(), null);
            elmLoadCase.addAttribute("inc", "" + loadcase.isIncremental(), null);
            elmLoadCase.addAttribute("scalarFunction", "" + loadcase.getScalarFunction().getLabel(), null);
            elmLoadCombination.addChild(elmLoadCase);
          }
        }
      } else {
        lcomb = model.getLoadCombinationsList().get(q);

        // Creating DOM element "LoadCombination"
        OMElement elmLoadCombination = fac.createOMElement("LoadCombination", omNs);
        elmLoadCombination.addAttribute("label", "" + lcomb.getLabel(), null);
        elmLoadCombinations.addChild(elmLoadCombination);

        ListIterator<LoadCase> loadCases = lcomb.getLoadCasesList().listIterator();
        while (loadCases.hasNext()) {

          loadcase = loadCases.next();

          fmt.applyPattern("0.000E00");
          // Creating element "LoadCase"
          OMElement elmLoadCase = fac.createOMElement("LoadCase", omNs);
          elmLoadCase.addAttribute("loading", "" + loadcase.getLabel(), null);
          elmLoadCase.addAttribute("inc", "" + loadcase.isIncremental(), null);
          elmLoadCase.addAttribute("scalarFunction", "" + loadcase.getScalarFunction().getLabel(), null);
          elmLoadCombination.addChild(elmLoadCase);
        }
      }

      // End of creating elements "LoadCombination"

      docOutput = root;

    } catch (Exception e) {
      System.out.println("Fill file from Loadings");
    }
  }

  /**
   * Fills output file with the input particle distribution parameters.
   */
  public void fillFileFromRandomParticleParametersInputData() {
    try {
      OMElement elmPartParam = fac.createOMElement(MesoModelTags.PARTICLE_PARAMETERS, omNs);
      // Creating element "NumericalModel"
      OMElement elmNumModel = fac.createOMElement(MesoModelTags.NUMERICAL_MODEL, omNs);
      elmNumModel.addChild(fac.createOMText(((ParticleDataManager) dataManager).getNumericalModelId()));
      elmPartParam.addChild(elmNumModel);

      // Creating element "NumericalTreatType"
      OMElement elmNumTreatType = fac.createOMElement(MesoModelTags.NUMERICAL_TREAT_TYPE, omNs);
      elmNumTreatType.addChild(fac.createOMText(((ParticleDataManager) dataManager).getNumericalTreatTypeId()));
      elmPartParam.addChild(elmNumTreatType);

      // Creating element "DistributionType"
      OMElement elmDistType = fac.createOMElement(MesoModelTags.DISTRIBUTION_TYPE, omNs);
      elmDistType.addChild(fac.createOMText(((ParticleDataManager) dataManager).getDistributionType()));
      elmPartParam.addChild(elmDistType);

      // Creating element "ParticleType"
      OMElement elmPartType = fac.createOMElement(MesoModelTags.PARTICLE_TYPE, omNs);
      elmPartType.addChild(fac.createOMText(((ParticleDataManager) dataManager).getParticleType()));
      elmPartParam.addChild(elmPartType);

      // Creating element "MaterialLabelsList"
      OMElement elmMatLabels = fac.createOMElement(MesoModelTags.MATERIAL_LABELS, omNs);
      for (int i = 0; i < ((ParticleDataManager) dataManager).getMaterialLabels().size(); i++) {
        elmMatLabels
            .addChild(fac.createOMText(((ParticleDataManager) dataManager).getMaterialLabels().get(i).concat(" ")));
      }
      elmPartParam.addChild(elmMatLabels);

      // Creating element "DegenerationLabelsList"
      OMElement elmDgnLabels = fac.createOMElement(MesoModelTags.DEGENERATION_LABELS, omNs);
      for (int i = 0; i < ((ParticleDataManager) dataManager).getMaterialLabels().size(); i++) {
        elmDgnLabels
            .addChild(fac.createOMText(((ParticleDataManager) dataManager).getDegenerationLabels().get(i).concat(" ")));
      }
      elmPartParam.addChild(elmDgnLabels);

      if (elmPartType.getText().equals(MesoModelTags.IRREGULAR_PARAMETERS)) {
        // Creating element "IrregularityParameters"
        OMElement elmIrregParam = fac.createOMElement(MesoModelTags.IRREGULAR_PARAMETERS, omNs);
        for (int i = 0; i < ((ParticleDataManager) dataManager).getMaterialLabels().size(); i++) {
          elmIrregParam
              .addChild(fac.createOMText(((ParticleDataManager) dataManager).getIrregularityParameters().get(i) + " "));
        }
        elmPartParam.addChild(elmIrregParam);
      }

      // Creating element "PrescribedMesoRegion"
      if (((RandomParticleDistributionModel) ((ParticleDataManager) dataManager).getModel())
          .getPrescribedMesoRegion() != null) {
        OMElement elmPmr = fac.createOMElement(MesoModelTags.PRESCRIBED_MESO_REGION, omNs);
        for (int i = 0; i < ((RandomParticleDistributionModel) ((ParticleDataManager) dataManager).getModel())
            .getPrescribedMesoRegion().size(); i++) {
          elmPmr.addChild(
              fac.createOMText(((RandomParticleDistributionModel) ((ParticleDataManager) dataManager).getModel())
                  .getPrescribedMesoRegion().get(i).concat(" ")));
        }
        elmPartParam.addChild(elmPmr);
      }

      if (elmDistType.getText().equals(MesoModelTags.CONTINUOUS)) {
        // Creating element "MaxSieveSize"
        OMElement elmMaxSieve = fac.createOMElement(MesoModelTags.MAX_SIEVE_SIZE, omNs);
        elmMaxSieve.addChild(fac.createOMText(((ParticleDataManager) dataManager).getMaxSieveSize() + ""));
        elmPartParam.addChild(elmMaxSieve);

        // Creating element "MinSieveSize"
        OMElement elmMinSieve = fac.createOMElement(MesoModelTags.MIN_SIEVE_SIZE, omNs);
        elmMinSieve.addChild(fac.createOMText(((ParticleDataManager) dataManager).getMinSieveSize() + ""));
        elmPartParam.addChild(elmMinSieve);

        // Creating element "FullerCurveExp"
        OMElement elmFullerExp = fac.createOMElement(MesoModelTags.FULLER_CURVE_EXP, omNs);
        elmFullerExp.addChild(fac.createOMText(((ParticleDataManager) dataManager).getFullerExp() + ""));
        elmPartParam.addChild(elmFullerExp);
      }

      if (elmDistType.getText().equals(MesoModelTags.PRESCRIBED)) {
        // Creating element "Sizes"
        OMElement elmSizes = fac.createOMElement(MesoModelTags.PRESCRIBED_SIEZES, omNs);
        for (int i = 0; i < ((ParticleDataManager) dataManager).getMaterialLabels().size(); i++) {
          elmDgnLabels.addChild(fac.createOMText(((ParticleDataManager) dataManager).getSizes().get(i) + ""));
        }
        elmPartParam.addChild(elmSizes);

        // Creating element "Percentage"
        OMElement elmPerc = fac.createOMElement(MesoModelTags.PRESCRIBED_PERCENTAGES, omNs);
        for (int i = 0; i < ((ParticleDataManager) dataManager).getMaterialLabels().size(); i++) {
          elmDgnLabels
              .addChild(fac.createOMText(((ParticleDataManager) dataManager).getPrescribedPercentage().get(i) + ""));
        }
        elmPartParam.addChild(elmPerc);
      }

      // TODO CREATE PARTICLE LIST!

      elmModel.addChild(elmPartParam);

      docOutput = root;

    } catch (Exception e) {
      System.out.println("Error fill file from particles parameters");
    }

  }

  /**
   * Fills the output file with the input paramaters of the
   * RandomDegenerationModel.
   */
  public void fillFileFromRandomDegenerationModelParametersInputData() {
    try {
      OMElement elmRandDgnParam = fac.createOMElement(MesoModelTags.RANDOM_DEGENERATION_PARAMETERS, omNs);
      // Creating element "MixtureProportions"
      OMElement elmMixProp = fac.createOMElement(MesoModelTags.MIXTURE_PROPORTIONS, omNs);
      for (int i = 0; i < ((RandomDegenerationModel) model).getMixtureProportion().size(); i++) {
        elmMixProp
            .addChild(fac.createOMText(((RandomDegenerationModel) model).getMixtureProportion().get(i).concat(" ")));
      }
      elmRandDgnParam.addChild(elmMixProp);

      // Creating element "BasicCellSize"
      OMElement elmBcs = fac.createOMElement(MesoModelTags.BASIC_CELL_SIZE, omNs);
      elmBcs.addChild(fac.createOMText(((RandomDegenerationModel) model).getBasicCellSize() + ""));
      elmRandDgnParam.addChild(elmBcs);

      // Creating element "MaterialLabelsList"
      OMElement elmMatLabels = fac.createOMElement(MesoModelTags.MATERIAL_LABELS, omNs);
      for (int i = 0; i < ((RandomDegenerationModel) model).getMaterialLabels().size(); i++) {
        elmMatLabels
            .addChild(fac.createOMText(((RandomDegenerationModel) model).getMaterialLabels().get(i).concat(" ")));
      }
      elmRandDgnParam.addChild(elmMatLabels);

      // Creating element "DegenerationLabelsList"
      OMElement elmDgnLabels = fac.createOMElement(MesoModelTags.DEGENERATION_LABELS, omNs);
      for (int i = 0; i < ((RandomDegenerationModel) model).getMaterialLabels().size(); i++) {
        elmDgnLabels
            .addChild(fac.createOMText(((RandomDegenerationModel) model).getDegenerationLabels().get(i).concat(" ")));
      }
      elmRandDgnParam.addChild(elmDgnLabels);

      // Creating element "IsWithMaterialCombination"
      OMElement elmIwmc = fac.createOMElement(MesoModelTags.IS_WITH_MATERIAL_COMBINATION, omNs);
      elmIwmc.addChild(fac.createOMText(((RandomDegenerationModel) model).isWithMaterialCombination() + ""));
      elmRandDgnParam.addChild(elmIwmc);

      elmModel.addChild(elmRandDgnParam);

      docOutput = root;

    } catch (Exception e) {
      System.out.println("Error fill file from random degeneration model parameters");
    }
  }

  // TODO CHECK IF THE FOLLOWING METHODS (RandomParticleDistModel...) ARE FINE.
  /**
   * This method fills a xml file with nodes "input" data for
   * RandomParticleDistributionModel.
   */
  public void fillFileFromRandomParticleDistModelNodesInputData() {
    Model model = ((RandomParticleDistributionModel) this.model).getNumericalModel();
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
      OMElement elmNodeList = fac.createOMElement("NodeList", omNs);
      elmModel.addChild(elmNodeList);

      // Creating elements "Node"
      ListIterator<Node> nodes = model.getNodesList().listIterator();
      while (nodes.hasNext()) {
        node = nodes.next();

        int numberOfDegreesOfFreedom = node.getNumberOfDegreesOfFreedom();

        ArrayList<Integer> positionsOfInterest = new ArrayList<Integer>();
        for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
          positionsOfInterest.add(i);
        }

        OMElement elmNode = fac.createOMElement("Node", omNs);
        elmNode.addAttribute("label", "" + node.getLabel(), null);
        elmNodeList.addChild(elmNode);

        // Creating elements "Coord"
        OMElement elmCoord = fac.createOMElement("Coord", omNs);
        fmt.applyPattern("###0.000000"); // rps
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getX()))));
        elmCoord.addChild(fac.createOMText(" "));
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getY()))));
        elmCoord.addChild(fac.createOMText(" "));
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getZ()))));
        elmNode.addChild(elmCoord);

        // Creating element "NodeValues"
        OMElement elmNodeValues = fac.createOMElement("NodeValues", omNs);
        elmNode.addChild(elmNodeValues);

        // Creating elements "Labels"
        if (node.nodeValuesContainsKey(Node.DOF_LABELS)) {
          OMElement elmLabels = fac.createOMElement("DOFLabels", omNs);
          StringPointValues spvDofLabels = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
          positionsOfInterest.clear();
          for (int i = 0; i < spvDofLabels.getSize(); i++) {
            if (!spvDofLabels.getPointValue(i).contains("DiscontinuityByGFEM")
                || !spvDofLabels.getPointValue(i).contains("NewCrackGrowthByGFEM")) {
              positionsOfInterest.add(i);
            }
          }
          numberOfDegreesOfFreedom = positionsOfInterest.size();
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmLabels.addChild(fac.createOMText(
                String.valueOf(node.getNodeValues(Node.DOF_LABELS).getStringPointValue(positionsOfInterest.get(i)))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmLabels.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmLabels);
        }

        // Creating elements "Restraints"
        if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
          OMElement elmRestraints = fac.createOMElement("Restraints", omNs);
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmRestraints.addChild(fac.createOMText(
                String.valueOf(node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(positionsOfInterest.get(i)))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmRestraints.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmRestraints);
        }

        // Creating element "Stiffness"
        if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
          OMElement elmMySpring = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientCLabel(), omNs);
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmMySpring.addChild(fac.createOMText(String.valueOf(
                fmt.format(node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmMySpring.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmMySpring);
        }

        // Creating element "Mass"
        if (node.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
          OMElement elmMyMass = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientALabel(), omNs);
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmMyMass.addChild(fac.createOMText(String.valueOf(
                fmt.format(node.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmMyMass.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmMyMass);
        }

        // Creating element "Damping"
        if (node.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
          OMElement elmMyDamping = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientBLabel(), omNs);
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmMyDamping.addChild(fac.createOMText(String.valueOf(
                fmt.format(node.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmMyDamping.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmMyDamping);
        }

        // Creating elements "PreDisplacement"
        if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
          OMElement elmPreDisplacements = fac
              .createOMElement("Pre" + this.getModel().getProblemDriver().getStateVariableLabel(), omNs);
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmPreDisplacements.addChild(fac.createOMText(String.valueOf(fmt
                .format(node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmPreDisplacements.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmPreDisplacements);
        }

        // Creating elements "PreVelocities"
        if (node.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
          OMElement elmPreVelocities = fac
              .createOMElement("Pre" + this.getModel().getProblemDriver().getDerivedStateVariableLabel(), omNs);
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmPreVelocities.addChild(fac.createOMText(String.valueOf(fmt.format(
                node.getNodeValues(Node.PRE_DERIVED_STATE_VARIABLE).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmPreVelocities.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmPreVelocities);
        }

        // Creating elements "EnrichmentType"
        if (node.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
          OMElement elmEnrichmentType = fac.createOMElement("EnrichmentType", omNs);
          ArrayList<EnrichmentType> enrich = node.getArrayNodeValues(Node.ENRICHMENT_TYPE);
          ArrayList<EnrichmentType> auxEnrich = new ArrayList<EnrichmentType>();
          for (int i = 0; i < enrich.size(); i++) {
            if (!(enrich.get(i) instanceof DiscontinuousEnrichment)) {
              auxEnrich.add(enrich.get(i));
            }
          }
          for (int i = 0; i < auxEnrich.size(); i++) {
            elmEnrichmentType.addChild(fac.createOMText(String.valueOf(auxEnrich.get(i).getLabel())));
            if (i != auxEnrich.size() - 1) {
              elmEnrichmentType.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmEnrichmentType);
        }

        // Creating elements "ScalingFactor"
        if (node.nodeValuesContainsKey(Node.SCALING_FACTOR)) {
          OMElement elmScalingFactor = fac.createOMElement("ScalingFactor", omNs);
          fmt.applyPattern("0.0000000000000000E00");
          DoublePointValues scalingFactor = (DoublePointValues) node.getNodeValues(Node.SCALING_FACTOR);
          for (int i = 0; i < scalingFactor.getSize(); i++) {
            elmScalingFactor
                .addChild(fac.createOMText(String.valueOf(fmt.format(scalingFactor.getDoublePointValue(i)))));
            if (i != scalingFactor.getSize() - 1) {
              elmScalingFactor.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmScalingFactor);
        }

      } // End of creating element "Node"

      docOutput = root;

    } catch (Exception e) {
      System.out.println("Error fill file from nodes input data!");
    }
  }

  /**
   * This method fills a xml file with nodes output data for
   * RandomParticleDistributionModel.
   */
  public void fillFileFromRandomParticleDistModelNodesOutputData() {
    Model model = ((RandomParticleDistributionModel) this.model).getNumericalModel();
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
      OMElement elmNodeList = fac.createOMElement("NodeList", omNs);
      elmModel.addChild(elmNodeList);

      // Creating elements "Node"
      ListIterator<Node> nodes = model.getNodesList().listIterator();
      while (nodes.hasNext()) {
        node = nodes.next();
        OMElement elmNode = fac.createOMElement("Node", omNs);
        elmNode.addAttribute("label", "" + node.getLabel(), null);
        elmNodeList.addChild(elmNode);

        // Creating elements "Coord"
        OMElement elmCoord = fac.createOMElement("Coord", omNs);
        fmt.applyPattern("###0.000000"); // rps
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getX()))));
        elmCoord.addChild(fac.createOMText(" "));
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getY()))));
        elmCoord.addChild(fac.createOMText(" "));
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getZ()))));
        elmNode.addChild(elmCoord);

        // Creating element "NodeValues"
        OMElement elmNodeValues = fac.createOMElement("NodeValues", omNs);
        elmNode.addChild(elmNodeValues);

        // Creating elements "Angle"
        if (node.getAngle() != 0) {
          OMElement elmAngle = fac.createOMElement("Angle", omNs);
          elmAngle.addChild(fac.createOMText(String.valueOf(node.getAngle())));
          elmNodeValues.addChild(elmAngle);
        }

        // Creating elements "Labels"
        if (node.nodeValuesContainsKey(Node.DOF_LABELS)) {
          OMElement elmLabels = fac.createOMElement("DOFLabels", omNs);
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            elmLabels
                .addChild(fac.createOMText(String.valueOf(node.getNodeValues(Node.DOF_LABELS).getStringPointValue(i))));
            if (i != node.getNumberOfDegreesOfFreedom() - 1) {
              elmLabels.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmLabels);
        }

        // Creating elements "Restraints"
        if (node.nodeValuesContainsKey(Node.RESTRAINTS) && !(this.model.getIntegrationScheme().equals(Model.SCNI))) {
          OMElement elmRestraints = fac.createOMElement("Restraints", omNs);
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            elmRestraints.addChild(
                fac.createOMText(String.valueOf(node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i))));
            if (i != node.getNumberOfDegreesOfFreedom() - 1) {
              elmRestraints.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmRestraints);
        }

        // Creating element "Stiffness"
        if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
          OMElement elmMySpring = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientCLabel(), omNs);
          fmt.applyPattern("0.000E00");
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            elmMySpring.addChild(fac.createOMText(
                String.valueOf(fmt.format(node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i)))));
            if (i != node.getNumberOfDegreesOfFreedom() - 1) {
              elmMySpring.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmMySpring);
        }

        // Creating element "Mass"
        if (node.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
          OMElement elmMyMass = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientALabel(), omNs);
          fmt.applyPattern("0.000E00");
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            elmMyMass.addChild(fac.createOMText(
                String.valueOf(fmt.format(node.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue(i)))));
            if (i != node.getNumberOfDegreesOfFreedom() - 1) {
              elmMyMass.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmMyMass);
        }

        // Creating element "Damping"
        if (node.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
          OMElement elmMyDamping = fac.createOMElement(this.getModel().getProblemDriver().getCoefficientBLabel(), omNs);
          fmt.applyPattern("0.000E00");
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            elmMyDamping.addChild(fac.createOMText(
                String.valueOf(fmt.format(node.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue(i)))));
            if (i != node.getNumberOfDegreesOfFreedom() - 1) {
              elmMyDamping.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmMyDamping);
        }

        // Creating elements "PreDisplacement"
        if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
          OMElement elmPreDisplacements = fac
              .createOMElement("Pre" + this.getModel().getProblemDriver().getStateVariableLabel(), omNs);
          fmt.applyPattern("0.000E00");
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            elmPreDisplacements.addChild(fac.createOMText(
                String.valueOf(fmt.format(node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i)))));
            if (i != node.getNumberOfDegreesOfFreedom() - 1) {
              elmPreDisplacements.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmPreDisplacements);
        }

        // Creating elements "PreVelocities"
        if (node.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
          OMElement elmPreVelocities = fac
              .createOMElement("Pre" + this.getModel().getProblemDriver().getDerivedStateVariableLabel(), omNs);
          fmt.applyPattern("0.000E00");
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            elmPreVelocities.addChild(fac.createOMText(String
                .valueOf(fmt.format(node.getNodeValues(Node.PRE_DERIVED_STATE_VARIABLE).getDoublePointValue(i)))));
            if (i != node.getNumberOfDegreesOfFreedom() - 1) {
              elmPreVelocities.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmPreVelocities);
        }

        // Creating elements "Displacements"
        if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
          OMElement elmDisplacements = fac.createOMElement(this.getModel().getProblemDriver().getStateVariableLabel(),
              omNs);
          fmt.applyPattern("0.000000000E00"); // rps

          if (!(model instanceof GFemModel)) {
            for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
              elmDisplacements.addChild(fac.createOMText(
                  String.valueOf(fmt.format(node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i)))));
              if (i != node.getNumberOfDegreesOfFreedom() - 1) {
                elmDisplacements.addChild(fac.createOMText(" "));
              }
            }

          } else if (node.getArrayNodeValues(Node.ENRICHMENT_TYPE).size() == 0) {
            for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
              elmDisplacements.addChild(fac.createOMText(
                  String.valueOf(fmt.format(node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i)))));
              if (i != node.getNumberOfDegreesOfFreedom() - 1) {
                elmDisplacements.addChild(fac.createOMText(" "));
              }
            }

          } else {
            GFemElement auxElement = null;
            boolean stop = false;
            int currentNode = 0;
            for (int i = 0; i < model.getElementsList().size(); i++) {
              for (int j = 0; j < model.getElementsList().get(i).getIncidence().size(); j++) {
                if (model.getElementsList().get(i).getIncidence().get(j).getNode().equals(node)) {
                  auxElement = (GFemElement) model.getElementsList().get(i);
                  currentNode = j;
                  stop = true;
                  break;
                }
              }
              if (stop) {
                break;
              }
            }

            IMatrix naturalNodalCoords = auxElement.getElm().getShape().getNaturalNodalCoords();
            double[] naturalCoords = new double[naturalNodalCoords.getNumRow()];

            for (int i = 0; i < naturalNodalCoords.getNumRow(); i++) {
              naturalCoords[i] = naturalNodalCoords.getElement(i, currentNode);
            }

            int numberOfNodes = auxElement.getIncidence().size();
            int problemDimension = auxElement.getNode(0).getDofLables().getSize();
            // Attention: Taking problem dimension from number of dof labels in
            // the first node from
            // element.
            IMatrix cN = new IMatrix(numberOfNodes, problemDimension);
            for (int i = 0; i < numberOfNodes; i++) {
              if (problemDimension == 1) {
                cN.setElement(i, 0, auxElement.getIncidence().get(i).getNode().getPoint().getX());
              } else if (problemDimension == 2) {
                cN.setElement(i, 0, auxElement.getIncidence().get(i).getNode().getPoint().getX());
                cN.setElement(i, 1, auxElement.getIncidence().get(i).getNode().getPoint().getY());
              } else if (problemDimension == 3) {
                cN.setElement(i, 0, auxElement.getIncidence().get(i).getNode().getPoint().getX());
                cN.setElement(i, 1, auxElement.getIncidence().get(i).getNode().getPoint().getY());
                cN.setElement(i, 2, auxElement.getIncidence().get(i).getNode().getPoint().getZ());
              }
            }

            IVector naturalCoordsInGlobalCoords = auxElement.getCartesianPointCoords(naturalCoords);
            IMatrix localDerivates = auxElement.getShape().getDerivedShapeFunction(naturalCoords,
                naturalCoordsInGlobalCoords, cN, auxElement.getIncidence());
            IMatrix shape = ((EnrichedShape) auxElement.getShape()).getShapeFunction(naturalCoords, auxElement);
            IMatrix n = auxElement.getAnalysisModel().getStateVariablesOperator(localDerivates, shape, cN);

            IVector variables = new IVector(n.getNumCol());
            int cont = 0;
            for (int i = 0; i < auxElement.getIncidence().size(); i++) {
              for (int j = 0; j < auxElement.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE)
                  .getSize(); j++) {
                variables.addElement(cont, auxElement.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE)
                    .getDoublePointValue(j));
                cont++;
              }
            }

            IVector stateVariable = n.mul(variables);

            for (int i = 0; i < stateVariable.getSize(); i++) {
              elmDisplacements.addChild(fac.createOMText(String.valueOf(fmt.format(stateVariable.getElement(i)))));
              if (i != stateVariable.getSize() - 1) {
                elmDisplacements.addChild(fac.createOMText(" "));
              }
            }
            for (int i = stateVariable.getSize(); i < node.getNumberOfDegreesOfFreedom(); i++) {
              elmDisplacements.addChild(fac.createOMText(" "));
              elmDisplacements.addChild(fac.createOMText(
                  String.valueOf(fmt.format(node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i)))));
            }
          }

          elmNodeValues.addChild(elmDisplacements);
        }

        // Creating elements "Velocities"
        if (node.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)
            && !(this.model.getIntegrationScheme().equals(Model.SCNI))) {
          OMElement elmVelocities = fac
              .createOMElement(this.getModel().getProblemDriver().getDerivedStateVariableLabel(), omNs);
          fmt.applyPattern("0.000000000E00"); // rps
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            elmVelocities.addChild(fac.createOMText(
                String.valueOf(fmt.format(node.getNodeValues(Node.DERIVED_STATE_VARIABLE).getDoublePointValue(i)))));
            if (i != node.getNumberOfDegreesOfFreedom() - 1) {
              elmVelocities.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmVelocities);
        }

        // Creating elements "Accelerations"
        if (node.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)
            && !(this.model.getIntegrationScheme().equals(Model.SCNI))) {
          OMElement elmAccelerations = fac
              .createOMElement(this.getModel().getProblemDriver().getSecondDerivedStateVariableLabel(), omNs);
          fmt.applyPattern("0.000000000E00"); // rps
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            DoublePointValues dpv = (DoublePointValues) node.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE);
            elmAccelerations.addChild(fac.createOMText(String.valueOf(fmt.format(dpv.getDoublePointValue(i)))));
            if (i != node.getNumberOfDegreesOfFreedom() - 1) {
              elmAccelerations.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmAccelerations);
        }

        if (!(solution instanceof ModalVibration) && !(this.model.getIntegrationScheme().equals(Model.SCNI))) {
          // Creating elements "Reactions"
          if (node.nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
            OMElement elmReactions = fac
                .createOMElement(this.getModel().getProblemDriver().getUnknownDualVariableLabel(), omNs);
            fmt.applyPattern("0.000E00");
            for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
              elmReactions.addChild(fac.createOMText(
                  String.valueOf(fmt.format(node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).getDoublePointValue(i)))));
              if (i != node.getNumberOfDegreesOfFreedom() - 1) {
                elmReactions.addChild(fac.createOMText(" "));
              }
            }
            elmNodeValues.addChild(elmReactions);
          }
        }

        // Creating elements "Mfree Nodal Strains"
        if (model.getIntegrationScheme().equals(Model.SCNI)) {
          int intVar = ((MfreeModel) this.model).getMfreeNode(node.getLabel()).getNodalIntegrationCell()
              .getAnalysisModel().getNumberOfInternalVariables();
          OMElement nodeStrains = fac.createOMElement(this.getModel().getProblemDriver().getMpInternalVariableLabel(),
              omNs);
          fmt.applyPattern("0.000000000E00");
          for (int i = 0; i < intVar; i++) {
            nodeStrains.addChild(fac.createOMText(
                String.valueOf(fmt.format(node.getNodeValues(Node.MFREE_NODAL_STRAINS).getDoublePointValue(i)))));
            if (i != intVar - 1) {
              nodeStrains.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(nodeStrains);

          // Creating elements "Mfree Nodal Stresses"
          OMElement nodeStresses = fac
              .createOMElement(this.getModel().getProblemDriver().getMpInternalDualVariableLabel(), omNs);
          fmt.applyPattern("0.000000000E00");
          for (int i = 0; i < intVar; i++) {
            nodeStresses.addChild(fac.createOMText(
                String.valueOf(fmt.format(node.getNodeValues(Node.MFREE_NODAL_STRESSES).getDoublePointValue(i)))));
            if (i != intVar - 1) {
              nodeStresses.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(nodeStresses);
        }

      } // End of creating element "Node"

      docOutput = root;

    } catch (Exception e) {
      System.out.println("Error fill file from nodes output data!");
    }
  }

  /**
   * This method fills a xml file with elements "input" data for
   * RandomParticleDistributionModel.
   */
  public void fillFileFromRandomParticleDistModelElementsInputData() {
    Model model = ((RandomParticleDistributionModel) this.model).getNumericalModel();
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
      OMElement elmElementList = fac.createOMElement("ElementList", omNs);
      elmModel.addChild(elmElementList);

      // Creating elements "Element"
      ListIterator<Element> elms = model.getElementsList().listIterator();
      while (elms.hasNext()) {
        // elm = elms.next();
        // OMElement elmElement = fac.createOMElement("Element",
        // omNs);
        // if (elm instanceof FrameElement) {
        // String auxShape = elm.getShape().getClass().getSimpleName();
        // //INCLUSAO!
        // elmElement.addAttribute("class", "" + elm.getClass().getSimpleName()
        // + "." + auxShape, null); //INCLUSAO!
        // //elmElement.addAttribute("class", "" +
        // elm.getClass().getSimpleName(), null); //EXCLUSAO!
        // } else {
        // if (model instanceof BemModel && ((BemElement) elm).isInternal()) {
        // elmElement.addAttribute("class", "" +
        // elm.getClass().getSuperclass().getSimpleName() + "." + "BemCell" +
        // "." + elm.getShape().getClass().getSimpleName(), null);
        // } else {
        // elmElement.addAttribute("class", "" +
        // elm.getClass().getSuperclass().getSimpleName() + "." +
        // elm.getClass().getSimpleName() + "." +
        // elm.getShape().getClass().getSimpleName(), null);
        // }
        // }

        elm = elms.next();
        OMElement elmElement = fac.createOMElement("Element", omNs);
        if (elm instanceof FrameElement) {
          String auxShape = elm.getShape().getClass().getSimpleName();
          elmElement.addAttribute("class", "" + elm.getClass().getSimpleName() + "." + auxShape, null);
        } else {
          String auxShape = elm.getShape().getClass().getSimpleName();
          String auxElm = elm.getClass().getSimpleName();
          if (model instanceof GFemModel) {
            auxShape = elm.getShape().getOriginalShape().getClass().getSimpleName();
            auxElm = ((GFemElement) elm).getElm().getClass().getSimpleName();

          }
          String s = elm.getClass().getSuperclass().getSimpleName() + "." + auxElm + "." + auxShape;
          if (model instanceof BemModel && ((BemElement) elm).isInternal()) {
            s = elm.getClass().getSuperclass().getSimpleName() + "." + "BemCell" + "." + auxShape;
          }
          elmElement.addAttribute("class", "" + s, null);
        }

        elmElement.addAttribute("label", "" + elm.getLabel(), null);
        if (elm.getInfo() != null) {
          elmElement.addAttribute("info", "" + elm.getInfo(), null);
        }
        elmElementList.addChild(elmElement);

        // Creating element "Incidence"
        OMElement elmIncidence = fac.createOMElement("Incidence", omNs);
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
        OMElement elmElementAnalysisModel = fac.createOMElement("AnalysisModel", omNs);
        elmElementAnalysisModel.addChild(fac.createOMText(elm.getAnalysisModel().getLabel()));
        elmElement.addChild(elmElementAnalysisModel);

        // Creating DOM element "IntegrationOrder"
        if (elm instanceof ParametricElement) {
          int[] io = ((ParametricElement) elm).getIntegrationOrder();
          if (io[0] != 0) {
            OMElement elmIntegOrder = fac.createOMElement("IntegrationOrder", omNs);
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
          OMElement elmElementConstitutiveModel = fac.createOMElement("ConstitutiveModel", omNs);
          elmElementConstitutiveModel.addChild(fac.createOMText(elm.getConstitutiveModel().getLabel()));
          elmElement.addChild(elmElementConstitutiveModel);
        }

        // Creating element "ElementNodeValues"
        OMElement elmNodeValues = fac.createOMElement("ElementNodeValues", omNs);
        boolean existsElementNodeValues = false;
        Iterator<ElementNode> enIter = elm.getIncidence().iterator();
        while (enIter.hasNext()) {
          ElementNode en = enIter.next();

          // Creating element "Liberations"
          if (en.elementNodeValuesContainsKey(ElementNode.LIBERATIONS)) {
            existsElementNodeValues = true;
            OMElement elmLiberations = fac.createOMElement("Liberations", omNs);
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
            OMElement elmElmPreDispl = fac.createOMElement("ElmPreDisplacements", omNs);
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
        OMElement elmTractionPrescribed = fac.createOMElement("TractionPrescribed", omNs);
        boolean existsTractionPrescribed = false;
        Iterator<ElementNode> enTpIter = elm.getIncidence().iterator();
        while (enTpIter.hasNext()) {
          ElementNode en = enTpIter.next();

          // Creating element "ElmBemNode"
          if (en.elementNodeValuesContainsKey(ElementNode.TRACTION_PRESCRIBED)) {
            existsTractionPrescribed = true;
            OMElement elmBemNodeTractionPrescribed = fac.createOMElement("ElmBemNode", omNs);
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
        OMElement elmElmDegenerations = fac.createOMElement("ElmDegenerations", omNs);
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
   * This method fills a xml file with elements output data for
   * RandomParticleDistributionModel.
   */
  public void fillFileFromRandomParticleDistModelElementsOutputData() {
    Model model = ((RandomParticleDistributionModel) this.model).getNumericalModel();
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
      OMElement elmElementList = fac.createOMElement("ElementList", omNs);
      elmModel.addChild(elmElementList);

      // Creating elements "Element"
      ListIterator<Element> elms;
      ArrayList<Element> elemList = model.getElementsList();
      // Mesh free elements list is the list of integration cells.
      if (model instanceof MfreeModel) {
        if (model.getIntegrationScheme().equals(Model.SCNI)) {
          ArrayList<Element> mfreeList = new ArrayList<Element>();
          if (((MfreeModel) model).getVoronoiPostProcessor()) {
            mfreeList = ((MfreeModel) model).getMfreeElementsList();
          } else {
            mfreeList = model.getElementsToTriangulation();
          }
          elms = mfreeList.listIterator();
        } else if (model instanceof HpCloudModel) {
          ArrayList<Element> cellList = ((HpCloudModel) model).getMfreeElementsList();
          elms = cellList.listIterator();
        } else {
          ArrayList<Element> cellList = ((MfreeModel) model).getMfreeElementsList();
          elms = cellList.listIterator();
        }
      } else {
        elms = elemList.listIterator();
      }

      while (elms.hasNext()) {
        elm = elms.next();
        if (!(elm instanceof BemElement) || (elm instanceof BemElement && ((BemElement) elm).isActive())) {
          OMElement elmElement = fac.createOMElement("Element", omNs);
          if (elm instanceof FrameElement) {
            String auxShape = elm.getShape().getClass().getSimpleName();
            elmElement.addAttribute("class", "" + elm.getClass().getSimpleName() + "." + auxShape, null);
          } else {
            String auxShape = elm.getShape().getClass().getSimpleName();
            String auxElm = elm.getClass().getSimpleName();
            if (model instanceof GFemModel) {
              auxShape = elm.getShape().getOriginalShape().getClass().getSimpleName();
              auxElm = ((GFemElement) elm).getElm().getClass().getSimpleName();
            }
            if (model instanceof XFemModel) {
              auxShape = auxElm;
              auxElm = elm.getClass().getSuperclass().getSimpleName();
            }
            String s = elm.getClass().getSuperclass().getSimpleName() + "." + auxElm + "." + auxShape;
            if (model instanceof BemModel && ((BemElement) elm).isInternal()) {
              s = elm.getClass().getSuperclass().getSimpleName() + "." + "BemCell" + "." + auxShape;
            }
            if (model instanceof XFemModel) {
              s = elm.getClass().getSuperclass().getSuperclass().getSuperclass().getSimpleName() + "."
                  + elm.getClass().getSuperclass().getSuperclass().getSimpleName() + "." + auxElm + "." + auxShape;
            }
            elmElement.addAttribute("class", "" + s, null);
          }
          elmElement.addAttribute("label", "" + elm.getLabel(), null);
          if (elm.getInfo() != null) {
            elmElement.addAttribute("info", "" + elm.getInfo(), null);
          }
          elmElementList.addChild(elmElement);

          // Creating element "Incidence"
          OMElement elmIncidence = fac.createOMElement("Incidence", omNs);
          ListIterator<ElementNode> elementNodes;
          if (elm instanceof CompositeElement) {
            elementNodes = ((CompositeElement) elm).getParentIncidence().listIterator();
          } else if (elm instanceof BemConstantElement) {
            elementNodes = ((BemConstantElement) elm).getGeometricIncidences().listIterator();
          } else if (elm instanceof HpCloudMfreeCell) {
            elementNodes = ((HpCloudMfreeCell) elm).getParametricElm().getIncidence().listIterator();
          } else {
            elementNodes = elm.getIncidence().listIterator();
          }

          while (elementNodes.hasNext()) {
            ElementNode en = elementNodes.next();
            elmIncidence.addChild(fac.createOMText(String.valueOf(en.getNode().getLabel())));
            if (elementNodes.hasNext()) {
              elmIncidence.addChild(fac.createOMText(" "));
            }
            elmElement.addChild(elmIncidence);
          }

          // Creating element "Geometric incidence"
          // if (elm instanceof BemConstantElement) {
          //
          // OMElement elmGeometricIncidence =
          // fac.createOMElement("GeometricIncidence",
          // omNs);
          // ListIterator<ElementNode> elementGeometricNodes =
          // ((BemConstantElement) elm).getGeometricIncidences().listIterator();
          //
          // while (elementGeometricNodes.hasNext()) {
          // ElementNode en = elementGeometricNodes.next();
          // elmGeometricIncidence.addChild(fac.createOMText(String.valueOf(en.getNode().getLabel())));
          // if (elementGeometricNodes.hasNext()) {
          // elmGeometricIncidence.addChild(fac.createOMText(" "));
          // }
          // elmElement.addChild(elmGeometricIncidence);
          // }
          //
          // }

          // Creating element "Voronoi Vertices"
          if (model instanceof MfreeModel && ((MfreeModel) model).getVoronoiPostProcessor()) {
            OMElement elmVoronoiVertices = fac.createOMElement("VoronoiVertices", omNs);
            ListIterator<IPoint3d> cellVertices;
            cellVertices = ((NodalIntegrationCell) elm).getListOfBoundariesVertices().listIterator();
            int j = 0;
            while (cellVertices.hasNext()) {
              OMElement elmVoronoiVertice = fac.createOMElement("VoronoiVertice", omNs);
              ++j;
              elmVoronoiVertice.addAttribute("label", elm.getLabel() + "_" + String.valueOf(j), null);
              IPoint3d vertice = cellVertices.next();
              OMElement verticesCoords = fac.createOMElement("VCoord", omNs);
              fmt.applyPattern("###0.000000");
              verticesCoords.addChild(fac.createOMText(String.valueOf(fmt.format(vertice.getX()))));
              verticesCoords.addChild(fac.createOMText(" "));
              verticesCoords.addChild(fac.createOMText(String.valueOf(fmt.format(vertice.getY()))));
              verticesCoords.addChild(fac.createOMText(" "));
              verticesCoords.addChild(fac.createOMText(String.valueOf(fmt.format(vertice.getZ()))));
              elmVoronoiVertice.addChild(verticesCoords);

              if (cellVertices.hasNext()) {
                elmVoronoiVertices.addChild(fac.createOMText(" "));
              }
              elmVoronoiVertices.addChild(elmVoronoiVertice);
            }
            elmElement.addChild(elmVoronoiVertices);
          }

          if (!(model.getIntegrationScheme().equals(Model.SCNI))) {
            // Creatin element "MyProblemDrive"
            if (elm instanceof CompositeElement) {
              OMElement elmElementAnalysisModel = fac.createOMElement("ProblemDriver", omNs);
              elmElementAnalysisModel
                  .addChild(fac.createOMText(((CompositeElement) elm).getMyProblemDriver().getClass().getSimpleName()));
              elmElement.addChild(elmElementAnalysisModel);
            }
          }

          // Creating element "AnalysisModel"
          OMElement elmElementAnalysisModel = fac.createOMElement("AnalysisModel", omNs);
          if (elm instanceof CompositeElement) {
            elmElementAnalysisModel.addChild(fac.createOMText(elm.getAnalysisModel().getLabel()));
          } else {
            elmElementAnalysisModel.addChild(fac.createOMText(elm.getAnalysisModel().getClass().getSimpleName()));
          }
          elmElement.addChild(elmElementAnalysisModel);

          if (!(model.getIntegrationScheme().equals(Model.SCNI))) {
            // Creating DOM element "Angle"
            if (elm.getAnalysisModel() instanceof ContactPointPlane) {
              double io = ((Bar) elm).getOrientation();
              OMElement angle = fac.createOMElement("Angle", omNs);
              angle.addChild(fac.createOMText(String.valueOf(io)));
              elmElement.addChild(angle);
            }

            // Creating DOM element "IntegrationOrder"
            if (elm instanceof ParametricElement) {
              int[] io = ((ParametricElement) elm).getIntegrationOrder();
              if (io[0] != 0) {
                OMElement elmIntegOrder = fac.createOMElement("IntegrationOrder", omNs);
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
              OMElement elmElementConstitutiveModel = fac.createOMElement("ConstitutiveModel", omNs);
              elmElementConstitutiveModel.addChild(fac.createOMText(elm.getConstitutiveModel().getLabel()));
              elmElement.addChild(elmElementConstitutiveModel);
            }
          }

          OMElement elmInternalValues = fac.createOMElement("ElementInternalValues", omNs);

          // Creating elements "IntVarLabels" associated with AnalysisModel
          OMElement elmIntVarLabels = fac.createOMElement("IntVarLabels", omNs);
          String[] labels;

          if (elm instanceof CompositeElement) {
            labels = ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                .getInternalVariablesLabels();
            for (int i = 0; i < ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                .getNumberOfInternalVariables(); i++) {
              elmIntVarLabels.addChild(fac.createOMText(labels[i]));
              if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
                elmIntVarLabels.addChild(fac.createOMText(" "));
              }
            }
          } else {
            labels = elm.getAnalysisModel().getInternalVariablesLabels();
            for (int i = 0; i < elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
              elmIntVarLabels.addChild(fac.createOMText(labels[i]));
              if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
                elmIntVarLabels.addChild(fac.createOMText(" "));
              }
            }
          }

          elmInternalValues.addChild(elmIntVarLabels);

          // Creating elements "DualIntVarLabels" associated with AnalysisModel
          OMElement dualIntVarLabels = fac.createOMElement("DualIntVarLabels", omNs);
          if (elm instanceof CompositeElement) {

            String[] labels2 = ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                .getDualInternalVariablesLabels();
            for (int i = 0; i < ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                .getNumberOfDualInternalVariables(); i++) {
              dualIntVarLabels.addChild(fac.createOMText(labels2[i]));
              if (i != ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                  .getNumberOfDualInternalVariables() - 1) {
                dualIntVarLabels.addChild(fac.createOMText(" "));
              }
            }

          } else {
            String[] labels2 = elm.getAnalysisModel().getDualInternalVariablesLabels();
            for (int i = 0; i < elm.getAnalysisModel().getNumberOfDualInternalVariables(); i++) {
              dualIntVarLabels.addChild(fac.createOMText(labels2[i]));
              if (i != elm.getAnalysisModel().getNumberOfDualInternalVariables() - 1) {
                dualIntVarLabels.addChild(fac.createOMText(" "));
              }
            }
          }
          elmInternalValues.addChild(dualIntVarLabels);

          // - Pegar, em cada T3, a degenera��o de cada um de seus 3 n�s
          // - Persistir esssa degenera��o com seus valores inernos
          // - retirar a persist�ncia dos valores internos para os n�s,
          // retirar do arquivo XSD tamb�m
          //

          if (!(this.model.getIntegrationScheme().equals(Model.SCNI))) {
            // Creating elements "ConstitutiveVariablesLabels"
            if (!(elm.getDegenerations().get(0).getRepresentation() == null) && elm.getDegenerations().get(0)
                .getRepresentation().getConstitutiveVariables().containsKey(Degeneration.CONSTITUTIVE_VARIABLES)) {
              OMElement constVarLabels = fac.createOMElement("ConstitutiveVariablesLabels", omNs);
              String[] cvLabels = elm.getConstitutiveModel().getConstitutiveVariablesLabels();
              for (int i = 0; i < cvLabels.length; i++) {
                constVarLabels.addChild(fac.createOMText(cvLabels[i]));
                if (i != cvLabels.length - 1) {
                  constVarLabels.addChild(fac.createOMText(" "));
                }
              }
              elmInternalValues.addChild(constVarLabels);
            }
          }

          elmElement.addChild(elmInternalValues);

          if (!(this.model.getIntegrationScheme().equals(Model.SCNI))) {
            // Creating elements "DamageVarLabels"
            if (!(elm.getDegenerations().get(0).getRepresentation() == null) && elm.getDegenerations().get(0)
                .getRepresentation().getConstitutiveVariables().containsKey(Degeneration.DAMAGE_VALUES)) {
              OMElement damageVarLabels = fac.createOMElement("DamageVarLabels", omNs);
              int size = ((IVector) elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables()
                  .get(Degeneration.DAMAGE_VALUES)).getSize();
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

            // ***ELEMENTS' DEGENERATIONS TREE***
            // Creating element "ElmDegenerations"
            OMElement elmElmDegenerations = fac.createOMElement("ElmDegenerations", omNs);
            if (isRandomParticleModel || model instanceof RandomDegenerationModel) {
              // If MesostructureModel it's possible to have different dgn
              // inside an element - HM
              ListIterator<Degeneration> elmDgnIter = elm.getDegenerations().listIterator();
              while (elmDgnIter.hasNext()) {
                String dgnOrigLabel = elmDgnIter.next().getOriginalLabel().concat(" ");
                elmElmDegenerations.addChild(fac.createOMText(dgnOrigLabel));
                elmElement.addChild(elmElmDegenerations);
              }
            } else {
              elmElmDegenerations.addChild(fac.createOMText(elm.getDegenerations().get(0).getOriginalLabel()));
              elmElement.addChild(elmElmDegenerations);
            }

            if (!(solution instanceof ModalVibration)) {
              if (!(model instanceof BemModel)) {
                if (elm.getDegenerations().size() != 0) {

                  // Creating element "ElmDegenerationList"
                  OMElement elmElmDegenerationList = fac.createOMElement("ElmDegenerationList", omNs);
                  elmElement.addChild(elmElmDegenerationList);

                  // Creating DOM elements "ElmDegeneration"
                  ListIterator<Degeneration> elemDgns2;
                  if (elm instanceof XfemElement) {
                    List<Degeneration> dgns2D;
                    if (((XfemElement) elm).wasUpdated()) {
                      dgns2D = new ArrayList<Degeneration>();
                      List<Degeneration> dgs = ((XfemElement) elm).getDegenerations();
                      int lastPosition = ((XfemElement) elm).getDegenerations().size() - 1;
                      for (int i = 0; i < lastPosition - 1; i++) {
                        dgns2D.add(dgs.get(i));
                      }
                    } else {
                      dgns2D = ((XfemElement) elm).getDegenerations();
                    }
                    elemDgns2 = dgns2D.listIterator();
                  } else {
                    elemDgns2 = elm.getDegenerations().listIterator();
                  }
                  while (elemDgns2.hasNext()) {

                    dg = elemDgns2.next();

                    if (!(dg instanceof PrescribedDegeneration)) {
                      OMElement elmElmDegeneration = fac.createOMElement("ElmDegeneration", omNs);
                      elmElmDegeneration.addAttribute("label", "" + dg.getLabel(), null);

                      elmElmDegenerationList.addChild(elmElmDegeneration);

                      // Creating elements "IPCoord"
                      OMElement elmIpCoord = fac.createOMElement("IPCoord", omNs);
                      fmt.applyPattern("0.000E00");
                      IVector ipCoords = elm
                          .getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
                      for (int i = 0; i < ipCoords.getSize(); i++) {
                        elmIpCoord.addChild(fac.createOMText(String.valueOf(fmt.format(ipCoords.getElement(i)))));
                        if (i != ipCoords.getSize() - 1) {
                          elmIpCoord.addChild(fac.createOMText(" "));
                        }
                      }
                      elmElmDegeneration.addChild(elmIpCoord);

                      // Creating elements "GeneralizedStrains"
                      OMElement elmSectionStrain = fac
                          .createOMElement(this.getModel().getProblemDriver().getInternalVariableLabel(), omNs);
                      fmt.applyPattern("0.000000000E00");
                      IVector intvar = (IVector) dg.getRepresentation().getConstitutiveVariables()
                          .get(Degeneration.IVAR);
                      if (elm instanceof CompositeElement) {
                        for (int i = 0; i < ((CompositeReinforcedConcrete) (elm.getAnalysisModel()))
                            .getParentAnalysisModel().getNumberOfInternalVariables(); i++) {
                          elmSectionStrain.addChild(fac.createOMText(String.valueOf(fmt.format(intvar.getElement(i)))));
                          if (i != ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                              .getNumberOfInternalVariables() - 1) {
                            elmSectionStrain.addChild(fac.createOMText(" "));
                          }
                        }
                      } else {
                        for (int i = 0; i < elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
                          elmSectionStrain.addChild(fac.createOMText(String.valueOf(fmt.format(intvar.getElement(i)))));
                          if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
                            elmSectionStrain.addChild(fac.createOMText(" "));
                          }
                        }
                      }
                      elmElmDegeneration.addChild(elmSectionStrain);

                      // Creating elements "GeneralizedStresses"
                      OMElement elmSectionStress = fac
                          .createOMElement(this.getModel().getProblemDriver().getInternalDualVariableLabel(), omNs);
                      fmt.applyPattern("0.000000000E00");
                      IVector dualintvar = (IVector) dg.getRepresentation().getConstitutiveVariables()
                          .get(Degeneration.DIVAR);
                      if (elm instanceof CompositeElement) {
                        for (int i = 0; i < ((CompositeReinforcedConcrete) (elm.getAnalysisModel()))
                            .getParentAnalysisModel().getNumberOfDualInternalVariables(); i++) {
                          elmSectionStress
                              .addChild(fac.createOMText(String.valueOf(fmt.format(dualintvar.getElement(i)))));
                          if (i != ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                              .getNumberOfDualInternalVariables() - 1) {
                            elmSectionStress.addChild(fac.createOMText(" "));
                          }
                        }
                      } else {
                        for (int i = 0; i < elm.getAnalysisModel().getNumberOfDualInternalVariables(); i++) {
                          elmSectionStress
                              .addChild(fac.createOMText(String.valueOf(fmt.format(dualintvar.getElement(i)))));
                          if (i != elm.getAnalysisModel().getNumberOfDualInternalVariables() - 1) {
                            elmSectionStress.addChild(fac.createOMText(" "));
                          }
                        }
                      }
                      elmElmDegeneration.addChild(elmSectionStress);

                      // Creating elements "MPIntVarLabels"
                      OMElement elmMpIntVarLabels = fac.createOMElement("MPIntVarLabels", omNs);
                      String[] labels3 = dg.getMaterialPoint(0).getContinuousPointModel().getInternalVariablesLabels();
                      for (int i = 0; i < dg.getMaterialPoint(0).getContinuousPointModel()
                          .getNumberOfInternalVariables(); i++) {
                        elmMpIntVarLabels.addChild(fac.createOMText((labels3[i] + " ")));
                        if (i != dg.getMaterialPoint(0).getContinuousPointModel().getNumberOfInternalVariables() - 1) {
                          elmMpIntVarLabels.addChild(fac.createOMText(" "));
                        }
                      }
                      elmElmDegeneration.addChild(elmMpIntVarLabels);

                      // Creating elements "MPDualIntVarLabels"
                      OMElement mpDualIntVarLabels = fac.createOMElement("MPDualIntVarLabels", omNs);
                      String[] labels4 = dg.getMaterialPoint(0).getContinuousPointModel()
                          .getDualInternalVariablesLabels();
                      for (int i = 0; i < dg.getMaterialPoint(0).getContinuousPointModel()
                          .getNumberOfDualInternalVariables(); i++) {
                        mpDualIntVarLabels.addChild(fac.createOMText((labels4[i] + " ")));
                      }
                      elmElmDegeneration.addChild(mpDualIntVarLabels);

                      // Creating elements "SectionPoint"
                      ListIterator<MaterialPoint> pnts = dg.getMaterialPoints().listIterator();
                      while (pnts.hasNext()) {
                        elemDegenerationPoint = pnts.next();
                        OMElement elmSectionPoint = fac.createOMElement("SectionPoint", omNs);
                        elmSectionPoint.addAttribute("label", "" + elemDegenerationPoint.getLabel(), null);
                        elmElmDegeneration.addChild(elmSectionPoint);

                        // Creating elements "Strains"
                        OMElement elmPointStrain = fac.createOMElement("Strains", omNs);
                        fmt.applyPattern("0.000E00");
                        // IVector strain = (IVector)
                        // elemDegenerationPoint.getConstitutiveVariables(MicroplaneConstitutiveModelFilter.STRESS);
                        IVector strain = elm.getMpInternalVariables(dg, elemDegenerationPoint.getLabel());
                        for (int i = 0; i < elemDegenerationPoint.getContinuousPointModel()
                            .getNumberOfInternalVariables(); i++) {
                          elmPointStrain.addChild(fac.createOMText(String.valueOf(fmt.format(strain.getElement(i)))));
                          if (i != elemDegenerationPoint.getContinuousPointModel().getNumberOfInternalVariables() - 1) {
                            elmPointStrain.addChild(fac.createOMText(" "));
                          }
                        }
                        elmSectionPoint.addChild(elmPointStrain);

                        // Creating elements "Stresses"
                        OMElement elmPointStress = fac.createOMElement("Stresses", omNs);
                        fmt.applyPattern("0.000E00");
                        // IVector stress = (IVector)
                        // elemDegenerationPoint.getConstitutiveVariables(MicroplaneConstitutiveModelFilter.STRESS);
                        IVector stress = dg.getMpDualInternalVariables(elemDegenerationPoint.getLabel(), strain);
                        for (int i = 0; i < elemDegenerationPoint.getContinuousPointModel()
                            .getNumberOfDualInternalVariables(); i++) {
                          elmPointStress.addChild(fac.createOMText(String.valueOf(fmt.format(stress.getElement(i)))));
                          if (i != elemDegenerationPoint.getContinuousPointModel().getNumberOfDualInternalVariables()
                              - 1) {
                            elmPointStress.addChild(fac.createOMText(" "));
                          }
                        }
                        elmSectionPoint.addChild(elmPointStress);
                      }

                    } else {
                      if (!(model instanceof MfreeModel)) {
                        OMElement elmElmDegeneration = fac.createOMElement("ElmDegeneration", omNs);
                        elmElmDegeneration.addAttribute("label", "" + dg.getLabel(), null);

                        // Creating elements "IPCoord"
                        OMElement elmIpCoord = fac.createOMElement("IPCoord", omNs);
                        fmt.applyPattern("0.000E00");
                        IVector ipCoords = elm
                            .getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
                        for (int i = 0; i < ipCoords.getSize(); i++) {
                          elmIpCoord.addChild(fac.createOMText(String.valueOf(fmt.format(ipCoords.getElement(i)))));
                          if (i != ipCoords.getSize() - 1) {
                            elmIpCoord.addChild(fac.createOMText(" "));
                          }
                        }
                        elmElmDegeneration.addChild(elmIpCoord);

                        elmElmDegenerationList.addChild(elmElmDegeneration);

                        // Creating elements
                        // "GeneralizedStrains"
                        OMElement elmSectionStrain = fac
                            .createOMElement(this.getModel().getProblemDriver().getInternalVariableLabel(), omNs);
                        fmt.applyPattern("0.000E00");
                        IVector intvar = elm.getPointInternalVariables(dg);

                        if (elm instanceof CompositeElement) {
                          for (int i = 0; i < ((CompositeReinforcedConcrete) (elm.getAnalysisModel()))
                              .getParentAnalysisModel().getNumberOfInternalVariables(); i++) {
                            elmSectionStrain
                                .addChild(fac.createOMText(String.valueOf(fmt.format(intvar.getElement(i)))));
                            if (i != ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                                .getNumberOfInternalVariables() - 1) {
                              elmSectionStrain.addChild(fac.createOMText(" "));
                            }
                          }
                        } else {
                          for (int i = 0; i < elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
                            elmSectionStrain
                                .addChild(fac.createOMText(String.valueOf(fmt.format(intvar.getElement(i)))));
                            if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
                              elmSectionStrain.addChild(fac.createOMText(" "));
                            }
                          }
                        }

                        elmElmDegeneration.addChild(elmSectionStrain);

                        // Creating elements
                        // "GeneralizedStresses"
                        OMElement elmSectionStress = fac
                            .createOMElement(this.getModel().getProblemDriver().getInternalDualVariableLabel(), omNs);
                        fmt.applyPattern("0.000E00");
                        IVector dualIntVar = dg.mountDualInternalVariableVector(intvar);
                        if (elm instanceof CompositeElement) {

                          for (int i = 0; i < ((CompositeReinforcedConcrete) (elm.getAnalysisModel()))
                              .getParentAnalysisModel().getNumberOfDualInternalVariables(); i++) {
                            elmSectionStress
                                .addChild(fac.createOMText(String.valueOf(fmt.format(dualIntVar.getElement(i)))));
                            if (i != ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                                .getNumberOfDualInternalVariables() - 1) {
                              elmSectionStress.addChild(fac.createOMText(" "));
                            }
                          }

                        } else {
                          for (int i = 0; i < elm.getAnalysisModel().getNumberOfDualInternalVariables(); i++) {
                            elmSectionStress
                                .addChild(fac.createOMText(String.valueOf(fmt.format(dualIntVar.getElement(i)))));
                            if (i != elm.getAnalysisModel().getNumberOfDualInternalVariables() - 1) {
                              elmSectionStress.addChild(fac.createOMText(" "));
                            }
                          }
                        }
                        elmElmDegeneration.addChild(elmSectionStress);

                      } else { // end if not mesh free model ?
                        // if ((Boolean)
                        // dg.getMeshFreeValues().get(Degeneration.SHOULD_PERSIST))
                        // {
                        OMElement elmElmDegeneration = fac.createOMElement("ElmDegeneration", omNs);
                        elmElmDegeneration.addAttribute("label", "" + dg.getLabel(), null);

                        // Creating elements "IPCoord"
                        OMElement elmIpCoord = fac.createOMElement("IPCoord", omNs);
                        fmt.applyPattern("0.000000000E00"); // rps
                        IVector ipCoords;
                        if (this.getModel().getIntegrationScheme().equals(Model.SCNI)) {
                          ipCoords = elm.getIncidence().get(0).toVector();
                        } else {
                          ipCoords = elm.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
                        }
                        for (int i = 0; i < ipCoords.getSize(); i++) {
                          elmIpCoord.addChild(fac.createOMText(String.valueOf(fmt.format(ipCoords.getElement(i)))));
                          if (i != ipCoords.getSize() - 1) {
                            elmIpCoord.addChild(fac.createOMText(" "));
                          }
                        }
                        elmElmDegeneration.addChild(elmIpCoord);

                        elmElmDegenerationList.addChild(elmElmDegeneration);
                        // Creating elements
                        // "GeneralizedStrains"
                        OMElement elmSectionStrain = fac
                            .createOMElement(this.getModel().getProblemDriver().getInternalVariableLabel(), omNs);
                        fmt.applyPattern("0.000000000E00"); // rps
                        IVector intvar = elm.getPointInternalVariables(dg);
                        if (elm instanceof CompositeElement) {
                          for (int i = 0; i < ((CompositeReinforcedConcrete) (elm.getAnalysisModel()))
                              .getParentAnalysisModel().getNumberOfInternalVariables(); i++) {
                            elmSectionStrain
                                .addChild(fac.createOMText(String.valueOf(fmt.format(intvar.getElement(i)))));
                            if (i != ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                                .getNumberOfInternalVariables() - 1) {
                              elmSectionStrain.addChild(fac.createOMText(" "));
                            }
                          }

                        } else {
                          for (int i = 0; i < elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
                            elmSectionStrain
                                .addChild(fac.createOMText(String.valueOf(fmt.format(intvar.getElement(i)))));
                            if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
                              elmSectionStrain.addChild(fac.createOMText(" "));
                            }
                          }

                        }
                        elmElmDegeneration.addChild(elmSectionStrain);

                        // Creating elements
                        // "GeneralizedStresses"
                        OMElement elmSectionStress = fac
                            .createOMElement(this.getModel().getProblemDriver().getInternalDualVariableLabel(), omNs);
                        fmt.applyPattern("0.000000000E00"); // rps
                        IVector dualintvar = dg.mountDualInternalVariableVector(intvar);
                        if (elm instanceof CompositeElement) {
                          for (int i = 0; i < ((CompositeReinforcedConcrete) (elm.getAnalysisModel()))
                              .getParentAnalysisModel().getNumberOfDualInternalVariables(); i++) {
                            elmSectionStress
                                .addChild(fac.createOMText(String.valueOf(fmt.format(dualintvar.getElement(i)))));
                            if (i != ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                                .getNumberOfDualInternalVariables() - 1) {
                              elmSectionStress.addChild(fac.createOMText(" "));
                            }
                          }
                        } else {
                          for (int i = 0; i < elm.getAnalysisModel().getNumberOfDualInternalVariables(); i++) {
                            elmSectionStress
                                .addChild(fac.createOMText(String.valueOf(fmt.format(dualintvar.getElement(i)))));
                            if (i != elm.getAnalysisModel().getNumberOfDualInternalVariables() - 1) {
                              elmSectionStress.addChild(fac.createOMText(" "));
                            }
                          }
                        }
                        elmElmDegeneration.addChild(elmSectionStress);
                        // } // end if should persist
                      } // end if model not instance meshfree
                    }
                  } // End of creating elements "Degeneration"
                } // End of creating elements "DegenerationList"
              }
            }

            // Creating element "ElementNodeValues"
            OMElement elmNodeValues = fac.createOMElement("ElementNodeValues", omNs);

            // Computing elements internal variables, dual internal variables
            // and the nodes naturals coords.
            IMatrix intVar = null;
            IMatrix intDualVar = null;
            IMatrix intDamageVar = null;
            IMatrix constVar = null;

            // if (model instanceof BemModel && (elm instanceof
            // BemConstantElement)) {
            //
            // int contV = 0;
            //
            // IMatrix intVarCEVertices = null;
            // IMatrix intDualVarCEVertices = null;
            // IMatrix intDamageVarCEVertices = null;
            // IMatrix constVarCEVertices = null;
            //
            // intVarCEVertices = ((BemConstantElement)
            // elm).getVerticesPointInternalVariables();
            // intDualVarCEVertices = ((BemConstantElement)
            // elm).getVerticesPointDualInternalVariables();
            //
            // if
            // (elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey(Degeneration.DAMAGE_VALUES))
            // {
            // int nRows = ((IVector)
            // elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().get(Degeneration.DAMAGE_VALUES)).getSize();
            // int nCols = ((BemConstantElement)
            // elm).getGeometricIncidences().size();
            // intDamageVarCEVertices = ((BemConstantElement)
            // elm).getExtrapolatedVerticesValues(Degeneration.DAMAGE_VALUES,
            // nRows, nCols, true, 1.0, 0.0);
            // }
            //
            // if
            // (elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey(Degeneration.CONSTITUTIVE_VARIABLES))
            // {
            // int nRows =
            // elm.getConstitutiveModel().getConstitutiveVariablesLabels().length;
            // int nCols = ((BemConstantElement)
            // elm).getGeometricIncidences().size();
            // constVarCEVertices = ((BemConstantElement)
            // elm).getExtrapolatedVerticesValues(Degeneration.CONSTITUTIVE_VARIABLES,
            // nRows, nCols, false, 0.0, 0.0);
            // }
            //
            // Iterator<ElementNode> verticesIter = ((BemConstantElement)
            // elm).getGeometricIncidences().iterator();
            //
            // while (verticesIter.hasNext()) {
            // ElementNode en = verticesIter.next();
            // if (!(elm instanceof FrameElement) || !(shape instanceof Q8QP1)
            // || !(shape instanceof Q8QP2) || !(shape instanceof T6QP)) {
            // existsElementNodeValues = true;
            // OMElement elmNode = fac.createOMElement("ElmNode",
            // omNs);
            // elmNode.addAttribute("label", "" + en.getLabel(), null);
            //
            // // Creating elements "NodalGeneralizedStrains" for Constant BEM
            // elements vertices
            // OMElement elmNodalStrain = fac.createOMElement("Nodal" +
            // this.getModel().getProblemDriver().getInternalVariableLabel(),
            // omNs);
            // fmt.applyPattern("0.000000000E00"); // rps
            //
            // if (intVarCEVertices != null) {
            // IVector var = intVarCEVertices.getColumn(contV);
            // for (int i = 0; i <
            // elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
            // elmNodalStrain.addChild(fac.createOMText(String.valueOf(fmt.format(var.getElement(i)))));
            // if (i != elm.getAnalysisModel().getNumberOfInternalVariables() -
            // 1) {
            // elmNodalStrain.addChild(fac.createOMText(" "));
            // }
            // }
            // elmNode.addChild(elmNodalStrain);
            // }
            //
            // if (intDualVarCEVertices != null) {
            // // Creating elements "NodalGeneralizedStress" for Constant BEM
            // elements vertices
            // OMElement elmNodalStress = fac.createOMElement("Nodal" +
            // this.getModel().getProblemDriver().getInternalDualVariableLabel(),
            // omNs);
            // fmt.applyPattern("0.000000000E00"); // rps
            // IVector dvar = intDualVarCEVertices.getColumn(contV);
            // for (int i = 0; i <
            // elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
            // elmNodalStress.addChild(fac.createOMText(String.valueOf(fmt.format(dvar.getElement(i)))));
            // if (i != elm.getAnalysisModel().getNumberOfInternalVariables() -
            // 1) {
            // elmNodalStress.addChild(fac.createOMText(" "));
            // }
            // }
            // elmNode.addChild(elmNodalStress);
            //
            // }
            //
            // // Creating elements "NodalGeneralizedDam" for Constant BEM
            // elements vertices
            // if (!(elm.getDegenerations().get(0).getRepresentation() == null)
            // &&
            // elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey(Degeneration.DAMAGE_VALUES))
            // {
            // if (intDamageVarCEVertices != null) {
            // OMElement elmNodalDam = fac.createOMElement("Nodal" + "Damage",
            // omNs);
            // fmt.applyPattern("0.000000000E00"); // rps
            // IVector damVar = intDamageVarCEVertices.getColumn(contV);
            // int size = ((IVector)
            // elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().get(Degeneration.DAMAGE_VALUES)).getSize();
            // for (int i = 0; i < size; i++) {
            // elmNodalDam.addChild(fac.createOMText(String.valueOf(fmt.format(damVar.getElement(i)))));
            // if (i != size - 1) {
            // elmNodalDam.addChild(fac.createOMText(" "));
            // }
            // }
            // elmNode.addChild(elmNodalDam);
            // }
            // }
            //
            // // Creating elements "Constitutive variables" for Constant BEM
            // elements vertices
            // if (!(elm.getDegenerations().get(0).getRepresentation() == null)
            // &&
            // elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey(Degeneration.CONSTITUTIVE_VARIABLES))
            // {
            // OMElement elmNodalConstVar =
            // fac.createOMElement("NodalConstitutiveVariables",
            // omNs);
            // fmt.applyPattern("0.000000000E00");
            // IVector cVar = constVarCEVertices.getColumn(contV);
            // for (int i = 0; i < cVar.getSize(); i++) {
            // elmNodalConstVar.addChild(fac.createOMText(String.valueOf(fmt.format(cVar.getElement(i)))));
            // if (i !=
            // elm.getConstitutiveModel().getConstitutiveVariablesLabels().length
            // - 1) {
            // elmNodalConstVar.addChild(fac.createOMText(" "));
            // }
            // }
            // elmNode.addChild(elmNodalConstVar);
            // }
            // elmNodeValues.addChild(elmNode);
            // contV++;
            // }
            // }
            // }

            if (this.getSolution() instanceof StaticEquilibriumPath
                && !(elm.getAnalysisModel() instanceof FrameElmAnalysis)) {
              // if (model instanceof GFemModel || model instanceof MfreeModel
              // || model instanceof BemModel) {
              if (model instanceof MfreeModel) {
                intVar = elm.getNodalPointInternalVariables();
                intDualVar = elm.getNodalPointDualInternalVariables();
              } else if (model instanceof BemModel && !(elm instanceof BemConstantElement)) {
                intVar = elm.getNodalPointInternalVariables();
                intDualVar = elm.getNodalPointDualInternalVariables();
              } else if (model instanceof BemModel && (elm instanceof BemConstantElement)) {
                intVar = ((BemConstantElement) elm).getVerticesPointInternalVariables();
                intDualVar = ((BemConstantElement) elm).getVerticesPointDualInternalVariables();
              } else {
                int nRows;
                if (elm instanceof CompositeElement) {
                  nRows = ((CompositeAnalysisModel) elm.getAnalysisModel()).getParentAnalysisModel()
                      .getNumberOfInternalVariables();
                } else {
                  nRows = elm.getAnalysisModel().getNumberOfInternalVariables();
                }
                int nCols = elm.getDegenerations().size();
                intVar = elm.getExtrapolatedValues(Degeneration.IVAR, nRows, nCols, false, 0.0, 0.0);
                intDualVar = elm.getExtrapolatedValues(Degeneration.DIVAR, nRows, nCols, false, 0.0, 0.0);
              }
              if (elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables()
                  .containsKey(Degeneration.DAMAGE_VALUES)) {
                int nRows = ((IVector) elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables()
                    .get(Degeneration.DAMAGE_VALUES)).getSize();
                if (model instanceof BemModel && (elm instanceof BemConstantElement)) {
                  int nCols = ((BemConstantElement) elm).getGeometricIncidences().size();
                  intDamageVar = ((BemConstantElement) elm).getExtrapolatedVerticesValues(Degeneration.DAMAGE_VALUES,
                      nRows, nCols, true, 1.0, 0.0);
                } else {
                  int nCols = elm.getDegenerations().size();
                  intDamageVar = elm.getExtrapolatedValues(Degeneration.DAMAGE_VALUES, nRows, nCols, true, 1.0, 0.0);
                }
              }

              if (elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables()
                  .containsKey(Degeneration.CONSTITUTIVE_VARIABLES)) {
                int nRows = elm.getConstitutiveModel().getConstitutiveVariablesLabels().length;
                if (model instanceof BemModel && (elm instanceof BemConstantElement)) {
                  int nCols = ((BemConstantElement) elm).getGeometricIncidences().size();
                  constVar = ((BemConstantElement) elm).getExtrapolatedVerticesValues(
                      Degeneration.CONSTITUTIVE_VARIABLES, nRows, nCols, false, 0.0, 0.0);
                } else {
                  int nCols = elm.getDegenerations().size();
                  constVar = elm.getExtrapolatedValues(Degeneration.CONSTITUTIVE_VARIABLES, nRows, nCols, false, 0.0,
                      0.0);
                }
              }
            } else if (this.getSolution() instanceof GlobalLocal) {
              intVar = elm.getNodalPointInternalVariables();
              intDualVar = elm.getNodalPointDualInternalVariables();
            } else {
              if (this.getModel() instanceof GFemModel) {
                // intVar = elm.getNodalPointInternalVariables();
                // intDualVar = elm.getNodalPointDualInternalVariables();
                int nRows = elm.getAnalysisModel().getNumberOfInternalVariables();
                int nCols = elm.getDegenerations().size();
                intVar = elm.getExtrapolatedValues(Degeneration.IVAR, nRows, nCols, false, 0.0, 0.0);
                intDualVar = elm.getExtrapolatedValues(Degeneration.DIVAR, nRows, nCols, false, 0.0, 0.0);
              } else {
                intVar = elm.getNodalPointInternalVariables();
                intDualVar = elm.getNodalPointDualInternalVariables();
              }
            }
            boolean existsElementNodeValues = false;
            Shape shape = elm.getShape();

            int cont = 0;

            Iterator<ElementNode> enIter;

            if (elm instanceof CompositeElement) {
              enIter = ((CompositeElement) elm).getParentIncidence().iterator();
            } else if (model instanceof BemModel && (elm instanceof BemConstantElement)) {
              enIter = ((BemConstantElement) elm).getGeometricIncidences().iterator();
            } else if (elm instanceof HpCloudMfreeCell) {
              enIter = ((HpCloudMfreeCell) elm).getParametricElm().getIncidence().iterator();
            } else {
              enIter = elm.getIncidence().iterator();
            }

            while (enIter.hasNext()) {
              ElementNode en = enIter.next();
              if (!(elm instanceof FrameElement) || !(shape instanceof Q8QP1) || !(shape instanceof Q8QP2)
                  || !(shape instanceof T6Qp)) {
                existsElementNodeValues = true;
                OMElement elmNode = fac.createOMElement("ElmNode", omNs);
                elmNode.addAttribute("label", "" + en.getLabel(), null);

                // Creating elements "NodalGeneralizedStrains"
                OMElement elmNodalStrain = fac
                    .createOMElement("Nodal" + this.getModel().getProblemDriver().getInternalVariableLabel(), omNs);
                fmt.applyPattern("0.000000000E00"); // rps

                if (intVar != null) {
                  IVector var = intVar.getColumn(cont);
                  if (elm instanceof CompositeElement) {
                    for (int i = 0; i < ((CompositeReinforcedConcrete) (elm.getAnalysisModel()))
                        .getParentAnalysisModel().getNumberOfInternalVariables(); i++) {
                      elmNodalStrain.addChild(fac.createOMText(String.valueOf(fmt.format(var.getElement(i)))));
                      if (i != ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                          .getNumberOfInternalVariables() - 1) {
                        elmNodalStrain.addChild(fac.createOMText(" "));
                      }
                    }
                  } else {
                    for (int i = 0; i < elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
                      elmNodalStrain.addChild(fac.createOMText(String.valueOf(fmt.format(var.getElement(i)))));
                      if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
                        elmNodalStrain.addChild(fac.createOMText(" "));
                      }
                    }
                  }
                  elmNode.addChild(elmNodalStrain);

                }

                if (intDualVar != null) {
                  // Creating elements "NodalGeneralizedStress"
                  OMElement elmNodalStress = fac.createOMElement(
                      "Nodal" + this.getModel().getProblemDriver().getInternalDualVariableLabel(), omNs);
                  fmt.applyPattern("0.000000000E00"); // rps
                  IVector dvar = intDualVar.getColumn(cont);
                  if (elm instanceof CompositeElement) {
                    for (int i = 0; i < ((CompositeReinforcedConcrete) (elm.getAnalysisModel()))
                        .getParentAnalysisModel().getNumberOfInternalVariables(); i++) {
                      elmNodalStress.addChild(fac.createOMText(String.valueOf(fmt.format(dvar.getElement(i)))));
                      if (i != ((CompositeReinforcedConcrete) (elm.getAnalysisModel())).getParentAnalysisModel()
                          .getNumberOfInternalVariables() - 1) {
                        elmNodalStress.addChild(fac.createOMText(" "));
                      }
                    }
                  } else {
                    for (int i = 0; i < elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
                      elmNodalStress.addChild(fac.createOMText(String.valueOf(fmt.format(dvar.getElement(i)))));
                      if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
                        elmNodalStress.addChild(fac.createOMText(" "));
                      }
                    }
                  }
                  elmNode.addChild(elmNodalStress);

                }

                // Creating elements "NodalGeneralizedDam"
                if (!(elm.getDegenerations().get(0).getRepresentation() == null) && elm.getDegenerations().get(0)
                    .getRepresentation().getConstitutiveVariables().containsKey(Degeneration.DAMAGE_VALUES)) {
                  if (intDamageVar != null) {
                    OMElement elmNodalDam = fac.createOMElement("Nodal" + "Damage", omNs);
                    fmt.applyPattern("0.000000000E00"); // rps
                    IVector damVar = intDamageVar.getColumn(cont);
                    int size = ((IVector) elm.getDegenerations().get(0).getRepresentation().getConstitutiveVariables()
                        .get(Degeneration.DAMAGE_VALUES)).getSize();
                    for (int i = 0; i < size; i++) {
                      elmNodalDam.addChild(fac.createOMText(String.valueOf(fmt.format(damVar.getElement(i)))));
                      if (i != size - 1) {
                        elmNodalDam.addChild(fac.createOMText(" "));
                      }
                    }
                    elmNode.addChild(elmNodalDam);
                  }
                }

                // Creating elements "Constitutive variables"
                if (!(elm.getDegenerations().get(0).getRepresentation() == null) && elm.getDegenerations().get(0)
                    .getRepresentation().getConstitutiveVariables().containsKey(Degeneration.CONSTITUTIVE_VARIABLES)) {
                  OMElement elmNodalConstVar = fac.createOMElement("NodalConstitutiveVariables", omNs);
                  fmt.applyPattern("0.000000000E00");
                  IVector cVar = constVar.getColumn(cont);
                  for (int i = 0; i < cVar.getSize(); i++) {
                    elmNodalConstVar.addChild(fac.createOMText(String.valueOf(fmt.format(cVar.getElement(i)))));
                    if (elm instanceof CompositeElement) {
                      if (i != elm.getConstitutiveModel().getConstitutiveVariablesLabels().length - 1) {
                        elmNodalConstVar.addChild(fac.createOMText(" "));
                      }
                    } else {

                      if (i != elm.getConstitutiveModel().getConstitutiveVariablesLabels().length - 1) {
                        elmNodalConstVar.addChild(fac.createOMText(" "));
                      }
                    }
                  }
                  elmNode.addChild(elmNodalConstVar);
                }
                elmNodeValues.addChild(elmNode);
                cont++;
              }
            }

            Iterator<ElementNode> enIter2;
            if (elm instanceof CompositeElement) {
              enIter2 = ((CompositeElement) elm).getParentIncidence().iterator();
            } else {
              enIter2 = elm.getIncidence().iterator();
            }
            while (enIter2.hasNext()) {
              ElementNode en = enIter2.next();
              if (!(elm instanceof FrameElement) || !(shape instanceof Q8QP1) || !(shape instanceof Q8QP2)
                  || !(shape instanceof T6Qp)) {
                existsElementNodeValues = true;
                // Creating element "Liberations"
                if (en.elementNodeValuesContainsKey(ElementNode.LIBERATIONS)) {
                  existsElementNodeValues = true;
                  OMElement elmLiberations = fac.createOMElement("Liberations", omNs);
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
                  OMElement elmElmPreDispl = fac.createOMElement("ElmPreDisplacements", omNs);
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
            }

            if (existsElementNodeValues) {
              elmElement.addChild(elmNodeValues);
            }

            // Creating element "LayerList"
            if (elm instanceof CompositeElement) {

              int id = 0;
              OMElement elmElementLayerList = fac.createOMElement("LayerList", omNs);
              ListIterator<Layer> layers = ((CompositeElement) elm).getLayers().listIterator();
              while (layers.hasNext()) {
                ReinforcedLayer layer = (ReinforcedLayer) layers.next();
                OMElement elmElementLayer = fac.createOMElement("Layer", omNs);
                elmElementLayer.addAttribute("class", "" + layer.getClass().getSimpleName(), null);
                elmElementLayer.addAttribute("label", "" + layer.getLabel(), null);
                if (layer.getInfo() != null) {
                  elmElementLayer.addAttribute("info", "" + layer.getInfo(), null);
                }

                // Creatin elemet "layer Shape"
                OMElement elmElementLayerShape = fac.createOMElement("Shape", omNs);
                elmElementLayerShape.addChild(fac.createOMText(layer.getShape().getClass().getSimpleName()));
                elmElementLayer.addChild(elmElementLayerShape);

                // Creatin elemet "layer Incidence"
                OMElement layerIncidence = fac.createOMElement("Incidence", omNs);
                ListIterator<ElementNode> layerNodes = layer.getIncidence().listIterator();

                while (layerNodes.hasNext()) {
                  ElementNode en = layerNodes.next();
                  layerIncidence.addChild(fac.createOMText(String.valueOf(en.getNode().getLabel())));
                  if (layerNodes.hasNext()) {
                    layerIncidence.addChild(fac.createOMText(" "));
                  }
                  elmElementLayer.addChild(layerIncidence);
                }

                // Creatin elemet "layer AnalisisModel"
                OMElement layerAnalisisModel = fac.createOMElement("AnalysisModel", omNs);
                layerAnalisisModel.addChild(fac.createOMText(layer.getAnalysisModel().getClass().getSimpleName()));
                elmElementLayer.addChild(layerAnalisisModel);

                // Creatin elemet "layer Constitutivel Model"
                OMElement layerConstitutiveModel = fac.createOMElement("ConstitutiveModel", omNs);
                layerConstitutiveModel.addChild(fac.createOMText(layer.getConstitutiveModel().getLabel()));
                elmElementLayer.addChild(layerConstitutiveModel);

                // Creatin elemet "Layer Deggenerations"

                OMElement layerDegenerations = fac.createOMElement("LayerDegenerations", omNs);
                layerDegenerations.addChild(fac.createOMText(layer.getDegenerations().get(0).getOriginalLabel()));
                elmElementLayer.addChild(layerDegenerations);

                // Creatin elemet Bond Constitutivel Model
                if (layer instanceof ReinforcedLayer) {
                  OMElement layerBondConstitutiveModel = fac.createOMElement("BondConstitutiveModel", omNs);
                  layerBondConstitutiveModel.addChild(fac.createOMText(layer.getBondConstitutiveModel().getLabel()));
                  elmElementLayer.addChild(layerBondConstitutiveModel);
                }

                // Creatin elemet Bond Analysis Model
                if (layer instanceof ReinforcedLayer) {
                  OMElement layerBondAnalysisModel = fac.createOMElement("BondAnalysisModel", omNs);
                  layerBondAnalysisModel.addChild(fac.createOMText(layer.getBondAnalysisModel().getLabel()));
                  elmElementLayer.addChild(layerBondAnalysisModel);
                }

                // Creatin elemet Bond Analysis Model
                if (layer instanceof ReinforcedLayer) {
                  OMElement layerBondDegenerations = fac.createOMElement("BondDegenerations", omNs);
                  layerBondDegenerations
                      .addChild(fac.createOMText(layer.getBondDegenerations().get(0).getOriginalLabel()));
                  elmElementLayer.addChild(layerBondDegenerations);
                }

                OMElement layerInternalValues = fac.createOMElement("LayerInternalValues", omNs);

                // Creating elements "IntVarLabels" associated with
                // AnalysisModel
                OMElement elmLayerIntVarLabels = fac.createOMElement("IntVarLabels", omNs);
                elmLayerIntVarLabels.addChild(fac.createOMText("Reinforced_Strain "));
                elmLayerIntVarLabels.addChild(fac.createOMText("Reinforced_Slip"));
                layerInternalValues.addChild(elmLayerIntVarLabels);

                // Creating elements "IntVarLabels" associated with
                // AnalysisModel
                OMElement elmLayerDualIntVarLabels = fac.createOMElement("DualIntVarLabels", omNs);

                elmLayerDualIntVarLabels.addChild(fac.createOMText("Reinforced_Stress "));
                elmLayerDualIntVarLabels.addChild(fac.createOMText("Bond_Stress"));
                layerInternalValues.addChild(elmLayerDualIntVarLabels);

                elmNodeValues = fac.createOMElement("ElementLayerNodeValues", omNs);
                // Computing elements internal variables, dual internal
                // variables and the nodes
                // naturals coords.

                enIter = layer.getIncidence().iterator();
                cont = 0;
                IMatrix intDualVarL = ((ReinforcedElement) elm).getNodalPointDualInternalVariablesOfLayer(id);
                IMatrix intDualVarB = ((ReinforcedElement) elm).getNodalPointDualInternalVariablesOfBond(id);
                IMatrix intVarL = ((ReinforcedElement) elm).getNodalPointInternalVariablesOfLayer(id);
                IMatrix intVarB = ((ReinforcedElement) elm).getNodalPointInternalVariablesOfBond(id);

                while (enIter.hasNext()) {

                  ElementNode en = enIter.next();

                  OMElement elmNode = fac.createOMElement("ElmLayerNode", omNs);
                  elmNode.addAttribute("label", "" + en.getLabel(), null);

                  // Creating elements "NodalDeformation"
                  OMElement elmNodalStrains = fac.createOMElement("Nodal" + "Strains", omNs);
                  fmt.applyPattern("0.000000000E00"); // rps
                  elmNodalStrains.addChild(fac.createOMText(String.valueOf(fmt.format(intVarL.getElement(0, cont)))));
                  elmNodalStrains.addChild(fac.createOMText(" "));
                  elmNodalStrains.addChild(fac.createOMText(String.valueOf(fmt.format(intVarB.getElement(0, cont)))));
                  elmNode.addChild(elmNodalStrains);

                  // Creating elements "NodalGeneralizedStress"
                  OMElement elmNodalStress = fac.createOMElement("Nodal" + "Stress", omNs);
                  fmt.applyPattern("0.000000000E00"); // rps
                  elmNodalStress
                      .addChild(fac.createOMText(String.valueOf(fmt.format(intDualVarL.getElement(0, cont)))));
                  elmNodalStress.addChild(fac.createOMText(" "));
                  elmNodalStress
                      .addChild(fac.createOMText(String.valueOf(fmt.format(intDualVarB.getElement(0, cont)))));

                  elmNode.addChild(elmNodalStress);

                  elmNodeValues.addChild(elmNode);
                  cont++;

                }

                // Creating element "ElmLayersDegenerationList"
                OMElement elmElmDegenerationList = fac.createOMElement("ElmLayerDegenerationList", omNs);
                Iterator<Degeneration> layerDeg = layer.getDegenerations().listIterator();

                Iterator<Degeneration> bondDeg = layer.getBondDegenerations().listIterator();
                while (layerDeg.hasNext()) {
                  Degeneration lDg = layerDeg.next();
                  final Degeneration bDg = bondDeg.next();

                  OMElement elmElmDegeneration = fac.createOMElement("layerDegeneration", omNs);
                  elmElmDegeneration.addAttribute("label", "" + lDg.getLabel(), null);
                  elmElmDegenerationList.addChild(elmElmDegeneration);

                  // Creating elements "IPCoord"
                  OMElement elmIpCoord = fac.createOMElement("IPCoord", omNs);
                  fmt.applyPattern("0.000E00");
                  IVector ipCoords = layer
                      .getCartesianPointCoords(lDg.getRepresentation().getNaturalcoords().toDouble());
                  for (int i = 0; i < ipCoords.getSize(); i++) {
                    elmIpCoord.addChild(fac.createOMText(String.valueOf(fmt.format(ipCoords.getElement(i)))));
                    if (i != ipCoords.getSize() - 1) {
                      elmIpCoord.addChild(fac.createOMText(" "));
                    }
                  }
                  elmElmDegeneration.addChild(elmIpCoord);

                  // Creating elements "GeneralizedStrains"
                  OMElement elmSectionStrain = fac.createOMElement("LayerStrains", omNs);
                  fmt.applyPattern("0.000000000E00");
                  IVector layerIntvar = ((ReinforcedElement) elm).getPointInternalVariablesOfLayer(lDg, id);
                  IVector bondIntvar = ((ReinforcedElement) elm).getPointInternalVariablesOfBond(bDg, id);
                  elmSectionStrain.addChild(fac.createOMText(String.valueOf(fmt.format(layerIntvar.getElement(0)))));
                  elmSectionStrain.addChild(fac.createOMText(" "));
                  elmSectionStrain.addChild(fac.createOMText(String.valueOf(bondIntvar.getElement(0))));
                  elmElmDegeneration.addChild(elmSectionStrain);

                  OMElement elmSectionStress = fac.createOMElement("LayerStresses", omNs);
                  IVector layerDualIntvar = ((ReinforcedElement) elm).getPointDualInternalVariablesOfLayer(lDg, id);
                  IVector bondDualIntvar = ((ReinforcedElement) elm).getPointDualInternalVariablesOfBond(bDg, id);
                  elmSectionStress
                      .addChild(fac.createOMText(String.valueOf(fmt.format(layerDualIntvar.getElement(0)))));
                  elmSectionStress.addChild(fac.createOMText(" "));
                  elmSectionStress.addChild(fac.createOMText(String.valueOf(fmt.format(bondDualIntvar.getElement(0)))));

                  elmElmDegeneration.addChild(elmSectionStress);

                }
                id++;

                elmElementLayer.addChild(layerInternalValues);
                elmElementLayer.addChild(elmNodeValues);
                elmElementLayer.addChild(elmElmDegenerationList);
                elmElementLayerList.addChild(elmElementLayer);
              }
              elmElement.addChild(elmElementLayerList);
            }

          } else {

            // Creating element "ElementNodeValues"
            OMElement elmNodeValues = fac.createOMElement("ElementNodeValues", omNs);

            // Computing elements internal variables, dual internal variables
            // and the nodes naturals coords.
            IMatrix intVar = new IMatrix(elm.getAnalysisModel().getNumberOfInternalVariables(), 3);
            IMatrix intDualVar = new IMatrix(elm.getAnalysisModel().getNumberOfDualInternalVariables(), 3);

            for (int i = 0; i < elm.getIncidence().size(); ++i) {
              IMatrix intVarAux = ((MfreeNode) elm.getIncidence().get(i).getNode()).getNodalIntegrationCell()
                  .getNodalPointInternalVariables();
              IMatrix intDualVarAux = ((MfreeNode) elm.getIncidence().get(i).getNode()).getNodalIntegrationCell()
                  .getNodalPointDualInternalVariables();
              intVar.add(intVarAux, 0, i);
              intDualVar.add(intDualVarAux, 0, i);
            }

            Shape shape = elm.getShape();
            boolean existsElementNodeValues = false;
            int cont = 0;

            Iterator<ElementNode> enIter;

            enIter = elm.getIncidence().iterator();

            while (enIter.hasNext()) {
              ElementNode en = enIter.next();
              if (!(elm instanceof FrameElement) || !(shape instanceof Q8QP1) || !(shape instanceof Q8QP2)
                  || !(shape instanceof T6Qp)) {
                existsElementNodeValues = true;
                OMElement elmNode = fac.createOMElement("ElmNode", omNs);
                elmNode.addAttribute("label", "" + en.getLabel(), null);

                // Creating elements "NodalGeneralizedStrains"
                OMElement elmNodalStrain = fac
                    .createOMElement("Nodal" + this.getModel().getProblemDriver().getInternalVariableLabel(), omNs);
                fmt.applyPattern("0.000000000E00"); // rps

                if (intVar != null) {
                  IVector var = intVar.getColumn(cont);
                  for (int i = 0; i < elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
                    elmNodalStrain.addChild(fac.createOMText(String.valueOf(fmt.format(var.getElement(i)))));
                    if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
                      elmNodalStrain.addChild(fac.createOMText(" "));
                    }
                  }

                  elmNode.addChild(elmNodalStrain);
                }

                if (intDualVar != null) {
                  // Creating elements "NodalGeneralizedStress"
                  OMElement elmNodalStress = fac.createOMElement(
                      "Nodal" + this.getModel().getProblemDriver().getInternalDualVariableLabel(), omNs);
                  fmt.applyPattern("0.000000000E00"); // rps
                  IVector dvar = intDualVar.getColumn(cont);
                  for (int i = 0; i < elm.getAnalysisModel().getNumberOfInternalVariables(); i++) {
                    elmNodalStress.addChild(fac.createOMText(String.valueOf(fmt.format(dvar.getElement(i)))));
                    if (i != elm.getAnalysisModel().getNumberOfInternalVariables() - 1) {
                      elmNodalStress.addChild(fac.createOMText(" "));
                    }
                  }

                  elmNode.addChild(elmNodalStress);

                }

                // Creating elements "Constitutive variables"

                elmNodeValues.addChild(elmNode);
                cont++;
              }
            }

            if (existsElementNodeValues) {
              elmElement.addChild(elmNodeValues);
            }

          }
          if (elm instanceof XfemElement) {
            if (((XfemElement) elm).wasUpdated()) {
              // Creating element "ElementCrackPropagation"
              fmt.applyPattern("0.000000000E00");

              // Computing CrackFirstPoint
              OMElement elmCrackFirstPoint = fac.createOMElement("CrackFirstPoint", omNs);
              IPoint3d crackFirstPoint = ((XfemElement) elm).getMyCrackFirstPoint();
              elmCrackFirstPoint.addChild(fac.createOMText(String.valueOf(fmt.format(crackFirstPoint.getX()))));
              elmCrackFirstPoint.addChild(fac.createOMText(" "));
              elmCrackFirstPoint.addChild(fac.createOMText(String.valueOf(fmt.format(crackFirstPoint.getY()))));
              elmCrackFirstPoint.addChild(fac.createOMText(" "));
              elmCrackFirstPoint.addChild(fac.createOMText(String.valueOf(fmt.format(crackFirstPoint.getZ()))));
              OMElement elmCrackPropagationValues = fac.createOMElement("ElementCrackPropagation", omNs);
              elmCrackPropagationValues.addChild(elmCrackFirstPoint);

              // Computing CrackSecondPoint
              OMElement elmCrackSecondPoint = fac.createOMElement("CrackSecondPoint", omNs);
              IPoint3d crackSecondPoint = ((XfemElement) elm).getMyCrackSecondPoint();
              elmCrackSecondPoint.addChild(fac.createOMText(String.valueOf(fmt.format(crackSecondPoint.getX()))));
              elmCrackSecondPoint.addChild(fac.createOMText(" "));
              elmCrackSecondPoint.addChild(fac.createOMText(String.valueOf(fmt.format(crackSecondPoint.getY()))));
              elmCrackSecondPoint.addChild(fac.createOMText(" "));
              elmCrackSecondPoint.addChild(fac.createOMText(String.valueOf(fmt.format(crackSecondPoint.getZ()))));
              elmCrackPropagationValues.addChild(elmCrackSecondPoint);

              elmElement.addChild(elmCrackPropagationValues);
            }
          }
        }
      } // End of creating elements "Element"

      docOutput = root;

    } catch (Exception e) {
      System.out.println("Error fill file from elements output data!");
    }
  }

  // END OF FILLFILEFROMMODEL

  /**
   * Serializes the root OMElement into a XML file.
   * 
   * @param resultFile The name of the output file.
   */
  public void serializeTreeIntoXmlDocument(String resultFile) {
    try {
      // setting output properties (indentation and so on...)
      XMLOutputFactory factory = new StaxUtilsXMLOutputFactory(XMLOutputFactory.newInstance());
      factory.setProperty(StaxUtilsXMLOutputFactory.INDENTING, Boolean.TRUE);

      // creating a factory
      OMFactory fac = OMAbstractFactory.getOMFactory();

      // creating a new documentelement
      OMDocument doc = fac.createOMDocument();

      // filling the document (xml header)
      doc.setXMLVersion("1.0");
      // doc.setCharsetEncoding("UTF-8");
      doc.setOMDocumentElement(docOutput);

      // preparing to write the file
      OutputStream os = new FileOutputStream(resultFile);
      XMLStreamWriter writer = factory.createXMLStreamWriter(os);

      // serialize the xml
      doc.serializeAndConsume(writer);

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
   * @param o   observable
   * @param arg object
   */
  public void update(Observable o, Object arg) {
    // HM - test
    if (arg instanceof OutputEvent) {
      OutputEvent evt = (OutputEvent) arg;
      model = (Model) evt.getValue(OutputEvent.CURRENT_MODEL);
      solution = (Solution) evt.getValue(OutputEvent.CURRENT_SOLUTION);
    }
    this.init();
    if (path.equals("")) {
      File newdir0 = new File("RESULTS");
      if (newdir0.mkdir()) {
        // TODO
      }
      File newdir = new File(newdir0.getAbsolutePath() + File.separator + model.getLabel());
      if (newdir.mkdir()) {
        // TODO
      }

      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");

      this.fillFileFromModelOutputData();

      if (solution instanceof StaticEquilibriumPath) {
        this.serializeTreeIntoXmlDocument(newdir.getAbsolutePath() + File.separator + model.getLabel() + "-STEP-"
            + fmt.format(((StaticEquilibriumPath) solution).getStep().getLabel()) + ".xml");
      } else if (solution instanceof DynamicEquilibriumPath) {
        this.serializeTreeIntoXmlDocument(newdir.getAbsolutePath() + File.separator + model.getLabel() + "-STEP-"
            + fmt.format(((DynamicEquilibriumPath) solution).getCurrentStep()) + ".xml");
      } else if (solution instanceof SteadyState) {
        this.serializeTreeIntoXmlDocument(newdir.getAbsolutePath() + File.separator + model.getLabel()
            + "-LOAD_COMBINATION-" + fmt.format((q + 1)) + ".xml");
        q++;
      } else if (solution instanceof ModalVibration) {
        this.serializeTreeIntoXmlDocument(newdir.getAbsolutePath() + File.separator + model.getLabel() + "-MODE-"
            + fmt.format(((ModalVibration) solution).getCurrentMode()) + ".xml");
      } else if (solution instanceof GlobalLocal) {
        this.serializeTreeIntoXmlDocument(newdir.getAbsolutePath() + File.separator + model.getLabel()
            + "-LOAD_COMBINATION-" + fmt.format((q + 1)) + ".xml");
      }
    } else {

      File newdirPath = new File(path);
      if (newdirPath.mkdir()) {
        // TODO
      }
      File newdir0 = new File(newdirPath.getAbsolutePath() + File.separator + "RESULTS");
      if (newdir0.mkdir()) {
        // TODO
      }
      File newdir1;
      if (subPath != null) {
        newdir1 = new File(newdir0.getAbsolutePath() + File.separator + subPath);
      } else {
        newdir1 = new File(newdir0.getAbsolutePath() + File.separator);
      }
      if (newdir1.mkdir()) {
        // TODO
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
        // TODO
      }
      this.fillFileFromModelOutputData();
      if (solution instanceof StaticEquilibriumPath) {
        if (((StaticEquilibriumPath) solution).getStep().getLabel() == cont) {
          fmt = new DecimalFormat();
          fmt.applyPattern("000");
          this.serializeTreeIntoXmlDocument(newdir2.getAbsolutePath() + File.separator + fileName + "-STEP-"
              + fmt.format(((StaticEquilibriumPath) solution).getStep().getLabel()) + ".xml");
          cont += printSteps;
        }
      } else if (solution instanceof DynamicEquilibriumPath) {
        fmt = new DecimalFormat();
        fmt.applyPattern("000");
        this.serializeTreeIntoXmlDocument(newdir2.getAbsolutePath() + File.separator + fileName + "-STEP-"
            + fmt.format(((DynamicEquilibriumPath) solution).getCurrentStep()) + ".xml");
      } else if (solution instanceof SteadyState || solution instanceof BemSteadyState) {
        this.serializeTreeIntoXmlDocument(newdir2.getAbsolutePath() + File.separator + fileName + "-LOAD_COMBINATION-"
            + fmt.format((q + 1)) + ".xml");
        q++;
      } else if (solution instanceof ModalVibration) {
        fmt = new DecimalFormat();
        fmt.applyPattern("000");
        this.serializeTreeIntoXmlDocument(newdir2.getAbsolutePath() + File.separator + fileName + "-MODE-"
            + fmt.format(((ModalVibration) solution).getCurrentMode()) + ".xml");
      } else if (solution instanceof GlobalLocal) {
        this.serializeTreeIntoXmlDocument(newdir2.getAbsolutePath() + File.separator + fileName + "-LOAD_COMBINATION-"
            + fmt.format((q + 1)) + ".xml");
        fileName += "-GlobalEnriched";
      }
      this.setChanged();
      this.notifyObservers();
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
      String validationMsg = ValidateSaxStream.validateXml("file:///" + filename);
      if (validationMsg.startsWith("Not validated!")) {
        Exception e = new Exception(validationMsg);
        IConsole.println("Error reading Xml File: method readXmlFile(String filename)");
        IConsole.println("Exception:\n" + e.getMessage());
        IConsole.setShow(true);
        IConsole.getConsole().setVisible(true);
      }
      parser = XMLInputFactory.newInstance().createXMLStreamReader(new FileInputStream(filename));

      // create the builder
      OMXMLParserWrapper builder = OMXMLBuilderFactory.createStAXOMBuilder(parser);
      // todo: discover how to use schema with this parser
      // load a W3C XML Schema Schema schema = schemaFac.newSchema(new
      // File("myschema.xsd"));

      // create the document element to send to the webservice (read from
      // the file)!
      OMElement elem = builder.getDocumentElement();
      // docElement=builder.getDocument();
      return elem;
    } catch (Exception e) {
      IConsole.println("Error reading Xml File: method readXmlFile(String filename)");
      IConsole.println("Exception:\n" + e.getLocalizedMessage());
      IConsole.setShow(true);
      IConsole.getConsole().setVisible(true);
      throw new Exception(e.getLocalizedMessage());
    }
  } // end of readXmlFile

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
   * Returns the path.
   * 
   * @return the path
   */
  public String getPath() {
    return path;
  }

  /**
   * Sets the path.
   * 
   * @param path the path to set
   */
  public void setPath(String path) {
    this.path = path;
  }

  /**
   * Returns the fileName.
   * 
   * @return the fileName
   */
  public String getFileName() {
    return fileName;
  }

  /**
   * Sets the fileName.
   * 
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
    PersistenceAsXml.printSteps = printSteps;
  }

  /**
   * Returns the data.
   * 
   * @return the data
   */
  public static HashMap<String, HalfEdgeDataStructure> getData() {
    return crossSectionData;
  }

  /**
   * Sets the data.
   * 
   * @param data the data to set
   */
  public static void setData(HashMap<String, HalfEdgeDataStructure> data) {
    PersistenceAsXml.crossSectionData = data;
  }

  /**
   * Returns the subPath.
   * 
   * @return the subPath
   */
  public String getSubPath() {
    return subPath;
  }

  /**
   * Sets the subPath.
   * 
   * @param subPath the subPath to set
   */
  public void setSubPath(String subPath) {
    this.subPath = subPath;
  }

  /**
   * This id is used to identify global-local solution data.
   * 
   * @return the id of this persistence.
   */
  public String getId() {
    return id;
  }

  /**
   * Sets Id.
   * 
   * @param id the id to be set
   */
  public void setId(String id) {
    this.id = id;
  }

  /**
   * Returns the model data manager.
   * 
   * @return The data manager.
   */
  public ModelDataManager getDataManager() {
    return dataManager;
  }

  /**
   * Sets the data manager.
   * 
   * @param dm A data manager.
   */
  public void setDataManager(ModelDataManager dm) {
    this.dataManager = dm;
  }

  public String getDiscontinuityType() {
    return DiscontinuityType;
  }

  public void setDiscontinuityType(String discontinuityType) {
    DiscontinuityType = discontinuityType;
  }

  // Inicio Karla Doutorado

  /**
   * This method fill the Iga Control Points list.
   * 
   * @param fileName the with data.
   * @throws Exception The exception.
   */
  @SuppressWarnings("unchecked")
  public void fillIgaControlPointsListFromFile(String fileName) throws Exception {
    IgaControlPoint node;
    IPoint3d coord;

    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      String text;

      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      OMElement xmlElement;

      // ***TAGS FOR NODES DATA INPUT***
      // Read "<NodeList ...>"
      OMElement nodeListElement = modelElement.getFirstChildWithName(new QName(ns, "ControlPointList"));
      if (!(nodeListElement == null)) {
        Iterator<Node> nodeListIter = nodeListElement.getChildElements();
        while (nodeListIter.hasNext()) {
          OMElement isNode = (OMElement) nodeListIter.next();
          // read each node
          if (!(isNode == null) && (isNode.getLocalName().trim().equals("ControlPoint"))) {
            node = new IgaControlPoint();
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
            Iterator<OMElement> nodeValuesIter = isNode.getChildElements();
            while (nodeValuesIter.hasNext()) {
              OMElement nodeValuesElement = nodeValuesIter.next();
              // read each NodeValues
              if (!(nodeValuesElement == null)
                  && (nodeValuesElement.getLocalName().trim().equals("ControlPointValues"))) {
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

                // Read "<MasterDOFs ...>"
                /*
                 * String for the assignment of master-slave relation between degrees of
                 * freedom. The number of input values is the same of the restraints. A false
                 * value means that no master-slave relation exists for the considered DOF.
                 * Otherwise, the name of the master node related to this one must be informed.
                 * Ex: <MasterDOFs>false 3</MasterDOFs> indicates that the first dof has no
                 * master-slave relation, while the second dof is related to the same of the
                 * node "3". Works only for linear and omogeneous relations, with no multiple
                 * slave relations.
                 */
                // TODO eventually generalize the approach
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "MasterDOFs"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  StringPointValues spv = new StringPointValues();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  int cont = stk.countTokens();
                  String tokenValue;
                  for (int i = 0; i < cont; i++) {
                    tokenValue = stk.nextToken();
                    spv.addPointValue(tokenValue);
                  }
                  node.setNodeValues(Node.MASTER_SLAVE_DOF, spv);
                } // end of Read "<MasterDOFs ...>"

                // Read "<Stiffness ...>"
                xmlElement = nodeValuesElement
                    .getFirstChildWithName(new QName(ns, this.getModel().getProblemDriver().getCoefficientCLabel()));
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
                xmlElement = nodeValuesElement
                    .getFirstChildWithName(new QName(ns, this.getModel().getProblemDriver().getCoefficientALabel()));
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
                xmlElement = nodeValuesElement
                    .getFirstChildWithName(new QName(ns, this.getModel().getProblemDriver().getCoefficientBLabel()));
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
                xmlElement = nodeValuesElement.getFirstChildWithName(
                    new QName(ns, "Pre" + this.getModel().getProblemDriver().getStateVariableLabel()));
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
                xmlElement = nodeValuesElement.getFirstChildWithName(
                    new QName(ns, "Pre" + this.getModel().getProblemDriver().getDerivedStateVariableLabel()));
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

                // Karla doutorado inicio

                // Read "<Weight ...>"
                xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Weight"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  node.setControlPointWeight(Double.parseDouble(text));
                } // end of Read "<Weight ...>"

                // Karla doutorado final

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
                // enrichment for H-p cloud method
                if (model instanceof HpCloudModel) {
                  // Read "<EnrichmentType ...>"
                  xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "EnrichmentType"));
                  if (!(xmlElement == null)) {
                    text = xmlElement.getText().trim();
                    ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
                    StringTokenizer stk = new StringTokenizer(text, " ");
                    int cont = stk.countTokens();
                    for (int i = 0; i < cont; i++) {
                      enrich.add(((HpCloudModel) model).getEnrichmentType(stk.nextToken()));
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
              List<XfemElement> elementsThatIBelongTo = new ArrayList<XfemElement>();
              List<EnrichmentItem> enrichmentItemListOfNode = new ArrayList<EnrichmentItem>();
              xfemNodeValues.put(XfemElementNode.ELEMENTS_THAT_I_BELONG_TO, elementsThatIBelongTo);
              xfemNodeValues.put(XfemElementNode.ENRICHMENT_ITEM_LIST_OF_NODE, enrichmentItemListOfNode);
              xfemNodeValues.put(XfemElementNode.IS_ENRICHED, new Boolean(false));
              xfemNodeValues.put(XfemElementNode.IS_UPDATED, new Boolean(false));
              xfemNodeValues.put(XfemElementNode.POSITION, new Integer(2));
              xfemNodeValues.put(XfemElementNode.IS_ENRICHABLE, new Boolean(false));
              node.setNodeValues(XfemElementNode.XFEM_NODE_VALUES, xfemNodeValues);
            }

            model.add(node);
            // ((IgaModel) model).add(node);
          } // end of each node
        } // end of node list
      }
    } catch (Exception e) {
      System.out.println("Error fill node list");
    }
  }

  public void fillRefinedModel() {

    PRefinamentB ref = new PRefinamentB();
    HRefinament2D refX = new HRefinament2D();
    HRefinament2D refY = new HRefinament2D();

    for (int round = 1; round <= 3; round++) {

      if (round == 1) {

        int t = ((IgaModel) model).getpRefinament();
        int p = ((IgaModel) model).getPoly();
        ArrayList<Node> controlPointListOld = ((IgaModel) model).getNodesList();

        IMatrix pW = new IMatrix(controlPointListOld.size(), 2);
        IVector weights = new IVector(controlPointListOld.size());

        for (int i = 0; i < controlPointListOld.size(); i++) {

          Node nodeAux = controlPointListOld.get(i);

          pW.setElement(i, 0, nodeAux.getX());
          pW.setElement(i, 1, nodeAux.getY());
          weights.setElement(i, ((IgaControlPoint) nodeAux).getControlPointWeight());

        }

        ref.setpW(pW);
        ref.setWeights(weights);
        ref.setU(((IgaModel) model).getKnotVectorX());
        ref.setT(t);
        ref.setP(p);

        ref.makePRefinamentB2D();

        // System.out.println(ref.getqW());
        // System.out.println(ref.getuH());
        // System.out.println(ref.getWeightsNew());

      }
      if (round == 2) {

        int p = ((IgaModel) model).getPoly() + ((IgaModel) model).getpRefinament();
        int dir = 1;
        int dimension = 2;

        int end = ((IgaModel) model).getKnotsToBeInsertedX().getSize();

        for (int i = 0; i < end; i++) {
          if (i == 0) {
            IMatrix pW = new IMatrix(ref.getqW().getNumRow(), 2);
            pW.set(ref.getqW());

            IVector weights = new IVector(ref.getWeightsNew().getSize());
            weights.set(ref.getWeightsNew());

            IVector knotVectorOldX = new IVector(ref.getuH().getSize());
            knotVectorOldX.set(ref.getuH());

            IVector knotVectorOldY = new IVector(ref.getuH().getSize());
            knotVectorOldY.set(ref.getuH());

            double knotIns = ((IgaModel) model).getKnotsToBeInsertedX().getElement(i);

            refX.setDir(dir);
            refX.setDimension(dimension);
            refX.setPoly(p);
            refX.setCoordinates(pW);
            refX.setWeights(weights);
            refX.setKnotIns(knotIns);
            refX.setKnotVectorOldXi(knotVectorOldX);
            refX.setKnotVectorOldEta(knotVectorOldY);

            refX.makeHRefinament2D();
          } else {
            IMatrix pW = new IMatrix(refX.getControlPointsNew().getNumRow(), 2);
            pW.set(refX.getControlPointsNew());

            IVector weights = new IVector(refX.getWeightsNew().getSize());
            weights.set(refX.getWeightsNew());

            IVector knotVectorOldX = new IVector(refX.getKnotVectorNewXi().getSize());
            knotVectorOldX.set(refX.getKnotVectorNewXi());

            IVector knotVectorOldY = new IVector(refX.getKnotVectorNewEta().getSize());
            knotVectorOldY.set(refX.getKnotVectorNewEta());

            double knotIns = ((IgaModel) model).getKnotsToBeInsertedX().getElement(i);

            refX.setDir(dir);
            refX.setDimension(dimension);
            refX.setPoly(p);
            refX.setCoordinates(pW);
            refX.setWeights(weights);
            refX.setKnotIns(knotIns);
            refX.setKnotVectorOldXi(knotVectorOldX);
            refX.setKnotVectorOldEta(knotVectorOldY);

            refX.makeHRefinament2D();
          }
        }

      }

      if (round == 3) {

        int p = ((IgaModel) model).getPoly() + ((IgaModel) model).getpRefinament();
        int dir = 2;
        int dimension = 2;

        int end = ((IgaModel) model).getKnotsToBeInsertedY().getSize();

        for (int i = 0; i < end; i++) {
          if (i == 0) {
            IMatrix pW = new IMatrix(refX.getControlPointsNew().getNumRow(), 2);
            pW.set(refX.getControlPointsNew());

            IVector weights = new IVector(refX.getWeightsNew().getSize());
            weights.set(refX.getWeightsNew());

            IVector knotVectorOldX = new IVector(refX.getKnotVectorNewXi().getSize());
            knotVectorOldX.set(refX.getKnotVectorNewXi());

            IVector knotVectorOldY = new IVector(refX.getKnotVectorNewEta().getSize());
            knotVectorOldY.set(refX.getKnotVectorNewEta());

            double knotIns = ((IgaModel) model).getKnotsToBeInsertedY().getElement(i);

            refY.setDir(dir);
            refY.setDimension(dimension);
            refY.setPoly(p);
            refY.setCoordinates(pW);
            refY.setWeights(weights);
            refY.setKnotIns(knotIns);
            refY.setKnotVectorOldXi(knotVectorOldX);
            refY.setKnotVectorOldEta(knotVectorOldY);

            refY.makeHRefinament2D();
          } else {
            IMatrix pW = new IMatrix(refY.getControlPointsNew().getNumRow(), 2);
            pW.set(refY.getControlPointsNew());

            IVector weights = new IVector(refY.getWeightsNew().getSize());
            weights.set(refY.getWeightsNew());

            IVector knotVectorOldX = new IVector(refY.getKnotVectorNewXi().getSize());
            knotVectorOldX.set(refY.getKnotVectorNewXi());

            IVector knotVectorOldY = new IVector(refY.getKnotVectorNewEta().getSize());
            knotVectorOldY.set(refY.getKnotVectorNewEta());

            double knotIns = ((IgaModel) model).getKnotsToBeInsertedY().getElement(i);

            refY.setDir(dir);
            refY.setDimension(dimension);
            refY.setPoly(p);
            refY.setCoordinates(pW);
            refY.setWeights(weights);
            refY.setKnotIns(knotIns);
            refY.setKnotVectorOldXi(knotVectorOldX);
            refY.setKnotVectorOldEta(knotVectorOldY);

            refY.makeHRefinament2D();
          }
        }

        System.out.println(refY.getControlPointsNew());
        System.out.println(refY.getWeightsNew());
        System.out.println(refY.getKnotVectorNewXi());
        System.out.println(refY.getKnotVectorNewEta());
      }

    }
    System.out.println("break");
    model.getNodesList().clear();

    IMatrix qW = refY.getControlPointsNew();
    IVector weightsNew = refY.getWeightsNew();

    for (int i = 0; i < qW.getNumRow(); i++) {
      IgaControlPoint aux = new IgaControlPoint();

      IPoint3d coord = new IPoint3d();
      coord.setX(qW.getElement(i, 0));
      coord.setY(qW.getElement(i, 1));
      coord.setZ(0);
      aux.setPoint(coord);

      aux.setControlPointWeight(weightsNew.getElement(i));

      int label = 1 + i;
      aux.setLabel(Integer.toString(label));

      StringPointValues spv = new StringPointValues();
      spv.addPointValue("Dx");
      spv.addPointValue("Dy");
      aux.setNodeValues(Node.DOF_LABELS, spv);

      BooleanPointValues bpv = new BooleanPointValues();
      bpv.addPointValue(false);
      bpv.addPointValue(false);
      aux.setNodeValues(Node.RESTRAINTS, bpv);

      model.add(aux);
    }

    int poly = ((IgaModel) model).getPoly() + ((IgaModel) model).getpRefinament();

    ((IgaModel) model).setKnotVectorX(refY.getKnotVectorNewXi());
    ((IgaModel) model).setKnotVectorY(refY.getKnotVectorNewEta());
    ((IgaModel) model).setPoly(poly);

    ((IgaModel) model).getExtractionOperatorBivariate();

  }

  public void fillIgaElementsListFromFile(String fileName) {

    ArrayList<Node> controlPointListOld = ((IgaModel) model).getNodesList();

    IMatrix qW = new IMatrix(controlPointListOld.size(), 2);

    for (int i = 0; i < controlPointListOld.size(); i++) {

      Node nodeAux = controlPointListOld.get(i);

      qW.setElement(i, 0, nodeAux.getX());
      qW.setElement(i, 1, nodeAux.getY());
    }
    int poly = ((IgaModel) model).getPoly();

    Mesh2D mesh = new Mesh2D();
    mesh.setControlPointsNew(qW);
    mesh.setPoly(poly);
    mesh.setKnotVectorNewXi(((IgaModel) model).getKnotVectorX());
    mesh.setKnotVectorNewEta(((IgaModel) model).getKnotVectorY());

    int numElmX = (((IgaModel) model).getKnotVectorX().getSize() - poly - 1) - 1 * poly;
    int numElmY = (((IgaModel) model).getKnotVectorX().getSize() - poly - 1) - 1 * poly;

    IMatrix elementsIncidenceNew = new IMatrix(numElmX * numElmY, (poly + 1) * (poly + 1));

    elementsIncidenceNew = mesh.mountMesh();

    Element elmOld = model.getElementsList().get(0);

    Shape shape = model.getShapesList().get(0);

    if (this.getModel() instanceof IgaModel) {
      ((IgaShape) shape).setPoly(((IgaModel) this.getModel()).getPoly());
    }

    ProblemDriver problemDriver = model.getProblemDriver();
    int[] integrationOrder = ((ParametricElement) elmOld).getIntegrationOrder();
    ConstitutiveModel constitutiveModel = elmOld.getConstitutiveModel();
    Degeneration degeneration = model.getDegenerationsList().get(0);
    AnalysisModel analysisModel = model.getAnalysisModelsList().get(0);

    String elmId = null;
    if (model instanceof IgaModel) {
      if (model instanceof XigaModel) {
        String elmIdAux = ((ParametricElement) elmOld).getParametricElm().getClass().getSimpleName();
        elmId = "ParametricElement." + elmIdAux;
      } else {
        String elmIdAux = ((ParametricElement) elmOld).getClass().getSimpleName();
        elmId = "ParametricElement." + elmIdAux;
      }
    }

    model.getElementsList().clear();

    for (int i = 0; i < elementsIncidenceNew.getNumRow(); i++) {

      Element elm;
      elm = Element.createInstance(elmId);
      /*
       * if(model instanceof IgaModel) { if(model instanceof XigaModel) { }else {
       * QuadrilateralIga elm = new QuadrilateralIga(); } }
       */

      if (this.getModel().getProblemDriver() instanceof XigaParametric) {
        Element oldElm = elm;
        elm = new XigaElement();
        elm.setParametricElm(oldElm);
      }

      elm.setAnalysisModel(analysisModel);
      elm.setConstitutiveModel(constitutiveModel);
      elm.addDegeneration(degeneration);
      elm.setProblemDriver(problemDriver);
      elm.setShape(shape);
      ((ParametricElement) elm).setIntegrationOrder(integrationOrder);

      int number = 1 + i;
      String labelElm = "E" + Integer.toString(number);
      elm.setLabel(labelElm);

      for (int k = 0; k < elementsIncidenceNew.getNumCol(); k++) {

        int value = (int) (1 + elementsIncidenceNew.getElement(i, k));
        String node = Integer.toString(value);

        elm.addNode(model.getNode(node));
      }

      if (model instanceof IgaModel) {
        if (model instanceof XigaModel) {

          ((QuadrilateralIga) ((XigaElement) elm).getParametricElm()).createWeightElementVector();

          model.add(elm);
        } else {

          ((QuadrilateralIga) elm).createWeightElementVector();
          model.add(elm);
        }
      }

    }

    ((IgaModel) model).getExtractionOperatorBivariate();

    if (model instanceof IgaModel) {

      for (int l = 0; l < model.getElementsList().size(); l++)

      {
        if (model.getElementsList().get(l) instanceof QuadrilateralIga
            || model.getElementsList().get(l).getParametricElm() instanceof QuadrilateralIga) {
          IMatrix cE = new IMatrix();
          cE = ((IgaModel) model).getcEs().get(l);

          if (model instanceof IgaModel) {
            if (model instanceof XigaModel) {

              ((QuadrilateralIga) ((IgaModel) model).getElementsList().get(l).getParametricElm()).setcE(cE);
              ((XigaElement) ((IgaModel) model).getElementsList().get(l)).fillPhysicalCoordinates();
            }
          } else
            ((QuadrilateralIga) ((IgaModel) model).getElementsList().get(l)).setcE(cE);

        }

      }
    }

  }

  public void fillIgaLoadingsNew() {

    for (int l = 0; l < model.getLoadingList().size(); l++) {
      ArrayList<Element> keys = new ArrayList<Element>();
      keys.addAll(model.getLoadingList().get(l).getElmLineLoads().keySet());

      for (int j = 0; j < keys.size(); j++) {
        ListIterator<ElementLoad> elIter = model.getLoadingList().get(l).getElmLineLoads().get(keys.get(j))
            .listIterator();

        while (elIter.hasNext()) {

          ElementLineLoadIga el = (ElementLineLoadIga) elIter.next();

          IPoint3d globalPIni = el.getPointLoadsList().get(0).getCoord();
          IPoint3d globalPFin = el.getPointLoadsList().get(1).getCoord();

          /*
           * HalfEdgeDataStructure hedsCarga = new HalfEdgeDataStructure(); Edge edge =
           * new Edge(); Vertex vStart = new Vertex(); Vertex vEnd = new Vertex();
           * vStart.setCoords(globalPIni); vEnd.setCoords(globalPFin);
           * edge.setVStart(vStart); edge.setVEnd(vEnd); hedsCarga.addEdge(edge);
           */

          for (int i = 0; i < this.getModel().getElementsList().size(); i++) {

            QuadrilateralIga elm = (QuadrilateralIga) this.getModel().getElementsList().get(i);

            ArrayList<ElementNode> controlPoints = elm.getIncidence();

            double[][] quinas = new double[4][2];

            double[] rst = new double[2];

            IMatrix cN = null;
            IMatrix cE = elm.getcE();
            IVector wE = elm.getWeightElement();

            for (int h = 0; h < 4; h++) {

              switch (h) {
              case 0:
                rst[0] = -1;
                rst[1] = -1;
                break;
              case 1:
                rst[0] = 1;
                rst[1] = -1;
                break;
              case 2:
                rst[0] = -1;
                rst[1] = 1;
                break;
              case 3:
                rst[0] = 1;
                rst[1] = 1;
                break;

              }// end Switch

              IVector shape = elm.getShape().getShapeFunction(rst, cN, cE, wE);

              double[] n1 = new double[2];

              for (int k = 0; k < shape.getSize(); k++) {
                double nx = shape.getElement(k) * controlPoints.get(k).getX() + n1[0];
                double ny = shape.getElement(k) * controlPoints.get(k).getY() + n1[1];

                n1[0] = nx;
                n1[1] = ny;

                quinas[h] = n1;

              } // end FOR
            } // end FOR

            HalfEdgeDataStructure heds = new HalfEdgeDataStructure();

            for (int h = 0; h < 4; h++) {

              Vertex vStart2 = new Vertex();
              Vertex vEnd2 = new Vertex();
              Edge edgeNew = new Edge();

              switch (h) {
              case 0:

                vStart2.setCoords(quinas[0]);

                vEnd2.setCoords(quinas[1]);

                edgeNew.setVStart(vStart2);
                edgeNew.setVEnd(vEnd2);

                heds.addEdge(edgeNew);

                break;

              case 1:

                vStart2.setCoords(quinas[2]);

                vEnd2.setCoords(quinas[3]);

                edgeNew.setVStart(vStart2);
                edgeNew.setVEnd(vEnd2);

                heds.addEdge(edgeNew);

                break;

              case 2:

                vStart2.setCoords(quinas[0]);

                vEnd2.setCoords(quinas[2]);

                edgeNew.setVStart(vStart2);
                edgeNew.setVEnd(vEnd2);

                heds.addEdge(edgeNew);

                break;

              case 3:

                vStart2.setCoords(quinas[1]);

                vEnd2.setCoords(quinas[3]);

                edgeNew.setVStart(vStart2);
                edgeNew.setVEnd(vEnd2);

                heds.addEdge(edgeNew);

                break;
              }// end Switch
            } // end FOR

            boolean isOuterEdge = false;

            for (int m = 0; m < heds.getEdgesList().size(); m++) {
              IPoint3d localPIni = heds.getEdgesList().get(m).getVerticesList().get(0).getCoords();
              IPoint3d localPFin = heds.getEdgesList().get(m).getVerticesList().get(1).getCoords();

              if (ComputationalGeometry.isPointOnStraightLine(localPIni, globalPIni, globalPFin)
                  && ComputationalGeometry.isPointOnStraightLine(localPFin, globalPIni, globalPFin)) {
                isOuterEdge = true;
                System.out.println("N: " + isOuterEdge);
                // break;
              }

              if (isOuterEdge == true) {
                double xi = localPIni.getX();
                double yi = localPIni.getY();
                double xf = localPFin.getX();
                double yf = localPFin.getY();

                IPoint3d point = new IPoint3d();
                // IPoint3d fin = new IPoint3d(xf, yf, 0);

                double rst1[] = new double[2];
                rst1[0] = xi;
                rst1[1] = yi;

                int dir = el.getDir();

                switch (dir) {
                case 1:

                  for (int inifin = 0; inifin < 2; inifin++) {

                    switch (inifin) {
                    case 1:
                      point.setX(xi);
                      point.setY(yi);
                      point.setZ(0);
                    case 2:
                      point.setX(xf);
                      point.setY(yf);
                      point.setZ(0);

                    }
                    double[] natCoordInElement = elm.getNaturalCoords(point).getCoords();

                    IVector loadFunction = (el.getShape()).getShapeFunction(natCoordInElement, null);
                    int nloads = loadFunction.getSize();

                    int ngdl = elm.getIncidence().get(0).getNumberOfDegreesOfFreedom();

                    // int ngdl =
                    // elm.getIncidence().get(0).getDofLables().getSize();
                    IVector t = new IVector(ngdl);
                    for (int count = 0; count < ngdl; count++) { // for all
                                                                 // degrees of
                                                                 // freedom
                                                                 // (DOF)
                      IVector tnodal = new IVector(nloads); // for each DOF,
                                                            // stores the
                                                            // values
                                                            // of all point
                                                            // loads
                      ListIterator<PointLoad> pfs = el.getPointLoadsList().listIterator();
                      int k = 0;
                      while (pfs.hasNext()) {
                        PointLoad pf;
                        pf = pfs.next();
                        tnodal.setElement(k, ((pf.getLoads()).getDoublePointValue(count)));
                        // for all point loads, puts in k position of tNi the
                        // values associated
                        // with DOF i
                        k++;
                      }
                      double ti = loadFunction.dot(tnodal);
                      t.setElement(count, ti);
                    }

                    isOuterEdge = false;

                    System.out.println("N: ");

                  }

                }
              }

              System.out.println("N: " + isOuterEdge);
            } // end FOR
            System.out.println("N: ");
          } // end FOR
        } // end WHILE
      } // end FOR
      System.out.println("N: ");
    } // end FOR
  }// end PUBLIC

  public void fillIgaLoadings() {

    FemLoading load = new FemLoading();
    load.setLabel(model.getLoadingList().get(0).getLabel());

    // ArrayList<FemLoading> loadListAux = new ArrayList<FemLoading>();

    for (int i = 0; i < model.getLoadingList().size(); i++) {

      // FemLoading load = new FemLoading();
      // load.setLabel(model.getLoadingList().get(i).getLabel());

      ArrayList<Element> keys = new ArrayList<Element>();
      keys.addAll(model.getLoadingList().get(i).getElmLineLoads().keySet());
      for (int j = 0; j < keys.size(); j++) {
        ListIterator<ElementLoad> elIter = model.getLoadingList().get(i).getElmLineLoads().get(keys.get(j))
            .listIterator();

        while (elIter.hasNext()) {

          ElementLineLoadIga el = (ElementLineLoadIga) elIter.next();

          for (int k = 0; k < model.getNumberOfElements(); k++) {
            Element auxElm = model.getElementsList().get(k);
            String name = "L" + Integer.toString(k);

            // FemLoading load = new FemLoading();
            // load.setLabel(name);

            load.addLineLoad(auxElm, el);

          }
        }
      }
      // loadListAux.add(load);
    }

    model.getLoadingList().clear();

    model.add(load);

    /*
     * for (int i = 0; i < loadListAux.size(); i++) { FemLoading load = new
     * FemLoading(); load = loadListAux.get(i); model.add(load); }
     */
  }

  public void fillIgaLoadingsOld() {

    HalfEdgeDataStructure heds = new HalfEdgeDataStructure();
    heds = this.getModelHalfEdgeDataStructure(model);

    for (int i = 0; i < model.getLoadingList().size(); i++) {
      ArrayList<Element> keys = new ArrayList<Element>();
      keys.addAll(model.getLoadingList().get(i).getElmLineLoads().keySet());
      for (int j = 0; j < keys.size(); j++) {
        ListIterator<ElementLoad> elIter = model.getLoadingList().get(i).getElmLineLoads().get(keys.get(j))
            .listIterator();

        while (elIter.hasNext()) {
          PRefinamentB ref = new PRefinamentB();
          HRefinament1D refX = new HRefinament1D();
          ElementLineLoadIga el = (ElementLineLoadIga) elIter.next();

          for (int round = 1; round <= 2; round++) {

            if (round == 1) {

              int numPoints = (((IgaModel) model).getPoly() - ((IgaModel) model).getpRefinament() + 1);

              IMatrix pW = new IMatrix(numPoints, 2);
              IVector loadsX = new IVector(numPoints);
              IVector loadsY = new IVector(numPoints);

              for (int k = 0; k < el.getPointLoadsList().size(); k++) {

                pW.setElement(k, 0, el.getPointLoadsList().get(k).getCoord().getX());
                pW.setElement(k, 1, el.getPointLoadsList().get(k).getCoord().getY());
                loadsX.setElement(k, el.getPointLoadsList().get(k).getLoads().getDoublePointValue(0));
                loadsY.setElement(k, el.getPointLoadsList().get(k).getLoads().getDoublePointValue(1));
              }

              int t = ((IgaModel) model).getpRefinament();
              int p = ((IgaModel) model).getPoly() - ((IgaModel) model).getpRefinament();

              int total = pW.getNumRow() + p + 1;
              IVector u = new IVector(total);
              for (int in = 0; in < total / 2; in++) {
                u.setElement(in, 0);
              }
              for (int in = total / 2; in < total; in++) {
                u.setElement(in, 1);
              }

              ref.setpW(pW);
              ref.setLoadsX(loadsX);
              ref.setLoadsY(loadsY);
              ref.setU(u);
              ref.setT(t);
              ref.setP(p);

              ref.makePRefinamentBLoad();

              System.out.println(ref.getqW());
              System.out.println(ref.getuH());
              System.out.println(ref.getLoadsXNew());
              System.out.println(ref.getLoadsYNew());

            }

            if (round == 2) {

              int p = ((IgaModel) model).getPoly();
              int dir = 1;
              int dimension = 1;

              int end = 0;

              if (dir == 1) {
                end = ((IgaModel) model).getKnotsToBeInsertedX().getSize();
              }
              if (dir == 2) {
                end = ((IgaModel) model).getKnotsToBeInsertedY().getSize();
              }

              for (int i1 = 0; i1 < end; i1++) {
                if (i1 == 0) {
                  IMatrix pW = new IMatrix(ref.getqW().getNumRow(), 2);
                  pW.set(ref.getqW());

                  IVector loadsX = new IVector(ref.getLoadsXNew().getSize());
                  loadsX.set(ref.getLoadsXNew());

                  IVector loadsY = new IVector(ref.getLoadsYNew().getSize());
                  loadsY.set(ref.getLoadsYNew());

                  IVector knotVectorOld = new IVector(ref.getuH().getSize());
                  knotVectorOld.set(ref.getuH());

                  double knotIns = 0;

                  if (dir == 1) {
                    knotIns = ((IgaModel) model).getKnotsToBeInsertedX().getElement(i1);
                  }
                  if (dir == 2) {
                    knotIns = ((IgaModel) model).getKnotsToBeInsertedY().getElement(i1);
                  }

                  refX.setPoly(p);
                  refX.setCoordinates(pW);
                  refX.setLoadsX(loadsX);
                  refX.setLoadsY(loadsY);
                  refX.setKnotIns(knotIns);
                  refX.setKnotVectorOld(knotVectorOld);

                  refX.makeHRefinament1DLoad();

                } else {
                  IMatrix pW = new IMatrix(refX.getControlPointsNew().getNumRow(), 2);
                  pW.set(refX.getControlPointsNew());

                  IVector loadsX = new IVector(refX.getLoadsXNew().getSize());
                  loadsX.set(refX.getLoadsXNew());

                  IVector loadsY = new IVector(refX.getLoadsYNew().getSize());
                  loadsY.set(refX.getLoadsYNew());

                  IVector knotVectorOld = new IVector(refX.getKnotVectorNew().getSize());
                  knotVectorOld.set(refX.getKnotVectorNew());

                  double knotIns = 0;

                  if (dir == 1) {
                    knotIns = ((IgaModel) model).getKnotsToBeInsertedX().getElement(i1);
                  }
                  if (dir == 2) {
                    knotIns = ((IgaModel) model).getKnotsToBeInsertedY().getElement(i1);
                  }

                  refX.setPoly(p);
                  refX.setCoordinates(pW);
                  refX.setLoadsX(loadsX);
                  refX.setLoadsY(loadsY);
                  refX.setKnotIns(knotIns);
                  refX.setKnotVectorOld(knotVectorOld);

                  refX.makeHRefinament1DLoad();
                }
              }

            }

          }

          Mesh1D mesh = new Mesh1D();
          mesh.setControlPointsNew(refX.getControlPointsNew());
          mesh.setPoly(refX.getPoly());
          mesh.setKnotVectorNew(refX.getKnotVectorNew());

          int numElm = (refX.getKnotVectorNew().getSize() - refX.getPoly() - 1) - 1 * refX.getPoly();

          IMatrix elementsIncidenceNew = new IMatrix(numElm, (refX.getPoly() + 1) * (refX.getPoly() + 1));

          elementsIncidenceNew = mesh.mountMesh();
          ArrayList<ElementLineLoadIga> loads = new ArrayList();

          for (int l = 0; l < elementsIncidenceNew.getNumRow(); l++) {
            ElementLineLoadIga lineLoad = new ElementLineLoadIga();
            for (int k = 0; k < elementsIncidenceNew.getNumCol(); k++) {

              int row = (int) elementsIncidenceNew.getElement(l, k);

              double x = refX.getControlPointsNew().getElement(row, 0);
              double y = refX.getControlPointsNew().getElement(row, 1);

              double valueX = refX.getLoadsXNew().getElement(row);
              double valueY = refX.getLoadsYNew().getElement(row);

              PointLoad pointLoad = new PointLoad();
              pointLoad.setCoord(x, y, 0);

              DoublePointValues dpv = new DoublePointValues();

              dpv.addPointValue(valueX);
              dpv.addPointValue(valueY);

              pointLoad.setLoad(dpv);
              lineLoad.add(pointLoad);

            }

            Node nodeStart = new Node();
            nodeStart = model.getNode(lineLoad.getPointLoadsList().get(0).getCoord().getX(),
                lineLoad.getPointLoadsList().get(0).getCoord().getY());

            Vertex vStart = new Vertex();
            vStart.setCoords(el.getPointLoadsList().get(0).getCoord());
            vStart.setId(nodeStart.getLabel());

            Node nodeEnd = new Node();
            nodeEnd = model.getNode(lineLoad.getPointLoadsList().get(1).getCoord().getX(),
                lineLoad.getPointLoadsList().get(1).getCoord().getY());

            Vertex vEnd = new Vertex();
            vEnd.setCoords(el.getPointLoadsList().get(1).getCoord());
            vEnd.setId(nodeEnd.getLabel());

            Edge edgeNew = new Edge();
            edgeNew.setVStart(vStart);
            edgeNew.setVEnd(vEnd);

            Boolean isHere = heds.verifyEdge(vStart, vEnd);

            Edge egdeOld = heds.searchEdge(edgeNew, heds.getEdgesList());

            ArrayList<Face> faceOld = heds.getFacesWithTheEdge(egdeOld);

            String id = faceOld.toString();

            System.out.println("Muita calma");

            loads.add(lineLoad);

          }

          FemLoading load = new FemLoading();
          // load.

          // model.getLoadingList().clear();

          System.out.println("End");

        }
      }
    }

    for (int i = 0; i < model.getLoadingList().size(); i++) {
      ArrayList<Element> keys = new ArrayList<Element>();
      keys.addAll(model.getLoadingList().get(i).getElmLineLoads().keySet());
      for (int j = 0; j < keys.size(); j++) {
        ListIterator<ElementLoad> elIter = model.getLoadingList().get(i).getElmLineLoads().get(keys.get(j))
            .listIterator();

        while (elIter.hasNext()) {
          ElementLineLoadIga el = (ElementLineLoadIga) elIter.next();
          int count = 0;

          for (int k = 0; k < el.getPointLoadsList().size(); k++) {

            Node nodeStart = new Node();
            nodeStart = model.getNode(el.getPointLoadsList().get(count).getCoord().getX(),
                el.getPointLoadsList().get(count).getCoord().getY());

            Vertex vStart = new Vertex();
            vStart.setCoords(el.getPointLoadsList().get(cont).getCoord());
            vStart.setId(nodeStart.getLabel());

            // heds.searchVertex(vStart, verticesList)

            Node nodeEnd = new Node();
            nodeEnd = model.getNode(el.getPointLoadsList().get(count + 1).getCoord().getX(),
                el.getPointLoadsList().get(count + 1).getCoord().getY());

            Vertex vEnd = new Vertex();
            vEnd.setCoords(el.getPointLoadsList().get(count + 1).getCoord());
            vEnd.setId(nodeEnd.getLabel());

            Edge edgeNew = new Edge();
            edgeNew.setVStart(vStart);
            edgeNew.setVEnd(vEnd);

            Boolean isHere = heds.verifyEdge(vStart, vEnd);

            Edge egdeOld = heds.searchEdge(edgeNew, heds.getEdgesList());

            ArrayList<Face> faceOld = heds.getFacesWithTheEdge(egdeOld);

            System.out.println("Muita calma");

          }

        }
      }
    }

  }

  public HalfEdgeDataStructure getModelHalfEdgeDataStructure(Model model) {
    HalfEdgeDataStructure heds = new HalfEdgeDataStructure();
    // Fill vertices list
    int numNodes = model.getNodesList().size();
    for (int i = 0; i < numNodes; i++) {
      String id = model.getNodesList().get(i).getLabel();
      double[] coordsVector = model.getNodesList().get(i).getCoords();
      IPoint3d coordsIpoint = new IPoint3d(coordsVector);
      Vertex vertex = new Vertex(id, coordsIpoint);
      heds.getVerticesList().add(i, vertex);
    }

    // Fill edge, loop and face lists
    int numElem = model.getElementsList().size();
    for (int i = 0; i < numElem; i++) {
      LinkedList<Vertex> vertices = new LinkedList<Vertex>();
      ArrayList<ElementNode> incidence = model.getElementsList().get(i).getIncidence();

      for (int j = 0; j < incidence.size(); j++) {

        // Vertex vertex =
        // heds.getVerticesList().get(Integer.parseInt(incidence.get(j).getNode().getLabel())
        // - 1);

        Vertex vertex = heds.getVertex(incidence.get(j).getLabel());
        vertices.add(vertex);
      }
      heds.fillHalfEdgeDataStructureFromFace(vertices, Integer.toString(i + 1));
    }

    return heds;
  }

  public void fillIgaRestraints() {

    FemValues restraints = new FemValues();

    restraints.setLabel(((IgaModel) model).getRestraints().get(0).getLabel());

    ArrayList<ElementLineValueIga> RestraintListAux = new ArrayList<ElementLineValueIga>();

    int number = ((IgaModel) model).getRestraints().size();

    for (int i = 0; i < number; i++) {
      ArrayList<Element> keys = new ArrayList<Element>();
      keys.addAll(((IgaModel) model).getRestraints().get(i).getElmLineValues().keySet());

      for (int j = 0; j < keys.size(); j++) {
        ListIterator<ElementValue> elIter = ((IgaModel) model).getRestraints().get(i).getElmLineValues()
            .get(keys.get(j)).listIterator();

        while (elIter.hasNext()) {

          ElementLineValueIga el = (ElementLineValueIga) elIter.next();
          for (int k = 0; k < model.getNumberOfElements(); k++) {
            Element auxElm = model.getElementsList().get(k);
            String name = "R" + Integer.toString(k);

            // FemValues load = new FemValues();
            // load.setLabel(name);

            restraints.addLineValue(auxElm, el);

            // load.addLineValue(auxElm, el);

            // loadListAux.add(load);

          }
        }
      }
    }
    ((IgaModel) model).getRestraints().clear();

    /*
     * Element elm; for (int k = 0; k < model.getNumberOfElements(); k++) { elm =
     * model.getElementsList().get(k); for (int i = 0; i < loadListAux.size(); i++)
     * { ElementLineValueIga lineLoad = loadListAux.get(i); load.addLineValue(elm,
     * load); ((IgaModel) model).add(load); } }
     */

    ((IgaModel) model).add(restraints);

    System.out.println("Será?");
  }

  public void fillNodesEnriched() {

    int totalNodes = model.getNodesList().size();
    int totalEnr = ((XigaModel) model).getEnrichList().size();

    for (int i = 0; i < totalNodes; i++) {

      Node aux = model.getNodesList().get(i);
      ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();

      for (int j = 0; j < totalEnr; j++) {
        EnrichmentType enrich = ((XigaModel) model).getEnrichList().get(j);
        int totalNodesEnr = enrich.getNodesEnriched().size();
        for (int k = 0; k < totalNodesEnr; k++) {

          if (aux.equals(enrich.getNodesEnriched().get(k))) {

            enrichList.add(enrich);
            break;
          }

        }

      }

      model.getNodesList().get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
      if (enrichList.isEmpty() == false) {
        int tamanho = enrichList.size();

        StringPointValues spv = new StringPointValues();
        BooleanPointValues bpv = new BooleanPointValues();

        spv.addPointValue("Dx");
        spv.addPointValue("Dy");
        bpv.addPointValue(false);
        bpv.addPointValue(false);

        int count = 0;

        for (int j = 0; j < tamanho; j++) {

          spv.addPointValue("e" + (count + 1));
          spv.addPointValue("e" + (count + 2));
          bpv.addPointValue(false);
          bpv.addPointValue(false);

          count++;
          count++;
        }
        model.getNodesList().get(i).setNodeValues(Node.DOF_LABELS, spv);
        model.getNodesList().get(i).setNodeValues(Node.RESTRAINTS, bpv);
      }

    }

    boolean enrichYesOrNo = false;

    if (enrichYesOrNo) {

      ArrayList<EnrichmentType> enrichList = new ArrayList<EnrichmentType>();
      EnrichmentType enrich = new PolynomialEnrichment();
      enrich.setLabel("Poly1");
      ArrayList<Integer> enrichmentParametersX = new ArrayList<Integer>();
      enrichmentParametersX.add(1);
      enrichmentParametersX.add(0);
      // enrichmentParametersX.add(2);
      // enrichmentParametersX.add(0);

      ArrayList<Integer> enrichmentParametersY = new ArrayList<Integer>();
      enrichmentParametersY.add(0);
      enrichmentParametersY.add(1);
      // enrichmentParametersY.add(0);
      // enrichmentParametersY.add(2);

      ArrayList<Integer> enrichmentParametersZ = new ArrayList<Integer>();
      enrichmentParametersZ.add(0);
      enrichmentParametersZ.add(0);
      // enrichmentParametersZ.add(0);
      // enrichmentParametersZ.add(0);

      enrich.setEnrichmentParameterX(enrichmentParametersX);
      enrich.setEnrichmentParameterY(enrichmentParametersY);
      enrich.setEnrichmentParameterZ(enrichmentParametersZ);

      enrichList.add(enrich);

      for (int i = 0; i < totalNodes; i++) {

        Node aux = model.getNodesList().get(i);

        aux.setNodeValues(Node.ENRICHMENT_TYPE, enrichList);

        StringPointValues spv = new StringPointValues();
        spv.addPointValue("Dx");
        spv.addPointValue("Dy");
        spv.addPointValue("e1");
        spv.addPointValue("e2");
        spv.addPointValue("e3");
        spv.addPointValue("e4");
        aux.setNodeValues(Node.DOF_LABELS, spv);

        BooleanPointValues bpv = new BooleanPointValues();
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        aux.setNodeValues(Node.RESTRAINTS, bpv);

        model.getNodesList().get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrichList);
        model.getNodesList().get(i).setNodeValues(Node.DOF_LABELS, spv);
        model.getNodesList().get(i).setNodeValues(Node.RESTRAINTS, bpv);

        DoublePointValues dpv = new DoublePointValues();

        dpv.addPointValue(0.7565);

        model.getNodesList().get(i).setNodeValues(Node.SCALING_FACTOR, dpv);

      }

    }

  }

  public void fillDiscontinuityByXigaListFromFile(String fileName) throws Exception {
    try {
      OMElement root = readXmlFile(fileName);
      String ns = root.getNamespace().getNamespaceURI();
      String text;

      // Read "<Model ...>"
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      OMElement xmlElement;

      // Read "<DiscontinuityList ...>"
      OMElement discontinuityListElement = modelElement.getFirstChildWithName(new QName(ns, "DiscontinuityList"));
      if (!(discontinuityListElement == null)) {
        Iterator<OMElement> discontinuityListIter = discontinuityListElement.getChildElements();
        while (discontinuityListIter.hasNext()) {
          OMElement discontinuityNode = discontinuityListIter.next();
          if (!(discontinuityNode == null) && (discontinuityNode.getLocalName().trim().equals("Discontinuity"))) {
            if (discontinuityNode.getAttributeValue(new QName(null, "class")).trim().equals("DiscontinuityByGfem")) {
              DiscontinuityType = discontinuityNode.getAttributeValue(new QName(null, "class")).trim();
              String label = "";
              IPoint3d firstPoint = null;
              IPoint3d secondPoint = null;

              // Read "<label ...>"
              label = discontinuityNode.getAttributeValue(new QName(null, "label")).trim();

              // Read "<FirstPoint ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "FirstPoint"));
              if (!(xmlElement == null)) {
                OMElement xmlChild = xmlElement.getFirstChildWithName(new QName(ns, "coordinateFirst"));
                if (!(xmlChild == null)) {
                  text = xmlChild.getText().trim();
                  firstPoint = new IPoint3d();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  firstPoint.setX(Double.parseDouble(stk.nextToken()));
                  firstPoint.setY(Double.parseDouble(stk.nextToken()));
                  if (stk.hasMoreTokens()) {
                    firstPoint.setZ(Double.parseDouble(stk.nextToken()));
                  }
                }
              } // end of Read "<FirstPoint ...>"

              // Read "<SecondPoint ...>"
              xmlElement = discontinuityNode.getFirstChildWithName(new QName(ns, "SecondPoint"));
              if (!(xmlElement == null)) {
                OMElement xmlChild = xmlElement.getFirstChildWithName(new QName(ns, "coordinateSecond"));
                if (!(xmlChild == null)) {
                  text = xmlChild.getText().trim();
                  secondPoint = new IPoint3d();
                  StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                  secondPoint.setX(Double.parseDouble(stk.nextToken()));
                  secondPoint.setY(Double.parseDouble(stk.nextToken()));
                  if (stk.hasMoreTokens()) {
                    secondPoint.setZ(Double.parseDouble(stk.nextToken()));
                  }
                }
              } // end of Read "<SecondPoint ...>"

              ((XigaModel) model).getDiscontinuities()
                  .add(new DiscontinuityByGfem(firstPoint, secondPoint, label, model));
              ((XigaModel) model).setDiscontinuityType(DiscontinuityType);
            }

          }
        }
      }
    } catch (Exception e) {
      System.out.println("Error fill discontinuity by XIGA List!");
      System.out.println(e.getLocalizedMessage());
      throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
    }
  }

  /**
   * This Method fill a xml file with discontinuities by GFEM input data.
   */
  public void fillFileFromDiscontinuitiesByXigaInputData() {

    try {
      // Creating format
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);

      if (DiscontinuityType.equals("NewLefmCrackGrowthByXiga")) {
        // All the objects which will be serializes are referenced here
        NewLefmCrackGrowthByXiga discontinuity;

        // ***DISCONTINUITIES TREE***

        // Creating element "DiscontinuityList"
        OMElement elmDiscontinuityList = fac.createOMElement("DiscontinuityList", omNs);
        elmModel.addChild(elmDiscontinuityList);

        // Creating DOM elements "Discontinuity"
        ListIterator<NewLefmCrackGrowthByXiga> discontinuities = ((XigaModel) model).getDiscontinuitiesNewLefmCrack()
            .listIterator();
        while (discontinuities.hasNext()) {
          discontinuity = discontinuities.next();
          // Creating element "Discontinuity"
          OMElement elmDiscontinuity = fac.createOMElement("Discontinuity", omNs);
          elmDiscontinuity.addAttribute("class", "" + discontinuity.getClass().getSimpleName(), null);
          elmDiscontinuity.addAttribute("label", "" + discontinuity.getLabel(), null);
          elmDiscontinuityList.addChild(elmDiscontinuity);

          // Creating element "firstPoint"
          if (discontinuity.getFirstPoint() != null) {
            OMElement elmFirstPoint = fac.createOMElement("FirstPoint", omNs);
            elmDiscontinuity.addChild(elmFirstPoint);

            // creating coordinate
            OMElement coordinate = fac.createOMElement("coordinateFirst", omNs);
            fmt.applyPattern("###0.000000");
            coordinate.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getFirstPoint().getX()))));
            coordinate.addChild(fac.createOMText(" "));
            coordinate.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getFirstPoint().getY()))));
            coordinate.addChild(fac.createOMText(" "));
            coordinate.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getFirstPoint().getZ()))));
            elmFirstPoint.addChild(coordinate);

            // creating theta0
            OMElement firstTheta0 = fac.createOMElement("firstTheta0", omNs);
            firstTheta0.addChild(fac.createOMText(String.valueOf(discontinuity.getFirstTheta0())));
            elmFirstPoint.addChild(firstTheta0);

          }
          // Creating element "secondPoint"
          if (discontinuity.getLastPoint() != null) {
            OMElement elmSecondPoint = fac.createOMElement("SecondPoint", omNs);
            elmDiscontinuity.addChild(elmSecondPoint);

            // creating coordinate
            OMElement coordinate = fac.createOMElement("coordinateSecond", omNs);
            fmt.applyPattern("###0.000000");
            coordinate.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getLastPoint().getX()))));
            coordinate.addChild(fac.createOMText(" "));
            coordinate.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getLastPoint().getY()))));
            coordinate.addChild(fac.createOMText(" "));
            coordinate.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getLastPoint().getZ()))));
            elmSecondPoint.addChild(coordinate);

            // creating theta0
            OMElement Theta0 = fac.createOMElement("secondTheta0", omNs);
            Theta0.addChild(fac.createOMText(String.valueOf(discontinuity.getLastTheta0())));
            elmSecondPoint.addChild(Theta0);
          }

          // creating fracModes
          OMElement fracModes = fac.createOMElement("fractureModes", omNs);
          fracModes.addChild(fac.createOMText(String.valueOf(discontinuity.getFractureMode())));
          elmDiscontinuity.addChild(fracModes);

          // creating integRaiusMult
          OMElement integRaiusMult = fac.createOMElement("InteractIntegRadiusMultiplier", omNs);
          integRaiusMult.addChild(fac.createOMText(String.valueOf(discontinuity.getFractureMode())));
          elmDiscontinuity.addChild(integRaiusMult);

          // creating numOfCrackTips
          OMElement numOfCrackTips = fac.createOMElement("SingleOrDoubleCrackTip", omNs);
          numOfCrackTips.addChild(fac.createOMText(String.valueOf(discontinuity.getFractureMode())));
          elmDiscontinuity.addChild(numOfCrackTips);

          // creating crack increment
          OMElement crackInc = fac.createOMElement("crackIncrement", omNs);
          crackInc.addChild(fac.createOMText(String.valueOf(discontinuity.getFractureMode())));
          elmDiscontinuity.addChild(crackInc);

        } // End of creating elements "Discontinuity"
      }

      docOutput = root;

    } catch (Exception e) {
      System.out.println("Error fill file from Discontinuity by Xiga input data");
    }
  }

  /**
   * This Method fill a xml file with discontinuities by GFEM output data.
   */
  public void fillFileFromDiscontinuitiesByXigaOutputData() {

    try {
      // Creating format
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);

      if (DiscontinuityType.equals("NewLefmCrackGrowthByXiga")) {
        // All the objects which will be serializes are referenced here
        NewLefmCrackGrowthByXiga discontinuity;

        // ***DISCONTINUITIES TREE***

        // Creating element "DiscontinuityList"
        OMElement elmDiscontinuityList = fac.createOMElement("DiscontinuityList", omNs);
        elmModel.addChild(elmDiscontinuityList);

        // Creating DOM elements "Discontinuity"
        ListIterator<NewLefmCrackGrowthByXiga> discontinuities = ((XigaModel) model).getDiscontinuitiesNewLefmCrack()
            .listIterator();
        ArrayList<IPoint3d> allPoints;
        while (discontinuities.hasNext()) {
          discontinuity = discontinuities.next();
          // Creating element "Discontinuity"
          OMElement elmDiscontinuity = fac.createOMElement("Discontinuity", omNs);
          elmDiscontinuity.addAttribute("class", "" + discontinuity.getClass().getSimpleName(), null);
          elmDiscontinuity.addAttribute("label", "" + discontinuity.getLabel(), null);
          elmDiscontinuityList.addChild(elmDiscontinuity);

          // Creating element "firstPoint"
          if (discontinuity.getFirstPoint() != null) {
            OMElement elmFirstPoint = fac.createOMElement("FirstPoint", omNs);
            fmt.applyPattern("###0.000000");
            elmFirstPoint.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getFirstPoint().getX()))));
            elmFirstPoint.addChild(fac.createOMText(" "));
            elmFirstPoint.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getFirstPoint().getY()))));
            elmFirstPoint.addChild(fac.createOMText(" "));
            elmFirstPoint.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getFirstPoint().getZ()))));
            elmDiscontinuity.addChild(elmFirstPoint);
          }

          // Creating element "secondPoint"
          if (discontinuity.getLastPoint() != null) {
            OMElement elmSecondPoint = fac.createOMElement("SecondPoint", omNs);
            fmt.applyPattern("###0.000000");
            elmSecondPoint.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getLastPoint().getX()))));
            elmSecondPoint.addChild(fac.createOMText(" "));
            elmSecondPoint.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getLastPoint().getY()))));
            elmSecondPoint.addChild(fac.createOMText(" "));
            elmSecondPoint.addChild(fac.createOMText(String.valueOf(fmt.format(discontinuity.getLastPoint().getZ()))));
            elmDiscontinuity.addChild(elmSecondPoint);
          }

          // Creating elements "pathPoint"
          allPoints = discontinuity.getAllPoints();
          if (allPoints != null) {
            OMElement elmPathPoint;
            for (int i = 0; i < allPoints.size(); i++) {
              elmPathPoint = fac.createOMElement("PathPoint", omNs);
              fmt.applyPattern("###0.000000");
              elmPathPoint.addChild(fac.createOMText(String.valueOf(fmt.format(allPoints.get(i).getX()))));
              elmPathPoint.addChild(fac.createOMText(" "));
              elmPathPoint.addChild(fac.createOMText(String.valueOf(fmt.format(allPoints.get(i).getY()))));
              elmPathPoint.addChild(fac.createOMText(" "));
              elmPathPoint.addChild(fac.createOMText(String.valueOf(fmt.format(allPoints.get(i).getZ()))));
              elmDiscontinuity.addChild(elmPathPoint);
            }
          }

        } // End of creating elements "Discontinuity"
      }

      docOutput = root;

    } catch (Exception e) {
      System.out.println("Error fill file from Discontinuity by Xiga output data");
    }
  }

  // Fim Karla Doutorado

}