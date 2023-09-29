package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Random;

/**
 * A class for distributing phases at integration points
 * 
 * @author Matheus Moreno Fortes
 * @since September 2023 (08/09/2023)
 */
public class HeterogeneityIndirectMethodDataManager extends ModelDataManager {

	/**
	 * The constructor of this class..
	 */
	public HeterogeneityIndirectMethodDataManager() {
	}

	/**
	 * The constructor of this class.
	 * 
	 * @param model fem model.
	 */
	public HeterogeneityIndirectMethodDataManager(FemModel model) {
		this.setModel(model);
	}
	
	/**
	 * Initialization that saves materials randomly in the file in view of a
	 * material that already has a parameter to be considered the default material
	 * of the structure. Randomness does not depend on having the same finite
	 * element type and does not generate a list of all model degenerations. It's
	 * the best idea
	 */
	public void init() {

		// Saving all the materials they have in the xml to be distributed. I could do
		// it without saving, but I would have smaller lines of code
		ListIterator<Material> mats = this.getModel().getMaterialsList().listIterator();
		ArrayList<Material> matList = new ArrayList<Material>();

		while (mats.hasNext()) {
			matList.add(mats.next());
		}
		
		// Saving all the sections(type degenrations) they have in the xml to be distributed. I could do
		// it without saving, but I would have smaller lines of code
		ListIterator<Degeneration> degs = this.getModel().getDegenerationsList().listIterator();
		ArrayList<Degeneration> degList = new ArrayList<Degeneration>();

		while (degs.hasNext()) {
			degList.add(degs.next());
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

		// Declaration of the number of degenerations per element
		int numberDgsperElement = this.getModel().getElementsList().get(0).getDegenerations().size();
		// Declaration of the number of elements
		int numberElms = this.getModel().getNumberOfElements();
		// Declaration of the total number of degenerations in the model
		int numberDgs = numberDgsperElement * numberElms;
		// Array that will be used to know how many degenerations there are for each
		// material
		int[] numberDgsForEachPhase = new int[percentagePhase.length];

		// Saving the number of degenerations for each material (Percentage of the
		// material * number of total degenerations)
		for (int i = 1; i < percentagePhase.length; i++) {
			numberDgsForEachPhase[i] = (int) Math.ceil(numberDgs * percentagePhase[i]);
		}

		// A for will be used to go through all the materials that need to be placed in
		// the model other than the reference material
		for (int i = 1; i < numberDgsForEachPhase.length; i++) {
			// While the number of degenerations remaining to be placed is different from 0,
			// the "while" will be done
			while (numberDgsForEachPhase[i] != 0) {
				Random random = new Random();
				// Get a random element
				int randomElm = random.nextInt(numberElms);
				// Get a random degeneration
				int randomElmDg = random
						.nextInt(this.getModel().getElementsList().get(randomElm).getDegenerations().size());
				// Check if the material drawn is still the reference material
				boolean verifyDg = this.getModel().getElementsList().get(randomElm).getDegenerations().get(randomElmDg)
						.getMaterial().getLabel().equals(matList.get(0).getLabel());
				try {
					// If it is the reference material, it will put the new material in it
					if (verifyDg) {
						this.getModel().getElementsList().get(randomElm).getDegenerations().get(randomElmDg)
								.setMaterial(matList.get(i));
						this.getModel().getElementsList().get(randomElm).getDegenerations().get(randomElmDg).setOriginalLabel(degList.get(i).getLabel());
						// Decreases the amount of degeneration of this material by 1, as it has been
						// assigned a degeneration now
						numberDgsForEachPhase[i]--;
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}

		// Printing of results. Need to change method path on other computers
		printPointsMaterial2(this.getModel());
	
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


}

