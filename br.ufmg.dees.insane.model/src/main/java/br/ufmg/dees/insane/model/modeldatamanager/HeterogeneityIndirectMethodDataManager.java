package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.materialdescription.PhaseData;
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
	

	public void init() {
	}
	
	/**
	 * Initialization that saves materials randomly in the file in view of a
	 * material that already has a parameter to be considered the default material
	 * of the structure. Randomness does not depend on having the same finite
	 * element type and does not generate a list of all model degenerations. It's
	 * the best idea
	 */
	public void init(ArrayList<PhaseData> phases) {

		ArrayList<Degeneration> sections = new ArrayList<Degeneration>();
		ArrayList<Integer> dgsPerSection = new ArrayList<Integer>();
		int counter = 0;
		
		ListIterator<Degeneration> itSections = this.getModel().getDegenerationsList().listIterator();
		while (itSections.hasNext()) {
			sections.add(itSections.next());
			dgsPerSection.add(counter);
		}
	
		// Counting degenerations per section
		ListIterator<Element> itElms = this.getModel().getElementsList().listIterator();
		while (itElms.hasNext()) {
			Element elm = itElms.next();
			ListIterator<Degeneration> itElmDgs = elm.getDegenerations().listIterator();
			while (itElmDgs.hasNext()) {
				Degeneration elmDg = itElmDgs.next();
				ListIterator<Degeneration> itSections2 = sections.listIterator();
				int cc = 0;
				while (itSections2.hasNext()) {
					Degeneration section = itSections2.next();
					if(elmDg.getOriginalLabel().equals(section.getLabel())) {
						dgsPerSection.set(cc, dgsPerSection.get(cc)+1);
					}
					cc++;
				}
			}
		}

		
		ListIterator<PhaseData> itPhases = phases.listIterator();
		while (itPhases.hasNext()) {
			PhaseData currentPhase = itPhases.next();

			ListIterator<Degeneration> degs = this.getModel().getDegenerationsList().listIterator();		
			Degeneration degReference = null;
			int numberDgs = 0;
			int cc = 0;
			
			while (degs.hasNext()) {
				Degeneration currentDg = degs.next();
				if(currentPhase.getRegionHeterogeneity().equals("All")) {
					numberDgs = dgsPerSection.get(cc) + numberDgs;
				}
				if(currentDg.getOriginalLabel().equals(currentPhase.getRegionHeterogeneity())) {
					numberDgs = dgsPerSection.get(cc);
				}
				if(currentDg.getOriginalLabel().equals(currentPhase.getInclusionPhase())) {
					degReference = currentDg;
				}
				cc++;
			}
			
			// Declaration of the number of elements
			int numberElms = this.getModel().getNumberOfElements();

			double numberDgsForThisPhase = Math.round(currentPhase.getPercentage()* numberDgs);

			while (numberDgsForThisPhase != 0) {
				Random random = new Random();
				// Get a random element
				int randomElm = random.nextInt(numberElms);
				// Get a random degeneration
				int randomElmDg = random
						.nextInt(this.getModel().getElementsList().get(randomElm).getDegenerations().size());
				// Check if the material drawn is still the reference material
				boolean verifyDg = true;	
				if(currentPhase.getRegionHeterogeneity().equals("All")) {
					verifyDg = true;
				}
				else {
					verifyDg = this.getModel().getElementsList().get(randomElm).getDegenerations().get(randomElmDg).getOriginalLabel().equals(currentPhase.getRegionHeterogeneity());
				}
				if (verifyDg) {
					this.getModel().getElementsList().get(randomElm).getDegenerations().get(randomElmDg)
					.setMaterial(degReference.getMaterial());
					this.getModel().getElementsList().get(randomElm).getDegenerations().get(randomElmDg)
					.setOriginalLabel(degReference.getLabel());
					// Decreases the amount of degeneration of this material by 1, as it has been
					// assigned a degeneration now
					numberDgsForThisPhase--;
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

