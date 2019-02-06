package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.assembler.FemAssemblerParallel;
import br.ufmg.dees.insane.assembler.datamanager.DataManager;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.io.IOException;
import java.util.ArrayList;

import mpi.MPI;
import mpi.Status;

public class ParallelSolutionApplication {

  /**Main method to start parallel solutions.
   * @param args
   * @throws Exception
   * @throws IOException
   */
  public static void main(String[] args) throws Exception, IOException {
    MPI.Init(args);
    int rank = MPI.COMM_WORLD.Rank();
    int size = MPI.COMM_WORLD.Size();
    
    FemAssemblerParallel asb = new FemAssemblerParallel();
    DataManager dataManager = asb.getDataManager();
    dataManager.rank = rank;
    dataManager.size = size;
    if (rank == 0) {
      ArrayList<byte[]> dataToSend = dataManager.getRemoteDataManager();
      ParallelSolutionApplication.scatterData(dataManager, dataToSend, rank, size);
    } else {
      ArrayList<byte[]> dataToSend = null;
      ParallelSolutionApplication.scatterData(dataManager,dataToSend, rank, size);
    }
    asb.numberEquationsParallel();
    asb.setSparseDs(rank);

    SteadyStateParallel solution = new SteadyStateParallel();
    SolverType solverType = SolverType.getSolverTypeFromNumber(400);
    solution.setSolverType(solverType);
    solution.setAssemblerParallel(asb);
    for (LoadCombination loadCombination: dataManager.getLoadCombinationList()) {
      asb.addLoading(loadCombination);
//      long comm = 1234;
      long comm = mpjdev.natmpjdev.Comm.WORLD.getHandle();
      dataManager.comm = comm;
      solution.executeParallel(rank, comm);
    }
    
    System.out.println("Finalizing mpi");
    MPI.Finalize();

  }
  
  /**MPI method to send .
   * @param dataManager Data Manager of the solution
   * @param dataToSend ArrayList of bytes from the serialized problem.
   * @param rank my process rank
   * @param size size of processes
   * @throws IOException exception of I/O from readData
   */
  public static void scatterData(DataManager dataManager, ArrayList<byte[]> dataToSend, int rank, int size) throws IOException {
    if (rank == 0) {
      for (int i = 1; i < size; i++) {
        byte[] send = dataToSend.get(i);
        MPI.COMM_WORLD.Send(send, 0, send.length, MPI.BYTE, i, 1000);
      }
      dataManager.readData(dataToSend.get(0));
      
    } else {
      Status status = MPI.COMM_WORLD.Probe(0, 1000);
      int length = status.Get_count(MPI.BYTE);
      byte[] data = new byte[length];
      MPI.COMM_WORLD.Recv(data, 0, data.length, MPI.BYTE, 0, 1000);
      dataManager.readData(data);
    }
    
  }

}
