package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.ContinuousDiscontinuousApproach;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.statistics.distributionfunction.DistributionFunction;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Random;

/**
 * A class representing a spatial average applied to nonLocalModels with Statistical Distribution of
 * Multiple Phases.
 * 
 * @author Matheus Moreno Fortes
 * @since September 2023 (08/09/2023)
 */
public class NonLocalSDMPDataManager extends NonLocalDataManager {

	private double dimL;
	
	/**
	 * The constructor of this class..
	 */
	public NonLocalSDMPDataManager() {

	}

	/**
	 * The constructor of this class.
	 * 
	 * @param model fem model.
	 */
	public NonLocalSDMPDataManager(FemModel model) {
		this.setModel(model);
	}

	/**
	 * Initialize.
	 */
	public void init() {
		initSDMP();
	    // computing the nonlocal domain of each degeneration.
	    ListIterator<Element> elms = this.getModel().getElementsList().listIterator();
	    while (elms.hasNext()) {
	      Element elm = elms.next();

	      ListIterator<Degeneration> elmDgs = elm.getDegenerations().listIterator();
	      while (elmDgs.hasNext()) {
	        Degeneration current = elmDgs.next();
	        IPoint3d o = current.getRepresentation().getCartesianCoords();
	        ArrayList<Degeneration> nonLocalDomain = new ArrayList<Degeneration>();

	        ListIterator<Element> it = this.getModel().getElementsList().listIterator();
	        while (it.hasNext()) {
	          Element aux = it.next();
	          ListIterator<Degeneration> itdg = aux.getDegenerations().listIterator();
	          while (itdg.hasNext()) {
	            Degeneration dgn = itdg.next();
	            IPoint3d s = dgn.getRepresentation().getCartesianCoords();
	            double dist = o.distance(s);
	            if (dist < dimL) {
	              nonLocalDomain.add(dgn);
	            }
	          }
	        }
	        current.getRepresentation().setConstitutiveVariables(Degeneration.DOMAIN, nonLocalDomain);
	        current.getRepresentation().setConstitutiveVariables(Degeneration.ORIGIN, current.getRepresentation().getCartesianCoords());
	      }
	    }
	}

