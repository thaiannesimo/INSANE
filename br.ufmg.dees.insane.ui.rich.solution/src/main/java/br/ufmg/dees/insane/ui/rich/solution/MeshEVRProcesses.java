package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.geometry.particlegenerator.ParticleGenerator;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PhaseFieldPrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Concrete;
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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Random;

import com.ibm.icu.text.DecimalFormat;


public class MeshEVRProcesses {

  
  public static void main(String[] args) throws SQLException {
    
	// tag
    String tag = "NBR_b_eve_sf2.5_pf030";
    // caminho dos arquivos a serem executados
    String path = "C:\\Users\\Saulo\\UFMG\\doc\\experiments_mef\\interface_test\\ITZ\\study_paper_itz\\EVRb_250_030";
    // Caminho do banco de dados. Alterar apenas o texto apos jdbc:sqlite:
    String url = "jdbc:sqlite:" + path;
    
    /**
     * ========================================================================================================
     * Tests setup - User
     * ========================================================================================================
    */

    // MEF model setup
    String typeTest = GmeshFileGenerator.SIGMA_X;
    SetUpXMLFile setup = new SetUpXMLFile();
    setup.setAgregateDegLabel("Aggregate");
    setup.setMatrixDegLabel("Matrix");
    setup.setItzDegLabel("ITZ");
    
    // Setup of the granulometric curve of the aggregates 
    double distributionFactor = .2;
    boolean itz = true;
    Random rand = new Random(); 
    
    double[] particleFractions = {0.30};
    boolean evrSF = true;
    double evrSize = 65.0;
    double[] evrSizeFactorList = {2.5};
    double[] transitionZoneFactor = {0, 0.025, 0.05, 0.1};
    
    int numberTestPerFraction = 10;
    
    //String class_cg = "NBRbI";
    //,"NBRbI","NBRcI", "NBRdI", "NBReI"
    
    String[] classCgList = {"NBRbI"};
    int cont = 1;
    
    //Double particleFraction = 0.30;
    //ArrayList<Double> sieves = getSieves(class_cg);
    //ArrayList<Double> passingPercentage = getPassingPercentage (class_cg);    
    double particleMeshSize = 1.5;
    double matrizMeshSize = 1.5;
    /**
     * ========================================================================================================
     * Tests processing
     * ========================================================================================================
     */
    for (double evrSizeFactor: evrSizeFactorList) {
      for (String class_cg :classCgList) {
        for (Double particleFractionBase :particleFractions) {
        
          Double particleFraction = particleFractionBase + round(rand.nextDouble()*0.05, 4)*0;
          ArrayList<Double> sieves = getSieves(class_cg);
          ArrayList<Double> passingPercentage = getPassingPercentage (class_cg);
        
          for (int i = 0; i < numberTestPerFraction; i++) {
            // EVR setup=====================================================================================================================================
            double beta = passingPercentage.get(0) - passingPercentage.get(1);
            int sizeFator = (int) Math.ceil(Math.sqrt(Math.PI*0.25/(particleFraction*beta)));
            double maxAggregateSize = sieves.get(0);
            double specimenSize;
            RVE rve;
            
            if (evrSF) {
              specimenSize = round(maxAggregateSize*sizeFator*2, 4);
              rve = new RVE(specimenSize, evrSizeFactor,itz, sieves, passingPercentage,
              		particleFraction, distributionFactor, ParticleGenerator.CIRCULAR);
			} else {
			  specimenSize = round(evrSize*4, 4);
			  rve = new RVE(specimenSize, itz, evrSize, sieves, passingPercentage,
	            		particleFraction, distributionFactor, ParticleGenerator.CIRCULAR);
			}
            //rve.setParticleMeshSize(particleMeshSize);
            //rve.setMatrixMeshSize(matrizMeshSize);
 
            //Mesh Setup ====================================================================================================================================
            for (Double tzf :transitionZoneFactor) {
            if (tzf==0) {
            	 rve.setItz(false);
			}else {
				rve.setItz(true);
			}
            rve.updateTZF(tzf);
             
            // Persisting RVE information ==================================================================================================================
            String name = generateEvrFileName(cont, class_cg, evrSizeFactor, particleFraction, tzf);
            String urlTotal = url + "\\" + name + ".db";
            SQLiteManager.createEvrDB(urlTotal); 
            SQLiteManager.percistEver(urlTotal, rve, class_cg);
            String path_geo = path +"\\"+ name + ".geo";
            GmeshFileGenerator generateGmeshFile = new GmeshFileGenerator(rve, setup, path_geo);
            generateGmeshFile.generateGmeshFile();
            }
            cont += 1;
          }    
        }
      }
    }
    System.exit(0);
  };
    
