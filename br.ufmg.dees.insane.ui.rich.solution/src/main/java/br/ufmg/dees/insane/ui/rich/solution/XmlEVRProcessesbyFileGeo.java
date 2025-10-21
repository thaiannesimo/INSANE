package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.geometry.particlegenerator.ParticleGenerator;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PhaseFieldPrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Concrete;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.Wu2017LinearEnergeticFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.WuXiCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;
import br.ufmg.dees.insane.parser.gmeshToXml.ModelManager;
import br.ufmg.dees.insane.parser.gmeshToXml.SetUpXMLFile;
import br.ufmg.dees.insane.parser.gmeshfilegenerator.GmeshFileGenerator;
import br.ufmg.dees.insane.parser.parserRVE.RVE;
import br.ufmg.dees.insane.persistence.PersistenceAsCsv;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.persistence.SQLiteManager;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Random;

import antlr.collections.List;

public class XmlEVRProcessesbyFileGeo {

	public static void main(String[] args) throws SQLException {

		// Caminho do banco de dados. Alterar apenas o texto apos jdbc:sqlite:
		//String url = "jdbc:sqlite:C:\\Users\\Saulo\\UFMG\\doc\\experiments_mef\\interface_test\\ITZ\\study_paper_itz\\testAlgoritmo.db";

		// caminho dos arquivos a serem executados
		String path = "C:\\Users\\Saulo\\OneDrive\\UFMG\\DOC\\scientific_initiation_students\\adalberto\\experiments_mef\\evr_study";
		
		ArrayList<String> filesGeo = listFilesWithExtension(path, ".geo");
		ArrayList<String> filesDb = listFilesWithExtension(path, ".db");

		for (int i = 0; i < Math.min(filesGeo.size(), filesDb.size()); i++) {
			String fileGeo =  filesGeo.get(i);
			String fileDb =  path + "\\" + filesDb.get(i) + ".db";
			double itz_t = Math.max((double) SQLiteManager.getValueFromTable(fileDb , "evr_setup", "itz_thickness", 1), 0.000001);
			double chaf_sp = (double) SQLiteManager.getValueFromTable(fileDb , "evr_setup", "characteristic_spacing", 1);
			chaf_sp = 5.0;

			/**
			 * ========================================================================================================
			 * Tests setup - User
			 * ========================================================================================================
			 */
			HashMap<String, Double> mortarMaterial = new HashMap<>();
	
			// Mortar Material
			mortarMaterial.put("ft", 3.48);
			mortarMaterial.put("elasticity", 21876.0);
			mortarMaterial.put("poisson", 0.18);
			mortarMaterial.put("gf", 0.018);
			mortarMaterial.put("l0", chaf_sp);
	
			// Aggregate Material
			HashMap<String, Double> aggregateMaterial = new HashMap<>();
			aggregateMaterial.put("ft", 16.0);
			aggregateMaterial.put("elasticity", 100000.0);
			aggregateMaterial.put("poisson", 0.2);
			aggregateMaterial.put("gf", 0.13);
			aggregateMaterial.put("l0", chaf_sp);
	
			// Interfacial Transition Zone (ITZ) Material
			HashMap<String, Double> itzMaterial = new HashMap<>();
			itzMaterial.put("ft", 2.00);
			itzMaterial.put("elasticity", 17500.8);
			itzMaterial.put("poisson", 0.2);
			itzMaterial.put("gf", 0.0118);
			itzMaterial.put("l0", itz_t/2);
	
			// MEF model setup
			String typeTest = GmeshFileGenerator.SIGMA_X;
			SetUpXMLFile setup = new SetUpXMLFile();
	
			setup.setNumMaxSteps(300);
			setup.setNumMaxIterations(200);
	
			setup.setProblemDriver("PhaseFieldPhysicallyNonLinear");
			setup.setGlobalAnalysisModel("PlaneStressPhaseFieldStaggeredSolver");
			setup.setAgregateDegLabel("Aggregate");
			setup.setMatrixDegLabel("Matrix");
			setup.setItzDegLabel("ITZ");
	
			setup.setSolution("PhaseFieldStaticEquilibriumPath");
			setup.setStepClass("PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver");
			setup.setAnalysisModel("PlaneStressPhaseFieldStaggeredSolver");
			setup.setConstitutiveModel("StgPfIsotropicConstModel");
			setup.setLoadFactor(1e-5);
			setup.setNodeLoad(1.0);
	
			// Setup Materials
			ArrayList<Material> materials = new ArrayList<Material>();
	
			// Setup Geometric Crack Function
			HashMap<String, Double> parametersGCF = new HashMap<>();
			parametersGCF.put(WuXiCrackFunction.XI, 2.0);
	
			// Material setup for aggregates
			// ================================================================================================================
			// Setup Energetic Degradation Function
			HashMap<String, Double> agregParametersEDF = new HashMap<>();
			agregParametersEDF.put(Concrete.F_T, aggregateMaterial.get("ft"));
	
			PhaseFieldMaterial particle = new PhaseFieldMaterial(aggregateMaterial.get("elasticity"),
					aggregateMaterial.get("poisson"), aggregateMaterial.get("l0"), aggregateMaterial.get("gf"));
			GeometricCrackFunction particleGCF = new WuXiCrackFunction();
			EnergeticDegradationFunction particleEDF = new Wu2017LinearEnergeticFunction();
	
			particleGCF.setGeoCrackFuncValues(parametersGCF);
			particleEDF.setEnergDegFuncValues(agregParametersEDF);
			particle.setLabel(setup.getAgregateDegLabel());
			particle.setGeometricCrackFunction(particleGCF);
			particle.setEnergeticDegradationFunction(particleEDF);
			materials.add(particle);
			// Material setup for Mortar
			// ====================================================================================================================
			// Setup Energetic Degradation Function
	
			HashMap<String, Double> matrixParametersEDF = new HashMap<>();
			matrixParametersEDF.put(Concrete.F_T, mortarMaterial.get("ft"));
			PhaseFieldMaterial matrix = new PhaseFieldMaterial(mortarMaterial.get("elasticity"),
					mortarMaterial.get("poisson"), mortarMaterial.get("l0"), mortarMaterial.get("gf"));
	
			GeometricCrackFunction matrixGCF = new WuXiCrackFunction();
			EnergeticDegradationFunction matrixEDF = new Wu2017LinearEnergeticFunction();
	
			matrixGCF.setGeoCrackFuncValues(parametersGCF);
			matrixEDF.setEnergDegFuncValues(matrixParametersEDF);
			matrix.setLabel(setup.getMatrixDegLabel());
			matrix.setGeometricCrackFunction(matrixGCF);
			matrix.setEnergeticDegradationFunction(matrixEDF);
			materials.add(matrix);
	
			setup.setMaterials(materials);
	
			// Material setup for Interfacial Transition Zone (ITZ)
			// ====================================================================================================================
			// Setup Energetic Degradation Function
	
			HashMap<String, Double> itzParametersEDF = new HashMap<>();
			itzParametersEDF.put(Concrete.F_T, itzMaterial.get("ft"));
			PhaseFieldMaterial itz = new PhaseFieldMaterial(itzMaterial.get("elasticity"), itzMaterial.get("poisson"),
					itzMaterial.get("l0"), itzMaterial.get("gf"));
	
			GeometricCrackFunction itzGCF = new WuXiCrackFunction();
			EnergeticDegradationFunction itzEDF = new Wu2017LinearEnergeticFunction();
	
			itzGCF.setGeoCrackFuncValues(parametersGCF);
			itzEDF.setEnergDegFuncValues(itzParametersEDF);
			itz.setLabel(setup.getItzDegLabel());
			itz.setGeometricCrackFunction(itzGCF);
			itz.setEnergeticDegradationFunction(itzEDF);
			materials.add(itz);
	
			setup.setMaterials(materials);
	
			// Degeneration setup
			// ===========================================================================================================================
	
			ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();
			PhaseFieldPrescribedDegeneration dg_particle = new PhaseFieldPrescribedDegeneration();
			PhaseFieldPrescribedDegeneration dg_matrix = new PhaseFieldPrescribedDegeneration();
			PhaseFieldPrescribedDegeneration dg_itz = new PhaseFieldPrescribedDegeneration();
	
			// Aggregations
			dg_particle.setOriginalLabel(setup.getAgregateDegLabel());
			dg_particle.setMaterial(particle);
			degenerations.add(dg_particle);
	
			// Mortar
			dg_matrix.setOriginalLabel(setup.getMatrixDegLabel());
			dg_matrix.setMaterial(matrix);
			degenerations.add(dg_matrix);
	
			// Interfacial Transition Zone (ITZ)
	
			dg_itz.setOriginalLabel(setup.getItzDegLabel());
			dg_itz.setMaterial(itz);
			degenerations.add(dg_itz);
	
			setup.setDegenerations(degenerations);
	
			// Mesh Setup
			// ====================================================================================================================================
			// rve.setItzThickness(rve.getMaxAggregateSizeEVR()*0.2);

			
			// GmeshFileGenerator generateGmeshFile = new GmeshFileGenerator(rve, setup,
			// path_geo);
			// generateGmeshFile.generateGmeshFile();
			System.out.println("=============================================================");
			System.out.println("Geração da malha para o modelo: " + fileGeo);
			long startTime = System.nanoTime();


			String path_geo = path + "\\" + fileGeo + ".geo";
			ModelManager manager = new ModelManager(path_geo, setup);
			String name = fileGeo + ".xml";
			String file = path + "\\" + name;

			manager.setInsaneMaterialList(materials);
			manager.setInsaneDegenerationList(degenerations);
			generateFEMModel(manager);
			persistEVRModel(manager, file);
			
			// runAsCsv(path, name);
			long endTime = System.nanoTime();
			long durationInNanoseconds = endTime - startTime;
			long durationInMilliseconds = (long) (durationInNanoseconds / 1_000_000.0);
			System.out.println("Tempo total: " + durationInMilliseconds + "ms");
			System.out.println("Tempo total: " + formatarTempo(durationInMilliseconds));
		}

		System.exit(0);
	};

	
    public static String formatarTempo(long tempoEmMs) {
        long horas = tempoEmMs / 3_600_000;
        long minutos = (tempoEmMs % 3_600_000) / 60_000;
        long milissegundosRestantes = tempoEmMs % 60_000;

        double segundosComDecimais = milissegundosRestantes / 1000.0;

        return String.format("%02d:%02d:%06.4f", horas, minutos, segundosComDecimais);
    }
    