	/**
	 * Initialization that relies on having only two materials, one being the matrix
	 * assigned to everything and the other being the aggregates. Like init3, it
	 * doesn't need to generate a list of all degenerations. Overlap check through
	 * radius distance of a sphere.
	 */
	public void initSDMP() {

		// Saving all the materials they have in the xml to be distributed. I could do
		// it without saving, but I would have smaller lines of code
		ListIterator<Material> mats = this.getModel().getMaterialsList().listIterator();
		ArrayList<Material> matList = new ArrayList<Material>();

		while (mats.hasNext()) {
			matList.add(mats.next());
		}

		// Array to save all percentages per material
		double[] percentagePhase = new double[matList.size()];

		// If you only have one material, you can process it normally
		if (matList.size() == 1) {
			printPointsMaterial2(this.getModel());
			return;
		}

		// 2 or more materials continues the process. That several "if" were made, just
		// to put percentage values
		if (matList.size() == 2) {
			double percentageMortar = 0.6;
			double percentageAggregate = 0.40;
			percentagePhase[0] = percentageMortar;
			percentagePhase[1] = percentageAggregate;
		}

		if (matList.size() == 3) {
			double percentageMortar = 0.6;
			double percentageAggregate = 0.35;
			double percentageInterface = 0.05;
			percentagePhase[0] = percentageMortar;
			percentagePhase[1] = percentageAggregate;
			percentagePhase[2] = percentageInterface;
		}

		if (matList.size() == 4) {
			double percentageMortar = 0.6;
			double percentageAggregate = 0.32;
			double percentageInterface = 0.05;
			double percentagePores = 0.03;
			percentagePhase[0] = percentageMortar;
			percentagePhase[1] = percentageAggregate;
			percentagePhase[2] = percentageInterface;
			percentagePhase[3] = percentagePores;
		}

		// Declaration of the number of elements
		int numberElms = this.getModel().getNumberOfElements();

		// ArrayList<Double> diameters = diametersGeneration();
		ArrayList<Double> diameters = particleSizedForced();

		// Placed diameter centers
		ArrayList<Degeneration> centerDiameters = new ArrayList<Degeneration>();
		// Placed diameters
		ArrayList<Double> placedDiameters = new ArrayList<Double>();

		ListIterator<Double> diametersIterator = diameters.listIterator();

		double d1 = diametersIterator.next();
		while (diametersIterator.hasNext()) {
			boolean oktoput = true;
			Random random = new Random();
			// Get a random element
			int randomElm = random.nextInt(numberElms);
			// Get a random degeneration
			int randomElmDg = random
					.nextInt(this.getModel().getElementsList().get(randomElm).getDegenerations().size());

			Degeneration randomDgchosen = this.getModel().getElementsList().get(randomElm).getDegenerations()
					.get(randomElmDg);

			ArrayList<ArrayList<Integer>> degListTagsDiameter = new ArrayList<ArrayList<Integer>>();
			ArrayList<Integer> degListTagElementDiameter = new ArrayList<Integer>();
			ArrayList<Integer> degListTagPositioninElementDiameter = new ArrayList<Integer>();

			ListIterator<Degeneration> cD = centerDiameters.listIterator();

			while (cD.hasNext()) {
				Degeneration current = cD.next();
				double dist = randomDgchosen.getRepresentation().getCartesianCoords()
						.distance(current.getRepresentation().getCartesianCoords());
				double d2 = placedDiameters.get(cD.nextIndex() - 1);
				if (dist <= ((d1 * Math.pow(2, -1)) + (d2 * Math.pow(2, -1)))) {
					oktoput = false;
					// 2 vezes continue
				}
			}

			if (!oktoput) {
				continue;
			}

			ListIterator<Element> elms4 = this.getModel().getElementsList().listIterator();
			while (elms4.hasNext()) {
				Element elm = elms4.next();
				ListIterator<Degeneration> elmDgs = elm.getDegenerations().listIterator();
				while (elmDgs.hasNext()) {
					Degeneration current = elmDgs.next();

					double dist = randomDgchosen.getRepresentation().getCartesianCoords()
							.distance(current.getRepresentation().getCartesianCoords());

					if (dist <= (d1 * Math.pow(2, -1))) {
						degListTagElementDiameter.add(elms4.nextIndex() - 1);
						degListTagPositioninElementDiameter.add(elmDgs.nextIndex() - 1);
					}

				}
			}

			degListTagsDiameter.add(degListTagElementDiameter);
			degListTagsDiameter.add(degListTagPositioninElementDiameter);

			for (int i = 0; i < degListTagElementDiameter.size(); i++) {
				int ElmDiameter = degListTagsDiameter.get(0).get(i);
				int ElmDgDiameter = degListTagsDiameter.get(1).get(i);
				this.getModel().getElementsList().get(ElmDiameter).getDegenerations().get(ElmDgDiameter)
						.setMaterial(matList.get(1));
			}
			// this.getModel().getElementsList().get(randomElm).getDegenerations().get(randomElmDg)
			// .setMaterial(matList.get(2));
			centerDiameters.add(randomDgchosen);
			placedDiameters.add(d1);
			d1 = diametersIterator.next();
		}

		// Printing of results. Need to change method path on other computers
		printPointsMaterial2(this.getModel());

	}

	/**
	 * Returns the dimL.
	 * 
	 * @return the dimL
	 */
	public double getDimL() {
		return dimL;
	}

	/**
	 * Sets the dimL.
	 * 
	 * @param dimL the dimL to set
	 */
	public void setDimL(double dimL) {
		this.dimL = dimL;
	}

