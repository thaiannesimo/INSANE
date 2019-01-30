package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.assembler.FemAssemblerParallel;
import br.ufmg.dees.insane.assembler.datamanager.DataManager;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.io.IOException;

import mpi.MPI;
import mpi.Status;

public class ParallelSolutionApplication {

  /**Main method to start parallel solutions
   * @param args
   * @throws Exception
   * @throws IOException
   */
  public static void main(String[] args) throws Exception, IOException {
    MPI.Init(args);
    int rank = MPI.COMM_WORLD.Rank();
    int size = MPI.COMM_WORLD.Size();
    SteadyStateParallel solution = new SteadyStateParallel();
    FemAssemblerParallel asb = new FemAssemblerParallel();
    DataManager dataManager = asb.getDataManager();
    if (rank == 0) {
      dataManager.getRemoteDataManager();
      ParallelSolutionApplication.scatterData(dataManager, rank, size);
    } else {
      ParallelSolutionApplication.scatterData(dataManager, rank, size);
    }
    asb.setSparseDs(rank);
    asb.numberEquationsParallel();
    
    solution.setAssemblerParallel(asb);
    for(LoadCombination loadCombination: dataManager.getLoadCombinationList()) {
      asb.addLoading(loadCombination);
      solution.execute();
    }
    
    
    
    solution.executeParallel(rank);
  }
  
  public static void scatterData(DataManager dM, int rank, int size) throws IOException {
    if (rank == 0) {
      for (int i = 1; i < size; i++) {
        byte[] send = dM.getData().get(i);
        MPI.COMM_WORLD.Send(send, 0, send.length, MPI.BYTE, i, 1000);
      }
      dM.readData(dM.getData().get(0));
      
    } else {
      Status status = MPI.COMM_WORLD.Probe(0, 1000);
      int length = status.Get_count(MPI.BYTE);
      byte[] data = new byte[length];
      MPI.COMM_WORLD.Recv(data, 0, data.length, MPI.BYTE, 0, 1000);
      dM.readData(data);
    }
    
  }

}
