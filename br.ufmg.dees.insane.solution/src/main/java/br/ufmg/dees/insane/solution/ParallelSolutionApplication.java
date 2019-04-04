package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.assembler.FemAssemblerParallel;
import br.ufmg.dees.insane.assembler.ParallelAssembler;
import br.ufmg.dees.insane.assembler.datamanager.DataManager;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.io.IOException;
import java.util.ArrayList;

import mpi.MPI;
import mpi.MPIException;
import mpi.Status;


public class ParallelSolutionApplication {

  /**Main method to start parallel solutions.
   * @param args arguments to the main method
   * @throws Exception Exception
   */
  @SuppressWarnings("null")
  public static void main(String[] args) throws Exception {
    MPI.Init(args);
    int rank = MPI.COMM_WORLD.getRank();
    int size = MPI.COMM_WORLD.getSize();
    ParallelAssembler asb = new FemAssemblerParallel();
    DataManager dataManager = asb.getDataManager();
    dataManager.rank = rank;
    dataManager.size =  size;
    
    //MPJ
    //dataManager.rank = MPI.COMM_WORLD.Rank();
    //dataManager.size = MPI.COMM_WORLD.Size();
    //MPJ
    
    //Receiving the DataManager from INSANE
    if (rank == 0) {
      ArrayList<byte[]> dataToSend = dataManager.getRemoteDataManager();
      ParallelSolutionApplication.scatterData(dataManager, asb, dataToSend);
    } else {
      ArrayList<byte[]> dataToSend = null;
      ParallelSolutionApplication.scatterData(dataManager, asb, dataToSend);
    }
    asb.initParallel();
    
    SteadyStateParallel solution = new SteadyStateParallel();
    SolverType solverType = SolverType.getSolverTypeFromNumber(400);
    solution.setSolverType(solverType);
    solution.setAssemblerParallel(asb); 
    
    ArrayList<byte[]> arrData;
    
    if (rank == 0) {  
      int numLoadCombination = asb.getModel().getLoadCombinationsList().size();
      arrData = new ArrayList<byte[]>(numLoadCombination * size);
    } else {
      int numLoadCombination = asb.getModel().getLoadCombinationsList().size();
      arrData = new ArrayList<byte[]>(numLoadCombination);
    }
    
    for (LoadCombination loadCombination: asb.getModel().getLoadCombinationsList()) {
      asb.addLoading(loadCombination);
      solution.executeParallel();
      byte[] data = dataManager.writeResults(asb);
      arrData.add(data);
    }
    ParallelSolutionApplication.gatterData(dataManager, arrData, asb.getModel().getLoadCombinationsList().size());
    
    System.out.println("Finalizing mpi on rank" + rank + "\n");
    MPI.Finalize();

  }
  
  /**MPI method to send data to others MPI processes.
   * @param dataManager Data Manager of the solution
   * @param assembler 
   * @param dataToSend ArrayList of bytes from the serialized problem.
   * @throws Exception Exception in MPI and I/O operations
   */
  public static void scatterData(DataManager dataManager, ParallelAssembler assembler, ArrayList<byte[]> dataToSend) throws Exception {
    int rank = dataManager.rank;
    int size = dataManager.size;
    if (rank == 0) {
      long start = System.nanoTime();
      for (int i = 1; i < size; i++) {
        byte[] send = dataToSend.get(i);
        MPI.COMM_WORLD.send(send, send.length, MPI.BYTE, i, 1000);
//        MPI.COMM_WORLD.Send(send, 0, send.length, MPI.BYTE, i, 1000);
      }
      long end = System.nanoTime();
      System.out.println("Rank 0 took " + (end - start)*Math.pow(10, -9) +"s to send all data");
      dataManager.readData(dataToSend.get(0), assembler);
      
    } else {
      Status status = MPI.COMM_WORLD.probe(0, 1000);
      int length = status.getCount(MPI.BYTE);
      byte[] data = new byte[length];
      MPI.COMM_WORLD.recv(data, data.length, MPI.BYTE, 0, 1000);
      dataManager.readData(data, assembler);
      
//      Status status = MPI.COMM_WORLD.Probe(0, 1000);
//      int length = status.Get_count(MPI.BYTE);
//      byte[] data = new byte[length];
//      MPI.COMM_WORLD.Recv(data, 0, data.length, MPI.BYTE, 0, 1000);
//      return dataManager.readData(data);
    }
  }
  
  
  public static void gatterData(DataManager dataManager, ArrayList<byte[]> arrData, int numLoadCombination) throws Exception {
    int rank = dataManager.rank;
    int size = dataManager.size;
    if (rank == 0) {
      for (int i = 1; i < size; i++) {
        for (int j = 0; j < numLoadCombination; j++) {
          Status status = MPI.COMM_WORLD.probe(i, 100);
          int length = status.getCount(MPI.BYTE);
          byte[] data = new byte[length];
          MPI.COMM_WORLD.recv(data, data.length, MPI.BYTE, i, 100);
          arrData.add(arrData.size(), data);
        }
      }
      dataManager.sendRemoteResults(arrData);
      
    } else {
      for (int i = 0; i < numLoadCombination; i++) {
        byte[] send = arrData.get(i);
        MPI.COMM_WORLD.send(send, send.length, MPI.BYTE, 0, 100);
      }
    }
  }

}
