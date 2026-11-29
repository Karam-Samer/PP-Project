package app.algorithms;

import app.model.Path;
import app.model.PathRequest;

public interface IPathFinder{
    Path findPath(PathRequest request);
}