	public static void runAsCsv(String parentPath, String name) {

		String path = parentPath + name;

		final long startTimeAnalysis = System.currentTimeMillis();

		PersistenceAsXml persistance = new PersistenceAsCsv();
		int i = name.lastIndexOf('.');
		name = name.substring(0, i);

		try {
			persistance.setPath(parentPath);
			persistance.setFileName(name);
			persistance.fillInsaneFromFile(path);

		} catch (Exception e) {
			e.printStackTrace();
		}

		Assembler a = Assembler.AssemblerFactory.createInstance(persistance.getModel(),
				persistance.getSolution().getSolverType(), persistance.getSolution().getClass().getSimpleName());

		persistance.setId("Main");
		persistance.init();
		a.setModel(persistance.getModel());
		persistance.getModel().addObserver(persistance);
		persistance.getSolution().setAssembler(a);
		Iterator<LoadCombination> it = persistance.getModel().getLoadCombinationsList().iterator();
		((PersistenceAsCsv) persistance).initVtkWriter();
		while (it.hasNext()) {
			LoadCombination loadCombination = it.next();
			persistance.getSolution().setLoadCombination(loadCombination);
			try {
				persistance.getSolution().execute();

				long endTimeAnalysis = System.currentTimeMillis();
				System.out.println("Total time of the analysis:");
				System.out.println(endTimeAnalysis - startTimeAnalysis + " ms");
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

	}

	public static void generateFEMModel(ModelManager manager) {
		manager.createMshFile();
		manager.fillGmshModel();
		manager.fillInsaneModel();
	};

	public static void persistEVRModel(ModelManager manager, String file) {

		PersistenceAsXml persistance = new PersistenceAsXml();
		persistance.setModel(manager.getInsaneModel());
		persistance.setSolution(manager.getSolution());
		persistance.init();
		persistance.fillFileFromModelInputData();
		persistance.serializeTreeIntoXmlDocument(file);

	};


	/**
	 * Function to round values of a double or float.
	 * 
	 * @param value The value to be rounded.
	 * @param place The number of decimals.
	 *
	 * @return rounded value
	 */
	private static double round(double value, int places) {

		if (places < 0)
			throw new IllegalArgumentException();
		BigDecimal bd = new BigDecimal(Double.toString(value));
		bd = bd.setScale(places, RoundingMode.HALF_UP);
		return bd.doubleValue();
	}

	public static ArrayList<String> listFilesWithExtension(String directoryPath, String extension) {
		ArrayList<String> matchingFiles = new ArrayList<>();

		File directory = new File(directoryPath);

		if (!directory.isDirectory()) {
			throw new IllegalArgumentException("O caminho fornecido não é um diretório válido: " + directoryPath);
		}

		File[] files = directory.listFiles();

		if (files == null) {
			return matchingFiles;
		}

		for (File file : files) {
			if (file.isFile() && file.getName().toLowerCase().endsWith(extension.toLowerCase())) {
				String filename = file.getName();
				// Remove a extensão
				String filenameWithoutExtension = filename.substring(0, filename.length() - extension.length());
				matchingFiles.add(filenameWithoutExtension);
			}
		}

		return matchingFiles;
	}

}