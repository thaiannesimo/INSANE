package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.materialdescription.FixedAggregates;
import br.ufmg.dees.insane.materialmedia.materialdescription.FullerGranulometry;
import br.ufmg.dees.insane.materialmedia.materialdescription.PhaseData;
import br.ufmg.dees.insane.materialmedia.materialdescription.ShapePhase;
import br.ufmg.dees.insane.materialmedia.materialdescription.ShapePhaseRotatedElipse;
import br.ufmg.dees.insane.materialmedia.materialdescription.ShapePhaseRotatedHexagon;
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
 * @since Augusut 2023 (30/08/2023)
 */
public class SdmpDataManager extends ModelDataManager {

	/**
	 * The constructor of this class..
	 */
	public SdmpDataManager() {
	}

	/**
	 * The constructor of this class.
	 * 
	 * @param model fem model.
	 */
	public SdmpDataManager(FemModel model) {
		this.setModel(model);
	}

	/**
	 * Initialization that saves materials randomly in the file in view of a
	 * material that already has a parameter to be considered the default material
	 * of the structure. Randomness depends on having the same type of finite
	 * element.
	 */
	public void init() {

		// Saving all the materials they have in the xml to be distributed. I could do
		// it without saving, but I would have smaller lines of code
		ListIterator<Material> mats = this.getModel().getMaterialsList().listIterator();
		ArrayList<Material> matList = new ArrayList<Material>();

		while (mats.hasNext()) {
			matList.add(mats.next());
		}

		// Saving all the sections(type degenrations) they have in the xml to be
		// distributed. I could do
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
			// printPointsMaterial2(this.getModel());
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
				// Raffle a number that will be used to get the element index and its
				// degeneration. It is necessary to add 1 so as not to generate negative indices
				Random random = new Random();
				// It is being considered that all elements have the same number of
				// degenerations. So the element tag can be the previously drawn number divided
				// by the number of degenerations per element and subtract 1 from this result.
				// The subtraction of 1 is for java to return to index 0
				int randomDg = random.nextInt(numberDgs) + 1;
				int randomElm = (int) (Math.ceil(randomDg * Math.pow(numberDgsperElement, -1)) - 1);
				int randomElmDg = randomDg - (randomElm) * numberDgsperElement - 1;
				// Check if the material drawn is still the reference material
				boolean verifyDg = this.getModel().getElementsList().get(randomElm).getDegenerations().get(randomElmDg)
						.getMaterial().getLabel().equals(matList.get(0).getLabel());
				try {
					// If it is the reference material, it will put the new material in it
					if (verifyDg) {
						this.getModel().getElementsList().get(randomElm).getDegenerations().get(randomElmDg)
								.setMaterial(matList.get(i));
						this.getModel().getElementsList().get(randomElm).getDegenerations().get(randomElmDg)
								.setOriginalLabel(degList.get(i).getLabel());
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

	/**
	 * Initialization that saves materials randomly in the file in view of a
	 * material that already has a parameter to be considered the default material
	 * of the structure. The randomness does not depend on having the same type of
	 * finite element, but it generates a list with all the degenerations of the
	 * model.
	 */
	public void init2() {

		// Saving all the materials they have in the xml to be distributed. I could do
		// it without saving, but I would have smaller lines of code
		ListIterator<Material> mats = this.getModel().getMaterialsList().listIterator();
		ArrayList<Material> matList = new ArrayList<Material>();

		while (mats.hasNext()) {
			matList.add(mats.next());
		}

		// Saving all the sections(type degenrations) they have in the xml to be
		// distributed. I could do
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

		// intialize ArrayList of Degenerations

		// Here degListTags is an ArrayList of ArrayLists of tags (element and position
		// in element) for Degenerations
		ArrayList<ArrayList<Integer>> degListTags = new ArrayList<ArrayList<Integer>>();

		// Array with index of elements
		ArrayList<Integer> degListTagElement = new ArrayList<Integer>();
		// Array with index of element degenerations
		ArrayList<Integer> degListTagPositioninElement = new ArrayList<Integer>();

		// Write all existing element indices and degenerations
		ListIterator<Element> elms3 = this.getModel().getElementsList().listIterator();
		int numberElem = 0;
		while (elms3.hasNext()) {
			int position = 0;
			Element elm = elms3.next();
			ListIterator<Degeneration> elmDgs = elm.getDegenerations().listIterator();
			while (elmDgs.hasNext()) {
				elmDgs.next();
				degListTagElement.add(numberElem);
				degListTagPositioninElement.add(position);
				position++;
			}
			numberElem++;
		}

		// Saving arrays of element indices and degenerations in the total array
		degListTags.add(degListTagElement);
		degListTags.add(degListTagPositioninElement);

		// Declaration of the total number of degenerations in the model
		int numberDgs = degListTags.get(0).size();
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
			while (numberDgsForEachPhase[i] != 0) {

				// Raffle a number that will be used to get the element index and its
				// degeneration. It is necessary to add 1 so as not to generate negative indices
				Random random = new Random();
				// Draws a degeneration from the list of possible degenerations
				int randomDg = random.nextInt(degListTags.get(0).size());
				// Get the element index of this degeneration
				int randomElm = degListTags.get(0).get(randomDg);
				// Get the index of the degeneration within the element of that degeneration
				int randomElmDg = degListTags.get(1).get(randomDg);

				// Assigns phase "i" material to this degeneration.

				this.getModel().getElementsList().get(randomElm).getDegenerations().get(randomElmDg)
						.setMaterial(matList.get(i));
				this.getModel().getElementsList().get(randomElm).getDegenerations().get(randomElmDg)
						.setOriginalLabel(degList.get(i).getLabel());

				// Removes this degeneration from the list of possible degenerations
				degListTags.get(0).remove(randomDg);
				degListTags.get(1).remove(randomDg);

				// Decreases the amount of degeneration of this material by 1, as it has been
				// assigned a degeneration now
				numberDgsForEachPhase[i]--;

			}
		}

		// Printing of results. Need to change method path on other computers
		printPointsMaterial2(this.getModel());

	}

	/**
	 * Initialization that saves materials randomly in the file in view of a
	 * material that already has a parameter to be considered the default material
	 * of the structure. Randomness does not depend on having the same finite
	 * element type and does not generate a list of all model degenerations. It's
	 * the best idea
	 */
	public void init3() {

		// Saving all the materials they have in the xml to be distributed. I could do
		// it without saving, but I would have smaller lines of code
		ListIterator<Material> mats = this.getModel().getMaterialsList().listIterator();
		ArrayList<Material> matList = new ArrayList<Material>();

		while (mats.hasNext()) {
			matList.add(mats.next());
		}

		// Saving all the sections(type degenrations) they have in the xml to be
		// distributed. I could do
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
						this.getModel().getElementsList().get(randomElm).getDegenerations().get(randomElmDg)
								.setOriginalLabel(degList.get(i).getLabel());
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

	/**
	 * Initialization that relies on having only two materials, one being the matrix
	 * assigned to everything and the other being the aggregates. Like init2 it
	 * generates a list of all degenerations. Overlap check by checking whether any
	 * material in the "radius" of your aggregate has already been assigned.
	 */
	public void init4() {

		ListIterator<Material> mats = this.getModel().getMaterialsList().listIterator();
		ArrayList<Material> matList = new ArrayList<Material>();

		while (mats.hasNext()) {
			matList.add(mats.next());
		}

		// Saving all the sections(type degenrations) they have in the xml to be
		// distributed. I could do
		// it without saving, but I would have smaller lines of code
		ListIterator<Degeneration> degs = this.getModel().getDegenerationsList().listIterator();
		ArrayList<Degeneration> degList = new ArrayList<Degeneration>();

		while (degs.hasNext()) {
			degList.add(degs.next());
		}

		// Here degListTags is an ArrayList of ArrayLists of tags (element and position
		// in element) for Degenerations
		ArrayList<ArrayList<Integer>> degListTags = new ArrayList<ArrayList<Integer>>();
		// Array with index of elements
		ArrayList<Integer> degListTagElement = new ArrayList<Integer>();
		// Array with index of element degenerations
		ArrayList<Integer> degListTagPositioninElement = new ArrayList<Integer>();

		// Write all existing element indices and degenerations
		ListIterator<Element> elms3 = this.getModel().getElementsList().listIterator();
		int numberElem = 0;
		while (elms3.hasNext()) {
			int position = 0;
			Element elm = elms3.next();
			ListIterator<Degeneration> elmDgs = elm.getDegenerations().listIterator();
			while (elmDgs.hasNext()) {
				elmDgs.next();
				degListTagElement.add(numberElem);
				degListTagPositioninElement.add(position);
				position++;
			}
			numberElem++;
		}

		degListTags.add(degListTagElement);
		degListTags.add(degListTagPositioninElement);

		// Array with size of diameters generated by the Take method or forced sizes
		// ArrayList<Double> diameters = diametersGeneration();
		ArrayList<Double> diameters = diametersForced();

		ListIterator<Double> diametersIterator = diameters.listIterator();
		double d1 = diametersIterator.next();
		while (diametersIterator.hasNext()) {

			// Variable that will be used to check whether or not the aggregate can be
			// assigned to this position. If true it can, not otherwise.
			boolean oktoput = true;

			Random random = new Random();
			int randomDg = random.nextInt(degListTags.get(0).size());
			int randomElm = degListTags.get(0).get(randomDg);
			int randomElmDg = degListTags.get(1).get(randomDg);
			Degeneration randomDgchosen = this.getModel().getElementsList().get(randomElm).getDegenerations()
					.get(randomElmDg);

			ArrayList<ArrayList<Integer>> degListTagsDiameter = new ArrayList<ArrayList<Integer>>();
			ArrayList<Integer> degListTagElementDiameter = new ArrayList<Integer>();
			ArrayList<Integer> degListTagPositioninElementDiameter = new ArrayList<Integer>();

			// Going through all the elements and degenerations to check if at any point the
			// aggregate around the new diameter to be placed has already been assigned
			ListIterator<Element> elms4 = this.getModel().getElementsList().listIterator();
			while (elms4.hasNext()) {
				Element elm = elms4.next();
				ListIterator<Degeneration> elmDgs = elm.getDegenerations().listIterator();
				while (elmDgs.hasNext()) {
					Degeneration current = elmDgs.next();
					double dist = randomDgchosen.getRepresentation().getCartesianCoords()
							.distance(current.getRepresentation().getCartesianCoords());
					// Checking whether the point is within the aggregate region
					if (dist <= (d1 * Math.pow(2, -1))) {
						boolean verifyDg = this.getModel().getElementsList().get(elms4.nextIndex() - 1)
								.getDegenerations().get(elmDgs.nextIndex() - 1).getMaterial().getLabel()
								.equals(matList.get(0).getLabel());
						degListTagElementDiameter.add(elms4.nextIndex() - 1);
						degListTagPositioninElementDiameter.add(elmDgs.nextIndex() - 1);
						// Checking whether any point within the region of the new aggregate had already
						// been assigned to it
						if (!verifyDg) {
							oktoput = false;
							// 3 vezes continue tem como?
						}
					}
					if (!oktoput) {
						break;
					}
				}
				if (!oktoput) {
					break;
				}
			}

			// Return to while to repeat the process if any point found has already been
			// assigned to the aggregate
			if (!oktoput) {
				continue;
			}

			// Add tags for the elements and degenerations to which the aggregate will be
			// assigned
			degListTagsDiameter.add(degListTagElementDiameter);
			degListTagsDiameter.add(degListTagPositioninElementDiameter);

			// Go through all elements and degenerations where the aggregate will be
			// assigned to the analysis diameter and actually assign
			for (int i = 0; i < degListTagElementDiameter.size(); i++) {
				int ElmDiameter = degListTagsDiameter.get(0).get(i);
				int ElmDgDiameter = degListTagsDiameter.get(1).get(i);
				this.getModel().getElementsList().get(ElmDiameter).getDegenerations().get(ElmDgDiameter)
						.setMaterial(matList.get(1));
				this.getModel().getElementsList().get(ElmDiameter).getDegenerations().get(ElmDgDiameter)
						.setOriginalLabel(degList.get(1).getLabel());
			}
			d1 = diametersIterator.next();
		}

		// Printing of results. Need to change method path on other computers
		printPointsMaterial2(this.getModel());

	}

	/**
	 * Initialization that relies on having only two materials, one being the matrix
	 * assigned to everything and the other being the aggregates. Like init2 it
	 * generates a list of all degenerations. Overlap check through radius distance
	 * of a sphere.
	 */
	public void init5() {

		ListIterator<Material> mats = this.getModel().getMaterialsList().listIterator();
		ArrayList<Material> matList = new ArrayList<Material>();

		while (mats.hasNext()) {
			matList.add(mats.next());
		}

		// Saving all the sections(type degenrations) they have in the xml to be
		// distributed. I could do
		// it without saving, but I would have smaller lines of code
		ListIterator<Degeneration> degs = this.getModel().getDegenerationsList().listIterator();
		ArrayList<Degeneration> degList = new ArrayList<Degeneration>();

		while (degs.hasNext()) {
			degList.add(degs.next());
		}

		// intialize ArrayList of Degenerations

		// Here degListTags is an ArrayList of ArrayLists of tags (element and position
		// in element) for Degenerations
		ArrayList<ArrayList<Integer>> degListTags = new ArrayList<ArrayList<Integer>>();
		// Array with index of elements
		ArrayList<Integer> degListTagElement = new ArrayList<Integer>();
		// Array with index of element degenerations
		ArrayList<Integer> degListTagPositioninElement = new ArrayList<Integer>();

		ListIterator<Element> elms3 = this.getModel().getElementsList().listIterator();
		int numberElem = 0;
		while (elms3.hasNext()) {
			int position = 0;
			Element elm = elms3.next();
			ListIterator<Degeneration> elmDgs = elm.getDegenerations().listIterator();
			while (elmDgs.hasNext()) {
				elmDgs.next();
				degListTagElement.add(numberElem);
				degListTagPositioninElement.add(position);
				position++;
			}
			numberElem++;
		}

		degListTags.add(degListTagElement);
		degListTags.add(degListTagPositioninElement);

		// Array with size of diameters generated by the Take method or forced sizes
		// ArrayList<Double> diameters = diametersGeneration();
		ArrayList<Double> diameters = diametersForced();

		// Placed diameter centers (positions)
		ArrayList<Degeneration> centerDiameters = new ArrayList<Degeneration>();
		// Placed diameters
		ArrayList<Double> placedDiameters = new ArrayList<Double>();

		ListIterator<Double> diametersIterator = diameters.listIterator();
		double d1 = diametersIterator.next();
		while (diametersIterator.hasNext()) {
			// Variable that will be used to check whether or not the aggregate can be
			// assigned to this position. If true it can, not otherwise.
			boolean oktoput = true;

			Random random = new Random();
			int randomDg = random.nextInt(degListTags.get(0).size());
			int randomElm = degListTags.get(0).get(randomDg);
			int randomElmDg = degListTags.get(1).get(randomDg);
			Degeneration randomDgchosen = this.getModel().getElementsList().get(randomElm).getDegenerations()
					.get(randomElmDg);

			ArrayList<ArrayList<Integer>> degListTagsDiameter = new ArrayList<ArrayList<Integer>>();
			ArrayList<Integer> degListTagElementDiameter = new ArrayList<Integer>();
			ArrayList<Integer> degListTagPositioninElementDiameter = new ArrayList<Integer>();

			ListIterator<Degeneration> cD = centerDiameters.listIterator();

			// Checking that a previously placed aggregate is not overlapping the new
			// aggregate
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

			// Going through all the degenerations and recording the points that will be
			// assigned aggregates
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

			// Go through all elements and degenerations where the aggregate will be
			// assigned to the analysis diameter and actually assign
			for (int i = 0; i < degListTagElementDiameter.size(); i++) {
				int ElmDiameter = degListTagsDiameter.get(0).get(i);
				int ElmDgDiameter = degListTagsDiameter.get(1).get(i);
				this.getModel().getElementsList().get(ElmDiameter).getDegenerations().get(ElmDgDiameter)
						.setMaterial(matList.get(1));
				this.getModel().getElementsList().get(ElmDiameter).getDegenerations().get(ElmDgDiameter)
						.setOriginalLabel(degList.get(1).getLabel());
			}
			centerDiameters.add(randomDgchosen);
			placedDiameters.add(d1);
			d1 = diametersIterator.next();
		}

		// Printing of results. Need to change method path on other computers
		printPointsMaterial2(this.getModel());

	}

	/**
	 * Initialization that relies on having only two materials, one being the matrix
	 * assigned to everything and the other being the aggregates. Like init3, it
	 * doesn't need to generate a list of all degenerations. Overlap check through
	 * radius distance of a sphere.
	 */
	public void init6() {

		// Saving all the materials they have in the xml to be distributed. I could do
		// it without saving, but I would have smaller lines of code
		ListIterator<Material> mats = this.getModel().getMaterialsList().listIterator();
		ArrayList<Material> matList = new ArrayList<Material>();

		while (mats.hasNext()) {
			matList.add(mats.next());
		}

		// Saving all the sections(type degenrations) they have in the xml to be
		// distributed. I could do
		// it without saving, but I would have smaller lines of code
		ListIterator<Degeneration> degs = this.getModel().getDegenerationsList().listIterator();
		ArrayList<Degeneration> degList = new ArrayList<Degeneration>();

		while (degs.hasNext()) {
			degList.add(degs.next());
		}

		// Declaration of the number of elements
		int numberElms = this.getModel().getNumberOfElements();

		// Array with size of diameters generated by the Take method or forced sizes
		// ArrayList<Double> diameters = diametersGeneration();
		ArrayList<Double> diameters = particleSizedForced();

		// Placed diameter centers (positions)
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

			// Checking that a previously placed aggregate is not overlapping the new
			// aggregate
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

			// Going through all the degenerations and recording the points that will be
			// assigned aggregates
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

			// Go through all elements and degenerations where the aggregate will be
			// assigned to the analysis diameter and actually assign
			for (int i = 0; i < degListTagElementDiameter.size(); i++) {
				int ElmDiameter = degListTagsDiameter.get(0).get(i);
				int ElmDgDiameter = degListTagsDiameter.get(1).get(i);
				this.getModel().getElementsList().get(ElmDiameter).getDegenerations().get(ElmDgDiameter)
						.setMaterial(matList.get(1));
				this.getModel().getElementsList().get(ElmDiameter).getDegenerations().get(ElmDgDiameter)
						.setOriginalLabel(degList.get(1).getLabel());
			}
			centerDiameters.add(randomDgchosen);
			placedDiameters.add(d1);
			d1 = diametersIterator.next();
		}

		// Printing of results. Need to change method path on other computers
		printPointsMaterial2(this.getModel());

	}

	/**
	 * Initialization that relies on having only two materials, one being the matrix
	 * assigned to everything and the other being the aggregates. Like init3, it
	 * doesn't need to generate a list of all degenerations. Overlap check by
	 * checking whether any material in the "radius" of your aggregate has already
	 * been assigned.
	 */
	public void init7() {

		ListIterator<Material> mats = this.getModel().getMaterialsList().listIterator();
		ArrayList<Material> matList = new ArrayList<Material>();

		while (mats.hasNext()) {
			matList.add(mats.next());
		}

		// Saving all the sections(type degenrations) they have in the xml to be
		// distributed. I could do
		// it without saving, but I would have smaller lines of code
		ListIterator<Degeneration> degs = this.getModel().getDegenerationsList().listIterator();
		ArrayList<Degeneration> degList = new ArrayList<Degeneration>();

		while (degs.hasNext()) {
			degList.add(degs.next());
		}

		// Declaration of the number of elements
		int numberElms = this.getModel().getNumberOfElements();

		ArrayList<Double> diameters = particleSizedForced();
		// ArrayList<Double> diameters = diametersForced();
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

			ListIterator<Element> elms4 = this.getModel().getElementsList().listIterator();
			while (elms4.hasNext()) {
				Element elm = elms4.next();
				ListIterator<Degeneration> elmDgs = elm.getDegenerations().listIterator();
				while (elmDgs.hasNext()) {
					Degeneration current = elmDgs.next();
					boolean pertence = elipse(randomDgchosen, current, d1 * Math.pow(2, -1));

					if (pertence) {
						boolean verifyDg = this.getModel().getElementsList().get(elms4.nextIndex() - 1)
								.getDegenerations().get(elmDgs.nextIndex() - 1).getMaterial().getLabel()
								.equals(matList.get(0).getLabel());
						degListTagElementDiameter.add(elms4.nextIndex() - 1);
						degListTagPositioninElementDiameter.add(elmDgs.nextIndex() - 1);
						if (!verifyDg) {
							oktoput = false;
							// 3 vezes continue tem como?
						}
					}
				}
			}

			if (!oktoput) {
				continue;
			}

			degListTagsDiameter.add(degListTagElementDiameter);
			degListTagsDiameter.add(degListTagPositioninElementDiameter);

			for (int i = 0; i < degListTagElementDiameter.size(); i++) {
				int ElmDiameter = degListTagsDiameter.get(0).get(i);
				int ElmDgDiameter = degListTagsDiameter.get(1).get(i);
				this.getModel().getElementsList().get(ElmDiameter).getDegenerations().get(ElmDgDiameter)
						.setMaterial(matList.get(1));
				this.getModel().getElementsList().get(ElmDiameter).getDegenerations().get(ElmDgDiameter)
						.setOriginalLabel(degList.get(1).getLabel());
			}
			d1 = diametersIterator.next();
			printPointsMaterial2(this.getModel());
		}

		// Printing of results. Need to change method path on other computers
		printPointsMaterial2(this.getModel());

	}

	/**
	 * Initialization that relies on having only two materials, one being the matrix
	 * assigned to everything and the other being the aggregates. Like init3, it
	 * doesn't need to generate a list of all degenerations. Overlap check through
	 * radius distance of a sphere.Checks whether the aggregate to be assigned would
	 * not take a point outside the domain
	 */
	public void init8() {

		// Saving all the materials they have in the xml to be distributed. I could do
		// it without saving, but I would have smaller lines of code
		ListIterator<Material> mats = this.getModel().getMaterialsList().listIterator();
		ArrayList<Material> matList = new ArrayList<Material>();

		while (mats.hasNext()) {
			matList.add(mats.next());
		}

		// Saving all the sections(type degenrations) they have in the xml to be
		// distributed. I could do
		// it without saving, but I would have smaller lines of code
		ListIterator<Degeneration> degs = this.getModel().getDegenerationsList().listIterator();
		ArrayList<Degeneration> degList = new ArrayList<Degeneration>();

		while (degs.hasNext()) {
			degList.add(degs.next());
		}

		// Declaration of the number of elements
		int numberElms = this.getModel().getNumberOfElements();

		ArrayList<Double> diameters = diametersGeneration();
		// ArrayList<Double> diameters = particleSizedForced();

		// Placed diameter centers
		ArrayList<Degeneration> centerDiameters = new ArrayList<Degeneration>();
		// Placed diameters
		ArrayList<Double> placedDiameters = new ArrayList<Double>();

		ListIterator<Double> diametersIterator = diameters.listIterator();

		double d1 = diametersIterator.next();
		while (diametersIterator.hasNext()) {

			// Variable to check whether the aggregate is cutting the domain or not. If
			// false it is within the domain without cutting it. If true, it cuts the domain
			boolean oktoput = true;

			// Variable that will be used to check whether or not the aggregate can be
			// assigned to this position. If true it can, not otherwise.
			boolean outDomain = false;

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

			outDomain = confirmDomain(randomDgchosen, d1);

			if (outDomain) {
				continue;
			}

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
				this.getModel().getElementsList().get(ElmDiameter).getDegenerations().get(ElmDgDiameter)
						.setOriginalLabel(degList.get(1).getLabel());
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
	 * Same as initialization 8 but now it only generates heterogeneity in one
	 * region
	 */
	public void init9() {

		// Saving all the materials they have in the xml to be distributed. I could do
		// it without saving, but I would have smaller lines of code
		ListIterator<Material> mats = this.getModel().getMaterialsList().listIterator();
		ArrayList<Material> matList = new ArrayList<Material>();

		while (mats.hasNext()) {
			matList.add(mats.next());
		}

		// Saving all the sections(type degenrations) they have in the xml to be
		// distributed. I could do
		// it without saving, but I would have smaller lines of code
		ListIterator<Degeneration> degs = this.getModel().getDegenerationsList().listIterator();
		ArrayList<Degeneration> degList = new ArrayList<Degeneration>();

		while (degs.hasNext()) {
			degList.add(degs.next());
		}

		// Declaration of the number of elements
		int numberElms = this.getModel().getNumberOfElements();

		//ArrayList<Double> diameters = diametersGeneration();
		ArrayList<Double> diameters = particleSizedForced();

		// Placed diameter centers
		ArrayList<Degeneration> centerDiameters = new ArrayList<Degeneration>();
		// Placed diameters
		ArrayList<Double> placedDiameters = new ArrayList<Double>();

		ListIterator<Double> diametersIterator = diameters.listIterator();

		double d1 = diametersIterator.next();
		while (diametersIterator.hasNext()) {
			// Variable to check whether the aggregate is cutting the domain or not. If
			// false it is within the domain without cutting it. If true, it cuts the domain
			boolean oktoput = true;

			// Variable that will be used to check whether or not the aggregate can be
			// assigned to this position. If true it can, not otherwise.
			boolean outDomain = false;

			Random random = new Random();
			// Get a random element
			int randomElm = random.nextInt(numberElms);
			// Get a random degeneration

			// Checking if the drawn element is within Section 1 where aggregates can be
			// assigned. If not, return and do a new draw.
			if (!this.getModel().getElementsList().get(randomElm).getDegenerations().get(0).getOriginalLabel()
					.equals("Section1")) {
				continue;
			}

			int randomElmDg = random
					.nextInt(this.getModel().getElementsList().get(randomElm).getDegenerations().size());

			Degeneration randomDgchosen = this.getModel().getElementsList().get(randomElm).getDegenerations()
					.get(randomElmDg);

			ArrayList<ArrayList<Integer>> degListTagsDiameter = new ArrayList<ArrayList<Integer>>();
			ArrayList<Integer> degListTagElementDiameter = new ArrayList<Integer>();
			ArrayList<Integer> degListTagPositioninElementDiameter = new ArrayList<Integer>();

			ListIterator<Degeneration> cD = centerDiameters.listIterator();

			// Checking if it is in the domain, that is, if the aggregate will not be cut
			outDomain = confirmDomain(randomDgchosen, d1);

			// Checking if it is in the domain, that is, if the aggregate will not be cut
			//if (outDomain) {
				//continue;
			//}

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

					//if (dist <= (d1 * Math.pow(2, -1))) {
					if (elipse(randomDgchosen,current,(d1 * Math.pow(2, -1)))) {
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
				this.getModel().getElementsList().get(ElmDiameter).getDegenerations().get(ElmDgDiameter)
						.setOriginalLabel(degList.get(1).getLabel());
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
	 * Same as initialization 9 but now assigns an interface between matrix and
	 * aggregate. Interface conditioned on an L_interface that needs to be passed
	 */
	public void init10() {

		// Saving all the materials they have in the xml to be distributed. I could do
		// it without saving, but I would have smaller lines of code
		ListIterator<Material> mats = this.getModel().getMaterialsList().listIterator();
		ArrayList<Material> matList = new ArrayList<Material>();

		while (mats.hasNext()) {
			matList.add(mats.next());
		}

		// Saving all the sections(type degenrations) they have in the xml to be
		// distributed. I could do
		// it without saving, but I would have smaller lines of code
		ListIterator<Degeneration> degs = this.getModel().getDegenerationsList().listIterator();
		ArrayList<Degeneration> degList = new ArrayList<Degeneration>();

		while (degs.hasNext()) {
			degList.add(degs.next());
		}

		// Declaration of the number of elements
		int numberElms = this.getModel().getNumberOfElements();

		ArrayList<Double> diameters = diametersGeneration();
		// ArrayList<Double> diameters = particleSizedForced();

		// Placed diameter centers
		ArrayList<Degeneration> centerDiameters = new ArrayList<Degeneration>();
		// Placed diameters
		ArrayList<Double> placedDiameters = new ArrayList<Double>();

		ListIterator<Double> diametersIterator = diameters.listIterator();

		double d1 = diametersIterator.next();

		double l_interface = 12.5 * Math.pow(30, -1);
		while (diametersIterator.hasNext()) {
			boolean oktoput = true;
			boolean outDomain = false;
			Random random = new Random();
			// Get a random element
			int randomElm = random.nextInt(numberElms);
			// Get a random degeneration

			if (this.getModel().getElementsList().get(randomElm).getDegenerations().get(0).getOriginalLabel()
					.equals("Section")) {
				continue;
			}

			int randomElmDg = random
					.nextInt(this.getModel().getElementsList().get(randomElm).getDegenerations().size());

			Degeneration randomDgchosen = this.getModel().getElementsList().get(randomElm).getDegenerations()
					.get(randomElmDg);

			ArrayList<ArrayList<Integer>> degListTagsDiameter = new ArrayList<ArrayList<Integer>>();
			ArrayList<Integer> degListTagElementDiameter = new ArrayList<Integer>();
			ArrayList<Integer> degListTagPositioninElementDiameter = new ArrayList<Integer>();

			ArrayList<ArrayList<Integer>> degListTagsInterface = new ArrayList<ArrayList<Integer>>();
			ArrayList<Integer> degListTagElementInterface = new ArrayList<Integer>();
			ArrayList<Integer> degListTagPositioninElementInterface = new ArrayList<Integer>();

			ListIterator<Degeneration> cD = centerDiameters.listIterator();

			outDomain = confirmDomain(randomDgchosen, d1);

			if (outDomain) {
				continue;
			}

			while (cD.hasNext()) {
				Degeneration current = cD.next();
				double dist = randomDgchosen.getRepresentation().getCartesianCoords()
						.distance(current.getRepresentation().getCartesianCoords());
				double d2 = placedDiameters.get(cD.nextIndex() - 1);
				if (dist <= ((d1 * Math.pow(2, -1)) + (d2 * Math.pow(2, -1)) + 2 * l_interface)) {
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

					if ((d1 * Math.pow(2, -1)) < dist && dist <= ((d1 * Math.pow(2, -1)) + l_interface)) {
						degListTagElementInterface.add(elms4.nextIndex() - 1);
						degListTagPositioninElementInterface.add(elmDgs.nextIndex() - 1);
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
				this.getModel().getElementsList().get(ElmDiameter).getDegenerations().get(ElmDgDiameter)
						.setOriginalLabel(degList.get(1).getLabel());
			}

			degListTagsInterface.add(degListTagElementInterface);
			degListTagsInterface.add(degListTagPositioninElementInterface);

			for (int i = 0; i < degListTagElementInterface.size(); i++) {
				int ElmDiameter = degListTagsInterface.get(0).get(i);
				int ElmDgDiameter = degListTagsInterface.get(1).get(i);
				this.getModel().getElementsList().get(ElmDiameter).getDegenerations().get(ElmDgDiameter)
						.setMaterial(matList.get(2));
				this.getModel().getElementsList().get(ElmDiameter).getDegenerations().get(ElmDgDiameter)
						.setOriginalLabel(degList.get(2).getLabel());
			}

			centerDiameters.add(randomDgchosen);
			placedDiameters.add(d1);
			d1 = diametersIterator.next();
			printPointsMaterial2(this.getModel());
		}

		// Printing of results. Need to change method path on other computers
		printPointsMaterial2(this.getModel());

	}
	
	/**
	 * Same as initialization 8 but now it only generates heterogeneity in one
	 * region
	 */
	public void initPhases(ArrayList<PhaseData> phases) {

		// Placed diameter centers
		ArrayList<Degeneration> centerDiametersIP = new ArrayList<Degeneration>();
		// Placed diameters
		ArrayList<Double> placedDiametersIP = new ArrayList<Double>();
		
		ListIterator<PhaseData> itPhases = phases.listIterator();
		while (itPhases.hasNext()) {
			PhaseData currentPhase = itPhases.next();

			
			ListIterator<Degeneration> degs = this.getModel().getDegenerationsList().listIterator();		
			Degeneration degReference = null;
			
			while (degs.hasNext()) {
				Degeneration currentDg = degs.next();
				if(currentDg.getOriginalLabel().equals(currentPhase.getInclusionPhase())) {
					degReference = currentDg;
				}
			}
			
			// Declaration of the number of elements
			int numberElms = this.getModel().getNumberOfElements();

			ArrayList<Double> diameters = currentPhase.sizeGeneration();

			ListIterator<Double> diametersIterator = diameters.listIterator();

			double d1 = diametersIterator.next();
			while (diametersIterator.hasNext()) {
				// Variable to check whether the aggregate is cutting the domain or not. If
				// false it is within the domain without cutting it. If true, it cuts the domain
				boolean oktoput = true;

				// Variable that will be used to check whether or not the aggregate can be
				// assigned to this position. If true it can, not otherwise.
				boolean outDomain = false;

				Random random = new Random();
				// Get a random element
				int randomElm = random.nextInt(numberElms);
				// Get a random degeneration
		
				// Checking if the drawn element is in the Section that can have a draw, where
				// the aggregates can be assigned. If not, go back and do a new draw.
				if(this.getModel().getElementsList().get(randomElm).getDegenerations().get(0).getRegionDefinition().equals("Heterogeneity")) {
					continue;
				}
				
				// Checking if the drawn element is in the Section that can have a draw, where
				// the aggregates can be assigned. If not, go back and do a new draw.
				if(currentPhase.getMatrixPhase().equals("All")) {
				}
				else {
					if (!(this.getModel().getElementsList().get(randomElm).getDegenerations().get(0).getOriginalLabel()
							.equals(currentPhase.getMatrixPhase()))) {
						continue;
					}
				}

				int randomElmDg = random
						.nextInt(this.getModel().getElementsList().get(randomElm).getDegenerations().size());

				Degeneration randomDgchosen = this.getModel().getElementsList().get(randomElm).getDegenerations()
						.get(randomElmDg);

				ArrayList<ArrayList<Integer>> degListTagsDiameter = new ArrayList<ArrayList<Integer>>();
				ArrayList<Integer> degListTagElementDiameter = new ArrayList<Integer>();
				ArrayList<Integer> degListTagPositioninElementDiameter = new ArrayList<Integer>();

				ListIterator<Degeneration> cD = centerDiametersIP.listIterator();

				// Checking if it is in the domain, that is, if the aggregate will not be cut
				//outDomain = confirmDomain(randomDgchosen, d1);

				// Checking if it is in the domain, that is, if the aggregate will not be cut
				if (outDomain) {
					continue;
				}

				while (cD.hasNext()) {
					Degeneration current = cD.next();
								
					double dist = randomDgchosen.getRepresentation().getCartesianCoords()
							.distance(current.getRepresentation().getCartesianCoords());
						
					double d2 = placedDiametersIP.get(cD.nextIndex() - 1);
					if (dist <= ((d1 * Math.pow(2, -1)) + (d2 * Math.pow(2, -1)))) {
						oktoput = false;
					}
				}

				if (!oktoput) {
					continue;
				}

			    if(currentPhase.getShapePhase() instanceof ShapePhaseRotatedHexagon) {
				    Random randomNumber = new Random();
				    int value = randomNumber.nextInt(181);
				    double doubleValue = value;
			    	currentPhase.getShapePhase().setRandomNumber(doubleValue);
			    }
			    if(currentPhase.getShapePhase() instanceof ShapePhaseRotatedElipse) {
				    Random randomNumber = new Random();
				    int value = randomNumber.nextInt(181);
				    double doubleValue = value;
			    	currentPhase.getShapePhase().setRandomNumber(doubleValue);
			    }
				
				ListIterator<Element> elms4 = this.getModel().getElementsList().listIterator();
				while (elms4.hasNext()) {
					Element elm = elms4.next();
					ListIterator<Degeneration> elmDgs = elm.getDegenerations().listIterator();
					while (elmDgs.hasNext()) {
						Degeneration current = elmDgs.next();
						if (currentPhase.getShapePhase().inShapePhase(randomDgchosen, current, d1)) {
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
							.setMaterial(degReference.getMaterial());
					this.getModel().getElementsList().get(ElmDiameter).getDegenerations().get(ElmDgDiameter)
							.setOriginalLabel(degReference.getLabel());
				}
				centerDiametersIP.add(randomDgchosen);
				placedDiametersIP.add(d1);
				d1 = diametersIterator.next();
			}
		}

		// Printing of results. Need to change method path on other computers
		//printPointsMaterial2(this.getModel());

	}

	/**
	 * Same as initialization 8 but now it only generates heterogeneity in one
	 * region
	 */
	public void initPhases2(ArrayList<PhaseData> phases) {

		int countDistribuctionOrder = 1;
		
		ListIterator<PhaseData> itPhases1 = phases.listIterator();
		while (itPhases1.hasNext()) {
		
		itPhases1.next();
			
		ListIterator<PhaseData> itPhases2 = phases.listIterator();
		while (itPhases2.hasNext()) {
			PhaseData currentPhase = itPhases2.next();
			
			if(countDistribuctionOrder == currentPhase.getDistribuctionOrder()) {

		    countDistribuctionOrder++;
				
			ListIterator<Degeneration> degs = this.getModel().getDegenerationsList().listIterator();		
			Degeneration degReference = null;
			
			while (degs.hasNext()) {
				Degeneration currentDg = degs.next();
				if(currentDg.getOriginalLabel().equals(currentPhase.getInclusionPhase())) {
					degReference = currentDg;
				}
			}
			
			// Declaration of the number of elements
			int numberElms = this.getModel().getNumberOfElements();

			ArrayList<Double> diameters = currentPhase.sizeGeneration();

			ListIterator<Double> diametersIterator = diameters.listIterator();

			double d1 = diametersIterator.next();
			while (diametersIterator.hasNext()) {
				// Variable to check whether the aggregate is cutting the domain or not. If
				// false it is within the domain without cutting it. If true, it cuts the domain
				boolean oktoput = true;

				// Variable that will be used to check whether or not the aggregate can be
				// assigned to this position. If true it can, not otherwise.
				boolean outDomain = false;

				Random random = new Random();
				// Get a random element
				int randomElm = random.nextInt(numberElms);
				// Get a random degeneration
				
				// Checking if the drawn element is in the Section that can have a draw, where
				// the aggregates can be assigned. If not, go back and do a new draw.
				if(!(this.getModel().getElementsList().get(randomElm).getDegenerations().get(0).getRegionDefinition().equals("Heterogeneity"))) {
					continue;
				}

				// Checking if the drawn element is in the Section that can have a draw, where
				// the aggregates can be assigned. If not, go back and do a new draw.
				if(currentPhase.getMatrixPhase().equals("All")) {
				}
				else {
					if (!(this.getModel().getElementsList().get(randomElm).getDegenerations().get(0).getOriginalLabel()
							.equals(currentPhase.getMatrixPhase()))) {
						continue;
					}
				}

				int randomElmDg = random
						.nextInt(this.getModel().getElementsList().get(randomElm).getDegenerations().size());

				Degeneration randomDgchosen = this.getModel().getElementsList().get(randomElm).getDegenerations()
						.get(randomElmDg);

				ArrayList<ArrayList<Integer>> degListTagsDiameter = new ArrayList<ArrayList<Integer>>();
				ArrayList<Integer> degListTagElementDiameter = new ArrayList<Integer>();
				ArrayList<Integer> degListTagPositioninElementDiameter = new ArrayList<Integer>();

				// Checking if it is in the domain, that is, if the aggregate will not be cut
				outDomain = confirmDomain(randomDgchosen, d1);

				// Checking if it is in the domain, that is, if the aggregate will not be cut
				if (outDomain) {
					continue;
				}		

			    if(currentPhase.getShapePhase() instanceof ShapePhaseRotatedHexagon) {
				    Random randomNumber = new Random();
				    int value = randomNumber.nextInt(181);
				    double doubleValue = value;
			    	currentPhase.getShapePhase().setRandomNumber(doubleValue);
			    }
			    if(currentPhase.getShapePhase() instanceof ShapePhaseRotatedElipse) {
				    Random randomNumber = new Random();
				    int value = randomNumber.nextInt(181);
				    double doubleValue = value;
			    	currentPhase.getShapePhase().setRandomNumber(doubleValue);
			    }
			    			    
				ListIterator<Element> elms4 = this.getModel().getElementsList().listIterator();
				while (elms4.hasNext()) {
					Element elm = elms4.next();
					ListIterator<Degeneration> elmDgs = elm.getDegenerations().listIterator();
					while (elmDgs.hasNext()) {
						Degeneration current = elmDgs.next();
						if (currentPhase.getShapePhase().inShapePhase(randomDgchosen, current, d1)) {
							boolean verifyDg;
							if(currentPhase.getMatrixPhase().equals("All")) {
								verifyDg = current.getOriginalLabel().equals(currentPhase.getInclusionPhase());
								if (verifyDg) {
									oktoput = false;
									continue;
								}
							}
							else {
								verifyDg = current.getOriginalLabel().equals(currentPhase.getMatrixPhase());
								if (!verifyDg) {
									oktoput = false;
									continue;
								}
							}
							degListTagElementDiameter.add(elms4.nextIndex() - 1);
							degListTagPositioninElementDiameter.add(elmDgs.nextIndex() - 1);
						}
					}
					if (!oktoput) {
						continue;
					}		
				}
							
				if (!oktoput) {
					continue;
				}	

				degListTagsDiameter.add(degListTagElementDiameter);
				degListTagsDiameter.add(degListTagPositioninElementDiameter);

				for (int i = 0; i < degListTagElementDiameter.size(); i++) {
					int ElmDiameter = degListTagsDiameter.get(0).get(i);
					int ElmDgDiameter = degListTagsDiameter.get(1).get(i);
					this.getModel().getElementsList().get(ElmDiameter).getDegenerations().get(ElmDgDiameter)
							.setMaterial(degReference.getMaterial());
					this.getModel().getElementsList().get(ElmDiameter).getDegenerations().get(ElmDgDiameter)
							.setOriginalLabel(degReference.getLabel());
				}

				d1 = diametersIterator.next();
			}
		}
		}
		}

		// Printing of results. Need to change method path on other computers
		//printPointsMaterial2(this.getModel());

	}

	
	
	/**
	 * Same as initialization 8 but now it only generates heterogeneity in one
	 * region
	 */
	public void initPhases3(ArrayList<PhaseData> phases) {
	
		ListIterator<PhaseData> itPhases = phases.listIterator();
		while (itPhases.hasNext()) {
			PhaseData currentPhase = itPhases.next();
	
			
			ListIterator<Degeneration> degs = this.getModel().getDegenerationsList().listIterator();		
			Degeneration degReference = null;
			
			while (degs.hasNext()) {
				Degeneration currentDg = degs.next();
				if(currentDg.getOriginalLabel().equals(currentPhase.getInclusionPhase())) {
					degReference = currentDg;
				}
			}
			
			// Declaration of the number of elements
			int numberElms = this.getModel().getNumberOfElements();
	
			ArrayList<Double> diameters = currentPhase.sizeGeneration();
	
			ListIterator<Double> diametersIterator = diameters.listIterator();
	
			double d1 = diametersIterator.next();
			while (diametersIterator.hasNext()) {
				// Variable to check whether the aggregate is cutting the domain or not. If
				// false it is within the domain without cutting it. If true, it cuts the domain
				boolean oktoput = true;
	
				// Variable that will be used to check whether or not the aggregate can be
				// assigned to this position. If true it can, not otherwise.
				boolean outDomain = false;
	
				Random random = new Random();
				// Get a random element
				int randomElm = random.nextInt(numberElms);
				// Get a random degeneration
	
				// Checking if the drawn element is in the Section that can have a draw, where
				// the aggregates can be assigned. If not, go back and do a new draw.
				if(this.getModel().getElementsList().get(randomElm).getDegenerations().get(0).getRegionDefinition().equals("Heterogeneity")) {
					continue;
				}
				
				// Checking if the drawn element is in the Section that can have a draw, where
				// the aggregates can be assigned. If not, go back and do a new draw.
				if(currentPhase.getMatrixPhase().equals("All")) {
				}
				else {
					if (!(this.getModel().getElementsList().get(randomElm).getDegenerations().get(0).getOriginalLabel()
							.equals(currentPhase.getMatrixPhase()))) {
						continue;
					}
				}
	
				int randomElmDg = random
						.nextInt(this.getModel().getElementsList().get(randomElm).getDegenerations().size());
	
				Degeneration randomDgchosen = this.getModel().getElementsList().get(randomElm).getDegenerations()
						.get(randomElmDg);
	
				ArrayList<ArrayList<Integer>> degListTagsDiameter = new ArrayList<ArrayList<Integer>>();
				ArrayList<Integer> degListTagElementDiameter = new ArrayList<Integer>();
				ArrayList<Integer> degListTagPositioninElementDiameter = new ArrayList<Integer>();
	
				// Checking if it is in the domain, that is, if the aggregate will not be cut
				outDomain = confirmDomain(randomDgchosen, d1);
	
				// Checking if it is in the domain, that is, if the aggregate will not be cut
				if (outDomain) {
					continue;
				}		
	
			    if(currentPhase.getShapePhase() instanceof ShapePhaseRotatedHexagon) {
				    Random randomNumber = new Random();
				    int value = randomNumber.nextInt(181);
				    double doubleValue = value;
			    	currentPhase.getShapePhase().setRandomNumber(doubleValue);
			    }
			    if(currentPhase.getShapePhase() instanceof ShapePhaseRotatedElipse) {
				    Random randomNumber = new Random();
				    int value = randomNumber.nextInt(181);
				    double doubleValue = value;
			    	currentPhase.getShapePhase().setRandomNumber(doubleValue);
			    }
			    	
			    if(degReference.getMaterial().getLabel().equals("MaterialAgregado")||degReference.getMaterial().getLabel().equals("MaterialMatrizAgregadoReciclado")) {
				ListIterator<Element> elms4 = this.getModel().getElementsList().listIterator();
				while (elms4.hasNext()) {
					Element elm = elms4.next();
					ListIterator<Degeneration> elmDgs = elm.getDegenerations().listIterator();
					while (elmDgs.hasNext()) {
						Degeneration current = elmDgs.next();
						if (currentPhase.getShapePhase().inShapePhase(randomDgchosen, current, d1)) {
							boolean verifyDg;
							if(currentPhase.getMatrixPhase().equals("All")) {
								verifyDg = current.getOriginalLabel().equals(currentPhase.getInclusionPhase());
								if (verifyDg) {
									oktoput = false;
									continue;
								}
							}
							else {
								verifyDg = current.getOriginalLabel().equals(currentPhase.getMatrixPhase());
								if (!verifyDg) {
									oktoput = false;
									continue;
								}
							}
							degListTagElementDiameter.add(elms4.nextIndex() - 1);
							degListTagPositioninElementDiameter.add(elmDgs.nextIndex() - 1);
						}
					}
					if (!oktoput) {
						continue;
					}		
				}
			    }
			    
			    if(degReference.getMaterial().getLabel().equals("MaterialAgregadoReciclado")) {
				ListIterator<Element> elms4 = this.getModel().getElementsList().listIterator();
				while (elms4.hasNext()) {
					Element elm = elms4.next();
					ListIterator<Degeneration> elmDgs = elm.getDegenerations().listIterator();
					while (elmDgs.hasNext()) {
						Degeneration current = elmDgs.next();
						if (currentPhase.getShapePhase().inShapePhase(randomDgchosen, current, d1)) {
							boolean verifyDg;
							verifyDg = current.getOriginalLabel().equals(currentPhase.getMatrixPhase());
							if (verifyDg) {
								degListTagElementDiameter.add(elms4.nextIndex() - 1);
								degListTagPositioninElementDiameter.add(elmDgs.nextIndex() - 1);
							}
						}
					}	
				}
			    }
			    
				if (!oktoput) {
					continue;
				}	
	
				degListTagsDiameter.add(degListTagElementDiameter);
				degListTagsDiameter.add(degListTagPositioninElementDiameter);
	
				for (int i = 0; i < degListTagElementDiameter.size(); i++) {
					int ElmDiameter = degListTagsDiameter.get(0).get(i);
					int ElmDgDiameter = degListTagsDiameter.get(1).get(i);
					this.getModel().getElementsList().get(ElmDiameter).getDegenerations().get(ElmDgDiameter)
							.setMaterial(degReference.getMaterial());
					this.getModel().getElementsList().get(ElmDiameter).getDegenerations().get(ElmDgDiameter)
							.setOriginalLabel(degReference.getLabel());
				}
	
				d1 = diametersIterator.next();
			}
		}
	
		// Printing of results. Need to change method path on other computers
		//printPointsMaterial2(this.getModel());
	
	}

	/**
	 * Same as initialization 8 but now it only generates heterogeneity in one
	 * region
	 */
	public void initPhases3D(ArrayList<PhaseData> phases) {
	
		// Placed diameter centers
		ArrayList<Degeneration> centerDiametersIP = new ArrayList<Degeneration>();
		// Placed diameters
		ArrayList<Double> placedDiametersIP = new ArrayList<Double>();
		
		ListIterator<PhaseData> itPhases = phases.listIterator();
		while (itPhases.hasNext()) {
			PhaseData currentPhase = itPhases.next();
	
			
			ListIterator<Degeneration> degs = this.getModel().getDegenerationsList().listIterator();		
			Degeneration degReference = null;
			
			while (degs.hasNext()) {
				Degeneration currentDg = degs.next();
				if(currentDg.getOriginalLabel().equals(currentPhase.getInclusionPhase())) {
					degReference = currentDg;
				}
			}
			
			// Declaration of the number of elements
			int numberElms = this.getModel().getNumberOfElements();
	
			ArrayList<Double> diameters = currentPhase.sizeGeneration();
	
			ListIterator<Double> diametersIterator = diameters.listIterator();
	
			double d1 = diametersIterator.next();
			while (diametersIterator.hasNext()) {
				// Variable to check whether the aggregate is cutting the domain or not. If
				// false it is within the domain without cutting it. If true, it cuts the domain
				boolean oktoput = true;
	
				// Variable that will be used to check whether or not the aggregate can be
				// assigned to this position. If true it can, not otherwise.
				boolean outDomain = false;
	
				Random random = new Random();
				// Get a random element
				int randomElm = random.nextInt(numberElms);
				// Get a random degeneration
	
				// Checking if the drawn element is in the Section that can have a draw, where
				// the aggregates can be assigned. If not, go back and do a new draw.
				if(currentPhase.getMatrixPhase().equals("All")) {
				}
				else {
					if (!(this.getModel().getElementsList().get(randomElm).getDegenerations().get(0).getOriginalLabel()
							.equals(currentPhase.getMatrixPhase()))) {
						continue;
					}
				}
	
				int randomElmDg = random
						.nextInt(this.getModel().getElementsList().get(randomElm).getDegenerations().size());
	
				Degeneration randomDgchosen = this.getModel().getElementsList().get(randomElm).getDegenerations()
						.get(randomElmDg);
	
				ArrayList<ArrayList<Integer>> degListTagsDiameter = new ArrayList<ArrayList<Integer>>();
				ArrayList<Integer> degListTagElementDiameter = new ArrayList<Integer>();
				ArrayList<Integer> degListTagPositioninElementDiameter = new ArrayList<Integer>();
	
				ListIterator<Degeneration> cD = centerDiametersIP.listIterator();
	
				// Checking if it is in the domain, that is, if the aggregate will not be cut
				//outDomain = confirmDomain(randomDgchosen, d1);
	
				// Checking if it is in the domain, that is, if the aggregate will not be cut
				if (outDomain) {
					continue;
				}
	
				while (cD.hasNext()) {
					Degeneration current = cD.next();
					
					/*
					IPoint3d p1 = new IPoint3d();
					IPoint3d p2 = new IPoint3d();					
					p1.setX(randomDgchosen.getRepresentation().getNaturalcoords().getCsi1());
					p1.setY(randomDgchosen.getRepresentation().getNaturalcoords().getCsi2());
					p1.setZ(randomDgchosen.getRepresentation().getNaturalcoords().getCsi3());					
					p2.setX(current.getRepresentation().getNaturalcoords().getCsi1());
					p2.setY(current.getRepresentation().getNaturalcoords().getCsi2());
					p2.setZ(current.getRepresentation().getNaturalcoords().getCsi3());
					double dist = p1.distance(p2);
					*/
					
					double dist = randomDgchosen.getRepresentation().getCartesianCoords()
							.distance(current.getRepresentation().getCartesianCoords());
					
					double d2 = placedDiametersIP.get(cD.nextIndex() - 1);
					if (dist <= ((d1 * Math.pow(2, -1)) + (d2 * Math.pow(2, -1)))) {
						oktoput = false;
					}
				}
	
				if (!oktoput) {
					continue;
				}
	
			    if(currentPhase.getShapePhase() instanceof ShapePhaseRotatedHexagon) {
				    Random randomNumber = new Random();
				    int value = randomNumber.nextInt(181);
				    double doubleValue = value;
			    	currentPhase.getShapePhase().setRandomNumber(doubleValue);
			    }
			    if(currentPhase.getShapePhase() instanceof ShapePhaseRotatedElipse) {
				    Random randomNumber = new Random();
				    int value = randomNumber.nextInt(181);
				    double doubleValue = value;
			    	currentPhase.getShapePhase().setRandomNumber(doubleValue);
			    }
				
				ListIterator<Element> elms4 = this.getModel().getElementsList().listIterator();
				while (elms4.hasNext()) {
					Element elm = elms4.next();
					ListIterator<Degeneration> elmDgs = elm.getDegenerations().listIterator();
					while (elmDgs.hasNext()) {
						Degeneration current = elmDgs.next();
						if (currentPhase.getShapePhase().inShapePhase(randomDgchosen, current, d1)) {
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
							.setMaterial(degReference.getMaterial());
					this.getModel().getElementsList().get(ElmDiameter).getDegenerations().get(ElmDgDiameter)
							.setOriginalLabel(degReference.getLabel());
				}
				centerDiametersIP.add(randomDgchosen);
				placedDiametersIP.add(d1);
				System.out.println(d1);
				d1 = diametersIterator.next();
			}
		}
	
		// Printing of results. Need to change method path on other computers
		//printPointsMaterial3D(this.getModel());
	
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

	private static void printPointsMaterial3D(Model model) {

		String Escrita;

		try {
			int numMaterials = model.getMaterialsList().size();
			for (int l = 0; l < numMaterials; l++) {
				String path = "C:\\Users\\mmf_x\\Desktop\\Matheus\\GTXT\\";
				String materialString = model.getMaterialsList().get(l).getLabel();
				String extension = ".txt";
				BufferedWriter bw = new BufferedWriter(new FileWriter(path.concat(materialString.concat(extension))));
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
							bw.write(Escrita);
							bw.write("    ");
							Escrita = String.valueOf(model.getElementsList().get(i).getDegenerations().get(j)
									.getRepresentation().getCartesianCoords().getZ());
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

		double AreaAgregado = 8000;
		double[] dminan = new double[4];
		dminan[0] = 6.3;
		dminan[1] = 9.5;
		dminan[2] = 12.5;
		dminan[3] = 19.0;
		// dminan[0] = 4.75;
		// dminan[1] = 6.3;
		// dminan[2] = 9.5;
		// dminan[3] = 12.5;
		// dminan[0] = 9.5;
		// dminan[1] = 19.0;
		// dminan[2] = 25.0;
		// dminan[3] = 37.5;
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

	private static ArrayList<Double> diametersForced() {

		ArrayList<Double> d1 = new ArrayList<Double>();

		for (int i = 0; i < 100; i++) {
			d1.add(40.0);
		}

		for (int i = 0; i < 40; i++) {
			d1.add(20.0);
		}

		for (int i = 0; i < 50; i++) {
			d1.add(10.0);
		}

		for (int i = 0; i < 50; i++) {
			d1.add(5.0);
		}

		d1.add(0.0);

		return d1;

	}

	private static boolean regularHexagonalV(Degeneration center, Degeneration comparative, double side) {

		boolean pertence = true;

		double dist = center.getRepresentation().getCartesianCoords()
				.distance(comparative.getRepresentation().getCartesianCoords());

		double height = side * Math.sqrt(3) * Math.pow(2, -1);
		double distcomp;
		double delta = (side - height) * Math.pow(30, -1);

		double x1 = center.getRepresentation().getCartesianCoords().getX();
		double y1 = center.getRepresentation().getCartesianCoords().getY();
		double x2 = comparative.getRepresentation().getCartesianCoords().getX();
		double y2 = comparative.getRepresentation().getCartesianCoords().getY();

		double angle = Math.atan2(y2 - y1, x2 - x1);
		double angle2 = Math.abs(Math.toDegrees(angle));

		if (angle2 == 0 || angle2 == 60 || angle2 == 120 || angle2 == 180) {
			if (dist > height) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (angle2 == 30 || angle2 == 90 || angle2 == 150) {
			if (dist > side) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (0.0 < angle2 && angle2 < 30.0) {
			distcomp = height + delta * angle2;
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (60.0 < angle2 && angle2 < 90.0) {
			distcomp = height + delta * (angle2 - 60);
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (120.0 < angle2 && angle2 < 150.0) {
			distcomp = height + delta * (angle2 - 120);
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (30.0 < angle2 && angle2 < 60.0) {
			distcomp = side - delta * (angle2 - 30);
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (90.0 < angle2 && angle2 < 120.0) {
			distcomp = side - delta * (angle2 - 90);
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (150.0 < angle2 && angle2 < 180.0) {
			distcomp = side - delta * (angle2 - 150);
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		return pertence;

	}

	private static boolean regularHexagonalH(Degeneration center, Degeneration comparative, double side) {

		boolean pertence = true;

		double dist = center.getRepresentation().getCartesianCoords()
				.distance(comparative.getRepresentation().getCartesianCoords());

		double height = side * Math.sqrt(3) * Math.pow(2, -1);
		double distcomp;
		double delta = (side - height) * Math.pow(30, -1);

		double x1 = center.getRepresentation().getCartesianCoords().getX();
		double y1 = center.getRepresentation().getCartesianCoords().getY();
		double x2 = comparative.getRepresentation().getCartesianCoords().getX();
		double y2 = comparative.getRepresentation().getCartesianCoords().getY();

		double angle = Math.atan2(y2 - y1, x2 - x1);
		double angle2 = Math.abs(Math.toDegrees(angle));

		if (angle2 == 0 || angle2 == 60 || angle2 == 120 || angle2 == 180) {
			if (dist > side) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (angle2 == 30 || angle2 == 90 || angle2 == 150) {
			if (dist > height) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (0.0 < angle2 && angle2 < 30.0) {
			distcomp = side - delta * angle2;
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (60.0 < angle2 && angle2 < 90.0) {
			distcomp = side - delta * (angle2 - 60);
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (120.0 < angle2 && angle2 < 150.0) {
			distcomp = side - delta * (angle2 - 120);
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (30.0 < angle2 && angle2 < 60.0) {
			distcomp = height + delta * (angle2 - 30);
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (90.0 < angle2 && angle2 < 120.0) {
			distcomp = height + delta * (angle2 - 90);
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (150.0 < angle2 && angle2 < 180.0) {
			distcomp = height + delta * (angle2 - 150);
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		return pertence;

	}

	private static boolean regularHexagonalRotated(Degeneration center, Degeneration comparative, double side,
			double angleparam) {

		boolean pertence = true;

		double dist = center.getRepresentation().getCartesianCoords()
				.distance(comparative.getRepresentation().getCartesianCoords());

		double height = side * Math.sqrt(3) * Math.pow(2, -1);
		double distcomp;
		double delta = (side - height) * Math.pow(30, -1);

		double x1 = center.getRepresentation().getCartesianCoords().getX();
		double y1 = center.getRepresentation().getCartesianCoords().getY();
		double x2 = comparative.getRepresentation().getCartesianCoords().getX();
		double y2 = comparative.getRepresentation().getCartesianCoords().getY();

		double angle = Math.atan2(y2 - y1, x2 - x1);
		double angle2 = 0.0;
		if ((Math.abs(Math.toDegrees(angle) - angleparam)) > 180) {
			angle2 = 360.0 + (Math.toDegrees(angle) - angleparam);
		} else {
			angle2 = Math.abs(Math.toDegrees(angle) - angleparam);
		}

		if (angle2 > 180 && angle2 < 270) {
			System.out.println(Math.toDegrees(angle));
			System.out.println(angle2);
			System.out.println();
		}

		if (angle2 == 0 || angle2 == 60 || angle2 == 120 || angle2 == 180) {
			if (dist > side) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (angle2 == 30 || angle2 == 90 || angle2 == 150) {
			if (dist > height) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (0.0 < angle2 && angle2 < 30.0) {
			distcomp = side - delta * angle2;
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (60.0 < angle2 && angle2 < 90.0) {
			distcomp = side - delta * (angle2 - 60);
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (120.0 < angle2 && angle2 < 150.0) {
			distcomp = side - delta * (angle2 - 120);
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (30.0 < angle2 && angle2 < 60.0) {
			distcomp = height + delta * (angle2 - 30);
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (90.0 < angle2 && angle2 < 120.0) {
			distcomp = height + delta * (angle2 - 90);
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (150.0 < angle2 && angle2 < 180.0) {
			distcomp = height + delta * (angle2 - 150);
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		return pertence;

	}

	private static boolean elipse(Degeneration center, Degeneration comparative, double side) {

		boolean pertence = true;

		double dist = center.getRepresentation().getCartesianCoords()
				.distance(comparative.getRepresentation().getCartesianCoords());
		double distcomp;

		double cx = center.getRepresentation().getCartesianCoords().getX();
		double cy = center.getRepresentation().getCartesianCoords().getY();
		double xAn = comparative.getRepresentation().getCartesianCoords().getX();
		double yAn = comparative.getRepresentation().getCartesianCoords().getY();

		double aE = side;
		double bE = side * Math.pow(2.5, -1);

		double m = (yAn - cy) * Math.pow(xAn - cx, -1);
		double C0 = cy - m * cx;

		double a = m * m + bE * bE * (Math.pow(aE * aE, -1));
		double b = 2 * m * C0 - 2 * m * cy - 2 * bE * bE * (Math.pow(aE * aE, -1)) * cx;
		double c = C0 * C0 - 2 * C0 * cy + cy * cy - bE * bE + cx * cx * bE * bE * (Math.pow(aE * aE, -1));
		double delta = b * b - 4 * a * c;
		double xR1 = (-b + Math.sqrt(delta)) * Math.pow(2 * a, -1);
		double xE = 0;
		double yE = 0;

		IPoint3d lim = new IPoint3d();

		if (xAn == cx && yAn == cy) {
			return pertence;
		} else if (m == 0.0) {
			yE = C0;
			xE = aE * Math.sqrt(1 - Math.pow((yE - cy) * Math.pow(bE, -1), 2)) + cx;
			lim.setX(xE);
			lim.setY(yE);
			lim.setZ(0.0);
			distcomp = center.getRepresentation().getCartesianCoords().distance(lim);
		} else if (Double.isInfinite(m)) {
			xE = cx;
			yE = bE * Math.sqrt(1 - Math.pow((xE - cx) * Math.pow(aE, -1), 2)) + cy;
			lim.setX(xE);
			lim.setY(yE);
			lim.setZ(0.0);
			distcomp = center.getRepresentation().getCartesianCoords().distance(lim);
		} else if (Double.isNaN(xR1)) {
			// Never gonna happen
			pertence = false;
			return pertence;
		} else {
			xE = xR1;
			yE = bE * Math.sqrt(1 - Math.pow((xE - cx) * Math.pow(aE, -1), 2)) + cy;
			lim.setX(xE);
			lim.setY(yE);
			lim.setZ(0.0);
			distcomp = center.getRepresentation().getCartesianCoords().distance(lim);
		}

		if (dist > distcomp) {
			pertence = false;
			return pertence;
		}

		return pertence;

	}

	private static boolean elipseRotated3(Degeneration center, Degeneration comparative, double side,
			double angleparam) {

		boolean pertence = true;

		double dist = center.getRepresentation().getCartesianCoords()
				.distance(comparative.getRepresentation().getCartesianCoords());
		double distcomp;

		double cx = center.getRepresentation().getCartesianCoords().getX();
		double cy = center.getRepresentation().getCartesianCoords().getY();
		double xAn = comparative.getRepresentation().getCartesianCoords().getX();
		double yAn = comparative.getRepresentation().getCartesianCoords().getY();

		double sin = Math.sin(angleparam * Math.PI * Math.pow(180, -1));
		double cos = Math.cos(angleparam * Math.PI * Math.pow(180, -1));

		xAn = xAn - cx;
		yAn = yAn - cy;

		double aE = side;
		double bE = side * Math.pow(5, -1);

		double m = (yAn) * Math.pow(xAn, -1);
		double C0 = 0.0;

		double a = bE * bE * cos * cos + 2 * bE * bE * cos * sin * m + bE * bE * m * m * sin * sin + aE * aE * sin * sin
				- 2 * aE * aE * sin * cos * m + aE * aE * m * m * cos * cos;
		double b = 0.0;
		double c = -(aE * aE) * (bE * bE);
		double delta = b * b - 4 * a * c;
		double xR1 = (-b + Math.sqrt(delta)) * Math.pow(2 * a, -1);
		double xE = 0;
		double yE = 0;

		IPoint3d lim = new IPoint3d();
		IPoint3d centerTranslated = new IPoint3d();
		centerTranslated.setX(0.0);
		centerTranslated.setY(0.0);
		centerTranslated.setZ(0.0);

		if (xAn == 0.0 && yAn == 0.0) {
			return pertence;
		} else if (m == 0.0) {
			yE = C0;
			double aX = bE * bE * cos * cos + aE * aE * sin * sin;
			double bX = 2 * yE * cos * sin * (bE * bE - aE * aE);
			double cX = sin * sin * yE * yE * bE * bE + cos * cos * yE * yE * aE * aE - (aE * aE) * (bE * bE);
			double deltaX = bX * bX - 4 * aX * cX;
			xE = (-bX + Math.sqrt(deltaX)) * Math.pow(2 * aX, -1);
			lim.setX(xE);
			lim.setY(yE);
			lim.setZ(0.0);
			distcomp = centerTranslated.distance(lim);
		} else if (Double.isInfinite(m)) {
			xE = 0.0;
			double aY = aE * aE * cos * cos + bE * bE * sin * sin;
			double bY = 2 * xE * cos * sin * (bE * bE - aE * aE);
			double cY = sin * sin * xE * xE * aE * aE + cos * cos * xE * xE * bE * bE - (aE * aE) * (bE * bE);
			double deltaY = bY * bY - 4 * aY * cY;
			yE = (-bY + Math.sqrt(deltaY)) * Math.pow(2 * aY, -1);
			lim.setX(xE);
			lim.setY(yE);
			lim.setZ(0.0);
			distcomp = centerTranslated.distance(lim);
		} else if (Double.isNaN(xR1)) {
			// Never gonna happen
			pertence = false;
			return pertence;
		} else {
			xE = xR1;
			double aY = aE * aE * cos * cos + bE * bE * sin * sin;
			double bY = 2 * xE * cos * sin * (bE * bE - aE * aE);
			double cY = sin * sin * xE * xE * aE * aE + cos * cos * xE * xE * bE * bE - (aE * aE) * (bE * bE);
			double deltaY = bY * bY - 4 * aY * cY;
			yE = (-bY + Math.sqrt(deltaY)) * Math.pow(2 * aY, -1);
			lim.setX(xE);
			lim.setY(yE);
			lim.setZ(0.0);
			distcomp = centerTranslated.distance(lim);
		}

		if (dist > distcomp) {
			pertence = false;
			return pertence;
		}

		return pertence;

	}

	private static boolean confirmDomain(Degeneration center, double d1) {

		boolean outDomain = false;

		
		IPoint3d p1 = new IPoint3d();
		p1.setX(0.0);
		p1.setY(0.0);
		p1.setZ(0.0);
		IPoint3d p2 = new IPoint3d();
		p2.setX(250.0);
		p2.setY(0.0);
		p2.setZ(0.0);
		IPoint3d p3 = new IPoint3d();
		p3.setX(250.0);
		p3.setY(250.0);
		p3.setZ(0.0);
		IPoint3d p4 = new IPoint3d();
		p4.setX(500.0);
		p4.setY(250.0);
		p4.setZ(0.0);
		IPoint3d p5 = new IPoint3d();
		p5.setX(500.0);
		p5.setY(500.0);
		p5.setZ(0.0);
		IPoint3d p6 = new IPoint3d();
		p6.setX(0.0);
		p6.setY(500.0);
		p6.setZ(0.0);
		
		
		/*
		IPoint3d p1 = new IPoint3d();
		p1.setX(0.0);
		p1.setY(0.0);
		p1.setZ(0.0);
		IPoint3d p2 = new IPoint3d();
		p2.setX(250.0);
		p2.setY(0.0);
		p2.setZ(0.0);
		IPoint3d p3 = new IPoint3d();
		p3.setX(250.0);
		p3.setY(80.0);
		p3.setZ(0.0);
		IPoint3d p4 = new IPoint3d();
		p4.setX(0.0);
		p4.setY(80.0);
		p4.setZ(0.0);
		*/
		
		if (intersection(center, d1, p1, p2)) {
			outDomain = true;
			return outDomain;
		}

		if (intersection(center, d1, p2, p3)) {
			outDomain = true;
			return outDomain;
		}

		if (intersection(center, d1, p3, p4)) {
			outDomain = true;
			return outDomain;
		}
		
		if (intersection(center, d1, p4, p5)) {
			outDomain = true;
			return outDomain;
		}

		if (intersection(center, d1, p5, p6)) {
			outDomain = true;
			return outDomain;
		}

		if (intersection(center, d1, p4, p1)) {
			outDomain = true;
			return outDomain;
		}

		return outDomain;

	}

	private static boolean intersection(Degeneration center, double d1, IPoint3d Point1, IPoint3d Point2) {

		boolean intersection = false;

		double cx = center.getRepresentation().getCartesianCoords().getX();
		double cy = center.getRepresentation().getCartesianCoords().getY();
		double d = d1;
		double x1 = Point1.getX();
		double y1 = Point1.getY();
		double x2 = Point2.getX();
		double y2 = Point2.getY();

		x1 = x1 - cx;
		y1 = y1 - cy;
		x2 = x2 - cx;
		y2 = y2 - cy;

		double m = (y2 - y1) * Math.pow(x2 - x1, -1);
		double C0 = y2 - m * x2;

		double a = (1 + m * m);
		double b = 2 * m * C0;
		double c = C0 * C0 - d * d * (Math.pow(4, -1));
		double delta = b * b - 4 * a * c;
		double xR1 = (-b + Math.sqrt(delta)) * Math.pow(2 * a, -1);
		double xR2 = (-b - Math.sqrt(delta)) * Math.pow(2 * a, -1);

		double xC = 0;
		double yC = 0;

		if (m == 0.0) {
			yC = C0;
			xC = Math.sqrt(d * d * Math.pow(4, -1) - yC * yC);
			if (xC == (-xC)) {
				return intersection;
			} else if (Double.isNaN(xC)) {
				return intersection;
			} else {
				if (xC > x1 && xC < x2) {
					intersection = true;
					return intersection;
				} else if (xC < x1 && xC > x2) {
					intersection = true;
					return intersection;
				} else if (((-1) * xC) > x1 && ((-1) * xC) < x2) {
					intersection = true;
					return intersection;
				} else if (((-1) * xC) < x1 && ((-1) * xC) > x2) {
					intersection = true;
					return intersection;
				} else {
					return intersection;
				}
			}
		} else if (Double.isInfinite(m)) {
			xC = x1;
			yC = Math.sqrt(d * d * Math.pow(4, -1) - xC * xC);
			if (yC == (-yC)) {
				return intersection;
			} else if (Double.isNaN(yC)) {
				return intersection;
			} else {
				if (yC > y1 && yC < y2) {
					intersection = true;
					return intersection;
				} else if (yC < y1 && yC > x2) {
					intersection = true;
					return intersection;
				} else if (((-1) * yC) > x1 && ((-1) * yC) < y2) {
					intersection = true;
					return intersection;
				} else if (((-1) * yC) < y1 && ((-1) * yC) > y2) {
					intersection = true;
					return intersection;
				} else {
					return intersection;
				}
			}
		} else if (Double.isNaN(xR1)) {
			return intersection;
		} else {
			if (xR1 != xR2) {
				if (xR1 > x1 && xR1 < x2) {
					intersection = true;
					return intersection;
				} else if (xR1 < x1 && xR1 > x2) {
					intersection = true;
					return intersection;
				} else if (xR2 > x1 && xR2 < x2) {
					intersection = true;
					return intersection;
				} else if (xR2 < x1 && xR2 > x2) {
					intersection = true;
					return intersection;
				} else {
					return intersection;
				}
			} else {
				return intersection;
			}
		}

	}

	private static ArrayList<Double> particleSizedForced() {

		ArrayList<Double> d1 = new ArrayList<Double>();

		for (int i = 0; i < 6; i++) {
			d1.add(0.4);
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