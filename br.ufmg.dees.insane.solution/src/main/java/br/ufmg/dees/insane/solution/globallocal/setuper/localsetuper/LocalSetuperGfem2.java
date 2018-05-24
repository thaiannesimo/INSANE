package br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.GlobalLocalDegeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

public class LocalSetuperGfem2 extends LocalSetuperGfem {
  
  /**
   * {@inheritDoc}
   */
  @Override
  public void setUpLocalProblem() {
    // this.buildLocalProblem() - // faz mais sentido - HM
    this.setGlobalElement();
    this.setBoundaryInformation();
    this.setLocalElementsStage2();
    this.setLocalandGlobalElementInTheDegenerationLocal();
  }


  /**
   * Fills the "LOCAL_ELEMENT" and "GLOBAL_ELEMENT" fields in the
   * GlobalLocalDegeneration.
   * 
   * @author Larissa Novelli
   */
  public void setLocalandGlobalElementInTheDegenerationLocal() {

    for (Model localModel : simulationManager.getGlobalLocalDataManager().getLocalModelsList()) {
      for (Element localElement : localModel.getElementsList()) {
        for (Degeneration globalLocaldegeneration : localElement.getDegenerations()) {
          IVector nCgC = localElement
              .getCartesianPointCoords(globalLocaldegeneration.getRepresentation().getNaturalcoords().toDouble());
          IPoint3d point = new IPoint3d();
          double x = nCgC.getElement(0);
          double y = nCgC.getElement(1);
          double z = nCgC.getElement(2);
          point.setX(x);
          point.setY(y);
          point.setZ(z);
          ArrayList<Element> globalElements = simulationManager.getGlobalLocalDataManager()
              .getGlobalElementsOfPoint3D(point);
          if (globalElements.size() != 0) {
            Element globalElement = globalElements.get(0);
            ((GlobalLocalDegeneration) globalLocaldegeneration)
                .setDegenerationElements(GlobalLocalDegeneration.GLOBAL_ELEMENT, globalElement);
          }
          ((GlobalLocalDegeneration) globalLocaldegeneration)
              .setDegenerationElements(GlobalLocalDegeneration.LOCAL_ELEMENT, localElement);
        }
      }
    }
  }

}
