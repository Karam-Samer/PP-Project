package app.algorithms;

import app.model.Path;
import app.model.PathRequest;

import java.util.List;

public interface IPathfindingEngine {
    IPathFinder getPathFinder();
    Path findPath(PathRequest request);
    List<Path> findPaths(List<PathRequest> requests);
}

