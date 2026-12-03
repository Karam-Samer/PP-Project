package app.experiment;

import app.model.Grid;
import app.model.PathRequest;
import app.algorithms.BFSPathFinder;
import app.parallel.ParallelPathfindingEngine;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class PathfindingExperiment{

    public static void experiment() throws IOException{

        Grid grid = new Grid(100, 100);

        int[] requestCounts = {10, 50, 100};
        int[] threadCounts = {1, 2, 4, 8};

        BFSPathFinder bfs = new BFSPathFinder();

        try(
            PrintWriter csv = new PrintWriter(
                new FileWriter("resources/CSV/pathfinding_results.csv")
            )
        ){
            csv.println("Requests,Method,Threads,Median_ms,Speedup,Throughput_req_per_sec");

            for(int numberOfRequests : requestCounts){
                List<PathRequest> requests = new ArrayList<>();

                for(int i = 0; i < numberOfRequests; i++){

                    PathRequest request = new PathRequest(
                        grid,
                        grid.getCell(0, i),
                        grid.getCell(99, 99 - i)
                    );

                    requests.add(request);
                }

                for(int i = 0; i < 2; i++){

                    for(PathRequest request : requests){
                        bfs.findPath(request);
                    }

                }

                for(int numberOfThreads : threadCounts){
                    ParallelPathfindingEngine parallelEngine
                        = new ParallelPathfindingEngine(numberOfThreads, bfs);

                    for(int i = 0; i < 2; i++){
                        parallelEngine.findPaths(requests);
                    }

                }

                double[] sequentialTimes = new double[7];

                for(int i = 0; i < 7; i++){
                    long startTime = System.nanoTime();

                    for(PathRequest request : requests){
                        bfs.findPath(request);
                    }

                    long endTime = System.nanoTime();

                    sequentialTimes[i] = (endTime - startTime) / 1_000_000.0;
                }

                Arrays.sort(sequentialTimes);
                double sequentialMedian = sequentialTimes[3];
                double sequentialThroughput = numberOfRequests / (sequentialMedian / 1000.0);
                
                System.out.println("\n==============================");
                System.out.println("Number of requests: " + requests.size());
                System.out.println("Sequential median: "
                        + sequentialMedian + " ms");
                System.out.println("Sequential throughput: "
                        + sequentialThroughput + " requests/second");

                csv.println(numberOfRequests + ",Sequential,1,"
                        + sequentialMedian + ",1.0,"
                        + sequentialThroughput);

                for(int numberOfThreads : threadCounts){
                    double[] parallelTimes = new double[7];
                    ParallelPathfindingEngine parallelEngine
                        = new ParallelPathfindingEngine(numberOfThreads, bfs);

                    for(int i = 0; i < 7; i++){
                        long parallelStartTime = System.nanoTime();
                        parallelEngine.findPaths(requests);
                        long parallelEndTime = System.nanoTime();
                        parallelTimes[i] = (parallelEndTime - parallelStartTime) / 1000000.0;
                    }

                    Arrays.sort(parallelTimes);
                    double parallelMedian = parallelTimes[3];
                    double speedup = sequentialMedian / parallelMedian;
                    double parallelThroughput = numberOfRequests / (parallelMedian / 1000.0);

                    System.out.println(
                        "Parallel median (" 
                        + numberOfThreads
                        + " threads): " 
                        + parallelMedian 
                        + " ms"
                    );

                    System.out.println("Speedup: " + speedup + "x");
                    System.out.println(
                        "Throughput: "
                        + parallelThroughput
                        + " requests/second"
                    );

                    csv.println(
                        numberOfRequests + ",Parallel,"
                        + numberOfThreads + ","
                        + parallelMedian + ","
                        + speedup + ","
                        + parallelThroughput
                    );
                }//for

                System.out.println("==============================");

            }//for

        }//try

        System.out.println("\nResults saved to pathfinding_results.csv");
    }//experiment()

}//class pathfinding