  private static String generateEvrFileName(int id, String curveG, double sizeFactor, double aggregatePercentage, double itzThickness) {
		String curve = String.valueOf(curveG.charAt(3));
		if (!curve.matches("[abcde]"))
			throw new IllegalArgumentException("Curva inválida: " + curve);
		if (sizeFactor <= 0)
			throw new IllegalArgumentException("Size factor deve ser > 0");
		if (aggregatePercentage < 0 || aggregatePercentage >= 100)
			throw new IllegalArgumentException("Percentual de agregado inválido");
		if (itzThickness < 0 || itzThickness >= 1)
			throw new IllegalArgumentException("Espessura ITZ inválida");
		DecimalFormat threeDigit = new DecimalFormat("000");
		String sfStr = threeDigit.format(sizeFactor * 100);
		String aggrStr = threeDigit.format(aggregatePercentage*100);
		String itzStr = threeDigit.format(itzThickness * 1000);
		String idStr = threeDigit.format(id);
		return String.format("EVR%s_%s_%s_%s_%s", curve, sfStr, aggrStr, itzStr, idStr);
  }
  
  public static ArrayList<Double> getSieves(String gradingCurve) {
    
    ArrayList<Double> sieves = new ArrayList<Double>();
    //75.0, 63.0, 50.0, 37.5, 31.5, 25.0, 19.0, 12.5, 9.5, 6.3, 
    //4.75, 2.36, 1.18, 0.60, 0.30, 0.15
    
    switch (gradingCurve) {
    case "NBRaI":
  	  sieves.add(12.5);        
        sieves.add(9.5);
        sieves.add(6.3);
        sieves.add(4.75);
        sieves.add(2.36); 
        break;
    case "NBRbI":
  	  sieves.add(25.0); 
        sieves.add(19.0); 
        sieves.add(12.5);        
        sieves.add(9.5);
        sieves.add(6.3);
        sieves.add(4.75);
        break;
    case "NBRcI":
  	  sieves.add(31.5); 
        sieves.add(19.0); 
        sieves.add(12.5);        
        sieves.add(9.5);
        break;
    case "NBRdI":
  	  sieves.add(50.0); 
        sieves.add(37.5); 
    	  sieves.add(31.5); 
        sieves.add(19.0);
        break;
    case "NBReI":
  	  sieves.add(75.0);
    	  sieves.add(63.0);
    	  sieves.add(50.0); 
        sieves.add(37.5); 
     	  sieves.add(31.5);  
     	  break;
  }
  return sieves;
}
  
  
  public static ArrayList<Double> getPassingPercentage (String gradingCurve) {
    
    ArrayList<Double> passingPercentage = new ArrayList<Double>();
    
    switch (gradingCurve) {
    case "NBRaI":
  	  passingPercentage.add(1.00);
        passingPercentage.add(0.98);
        passingPercentage.add(0.60);  
        passingPercentage.add(0.20);  
        passingPercentage.add(0.05); 
        break;
    case "NBRbI":
  	  passingPercentage.add(1.00);
        passingPercentage.add(0.98);
        passingPercentage.add(0.60);  
        passingPercentage.add(0.20);  
        passingPercentage.add(0.08); 
        passingPercentage.add(0.05);
        break;
    case "NBRcI":
  	  passingPercentage.add(1.00);
        passingPercentage.add(0.95);
        passingPercentage.add(0.35);    
        passingPercentage.add(0.08); 
        passingPercentage.add(0.05);
        break;
    case "NBRdI":
  	  	passingPercentage.add(1.00);
        passingPercentage.add(0.95);
        passingPercentage.add(0.25);    
        passingPercentage.add(0.13); 
        passingPercentage.add(0.05);
        break;
    case "NBReI":
  	  passingPercentage.add(1.00);
        passingPercentage.add(0.95);
        passingPercentage.add(0.25);    
        passingPercentage.add(0.10); 
        passingPercentage.add(0.05);
        break;
  }
  return passingPercentage;
}

  /**
   * Function to round values of a double or float.
   * 
   * @param value The value to be rounded.
   * @param place The number of decimals.
   *
   * @return rounded value
   */
  private static double round(double value, int places) {
    
    if (places < 0) throw new IllegalArgumentException();
    BigDecimal bd = new BigDecimal(Double.toString(value));
    bd = bd.setScale(places, RoundingMode.HALF_UP);
    return bd.doubleValue();
  }


}