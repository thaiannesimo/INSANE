package br.ufmg.dees.insane.materialmedia.materialdescription;

import java.util.ArrayList;

public class FullerGranulometry  extends PhaseData{

	
	public FullerGranulometry() {
	}

	  /**
	   * Constructor method.
	   * 
	   */
		public FullerGranulometry(String basedSection, String regionHeterogeneity, String sectionPhase, double percentage,
			double areaBasedSection, String typePhaseData, ArrayList<Double> aggregateDiameters, double fullerNumber, String shapePhase) {
		this.setBasedSection(basedSection);
		this.setRegionHeterogeneity(regionHeterogeneity);
		this.setSectionPhase(sectionPhase);
		this.setPercentage(percentage);
		this.setAreaBasedSection(areaBasedSection);
		this.setTypePhaseData(typePhaseData);
		this.setAggregateDiameters(aggregateDiameters);
		this.setFullerNumber(fullerNumber);
		this.setShapePhase(shapePhase);
	}
		
	public ArrayList<Double> sizeGeneration() {

		double AreaAgregado = this.getAreaBasedSection()*this.getPercentage();
		ArrayList<Double> dminan = new ArrayList<Double>(this.getAggregateDiameters());
		double dmax = dminan.get(dminan.size()-1);
		ArrayList<Double> d1 = new ArrayList<Double>();
		double AreaTotal1 = 0;
		double alpha = this.getFullerNumber();
		double contribuicaoanterior = 1;
		double contribuicao;
		double dArea = 0;
		double Areaverificacao = AreaAgregado;

		for (int i = (dminan.size()-1); i > 0; i--) {

			if (i == 1) {
				contribuicao = contribuicaoanterior;
			} else {
				contribuicao = 1 - Math.pow(dminan.get(i-1), alpha) * Math.pow(dmax, -alpha);
			}

			Areaverificacao = AreaAgregado - contribuicao * AreaAgregado;
			while (AreaAgregado - AreaTotal1 > Areaverificacao) {
				double valor = Math.round((Math.random() * (dminan.get(i) - dminan.get(i-1)) + dminan.get(i-1)) * 100)
						* Math.pow(100, -1);
				d1.add(valor);
				dArea = valor;
				AreaTotal1 = AreaTotal1 + dArea * dArea * Math.PI * Math.pow(4, -1);
			}
		}

		d1.add(0.0);

		return d1;

	}
	
	
	
}
