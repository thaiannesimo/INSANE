package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.ContinuousDiscontinuousApproach;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a non-local model that takes material distinction into account.
 * @author Mathues Moreno Fortes
 * @since September 2023 (26/09/2023)
 */
public class NonLocalWithPhaseDistinctionDataManager extends ModelDataManager {

  private double dimL;
  private double dimLNode = dimL;

  /**
   * The constructor of this class..
   */
  public NonLocalWithPhaseDistinctionDataManager() {

  }

  /**
   * The constructor of this class.
   * @param model fem model.
   */
  public NonLocalWithPhaseDistinctionDataManager(FemModel model) {
    this.setModel(model);
  }

  /**
   * Initialize.
   */
  public void init() {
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
            /*
            if(current.getMaterial().getLabel().equals(dgn.getMaterial().getLabel())) {
                double dist = o.distance(s);
                if (dist < dimL) {
                  nonLocalDomain.add(dgn);
                }
            }
            */
          }
        }
        current.getRepresentation().setConstitutiveVariables(Degeneration.DOMAIN, nonLocalDomain);
        current.getRepresentation().setConstitutiveVariables(Degeneration.ORIGIN, current.getRepresentation().getCartesianCoords());
      }
    }
  }

  /**
   * Returns the dimL.
   * @return the dimL
   */
  public double getDimL() {
    return dimL;
  }

  /**
   * Sets the dimL.
   * @param dimL the dimL to set
   */
  public void setDimL(double dimL) {
    this.dimL = dimL;
  }
  
  /**
   * Returns the dimLNode.
   * @return the dimLNode
   */
  public double getDimLNode() {
    return dimLNode;
  }

  /**
   * Sets the dimLNode.
   * @param dimL the dimLNode to set
   */
  public void setDimLNode(double dimLNode) {
    this.dimLNode = dimLNode;
  }

}