	private static void printPointsMaterial2(Model model) {

		String Escrita;

		try {
			int numMaterials = model.getMaterialsList().size();
			for (int l = 0; l < numMaterials; l++) {
				String path = "C:\\Users\\mmf_x\\Desktop\\Matheus\\GTXT\\";
				String materialString = model.getMaterialsList().get(l).getLabel();
				String extension = ".txt";
				BufferedWriter bw = new BufferedWriter(new FileWriter(path.concat(materialString.concat(extension))));
				bw.write("x    y\n");
				int numElements = model.getNumberOfElements();
				for (int i = 0; i < numElements; i++) {
					int numDgsperElement = model.getElementsList().get(i).getDegenerations().size();
					for (int j = 0; j < numDgsperElement; j++) {
						if (model.getElementsList().get(i).getDegenerations().get(j).getMaterial().getLabel()
								.equals(materialString)) {
							Escrita = String.valueOf(model.getElementsList().get(i).getDegenerations().get(j)
									.getRepresentation().getCartesianCoords().getX());
							bw.write(Escrita);
							bw.write("    ");
							Escrita = String.valueOf(model.getElementsList().get(i).getDegenerations().get(j)
									.getRepresentation().getCartesianCoords().getY());
							;
							bw.write(Escrita);
							bw.newLine();
						}
					}
				}
				bw.close();
			}
		} catch (IOException e) {
			e.printStackTrace();
		}

	}

	private static ArrayList<Double> diametersGeneration() {

		double AreaAgregado = 6183;
		double[] dminan = new double[4];
		// dminan[0] = 9.5;
		// dminan[1] = 19.0;
		// dminan[2] = 25.0;
		// dminan[3] = 37.5;
		dminan[0] = 4.75;
		dminan[1] = 6.3;
		dminan[2] = 9.5;
		dminan[3] = 12.5;
		double dmax = dminan[3];
		ArrayList<Double> d1 = new ArrayList<Double>();
		double AreaTotal1 = 0;
		double alpha = 0.5;
		double contribuicaoanterior = 1;
		double contribuicao;
		double dArea = 0;
		double Areaverificacao = AreaAgregado;

		for (int i = dminan.length - 1; i > 0; i--) {

			if (i == 1) {
				contribuicao = contribuicaoanterior;
			} else {
				contribuicao = 1 - Math.pow(dminan[i - 1], alpha) * Math.pow(dmax, -alpha);
			}

			Areaverificacao = AreaAgregado - contribuicao * AreaAgregado;
			while (AreaAgregado - AreaTotal1 > Areaverificacao) {
				double valor = Math.round((Math.random() * (dminan[i] - dminan[i - 1]) + dminan[i - 1]) * 100)
						* Math.pow(100, -1);
				d1.add(valor);
				dArea = valor;
				AreaTotal1 = AreaTotal1 + dArea * dArea * Math.PI * Math.pow(4, -1);
			}
		}

		d1.add(0.0);

		return d1;

	}

	private static ArrayList<Double> particleSizedForced() {

		ArrayList<Double> d1 = new ArrayList<Double>();

		for (int i = 0; i < 2; i++) {
			d1.add(0.2);
		}

		/*
		 * for (int i = 0; i < 3; i++) { d1.add(30.0); }
		 * 
		 * for (int i = 0; i < 25; i++) { d1.add(20.0); }
		 * 
		 * for (int i = 0; i < 50; i++) { d1.add(10.0); }
		 * 
		 * for (int i = 0; i < 50; i++) { d1.add(5.0); }
		 * 
		 * for (int i = 0; i < 2; i++) { d1.add(50.0); }
		 * 
		 * for (int i = 0; i < 3; i++) { d1.add(30.0); }
		 * 
		 * for (int i = 0; i < 25; i++) { d1.add(20.0); }
		 * 
		 * for (int i = 0; i < 50; i++) { d1.add(10.0); }
		 * 
		 * for (int i = 0; i < 50; i++) { d1.add(5.0); }
		 */

		d1.add(0.0);

		return d1;

	}

}