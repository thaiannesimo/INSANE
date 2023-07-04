package br.ufmg.dees.insane.ui.rich.full;

public class MonteCarloParametersGeneration {
	
	public static void main(String[] args) {
		
		//parameters interval
		
		double maxElasticModulus = 20000.0;
		double minElasticModulus = 15000.0;
		
		double maxPoisson = 0.25;
		double minPoisson = 0.18;
		
		double maxFc = 40.0;
		double minFc = 20.0;
		
		double maxFt = 4.0;
		double minFt = 2.0;
		
		double maxGf = 150.0;
		double minGf = 100.0;
		
		
	      // Generate random double value from min to max
	      double randomElasticModulus = (double)(Math.random() * (maxElasticModulus - minElasticModulus + 1.0) + minElasticModulus);
	      double randomPoisson = (double)(Math.random() * (maxPoisson - minPoisson) + minPoisson);
	      double randomFc = (double)(Math.random() * (maxFc - minFc) + minFc);
	      double randomFt = (double)(Math.random() * (maxFt - minFt) + minFt);
	      double randomGf = (double)(Math.random() * (maxGf - minGf) + minGf);
	      // Printing the generated random numbers
	      System.out.println("Elastic modulus E = " + randomElasticModulus);
	      System.out.println("Poisson coefficient v =" + randomPoisson);
	      System.out.println("Concrete compression fc = " + randomFc);
	      System.out.println("Concrete Tensile ft = " + randomFt);
	      System.out.println("Fracture energy Gf = " + randomGf);

	}

}
