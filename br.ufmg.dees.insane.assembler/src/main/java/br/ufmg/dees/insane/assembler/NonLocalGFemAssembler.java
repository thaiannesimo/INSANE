package br.ufmg.dees.insane.assembler;

import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.NonLocalApproach;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class NonLocalGFemAssembler extends GFemAssembler {
	
	private static final long serialVersionUID = 1L;

	  @Override
	  public IVector getFp() throws Exception {
	    this.updateLocalVariables();
	    IVector efv = super.getFp();
	    return efv;
	  }

	  /**
	   * Updates local variables.
	   * @throws Exception e
	   */
	  public void updateLocalVariables() throws Exception {
	    // atualiza as deformacoes, contudo, estas nao sao necessariamente as variaveis nao locais.
	    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
	    while (elements.hasNext()) {
	      Element element = elements.next();
	      Iterator<Degeneration> it = element.getDegenerations().iterator();
	      while (it.hasNext()) {
	        Degeneration dgn = it.next();
	        IVector intVar = element.getPointInternalVariables(dgn);
	        ConstitutiveModel cmAux = dgn.getRepresentation().getCm();
	        if (cmAux instanceof UnifiedConstitutiveModel) {
	        UnifiedConstitutiveModel cm = (UnifiedConstitutiveModel) dgn.getRepresentation().getCm();
	        UnifiedConstitutiveModelFilter filter = (UnifiedConstitutiveModelFilter) cm.getFilter();
	        ((NonLocalApproach) filter).updateLocalVariables(intVar, this.getModel().getGlobalAnalysisModel(), dgn.getMaterial(), dgn.getRepresentation().getConstitutiveVariables(),
	            dgn.getRepresentation().getPreviousVariables());
	        }
	      }
	    }
	  }

	  /**
	   * Compute the non local variables.
	   * @param e IVector.
	   * @param am AnalysisModel
	   * @param mat Material
	   * @param cv Constitutive variables.
	   * @param previous Constitutive variables.
	   * @return return a vector.
	   */
	  public IVector computeNonLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
	    throw new UnsupportedOperationException("Operation not supported");
	  }

	  /**
	   * Compute the non local variables.
	   * @throws Exception e
	   */
	  public void updateNonLocalVariables() throws Exception {
	    throw new UnsupportedOperationException("Operation not supported");
	  }

	}

