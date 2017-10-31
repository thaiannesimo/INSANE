package br.ufmg.dees.insane.simulationmanager;

public class GlobalLocalSimulationManager extends SimulationManager {

  protected void initLocalModels() {
    // Reading Local Models from file (local models files may be located at
    // the same folder where Global Model is located)
    // Local Models are: Global model name + "local name read at global model
    // file "
//    if (p.getSolution() instanceof GlobalLocal) {
//
//      // directory where is located the global Model
//      String globalPath = ((GlobalLocal) p.getSolution()).getGlobalPath();
//      String s = globalPath.replace(".xml", "");
//
//      for (int i = 0; i < ((GlobalLocal) p.getSolution()).getLocalPath().size(); i++) {
//        String currentLocalPath = s + ((GlobalLocal) p.getSolution()).getLocalPath().get(i) + ".xml";
//
//        File file = new File(currentLocalPath);
//
//        PersistenceAsXml pl = new PersistenceAsXml();
//        pl.setId("local");
//        pl.setPath(p.getPath());
//        pl.setSubPath(p.getSubPath());
//        String aux2 = file.getName().replace(".xml", "");
//        pl.setFileName(aux2);
//        pl.fillInsaneFromFile(currentLocalPath);
//
//        Assembler currentLocalAssembler;
//
//        if (pl.getModel() instanceof XFemModel) {
//          currentLocalAssembler = new XFemAssembler();
//        } else if (pl.getModel() instanceof NonLocalFemModel) {
//          currentLocalAssembler = new NonLocalFemAssembler();
//        } else if (pl.getModel() instanceof GFemModel) {
//          if (p.getSolution().getLocalSolverType() == 200 || p.getSolution().getLocalSolverType() == 201) {
//            currentLocalAssembler = new GFemAssemblerSparse();
//          } else {
//            currentLocalAssembler = new GFemAssembler();
//          }
//        } else {
//          currentLocalAssembler = new FemAssembler();
//        }
//
//        pl.init();
//        currentLocalAssembler.setModel(pl.getModel());
//        pl.getModel().addObserver(pl);
//
//        // adding local name
//        pl.getModel().setLabel(((GlobalLocal) p.getSolution()).getLocalPath().get(i));
//
//        al.add(currentLocalAssembler);
//
//        // adding load and restraint combination from local element
//        Iterator<LoadCombination> itl = pl.getModel().getLoadCombinationsList().iterator();
//
//        while (itl.hasNext()) {
//          LoadCombination loadCombination = itl.next();
//          ((GlobalLocal) p.getSolution()).addLoadCombinationList(loadCombination);
//          Iterator<ValueCombination> ite;
//          ValueCombination restraintCombination;
//
//          // adding restraints (related with penalty method)
//          if ((pl.getModel() instanceof GFemModel)
//              && (!((GFemModel) currentLocalAssembler.getModel()).getRestraintCombinationsList().isEmpty())) {
//            ite = ((GFemModel) currentLocalAssembler.getModel()).getRestraintCombinationsList().iterator();
//            restraintCombination = ite.next();
//          } else {
//            restraintCombination = null;
//          }
//          ((GlobalLocal) p.getSolution()).addRestraintCombinationList(restraintCombination);
//        }
//        // finish adding load and restraint
//      }
//      ((GlobalLocal) p.getSolution()).setLocalAssemblerList(al);
//    }
  }



  @Override
  protected void mountIndependentVector() {
    // TODO Auto-generated method stub

  }

  @Override
  protected void applyStateVariableBoundaryCondition() {
    // TODO Auto-generated method stub

  }

  @Override
  protected void applyDualVariableBoundaryConditions() {
    // TODO Auto-generated method stub

  }

  @Override
  protected void startSolution() {
    // TODO Auto-generated method stub

  }

}
